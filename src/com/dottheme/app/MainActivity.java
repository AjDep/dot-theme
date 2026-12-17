package com.dottheme.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.WallpaperManager;
import android.appwidget.AppWidgetManager;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    static final int BG = 0xFF141517, CARD = 0xFF1F2023, INK = 0xFFEFEFEC, DIM = 0xFF9A9DA2, RED = 0xFFD71921;

    static final String[] ICONS = {"phone", "messages", "camera", "gallery", "browser", "mail", "maps", "music",
            "streaming", "video", "chat", "social", "facebook", "telegram", "snapchat", "x", "netflix", "notes", "files",
            "calendar", "clock", "calculator", "contacts", "weather", "torch", "store", "shop", "bank", "claude", "settings"};

    // keyword -> icon, checked in order against package name and app label
    static final String[][] HINTS = {
            {"whatsapp", "chat"}, {"telegram", "telegram"}, {"signal", "chat"}, {"messenger", "chat"}, {"discord", "chat"},
            {"instagram", "social"}, {"facebook", "facebook"}, {"snapchat", "snapchat"}, {"twitter", "x"},
            {"threads", "social"}, {"linkedin", "social"}, {"reddit", "social"}, {"pinterest", "social"},
            {"netflix", "netflix"}, {"anthropic", "claude"}, {"claude", "claude"},
            {"bank", "bank"}, {"wallet", "bank"}, {"pay", "bank"}, {"upi", "bank"}, {"frimi", "bank"}, {"genie", "bank"},
            {"spotify", "streaming"}, {"gaana", "streaming"}, {"saavn", "streaming"}, {"wynk", "streaming"}, {"podcast", "streaming"},
            {"youtube", "video"}, {"netflix", "video"}, {"hotstar", "video"}, {"primevideo", "video"}, {"video", "video"}, {"mxtech", "video"},
            {"dialer", "phone"}, {"incallui", "phone"}, {"phone", "phone"},
            {"contacts", "contacts"},
            {"messag", "messages"}, {"mms", "messages"}, {"sms", "messages"},
            {"camera", "camera"},
            {"gallery", "gallery"}, {"photos", "gallery"},
            {"chrome", "browser"}, {"browser", "browser"}, {"internet", "browser"}, {"firefox", "browser"}, {"opera", "browser"}, {"edge", "browser"},
            {"gmail", "mail"}, {"email", "mail"}, {"outlook", "mail"}, {"mail", "mail"},
            {"maps", "maps"}, {"uber", "maps"}, {"ola", "maps"},
            {"music", "music"}, {"radio", "music"},
            {"keep", "notes"}, {"notes", "notes"}, {"memo", "notes"},
            {"myfiles", "files"}, {"files", "files"}, {"drive", "files"}, {"docs", "files"},
            {"calendar", "calendar"}, {"clock", "clock"}, {"alarm", "clock"}, {"calculator", "calculator"},
            {"weather", "weather"}, {"torch", "torch"}, {"flashlight", "torch"},
            {"vending", "store"}, {"store", "store"}, {"amazon", "shop"}, {"flipkart", "shop"}, {"myntra", "shop"}, {"meesho", "shop"}, {"daraz", "shop"}, {"temu", "shop"}, {"aliexpress", "shop"}, {"shop", "shop"},
            {"settings", "settings"},
    };

    static final String[][] WALLS = {{"01-dark-moon", "Dark moon"}, {"02-light-orbit", "Light orbit"},
            {"03-sage-mist", "Sage mist"}, {"04-red-wave", "Red wave"}};

    Typeface dot;
    int configId = AppWidgetManager.INVALID_APPWIDGET_ID;
    String style = "dark";
    final List<App> apps = new ArrayList<>();
    AppAdapter adapter;
    FrameLayout content;
    TextView tabIcons, tabWalls, tabWidgets;
    final List<TextView> styleChips = new ArrayList<>();
    final Handler main = new Handler(Looper.getMainLooper());

    static class App {
        String label, pkg, hint;
        Drawable icon;
    }

    int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    GradientDrawable round(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    TextView text(String s, float sp, int color, boolean dotted) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (dotted) t.setTypeface(dot);
        return t;
    }

    TextView pill(String s) {
        TextView t = text(s, 15, INK, false);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(44));
        t.setPadding(dp(18), 0, dp(18), 0);
        return t;
    }

    void setPillOn(TextView t, boolean on) {
        t.setBackground(round(on ? INK : CARD, 22));
        t.setTextColor(on ? BG : INK);
    }

    int iconRes(String name, String st) {
        return getResources().getIdentifier("ic_" + name + "_" + st, "drawable", getPackageName());
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (AppWidgetManager.ACTION_APPWIDGET_CONFIGURE.equals(getIntent().getAction())) {
            configId = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            setResult(RESULT_CANCELED, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, configId));
            android.content.SharedPreferences p = DotWidget.prefs(this);
            if (System.currentTimeMillis() - p.getLong("pending_at", 0) < 60000) {
                // The launcher asked to configure a widget we just pinned: reuse that choice.
                DotWidget.save(this, configId, p.getString("pending_pkg", null), p.getString("pending_label", ""),
                        p.getString("pending_icon", "settings"), p.getString("pending_style", "dark"));
                p.edit().remove("pending_at").apply();
                setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, configId));
                finish();
                return;
            }
        }
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        try {
            dot = Typeface.createFromAsset(getAssets(), "fonts/doto.ttf");
        } catch (Exception e) {
            dot = Typeface.MONOSPACE;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(28), dp(16), 0);

        root.addView(text("DOT THEME", 40, INK, true));
        TextView sub = text("Round dotted icons and wallpapers for your home screen.", 15, DIM, false);
        sub.setPadding(0, dp(2), 0, dp(14));
        root.addView(sub);

        LinearLayout tabs = new LinearLayout(this);
        tabIcons = pill("Icons");
        tabWidgets = pill("Widgets");
        tabWalls = pill("Walls");
        for (TextView t : new TextView[]{tabIcons, tabWidgets, tabWalls}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            if (t != tabWalls) lp.setMargins(0, 0, dp(8), 0);
            tabs.addView(t, lp);
        }
        root.addView(tabs);

        content = new FrameLayout(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        cp.setMargins(0, dp(14), 0, 0);
        root.addView(content, cp);
        setContentView(root);

        if (configId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            tabs.setVisibility(View.GONE);
            sub.setText("Pick the app this widget opens.");
        }
        tabIcons.setOnClickListener(v -> showIcons());
        tabWalls.setOnClickListener(v -> showWalls());
        tabWidgets.setOnClickListener(v -> showWidgets(null));
        loadApps();
        route(getIntent());
    }

    // ---------------------------------------------------------------- icons

    void showIcons() {
        setPillOn(tabIcons, true);
        setPillOn(tabWalls, false);
        setPillOn(tabWidgets, false);
        content.removeAllViews();

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout styles = new LinearLayout(this);
        styleChips.clear();
        for (String s : new String[]{"dark", "light", "red"}) {
            TextView c = pill(s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1));
            setPillOn(c, s.equals(style));
            c.setOnClickListener(v -> {
                style = s;
                for (TextView x : styleChips) setPillOn(x, x == c);
                if (adapter != null) adapter.notifyDataSetChanged();
            });
            styleChips.add(c);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.setMargins(0, 0, dp(8), 0);
            styles.addView(c, p);
        }
        col.addView(styles);

        TextView how = text("Tap an app, pick its dot icon, then tap Add on the pop-up. The new icon appears on your home screen.", 14, DIM, false);
        how.setPadding(0, dp(10), 0, dp(10));
        col.addView(how);

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(dp(8));
        list.setSelector(android.R.color.transparent);
        if (adapter == null) adapter = new AppAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, pos, id) -> pickIcon(apps.get(pos)));
        col.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        content.addView(col);
    }

    void loadApps() {
        new Thread(() -> {
            PackageManager pm = getPackageManager();
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> found = pm.queryIntentActivities(i, 0);
            List<App> out = new ArrayList<>();
            for (ResolveInfo r : found) {
                if (r.activityInfo.packageName.equals(getPackageName())) continue;
                App a = new App();
                a.pkg = r.activityInfo.packageName;
                a.label = String.valueOf(r.loadLabel(pm));
                a.icon = r.loadIcon(pm);
                a.hint = guess(a.pkg + " " + a.label);
                out.add(a);
            }
            Collections.sort(out, (x, y) -> x.label.compareToIgnoreCase(y.label));
            main.post(() -> {
                apps.clear();
                apps.addAll(out);
                if (adapter != null) adapter.notifyDataSetChanged();
            });
        }).start();
    }

    static String guess(String s) {
        String l = s.toLowerCase(Locale.ROOT).replace(" ", "");
        for (String[] h : HINTS) if (l.contains(h[0])) return h[1];
        return null;
    }

    class AppAdapter extends BaseAdapter {
        public int getCount() { return apps.size(); }
        public Object getItem(int p) { return apps.get(p); }
        public long getItemId(int p) { return p; }

        public View getView(int p, View v, ViewGroup parent) {
            LinearLayout row;
            if (v == null) {
                row = new LinearLayout(MainActivity.this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(14), dp(10), dp(14), dp(10));
                row.setBackground(round(CARD, 20));
                ImageView orig = new ImageView(MainActivity.this);
                row.addView(orig, new LinearLayout.LayoutParams(dp(36), dp(36)));
                TextView name = text("", 16, INK, false);
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                name.setPadding(dp(14), 0, dp(8), 0);
                row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                ImageView sugg = new ImageView(MainActivity.this);
                row.addView(sugg, new LinearLayout.LayoutParams(dp(44), dp(44)));
                v = row;
            }
            row = (LinearLayout) v;
            App a = apps.get(p);
            ((ImageView) row.getChildAt(0)).setImageDrawable(a.icon);
            ((TextView) row.getChildAt(1)).setText(a.label);
            ImageView s = (ImageView) row.getChildAt(2);
            if (a.hint != null) {
                s.setImageResource(iconRes(a.hint, style));
                s.setAlpha(1f);
            } else {
                s.setImageResource(iconRes("settings", style));
                s.setAlpha(0.25f);
            }
            return v;
        }
    }

    void pickIcon(App a) {
        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), dp(8));
        TextView t = text(a.hint != null ? "Suggested icon has a red ring." : "Pick an icon for " + a.label + ".", 14, DIM, false);
        t.setPadding(0, 0, 0, dp(10));
        box.addView(t);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        box.addView(grid);
        sv.addView(box);

        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog)
                .setTitle(a.label).setView(sv).setNegativeButton("Cancel", null).create();

        List<String> order = new ArrayList<>();
        if (a.hint != null) order.add(a.hint);
        for (String n : ICONS) if (!n.equals(a.hint)) order.add(n);
        int size = dp(58);
        for (String n : order) {
            ImageView iv = new ImageView(this);
            iv.setImageResource(iconRes(n, style));
            iv.setPadding(dp(5), dp(5), dp(5), dp(5));
            if (n.equals(a.hint)) {
                GradientDrawable ring = new GradientDrawable();
                ring.setShape(GradientDrawable.OVAL);
                ring.setStroke(dp(3), RED);
                iv.setBackground(ring);
            }
            iv.setContentDescription(n);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = size;
            p.height = size;
            p.setMargins(dp(6), dp(6), dp(6), dp(6));
            iv.setOnClickListener(v -> {
                dlg.dismiss();
                chooseMode(a, n);
            });
            grid.addView(iv, p);
        }
        dlg.show();
    }

    void chooseMode(App a, String iconName) {
        if (configId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            DotWidget.save(this, configId, a.pkg, a.label, iconName, style);
            setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, configId));
            finish();
            return;
        }
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog)
                .setTitle("Add " + a.label + " as")
                .setItems(new String[]{"Widget: clean, no corner badge (best)", "Icon: may show a small badge"}, (d, which) -> {
                    if (which == 0) pinWidget(a, iconName);
                    else pin(a, iconName);
                })
                .setNegativeButton("Cancel", null).show();
    }

    void pinWidget(App a, String iconName) {
        AppWidgetManager mgr = getSystemService(AppWidgetManager.class);
        if (mgr == null || !mgr.isRequestPinAppWidgetSupported()) {
            toast("Add it from the home screen: long press, Widgets, Dot Theme.");
            return;
        }
        DotWidget.prefs(this).edit().putLong("pending_at", System.currentTimeMillis())
                .putString("pending_pkg", a.pkg).putString("pending_label", a.label)
                .putString("pending_icon", iconName).putString("pending_style", style).apply();
        Intent cb = new Intent(this, DotWidget.class).setAction(DotWidget.ACTION_PINNED)
                .putExtra("pkg", a.pkg).putExtra("label", a.label)
                .putExtra("icon", iconName).putExtra("style", style);
        PendingIntent pi = PendingIntent.getBroadcast(this, (a.pkg + iconName + style).hashCode(), cb,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        try {
            if (!mgr.requestPinAppWidget(DotWidget.provider(this), null, pi))
                toast("Add it from the home screen: long press, Widgets, Dot Theme.");
        } catch (Exception e) {
            toast("Couldn't add the widget: " + e.getMessage());
        }
    }

    /** Full-bleed adaptive bitmap in the icon's own colour, so Samsung adds no white frame. */
    Bitmap adaptive(String iconName) {
        int S = 432;
        Bitmap out = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(style.equals("light") ? 0xFFF0F0EE : style.equals("red") ? RED : 0xFF1A1B1D);
        Bitmap ic = BitmapFactory.decodeResource(getResources(), iconRes(iconName, style));
        int g = 300, o = (S - g) / 2;
        c.drawBitmap(ic, null, new Rect(o, o, o + g, o + g), null);
        return out;
    }

    void pin(App a, String iconName) {
        ShortcutManager sm = getSystemService(ShortcutManager.class);
        if (sm == null || !sm.isRequestPinShortcutSupported()) {
            toast("Your home screen does not allow adding icons from apps.");
            return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(a.pkg);
        if (launch == null) {
            toast("Can't open " + a.label + ".");
            return;
        }
        launch.setAction(Intent.ACTION_MAIN);
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        Bitmap bmp = adaptive(iconName);
        ShortcutInfo info = new ShortcutInfo.Builder(this, "dot_" + a.pkg + "_" + iconName + "_" + style)
                .setShortLabel(a.label)
                .setIcon(Icon.createWithAdaptiveBitmap(bmp))
                .setIntent(launch)
                .build();
        try {
            sm.requestPinShortcut(info, null);
        } catch (Exception e) {
            toast("Couldn't add the icon: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- wallpapers

    void showWalls() {
        setPillOn(tabIcons, false);
        setPillOn(tabWalls, true);
        setPillOn(tabWidgets, false);
        content.removeAllViews();
        ScrollView sv = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        sv.addView(grid);
        int w = (getResources().getDisplayMetrics().widthPixels - dp(32) - dp(16)) / 2;
        for (String[] wall : WALLS) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setClipToOutline(true);
            iv.setBackground(round(CARD, 18));
            iv.setImageBitmap(thumb(wall[0]));
            cell.addView(iv, new LinearLayout.LayoutParams(w, Math.round(w * 2.22f)));
            TextView t = text(wall[1], 15, INK, false);
            t.setPadding(dp(4), dp(6), 0, dp(14));
            cell.addView(t);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.setMargins(0, 0, dp(16), 0);
            cell.setOnClickListener(v -> askWall(wall));
            grid.addView(cell, p);
        }
        content.addView(sv);
    }

    Bitmap thumb(String name) {
        try (InputStream in = getAssets().open("walls/" + name + ".jpg")) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 4;
            return BitmapFactory.decodeStream(in, null, o);
        } catch (Exception e) {
            return null;
        }
    }

    void askWall(String[] wall) {
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog)
                .setTitle("Use " + wall[1])
                .setItems(new String[]{"Home screen", "Lock screen", "Home and lock screens"}, (d, which) -> {
                    int flags = which == 0 ? WallpaperManager.FLAG_SYSTEM
                            : which == 1 ? WallpaperManager.FLAG_LOCK
                            : WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK;
                    setWall(wall, flags);
                })
                .setNegativeButton("Cancel", null).show();
    }

    void setWall(String[] wall, int flags) {
        toast("Setting " + wall[1] + "…");
        Context ctx = getApplicationContext();
        new Thread(() -> {
            String msg;
            try (InputStream in = getAssets().open("walls/" + wall[0] + ".jpg")) {
                WallpaperManager.getInstance(ctx).setStream(in, null, true, flags);
                msg = wall[1] + " is set.";
            } catch (Exception e) {
                msg = "Couldn't set the wallpaper.";
            }
            String m = msg;
            main.post(() -> toast(m));
        }).start();
    }

    void route(Intent i) {
        String tab = i == null ? null : i.getStringExtra("tab");
        if (tab != null && configId == AppWidgetManager.INVALID_APPWIDGET_ID) showWidgets(tab);
        else showIcons();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        route(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Store.refreshAll(this);
        updateStatus();
    }

    void updateStatus() {
        if (screenStatus != null) screenStatus.setText(Store.hasUsage(this)
                ? "Access is on. The widget updates every 30 minutes, or tap it to refresh."
                : "Screen time needs one permission. Tap below, find Dot Theme and turn it on.");
    }

    TextView screenStatus;

    android.widget.EditText field(String hint, String value, boolean number) {
        android.widget.EditText e = new android.widget.EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextColor(INK);
        e.setHintTextColor(DIM);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setBackground(round(0xFF2A2B2F, 14));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        if (number) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return e;
    }

    TextView button(String s, boolean red) {
        TextView t = pill(s);
        t.setBackground(round(red ? RED : INK, 22));
        t.setTextColor(red ? 0xFFFFFFFF : BG);
        return t;
    }

    LinearLayout section(LinearLayout col, String title, String note, Class<?> widget) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(CARD, 22));
        card.setPadding(dp(16), dp(14), dp(16), dp(16));
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView h = text(title, 22, INK, true);
        head.addView(h, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView add = button("Add to home", true);
        add.setOnClickListener(v -> pinProvider(widget));
        head.addView(add);
        card.addView(head);
        if (note != null) {
            TextView n = text(note, 14, DIM, false);
            n.setPadding(0, dp(6), 0, dp(4));
            card.addView(n);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(12));
        col.addView(card, lp);
        return card;
    }

    void gap(LinearLayout l, View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(8), 0, 0);
        l.addView(v, lp);
    }

    void pinProvider(Class<?> cls) {
        AppWidgetManager mgr = getSystemService(AppWidgetManager.class);
        try {
            if (mgr == null || !mgr.requestPinAppWidget(new android.content.ComponentName(this, cls), null, null))
                toast("Long press your home screen, tap Widgets, then Dot Theme.");
        } catch (Exception e) {
            toast("Long press your home screen, tap Widgets, then Dot Theme.");
        }
    }

    double num(android.widget.EditText e) {
        try {
            return Double.parseDouble(e.getText().toString().replace(",", "").trim());
        } catch (Exception x) {
            return 0;
        }
    }

    void showWidgets(String focus) {
        setPillOn(tabIcons, false);
        setPillOn(tabWalls, false);
        setPillOn(tabWidgets, true);
        content.removeAllViews();
        ScrollView sv = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, 0, 0, dp(24));
        sv.addView(col);
        android.content.SharedPreferences p = Store.p(this);

        section(col, "SEARCH", "Dotted search bar with voice and camera search.", SearchWidget.class);
        section(col, "DEVICE", "Storage and memory as dot bars. Tap it to open Device care.", DeviceWidget.class);
        section(col, "CLOCK", "Big dotted time and date. Tap it to open your alarms.", ClockWidget.class);

        LinearLayout g = section(col, "SAVINGS GOAL", "Shows how close you are, as a row of red dots.", GoalWidget.class);
        android.widget.EditText gName = field("Goal name, e.g. New bike", p.getString("goal_name", ""), false);
        android.widget.EditText gCur = field("Currency, e.g. LKR", p.getString("goal_cur", "LKR"), false);
        android.widget.EditText gTarget = field("Target amount", fmt(p, "goal_target"), true);
        android.widget.EditText gSaved = field("Saved so far", fmt(p, "goal_saved"), true);
        for (View v : new View[]{gName, gCur, gTarget, gSaved}) gap(g, v);
        TextView gSave = button("Save goal", false);
        gSave.setOnClickListener(v -> {
            p.edit().putString("goal_name", gName.getText().toString().trim())
                    .putString("goal_cur", gCur.getText().toString().trim())
                    .putLong("goal_target", Double.doubleToLongBits(num(gTarget)))
                    .putLong("goal_saved", Double.doubleToLongBits(num(gSaved))).apply();
            Store.refresh(this, GoalWidget.class);
            toast("Goal saved.");
        });
        gap(g, gSave);

        LinearLayout st = section(col, "SCREEN TIME", null, ScreenWidget.class);
        screenStatus = text("", 14, DIM, false);
        screenStatus.setPadding(0, dp(6), 0, 0);
        st.addView(screenStatus);
        TextView allow = button("Allow screen time access", false);
        allow.setOnClickListener(v -> {
            try {
                startActivity(new Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS));
            } catch (Exception e) {
                toast("Open Settings, search Usage data access, and turn on Dot Theme.");
            }
        });
        gap(st, allow);

        LinearLayout tk = section(col, "TASKS", "Tap a task on the widget to tick it off.", TasksWidget.class);
        LinearLayout addRow = new LinearLayout(this);
        android.widget.EditText tNew = field("New task", "", false);
        addRow.addView(tNew, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView tAdd = button("Add", true);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ap.setMargins(dp(8), 0, 0, 0);
        addRow.addView(tAdd, ap);
        gap(tk, addRow);
        LinearLayout tList = new LinearLayout(this);
        tList.setOrientation(LinearLayout.VERTICAL);
        gap(tk, tList);
        Runnable[] draw = new Runnable[1];
        draw[0] = () -> {
            tList.removeAllViews();
            for (String s : Store.tasks(this)) {
                TextView r = text("○  " + s + "   (tap to remove)", 15, INK, false);
                r.setPadding(0, dp(8), 0, dp(8));
                r.setOnClickListener(v -> {
                    List<String> t = Store.tasks(this);
                    t.remove(s);
                    Store.saveTasks(this, t);
                    draw[0].run();
                });
                tList.addView(r);
            }
        };
        draw[0].run();
        tAdd.setOnClickListener(v -> {
            String s = tNew.getText().toString().trim();
            if (s.isEmpty()) return;
            List<String> t = Store.tasks(this);
            t.add(s);
            Store.saveTasks(this, t);
            tNew.setText("");
            draw[0].run();
        });

        LinearLayout pl = section(col, "PLACES", "Maps search, plus one-tap directions home and to work.", PlacesWidget.class);
        android.widget.EditText home = field("Home address", p.getString("home", ""), false);
        android.widget.EditText work = field("Work address", p.getString("work", ""), false);
        gap(pl, home);
        gap(pl, work);
        TextView pSave = button("Save places", false);
        pSave.setOnClickListener(v -> {
            p.edit().putString("home", home.getText().toString().trim()).putString("work", work.getText().toString().trim()).apply();
            Store.refresh(this, PlacesWidget.class);
            toast("Places saved.");
        });
        gap(pl, pSave);

        content.addView(sv);
        if ("addtask".equals(focus)) {
            sv.post(() -> {
                sv.scrollTo(0, tk.getTop());
                tNew.requestFocus();
                getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            });
        } else if (focus != null) {
            View target = "goal".equals(focus) ? g : "screen".equals(focus) ? st : "places".equals(focus) ? pl : "tasks".equals(focus) ? tk : null;
            if (target != null) sv.post(() -> sv.scrollTo(0, target.getTop()));
        }
        updateStatus();
    }

    static String fmt(android.content.SharedPreferences p, String k) {
        double v = Double.longBitsToDouble(p.getLong(k, Double.doubleToLongBits(0)));
        return v == 0 ? "" : String.valueOf((long) v);
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
