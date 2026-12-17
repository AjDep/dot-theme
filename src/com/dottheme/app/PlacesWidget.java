package com.dottheme.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

public class PlacesWidget extends AppWidgetProvider {
    static Intent maps(Uri u) {
        Intent i = new Intent(Intent.ACTION_VIEW, u);
        i.setPackage("com.google.android.apps.maps");
        return i;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        String home = Store.p(c).getString("home", ""), work = Store.p(c).getString("work", "");
        boolean hasMaps = c.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.maps") != null;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_places);
        Intent search = hasMaps ? c.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.maps")
                : new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="));
        v.setOnClickPendingIntent(R.id.search, Store.activity(c, search, 110));
        v.setImageViewBitmap(R.id.homeImg, Store.textBmp(c, "HOME", 20, Store.INK));
        v.setImageViewBitmap(R.id.workImg, Store.textBmp(c, "WORK", 20, Store.INK));
        v.setTextViewText(R.id.homeSub, home.isEmpty() ? "Tap to set" : "Go");
        v.setTextViewText(R.id.workSub, work.isEmpty() ? "Tap to set" : "Go");
        v.setOnClickPendingIntent(R.id.home, home.isEmpty() ? Store.openApp(c, "places", 111)
                : Store.activity(c, nav(home, hasMaps), 112));
        v.setOnClickPendingIntent(R.id.work, work.isEmpty() ? Store.openApp(c, "places", 113)
                : Store.activity(c, nav(work, hasMaps), 114));
        for (int id : ids) m.updateAppWidget(id, v);
    }

    static Intent nav(String place, boolean hasMaps) {
        Uri u = Uri.parse("google.navigation:q=" + Uri.encode(place));
        return hasMaps ? maps(u) : new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(place)));
    }
}
