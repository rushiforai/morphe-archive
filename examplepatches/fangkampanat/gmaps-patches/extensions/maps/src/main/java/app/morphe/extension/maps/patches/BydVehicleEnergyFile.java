package app.morphe.extension.maps.patches;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

/**
 * One energy-model file of BYD's DiCarServer (com.byd.car.server) and the car model for Maps built from it.
 * <p>
 * Copied from Maps Car (fank-morphe-maps-automotive-patches 0.3.2-dev.4, ec3134e) without its learning and this car's own
 * DC curves; for the same car and factor both send the same bytes. Fix the reading of BYD's files there first.
 * <p>
 * DiCarServer carries Google's energy_model.proto, whose field numbers are those of the car model Maps takes from
 * Android Auto, and one data file per car size: Java-serialized VEMBinaryData objects holding protobuf parts. This
 * class sets the car's mass, energy, capacity and outside temperature, scales the charging-curve and regeneration
 * energy levels to that capacity and picks the temperature-dependent parts, as DiCarServer does. It differs in four
 * ways: the file is picked by its own capacity ({@link #chooseTable}), a road load in km/h units is used in m/s
 * ({@link #KMH_DRAG_BELOW}), the drain at time between two temperatures is interpolated ({@link #drainSelection}), and
 * charging curves go to full as Google's fields read ({@link #toFull}). A table without a DC curve also sends 420_1's
 * ({@link #borrowDcCurves}).
 * <p>
 * Read only, nothing of BYD's is bundled. The file is deserialized with a class allowlist; every part must be
 * well-formed protobuf and the drivetrain losses must show zero loss at zero power ({@link #checkedLosses}). Plain Java
 * without Android APIs, so a JVM test runs this code.
 */
final class BydVehicleEnergyFile {
    private static final String BYD_CLASS = "com.byd.car.VEMBinaryData";
    private static final Set<String> ALLOWED_CLASSES = new HashSet<>(Arrays.asList(
            "java.util.HashMap", "java.util.ArrayList", "java.lang.Integer", "java.lang.Number", "[B"));
    private static final int MAX_FILE_BYTES = 1 << 20;
    private static final int MIN_KEY_C = -60, MAX_KEY_C = 80;
    /** The BYD SDK has no battery-temperature getter; DiCarServer's files key battery losses at 25 °C. */
    static final int BATTERY_TEMP_C = 25;
    private static final float STANDARD_AIR_DENSITY = 1.225f;
    // Protobuf wire types.
    private static final int VARINT = 0, FIXED64 = 1, LENGTH_DELIMITED = 2, FIXED32 = 5;
    // VehicleEnergyModel fields.
    private static final int VEHICLE_INFO = 1, ROAD_LOAD = 2, DRIVETRAIN_LOSSES = 3, MAX_REGEN_POWER = 4,
            BATTERY_LOSSES = 5, DRAIN_AT_TIME = 6, DRAIN_AT_TEMP = 7, CHARGING_CURVES = 8;
    // VehicleInfo fields; the int ones are IntWithUncertainty {1 mean}, the float ones plain floats.
    private static final int MASS = 2, BATTERY_LEVEL = 3, BATTERY_CAPACITY = 4, AIR_DENSITY = 6,
            EXTERNAL_TEMP = 7, PEAK_MOTOR_POWER = 9, MAX_CHARGING_RATE = 10;
    private static final Set<Integer> SET_VEHICLE_FIELDS = new HashSet<>(Arrays.asList(
            MASS, BATTERY_LEVEL, BATTERY_CAPACITY, AIR_DENSITY, EXTERNAL_TEMP, PEAK_MOTOR_POWER, MAX_CHARGING_RATE));
    // MaxRegenPower {1 RegenerationRateAtEnergyLevel {1 energy_level_wh}}; ChargingCurves {1 ChargingCurveAtPower,
    // 2 ChargingCurvesAtTemperature {2 ChargingCurveAtPower}}; ChargingCurveAtPower {1 charger power (W),
    // 2 TimeToFullBattery {1 energy_to_full_wh, 2 time_to_full_secs}}.
    private static final int REGEN_AT_ENERGY = 1, ENERGY_LEVEL = 1, CURVE_AT_POWER = 1, CURVES_AT_TEMP = 2,
            TEMP_CURVE_AT_POWER = 2, CHARGER_POWER = 1, TIME_TO_FULL = 2, ENERGY_TO_FULL = 1, TIME_TO_FULL_SECS = 2;
    /**
     * A charging curve above this charger power is a DC one. Every 81_* table stops at 11 kW AC (DiCarServer 3.4.0 and
     * 2.1.0), so Maps' server timed every charging stop of a car on 81_1 at 11 kW (an owner's report).
     */
    private static final int MAX_AC_POWER_W = 22000;
    /**
     * The table a table without a DC curve takes its DC curves from ({@link #borrowDcCurves}): 420_1, the Dolphin's
     * (100 kW), read from the same DiCarServer. Its curve is the one tested on the Dolphin.
     */
    static final String DC_CURVE_TABLE = "420_1.bin";
    // DrivetrainLosses {7 LossesAtSpeed {1 speed (float), 2 LossAtPower {1 power_watts (sint32), 2 losses_watts
    // (IntWithUncertainty)}}}.
    private static final int LOSSES_AT_SPEED = 7, LOSS_SPEED = 1, LOSS_AT_POWER = 2, LOSS_POWER = 1, LOSS_VALUE = 2;
    // DrainAtTime {1 relative_time_sec, 3 drain_watts}; the watts are IntWithUncertainty {1 mean (int32),
    // 2 standard_deviation (float)}.
    private static final int DRAIN_SECONDS = 1, DRAIN_WATTS = 3, MEAN = 1, DEVIATION = 2;
    // The tables used, each with a fallback name (81_1 and 81_1750_1 are the same file in 3.4.0). Not used: 215_1, 251_1
    // and 425_1 (small cars, drag in km/h units); 81_1620_1 (51,136 Wh), which would split from 420_1 at 48.1 kWh, the
    // Dolphin's own capacity; default.bin with its placeholder capacity; the other variants of 81 and 128. In DiCarServer
    // 3.4.0 (BYD firmware 20260610) they hold 45,120, 64,870 and 74,880 Wh. In 2.1.0 (20260801) 81_1 is a new table
    // (60,900 Wh, 1,694 kg, drag in km/h units) and 81_1750_1, 425_1 and the other 81 variants are gone, so the choice
    // reads each file's own capacity.
    static final String[][] TABLES = {{"420_1"}, {"81_1", "81_1750_1"}, {"128_2", "128_3"}};
    /**
     * A drag C below this (N/(m/s)²) is taken as stored in km/h units: B is used ×3.6 and C ×3.6². The tables in m/s have
     * 0.44–0.51; 215_1, 251_1, 425_1 and 2.1.0's 81_1 have 0.037–0.039 (×3.6², 0.48–0.50). Read as m/s, 2.1.0's 81_1
     * predicted 7.6–8.0 kWh/100 km at 60 to 100 km/h, about the same at every speed; an Atto 3 on it used 2.4× that on the
     * highway and 1.05× in town (one owner's report). Converted it predicts 12.1 at 60 and 19.4 at 100 km/h.
     */
    static final float KMH_DRAG_BELOW = 0.15f;

