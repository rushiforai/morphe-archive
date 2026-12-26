/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import android.content.Context;
import android.util.AtomicFile;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
 * Mark posts you already reblogged: Tumblr already lights the reblog button of the exact post you
 * reblogged. This keeps the id of the post each of those goes back to, so any other reblog of the
 * same post lights up too, reads to TalkBack as reblogged before, and with Hide posts you already
 * reblogged leaves the dashboard.
 *
 * <p>Tumblr notes a reblog made on this phone in its own list ({@link #reblogged}), and drops it
 * again when the reblog fails or is undone ({@link #unreblogged}). Nothing is fetched: a post you
 * reblogged somewhere else, or before this was on, is never in the list.
 *
 * <p>The list is private to the phone, kept for each account, {@link #MAX_POSTS} at most with the
 * oldest dropped. It's never a setting, never in a backup and never in a report.
 */
public final class RebloggedPosts {
    private RebloggedPosts() {}

    static final int MAX_POSTS = 5000;
    static final int MAX_ACCOUNTS = 4;
    /** How many posts the reblog button was asked about lately, whose root a reblog of them takes. */
    static final int RECENT = 500;
    static final long SAVE_AFTER_MILLIS = 4000;
    static final int MAX_BYTES = 1024 * 1024;
    private static final String FILE = "hushtumblr-reblogged-posts.txt";
    private static final String HEADER = "hushtumblr-reblogged-posts 1";
    private static final Pattern POST = Pattern.compile("[1-9][0-9]{0,29}"), ACCOUNT = Pattern.compile("[0-9a-f]{64}");

    private static final Object LOCK = new Object(), FILE_LOCK = new Object();
    /** Each account's roots, the one reblogged longest ago first. Null until something first asks. */
    @Nullable private static LinkedHashMap<String, LinkedHashSet<String>> store;
    /** The list as it was before it was last cleared, until another post is reblogged. */
    @Nullable private static LinkedHashMap<String, LinkedHashSet<String>> before;
    private static boolean saving;
    /** The posts the reblog button was drawn for lately, each with the post it goes back to. */
    private static final LinkedHashMap<String, String> ROOTS = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > RECENT; }
    };
    /** The reblogs made since Tumblr started, each with the root it added, for an undo. */
    private static final LinkedHashMap<String, String> ADDED = new LinkedHashMap<String, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > RECENT; }
    };

    private static boolean on() {
        return PostRules.on(PatchFamily.Capability.REBLOGGED_POSTS, FamilyNames.MARK_REBLOGGED_POSTS, Settings.MARK_REBLOGGED_POSTS);
    }

    @Nullable private static String currentAccount() {
        RootPostMutes.AccountSnapshot account = RootPostMutes.accountSnapshot();
        return account == null ? null : account.accountKey;
    }

    @Nullable private static String rootOf(PostNote note) {
        return note.root != null ? note.root : note.id;
    }

    /**
     * Injected where Tumblr builds a post's reblog button: [reblogged] is non-zero when Tumblr lights
     * it, [item] is the post's card or model and [post] the id Tumblr asked about. Answers non-zero
     * to light it, which it also does for a post whose root you reblogged. Never throws.
     */
    public static int marked(int reblogged, @Nullable Object item, @Nullable String post) {
        if (!Utils.settingsReady()) return reblogged;
        try {
            if (!on()) return reblogged;
            String root = rootOf(DashboardPosts.noteOf(item));
            if (root == null || !POST.matcher(root).matches()) return reblogged;
            String account = currentAccount();
            synchronized (LOCK) {
                if (post != null) ROOTS.put(post, root);
                if (reblogged != 0 || account == null) return reblogged;
                LinkedHashSet<String> roots = store().get(account);
                return roots != null && roots.contains(root) ? 1 : 0;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MARK_REBLOGGED_POSTS, "reblog button", failure);
            return reblogged;
        }
    }

    /** Injected first thing where Tumblr notes that you reblogged [post]. Never throws. */
    public static void reblogged(@Nullable String post) {
        if (!Utils.settingsReady() || post == null) return;
        try {
            if (!on()) return;
            String account = currentAccount();
            if (account == null || !ACCOUNT.matcher(account).matches()) return;
            synchronized (LOCK) {
                String root = ROOTS.get(post);
                if (root == null) root = post;
                if (!POST.matcher(root).matches()) return;
                LinkedHashSet<String> roots = store().remove(account);
                if (roots == null) roots = new LinkedHashSet<>();
                store().put(account, roots);
                if (!roots.remove(root)) ADDED.put(post, root);
                roots.add(root);
                trim(roots, MAX_POSTS);
                trim(store().keySet(), MAX_ACCOUNTS);
                before = null;
                saveSoon();
            }
            HookStatus.counted(FamilyNames.MARK_REBLOGGED_POSTS, "reblog noted");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MARK_REBLOGGED_POSTS, "reblog noted", failure);
        }
    }

    /** Injected first thing where Tumblr forgets your reblog of [post], which failed or was undone. Never throws. */
    public static void unreblogged(@Nullable String post) {
        if (!Utils.settingsReady() || post == null) return;
        try {
            String account = currentAccount();
            synchronized (LOCK) {
                String root = ADDED.remove(post);
                LinkedHashSet<String> roots = root == null || account == null ? null : store().get(account);
                if (roots != null && roots.remove(root)) saveSoon();
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MARK_REBLOGGED_POSTS, "reblog undone", failure);
        }
    }

    /**
     * Injected where the reblog button reads its spoken label [text]: with [reblogged] non-zero, the
     * button is lit, and the label says it was reblogged before. Never throws.
     */
    public static String description(@Nullable String text, int reblogged) {
        if (!Utils.settingsReady() || text == null || reblogged == 0) return text;
        try {
            return on() ? text + ", " + L10n.t("reblogged before") : text;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MARK_REBLOGGED_POSTS, "reblog label", failure);
            return text;
        }
    }

    /**
     * [items], a dashboard page for [fragment], without the posts you reblogged before while Hide
     * posts you already reblogged is on. Your own posts and reblogs stay. Never throws.
     */
    public static List<?> page(@Nullable Object fragment, @Nullable List<?> items) {
        if (!Utils.settingsReady() || items == null || items.isEmpty()) return items;
        try {
            if (!on() || !Settings.HIDE_REBLOGGED_POSTS.get() || !RootPostMutes.onDashboard(fragment)) return items;
            String account = currentAccount();
            LinkedHashSet<String> roots;
            synchronized (LOCK) {
                LinkedHashSet<String> saved = account == null ? null : store().get(account);
                roots = saved == null ? null : new LinkedHashSet<>(saved);
            }
            if (roots == null || roots.isEmpty()) return items;
            List<Object> kept = new ArrayList<>(items.size());
            for (Object item : items) {
                PostNote note = DashboardPosts.noteOf(item);
                String root = rootOf(note);
                boolean yours = (note.facts & (DashboardPosts.OWN | DashboardPosts.OWN_REBLOG)) != 0;
                if (root == null || yours || !roots.contains(root)) kept.add(item);
            }
            if (kept.size() == items.size()) return items;
            for (int i = kept.size(); i < items.size(); i++) HookStatus.counted(FamilyNames.MARK_REBLOGGED_POSTS, "post removed");
            // Tumblr takes an empty page for the end of the feed, so the fragment is told to go on.
            if (kept.isEmpty()) TimelinePaging.emptied(FamilyNames.MARK_REBLOGGED_POSTS);
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MARK_REBLOGGED_POSTS, "dashboard page", failure);
            return items;
        }
    }

    /** How many posts the phone remembers, every account's together. */
    public static int remembered() {
        synchronized (LOCK) {
            int count = 0;
            for (LinkedHashSet<String> roots : store().values()) count += roots.size();
            return count;
        }
    }

    /** Whether {@link #clearOrPutBack} would bring back the list it cleared last. */
    public static boolean canPutBack() {
        synchronized (LOCK) { return before != null; }
    }

    /** Forgets every reblogged post, or puts back the ones forgotten last. */
    public static void clearOrPutBack() {
        synchronized (LOCK) {
            if (before != null) {
                store = before;
                before = null;
            } else {
                before = store();
                store = new LinkedHashMap<>();
            }
            ADDED.clear();
        }
        Utils.runOnBackgroundThread(RebloggedPosts::save);
    }

    private static void trim(Iterable<String> set, int most) {
        int size = 0;
        for (String ignored : set) size++;
        for (Iterator<String> oldest = set.iterator(); size > most; size--) {
            oldest.next();
            oldest.remove();
        }
    }

    private static void saveSoon() {
        if (saving) return;
        saving = true;
        Utils.runOnMainThreadDelayed(() -> {
            if (!Utils.runOnBackgroundThread(RebloggedPosts::save)) synchronized (LOCK) { saving = false; }
        }, SAVE_AFTER_MILLIS);
    }

    static String encode(Map<String, LinkedHashSet<String>> accounts) {
        StringBuilder text = new StringBuilder(HEADER).append('\n');
        for (Map.Entry<String, LinkedHashSet<String>> account : accounts.entrySet()) {
            text.append('@').append(account.getKey()).append('\n');
            for (String root : account.getValue()) text.append(root).append('\n');
        }
        return text.toString();
    }

    /** What [text] holds. A line that isn't a post or an account is skipped. */
    static LinkedHashMap<String, LinkedHashSet<String>> decode(String text) {
        LinkedHashMap<String, LinkedHashSet<String>> accounts = new LinkedHashMap<>();
        String[] lines = text.split("\n");
        if (!lines[0].equals(HEADER)) return accounts;
        LinkedHashSet<String> roots = null;
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("@")) {
                String account = line.substring(1);
                roots = null;
                if (ACCOUNT.matcher(account).matches()) accounts.put(account, roots = new LinkedHashSet<>());
            } else if (roots != null && POST.matcher(line).matches()) {
                roots.add(line);
            }
        }
        for (LinkedHashSet<String> kept : accounts.values()) trim(kept, MAX_POSTS);
        trim(accounts.keySet(), MAX_ACCOUNTS);
        return accounts;
    }

    /** The store, read from its file the first time. Holds [LOCK] already. A file that can't be read starts over. */
    private static LinkedHashMap<String, LinkedHashSet<String>> store() {
        if (store != null) return store;
        LinkedHashMap<String, LinkedHashSet<String>> read = new LinkedHashMap<>();
        AtomicFile file = file();
        if (file != null) try (FileInputStream input = file.openRead(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[16384];
            for (int count; (count = input.read(buffer)) >= 0 && bytes.size() <= MAX_BYTES;) bytes.write(buffer, 0, count);
            if (bytes.size() <= MAX_BYTES) read = decode(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
        } catch (FileNotFoundException none) {
            // Nothing has been reblogged yet.
        } catch (Exception unreadable) {
            Logger.printInfo(() -> "The reblogged posts couldn't be read: " + unreadable.getClass().getSimpleName());
        }
        return store = read;
    }

    /** Writes the store as it is now. One at a time, so an older copy never lands last. */
    private static void save() {
        synchronized (FILE_LOCK) {
            byte[] bytes;
            synchronized (LOCK) {
                saving = false;
                bytes = encode(store()).getBytes(StandardCharsets.UTF_8);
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
                Logger.printInfo(() -> "The reblogged posts couldn't be saved: " + failure.getClass().getSimpleName());
            }
        }
    }

    @Nullable private static AtomicFile file() {
        Context context = Utils.getContext();
        return context == null ? null : new AtomicFile(new File(context.getNoBackupFilesDir(), FILE));
    }

    /** Notes a reblog of [post] by the account that's signed in, whatever the switch says. */
    static void rememberForTests(String post) {
        synchronized (LOCK) {
            String account = currentAccount();
            if (account == null) return;
            LinkedHashSet<String> roots = store().get(account);
            if (roots == null) store().put(account, roots = new LinkedHashSet<>());
            roots.add(post);
        }
    }

    /** Lets go of everything in memory, as a fresh start of the app would. The file stays unless [wipe]. */
    static void restartForTests(boolean wipe) {
        synchronized (LOCK) {
            store = before = null;
            saving = false;
            ROOTS.clear();
            ADDED.clear();
            AtomicFile file = file();
            if (wipe && file != null) file.delete();
        }
    }
}
