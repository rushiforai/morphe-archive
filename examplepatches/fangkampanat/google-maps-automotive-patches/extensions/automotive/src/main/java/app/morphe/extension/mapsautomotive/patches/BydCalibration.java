package app.morphe.extension.mapsautomotive.patches;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The "adjusted" model for Maps (from 0.1.6, the only model): BYD's table with two
 * values measured on this car.
 * <ul>
 * <li>Auxiliary power (A/C and electronics), sent as Maps' drain at time and at temperature: the battery power while
 * standing, per temperature knot ({@link BydModelParts#AUX_KNOTS_C}). Power = BYD's statistic current (raw − 5000 =
 * 0.1 A, discharge positive) × the cells' mean voltage × a pack factor fitted against the BMS energy. BYD's own drain at
 * time starts at 0 W; the Dolphin draws about 850 W with the A/C on from the first minute (a drive on 2026-11-07). A knot
 * not measured yet takes the measured ones (between two, linear in temperature; beyond them, the nearest); BYD's drain at
 * temperature only while none is measured: the car's A/C drew 911–1,008 W from 26 to 35 °C on 2026-11-07, where BYD's
 * table falls from 1,170 W at 36 °C to 267 W at 24 °C.</li>
 * <li>A traction factor on the road load and the drivetrain losses, measured against Maps itself on routes that had the
 * adjusted model: between two forecasts of the same route, the battery used less the measured auxiliary energy over the
 * time between them, over the change of Maps' remaining traction energy, (battery − arrival) less the auxiliary power Maps
 * was sent times its remaining time. Maps' computation is not our replica of it (one drive: Maps 4 % low on the highway leg
 * where the replica was 4–6 % high), so the replica is not used. Routes with BYD's table are not used either: when Maps'
 * drain at time (from 0 W) starts is not known, and the adjusted model's is flat.</li>
 * </ul>
 * The battery energy over a stretch is the BMS energy Maps had at each forecast (100 Wh steps, which telescope over a
 * route to its ends). The current, read every 10 s, is too coarse for that while driving (a drive on 2026-11-07: ±11 % per
 * 1.5 kWh against the BMS), though fine for the standing power and the pack factor. While Maps forecasts a route (guidance
 * or a route preview) the values sent are frozen at its start; new values apply from the next route. From
 * {@link #TRIP_FROM_KM} into a route the traction factor sent follows that route's own use instead while
 * Maps takes it (checked at every change, {@link #TRIP_FOLLOWS}), and every factor sent is times
 * {@link #SAFE_MARGIN}; the evidence divides by the factor Maps had, so neither is learned. A long open-road route
 * starts instead with the factor this car's long drives give for Maps' traction per km on it (see
 * {@link #SPEED_FROM_KM}), and the route's own comparison counts from {@link #TRIP_SKIP_KM}.
 * Routes with more than one stop are not used, nor a stretch shortly after a model change or one whose
 * distance does not match the odometer, one with a speed reading missing, or one with the car charging (standing with
 * current into the battery, or the battery rising while standing). A stretch where the car stood or crept (under 200 m
 * by its speed readings, or the odometer did not move) counts like a moving one, Maps' re-pricing included, as a whole
 * trip counts it. Rules 3 counted only its battery there, which also dropped Maps' price for the metres crept (with
 * this code replayed over the Dolphin's records: priced with the factor at each start, 22 guided trips erred
 * 0.75 points rms with rules 3 and 0.69 with rules 4; the factor the car had saved, summed by earlier builds, 0.98).
 * <p>
 * Without BYD's table (DiLink 5) the same traction factor multiplies the fallback model's road load
 * ({@link #withoutAux}): that model sends Maps no auxiliary power and DiLink 5 has no battery current, so none is
 * learned and none is taken off either side (the factor carries it), and no outside temperature is needed. The speed may
 * be the GPS speed. Its file is its own; it does not replay drive records.
 * <p>
 * Plain Java without Android APIs, so the JVM probe and the PC replay run it. Thread-safe: the worker feeds readings,
 * Maps' sender thread the forecasts, the dialog and the report read the status. Never throws for odd input.
 */
final class BydCalibration {
    static final String HEADER = "# morphe byd calibration v1";
    /**
     * The rules the saved traction evidence was measured with, the s line's third field: 1 (a test build that writes none
     * and ignores it, so it still loads the file) BMS steps with Maps' re-pricing at standstill, 2 the 10 s current with
     * standing stretches left out, 3 BMS steps with Maps' change at standstill not counted, 4 BMS steps with Maps' change
     * counted at standstill too, 5 as 4 with the speed relation's sums (the v line) on Maps' speed, 6 as 5 with the
     * relation on Maps' traction per km. A file of other rules loads as a fresh calibration that relearns from the drive
     * records (so a rules 5 file gets the new relation at once). The fallback model's ({@link #withoutAux}) replays no
     * records: it keeps a rules 5 file's factor, the same evidence, and drops only the relation.
     */
    static final int RULES = 6;
    /** BYD's statistic current: raw − this is 0.1 A, discharge positive (measured on the Dolphin). */
    static final int CURRENT_ZERO_RAW = 5000;
    static final double AMPS_PER_RAW = 0.1;
    /** The pack factor (pack voltage over the cells' mean voltage) counts within these bounds once this much BMS energy was compared. */
    static final double MIN_PACK_FACTOR = 60, MAX_PACK_FACTOR = 250, PACK_MIN_WH = 5000, PACK_HALVE_WH = 60000;
    static final long MAX_GAP_MS = 30000;
    static final double MOVING_KMH = 1.0;
    /** A rise of this much while standing is charging; a BMS change larger than the step limit in one interval is a misreading. */
    static final int CHARGE_RISE_WH = 300, MAX_STEP_WH = 300;
    /** Standing power above this (W) is not auxiliary power (V2L loads); below the cell minimum (W per cell, about 100 W) the car is off or charging. */
    static final double MAX_AUX_W = 6000, MIN_AUX_CELL_W = 1.0;
    /**
     * A standing mean above this (W) is not taken as the car's A/C and electronics: the prior (the other measured
     * temperatures, else BYD's value) stays. The current scale above was measured on the Dolphin, whose highest mean is
     * about 1,030 W; another model's scale may differ.
     */
    static final double PLAUSIBLE_AUX_W = 2500;
    /** Raw current outside this range (±500 A) is not a reading (BYD error codes such as -10011). */
    static final int MIN_CURRENT_RAW = 0, MAX_CURRENT_RAW = 10000;
    /** Standing seconds at a knot: the prior counts as this much, a knot is learned from this much, its sums halve above this. */
    static final double AUX_PRIOR_S = 300, AUX_LEARNED_S = 600, AUX_HALVE_S = 4 * 3600;
    /**
     * The traction factor: shrunk toward its centre by this much traction energy (Wh), bounded, its sums halved above
     * this. The centre is 1, or BYD's trip log's (see {@link #setTripLogRatio}). With the wider bounds the shrink is
     * {@link #FACTOR_PRIOR_WIDE_WH}: consistent evidence moves the factor faster.
     */
    static final double FACTOR_PRIOR_WH = 8000, MIN_FACTOR = 0.85, MAX_FACTOR = 1.25, FACTOR_HALVE_WH = 40000;
    static final double FACTOR_PRIOR_WIDE_WH = 3000;
    /**
     * Every factor sent is times this: Maps' arrival reads a little low rather than high, the miss the
     * driver minds less (shown 18%, arrived with 20%). Over 6 long guided trips (this code replayed over the records,
     * Maps re-pricing at the factor sent) it cut Maps' figures above the arrival by more than 1 point from 40% to 13% of
     * the forecasts, together with {@link #TRIP_FROM_KM}.
     */
    static final double SAFE_MARGIN = 1.03;
    /**
     * During a route: from this many km by the odometer, the factor sent is the route's start factor times
     * (the route's actual traction + {@link #TRIP_PRIOR_WH}) / (the start factor × Maps' traction at factor 1 +
     * {@link #TRIP_PRIOR_WH}), so a short stretch moves it little; at least {@link #TRIP_MIN_RATIO} of the lower and at
     * most {@link #TRIP_MAX_RATIO} of the higher of the start factor and the plain one (up to 0.2.2 of the start
     * alone, which would hold a start far too low at 1.00 of the plain factor); a new value only when
     * it is at least {@link #TRIP_STEP} from the one sent and {@link #TRIP_STEP_KM} after the last change (each change
     * costs the evidence the stretches around it). A day's wind or pace is not known at the start; the route itself shows
     * it (replayed as {@link #SAFE_MARGIN} says: 2.7 → 1.7 points rms 60–100 km into a long trip, 4–9 changes each).
     * The prior was 7000 Wh up to 0.2.2. 10000 from 0.2.3: the Dolphin's 20 long guided trips
     * (62–281 km, each replayed from the state saved at its start) erred 1.89 → 1.78 points rms over the trips, 1.30 →
     * 1.03 at 60–100 km and 1.21 → 0.93 past 100 km, the same 2 min after departure; better in both the older and the
     * newer 10 trips, with 30 factor changes instead of 41. Faster (4000, or from 20 km) did worse (1.99, 2.02); 20000
     * erred about the same as 10000 (1.79), and without the route's own factor 1.89. The fallback model (DiLink 5, whose
     * routes no record replays) shares it: the route's own noise (wind, pace) is the same on any head unit.
     */
    static final double TRIP_FROM_KM = 30, TRIP_PRIOR_WH = 10000, TRIP_MIN_RATIO = 0.80, TRIP_MAX_RATIO = 1.25,
            TRIP_STEP = 0.02, TRIP_STEP_KM = 10;
    /**
     * The route's own comparison counts its stretches from this many km by the odometer: the first km of a
     * trip use more than the rest (the Dolphin, 8 long trips: 15% over Maps' price in the first 15 km, 5% after; likely the
     * A/C cooling a parked car), which turned a change at 34 km the wrong way. The learning counts the whole route.
     */
    static final double TRIP_SKIP_KM = 15;
    /**
     * Whether Maps takes a new factor during a route is checked at every change, as the evidence divides by the factor
     * sent and a change Maps ignored would bias it: Maps' remaining traction (its use less the auxiliary power it was sent
     * over its time left, so a longer time in traffic does not count) must jump by the change, at the first forecast at
     * least {@link #MODEL_SETTLE_MS} after the new model went out, against Maps' traction per km so far for the km in
     * between; and the distance left must have dropped by the odometer's km (as a stretch), else the route changed and the
     * change counts as not taken. A change is made only when that jump is at least {@link #TRIP_SEEN_WH} (Maps' own
     * re-pricing moved it up to about 160 Wh in the records). The route's first change counts as taken
     * ({@link #TRIP_FOLLOWS}) when at least half the jump shows; a later one unless less than a quarter shows. No answer
     * within {@link #TRIP_CHECK_MS} counts as ignored. While a check waits no stretch counts. Not taken: the route goes
     * back to the factor Maps last took on it (else its start factor) and counts no stretch and makes no change for
     * {@link #TRIP_QUIET_MS} (Maps might take a model late); ignored ({@link #TRIP_IGNORES}) it makes no other change, but a
     * route that changed under the check (a re-route, a stop added: Maps' answer cannot be read; 1 of 16 long routes in
     * the Dolphin's records changed within the first check after departure) may change again after that.
     * The S lines' tags say when a check waits or the route is quiet ({@link #tagFlag}), so a replay of the records leaves
     * out the same stretches ({@link #TAG_QUIET_MS} after each such reading).
     */
    static final int TRIP_NONE = 0, TRIP_PENDING = 1, TRIP_FOLLOWS = 2, TRIP_IGNORES = 3;
    static final double TRIP_SEEN_WH = 400, TRIP_FIRST_SHARE = 0.5, TRIP_LATER_SHARE = 0.25;
    static final long TRIP_CHECK_MS = 5 * 60000L, TRIP_QUIET_MS = 10 * 60000L, TAG_QUIET_MS = 15000;
    /** The S line's tag writes the factor sent with 3 decimals: a replay accepts it this far past the bounds. */
    static final double TAG_ROUNDING = 0.0005;
    /** The lowest share of the plain factor a long route's start sent in any build (0.2.1 and 0.2.3's fast roads: 0.80). */
    static final double TAG_SPEED_MIN_RATIO = 0.80;
    /**
     * The speed relation (0.2.1 learned it on Maps' expected speed; rules 6 on Maps' traction per km). On the open road
     * the car uses about the same traction per km whatever Maps prices a route at:
     * the Dolphin's long drives used 109–129 Wh/km where Maps' traction at factor 1 was 92–138, so
     * a route Maps prices light needs a higher factor and a heavy one a lower. Maps' traction per km followed the factor a
     * drive needed more closely than Maps' speed did (correlation −0.85 against −0.71; temperature, night and the
     * battery's temperature 0.44 or less). Learned from each route counted over at least {@link #RELATION_KM} km whose
     * first forecast (one stop) expected {@link #RELATION_MIN_KMH} to {@link #RELATION_MAX_KMH} km/h (distance / time): the
     * slope b of log factor against log of Maps' traction per km at factor 1 at that forecast (falling: log factor = a − b
     * log(traction per km / {@link #RELATION_PIVOT_WH_KM})), weighted by the route's Maps traction at factor 1, older
     * routes halved per {@link #RELATION_HALVE_WH} (a driving habit; the plain factor follows the day), b within 0 and
     * {@link #RELATION_MAX_SLOPE} (1: the car's use per km does not follow Maps' at all), and 0 while the routes' traction
     * per km spreads less than {@link #RELATION_MIN_SPREAD} (sd of its log: a few routes close together would set the
     * slope from their day-to-day noise; the Dolphin's 12 routes spread 0.10, and with 4 routes a bar of 0.06 took the
     * slope from some of its replayed trips); used from {@link #RELATION_MIN_ROUTES} such routes (on the Dolphin's records
     * 4 and 6 err the same). Routes from 30 km with b shrunk toward 0 (0.2.1's) did worse over 13 long trips (2 min after
     * departure 2.52 points rms against 1.95). The dialog and the report show the start at the routes' mean traction per km
     * and {@link #RELATION_SHOWN_SPREAD} either side of it.
     */
    static final double RELATION_KM = 60, RELATION_MIN_KMH = 50, RELATION_MAX_KMH = 130, RELATION_PIVOT_WH_KM = 110,
            RELATION_HALVE_WH = 80000, RELATION_MAX_SLOPE = 1.0, RELATION_MIN_SPREAD = 0.05, RELATION_SHOWN_SPREAD = 0.15;
    static final int RELATION_MIN_ROUTES = 6;
    /**
     * A route whose first forecast (one stop, the car within {@link #SPEED_START_KM} of the route's start) is at least
     * {@link #SPEED_FROM_KM} km at {@link #SPEED_MIN_KMH} km/h or more (the open road) starts with own^b × plain^(1 − b):
     * own is the car's own traction per km on the relation's routes ({@link #ownWhKm}) over this route's (Maps' at factor 1
     * at that forecast), b the relation's slope. The less the car's use follows Maps' prices (the Dolphin's b is 0.7–1.0),
     * the more the start comes from that use; a relation without a slope changes nothing. It stays within
     * {@link #SPEED_MIN_RATIO} ({@link #SPEED_FAST_MIN_RATIO} where Maps expects {@link #SPEED_FAST_KMH} km/h or more) to
     * {@link #SPEED_MAX_RATIO} of the plain factor. It is a change sent right after that forecast
     * when Maps' re-pricing of the route left {@link #SPEED_CHECK_KM} on (where the check compares) would be at least
     * {@link #SPEED_SEEN_WH}, checked as any ({@link #TRIP_FOLLOWS}), the route's own comparison then relative to it.
     * (Maps re-prices the rest by itself too: within a minute, in the first 6 min
     * of 16 long routes in the Dolphin's records, at most 361 Wh, so half of SPEED_SEEN_WH is above it; a route the check
     * misreads would teach the relation a wrong point.) The first figure stays: the change goes out after it.
     * In 0.2.2 the slope moved the plain factor from the relation's mean traction per km. The plain factor follows
     * the last 2–4 long trips, so after three that used little (1.10 → 0.93) the next one, 267 km on a fast road, started 7
     * points above its arrival. This start over the Dolphin's 20 long guided trips (62–281 km, each replayed
     * from the state saved at its start; the whole percent shown, with the arrival band): 2 min after departure 3.15 → 2.47
     * points rms against the arrival, the highest +7 → +3; over the whole trips 2.01 → 1.98 (up to 150 km 1.80 → 1.42, longer
     * 2.24 → 2.47, below the arrival). 7 trips change, 3 nearer by 2–4 points and 4 further by 1–3, all 4 below the arrival.
     * On a fast road a heavy price is mostly Maps' price of the speed, which the car's use does not follow (that 267 km
     * road's flat stretches: 112–134 Wh/km where Maps priced 87–174), so the floor is lower there (0.9 for every road erred
     * 3.02 instead of 2.47; any limit from 70 to 90 km/h errs the same). A slower road keeps 0.9, which bounds a wrong start
     * on a climb the records do not have (a mountain road) to a tenth of the traction until the route's own comparison. A
     * 400 Wh bar did no better (2.57). City routes keep the plain factor (in town the car moves as Maps expects).
     */
    static final double SPEED_FROM_KM = 50, SPEED_MIN_KMH = 55, SPEED_START_KM = 2,
            SPEED_MIN_RATIO = 0.9, SPEED_FAST_KMH = 80, SPEED_FAST_MIN_RATIO = 0.8, SPEED_MAX_RATIO = 1.25,
            SPEED_SEEN_WH = 750, SPEED_CHECK_KM = 5;
    /**
     * Wider bounds once the evidence is large and consistent: at least this many routes and this much traction energy
     * (Wh), and the speed bands (else BYD's trip log) on the same side (above {@link #AGREE_ABOVE} for a factor above
     * {@link #MAX_FACTOR}, below {@link #AGREE_BELOW} for one below {@link #MIN_FACTOR}); with neither, this much
     * traction energy alone ({@link #WIDE_ALONE_WH}). A car that uses 1.5–2× BYD's table (model 128, one owner's report)
     * could never get past 1.25 before. Up to 0.2.1 the upper bound was 2.0: model 128 on table 81_1 (an owner's report on 0.2.0)
     * learned 2.58 over 7 routes and 485 km, its three long guided trips needed 2.5–2.8 and, held at 2.0, arrived 3.4–9.4
     * kWh below Maps' first figure (218 km: 35% shown, 21% at the end); its 17 km trip needed about 2.4 too. Most of that
     * came from the table: 2.1.0's 81_1 stores its drag in km/h units and was read as m/s (converted from 0.2.2,
     * {@link BydVehicleEnergyFile#KMH_DRAG_BELOW}).
     */
    static final double WIDE_MIN_FACTOR = 0.6, WIDE_MAX_FACTOR = 3.0, WIDE_MIN_WH = 3000, WIDE_ALONE_WH = 8000;
    static final double AGREE_ABOVE = 1.15, AGREE_BELOW = 0.95;
    static final int WIDE_MIN_ROUTES = 2;
    /**
     * BYD's trip log against the table at each trip's mean speed reads high in stop-and-go traffic (the Dolphin: 1.29,
     * while its routes measured 1.12-1.17), so the centre moves this share of the way from 1 to the log's ratio, within
     * these, and only when that lands outside the normal bounds: a car the normal bounds cover (the Dolphin) keeps 1.
     */
    static final double LOG_WEIGHT = 0.5, MIN_CENTER = 0.7, MAX_CENTER = 1.6;
    /** A forecast stretch: at most this long, its distance within max(500 m, 10 %) of the odometer's. */
    static final long MAX_SEGMENT_MS = 300000;
    static final int SEGMENT_SLACK_M = 500;
    static final double SEGMENT_SLACK_SHARE = 0.10;
    /**
     * A stretch where the car moved less than this by its speed readings, or the odometer (0.1 km steps) less than this, is
     * standing: it counts as any stretch (rules 4), but its battery is not moving battery for {@link #ROUTE_MIN_WH}.
     */
    static final double MIN_MOVED_M = 200;
    static final int MIN_PROGRESS_M = 100;
    /** The distance at a forecast comes from a reading at most this old (readings every 10 s). */
    static final long EXTRAPOLATE_MS = 15000;
    /** A route's evidence counts when the battery used over its moving stretches is at least this (BMS steps are 100 Wh). */
    static final double ROUTE_MIN_WH = 1000;
    /** No forecast for this long ends a route. */
    static final long ROUTE_TIMEOUT_MS = 10 * 60000L;
    /** A model sent this shortly before a forecast may not have reached it. */
    static final long MODEL_SETTLE_MS = 30000;
    /** Readings this close to a forecast give its odometer. */
    static final long NEAR_MS = 30000;
    static final int UNKNOWN = Integer.MIN_VALUE;
    private static final int KNOTS = BydModelParts.AUX_KNOTS_C.length;

    /** One reading; unknown values keep their defaults. */
    static final class Reading {
        long wall, elapsed;
        int energyWh = -1;
        double soc = Double.NaN;
        int mileage01km = -1;
        double speedKmh = Double.NaN;
        int outsideC = UNKNOWN;
        int currentRaw = UNKNOWN, vmaxMv = UNKNOWN, vminMv = UNKNOWN;
        Boolean acOn;
        int massKg;
    }

    /** A snapshot for the dialog and the report. */
    static final class Status {
        double packFactor = Double.NaN, packWh;
        final double[] auxW = new double[KNOTS], auxMinutes = new double[KNOTS];
        final boolean[] auxLearned = new boolean[KNOTS];
        double auxOffW = Double.NaN, auxOffMinutes;
        /** The standing means as measured, also the ones above the plausible limit, which are not used; NaN without one. */
        final double[] auxMeasuredW = new double[KNOTS];
        double auxOffMeasuredW = Double.NaN;
        double factor = 1, factorRaw = Double.NaN, tractionWh, km, lastRouteRatio = Double.NaN;
        int routes;
        boolean route, seeded;
        /** The factor sent now, {@link #SAFE_MARGIN} included (frozen during a route until {@link #TRIP_FROM_KM}). */
        double sentFactor = 1;
        /**
         * During a route: the factor it started with and the one it follows from {@link #TRIP_FROM_KM} (NaN: none yet),
         * both without the margin, and the km driven since its start (NaN: no route or the odometer unknown).
         */
        double routeStartFactor = Double.NaN, tripFactor = Double.NaN, tripKm = Double.NaN;
        /** During a route: whether Maps took its last change, "none" (no change yet), "pending", "follows" or "ignores". */
        String tripMaps = "none";
        /**
         * During a route: Maps' expected speed and its traction per km at factor 1 at the route's first forecast (km/h,
         * Wh/km; NaN: none yet), the speed relation's factor sent for it (NaN: none, without the margin), and whether Maps
         * took it: "none", "pending", "follows" or "not_taken" (also a check the route changed under).
         */
        double routeSpeedKmh = Double.NaN, routeWhKm = Double.NaN, routeSpeedFactor = Double.NaN;
        String speedStart = "none";
        /**
         * The speed relation: the routes learned, its slope, its routes' mean traction per km at factor 1 and the car's own
         * on them (Wh/km), and the factor a long open-road route would start with when Maps' traction at factor 1 is
         * {@link #RELATION_SHOWN_SPREAD} below that mean, at it and above it (all NaN until used; within a fast road's bounds
         * against the plain factor).
         */
        int relationRoutes;
        double relationSlope = Double.NaN, relationMeanWhKm = Double.NaN, relationOwnWhKm = Double.NaN,
                relationAtLow = Double.NaN, relationAtMean = Double.NaN, relationAtHigh = Double.NaN;
        /** The factor's centre (1, or from BYD's trip log), the trip log's and the speed bands' ratios (NaN: none). */
        double center = 1, tripLogRatio = Double.NaN, speedRatio = Double.NaN;
        /** The wider bounds apply; the factor is still learning (fewer routes or less traction energy than they need). */
        boolean wide, learning = true;
        /** What agreed for the wider bounds: "speed_bands", "trip_log" or "routes" (traction energy alone); null if not wide. */
        String wideBy;
        String describe;
    }

    // The values sent during a route.
    private static final class Frozen {
        final double factor, auxOffW, tempC;
        final double[] auxW;
        final boolean[] learned;
        final Boolean acOn;

        Frozen(double factor, double[] auxW, boolean[] learned, double auxOffW, double tempC, Boolean acOn) {
            this.factor = factor;
            this.auxW = auxW;
            this.learned = learned;
            this.auxOffW = auxOffW;
            this.tempC = tempC;
            this.acOn = acOn;
        }

        BydModelParts.Params params() {
            return new BydModelParts.Params(1, 1, 1, 1, auxW, learned, auxOffW, 0);
        }
    }

    // One forecast with what Maps had then.
    private static final class Forecast {
        long wall;
        int arrivalWh, distanceM, timeS, batteryWh, mileage01km;
        String signature;
        long signatureSince;
        boolean table;
        double auxAssumedW, auxTrueW, factor;
        // The distance by speed at the forecast (NaN without a recent reading); the intervals without a speed and the
        // charging readings so far.
        double movedM;
        long speedBreaks, charging;
    }

    private final BydModelParts.Params prior;
    private final String identity;
    // The fallback model's calibration: no auxiliary power learned, sent or taken off (withoutAux).
    private final boolean noAux;
    // The pack factor: BMS energy and current × cell voltage, Wh.
    private double packBmsWh, packCellWh;
    // Standing time (s) and current × cell voltage × time (W·s) per knot, the A/C on or unknown; and with the A/C off.
    private final double[] knotS = new double[KNOTS], knotCellWs = new double[KNOTS];
    private double offS, offCellWs;
    // The traction factor's evidence: actual traction energy, Maps' traction at factor 1, distance; routes used.
    private double actualTractionWh, mapsTractionWh, evidenceKm, lastRouteRatio = Double.NaN;
    private int routes;
    // The speed relation's sums (RELATION_*): weight, x = log(Maps' traction per km / pivot), y = log(factor), x², xy;
    // routes learned.
    private double relationW, relationX, relationY, relationXX, relationXY;
    private int relationRoutes;
    private boolean seeded;
    // Transient, set at each start and reading: the centre from BYD's trip log, its ratio and the speed bands'.
    private double center = 1, tripLogRatio = Double.NaN, speedRatio = Double.NaN;
    // Transient: the chain of readings.
    private Reading last;
    // Transient: the distance by speed (m), the last reading's speed, the intervals it could not integrate (no speed, a
    // gap, the first reading of a chain), and the readings standing with current into the battery (charging).
    private double movedM, lastSpeedKmh = Double.NaN;
    private long speedBreaks, chargingReadings;
    private int standingMinWh = -1;
    private boolean charging;
    // Transient: the model sent.
    private String signature = "";
    private long signatureSince;
    private boolean table = true;
    private double sentFactor = 1;
    // Transient: the route.
    private boolean route;
    private long lastForecastWall;
    private Frozen frozen;
    private Forecast previous;
    private double routeActualWh, routeMovingWh, routePredictedWh, routeKm, routeActualTractionWh, routeMapsTractionWh;
    private int routeStretches, routeStanding;
    // Transient: the route's odometer at its start (0.1 km, -1: not known yet), the factor it follows from TRIP_FROM_KM
    // (NaN: the start's), the last one Maps took (NaN: the start's) and the km driven at its last change; its traction
    // and Maps' at factor 1 from TRIP_SKIP_KM, which its own comparison uses.
    private int routeStartMileage = -1;
    private double tripFactor = Double.NaN, tripTaken = Double.NaN, tripChangedKm;
    private double tripActualTractionWh, tripMapsTractionWh;
    // Transient: the route's first forecast was seen (speedStart); Maps' expected speed and traction per km at factor 1 at
    // it (NaN: unknown), the speed relation's factor sent for it (NaN: none) and Maps' answer (TRIP_*); the change waiting
    // is that one.
    private boolean speedSeen, speedDecided, checkSpeed;
    private double routeSpeedKmh = Double.NaN, routeWhKm = Double.NaN, routeSpeedFactor = Double.NaN;
    private int speedState = TRIP_NONE;
    // Transient: the check of the route's first change (TRIP_*): Maps' remaining use, the odometer, the time and Maps'
    // price per km at the change, the factor sent after it over the one before; no stretch counts before quietUntil.
    private int tripMaps = TRIP_NONE, checkMileage = -1;
    private double checkUseWh, checkRateWhKm, checkRatio;
    private long checkWall, quietUntil;
    private String checkSignature = "";
    private boolean checkFirst;
    private int checkDistanceM;
    private double checkRestWh, checkTractionRateWhKm;
    // Replay only, never cleared: no stretch starts before this (a tagged reading of a waiting check or a quiet route).
    private long seedQuietUntil;
    private boolean changed;
    private int seedReadings, seedForecasts;
    // Transient: a replay of drive records is running ({@link #seedLine} until {@link #finishSeed}), and the auxiliary power
    // the last S line's adjusted model gave Maps (its tag), NaN when the line had BYD's table or no usable tag.
    private boolean seeding;
    private double seedAuxW = Double.NaN;
    // Replay only: the last S line, until the line after it is known (seedLine).
    private String seedWaiting;
    private final List<String> notes = new ArrayList<>();

    /** A fresh calibration; {@code prior} gives the table's auxiliary power at each knot, {@code identity} the table. */
    BydCalibration(BydModelParts.Params prior, String identity) {
        this(prior, identity, false);
    }

    private BydCalibration(BydModelParts.Params prior, String identity, boolean noAux) {
        this.prior = prior;
        this.identity = identity == null ? "" : identity;
        this.noAux = noAux;
    }

    /**
     * The fallback model's calibration from {@link #save()}'s text (null: none saved), {@code identity} the curve its factor
     * multiplies: no auxiliary power, and seeded (no drive records are replayed). Another curve clears the factor, as
     * another table does. Never throws.
     */
    static BydCalibration withoutAux(String saved, String identity) {
        double[] none = new double[BydModelParts.AUX_KNOTS_C.length];
        BydModelParts.Params prior = new BydModelParts.Params(1, 1, 1, 1, none, new boolean[none.length], Double.NaN, 0);
        BydCalibration c = load(saved, prior, identity, true);
        c.markSeeded();
        return c;
    }

    /** The identity a saved text was measured with ({@link #save()}'s t line), null when there is none. Never throws. */
    static String savedIdentity(String saved) {
        if (saved == null) return null;
        String[] lines = saved.split("\n");
        if (lines.length == 0 || !HEADER.equals(lines[0].trim())) return null;
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith("t,")) return line.substring(2);
        }
        return null;
    }

    /** From {@link #save()}'s text; a fresh one with a note when the text is not this version or is damaged. Never throws. */
    static BydCalibration load(String saved, BydModelParts.Params prior, String identity) {
        return load(saved, prior, identity, false);
    }

    private static BydCalibration load(String saved, BydModelParts.Params prior, String identity, boolean noAux) {
        BydCalibration fresh = new BydCalibration(prior, identity, noAux);
        if (saved == null) return fresh;
        BydCalibration loaded = new BydCalibration(prior, identity, noAux);
        try {
            String[] lines = saved.split("\n");
            if (!HEADER.equals(lines[0].trim())) throw new IllegalArgumentException("header");
            String storedIdentity = null;
            boolean factorLine = false, seededLine = false, relationLine = false;
            int rules = 1;
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;
                String[] v = line.split(",", -1);
                switch (v[0]) {
                    case "t":
                        storedIdentity = v.length > 1 ? v[1] : "";
                        break;
                    case "p":
                        loaded.packBmsWh = number(v, 1);
                        loaded.packCellWh = number(v, 2);
                        break;
                    case "k":
                        int knot = Integer.parseInt(v[1]);
                        loaded.knotS[knot] = nonNegative(v, 2);
                        loaded.knotCellWs[knot] = nonNegative(v, 3);
                        break;
                    case "o":
                        loaded.offS = nonNegative(v, 1);
                        loaded.offCellWs = nonNegative(v, 2);
                        break;
                    case "f":
                        loaded.actualTractionWh = number(v, 1);
                        loaded.mapsTractionWh = nonNegative(v, 2);
                        loaded.evidenceKm = nonNegative(v, 3);
                        loaded.routes = Integer.parseInt(v[4]);
                        loaded.lastRouteRatio = "nan".equals(v[5]) ? Double.NaN : number(v, 5);
                        factorLine = true;
                        break;
                    case "s":
                        loaded.seeded = "1".equals(v[1]);
                        rules = v.length > 2 ? Integer.parseInt(v[2].trim()) : 1;
                        seededLine = true;
                        break;
                    case "v":
                        loaded.relationW = nonNegative(v, 1);
                        loaded.relationX = number(v, 2);
                        loaded.relationY = number(v, 3);
                        loaded.relationXX = nonNegative(v, 4);
                        loaded.relationXY = number(v, 5);
                        loaded.relationRoutes = Integer.parseInt(v[6]);
                        if (loaded.relationRoutes < 0) throw new IllegalArgumentException("negative");
                        relationLine = true;
                        break;
                    default:
                        throw new IllegalArgumentException("line " + v[0]);
                }
            }
            if (storedIdentity == null || !factorLine || !seededLine) throw new IllegalArgumentException("incomplete");
            if (!storedIdentity.equals(loaded.identity)) {
                // The factor is relative to the table's traction: another table starts it again.
                loaded.clearFactor();
                loaded.notes.add("calib_table_changed;factor_cleared");
            } else if (rules == 5 && noAux && relationLine) {
                // The fallback model replays no records (withoutAux): its rules 5 factor is the same evidence, and only the
                // relation, learned on Maps' speed, goes.
                loaded.clearRelation();
                loaded.notes.add("calib_rules_changed;rules=5->" + RULES + ";relation_cleared");
                loaded.changed = true;
            } else if (rules != RULES) {
                // Evidence measured with other rules is not mixed in. A fresh calibration replays the drive records on the
                // car (BydBatteryPatch seeds one that is not seeded), so the factor is relearned at once with these rules;
                // the auxiliary power and the pack factor come back from the same records. (Rules 3 to 4 on the Dolphin:
                // the saved factor 1.10, summed by earlier builds; the replay 1.07.)
                fresh.notes.add("calib_rules_changed;rules=" + rules + "->" + RULES + ";relearn_from_records");
                fresh.changed = true;
                return fresh;
            } else if (!relationLine) {
                throw new IllegalArgumentException("incomplete");
            }
            return loaded;
        } catch (RuntimeException error) {
            fresh.notes.add("calib_load_failed;" + error.getClass().getSimpleName() + ":" + error.getMessage());
            fresh.changed = true;
            return fresh;
        }
    }

    synchronized String save() {
        StringBuilder out = new StringBuilder(HEADER).append('\n');
        out.append("t,").append(identity.replace(',', ';').replace('\n', ' ')).append('\n');
        out.append("p,").append(packBmsWh).append(',').append(packCellWh).append('\n');
        for (int i = 0; i < KNOTS; i++) out.append("k,").append(i).append(',').append(knotS[i]).append(',').append(knotCellWs[i]).append('\n');
        out.append("o,").append(offS).append(',').append(offCellWs).append('\n');
        out.append("f,").append(actualTractionWh).append(',').append(mapsTractionWh).append(',').append(evidenceKm).append(',')
                .append(routes).append(',').append(Double.isNaN(lastRouteRatio) ? "nan" : String.valueOf(lastRouteRatio)).append('\n');
        out.append("s,").append(seeded ? 1 : 0).append(',').append(RULES).append('\n');
        out.append("v,").append(relationW).append(',').append(relationX).append(',').append(relationY).append(',')
                .append(relationXX).append(',').append(relationXY).append(',').append(relationRoutes).append('\n');
        return out.toString();
    }

    /** True once after a change worth saving. */
    synchronized boolean takeChanged() {
        boolean was = changed;
        changed = false;
        return was;
    }

    synchronized List<String> drainNotes() {
        List<String> out = new ArrayList<>(notes);
        notes.clear();
        return out;
    }

    /** The odometer's scale changed (BydCarUnits): what the route and a waiting check took from it no longer compares. */
    synchronized void forgetOdometer() {
        previous = null;
        routeStartMileage = checkMileage = -1;
    }

    /** Every 10 s reading, in order. */
    synchronized void observe(Reading r) {
        if (r == null) return;
        if (route && r.wall - lastForecastWall > ROUTE_TIMEOUT_MS) endRoute("timeout");
        Reading p = last;
        last = r;
        lastSpeedKmh = r.speedKmh;
        if (route && routeStartMileage < 0 && r.mileage01km >= 0) routeStartMileage = r.mileage01km;
        if (known(r.speedKmh) && r.speedKmh < MOVING_KMH && cellPower(r) < -MIN_AUX_CELL_W) chargingReadings++;
        if (p == null) {
            speedBreaks++;
            return;
        }
        long dt = r.elapsed - p.elapsed;
        // The distance by speed, to tell standing stretches.
        if (dt > 0 && dt <= MAX_GAP_MS && known(p.speedKmh) && known(r.speedKmh)) {
            movedM += Math.max(0, p.speedKmh + r.speedKmh) / 2 / 3.6 * dt / 1000.0;
        } else {
            speedBreaks++;
        }
        if (dt <= 0 || dt > MAX_GAP_MS || p.energyWh < 0 || r.energyWh < 0) {
            standingMinWh = -1;
            charging = false;
            return;
        }
        boolean standing = known(p.speedKmh) && known(r.speedKmh) && p.speedKmh < MOVING_KMH && r.speedKmh < MOVING_KMH;
        if (standing) {
            standingMinWh = standingMinWh < 0 ? Math.min(p.energyWh, r.energyWh) : Math.min(standingMinWh, Math.min(p.energyWh, r.energyWh));
            if (r.energyWh - standingMinWh >= CHARGE_RISE_WH) charging = true;
        } else {
            standingMinWh = -1;
            charging = false;
        }
        int dE = r.energyWh - p.energyWh;
        // Without auxiliary power (withoutAux) neither the pack factor nor the standing power is learned.
        if (charging || Math.abs(dE) > MAX_STEP_WH || noAux) return;
        double pc = cellPower(p), rc = cellPower(r);
        if (Double.isNaN(pc) || Double.isNaN(rc)) return;
        double cellW = (pc + rc) / 2;
        changed = true;
        packBmsWh += -dE;
        packCellWh += cellW * dt / 3600000.0;
        if (packBmsWh > PACK_HALVE_WH) {
            packBmsWh /= 2;
            packCellWh /= 2;
        }
        double pack = packFactor();
        double ceiling = MAX_AUX_W / (Double.isNaN(pack) ? MIN_PACK_FACTOR : pack);
        if (standing && pc >= MIN_AUX_CELL_W && rc >= MIN_AUX_CELL_W && p.outsideC != UNKNOWN && cellW <= ceiling) {
            double seconds = dt / 1000.0;
            if (Boolean.FALSE.equals(p.acOn)) {
                offS += seconds;
                offCellWs += cellW * seconds;
                if (offS > AUX_HALVE_S) {
                    offS /= 2;
                    offCellWs /= 2;
                }
            } else {
                double[] weights = BydModelParts.knotWeights(p.outsideC);
                for (int i = 0; i < KNOTS; i++) {
                    if (weights[i] == 0) continue;
                    knotS[i] += weights[i] * seconds;
                    knotCellWs[i] += weights[i] * cellW * seconds;
                    if (knotS[i] > AUX_HALVE_S) {
                        knotS[i] /= 2;
                        knotCellWs[i] /= 2;
                    }
                }
            }
        }
    }

    /**
     * Each of Maps' energy forecasts: empty when guidance ends; the arrival energy at the last stop
     * ({@link #UNKNOWN} when it has none), the distance and time to it; the battery when it came, −1 when unknown.
     */
    synchronized void onForecast(long wall, boolean empty, int stops, int arrivalWh, int distanceM, int timeS, int batteryWh) {
        if (route && wall - lastForecastWall > ROUTE_TIMEOUT_MS) endRoute("timeout");
        if (empty) {
            endRoute("ended");
            return;
        }
        if (!route) startRoute(wall);
        lastForecastWall = wall;
        if (stops != 1 || arrivalWh == UNKNOWN) {
            previous = null;
            return;
        }
        Forecast c = new Forecast();
        c.wall = wall;
        c.arrivalWh = arrivalWh;
        c.distanceM = distanceM;
        c.timeS = timeS;
        c.batteryWh = batteryWh;
        c.mileage01km = last != null && Math.abs(wall - last.wall) <= NEAR_MS ? last.mileage01km : -1;
        c.movedM = movedAt(wall);
        c.speedBreaks = speedBreaks;
        c.charging = chargingReadings;
        c.signature = signature;
        c.signatureSince = signatureSince;
        c.table = table;
        double temp = last != null && last.outsideC != UNKNOWN ? last.outsideC : Double.NaN;
        Boolean acOn = last != null ? last.acOn : null;
        c.auxTrueW = noAux ? 0 : Double.isNaN(temp) ? Double.NaN : auxWattsLocked(temp, acOn);
        // What Maps was sent (the table's is not used: its drain at time); in a replay, the adjusted model's tag. The
        // fallback model sends none, so nothing is taken off and no temperature is needed.
        c.auxAssumedW = table ? Double.NaN
                : noAux ? 0
                : Double.isNaN(temp) ? Double.NaN
                : seeding ? seedAuxW
                : frozen != null ? frozen.params().auxWatts(temp, frozen.acOn) : c.auxTrueW;
        c.factor = table ? 1 : sentFactor;
        if (tripMaps == TRIP_PENDING) {
            // Nothing counts until Maps' answer to a change shows; stretches start again after it.
            previous = null;
            if (!checkTrip(c)) return;
        }
        if (previous != null) stretch(previous, c);
        previous = c;
        if (!speedDecided) speedStart(c);
        else adjustTrip(c);
    }

    /**
     * What Maps receives now: BYD's table ({@link BydModelParts.Sent#table}) when {@code adjusted} is false, else the
     * measured auxiliary power and the traction factor (frozen during a route; on a long open-road route the speed
     * relation's from its first forecast, {@link #SPEED_FROM_KM}; the route's own from {@link #TRIP_FROM_KM}), times
     * {@link #SAFE_MARGIN}. Also notes the model for the forecasts.
     */
    synchronized BydModelParts.Sent model(boolean adjusted, int massKg, double tempC, Boolean acOn, long wall) {
        if (!adjusted) {
            sent(true, 1, "T:" + massKg, wall);
            return BydModelParts.Sent.table(1);
        }
        Frozen values = route && frozen != null ? frozen : current(tempC, acOn);
        double factor = (route && frozen != null && !Double.isNaN(tripFactor) ? tripFactor : values.factor) * SAFE_MARGIN;
        double temp = Double.isNaN(values.tempC) ? tempC : values.tempC;
        BydModelParts.Sent sent = BydModelParts.Sent.learned(values.params(), factor, temp, values.acOn, 0, Double.NaN);
        sent(false, factor, "A:" + massKg + ":" + factor + ":" + Arrays.toString(sent.drainTotals) + ":"
                + Arrays.toString(sent.drainAtTime[1]), wall);
        return sent;
    }

    /** The table went to Maps after all (the adjusted model failed to encode). */
    synchronized void modelFailed(int massKg, long wall) {
        sent(true, 1, "T:" + massKg, wall);
    }

    /**
     * The fallback model ({@link #withoutAux}): the factor its road load gets now, as {@link #model} gives it (frozen during
     * a route, the speed relation's or the route's own, times {@link #SAFE_MARGIN}); {@code curve} names the road load it
     * multiplies, so the forecasts know which model Maps had.
     */
    synchronized double fallbackFactor(String curve, long wall) {
        Frozen values = route && frozen != null ? frozen : current(Double.NaN, null);
        double factor = (route && frozen != null && !Double.isNaN(tripFactor) ? tripFactor : values.factor) * SAFE_MARGIN;
        sent(false, factor, "F:" + curve + ":" + factor, wall);
        return factor;
    }

    /** Maps got a model this calibration did not price (the fallback without its factor): nothing counts until the next. */
    synchronized void notPriced(String curve, long wall) {
        sent(true, 1, "N:" + curve, wall);
    }

    /** Whether any route counted yet: the factor is then relative to this curve or table. */
    synchronized boolean hasEvidence() {
        return routes > 0 || mapsTractionWh > 0;
    }

    /**
     * Whether another curve may replace this one: no route counted and none open, checked at once (a route that ends on
     * Maps' sender thread adds its evidence only while it is open).
     */
    synchronized boolean canChangeCurve() {
        return !route && !hasEvidence();
    }

    /** The measured auxiliary power (W) at a temperature now, the prior where not learned. */
    synchronized double auxWatts(double tempC, Boolean acOn) {
        return auxWattsLocked(tempC, acOn);
    }

    /** The traction factor from the evidence so far (its centre without any). */
    synchronized double factor() {
        return factorLocked();
    }

    /**
     * BYD's trip log: the energy its trips used over the table's at their mean speeds (BydTripLog), NaN without one. The
     * factor's centre moves part of the way to it, so a car far from BYD's table starts closer on its first route.
     */
    synchronized void setTripLogRatio(double ratio) {
        tripLogRatio = known(ratio) && ratio > 0 ? ratio : Double.NaN;
        double moved = Double.isNaN(tripLogRatio) ? 1
                : Math.max(MIN_CENTER, Math.min(MAX_CENTER, 1 + (tripLogRatio - 1) * LOG_WEIGHT));
        center = moved >= MIN_FACTOR && moved <= MAX_FACTOR ? 1 : moved;
    }

    /** The speed bands' measured consumption over the table's (BydSpeedBands.speedRatio), NaN without a finished pool. */
    synchronized void setSpeedRatio(double ratio) {
        speedRatio = known(ratio) && ratio > 0 ? ratio : Double.NaN;
    }

    synchronized Status status() {
        Status s = new Status();
        double pack = packFactor();
        s.packFactor = pack;
        s.packWh = packBmsWh;
        for (int i = 0; i < KNOTS; i++) {
            s.auxW[i] = knotWatts(i, pack);
            s.auxMinutes[i] = knotS[i] / 60;
            s.auxLearned[i] = learned(i, pack);
            s.auxMeasuredW[i] = Double.isNaN(pack) || !(knotS[i] > 0) ? Double.NaN : measuredWatts(i, pack);
        }
        s.auxOffW = offWatts(pack);
        s.auxOffMinutes = offS / 60;
        s.auxOffMeasuredW = Double.isNaN(pack) || !(offS > 0) ? Double.NaN : pack * offCellWs / offS;
        s.factor = factorLocked();
        s.factorRaw = mapsTractionWh > 0 ? actualTractionWh / mapsTractionWh : Double.NaN;
        s.tractionWh = mapsTractionWh;
        s.km = evidenceKm;
        s.routes = routes;
        s.lastRouteRatio = lastRouteRatio;
        s.route = route;
        s.seeded = seeded;
        s.sentFactor = sentFactor;
        s.routeStartFactor = route && frozen != null ? frozen.factor : Double.NaN;
        s.tripFactor = route ? tripFactor : Double.NaN;
        s.tripKm = route ? routeDrivenKm() : Double.NaN;
        s.tripMaps = route ? tripMapsText(tripMaps) : "none";
        s.routeSpeedKmh = route ? routeSpeedKmh : Double.NaN;
        s.routeWhKm = route ? routeWhKm : Double.NaN;
        s.routeSpeedFactor = route ? routeSpeedFactor : Double.NaN;
        s.speedStart = route ? speedStartText(speedState) : "none";
        s.relationRoutes = relationRoutes;
        double[] fit = relationFit();
        if (fit != null) {
            double plain = factorLocked();
            double mean = RELATION_PIVOT_WH_KM * Math.exp(fit[1]);
            s.relationSlope = fit[0];
            s.relationMeanWhKm = mean;
            s.relationOwnWhKm = ownWhKm(fit);
            s.relationAtLow = perKmFactor(fit, mean * (1 - RELATION_SHOWN_SPREAD), SPEED_FAST_KMH, plain);
            s.relationAtMean = perKmFactor(fit, mean, SPEED_FAST_KMH, plain);
            s.relationAtHigh = perKmFactor(fit, mean * (1 + RELATION_SHOWN_SPREAD), SPEED_FAST_KMH, plain);
        }
        s.center = center;
        s.tripLogRatio = tripLogRatio;
        s.speedRatio = speedRatio;
        s.wide = wide(rawFactor());
        s.wideBy = wideBy(rawFactor());
        s.learning = routes < WIDE_MIN_ROUTES || mapsTractionWh < WIDE_MIN_WH;
        s.describe = describeLocked();
        return s;
    }

    /** Clears the auxiliary power and the factor (the pack factor, a property of the sensors, is kept). */
    synchronized void reset() {
        Arrays.fill(knotS, 0);
        Arrays.fill(knotCellWs, 0);
        offS = offCellWs = 0;
        clearFactor();
        // The open route's stretches are dropped, not counted.
        routeStretches = 0;
        endRoute("reset");
        notes.add("calib_reset");
        changed = true;
    }

    synchronized boolean seeded() {
        return seeded;
    }

    /**
     * Replays drive records (BydDriveLog's S and F lines, oldest first) into a calibration that has not been seeded:
     * readings and forecasts as they came, with the model tag of each S line: BYD's table, or the adjusted model's traction
     * factor and auxiliary power (":A1.071/796", what Maps had for the forecasts after it; the power is the one sent for
     * the route's start temperature, where a live route takes the frozen values at each forecast's temperature). Lines
     * that do not parse are skipped. Afterwards the chain and route start again from the next live reading.
     */
    synchronized void seed(List<String> lines) {
        for (String line : lines) seedLine(line);
        finishSeed();
    }

    /** One line of {@link #seed}; call {@link #finishSeed} after the last. Ignored once seeded. */
    synchronized void seedLine(String line) {
        if (seeded || line == null) return;
        seeding = true;
        // A forecast's line is written after the reading the worker was at, which can be a later one whose tag already has
        // the factor that forecast caused (39 of 5,977 in the Dolphin's records, 3 of them with another factor). Live the
        // forecast came first, so each reading waits for the next line here and an earlier forecast goes before it.
        if (seedWaiting != null && !(line.startsWith("F,") && recordWall(line) < recordWall(seedWaiting))) {
            replayLine(seedWaiting);
            seedWaiting = null;
        }
        if (line.startsWith("S,")) seedWaiting = line;
        else replayLine(line);
    }

    /** A record line's wall time (its second field); Long.MAX_VALUE when it does not parse. */
    static long recordWall(String line) {
        int start = line.indexOf(',') + 1, end = line.indexOf(',', start);
        try {
            return Long.parseLong(end < 0 ? line.substring(start) : line.substring(start, end));
        } catch (RuntimeException error) {
            return Long.MAX_VALUE;
        }
    }

    private void replayLine(String line) {
        try {
            if (line.startsWith("S,")) {
                String[] v = line.split(",", -1);
                if (v.length < 12) return;
                Reading r = parseReading(v);
                // BYD's table: one model per mass (its drain at time no longer matters 30 min into a route). The adjusted
                // model: its factor and power from the tag, one model per mass, factor and power; a tag that does not
                // parse gives no model, so its forecasts are not replayed.
                int at = v[11].indexOf(":A");
                if (at < 0) {
                    seedAuxW = Double.NaN;
                    sent(true, 1, "T:" + r.massKg, r.wall);
                } else {
                    double[] tag = adjustedTag(v[11].substring(at + 2));
                    seedAuxW = tag != null ? tag[1] : Double.NaN;
                    if (tagQuiet(v[11].substring(at + 2))) seedQuietUntil = Math.max(seedQuietUntil, r.wall + TAG_QUIET_MS);
                    sent(false, tag != null ? tag[0] : 1, tag != null ? "A:" + r.massKg + ":" + tag[0] + ":" + tag[1] : "", r.wall);
                }
                observe(r);
                seedReadings++;
            } else if (line.startsWith("F,")) {
                String[] v = line.split(",", -1);
                if (v.length < 9) return;
                long wall = Long.parseLong(v[1]);
                int battery = v[2].isEmpty() ? -1 : Integer.parseInt(v[2]);
                int stops = v[4].isEmpty() ? 0 : Integer.parseInt(v[4]);
                int arrival = v[5].isEmpty() ? UNKNOWN : Integer.parseInt(v[5]);
                int distance = v[6].isEmpty() ? 0 : Integer.parseInt(v[6]);
                int time = v[7].isEmpty() ? 0 : Integer.parseInt(v[7]);
                // As BydForecast.Forecast.isEmpty for 0 or 1 stop (the line has only the last stop's arrival).
                onForecast(wall, stops == 0 || stops == 1 && arrival == UNKNOWN, stops, arrival, distance, time, battery);
                seedForecasts++;
            }
        } catch (RuntimeException ignored) {
            // A damaged line.
        }
    }

    // The adjusted model's tag after ":A", "<factor>/<power W>": {factor, power}, null unless both are plausible.
    static double[] adjustedTag(String text) {
        try {
            int slash = text.indexOf('/');
            if (slash <= 0) return null;
            int end = slash + 1;
            while (end < text.length() && (Character.isDigit(text.charAt(end)) || text.charAt(end) == '-')) end++;
            double factor = Double.parseDouble(text.substring(0, slash));
            double watts = Integer.parseInt(text.substring(slash + 1, end));
            // A factor sent: the learned one within the wide bounds, times the speed relation's ratio (as low as any build
            // sent it), a route's own ratio and the margin; the tag has 3 decimals (the widest, 4.828125, reads "4.828").
            if (!(factor >= WIDE_MIN_FACTOR * TAG_SPEED_MIN_RATIO * TRIP_MIN_RATIO - TAG_ROUNDING
                    && factor <= WIDE_MAX_FACTOR * SPEED_MAX_RATIO * TRIP_MAX_RATIO * SAFE_MARGIN + TAG_ROUNDING)
                    || watts < 0 || watts > MAX_AUX_W) return null;
            return new double[] {factor, watts};
        } catch (RuntimeException error) {
            return null;
        }
    }

    /**
     * The flag after the adjusted model's tag of a reading (":A1.071/796p"): "p" while a route's change waits for Maps'
     * answer, "q" while a route is quiet after Maps ignored one; "" otherwise. Older builds' parsers stop at the digits.
     */
    synchronized String tagFlag(long wall) {
        return !route ? "" : tripMaps == TRIP_PENDING ? "p" : wall < quietUntil ? "q" : "";
    }

    // A tag text after ":A" with the flag of a waiting check or a quiet route.
    static boolean tagQuiet(String text) {
        int slash = text.indexOf('/');
        if (slash <= 0) return false;
        int end = slash + 1;
        while (end < text.length() && (Character.isDigit(text.charAt(end)) || text.charAt(end) == '-')) end++;
        return end < text.length() && (text.charAt(end) == 'p' || text.charAt(end) == 'q');
    }

    /** Ends a replay: the route and chain start again from the next live reading. */
    synchronized void finishSeed() {
        if (seeded) return;
        if (seedWaiting != null) replayLine(seedWaiting);
        seedWaiting = null;
        endRoute("seed");
        last = null;
        standingMinWh = -1;
        charging = false;
        seeding = false;
        seedAuxW = Double.NaN;
        signature = "";
        seeded = true;
        changed = true;
        notes.add(String.format(Locale.ROOT, "calib_seed;readings=%d;forecasts=%d;routes=%d;%s", seedReadings, seedForecasts,
                routes, describeLocked()));
    }

    /** Marks the calibration seeded without records (none on the car). */
    synchronized void markSeeded() {
        if (seeded) return;
        seeded = true;
        changed = true;
    }

    /** One S line's reading: "S,wall,elapsed,energy,soc,mileage,speed,outside,battery_temp,altitude,signals,model". */
    static Reading parseReading(String[] v) {
        Reading r = new Reading();
        r.wall = Long.parseLong(v[1]);
        r.elapsed = Long.parseLong(v[2]);
        r.energyWh = v[3].isEmpty() ? -1 : Integer.parseInt(v[3]);
        r.soc = v[4].isEmpty() ? Double.NaN : Double.parseDouble(v[4]);
        r.mileage01km = v[5].isEmpty() ? -1 : Integer.parseInt(v[5]);
        r.speedKmh = v[6].isEmpty() ? Double.NaN : Double.parseDouble(v[6]);
        r.outsideC = v[7].isEmpty() ? UNKNOWN : Integer.parseInt(v[7]);
        for (String pair : v[10].split("\\|")) {
            int at = pair.indexOf('=');
            if (at <= 0) continue;
            String key = pair.substring(0, at), value = pair.substring(at + 1);
            if ("current".equals(key)) r.currentRaw = integer(value);
            else if ("vmax".equals(key)) r.vmaxMv = integer(value);
            else if ("vmin".equals(key)) r.vminMv = integer(value);
            else if ("acstate".equals(key)) r.acOn = acState(value);
        }
        int mass = v[11].lastIndexOf(":m");
        if (mass >= 0) {
            int end = mass + 2;
            while (end < v[11].length() && Character.isDigit(v[11].charAt(end))) end++;
            if (end > mass + 2) r.massKg = Integer.parseInt(v[11].substring(mass + 2, end));
        }
        return r;
    }

    /** BYD's A/C state (BydSignalProbe's "acstate"): 1 on, 0 off, anything else unknown. */
    static Boolean acState(String value) {
        if ("1".equals(value)) return Boolean.TRUE;
        if ("0".equals(value)) return Boolean.FALSE;
        return null;
    }

    /** A signal value as an int, {@link #UNKNOWN} when it is not one ("unavailable"). */
    static int integer(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException error) {
            return UNKNOWN;
        }
    }

    // --- internals, called with the lock held ---

    private void sent(boolean tableSent, double factor, String newSignature, long wall) {
        table = tableSent;
        sentFactor = factor;
        if (!newSignature.equals(signature)) {
            signature = newSignature;
            signatureSince = wall;
        }
    }

    private Frozen current(double tempC, Boolean acOn) {
        double pack = packFactor();
        double[] aux = new double[KNOTS];
        boolean[] learnedKnots = new boolean[KNOTS];
        for (int i = 0; i < KNOTS; i++) {
            aux[i] = knotWatts(i, pack);
            learnedKnots[i] = learned(i, pack);
        }
        return new Frozen(factorLocked(), aux, learnedKnots, offWatts(pack), tempC, acOn);
    }

    private void startRoute(long wall) {
        route = true;
        lastForecastWall = wall;
        previous = null;
        routeActualWh = routeMovingWh = routePredictedWh = routeKm = routeActualTractionWh = routeMapsTractionWh = 0;
        tripActualTractionWh = tripMapsTractionWh = 0;
        routeStretches = routeStanding = 0;
        routeStartMileage = last != null && Math.abs(wall - last.wall) <= NEAR_MS ? last.mileage01km : -1;
        clearTrip();
        double temp = last != null && last.outsideC != UNKNOWN ? last.outsideC : Double.NaN;
        frozen = current(temp, last != null ? last.acOn : null);
    }

    // No factor of the route's own or for its speed, no check of Maps' answer, no quiet time.
    private void clearTrip() {
        tripFactor = tripTaken = Double.NaN;
        tripChangedKm = 0;
        tripMaps = TRIP_NONE;
        checkMileage = -1;
        checkWall = quietUntil = 0;
        checkSignature = "";
        speedSeen = speedDecided = checkSpeed = false;
        routeSpeedKmh = routeWhKm = routeSpeedFactor = Double.NaN;
        speedState = TRIP_NONE;
    }

    private void endRoute(String why) {
        if (!route) return;
        route = false;
        frozen = null;
        previous = null;
        double trip = tripFactor, speedKmh = routeSpeedKmh, whKm = routeWhKm, speedSent = routeSpeedFactor;
        String maps = tripMapsText(tripMaps), speed = speedStartText(speedState);
        clearTrip();
        routeStartMileage = -1;
        if (routeStretches == 0) return;
        boolean used = routeMovingWh >= ROUTE_MIN_WH && routeMapsTractionWh > 0, related = false;
        if (used) {
            actualTractionWh += routeActualTractionWh;
            mapsTractionWh += routeMapsTractionWh;
            evidenceKm += routeKm;
            while (mapsTractionWh > FACTOR_HALVE_WH) {
                actualTractionWh /= 2;
                mapsTractionWh /= 2;
                evidenceKm /= 2;
            }
            routes++;
            lastRouteRatio = routePredictedWh > 0 ? routeActualWh / routePredictedWh : Double.NaN;
            related = learnRelation(speedKmh, whKm, routeKm, routeActualTractionWh, routeMapsTractionWh);
        }
        notes.add(String.format(Locale.ROOT,
                "calib_route;end=%s;used=%b;stretches=%d;standing=%d;km=%.1f;actual_wh=%.0f;maps_wh=%.0f;traction_wh=%.0f/%.0f;ratio=%.3f;%s;trip=%s;maps=%s"
                        + ";speed_kmh=%s;wh_km=%s;speed_factor=%s;speed=%s;related=%b",
                why, used, routeStretches, routeStanding, routeKm, routeActualWh, routePredictedWh, routeActualTractionWh,
                routeMapsTractionWh, routePredictedWh > 0 ? routeActualWh / routePredictedWh : Double.NaN, describeLocked(),
                ratioText(trip), maps, oneDecimal(speedKmh), oneDecimal(whKm), ratioText(speedSent), speed, related));
        changed = true;
    }

    private static String tripMapsText(int state) {
        return state == TRIP_PENDING ? "pending" : state == TRIP_FOLLOWS ? "follows" : state == TRIP_IGNORES ? "ignores" : "none";
    }

    private static String speedStartText(int state) {
        return state == TRIP_PENDING ? "pending" : state == TRIP_FOLLOWS ? "follows" : state == TRIP_IGNORES ? "not_taken" : "none";
    }

    // A used route into the speed relation (RELATION_*): counted over RELATION_KM or more, Maps' expected speed at its first
    // forecast within the bounds and its traction per km at factor 1 there known, its factor (actual over Maps' traction at
    // factor 1) one a route could have. True if taken.
    private boolean learnRelation(double speedKmh, double whKm, double km, double actualTraction, double mapsTraction) {
        if (!(km >= RELATION_KM) || !(speedKmh >= RELATION_MIN_KMH && speedKmh <= RELATION_MAX_KMH)
                || !(whKm > 0 && known(whKm)) || !(mapsTraction > 0)) {
            return false;
        }
        double f = actualTraction / mapsTraction;
        if (!(f >= WIDE_MIN_FACTOR * TRIP_MIN_RATIO && f <= WIDE_MAX_FACTOR * TRIP_MAX_RATIO)) return false;
        double keep = Math.pow(0.5, mapsTraction / RELATION_HALVE_WH);
        double x = Math.log(whKm / RELATION_PIVOT_WH_KM), y = Math.log(f);
        relationW = relationW * keep + mapsTraction;
        relationX = relationX * keep + mapsTraction * x;
        relationY = relationY * keep + mapsTraction * y;
        relationXX = relationXX * keep + mapsTraction * x * x;
        relationXY = relationXY * keep + mapsTraction * x * y;
        relationRoutes++;
        return true;
    }

    // The speed relation {b, mean x, mean y}: its slope (log factor against log of Maps' traction per km, falling) within 0
    // and RELATION_MAX_SLOPE, 0 while x spreads less than RELATION_MIN_SPREAD, and its routes' mean
    // log(traction per km / RELATION_PIVOT_WH_KM) and mean log factor; null before RELATION_MIN_ROUTES routes.
    private double[] relationFit() {
        if (relationRoutes < RELATION_MIN_ROUTES || !(relationW > 0)) return null;
        double mx = relationX / relationW, my = relationY / relationW;
        double vx = Math.max(0, relationXX / relationW - mx * mx), cxy = relationXY / relationW - mx * my;
        double b = vx >= RELATION_MIN_SPREAD * RELATION_MIN_SPREAD ? Math.max(0, Math.min(RELATION_MAX_SLOPE, -cxy / vx)) : 0;
        return known(b) && known(mx) && known(my) ? new double[] {b, mx, my} : null;
    }

    // The car's own traction per km on the relation's routes (Wh/km): their mean factor times their mean traction per km at
    // factor 1.
    private static double ownWhKm(double[] fit) {
        return RELATION_PIVOT_WH_KM * Math.exp(fit[1] + fit[2]);
    }

    // The factor a long open-road route starts with when Maps' traction at factor 1 is whKm per km and its expected speed
    // kmh (SPEED_FROM_KM): the car's own traction per km over Maps' to the power of the relation's slope, the plain factor to
    // the rest, within the bounds against the plain factor.
    private static double perKmFactor(double[] fit, double whKm, double kmh, double plain) {
        double f = Math.pow(ownWhKm(fit) / whKm, fit[0]) * Math.pow(plain, 1 - fit[0]);
        double min = kmh >= SPEED_FAST_KMH ? SPEED_FAST_MIN_RATIO : SPEED_MIN_RATIO;
        return Math.max(plain * min, Math.min(plain * SPEED_MAX_RATIO, f));
    }

    // At the route's first one-stop forecast (onForecast): Maps' expected speed for the route (distance / time) and its
    // traction per km at factor 1 (its use less the auxiliary power it was sent over its time, over the factor it had); on
    // a long open-road route, with the relation ready and the car still near the route's start, the relation's factor for
    // that traction per km is sent as a change checked as any (checkTrip). Not in a replay of the records: their tags hold
    // what Maps had (the replay learns the relation from the same values).
    private void speedStart(Forecast c) {
        if (!speedSeen) {
            speedSeen = true;
            routeSpeedKmh = c.distanceM > 0 && c.timeS > 0 ? c.distanceM / 1000.0 * 3600 / c.timeS : Double.NaN;
            routeWhKm = c.distanceM > 0 && c.factor > 0 && c.batteryWh >= 0 && !Double.isNaN(c.auxAssumedW)
                    ? (c.batteryWh - (double) c.arrivalWh - c.auxAssumedW * c.timeS / 3600.0) / c.factor / (c.distanceM / 1000.0)
                    : Double.NaN;
        }
        speedDecided = true;
        if (seeding || frozen == null || table || c.table) return;
        // Maps priced this forecast with a model sent before the route (a route started within a reading of the last one's
        // end, which changed the factor): Maps moves to the route's at the next reading unchecked, so no stretch counts
        // for TRIP_QUIET_MS, and the start waits for a forecast priced with the route's factor.
        if (!(Math.abs(c.factor / (frozen.factor * SAFE_MARGIN) - 1) < 1e-9)) {
            if (!(c.wall < quietUntil)) {
                notes.add(String.format(Locale.ROOT, "calib_route_model;maps=%.3f;route=%.3f;quiet", c.factor,
                        frozen.factor * SAFE_MARGIN));
            }
            quietUntil = Math.max(quietUntil, c.wall + TRIP_QUIET_MS);
            if (routeDrivenKm() < SPEED_START_KM) speedDecided = false;
            return;
        }
        double km = c.distanceM / 1000.0;
        if (!(km >= SPEED_FROM_KM) || !(routeSpeedKmh >= SPEED_MIN_KMH)) return;
        double[] fit = relationFit();
        double plain = frozen.factor, driven = routeDrivenKm();
        double target = fit != null && routeWhKm > 0 && known(routeWhKm) ? perKmFactor(fit, routeWhKm, routeSpeedKmh, plain)
                : Double.NaN;
        double use = c.batteryWh - (double) c.arrivalWh, rest = use - c.auxAssumedW * c.timeS / 3600.0;
        double q = target * SAFE_MARGIN / c.factor;
        String made = fit == null ? "not_ready"
                : c.mileage01km < 0 || c.batteryWh < 0 || Double.isNaN(c.auxAssumedW) || !(c.factor > 0) || Double.isNaN(routeWhKm)
                ? "no_reading"
                // Maps' use no more than the auxiliary power it was sent (a long descent): no traction to scale.
                : Double.isNaN(target) ? "no_load"
                : !(driven < SPEED_START_KM) ? "driven"
                // One whose re-pricing would show above Maps' own (SPEED_SEEN_WH) when the check compares, a few km on.
                : !(Math.abs(q - 1) >= TRIP_STEP) || !(rest * Math.max(0, km - SPEED_CHECK_KM) / km * Math.abs(q - 1) >= SPEED_SEEN_WH)
                ? "small"
                : "sent";
        notes.add(String.format(Locale.ROOT, "calib_speed;km=%.1f;kmh=%.1f;wh_km=%s;plain=%.3f;factor=%.3f;sent=%.3f;slope=%s"
                        + ";own_wh_km=%s;relation_routes=%d;made=%s", km, routeSpeedKmh, oneDecimal(routeWhKm), plain, target,
                target * SAFE_MARGIN, fit != null ? String.format(Locale.ROOT, "%.2f", fit[0]) : "none",
                oneDecimal(fit != null ? ownWhKm(fit) : Double.NaN), relationRoutes, made));
        if (!"sent".equals(made)) return;
        checkFirst = true;
        checkSpeed = true;
        tripMaps = TRIP_PENDING;
        speedState = TRIP_PENDING;
        checkSignature = c.signature;
        checkUseWh = use;
        checkMileage = c.mileage01km;
        checkWall = c.wall;
        checkRatio = q;
        checkRateWhKm = use / km;
        checkDistanceM = c.distanceM;
        checkRestWh = rest;
        // Maps' traction per km at the factor it had for the km driven until the check: its mean over the route ahead.
        checkTractionRateWhKm = rest / km;
        tripFactor = routeSpeedFactor = target;
        tripChangedKm = driven;
    }

    // The km driven since the route's start by the odometer; NaN while it is not known.
    private double routeDrivenKm() {
        if (routeStartMileage < 0 || last == null || last.mileage01km < routeStartMileage) return Double.NaN;
        return (last.mileage01km - routeStartMileage) / 10.0;
    }

    // From TRIP_FROM_KM into a route: the factor it follows from its own traction from TRIP_SKIP_KM against Maps' (see
    // TRIP_PRIOR_WH), at forecast c, relative to its start (the speed relation's factor when Maps took it). The next model
    // sent carries it. Each change waits for Maps' answer (checkTrip); after "ignores", and while quiet, nothing changes.
    // Not in a replay of the records: their tags hold what Maps had.
    private void adjustTrip(Forecast c) {
        if (seeding || !route || frozen == null || table || tripMaps == TRIP_PENDING || tripMaps == TRIP_IGNORES
                || c.wall < quietUntil || !(tripMapsTractionWh > 0)) return;
        double driven = routeDrivenKm();
        if (!(driven >= TRIP_FROM_KM)) return;
        double start = speedState == TRIP_FOLLOWS ? routeSpeedFactor : frozen.factor;
        double ratio = (tripActualTractionWh + TRIP_PRIOR_WH) / (start * tripMapsTractionWh + TRIP_PRIOR_WH);
        if (!known(ratio)) return;
        double plain = frozen.factor, now = Double.isNaN(tripFactor) ? plain : tripFactor;
        double low = TRIP_MIN_RATIO * Math.min(start, plain), high = TRIP_MAX_RATIO * Math.max(start, plain);
        double target = Math.max(low, Math.min(high, start * ratio));
        ratio = target / start;
        if (Math.abs(target / now - 1) < TRIP_STEP) return;
        if (!Double.isNaN(tripFactor) && driven - tripChangedKm < TRIP_STEP_KM) return;
        // Only a change whose re-pricing would show, from a forecast with what the check compares.
        if (c.table || c.mileage01km < 0 || c.batteryWh < 0 || Double.isNaN(c.auxAssumedW) || !(c.factor > 0)
                || !(routeKm > 0)) return;
        double use = c.batteryWh - (double) c.arrivalWh, rest = use - c.auxAssumedW * c.timeS / 3600.0;
        double q = target * SAFE_MARGIN / c.factor;
        if (!(rest * Math.abs(q - 1) >= TRIP_SEEN_WH)) return;
        checkFirst = tripMaps == TRIP_NONE;
        tripMaps = TRIP_PENDING;
        checkSignature = c.signature;
        checkUseWh = use;
        checkMileage = c.mileage01km;
        checkWall = c.wall;
        checkRatio = q;
        checkRateWhKm = routePredictedWh / routeKm;
        checkDistanceM = c.distanceM;
        checkRestWh = rest;
        checkTractionRateWhKm = c.factor * routeMapsTractionWh / routeKm;
        tripFactor = target;
        tripChangedKm = driven;
        notes.add(String.format(Locale.ROOT, "calib_trip;km=%.1f;actual_traction_wh=%.0f;maps_traction_wh=%.0f;start=%.3f"
                + ";ratio=%.3f;factor=%.3f;sent=%.3f", driven, tripActualTractionWh, start * tripMapsTractionWh, start, ratio,
                target, target * SAFE_MARGIN));
    }

    // While a change waits: at forecast c, whether Maps' remaining use jumped by it. True once decided.
    private boolean checkTrip(Forecast c) {
        boolean late = c.wall - checkWall > TRIP_CHECK_MS;
        // The new model went out (a route's model changes only by its factor, also when a load or temperature changes it
        // too) and settled before c, with the battery and the odometer known; no answer after TRIP_CHECK_MS.
        boolean ready = !late && !c.table && !c.signature.equals(checkSignature) && c.wall - c.signatureSince >= MODEL_SETTLE_MS
                && c.mileage01km >= checkMileage && checkMileage >= 0 && c.batteryWh >= 0 && !Double.isNaN(c.auxAssumedW);
        if (!ready && !late) return false;
        double step = Double.NaN, expected = Double.NaN, km = Double.NaN;
        boolean follows = false, sameRoute = false;
        if (ready) {
            double progress = (c.mileage01km - checkMileage) * 100.0, drop = checkDistanceM - (double) c.distanceM;
            sameRoute = Math.abs(drop - progress) <= Math.max(SEGMENT_SLACK_M, SEGMENT_SLACK_SHARE * progress);
            km = progress / 1000;
            // Maps' remaining traction: without re-pricing it fell by its traction per km for the km driven; re-priced, the
            // rest also moved by the change.
            double rest = c.batteryWh - (double) c.arrivalWh - c.auxAssumedW * c.timeS / 3600.0;
            double before = checkRestWh - checkTractionRateWhKm * km;
            step = rest - before;
            expected = before * (checkRatio - 1);
            follows = sameRoute && known(step) && known(expected) && Math.abs(expected) > 0
                    && step / expected >= (checkFirst ? TRIP_FIRST_SHARE : TRIP_LATER_SHARE);
        }
        // The route changed under the check (a re-route, a stop added): Maps' answer cannot be read. Going back
        // assumes Maps takes the model sent back as it takes any (the car's Maps re-priced each change within a forecast,
        // without a re-route; a Maps that read a model only when it re-plans would keep the change after the re-route,
        // as an older build did).
        boolean undecided = ready && !sameRoute;
        if (follows) {
            tripMaps = TRIP_FOLLOWS;
            tripTaken = tripFactor;
        } else {
            // Back to the factor Maps last took on this route (else its start's); Maps may still take a model late, so
            // nothing counts or changes for a while. Ignored: no other change this route; undecided: it may change again.
            tripFactor = tripTaken;
            quietUntil = c.wall + TRIP_QUIET_MS;
            tripMaps = !undecided ? TRIP_IGNORES : Double.isNaN(tripTaken) ? TRIP_NONE : TRIP_FOLLOWS;
        }
        if (checkSpeed) speedState = follows ? TRIP_FOLLOWS : TRIP_IGNORES;
        notes.add(String.format(Locale.ROOT,
                "calib_trip_maps;follows=%b;first=%b;step_wh=%.0f;expected_wh=%.0f;km=%.1f;ratio=%.3f;late=%b;same_route=%b"
                        + ";undecided=%b;speed=%b",
                follows, checkFirst, step, expected, km, checkRatio, late, sameRoute, undecided, checkSpeed));
        checkSpeed = false;
        return true;
    }

    private void stretch(Forecast p, Forecast c) {
        long dt = c.wall - p.wall;
        if (dt <= 0 || dt > MAX_SEGMENT_MS || p.batteryWh < 0 || c.batteryWh < 0 || p.wall < quietUntil
                || p.wall < seedQuietUntil) return;
        // The adjusted model for both forecasts, one model, sent well before the first.
        if (p.table || c.table || !p.signature.equals(c.signature) || p.signatureSince != c.signatureSince || p.signature.isEmpty()
                || p.signatureSince > p.wall - MODEL_SETTLE_MS) return;
        if (p.mileage01km < 0 || c.mileage01km < p.mileage01km) return;
        if (Double.isNaN(p.auxAssumedW) || Double.isNaN(c.auxAssumedW) || Double.isNaN(p.auxTrueW) || Double.isNaN(c.auxTrueW)) return;
        // The distance by speed must be whole (a missing speed would read as standing), and no charging in between.
        double moved = c.movedM - p.movedM;
        if (Double.isNaN(moved) || c.speedBreaks != p.speedBreaks || c.charging != p.charging) return;
        double progress = (c.mileage01km - p.mileage01km) * 100.0, drop = p.distanceM - (double) c.distanceM;
        if (Math.abs(drop - progress) > Math.max(SEGMENT_SLACK_M, SEGMENT_SLACK_SHARE * progress)) return;
        double predicted = (p.batteryWh - (double) p.arrivalWh) - (c.batteryWh - (double) c.arrivalWh);
        double actual = p.batteryWh - (double) c.batteryWh;
        if (predicted < -1000 || predicted > 5000 || actual < -1000 || actual > 5000) return;
        // Maps' remaining traction at each forecast: its remaining use less the auxiliary power it was sent over its remaining
        // time (a temperature change re-prices the whole rest of the route, not only this stretch).
        double mapsTraction = (predicted - p.auxAssumedW * p.timeS / 3600.0 + c.auxAssumedW * c.timeS / 3600.0) / p.factor;
        double actualTraction = actual - (p.auxTrueW + c.auxTrueW) / 2 * dt / 3600000.0;
        // Standing or creeping, by the speed readings (the odometer comes from a reading up to 10 s before each forecast and
        // ticks every 100 m, so a stretch right after the car stopped can show the last 250 m before the stop, and a 78 m creep
        // a tick): Maps' change (its price for the metres crept and its re-pricing) and the battery both count, as over a
        // whole trip. A battery that rose while standing is charging without a current reading: left out.
        if (moved < MIN_MOVED_M || progress < MIN_PROGRESS_M) {
            if (actual < 0) return;
            routeStanding++;
        } else {
            routeMovingWh += actual;
        }
        routeActualTractionWh += actualTraction;
        routeMapsTractionWh += mapsTraction;
        // The route's own comparison from TRIP_SKIP_KM by the odometer (the first km of a trip use more).
        if (routeStartMileage >= 0 && p.mileage01km - routeStartMileage >= TRIP_SKIP_KM * 10) {
            tripActualTractionWh += actualTraction;
            tripMapsTractionWh += mapsTraction;
        }
        routeActualWh += actual;
        routePredictedWh += predicted;
        routeKm += progress / 1000;
        routeStretches++;
    }

    // The distance by speed at a forecast: to the last reading, then at that reading's speed (none when unknown).
    private double movedAt(long wall) {
        if (last == null || Math.abs(wall - last.wall) > EXTRAPOLATE_MS) return Double.NaN;
        return movedM + (known(lastSpeedKmh) ? Math.max(0, lastSpeedKmh) / 3.6 * (wall - last.wall) / 1000.0 : 0);
    }

    // The factor and the speed relation (both relative to the table's traction).
    private void clearFactor() {
        actualTractionWh = mapsTractionWh = evidenceKm = 0;
        routes = 0;
        lastRouteRatio = Double.NaN;
        clearRelation();
    }

    private void clearRelation() {
        relationW = relationX = relationY = relationXX = relationXY = 0;
        relationRoutes = 0;
    }

    private double cellPower(Reading r) {
        if (r.currentRaw == UNKNOWN || r.vmaxMv == UNKNOWN || r.vminMv == UNKNOWN) return Double.NaN;
        if (r.currentRaw < MIN_CURRENT_RAW || r.currentRaw > MAX_CURRENT_RAW) return Double.NaN;
        if (r.vmaxMv < 2000 || r.vmaxMv > 5000 || r.vminMv < 2000 || r.vminMv > 5000) return Double.NaN;
        return (r.currentRaw - CURRENT_ZERO_RAW) * AMPS_PER_RAW * (r.vmaxMv + r.vminMv) / 2000.0;
    }

    private double packFactor() {
        if (packBmsWh < PACK_MIN_WH || !(packCellWh > 0)) return Double.NaN;
        double factor = packBmsWh / packCellWh;
        return factor >= MIN_PACK_FACTOR && factor <= MAX_PACK_FACTOR ? factor : Double.NaN;
    }

    private double knotWatts(int i, double pack) {
        double priorW = knotPrior(i, pack);
        // A mean above the plausible limit is not this car's auxiliary power: the prior alone.
        if (Double.isNaN(pack) || implausible(i, pack)) return priorW;
        return (pack * knotCellWs[i] + priorW * AUX_PRIOR_S) / (knotS[i] + AUX_PRIOR_S);
    }

    // A knot's prior: the other measured knots (between two, linear in temperature; beyond them, the nearest); with none, a
    // measured knot's own mean, else BYD's drain at temperature (and without a pack factor).
    private double knotPrior(int i, double pack) {
        if (Double.isNaN(pack)) return prior.auxKnot(i);
        int below = -1, above = -1;
        for (int j = i - 1; j >= 0 && below < 0; j--) if (measured(j, pack)) below = j;
        for (int j = i + 1; j < KNOTS && above < 0; j++) if (measured(j, pack)) above = j;
        // No other knot measured: a measured knot stands on its own (so it is not below the neighbours that take it), an
        // unmeasured one keeps BYD's value.
        if (below < 0 && above < 0) return measured(i, pack) ? measuredWatts(i, pack) : prior.auxKnot(i);
        if (below < 0) return measuredWatts(above, pack);
        if (above < 0) return measuredWatts(below, pack);
        double tb = BydModelParts.AUX_KNOTS_C[below], ta = BydModelParts.AUX_KNOTS_C[above], ti = BydModelParts.AUX_KNOTS_C[i];
        double wb = measuredWatts(below, pack);
        return wb + (measuredWatts(above, pack) - wb) * (ti - tb) / (ta - tb);
    }

    // A measured knot's own mean power (W), without its prior.
    private double measuredWatts(int j, double pack) {
        return pack * knotCellWs[j] / knotS[j];
    }

    // Enough standing time at the knot, and a mean that can be auxiliary power.
    private boolean measured(int j, double pack) {
        return knotS[j] >= AUX_LEARNED_S && measuredWatts(j, pack) <= PLAUSIBLE_AUX_W;
    }

    private boolean implausible(int j, double pack) {
        return knotS[j] > 0 && measuredWatts(j, pack) > PLAUSIBLE_AUX_W;
    }

    private boolean learned(int i, double pack) {
        return !Double.isNaN(pack) && measured(i, pack);
    }

    private double offWatts(double pack) {
        if (Double.isNaN(pack) || offS < AUX_LEARNED_S) return Double.NaN;
        double watts = pack * offCellWs / offS;
        return watts <= PLAUSIBLE_AUX_W ? watts : Double.NaN;
    }

    private double auxWattsLocked(double tempC, Boolean acOn) {
        if (noAux) return 0;
        double pack = packFactor();
        double off = offWatts(pack);
        if (Boolean.FALSE.equals(acOn) && !Double.isNaN(off)) return off;
        double[] weights = BydModelParts.knotWeights(tempC);
        double sum = 0;
        for (int i = 0; i < KNOTS; i++) sum += weights[i] * knotWatts(i, pack);
        return sum;
    }

    private double rawFactor() {
        return mapsTractionWh > 0 ? actualTractionWh / mapsTractionWh : Double.NaN;
    }

    private double factorLocked() {
        double raw = rawFactor();
        boolean wide = wide(raw);
        double prior = wide ? FACTOR_PRIOR_WIDE_WH : FACTOR_PRIOR_WH;
        double shrunk = Double.isNaN(raw) ? center : center + (raw - center) * mapsTractionWh / (mapsTractionWh + prior);
        double min = wide ? WIDE_MIN_FACTOR : Math.min(MIN_FACTOR, center), max = wide ? WIDE_MAX_FACTOR : Math.max(MAX_FACTOR, center);
        return Math.max(min, Math.min(max, shrunk));
    }

    // The wider bounds: a raw factor beyond the normal bounds from enough routes and traction energy, and the speed bands
    // (else the trip log) on its side; with neither, more traction energy.
    private boolean wide(double raw) {
        if (Double.isNaN(raw) || raw >= MIN_FACTOR && raw <= MAX_FACTOR) return false;
        if (routes < WIDE_MIN_ROUTES || mapsTractionWh < WIDE_MIN_WH) return false;
        double other = !Double.isNaN(speedRatio) ? speedRatio : tripLogRatio;
        if (Double.isNaN(other)) return mapsTractionWh >= WIDE_ALONE_WH;
        return raw > MAX_FACTOR ? other > AGREE_ABOVE : other < AGREE_BELOW;
    }

    // The source wide() used: the speed bands, else the trip log, else the traction energy alone; null when not wide.
    private String wideBy(double raw) {
        if (!wide(raw)) return null;
        return !Double.isNaN(speedRatio) ? "speed_bands" : !Double.isNaN(tripLogRatio) ? "trip_log" : "routes";
    }

    private String describeLocked() {
        double pack = packFactor();
        StringBuilder aux = new StringBuilder();
        for (int i = 0; i < KNOTS; i++) {
            if (i > 0) aux.append(',');
            aux.append(Math.round(knotWatts(i, pack))).append(learned(i, pack) ? "*" : "");
        }
        double off = offWatts(pack);
        double[] fit = relationFit();
        return String.format(Locale.ROOT, "pack=%s/%.0fWh;aux=%s;off=%s;factor=%.3f(raw=%s,maps_traction=%.0fWh,km=%.1f,routes=%d"
                        + ",center=%.3f,trip_log=%s,bands=%s,wide=%b,wide_by=%s);relation=%s",
                Double.isNaN(pack) ? "none" : String.format(Locale.ROOT, "%.1f", pack), packBmsWh, aux,
                Double.isNaN(off) ? "none" : String.valueOf(Math.round(off)), factorLocked(),
                mapsTractionWh > 0 ? String.format(Locale.ROOT, "%.3f", actualTractionWh / mapsTractionWh) : "none",
                mapsTractionWh, evidenceKm, routes, center, ratioText(tripLogRatio), ratioText(speedRatio), wide(rawFactor()),
                wideBy(rawFactor()) != null ? wideBy(rawFactor()) : "none",
                // The relation's slope, its routes' mean traction per km at factor 1 and the car's own on them, the routes
                // and their weight.
                String.format(Locale.ROOT, "%s(routes=%d,weight=%.0fWh)", fit == null ? "none"
                        : String.format(Locale.ROOT, "b=%.3f,mean_wh_km=%.1f,own_wh_km=%.1f", fit[0],
                        RELATION_PIVOT_WH_KM * Math.exp(fit[1]), ownWhKm(fit)), relationRoutes, relationW));
    }

    private static String ratioText(double ratio) {
        return Double.isNaN(ratio) ? "none" : String.format(Locale.ROOT, "%.3f", ratio);
    }

    private static String oneDecimal(double value) {
        return Double.isNaN(value) ? "none" : String.format(Locale.ROOT, "%.1f", value);
    }

    private static boolean known(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static double number(String[] v, int index) {
        double value = Double.parseDouble(v[index]);
        if (Double.isNaN(value) || Double.isInfinite(value)) throw new IllegalArgumentException("number");
        return value;
    }

    private static double nonNegative(String[] v, int index) {
        double value = number(v, index);
        if (value < 0) throw new IllegalArgumentException("negative");
        return value;
    }
}
