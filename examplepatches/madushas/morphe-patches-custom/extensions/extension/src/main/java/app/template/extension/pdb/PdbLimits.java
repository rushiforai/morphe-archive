package app.template.extension.pdb;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-side limit helpers for Pdb.
 *
 * Server-enforced caps (premium Soul filters, coins/boosts, some AI limits)
 * cannot be changed by a client patch. The two client-side limits covered here
 * are the visitor view/card-click throttle and the day-scoped IRL/Soul
 * counters kept in Pdb's own MMKV stores.
 */
public final class PdbLimits {
    /** Mirrors the "No profile-visitor limit" setting; read by patched bytecode. */
    public static volatile boolean NO_VISITOR_LIMIT = false;

    private static final int VISITOR_LIMIT = 3;

    private static final String[] COUNTER_PREFIXES = {
        "irlLiked", "irlReplyCount", "irlSwiped", "irlSkipped",
        "irlTotalLiked", "irlLikeProfile", "irlLikeReplyChoice",
        "irlRewardDone", "irlCounting_day_", "irlCompleteProfileTimes",
        "visitsViewCount", "visitsViewWindowStart",
        "visitsCardClickCount", "visitsCardClickWindowStart",
        "visitPopupCount", "visitPopupDate",
        "enterChatTimes", "likeProgressGoingDone",
    };

    private PdbLimits() {}

    /**
     * Called by the patched visitor lambda in place of the original
     * `viewCount >= 3 || clickCount >= 3` comparison.
     */
    public static boolean visitorLimitReached(int viewCount, int clickCount) {
        if (NO_VISITOR_LIMIT) return false;
        return viewCount >= VISITOR_LIMIT || clickCount >= VISITOR_LIMIT;
    }

    /** Deletes the app's day-scoped counters; removing keys preserves MMKV types. */
    public static String resetDailyCounters(Context ctx) {
        PdbMmkv.init(ctx);
        StringBuilder sb = new StringBuilder();
        int total = 0;
        for (String id : PdbMmkv.ids()) {
            List<String> dropped = new ArrayList<>();
            for (String key : PdbMmkv.keys(id)) {
                if (isCounter(key)) dropped.add(key);
            }
            if (dropped.isEmpty()) continue;
            SharedPreferences sp = PdbMmkv.storeFor(id);
            if (sp == null) continue;
            SharedPreferences.Editor e = sp.edit();
            for (String key : dropped) e.remove(key);
            e.apply();
            total += dropped.size();
            sb.append('\n').append(id).append("  \u2014 ").append(dropped.size()).append(" key(s)\n");
            for (String key : dropped) sb.append("    ").append(key).append('\n');
        }
        if (total == 0) return "No client-side counters found \u2014 nothing to reset.";
        return "Reset " + total + " counter key(s). The app reads them fresh on the next "
            + "screen load, so daily allowances start over." + sb;
    }

    /** Read-only report of the client-side counters currently stored. */
    public static String counterReport(Context ctx) {
        PdbMmkv.init(ctx);
        StringBuilder sb = new StringBuilder();
        int total = 0;
        for (String id : PdbMmkv.ids()) {
            List<String> keys = new ArrayList<>();
            for (String key : PdbMmkv.keys(id)) {
                if (isCounter(key)) keys.add(key);
            }
            if (keys.isEmpty()) continue;
            sb.append('\n').append(id).append('\n');
            for (String key : keys) {
                String value = PdbMmkv.value(id, key);
                sb.append("  ").append(key).append(" = ").append(value).append('\n');
                total++;
            }
        }
        if (total == 0) return "No client-side counters stored yet on this device.";
        sb.insert(0, total + " counter key(s) in the app's own store:\n");
        sb.append("\nThese are what the app compares locally. Server-side caps "
            + "(premium Soul filters, coin/boost budgets) are not in this list.");
        return sb.toString();
    }

    private static boolean isCounter(String key) {
        if (key == null) return false;
        for (String prefix : COUNTER_PREFIXES) {
            if (key.startsWith(prefix)) return true;
        }
        return false;
    }
}
