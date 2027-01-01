/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/** The root of a post screen, which owns whatever is shown over its posts. */
@SuppressWarnings("unused")
public final class PostsFrame {
    private PostsFrame() {
    }

    /** Sync's root is the refresh layout, which only lays out its list and spinner. */
    public static View wrap(View posts) {
        FrameLayout frame = new FrameLayout(posts.getContext());
        frame.addView(posts, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return frame;
    }
}
