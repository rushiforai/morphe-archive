package app.morphe.extension.tiktok.theme;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import static app.morphe.extension.tiktok.theme.ThemePanelContrast.above;
import static app.morphe.extension.tiktok.theme.ThemePanelContrast.name;
import static app.morphe.extension.tiktok.theme.ThemePanelContrast.part;

/** Two long-press layouts in 48.4.2. Only inspect the confirmed sheet, never message text. */
final class FeedActionSheet {
    private FeedActionSheet() {}

    static boolean apply(View window, View body, View actions, View share) {
        // cmc also identifies the horizontal action carousel in Friends. Only the
        // vertical list inside q9v has cm6 rows. Preserve the carousel's app icons.
        if (actions instanceof ViewGroup && actions.isShown() && above(actions, "kzv") != null) {
            ThemePanelContrast panel = ThemePanelContrast.feedSheet(window);
            if (panel == null) return true;
            ViewGroup list = (ViewGroup) actions;
            for (int i = 0; i < list.getChildCount(); i++) {
                View row = list.getChildAt(i);
                if (!"cm6".equals(name(row)) || !row.isShown()) continue;
                View label = part(row, "y5s");
                if (!(label instanceof TextView) || label instanceof EditText) continue;
                View icon = part(row, "y5p");
                panel.feedAction(row, (TextView) label, icon instanceof ImageView ? (ImageView) icon : null);
            }
            return true;
        }

        // Friends places x02 beside the entire action host, outside q9v. Neither
        // the app icons in gap nor the separate row of y5o actions need a tint.
        if (!(share instanceof ViewGroup) || !share.isShown() || part(share, "gap") == null) return false;
        View title = part(share, "y71");
        View list = part(above(body, "ggy"), "x02");
        if (!(title instanceof TextView) || title instanceof EditText
                || !(list instanceof ViewGroup) || !list.isShown()) return false;
        ThemePanelContrast panel = ThemePanelContrast.feedSheet(window);
        if (panel != null) panel.feedRecipients((ViewGroup) list, (TextView) title);
        return true;
    }
}
