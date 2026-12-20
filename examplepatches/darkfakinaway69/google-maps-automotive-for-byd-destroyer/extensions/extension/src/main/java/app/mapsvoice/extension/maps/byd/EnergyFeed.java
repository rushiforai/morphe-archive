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
 * <li>{@link #attach}: Maps' Application, before any of Maps' code. The choice (BYD Settings → Battery not Off, Maps'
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
                    readAt = SystemClock.elapsedRealtime();
                    show(Car.forBattery(capacityWh).model(energyWh));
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
        byte[] model(int energyWh) {
            Proto vehicle = new Proto()
                    .message(2, new Proto().number(1, massKg))
                    .message(3, new Proto().number(1, energyWh))
                    .message(4, new Proto().number(1, capacityWh))
                    .number(9, motorW)
                    .number(10, chargingW);
            Proto road = new Proto()
                    .message(1, new Proto().decimal(1, rollingN))
                    .message(2, new Proto().decimal(1, 0f))
                    .message(3, new Proto().decimal(1, dragN));
            return new Proto().message(1, vehicle).message(2, road).bytes();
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
