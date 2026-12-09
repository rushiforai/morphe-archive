package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.shared.Utils;

/**
 * Tunnel arrow (patch "Tunnel arrow", switch "tunnel_arrow"): the car arrow stays normal in tunnels while the car's
 * speed reaches Maps.
 * <p>
 * Maps greys the arrow, shows "Searching for GPS..." after 10 s and says "GPS signal lost" after 1 min without a
 * good fix. It decides all three from one location state (a good fix within 1 min, none for 10 s, a third flag), which
 * its location pipeline works out in one check at every location input and every lackOfGps timer tick (oec.l() in
 * 26.10.120003.E, which starts with {@link #tick}) and posts when it changes. Its own dead reckoning never counts as
 * good once its accuracy passes 50 m. While WheelSpeed (patch "BYD motion sensors") runs and posted a car speed to Maps
 * within {@link #FRESH_MS}, the state of a tick passes as "good fix", until {@link #CAP_MS} after the last tick that
 * had a good fix (one under 10 s old, so the arrow stays normal for about CAP_MS after Maps would have greyed it): a
 * GPS that is really gone (antenna, MicroG-RE, permission) shows as lost after that, as Maps would. Once the speed
 * stops, Maps' own state applies at the next tick. A state posted outside a tick (the pipeline's stop posts "no fix")
 * passes unchanged. A switch in the "Position and arrow" row ({@link PositionArrow}), applied at once.
 */
public final class TunnelArrow {
    static final String TAG = "MorpheTunnelArrow";
    private static final String PREFS = "morphe_tunnel_arrow";
    private static final String KEY_ON = "on";
    static final long FRESH_MS = 2_000L;
    /** How long after the last good fix the car's speed may stand in for GPS (the longest tunnels seen: about 2 min). */
    static final long CAP_MS = 3 * 60_000L;
    /** The check reaches the state right after its start; an older tick is stale (a check that threw). */
    private static final long TICK_MS = 1_000L;

    /** One thread's tick and decision: the check, the state and both flags run on one thread, in that order. */
    private static final class Call {
        long tickAt;
        boolean decided;
    }

    private static final ThreadLocal<Call> CALL = new ThreadLocal<Call>() {
        @Override
        protected Call initialValue() {
            return new Call();
        }
    };

    /** The owner's choice, read once; null until read. */
    private static volatile Boolean chosen;
    /** elapsedRealtime of the last tick with a good fix within 10 s, 0 = none yet. */
    private static volatile long lastGoodMs;
    private static volatile boolean overriding, cappedNoted;
    // For the report.
    private static volatile int overrides, capped;
    private static volatile long lastOverrideAt;

    private TunnelArrow() {
    }

    /**
     * Whether the state passes as "good fix": Maps' state says no good fix, the car's speed is fresh, and the last
     * good fix is at most {@link #CAP_MS} old. Plain Java.
     */
    static boolean override(boolean recentFix, boolean noFix10s, boolean fresh, long lastGood, long now) {
        return (!recentFix || noFix10s) && fresh && lastGood > 0 && now - lastGood <= CAP_MS;
    }

    /** Injection point: the start of Maps' location check, which ends by working out the state. */
    public static void tick() {
        try {
            CALL.get().tickAt = SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Injection point: the "good fix within 1 min" flag of Maps' location state; decides for both flags, only for the
     * state of a tick.
     */
    public static boolean recentFix(boolean recentFix, boolean noFix10s) {
        try {
            Call call = CALL.get();
            long now = SystemClock.elapsedRealtime();
            boolean tick = call.tickAt != 0 && now - call.tickAt <= TICK_MS;
            call.tickAt = 0;
            call.decided = false;
            if (!tick) {
                outsideTick();
                return recentFix;
            }
            if (recentFix && !noFix10s) lastGoodMs = now;
            long lastGood = lastGoodMs;
            boolean fresh = fresh(now);
            boolean on = enabled();
            boolean want = on && override(recentFix, noFix10s, fresh, lastGood, now);
            boolean expired = on && (!recentFix || noFix10s) && fresh && lastGood > 0 && !want;
            note(want, expired, recentFix, noFix10s, now);
            call.decided = want;
            return want || recentFix;
        } catch (Throwable error) {
            return recentFix;
        }
    }

    /** Injection point: the "no good fix for 10 s" flag of Maps' location state, right after {@link #recentFix}. */
    public static boolean noFix10s(boolean noFix10s) {
        try {
            Call call = CALL.get();
            boolean want = call.decided;
            call.decided = false;
            return noFix10s && !want;
        } catch (Throwable error) {
            return noFix10s;
        }
    }

    private static boolean fresh(long now) {
        long at = WheelSpeed.postedAtMs;
        return WheelSpeed.running() && at > 0 && now - at <= FRESH_MS;
    }

    private static void outsideTick() {
        if (!overriding) return;
        overriding = false;
        ReportLog.i(TAG, "location state posted outside a tick (pipeline stop, or a check slower than 1 s): Maps' own location state");
    }

    private static void note(boolean now, boolean expired, boolean recentFix, boolean noFix10s, long at) {
        if (expired && !cappedNoted) {
            cappedNoted = true;
            capped++;
            ReportLog.i(TAG, "no GPS fix for " + (at - lastGoodMs) / 1000 + " s: Maps' own location state (the car's speed stands in for "
                    + CAP_MS / 60_000 + " min at most)");
        }
        if (now == overriding) return;
        overriding = now;
        if (now) {
            cappedNoted = false;
            overrides++;
            lastOverrideAt = System.currentTimeMillis();
        }
        ReportLog.i(TAG, now ? "no good GPS fix (recent=" + recentFix + ", noFix10s=" + noFix10s + "): kept normal on the car's speed"
                : "Maps' own location state applies again");
    }

    /** The safe-mode switch and the owner's choice. */
    static boolean enabled() {
        if (!SafeMode.on(SafeMode.TUNNEL_ARROW)) return false;
        Boolean value = chosen;
        if (value != null) return value;
        Context context = Utils.isContextSet() ? Utils.getContext() : null;
        if (context == null) return true;
        value = chosen(context);
        chosen = value;
        return value;
    }

    /** The owner's choice in the "Position and arrow" row, on by default. */
    static boolean chosen(Context context) {
        return prefs(context).getBoolean(KEY_ON, true);
    }

    static void setChosen(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_ON, value).apply();
        chosen = value;
        ReportLog.i(TAG, "switch -> " + (value ? "on" : "off"));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        long last = lastOverrideAt;
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.TUNNEL_ARROW) && chosen(context))
                .put("chosen", chosen(context))
                .put("overriding", overriding)
                .put("overrides", overrides)
                .put("capped", capped)
                .put("last_override_at", last != 0 ? ReportBuilder.formatUtc(last) : JSONObject.NULL);
    }
}
