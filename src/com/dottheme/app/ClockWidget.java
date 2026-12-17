package com.dottheme.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.AlarmClock;
import android.text.format.DateFormat;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

/** Dotted clock drawn as a picture each minute, since home screens ignore app fonts in widgets. */
public class ClockWidget extends AppWidgetProvider {
    static final String TICK = "com.dottheme.app.CLOCK_TICK";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        draw(c, m, ids);
        schedule(c);
    }

    static void draw(Context c, AppWidgetManager m, int[] ids) {
        Calendar now = Calendar.getInstance();
        String time = DateFormat.format(DateFormat.is24HourFormat(c) ? "HH:mm" : "hh:mm", now).toString();
        String date = DateFormat.format("EEE, d MMM", now).toString().toUpperCase(Locale.getDefault());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_clock);
        v.setImageViewBitmap(R.id.time, Store.textBmp(c, time, 84, Store.INK));
        v.setImageViewBitmap(R.id.date, Store.textBmp(c, date, 22, Store.INK));
        v.setOnClickPendingIntent(R.id.root, Store.activity(c, new Intent(AlarmClock.ACTION_SHOW_ALARMS), 100));
        for (int id : ids) m.updateAppWidget(id, v);
    }

    static PendingIntent tick(Context c) {
        return PendingIntent.getBroadcast(c, 300, new Intent(c, ClockWidget.class).setAction(TICK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void schedule(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        Calendar next = Calendar.getInstance();
        next.add(Calendar.MINUTE, 1);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        try {
            if (android.os.Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())
                am.setWindow(AlarmManager.RTC, next.getTimeInMillis(), 5000, tick(c));
            else am.setExact(AlarmManager.RTC, next.getTimeInMillis(), tick(c));
        } catch (Exception e) {
            am.set(AlarmManager.RTC, next.getTimeInMillis(), tick(c));
        }
    }

    @Override
    public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (TICK.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)
                || Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            int[] ids = m.getAppWidgetIds(new ComponentName(c, ClockWidget.class));
            if (ids.length > 0) {
                draw(c, m, ids);
                schedule(c);
            }
            return;
        }
        super.onReceive(c, i);
    }

    @Override
    public void onDisabled(Context c) {
        c.getSystemService(AlarmManager.class).cancel(tick(c));
    }
}
