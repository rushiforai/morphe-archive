package app.morphe.extension.vtmgo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Native dark/AMOLED Settings Dialog for M-Patches on VTM GO.
 * Provides both the full M-Patches Settings menu and a focused Player Settings sheet.
 */
public final class VtmGoSettingsDialog {

    private static final float[] SUBTITLE_SCALES = {0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f};
    private static final String[] SUBTITLE_SCALE_LABELS = {
            "75% (Small)", "100% (Default)", "125%", "150% (Large)", "175%", "200% (XL)"
    };

    private static final int[] SUBTITLE_OPACITIES = {0, 25, 50, 66, 85, 100};
    private static final String[] SUBTITLE_OPACITY_LABELS = {
            "0% (Transparent)", "25%", "50%", "66% (Default)", "85%", "100% (Solid Black)"
    };

    private VtmGoSettingsDialog() {
    }

    /**
     * Focused Player Settings dialog opened directly from the ⚙ button inside VTM GO's player controls bar.
     */
    public static void showPlayerSettings(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        VtmGoSettings.init(activity);

        float d = activity.getResources().getDisplayMetrics().density;
        boolean amoled = VtmGoSettings.isAmoledThemeEnabled();
        int bgColor = amoled ? Color.BLACK : 0xFF14121D;
        int cardColor = amoled ? 0xFF0E0E12 : 0xFF1E1B2B;

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setBackgroundColor(bgColor);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (16 * d));
        scrollView.addView(root);

