package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * The car's odometer and speed in km when the car itself is set to miles. The car gives a unit code for both: 1 is
 * metric and everything passes as it is. With another code (2: miles) the values are only known from one other app's
 * notes (the odometer in miles, one of the speeds still in km/h), so each is measured against GPS before it is used:
 * <ul>
 * <li>the odometer over {@link #WINDOW_M} m of GPS speed at {@link #MIN_WINDOW_KMH} km/h or more: about 0.62 of it is
 * miles, about 1 is km;</li>
 * <li>the speed in {@link #PAIRS} pairs at {@link #MIN_GPS_KMH} km/h or more, {@link #PAIRS_AGREE} of them alike.</li>
 * </ul>
 * Two results in a row alike decide. Until then the odometer is unknown (-1) and there is no speed. What was measured is
 * kept for that code over a restart, and is measured on: two in a row the other way change it.
 * <p>
 * Plain Java. The worker thread applies it, the report reads it.
 */
final class BydCarUnits {
    static final int METRIC = 1, MILES_CODE = 2, UNREAD = -1;
    static final double WINDOW_M = 3000, MIN_WINDOW_KMH = 20, MIN_GPS_KMH = 30, MAX_KMH = 282;
    static final int PAIRS = 10, PAIRS_AGREE = 8;
    private static final long MAX_GAP_MS = 30000;
    // Either side of 1/1.609 and of 1; a display speed reads up to a few percent over GPS, the odometer steps by 0.1.
    private static final double MILES_LOW = 0.52, MILES_HIGH = 0.74, KM_LOW = 0.85, KM_HIGH = 1.2;
    private static final double NONE = Double.NaN;

    /** From the car's speed to km/h with the unit codes it holds for: a speed read under other codes is not converted. */
    static final class Speed {
        final int speedCode, mileageCode;
        final double factor;

        Speed(int speedCode, int mileageCode, double factor) {
            this.speedCode = speedCode;
            this.mileageCode = mileageCode;
            this.factor = factor;
        }

        boolean metric() {
            return speedCode == METRIC && mileageCode == METRIC;
        }
    }

    /** One value's scale to km, for the code(s) it was measured with. */
    private static final class Scale {
        int key = UNREAD, nextKey = UNREAD;
        double factor = NONE, lastRatio = NONE, candidate = NONE;
        int results;

        /** True when the factor changed: by the second result in a row that says so. */
        boolean result(boolean miles) {
            double measured = miles ? MapsUnits.KM_PER_MILE : 1, before = candidate;
            results++;
            candidate = measured;
            if (measured == factor || measured != before) return false;
            factor = measured;
            return true;
        }

        /** Whether it holds for [code]; another code has to come twice in a row before what was measured is dropped. */
        boolean at(int code) {
            if (key == code) {
                nextKey = UNREAD;
                return true;
            }
            if (nextKey != code) {
                nextKey = code;
                return false;
            }
            start(code);
            return true;
        }

        void start(int newKey) {
            key = newKey;
            nextKey = UNREAD;
            factor = lastRatio = candidate = NONE;
            results = 0;
        }
    }

    private final Scale odometer = new Scale(), speed = new Scale();
    // The last codes read; the odometer's (kept over a restart) stands in for a failed read.
    private int mileageCode = UNREAD, speedCode = UNREAD;
    private Speed current = new Speed(UNREAD, UNREAD, NONE);
    /** The first code ever read was not metric: what was stored of the odometer before is as the car gives it. */
    private boolean storedAsGiven;
    // The GPS window: the reading before, and the sums since the window's start.
    private long lastAt;
    private int lastMileage = -1;
    private double lastGps = NONE, gpsM, rawSteps;
    private int milesPairs, kmPairs, pairs;

    /** [saved] as {@link #save} gave it, else null. */
    BydCarUnits(String saved) {
        try {
            if (saved == null) return;
            JSONObject state = new JSONObject(saved);
            load(odometer, state, "odometer");
            load(speed, state, "speed");
            mileageCode = state.optInt("code", UNREAD);
            storedAsGiven = state.optBoolean("stored_as_given", false);
        } catch (JSONException | RuntimeException error) {
            odometer.start(UNREAD);
            speed.start(UNREAD);
        }
    }

    private static void load(Scale scale, JSONObject state, String name) throws JSONException {
        JSONObject stored = state.optJSONObject(name);
        if (stored == null) return;
        scale.start(stored.getInt("code"));
        scale.factor = stored.getBoolean("miles") ? MapsUnits.KM_PER_MILE : 1;
    }

    synchronized String save() throws JSONException {
        JSONObject state = new JSONObject();
        put(state, "odometer", odometer);
        put(state, "speed", speed);
        if (mileageCode != UNREAD) state.put("code", mileageCode);
        if (storedAsGiven) state.put("stored_as_given", true);
        return state.toString();
    }

    private static void put(JSONObject state, String name, Scale scale) throws JSONException {
        if (!Double.isNaN(scale.factor)) state.put(name, new JSONObject().put("code", scale.key).put("miles", scale.factor != 1));
    }

    /** What {@link #apply} changed: nothing, something to save, or what the odometer stored so far stands for (to save too). */
    static final int UNCHANGED = 0, CHANGED = 1, ODOMETER_CHANGED = 2;

    /**
     * One reading, with its GPS speed: puts its odometer and speed in km ({@code mileageUnit} is then metric), or leaves
     * them unknown until measured. A metric car's reading is not touched.
     */
    synchronized int apply(BydEnergyReader.Sample s) {
        int readMileage = s.mileageUnit, readSpeed = s.speedUnit;
        int raw = s.mileage, changed = UNCHANGED;
        if (readMileage != UNREAD && readMileage != mileageCode) {
            if (mileageCode == UNREAD) storedAsGiven = readMileage != METRIC;
            mileageCode = readMileage;
            changed = CHANGED;
        }
        if (readSpeed != UNREAD) speedCode = readSpeed;
        if (mileageCode == METRIC || mileageCode == UNREAD) {
            // Set to km, or no code was ever read: as the car gives it.
            odometer.nextKey = UNREAD;
            clearWindow();
        } else if (readMileage != UNREAD ? !odometer.at(readMileage) : odometer.key != mileageCode) {
            clearWindow();
            s.mileage = -1;
        } else {
            double before = odometer.factor;
            if (window(s.elapsed, raw, s.gpsKmh)) {
                // The first result drops only what was stored in miles before any code was read.
                changed = Double.isNaN(before) && (odometer.factor == 1 || !storedAsGiven) ? CHANGED : ODOMETER_CHANGED;
                storedAsGiven = false;
            }
            if (Double.isNaN(odometer.factor)) {
                s.mileage = -1;
            } else {
                s.mileage = (int) Math.round(raw * odometer.factor);
                s.mileageUnit = METRIC;
            }
        }
        // The speed only with both codes just read.
        double factor = NONE;
        if (readSpeed == METRIC && readMileage == METRIC) {
            factor = 1;
            speed.nextKey = UNREAD;
        } else if (readSpeed != UNREAD && readMileage != UNREAD) {
            int measured = speed.key;
            if (speed.at(readSpeed * 100 + readMileage)) {
                if (measured != speed.key) pairs = milesPairs = kmPairs = 0;
                if (pair(s.speedRaw, s.gpsKmh) && changed == UNCHANGED) changed = CHANGED;
                factor = speed.factor;
                double kmh = s.speedRaw * factor;
                s.speedKmh = kmh >= 0 && kmh <= MAX_KMH ? kmh : Double.NaN;
            }
        }
        current = new Speed(readSpeed, readMileage, factor);
        return changed;
    }

    /** For a speed read between two readings: from the car's speed to km/h, 1 on a metric car, NaN while unknown. */
    synchronized Speed speed() {
        return current;
    }

    private void clearWindow() {
        lastAt = 0;
        gpsM = rawSteps = 0;
    }

    // The odometer against the GPS speed's distance, both over the same readings without a gap.
    private boolean window(long at, int raw, double gps) {
        long dt = at - lastAt;
        int step = raw - lastMileage;
        boolean follows = lastAt != 0 && dt > 0 && dt <= MAX_GAP_MS && !Double.isNaN(gps) && !Double.isNaN(lastGps)
                && step >= 0 && step * 100.0 <= MAX_KMH / 3.6 * dt / 1000 + 200;
        if (!follows) clearWindow();
        // Not standing or creeping, where the GPS speed is noise, nor where it reads 0 although the car drives.
        boolean counts = follows && gps >= MIN_WINDOW_KMH && lastGps >= MIN_WINDOW_KMH;
        double mean = (gps + lastGps) / 2;
        lastAt = raw > 0 && !Double.isNaN(gps) ? at : 0;
        lastMileage = raw;
        lastGps = gps;
        if (!counts) return false;
        gpsM += mean / 3.6 * dt / 1000;
        rawSteps += step;
        if (gpsM < WINDOW_M) return false;
        odometer.lastRatio = rawSteps * 100 / gpsM;
        gpsM = rawSteps = 0;
        int unit = unit(odometer.lastRatio);
        return unit != 0 && odometer.result(unit == MILES_CODE);
    }

    private boolean pair(double raw, double gps) {
        if (!(gps >= MIN_GPS_KMH) || !(raw >= 0)) return false;
        double ratio = raw / gps;
        int unit = unit(ratio);
        if (unit == MILES_CODE) milesPairs++;
        else if (unit == METRIC) kmPairs++;
        speed.lastRatio = ratio;
        if (++pairs < PAIRS) return false;
        int miles = milesPairs, km = kmPairs;
        pairs = milesPairs = kmPairs = 0;
        return Math.max(miles, km) >= PAIRS_AGREE && speed.result(miles > km);
    }

    private static int unit(double ratio) {
        return ratio >= MILES_LOW && ratio <= MILES_HIGH ? MILES_CODE : ratio >= KM_LOW && ratio <= KM_HIGH ? METRIC : 0;
    }

    synchronized JSONObject report() throws JSONException {
        return new JSONObject()
                .put("mileage_code", mileageCode)
                .put("speed_code", speedCode)
                .put("odometer", mileageCode == METRIC ? "metric" : text(odometer))
                .put("speed", speedCode == METRIC && mileageCode == METRIC ? "metric" : text(speed));
    }

    // "km" or "miles" as measured, the results and the last ratio to GPS.
    private static Object text(Scale scale) throws JSONException {
        return new JSONObject()
                .put("measured", Double.isNaN(scale.factor) ? JSONObject.NULL : scale.factor == 1 ? "km" : "miles")
                .put("results", scale.results)
                .put("last_ratio", Double.isNaN(scale.lastRatio) ? JSONObject.NULL : Math.round(scale.lastRatio * 1000) / 1000.0);
    }

    synchronized String describe() {
        return "mileage code " + mileageCode + ", speed code " + speedCode + ", odometer "
                + (mileageCode == METRIC ? "metric" : factorText(odometer)) + ", speed "
                + (speedCode == METRIC && mileageCode == METRIC ? "metric" : factorText(speed));
    }

    private static String factorText(Scale scale) {
        return Double.isNaN(scale.factor) ? "not measured yet" : scale.factor == 1 ? "km" : "miles";
    }
}
