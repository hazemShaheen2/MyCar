package com.example.mycar;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.mycar.database.AppDatabase;
import com.example.mycar.database.BookingDao;
import com.example.mycar.database.CarDao;

public class BookingAutoReleaseWorker extends Worker {

    public static final String KEY_CAR_ID = "car_id";

    public BookingAutoReleaseWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        int carId = getInputData().getInt(KEY_CAR_ID, -1);
        if (carId == -1) return Result.failure();

        long now = System.currentTimeMillis();

        try {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            BookingDao bookingDao = db.bookingDao();
            CarDao carDao = db.carDao();


            int activeCount = bookingDao.hasActiveBookingNow(carId, now);

            Log.d("AUTO_RELEASE", "carId=" + carId + " now=" + now + " activeCount=" + activeCount);

            if (activeCount == 0) {
                carDao.updateAvailability(carId, true);
                Log.d("AUTO_RELEASE", "✅ Car available again: " + carId);
            } else {
                Log.d("AUTO_RELEASE", "⏳ Still has active booking: " + carId);
            }

            return Result.success();

        } catch (Exception e) {
            Log.e("AUTO_RELEASE", "Worker error", e);

            return Result.retry();
        }
    }
}