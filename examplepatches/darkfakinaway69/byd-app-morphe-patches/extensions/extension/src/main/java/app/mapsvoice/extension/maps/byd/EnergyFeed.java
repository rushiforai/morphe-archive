package app.mapsvoice.extension.maps.byd;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;

/**
 * The car's battery for Maps' own electric-car planner (owner, 2026-12-19: only the stock planner's look and elements).
 * <p>
 * Maps plans for an electric car only with an energy model from the car maker (content://google_maps_energy/model). A BYD
 * head unit has none, so the patch connects Maps to this class instead:
 * <ul>
 * <li>{@link #attach}: Maps' Application, before any of Maps' code. The choice (BYD Settings → EV/Hybrid not Off, Maps'
 * main process) is made here once, so every hook gives the same answer all along;</li>
 * <li>{@link #connectorTypes}: Maps sees an electric car with a Type 2 plug;</li>
 * <li>{@link #energyListener}, {@link #energyAuthority}, {@link #energyPermission}: Maps creates its energy-model
 * listener for this app's own authority (Maps' package + {@link #AUTHORITY_SUFFIX}, served by EnergyModelProvider), without the car maker's permission;</li>
 * <li>{@link #resolveProvider}: Maps accepts that provider (it looks among system apps only);</li>
 * <li>{@link #ownsEnergyModel}, {@link #openEnergyModel}: Maps reads the model from here.</li>
 * </ul>
 * The battery comes from BYD Destroyer Services alone (get_car_info, API 9: battery_energy and battery_capacity in kWh;
 * Maps must be allowed there), every 10 s. A reading older than 30 s withdraws the model, so Maps never plans with an old
 * battery. Maps is told only when the model changes.
 * <p>
 * The rest of the model is the car itself ({@link Car}), picked by the battery size set in Services. Logcat tag
 * {@code MapsEnergyFeed}.
 */
@SuppressWarnings("unused")
public final class EnergyFeed {
    private static final String TAG = "MapsEnergyFeed";
    /** After Maps' package name: must match the provider the patch adds to the manifest (which names it the same way). */
    static final String AUTHORITY_SUFFIX = ".mapsvoice.byd.energy";
    /** This app's authority and model URI, set at {@link #decide}. */
    private static volatile String authority = AUTHORITY_SUFFIX;
    private static volatile Uri modelUri = Uri.EMPTY;
    private static final Uri SERVICES = Uri.parse("content://com.overlay.byd.destroyer.services.car");
    /** Maps' name for the Type 2 (AC) plug. */
    private static final String TYPE_2 = "MENNEKES";
    private static final long FIRST_READ_MS = 1_000, READ_EVERY_MS = 10_000, FRESH_MS = 30_000;

    /** Null until decided: at {@link #attach}, or at the first hook if Maps' Application was not reached. */
    private static volatile Boolean on;
    private static volatile Context context;
    private static volatile byte[] model;
    private static volatile long readAt = Long.MIN_VALUE / 2;
    private static volatile int percent = -1;
    /** The car's energy mode and its Save level, from the same reading (Services API 10; null and -1 without). */
    private static volatile String driveMode;
    private static volatile int carHold = -1;
    /** For fuel on arrival (HybridBattery): the battery in Wh and its size, and the car's own fuel and ranges. */
    private static volatile int energyWh = -1, capacityWh = -1, fuel = -1, rangeFuel = -1, rangeElectric = -1;
    /** Learned by BYD Destroyer Services while driving (API 12), NaN until it has enough: Wh/km and km/h on electricity, L/100 km in hybrid, the tank (L). */
    private static volatile double learnedWhPerKm = Double.NaN, learnedSpeed = Double.NaN, learnedFuelUse = Double.NaN, tank = Double.NaN,
            learnedEvFuelUse = Double.NaN;
    /** The road load Services learned from this car's driving (API 14, N and N per (m/s)²), NaN without. */
    private static volatile double roadRollingN = Double.NaN, roadDragN = Double.NaN;
    /** Since Services API 15: Google's road load without the time-bound loads, and those as watts (NaN without). */
    private static volatile double roadConstantN = Double.NaN, roadQuadraticN = Double.NaN, auxBaseW = Double.NaN,
            auxAcWPerC = Double.NaN, learnedWhPerLitre = Double.NaN;
    /** The climate from Services (API 15): A/C cooling (null: not reported), outside and set °C (null: not reported). */
    private static volatile Boolean acOn;
    private static volatile Integer outsideC, setC;
    private static volatile String lastNote;
    private static Handler reader;

