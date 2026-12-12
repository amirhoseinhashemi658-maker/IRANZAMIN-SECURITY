package com.iranzamin.security;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private static final int COLOR_BACKGROUND = Color.rgb(13, 18, 30);
    private static final int COLOR_SURFACE = Color.rgb(25, 34, 51);
    private static final int COLOR_ACCENT = Color.rgb(0, 170, 220);
    private static final int COLOR_TEXT = Color.rgb(245, 248, 255);
    private static final int COLOR_MUTED = Color.rgb(165, 178, 198);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(COLOR_BACKGROUND);
        getWindow().setNavigationBarColor(COLOR_BACKGROUND);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(COLOR_BACKGROUND);

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("IRANZAMIN SECURITY");
        toolbar.setTitleTextColor(COLOR_TEXT);
        toolbar.setBackgroundColor(COLOR_BACKGROUND);
        toolbar.setElevation(dp(2));
        page.addView(toolbar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(20), dp(20), dp(28));

        TextView heading = text("مرکز امنیت دستگاه", 23, COLOR_TEXT, true);
        content.addView(heading);

        TextView subtitle = text(
                "ابزارهای بررسی امنیت و حریم خصوصی",
                14, COLOR_MUTED, false);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(7);
        content.addView(subtitle, subtitleParams);

        MaterialCardView statusCard = card();
        LinearLayout statusContent = new LinearLayout(this);
        statusContent.setOrientation(LinearLayout.VERTICAL);
        statusContent.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView statusTitle = text("وضعیت امنیت", 16, COLOR_MUTED, true);
        statusContent.addView(statusTitle);

        TextView statusValue = text("آماده بررسی", 25, COLOR_ACCENT, true);
        LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        valueParams.topMargin = dp(10);
        statusContent.addView(statusValue, valueParams);

        TextView statusNote = text(
                "هنوز بررسی امنیتی اجرا نشده است.",
                13, COLOR_MUTED, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(8);
        statusContent.addView(statusNote, noteParams);

        statusCard.addView(statusContent);
        addCard(content, statusCard, 22);

        MaterialButton checkButton = new MaterialButton(this);
        checkButton.setText("شروع بررسی");
        checkButton.setTextSize(15);
        checkButton.setTextColor(Color.WHITE);
        checkButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(COLOR_ACCENT));
        checkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                statusValue.setText("ماژول بررسی در حال آماده‌سازی است");
                statusNote.setText(
                        "این نسخه هنوز اسکن امنیتی واقعی انجام نمی‌دهد.");
            }
        });
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        buttonParams.topMargin = dp(2);
        buttonParams.bottomMargin = dp(22);
        content.addView(checkButton, buttonParams);

        content.addView(sectionTitle("ابزارهای امنیتی"));

        addInfoCard(content, "مجوزهای برنامه‌ها",
                "بررسی مجوزهای حساس برنامه‌های نصب‌شده");
        addInfoCard(content, "برنامه‌های نصب‌شده",
                "مشاهده فهرست برنامه‌های دستگاه");
        addInfoCard(content, "قفل صفحه",
                "نمایش وضعیت تنظیم قفل صفحه");
        addInfoCard(content, "وضعیت سیستم",
                "نمایش نسخه اندروید و وصله امنیتی");

        TextView footer = text(
                "فناوری ایران‌زمین  •  نسخه ۱.۰",
                12, COLOR_MUTED, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        footerParams.topMargin = dp(18);
        content.addView(footer, footerParams);

        scrollView.addView(content);
        page.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(page);
    }

    private void addInfoCard(LinearLayout parent, String title, String detail) {
        MaterialCardView item = card();
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dp(16), dp(15), dp(16), dp(15));

        inner.addView(text(title, 16, COLOR_TEXT, true));

        TextView description = text(detail, 13, COLOR_MUTED, false);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = dp(6);
        inner.addView(description, descriptionParams);

        item.addView(inner);
        addCard(parent, item, 12);
    }

    private MaterialCardView card() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(COLOR_SURFACE);
        card.setRadius(dp(16));
        card.setCardElevation(dp(2));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(42, 59, 82));
        return card;
    }

    private void addCard(LinearLayout parent, MaterialCardView card, int bottomMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(bottomMargin);
        parent.addView(card, params);
    }

    private TextView sectionTitle(String value) {
        TextView title = text(value, 18, COLOR_TEXT, true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(14);
        title.setLayoutParams(params);
        return title;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.RIGHT);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
