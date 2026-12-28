package app.morphe.extension.shared.patches.comfort;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Material 3 dialog for configuring all Comfort & Cleanup declutter switches individually.
 */
public final class ComfortCleanupScreen {

    private static final String[][] DECLUTTER_FLAGS = {
            {"Quiet Memories Explore", "Hides the stacked Reels-style Explore card in Memories", ComfortCleanup.FLAG_MEMORIES_EXPLORE, "Memories Explore card"},
            {"Hide Photo Puzzle card", "Removes the \"Let's play\" mini-game card from Memories", ComfortCleanup.FLAG_PHOTO_PUZZLE, "Photo Puzzle card"},
            {"Hide Create-tab hero banner", "Removes the rotating promo banner at the top of Create", ComfortCleanup.FLAG_HERO_BANNER, "Create-tab hero banner"},
            {"Hide Create suggestion chips", "Removes the quick-action promo pill row above creation tools", ComfortCleanup.FLAG_SUGGESTION_CHIPS, "Create suggestion chips"},
            {"Hide Made-For-You promo shelf", "Hides the Made-For-You suggestion carousel in Create", ComfortCleanup.FLAG_MFY_PROMO_SHELF, "Made-For-You promo shelf"},
            {"Hide Google One avatar ring", "Suppresses the multi-color Google One subscriber ring", ComfortCleanup.FLAG_GOOGLE_ONE_RING, "Google One avatar ring"},
            {"Hide Gemini blue aura ring", "Suppresses the blue gradient subscriber aura around avatar", ComfortCleanup.FLAG_BLUE_AURA_RING, "Gemini blue aura ring"}
    };

    private ComfortCleanupScreen() {}

    /** Read-only: reports the current switches and their start times, and writes nothing. */
    public static void showHiddenReport(Activity activity) {
        long now = System.currentTimeMillis();
        List<ComfortHiddenReport.Entry> entries = new ArrayList<>();
        for (String[] row : DECLUTTER_FLAGS) {
            entries.add(new ComfortHiddenReport.Entry(row[3], ComfortCleanup.isQuiet(activity, row[2]),
                    ComfortCleanup.hiddenSince(activity, row[2])));
        }
        String text = ComfortHiddenReport.format(entries, now);
        MorpheUiPrimitives.createM3MessageDialog(activity, "What is hidden", text, "Copy",
                () -> MorpheUiPrimitives.copyToClipboard(activity, "What is hidden", text, "Copied"), false).show();
    }

    public static void showDeclutterDialog(Activity activity, Theme theme, Runnable onUpdated) {
        float d = activity.getResources().getDisplayMetrics().density;
        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 404);
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 12));
        scroll.addView(layout);

        TextView intro = MorpheUiPrimitives.bodyTv(activity,
                "Toggle noisy surfaces off individually. Disabling any switch removes the override cleanly so stock Google Photos returns.",
                12.5f, theme.textSecondary);
        layout.addView(intro, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        for (String[] row : DECLUTTER_FLAGS) {
            MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme, row[0], row[1],
                    ComfortCleanup.isQuiet(activity, row[2]), 8,
                    checked -> ComfortCleanup.setQuiet(activity, row[2], checked));
        }

        TextView hidden = MorpheUiPrimitives.pillButton(activity, d, theme, "What is hidden", false, () -> showHiddenReport(activity));
        layout.addView(hidden, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 10), 0, 0));

        MorpheUiPrimitives.createM3ActionDialog(activity, "Comfort & Cleanup", scroll, "Reset All", () -> {
            ComfortCleanup.clearAll(activity);
            Toast.makeText(activity, "All Comfort & Cleanup overrides cleared (stock restored)", Toast.LENGTH_SHORT).show();
            if (onUpdated != null) onUpdated.run();
        }, false).show();
    }
}
