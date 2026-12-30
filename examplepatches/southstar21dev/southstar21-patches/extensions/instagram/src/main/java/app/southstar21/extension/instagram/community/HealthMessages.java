package app.southstar21.extension.instagram.community;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.shared.community.Api;
import app.southstar21.extension.shared.community.Community;

/**
 * My status messages on the patches, from the Community server: "Reels glass: known issue on this
 * build, a fix is coming". Only words: nothing in the app is switched off by one. They show in
 * Health's "From southstar21" card, on the patch's page and under its row on Home.
 * <p>
 * Asked for only when the Community patch is in this build and the privacy policy as it is now
 * was agreed to ({@link Community#healthShown()}): once as Instagram starts, and when Health opens
 * if the last answer is older than {@link #PAGE_MAX_AGE_MS}. The request carries nothing: the
 * messages for this Instagram build are picked here. Kept in memory for the session.
 */
public final class HealthMessages {
    /** Health asks again when the last answer is older than this (the server's own cache time). */
    static final long PAGE_MAX_AGE_MS = 5 * 60_000L;
    /** The start's answer, reused this long before anything asks again. */
    static final long MAX_AGE_MS = 60 * 60_000L;

    /** How bad it is, by the server's words. */
    public enum Level {
        INFO("info", "Info"), KNOWN_ISSUE("known_issue", "Known issue"), FIXING("fixing", "Being fixed"),
        FIXED("fixed", "Fixed");

        final String key;
        public final String title;

        Level(String key, String title) {
            this.key = key;
            this.title = title;
        }

        static Level of(Object key) {
            for (Level l : values()) if (l.key.equals(key)) return l;
            return null;
        }
    }

    /** One message: the patch's title in the menu, the part's own name ("" for the whole patch). */
    public static final class Message {
        public final String patch, part, text;
        public final Level level;
        /** Instagram version codes it's for, 0 for no limit. */
        final long minBuild, maxBuild;

        /** A known issue or one being fixed: counts against "All working". Info and Fixed don't. */
        public boolean isIssue() {
            return level == Level.KNOWN_ISSUE || level == Level.FIXING;
        }

        Message(String patch, String part, Level level, String text, long minBuild, long maxBuild) {
            this.patch = patch;
            this.part = part;
            this.level = level;
            this.text = text;
            this.minBuild = minBuild;
            this.maxBuild = maxBuild;
        }

        /** Whether it's for Instagram's build {@code build} (0: unknown, then only one with no limit). */
        boolean forBuild(long build) {
            if (build <= 0) return minBuild <= 0 && maxBuild <= 0;
            return (minBuild <= 0 || build >= minBuild) && (maxBuild <= 0 || build <= maxBuild);
        }

        /** What it's about: "Liquid Glass, Reels glass", or the patch alone. */
        public String about() {
            return part.isEmpty() ? patch : patch + ", " + part;
        }

        /** The short form under a row: "Known issue: Reels glass", or the level alone. */
        public String headline() {
            return part.isEmpty() ? level.title : level.title + ": " + part;
        }
    }

    private static volatile List<Message> all = Collections.emptyList();
    private static volatile long fetchedAt;
    private static volatile boolean asking;

    private HealthMessages() {
    }

    // region Reading the answer

    /** One message from the server's fields; null when it lacks a patch, a known level or its text. */
    static Message from(Map<String, ?> f) {
        if (f == null) return null;
        String patch = text(f.get("patch")), text = text(f.get("message"));
        Level level = Level.of(f.get("level"));
        if (patch.isEmpty() || text.isEmpty() || level == null) return null;
        return new Message(patch, text(f.get("part")), level, text, build(f.get("min_build")), build(f.get("max_build")));
    }

    /** The messages that read, in the server's order. */
    static List<Message> parse(List<? extends Map<String, ?>> items) {
        List<Message> out = new ArrayList<>();
        if (items == null) return out;
        for (Map<String, ?> f : items) {
            Message m = from(f);
            if (m != null) out.add(m);
        }
        return out;
    }

    /** {@code all}'s messages for Instagram's build {@code build} and, when not null, the patch titled {@code patch}. */
    static List<Message> pick(List<Message> all, long build, String patch) {
        List<Message> out = new ArrayList<>();
        for (Message m : all) {
            if (m.forBuild(build) && (patch == null || patch.equals(m.patch))) out.add(m);
        }
        return out;
    }

    /** Whether an answer from {@code fetchedAt} is too old at {@code now} (none at all is). */
    static boolean stale(long fetchedAt, long now, long maxAge) {
        return fetchedAt <= 0 || now - fetchedAt >= maxAge || now < fetchedAt;
    }

    private static String text(Object v) {
        return v instanceof String ? ((String) v).replaceAll("\\s+", " ").trim() : "";
    }

    private static long build(Object v) {
        if (v instanceof Number) return Math.max(0, ((Number) v).longValue());
        return 0;
    }

    // endregion

    /** This build's messages, newest answer; none before the first one or without Community. */
    public static List<Message> all() {
        if (!Community.healthShown()) return Collections.emptyList();
        return pick(all, Health.build(), null);
    }

    /** This build's messages about the patch titled {@code patch}. */
    public static List<Message> of(String patch) {
        if (patch == null || !Community.healthShown()) return Collections.emptyList();
        return pick(all, Health.build(), patch);
    }

    /** Once as Instagram starts: asks for the messages, if Community may talk to the server. Never throws. */
    public static void onStart() {
        refresh(MAX_AGE_MS, null);
    }

    /** When Health opens: asks again if the last answer is older than a few minutes. */
    public static void refreshForPage(Runnable changed) {
        refresh(PAGE_MAX_AGE_MS, changed);
    }

    /**
     * Asks the server when the last answer is older than {@code maxAge}, then runs {@code changed}
     * on the main thread if the messages differ. Without Community, or without the agreement,
     * nothing is sent. Never throws.
     */
    static void refresh(long maxAge, Runnable changed) {
        try {
            if (!Community.healthShown() || asking || !stale(fetchedAt, System.currentTimeMillis(), maxAge)) return;
            asking = true;
            Api.async(() -> parse(Api.healthMessages()), (list, error) -> {
                asking = false;
                if (list == null) return;
                boolean differs = !same(all, list);
                all = Collections.unmodifiableList(list);
                fetchedAt = System.currentTimeMillis();
                if (differs && changed != null) changed.run();
            });
        } catch (Throwable t) {
            asking = false;
            Log.w(InstagramHooks.TAG, "Health messages failed", t);
        }
    }

    private static boolean same(List<Message> a, List<Message> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Message x = a.get(i), y = b.get(i);
            if (!x.patch.equals(y.patch) || !x.part.equals(y.part) || x.level != y.level || !x.text.equals(y.text)
                    || x.minBuild != y.minBuild || x.maxBuild != y.maxBuild) return false;
        }
        return true;
    }

    /** For tests: forgets the answer. */
    static void resetForTest(List<Message> list, long at) {
        all = list;
        fetchedAt = at;
        asking = false;
    }
}
