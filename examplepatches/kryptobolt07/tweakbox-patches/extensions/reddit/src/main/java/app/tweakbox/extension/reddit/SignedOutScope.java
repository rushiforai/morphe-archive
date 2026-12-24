package app.tweakbox.extension.reddit;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Remembers which posts the open Post Detail screens show signed out, and decides which GraphQL
 * operations belong to them. Everything else keeps the signed-in session, whatever is on screen.
 */
final class SignedOutScope {
    /** Signed-in read of one post. Its reply is replaced only if Reddit withholds the post. */
    static final String CHECK = "check";
    static final String READ = "read";
    static final String WRITE = "write";
    static final String TRACK = "track";

    /** A screen that is created but never attached stops counting after this long. */
    private static final long UNATTACHED_TTL_MS = 10_000L;
    /** Replies may still arrive shortly after the screen closes. */
    private static final long LATE_REPLY_MS = 10_000L;

    private static final String POST_PREFIX = "t3_";
    private static final String COMMENT_PREFIX = "t1_";
    private static final String MUTATION = "Mutation";
    /** Header buttons on a post that act on the account without naming the post. */
    private static final Set<String> ACCOUNT_WRITES = new HashSet<>(Arrays.asList(
        "UpdateSubredditSubscriptions", "UpdateProfileFollowState", "UpdateRedditorBlockState",
        "UpdateActiveUserMute", "CreateAwardOrder"
    ));

    private static final class Screen {
        final Set<String> signedOut = new HashSet<>();
        final Set<String> refused = new HashSet<>();
        long touchedAt;
        boolean attached;
        boolean closed;

        boolean isLive(long now) {
            return attached || (!closed && now - touchedAt <= UNATTACHED_TTL_MS);
        }
    }

    private final Map<Object, Screen> screens = new WeakHashMap<>();
    private Set<String> lastClosed = Collections.emptySet();
    private long lastClosedAt;
    /** Lets every request outside Post Detail skip the checks below. */
    private volatile boolean anyOpen;

    static String normalize(String postId) {
        if (postId == null) return null;
        String id = postId.trim().toLowerCase(Locale.US);
        if (id.startsWith(POST_PREFIX)) id = id.substring(POST_PREFIX.length());
        return id.isEmpty() ? null : id;
    }

    synchronized void open(Object key, long now) {
        Screen screen = new Screen();
        screen.touchedAt = now;
        screens.put(key, screen);
        anyOpen = true;
    }

    /** Returns true when the screen already shows a post signed out, as it does on return to it. */
    synchronized boolean attach(Object key, long now) {
        Screen screen = screens.get(key);
        if (screen == null) {
            screen = new Screen();
            screens.put(key, screen);
        }
        screen.touchedAt = now;
        screen.attached = true;
        screen.closed = false;
        anyOpen = true;
        return !screen.signedOut.isEmpty();
    }

    synchronized void detach(Object key, long now) {
        Screen screen = screens.get(key);
        if (screen == null) return;
        screen.attached = false;
        screen.closed = true;
        if (!screen.signedOut.isEmpty()) {
            lastClosed = new HashSet<>(screen.signedOut);
            lastClosedAt = now;
        }
        refresh(now);
        notifyAll();
    }

    /** Ties a post to the newest open screen. Returns false when that screen is already gone. */
    synchronized boolean markSignedOut(String postId, long now) {
        Screen screen = newest(now);
        if (screen == null) return false;
        screen.signedOut.add(normalize(postId));
        notifyAll();
        return true;
    }

    synchronized void markRefused(String postId, long now) {
        Screen screen = newest(now);
        if (screen != null) screen.refused.add(normalize(postId));
        notifyAll();
    }

    synchronized boolean isSignedOut(String postId, long now) {
        String id = normalize(postId);
        for (Screen screen : screens.values()) {
            if (screen.isLive(now) && screen.signedOut.contains(id)) return true;
        }
        return false;
    }

    /** Also true briefly after the screen closes, so a late reply does not reach the cache. */
    synchronized boolean isOrWasSignedOut(String postId, long now) {
        return isSignedOut(postId, now)
            || (now - lastClosedAt <= LATE_REPLY_MS && lastClosed.contains(normalize(postId)));
    }

