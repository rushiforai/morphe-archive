package app.morphe.extension.shared.patches.comfort;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Clean Material 3 dialog for configuring all Comfort & Cleanup declutter switches
 * without crowding the main Morphe Settings screen.
 */
public final class ComfortCleanupScreen {

    private ComfortCleanupScreen() {
    }

    public static void showDeclutterDialog(Activity activity, Theme theme, Runnable onUpdated) {
        float density = activity.getResources().getDisplayMetrics().density;

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (404 * density)));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));
        scroll.addView(layout);

        TextView intro = new TextView(activity);
        intro.setText("Toggle noisy surfaces off individually. Disabling any switch removes the override cleanly so stock Google Photos returns.");
        intro.setTextSize(12.5f);
        intro.setTextColor(theme.textSecondary);
        intro.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iLp.setMargins(0, 0, 0, (int) (10 * density));
        intro.setLayoutParams(iLp);
        layout.addView(intro);

        addFlagToggle(activity, layout, density, theme,
                "Quiet Memories Explore",
                "Hides the stacked Reels-style Explore card in Memories",
                ComfortCleanup.FLAG_MEMORIES_EXPLORE);

        addFlagToggle(activity, layout, density, theme,
                "Hide Photo Puzzle card",
                "Removes the \"Let's play\" mini-game card from Memories",
                ComfortCleanup.FLAG_PHOTO_PUZZLE);

        addFlagToggle(activity, layout, density, theme,
                "Hide Create-tab hero banner",
                "Removes the rotating promo banner at the top of Create",
                ComfortCleanup.FLAG_HERO_BANNER);

        addFlagToggle(activity, layout, density, theme,
                "Hide Create suggestion chips",
                "Removes the quick-action promo pill row above creation tools",
                ComfortCleanup.FLAG_SUGGESTION_CHIPS);

        addFlagToggle(activity, layout, density, theme,
                "Hide Made-For-You promo shelf",
                "Hides the Made-For-You suggestion carousel in Create",
                ComfortCleanup.FLAG_MFY_PROMO_SHELF);

        addFlagToggle(activity, layout, density, theme,
                "Hide Google One avatar ring",
                "Suppresses the multi-color Google One subscriber ring",
                ComfortCleanup.FLAG_GOOGLE_ONE_RING);

        addFlagToggle(activity, layout, density, theme,
                "Hide Gemini blue aura ring",
                "Suppresses the blue gradient subscriber aura around avatar",
                ComfortCleanup.FLAG_BLUE_AURA_RING);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Comfort & Cleanup",
                scroll,
                "Reset All",
                () -> {
                    ComfortCleanup.clearAll(activity);
                    Toast.makeText(activity, "All Comfort & Cleanup overrides cleared (stock restored)", Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                }
        ).show();
    }

    private static void addFlagToggle(Activity activity, LinearLayout parent, float density, Theme theme,
                                      String title, String subtitle, String flagId) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (8 * density), 0, (int) (8 * density));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.textPrimary);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextSize(12f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.15f);
        textCol.addView(tvSub);

        Switch sw = new Switch(activity);
        sw.setChecked(ComfortCleanup.isQuiet(activity, flagId));
        sw.setOnCheckedChangeListener((b, checked) -> ComfortCleanup.setQuiet(activity, flagId, checked));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins((int) (10 * density), 0, 0, 0);
        sw.setLayoutParams(swLp);

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        parent.addView(row);
    }
}
