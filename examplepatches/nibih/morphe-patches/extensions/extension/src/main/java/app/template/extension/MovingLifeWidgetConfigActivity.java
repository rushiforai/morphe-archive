package app.template.extension;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Arrays;
import java.util.Locale;

/**
 * On-device Material 3 widget theme & opacity configurator for MovingLife home-screen widgets.
 * Supports both per-widget configuration (via launcher reconfigure) and global default editing
 * (launched directly from Account & Companion -> Widget style defaults).
 */
@SuppressWarnings("unused")
public class MovingLifeWidgetConfigActivity extends Activity {

    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private boolean globalDefaultsMode = false;
    private String selectedTheme = "auto";
    private int selectedOpacity = 100;

    private LinearLayout previewCard;
    private TextView previewWeight;
    private TextView previewDelta;
    private TextView previewDate;
    private TextView previewMetrics;
    private ImageView previewChart;
    private TextView opacityLabel;
    private TextView[] themePills;
    private MovingLifeThemeEngine.LabPalette uiP;
    private MovingLifeWidgetBridge.Snapshot snap;

    private static final String[] THEME_KEYS = {"auto", "amoled", "midnight", "light", "transparent"};
    private static final String[] THEME_LABELS = {"Auto", "AMOLED", "Dark", "Light", "Clear"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setResult(RESULT_CANCELED);
        MovingLifeWidgetBridge.init(this);
        snap = MovingLifeWidgetBridge.computeSnapshot(this);
        MovingLifeWidgetBridge.bootstrapAsync(this, false, null);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            appWidgetId = intent.getExtras().getInt(
                    AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            globalDefaultsMode = intent.getBooleanExtra("ml_global_defaults", false);
        }
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID && !globalDefaultsMode) {
            finish();
            return;
        }