    /** Waits for the post's own reply to settle whether the post is shown signed out. */
    synchronized boolean awaitSignedOut(String postId, long now, long timeoutMs) {
        String id = normalize(postId);
        long deadline = System.nanoTime() + timeoutMs * 1_000_000L;
        while (true) {
            if (isSignedOut(id, now)) return true;
            Screen screen = newest(now);
            long leftMs = (deadline - System.nanoTime()) / 1_000_000L;
            if (screen == null || screen.refused.contains(id) || leftMs <= 0) return false;
            try {
                wait(leftMs);
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }

    /** True while the screen in front shows a post signed out. */
    synchronized boolean isFrontSignedOut() {
        for (Screen screen : screens.values()) {
            if (screen.attached && !screen.signedOut.isEmpty()) return true;
        }
        return false;
    }

    /**
     * Returns {@code kind:postId} for an operation that concerns a post on screen, or null to leave
     * it alone. Reddit's operations print as {@code NameQuery(id=t3_..., ...)}, which carries the
     * name, the kind and every variable.
     */
    String classify(Object operation, long now) {
        if (!anyOpen || operation == null) return null;
        String text = operation.toString();
        int end = text.indexOf('(');
        if (end <= 0) return null;
        String name = text.substring(0, end);
        boolean mutation = name.endsWith(MUTATION);

        Ids ids = new Ids(text, end);
        boolean signedOut;
        if (ids.post != null) {
            signedOut = isSignedOut(ids.post, now);
            if (!signedOut) return mutation || !isAnyLive(now) ? null : CHECK + ':' + ids.post;
        } else {
            signedOut = ((ids.comment && !ids.manyPosts) || (mutation && isAccountWrite(name)))
                && isFrontSignedOut();
        }
        if (!signedOut) return null;
        String kind = !mutation ? READ : isTracking(name.toLowerCase(Locale.US)) ? TRACK : WRITE;
        return kind + ':' + (ids.post == null ? "" : ids.post);
    }

    /** The post in one field of an object's printed form, without the prefix. Reddit prints it bare, prefixed or wrapped. */
    static String postIdIn(String text, String field) {
        Matcher match = Pattern.compile("[(\\s]" + field + "=(?:\\w+\\((?:\\w+=)?)?([A-Za-z0-9_]+)[,)]").matcher(text);
        String id = match.find() ? normalize(match.group(1)) : null;
        return "null".equals(id) ? null : id;
    }

    /** The one post an operation is about, found in its printed variables. */
    private static final class Ids {
        final String post;
        final boolean manyPosts;
        final boolean comment;

        Ids(String text, int from) {
            String direct = null;
            String listed = null;
            boolean many = false;
            boolean anyComment = false;
            int length = text.length();
            for (int start = from; start < length; start++) {
                if (!isIdChar(text.charAt(start))) continue;
                int stop = start + 1;
                while (stop < length && isIdChar(text.charAt(stop))) stop++;
                if (stop - start > POST_PREFIX.length()) {
                    if (text.startsWith(POST_PREFIX, start)) {
                        String id = normalize(text.substring(start, stop));
                        // `postId=t3_...` names the subject. Lists can be context or a feed batch.
                        if (start > 0 && text.charAt(start - 1) == '=') {
                            if (direct == null) direct = id;
                        } else if (listed == null) {
                            listed = id;
                        } else {
                            many |= !listed.equals(id);
                        }
                    } else if (text.startsWith(COMMENT_PREFIX, start)) {
                        anyComment = true;
                    }
                }
                start = stop;
            }
            post = direct != null ? direct : many ? null : listed;
            manyPosts = many;
            comment = anyComment;
        }

        private static boolean isIdChar(char c) {
            return c == '_' || (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
        }
    }

    static boolean isAccountWrite(String name) {
        return ACCOUNT_WRITES.contains(name.substring(0, name.length() - MUTATION.length()));
    }

    static boolean isTracking(String name) {
        return name.startsWith("record") || name.startsWith("track") || name.startsWith("log")
            || name.contains("impression") || name.contains("recenthistory")
            || name.contains("visited") || name.contains("viewed");
    }

    private synchronized boolean isAnyLive(long now) {
        refresh(now);
        return anyOpen;
    }

    private Screen newest(long now) {
        Screen newest = null;
        for (Screen screen : screens.values()) {
            if (screen.isLive(now) && (newest == null || screen.touchedAt > newest.touchedAt)) newest = screen;
        }
        return newest;
    }

    private void refresh(long now) {
        anyOpen = newest(now) != null;
    }
}
