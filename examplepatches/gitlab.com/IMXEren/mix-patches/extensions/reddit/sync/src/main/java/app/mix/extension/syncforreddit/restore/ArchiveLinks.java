/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.restore;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

@SuppressWarnings("unused")
public final class ArchiveLinks {
    private ArchiveLinks() {
    }

    public static void attach(View root, String link, String subreddit, String id) {
        if (root == null) return;
        if (link == null || !(link.startsWith("https://") || link.startsWith("http://"))) {
            if (subreddit == null || id == null) return;
            link = "https://www.reddit.com/r/" + subreddit + "/comments/" + id;
        }
        String target = link;
        openWhenClicked(root, "mix_wayback", "https://web.archive.org/web/" + target);
        openWhenClicked(root, "mix_archive_is", "https://archive.is/" + target);
    }

    private static void openWhenClicked(View root, String tag, String url) {
        View row = root.findViewWithTag(tag);
        if (row == null) return;
        row.setOnClickListener(view -> {
            try {
                view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException ignored) {
            }
        });
    }
}
