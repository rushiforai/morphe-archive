package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Battery drain while the car stands still with the head unit on (heating or A/C, the 12 V side), data only: each
 * stretch of 10 min or more without moving gives its energy and mean power, so a later model can send it as power over
 * time instead of folding it into the consumption per km. A stretch ends when the car moves (an odometer step or more
 * than 1 km/h), when the readings stop for more than 30 s (the car or Maps switched off), or at a rise of 300 Wh or
 * more (charging: the stretch is dropped). BMS steps are 100 Wh, so a short stretch is coarse. The last 20 stretches
 * are kept for the problem report; nothing here reaches Maps.
 */
final class BydStandingDrain {
    private static final String TAG = "MorpheBydDrive";
    private static final String PREFERENCES = "morphe_byd_standing", KEY = "recent";
    static final long MIN_MS = 10 * 60 * 1000, MAX_GAP_MS = 30_000;
    static final int CHARGE_RISE_WH = 300, KEEP = 20;
    static final double MOVING_KMH = 1.0;
    static final int UNKNOWN = Integer.MIN_VALUE;

    private static SharedPreferences preferences;
    private static final ArrayDeque<JSONObject> recent = new ArrayDeque<>();
    // The open stretch; startWh -1 when there is none.
    private static long startWall, startElapsed, lastElapsed;
    private static int startWh = -1, lastWh = -1, lastMileage = -1;
    private static double startSoc, lastSoc;
    private static long outsideSum;
    private static int outsideCount, acOnCount, acKnownCount;

    private BydStandingDrain() {
    }

    /** Once, with BYD battery: the kept stretches. Never throws. */
    static synchronized void initialize(Context context) {
        recent.clear();
        try {
            preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            String saved = preferences.getString(KEY, null);
            if (saved == null) return;
            JSONArray stretches = new JSONArray(saved);
            for (int i = Math.max(0, stretches.length() - KEEP); i < stretches.length(); i++) {
                recent.addLast(stretches.getJSONObject(i));
            }
        } catch (Throwable error) {
            recent.clear();
            ReportLog.w(TAG, "standing stretches unavailable", error);
        }
    }

    /**
     * One reading on the worker thread. [speedKmh] is the car's speed, else the GPS speed (NaN without either);
     * [outsideC] {@link #UNKNOWN} when unread; [acOn] null when unknown. Never throws.
     */
    static synchronized void observe(long wall, long elapsed, int energyWh, double soc, int mileage01km, double speedKmh,
                                     int outsideC, Boolean acOn) {
        try {
            boolean fast = !Double.isNaN(speedKmh) && speedKmh > MOVING_KMH;
            if (startWh >= 0) {
                boolean gap = elapsed < lastElapsed || elapsed - lastElapsed > MAX_GAP_MS;
                boolean moved = fast || mileage01km != lastMileage;
                if (gap || moved) {
                    close();
                } else if (energyWh - lastWh >= CHARGE_RISE_WH || energyWh - startWh >= CHARGE_RISE_WH) {
                    // Charging: this stretch says nothing about the drain; a new one starts with this reading.
                    startWh = -1;
                } else {
                    lastElapsed = elapsed; lastWh = energyWh; lastMileage = mileage01km; lastSoc = soc;
                    add(outsideC, acOn);
                    return;
                }
            }
            if (!fast && energyWh >= 0 && mileage01km >= 0) {
                startWall = wall; startElapsed = lastElapsed = elapsed; startWh = lastWh = energyWh;
                lastMileage = mileage01km; startSoc = lastSoc = soc;
                outsideSum = 0; outsideCount = acOnCount = acKnownCount = 0;
                add(outsideC, acOn);
            }
        } catch (Throwable error) {
            startWh = -1;
            ReportLog.w(TAG, "standing drain failed", error);
        }
    }

    private static void add(int outsideC, Boolean acOn) {
        if (outsideC != UNKNOWN) { outsideSum += outsideC; outsideCount++; }
        if (acOn != null) { acKnownCount++; if (acOn) acOnCount++; }
    }

    private static void close() throws Exception {
        long duration = lastElapsed - startElapsed;
        int wh = startWh - lastWh;
        startWh = -1;
        // A BMS estimate that rose by less than a charge counts as no drain measured.
        if (duration < MIN_MS || wh < 0) return;
        double watts = wh * 3_600_000.0 / duration;
        JSONObject stretch = new JSONObject()
                .put("start", startWall)
                .put("minutes", Math.round(duration / 6000.0) / 10.0)
                .put("wh", wh)
                .put("w", Math.round(watts))
                .put("soc_start", startSoc)
                .put("soc_end", lastSoc)
                .put("outside_c", outsideCount > 0 ? (Object) Math.round((double) outsideSum / outsideCount) : JSONObject.NULL)
                .put("ac_on_share", acKnownCount > 0 ? (Object) (Math.round(acOnCount * 100.0 / acKnownCount) / 100.0) : JSONObject.NULL);
        recent.addLast(stretch);
        while (recent.size() > KEEP) recent.removeFirst();
        if (preferences != null) preferences.edit().putString(KEY, new JSONArray(recent).toString()).apply();
        ReportLog.i(TAG, String.format(Locale.ROOT, "standing;minutes=%.1f;wh=%d;w=%d;soc=%s>%s;outside_c=%s;ac_on_share=%s",
                duration / 60000.0, wh, Math.round(watts), startSoc, lastSoc, stretch.get("outside_c"), stretch.get("ac_on_share")));
    }

    /** The kept stretches (oldest first) and the open one, for the problem report. */
    static synchronized JSONObject report() throws JSONException {
        JSONObject open = startWh < 0 ? null : new JSONObject()
                .put("minutes", Math.round((lastElapsed - startElapsed) / 6000.0) / 10.0)
                .put("wh", startWh - lastWh);
        return new JSONObject().put("recent", new JSONArray(recent)).put("open", open != null ? open : JSONObject.NULL);
    }
}
