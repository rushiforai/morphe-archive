package app.morphe.extension.maps.patches;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Shows the battery Maps expects at the next stop beside the remaining time while navigating. Maps' navigation update
 * brings the figure (about once a second), the text is changed where Maps reads it for its own time view.
 */
@SuppressWarnings("unused")
public final class BydGuidanceBattery {
    private static final long FRESH_MS = 30000;
    /** After navigation ends Maps still animates its bar away; removing the battery at once would flash the plain time. */
    private static final long EXIT_MS = 1500;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Runnable EXPIRE = BydGuidanceBattery::clear;

    /** The battery for one screen's time text. */
    private static final class Arrival {
        final WeakReference<Object> screen;
        final int percent;
        final long at = SystemClock.elapsedRealtime();

        Arrival(Object screen, int percent) {
            this.screen = new WeakReference<>(screen);
            this.percent = percent;
        }
    }

    private static volatile Arrival latest;
    private static volatile boolean ending;

    private BydGuidanceBattery() {
    }

    /** Called with each navigation state, before Maps updates its texts. */
    public static void captureState(Object screen, Object state) {
        if (!BydBatteryPatch.ready()) {
            if (latest != null) clear();
            return;
        }
        int[] values = new int[BydMapsBridge.VALUES];
        int found;
        try {
            found = BydMapsBridge.arrival(screen, state, values);
        } catch (Throwable error) {
            BydBatteryLog.add("arrival_error", BydEnergyReader.describe(error));
            found = BydMapsBridge.NO_ARRIVAL;
        }
        if (found == BydMapsBridge.OTHER_SCREEN) return;
        if (found == BydMapsBridge.NO_NAVIGATION) {
            if (latest == null || ending) return;
            ending = true;
            expireIn(EXIT_MS);
            return;
        }
        int bits = values[BydMapsBridge.BITS], capacity = values[BydMapsBridge.CAPACITY_WH];
        if (found != BydMapsBridge.ARRIVAL || (bits & BydMapsBridge.ENERGY_SET) == 0
                || (bits & BydMapsBridge.CAPACITY_SET) == 0 || capacity <= 0) {
            if (latest != null) clear();
            return;
        }
        // As Maps computes its own figure: a deficit is negative energy, percents are rounded down.
        int energy = (bits & BydMapsBridge.DEFICIT_SET) != 0 ? -values[BydMapsBridge.DEFICIT_WH] : values[BydMapsBridge.ENERGY_WH];
        int percent = Math.max(0, Math.min(100, (int) (energy * 100L / capacity)));
        latest = new Arrival(screen, percent);
        ending = false;
        expireIn(FRESH_MS);
        BydBatteryLog.add("arrival", "percent=" + percent + ";wh=" + energy + ";capacity_wh=" + capacity);
    }

    /** Maps' remaining-time text on its way to the view. */
    public static CharSequence decorate(Object screen, CharSequence time) {
        Arrival arrival = latest;
        if (time == null || arrival == null || arrival.screen.get() != screen) return time;
        try {
            return BydGuidanceEtaText.decorate(time, arrival.percent, arrival.at + FRESH_MS);
        } catch (Throwable error) {
            BydBatteryLog.add("text_error", BydEnergyReader.describe(error));
            return time;
        }
    }

    /** The width spec that fits the text with its battery, 0 for Maps' own measuring (every other text). */
    public static int etaWidth(View view, int widthSpec) {
        if (!(view instanceof TextView)) return 0;
        try {
            return BydGuidanceEtaText.measure((TextView) view, widthSpec);
        } catch (Throwable error) {
            BydBatteryLog.add("measure_error", BydEnergyReader.describe(error));
            return 0;
        }
    }

    private static void expireIn(long delay) {
        main.removeCallbacks(EXPIRE);
        main.postDelayed(EXPIRE, delay);
    }

    private static void clear() {
        latest = null;
        ending = false;
        main.removeCallbacks(EXPIRE);
        if (Looper.myLooper() == Looper.getMainLooper()) BydGuidanceEtaText.clear();
        else main.post(BydGuidanceEtaText::clear);
    }
}
