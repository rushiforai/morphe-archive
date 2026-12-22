/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.comments;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.hushthreads.download.InstagramMedia;
import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * The replies Threads has already loaded for the posts opened lately, kept for the text file a
 * saved video can take. Nothing here asks Threads or the network for anything: an opened post's
 * replies are kept as Filter comments' hook hands them over ({@link CommentFilter#filter}), in
 * Threads' own order, and a reply that was opened brings its own loaded replies in under it.
 *
 * <p>Kept only while Save replies with a video is on, and let go of when it's turned off. Bounded:
 * the {@value #MAX_POSTS} posts opened last, {@value #MAX_REPLIES} replies each, and
 * {@value #MAX_CHARACTERS} characters a reply. The words never go into a report or the log: a
 * failure here is reported by its kind alone.
 */
public final class LoadedReplies {
    private LoadedReplies() {
    }

    static final int MAX_POSTS = 32;
    static final int MAX_CHARACTERS = 2048;

    /** The most replies kept for a post, and so the most a text file can list. */
    public static final int MAX_REPLIES = 500;

    /** The deepest a text file's replies go below the post's own replies. */
    public static final int MAX_LEVELS = 5;

    /**
     * One reply as kept: the key its own replies are kept under, or null when it has none; who
     * wrote it, or null; what it says; and how far down its thread it sits, 0 for the reply itself
     * and 1 for the post Threads shows answering it in the same thread.
     */
    static final class Reply {
        final String key;
        final String author;
        final String text;
        final int chain;

        Reply(String key, String author, String text, int chain) {
            this.key = key;
            this.author = author;
            this.text = text;
            this.chain = chain;
        }

        /** What tells two kept replies apart: the key, or for a reply with none, the reply itself. */
        String identity() {
            return key != null ? "key " + key : "reply " + chain + " " + author + " " + text;
        }
    }

    /** How a reply thread is read. On a phone, the reads the patches write. A test hands in its own. */
    interface Reader {
        String threadId(Object thread);

        List<?> items(Object thread);

        Object media(Object item);

        String text(Object media);

        String caption(Object media);

        String link(Object media);

        String author(Object media);

        String mediaId(Object media);
    }

    /** Filter comments' reads of a reply, and Save's of a post's author and id. */
    static final Reader THREADS = new Reader() {
        @Override public String threadId(Object thread) { return CommentFilter.threadId(thread); }
        @Override public List<?> items(Object thread) { return CommentFilter.threadItems(thread); }
        @Override public Object media(Object item) { return CommentFilter.itemMedia(item); }
        @Override public String text(Object media) { return CommentFilter.mediaText(media); }
        @Override public String caption(Object media) { return CommentFilter.mediaCaption(media); }
        @Override public String link(Object media) { return CommentFilter.mediaLink(media); }
        @Override public String author(Object media) {
            Object user = InstagramMedia.owner(media);
            return user == null ? null : InstagramMedia.username(user);
        }
        @Override public String mediaId(Object media) { return InstagramMedia.mediaId(media); }
    };

    /** The reader {@link #keep} uses. A test sets its own and puts this back. */
    static volatile Reader reader = THREADS;

    /** Each post's kept replies by the post's key, the post used last at the end. */
    private static final Map<String, List<Reply>> BY_POST = new LinkedHashMap<String, List<Reply>>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, List<Reply>> eldest) {
            return size() > MAX_POSTS;
        }
    };

    /** Only a live permalink screen can identify a later page that carries no root of its own. */
    private static final class ScreenRoot extends WeakReference<Object> {
        String root;

        ScreenRoot(Object coordinator, String root) {
            super(coordinator);
            this.root = root;
        }
    }

    private static final List<ScreenRoot> SCREENS = new ArrayList<>();

    static String rootFor(Object coordinator, String explicitRoot) {
        String post = key(explicitRoot);
        if (coordinator == null) return post;
        synchronized (BY_POST) {
            for (int i = SCREENS.size() - 1; i >= 0; i--) {
                ScreenRoot screen = SCREENS.get(i);
                Object live = screen.get();
                if (live == null) {
                    SCREENS.remove(i);
                } else if (live == coordinator) {
                    if (post != null) screen.root = post;
                    return screen.root;
                }
            }
            if (post != null) SCREENS.add(new ScreenRoot(coordinator, post));
            return post;
        }
    }

    /** Whether replies are kept now, which is while the switch is on. Off, what was kept is let go. */
    static boolean wanted() {
        boolean on;
        try {
            on = Utils.settingsReady() && Settings.SAVE_POST_REPLIES.get();
        } catch (Throwable failure) {
            on = false;
        }
        if (!on) clear();
        return on;
    }

    static void clear() {
        synchronized (BY_POST) {
            BY_POST.clear();
            SCREENS.clear();
        }
    }

    /** How many posts have replies kept. For tests. */
    static int posts() {
        synchronized (BY_POST) {
            return BY_POST.size();
        }
    }

    /** How many replies are kept for [postId]. For tests. */
    static int replies(String postId) {
        synchronized (BY_POST) {
            List<Reply> kept = BY_POST.get(key(postId));
            return kept == null ? 0 : kept.size();
        }
    }

    /**
     * Keeps [threads], the replies Threads shows under the post [root], in their order. A reply it
     * keeps already is updated where it stands. New threads go on the end; new posts within a
     * thread stay with the post they answer. Never throws.
     */
    static void keep(String root, List<?> threads) {
        try {
            String post = key(root);
            if (post == null || threads == null || threads.isEmpty() || !wanted()) return;
            Reader read = reader;
            List<Reply> found = new ArrayList<>();
            for (Object thread : threads) {
                if (found.size() >= MAX_REPLIES) break;
                if (thread != null) read(read, thread, found);
            }
            if (found.isEmpty()) return;
            synchronized (BY_POST) {
                List<Reply> kept = BY_POST.get(post);
                if (kept == null) {
                    kept = new ArrayList<>();
                    BY_POST.put(post, kept);
                }
                merge(kept, found);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_COMMENTS, "replies kept for a text file", failure);
        }
    }

    /** The posts one reply thread holds, in order: the reply, then what answers it in the same thread. */
    private static void read(Reader read, Object thread, List<Reply> found) {
        List<?> items = read.items(thread);
        if (items == null) return;
        int chain = 0;
        for (Object item : items) {
            if (found.size() >= MAX_REPLIES) return;
            Object media = item == null ? null : read.media(item);
            if (media == null) continue;
            String words = words(read, media);
            if (words == null) continue;
            String id = key(read.mediaId(media));
            if (id == null && chain == 0) id = key(read.threadId(thread));
            String author = trimmed(read.author(media));
            found.add(new Reply(id, author, bounded(words), chain));
            chain++;
        }
    }

    private static void merge(List<Reply> kept, List<Reply> found) {
        Map<String, Integer> at = new LinkedHashMap<>();
        for (int i = 0; i < kept.size(); i++) at.put(kept.get(i).identity(), i);
        int previous = -1;
        for (Reply reply : found) {
            String id = reply.identity();
            Integer place = at.get(id);
            if (place != null) {
                kept.set(place, reply);
                previous = place;
            } else if (kept.size() < MAX_REPLIES) {
                // A later page may expand a thread that already precedes other kept threads.
                int insert = reply.chain == 0 ? kept.size() : previous + 1;
                kept.add(insert, reply);
                at.put(id, insert);
                for (int i = insert + 1; i < kept.size(); i++) at.put(kept.get(i).identity(), i);
                previous = insert;
            }
        }
    }

    /** A post's text, its caption when that says something else, and the link it shares, a line each. */
    private static String words(Reader read, Object media) {
        StringBuilder words = new StringBuilder();
        String text = trimmed(read.text(media));
        String caption = trimmed(read.caption(media));
        if (caption != null && caption.equals(text)) caption = null;
        for (String part : new String[] { text, caption, trimmed(read.link(media)) }) {
            if (part == null) continue;
            if (words.length() > 0) words.append('\n');
            words.append(part);
        }
        return words.length() == 0 ? null : words.toString();
    }

    private static String bounded(String text) {
        if (text.length() <= MAX_CHARACTERS) return text;
        int end = MAX_CHARACTERS;
        // Never half of a character that takes two.
        if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
        return text.substring(0, end);
    }

    private static String trimmed(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * The Replies part of a text file for the post [postId]: up to [limit] replies, from the post's
     * own replies down [levels] levels more, in Threads' order. Each is "- @name: what it says",
     * two spaces in for each level. Null when none is kept or the switch is off. Never throws.
     */
    public static String forPost(String postId, int limit, int levels) {
        try {
            String post = key(postId);
            if (post == null || !wanted()) return null;
            StringBuilder out = new StringBuilder();
            int[] left = { Math.max(1, Math.min(MAX_REPLIES, limit)) };
            Set<String> seen = new HashSet<>();
            seen.add(post);
            synchronized (BY_POST) {
                write(out, post, 0, Math.max(0, Math.min(MAX_LEVELS, levels)), left, seen);
            }
            return out.length() == 0 ? null : out.toString();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_COMMENTS, "replies for a text file", failure);
            return null;
        }
    }

    private static void write(StringBuilder out, String post, int level, int deepest, int[] left, Set<String> seen) {
        List<Reply> replies = BY_POST.get(post);
        if (replies == null) return;
        for (Reply reply : new ArrayList<>(replies)) {
            if (left[0] <= 0) return;
            int at = level + reply.chain;
            if (at > deepest) continue;
            if (reply.key != null && !seen.add(reply.key)) continue;
            line(out, at, reply);
            left[0]--;
            if (reply.key != null && at < deepest) write(out, reply.key, at + 1, deepest, left, seen);
        }
    }

    private static void line(StringBuilder out, int level, Reply reply) {
        StringBuilder indent = new StringBuilder();
        for (int i = 0; i < level; i++) indent.append("  ");
        if (out.length() > 0) out.append('\n');
        out.append(indent).append("- ");
        if (reply.author != null) out.append('@').append(reply.author).append(": ");
        out.append(reply.text.replace("\r\n", "\n").replace("\r", "\n").replace("\n", "\n" + indent + "  "));
    }

    /** A post's key: its number, from the {@code <number>_<poster's number>} form too. */
    static String key(String id) {
        if (id == null) return null;
        String trimmed = id.trim();
        if (trimmed.isEmpty()) return null;
        int underscore = trimmed.indexOf('_');
        if (underscore > 0 && digits(trimmed.substring(0, underscore)) && digits(trimmed.substring(underscore + 1))) {
            return trimmed.substring(0, underscore);
        }
        return trimmed;
    }

    private static boolean digits(String value) {
        if (value.isEmpty()) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