    final String name, sha256;
    /** From the file's vehicle info: its mass and capacity (energy levels scale from it), air density, temperature. */
    final int fileMassKg, fileCapacityWh;
    final float airDensity, fileExternalTemp;
    /** Road load A, B, C (N, N/(m/s), N/(m/s)²), converted when stored in km/h units ({@link #roadLoadKmh}). */
    final float roadA, roadB, roadC;
    /**
     * Whether the file stores B and C in km/h units ({@link #KMH_DRAG_BELOW}). The road load is then converted once at
     * read.
     */
    final boolean roadLoadKmh;
    /** Whether the drivetrain losses were stored in transposed order and are used put back ({@link #checkedLosses}). */
    final boolean lossesReordered;
    private final byte[] vehicleInfo, roadLoad, drivetrainLosses, chargingCurves;
    private final TreeMap<Integer, byte[]> maxRegen, batteryLosses;
    private final TreeMap<Integer, List<byte[]>> drainAtTime;
    private final List<byte[]> drainAtTemp;
    /** Whether the table has a charging curve above {@link #MAX_AC_POWER_W}. */
    private final boolean ownDcCurve;
    /** Whether its curves are top-level ones only, at least one, like every table read so far (no per-temperature set). */
    private final boolean topLevelCurvesOnly;
    // DC curves taken from another table ({@link #borrowDcCurves}): its ChargingCurveAtPower messages as stored, its
    // capacity and table name; none until then.
    private List<byte[]> borrowedDcCurves = Collections.emptyList();
    private int borrowedDcCapacityWh;
    private String borrowedDcTable;

    /**
     * The table for a car of {@code capacityWh} among tables of {@code capacitiesWh} (not empty): the nearest, on a tie
     * the smaller. {@code stored} (an index, -1 for none) stays unless the nearest is nearer by more than twice the
     * margin, that is unless the capacity is more than the margin past the midpoint between them: a car's capacity
     * estimate moves from start to start. The margin is {@code marginWh}, at most a quarter of the two tables' gap, so a car beyond the other table always moves.
     */
    static int chooseTable(int[] capacitiesWh, int stored, int capacityWh, int marginWh) {
        int nearest = 0;
        for (int i = 1; i < capacitiesWh.length; i++) {
            long distance = Math.abs((long) capacitiesWh[i] - capacityWh), best = Math.abs((long) capacitiesWh[nearest] - capacityWh);
            if (distance < best || distance == best && capacitiesWh[i] < capacitiesWh[nearest]) nearest = i;
        }
        if (stored < 0 || stored >= capacitiesWh.length || stored == nearest) return nearest;
        long keep = Math.abs((long) capacitiesWh[stored] - capacityWh), move = Math.abs((long) capacitiesWh[nearest] - capacityWh);
        long margin = Math.min(marginWh, Math.abs((long) capacitiesWh[nearest] - capacitiesWh[stored]) / 4);
        return keep - move > 2 * margin ? nearest : stored;
    }

    /** Reads and checks one file. Throws if it is not a complete, well-formed energy-model file. */
    static BydVehicleEnergyFile read(InputStream in, String name) throws IOException {
        byte[] bytes = readAll(in);
        Object object;
        try (ObjectInputStream objects = new AllowlistInputStream(new ByteArrayInputStream(bytes))) {
            object = objects.readObject();
        } catch (ClassNotFoundException error) {
            throw new InvalidObjectException(error.toString());
        }
        if (!(object instanceof VEMBinaryData)) throw new InvalidObjectException("not an energy-model file");
        try {
            return new BydVehicleEnergyFile(name, bytes, (VEMBinaryData) object);
        } catch (IllegalArgumentException error) {
            // A malformed part inside a message.
            throw invalid(error.getMessage());
        }
    }

    private BydVehicleEnergyFile(String name, byte[] bytes, VEMBinaryData data) throws IOException {
        this.name = name;
        sha256 = sha256(bytes);
        vehicleInfo = required(data.mVehicleInfo, "vehicle info");
        byte[] storedRoad = required(data.mRoadLoad, "road load");
        byte[] storedLosses = required(data.mDrivetrainLosses, "drivetrain losses");
        drivetrainLosses = checkedLosses(storedLosses);
        lossesReordered = drivetrainLosses != storedLosses;
        chargingCurves = data.mChargingCurves;
        maxRegen = parts(data.mMaxRegenPowerMap, "max regen");
        batteryLosses = parts(data.mBatteryLossesMap, "battery losses");
        drainAtTime = partLists(data.mDrainAtTimeMap, "drain at time");
        drainAtTemp = data.mDrainAtTemperatureList == null ? Collections.emptyList()
                : partList(data.mDrainAtTemperatureList, "drain at temperature");

        int mass = 0, capacity = 0;
        float density = STANDARD_AIR_DENSITY, temp = 23f;
        for (Reader field = new Reader(vehicleInfo); field.next(); ) {
            if (field.is(MASS, LENGTH_DELIMITED)) mass = mean(field.message());
            else if (field.is(BATTERY_CAPACITY, LENGTH_DELIMITED)) capacity = mean(field.message());
            else if (field.is(AIR_DENSITY, FIXED32)) density = field.fixed32Float();
            else if (field.is(EXTERNAL_TEMP, FIXED32)) temp = field.fixed32Float();
        }
        // default.bin carries DiCarServer's 190,000 Wh placeholder.
        if (capacity < 5000 || capacity > 200000) throw invalid("capacity " + capacity);
        if (!(density >= 0.5f && density <= 2f)) throw invalid("air density " + density);
        if (!(temp >= MIN_KEY_C && temp <= MAX_KEY_C)) throw invalid("temperature " + temp);
        fileMassKg = mass;
        fileCapacityWh = capacity;
        airDensity = density;
        fileExternalTemp = temp;

        float[] road = roadLoadValues(storedRoad);
        // A table in km/h units is converted here, once, so every later use reads m/s.
        roadLoadKmh = road[3] > 0 && road[3] < KMH_DRAG_BELOW;
        roadLoad = roadLoadKmh ? scaleRoadLoad(storedRoad, 1, 3.6, 3.6 * 3.6) : storedRoad;
        if (roadLoadKmh) road = roadLoadValues(roadLoad);
        roadA = road[1];
        roadB = road[2];
        roadC = road[3];
        // The bounds of BydVehicleModel's road load.
        if (!(roadA >= 0 && roadA <= 1000 && roadB >= 0 && roadB <= 20 && roadC > 0 && roadC <= 2))
            throw invalid("road load " + roadA + "/" + roadB + "/" + roadC);

        // The parts that are rewritten must parse as their messages: regen and charging curves (scaled), and every
        // drain-at-time set down to its drain_watts (rebuilt between two keys by encode), so that
        // encode never fails on a file read accepted.
        for (byte[] regen : maxRegen.values()) scaleRegen(regen, capacity);
        if (chargingCurves != null) scaleChargingCurves(chargingCurves, capacity);
        ownDcCurve = chargingCurves != null && maxChargerPowerW(chargingCurves) > MAX_AC_POWER_W;
        topLevelCurvesOnly = chargingCurves != null && onlyTopLevelCurves(chargingCurves);
        for (List<byte[]> set : drainAtTime.values()) {
            setPoints(set);
            deviations(set);
        }
    }

