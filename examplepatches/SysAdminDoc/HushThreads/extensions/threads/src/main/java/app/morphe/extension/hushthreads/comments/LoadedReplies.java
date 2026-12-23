/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.comments;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
 * {@value #MAX_CHARACTERS} characters of text plus one bounded GIF address per reply.
 * The words never go into a report or the log: a failure here is reported by its kind alone.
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
        final long likes, postedSeconds, forwards, reposts;

        Reply(String key, String author, String text, int chain, long likes, long postedSeconds, long forwards, long reposts) {
            this.reposts = reposts;
            this.forwards = forwards;
            this.likes = likes;
            this.postedSeconds = postedSeconds;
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

        String gifUrl(Object media);

        String author(Object media);

        String mediaId(Object media);

        long likeCount(Object media);

        long forwardCount(Object media);

        long repostCount(Object media);

        Long takenAt(Object media);
    }

    /** Filter comments' reads of a reply, and Save's of a post's author and id. */
    static final Reader THREADS = new Reader() {
        @Override public String threadId(Object thread) { return CommentFilter.threadId(thread); }
        @Override public List<?> items(Object thread) { return CommentFilter.threadItems(thread); }
        @Override public Object media(Object item) { return CommentFilter.itemMedia(item); }
        @Override public String text(Object media) { return CommentFilter.mediaText(media); }
        @Override public String caption(Object media) { return CommentFilter.mediaCaption(media); }
        @Override public String link(Object media) { return CommentFilter.mediaLink(media); }
        @Override public String gifUrl(Object media) { return InstagramMedia.replyGifUrl(media); }
        @Override public String author(Object media) {
            Object user = InstagramMedia.owner(media);
            return user == null ? null : InstagramMedia.username(user);
        }
        @Override public String mediaId(Object media) { return InstagramMedia.mediaId(media); }
        @Override public long likeCount(Object media) { return InstagramMedia.likeCount(media); }
        @Override public long forwardCount(Object media) { return InstagramMedia.forwardCount(media); }
        @Override public long repostCount(Object media) { return InstagramMedia.repostCount(media); }
        @Override public Long takenAt(Object media) { return InstagramMedia.takenAt(media); }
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
            boolean likes = Settings.SAVE_POST_LIKES.get();
            List<Reply> found = new ArrayList<>();
            for (Object thread : threads) {
                if (!room(found, true)) break;
                if (thread != null) read(read, thread, found, likes);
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
    private static void read(Reader read, Object thread, List<Reply> found, boolean likes) {
        List<?> items = read.items(thread);
        if (items == null) return;
        int chain = 0;
        for (Object item : items) {
            Object media = item == null ? null : read.media(item);
            if (media == null) continue;
            // A reply with no words, such as a photo, holds the place of the answers under it, and
            // those can come later, when somebody opens it.
            String words = words(read, media);
            if (!room(found, words != null)) break;
            String id = key(read.mediaId(media));
            if (id == null && chain == 0) id = key(read.threadId(thread));
            String author = trimmed(read.author(media));
            // A reply's date, like its counts, goes in the file only with Save dates and counts on,
            // so a text file without it stays as it was before dates were kept.
            Long takenAt = likes ? read.takenAt(media) : null;
            found.add(new Reply(id, author, words == null ? "" : words, chain, likes ? read.likeCount(media) : -1,
                    takenAt == null || takenAt <= 0 ? -1 : takenAt, likes ? read.forwardCount(media) : -1,
                    likes ? read.repostCount(media) : -1));
            chain++;
        }
    }

    /** Whether [rows] can take one more. Replies with no words are counted apart, so they never cost one with words its place. */
    private static boolean room(List<Reply> rows, boolean words) {
        int same = 0;
        for (Reply row : rows) if (row.text.isEmpty() != words) same++;
        return same < MAX_REPLIES;
    }

    private static void merge(List<Reply> kept, List<Reply> found) {
        Map<String, Integer> at = new LinkedHashMap<>();
        for (int i = 0; i < kept.size(); i++) at.put(kept.get(i).identity(), i);
        int previous = -1;
        int refused = Integer.MAX_VALUE;
        for (Reply reply : found) {
            // What answers a reply there was no room for has nobody to go under.
            if (reply.chain > refused) continue;
            refused = Integer.MAX_VALUE;
            String id = reply.identity();
            Integer place = at.get(id);
            if (place != null) {
                kept.set(place, reply);
                previous = place;
            } else if (!room(kept, !reply.text.isEmpty())) {
                refused = reply.chain;
            } else {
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
        String gif = read.gifUrl(media);
        String body = words.length() == 0 ? null : bounded(words.toString());
        // Store only the attachment's address, like a shared link. Ordinary comments keep their
        // original text budget; never truncate a signed URL into a different request.
        if (gif == null || gif.length() > MAX_CHARACTERS || gif.isEmpty()
                || gif.indexOf('\n') >= 0 || gif.indexOf('\r') >= 0) return body;
        if (body == null || body.equals(gif)) return "GIF: " + gif;
        int linkAt = body.length() - gif.length();
        if (linkAt > 0 && body.charAt(linkAt - 1) == '\n' && body.endsWith(gif)) {
            return body.substring(0, linkAt) + "GIF: " + gif;
        }
        return body + "\nGIF: " + gif;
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

    /** A reply in a text file's tree, with what answers it in Threads' order. The post itself is at -1. */
    private static final class Node {
        final int depth;
        Reply reply;
        List<Node> answers = new ArrayList<>();

        Node(Reply reply, int depth) {
            this.reply = reply;
            this.depth = depth;
        }

        /** Takes out the replies with no words that nothing worded answers, and says whether this one stays. */
        boolean prune() {
            answers.removeIf(answer -> !answer.prune());
            return !answers.isEmpty() || !reply.text.isEmpty();
        }
    }

    /**
     * Puts the replies kept for [post] under [above], and what was kept for each of those under it.
     * A reply Threads showed answering another in its thread is on that reply's own page too, once
     * it's opened. It's one reply, in the page's place, and what answers it stays with it.
     */
    private static void place(String post, Node above, int deepest, Map<String, Node> nodes) {
        List<Reply> kept = post == null || above.depth >= deepest ? null : BY_POST.get(post);
        if (kept == null) return;
        List<Node> inThread = above.answers;
        above.answers = new ArrayList<>();
        List<Node> added = new ArrayList<>();
        List<Node> thread = new ArrayList<>();
        for (Reply reply : kept) {
            while (thread.size() > reply.chain) thread.remove(thread.size() - 1);
            Node answered = thread.isEmpty() ? above : thread.get(thread.size() - 1);
            Node node = reply.key == null ? null : nodes.get(reply.key);
            if (node == null) {
                // Null from here down the thread once it's deeper than the file goes.
                if (answered != null && answered.depth < deepest) {
                    node = new Node(reply, answered.depth + 1);
                    if (reply.key != null) nodes.put(reply.key, node);
                    answered.answers.add(node);
                    added.add(node);
                }
            } else if (inThread.remove(node)) {
                node.reply = reply;
                above.answers.add(node);
            }
            thread.add(node);
        }
        above.answers.addAll(inThread);
        for (Node node : added) place(node.reply.key, node, deepest, nodes);
    }

    /** A snapshot in export order. Only dates inside the chosen depth and count affect the format. */
    public static final class Archive {
        private final Reply[] rows;
        private final byte[] depths;
        private int size;
        private boolean dated;
        private boolean hasForwards;
        private boolean hasReposts;

        private Archive(int limit) {
            rows = new Reply[limit];
            depths = new byte[limit];
        }

        private void write(Node above) {
            for (Node answer : above.answers) {
                if (size == rows.length) return;
                rows[size] = answer.reply;
                depths[size++] = (byte) answer.depth;
                write(answer);
            }
        }

        /** Whether anything is left once the limit has cut the answers off a reply with no words. */
        private boolean finish() {
            while (size > 0 && rows[size - 1].text.isEmpty()) size--;
            for (int i = 0; i < size; i++) {
                if (rows[i].postedSeconds > 0) dated = true;
                if (rows[i].forwards >= 0) hasForwards = true;
                if (rows[i].reposts >= 0) hasReposts = true;
            }
            return size > 0;
        }

        public boolean hasDates() {
            return dated;
        }

        public boolean hasForwards() { return hasForwards; }

        public boolean hasReposts() { return hasReposts; }

        /** [likes] is Save dates and counts. Off, the replies are as plain as before it existed. */
        public void appendTo(StringBuilder out, boolean likes, boolean forwards, boolean reposts) {
            boolean dates = likes && dated;
            for (int i = 0; i < size; i++) {
                Reply reply = rows[i];
                int depth = depths[i];
                if (i != 0) out.append('\n');
                indent(out, depth);
                out.append("- ");
                if (dates) field(out, "[posted: ", reply.postedSeconds);
                if (likes) field(out, "[likes: ", reply.likes);
                if (forwards) field(out, "[forwards: ", reply.forwards);
                if (reposts) field(out, "[reposts: ", reply.reposts);
                String text = reply.text;
                if (reply.author != null) out.append('@').append(reply.author).append(": ");
                // A plain file tells an answer from a list by its name, and words that start with a
                // name would be taken for one.
                else if ((!likes && depth > 0) || text.startsWith("@")) out.append(NO_AUTHOR).append(": ");
                int start = 0;
                for (int pos = 0; pos < text.length(); pos++) {
                    char c = text.charAt(pos);
                    if (c != '\n' && c != '\r') continue;
                    out.append(text, start, pos).append('\n');
                    indent(out, depth + 1);
                    if (c == '\r' && pos + 1 < text.length() && text.charAt(pos + 1) == '\n') pos++;
                    start = pos + 1;
                    if (likes || quotedInPlainFile(text, start, lineEnd(text, start))) out.append("| ");
                }
                out.append(text, start, text.length());
            }
        }

        private static int lineEnd(String text, int start) {
            int end = start;
            while (end < text.length() && text.charAt(end) != '\n' && text.charAt(end) != '\r') end++;
            return end;
        }

        private static void indent(StringBuilder out, int level) {
            for (int i = 0; i < level; i++) out.append("  ");
        }

        private static void field(StringBuilder out, String prefix, long value) {
            out.append(prefix);
            if (value < 0) out.append('?'); else out.append(value);
            out.append("] ");
        }
    }

    /**
     * Whether a line reads as somebody's reply in a text file: a bullet, then "@name: ". A bullet
     * alone doesn't, since people type lists.
     */
    public static boolean readsAsReply(String text, int start, int end) {
        while (start < end && text.charAt(start) == ' ') start++;
        if (!text.startsWith("- @", start)) return false;
        int name = start + 3;
        int colon = name;
        while (colon < end && text.charAt(colon) != ':' && !Character.isWhitespace(text.charAt(colon))) colon++;
        return colon > name && colon + 1 < end && text.startsWith(": ", colon);
    }

    /** Stands where a reply's "@name" goes when Threads gave none and the file needs one. No username has it. */
    public static final String NO_AUTHOR = "@?";

    /**
     * Whether a reply's later line gets a "| " in a file without dates and counts: one that reads as
     * a reply, so a quoted reply isn't taken for a real one, or one that has that mark already.
     */
    public static boolean quotedInPlainFile(String text, int start, int end) {
        while (start < end && text.startsWith("| ", start)) start += 2;
        return readsAsReply(text, start, end);
    }

    /**
     * Up to [limit] of the post's loaded replies down [levels] levels more, in Threads' order.
     * Null when none is kept or the switch is off. Never throws.
     */
    public static Archive forPost(String postId, int limit, int levels) {
        try {
            String post = key(postId);
            if (post == null || !wanted()) return null;
            synchronized (BY_POST) {
                Node top = new Node(null, -1);
                Map<String, Node> nodes = new HashMap<>();
                nodes.put(post, top);
                place(post, top, Math.max(0, Math.min(MAX_LEVELS, levels)), nodes);
                top.answers.removeIf(answer -> !answer.prune());
                Archive archive = new Archive(Math.max(1, Math.min(MAX_REPLIES, limit)));
                archive.write(top);
                return archive.finish() ? archive : null;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_COMMENTS, "replies for a text file", failure);
            return null;
        }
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
