package com.iranzamin.security;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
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

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(8), dp(20), dp(4));
        TextView brand = label("IRANZAMIN", 15, ACCENT, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(42), 1));
        MaterialButton mode = button(darkMode ? "حالت روز" : "حالت شب", PANEL);
        mode.setOnClickListener(v -> {
            prefs.edit().putBoolean("dark_mode", !darkMode).apply();
            applyPalette();
            showHome();
        });
        header.addView(mode, new LinearLayout.LayoutParams(-2, dp(40)));
        MaterialButton settings = button("تنظیمات", PANEL);
        settings.setOnClickListener(v -> showSettings());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, dp(40));
        sp.setMargins(dp(6), 0, 0, 0);
        header.addView(settings, sp);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        homeContent = new LinearLayout(this);
        homeContent.setOrientation(LinearLayout.VERTICAL);
        homeContent.setGravity(Gravity.CENTER_HORIZONTAL);
        homeContent.setPadding(dp(16), dp(20), dp(16), dp(18));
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

        TextView clock = label(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()),
                48, WHITE, true);
        clock.setGravity(Gravity.CENTER);
        homeContent.addView(clock, new LinearLayout.LayoutParams(-1, dp(68)));
        TextView date = label(new SimpleDateFormat("EEEE، d MMMM", new Locale("fa"))
                .format(new Date()), 14, MUTED, false);
        date.setGravity(Gravity.CENTER);
        homeContent.addView(date, new LinearLayout.LayoutParams(-1, dp(30)));

        LinearLayout.LayoutParams gridTitleParams = new LinearLayout.LayoutParams(-1, dp(36));
        gridTitleParams.topMargin = dp(18);
        TextView gridTitle = label("برنامه‌های منتخب", 14, WHITE, true);
        homeContent.addView(gridTitle, gridTitleParams);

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

        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setPadding(dp(14), dp(7), dp(14), dp(9));
        bottomBar.setBackgroundColor(PANEL);
        MaterialButton appsButton = button("▦   همه برنامه‌ها", ACCENT);
        appsButton.setTextSize(15);
        appsButton.setCornerRadius(dp(18));
        appsButton.setOnClickListener(v -> showAppDrawer());
        bottomBar.addView(appsButton, new LinearLayout.LayoutParams(-1, dp(52)));
        root.addView(bottomBar, new LinearLayout.LayoutParams(-1, dp(68)));
    }

    private void renderPinnedApps() {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, -2);
        gp.topMargin = dp(4);
        homeContent.addView(grid, gp);
        PackageManager pm = getPackageManager();
        int count = 0;
        for (String packageName : new ArrayList<>(pinnedPackages)) {
            try {
                ApplicationInfo app = pm.getApplicationInfo(packageName, 0);
                count++;
                View tile = appTile(app, pm.getApplicationLabel(app).toString(), false);
                GridLayout.LayoutParams cell = new GridLayout.LayoutParams();
                cell.width = 0;
                cell.height = dp(88);
                cell.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                cell.setMargins(dp(2), dp(2), dp(2), dp(2));
                grid.addView(tile, cell);
            } catch (PackageManager.NameNotFoundException ignored) {
                pinnedPackages.remove(packageName);
                saveLayout();
            }
        }
        if (pinnedPackages.isEmpty()) {
            TextView empty = label("هنوز برنامه‌ای انتخاب نشده است\nاز فهرست برنامه‌ها، یک برنامه را نگه دارید و به این صفحه بکشید.", 13, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(20), dp(12), dp(20));
            homeContent.addView(empty, new LinearLayout.LayoutParams(-1, dp(100)));
        }
    }

    private void renderDock(LinearLayout dock) {
        PackageManager pm = getPackageManager();
        int count = 0;
        for (String packageName : new ArrayList<>(pinnedPackages)) {
            if (count >= 4) break;
            try {
                ApplicationInfo app = pm.getApplicationInfo(packageName, 0);
                View tile = appTile(app, pm.getApplicationLabel(app).toString(), false);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
                dock.addView(tile, lp);
                count++;
            } catch (PackageManager.NameNotFoundException ignored) { }
        }
        if (count == 0) {
            TextView emptyDock = label("برنامه‌های دلخواه را از فهرست به صفحه اصلی اضافه کنید", 11, MUTED, false);
            emptyDock.setGravity(Gravity.CENTER);
            dock.addView(emptyDock, new LinearLayout.LayoutParams(-1, -1));
        }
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
