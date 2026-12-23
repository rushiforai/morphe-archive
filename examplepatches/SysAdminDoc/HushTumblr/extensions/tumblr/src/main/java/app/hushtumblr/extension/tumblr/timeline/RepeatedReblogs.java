/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Hide repeated reblogs: a post several blogs you follow reblogged shows once on the dashboard,
 * and further reblogs of it leave the pages that come after.
 *
 * <p>Each dashboard tab remembers which posts it has shown, by the id of the post a reblog goes
 * back to ({@link HushPostIds}). It runs last of the dashboard's rules, on what the others kept, so
 * a reblog another switch hid never stands in for the one you'd have seen. A first page or a
 * refresh starts the tab's memory over, since Tumblr then replaces the list.
 *
 * <p>The original post always stays, and so does the reblog that was shown first when Tumblr sends
 * it again. A reblog whose blogger added something of their own ({@link DashboardPosts#ADDED})
 * stays too, unless Hide repeats with comments is on. A reblog that doesn't say what it goes back
 * to stays.
 */
public final class RepeatedReblogs {
    private RepeatedReblogs() {}

    /** How many posts one tab remembers. The oldest go first. */
    static final int LIMIT = 2000;

    /** The posts each tab has shown: the original's id, and the id of the post that showed it. */
    private static final Map<Object, Map<String, String>> SHOWN = new WeakHashMap<>();

    /** Tumblr is handing [fragment] a page of load type [load]. Any but a next page replaces the list. Never throws. */
    public static void loading(@Nullable Object fragment, @Nullable Object load) {
        if (load instanceof Enum && TimelinePaging.PAGINATION.equals(((Enum<?>) load).name())) return;
        synchronized (SHOWN) {
            if (!SHOWN.isEmpty() && fragment != null) SHOWN.remove(fragment);
        }
    }

    /** [items], a page for [fragment], without the reblogs of posts this dashboard tab has shown. Never throws. */
    public static List<?> page(@Nullable Object fragment, @Nullable List<?> items) {
        if (!Utils.settingsReady() || items == null || items.isEmpty()) return items;
        try {
            if (!PostRules.on(PatchFamily.Capability.REPEATED_REBLOGS, FamilyNames.HIDE_REPEATED_REBLOGS,
                    Settings.HIDE_REPEATED_REBLOGS) || !RootPostMutes.onDashboard(fragment)) return items;
            boolean withComments = Settings.HIDE_REPEATS_WITH_COMMENTS.get();
            List<Object> kept = new ArrayList<>(items.size());
            synchronized (SHOWN) {
                Map<String, String> shown = SHOWN.get(fragment);
                if (shown == null) SHOWN.put(fragment, shown = new Recent());
                for (Object item : items) {
                    PostNote note = DashboardPosts.noteOf(item);
                    if (!repeats(note, shown, withComments)) kept.add(item);
                }
            }
            if (kept.size() == items.size()) return items;
            for (int i = kept.size(); i < items.size(); i++) HookStatus.counted(FamilyNames.HIDE_REPEATED_REBLOGS, "post removed");
            // Tumblr takes an empty page for the end of the feed, so the fragment is told to go on.
            if (kept.isEmpty()) TimelinePaging.emptied(FamilyNames.HIDE_REPEATED_REBLOGS);
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_REPEATED_REBLOGS, "dashboard page", failure);
            return items;
        }
    }

    /** Whether [note]'s post is another reblog of a post in [shown], which takes it when it's new. */
    private static boolean repeats(PostNote note, Map<String, String> shown, boolean withComments) {
        if (note.root == null || note.id == null) return false;
        String first = shown.get(note.root);
        if (first == null) {
            shown.put(note.root, note.id);
            return false;
        }
        return !first.equals(note.id) && !note.root.equals(note.id) && (withComments || !note.is(DashboardPosts.ADDED));
    }

    /** The newest {@link #LIMIT} posts a tab showed. */
    private static final class Recent extends LinkedHashMap<String, String> {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > LIMIT;
        }
    }

    /** Forgets every tab's posts, as a fresh start of the app would. */
    static void resetForTests() {
        synchronized (SHOWN) {
            SHOWN.clear();
        }
    }
}
