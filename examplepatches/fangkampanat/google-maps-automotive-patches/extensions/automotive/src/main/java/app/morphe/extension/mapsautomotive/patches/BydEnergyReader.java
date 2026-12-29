package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Reads the traction battery, odometer and optional telemetry from the BYD vehicle SDK.
 * Uses named read-only getters only. Process-local wrappers answer only the inspected
 * SDK checks for their device; they do not grant Android platform permissions.
 * <p>
 * Copied from fank-morphe-maps-patches 1.4.0; only the package differs, plus {@link BydBatterySource},
 * which {@link TsEnergyReader} also implements for DiLink 5, and a hybrid's levels ({@link #readLevels}).
 */
final class BydEnergyReader implements BydBatterySource {
    static final class Sample {
        long elapsed;
        long wall;
        /** Dashboard state of charge, percent. Integer steps on the inspected car. */
        double soc;
        /** Remaining energy reported by the BMS, kWh (0.1 kWh steps). */
        double energy;
        /** Finer battery-level counter; scale learned against energy. -1 when unavailable. */
        int raw;
        /** Total odometer in 0.1 km. */
        int mileage;
        /** Lifetime average, not consumption measured over this sample's interval. */
        double totalConsumptionKwhPer100Km = Double.NaN;
        /** Recent average; its exact window/reset behavior is not established. */
        double recentConsumptionKwhPer100Km = Double.NaN;
        /** Display-speed signal: with metric speed and mileage units, else once BydCarUnits has measured its unit. */
        double speedKmh = Double.NaN;
        /** The same signal as the car gives it, when the units are not both metric. */
        double speedRaw = Double.NaN;
        /** GPS speed of the last fresh fix (BydAltitude.speedKmh), for data only: never used to accept a reading. */
        double gpsKmh = Double.NaN;
        int consumptionUnit = -1;
        int speedUnit = -1;
        int mileageUnit = -1;
        /** Fuel in the tank, percent, and the distance left on it as the car gives it; -1 without one ({@link #readLevels} only). */
        int fuel = -1, fuelRange = -1;
        /** What kept {@link #readLevels} from the state of charge, null when the car gave one. */
        Throwable refused;
        /** Optional getter/unit availability, separate from required battery validity. */
        String telemetryStatus;
    }

    private static final String[] ALLOWED = {
            "android.permission.BYDAUTO_STATISTIC_GET",
            "android.permission.BYDAUTO_POWER_GET",
    };
    private static final String[] INSTRUMENT_ALLOWED = {
            "android.permission.BYDAUTO_INSTRUMENT_GET",
            "android.permission.BYDAUTO_INSTRUMENT_COMMON",
    };
    private static final int TOTAL_MILEAGE = 2;
    /** Above any fuel tank's distance, in km or miles; the SDK's own limit, 4095, stands for no value. */
    private static final int MAX_FUEL_RANGE = 2000;
    private static final int METRIC_UNIT = 1;

    private Object statistic;
    private Object power;
    private Method socGetter;
    private Method rawGetter;
    private Method mileageGetter;
    private Method energyGetter;
    private Object instrument;
    private Method totalConsumptionGetter;
    private Method recentConsumptionGetter;
    private Method consumptionUnitGetter;
    private Method speedGetter;
    private Method speedUnitGetter;
    private Method mileageUnitGetter;
    private Method fuelGetter;
    private Method fuelRangeGetter;
    private boolean optionalInitAttempted;
    private String optionalInitStatus = "optional_init=not_attempted";
    /** The last values as the car gave them, before any check, for the report: NaN before a read or when one failed. */
    private volatile double givenSoc = Double.NaN, givenEnergy = Double.NaN, givenMileage = Double.NaN, givenFuel = Double.NaN,
            givenFuelRange = Double.NaN;
    /** From the display speed to km/h for {@link #speedKmh}, null while unknown: set with each full read (BydCarUnits). */
    volatile BydCarUnits.Speed speedUnit;

    @Override
    public String init(Context context) {
        try {
            ReadContext scoped = new ReadContext(context.getApplicationContext());
            Class<?> statisticClass = Class.forName("android.hardware.bydauto.statistic.BYDAutoStatisticDevice");
            Class<?> powerClass = Class.forName("android.hardware.bydauto.power.BYDAutoPowerDevice");
            statistic = statisticClass.getMethod("getInstance", Context.class).invoke(null, scoped);
            power = powerClass.getMethod("getInstance", Context.class).invoke(null, scoped);
            if (statistic == null || power == null) return "sdk_null";
            socGetter = statisticClass.getMethod("getElecPercentageValue");
            rawGetter = statisticClass.getMethod("getRemainingBatteryPower");
            mileageGetter = statisticClass.getMethod("getMileageNumber", int.class);
            energyGetter = powerClass.getMethod("getBatteryRemainPowerEV");
            try {
                initOptional(scoped.getBaseContext(), statisticClass);
            } catch (Throwable ignored) {
                optionalInitStatus = "optional_init=unavailable";
            }
            return "ok";
        } catch (Throwable e) {
            statistic = null;
            power = null;
            return "error " + describe(e);
        }
    }

