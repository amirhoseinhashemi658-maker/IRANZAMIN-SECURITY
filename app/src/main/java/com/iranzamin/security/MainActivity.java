package com.iranzamin.security;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.app.WallpaperManager;
import android.content.ClipData;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Build;
import android.view.Gravity;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private int BG, PANEL, ACCENT, WHITE, MUTED;
    private boolean darkMode = true;
    private void applyPalette() {
        darkMode = prefs.getBoolean("dark_mode", true);
        if (darkMode) {
            BG = Color.rgb(12, 17, 27); PANEL = Color.rgb(27, 37, 53);
            ACCENT = Color.rgb(35, 155, 225); WHITE = Color.rgb(245, 248, 252);
            MUTED = Color.rgb(151, 166, 186);
        } else {
            BG = Color.rgb(244, 247, 251); PANEL = Color.rgb(226, 234, 243);
            ACCENT = Color.rgb(20, 112, 190); WHITE = Color.rgb(25, 36, 52);
            MUTED = Color.rgb(91, 107, 126);
        }
    }
    private static final int HOST_ID = 2048;
    private static final int REQUEST_BIND_WIDGET = 4101;
    private static final int REQUEST_CONFIGURE_WIDGET = 4102;
    private static final String PREFS = "launcher_layout";

    private LinearLayout root;
    private LinearLayout homeContent;
    private List<ApplicationInfo> launchableApps = new ArrayList<>();
    private AppWidgetManager widgetManager;
    private AppWidgetHost widgetHost;
    private SharedPreferences prefs;
    private final Set<String> pinnedPackages = new HashSet<>();
    private final List<Integer> widgetIds = new ArrayList<>();
    private int pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        applyPalette();
        widgetManager = AppWidgetManager.getInstance(this);
        widgetHost = new AppWidgetHost(this, HOST_ID);
        pinnedPackages.addAll(prefs.getStringSet("pinned_apps", new HashSet<>()));
        for (String id : prefs.getStringSet("widget_ids", new HashSet<>())) {
            try { widgetIds.add(Integer.parseInt(id)); } catch (NumberFormatException ignored) { }
        }
        loadApps();
        showHome();
    }

    @Override protected void onStart() {
        super.onStart();
        try { widgetHost.startListening(); } catch (RuntimeException ignored) { }
    }

    @Override protected void onStop() {
        try { widgetHost.stopListening(); } catch (RuntimeException ignored) { }
        super.onStop();
    }

    private void saveLayout() {
        prefs.edit().putStringSet("pinned_apps", new HashSet<>(pinnedPackages))
                .putStringSet("widget_ids", widgetIds.stream()
                        .map(String::valueOf).collect(java.util.stream.Collectors.toSet()))
                .apply();
    }

    private void loadApps() {
        launchableApps.clear();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo app : pm.getInstalledApplications(PackageManager.GET_META_DATA)) {
            if (pm.getLaunchIntentForPackage(app.packageName) != null
                    && !getPackageName().equals(app.packageName)) launchableApps.add(app);
        }
        Collections.sort(launchableApps, new Comparator<ApplicationInfo>() {
            @Override public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString()
                        .compareToIgnoreCase(pm.getApplicationLabel(b).toString());
            }
        });
    }

    private void baseScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);
    }

    private void showHome() {
        baseScreen();
        try {
            android.graphics.drawable.Drawable wallpaper =
                    WallpaperManager.getInstance(this).getDrawable();
            if (wallpaper != null) root.setBackground(wallpaper);
        } catch (RuntimeException ignored) { }

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(dp(16), dp(18), dp(16), dp(8));
        TextView clock = label(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()),
                42, Color.WHITE, true);
        clock.setGravity(Gravity.CENTER);
        clock.setShadowLayer(dp(3), 0, dp(1), Color.BLACK);
        header.addView(clock, new LinearLayout.LayoutParams(-1, dp(58)));
        TextView date = label(new SimpleDateFormat("EEEE، d MMMM", new Locale("fa"))
                .format(new Date()), 14, Color.WHITE, false);
        date.setGravity(Gravity.CENTER);
        date.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        header.addView(date, new LinearLayout.LayoutParams(-1, dp(28)));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        MaterialButton mode = button(darkMode ? "حالت روز" : "حالت شب", PANEL);
        mode.setOnClickListener(v -> {
            prefs.edit().putBoolean("dark_mode", !darkMode).apply();
            applyPalette();
            showHome();
        });
        MaterialButton settings = button("تنظیمات", PANEL);
        settings.setOnClickListener(v -> showSettings());
        LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(-2, dp(36));
        actionLp.setMargins(dp(4), dp(3), dp(4), 0);
        actions.addView(mode, actionLp);
        actions.addView(settings, actionLp);
        header.addView(actions);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        homeContent = new LinearLayout(this);
        homeContent.setOrientation(LinearLayout.VERTICAL);
        homeContent.setGravity(Gravity.CENTER_HORIZONTAL);
        homeContent.setPadding(dp(10), dp(12), dp(10), dp(16));
        scroll.addView(homeContent);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        GestureDetector gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (e1 != null && e2 != null && e1.getY() - e2.getY() > dp(65)
                        && Math.abs(vy) > Math.abs(vx)) {
                    showAppDrawer();
                    return true;
                }
                return false;
            }
        });
        scroll.setOnTouchListener((v, event) -> gestures.onTouchEvent(event));

        homeContent.setOnDragListener((v, event) -> {
            if (event.getAction() == android.view.DragEvent.ACTION_DROP) {
                ClipData data = event.getClipData();
                if (data != null && data.getItemCount() > 0) {
                    pinApp(data.getItemAt(0).getText().toString());
                }
            }
            return true;
        });
        homeContent.setOnLongClickListener(v -> {
            showHomeOptions();
            return true;
        });
        homeContent.setClickable(true);

        renderPinnedApps();
        for (int id : new ArrayList<>(widgetIds)) addExistingWidget(id);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setPadding(dp(8), dp(5), dp(8), dp(5));
        dock.setBackgroundColor(darkMode ? 0xCC101722 : 0xDDEAF2FA);
        renderDock(dock);
        root.addView(dock, new LinearLayout.LayoutParams(-1, dp(78)));
    }

    private List<String> orderedPinnedPackages() {
        List<String> ordered = new ArrayList<>(pinnedPackages);
        Collections.sort(ordered, String.CASE_INSENSITIVE_ORDER);
        return ordered;
    }

    private void renderPinnedApps() {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, -2);
        gp.topMargin = dp(6);
        homeContent.addView(grid, gp);
        PackageManager pm = getPackageManager();
        List<String> pinned = orderedPinnedPackages();
        for (int i = 4; i < pinned.size(); i++) {
            String packageName = pinned.get(i);
            try {
                ApplicationInfo app = pm.getApplicationInfo(packageName, 0);
                View tile = appTile(app, pm.getApplicationLabel(app).toString(), false);
                GridLayout.LayoutParams cell = new GridLayout.LayoutParams();
                cell.width = 0;
                cell.height = dp(92);
                cell.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                cell.setMargins(dp(2), dp(3), dp(2), dp(3));
                grid.addView(tile, cell);
            } catch (PackageManager.NameNotFoundException ignored) {
                pinnedPackages.remove(packageName);
                saveLayout();
            }
        }
        if (pinned.size() <= 4) {
            TextView hint = label(pinned.isEmpty()
                    ? "برای افزودن برنامه، فهرست برنامه‌ها را باز کنید و برنامه را نگه دارید."
                    : "برنامه‌های دلخواه شما در نوار پایین قرار دارند.",
                    12, Color.WHITE, false);
            hint.setGravity(Gravity.CENTER);
            hint.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
            hint.setPadding(dp(12), dp(12), dp(12), dp(12));
            homeContent.addView(hint, new LinearLayout.LayoutParams(-1, dp(54)));
        }
    }

    private void renderDock(LinearLayout dock) {
        PackageManager pm = getPackageManager();
        List<String> pinned = orderedPinnedPackages();
        int count = 0;
        for (int i = 0; i < Math.min(4, pinned.size()); i++) {
            try {
                ApplicationInfo app = pm.getApplicationInfo(pinned.get(i), 0);
                View tile = appTile(app, pm.getApplicationLabel(app).toString(), false);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
                dock.addView(tile, lp);
                count++;
            } catch (PackageManager.NameNotFoundException ignored) { }
        }
        TextView apps = label("▦\nبرنامه‌ها", 12, Color.WHITE, true);
        apps.setGravity(Gravity.CENTER);
        apps.setBackgroundColor(ACCENT);
        apps.setOnClickListener(v -> showAppDrawer());
        LinearLayout.LayoutParams appLp = new LinearLayout.LayoutParams(0, dp(66), 1f);
        appLp.setMargins(dp(3), 0, dp(3), 0);
        dock.addView(apps, appLp);
        if (count == 0) apps.setText("▦\nهمه برنامه‌ها");
    }

    private void showHomeOptions() {
        String[] options = {"افزودن ویجت", "تنظیمات لانچر", "فهرست برنامه‌ها"};
        new AlertDialog.Builder(this).setTitle("صفحه اصلی")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showWidgetPicker();
                    else if (which == 1) showSettings();
                    else showAppDrawer();
                }).show();
    }

    private void pinApp(String packageName) {
        if (packageName == null || packageName.length() == 0) return;
        pinnedPackages.add(packageName);
        saveLayout();
        Toast.makeText(this, "برنامه به صفحه اصلی اضافه شد", Toast.LENGTH_SHORT).show();
        showHome();
    }

    private void showAppDrawer() {
        baseScreen();
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setPadding(dp(18), dp(14), dp(18), dp(10));
        top.addView(label("برنامه‌ها", 22, WHITE, true));
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("جست‌وجوی برنامه");
        search.setTextSize(15);
        search.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        top.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);
        grid.setPadding(dp(8), dp(8), dp(8), dp(20));
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        Runnable fill = () -> {
            grid.removeAllViews();
            String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
            PackageManager pm = getPackageManager();
            for (ApplicationInfo app : launchableApps) {
                String name = pm.getApplicationLabel(app).toString();
                if (name.toLowerCase(Locale.ROOT).contains(query)) {
                    grid.addView(appTile(app, name, true));
                }
            }
        };
        fill.run();
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { fill.run(); }
            public void afterTextChanged(android.text.Editable s) { }
        });
        MaterialButton home = button("بازگشت به صفحه اصلی", PANEL);
        home.setOnClickListener(v -> showHome());
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(46));
        hp.setMargins(dp(18), dp(8), dp(18), dp(12));
        root.addView(home, hp);
    }

    private View appTile(ApplicationInfo app, String name, boolean draggable) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(8), dp(3), dp(8));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(getPackageManager()));
        tile.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        TextView caption = label(name, 10, WHITE, false);
        caption.setGravity(Gravity.CENTER);
        caption.setMaxLines(2);
        tile.addView(caption, new LinearLayout.LayoutParams(-1, dp(34)));
        tile.setOnClickListener(v -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
            if (launch != null) startActivity(launch);
        });
        if (draggable) {
            tile.setOnLongClickListener(v -> {
                ClipData data = ClipData.newPlainText("app_package", app.packageName);
                View.DragShadowBuilder shadow = new View.DragShadowBuilder(tile);
                if (Build.VERSION.SDK_INT >= 24) tile.startDragAndDrop(data, shadow, null, 0);
                else tile.startDrag(data, shadow, null, 0);
                Toast.makeText(this, "برنامه را روی صفحه اصلی رها کنید", Toast.LENGTH_SHORT).show();
                return true;
            });
        } else {
            tile.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setItems(
                        new String[]{"حذف از صفحه اصلی"},
                        (d, which) -> {
                            pinnedPackages.remove(app.packageName);
                            saveLayout();
                            showHome();
                        }).show();
                return true;
            });
        }
        return tile;
    }

    private void showWidgetPicker() {
        List<AppWidgetProviderInfo> providers = widgetManager.getInstalledProviders();
        if (providers == null || providers.isEmpty()) {
            new AlertDialog.Builder(this).setMessage("هیچ ویجت سازگاری روی دستگاه پیدا نشد.")
                    .setPositiveButton("باشه", null).show();
            return;
        }
        String[] names = new String[providers.size()];
        for (int i = 0; i < providers.size(); i++) {
            CharSequence label = providers.get(i).loadLabel(getPackageManager());
            names[i] = label == null ? providers.get(i).provider.getPackageName() : label.toString();
        }
        new AlertDialog.Builder(this).setTitle("انتخاب ویجت")
                .setItems(names, (dialog, which) -> bindWidget(providers.get(which)))
                .setNegativeButton("انصراف", null).show();
    }

    private void bindWidget(AppWidgetProviderInfo info) {
        pendingWidgetId = widgetHost.allocateAppWidgetId();
        boolean bound = widgetManager.bindAppWidgetIdIfAllowed(pendingWidgetId, info.provider);
        if (bound) {
            finishWidgetSetup(pendingWidgetId, info);
        } else {
            Intent bind = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND);
            bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId);
            bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider);
            startActivityForResult(bind, REQUEST_BIND_WIDGET);
        }
    }

    private void finishWidgetSetup(int id, AppWidgetProviderInfo info) {
        if (info.configure != null) {
            Intent configure = new Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE);
            configure.setComponent(info.configure);
            configure.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            startActivityForResult(configure, REQUEST_CONFIGURE_WIDGET);
        } else {
            saveWidgetId(id);
            showHome();
        }
    }

    private void cancelPendingWidget() {
        if (pendingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            widgetHost.deleteAppWidgetId(pendingWidgetId);
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
        }
    }

    private void saveWidgetId(int id) {
        if (!widgetIds.contains(id)) widgetIds.add(id);
        saveLayout();
        showHome();
    }

    private void addExistingWidget(int id) {
        AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(id);
        if (info == null) return;
        AppWidgetHostView hostView = widgetHost.createView(this, id, info);
        hostView.setAppWidget(id, info);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(10);
        homeContent.addView(hostView, Math.max(2, homeContent.getChildCount() - 2), params);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_BIND_WIDGET) {
            if (resultCode == Activity.RESULT_OK && pendingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(pendingWidgetId);
                if (info != null) finishWidgetSetup(pendingWidgetId, info);
                else cancelPendingWidget();
            } else {
                cancelPendingWidget();
            }
        } else if (requestCode == REQUEST_CONFIGURE_WIDGET) {
            if (resultCode == Activity.RESULT_OK && pendingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                saveWidgetId(pendingWidgetId);
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
            } else {
                cancelPendingWidget();
            }
        }
    }

    private void showSettings() {
        String[] options = {"افزودن ویجت", "حالت روز / شب", "اطلاعات لانچر"};
        new AlertDialog.Builder(this).setTitle("تنظیمات لانچر")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showWidgetPicker();
                    else if (which == 1) {
                        prefs.edit().putBoolean("dark_mode", !darkMode).apply();
                        applyPalette();
                        showHome();
                    } else new AlertDialog.Builder(this).setTitle("درباره لانچر")
                            .setMessage("IRANZAMIN Launcher\nنسخه ۱.۱ آزمایشی\nJava + Material Components")
                            .setPositiveButton("باشه", null).show();
                }).setNegativeButton("بستن", null).show();
    }

    private MaterialButton button(String text, int color) {
        MaterialButton b = new MaterialButton(this);
        b.setText(text);
        b.setTextSize(13);
        b.setTextColor(WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