    private EnergyFeed() {
    }

    // ---- The choice ----

    /** Maps' Application.attachBaseContext, first: decides for this process and starts reading. */
    public static void attach(Context base) {
        try {
            decide(base);
        } catch (Throwable t) {
            Log.w(TAG, "start failed", t);
        }
    }

    static boolean isOn() {
        Boolean o = on;
        if (o != null) return o;
        Context c = BydCar.context();
        return c != null && decide(c);
    }

    private static synchronized boolean decide(Context c) {
        if (on != null) return on;
        String process = Application.getProcessName();
        boolean yes = HybridBattery.mode(c) != HybridBattery.OFF && (process == null || process.equals(c.getPackageName()));
        authority = c.getPackageName() + AUTHORITY_SUFFIX;
        modelUri = Uri.parse("content://" + authority + "/model");
        on = yes;
        if (yes) {
            context = c;
            HandlerThread thread = new HandlerThread(TAG);
            thread.start();
            reader = new Handler(thread.getLooper());
            reader.postDelayed(EnergyFeed::read, FIRST_READ_MS);
        }
        Log.i(TAG, yes ? "on: Maps plans with the car's battery from BYD Destroyer Services" : "off");
        return yes;
    }

    /** The car's battery (%) from a fresh reading, -1 without one. */
    static int percent() {
        return fresh() ? percent : -1;
    }

    /**
     * The car's energy mode from a fresh reading (BYD's names via Services: ev, force_ev, hev, fuel, keep, stop), null
     * without one. "keep" is the car's Save mode.
     */
    static String driveMode() {
        return fresh() ? driveMode : null;
    }

    /** The battery level the car keeps in Save mode (%), from a fresh reading; -1 without one or out of range. */
    static int carHold() {
        int h = carHold;
        return fresh() && h >= 10 && h <= 100 ? h : -1;
    }

    /** The battery (Wh) and its size (Wh) from a fresh reading, -1 without one. */
    static int energyWh() {
        return fresh() ? energyWh : -1;
    }

    static int capacityWh() {
        return fresh() ? capacityWh : -1;
    }

    /** The car's fuel (%), fuel range and electric range (km) from a fresh reading, -1 without one. */
    static int fuel() {
        return fresh() ? fuel : -1;
    }

    static int rangeFuel() {
        return fresh() ? rangeFuel : -1;
    }

    static int rangeElectric() {
        return fresh() ? rangeElectric : -1;
    }

    /** Wh/km on electricity, learned by Services; NaN until it has enough driving. */
    static double learnedWhPerKm() {
        return fresh() ? learnedWhPerKm : Double.NaN;
    }

    /** L/100 km in hybrid mode, learned by Services; NaN until it has enough driving. */
    static double learnedFuelUse() {
        return fresh() ? learnedFuelUse : Double.NaN;
    }

    /** L/100 km while the car counts the km as electric (the engine helps at times), learned by Services (API 13); NaN without. */
    static double learnedEvFuelUse() {
        return fresh() ? learnedEvFuelUse : Double.NaN;
    }

    /** Wh of driving one litre gives with the battery at the kept level, learned by Services (API 14); NaN without. */
    static double learnedWhPerLitre() {
        return fresh() ? learnedWhPerLitre : Double.NaN;
    }

    /** The fuel tank (L), from Services; NaN without it. */
    static double tank() {
        return fresh() ? tank : Double.NaN;
    }