    /**
     * The model for Maps, as DiCarServer assembles it, its fields in number order: this car's vehicle info (the file's
     * other fields are kept), the file's road load, drivetrain losses and drain at temperature, the max regeneration
     * nearest the outside temperature, the battery losses at {@link #BATTERY_TEMP_C}, and regeneration and
     * charging-curve energies scaled to the capacity. A motor power or charging rate of 0 is left out, as in
     * DiCarServer's model. Unlike DiCarServer, the drain at time between two keys is both sets interpolated by the
     * outside temperature ({@link #drainAtTimeEntries}); at a key or at and outside the end keys it is the nearest set as
     * stored. Also unlike DiCarServer, charging curves that run from empty to full are turned to full
     * ({@link #sentCurve}).
     * <p>
     * {@code factor} multiplies the road load (A, B and C) and every drivetrain loss; 1 sends the table's own.
     */
    byte[] encode(int massKg, int batteryLevelWh, int capacityWh, int externalTempC, int peakMotorPowerW,
                  int maxChargingRateW, double factor) throws IOException {
        if (!(factor > 0) || Double.isInfinite(factor)) throw new IOException("factor " + factor);
        ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
        writeMessage(out, VEHICLE_INFO, vehicleInfo(massKg, batteryLevelWh, capacityWh, externalTempC,
                peakMotorPowerW, maxChargingRateW));
        writeMessage(out, ROAD_LOAD, factor == 1 ? roadLoad : scaleRoadLoad(roadLoad, factor, factor, factor));
        writeMessage(out, DRIVETRAIN_LOSSES, factor == 1 ? drivetrainLosses : scaledLosses(factor));
        if (!maxRegen.isEmpty()) {
            writeMessage(out, MAX_REGEN_POWER, scaleRegen(maxRegen.get(nearestKey(maxRegen, externalTempC)), capacityWh));
        }
        if (!batteryLosses.isEmpty()) {
            writeMessage(out, BATTERY_LOSSES, batteryLosses.get(nearestKey(batteryLosses, BATTERY_TEMP_C)));
        }
        for (byte[] entry : drainAtTimeEntries(externalTempC)) writeMessage(out, DRAIN_AT_TIME, entry);
        for (byte[] entry : drainAtTemp) writeMessage(out, DRAIN_AT_TEMP, entry);
        if (chargingCurves != null) writeMessage(out, CHARGING_CURVES, chargingCurves(capacityWh));
        return out.toByteArray();
    }

    // Road load and drivetrain losses.

    /** A, B and C of a road load at indexes 1 to 3 (0 where missing). */
    private static float[] roadLoadValues(byte[] road) {
        float[] values = new float[4];
        for (Reader field = new Reader(road); field.next(); ) {
            if (field.field >= 1 && field.field <= 3 && field.wireType == LENGTH_DELIMITED) {
                for (Reader value = new Reader(field.message()); value.next(); ) {
                    if (value.is(1, FIXED32)) values[field.field] = value.fixed32Float();
                }
            }
        }
        return values;
    }

    /** {@code road} with A, B and C (field 1 of their messages) times the multipliers; everything else as stored. */
    private static byte[] scaleRoadLoad(byte[] road, double rolling, double linear, double drag) {
        double[] multipliers = {0, rolling, linear, drag};
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (Reader field = new Reader(road); field.next(); ) {
            if (field.field < 1 || field.field > 3 || field.wireType != LENGTH_DELIMITED) {
                field.copyTo(out);
                continue;
            }
            ByteArrayOutputStream value = new ByteArrayOutputStream();
            for (Reader inner = new Reader(field.message()); inner.next(); ) {
                if (!inner.is(1, FIXED32)) {
                    inner.copyTo(value);
                    continue;
                }
                float scaled = (float) (inner.fixed32Float() * multipliers[field.field]);
                if (Float.isNaN(scaled) || Float.isInfinite(scaled)) throw new IllegalArgumentException("road load " + scaled);
                writeFloat(value, 1, scaled);
            }
            writeMessage(out, field.field, value.toByteArray());
        }
        return out.toByteArray();
    }

    /**
     * The drivetrain losses Maps gets ({@link #checkedLosses}) with each losses_watts mean times {@code factor}; the
     * result must still pass checkedLosses as stored.
     */
    private byte[] scaledLosses(double factor) throws IOException {
        byte[] scaled = rewrite(drivetrainLosses, LOSSES_AT_SPEED, atSpeed -> rewrite(atSpeed, LOSS_AT_POWER, atPower ->
                rewrite(atPower, LOSS_VALUE, value -> scaledMeans(value, factor))));
        if (checkedLosses(scaled) != scaled) throw invalid("drivetrain losses not zero at zero power times " + factor);
        return scaled;
    }

