package app.morphe.extension.mapsautomotive.patches;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

/**
 * Maps' battery percentages with this car's curve. Maps builds every battery level it shows, the car's own and each
 * destination's arrival, from an energy and a capacity: real percentage = energy × 100 / capacity, shown as its whole
 * part (DisplayCurveHooks.kt). That is a straight line through 0. BYD's BMS holds more energy in each percent above
 * 90% (the Dolphin: 0.60 kWh against 0.495 below, BydSpeedBands' whole percents), so with the capacity sent at 100% a
 * trip from full showed an arrival about 3 points low until the car was below 90%.
 * <p>
 * The curve applies while the battery is above 90%, to the levels at or below its energy (arrivals): from the reading
 * Maps has now (the dashboard's percent with BydSocFraction's place inside it, so the car's own level keeps it exactly)
 * each percent down to 90% holds the energy measured there; below, the line through 0 and that 90% point. Maps keeps its
 * own values at 90% or below (as in earlier builds) and for levels above the current energy, such as a charging stop's
 * departure, where Maps' full battery is the capacity sent. Without {@link #MIN_HIGH_LEVELS} measured percents above
 * 90%, or with a measured energy per percent far from the average, Maps keeps its own values everywhere.
 * <p>
 * The arrival band (from 0.2.3, switch "arrival_band"): in guidance Maps re-prices the route about once a minute
 * and its arrival moves ±200–400 Wh, so near a whole-percent boundary the figure flipped 33↔34 (the Dolphin's 20 long
 * trips: 15.7 changes per 100 km, 260 of them undone within 5 min). A guided stop's figure now changes only
 * when Maps' value is {@link #BAND} past the edges of the whole percent shown (replayed: 2.9 changes per 100 km, one
 * undone; 2.09 → 2.17 points rms against the arrival; moving down at once instead: 4.6 changes, 11 undone). Each
 * forecast ({@link #onForecast}) sets every stop's arrival energy and held whole percent; a level within
 * {@link #BAND_MATCH} of a stop's energy shows the band on that held percent, the same figure whether Maps' screen builds
 * the new value before or after the forecast (120003.E: both read the route's per-destination EV data, on separate
 * threads). Held percents are figured on the capacity the route's levels carry once one showed it ({@link #FRESH}
 * before). The car's own level (within {@link #OWN_LEVEL_WH} of the reading), a charging stop's departure (as near its
 * minimum departure energy), levels with no guided stop near (the route preview has no forecast) and a display mapping
 * from Maps' server keep Maps' figure. Another row within 2 points of a guided stop's figure (a search result) gets that stop's band: at
 * most 1 point from Maps'. Maps' raw percentage, which no view of 120003.E reads, stays; its charging-stop check of the
 * arrival against a target battery reads the figure shown (one point, at a boundary).
 * <p>
 * Plain Java (the JVM probe runs it). The injection points run on Maps' threads for every level: one or two volatile
 * reads and a few operations (a short loop over the guided stops in guidance), and they never throw.
 */
public final class BydDisplayCurve {
    /** Above this dashboard percentage each percent holds the energy measured there (BydSpeedBands.HIGH_SOC). */
    static final int KNEE = 90;
    /** Whole percents above the knee measured before the curve applies. */
    static final int MIN_HIGH_LEVELS = 5;
    /** The energy per percent above the knee, as a multiple of the anchor's average per percent, within these. */
    static final double MIN_HIGH_RATIO = 0.8, MAX_HIGH_RATIO = 2.0;
    /** A level whose capacity is further than this share from the anchor's is not this car's: Maps' value stays. */
    static final double CAPACITY_SLACK = 0.05;

    /** The reading Maps has now and the energy per percent above the knee. Immutable. */
    static final class Anchor {
        final int energyWh, capacityWh;
        final double percent, highWhPerPercent, kneeWh;

        Anchor(int energyWh, int capacityWh, double highWhPerPercent) {
            this.energyWh = energyWh;
            this.capacityWh = capacityWh;
            this.highWhPerPercent = highWhPerPercent;
            percent = energyWh * 100.0 / capacityWh;
            // Meaningful above the knee only (percent() leaves an anchor at 90% or below to Maps).
            kneeWh = percent <= KNEE ? energyWh : energyWh - (percent - KNEE) * highWhPerPercent;
        }
    }

