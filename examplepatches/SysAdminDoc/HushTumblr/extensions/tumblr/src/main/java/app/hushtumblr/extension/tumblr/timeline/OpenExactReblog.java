/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Open the exact reblog: the name a post was reblogged from, in the post's header, opens that blog
 * at its newest posts. With this on it opens the reblog itself, the post that name made, through
 * the same tumblr.com address Tumblr opens from a link, handed to Tumblr and nothing else.
 *
 * <p>{@link #header} hears which post each header is drawing, and {@link #open} answers the tap.
 * Any header it can't place, a name that isn't the one the post was reblogged from, or a post
 * without the id of its reblog, goes to the blog as it always did.
 */
public final class OpenExactReblog {
    private OpenExactReblog() {}

    private static final Pattern POST = Pattern.compile("[1-9][0-9]{0,29}");
    /** What each header is drawing now. Headers are drawn and tapped on the main thread. */
    private static final Map<Object, PostNote> HEADERS = new WeakHashMap<>();

    private static boolean on() {
        return PostRules.on(PatchFamily.Capability.EXACT_REBLOG, FamilyNames.OPEN_EXACT_REBLOG, Settings.OPEN_EXACT_REBLOG);
    }

    /** Injected first thing where Tumblr draws a post's header [holder] for the post [card]. Never throws. */
    public static void header(@Nullable Object card, @Nullable Object holder) {
        if (holder == null || !Utils.settingsReady() || !PatchFamily.Capability.EXACT_REBLOG.installed()) return;
        try {
            PostNote note = card == null ? PostNote.NONE : DashboardPosts.noteOf(card);
            synchronized (HEADERS) { HEADERS.put(holder, note); }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.OPEN_EXACT_REBLOG, "post header", failure);
        }
    }

    /**
     * Injected first thing where a tap on the blog name [name] in the header [holder] opens that
     * blog. Answers non-zero when it opened the reblog instead, so Tumblr's own step is skipped.
     * Never throws.
     */
    public static int open(@Nullable Object holder, @Nullable String name) {
        if (holder == null || name == null || !Utils.settingsReady()) return 0;
        try {
            if (!on()) return 0;
            PostNote note;
            synchronized (HEADERS) { note = HEADERS.get(holder); }
            Uri address = address(note, name);
            Context context = Utils.getContext();
            if (address == null || context == null) return 0;
            Intent intent = new Intent(Intent.ACTION_VIEW, address).setPackage(context.getPackageName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            HookStatus.counted(FamilyNames.OPEN_EXACT_REBLOG, "reblog opened");
            return 1;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.OPEN_EXACT_REBLOG, "reblog opened", failure);
            return 0;
        }
    }

    /** The address of the reblog [note]'s post was made from, when [name] is the blog that made it, or null. */
    @Nullable static Uri address(@Nullable PostNote note, String name) {
        if (note == null || note.parent == null || !POST.matcher(note.parent).matches() || note.fromBlog == null
                || note.fromBlog.isEmpty() || !note.fromBlog.equals(name)) return null;
        return new Uri.Builder().scheme("https").authority("www.tumblr.com").appendPath(name).appendPath(note.parent).build();
    }

    /** Forgets every header, as a fresh start of the app would. */
    static void restartForTests() {
        synchronized (HEADERS) { HEADERS.clear(); }
    }
}
