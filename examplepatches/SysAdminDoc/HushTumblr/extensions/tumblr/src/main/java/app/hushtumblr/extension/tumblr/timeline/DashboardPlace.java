/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.AtomicFile;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Restore the dashboard position: the post at the top of Following is written down as you scroll,
 * and when a new Following list gets its first page, after Tumblr was ended in the background or
 * force-stopped, the list is scrolled back to that post.
 *
 * <p>{@link #page} hears every page the dashboard's tabs get and notes which posts came to
 * Following, the tab whose arguments name no server tab (For you and the other server tabs carry
 * {@link DashboardPosts#TAB_ID}). {@link #row} hears each row a post list fills. A short while after
 * Following's list scrolls, the topmost of its rows names the post kept, in a private file holding
 * only that post's id.
 *
 * <p>The first page of a Following list that wasn't here before starts a {@link Seek}. It hides the
 * list and scrolls it a screen at a time, which also makes Tumblr load its next page as it would for
 * you, until the post's first row is filled, then puts that row at the top. Three pages without
 * the post, or {@link #SEEK_MILLIS} gone, put the list back at the top with a toast, so it never
 * asks for a fourth page to look. Coming back from a post or a blog keeps the same list and so the
 * place Tumblr kept. A pull to refresh ends a seek where it is.
 *
 * <p>Pages, rows and seeks are on the main thread. The file is written a moment after the place
 * changes, off the main thread.
 */
public final class DashboardPlace {
    private DashboardPlace() {}

    static final long SEEK_MILLIS = 5000;
    static final int MAX_PAGES = 3;
    static final long LOOK_AFTER_MILLIS = 400;
    static final long SAVE_AFTER_MILLIS = 1500;
    private static final String FILE = "hushtumblr-dashboard-place.txt";
    private static final Pattern POST = Pattern.compile("[1-9][0-9]{0,29}");
    /** The load types that replace a list, Tumblr's {@code man} constants. A next page is PAGINATION. */
    private static final Set<String> FIRST = new HashSet<>(Arrays.asList("AUTO_REFRESH", "FROM_CACHE", "SYNC", "RESUME"));
    private static final String NEXT = "PAGINATION", PULLED = "USER_REFRESH";

    private static final Object FILE_LOCK = new Object();
    /** The notes of the posts Following's pages brought. */
    private static final Set<PostNote> FOLLOWING = Collections.newSetFromMap(new WeakHashMap<>());
    /** Each filled row of Following and the post it shows now. */
    private static final Map<View, PostNote> ROWS = new WeakHashMap<>();
    /** The Following lists watched for scrolling. */
    private static final Map<ViewGroup, Look> LOOKS = new WeakHashMap<>();
    /** The Following tab that got a first page last. Another one is a fresh list. */
    private static WeakReference<Object> tab = new WeakReference<>(null);
    @Nullable private static Seek seek;
    /** The post at the top of Following, read from the file the first time it's asked. */
    @Nullable private static String place;
    private static boolean read, saving;

    private static boolean on() {
        return PostRules.on(PatchFamily.Capability.DASHBOARD_PLACE, FamilyNames.RESTORE_DASHBOARD_PLACE, Settings.RESTORE_DASHBOARD_PLACE);
    }

    /**
     * Whether [fragment] is Following: a dashboard tab whose arguments name no server tab. A tab
     * whose arguments can't be read isn't.
     */
    static boolean following(@Nullable Object fragment) {
        if (!RootPostMutes.onDashboard(fragment)) return false;
        try {
            Object arguments = fragment.getClass().getMethod("getArguments").invoke(fragment);
            if (!(arguments instanceof Bundle)) return true;
            Bundle tab = (Bundle) arguments;
            return !tab.containsKey(DashboardPosts.TAB_ID) && !tab.containsKey(DashboardPosts.TAB_URI);
        } catch (ReflectiveOperationException | RuntimeException unreadable) {
            return false;
        }
    }

    /** Called with each page [fragment] shows, of Tumblr's load type [load], once the page rules are done with it. Never throws. */
    public static void page(@Nullable Object fragment, @Nullable Object load, @Nullable List<?> items) {
        if (!Utils.settingsReady() || items == null || !PatchFamily.Capability.DASHBOARD_PLACE.installed()) return;
        try {
            if (!on() || !following(fragment)) return;
            String type = load instanceof Enum ? ((Enum<?>) load).name() : "";
            Seek now = seek;
            boolean found = false;
            for (Object item : items) {
                PostNote note = DashboardPosts.noteOf(item);
                if (note == PostNote.NONE || note.id == null) continue;
                FOLLOWING.add(note);
                if (now != null && note.id.equals(now.post)) found = true;
            }
            if (now != null && now.tab.get() != fragment) now = null;
            if (NEXT.equals(type)) {
                if (now == null) return;
                now.pages++;
                now.found |= found;
                now.check();
            } else if (PULLED.equals(type)) {
                if (now != null) now.end(false, false);
            } else if (FIRST.contains(type)) {
                if (now != null) {
                    // The list was replaced while looking, so the post has to be in the new one.
                    now.pages++;
                    now.found = found;
                    now.check();
                } else if (tab.get() != fragment) {
                    tab = new WeakReference<>(fragment);
                    String post = saved();
                    if (post == null) return;
                    found = false;
                    for (Object item : items) if (post.equals(DashboardPosts.noteOf(item).id)) found = true;
                    // An older list still looking is gone or replaced, and shows again where it is.
                    if (seek != null) seek.end(false, false);
                    seek = new Seek(fragment, post, found);
                    HookStatus.counted(FamilyNames.RESTORE_DASHBOARD_PLACE, "place sought");
                    seek.check();
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.RESTORE_DASHBOARD_PLACE, "dashboard page", failure);
        }
    }

    /** Injected where a post list has filled [view], one row of the post [card] holds. Never throws. */
    public static void row(@Nullable View view, @Nullable Object card) {
        if (view == null || !Utils.settingsReady() || !PatchFamily.Capability.DASHBOARD_PLACE.installed()) return;
        try {
            PostNote note = card == null ? PostNote.NONE : DashboardPosts.noteOf(card);
            if (note == PostNote.NONE || note.id == null || !FOLLOWING.contains(note) || !on()) {
                ROWS.remove(view);
                return;
            }
            ROWS.put(view, note);
            ViewParent parent = view.getParent();
            if (parent instanceof ViewGroup) filled((ViewGroup) parent, view, note);
            // A new row is filled before the list takes it in.
            else view.post(() -> {
                ViewParent list = view.getParent();
                if (list instanceof ViewGroup && ROWS.get(view) == note) filled((ViewGroup) list, view, note);
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.RESTORE_DASHBOARD_PLACE, "timeline row", failure);
        }
    }

    private static void filled(ViewGroup list, View row, PostNote note) {
        Look look = LOOKS.get(list);
        if (look == null) LOOKS.put(list, look = new Look(list));
        Seek now = seek;
        if (now != null) now.saw(list, row, note);
        else look.soon();
    }

    /** The post whose row is topmost on [list], or null when none of Following's posts is there. */
    @Nullable static String topPost(ViewGroup list) {
        View best = null;
        PostNote shown = null;
        int top = list.getPaddingTop();
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            PostNote note = ROWS.get(child);
            if (note == null || note.id == null || child.getVisibility() != View.VISIBLE || child.getBottom() <= top) continue;
            if (best == null || child.getTop() < best.getTop()) {
                best = child;
                shown = note;
            }
        }
        return shown == null ? null : shown.id;
    }

    /** Looks over a Following list a moment after it scrolled or filled a row, for the post at its top. */
    private static final class Look implements Runnable, ViewTreeObserver.OnScrollChangedListener {
        private final WeakReference<ViewGroup> list;
        private boolean waiting;

        Look(ViewGroup list) {
            this.list = new WeakReference<>(list);
            list.getViewTreeObserver().addOnScrollChangedListener(this);
        }

        void soon() {
            ViewGroup shown = list.get();
            if (!waiting && shown != null) waiting = shown.postDelayed(this, LOOK_AFTER_MILLIS);
        }

        @Override public void onScrollChanged() {
            if (seek == null) soon();
        }

        @Override public void run() {
            waiting = false;
            try {
                ViewGroup shown = list.get();
                // While looking for the place the list's top isn't the reader's, and a tab beside the one shown has rows too.
                if (shown == null || seek != null || !shown.isAttachedToWindow() || !shown.getGlobalVisibleRect(new Rect()) || !on()) return;
                String top = topPost(shown);
                if (top != null) remember(top);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.RESTORE_DASHBOARD_PLACE, "dashboard place", failure);
            }
        }
    }

    /** Looking for [post] in a new Following list. */
    private static final class Seek implements Runnable {
        final WeakReference<Object> tab;
        final String post;
        final long until = SystemClock.uptimeMillis() + SEEK_MILLIS;
        int pages = 1;
        boolean found;
        @Nullable private WeakReference<ViewGroup> list;
        private boolean stepping, aligning;

        Seek(Object tab, String post, boolean found) {
            this.tab = new WeakReference<>(tab);
            this.post = post;
            this.found = found;
            Utils.runOnMainThreadDelayed(() -> end(false, true), SEEK_MILLIS);
        }

        /** Gives up once the last page it may see came without the post. */
        void check() {
            if (!found && pages >= MAX_PAGES) end(false, true);
        }

        /** A row of [note] was filled in [at], the list this seek scrolls. */
        void saw(ViewGroup at, View row, PostNote note) {
            if (list == null || list.get() != at) {
                list = new WeakReference<>(at);
                hide(at, true);
            }
            if (aligning) return;
            if (post.equals(note.id)) {
                // Its first row, put at the top once the list has laid it out. No step runs meanwhile.
                aligning = true;
                at.post(() -> {
                    if (seek != this) return;
                    boolean shown = row.getParent() == at;
                    if (shown) at.scrollBy(0, row.getTop() - at.getPaddingTop());
                    end(shown, !shown);
                });
            } else if (!stepping) {
                stepping = true;
                at.postOnAnimation(this);
            }
        }

        /** A screen further down, which also brings Tumblr's next page once the list's end is near. */
        @Override public void run() {
            stepping = false;
            ViewGroup at = list == null ? null : list.get();
            if (seek != this || at == null || aligning) return;
            try {
                if (SystemClock.uptimeMillis() >= until) {
                    end(false, true);
                    return;
                }
                int screen = at.getHeight() - at.getPaddingTop() - at.getPaddingBottom();
                if (screen > 0 && at.canScrollVertically(1)) at.scrollBy(0, screen);
                if (seek == this) {
                    stepping = true;
                    at.postOnAnimation(this);
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.RESTORE_DASHBOARD_PLACE, "dashboard place", failure);
                end(false, false);
            }
        }

        /** Ends the seek: [placed] when the post is at the top, [missed] when the list goes back to its top with a toast. */
        void end(boolean placed, boolean missed) {
            if (seek != this) return;
            seek = null;
            ViewGroup at = list == null ? null : list.get();
            try {
                if (at != null && missed) {
                    int screen = Math.max(at.getHeight(), 1) * 4;
                    for (int i = 0; i < 50 && at.canScrollVertically(-1); i++) at.scrollBy(0, -screen);
                }
            } finally {
                if (at != null) hide(at, false);
            }
            // A list that never filled a row wasn't shown, so there's nothing to tell.
            if (missed && at != null) {
                HookStatus.counted(FamilyNames.RESTORE_DASHBOARD_PLACE, "place not found");
                Utils.showToastLong(L10n.t("Couldn't find your place, so Following starts at the top."));
            } else if (placed) HookStatus.counted(FamilyNames.RESTORE_DASHBOARD_PLACE, "place restored");
            Look look = at == null ? null : LOOKS.get(at);
            if (look != null) look.soon();
        }
    }

    /** Hides [list] while it's scrolled to the place, and shows it again. */
    private static void hide(View list, boolean hidden) {
        float alpha = hidden ? 0f : 1f;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) list.setTransitionAlpha(alpha);
        else list.setAlpha(alpha);
    }

    private static void remember(String post) {
        if (post.equals(saved())) return;
        place = post;
        if (saving) return;
        saving = true;
        Utils.runOnMainThreadDelayed(() -> {
            saving = false;
            String value = place;
            if (value != null) Utils.runOnBackgroundThread(() -> save(value));
        }, SAVE_AFTER_MILLIS);
    }

    /** The post kept last, read from the file the first time. A file that can't be read keeps none. */
    @Nullable private static String saved() {
        if (read) return place;
        read = true;
        AtomicFile file = file();
        if (file != null) try (FileInputStream input = file.openRead(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[64];
            for (int count; (count = input.read(buffer)) >= 0 && bytes.size() <= 64;) bytes.write(buffer, 0, count);
            String value = new String(bytes.toByteArray(), StandardCharsets.UTF_8).trim();
            if (POST.matcher(value).matches()) place = value;
        } catch (FileNotFoundException none) {
            // No place kept yet.
        } catch (Exception unreadable) {
            Logger.printInfo(() -> "The dashboard place couldn't be read: " + unreadable.getClass().getSimpleName());
        }
        return place;
    }

    private static void save(String post) {
        if (!POST.matcher(post).matches()) return;
        synchronized (FILE_LOCK) {
            AtomicFile file = file();
            if (file == null) return;
            FileOutputStream output = null;
            try {
                output = file.startWrite();
                output.write(post.getBytes(StandardCharsets.UTF_8));
                file.finishWrite(output);
            } catch (Exception failure) {
                if (output != null) file.failWrite(output);
                Logger.printInfo(() -> "The dashboard place couldn't be saved: " + failure.getClass().getSimpleName());
            }
        }
    }

    @Nullable private static AtomicFile file() {
        Context context = Utils.getContext();
        return context == null ? null : new AtomicFile(new File(context.getNoBackupFilesDir(), FILE));
    }

    /** Whether a seek is going on now. */
    static boolean seeking() {
        return seek != null;
    }

    /** Lets go of everything in memory, as a fresh start of the app would. The file stays unless [wipe]. */
    static void restartForTests(boolean wipe) {
        seek = null;
        place = null;
        read = saving = false;
        tab = new WeakReference<>(null);
        FOLLOWING.clear();
        ROWS.clear();
        LOOKS.clear();
        AtomicFile file = file();
        if (wipe && file != null) file.delete();
    }

    /** Writes [post] down as the place, as a list scrolled there would, straight to the file. */
    static void keepForTests(String post) {
        place = post;
        read = true;
        save(post);
    }
}