    /** The band: a guided stop's figure moves when Maps' percentage is this far past the edges of the one shown. */
    static final double BAND = 0.5;
    /**
     * A level within this share of its capacity of a stop's arrival in the latest forecast is that stop's: Maps'
     * arrival moved less between two forecasts of the same route in 99.88% of 5,181 (the Dolphin's records to 12-14).
     */
    static final double BAND_MATCH = 0.02;
    /**
     * A level this close to the reading Maps has (Wh, a few BMS steps) is the car's own, and one this close to a charging
     * stop's minimum departure energy is that departure: neither is banded.
     */
    static final int OWN_LEVEL_WH = 300;
    /** Stops without a newer forecast for this long are dropped (Maps forecasts at least every 65 s in guidance). */
    static final long BAND_STALE_NS = 180_000_000_000L;
    /** Maps' raw display percentage further than this from its real one: a display mapping from its server. */
    static final double MAPPING_SLACK = 1e-6;
    /** A stop without an arrival energy (or out of reach), or without a charge. */
    static final int NO_ARRIVAL = Integer.MIN_VALUE;
    /**
     * A stop's held percent before a level showed the capacity the route's levels carry (the reading's can differ by a few
     * hundred Wh, a whole percent at a boundary): Maps' own whole percent of the stop's arrival, on each level's capacity.
     */
    static final int FRESH = -1;
    /** {@link #stopOf}: a charging stop's departure. */
    static final int DEPARTURE = -2;

    /** The guided stops of Maps' latest forecast, in route order. Immutable. */
    static final class Stops {
        /**
         * Each stop's arrival energy ({@link #NO_ARRIVAL}: none) and the whole percent held for it ({@link #FRESH}: not
         * yet), and the minimum departure energy of each stop where Maps expects a charge ({@link #NO_ARRIVAL}: none).
         */
        final int[] arrivalWh, held, departureWh;
        /** The reading's capacity when the forecast came. */
        final int readingCapacityWh;
        final long atNanos;

        Stops(int[] arrivalWh, int[] held, int[] departureWh, int readingCapacityWh, long atNanos) {
            this.arrivalWh = arrivalWh;
            this.held = held;
            this.departureWh = departureWh;
            this.readingCapacityWh = readingCapacityWh;
            this.atNanos = atNanos;
        }

        /** The stop whose arrival is nearest {@code energyWh}, within {@link #BAND_MATCH} of the capacity; -1: none. */
        int nearest(int energyWh, int capacityWh) {
            double limit = capacityWh * BAND_MATCH, best = Double.MAX_VALUE;
            int found = -1;
            for (int i = 0; i < arrivalWh.length; i++) {
                if (arrivalWh[i] == NO_ARRIVAL) continue;
                double gap = Math.abs((double) energyWh - arrivalWh[i]);
                if (gap <= limit && gap < best) {
                    best = gap;
                    found = i;
                }
            }
            return found;
        }

        /** Whether {@code energyWh} is within {@link #OWN_LEVEL_WH} of a charging stop's minimum departure energy. */
        boolean departure(int energyWh) {
            for (int value : departureWh) {
                if (value != NO_ARRIVAL && Math.abs((long) energyWh - value) <= OWN_LEVEL_WH) return true;
            }
            return false;
        }

        int count() {
            int count = 0;
            for (int value : arrivalWh) if (value != NO_ARRIVAL) count++;
            return count;
        }
    }

    private static volatile Anchor anchor;
    private static volatile String state = "no_reading";
    private static final AtomicLong levels = new AtomicLong(), changed = new AtomicLong();
    private static volatile Stops stops;
    private static volatile boolean bandOn = true;
    /** The clock for the stops' age, in ns ({@link #setClock}). */
    private static volatile LongSupplier clock = System::nanoTime;
    /** The energy of the reading Maps has (the car's own level), -1: none. */
    private static volatile int currentWh = -1;
    /**
     * The capacity Maps' levels of this route carry (the last level that was a stop's arrival, else the first near one),
     * 0: none yet. Held percents are figured on it.
     */
    private static volatile int levelCapacityWh;
    /** The last level energy near a stop but not its arrival: a value Maps' screen built before the forecast came. */
    private static volatile int lastNearWh = NO_ARRIVAL;
    /** For the report: the last route levels' capacity and the reading's when its forecast came (kept after guidance). */
    private static volatile int lastLevelCapacityWh, lastReadingCapacityWh;
    private static final AtomicLong bandCaptures = new AtomicLong(), bandStarts = new AtomicLong(),
            bandLevels = new AtomicLong(), bandExact = new AtomicLong(), bandScreenFirst = new AtomicLong(),
            bandHeld = new AtomicLong(), bandDepartures = new AtomicLong();