        TextView title = new TextView(activity);
        title.setText("Player Settings");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, (int) (8 * d));
        root.addView(title);

        addPlayerRows(activity, root, d, cardColor);
        addSubtitleRows(activity, root, d, cardColor);

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(scrollView)
                .setPositiveButton("Done", null)
                .setNeutralButton("All M-Patches", (dlg, which) -> show(activity))
                .create();
        dialog.show();
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        VtmGoSettings.init(activity);

        float d = activity.getResources().getDisplayMetrics().density;
        boolean amoled = VtmGoSettings.isAmoledThemeEnabled();
        int bgColor = amoled ? Color.BLACK : 0xFF14121D;
        int cardColor = amoled ? 0xFF0E0E12 : 0xFF1E1B2B;
        int accentColor = 0xFF7C4DFF;

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setBackgroundColor(bgColor);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (20 * d));
        scrollView.addView(root);

        // Header
        TextView title = new TextView(activity);
        title.setText("M-Patches Settings");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setText("M-Patches v" + VtmGoSettings.PATCHES_VERSION + " • Tip: long-press Profile tab anytime");
        subtitle.setTextColor(0xFFA0A0B2);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setPadding(0, (int) (2 * d), 0, (int) (12 * d));
        root.addView(subtitle);

        // 1. Player & Playback
        addSectionHeader(activity, root, d, "PLAYER & PLAYBACK");

        addSwitchRow(activity, root, d, cardColor,
                "Player settings button",
                "Show ⚙ button inside VTM GO's player controls bar",
                VtmGoSettings.KEY_PLAYER_OVERLAY, true, null);

        addPlayerRows(activity, root, d, cardColor);

        // 2. Subtitles
        addSectionHeader(activity, root, d, "SUBTITLES");
        addSubtitleRows(activity, root, d, cardColor);

        // 3. UI & VTM GO+ Cleanup
        addSectionHeader(activity, root, d, "UI & VTM GO+ CLEANUP");

        addSwitchRow(activity, root, d, cardColor,
                "AMOLED pure-black theme (#000000)",
                "True black backgrounds & surfaces (restart app to fully apply)",
                VtmGoSettings.KEY_AMOLED_THEME, false,
                checked -> Toast.makeText(activity, "Restart VTM GO to apply AMOLED theme", Toast.LENGTH_SHORT).show());

        addSwitchRow(activity, root, d, cardColor,
                "Hide VTM GO+ upsell banners",
                "Hide top & mid-page promotional banners and marketing billboards",
                VtmGoSettings.KEY_HIDE_UPSELL_BANNERS, true, null);

        addSwitchRow(activity, root, d, cardColor,
                "Hide 'Exclusief met VTM GO+' rows",
                "Hide VTM GO+ exclusive promo rows from the homepage",
                VtmGoSettings.KEY_HIDE_EXCLUSIVE_PLUS_ROWS, true, null);

        addSwitchRow(activity, root, d, cardColor,
                "Hide paywalled catalog rows",
                "Hide rows marked with a VTM GO+ paywall badge",
                VtmGoSettings.KEY_HIDE_PAYWALLED_ITEMS, false, null);

        addSwitchRow(activity, root, d, cardColor,
                "Disable auto-play next episode",
                "Stop automatic countdown to the next episode",
                VtmGoSettings.KEY_DISABLE_AUTOPLAY_NEXT, false, null);

        addSwitchRow(activity, root, d, cardColor,
                "Disable end-of-episode promos",
                "Hide post-playback recommendation carousel",
                VtmGoSettings.KEY_DISABLE_END_RECOMMENDATIONS, false, null);

        // 4. Navigation
        addSectionHeader(activity, root, d, "NAVIGATION (TABS LIVE • STARTUP AFTER RESTART)");

        addSelectorRow(activity, root, d, cardColor,
                "Custom startup tab (after restart)",
                startupLabelFor(VtmGoSettings.getStartupTab()),
                VtmGoSettings.STARTUP_LABELS,
                findStringIndex(VtmGoSettings.STARTUP_VALUES, VtmGoSettings.getStartupTab(), 0),
                idx -> {
                    VtmGoSettings.putString(VtmGoSettings.KEY_STARTUP_TAB, VtmGoSettings.STARTUP_VALUES[idx]);
                    Toast.makeText(activity, "Restart VTM GO to apply startup tab", Toast.LENGTH_SHORT).show();
                    return VtmGoSettings.STARTUP_LABELS[idx];
                });

        addSwitchRow(activity, root, d, cardColor,
                "Hide Trending / Shorties tab",
                "Hide Trending from the bottom navigation bar",
                VtmGoSettings.KEY_HIDE_TAB_TRENDING, false,
                checked -> VtmGoUiHooks.refreshNavigationBar());

        addSwitchRow(activity, root, d, cardColor,
                "Hide Live TV tab",
                "Hide Live TV from the bottom navigation bar",
                VtmGoSettings.KEY_HIDE_TAB_LIVE, false,
                checked -> VtmGoUiHooks.refreshNavigationBar());

        addSwitchRow(activity, root, d, cardColor,
                "Hide Downloads tab",
                "Hide Downloads from the bottom navigation bar",
                VtmGoSettings.KEY_HIDE_TAB_DOWNLOADS, false,
                checked -> VtmGoUiHooks.refreshNavigationBar());

        // 5. System & QoL
        addSectionHeader(activity, root, d, "SYSTEM & QUALITY OF LIFE");

        addSwitchRow(activity, root, d, cardColor,
                "Unlock free rotation",
                "Allow portrait & landscape rotation on all screens and tablets",
                VtmGoSettings.KEY_UNLOCK_ROTATION, false, null);

        // 6. Clean GitHub Star Support Card + Version Footer
        addSectionHeader(activity, root, d, "SUPPORT");
        addGitHubStarCard(activity, root, d, accentColor);

        TextView versionFooter = new TextView(activity);
        versionFooter.setText("M-Patches v" + VtmGoSettings.PATCHES_VERSION + " • by MORGANlTE");
        versionFooter.setTextColor(0xFF727082);
        versionFooter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        versionFooter.setGravity(Gravity.CENTER);
        versionFooter.setPadding(0, (int) (12 * d), 0, (int) (4 * d));
        root.addView(versionFooter);

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(scrollView)
                .setPositiveButton("Done", null)
                .create();
        dialog.show();
    }

    private static void addPlayerRows(Activity activity, LinearLayout root, float d, int cardColor) {
        addSelectorRow(activity, root, d, cardColor,
                "Seek interval (skip / double-tap)",
                VtmGoSettings.getInt(VtmGoSettings.KEY_SEEK_INTERVAL_SEC, 10) + "s",
                VtmGoSettings.SEEK_INTERVAL_LABELS,
                findIntIndex(VtmGoSettings.SEEK_INTERVAL_VALUES,
                        VtmGoSettings.getInt(VtmGoSettings.KEY_SEEK_INTERVAL_SEC, 10), 1),
                idx -> {
                    int val = VtmGoSettings.SEEK_INTERVAL_VALUES[idx];
                    VtmGoSettings.putInt(VtmGoSettings.KEY_SEEK_INTERVAL_SEC, val);
                    return val + "s";
                });

        addSelectorRow(activity, root, d, cardColor,
                "Aspect ratio / Zoom",
                VtmGoSettings.ASPECT_LABELS[clamp(VtmGoSettings.getAspectRatioMode(), 0, VtmGoSettings.ASPECT_LABELS.length - 1)],
                VtmGoSettings.ASPECT_LABELS,
                VtmGoSettings.getAspectRatioMode(),
                idx -> {
                    VtmGoPlayerController.setAspectRatioMode(idx);
                    return VtmGoSettings.ASPECT_LABELS[idx];
                });

        addSelectorRow(activity, root, d, cardColor,
                "Video quality preference",
                qualityLabelFor(VtmGoSettings.getVideoQualityMode()),
                VtmGoSettings.QUALITY_LABELS,
                findIntIndex(VtmGoSettings.QUALITY_VALUES, VtmGoSettings.getVideoQualityMode(), 1),
                idx -> {
                    int val = VtmGoSettings.QUALITY_VALUES[idx];
                    VtmGoPlayerController.setVideoQualityMode(val);
                    return VtmGoSettings.QUALITY_LABELS[idx];
                });
    }

    private static void addSubtitleRows(Activity activity, LinearLayout root, float d, int cardColor) {
        addSwitchRow(activity, root, d, cardColor,
                "Persist subtitles across episodes",
                "Remember subtitle on/off state and language for next videos",
                VtmGoSettings.KEY_PERSIST_SUBTITLES, true, null);

        addSelectorRow(activity, root, d, cardColor,
                "Subtitle text size",
                Math.round(VtmGoSettings.getSubtitleScale() * 100) + "%",
                SUBTITLE_SCALE_LABELS,
                findFloatIndex(SUBTITLE_SCALES, VtmGoSettings.getSubtitleScale(), 1),
                idx -> {
                    float val = SUBTITLE_SCALES[idx];
                    VtmGoSettings.putFloat(VtmGoSettings.KEY_SUBTITLE_SCALE, val);
                    VtmGoPlayerController.refreshActiveSubtitles();
                    return Math.round(val * 100) + "%";
                });

        addSelectorRow(activity, root, d, cardColor,
                "Subtitle background opacity",
                VtmGoSettings.getSubtitleBgOpacity() + "%",
                SUBTITLE_OPACITY_LABELS,
                findIntIndex(SUBTITLE_OPACITIES, VtmGoSettings.getSubtitleBgOpacity(), 3),
                idx -> {
                    int val = SUBTITLE_OPACITIES[idx];
                    VtmGoSettings.putInt(VtmGoSettings.KEY_SUBTITLE_BG_OPACITY, val);
                    VtmGoPlayerController.refreshActiveSubtitles();
                    return val + "%";
                });
    }

    private static void addGitHubStarCard(Activity activity, LinearLayout root, float d, int accentColor) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1D1733);
        bg.setStroke((int) (1 * d), accentColor);
        bg.setCornerRadius(12 * d);
        card.setBackground(bg);

        TextView desc = new TextView(activity);
        desc.setText("Support us by leaving a like");
        desc.setTextColor(0xFFE5E2F5);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        descLp.rightMargin = (int) (10 * d);
        desc.setLayoutParams(descLp);
        card.addView(desc);

        TextView starBtn = new TextView(activity);
        starBtn.setText("★  M-Patches");
        starBtn.setTextColor(Color.WHITE);
        starBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        starBtn.setTypeface(Typeface.DEFAULT_BOLD);
        starBtn.setGravity(Gravity.CENTER);
        starBtn.setPadding((int) (14 * d), (int) (8 * d), (int) (14 * d), (int) (8 * d));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(accentColor);
        btnBg.setCornerRadius(20 * d);
        starBtn.setBackground(btnBg);

        android.view.View.OnClickListener openRepo = v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(VtmGoSettings.REPO_URL));
                activity.startActivity(intent);
            } catch (Throwable ignored) {
                Toast.makeText(activity, VtmGoSettings.REPO_URL, Toast.LENGTH_LONG).show();
            }
        };
        starBtn.setOnClickListener(openRepo);
        card.setOnClickListener(openRepo);
        card.addView(starBtn);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (4 * d);
        root.addView(card, lp);
    }

    private static void addSectionHeader(Activity activity, LinearLayout root, float d, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(0xFF9F84FF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding((int) (4 * d), (int) (14 * d), 0, (int) (6 * d));
        root.addView(tv);
    }

    private interface OnToggle {
        void onChanged(boolean checked);
    }

    private static void addSwitchRow(
            Activity activity,
            LinearLayout root,
            float d,
            int cardColor,
            String titleText,
            String descText,
            String prefKey,
            boolean defaultValue,
            OnToggle onToggle
    ) {
        LinearLayout row = createRowCard(activity, d, cardColor);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.rightMargin = (int) (10 * d);
        textCol.setLayoutParams(textLp);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        textCol.addView(title);

        TextView desc = new TextView(activity);
        desc.setText(descText);
        desc.setTextColor(0xFF9C99AD);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        textCol.addView(desc);

        Switch sw = new Switch(activity);
        sw.setChecked(VtmGoSettings.getBoolean(prefKey, defaultValue));
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            VtmGoSettings.putBoolean(prefKey, isChecked);
            if (onToggle != null) onToggle.onChanged(isChecked);
        });

        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        row.addView(textCol);
        row.addView(sw);
        root.addView(row);
    }

    private interface OnSelect {
        String onSelected(int index);
    }

    private static void addSelectorRow(
            Activity activity,
            LinearLayout root,
            float d,
            int cardColor,
            String titleText,
            String currentValue,
            String[] options,
            int currentIndex,
            OnSelect onSelect
    ) {
        LinearLayout row = createRowCard(activity, d, cardColor);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleLp);

        TextView valueView = new TextView(activity);
        valueView.setText(currentValue);
        valueView.setTextColor(0xFFB39DDB);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        valueView.setTypeface(Typeface.DEFAULT_BOLD);

        final int[] selectedHolder = {currentIndex};
        row.setOnClickListener(v -> new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(titleText)
                .setSingleChoiceItems(options, selectedHolder[0], (dlg, which) -> {
                    selectedHolder[0] = which;
                    String newLabel = onSelect.onSelected(which);
                    valueView.setText(newLabel);
                    dlg.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show());

        row.addView(title);
        row.addView(valueView);
        root.addView(row);
    }

    private static LinearLayout createRowCard(Activity activity, float d, int cardColor) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (12 * d), (int) (10 * d), (int) (12 * d), (int) (10 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor);
        bg.setCornerRadius(10 * d);
        row.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (6 * d);
        row.setLayoutParams(lp);
        return row;
    }

    private static String formatSpeedLabel(float speed) {
        for (int i = 0; i < VtmGoSettings.SPEED_VALUES.length; i++) {
            if (Math.abs(VtmGoSettings.SPEED_VALUES[i] - speed) < 0.05f) {
                return VtmGoSettings.SPEED_LABELS[i];
            }
        }
        return speed + "x";
    }

    private static String qualityLabelFor(int mode) {
        for (int i = 0; i < VtmGoSettings.QUALITY_VALUES.length; i++) {
            if (VtmGoSettings.QUALITY_VALUES[i] == mode) {
                return VtmGoSettings.QUALITY_LABELS[i];
            }
        }
        return "Auto";
    }

    private static String startupLabelFor(String val) {
        for (int i = 0; i < VtmGoSettings.STARTUP_VALUES.length; i++) {
            if (VtmGoSettings.STARTUP_VALUES[i].equals(val)) {
                return VtmGoSettings.STARTUP_LABELS[i];
            }
        }
        return VtmGoSettings.STARTUP_LABELS[0];
    }

    private static int findIntIndex(int[] arr, int val, int fallback) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == val) return i;
        }
        return fallback;
    }

    private static int findFloatIndex(float[] arr, float val, int fallback) {
        for (int i = 0; i < arr.length; i++) {
            if (Math.abs(arr[i] - val) < 0.05f) return i;
        }
        return fallback;
    }

    private static int findStringIndex(String[] arr, String val, int fallback) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equals(val)) return i;
        }
        return fallback;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
