/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.AlertDialog;
import android.content.Context;

/**
 * The "Show media in comments and text posts" option, shared by both settings screens: one row whose dialog has a
 * tick box per media source. Ticking none turns the option off.
 */
public final class MediaSourcesEditor {
    private MediaSourcesEditor() {}

    static final String TITLE = "Show media in comments and text posts";

    private static final String[] LABELS = {
        "Reddit images & GIFs",
        "Giphy, imgur & other image sites",
        "YouTube previews",
        "Instagram link cards",
    };

    private static final String[] SHORT = {"Reddit", "Giphy & other sites", "YouTube", "Instagram"};

    private static boolean[] current() {
        if (!RAllFeedHelper.isInlineMediaEnabled()) return new boolean[LABELS.length];
        return new boolean[] {
            RAllFeedHelper.isMediaRedditEnabled(),
            RAllFeedHelper.isMediaOtherEnabled(),
            RAllFeedHelper.isMediaYoutubeEnabled(),
            RAllFeedHelper.isMediaInstagramEnabled(),
        };
    }

    public static String summary() {
        boolean[] on = current();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < on.length; i++) {
            if (!on[i]) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(SHORT[i]);
        }
        return sb.length() == 0 ? "Off: links stay as links" : sb.toString();
    }

    public static void show(Context ctx, Runnable onSaved) {
        boolean[] checked = current();
        new AlertDialog.Builder(ctx)
            .setTitle(TITLE)
            .setMultiChoiceItems(LABELS, checked, (d, which, isChecked) -> checked[which] = isChecked)
            .setPositiveButton("Save", (d, w) -> {
                boolean any = false;
                for (boolean b : checked) any |= b;
                // Ticking nothing switches the option off but keeps the old choices for when it is turned back on.
                if (any) {
                    RAllFeedHelper.setMediaRedditEnabled(checked[0]);
                    RAllFeedHelper.setMediaOtherEnabled(checked[1]);
                    RAllFeedHelper.setMediaYoutubeEnabled(checked[2]);
                    RAllFeedHelper.setMediaInstagramEnabled(checked[3]);
                }
                RAllFeedHelper.setInlineMediaEnabled(any);
                if (onSaved != null) onSaved.run();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