    private static boolean fresh() {
        return SystemClock.elapsedRealtime() - readAt <= FRESH_MS;
    }

    // ---- Injection points ----

    /** Every read of Maps' demo_ev_connector_types setting. */
    public static String connectorTypes(String original) {
        return isOn() ? TYPE_2 : original;
    }

    /** The energy-model listener factory's switch (at first: an electric car outside the system user). */
    public static boolean energyListener(boolean original) {
        return original || isOn();
    }

    /** The listener's authority (google_maps_energy). */
    public static String energyAuthority(String original) {
        return isOn() ? authority : original;
    }

    /** The permission Maps checks before reading (android.car.permission.CAR_ENERGY): none for this app's provider. */
    public static String energyPermission(String original) {
        return isOn() ? null : original;
    }

    /** Every provider lookup in Maps: unchanged, except this app's own authority is found though it isn't a system app. */
    public static ProviderInfo resolveProvider(PackageManager packageManager, String name, int flags) {
        if (isOn() && authority.equals(name)) flags &= ~PackageManager.MATCH_SYSTEM_ONLY;
        return packageManager.resolveContentProvider(name, flags);
    }

    /** The listener's read: whether it is this app's model (then {@link #openEnergyModel} answers, not Maps' resolver). */
    public static boolean ownsEnergyModel(Uri uri) {
        return isOn() && modelUri.equals(uri);
    }

    /** The model, or null without a fresh reading (Maps then withdraws it). */
    public static InputStream openEnergyModel(Uri uri) {
        byte[] m = model;
        return m == null || !fresh() ? null : new ByteArrayInputStream(m);
    }

    // ---- Reading BYD Destroyer Services ----

