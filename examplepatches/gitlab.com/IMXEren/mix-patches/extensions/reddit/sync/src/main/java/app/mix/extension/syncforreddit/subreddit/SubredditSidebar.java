/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Adds the sidebar widgets to an open About sheet. They are only looked up once the sheet is shown,
 * since the header needs the same about response and Sync shows no posts before it.
 */
@SuppressWarnings("unused")
public final class SubredditSidebar {
    /** An invisible character ending the description of a subreddit whose sidebar is in widgets. */
    static final String MARKER = "\u2063";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final Map<View, String> SHOWN = new WeakHashMap<>();

    private SubredditSidebar() {
    }

    /** Called on the main thread after the sheet shows a subreddit's description. */
    public static void shown(View content, String html, String subreddit, String id) {
        SHOWN.put(content, subreddit);
        if (html == null || !html.contains(MARKER)) return;
        LOADER.execute(() -> {
            String sidebar;
            try {
                sidebar = SubredditInfoInterceptor.sidebar(subreddit);
            } catch (Exception error) {
                Log.w("MixSync", "Subreddit sidebar failed: " + error.getClass().getSimpleName());
                return;
            }
            if (sidebar.isEmpty()) return;
            MAIN.post(() -> {
                if (subreddit.equals(SHOWN.get(content))) render(content, html, id, sidebar);
            });
        });
    }

    /** Replaced by the patch to show the markdown below the HTML with Sync's own formatting. */
    private static void render(View content, String html, String id, String markdown) {
        throw new IllegalStateException();
    }
}
