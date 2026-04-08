package com.example.mycar;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.widget.TimePicker;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.mycar.database.AppRepository;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Booking;
import com.example.mycar.database.Car;
import com.example.mycar.databinding.ActivityBookingBinding;
import com.example.mycar.notifications.BookingNotificationReceiver;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class BookingActivity extends AppCompatActivity {

    public static final String EXTRA_CAR_ID = "extra_car_id";
    private static final String TAG = "BOOK_FLOW";

    // requestCode ثابتين لكل حجز
    private static final int REQ_ONE_HOUR_BEFORE_OFFSET = 1;
    private static final int REQ_END_TIME_OFFSET = 2;

    private ActivityBookingBinding binding;
    private AppViewModel viewModel;

    private int carId;
    private int userId;

    // التاريخ (بدون وقت)
    private long startDateOnly = -1;
    private long endDateOnly = -1;

    // الوقت
    private int pickupHour, pickupMinute;
    private int returnHour, returnMinute;

    private double pricePerDay = 0;
    private Car currentCar;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Snackbar.make(binding.getRoot(),
                            "تم رفض إذن الإشعارات، قد لا تصلك التنبيهات",
                            Snackbar.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);

        requestNotificationPermissionIfNeeded();

        binding.btnBack.setOnClickListener(v -> finish());

        // extras
        carId = getIntent().getIntExtra(EXTRA_CAR_ID, -1);
        if (carId == -1) {
            Snackbar.make(binding.getRoot(), "خطأ: لم يتم تحديد السيارة", Snackbar.LENGTH_LONG).show();
            finish();
            return;
        }

        // session user
        SessionManager sm = new SessionManager(this);
        userId = sm.getUserId();
        if (userId == -1) {
            Snackbar.make(binding.getRoot(), "يجب تسجيل الدخول أولاً", Snackbar.LENGTH_LONG).show();
            finish();
            return;
        }

        // وقت الاستلام = الآن (تقريب 5 دقائق)
        Calendar now = Calendar.getInstance();
        pickupHour = now.get(Calendar.HOUR_OF_DAY);
        pickupMinute = (now.get(Calendar.MINUTE) / 5) * 5;

        // وقت الإرجاع = بعد ساعتين
        Calendar later = (Calendar) now.clone();
        later.add(Calendar.HOUR_OF_DAY, 2);
        returnHour = later.get(Calendar.HOUR_OF_DAY);
        returnMinute = (later.get(Calendar.MINUTE) / 5) * 5;

        updateTimeUI();

        // Load car
        viewModel.getCarByIdLive(carId).observe(this, car -> {
            if (car == null) return;
            currentCar = car;
            bindCar(car);
        });

        // Pick date range
        binding.cardDateRange.setOnClickListener(v -> openRangePicker());

        // Pick times
        binding.cardPickupTime.setOnClickListener(v -> pickTime(true));
        binding.cardReturnTime.setOnClickListener(v -> pickTime(false));

        // Confirm
        binding.btnConfirm.setOnClickListener(v -> confirmBooking());
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    private void bindCar(Car car) {
        String title = safe(car.getModel());
        if (car.getYear() > 0) title += " " + car.getYear();
        binding.tvCarTitle.setText(title);

        pricePerDay = car.getPricePerDay();
        binding.tvPricePerDay.setText(formatPrice(pricePerDay) + " ₪ / يوم");

        // أولاً نغلق الزر مؤقتاً حتى نتحقق من الحجوزات الفعلية
        binding.btnConfirm.setEnabled(false);
        binding.btnConfirm.setAlpha(0.6f);

        long now = System.currentTimeMillis();

        // ✅ مصدر الحقيقة الحقيقي
        viewModel.hasActiveBookingNow(car.getId(), now).observe(this, activeNow -> {
            boolean isBookedNow = activeNow != null && activeNow;

            if (isBookedNow) {
                binding.btnConfirm.setEnabled(false);
                binding.btnConfirm.setAlpha(0.6f);
                Snackbar.make(binding.getRoot(), "هذه السيارة محجوزة حالياً", Snackbar.LENGTH_LONG).show();
            } else {
                binding.btnConfirm.setEnabled(true);
                binding.btnConfirm.setAlpha(1f);
            }
        });
    }

    private void openRangePicker() {
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now())
                .build();

        MaterialDatePicker.Builder<Pair<Long, Long>> builder =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("اختر تاريخ الحجز")
                        .setCalendarConstraints(constraints);

        MaterialDatePicker<Pair<Long, Long>> picker = builder.build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null) return;

            Long s = selection.first;
            Long e = selection.second;

            if (s == null || e == null) {
                Snackbar.make(binding.getRoot(), "اختر تاريخ البداية والنهاية", Snackbar.LENGTH_LONG).show();
                return;
            }

            startDateOnly = normalizeToStartOfDay(s);
            endDateOnly = normalizeToStartOfDay(e);

            String from = DateFormat.format("yyyy/MM/dd", startDateOnly).toString();
            String to = DateFormat.format("yyyy/MM/dd", endDateOnly).toString();
            binding.tvDateRange.setText(from + "  -  " + to);

            Calendar today = Calendar.getInstance();
            Calendar selected = Calendar.getInstance();
            selected.setTimeInMillis(startDateOnly);

            boolean isToday =
                    today.get(Calendar.YEAR) == selected.get(Calendar.YEAR) &&
                            today.get(Calendar.DAY_OF_YEAR) == selected.get(Calendar.DAY_OF_YEAR);

            if (isToday) {
                Calendar now = Calendar.getInstance();
                pickupHour = now.get(Calendar.HOUR_OF_DAY);
                pickupMinute = (now.get(Calendar.MINUTE) / 5) * 5;

                Calendar later = (Calendar) now.clone();
                later.add(Calendar.HOUR_OF_DAY, 2);
                returnHour = later.get(Calendar.HOUR_OF_DAY);
                returnMinute = (later.get(Calendar.MINUTE) / 5) * 5;

                updateTimeUI();
            }

            recalcSummary();
        });

        picker.show(getSupportFragmentManager(), "range_picker");
    }

    private void pickTime(boolean isPickup) {
        int h = isPickup ? pickupHour : returnHour;
        int m = isPickup ? pickupMinute : returnMinute;

        android.app.TimePickerDialog dialog = new android.app.TimePickerDialog(
                this,
                (TimePicker view, int hourOfDay, int minute) -> {

                    if (isPickup && startDateOnly > 0) {
                        Calendar now = Calendar.getInstance();
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.setTimeInMillis(startDateOnly);

                        boolean isToday =
                                now.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                                        now.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR);

                        if (isToday) {
                            Calendar chosen = Calendar.getInstance();
                            chosen.set(Calendar.HOUR_OF_DAY, hourOfDay);
                            chosen.set(Calendar.MINUTE, minute);
                            chosen.set(Calendar.SECOND, 0);
                            chosen.set(Calendar.MILLISECOND, 0);

                            if (chosen.before(now)) {
                                Snackbar.make(binding.getRoot(),
                                        "لا يمكن اختيار وقت سابق عن الآن",
                                        Snackbar.LENGTH_LONG).show();
                                return;
                            }
                        }
                    }

                    if (isPickup) {
                        pickupHour = hourOfDay;
                        pickupMinute = minute;
                    } else {
                        returnHour = hourOfDay;
                        returnMinute = minute;
                    }

                    updateTimeUI();
                    recalcSummary();
                },
                h, m, false
        );

        dialog.show();
    }

    private void updateTimeUI() {
        binding.tvPickupTime.setText(formatTime12(pickupHour, pickupMinute));
        binding.tvReturnTime.setText(formatTime12(returnHour, returnMinute));
    }

    private String formatTime12(int hour24, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour24);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return DateFormat.format("hh:mm a", c).toString();
    }

    private void recalcSummary() {
        if (startDateOnly <= 0 || endDateOnly <= 0) {
            binding.tvDays.setText("—");
            binding.tvTotal.setText("—");
            return;
        }

        int days = calcDaysInclusive(startDateOnly, endDateOnly);
        binding.tvDays.setText(String.valueOf(days));

        double total = days * pricePerDay;
        binding.tvTotal.setText(formatPrice(total) + " ₪");
    }

    private void confirmBooking() {
        Log.d(TAG, "confirmBooking clicked");

        if (currentCar == null) {
            Snackbar.make(binding.getRoot(), "بيانات السيارة لم تُحمّل بعد", Snackbar.LENGTH_LONG).show();
            return;
        }

        if (startDateOnly <= 0 || endDateOnly <= 0) {
            Snackbar.make(binding.getRoot(), "اختر تاريخ الحجز أولاً", Snackbar.LENGTH_LONG).show();
            return;
        }

        if (startDateOnly == endDateOnly) {
            int pickup = pickupHour * 60 + pickupMinute;
            int ret = returnHour * 60 + returnMinute;
            if (ret <= pickup) {
                Snackbar.make(binding.getRoot(),
                        "وقت الإرجاع يجب أن يكون بعد وقت الاستلام",
                        Snackbar.LENGTH_LONG).show();
                return;
            }
        }

        long startMillis = startDateOnly
                + TimeUnit.HOURS.toMillis(pickupHour)
                + TimeUnit.MINUTES.toMillis(pickupMinute);

        long endMillis = endDateOnly
                + TimeUnit.HOURS.toMillis(returnHour)
                + TimeUnit.MINUTES.toMillis(returnMinute);

        if (endMillis <= startMillis) {
            Snackbar.make(binding.getRoot(),
                    "تأكد من التاريخ/الوقت (نهاية الحجز يجب أن تكون بعد البداية)",
                    Snackbar.LENGTH_LONG).show();
            return;
        }

        int days = calcDaysInclusive(startDateOnly, endDateOnly);
        double total = days * pricePerDay;

        Log.d(TAG, "start=" + startMillis + " end=" + endMillis + " days=" + days + " total=" + total);

        // observe once
        observeOnce(viewModel.hasBookingConflict(carId, startMillis, endMillis), conflict -> {
            Log.d(TAG, "conflict=" + conflict);

            if (conflict != null && conflict) {
                Snackbar.make(binding.getRoot(),
                        "عذرًا، يوجد حجز متعارض في نفس الفترة",
                        Snackbar.LENGTH_LONG).show();
                return;
            }

            long now = System.currentTimeMillis();

            Booking booking = new Booking(
                    userId,
                    carId,
                    startMillis,
                    endMillis,
                    total,
                    "CONFIRMED",
                    now,
                    now
            );

            binding.btnConfirm.setEnabled(false);
            binding.btnConfirm.setAlpha(0.6f);

            viewModel.insertBookingReturnIdAsync(booking, bookingId -> runOnUiThread(() -> {
                Log.d(TAG, "insertBookingReturnIdAsync -> bookingId=" + bookingId);

                // السيارة تصبح غير متاحة مباشرة
                viewModel.setCarAdminAvailability(carId, false);

                // جدولة تنبيهات الحجز
                scheduleBookingNotifications((int) bookingId, endMillis);

                Snackbar.make(binding.getRoot(), "تم الحجز بنجاح ✅", Snackbar.LENGTH_LONG).show();
                finish();
            }));
        });
    }

    private void scheduleBookingNotifications(int bookingId, long endMillis) {
        String carTitle = safe(currentCar.getModel());
        if (currentCar.getYear() > 0) carTitle += " " + currentCar.getYear();

        long oneHourBeforeEnd = endMillis - TimeUnit.HOURS.toMillis(1);

        // 1) تنبيه قبل انتهاء الحجز بساعة
        if (oneHourBeforeEnd > System.currentTimeMillis()) {
            scheduleAlarm(
                    bookingId * 10 + REQ_ONE_HOUR_BEFORE_OFFSET,
                    oneHourBeforeEnd,
                    "تنبيه انتهاء الحجز",
                    "تبقّى ساعة واحدة على انتهاء مدة استئجار " + carTitle
            );
        }

        // 2) تنبيه عند انتهاء مدة الاستئجار
        if (endMillis > System.currentTimeMillis()) {
            scheduleAlarm(
                    bookingId * 10 + REQ_END_TIME_OFFSET,
                    endMillis,
                    "انتهت مدة الاستئجار",
                    "انتهت مدة استئجار " + carTitle
            );
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private void scheduleAlarm(int requestCode, long triggerAtMillis, String title, String body) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(this, BookingNotificationReceiver.class);
        intent.putExtra(BookingNotificationReceiver.EXTRA_TITLE, title);
        intent.putExtra(BookingNotificationReceiver.EXTRA_BODY, body);
        intent.putExtra(BookingNotificationReceiver.EXTRA_NOTIF_ID, requestCode);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
            );
        } else {
            alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
            );
        }
    }

    private long normalizeToStartOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private int calcDaysInclusive(long startDay, long endDay) {
        long diff = endDay - startDay;
        long days = TimeUnit.MILLISECONDS.toDays(diff) + 1;
        if (days < 1) days = 1;
        return (int) days;
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String formatPrice(double p) {
        if (p == (long) p) return String.valueOf((long) p);
        return String.valueOf(p);
    }

    private <T> void observeOnce(androidx.lifecycle.LiveData<T> liveData, Observer<T> observer) {
        liveData.observe(this, new Observer<T>() {
            @Override
            public void onChanged(T t) {
                liveData.removeObserver(this);
                observer.onChanged(t);
            }
        });
    }
}