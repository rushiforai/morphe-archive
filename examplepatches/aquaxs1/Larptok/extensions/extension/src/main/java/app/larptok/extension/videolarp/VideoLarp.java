package app.larptok.extension.videolarp;

import app.larptok.extension.Reflect;

/**
 * Called from TikTok's video model. Shows a larped video's counts and caption in place of the
 * real ones, wherever TikTok reads them: feed, profile grid, comment sheet header and so on.
 *
 * Only the getters TikTok renders from are answered; the fields keep TikTok's real values, so
 * nothing larped is ever written into the model. Every hook returns TikTok's own value at once
 * when nothing is larped, because these getters run for every video on screen.
 */
@SuppressWarnings("unused")
public final class VideoLarp {
    /** A real count that moved further than this since the larp was saved is not a like on top. */
    private static final long MAX_DRIFT = 1000;

    private VideoLarp() {
    }

    public static long countLikes(long real, Object statistics) {
        return count(real, statistics, Larp.LIKES);
    }

    public static long countComments(long real, Object statistics) {
        return count(real, statistics, Larp.COMMENTS);
    }

    public static long countSaves(long real, Object statistics) {
        return count(real, statistics, Larp.SAVES);
    }

    public static long countShares(long real, Object statistics) {
        return count(real, statistics, Larp.SHARES);
    }

    public static long storeLikes(long value, Object statistics) {
        return store(value, statistics, Larp.LIKES);
    }

    public static long storeComments(long value, Object statistics) {
        return store(value, statistics, Larp.COMMENTS);
    }

    public static long storeSaves(long value, Object statistics) {
        return store(value, statistics, Larp.SAVES);
    }

    public static long storeShares(long value, Object statistics) {
        return store(value, statistics, Larp.SHARES);
    }

    /** AwemeStatistics.get*Count(): [real] is the field, [statistics] the model. */
    /**
     * TikTok's AwemeStatistics arrive without their video's id, so the counts can't tell which
     * video they belong to. Whenever TikTok reads a video's statistics or caption, its id is
     * written into the statistics' empty "aid" field. Only while something is larped.
     */
    public static void link(Object statistics, Object aweme) {
        if (LarpStore.any()) linkNow(statistics, aweme);
    }

    /** The same, also while nothing is larped yet: for the video the editor is opened on. */
    static void linkNow(Object statistics, Object aweme) {
        try {
            if (statistics == null || aweme == null) return;
            if (Reflect.get(statistics, "aid") != null) return;
            String aid = Reflect.string(aweme, "aid");
            java.lang.reflect.Field field = Reflect.field(statistics.getClass(), "aid");
            if (aid != null && field != null) field.set(statistics, aid);
        } catch (Throwable ignored) {
        }
    }

    public static long count(long real, Object statistics, int kind) {
        try {
            Larp larp = LarpStore.get(Reflect.string(statistics, "aid"));
            if (larp == null) return real;
            return shown(larp, kind, real);
        } catch (Throwable t) {
            return real;
        }
    }

    /**
     * AwemeStatistics.set*Count(): TikTok counts a like as getDiggCount() + 1, which on a larped
     * video is the larped number + 1. A value next to what is shown is turned back into the same
     * step on the real count; anything else (a server update) is stored as TikTok sent it.
     */
    public static long store(long value, Object statistics, int kind) {
        try {
            Larp larp = LarpStore.get(Reflect.string(statistics, "aid"));
            if (larp == null || larp.value[kind] < 0) return value;
            long real = Reflect.longValue(statistics, Larp.FIELDS[kind], -1);
            if (real < 0) return value;
            long shown = shown(larp, kind, real);
            long step = value - shown;
            return Math.abs(step) <= 2 ? Math.max(0, real + step) : value;
        } catch (Throwable t) {
            return value;
        }
    }

    static long shown(Larp larp, int kind, long real) {
        long fake = larp.value[kind];
        if (fake < 0) return real;
        long base = larp.base[kind];
        if (base < 0 || real < 0) return fake;
        long drift = real - base;
        if (Math.abs(drift) > MAX_DRIFT) drift = 0;
        return Math.max(0, fake + drift);
    }

    /** Aweme.getDesc(): links the statistics and returns TikTok's own text unchanged. */
    public static String linkDesc(String real, Object aweme) {
        try {
            link(Reflect.get(aweme, "statistics"), aweme);
        } catch (Throwable ignored) {
        }
        return real;
    }
}
