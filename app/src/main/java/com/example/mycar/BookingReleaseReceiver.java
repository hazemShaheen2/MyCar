package com.example.mycar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.mycar.database.AppDatabase;

public class BookingReleaseReceiver extends BroadcastReceiver {

    public static final String EXTRA_CAR_ID = "extra_car_id_release";

    @Override
    public void onReceive(Context context, Intent intent) {


        int carId = intent.getIntExtra(BookingReleaseReceiver.EXTRA_CAR_ID, -1);
        if (carId == -1) {
            Log.e("RELEASE_ALARM", "carId = -1 (missing extra)");
            return;
        }

        long now = System.currentTimeMillis();

        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());

                int active = db.bookingDao().hasActiveBookingNow(carId, now);
                if (active == 0) {
                    db.carDao().updateAvailability(carId, true);
                    Log.d("RELEASE_ALARM", "Car available again: " + carId);
                } else {
                    Log.d("RELEASE_ALARM", "Still active booking for car: " + carId);
                }
            } catch (Exception e) {
                Log.e("RELEASE_ALARM", "Error", e);
            }
        }).start();
    }
}