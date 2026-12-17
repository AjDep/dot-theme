package com.dottheme.app;

import android.app.ActivityManager;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.widget.RemoteViews;

import java.util.Locale;

public class DeviceWidget extends AppWidgetProvider {
    static String gb(double bytes) {
        return String.format(Locale.US, "%.1f", bytes / 1e9);
    }

    /** Round a raw size up to the marketed size (64, 128 GB...). */
    static double marketed(double bytes) {
        double gb = bytes / 1e9, s = 1;
        while (s < gb) s *= 2;
        return s * 1e9;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        double total = marketed(fs.getTotalBytes()), used = total - fs.getAvailableBytes();
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        c.getSystemService(ActivityManager.class).getMemoryInfo(mi);
        double memTotal = Math.ceil(mi.totalMem / 1e9) * 1e9, memUsed = mi.totalMem - mi.availMem;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_device);
        v.setImageViewBitmap(R.id.stoBar, Store.dotBar(c, 9, (float) (used / total), null, null));
        v.setImageViewBitmap(R.id.memBar, Store.dotBar(c, 9, (float) (memUsed / memTotal), null, null));
        v.setImageViewBitmap(R.id.stoTxt, Store.textBmp(c, gb(used) + "/" + Math.round(total / 1e9) + "GB", 18, Store.INK));
        v.setImageViewBitmap(R.id.memTxt, Store.textBmp(c, gb(memUsed) + "/" + Math.round(memTotal / 1e9) + "GB", 18, Store.INK));
        Intent care = c.getPackageManager().getLaunchIntentForPackage("com.samsung.android.lool");
        if (care == null) care = new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
        v.setOnClickPendingIntent(R.id.root, Store.activity(c, care, 120));
        v.setOnClickPendingIntent(R.id.clean, Store.activity(c, care, 121));
        for (int id : ids) m.updateAppWidget(id, v);
    }
}