    @Override
    public boolean ready() {
        return statistic != null && power != null;
    }

    @Override
    public Sample read() throws Exception {
        if (!ready()) return null;
        Sample sample = new Sample();
        sample.elapsed = SystemClock.elapsedRealtime();
        sample.wall = System.currentTimeMillis();
        givenSoc = sample.soc = ((Number) invoke(socGetter, statistic)).doubleValue();
        givenEnergy = sample.energy = ((Number) invoke(energyGetter, power)).doubleValue();
        givenMileage = sample.mileage = ((Number) invoke(mileageGetter, statistic, TOTAL_MILEAGE)).intValue();
        int raw;
        try {
            raw = ((Number) invoke(rawGetter, statistic)).intValue();
        } catch (Exception e) {
            raw = -1;
        }
        // Reject SDK error sentinels and implausible values instead of showing them.
        sample.raw = raw >= 1 && raw <= 5000 ? raw : -1;
        if (!validSoc(sample.soc) || !validEnergy(sample.energy) || sample.mileage <= 0) return null;
        try {
            readOptional(sample);
        } catch (Throwable ignored) {
            sample.telemetryStatus = "optional_read=unavailable";
        }
        return sample;
    }

    /**
     * A hybrid's levels ({@link BydHybrid}), where {@link #read} may never pass: each value alone, NaN or -1 for one the car
     * does not give, with the units and the speed. Never throws.
     */
    Sample readLevels() {
        Sample sample = new Sample();
        sample.elapsed = SystemClock.elapsedRealtime();
        sample.wall = System.currentTimeMillis();
        sample.raw = -1;
        double soc = Double.NaN;
        try {
            soc = ((Number) invoke(socGetter, statistic)).doubleValue();
        } catch (Throwable error) {
            sample.refused = error;
        }
        givenSoc = soc;
        double energy = givenEnergy = optionalNumber(energyGetter, power);
        double mileage = givenMileage = optionalNumber(mileageGetter, statistic, TOTAL_MILEAGE);
        double fuel = givenFuel = optionalNumber(fuelGetter, statistic);
        double fuelRange = givenFuelRange = optionalNumber(fuelRangeGetter, statistic);
        sample.soc = validSoc(soc) ? soc : Double.NaN;
        sample.energy = validEnergy(energy) ? energy : Double.NaN;
        sample.mileage = mileage > 0 ? (int) mileage : -1;
        sample.fuel = fuel >= 0 && fuel <= 100 ? (int) Math.round(fuel) : -1;
        sample.fuelRange = fuelRange >= 0 && fuelRange <= MAX_FUEL_RANGE ? (int) Math.round(fuelRange) : -1;
        try {
            readOptional(sample);
        } catch (Throwable ignored) {
            sample.telemetryStatus = "optional_read=unavailable";
        }
        return sample;
    }

    private static boolean validSoc(double percent) {
        return percent >= 0 && percent <= 100;
    }

    private static boolean validEnergy(double kwh) {
        return kwh > 0 && kwh < 150;
    }

    /** The last values as the car gave them, SDK errors included, for the report; of the odometer only whether it reads. */
    JSONObject givenValues() throws JSONException {
        return new JSONObject()
                .put("soc", given(givenSoc))
                .put("energy_kwh", given(givenEnergy))
                // Without CAN FD BYD's getter multiplies by 10, an SDK error too: it then comes as 10000 to 10030.
                .put("mileage", givenMileage >= 10000 && givenMileage <= 10030 ? "error_x10"
                        : givenMileage > 0 ? "ok" : given(givenMileage))
                .put("fuel_percent", given(givenFuel))
                .put("fuel_range", given(givenFuelRange));
    }

    private static Object given(double value) {
        return Double.isNaN(value) || Double.isInfinite(value) ? JSONObject.NULL : value;
    }

    /** Resolve optional methods once, without making them a battery-read dependency. */
    private void initOptional(Context context, Class<?> statisticClass) {
        if (optionalInitAttempted) return;
        optionalInitAttempted = true;
        totalConsumptionGetter = optionalMethod(statisticClass, "getTotalElecConPHMValue");
        recentConsumptionGetter = optionalMethod(statisticClass, "getLastElecConPHMValue");
        consumptionUnitGetter = optionalMethod(statisticClass, "getTotalElecConPhmUnit");
        speedGetter = optionalMethod(statisticClass, "getSpeedSignalVDisValue");
        fuelGetter = optionalMethod(statisticClass, "getFuelPercentageValue");
        fuelRangeGetter = optionalMethod(statisticClass, "getFuelDrivingRangeValue");
        try {
            Class<?> type = Class.forName("android.hardware.bydauto.instrument.BYDAutoInstrumentDevice");
            instrument = type.getMethod("getInstance", Context.class).invoke(null,
                    new ReadContext(context, INSTRUMENT_ALLOWED));
            if (instrument == null) {
                optionalInitStatus = "instrument_init=null";
                return;
            }
            speedUnitGetter = optionalMethod(type, "getSpeedUnit");
            mileageUnitGetter = optionalMethod(type, "getMileageUnit");
            optionalInitStatus = "instrument_init=ok";
        } catch (Throwable e) {
            instrument = null;
            // Unsupported firmware must not initialize this optional device every poll.
            optionalInitStatus = "instrument_init=unavailable";
        }
    }

