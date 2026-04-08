package com.example.mycar.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BookingNotificationReceiver extends BroadcastReceiver {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_BODY = "body";
    public static final String EXTRA_NOTIF_ID = "notif_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra(EXTRA_TITLE);
        String body = intent.getStringExtra(EXTRA_BODY);
        int id = intent.getIntExtra(EXTRA_NOTIF_ID, (int) System.currentTimeMillis());

        NotificationHelper.show(context, id,
                title == null ? "تنبيه الحجز" : title,
                body == null ? "" : body
        );
    }
}