    private BydDisplayCurve() {
    }

    /**
     * Each reading Maps gets: its energy and capacity, and the whole percents measured above the knee (their count and
     * mean energy). Sets the anchor, or none (Maps' own values) when the measured percents do not qualify.
     */
    static void set(int energyWh, int capacityWh, long highLevels, double highWhPerPercent) {
        currentWh = energyWh;
        anchor = anchorFor(energyWh, capacityWh, highLevels, highWhPerPercent);
        state = describe(anchor, highLevels, highWhPerPercent);
    }

    /** No reading for Maps (withdrawn or BYD battery not started): Maps' own values. */
    static void clear() {
        anchor = null;
        state = "no_reading";
        dropStops();
        currentWh = -1;
    }

    /** Guidance ended (or the band is off): no stops, and the next route's levels show their capacity again. */
    private static void dropStops() {
        stops = null;
        levelCapacityWh = 0;
    }

    /** The arrival band's switch, once when BYD battery starts (off: Maps' figures move as before). */
    static void setBand(boolean on) {
        bandOn = on;
        if (!on) dropStops();
    }

    /**
     * The clock for the stops' age, in ns: System.nanoTime by default (the JVM probe); on the car one that counts deep
     * sleep (BydBatteryPatch: SystemClock.elapsedRealtimeNanos), so stops from before the head unit slept are stale.
     */
    static void setClock(LongSupplier nanos) {
        if (nanos != null) clock = nanos;
    }

    /**
     * Each forecast Maps makes (its sender's thread, BydBatteryPatch.captureForecast): every stop's arrival energy in
     * route order ({@link #NO_ARRIVAL} for a stop without one or out of reach), the minimum departure energy of the stops
     * where Maps expects a charge ({@link #NO_ARRIVAL} elsewhere; null: none) and the reading's capacity. No stop with an
     * arrival (the forecast that ends guidance) drops the stops. Once a level showed the capacity the route's levels
     * carry, a stop keeps the held percent of the previous forecast's stop nearest it within {@link #BAND_MATCH} (a stop
     * passed shifts the others; Maps' re-pricing moves them a little), moved by the band; else it is {@link #FRESH}.
     * Never throws.
     */
    static void onForecast(int[] arrivalWh, int[] departureWh, int capacityWh) {
        try {
            if (!bandOn || arrivalWh == null || capacityWh <= 0) {
                dropStops();
                return;
            }
            long now = clock.getAsLong();
            Stops old = stops;
            if (old != null && now - old.atNanos > BAND_STALE_NS) old = null;
            // Held percents on the capacity the route's levels carry: the reading's can put an arrival a percent off.
            int seen = levelCapacityWh;
            boolean known = seen > 0 && Math.abs(seen - capacityWh) <= capacityWh * CAPACITY_SLACK;
            Anchor a = anchor;
            int near = lastNearWh;
            int[] arrivals = arrivalWh.clone(), held = new int[arrivals.length];
            boolean any = false, screenFirst = false;
            for (int i = 0; i < arrivals.length; i++) {
                int energy = arrivals[i];
                held[i] = FRESH;
                if (energy == NO_ARRIVAL || energy <= 0) {
                    arrivals[i] = NO_ARRIVAL;
                    continue;
                }
                any = true;
                int match = old == null ? -1 : old.nearest(energy, capacityWh);
                if (match < 0) bandStarts.incrementAndGet();
                else if (known) held[i] = band(heldAt(old, match, a, seen), percentFor(a, energy, seen));
                if (energy == near) screenFirst = true;
            }
            if (!any) {
                dropStops();
                return;
            }
            int[] departures = departureWh == null ? new int[0] : departureWh.clone();
            for (int i = 0; i < departures.length; i++) if (departures[i] <= 0) departures[i] = NO_ARRIVAL;
            stops = new Stops(arrivals, held, departures, capacityWh, now);
            lastReadingCapacityWh = capacityWh;
            bandCaptures.incrementAndGet();
            if (screenFirst) {
                bandScreenFirst.incrementAndGet();
                lastNearWh = NO_ARRIVAL;
            }
        } catch (Throwable error) {
            dropStops();
        }
    }

