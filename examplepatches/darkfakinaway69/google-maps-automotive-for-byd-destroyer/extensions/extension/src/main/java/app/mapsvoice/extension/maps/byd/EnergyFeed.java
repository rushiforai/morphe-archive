package app.mapsvoice.extension.maps.byd;

import android.app.Application;
import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * The car's battery for Maps' own electric-car planner (owner, 2026-12-19: only the stock planner's look and elements).
 * <p>
 * Maps plans with a battery only for an electric car whose maker's software gives it an energy model
 * (content://google_maps_energy/model). A BYD's gives none, so this class answers in that app's place, wherever Maps asks:
 * <ul>
 * <li>{@link #attach}: Maps starts. The choice (BYD Settings → EV/Hybrid not Off, Maps' main process) is made here once, so every
 * answer below agrees all along;</li>
 * <li>{@link #plug}: which plug the car has. A Type 2 one, so it is an electric car;</li>
 * <li>{@link #planner}, {@link #address}, {@link #permission}: whether to wait for a model, at which address (this app's own: Maps'
 * package + {@link #AUTHORITY_SUFFIX}, which EnergyModelProvider stands for) and with which permission (none);</li>
 * <li>{@link #provider}: which app is at that address (Maps only looks among the system's);</li>
 * <li>{@link #model}: the model itself.</li>
 * </ul>
 * Everything about the car comes from BYD Destroyer Services (owner, 2026-12-27: "Maps should only read the values given by Services"):
 * every 10 s {@code get_arrivals} (API 17) gives the battery, the energy model it learned from this car's driving, in Google's own
 * parts, and what a trip leaves of the battery and the fuel in the mode the car is in now ({@link #arrival}). It is told what Maps says the routes
 * take ({@link #seen}), holds that against what the car then really uses, and corrects its answer. There is no figure of the car's in
 * here, not even as a fallback: without a complete answer (Services too old, missing or not allowed) Maps has no battery to show, and BYD
 * Settings says why ({@link #source}). A reading older than 30 s withdraws the model, so Maps never plans with an old battery. Maps is told only
 * when the model changes. Logcat tag {@code MapsEnergyFeed}.
 */
@SuppressWarnings("unused")
public final class EnergyFeed {
    private static final String TAG = "MapsEnergyFeed";
    /** After Maps' package name: must match the provider the patch adds to the manifest (which names it the same way). */
    static final String AUTHORITY_SUFFIX = ".mapsvoice.byd.energy";
    /** This app's authority and model URI, set at {@link #decide}. */
    private static volatile String authority = AUTHORITY_SUFFIX;
    private static volatile Uri modelUri = Uri.EMPTY;
    private static final Uri SERVICES = Uri.parse("content://com.gil.byd.destroyer.services.car");
    /** Maps' name for the Type 2 (AC) plug. */
    private static final String TYPE_2 = "MENNEKES";
    private static final long FIRST_READ_MS = 1_000, READ_EVERY_MS = 10_000, FRESH_MS = 30_000;

    /** Null until decided: at {@link #attach}, or at the first hook if Maps' Application was not reached. */
    private static volatile Boolean on;
    private static volatile Boolean off;
    private static volatile Context context;
    private static volatile byte[] model;
    private static volatile long readAt = Long.MIN_VALUE / 2;
    /** Services' last answer; null before the first. */
    private static volatile Answer answer;
    /** What Services says its figures are based on, and why there are none (null: there are). */
    private static volatile String basis, problem = "Nothing from the car so far";
    private static volatile String lastNote;
    /** Everything the model needs from Services (its API 17, from 1.8.2.dev-8). */
    private static final String[] NEEDED = {"battery", "arrive_battery", "battery_energy", "battery_capacity", "road_only_n", "road_quadratic_n", "aux_base_w",
            "aux_ac_w_per_c", "ac_on", "temp_outside", "temp_set", "mass_kg", "motor_w", "charging_w", "loss_braking", "loss_speeds", "loss_watts"};
    /** What Maps said since the last question that routes take, in percent of the battery's size ({@link #seen}); guarded by itself. */
    private static final ArrayList<Integer> takes = new ArrayList<>();
    private static final int MOST_TAKES = 32;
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

    static boolean isOff() {
        Boolean o = off;
        if (o != null) return o;
        Context c = BydCar.context();
        if (c != null) decide(c);
        return Boolean.TRUE.equals(off);
    }

    private static synchronized boolean decide(Context c) {
        if (on != null) return on;
        String process = Application.getProcessName();
        int m = HybridBattery.mode(c);
        boolean mainProcess = process == null || process.equals(c.getPackageName());
        boolean yes = m == HybridBattery.SERVICES && mainProcess;
        boolean disabled = m == HybridBattery.OFF && mainProcess;
        authority = c.getPackageName() + AUTHORITY_SUFFIX;
        modelUri = Uri.parse("content://" + authority + "/model");
        if (yes) context = c;   // before [on]: whoever sees that may ask for it
        off = disabled;
        on = yes;
        if (yes) {
            HandlerThread thread = new HandlerThread(TAG);
            thread.start();
            reader = new Handler(thread.getLooper());
            reader.postDelayed(EnergyFeed::read, FIRST_READ_MS);
        }
        Log.i(TAG, yes ? "on: Maps plans with BYD Destroyer Services (auto EV/Hybrid)"
                : disabled ? "off: battery and range calculations disabled"
                : "google: using Google Maps' original calculator");
        return yes;
    }

    /** The battery now (%), and what a trip leaves of it and of the fuel, by the percent of the battery's size it takes (fuel null: not known). */
    private static final class Answer {
        final int percent;
        final int[] battery, fuel;
        final boolean ev;

        Answer(int percent, int[] battery, int[] fuel, boolean ev) {
            this.percent = percent;
            this.ev = ev;
            this.battery = battery;
            this.fuel = fuel;
        }
    }

    /** The car's battery (%) as Services said last, -1 before. */
    static int percent() {
        Answer a = answer;
        return a == null ? -1 : a.percent;
    }

    /** Services answered, and the car is a hybrid (also while its fuel can't be read); false before the first answer. */
    static boolean isHybrid() {
        Answer a = answer;
        return a != null && !a.ev;
    }

    /** Services answered, and the car is a full EV; false before the first answer. */
    static boolean isEv() {
        Answer a = answer;
        return a != null && a.ev;
    }

    /**
     * The same, also before the first answer: what it was the last time (a hybrid when never told). Maps asks some things only once,
     * while it starts, a second or more before Services answers.
     */
    static boolean isEvOrWas() {
        Answer a = answer;
        return a != null ? a.ev : HybridBattery.wasEv();
    }

    /** Maps' Application as given at its start, or null when not on. */
    static Context startContext() {
        return context;
    }

    /**
     * The battery and the fuel (%; -1: not known) on arrival, worked out by Services, when Maps' figure as for an electric car is [maps]; null without an
     * answer. Maps' figure only says how much energy the trip takes: the battery now minus it. Services' last answer counts until Maps
     * itself takes its figures away (the model is withdrawn after 30 s). A trip the fuel doesn't last for ends with nothing left (owner, 2026-12-28:
     * the 20% a hybrid keeps would look like arriving with it).
     */
    static int[] arrival(int maps) {
        Answer a = answer;
        if (a == null) return null;
        int takes = a.percent - maps;
        if (takes <= 0) return new int[]{maps, a.fuel == null ? -1 : a.fuel[0]};      // charged on the way
        if (runsOut(a, takes)) return new int[]{0, 0};
        int at = Math.min(takes, a.battery.length - 1);
        return new int[]{a.battery[at], a.fuel == null ? -1 : a.fuel[at]};
    }

    /** Services' lists end where the fuel does (its CarApi): a trip that takes this much can't be made. Never for a full EV, or a fuel level not known. */
    private static boolean runsOut(Answer a, int takes) {
        return a.fuel != null && takes >= a.fuel.length - 1 && a.fuel[a.fuel.length - 1] <= 0;
    }

    /** Maps shows [maps]% on arrival for a route: Services gets it with the next question, the latest last. */
    static void seen(int maps) {
        Answer a = answer;
        if (a == null || a.percent <= maps) return;
        Integer n = a.percent - maps;
        synchronized (takes) {
            takes.remove(n);
            takes.add(n);
            if (takes.size() > MOST_TAKES) takes.remove(0);
        }
    }

    /** What to tell Services with the next question; starts again from nothing. */
    private static Bundle told() {
        Bundle b = new Bundle();
        synchronized (takes) {
            int[] n = new int[takes.size()];
            for (int i = 0; i < n.length; i++) n[i] = takes.get(i);
            takes.clear();
            b.putIntArray("route_takes", n);
        }
        return b;
    }

    /** What Services works from, in its own words, or why there is nothing: for the settings page. */
    static String source() {
        if (!isOn()) return "Read once Maps has restarted";
        String b = basis, p = problem;
        return fresh() && b != null ? b : p != null ? p : "No reading from BYD Destroyer Services right now";
    }

    private static boolean fresh() {
        return SystemClock.elapsedRealtime() - readAt <= FRESH_MS;
    }

    // ---- Injection points: what Maps asks, answered here (null: as Maps has it) ----

    /** Maps' setting for the plugs of a car it only pretends to be in. */
    public static String plug() {
        return isOn() ? TYPE_2 : isOff() ? "" : null;
    }

    /** Whether Maps waits for an energy model: [maps] is its own answer. */
    public static boolean planner(boolean maps) {
        return isOn() || maps && !isOff();
    }

    /** Where it waits for one. */
    public static Uri address(Uri maps) {
        return isOn() ? modelUri : maps;
    }

    /** What it must be allowed to for that. */
    public static String permission(String maps) {
        return isOn() ? null : maps;
    }

    /** The app Maps found for the address of [name]. It finds only the system's, so not this one. */
    public static ProviderInfo provider(ProviderInfo found, String name) {
        if (found != null || !isOn() || !authority.equals(name)) return found;
        return context.getPackageManager().resolveContentProvider(name, 0);
    }

    /** What Maps reads at [address]: for this app's, the model as Services last gave it. Nothing in it takes the model away from Maps. */
    public static InputStream model(Uri address) {
        if (!isOn() || !modelUri.equals(address)) return null;
        byte[] now = model;
        return new ByteArrayInputStream(now != null && fresh() ? now : new byte[0]);
    }

    // ---- Reading BYD Destroyer Services ----

    private static void read() {
        try {
            Bundle car = null;
            String why = null;
            try {
                car = context.getContentResolver().call(SERVICES, "get_arrivals", null, told());
                if (car == null) why = "BYD Destroyer Services gives no answer";
            } catch (Throwable missing) {
                why = "BYD Destroyer Services can't be read. Is it installed?";
            }
            if (car != null && !car.getBoolean("ok")) {
                why = "unknown_method".equals(car.getString("error")) ? UPDATE : "BYD Destroyer Services: " + car.getString("message");
                car = null;
            }
            if (car != null) {
                for (String key : NEEDED) {
                    if (!car.containsKey(key)) {
                        why = UPDATE;
                        Log.i(TAG, "missing from Services: " + key);
                        car = null;
                        break;
                    }
                }
            }
            if (car != null) {
                int[] battery = car.getIntArray("arrive_battery"), fuel = car.getIntArray("arrive_fuel");
                basis = car.getString("message");
                // Services leaves the fuel out for a full EV, but also while a hybrid doesn't report it: its message tells which.
                boolean ev = fuel == null && basis != null && basis.startsWith(EV_MESSAGE);
                answer = new Answer(car.getInt("battery"), battery, fuel != null && fuel.length == battery.length ? fuel : null, ev);
                HybridBattery.rememberEv(ev);
                readAt = SystemClock.elapsedRealtime();
                show(Model.of(car));
                note("battery " + percent() + "%, arrivals for trips up to " + (battery.length - 1) + "% of the battery" + (fuel == null ? ", fuel not known" : "")
                        + ". " + basis);
            } else note(why);
            problem = why;
            if (!fresh()) show(null);
        } catch (Throwable t) {
            note("reading failed: " + t);
        }
        reader.postDelayed(EnergyFeed::read, READ_EVERY_MS);
    }

    /** How Services' message starts for a full EV (its CarInfo.arrivals). */
    private static final String EV_MESSAGE = "Electric (EV)";
    private static final String UPDATE = "Update BYD Destroyer Services: this Maps needs 1.8.2 or newer";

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

    // ---- Google's model ----

    /** Services' figures, put in the form Maps reads. Nothing about the car is decided here. */
    static final class Model {
        private Model() {
        }

        /**
         * Google's energy model (its VehicleEnergyModel, as BYD's DiCarServer carries it; speeds in m/s, powers in W):
         * 1 vehicle {2 mass, 3 battery Wh, 4 capacity Wh (each {1 mean}), 5 HVAC status (1 off, 2 on), 6 reference air
         * density kg/m³, 7 outside °C, 9 motor W, 10 charging W}; 2 road load {1 constant N, 2 per m/s, 3 per (m/s)²,
         * each {1 mean}}; 3 drivetrain losses {7 per speed: {1 m/s, 2 per power: {1 W (sint32), 2 loss {1 W}}}};
         * 7 drain by outside temperature: {1 °C, 2 HVAC W, 4 total W (each {1 mean})}.
         * <p>
         * Services' figures are measured at the battery, so driving loses nothing more; braking loses {@code loss_braking} of its energy. What
         * stopping and speeding up again costs goes by the road's speed ({@code loss_speeds}, {@code loss_watts}): much in town, little on a highway. The
         * A/C draws its watts per °C the outside is above the set temperature (at least 1 °C, as Services learns it), while it is on. The air
         * density is the outside air's (dry, at sea level), so Google keeps the drag as learned.
         */
        static byte[] of(Bundle car) {
            int capacityWh = (int) Math.round(car.getDouble("battery_capacity") * 1000);
            int energyWh = (int) Math.min(capacityWh, Math.round(car.getDouble("battery_energy") * 1000));
            boolean ac = car.getBoolean("ac_on");
            int outside = car.getInt("temp_outside"), set = car.getInt("temp_set");
            double braking = car.getDouble("loss_braking"), baseW = car.getDouble("aux_base_w"), acWPerC = car.getDouble("aux_ac_w_per_c");
            ArrayList<byte[]> model = new ArrayList<>();
            model.add(part(1,
                    part(2, whole(1, car.getInt("mass_kg"))),
                    part(3, whole(1, energyWh)),
                    part(4, whole(1, capacityWh)),
                    whole(5, ac ? 2 : 1),
                    real(6, 101325.0 / (287.05 * (outside + 273.15))),
                    real(7, outside),
                    whole(9, car.getInt("motor_w")),
                    whole(10, car.getInt("charging_w"))));
            model.add(part(2,
                    part(1, real(1, car.getDouble("road_only_n"))),
                    part(2, real(1, 0)),
                    part(3, real(1, car.getDouble("road_quadratic_n")))));
            double[] speeds = car.getDoubleArray("loss_speeds"), stops = car.getDoubleArray("loss_watts");
            ArrayList<byte[]> drivetrain = new ArrayList<>();
            for (int i = 0; i < speeds.length; i++) {
                ArrayList<byte[]> speed = new ArrayList<>();
                speed.add(real(1, speeds[i]));
                for (int kw : new int[]{-100, -75, -50, -25, 0, 25, 50, 75, 100, 150}) {
                    int watts = kw * 1000;
                    int loss = (int) Math.round(Math.max(0, stops[i]) + (watts < 0 ? -watts * braking : 0));
                    speed.add(part(2, either(1, watts), part(2, whole(1, loss))));
                }
                drivetrain.add(part(7, speed.toArray(new byte[0][])));
            }
            model.add(part(3, drivetrain.toArray(new byte[0][])));
            for (int t = -10; t <= 45; t += 5) {
                int hvac = (int) Math.round(ac ? acWPerC * Math.max(1, t - set) : 0);
                int total = (int) Math.round(baseW) + hvac;
                model.add(part(7, real(1, t), part(2, whole(1, hvac)), part(4, whole(1, total))));
            }
            return together(model.toArray(new byte[0][]));
        }

        // Google's way of writing it (protobuf): each value after a number that says which it is and how it is written.

        /** A whole number that is never below 0. */
        private static byte[] whole(int which, int value) {
            return together(digits(which * 8L), digits(value & 0xFFFFFFFFL));
        }

        /** One that can be: 0, -1, 1, -2, 2... are written as 0, 1, 2, 3, 4... */
        private static byte[] either(int which, int value) {
            return whole(which, value < 0 ? -2 * value - 1 : 2 * value);
        }

        private static byte[] real(int which, double value) {
            return together(digits(which * 8L + 5), ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat((float) value).array());
        }

        /** Values that belong together. */
        private static byte[] part(int which, byte[]... values) {
            byte[] inside = together(values);
            return together(digits(which * 8L + 2), digits(inside.length), inside);
        }

        /** [value] in digits of 7 bits, the smallest first; the top bit says that more follow. */
        private static byte[] digits(long value) {
            int count = 1;
            while (value >> 7 * count > 0) count++;
            byte[] digits = new byte[count];
            for (int i = 0; i < count; i++) digits[i] = (byte) (value >> 7 * i & 127 | (i + 1 < count ? 128 : 0));
            return digits;
        }

        private static byte[] together(byte[]... pieces) {
            int size = 0;
            for (byte[] piece : pieces) size += piece.length;
            ByteBuffer all = ByteBuffer.allocate(size);
            for (byte[] piece : pieces) all.put(piece);
            return all.array();
        }
    }
}
