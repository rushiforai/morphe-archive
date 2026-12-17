package app.template.extension;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * On-device configuration activity launched when adding or reconfiguring any custom Clue widget.
 * Lets the user pick per-widget (or global) theme, auto system dark mode, and background opacity
 * with a live preview.
 */
@SuppressWarnings("unused")
public class ClueWidgetConfigActivity extends Activity {

    private static final String[][] THEMES = new String[][]{
            {"auto", "Auto (System)", "Follows Day / Night"},
            {"clue", "Clue Native", "Warm cream & charcoal"},
            {"dark", "Clue Dark", "Soft charcoal card"},
            {"amoled", "AMOLED Black", "Pure black & crisp ink"},
            {"transparent", "Transparent", "Clear over wallpaper"},
            {"material_you", "Material You", "Dynamic Android colors"},
    };

    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private String selectedTheme = "auto";
    private int selectedOpacity = 100;
    private boolean isNightUi;

    private final List<ThemeCard> themeCards = new ArrayList<>();
    private ClueWidgetBridge.Snapshot previewSnap;

    // Live preview views
    private LinearLayout previewCard;
    private ImageView previewRing;
    private TextView previewHeader;
    private TextView previewBadge;
    private TextView previewSub;
    private ImageView previewBar;
    private LinearLayout previewTile1;
    private LinearLayout previewTile2;
    private TextView previewTile1Label;
    private TextView previewTile1Val;
    private TextView previewTile2Label;
    private TextView previewTile2Val;
    private TextView opacityLabel;
    private SeekBar opacitySeek;

    private static final class ThemeCard {
        final String key;
        final LinearLayout container;
        final TextView title;
        final TextView subtitle;

        ThemeCard(String key, LinearLayout container, TextView title, TextView subtitle) {
            this.key = key;
            this.container = container;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setResult(RESULT_CANCELED);

        Intent intent = getIntent();
        if (intent != null) {
            appWidgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
            );
        }
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        selectedTheme = ClueWidgetBridge.getWidgetTheme(this, appWidgetId);
        selectedOpacity = ClueWidgetBridge.getWidgetOpacity(this, appWidgetId);
        isNightUi = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;

        ClueWidgetBridge.Snapshot live = ClueWidgetBridge.computeSnapshot(this);
        previewSnap = live.synced ? live : new ClueWidgetBridge.Snapshot(
                "Period in 10 days",
                "Cycle Day 14 of 24",
                "Fertile",
                "fertile",
                "D14 \u00B7 -10d",
                "Period in 10 days",
                "Apr 28 \u00B7 10d",
                "Apr 12\u201317",
                "Cycle Day 14 of 24",
                14, 24, 5, 11, 16, 14, 21, 24, true
        );

        int pageBg = isNightUi ? 0xFF121216 : 0xFFF5F4EF;
        int pageText = isNightUi ? 0xFFFCFCF8 : 0xFF2B2B28;
        int pageMuted = isNightUi ? 0x99FCFCF8 : 0xFF78746E;
        try {
            getWindow().setStatusBarColor(pageBg);
        } catch (Throwable ignored) {
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(pageBg);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(28), dp(18), dp(24));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Title
        TextView titleView = new TextView(this);
        titleView.setText("Widget Theme");
        titleView.setTextColor(pageText);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        titleView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        root.addView(titleView);

        TextView descView = new TextView(this);
        descView.setText("Customize theme and opacity for this widget without re-patching.");
        descView.setTextColor(pageMuted);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = dp(4);
        descLp.bottomMargin = dp(16);
        root.addView(descView, descLp);