    /** Injection point: the display percentage Maps will show (its whole part, at most 100). */
    public static int display(int energyWh, int capacityWh, double real, double raw, int display) {
        try {
            levels.incrementAndGet();
            Anchor a = anchor;
            double percent = percent(a, energyWh, capacityWh);
            int shown = Double.isNaN(percent) ? display : Math.min((int) Math.floor(percent), 100);
            Stops s = stops;
            int stop = s == null || Math.abs(raw - real) > MAPPING_SLACK ? -1 : stopOf(s, energyWh, capacityWh);
            if (stop == DEPARTURE) bandDepartures.incrementAndGet();
            if (stop >= 0) {
                bandLevels.incrementAndGet();
                if (energyWh == s.arrivalWh[stop]) {
                    bandExact.incrementAndGet();
                    if (capacityWh != levelCapacityWh) levelCapacity(capacityWh);
                } else {
                    if (levelCapacityWh == 0) levelCapacity(capacityWh);
                    if (energyWh != lastNearWh) lastNearWh = energyWh;
                }
                int banded = band(heldAt(s, stop, a, capacityWh),
                        Double.isNaN(percent) ? energyWh * 100.0 / capacityWh : percent);
                if (banded != shown) bandHeld.incrementAndGet();
                shown = banded;
            }
            if (shown != display) changed.incrementAndGet();
            return shown;
        } catch (Throwable error) {
            return display;
        }
    }

    private static void levelCapacity(int capacityWh) {
        levelCapacityWh = capacityWh;
        lastLevelCapacityWh = capacityWh;
    }

    /** Injection point: the raw display percentage (before the whole part), as {@link #display}. */
    public static double rawDisplay(int energyWh, int capacityWh, double real, double raw) {
        try {
            double percent = percent(anchor, energyWh, capacityWh);
            return Double.isNaN(percent) ? raw : percent;
        } catch (Throwable error) {
            return raw;
        }
    }

    /**
     * The whole percent Maps shows now for a level of this energy, such as an arrival: the curve's where it applies, else
     * Maps' own energy × 100 / capacity, and a guided stop's band, as {@link #display} gives it (on the capacity the
     * route's levels carry once one showed it). -1 without a positive energy and capacity. The dialog and the report keep
     * it, so they print the percentage Maps showed.
     */
    static int shown(int energyWh, int capacityWh) {
        if (energyWh <= 0 || capacityWh <= 0) return -1;
        int seen = levelCapacityWh;
        int capacity = seen > 0 && Math.abs(seen - capacityWh) <= capacityWh * CAPACITY_SLACK ? seen : capacityWh;
        Anchor a = anchor;
        double percent = percentFor(a, energyWh, capacity);
        Stops s = stops;
        int stop = s == null ? -1 : stopOf(s, energyWh, capacity);
        return stop >= 0 ? band(heldAt(s, stop, a, capacity), percent) : whole(percent);
    }

    /** The curve's percentage where it applies, else energy × 100 / capacity (Maps' own on BYD cars). */
    static double percentFor(Anchor a, int energyWh, int capacityWh) {
        double percent = percent(a, energyWh, capacityWh);
        return Double.isNaN(percent) ? energyWh * 100.0 / capacityWh : percent;
    }

    /** The whole percent shown for a percentage: its whole part, at most 100. */
    static int whole(double percent) {
        return Math.min((int) Math.floor(percent), 100);
    }

    /** Stop {@code i}'s held percent on this capacity: a {@link #FRESH} stop's is Maps' own of its arrival. */
    static int heldAt(Stops s, int i, Anchor a, int capacityWh) {
        int held = s.held[i];
        return held != FRESH ? held : whole(percentFor(a, s.arrivalWh[i], capacityWh));
    }

