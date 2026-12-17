package com.dottheme.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/** A 1x1 home screen widget that shows a dot icon and opens the chosen app. No launcher badge. */
public class DotWidget extends AppWidgetProvider {

    static final String ACTION_PINNED = "com.dottheme.app.PINNED";

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("widgets", Context.MODE_PRIVATE);
    }

    static void save(Context c, int id, String pkg, String label, String icon, String style) {
        prefs(c).edit()
                .putString(id + "_pkg", pkg).putString(id + "_label", label)
                .putString(id + "_icon", icon).putString(id + "_style", style).apply();
        render(c, AppWidgetManager.getInstance(c), id);
    }

    static void render(Context c, AppWidgetManager mgr, int id) {
        SharedPreferences p = prefs(c);
        String pkg = p.getString(id + "_pkg", null);
        String icon = p.getString(id + "_icon", "settings");
        String style = p.getString(id + "_style", "dark");
        String label = p.getString(id + "_label", "Dot icon");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.dot_widget);
        int res = c.getResources().getIdentifier("ic_" + icon + "_" + style, "drawable", c.getPackageName());
        if (res != 0) v.setImageViewResource(R.id.icon, res);
        v.setTextViewText(R.id.label, label);
        Intent open = pkg != null ? c.getPackageManager().getLaunchIntentForPackage(pkg) : null;
        if (open == null) open = new Intent(c, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        PendingIntent pi = PendingIntent.getActivity(c, id, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.root, pi);
        mgr.updateAppWidget(id, v);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) render(c, mgr, id);
    }

    @Override
    public void onDeleted(Context c, int[] ids) {
        SharedPreferences.Editor e = prefs(c).edit();
        for (int id : ids)
            for (String k : new String[]{"_pkg", "_label", "_icon", "_style"}) e.remove(id + k);
        e.apply();
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (ACTION_PINNED.equals(i.getAction())) {
            int id = i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                prefs(c).edit().remove("pending_at").apply();
                save(c, id, i.getStringExtra("pkg"), i.getStringExtra("label"),
                        i.getStringExtra("icon"), i.getStringExtra("style"));
            }
            return;
        }
        super.onReceive(c, i);
    }

    static ComponentName provider(Context c) {
        return new ComponentName(c, DotWidget.class);
    }
}
