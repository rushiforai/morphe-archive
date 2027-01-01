/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A subreddit's weekly visitors and contributions, drawn beside its member count. They may arrive after
 * the header is on screen, which is then drawn again. Used on the main thread only.
 */
@SuppressWarnings("unused")
public final class WeeklyStats {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<TextView, Header> HEADERS = new WeakHashMap<>();

    private static final class Header {
        final String subreddit;
        int members;
        boolean waiting;

        Header(String subreddit) {
            this.subreddit = subreddit;
        }
    }

    private WeeklyStats() {
    }

    /** Names the subreddit whose counts the header is about to draw. */
    public static void bind(TextView view, String subreddit) {
        HEADERS.put(view, new Header(subreddit == null ? "" : subreddit));
    }

    /** Whether the weekly counts can be drawn now. If not, the header is drawn again once they load. */
    public static boolean ready(TextView view, int members) {
        Header header = HEADERS.get(view);
        if (header == null) return false;
        header.members = members;
        SubredditPage page = SubredditPage.ready(header.subreddit);
        header.waiting = page == null;
        return page != null && page.visitors >= 0 && page.contributions >= 0;
    }

    public static int visitors(TextView view) {
        SubredditPage page = page(view);
        return page == null ? 0 : page.visitors;
    }

    public static int contributions(TextView view) {
        SubredditPage page = page(view);
        return page == null ? 0 : page.contributions;
    }

    private static SubredditPage page(TextView view) {
        Header header = HEADERS.get(view);
        return header == null ? null : SubredditPage.ready(header.subreddit);
    }

    static void loaded(String subreddit) {
        MAIN.post(() -> {
            for (Map.Entry<TextView, Header> entry : new HashMap<>(HEADERS).entrySet()) {
                Header header = entry.getValue();
                if (header.waiting && header.subreddit.equalsIgnoreCase(subreddit)) {
                    draw(entry.getKey(), header.members, 0);
                }
            }
        });
    }

    /** Replaced by the patch with Sync's own drawing method. */
    private static void draw(TextView view, int members, int online) {
        throw new IllegalStateException();
    }
}