        // Live preview container (wallpaper-style gradient backdrop so opacity changes are obvious)
        FrameLayout previewBackdrop = new FrameLayout(this);
        GradientDrawable backdropBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF2B4C65, 0xFF6B4C7A, 0xFFC46C6E}
        );
        backdropBg.setCornerRadius(dp(26));
        previewBackdrop.setBackground(backdropBg);
        previewBackdrop.setPadding(dp(14), dp(14), dp(14), dp(14));
        previewBackdrop.addView(buildPreviewCard(), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.bottomMargin = dp(18);
        root.addView(previewBackdrop, previewLp);

        // Theme grid header
        TextView themeSection = new TextView(this);
        themeSection.setText("THEME");
        themeSection.setTextColor(pageMuted);
        themeSection.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        themeSection.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        secLp.bottomMargin = dp(8);
        root.addView(themeSection, secLp);

        // 2-column theme grid
        for (int i = 0; i < THEMES.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(8);
            row.addView(buildThemeOptionCard(THEMES[i][0], THEMES[i][1], THEMES[i][2], true));
            if (i + 1 < THEMES.length) {
                row.addView(buildThemeOptionCard(THEMES[i + 1][0], THEMES[i + 1][1], THEMES[i + 1][2], false));
            }
            root.addView(row, rowLp);
        }

        // Opacity control
        opacityLabel = new TextView(this);
        opacityLabel.setTextColor(pageText);
        opacityLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        opacityLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams opLblLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        opLblLp.topMargin = dp(10);
        root.addView(opacityLabel, opLblLp);

        opacitySeek = new SeekBar(this);
        opacitySeek.setMax(20); // 0..100 in 5% steps
        opacitySeek.setProgress(Math.round(selectedOpacity / 5f));
        opacitySeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedOpacity = progress * 5;
                updatePreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seekLp.topMargin = dp(6);
        seekLp.bottomMargin = dp(12);
        root.addView(opacitySeek, seekLp);

        // Apply to all checkbox
        final CheckBox applyAllBox = new CheckBox(this);
        applyAllBox.setText("Apply style to all Clue widgets");
        applyAllBox.setTextColor(pageText);
        applyAllBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        LinearLayout.LayoutParams chkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chkLp.bottomMargin = dp(20);
        root.addView(applyAllBox, chkLp);

        // Action buttons
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button cancelBtn = new Button(this);
        cancelBtn.setText("Cancel");
        cancelBtn.setAllCaps(false);
        cancelBtn.setTextColor(pageText);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setCornerRadius(dp(16));
        cancelBg.setColor(isNightUi ? 0xFF26262D : 0xFFE8E6DF);
        cancelBtn.setBackground(cancelBg);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        cancelLp.rightMargin = dp(6);
        btnRow.addView(cancelBtn, cancelLp);

        Button saveBtn = new Button(this);
        saveBtn.setText("Save Theme");
        saveBtn.setAllCaps(false);
        saveBtn.setTextColor(0xFFFFFFFF);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        saveBtn.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        GradientDrawable saveBg = new GradientDrawable();
        saveBg.setCornerRadius(dp(16));
        saveBg.setColor(0xFF1C7898);
        saveBtn.setBackground(saveBg);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClueWidgetBridge.saveWidgetStyle(
                        ClueWidgetConfigActivity.this,
                        appWidgetId,
                        selectedTheme,
                        selectedOpacity,
                        applyAllBox.isChecked()
                );
                ClueWidgetBridge.refreshAllWidgetsNow(ClueWidgetConfigActivity.this);
                Intent result = new Intent();
                result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
                setResult(RESULT_OK, result);
                finish();
            }
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, dp(46), 1.4f);
        saveLp.leftMargin = dp(6);
        btnRow.addView(saveBtn, saveLp);

        root.addView(btnRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(scroll);
        refreshThemeCardSelection();
        updatePreview();
    }

    private View buildPreviewCard() {
        previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        previewRing = new ImageView(this);
        previewRing.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(dp(68), dp(68));
        ringLp.rightMargin = dp(12);
        topRow.addView(previewRing, ringLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        previewHeader = new TextView(this);
        previewHeader.setText(previewSnap.dashHeader);
        previewHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        previewHeader.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        previewHeader.setMaxLines(1);
        headerRow.addView(previewHeader, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        previewBadge = new TextView(this);
        previewBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        previewBadge.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        previewBadge.setPadding(dp(9), dp(4), dp(9), dp(4));
        headerRow.addView(previewBadge);
        textCol.addView(headerRow);

        previewSub = new TextView(this);
        previewSub.setText(previewSnap.dashFooterLine);
        previewSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        previewSub.setMaxLines(1);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(4);
        textCol.addView(previewSub, subLp);

        topRow.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        previewCard.addView(topRow);

        previewBar = new ImageView(this);
        previewBar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(34));
        barLp.topMargin = dp(8);
        previewCard.addView(previewBar, barLp);

        LinearLayout tilesRow = new LinearLayout(this);
        tilesRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tilesLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tilesLp.topMargin = dp(8);

        previewTile1 = new LinearLayout(this);
        previewTile1.setOrientation(LinearLayout.VERTICAL);
        previewTile1.setPadding(dp(11), dp(8), dp(11), dp(8));
        previewTile1Label = makeTileLabel("NEXT PERIOD");
        previewTile1Val = makeTileValue(previewSnap.dashPeriodLine);
        previewTile1.addView(previewTile1Label);
        previewTile1.addView(previewTile1Val);
        LinearLayout.LayoutParams t1Lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t1Lp.rightMargin = dp(5);
        tilesRow.addView(previewTile1, t1Lp);

        previewTile2 = new LinearLayout(this);
        previewTile2.setOrientation(LinearLayout.VERTICAL);
        previewTile2.setPadding(dp(11), dp(8), dp(11), dp(8));
        previewTile2Label = makeTileLabel("FERTILE & CYCLE");
        previewTile2Val = makeTileValue(previewSnap.dashFertileLine);
        previewTile2.addView(previewTile2Label);
        previewTile2.addView(previewTile2Val);
        LinearLayout.LayoutParams t2Lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t2Lp.leftMargin = dp(5);
        tilesRow.addView(previewTile2, t2Lp);

        previewCard.addView(tilesRow, tilesLp);
        return previewCard;
    }

    private TextView makeTileLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        tv.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tv.setMaxLines(1);
        return tv;
    }

    private TextView makeTileValue(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tv.setMaxLines(1);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        tv.setLayoutParams(lp);
        return tv;
    }

    private View buildThemeOptionCard(final String key, String label, String sub, boolean isLeft) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView tvTitle = new TextView(this);
        tvTitle.setText(label);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tvTitle.setMaxLines(1);
        card.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(sub);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tvSub.setMaxLines(1);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(2);
        card.addView(tvSub, subLp);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedTheme = key;
                if ("transparent".equals(key)) {
                    selectedOpacity = 0;
                    opacitySeek.setProgress(0);
                } else if (selectedOpacity == 0) {
                    selectedOpacity = 100;
                    opacitySeek.setProgress(20);
                }
                refreshThemeCardSelection();
                updatePreview();
            }
        });

        themeCards.add(new ThemeCard(key, card, tvTitle, tvSub));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (isLeft) lp.rightMargin = dp(4);
        else lp.leftMargin = dp(4);
        card.setLayoutParams(lp);
        return card;
    }

    private void refreshThemeCardSelection() {
        int cardBg = isNightUi ? 0xFF1F1F26 : 0xFFFFFFFF;
        int selectedBg = isNightUi ? 0xFF203540 : 0xFFE6F3F8;
        int strokeNormal = isNightUi ? 0x26FFFFFF : 0xFFE0DDD6;
        int strokeSelected = 0xFF1C7898;
        int titleNormal = isNightUi ? 0xFFFCFCF8 : 0xFF2B2B28;
        int subNormal = isNightUi ? 0x99FCFCF8 : 0xFF78746E;

        for (ThemeCard tc : themeCards) {
            boolean active = tc.key.equals(selectedTheme);
            GradientDrawable gd = new GradientDrawable();
            gd.setCornerRadius(dp(14));
            gd.setColor(active ? selectedBg : cardBg);
            gd.setStroke(dp(active ? 2 : 1), active ? strokeSelected : strokeNormal);
            tc.container.setBackground(gd);
            tc.title.setTextColor(titleNormal);
            tc.subtitle.setTextColor(subNormal);
        }
    }

    private void updatePreview() {
        String effective = ClueWidgetBridge.resolveEffectiveTheme(this, selectedTheme);
        opacityLabel.setText("Background opacity: " + selectedOpacity + "%");

        int[] textColors = ClueWidgetBridge.resolveTextColors(this, effective);
        int bgRgb = resolvePreviewCardColor(effective);
        int bgStrokeRgb = resolvePreviewBorderColor(effective);
        int tileRgb = resolvePreviewTileColor(effective);
        int alpha = Math.round(selectedOpacity * 2.55f);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(dp(22));
        cardBg.setColor(withAlpha(bgRgb, alpha));
        if (alpha > 10) {
            cardBg.setStroke(dp(1), withAlpha(bgStrokeRgb, Math.min(alpha, Color.alpha(bgStrokeRgb))));
        }
        previewCard.setBackground(cardBg);

        int tileAlpha = "transparent".equals(effective)
                ? Math.max(46, Math.round(alpha * 0.65f))
                : Math.max(36, Math.round(alpha * 0.85f));
        GradientDrawable t1Bg = new GradientDrawable();
        t1Bg.setCornerRadius(dp(14));
        t1Bg.setColor(withAlpha(tileRgb, tileAlpha));
        previewTile1.setBackground(t1Bg);

        GradientDrawable t2Bg = new GradientDrawable();
        t2Bg.setCornerRadius(dp(14));
        t2Bg.setColor(withAlpha(tileRgb, tileAlpha));
        previewTile2.setBackground(t2Bg);

        previewHeader.setTextColor(textColors[0]);
        previewSub.setTextColor(textColors[1]);
        previewTile1Label.setTextColor(textColors[2]);
        previewTile1Val.setTextColor(textColors[0]);
        previewTile2Label.setTextColor(textColors[2]);
        previewTile2Val.setTextColor(textColors[0]);

        if (previewSnap.phaseBadge != null && !previewSnap.phaseBadge.isEmpty()) {
            previewBadge.setVisibility(View.VISIBLE);
            previewBadge.setText(previewSnap.phaseBadge);
            int accent = ClueWidgetGraphs.phaseAccentColor(effective, previewSnap.phaseKey);
            previewBadge.setTextColor(accent);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(dp(12));
            badgeBg.setColor(withAlpha(accent, 42));
            previewBadge.setBackground(badgeBg);
        } else {
            previewBadge.setVisibility(View.GONE);
        }

        previewRing.setImageBitmap(ClueWidgetGraphs.renderCycleRing(previewSnap, effective, 200, true));
        previewBar.setImageBitmap(ClueWidgetGraphs.renderLabeledTimelineBar(previewSnap, effective, 560, 74));
    }

    private int resolvePreviewCardColor(String effective) {
        if ("dark".equals(effective)) return 0xFF1B1B20;
        if ("amoled".equals(effective)) return 0xFF000000;
        if ("transparent".equals(effective)) return 0xFF16161B;
        if ("material_you".equals(effective)) {
            return ClueWidgetBridge.resolveSystemColor(this, "system_neutral1_900", 0xFF202024);
        }
        return 0xFFFCFCF8;
    }

    private int resolvePreviewBorderColor(String effective) {
        if ("dark".equals(effective) || "amoled".equals(effective) || "transparent".equals(effective)) {
            return 0x33FFFFFF;
        }
        if ("material_you".equals(effective)) {
            return ClueWidgetBridge.resolveSystemColor(this, "system_accent1_500", 0xFF5CC8E8);
        }
        return 0xFFE6E4DE;
    }

    private int resolvePreviewTileColor(String effective) {
        if ("dark".equals(effective)) return 0xFF26262D;
        if ("amoled".equals(effective)) return 0xFF141418;
        if ("transparent".equals(effective)) return 0xFF000000;
        if ("material_you".equals(effective)) {
            return ClueWidgetBridge.resolveSystemColor(this, "system_neutral1_800", 0xFF2B2B30);
        }
        return 0xFFF3F1EB;
    }

    private static int withAlpha(int color, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
