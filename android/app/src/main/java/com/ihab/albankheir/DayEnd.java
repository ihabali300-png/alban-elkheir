package com.ihab.albankheir;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

/** 🌙 إشعار «قفل اليوم» كل يوم في المعاد اللي يختاره المستخدم (الافتراضي 11 بالليل). */
public class DayEnd extends BroadcastReceiver {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("kheir", Context.MODE_PRIVATE); }

    static void schedule(Context c) {
        SharedPreferences p = prefs(c);
        int h = p.getInt("h", 23), m = p.getInt("m", 0);
        Calendar t = Calendar.getInstance();
        t.set(Calendar.HOUR_OF_DAY, h); t.set(Calendar.MINUTE, m); t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0);
        if (t.getTimeInMillis() <= System.currentTimeMillis() + 1000) t.add(Calendar.DAY_OF_YEAR, 1);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(c, 23, new Intent(c, DayEnd.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (am == null) return;
        if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
        else am.set(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
    }

    @Override public void onReceive(Context c, Intent in) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel("dayend", "قفل اليوم", NotificationManager.IMPORTANCE_HIGH));
            Intent open = new Intent(c, MainActivity.class).putExtra("closeday", true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pi = PendingIntent.getActivity(c, 7, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, "dayend") : new Notification.Builder(c);
            b.setSmallIcon(android.R.drawable.ic_popup_reminder)
             .setContentTitle("🌙 قفل اليوم — ألبان الخير")
             .setContentText("فيه لبن متبقي؟ حدد الهالك واللي يترحّل لبكرة")
             .setAutoCancel(true).setContentIntent(pi);
            nm.notify(23, b.build());
        }
        schedule(c);
    }
}
