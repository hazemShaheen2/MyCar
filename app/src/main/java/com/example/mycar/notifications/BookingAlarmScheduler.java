package com.example.mycar.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class BookingAlarmScheduler {


    public static final int TYPE_ONE_HOUR_BEFORE = 1;
    public static final int TYPE_END_TIME = 2;

    public static void schedule(Context context, int bookingId, long triggerAtMillis, int type,
                                String title, String body) {

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        int requestCode = makeRequestCode(bookingId, type);

        Intent i = new Intent(context, BookingNotificationReceiver.class);
        i.putExtra(BookingNotificationReceiver.EXTRA_TITLE, title);
        i.putExtra(BookingNotificationReceiver.EXTRA_BODY, body);
        i.putExtra(BookingNotificationReceiver.EXTRA_NOTIF_ID, requestCode);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );


        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
    }

    public static void cancel(Context context, int bookingId) {
        cancelType(context, bookingId, TYPE_ONE_HOUR_BEFORE);
        cancelType(context, bookingId, TYPE_END_TIME);
    }

    private static void cancelType(Context context, int bookingId, int type) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        int requestCode = makeRequestCode(bookingId, type);

        Intent i = new Intent(context, BookingNotificationReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        am.cancel(pi);
    }

    private static int makeRequestCode(int bookingId, int type) {

        return bookingId * 10 + type;
    }
}