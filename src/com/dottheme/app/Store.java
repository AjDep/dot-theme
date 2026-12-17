package com.dottheme.app;

import android.app.AppOpsManager;
import android.app.PendingIntent;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Process;

import org.json.JSONArray;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Saved settings for the dot widgets, plus small drawing helpers. */
final class Store {
    static final int RED = 0xFFD71921, DIMDOT = 0x40F0F0EE, INK = 0xFFF0F0EE;

    static SharedPreferences p(Context c) {
        return c.getSharedPreferences("dot", Context.MODE_PRIVATE);
    }

    // ---------- tasks
    static List<String> tasks(Context c) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p(c).getString("tasks", "[]"));
            for (int i = 0; i < a.length(); i++) out.add(a.getString(i));
        } catch (Exception ignored) { }
        return out;
    }

    static void saveTasks(Context c, List<String> t) {
        JSONArray a = new JSONArray();
        for (String s : t) a.put(s);
        p(c).edit().putString("tasks", a.toString()).apply();
        refresh(c, TasksWidget.class);
    }

    // ---------- money
    static String money(Context c, double v) {
        NumberFormat f = NumberFormat.getNumberInstance(Locale.US);
        f.setMaximumFractionDigits(0);
        return p(c).getString("goal_cur", "LKR") + " " + f.format(v);
    }

    // ---------- refresh any widget class
    static void refresh(Context c, Class<?> cls) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, cls));
        Intent i = new Intent(c, cls).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        c.sendBroadcast(i);
    }

    static void refreshAll(Context c) {
        for (Class<?> k : new Class<?>[]{ClockWidget.class, GoalWidget.class, ScreenWidget.class, TasksWidget.class, PlacesWidget.class, DeviceWidget.class, SearchWidget.class})
            refresh(c, k);
    }

    static PendingIntent openApp(Context c, String tab, int code) {
        Intent i = new Intent(c, MainActivity.class).putExtra("tab", tab)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, code, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static PendingIntent activity(Context c, Intent i, int code) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, code, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    // ---------- a row of dots: filled share in red, rest dim
    static Bitmap dotBar(Context c, int n, float share, int[] colors, float[] shares) {
        float d = c.getResources().getDisplayMetrics().density;
        int h = Math.round(12 * d), gap = Math.round(5 * d);
        int w = n * h + (n - 1) * gap;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < n; i++) {
            float pos = (i + 0.5f) / n;
            int col = DIMDOT;
            if (shares != null) {
                float acc = 0;
                for (int k = 0; k < shares.length; k++) {
                    acc += shares[k];
                    if (pos <= acc) { col = colors[k]; break; }
                }
            } else if (pos <= share) col = RED;
            pt.setColor(col);
            float cx = i * (h + gap) + h / 2f;
            cv.drawCircle(cx, h / 2f, h * 0.42f, pt);
        }
        return b;
    }

    // ---------- screen time
    static boolean hasUsage(Context c) {
        AppOpsManager ops = c.getSystemService(AppOpsManager.class);
        int mode = ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), c.getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    /** Today's screen time from midnight, built from foreground events like Digital Wellbeing.
     *  Returns [totalMs, then String[]{label, ms} for the top 3]. */
    static Object[] usageToday(Context c) {
        UsageStatsManager u = c.getSystemService(UsageStatsManager.class);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis(), now = System.currentTimeMillis();
        android.app.usage.UsageEvents ev = u.queryEvents(start, now);
        android.app.usage.UsageEvents.Event e = new android.app.usage.UsageEvents.Event();
        Map<String, Set<String>> open = new java.util.HashMap<>();
        Map<String, Long> since = new java.util.HashMap<>();
        Map<String, Long> sum = new java.util.HashMap<>();
        Set<String> seen = new HashSet<>();
        while (ev.hasNextEvent()) {
            ev.getNextEvent(e);
            int t = e.getEventType();
            String pkg = e.getPackageName(), cls = e.getClassName();
            long ts = e.getTimeStamp();
            if (t == 1) { // resumed
                Set<String> o = open.get(pkg);
                if (o == null) { o = new HashSet<>(); open.put(pkg, o); }
                if (o.isEmpty()) since.put(pkg, ts);
                o.add(String.valueOf(cls));
                seen.add(pkg);
            } else if (t == 2 || t == 23) { // paused or stopped
                Set<String> o = open.get(pkg);
                if (o == null || o.isEmpty()) {
                    // in the foreground since before midnight
                    if (!seen.contains(pkg) && t == 2) sum.put(pkg, (sum.containsKey(pkg) ? sum.get(pkg) : 0L) + (ts - start));
                    seen.add(pkg);
                    continue;
                }
                o.remove(String.valueOf(cls));
                if (o.isEmpty()) {
                    long d = ts - since.get(pkg);
                    sum.put(pkg, (sum.containsKey(pkg) ? sum.get(pkg) : 0L) + Math.max(0, d));
                }
            }
        }
        for (Map.Entry<String, Set<String>> o : open.entrySet())
            if (!o.getValue().isEmpty()) {
                String pkg = o.getKey();
                sum.put(pkg, (sum.containsKey(pkg) ? sum.get(pkg) : 0L) + (now - since.get(pkg)));
            }
        PackageManager pm = c.getPackageManager();
        Set<String> skip = new HashSet<>();
        skip.add(c.getPackageName());
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0))
            skip.add(r.activityInfo.packageName);
        List<String[]> rows = new ArrayList<>();
        long total = 0;
        for (Map.Entry<String, Long> m : sum.entrySet()) {
            long t = m.getValue();
            if (t < 1000 || skip.contains(m.getKey()) || m.getKey().equals("com.android.systemui")) continue;
            total += t;
            String label;
            try {
                label = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(m.getKey(), 0)));
            } catch (Exception ex) {
                label = m.getKey();
            }
            rows.add(new String[]{label, String.valueOf(t)});
        }
        rows.sort((a, b) -> Long.compare(Long.parseLong(b[1]), Long.parseLong(a[1])));
        Object[] out = new Object[1 + Math.min(3, rows.size())];
        out[0] = total;
        for (int i = 1; i < out.length; i++) out[i] = rows.get(i - 1);
        return out;
    }

    // ---------- dotted text as a picture, since home screens ignore app fonts in widgets
    static android.graphics.Typeface dot;

    static Bitmap textBmp(Context c, String text, float sp, int color) {
        if (dot == null) {
            try {
                dot = android.graphics.Typeface.createFromAsset(c.getAssets(), "fonts/doto.ttf");
            } catch (Exception e) {
                dot = android.graphics.Typeface.MONOSPACE;
            }
        }
        float px = sp * c.getResources().getDisplayMetrics().scaledDensity;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(dot);
        p.setTextSize(px);
        p.setColor(color);
        Paint.FontMetrics fm = p.getFontMetrics();
        int w = Math.max(1, (int) Math.ceil(p.measureText(text)) + 2);
        int h = Math.max(1, (int) Math.ceil(fm.descent - fm.ascent));
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        new Canvas(b).drawText(text, 1, -fm.ascent, p);
        return b;
    }

    static String hm(long ms) {
        long m = ms / 60000, h = m / 60;
        return h > 0 ? h + "h " + (m % 60) + "m" : m + "m";
    }
}
