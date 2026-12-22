/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.widget.Toast;

/** Dialog for editing the r/all keyword filter list, shared by both settings screens. */
public final class KeywordFilterEditor {
    private KeywordFilterEditor() {}

    public static String summary() {
        KeywordFilter f = RAllFeedHelper.getKeywordFilter();
        if (f.isEmpty()) return "None yet. Long-press a post in r/all to filter a keyword";
        int n = f.entries().size();
        String list = String.join(", ", f.entries());
        if (list.length() > 80) list = list.substring(0, 77) + "…";
        return n + (n == 1 ? " keyword: " : " keywords: ") + list;
    }

    public static void show(Context ctx, Runnable onSaved) {
        FilterListEditor.show(ctx, "Filtered keywords",
            "Posts with these words in the title or text are hidden in r/all, except on user profiles. "
                + "One word or phrase per line, matched as whole words. End a word with * to match words that start "
                + "with it, or wrap a line in /…/ for a regular expression.",
            "One per line, e.g.\nspoilers\ncrypto*",
            RAllFeedHelper.getKeywordFilter().serialize(),
            text -> {
                KeywordFilter f = KeywordFilter.parse(text);
                RAllFeedHelper.setKeywordFilter(f);
                Toast.makeText(ctx, f.isEmpty() ? "Keyword filter cleared"
                    : "Filtering " + f.entries().size() + " keyword(s)", Toast.LENGTH_SHORT).show();
                if (onSaved != null) onSaved.run();
            });
    }
}