    private static void read() {
        try {
            Bundle car = null;
            try {
                car = context.getContentResolver().call(SERVICES, "get_car_info", null, null);
            } catch (Throwable missing) {
                note("BYD Destroyer Services can't be read (not installed?)");
            }
            if (car != null && !car.getBoolean("ok")) {
                note("BYD Destroyer Services: " + car.getString("message"));
            } else if (car != null) {
                double energy = car.getDouble("battery_energy", Double.NaN);
                double capacity = car.getDouble("battery_capacity", Double.NaN);
                if (!(capacity > 0)) {
                    note("BYD Destroyer Services has no battery size: a version with API 9 or newer is needed");
                } else if (!(energy >= 0)) {
                    note("the car's battery is unknown right now");
                } else {
                    int capacityWh = (int) Math.round(capacity * 1000);
                    int energyWh = (int) Math.min(capacityWh, Math.round(energy * 1000));
                    percent = Math.round(100f * energyWh / capacityWh);
                    driveMode = car.getString("drive_mode");
                    carHold = car.containsKey("battery_hold") ? car.getInt("battery_hold", -1) : -1;
                    EnergyFeed.energyWh = energyWh;
                    EnergyFeed.capacityWh = capacityWh;
                    fuel = car.getInt("fuel", -1);
                    rangeFuel = car.getInt("range_fuel", -1);
                    rangeElectric = car.getInt("range_electric", -1);
                    learnedWhPerKm = car.getDouble("learned_wh_per_km", Double.NaN);
                    learnedSpeed = car.getDouble("learned_ev_speed", Double.NaN);
                    learnedFuelUse = car.getDouble("learned_fuel_use", Double.NaN);
                    tank = car.getDouble("tank", Double.NaN);
                    learnedEvFuelUse = car.getDouble("learned_ev_fuel_use", Double.NaN);
                    roadRollingN = car.getDouble("road_rolling_n", Double.NaN);
                    roadDragN = car.getDouble("road_drag_n", Double.NaN);
                    roadConstantN = car.getDouble("road_constant_n", Double.NaN);
                    roadQuadraticN = car.getDouble("road_quadratic_n", Double.NaN);
                    auxBaseW = car.getDouble("aux_base_w", Double.NaN);
                    auxAcWPerC = car.getDouble("aux_ac_w_per_c", Double.NaN);
                    learnedWhPerLitre = car.getDouble("learned_wh_per_litre", Double.NaN);
                    acOn = car.containsKey("ac_on") ? car.getBoolean("ac_on") : null;
                    outsideC = car.containsKey("temp_outside") ? car.getInt("temp_outside") : null;
                    setC = car.containsKey("temp_set") ? car.getInt("temp_set") : null;
                    readAt = SystemClock.elapsedRealtime();
                    Car c = Car.forBattery(capacityWh);
                    Climate climate = new Climate(acOn, outsideC, setC);
                    if (roadConstantN > 0 && roadQuadraticN > 0 && auxBaseW >= 0 && auxAcWPerC >= 0) {
                        // Learned from this car's driving, in Google's own parts (Services API 15): the road load at the
                        // battery, and the car's own load and the A/C as watts over the trip's time.
                        show(c.model(energyWh, roadConstantN, roadQuadraticN, Car.LEARNED_LOSSES, auxBaseW, auxAcWPerC, climate));
                        note("learned: " + Math.round(roadConstantN) + " N + " + String.format(java.util.Locale.ROOT, "%.3f", roadQuadraticN)
                                + " N per (m/s)², " + Math.round(auxBaseW) + " W + A/C " + Math.round(auxAcWPerC) + " W per °C; " + climate);
                    } else if (roadRollingN > 0 && roadDragN > 0) {
                        // Services API 14: the car's own load and the A/C are already in the road load, at the usual speed.
                        show(c.model(energyWh, roadRollingN, roadDragN, Car.LEARNED_LOSSES, 0, 0, climate.withoutAc()));
                        note("road load learned: " + Math.round(roadRollingN) + " N + " + String.format(java.util.Locale.ROOT, "%.3f", roadDragN) + " N per (m/s)²");
                    } else {
                        double scale = c.scaleFor(learnedWhPerKm, learnedSpeed);
                        if (scale != 1) {
                            // Services API 12-13: scaled to the learned Wh/km, which holds everything.
                            show(c.model(energyWh, c.rollingN * scale, c.dragN * scale, Car.LEARNED_LOSSES, 0, 0, climate.withoutAc()));
                            note("road load × " + String.format(java.util.Locale.ROOT, "%.2f", scale)
                                    + " to match the learned " + Math.round(learnedWhPerKm) + " Wh/km at " + Math.round(learnedSpeed) + " km/h");
                        } else {
                            // Nothing learned yet: the car's published figures at the wheels, with typical losses and loads.
                            show(c.model(energyWh, c.rollingN, c.dragN, Car.ESTIMATED_LOSSES, Car.GUESS_BASE_W, Car.GUESS_AC_W_PER_C, climate));
                        }
                    }
                    note("battery " + energyWh + " of " + capacityWh + " Wh, mode " + driveMode + ", Save level " + carHold);
                }
            }
            if (!fresh()) show(null);
        } catch (Throwable t) {
            note("reading failed: " + t);
        }
        reader.postDelayed(EnergyFeed::read, READ_EVERY_MS);
    }

    /** Keeps [next] as Maps' model and tells Maps' listener, only when it changed. */
    private static void show(byte[] next) {
        if (Arrays.equals(model, next)) return;
        model = next;
        if (next == null) note("no fresh battery: Maps' model withdrawn");
        try {
            context.getContentResolver().notifyChange(modelUri, null);
        } catch (RuntimeException e) {
            Log.w(TAG, "Maps not told of the new model", e);
        }
    }

    private static void note(String text) {
        if (text.equals(lastNote)) return;
        lastNote = text;
        Log.i(TAG, text);
    }

    // ---- The car ----

    /**
     * What Maps needs to know about the car besides its battery: figures for the BYD Destroyer 05 (DM-i), by the two
     * batteries Services offers. The smaller (8.3 kWh, Dynamic) with a 132 kW motor and 3.3 kW AC charging, the larger
     * (18.3 kWh, Premium) with 145 kW and 6.6 kW. Mass: kerb weight plus a 75 kg driver. Road load: rolling resistance
     * 0.009 × weight; drag ½ · 1.2 kg/m³ · Cd 0.28 · 2.33 m² frontal area (1,837 × 1,495 mm body). Estimates from the
     * car's published size and weight, not measured.
     */
    static final class Car {
        final int capacityWh, massKg, motorW, chargingW;
        final float rollingN, dragN;

