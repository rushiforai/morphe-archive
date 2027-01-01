/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.mix.extension.syncforreddit.settings.SyncPreferences;

/**
 * A subreddit's highlights. The pinned ones come with its posts, and the website's page adds the rest
 * and their order once it has loaded.
 */
final class Highlights {
    private static final String OPENED = "morphe_highlights_opened";
    private static final int MAX_OPENED = 300;
    private static final int MAX_SUBREDDITS = 50;
    private static final long NEW_MS = 7 * 24 * 60 * 60 * 1000L;
    private static final Map<String, Map<String, Highlight>> PINNED = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Map<String, Highlight>> eldest) {
            return size() > MAX_SUBREDDITS;
        }
    };

    private Highlights() {
    }

    /** Replaces the subreddit's pinned posts with those of the feed that just loaded. */
    static void pin(String subreddit, List<Highlight> posts) {
        Map<String, Highlight> pinned = new LinkedHashMap<>();
        for (Highlight post : posts) pinned.put(post.id, post);
        synchronized (PINNED) {
            PINNED.put(subreddit.toLowerCase(Locale.ROOT), pinned);
        }
        HighlightsRow.changed(subreddit);
    }

    static Map<String, Highlight> pinned(String subreddit) {
        synchronized (PINNED) {
            Map<String, Highlight> pinned = PINNED.get(subreddit.toLowerCase(Locale.ROOT));
            return pinned == null ? new LinkedHashMap<>() : new LinkedHashMap<>(pinned);
        }
    }

    static List<Highlight> of(String subreddit) {
        Map<String, Highlight> pinned = pinned(subreddit);
        SubredditPage page = SubredditPage.ready(subreddit);
        List<Highlight> all = page == null ? new ArrayList<>() : page.loadedHighlights(pinned);
        for (Highlight highlight : all) pinned.remove(highlight.id);
        all.addAll(pinned.values());
        List<Highlight> shown = new ArrayList<>();
        for (Highlight highlight : all) if (!highlight.filtered) shown.add(highlight);
        return shown;
    }

    /** Whether to point the post out, until it is opened or a week old. */
    static boolean isNew(Highlight highlight) {
        return System.currentTimeMillis() - highlight.createdAt < NEW_MS && !opened().contains(highlight.id);
    }

    static void open(Highlight highlight) {
        List<String> ids = new ArrayList<>(opened());
        ids.remove(highlight.id);
        ids.add(highlight.id);
        List<String> recent = ids.subList(Math.max(0, ids.size() - MAX_OPENED), ids.size());
        preferences().edit().putString(OPENED, android.text.TextUtils.join(",", recent)).apply();
    }

    private static Set<String> opened() {
        return new LinkedHashSet<>(Arrays.asList(preferences().getString(OPENED, "").split(",")));
    }

    private static SharedPreferences preferences() {
        return SyncPreferences.active();
    }
}
