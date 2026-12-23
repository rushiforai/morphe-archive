/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.util.AtomicFile;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Dim seen posts: a dashboard post you scrolled past on an earlier load comes back dimmed, or not
 * at all with Hide seen posts instead.
 *
 * <p>Which posts count is settled when a dashboard page arrives ({@link #page}), by a {@link Mark}
 * on each post's {@link PostNote}. So a post you see now stays bright until the page loads again,
 * and the same post on a blog, in a search or opened by itself has no mark and is never touched.
 * Tumblr draws a post as several rows, and {@link #row} hears about each one as it's filled.
 *
 * <p>A post counts as seen once its end has been on screen for a second with the next post under
 * it. A post that only peeked in at the bottom doesn't, so hiding never loses one you hadn't read.
 *
 * <p>Rows and pages arrive on the main thread. The store has {@link #LOCK} and is written a few
 * seconds after a change, off the main thread.
 */
public final class SeenPosts {
    private SeenPosts() {}

    static final float DIMMED = 0.45f;
    static final long ON_SCREEN_MILLIS = 1000;
    static final long SAVE_AFTER_MILLIS = 4000;
    private static final long DAY_MILLIS = 24L * 60 * 60 * 1000;
    private static final String FILE = "hushtumblr-seen-posts.txt";

    private static final Object LOCK = new Object(), FILE_LOCK = new Object();
    /** Null until something first asks, which reads the file. */
    @Nullable private static SeenPostStore store;
    private static boolean saving;
    /** The list as it was before it was last cleared, until another post is seen. */
    @Nullable private static SeenPostStore before;
    /** Goes up when the list is cleared, which lets go of the marks made before, and down when it's put back. */
    private static volatile int cleared;

    private static final Map<View, Row> ROWS = new WeakHashMap<>();
    private static final Map<ViewParent, Look> LOOKS = new WeakHashMap<>();

    /** What a dashboard page settled about one of its posts. */
    static final class Mark {
        /** The account the page was for, or null while Tumblr hadn't said. */
        @Nullable private String account;
        @Nullable private Boolean seenBefore;
        private boolean counted;
        private final int made = cleared;

        /** Whether the post had been seen when the page arrived, or as soon as the account is known. */
        private boolean seen(String post) {
            if (seenBefore == null) {
                if (account == null) account = currentAccount();
                if (account == null) return false;
                synchronized (LOCK) { seenBefore = store().has(account, post); }
            }
            return seenBefore && made == cleared;
        }
    }

    private static boolean on() {
        return PostRules.on(PatchFamily.Capability.SEEN_POSTS, FamilyNames.DIM_SEEN_POSTS, Settings.DIM_SEEN_POSTS);
    }

    @Nullable private static String currentAccount() {
        RootPostMutes.AccountSnapshot account = RootPostMutes.accountSnapshot();
        return account == null ? null : account.accountKey;
    }

    /**
     * [items], a page of load type [load] for [fragment], with a mark on each dashboard post and
     * without the seen ones when those are to be hidden. A page Tumblr kept from your last visit
     * loses none, since taking posts out would move the place it puts you back at. Never throws.
     */
    public static List<?> page(@Nullable Object fragment, @Nullable Object load, @Nullable List<?> items) {
        if (!Utils.settingsReady() || items == null || items.isEmpty()) return items;
        try {
            if (!on() || !RootPostMutes.onDashboard(fragment)) return items;
            boolean hide = Settings.HIDE_SEEN_POSTS.get() && !restored(load);
            List<Object> kept = new ArrayList<>(items.size());
            for (Object item : items) {
                PostNote note = DashboardPosts.noteOf(item);
                if (note.id != null) {
                    note.seen = new Mark();
                    if (note.seen.seen(note.id) && hide) continue;
                }
                kept.add(item);
            }
            if (kept.size() == items.size()) return items;
            for (int i = kept.size(); i < items.size(); i++) HookStatus.counted(FamilyNames.DIM_SEEN_POSTS, "post removed");
            // Tumblr takes an empty page for the end of the feed, so the fragment is told to go on.
            if (kept.isEmpty()) TimelinePaging.emptied(FamilyNames.DIM_SEEN_POSTS);
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DIM_SEEN_POSTS, "dashboard page", failure);
            return items;
        }
    }

    private static boolean restored(@Nullable Object load) {
        String name = load instanceof Enum ? ((Enum<?>) load).name() : "";
        return name.equals("FROM_CACHE") || name.equals("RESUME");
    }

    /** Injected where a timeline has filled [view], one row of the post [card] holds. Never throws. */
    public static void row(@Nullable View view, @Nullable Object card) {
        if (!Utils.settingsReady() || view == null) return;
        try {
            PostNote note = card == null || !on() ? PostNote.NONE : DashboardPosts.noteOf(card);
            if (note.seen == null || note.id == null) note = PostNote.NONE;
            Row row = ROWS.get(view);
            if (row == null) {
                if (note == PostNote.NONE) return;
                ROWS.put(view, row = new Row());
                view.addOnAttachStateChangeListener(row);
            }
            row.fill(view, note);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DIM_SEEN_POSTS, "timeline row", failure);
        }
    }

    /** One of a timeline's reused rows. */
    private static final class Row implements View.OnAttachStateChangeListener {
        /** The post it's part of, {@link PostNote#NONE} for a row that's none of the dashboard's posts. */
        PostNote note = PostNote.NONE;
        /** When it came on screen with that post, by the uptime clock. */
        long since;
        private boolean dimmed;

        void fill(View view, PostNote post) {
            if (note != post) since = SystemClock.uptimeMillis();
            note = post;
            dim(view);
            if (view.isAttachedToWindow()) look(view);
        }

        void dim(View view) {
            boolean dim = note.seen != null && note.id != null && note.seen.seen(note.id);
            if (dim == dimmed) return;
            dimmed = dim;
            // The list's own animations set a row's plain alpha and put it back to full.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) view.setTransitionAlpha(dim ? DIMMED : 1f);
            else view.setAlpha(dim ? DIMMED : 1f);
            if (dim) HookStatus.counted(FamilyNames.DIM_SEEN_POSTS, "row dimmed");
        }

        @Override public void onViewAttachedToWindow(View view) {
            since = SystemClock.uptimeMillis();
            if (note != PostNote.NONE) look(view);
        }

        @Override public void onViewDetachedFromWindow(View view) {}
    }

    private static void look(View row) {
        ViewParent list = row.getParent();
        if (!(list instanceof ViewGroup)) return;
        Look look = LOOKS.get(list);
        if (look == null) LOOKS.put(list, look = new Look((ViewGroup) list));
        look.soon();
    }

    /** Looks over a timeline a second after a row came on screen, for posts whose end has been there that long. */
    private static final class Look implements Runnable {
        private final WeakReference<ViewGroup> timeline;
        private boolean waiting;

        Look(ViewGroup timeline) {
            this.timeline = new WeakReference<>(timeline);
        }

        void soon() {
            ViewGroup list = timeline.get();
            if (!waiting && list != null) waiting = list.postDelayed(this, ON_SCREEN_MILLIS);
        }

        @Override public void run() {
            waiting = false;
            try {
                ViewGroup list = timeline.get();
                // A tab waiting beside the one you're on has rows too, none of them on screen.
                if (list == null || !list.isAttachedToWindow() || !list.getGlobalVisibleRect(new Rect()) || !on()) return;
                long now = SystemClock.uptimeMillis();
                boolean again = false;
                Row above = null;
                for (int i = 0; i < list.getChildCount(); i++) {
                    Row row = ROWS.get(list.getChildAt(i));
                    if (above != null && above.note != PostNote.NONE && (row == null || row.note != above.note)) {
                        // The post's end came up with whichever of the two rows came last.
                        long ended = row == null ? above.since : Math.max(above.since, row.since);
                        if (now - ended >= ON_SCREEN_MILLIS) count(above.note);
                        else again = true;
                    }
                    above = row;
                }
                if (again) soon();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.DIM_SEEN_POSTS, "seen posts", failure);
            }
        }
    }

    /** Writes [note]'s post down as seen, once for each time a page brought it. */
    private static void count(PostNote note) {
        Mark mark = note.seen;
        if (mark == null || note.id == null || mark.counted) return;
        // What it was before settles first, or a page that came ahead of its account would dim it now.
        mark.seen(note.id);
        if (mark.account == null) return;
        mark.counted = true;
        synchronized (LOCK) {
            if (!store().add(mark.account, note.id, today())) return;
            before = null;
            saveSoon();
        }
    }

    private static int today() { return (int) (System.currentTimeMillis() / DAY_MILLIS); }

    /** How many posts the phone remembers, every account's together. */
    public static int remembered() {
        synchronized (LOCK) { return store().count(); }
    }

    /** Whether {@link #clearOrPutBack} would bring back the list it cleared last. */
    public static boolean canPutBack() {
        synchronized (LOCK) { return before != null; }
    }

    /** Forgets every seen post, or puts back the ones forgotten last. Main thread. */
    public static void clearOrPutBack() {
        synchronized (LOCK) {
            if (before != null) {
                store = before;
                before = null;
                cleared--;
            } else {
                before = store();
                store = new SeenPostStore();
                cleared++;
            }
        }
        changed();
    }

    private static void changed() {
        Utils.runOnBackgroundThread(SeenPosts::save);
        for (Map.Entry<View, Row> row : ROWS.entrySet()) if (row.getKey() != null) row.getValue().dim(row.getKey());
    }

    private static void saveSoon() {
        if (saving) return;
        saving = true;
        Utils.runOnMainThreadDelayed(() -> {
            if (!Utils.runOnBackgroundThread(SeenPosts::save)) synchronized (LOCK) { saving = false; }
        }, SAVE_AFTER_MILLIS);
    }

    /** The store, read from its file the first time. Holds [LOCK] already. A file that can't be read starts over. */
    private static SeenPostStore store() {
        if (store != null) return store;
        SeenPostStore read = new SeenPostStore();
        AtomicFile file = file();
        if (file != null) try (FileInputStream input = file.openRead(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[16384];
            for (int count; (count = input.read(buffer)) >= 0 && bytes.size() <= SeenPostStore.MAX_BYTES;) bytes.write(buffer, 0, count);
            if (bytes.size() <= SeenPostStore.MAX_BYTES) read = SeenPostStore.decode(new String(bytes.toByteArray(), StandardCharsets.UTF_8), today());
        } catch (FileNotFoundException none) {
            // Nothing has been seen yet.
        } catch (Exception unreadable) {
            Logger.printInfo(() -> "The seen posts couldn't be read: " + unreadable.getClass().getSimpleName());
        }
        return store = read;
    }

    /** Writes the store as it is now. One at a time, so an older copy never lands last. */
    private static void save() {
        synchronized (FILE_LOCK) {
            byte[] bytes;
            synchronized (LOCK) {
                saving = false;
                bytes = store().encode().getBytes(StandardCharsets.UTF_8);
            }
            AtomicFile file = file();
            if (file == null) return;
            FileOutputStream output = null;
            try {
                output = file.startWrite();
                output.write(bytes);
                file.finishWrite(output);
            } catch (Exception failure) {
                if (output != null) file.failWrite(output);
                Logger.printInfo(() -> "The seen posts couldn't be saved: " + failure.getClass().getSimpleName());
            }
        }
    }

    @Nullable private static AtomicFile file() {
        Context context = Utils.getContext();
        return context == null ? null : new AtomicFile(new File(context.getNoBackupFilesDir(), FILE));
    }

    /** Writes [post] down as seen by the account that's signed in. */
    static void rememberForTests(String post) {
        synchronized (LOCK) { store().add(currentAccount(), post, today()); }
    }

    /** Lets go of everything in memory, as a fresh start of the app would. The file stays unless [wipe]. */
    static void restartForTests(boolean wipe) {
        synchronized (LOCK) {
            store = before = null;
            saving = false;
            AtomicFile file = file();
            if (wipe && file != null) file.delete();
        }
        ROWS.clear();
        LOOKS.clear();
    }
}