        uiP = MovingLifeThemeEngine.palette(this);
        MovingLifeThemeEngine.applySystemBars(this, uiP);
        selectedTheme = MovingLifePrefs.getWidgetTheme(this, globalDefaultsMode ? 0 : appWidgetId);
        selectedOpacity = MovingLifePrefs.getWidgetOpacity(this, globalDefaultsMode ? 0 : appWidgetId);
        snap = MovingLifeWidgetBridge.computeSnapshot(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(uiP.bg);
        scroll.setFillViewport(true);

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(42), dp(18), dp(28));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int top = Math.max(dp(32), insets.getSystemWindowInsetTop() + dp(14));
                int bot = Math.max(dp(24), insets.getSystemWindowInsetBottom() + dp(18));
                root.setPadding(dp(18), top, dp(18), bot);
                return insets;
            }
        });

        TextView title = new TextView(this);
        title.setText(globalDefaultsMode ? "Widget style defaults" : "Configure widget");
        title.setTextColor(uiP.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Choose surface theme and background transparency");
        sub.setTextColor(uiP.textSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(4);
        subLp.bottomMargin = dp(18);
        root.addView(sub, subLp);

        // Live Preview Backdrop
        LinearLayout previewStage = new LinearLayout(this);
        previewStage.setOrientation(LinearLayout.VERTICAL);
        previewStage.setPadding(dp(14), dp(18), dp(14), dp(18));
        previewStage.setBackground(MovingLifeThemeEngine.roundedCard(uiP.surfaceElevated, 0, dp(24), 0));

        previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout pTop = new LinearLayout(this);
        pTop.setOrientation(LinearLayout.HORIZONTAL);
        pTop.setGravity(Gravity.CENTER_VERTICAL);

        previewWeight = new TextView(this);
        previewWeight.setText(snap.synced ? snap.weightText : "68.4 kg");
        previewWeight.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        previewWeight.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        pTop.addView(previewWeight);

        previewDelta = new TextView(this);
        previewDelta.setText(snap.synced && !snap.deltaText.isEmpty() ? snap.deltaText : "-0.3 kg");
        previewDelta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        previewDelta.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dLp.leftMargin = dp(10);
        pTop.addView(previewDelta, dLp);

        previewDate = new TextView(this);
        previewDate.setText(snap.synced ? snap.dateText : "Goal 66.0 kg · 62%");
        previewDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        previewDate.setGravity(Gravity.END);
        pTop.addView(previewDate, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        previewCard.addView(pTop);

        previewMetrics = new TextView(this);
        previewMetrics.setText(snap.synced ? snap.metricsLine : "Fat 16.2% · Muscle 52.1% · 1640 kcal");
        previewMetrics.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.topMargin = dp(4);
        previewCard.addView(previewMetrics, mLp);

        previewChart = new ImageView(this);
        previewChart.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        cLp.topMargin = dp(8);
        previewCard.addView(previewChart, cLp);

        previewStage.addView(previewCard);
        LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        psLp.bottomMargin = dp(18);
        root.addView(previewStage, psLp);

        root.addView(makeSectionLabel("Surface style"));
        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        themePills = new TextView[THEME_KEYS.length];
        for (int i = 0; i < THEME_KEYS.length; i++) {
            final int idx = i;
            TextView tv = new TextView(this);
            tv.setText(THEME_LABELS[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setMinimumHeight(dp(44));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(4), dp(10), dp(4), dp(10));
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedTheme = THEME_KEYS[idx];
                    if ("transparent".equals(selectedTheme)) {
                        selectedOpacity = 0;
                    } else if (selectedOpacity == 0) {
                        selectedOpacity = 100;
                    }
                    updatePreview();
                }
            });
            themePills[i] = tv;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(5);
            pillRow.addView(tv, lp);
        }
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.topMargin = dp(8);
        prLp.bottomMargin = dp(18);
        root.addView(pillRow, prLp);

        opacityLabel = makeSectionLabel("Background opacity: " + selectedOpacity + "%");
        root.addView(opacityLabel);

        final SeekBar seek = new SeekBar(this);
        seek.setMax(100);
        seek.setProgress(selectedOpacity);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedOpacity = progress;
                updatePreview();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        LinearLayout.LayoutParams skLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        skLp.topMargin = dp(6);
        skLp.bottomMargin = dp(14);
        root.addView(seek, skLp);

        final CheckBox applyAll = new CheckBox(this);
        applyAll.setText("Apply to all MovingLife widgets");
        applyAll.setTextColor(uiP.textSecondary);
        applyAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        if (globalDefaultsMode) {
            applyAll.setChecked(true);
            applyAll.setVisibility(View.GONE);
        }
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cbLp.bottomMargin = dp(18);
        root.addView(applyAll, cbLp);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = new TextView(this);
        cancelBtn.setText("Cancel");
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setMinimumHeight(dp(48));
        cancelBtn.setTextColor(uiP.textPrimary);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        cancelBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        cancelBtn.setBackground(MovingLifeThemeEngine.roundedCard(uiP.surfaceElevated, 0, dp(14), 0));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.rightMargin = dp(6);
        footer.addView(cancelBtn, clp);

        TextView saveBtn = new TextView(this);
        saveBtn.setText("Save");
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setMinimumHeight(dp(48));
        saveBtn.setTextColor(uiP.onAccent);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        saveBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        saveBtn.setBackground(MovingLifeThemeEngine.roundedCard(uiP.accent, 0, dp(14), 0));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MovingLifePrefs.saveWidgetStyle(
                        MovingLifeWidgetConfigActivity.this,
                        globalDefaultsMode ? 0 : appWidgetId,
                        selectedTheme, selectedOpacity, globalDefaultsMode || applyAll.isChecked());
                MovingLifeWidgetBridge.refreshAllWidgets(MovingLifeWidgetConfigActivity.this);
                if (!globalDefaultsMode) {
                    Intent result = new Intent();
                    result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
                    setResult(RESULT_OK, result);
                }
                finish();
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.leftMargin = dp(6);
        footer.addView(saveBtn, slp);
        root.addView(footer);

        setContentView(scroll);
        updatePreview();
        scroll.requestApplyInsets();
    }

    private void updatePreview() {
        for (int i = 0; i < THEME_KEYS.length; i++) {
            boolean sel = THEME_KEYS[i].equals(selectedTheme);
            themePills[i].setTextColor(sel ? uiP.onPrimaryContainer : uiP.textSecondary);
            themePills[i].setBackground(MovingLifeThemeEngine.roundedCard(
                    sel ? uiP.primaryContainer : uiP.surface, 0, dp(12), 0));
        }
        opacityLabel.setText(String.format(Locale.US, "Background opacity: %d%%", selectedOpacity));

        boolean dark = resolveDark(selectedTheme);
        int baseFill;
        if ("amoled".equals(selectedTheme)) {
            baseFill = 0x050608;
        } else if ("midnight".equals(selectedTheme) || ("auto".equals(selectedTheme) && dark)) {
            baseFill = 0x171E1E;
        } else if ("transparent".equals(selectedTheme)) {
            baseFill = 0x050608;
        } else {
            baseFill = 0xFFFFFF;
        }
        int alpha = Math.round(selectedOpacity * 2.55f);
        int fill = (alpha << 24) | baseFill;
        previewCard.setBackground(MovingLifeThemeEngine.roundedCard(fill, alpha > 15 ? 0 : 0x26FFFFFF, dp(22), alpha > 15 ? 0 : dp(1)));

        int titleCol = dark ? 0xFFE8F0EF : 0xFF161D1D;
        int subCol = dark ? 0xB8E8F0EF : 0xFF5A6867;
        int accCol = MovingLifeWeightWidgetProvider.resolveWidgetAccent(this, dark);

        previewWeight.setTextColor(titleCol);
        previewDelta.setTextColor(accCol);
        previewDate.setTextColor(subCol);
        previewMetrics.setTextColor(subCol);

        java.util.List<Float> sample = (snap.history != null && snap.history.size() >= 2)
                ? snap.history
                : Arrays.asList(69.5f, 69.2f, 69.4f, 68.9f, 68.7f, 68.4f);
        Bitmap bmp = MovingLifeWidgetBridge.renderSparkline(sample, dark, accCol, 480, 68);
        previewChart.setImageBitmap(bmp);
    }

    private boolean resolveDark(String theme) {
        if ("light".equals(theme)) return false;
        if ("amoled".equals(theme) || "midnight".equals(theme) || "transparent".equals(theme)) return true;
        return MovingLifeWidgetBridge.isDarkMode(this);
    }

    private TextView makeSectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(uiP.textSecondary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return tv;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
