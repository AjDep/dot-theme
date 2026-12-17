package com.dottheme.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

public class TasksWidget extends AppWidgetProvider {
    static final String DONE = "com.dottheme.app.TASK_DONE";
    static final int[] ROWS = {R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5};
    static final int[] TEXTS = {R.id.task0, R.id.task1, R.id.task2, R.id.task3, R.id.task4, R.id.task5};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        List<String> t = Store.tasks(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_tasks);
        v.setImageViewBitmap(R.id.titleImg, Store.textBmp(c, "TASKS", 22, Store.INK));
        v.setViewVisibility(R.id.empty, t.isEmpty() ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.list, t.isEmpty() ? View.GONE : View.VISIBLE);
        for (int i = 0; i < ROWS.length; i++) {
            if (i < t.size()) {
                v.setViewVisibility(ROWS[i], View.VISIBLE);
                v.setTextViewText(TEXTS[i], t.get(i));
                Intent done = new Intent(c, TasksWidget.class).setAction(DONE).putExtra("text", t.get(i));
                v.setOnClickPendingIntent(ROWS[i], PendingIntent.getBroadcast(c, 200 + i, done,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
            } else v.setViewVisibility(ROWS[i], View.GONE);
        }
        v.setOnClickPendingIntent(R.id.add, Store.openApp(c, "addtask", 104));
        v.setOnClickPendingIntent(R.id.empty, Store.openApp(c, "addtask", 105));
        v.setOnClickPendingIntent(R.id.title, Store.openApp(c, "tasks", 106));
        for (int id : ids) m.updateAppWidget(id, v);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (DONE.equals(i.getAction())) {
            List<String> t = Store.tasks(c);
            t.remove(i.getStringExtra("text"));
            Store.saveTasks(c, t);
            return;
        }
        super.onReceive(c, i);
    }
}
