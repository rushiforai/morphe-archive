// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSwipeStats.java
// Java / Android API 26+ / Offline local swipe & ad-block counter (zero network upload)

package app.zaxor.extension.tinder;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class TinderSwipeStats {

    private static final String PREFS = "zaxor_tinder_swipe_stats";
    private static final String KEY_DAY = "day_key";
    private static final String KEY_TODAY_LIKES = "today_likes";
    private static final String KEY_TODAY_PASSES = "today_passes";
    private static final String KEY_TODAY_SUPER = "today_super";
    private static final String KEY_TODAY_REWINDS = "today_rewinds";
    private static final String KEY_TOTAL_LIKES = "total_likes";
    private static final String KEY_TOTAL_PASSES = "total_passes";
    private static final String KEY_TOTAL_SUPER = "total_super";
    private static final String KEY_TOTAL_REWINDS = "total_rewinds";
    private static final String KEY_TOTAL_ADS_BLOCKED = "total_ads_blocked";
    private static final String KEY_TOTAL_UPSELLS_BLOCKED = "total_upsells_blocked";

    private static final long DEDUP_WINDOW_NS = 350_000_000L;
    private static volatile SharedPreferences prefs;
    private static long lastLikeNs;
    private static long lastPassNs;
    private static long lastSuperNs;
    private static long lastRewindNs;

    private TinderSwipeStats() {
    }

    private static boolean isDuplicateEvent(String todayKeyName) {
        long now = System.nanoTime();
        if (KEY_TODAY_LIKES.equals(todayKeyName)) {
            if (lastLikeNs != 0L && (now - lastLikeNs) < DEDUP_WINDOW_NS) return true;
            lastLikeNs = now;
        } else if (KEY_TODAY_PASSES.equals(todayKeyName)) {
            if (lastPassNs != 0L && (now - lastPassNs) < DEDUP_WINDOW_NS) return true;
            lastPassNs = now;
        } else if (KEY_TODAY_SUPER.equals(todayKeyName)) {
            if (lastSuperNs != 0L && (now - lastSuperNs) < DEDUP_WINDOW_NS) return true;
            lastSuperNs = now;
        } else if (KEY_TODAY_REWINDS.equals(todayKeyName)) {
            if (lastRewindNs != 0L && (now - lastRewindNs) < DEDUP_WINDOW_NS) return true;
            lastRewindNs = now;
        }
        return false;
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        prefs = (app != null ? app : context).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String todayKey() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    private static synchronized void rolloverIfNeeded(SharedPreferences p) {
        String today = todayKey();
        if (!today.equals(p.getString(KEY_DAY, ""))) {
            p.edit()
                    .putString(KEY_DAY, today)
                    .putInt(KEY_TODAY_LIKES, 0)
                    .putInt(KEY_TODAY_PASSES, 0)
                    .putInt(KEY_TODAY_SUPER, 0)
                    .putInt(KEY_TODAY_REWINDS, 0)
                    .apply();
        }
    }

    private static void bumpPair(String todayKeyName, String totalKeyName) {
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS)
                && !TinderSettings.isFeatureActive(TinderPatchFeature.DAILY_SWIPE_GUARD)) {
            return;
        }
        SharedPreferences p = prefs;
        if (p == null) return;
        synchronized (TinderSwipeStats.class) {
            if (isDuplicateEvent(todayKeyName)) return;
            rolloverIfNeeded(p);
            p.edit()
                    .putInt(todayKeyName, p.getInt(todayKeyName, 0) + 1)
                    .putInt(totalKeyName, p.getInt(totalKeyName, 0) + 1)
                    .apply();
        }
    }

    public static void recordLike() {
        bumpPair(KEY_TODAY_LIKES, KEY_TOTAL_LIKES);
    }

    public static void recordPass() {
        bumpPair(KEY_TODAY_PASSES, KEY_TOTAL_PASSES);
    }

    public static void recordSuperLike() {
        bumpPair(KEY_TODAY_SUPER, KEY_TOTAL_SUPER);
    }

    public static void recordRewind() {
        bumpPair(KEY_TODAY_REWINDS, KEY_TOTAL_REWINDS);
    }

    public static void recordAdBlocked() {
        SharedPreferences p = prefs;
        if (p == null) return;
        synchronized (TinderSwipeStats.class) {
            p.edit().putInt(KEY_TOTAL_ADS_BLOCKED, p.getInt(KEY_TOTAL_ADS_BLOCKED, 0) + 1).apply();
        }
    }

    public static void recordUpsellBlocked() {
        SharedPreferences p = prefs;
        if (p == null) return;
        synchronized (TinderSwipeStats.class) {
            p.edit().putInt(KEY_TOTAL_UPSELLS_BLOCKED, p.getInt(KEY_TOTAL_UPSELLS_BLOCKED, 0) + 1).apply();
        }
    }

    public static int getTodayLikes() { return readToday(KEY_TODAY_LIKES); }
    public static int getTodayPasses() { return readToday(KEY_TODAY_PASSES); }
    public static int getTodaySuperLikes() { return readToday(KEY_TODAY_SUPER); }
    public static int getTodayRewinds() { return readToday(KEY_TODAY_REWINDS); }

    public static int getTotalLikes() { return readInt(KEY_TOTAL_LIKES); }
    public static int getTotalPasses() { return readInt(KEY_TOTAL_PASSES); }
    public static int getTotalSuperLikes() { return readInt(KEY_TOTAL_SUPER); }
    public static int getTotalRewinds() { return readInt(KEY_TOTAL_REWINDS); }
    public static int getTotalAdsBlocked() { return readInt(KEY_TOTAL_ADS_BLOCKED); }
    public static int getTotalUpsellsBlocked() { return readInt(KEY_TOTAL_UPSELLS_BLOCKED); }

    public static int getRightSwipePercent() {
        int likes = getTotalLikes() + getTotalSuperLikes();
        int total = likes + getTotalPasses();
        if (total <= 0) return 0;
        return Math.round((likes * 100f) / total);
    }

    private static int readToday(String key) {
        SharedPreferences p = prefs;
        if (p == null) return 0;
        synchronized (TinderSwipeStats.class) {
            rolloverIfNeeded(p);
            return p.getInt(key, 0);
        }
    }

    private static int readInt(String key) {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(key, 0) : 0;
    }

    public static void resetAll() {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().clear().commit();
        }
    }
}