    /**
     * The display speed alone for the speed on the map (any thread): km/h while its unit is known ({@link #speedUnit}),
     * else NaN. One SDK call on a car set to km; on another the unit is read again with it, so that a speed is never
     * converted by a unit the car no longer has. Never throws.
     */
    double speedKmh() {
        BydCarUnits.Speed unit = speedUnit;
        if (unit == null || Double.isNaN(unit.factor)) return Double.NaN;
        double speed = optionalNumber(speedGetter, statistic) * unit.factor;
        if (!unit.metric() && (optionalUnit(speedUnitGetter, instrument) != unit.speedCode
                || optionalUnit(mileageUnitGetter, instrument) != unit.mileageCode)) return Double.NaN;
        return Double.isFinite(speed) && speed >= 0 && speed <= 282 ? speed : Double.NaN;
    }

    /** Optional failures leave NaN values, never invalidate a fresh SOC/Wh reading. */
    private void readOptional(Sample sample) {
        sample.consumptionUnit = optionalUnit(consumptionUnitGetter, statistic);
        sample.speedUnit = optionalUnit(speedUnitGetter, instrument);
        sample.mileageUnit = optionalUnit(mileageUnitGetter, instrument);
        if (sample.consumptionUnit == METRIC_UNIT) {
            sample.totalConsumptionKwhPer100Km = validConsumption(
                    optionalNumber(totalConsumptionGetter, statistic));
            sample.recentConsumptionKwhPer100Km = validConsumption(
                    optionalNumber(recentConsumptionGetter, statistic));
        }
        boolean metric = sample.speedUnit == METRIC_UNIT && sample.mileageUnit == METRIC_UNIT;
        double speed = optionalNumber(speedGetter, statistic);
        if (Double.isFinite(speed) && speed >= 0 && speed <= 282) {
            if (metric) sample.speedKmh = speed;
            else sample.speedRaw = speed;
        }
        sample.telemetryStatus = optionalInitStatus
                + ";consumption_unit=" + sample.consumptionUnit
                + ";speed_unit=" + sample.speedUnit
                + ";mileage_unit=" + sample.mileageUnit
                + ";total=" + optionalStatus(totalConsumptionGetter, sample.totalConsumptionKwhPer100Km)
                + ";recent=" + optionalStatus(recentConsumptionGetter, sample.recentConsumptionKwhPer100Km)
                + ";speed=" + optionalStatus(speedGetter, sample.speedKmh);
    }

    private static Method optionalMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (Throwable e) {
            return null;
        }
    }

    private static double optionalNumber(Method method, Object target, Object... args) {
        if (method == null || target == null) return Double.NaN;
        try {
            Object value = invoke(method, target, args);
            return value instanceof Number ? ((Number) value).doubleValue() : Double.NaN;
        } catch (Throwable e) {
            return Double.NaN;
        }
    }

    private static int optionalUnit(Method method, Object target) {
        double value = optionalNumber(method, target);
        return Double.isFinite(value) && value >= 0 && value <= Integer.MAX_VALUE
                && value == Math.rint(value) ? (int) value : -1;
    }

    static double validConsumption(double value) {
        return Double.isFinite(value) && value > 0 && value <= 99.9 ? value : Double.NaN;
    }

    private static String optionalStatus(Method getter, double value) {
        return getter == null ? "missing" : Double.isFinite(value) ? "ok" : "unavailable";
    }

    static Object invoke(Method method, Object target, Object... args) throws Exception {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw e;
        }
    }

    static String describe(Throwable e) {
        while (e instanceof InvocationTargetException && e.getCause() != null) e = e.getCause();
        return e.getClass().getSimpleName() + ": " + e.getMessage();
    }

    /** Answers only the given SDK checks; everything else is the app's own context. */
    static final class ReadContext extends ContextWrapper {
        private final String[] allowed;

        ReadContext(Context base) {
            this(base, ALLOWED);
        }

        ReadContext(Context base, String[] allowed) {
            super(base);
            this.allowed = allowed;
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public void enforceCallingOrSelfPermission(String permission, String message) {
            for (String accepted : allowed) {
                if (accepted.equals(permission)) return;
            }
            super.enforceCallingOrSelfPermission(permission, message);
        }
    }
}