        private Car(int capacityWh, int massKg, int motorW, int chargingW) {
            this.capacityWh = capacityWh;
            this.massKg = massKg;
            this.motorW = motorW;
            this.chargingW = chargingW;
            this.rollingN = 0.009f * 9.81f * massKg;
            this.dragN = 0.5f * 1.2f * 0.28f * 2.33f;
        }

        /** The smaller battery's car up to 12 kWh, the larger's above (a size of one's own gets the nearer). */
        static Car forBattery(int capacityWh) {
            return capacityWh <= 12_000
                    ? new Car(capacityWh, 1_500 + 75, 132_000, 3_300)
                    : new Car(capacityWh, 1_620 + 75, 145_000, 6_600);
        }

        /**
         * Maps' energy model (protobuf): 1 vehicle {2 mass kg, 3 battery Wh, 4 capacity Wh, each as {1 value};
         * 9 motor W; 10 charging W}, 2 road load {1 rolling N, 2 per m/s, 3 per (m/s)², each as {1 float}}.
         */
        /**
         * How much to scale the road load so its Wh per km at the learned average speed [kmh] matches the [whPerKm]
         * Services learned while driving on electricity (1 without it). The road load alone gives Wh per km = force (N) /
         * 3.6; Maps may add losses of its own on top, so its figures can stay a little above the learned ones. Kept
         * between 0.5 and 3.
         */
        double scaleFor(double whPerKm, double kmh) {
            if (!(whPerKm > 0) || !(kmh > 0)) return 1;
            double v = kmh / 3.6;
            double modelWhPerKm = (rollingN + dragN * v * v) / 3.6;
            return Math.max(0.5, Math.min(3, whPerKm / modelWhPerKm));
        }

        /** Losses as fractions of the power: [0] driving, [1] braking (regen). */
        static final double[] LEARNED_LOSSES = {0, 0.3}, ESTIMATED_LOSSES = {0.12, 0.3};
        /** Before anything is learned: the car's own load and the A/C per °C (Services' starting guess). */
        static final double GUESS_BASE_W = 250, GUESS_AC_W_PER_C = 100;

