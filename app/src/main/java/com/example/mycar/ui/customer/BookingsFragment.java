package com.example.mycar.ui.customer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mycar.DetailsCarActivity;
import com.example.mycar.R;
import com.example.mycar.SessionManager;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.BookingWithCar;
import com.example.mycar.notifications.BookingNotificationReceiver;
import com.example.mycar.notifications.NotificationHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class BookingsFragment extends Fragment {

    private static final int REQ_ONE_HOUR_BEFORE_OFFSET = 1;
    private static final int REQ_END_TIME_OFFSET = 2;
    private static final int REQ_CANCEL_NOTIFICATION_OFFSET = 3;

    private AppViewModel viewModel;

    private TextInputEditText etSearch;
    private TabLayout tabLayout;
    private View progress;
    private View tvEmpty;
    private TextView tvAllCount, tvActiveCount, tvPastCount;
    private View cardAll, cardActive, cardPast;
    private androidx.recyclerview.widget.RecyclerView rvBookings;

    private MyBookingsAdapter adapter;

    private int userId = -1;

    private final List<BookingWithCar> allCache = new ArrayList<>();

    private String currentTab = "ALL";
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);

        bindViews(v);

        SessionManager sm = new SessionManager(requireContext());
        userId = sm.getUserId();
        if (userId == -1) {
            setLoading(false);
            showEmpty(true, "يجب تسجيل الدخول لعرض حجوزاتك");
            Snackbar.make(v, "يجب تسجيل الدخول لعرض حجوزاتك", Snackbar.LENGTH_LONG).show();
            return;
        }

        adapter = new MyBookingsAdapter();
        rvBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBookings.setAdapter(adapter);

        adapter.setListener(new MyBookingsAdapter.Listener() {
            @Override
            public void onOpenCar(int carId) {
                Intent i = new Intent(requireContext(), DetailsCarActivity.class);
                i.putExtra(DetailsCarActivity.EXTRA_CAR_ID, carId);
                startActivity(i);
            }

            @Override
            public void onCancelClick(BookingWithCar booking) {
                showCancelConfirmDialog(booking);
            }
        });

        setupTabs();
        setupCardsClicks();

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentQuery = (s == null) ? "" : s.toString().trim().toLowerCase();
                    applyFilters();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        setLoading(true);
        viewModel.getMyBookingsAll(userId).observe(getViewLifecycleOwner(), data -> {
            setLoading(false);
            allCache.clear();
            if (data != null) allCache.addAll(data);
            applyFilters();
        });
    }

    private void bindViews(@NonNull View v) {
        etSearch = v.findViewById(R.id.etSearch);
        tabLayout = v.findViewById(R.id.tabLayout);
        progress = v.findViewById(R.id.progress);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        rvBookings = v.findViewById(R.id.rvBookings);

        tvAllCount = v.findViewById(R.id.tvAllCount);
        tvActiveCount = v.findViewById(R.id.tvActiveCount);
        tvPastCount = v.findViewById(R.id.tvPastCount);

        cardAll = v.findViewById(R.id.cardAll);
        cardActive = v.findViewById(R.id.cardActive);
        cardPast = v.findViewById(R.id.cardPast);
    }

    private void setupCardsClicks() {
        if (cardAll != null) cardAll.setOnClickListener(x -> selectTabAndApply(0));
        if (cardActive != null) cardActive.setOnClickListener(x -> selectTabAndApply(1));
        if (cardPast != null) cardPast.setOnClickListener(x -> selectTabAndApply(2));
    }

    private void selectTabAndApply(int tabIndex) {
        if (tabLayout != null && tabLayout.getTabAt(tabIndex) != null) {
            tabLayout.selectTab(tabLayout.getTabAt(tabIndex));
        } else {
            if (tabIndex == 0) currentTab = "ALL";
            else if (tabIndex == 1) currentTab = "ACTIVE";
            else currentTab = "PAST";
            applyFilters();
        }
    }

    private void setupTabs() {
        if (tabLayout == null) return;

        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("الكل"), true);
        tabLayout.addTab(tabLayout.newTab().setText("الحالية"));
        tabLayout.addTab(tabLayout.newTab().setText("السابقة"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 0) currentTab = "ALL";
                else if (pos == 1) currentTab = "ACTIVE";
                else currentTab = "PAST";
                applyFilters();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void applyFilters() {
        long now = System.currentTimeMillis();

        int allCount = allCache.size();
        int activeCount = 0;
        int pastCount = 0;

        ArrayList<BookingWithCar> out = new ArrayList<>();

        for (BookingWithCar b : allCache) {
            boolean cancelled = "CANCELLED".equalsIgnoreCase(safe(b.status));
            boolean active = !cancelled && now >= b.startDate && now < b.endDate;
            boolean past = cancelled || now >= b.endDate;

            if (active) activeCount++;
            if (past) pastCount++;

            boolean okTab;
            if ("ALL".equals(currentTab)) okTab = true;
            else if ("ACTIVE".equals(currentTab)) okTab = active;
            else okTab = past;

            if (!okTab) continue;

            String name = safe(b.carName).toLowerCase();
            String model = safe(b.carModel).toLowerCase();
            boolean okSearch = currentQuery.isEmpty()
                    || name.contains(currentQuery)
                    || model.contains(currentQuery);

            if (okSearch) out.add(b);
        }

        if (tvAllCount != null) tvAllCount.setText(String.valueOf(allCount));
        if (tvActiveCount != null) tvActiveCount.setText(String.valueOf(activeCount));
        if (tvPastCount != null) tvPastCount.setText(String.valueOf(pastCount));

        adapter.submit(out);

        if (out.isEmpty()) {
            String msg;
            if ("ACTIVE".equals(currentTab)) msg = "لا يوجد حجوزات حالية";
            else if ("PAST".equals(currentTab)) msg = "لا يوجد حجوزات سابقة";
            else msg = "لا يوجد حجوزات حالياً";
            showEmpty(true, msg);
        } else {
            showEmpty(false, null);
        }
    }

    private void setLoading(boolean loading) {
        if (progress != null) progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (rvBookings != null) rvBookings.setVisibility(loading ? View.GONE : View.VISIBLE);
        if (tvEmpty != null) tvEmpty.setVisibility(View.GONE);
    }

    private void showEmpty(boolean show, String text) {
        if (tvEmpty != null) {
            tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show && tvEmpty instanceof TextView && text != null) {
                ((TextView) tvEmpty).setText(text);
            }
        }
        if (rvBookings != null) rvBookings.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showCancelConfirmDialog(BookingWithCar b) {
        String carTitle = safe(b.carModel);
        if (b.carYear > 0) carTitle += " " + b.carYear;

        String msg =
                "هل تريد إلغاء هذا الحجز؟\n\n" +
                        "🚗 " + carTitle + "\n" +
                        "🕒 من: " + formatDateTime(b.startDate) + "\n" +
                        "🕒 إلى: " + formatDateTime(b.endDate) + "\n" +
                        "💰 الإجمالي: " + formatPrice(b.total) + " ₪\n\n" +
                        "لن تتمكن من التراجع بعد التأكيد.";

        String finalCarTitle = carTitle;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("تأكيد الإلغاء")
                .setMessage(msg)
                .setNegativeButton("رجوع", (d, w) -> d.dismiss())
                .setPositiveButton("إلغاء الحجز", (d, w) -> {

                    cancelBookingNotifications(b.bookingId);

                    viewModel.cancelBooking(b.bookingId);


                    NotificationHelper.show(
                            requireContext(),
                            b.bookingId * 10 + REQ_CANCEL_NOTIFICATION_OFFSET,
                            "تم إلغاء الحجز",
                            "تم إلغاء الحجز بنجاح للسيارة: " + finalCarTitle
                    );

                    Snackbar.make(requireView(), "تم إلغاء الحجز ✅", Snackbar.LENGTH_LONG).show();
                    d.dismiss();
                })
                .show();
    }

    private void cancelBookingNotifications(int bookingId) {
        cancelAlarm(bookingId * 10 + REQ_ONE_HOUR_BEFORE_OFFSET);
        cancelAlarm(bookingId * 10 + REQ_END_TIME_OFFSET);
    }

    private void cancelAlarm(int requestCode) {
        AlarmManager alarmManager = (AlarmManager) requireContext().getSystemService(android.content.Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(requireContext(), BookingNotificationReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.cancel(pendingIntent);
    }

    private String formatDateTime(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return DateFormat.format("yyyy/MM/dd  hh:mm a", c).toString();
    }

    private String safe(String s) { return s == null ? "" : s; }

    private String formatPrice(double p) {
        if (p == (long) p) return String.valueOf((long) p);
        return String.valueOf(p);
    }
}