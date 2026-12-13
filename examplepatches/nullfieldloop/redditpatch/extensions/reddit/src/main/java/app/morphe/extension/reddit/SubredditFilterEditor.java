/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.FrameLayout;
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
        EditText input = new EditText(ctx);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setMinLines(4);
        input.setHint("One subreddit per line, e.g.\npolitics\nnews");
        input.setText(RAllFeedHelper.getSubredditFilter().serialize());
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, ctx.getResources().getDisplayMetrics());
        FrameLayout box = new FrameLayout(ctx);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(ctx)
            .setTitle("Filtered subreddits")
            .setMessage("Posts from these subreddits are hidden in r/all, Popular and other mixed feeds inside r/all. "
                + "Opening a filtered subreddit directly still shows it.")
            .setView(box)
            .setPositiveButton("Save", (d, w) -> {
                SubredditFilter f = SubredditFilter.parse(input.getText().toString());
                RAllFeedHelper.setSubredditFilter(f);
                Toast.makeText(ctx, f.isEmpty() ? "Subreddit filter cleared"
                    : "Filtering " + f.names().size() + " subreddit(s)", Toast.LENGTH_SHORT).show();
                if (onSaved != null) onSaved.run();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
