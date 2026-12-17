package com.dottheme.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class ScreenWidget extends AppWidgetProvider {
    static final int[] COLS = {0xFFD71921, 0xFFF0F0EE, 0xFF8E9A94};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_screen);
        if (!Store.hasUsage(c)) {
            v.setImageViewBitmap(R.id.total, Store.textBmp(c, "--", 34, Store.INK));
            v.setTextViewText(R.id.apps, "Tap to allow screen time access");
            v.setImageViewBitmap(R.id.bar, Store.dotBar(c, 16, 0, null, null));
            v.setOnClickPendingIntent(R.id.root, Store.openApp(c, "screen", 102));
        } else {
            Object[] u = Store.usageToday(c);
            long total = (Long) u[0];
            StringBuilder sb = new StringBuilder();
            float[] shares = new float[u.length - 1];
            for (int i = 1; i < u.length; i++) {
                String[] r = (String[]) u[i];
                long t = Long.parseLong(r[1]);
                shares[i - 1] = total > 0 ? (float) t / total : 0;
                if (sb.length() > 0) sb.append('\n');
                sb.append(i == 1 ? "● " : i == 2 ? "○ " : "· ").append(r[0]).append("  ").append(Store.hm(t));
            }
            v.setImageViewBitmap(R.id.total, Store.textBmp(c, Store.hm(total).toUpperCase(), 34, Store.INK));
            v.setTextViewText(R.id.apps, sb.length() > 0 ? sb.toString() : "No use yet today");
            v.setImageViewBitmap(R.id.bar, Store.dotBar(c, 16, 0, COLS, shares));
            // tap refreshes the numbers
            Intent r = new Intent(c, ScreenWidget.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            v.setOnClickPendingIntent(R.id.root, PendingIntent.getBroadcast(c, 103, r,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        }
        for (int id : ids) m.updateAppWidget(id, v);
    }
}