    /** An IntWithUncertainty with each mean times {@code multiplier}, rounded; a zero mean is left out (proto3). */
    private static byte[] scaledMeans(byte[] value, double multiplier) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (Reader field = new Reader(value); field.next(); ) {
            if (!field.is(MEAN, VARINT)) {
                field.copyTo(out);
                continue;
            }
            long scaled = Math.round((int) field.varint * multiplier);
            if (scaled < Integer.MIN_VALUE || scaled > Integer.MAX_VALUE) throw new IllegalArgumentException("loss " + scaled);
            if (scaled != 0) writeVarintField(out, MEAN, (int) scaled);
        }
        return out.toByteArray();
    }

    // Drain at time.

    /** The drain at time for one outside temperature: the sets of two keys around it, or one set. */
    private static final class DrainSelection {
        final int lowerKey, upperKey, tempC;

        DrainSelection(int lowerKey, int upperKey, int tempC) {
            this.lowerKey = lowerKey;
            this.upperKey = upperKey;
            this.tempC = tempC;
        }

        /** One set, sent as stored. */
        boolean single() {
            return lowerKey == upperKey;
        }

        /** {@code low} to {@code high} at the temperature; multiplied before dividing, exact where the result is a half. */
        double between(double low, double high) {
            return single() ? low : low + (high - low) * (tempC - lowerKey) / (upperKey - lowerKey);
        }
    }

    /**
     * The drain at time for an outside temperature, null if the file has none. Strictly between two keys: both sets,
     * weighted linearly by the temperature. At a key, at or outside the end keys, or next to an empty set: the set
     * {@link #nearestKey} picks, as DiCarServer does.
     */
    private DrainSelection drainSelection(int externalTempC) {
        if (drainAtTime.isEmpty()) return null;
        if (externalTempC > drainAtTime.firstKey() && externalTempC < drainAtTime.lastKey()) {
            int lower = drainAtTime.floorKey(externalTempC), upper = drainAtTime.ceilingKey(externalTempC);
            if (lower != upper && !drainAtTime.get(lower).isEmpty() && !drainAtTime.get(upper).isEmpty()) {
                return new DrainSelection(lower, upper, externalTempC);
            }
        }
        int key = nearestKey(drainAtTime, externalTempC);
        return new DrainSelection(key, key, externalTempC);
    }

    /**
     * The drain-at-time entries {@link #encode} sends: one set as stored, or one entry per time point of either set
     * ({@link #drainPoints}): relative_time_sec and drain_watts {mean, and the standard deviation of the lower key's
     * entry at that time if it has one}. Zero values are left out (proto3); drain_watts is written even when empty, as
     * BYD's entry at 0 s is.
     */
    private List<byte[]> drainAtTimeEntries(int externalTempC) {
        DrainSelection drain = drainSelection(externalTempC);
        if (drain == null) return Collections.emptyList();
        if (drain.single()) return drainAtTime.get(drain.lowerKey);
        int[][] points = drainPoints(drain);
        Map<Integer, byte[]> deviations = deviations(drainAtTime.get(drain.lowerKey));
        List<byte[]> entries = new ArrayList<>(points[0].length);
        for (int i = 0; i < points[0].length; i++) {
            ByteArrayOutputStream watts = new ByteArrayOutputStream();
            if (points[1][i] != 0) writeVarintField(watts, MEAN, points[1][i]);
            byte[] deviation = deviations.get(points[0][i]);
            if (deviation != null) watts.write(deviation, 0, deviation.length);
            ByteArrayOutputStream entry = new ByteArrayOutputStream();
            if (points[0][i] != 0) writeVarintField(entry, DRAIN_SECONDS, points[0][i]);
            writeMessage(entry, DRAIN_WATTS, watts.toByteArray());
            entries.add(entry.toByteArray());
        }
        return entries;
    }

    /**
     * {seconds, watts}, ascending in time. One set: its points. Two sets: the union of their times, each set
     * interpolated in time (end values held), then lower + (upper − lower) · weight, rounded half up
     * ({@link Math#round(double)}).
     */
    private int[][] drainPoints(DrainSelection drain) {
        int[][] lower = setPoints(drainAtTime.get(drain.lowerKey));
        if (drain.single()) return lower;
        int[][] upper = setPoints(drainAtTime.get(drain.upperKey));
        TreeSet<Integer> times = new TreeSet<>();
        for (int time : lower[0]) times.add(time);
        for (int time : upper[0]) times.add(time);
        int[][] points = {new int[times.size()], new int[times.size()]};
        int i = 0;
        for (int time : times) {
            points[0][i] = time;
            points[1][i++] = (int) Math.round(drain.between(interpolate(lower, time), interpolate(upper, time)));
        }
        return points;
    }

    /** One set's {seconds, watts (mean)}, ascending in time (entries at the same time in stored order). */
    private static int[][] setPoints(List<byte[]> set) {
        List<int[]> points = new ArrayList<>(set.size());
        for (byte[] part : set) {
            int seconds = 0, watts = 0;
            for (Reader field = new Reader(part); field.next(); ) {
                if (field.is(DRAIN_SECONDS, VARINT)) seconds = (int) field.varint;
                else if (field.is(DRAIN_WATTS, LENGTH_DELIMITED)) watts = mean(field.message());
            }
            points.add(new int[]{seconds, watts});
        }
        points.sort((x, y) -> Integer.compare(x[0], y[0]));
        int[][] sorted = {new int[points.size()], new int[points.size()]};
        for (int i = 0; i < points.size(); i++) {
            sorted[0][i] = points.get(i)[0];
            sorted[1][i] = points.get(i)[1];
        }
        return sorted;
    }

    /** Linear between {x, y} points, the end values outside them. */
    private static double interpolate(int[][] points, double x) {
        int[] xs = points[0], ys = points[1];
        if (x <= xs[0]) return ys[0];
        for (int i = 1; i < xs.length; i++) {
            if (x <= xs[i]) return xs[i] == xs[i - 1] ? ys[i] : ys[i - 1] + (ys[i] - ys[i - 1]) * (x - xs[i - 1]) / (xs[i] - xs[i - 1]);
        }
        return ys[ys.length - 1];
    }

    /** Each time's standard-deviation field as stored (tag included), from the first entry at that time that has one. */
    private static Map<Integer, byte[]> deviations(List<byte[]> set) {
        Map<Integer, byte[]> deviations = new TreeMap<>();
        for (byte[] part : set) {
            int seconds = 0;
            byte[] deviation = null;
            for (Reader field = new Reader(part); field.next(); ) {
                if (field.is(DRAIN_SECONDS, VARINT)) {
                    seconds = (int) field.varint;
                } else if (field.is(DRAIN_WATTS, LENGTH_DELIMITED)) {
                    for (Reader value = new Reader(field.message()); value.next(); ) {
                        if (!value.is(DEVIATION, FIXED32)) continue;
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        value.copyTo(out);
                        deviation = out.toByteArray();
                    }
                }
            }
            if (deviation != null && !deviations.containsKey(seconds)) deviations.put(seconds, deviation);
        }
        return deviations;
    }

    /** The file name without ".bin", for the setting. */
    String table() {
        return name.endsWith(".bin") ? name.substring(0, name.length() - 4) : name;
    }

    /**
     * Whether the table has top-level charging curves only and none above {@link #MAX_AC_POWER_W} (every 81_* table). A
     * table with no curve or with per-temperature ones is sent as it is.
     */
    boolean lacksDcCurve() {
        return topLevelCurvesOnly && !ownDcCurve;
    }

    /**
     * From now on the model also carries {@code donor}'s DC curves (its top-level curves above {@link #MAX_AC_POWER_W}),
     * after the table's own, sent as the table's own are ({@link #sentCurve}) from the donor's capacity to the car's:
     * the same share of the battery in the same time. For a table that {@link #lacksDcCurve}, once, before the file is
     * shared. Throws IOException otherwise or when the donor has no DC curve; nothing changes then.
     */
    void borrowDcCurves(BydVehicleEnergyFile donor) throws IOException {
        if (!lacksDcCurve() || borrowedDcTable != null) throw new IOException(name + " takes no DC curve");
        List<byte[]> curves = new ArrayList<>();
        if (donor.chargingCurves != null) {
            for (Reader field = new Reader(donor.chargingCurves); field.next(); ) {
                if (field.is(CURVE_AT_POWER, LENGTH_DELIMITED)) {
                    byte[] curve = field.message();
                    if (chargerPowerW(curve) > MAX_AC_POWER_W) curves.add(curve);
                }
            }
        }
        if (curves.isEmpty()) throw new IOException("no DC charging curve in " + donor.name);
        borrowedDcCurves = Collections.unmodifiableList(curves);
        borrowedDcCapacityWh = donor.fileCapacityWh;
        borrowedDcTable = donor.table();
    }

    /** For the log. */
    String describe() {
        return String.format(Locale.ROOT, "file=%s;sha256=%s;capacity_wh=%d;mass_kg=%d;road_load=%s/%s/%s;road_units=%s"
                        + ";drivetrain_losses=%s;dc_curve=%s",
                name, sha256, fileCapacityWh, fileMassKg, roadA, roadB, roadC, roadLoadKmh ? "kmh_converted" : "m_s",
                lossesReordered ? "reordered" : "as_stored",
                borrowedDcTable != null ? borrowedDcTable : ownDcCurve ? "table" : "none");
    }

    /**
     * DiCarServer's choice (VEMData.getDataByTemp): the lowest or highest key outside the range, else
     * the key below, or the one above from their midpoint (integer division) up.
     */
    static int nearestKey(TreeMap<Integer, ?> map, int temp) {
        int first = map.firstKey(), last = map.lastKey();
        if (temp <= first) return first;
        if (temp >= last) return last;
        int lower = map.floorKey(temp), upper = map.ceilingKey(temp);
        return lower == upper || temp < (lower + upper) / 2 ? lower : upper;
    }

    private byte[] vehicleInfo(int massKg, int batteryLevelWh, int capacityWh, int externalTempC,
                               int peakMotorPowerW, int maxChargingRateW) throws IOException {
        // Fields in number order; the file's fields this class does not set keep their place.
        TreeMap<Integer, ByteArrayOutputStream> fields = new TreeMap<>();
        for (Reader field = new Reader(vehicleInfo); field.next(); ) {
            if (!SET_VEHICLE_FIELDS.contains(field.field)) field.copyTo(fieldOut(fields, field.field));
        }
        writeMessage(fieldOut(fields, MASS), MASS, intWithUncertainty(massKg));
        writeMessage(fieldOut(fields, BATTERY_LEVEL), BATTERY_LEVEL, intWithUncertainty(batteryLevelWh));
        writeMessage(fieldOut(fields, BATTERY_CAPACITY), BATTERY_CAPACITY, intWithUncertainty(capacityWh));
        writeFloat(fieldOut(fields, AIR_DENSITY), AIR_DENSITY, airDensity);
        writeFloat(fieldOut(fields, EXTERNAL_TEMP), EXTERNAL_TEMP, externalTempC);
        if (peakMotorPowerW != 0) writeVarintField(fieldOut(fields, PEAK_MOTOR_POWER), PEAK_MOTOR_POWER, peakMotorPowerW);
        if (maxChargingRateW != 0) writeVarintField(fieldOut(fields, MAX_CHARGING_RATE), MAX_CHARGING_RATE, maxChargingRateW);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (ByteArrayOutputStream field : fields.values()) field.writeTo(out);
        return out.toByteArray();
    }

    private static ByteArrayOutputStream fieldOut(TreeMap<Integer, ByteArrayOutputStream> fields, int number) {
        ByteArrayOutputStream out = fields.get(number);
        if (out == null) fields.put(number, out = new ByteArrayOutputStream());
        return out;
    }

    private byte[] scaleRegen(byte[] regen, int capacityWh) {
        return rewrite(regen, REGEN_AT_ENERGY, rate -> scaleVarint(rate, ENERGY_LEVEL, fileCapacityWh, capacityWh));
    }

    /** Every charging curve, top level and per temperature, as sent ({@link #sentCurve}) for the capacity. */
    private byte[] scaleChargingCurves(byte[] curves, int capacityWh) {
        UnaryOperator<byte[]> curve = atPower -> sentCurve(atPower, fileCapacityWh, capacityWh);
        byte[] scaled = rewrite(curves, CURVE_AT_POWER, curve);
        return rewrite(scaled, CURVES_AT_TEMP, atTemp -> rewrite(atTemp, TEMP_CURVE_AT_POWER, curve));
    }

    /**
     * The table's charging curves as sent for the capacity, followed by the borrowed DC curves ({@link #borrowDcCurves}),
     * each from its own table's capacity.
     */
    private byte[] chargingCurves(int capacityWh) {
        byte[] scaled = scaleChargingCurves(chargingCurves, capacityWh);
        if (borrowedDcCurves.isEmpty()) return scaled;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(scaled, 0, scaled.length);
        for (byte[] curve : borrowedDcCurves) writeMessage(out, CURVE_AT_POWER, sentCurve(curve, borrowedDcCapacityWh, capacityWh));
        return out.toByteArray();
    }

    /**
     * One ChargingCurveAtPower as sent: turned to full ({@link #toFull}) when it is a curve from empty to {@code fromWh},
     * else as stored; then its energy levels scaled from {@code fromWh} to {@code toWh}.
     */
    private static byte[] sentCurve(byte[] atPower, int fromWh, int toWh) {
        byte[] toFull = toFull(atPower, fromWh);
        return scaleCurve(toFull != null ? toFull : atPower, fromWh, toWh);
    }

    /** One ChargingCurveAtPower with its energy levels scaled from {@code fromWh} to {@code toWh}; times as given. */
    private static byte[] scaleCurve(byte[] atPower, int fromWh, int toWh) {
        return rewrite(atPower, TIME_TO_FULL, point -> scaleVarint(point, ENERGY_TO_FULL, fromWh, toWh));
    }

    /**
     * A charging curve turned to full, or null when it is not a curve from empty to {@code fullWh} (it is sent as stored
     * then): a point with another field or a value above int32, energies or times not strictly rising from (0, 0), or a
     * last energy other than {@code fullWh}.
     * <p>
     * BYD's tables store each point as the energy charged and the time from empty, with (0, 0) implied when not stored
     * (81_1 starts at 10%): 420_1's 100 kW curve charges to 50% at 52 kW, to 70% at 54 kW and to full at 25 kW. Google's
     * fields are energy_to_full_wh and time_to_full_secs, and Maps' server reads them so: on the Dolphin
     * four charging stops fit only that reading, which priced 0–30% at 25 kW and 70–100% at 52 kW. DiCarServer sends the
     * points as stored. Each point (e, t), the origin included, becomes (full − e, last time − t), in rising order, so
     * a charge from a to b takes t(b) − t(a), as in the table.
     */
    static byte[] toFull(byte[] atPower, int fullWh) {
        List<long[]> points = new ArrayList<>();
        points.add(new long[]{0, 0});
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        boolean firstPoint = true;
        for (Reader field = new Reader(atPower); field.next(); ) {
            if (!field.is(TIME_TO_FULL, LENGTH_DELIMITED)) {
                field.copyTo(out);
                continue;
            }
            long energy = 0, seconds = 0;
            for (Reader value = new Reader(field.message()); value.next(); ) {
                if (value.is(ENERGY_TO_FULL, VARINT)) energy = value.varint;
                else if (value.is(TIME_TO_FULL_SECS, VARINT)) seconds = value.varint;
                else return null;
            }
            if (energy > Integer.MAX_VALUE || seconds > Integer.MAX_VALUE) return null;
            // The origin, stored as the first point.
            boolean storedOrigin = firstPoint && energy == 0 && seconds == 0;
            firstPoint = false;
            if (storedOrigin) continue;
            long[] last = points.get(points.size() - 1);
            if (energy <= last[0] || seconds <= last[1]) return null;
            points.add(new long[]{energy, seconds});
        }
        long[] end = points.get(points.size() - 1);
        if (points.size() < 2 || end[0] != fullWh) return null;
        for (int i = points.size() - 1; i >= 0; i--) {
            ByteArrayOutputStream point = new ByteArrayOutputStream();
            int energyToFull = (int) (end[0] - points.get(i)[0]), secondsToFull = (int) (end[1] - points.get(i)[1]);
            // Proto3 leaves zero out, as DiCarServer's builders do.
            if (energyToFull != 0) writeVarintField(point, ENERGY_TO_FULL, energyToFull);
            if (secondsToFull != 0) writeVarintField(point, TIME_TO_FULL_SECS, secondsToFull);
            writeMessage(out, TIME_TO_FULL, point.toByteArray());
        }
        return out.toByteArray();
    }

    /** The highest charger power among the curves, at the top level and per temperature; 0 without a curve. */
    private static long maxChargerPowerW(byte[] curves) {
        long max = 0;
        for (Reader field = new Reader(curves); field.next(); ) {
            if (field.is(CURVE_AT_POWER, LENGTH_DELIMITED)) {
                max = Math.max(max, chargerPowerW(field.message()));
            } else if (field.is(CURVES_AT_TEMP, LENGTH_DELIMITED)) {
                for (Reader curve = new Reader(field.message()); curve.next(); ) {
                    if (curve.is(TEMP_CURVE_AT_POWER, LENGTH_DELIMITED)) max = Math.max(max, chargerPowerW(curve.message()));
                }
            }
        }
        return max;
    }

    /** Whether the curves hold at least one top-level ChargingCurveAtPower and nothing else. */
    private static boolean onlyTopLevelCurves(byte[] curves) {
        boolean any = false;
        for (Reader field = new Reader(curves); field.next(); ) {
            if (!field.is(CURVE_AT_POWER, LENGTH_DELIMITED)) return false;
            any = true;
        }
        return any;
    }

    /** A ChargingCurveAtPower's charger power; 0 without one. */
    private static long chargerPowerW(byte[] atPower) {
        for (Reader field = new Reader(atPower); field.next(); ) {
            if (field.is(CHARGER_POWER, VARINT)) return field.varint;
        }
        return 0;
    }

    /** DiCarServer's scaling: (int) (energy / file capacity * capacity), here from {@code fromWh} to {@code toWh}. */
    private static byte[] scaleVarint(byte[] message, int number, int fromWh, int toWh) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Reader field = new Reader(message);
        while (field.next()) {
            if (field.is(number, VARINT)) {
                if (field.varint < 0 || field.varint > Integer.MAX_VALUE) throw new IllegalArgumentException("energy " + field.varint);
                int scaled = (int) ((((double) field.varint) / ((double) fromWh)) * ((double) toWh));
                // Proto3 leaves zero out, as DiCarServer's builders do.
                if (scaled != 0) writeVarintField(out, number, scaled);
            } else {
                field.copyTo(out);
            }
        }
        return out.toByteArray();
    }

    /** The message with each length-delimited field {@code number} replaced by {@code change}; the rest is copied. */
    private static byte[] rewrite(byte[] message, int number, UnaryOperator<byte[]> change) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Reader field = new Reader(message);
        while (field.next()) {
            if (field.is(number, LENGTH_DELIMITED)) writeMessage(out, number, change.apply(field.message()));
            else field.copyTo(out);
        }
        return out.toByteArray();
    }

    private static byte[] intWithUncertainty(int mean) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (mean != 0) writeVarintField(out, 1, mean);
        return out.toByteArray();
    }

    private static int mean(byte[] message) {
        for (Reader field = new Reader(message); field.next(); ) {
            if (field.is(1, VARINT)) return (int) field.varint;
        }
        return 0;
    }

    // Drivetrain losses as stored.

    /**
     * The drivetrain losses Maps gets. All eleven tables of DiCarServer 3.4.0 (BYD firmware 20260610) have zero loss
     * at zero power at every speed. DiCarServer 2.1.0 (firmware 20260801) ships the same grids with their values in
     * transposed order: read by speed, then power, they are the original grid read by power, then speed (for the
     * Dolphin's 420_1 the table's own prediction at 20 km/h went from 9.6 to 82 kWh/100 km). Such a grid is put back,
     * each value field moved whole: for every table both versions have, Maps then gets the 20260610 bytes (2.1.0's 81_1
     * is a new table, checked only by this rule). A grid is taken as transposed only if at least two of its speeds
     * fail as stored (one is a damaged value) and every speed passes once put back; anything else rejects the file, as
     * does a grid that is not full (the same powers at every speed, each once, at distinct finite speeds).
     */
    private static byte[] checkedLosses(byte[] losses) throws IOException {
        List<Float> speeds = new ArrayList<>();
        List<List<LossPoint>> grid = new ArrayList<>();
        boolean plain = true;
        for (Reader entry = new Reader(losses); entry.next(); ) {
            // Other fields of the message stay as stored.
            if (!entry.is(LOSSES_AT_SPEED, LENGTH_DELIMITED)) continue;
            float speed = 0;
            int speedFields = 0;
            List<LossPoint> points = new ArrayList<>();
            for (Reader field = new Reader(entry.message()); field.next(); ) {
                if (field.is(LOSS_SPEED, FIXED32)) {
                    // -0.0 is the absent 0.0.
                    speed = field.fixed32Float() + 0.0f;
                    speedFields++;
                } else if (field.is(LOSS_AT_POWER, LENGTH_DELIMITED)) {
                    LossPoint point = lossPoint(field.message());
                    plain &= point.plain;
                    points.add(point);
                } else {
                    plain = false;
                }
            }
            plain &= speedFields <= 1;
            speeds.add(speed);
            grid.add(points);
        }
        if (grid.isEmpty()) throw invalid("drivetrain losses empty");
        int failing = 0;
        for (List<LossPoint> points : grid) if (!zeroAtZeroPower(points)) failing++;
        if (failing == 0) return losses;

        // A full grid: the same powers at every speed, each once, at distinct finite speeds.
        int rows = grid.size(), columns = grid.get(0).size();
        int[] powers = new int[columns];
        for (int j = 0; j < columns; j++) powers[j] = grid.get(0).get(j).power;
        Arrays.sort(powers);
        boolean full = plain && columns > 0;
        for (int j = 1; j < columns; j++) full &= powers[j] != powers[j - 1];
        for (List<LossPoint> points : grid) {
            int[] own = new int[points.size()];
            for (int j = 0; j < own.length; j++) own[j] = points.get(j).power;
            Arrays.sort(own);
            full &= Arrays.equals(own, powers);
        }
        Float[] sortedSpeeds = speeds.toArray(new Float[0]);
        Arrays.sort(sortedSpeeds);
        for (int i = 0; i < rows; i++) full &= !sortedSpeeds[i].isNaN() && !sortedSpeeds[i].isInfinite()
                && (i == 0 || !sortedSpeeds[i].equals(sortedSpeeds[i - 1]));
        int zero = Arrays.binarySearch(powers, 0);
        if (!full) throw invalid("drivetrain losses: zero-power loss not zero at " + failing + " of " + rows
                + " speeds, and not a full grid");
        if (zero < 0) throw invalid("drivetrain losses: no zero-power point");
        if (failing < 2) throw invalid("drivetrain losses: zero-power loss not zero at 1 of " + rows + " speeds");

        // stored[i][j]: the value field at the i-th speed and the j-th power, both ascending.
        int[] rank = new int[rows];
        for (int e = 0; e < rows; e++) rank[e] = Arrays.binarySearch(sortedSpeeds, speeds.get(e));
        LossPoint[][] stored = new LossPoint[rows][columns];
        for (int e = 0; e < rows; e++) {
            for (LossPoint point : grid.get(e)) stored[rank[e]][Arrays.binarySearch(powers, point.power)] = point;
        }
        // Put back: the value at (i, j) is the stored grid's (j * rows + i)-th value, read row by row.
        LossPoint[][] back = new LossPoint[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                int k = j * rows + i;
                back[i][j] = stored[k / columns][k % columns];
            }
            if (back[i][zero].mean != 0) throw invalid("drivetrain losses: zero-power loss not zero at " + failing + " of "
                    + rows + " speeds as stored, nor once put back");
        }
        int[] entry = {0};
        return rewrite(losses, LOSSES_AT_SPEED, message -> {
            LossPoint[] row = back[rank[entry[0]++]];
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (Reader field = new Reader(message); field.next(); ) {
                if (!field.is(LOSS_AT_POWER, LENGTH_DELIMITED)) {
                    field.copyTo(out);
                    continue;
                }
                // The power field as stored, then the value field put back.
                LossPoint point = lossPoint(field.message());
                ByteArrayOutputStream rebuilt = new ByteArrayOutputStream();
                rebuilt.write(point.powerField, 0, point.powerField.length);
                byte[] value = row[Arrays.binarySearch(powers, point.power)].value;
                rebuilt.write(value, 0, value.length);
                writeMessage(out, LOSS_AT_POWER, rebuilt.toByteArray());
            }
            return out.toByteArray();
        });
    }

    /** Exactly one zero-power point, with zero loss. */
    private static boolean zeroAtZeroPower(List<LossPoint> points) {
        int found = 0;
        for (LossPoint point : points) {
            if (point.power != 0) continue;
            if (point.mean != 0) return false;
            found++;
        }
        return found == 1;
    }

    /** One LossAtPower: its power, and its power and value fields as stored (tag included; empty when absent). */
    private static final class LossPoint {
        final int power, mean;
        final byte[] powerField, value;
        /** Nothing but at most one power and one value field. */
        final boolean plain;

        LossPoint(int power, int mean, byte[] powerField, byte[] value, boolean plain) {
            this.power = power;
            this.mean = mean;
            this.powerField = powerField;
            this.value = value;
            this.plain = plain;
        }
    }

    private static LossPoint lossPoint(byte[] message) {
        int power = 0, mean = 0, powerFields = 0, valueFields = 0;
        ByteArrayOutputStream powerField = new ByteArrayOutputStream(), value = new ByteArrayOutputStream();
        boolean plain = true;
        for (Reader field = new Reader(message); field.next(); ) {
            if (field.is(LOSS_POWER, VARINT)) {
                power = (int) (field.varint >>> 1) ^ -(int) (field.varint & 1);
                field.copyTo(powerField);
                powerFields++;
            } else if (field.is(LOSS_VALUE, LENGTH_DELIMITED)) {
                mean = mean(field.message());
                field.copyTo(value);
                valueFields++;
            } else {
                plain = false;
            }
        }
        return new LossPoint(power, mean, powerField.toByteArray(), value.toByteArray(),
                plain && powerFields <= 1 && valueFields <= 1);
    }

    // Deserialization and checks.

    private static final class AllowlistInputStream extends ObjectInputStream {
        AllowlistInputStream(InputStream in) throws IOException {
            super(in);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass description) throws IOException, ClassNotFoundException {
            String name = description.getName();
            // Serialization matches the simple name, the serialVersionUID and the fields.
            if (BYD_CLASS.equals(name)) return VEMBinaryData.class;
            if (!ALLOWED_CLASSES.contains(name)) throw new InvalidClassException(name, "not allowed in an energy-model file");
            return super.resolveClass(description);
        }

        @Override
        protected Class<?> resolveProxyClass(String[] interfaces) throws IOException {
            throw new InvalidClassException("proxy", "not allowed in an energy-model file");
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(8192);
        byte[] buffer = new byte[8192];
        for (int read; (read = in.read(buffer)) != -1; ) {
            out.write(buffer, 0, read);
            if (out.size() > MAX_FILE_BYTES) throw new IOException("energy-model file larger than " + MAX_FILE_BYTES);
        }
        return out.toByteArray();
    }

    private static byte[] required(byte[] part, String what) throws IOException {
        if (part == null || part.length == 0) throw invalid(what + " missing");
        checkWire(part);
        return part;
    }

    // The deserialized generics are unchecked: every key and value is checked here.
    private static TreeMap<Integer, byte[]> parts(Map<?, ?> map, String what) throws IOException {
        TreeMap<Integer, byte[]> parts = new TreeMap<>();
        if (map == null) return parts;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!(entry.getValue() instanceof byte[])) throw invalid(what + " value");
            byte[] part = (byte[]) entry.getValue();
            checkWire(part);
            parts.put(key(entry.getKey(), what), part);
        }
        return parts;
    }

    private static TreeMap<Integer, List<byte[]>> partLists(Map<?, ?> map, String what) throws IOException {
        TreeMap<Integer, List<byte[]>> parts = new TreeMap<>();
        if (map == null) return parts;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!(entry.getValue() instanceof List)) throw invalid(what + " value");
            parts.put(key(entry.getKey(), what), partList((List<?>) entry.getValue(), what));
        }
        return parts;
    }

    private static List<byte[]> partList(List<?> list, String what) throws IOException {
        List<byte[]> parts = new ArrayList<>(list.size());
        for (Object part : list) {
            if (!(part instanceof byte[])) throw invalid(what + " entry");
            checkWire((byte[]) part);
            parts.add((byte[]) part);
        }
        return Collections.unmodifiableList(parts);
    }

    private static int key(Object key, String what) throws IOException {
        if (!(key instanceof Integer) || (Integer) key < MIN_KEY_C || (Integer) key > MAX_KEY_C) throw invalid(what + " key " + key);
        return (Integer) key;
    }

    private static void checkWire(byte[] message) throws IOException {
        try {
            for (Reader field = new Reader(message); field.next(); ) {
                // Reader checks tags, lengths and bounds.
            }
        } catch (IllegalArgumentException error) {
            throw invalid(error.getMessage());
        }
    }

    private static IOException invalid(String what) {
        return new InvalidObjectException("energy-model file: " + what);
    }

    private static String sha256(byte[] bytes) {
        try {
            StringBuilder hex = new StringBuilder(64);
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) hex.append(String.format(Locale.ROOT, "%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException error) {
            return "unavailable";
        }
    }

    // Protobuf wire format.

    /** Iterates the fields of one message; throws IllegalArgumentException on malformed input. */
    private static final class Reader {
        private final byte[] buffer;
        private int position, start, valueStart;
        int field, wireType;
        long varint;

        Reader(byte[] buffer) {
            this.buffer = buffer;
        }

        boolean next() {
            if (position == buffer.length) return false;
            start = position;
            long tag = readVarint();
            if (tag >>> 3 == 0 || tag >>> 3 > 536870911) throw new IllegalArgumentException("field number");
            field = (int) (tag >>> 3);
            wireType = (int) (tag & 7);
            switch (wireType) {
                case VARINT:
                    varint = readVarint();
                    break;
                case FIXED64:
                    skip(8);
                    break;
                case LENGTH_DELIMITED:
                    long length = readVarint();
                    if (length < 0 || length > buffer.length - position) throw new IllegalArgumentException("length");
                    valueStart = position;
                    skip((int) length);
                    break;
                case FIXED32:
                    valueStart = position;
                    skip(4);
                    break;
                default:
                    throw new IllegalArgumentException("wire type " + wireType);
            }
            return true;
        }

        boolean is(int number, int type) {
            return field == number && wireType == type;
        }

        byte[] message() {
            return Arrays.copyOfRange(buffer, valueStart, position);
        }

        float fixed32Float() {
            int bits = buffer[valueStart] & 0xFF | (buffer[valueStart + 1] & 0xFF) << 8
                    | (buffer[valueStart + 2] & 0xFF) << 16 | (buffer[valueStart + 3] & 0xFF) << 24;
            return Float.intBitsToFloat(bits);
        }

        /** The whole field, tag included. */
        void copyTo(ByteArrayOutputStream out) {
            out.write(buffer, start, position - start);
        }

        private long readVarint() {
            long value = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                if (position >= buffer.length) throw new IllegalArgumentException("truncated varint");
                byte b = buffer[position++];
                value |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) return value;
            }
            throw new IllegalArgumentException("varint too long");
        }

        private void skip(int bytes) {
            if (bytes > buffer.length - position) throw new IllegalArgumentException("truncated field");
            position += bytes;
        }
    }

    static void writeMessage(ByteArrayOutputStream out, int number, byte[] message) {
        writeVarint(out, (long) number << 3 | LENGTH_DELIMITED);
        writeVarint(out, message.length);
        out.write(message, 0, message.length);
    }

    static void writeVarintField(ByteArrayOutputStream out, int number, int value) {
        writeVarint(out, (long) number << 3 | VARINT);
        // int32: a negative value is sign-extended to ten bytes.
        writeVarint(out, value);
    }

    static void writeFloat(ByteArrayOutputStream out, int number, float value) {
        writeVarint(out, (long) number << 3 | FIXED32);
        int bits = Float.floatToIntBits(value);
        for (int shift = 0; shift < 32; shift += 8) out.write(bits >>> shift);
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7FL) != 0) {
            out.write((int) (value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.write((int) value);
    }
}
