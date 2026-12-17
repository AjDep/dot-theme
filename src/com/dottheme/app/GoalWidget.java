package com.dottheme.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class GoalWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        SharedPreferences p = Store.p(c);
        String name = p.getString("goal_name", "Savings goal");
        double target = Double.longBitsToDouble(p.getLong("goal_target", Double.doubleToLongBits(0)));
        double saved = Double.longBitsToDouble(p.getLong("goal_saved", Double.doubleToLongBits(0)));
        float share = target > 0 ? (float) Math.min(1, saved / target) : 0;
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_goal);
            v.setTextViewText(R.id.name, name);
            if (target > 0) {
                v.setImageViewBitmap(R.id.pct, Store.textBmp(c, (share > 0 && share < 0.01f ? "<1" : String.valueOf(Math.round(share * 100))) + "%", 20, Store.RED));
                v.setImageViewBitmap(R.id.saved, Store.textBmp(c, Store.money(c, saved), 26, Store.INK));
                v.setTextViewText(R.id.left, Store.money(c, Math.max(0, target - saved)) + " to go of " + Store.money(c, target));
            } else {
                v.setImageViewBitmap(R.id.pct, Store.textBmp(c, " ", 20, Store.RED));
                v.setImageViewBitmap(R.id.saved, Store.textBmp(c, "SET A GOAL", 26, Store.INK));
                v.setTextViewText(R.id.left, "Tap to set your goal in Dot Theme");
            }
            v.setImageViewBitmap(R.id.bar, Store.dotBar(c, 20, share, null, null));
            v.setOnClickPendingIntent(R.id.root, Store.openApp(c, "goal", 101));
            m.updateAppWidget(id, v);
        }
    }
}
