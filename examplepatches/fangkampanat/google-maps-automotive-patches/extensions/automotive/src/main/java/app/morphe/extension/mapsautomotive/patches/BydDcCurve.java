package app.morphe.extension.mapsautomotive.patches;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * DC charging curves for Maps from this car's fast-charging power (BydDcCharging): the power the battery takes at each
 * SOC is a shape times the car's peak, so Maps' server times a charging stop for this car whatever BYD's table holds
 * (DiLink 5 sends none, the 81_* tables none above 11 kW, the others one table's curves for several models).
 * <p>
 * The peak is the charger-side figure owners know (the car's "max DC kW"). The battery gets {@link #BATTERY_SHARE} of
 * it: what the BMS energy rises by against the charger's figure. A shape gives the share of the peak at each SOC: the
 * table's own DC curve where it has one ({@link Shape#fromSegments}), else {@link #GENERIC}. With learned powers (Auto),
 * a 5% band this car charged through takes its learned power, and any other band the nearest learned band's power
 * moved along the shape ({@link #batteryWatts}).
 * <p>
 * {@link Learner} finds DC sessions in the 10 s readings: standing, the BMS energy rising by {@link Learner#DC_MIN_W} or
 * more over {@link Learner#WINDOW_MS}, for {@link Learner#MIN_SESSION_MS} or more; each session's mean power per 5% band
 * from steady windows ({@link Learner#STEADY_RATIO}). A band's learned power is the harmonic mean (time, not power,
 * averaged) over the last {@link Learner#KEEP_SESSIONS} sessions that charged fast ({@link Learner#FAST_SESSION_SHARE}
 * of the fastest one's peak): the Dolphin's charges start at about 68 kW and fall to 30–45 kW as the pack heats, so the
 * best of each band across sessions would join the fast starts into a curve no charge followed, and a slow charger's
 * session would pull the bands down.
 * <p>
 * Plain Java without Android APIs, so the JVM probe runs this code.
 */
final class BydDcCurve {
    /** The battery's share of the charger's power (the #21 photo: 60.9 kWh from the charger for 59% of 87.7 kWh, 0.85). */
    static final double BATTERY_SHARE = 0.9;
    /**
     * The generic shape (share of the peak by SOC), for a table without a DC curve and DiLink 5: BYD's tables' form (flat
     * to 70%, then about 0.35–0.5 of that to full), set so a Sealion 7's charge comes out as it was (228 kW peak, about
     * 145 kW at 70% and 100 kW at 80%, 21–80% in 22.4 min; the curves give 22).
     */
    static final Shape GENERIC = new Shape("generic", new double[]{0, 10, 20, 50, 60, 70, 80, 90, 100},
            new double[]{0.50, 0.68, 0.77, 0.77, 0.70, 0.61, 0.41, 0.27, 0.14});
    /** AC chargers, for a model that has no AC curve of its own (the fallback model). */
    static final int[] AC_CHARGERS_W = {3300, 7000, 11000};
    /** DC chargers below the peak; the peak itself and {@link #TOP_CHARGER_W} follow. */
    static final int[] DC_CHARGERS_W = {30000, 40000, 50000, 60000, 80000, 100000, 120000, 150000, 180000, 250000};
    static final int TOP_CHARGER_W = 350000;
    /** The points of each curve, by SOC from full down. */
    private static final int[] POINT_SOCS = {100, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0};
    /** A peak outside this range is not used (kW, charger side). */
    static final int MIN_PEAK_KW = 20, MAX_PEAK_KW = 400;
    /** Where a learned band may set the peak: SOC 10–70% with a shape of at least this share. */
    private static final double PEAK_FROM_SHAPE = 0.6;
    private static final int PEAK_BANDS_FROM = 2, PEAK_BANDS_TO = 14;
    static final int BANDS = 20, BAND_PERCENT = 5;
    // ChargingCurves {1 ChargingCurveAtPower}; ChargingCurveAtPower {1 charger power (W), 2 TimeToFullBattery
    // {1 energy_to_full_wh, 2 time_to_full_secs}}.
    private static final int CURVE_AT_POWER = 1, CHARGER_POWER = 1, TIME_TO_FULL = 2, ENERGY_TO_FULL = 1, TIME_TO_FULL_SECS = 2;

    private BydDcCurve() {
    }

    /** A share of the peak by SOC (0–100), linear between points; a repeated SOC is a step. */
    static final class Shape {
        final String name;
        private final double[] socs, shares;

        Shape(String name, double[] socs, double[] shares) {
            if (socs.length < 2 || socs.length != shares.length) throw new IllegalArgumentException("shape points");
            for (int i = 0; i < socs.length; i++) {
                if (!(shares[i] > 0 && shares[i] <= 1) || i > 0 && socs[i] < socs[i - 1]) throw new IllegalArgumentException("shape " + i);
            }
            this.name = name;
            this.socs = socs.clone();
            this.shares = shares.clone();
        }

        /** The share at {@code soc}: the end values outside the points. */
        double at(double soc) {
            if (soc <= socs[0]) return shares[0];
            for (int i = 1; i < socs.length; i++) {
                if (soc <= socs[i]) {
                    double span = socs[i] - socs[i - 1];
                    return span <= 0 ? shares[i] : shares[i - 1] + (shares[i] - shares[i - 1]) * (soc - socs[i - 1]) / span;
                }
            }
            return shares[shares.length - 1];
        }

        /**
         * A step shape from a table's DC curve: {@code segments} of {from SOC, to SOC, watts}, rising and touching, each
         * as a share of the highest. Null when they are not usable (none, a gap, no power).
         */
        static Shape fromSegments(String name, List<double[]> segments) {
            if (segments.isEmpty()) return null;
            double max = 0;
            for (double[] s : segments) max = Math.max(max, s[2]);
            if (!(max > 0)) return null;
            double[] socs = new double[segments.size() * 2], shares = new double[segments.size() * 2];
            for (int i = 0; i < segments.size(); i++) {
                double[] s = segments.get(i);
                if (!(s[1] > s[0]) || !(s[2] > 0) || i > 0 && Math.abs(s[0] - segments.get(i - 1)[1]) > 0.5) return null;
                socs[2 * i] = s[0];
                socs[2 * i + 1] = s[1];
                shares[2 * i] = shares[2 * i + 1] = s[2] / max;
            }
            return new Shape(name, socs, shares);
        }

        @Override
        public String toString() {
            StringBuilder text = new StringBuilder(name).append(':');
            for (int i = 0; i < socs.length; i++) {
                if (i > 0) text.append(',');
                text.append(String.format(Locale.ROOT, "%.0f=%.2f", socs[i], shares[i]));
            }
            return text.toString();
        }
    }

    /** What the curves are built from: the peak (W, charger side), where it came from, the learned band powers or null. */
    static final class Plan {
        static final String SET = "set", LEARNED = "learned";
        final int peakW;
        final String source;
        /** Battery-side W per 5% band (0 = none), or null when the owner set the peak. */
        final int[] learnedW;

        Plan(int peakW, String source, int[] learnedW) {
            this.peakW = peakW;
            this.source = source;
            this.learnedW = learnedW == null ? null : learnedW.clone();
        }
    }

    /**
     * The charging curves for a car of {@code capacityWh}: a ChargingCurveAtPower per charger power (the AC ones when
     * {@code withAc}; the DC ones below the peak, the peak, {@link #TOP_CHARGER_W}), each going to full as Maps reads
     * them (energy_to_full_wh and time_to_full_secs rising from (0, 0)), the battery's power at each SOC the lower of
     * the charger's share and the car's ({@link #batteryWatts}).
     */
    static List<byte[]> curves(Shape shape, Plan plan, int capacityWh, boolean withAc) {
        if (capacityWh < 5000 || plan.peakW < MIN_PEAK_KW * 1000 || plan.peakW > MAX_PEAK_KW * 1000) {
            throw new IllegalArgumentException("capacity " + capacityWh + " peak " + plan.peakW);
        }
        List<Integer> chargers = new ArrayList<>();
        if (withAc) for (int w : AC_CHARGERS_W) chargers.add(w);
        for (int w : DC_CHARGERS_W) if (w < plan.peakW) chargers.add(w);
        chargers.add(plan.peakW);
        if (plan.peakW < TOP_CHARGER_W) chargers.add(TOP_CHARGER_W);
        List<byte[]> curves = new ArrayList<>();
        for (int charger : chargers) curves.add(curve(shape, plan, capacityWh, charger));
        return curves;
    }

    /** {@link #curves} as a ChargingCurves message. */
    static byte[] message(List<byte[]> curves) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] curve : curves) writeMessage(out, CURVE_AT_POWER, curve);
        return out.toByteArray();
    }

    /**
     * The battery's power (W) at {@code soc} from a charger of {@code chargerW}, at least 1 kW: the car's (the learned
     * band's, else the nearest learned band's moved along the shape, else the shape times the peak) capped at the
     * charger's share.
     */
    static double batteryWatts(Shape shape, Plan plan, double soc, int chargerW) {
        double car = shape.at(soc) * plan.peakW * BATTERY_SHARE;
        if (plan.learnedW != null) {
            int band = Math.min(BANDS - 1, Math.max(0, (int) (soc / BAND_PERCENT)));
            int nearest = -1;
            for (int distance = 0; distance < BANDS && nearest < 0; distance++) {
                if (band - distance >= 0 && plan.learnedW[band - distance] > 0) nearest = band - distance;
                else if (band + distance < BANDS && plan.learnedW[band + distance] > 0) nearest = band + distance;
            }
            if (nearest == band) car = plan.learnedW[band];
            else if (nearest >= 0) car = plan.learnedW[nearest] * shape.at(soc) / shape.at(nearest * BAND_PERCENT + BAND_PERCENT / 2.0);
        }
        return Math.max(1000, Math.min(chargerW * BATTERY_SHARE, car));
    }

    private static byte[] curve(Shape shape, Plan plan, int capacityWh, int chargerW) {
        // Seconds from each whole percent to full, 1% at a time at the power of its middle.
        double[] toFull = new double[101];
        for (int soc = 99; soc >= 0; soc--) {
            toFull[soc] = toFull[soc + 1] + capacityWh / 100.0 * 3600 / batteryWatts(shape, plan, soc + 0.5, chargerW);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeVarintField(out, CHARGER_POWER, chargerW);
        for (int soc : POINT_SOCS) {
            ByteArrayOutputStream point = new ByteArrayOutputStream();
            int energy = (int) Math.round(capacityWh * (100 - soc) / 100.0), seconds = (int) Math.round(toFull[soc]);
            // Proto3 leaves zero out, as DiCarServer's builders do.
            if (energy != 0) writeVarintField(point, ENERGY_TO_FULL, energy);
            if (seconds != 0) writeVarintField(point, TIME_TO_FULL_SECS, seconds);
            writeMessage(out, TIME_TO_FULL, point.toByteArray());
        }
        return out.toByteArray();
    }

    /**
     * The peak (W, charger side) the learned bands give through the shape: the highest band power ÷ (its share ×
     * {@link #BATTERY_SHARE}) among SOC 10–70% bands whose share is at least {@link #PEAK_FROM_SHAPE}; 0 without one.
     */
    static int learnedPeakW(Shape shape, int[] learnedW) {
        double best = 0;
        for (int band = PEAK_BANDS_FROM; band < PEAK_BANDS_TO; band++) {
            if (learnedW[band] <= 0) continue;
            double share = shape.at(band * BAND_PERCENT + BAND_PERCENT / 2.0);
            if (share >= PEAK_FROM_SHAPE) best = Math.max(best, learnedW[band] / (share * BATTERY_SHARE));
        }
        return (int) Math.round(best / 1000) * 1000;
    }

    /**
     * DC sessions from the 10 s readings and the best mean battery power per 5% band across them. Not thread-safe: the
     * caller holds one lock.
     */
    static final class Learner {
        /** Battery-side power that counts as DC charging (above any AC charger of a BYD car). */
        static final int DC_MIN_W = 22000;
        /** The power is the BMS energy's rise over at least this long (BMS steps are 100 Wh). */
        static final long WINDOW_MS = 120_000;
        /** More than this between readings (two missed), or this long below {@link #DC_MIN_W}, ends a session. */
        static final long MAX_GAP_MS = 35_000, END_BELOW_MS = 120_000;
        /** A session counts from this long at DC power (its first window included), a band from this many windows. */
        static final long MIN_SESSION_MS = 5 * 60_000;
        static final int MIN_BAND_WINDOWS = 3;
        /**
         * A window counts toward a band only up to this power (the highest peak's battery share), and when its halves
         * differ by at most this ratio: a jump in the BMS energy, or the ramp at a charge's start, is left out.
         */
        static final double MAX_WINDOW_W = MAX_PEAK_KW * 1000.0 * BATTERY_SHARE, STEADY_RATIO = 1.5;

        /** The sessions kept, and the share of the fastest kept session's peak a session needs for the bands. */
        static final int KEEP_SESSIONS = 12;
        static final double FAST_SESSION_SHARE = 0.6;

        /** Learned battery-side W per 5% band (0 = none), from {@link #kept}. */
        final int[] bandW = new int[BANDS];
        /** Sessions counted, all time. */
        int sessions;
        /** The last counted session: its last DC reading (wall ms), peak window (W), first and last SOC; lastWall 0 for none. */
        long lastWall;
        int lastPeakW;
        double lastFromSoc, lastToSoc;

        // The readings of the last WINDOW_MS and more: {elapsed, energy Wh, SOC ×100}.
        private final ArrayDeque<long[]> window = new ArrayDeque<>();
        // The open session.
        private long dcMs, belowMs, prevElapsed = -1, endWall;
        private int sessionPeakW;
        private double fromSoc = Double.NaN, toSoc;
        private final double[] sum = new double[BANDS];
        private final int[] count = new int[BANDS];
        // The last KEEP_SESSIONS counted sessions, oldest first: each its mean W per band (0 = none), then its peak.
        private final ArrayDeque<int[]> kept = new ArrayDeque<>();

        /**
         * One reading. [standing]: no speed above 1 km/h and no odometer step. Returns true when a session was counted
         * (the caller saves {@link #save}).
         */
        boolean observe(long wall, long elapsed, int energyWh, double soc, boolean standing) {
            boolean gap = prevElapsed >= 0 && (elapsed < prevElapsed || elapsed - prevElapsed > MAX_GAP_MS);
            if (!standing || energyWh < 0 || Double.isNaN(soc) || gap) {
                boolean counted = close();
                window.clear();
                prevElapsed = -1;
                if (standing && energyWh >= 0 && !Double.isNaN(soc)) add(elapsed, energyWh, soc);
                return counted;
            }
            long step = prevElapsed >= 0 ? elapsed - prevElapsed : 0;
            add(elapsed, energyWh, soc);
            while (window.size() > 2) {
                long[] second = secondOf(window);
                if (elapsed - second[0] >= WINDOW_MS) window.pollFirst();
                else break;
            }
            long[] first = window.peekFirst();
            long span = elapsed - first[0];
            if (span < WINDOW_MS) return false;
            double watts = (energyWh - first[1]) * 3_600_000.0 / span;
            if (watts >= DC_MIN_W) {
                belowMs = 0;
                // The first DC window's whole span, then each step.
                dcMs += Double.isNaN(fromSoc) ? span : step;
                if (Double.isNaN(fromSoc)) fromSoc = first[2] / 100.0;
                toSoc = soc;
                endWall = wall;
                if (watts <= MAX_WINDOW_W && steady(first, elapsed, energyWh)) {
                    sessionPeakW = Math.max(sessionPeakW, (int) Math.round(watts));
                    double mid = (first[2] / 100.0 + soc) / 2;
                    int band = Math.min(BANDS - 1, Math.max(0, (int) (mid / BAND_PERCENT)));
                    sum[band] += watts;
                    count[band]++;
                }
                return false;
            }
            if (!Double.isNaN(fromSoc) && (belowMs += step) >= END_BELOW_MS) return close();
            return false;
        }

        /**
         * Whether both halves of the window, split at the reading nearest its middle, charged at DC power, the faster
         * at most {@link #STEADY_RATIO} times the slower.
         */
        private boolean steady(long[] first, long elapsed, int energyWh) {
            long middle = (first[0] + elapsed) / 2;
            long[] split = null;
            for (long[] reading : window) {
                if (split == null || Math.abs(reading[0] - middle) < Math.abs(split[0] - middle)) split = reading;
            }
            if (split == null || split[0] <= first[0] || split[0] >= elapsed) return false;
            double early = (split[1] - first[1]) * 3_600_000.0 / (split[0] - first[0]);
            double late = (energyWh - split[1]) * 3_600_000.0 / (elapsed - split[0]);
            return early >= DC_MIN_W && late >= DC_MIN_W && Math.max(early, late) <= STEADY_RATIO * Math.min(early, late);
        }

        private void add(long elapsed, int energyWh, double soc) {
            window.addLast(new long[]{elapsed, energyWh, Math.round(soc * 100)});
            prevElapsed = elapsed;
        }

        private static long[] secondOf(ArrayDeque<long[]> deque) {
            Iterator<long[]> it = deque.iterator();
            it.next();
            return it.next();
        }

        /** Ends the open session; counts it (true) when it lasted {@link #MIN_SESSION_MS} at DC power. */
        private boolean close() {
            boolean counted = false;
            if (!Double.isNaN(fromSoc) && dcMs >= MIN_SESSION_MS) {
                int[] session = new int[BANDS + 1];
                for (int band = 0; band < BANDS; band++) {
                    if (count[band] >= MIN_BAND_WINDOWS) session[band] = (int) Math.round(sum[band] / count[band]);
                }
                session[BANDS] = sessionPeakW;
                keep(session);
                sessions++;
                lastWall = endWall;
                lastPeakW = sessionPeakW;
                lastFromSoc = fromSoc;
                lastToSoc = toSoc;
                counted = true;
            }
            dcMs = belowMs = 0;
            sessionPeakW = 0;
            fromSoc = Double.NaN;
            Arrays.fill(sum, 0);
            Arrays.fill(count, 0);
            return counted;
        }

        // Adds a session (dropping the oldest past KEEP_SESSIONS) and works the bands out again.
        private void keep(int[] session) {
            kept.addLast(session);
            while (kept.size() > KEEP_SESSIONS) kept.pollFirst();
            int fastest = 0;
            for (int[] s : kept) fastest = Math.max(fastest, s[BANDS]);
            for (int band = 0; band < BANDS; band++) {
                double inverse = 0;
                int n = 0;
                for (int[] s : kept) {
                    if (s[band] > 0 && s[BANDS] >= FAST_SESSION_SHARE * fastest) {
                        inverse += 1.0 / s[band];
                        n++;
                    }
                }
                bandW[band] = n == 0 ? 0 : (int) Math.round(n / inverse);
            }
        }

        /** The sessions kept, and those fast enough for the bands. */
        int keptSessions() {
            return kept.size();
        }

        int fastSessions() {
            int fastest = 0, fast = 0;
            for (int[] s : kept) fastest = Math.max(fastest, s[BANDS]);
            for (int[] s : kept) if (s[BANDS] >= FAST_SESSION_SHARE * fastest) fast++;
            return fast;
        }

        /** The highest learned band power (W, battery side); 0 before a session. */
        int bestBandW() {
            int best = 0;
            for (int watts : bandW) best = Math.max(best, watts);
            return best;
        }

        /** Whether a session is open (DC power seen and not ended). */
        boolean charging() {
            return !Double.isNaN(fromSoc);
        }

        /** "v1;sessions;lastWall;lastPeakW;lastFrom;lastTo" then ";b0,…,b19,peak" per kept session, oldest first. */
        String save() {
            StringBuilder text = new StringBuilder("v1;").append(sessions).append(';').append(lastWall).append(';')
                    .append(lastPeakW).append(';').append(String.format(Locale.ROOT, "%.1f;%.1f", lastFromSoc, lastToSoc));
            for (int[] session : kept) {
                text.append(';');
                for (int i = 0; i <= BANDS; i++) text.append(i == 0 ? "" : ",").append(session[i]);
            }
            return text.toString();
        }

        /**
         * Restores {@link #save}'s text, a value outside 0–{@link #MAX_WINDOW_W} brought inside it; anything else leaves
         * nothing learned and returns false.
         */
        boolean load(String text) {
            try {
                String[] parts = text.split(";");
                if (parts.length < 6 || parts.length > 6 + KEEP_SESSIONS || !"v1".equals(parts[0])) return false;
                List<int[]> read = new ArrayList<>();
                for (int p = 6; p < parts.length; p++) {
                    String[] values = parts[p].split(",");
                    if (values.length != BANDS + 1) return false;
                    int[] session = new int[BANDS + 1];
                    for (int i = 0; i <= BANDS; i++) session[i] = (int) Math.max(0, Math.min(MAX_WINDOW_W, Integer.parseInt(values[i])));
                    read.add(session);
                }
                int counted = Integer.parseInt(parts[1]);
                if (counted < read.size()) return false;
                long wall = Long.parseLong(parts[2]);
                int peak = Integer.parseInt(parts[3]);
                double from = Double.parseDouble(parts[4]), to = Double.parseDouble(parts[5]);
                kept.clear();
                Arrays.fill(bandW, 0);
                for (int[] session : read) keep(session);
                sessions = counted;
                lastWall = wall;
                lastPeakW = peak;
                lastFromSoc = from;
                lastToSoc = to;
                return true;
            } catch (RuntimeException error) {
                return false;
            }
        }
    }

    private static void writeMessage(ByteArrayOutputStream out, int number, byte[] message) {
        writeVarint(out, ((long) number << 3) | 2);
        writeVarint(out, message.length);
        out.write(message, 0, message.length);
    }

    private static void writeVarintField(ByteArrayOutputStream out, int number, int value) {
        writeVarint(out, (long) number << 3);
        writeVarint(out, value);
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7FL) != 0) {
            out.write((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        out.write((int) value);
    }
}
