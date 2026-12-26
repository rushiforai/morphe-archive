package com.caltcoder.snapchat;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Native settings activity for Morphe Snapchat patches.
 * Displays toggles for enabled patches, styled to match Snapchat's design language.
 */
public final class SettingsActivity extends Activity {
    private static final String META_PREFIX = "com.caltcoder.snapchat.feature.";

    private static final String[][][] SECTIONS = {
            {
                    {"Media & Downloads"},
                    {Features.MEDIA_DOWNLOAD, "Download Snaps & Stories", "Save media without watermark or sender notification"},
                    {Features.CLEAN_LINKS, "Clean tracking links", "Strip share_id and tracking parameters from URLs"},
            },
            {
                    {"Privacy & Stealth"},
                    {Features.STEALTH_MODE, "Stealth Mode", "Prevent screenshot and screen recording detection alerts"},
                    {Features.ADS, "Disable ads", "Block ads, sponsored stories, and telemetry"},
                    {Features.LOCATION, "Disable location", "Prevent Snapchat reading your location"},
            },
            {
                    {"Appearance"},
                    {Features.AMOLED, "AMOLED black", "Pure black #000000 dark theme"},
            },
            {
                    {"Feed & Upsells"},
                    {Features.HIDE_UPSELLS, "Hide Snapchat+ upsells", "Remove plus promo banners and subscription cards"},
                    {Features.MY_AI, "Hide My AI", "Removes the My AI row from Chat list"},
                    {Features.TEAM_SNAPCHAT, "Hide Team Snapchat", "Removes the Team Snapchat row from Chat list"},
            },
            {
                    {"Navigation Tabs"},
                    {Features.MAP_TAB, "Remove Map tab", "Removes the Snap Map tab from bar"},
                    {Features.STORIES_TAB, "Remove Stories tab", "Removes the Stories tab from bar"},
                    {Features.SPOTLIGHT_TAB, "Remove Spotlight tab", "Removes the Spotlight tab from bar"},
                    {Features.GAMES_TAB, "Remove Games tab", "Removes the Games tab from bar"},
            },
    };

    private int background;
    private int text;
    private int secondaryText;
    private int card;
    private int separator;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = Features.prefs(this);

        boolean dark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? 0xFF000000 : 0xFFF7F7F7;
        text = dark ? 0xFFFFFFFF : 0xFF121212;
        secondaryText = dark ? 0xFF9E9E9E : 0xFF757575;
        card = dark ? 0xFF1E1E1E : 0xFFFFFFFF;
        separator = dark ? 0xFF2A2A2A : 0xFFEEEEEE;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);

        root.addView(header());

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = Style.dp(this, 16);
        content.setPadding(pad, pad, pad, pad * 2);

        ApplicationInfo appInfo = null;
        try {
            appInfo = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
        } catch (Exception ignored) {}

        for (String[][] section : SECTIONS) {
            LinearLayout sectionView = section(section, appInfo);
            if (sectionView.getChildCount() > 1) { // Header + at least one item
                content.addView(sectionView);
            }
        }

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
    }

    private View header() {
        FrameLayout header = new FrameLayout(this);
        header.setBackgroundColor(card);
        int height = Style.dp(this, 56);

        TextView title = new TextView(this);
        title.setText("Morphe Patch Settings");
        title.setTextColor(text);
        title.setTextSize(18);
        Style.font(title, Style.BOLD);
        FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.gravity = Gravity.CENTER;
        header.addView(title, titleParams);

        TextView back = new TextView(this);
        back.setText("X");
        back.setTextColor(text);
        back.setTextSize(20);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> finish());
        int btnSize = Style.dp(this, 48);
        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(btnSize, btnSize);
        backParams.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
        backParams.leftMargin = Style.dp(this, 8);
        header.addView(back, backParams);

        return header;
    }

    private LinearLayout section(String[][] section, ApplicationInfo appInfo) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Style.dp(this, 20);
        layout.setLayoutParams(params);

        TextView header = new TextView(this);
        header.setText(section[0][0].toUpperCase());
        header.setTextColor(secondaryText);
        header.setTextSize(12);
        Style.font(header, Style.BOLD);
        header.setPadding(Style.dp(this, 8), 0, 0, Style.dp(this, 8));
        layout.addView(header);

        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = Style.pill(card, Style.dp(this, 16));
        cardLayout.setBackground(cardBg);

        boolean hasItem = false;
        for (int i = 1; i < section.length; i++) {
            String key = section[i][0];
            String title = section[i][1];
            String subtitle = section[i][2];

            // If metadata is present, check if patch is included
            if (appInfo != null && appInfo.metaData != null) {
                if (!appInfo.metaData.getBoolean(META_PREFIX + key, true)) {
                    continue;
                }
            }

            if (hasItem) {
                View div = new View(this);
                div.setBackgroundColor(separator);
                cardLayout.addView(div, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }

            cardLayout.addView(item(key, title, subtitle));
            hasItem = true;
        }

        layout.addView(cardLayout);
        return layout;
    }

    private View item(String key, String titleText, String subtitleText) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Style.dp(this, 16);
        int padV = Style.dp(this, 14);
        row.setPadding(padH, padV, padH, padV);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        texts.setLayoutParams(textParams);

        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextColor(text);
        title.setTextSize(16);
        Style.font(title, Style.MEDIUM);
        texts.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView subtitle = new TextView(this);
            subtitle.setText(subtitleText);
            subtitle.setTextColor(secondaryText);
            subtitle.setTextSize(13);
            texts.addView(subtitle);
        }

        row.addView(texts);

        Switch sw = new Switch(this);
        sw.setChecked(Features.isOn(key));
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(key, isChecked).apply();
        });
        row.addView(sw);

        row.setOnClickListener(v -> sw.toggle());
        return row;
    }
}