        /**
         * Google's energy model (its VehicleEnergyModel, as BYD's DiCarServer carries it; speeds in m/s, powers in W):
         * 1 vehicle {2 mass, 3 battery Wh, 4 capacity Wh (each {1 mean}), 5 HVAC status (1 off, 2 on), 6 reference air
         * density kg/m³, 7 outside °C, 9 motor W, 10 charging W}; 2 road load {1 constant N, 2 per m/s, 3 per (m/s)²,
         * each {1 mean}}; 3 drivetrain losses {7 per speed: {1 m/s, 2 per power: {1 W (sint32), 2 loss {1 W}}}};
         * 7 drain by outside temperature: {1 °C, 2 HVAC W, 4 total W (each {1 mean})}.
         * <p>
         * [losses]: what the drivetrain loses, as fractions of the power when driving and braking. Learned figures are
         * measured at the battery, so they lose nothing more when driving; braking gets back 70% (a usual regen).
         * [baseW], [acWPerC]: the car's own load and the A/C per °C the outside is above the set temperature (at least 1
         * °C, as Services learns it); the A/C only while it cools. The air density is the outside air's, so Google keeps
         * the drag as learned.
         */
        byte[] model(int energyWh, double constantN, double quadraticN, double[] losses, double baseW, double acWPerC,
                Climate climate) {
            float outside = climate.outside();
            Proto vehicle = new Proto()
                    .message(2, new Proto().number(1, massKg))
                    .message(3, new Proto().number(1, energyWh))
                    .message(4, new Proto().number(1, capacityWh));
            if (climate.ac != null) vehicle.number(5, climate.ac ? 2 : 1);
            vehicle.decimal(6, Climate.airDensity(outside))
                    .decimal(7, outside)
                    .number(9, motorW)
                    .number(10, chargingW);
            Proto road = new Proto()
                    .message(1, new Proto().decimal(1, (float) constantN))
                    .message(2, new Proto().decimal(1, 0f))
                    .message(3, new Proto().decimal(1, (float) quadraticN));
            Proto drivetrain = new Proto();
            for (int speed = 0; speed <= 50; speed += 10) {
                Proto series = new Proto().decimal(1, speed);
                for (int kw : new int[]{-100, -75, -50, -25, 0, 25, 50, 75, 100, 150}) {
                    int watts = kw * 1000;
                    int loss = (int) Math.round(Math.abs(watts) * (watts < 0 ? losses[1] : losses[0]));
                    series.message(2, new Proto().signed(1, watts).message(2, new Proto().number(1, loss)));
                }
                drivetrain.message(7, series);
            }
            Proto model = new Proto().message(1, vehicle).message(2, road).message(3, drivetrain);
            for (int t = -10; t <= 45; t += 5) {
                int hvac = (int) Math.round(climate.cooling(t) ? acWPerC * Math.max(1, t - climate.set()) : 0);
                int total = (int) Math.round(baseW) + hvac;
                model.message(7, new Proto().decimal(1, t)
                        .message(2, new Proto().number(1, hvac))
                        .message(4, new Proto().number(1, total)));
            }
            return model.bytes();
        }
    }

    /**
     * The climate for Google's model: whether the A/C cools (null: not reported), the outside and the set temperature.
     * Without a reported outside temperature, the last one reported, else 30 °C; without a set one, 24 °C.
     */
    static final class Climate {
        private static volatile float lastOutside = 30f;
        final Boolean ac;
        private final Integer outside, set;

        Climate(Boolean ac, Integer outside, Integer set) {
            this.ac = ac;
            this.outside = outside;
            this.set = set;
            if (outside != null) lastOutside = outside;
        }

        Climate withoutAc() {
            return new Climate(false, outside, set);
        }

        float outside() {
            return outside != null ? outside : lastOutside;
        }

        int set() {
            return set != null ? set : 24;
        }

        /** Whether the A/C draws power at [t] °C outside: as reported; not reported, from 24 °C up (a hot climate). */
        boolean cooling(int t) {
            return ac != null ? ac : t >= 24;
        }

        /** Dry air at sea level, kg/m³. */
        static float airDensity(float celsius) {
            return (float) (101325.0 / (287.05 * (celsius + 273.15)));
        }

        @Override
        public String toString() {
            return "A/C " + (ac == null ? "?" : ac ? "on" : "off") + ", outside " + outside() + " °C, set " + set() + " °C";
        }
    }

    /** Writes protobuf fields: whole numbers, floats and nested messages. */
    static final class Proto {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        Proto number(int field, int value) {
            tag(field, 0);
            unsigned(value);
            return this;
        }

        /** A signed whole number (sint32: zigzag). */
        Proto signed(int field, int value) {
            tag(field, 0);
            unsigned((value << 1) ^ (value >> 31));
            return this;
        }

        Proto decimal(int field, float value) {
            tag(field, 5);
            int bits = Float.floatToIntBits(value);
            for (int i = 0; i < 4; i++) out.write(bits >> (8 * i));
            return this;
        }

        Proto message(int field, Proto inner) {
            byte[] b = inner.bytes();
            tag(field, 2);
            unsigned(b.length);
            out.write(b, 0, b.length);
            return this;
        }

        byte[] bytes() {
            return out.toByteArray();
        }

        private void tag(int field, int wireType) {
            unsigned(field << 3 | wireType);
        }

        private void unsigned(int value) {
            while ((value & ~0x7F) != 0) {
                out.write(value & 0x7F | 0x80);
                value >>>= 7;
            }
            out.write(value);
        }
    }
}