    /**
     * The band: {@code held} while the percentage is within {@link #BAND} of its edges, else the percentage's whole part.
     * The same for the result again (band(band(h, p), p) = band(h, p)), so it does not matter which comes first.
     */
    static int band(int held, double percent) {
        if (held >= 0 && percent >= held - BAND && percent < held + 1 + BAND) return held;
        return whole(percent);
    }

    /**
     * The guided stop a level of this energy belongs to: -1 for none (the car's own level, stale stops, no stop within
     * {@link #BAND_MATCH}), {@link #DEPARTURE} for a charging stop's departure, else the nearest stop.
     */
    static int stopOf(Stops s, int energyWh, int capacityWh) {
        int own = currentWh;
        if (energyWh <= 0 || capacityWh <= 0 || own <= 0 || Math.abs((long) energyWh - own) <= OWN_LEVEL_WH) return -1;
        if (clock.getAsLong() - s.atNanos > BAND_STALE_NS) return -1;
        if (s.departure(energyWh)) return DEPARTURE;
        return s.nearest(energyWh, capacityWh);
    }

    static Anchor anchorFor(int energyWh, int capacityWh, long highLevels, double highWhPerPercent) {
        if (energyWh <= 0 || capacityWh <= 0 || energyWh > capacityWh) return null;
        if (highLevels < MIN_HIGH_LEVELS || !(highWhPerPercent > 0)) return null;
        double ratio = highWhPerPercent / (capacityWh / 100.0);
        if (!(ratio >= MIN_HIGH_RATIO && ratio <= MAX_HIGH_RATIO)) return null;
        Anchor a = new Anchor(energyWh, capacityWh, highWhPerPercent);
        return a.kneeWh > 0 ? a : null;
    }

    /** The percentage for {@code energyWh} on the anchor's curve, NaN where Maps' own value stays. */
    static double percent(Anchor a, int energyWh, int capacityWh) {
        if (a == null || a.percent <= KNEE || energyWh <= 0 || energyWh > a.energyWh) return Double.NaN;
        if (capacityWh <= 0 || Math.abs(capacityWh - a.capacityWh) > a.capacityWh * CAPACITY_SLACK) return Double.NaN;
        // From the anchor itself, so its own level comes back exactly (a full battery stays 100, not 99.99...).
        if (energyWh >= a.kneeWh) return a.percent - (a.energyWh - energyWh) / a.highWhPerPercent;
        return energyWh * KNEE / a.kneeWh;
    }

    private static String describe(Anchor a, long highLevels, double highWhPerPercent) {
        String measured = String.format(Locale.ROOT, "high_levels=%d;high_wh_per_percent=%s", highLevels,
                highWhPerPercent > 0 ? String.valueOf(Math.round(highWhPerPercent)) : "none");
        if (a == null) return "linear;" + measured;
        return String.format(Locale.ROOT, "curve;%s;anchor_percent=%.2f;knee_wh=%.0f", measured, a.percent, a.kneeWh);
    }

    /** For the report: the curve's state, the levels Maps built and how many of them showed another whole percent. */
    static String status() {
        return state + ";levels=" + levels.get() + ";changed=" + changed.get();
    }

    /**
     * For the report: the band's switch, the guided stops now, the forecasts that set them, stops started afresh (a new
     * route, a jump past {@link #BAND_MATCH}), the levels that matched a stop (exactly its arrival or near it), the
     * forecasts that brought a value Maps' screen had built first, the levels shown other than without the band, the
     * levels left alone as a charging stop's departure, and the last route levels' capacity / the reading's.
     */
    static String bandStatus() {
        Stops s = stops;
        long matched = bandLevels.get(), exact = bandExact.get();
        return (bandOn ? "on" : "off") + ";stops=" + (s == null ? 0 : s.count()) + ";captures=" + bandCaptures.get()
                + ";starts=" + bandStarts.get() + ";levels=" + matched + ";exact=" + exact + ";near=" + (matched - exact)
                + ";screen_first=" + bandScreenFirst.get() + ";held=" + bandHeld.get() + ";departures="
                + bandDepartures.get() + ";capacity_wh=" + lastLevelCapacityWh + "/" + lastReadingCapacityWh;
    }
}
