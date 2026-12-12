package com.iranzamin.security;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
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
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int BG = Color.rgb(12, 16, 25);
    private static final int PANEL = Color.rgb(25, 33, 47);
    private static final int ACCENT = Color.rgb(0, 174, 220);
    private static final int WHITE = Color.rgb(245, 248, 255);
    private static final int MUTED = Color.rgb(160, 174, 194);

    private LinearLayout root;
    private List<ApplicationInfo> launchableApps;
    private float downY;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        loadApps();
        showHome();
    }

    private void loadApps() {
        launchableApps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installed = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo app : installed) {
            if (pm.getLaunchIntentForPackage(app.packageName) != null
                    && !getPackageName().equals(app.packageName)) {
                launchableApps.add(app);
            }
        }
        Collections.sort(launchableApps, new Comparator<ApplicationInfo>() {
            @Override
            public int compare(ApplicationInfo a, ApplicationInfo b) {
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
        header.setPadding(dp(22), dp(12), dp(22), dp(8));
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView brand = label("IRANZAMIN", 16, ACCENT, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(48), 1));

        MaterialButton settings = new MaterialButton(this);
        settings.setText("تنظیمات");
        settings.setTextSize(12);
        settings.setTextColor(WHITE);
        settings.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));
        settings.setOnClickListener(v -> showSettings());
        header.addView(settings, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(44)));
        root.addView(header);

        LinearLayout center = new LinearLayout(this);
        center.setGravity(Gravity.CENTER);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView clock = label(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()),
                54, WHITE, true);
        center.addView(clock);

        TextView date = label(new SimpleDateFormat("EEEE، d MMMM", new Locale("fa"))
                .format(new Date()), 16, MUTED, false);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                -1, -2);
        dateParams.topMargin = dp(8);
        center.addView(date, dateParams);

        TextView hint = label("برای دیدن برنامه‌ها، دکمه زیر را بزنید یا صفحه را به بالا بکشید",
                13, MUTED, false);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = dp(34);
        center.addView(hint, hintParams);

        MaterialButton appsButton = new MaterialButton(this);
        appsButton.setText("همه برنامه‌ها");
        appsButton.setTextSize(16);
        appsButton.setTextColor(Color.WHITE);
        appsButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        appsButton.setOnClickListener(v -> showAppDrawer());
        LinearLayout.LayoutParams appsParams = new LinearLayout.LayoutParams(-1, dp(54));
        appsParams.topMargin = dp(18);
        center.addView(appsButton, appsParams);

        root.addView(center, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = label("IRANZAMIN LAUNCHER  •  لمس طولانی برای تنظیمات",
                11, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(8), dp(12), dp(8), dp(20));
        footer.setOnLongClickListener(v -> {
            showSettings();
            return true;
        });
        root.addView(footer);

        root.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                downY = event.getY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                float delta = downY - event.getY();
                if (delta > dp(65)) {
                    showAppDrawer();
                    return true;
                }
            }
            return true;
        });
        center.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                downY = event.getY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (downY - event.getY() > dp(65)) showAppDrawer();
                return true;
            }
            return true;
        });
    }

    private void showAppDrawer() {
        baseScreen();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setPadding(dp(18), dp(14), dp(18), dp(10));

        TextView title = label("برنامه‌ها", 23, WHITE, true);
        top.addView(title);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("جست‌وجوی برنامه");
        search.setTextSize(15);
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, dp(48));
        searchParams.topMargin = dp(12);
        top.addView(search, searchParams);
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);
        grid.setPadding(dp(8), dp(8), dp(8), dp(24));
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Runnable fill = () -> {
            grid.removeAllViews();
            String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
            PackageManager pm = getPackageManager();
            for (ApplicationInfo app : launchableApps) {
                String name = pm.getApplicationLabel(app).toString();
                if (!name.toLowerCase(Locale.ROOT).contains(query)) continue;
                grid.addView(appTile(app, name), new GridLayout.LayoutParams());
            }
        };
        fill.run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { fill.run(); }
            public void afterTextChanged(Editable s) { }
        });

        MaterialButton home = new MaterialButton(this);
        home.setText("بازگشت به صفحه اصلی");
        home.setTextColor(WHITE);
        home.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));
        home.setOnClickListener(v -> showHome());
        LinearLayout.LayoutParams homeParams = new LinearLayout.LayoutParams(-1, dp(48));
        homeParams.setMargins(dp(18), dp(8), dp(18), dp(14));
        root.addView(home, homeParams);
    }

    private View appTile(ApplicationInfo app, String name) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(10), dp(3), dp(10));

        ImageView icon = new ImageView(this);
        Drawable drawable = app.loadIcon(getPackageManager());
        icon.setImageDrawable(drawable);
        tile.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView caption = label(name, 10, WHITE, false);
        caption.setGravity(Gravity.CENTER);
        caption.setMaxLines(2);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(-1, dp(34));
        captionParams.topMargin = dp(5);
        tile.addView(caption, captionParams);

        tile.setOnClickListener(v -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
            if (launch != null) startActivity(launch);
        });
        return tile;
    }

    private void showSettings() {
        String[] options = {
                "اطلاعات لانچر",
                "مدیریت ویجت‌ها (در مرحله بعد)",
                "تنظیم تصویر پس‌زمینه (در مرحله بعد)"
        };
        new AlertDialog.Builder(this)
                .setTitle("تنظیمات لانچر")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        new AlertDialog.Builder(this)
                                .setTitle("درباره لانچر")
                                .setMessage("IRANZAMIN Launcher\nنسخه ۱.۰ آزمایشی\nساخته‌شده با Java و Material Components")
                                .setPositiveButton("باشه", null)
                                .show();
                    } else {
                        Toast.makeText(this, "این قابلیت در مرحله بعد ساخته می‌شود.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("بستن", null)
                .show();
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
