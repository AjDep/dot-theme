package com.dottheme.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

public class SearchWidget extends AppWidgetProvider {
    static final String GOOGLE = "com.google.android.googlequicksearchbox";

    static Intent pick(Context c, Intent want, Intent fallback) {
        return c.getPackageManager().resolveActivity(want, 0) != null ? want : fallback;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        boolean g = c.getPackageManager().getLaunchIntentForPackage(GOOGLE) != null;
        Intent search = g ? new Intent("android.search.action.GLOBAL_SEARCH").setPackage(GOOGLE)
                : new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"));
        Intent voice = g ? new Intent("android.intent.action.VOICE_ASSIST").setPackage(GOOGLE)
                : new Intent(Intent.ACTION_VOICE_COMMAND);
        Intent lens = g ? new Intent(Intent.ACTION_VIEW, Uri.parse("googleapp://lens")).setPackage(GOOGLE)
                : new Intent("android.media.action.STILL_IMAGE_CAMERA");
        search = pick(c, search, new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")));
        voice = pick(c, voice, new Intent(Intent.ACTION_VOICE_COMMAND));
        lens = pick(c, lens, new Intent("android.media.action.STILL_IMAGE_CAMERA"));
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_search);
        v.setImageViewBitmap(R.id.label, Store.textBmp(c, "SEARCH", 18, Store.INK));
        v.setOnClickPendingIntent(R.id.search, Store.activity(c, search, 130));
        v.setOnClickPendingIntent(R.id.mic, Store.activity(c, voice, 131));
        v.setOnClickPendingIntent(R.id.lens, Store.activity(c, lens, 132));
        for (int id : ids) m.updateAppWidget(id, v);
    }
}
