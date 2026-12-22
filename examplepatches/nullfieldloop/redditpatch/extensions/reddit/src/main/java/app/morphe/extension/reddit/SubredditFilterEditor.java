/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.widget.Toast;

/** Dialog for editing the r/all subreddit filter list, shared by both settings screens. */
public final class SubredditFilterEditor {
    private SubredditFilterEditor() {}

    public static String summary() {
        SubredditFilter f = RAllFeedHelper.getSubredditFilter();
        if (f.isEmpty()) return "None yet. Long-press a post in r/all to filter its subreddit";
        int n = f.names().size();
        String list = "r/" + String.join(", r/", f.names());
        if (list.length() > 80) list = list.substring(0, 77) + "…";
        return n + (n == 1 ? " subreddit: " : " subreddits: ") + list;
    }

    public static void show(Context ctx, Runnable onSaved) {
        FilterListEditor.show(ctx, "Filtered subreddits",
            "Posts from these subreddits are hidden in r/all, Popular and other mixed feeds inside r/all. "
                + "Opening a filtered subreddit directly still shows it.",
            "One subreddit per line, e.g.\npolitics\nnews",
            RAllFeedHelper.getSubredditFilter().serialize(),
            text -> {
                SubredditFilter f = SubredditFilter.parse(text);
                RAllFeedHelper.setSubredditFilter(f);
                Toast.makeText(ctx, f.isEmpty() ? "Subreddit filter cleared"
                    : "Filtering " + f.names().size() + " subreddit(s)", Toast.LENGTH_SHORT).show();
                if (onSaved != null) onSaved.run();
            });
    }
}
