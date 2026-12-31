package app.morphe.extension.maps.patches;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectStreamException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Battery on arrival for fully electric BYD cars with DiLink 3. A worker reads the battery from BYD's own SDK and gives
 * Maps an energy model of this car, as a car connected through Android Auto does; Maps then plans the energy of its
 * routes. It runs only in Maps' main process on a BYD car, and only while Maps is open or navigating. Without a fresh
 * reading Maps gets nothing from here.
 */
@SuppressWarnings("unused")
public final class BydBatteryPatch {
    private static final String TAG = "MorpheBydBattery";
    private static final String STATISTIC_DEVICE = "android.hardware.bydauto.statistic.BYDAutoStatisticDevice";
    /** Maps' own service, in the foreground while it navigates. */
    private static final String NAVIGATION_SERVICE = "com.google.android.libraries.geo.navcore.service.base.NavigationService";
    /** DiCarServer, whose energy tables ({@link BydVehicleEnergyFile}) are read where they are. */
    private static final String DICAR_PACKAGE = "com.byd.car.server";
    private static final long POLL_MS = 10000, FRESH_MS = 30000;
    /** Reading goes on this long after Maps' last screen closed: turning the display closes a screen and opens it again. */
    private static final long CLOSED_MS = 15000;
    /** Two readings further apart than this do not show where a percent began. */
    private static final long STEP_GAP_MS = 25000;
    /** Smaller batteries are plug-in hybrids', which Maps would plan as if they could not drive on. */
    private static final int MIN_BEV_WH = 26000;
    /** A stored table stays unless another fits better by more than this, as the measured capacity moves a little. */
    private static final int TABLE_MARGIN_WH = 3000;
    /** Looks for a table, one per reading, before the car's average consumption is used for good. */
    private static final int TABLE_TRIES = 3;
    /**
     * Energy use sent to Maps against BYD's table. For 41 recorded Dolphin trips of 20 km or more the table as it is
     * gives an arrival 1.6 points too high on average, this factor 1.3 points too low: arriving with a little more than
     * shown is the safe side.
     */
    private static final double ENERGY_FACTOR = 1.15;
    /** The Dolphin's model id with its table; only its motor power and charging rate (W) are known. */
    private static final String MODEL_PROPERTY = "persist.sys.vehicle_40d_code", DOLPHIN_MODEL = "186", DOLPHIN_TABLE = "420_1.bin";
    private static final int DOLPHIN_MOTOR_W = 70000, DOLPHIN_CHARGING_W = 60000;

    private static final String PREFERENCES = "morphe_byd_battery";
    private static final String KEY_ENERGY_USE = "energy_use_percent", KEY_TABLE = "byd_table", KEY_CAPACITY = "capacity_wh",
            KEY_STEP_SOC = "soc_step", KEY_STEP_WH = "soc_step_wh", KEY_STEP_DOWN = "soc_step_down";

    /** What Maps has until the next reading, or until the worker withdraws it. */
    private static final class Reading {
        final Object model;
        final double soc;
        final int energyWh, outsideC;
        final String source;
        final long at = SystemClock.elapsedRealtime();

        Reading(Object model, double soc, int energyWh, int outsideC, String source) {
            this.model = model;
            this.soc = soc;
            this.energyWh = energyWh;
            this.outsideC = outsideC;
            this.source = source;
        }

        boolean fresh() {
            return SystemClock.elapsedRealtime() - at <= FRESH_MS;
        }
    }

    private static final Runnable POLL = BydBatteryPatch::poll;
    /** Maps' providers of an energy model that publish ours; guarded by itself. */
    private static final List<WeakReference<Object>> providers = new ArrayList<>();
    private static volatile Handler worker;
    private static volatile Reading reading;
    private static volatile boolean hybrid;
    private static volatile int energyUse;
    /** Maps' screens that are not closed, in sight or not. Written on the main thread only. */
    private static volatile int screens;
    private static Application app;

    // Worker thread only.
    private static final BydEnergyReader reader = new BydEnergyReader();
    private static final BydSocFraction socFraction = new BydSocFraction();
    private static BydOutsideTemperature outside;
    private static BydVehicleEnergyFile table;
    private static int tableTries;
    private static double lastSoc = Double.NaN;
    private static long lastReadAt, inUseAt;
    // What the last model said (steady).
    private static double sentCapacityWh, sentOutsideC, sentConsumption;

    private BydBatteryPatch() {
    }

    /** Called first in Maps' Application.onCreate. */
    public static void onApplicationCreate(Application application) {
        try {
            if (worker != null || !bydCar()) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    && !application.getPackageName().equals(Application.getProcessName())) return;
            Class.forName(STATISTIC_DEVICE);
            app = application;
            HandlerThread thread = new HandlerThread(TAG, Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            Handler handler = new Handler(thread.getLooper());
            BydBatteryLog.start(application, handler);
            handler.post(BydBatteryPatch::restore);
            application.registerActivityLifecycleCallbacks(new Screens());
            worker = handler;
        } catch (Throwable error) {
            Log.w(TAG, "not started: " + BydEnergyReader.describe(error));
        }
    }

    /** Called when Maps has created a provider: a reading that is already there is published at once. */
    public static void registerProvider(Object provider) {
        if (worker == null) return;
        synchronized (providers) {
            providers.add(new WeakReference<>(provider));
        }
        if (reading != null) publish(provider);
        if (fresh() == null) wake();
    }

    /**
     * What a provider publishes in place of {@code original}, Maps' own choice (null for nothing). Called under the
     * provider's lock, so it only reads.
     */
    public static Object envelope(Object original) {
        Reading current = reading;
        if (current == null) return original;
        try {
            return BydMapsBridge.envelope(current.model);
        } catch (Throwable error) {
            BydBatteryLog.add("envelope_error", BydEnergyReader.describe(error));
            return original;
        }
    }

    /**
     * The battery level a route preview starts from unless the driver has set one there, -1 for Maps' own. While Maps
     * has our model this is always its level, however old: Maps would plan with this car's battery at 90%.
     */
    public static int previewBatteryPercent() {
        Reading current = reading;
        return current == null ? -1 : (int) Math.round(current.soc);
    }

    static boolean ready() {
        return fresh() != null;
    }

    private static Reading fresh() {
        Reading current = reading;
        return current != null && current.fresh() ? current : null;
    }

    // For the setting.

    /** Whether this is a BYD car whose battery can be read. */
    static boolean available() {
        return worker != null;
    }

    static int energyUse() {
        return energyUse;
    }

    /** Percent more (or less) energy than the standard; Maps uses it from its next route request. */
    static void setEnergyUse(int percent) {
        Handler handler = worker;
        if (handler == null) return;
        energyUse = percent;
        handler.post(() -> preferences().edit().putInt(KEY_ENERGY_USE, percent).apply());
        wake();
    }

    static String status() {
        Reading current = fresh();
        if (current == null) {
            return hybrid ? "This battery is a plug-in hybrid's. Battery on arrival works on fully electric cars only."
                    : "No battery reading from the car yet.";
        }
        StringBuilder text = new StringBuilder(String.format(Locale.ROOT, "Battery now: %d%% (%.1f kWh)",
                Math.round(current.soc), current.energyWh / 1000.0));
        if (current.outsideC != BydOutsideTemperature.UNAVAILABLE) text.append("\nOutside: ").append(current.outsideC).append(" °C");
        return text.append("\nEnergy model: ").append(current.source).toString();
    }

    // Worker thread.

    private static void restore() {
        try {
            SharedPreferences stored = preferences();
            energyUse = stored.getInt(KEY_ENERGY_USE, 0);
            socFraction.restore(stored.getInt(KEY_STEP_SOC, -1), stored.getInt(KEY_STEP_WH, 0), stored.getBoolean(KEY_STEP_DOWN, true));
        } catch (RuntimeException error) {
            BydBatteryLog.add("restore_error", BydEnergyReader.describe(error));
        }
    }

    private static void wake() {
        Handler handler = worker;
        if (handler == null) return;
        handler.removeCallbacks(POLL);
        handler.post(POLL);
    }

    private static void poll() {
        // Before looking, so that a wake during this poll still gets a poll of its own.
        worker.removeCallbacks(POLL);
        boolean active = false;
        try {
            long now = SystemClock.elapsedRealtime();
            // A screen out of sight counts: it may hold an open route preview, which would load again without the model.
            if (screens > 0 || navigating()) inUseAt = now;
            active = inUseAt != 0 && now - inUseAt <= CLOSED_MS;
            if (active) read();
        } catch (Throwable error) {
            BydBatteryLog.add("read_error", BydEnergyReader.describe(error));
        }
        Reading current = reading;
        if (current != null && (!active || !current.fresh())) withdraw(active ? "stale" : "not_in_use");
        if (active) worker.postDelayed(POLL, POLL_MS);
    }

    private static void read() throws Exception {
        if (!reader.ready()) BydBatteryLog.add("reader", reader.init(app));
        BydEnergyReader.Sample sample = reader.read();
        if (sample == null) {
            BydBatteryLog.add("sample", "unavailable");
            return;
        }
        if (outside == null) {
            outside = new BydOutsideTemperature();
            BydBatteryLog.add("outside", outside.init(app));
        }
        int current = (int) Math.round(sample.energy * 1000);
        int capacityWh = capacity(sample.soc, current);
        lastSoc = sample.soc;
        lastReadAt = sample.elapsed;
        if (capacityWh == 0) {
            withdraw("capacity_unknown");
            return;
        }
        hybrid = capacityWh < MIN_BEV_WH;
        if (hybrid) {
            withdraw("small_battery=" + capacityWh);
            return;
        }
        if (table == null && tableTries < TABLE_TRIES) {
            tableTries++;
            table = chooseTable(capacityWh);
        }
        int outsideC = outside.read();
        double factor = ENERGY_FACTOR * (100 + energyUse) / 100;
        // Up to 1% off, a fifth of a point for an arrival at 20%; never less than the energy in it.
        sentCapacityWh = Math.max(current, steady(sentCapacityWh, capacityWh, capacityWh * 0.01));
        byte[] car = null;
        String source = null;
        if (table != null) {
            try {
                boolean dolphin = DOLPHIN_TABLE.equals(table.name) && DOLPHIN_MODEL.equals(systemProperty(MODEL_PROPERTY));
                sentOutsideC = steady(sentOutsideC,
                        outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : Math.round(table.fileExternalTemp), 1);
                car = table.encode(table.fileMassKg, current, (int) sentCapacityWh, (int) sentOutsideC,
                        dolphin ? DOLPHIN_MOTOR_W : 0, dolphin ? DOLPHIN_CHARGING_W : 0, factor);
                source = "BYD's own (" + table.table() + ")";
            } catch (IOException | RuntimeException error) {
                BydBatteryLog.add("table_error", BydEnergyReader.describe(error));
            }
        }
        if (car == null) {
            double consumption = BydSimpleModel.consumption(sample.recentConsumptionKwhPer100Km, sample.totalConsumptionKwhPer100Km);
            sentConsumption = steady(sentConsumption, consumption, consumption * 0.02);
            car = BydSimpleModel.encode(current, (int) sentCapacityWh, sentConsumption, factor);
            source = String.format(Locale.ROOT, "the car's average, %.1f kWh/100 km", sentConsumption);
        }
        reading = new Reading(BydMapsBridge.model(car), sample.soc, current, outsideC, source);
        BydBatteryLog.add("sample", "soc=" + sample.soc + ";wh=" + current + ";capacity_wh=" + capacityWh + ";sent_wh="
                + (int) sentCapacityWh + ";outside_c="
                + (outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : "none") + ";km=" + sample.mileage / 10.0
                + ";factor=" + String.format(Locale.ROOT, "%.3f", factor) + ";model=" + source);
        publish();
    }

    /**
     * The value sent before while the new one is this close to it. Maps compares its route requests, and an open preview
     * whose car has changed loads its routes again when the driver comes back to it, losing the one they had chosen.
     */
    private static double steady(double sent, double now, double margin) {
        return Math.abs(now - sent) <= margin ? sent : now;
    }

    /**
     * The battery's capacity that makes Maps show the car's own percent, 0 when unknown. BYD reports whole percents and
     * Maps rounds down, so the energy is placed inside its percent: where the energy used since the percent began says
     * ({@link BydSocFraction}), else in the middle. Below 10% a whole percent is too coarse and the capacity measured
     * before is used.
     */
    private static int capacity(double soc, int energyWh) {
        boolean consecutive = lastReadAt != 0 && SystemClock.elapsedRealtime() - lastReadAt <= STEP_GAP_MS;
        if (socFraction.observe(consecutive ? lastSoc : Double.NaN, soc, energyWh)) {
            preferences().edit().putInt(KEY_STEP_SOC, socFraction.soc()).putInt(KEY_STEP_WH, socFraction.entryWh())
                    .putBoolean(KEY_STEP_DOWN, socFraction.fromAbove()).apply();
        }
        int stored = preferences().getInt(KEY_CAPACITY, 0);
        double capacity = stored;
        if (soc >= 10) {
            double percent = soc;
            if (soc < 100 && soc == Math.rint(soc)) {
                double fraction = socFraction.fraction(soc, energyWh, energyWh / (soc + BydSocFraction.MIDPOINT));
                percent += Double.isNaN(fraction) ? BydSocFraction.MIDPOINT : fraction;
            }
            capacity = energyWh * 100.0 / percent;
        } else if (stored == 0) {
            return 0;
        }
        if (!(capacity >= 5000 && capacity <= 150000 && energyWh <= capacity + 500)) {
            throw new IllegalArgumentException("inconsistent SOC " + soc + " and energy " + energyWh);
        }
        int capacityWh = Math.max(energyWh, (int) Math.round(capacity));
        // From half full up the whole percents and 100 Wh steps leave about 1% of error.
        if (soc >= 10 && (stored == 0 || soc >= 50 && Math.abs(capacityWh - stored) > 500)) {
            preferences().edit().putInt(KEY_CAPACITY, capacityWh).apply();
        }
        return capacityWh;
    }

    /** BYD's table for this battery size, null for none: the stored one unless another fits clearly better. */
    private static BydVehicleEnergyFile chooseTable(int capacityWh) {
        AssetManager assets;
        try {
            assets = app.createPackageContext(DICAR_PACKAGE, 0).getAssets();
        } catch (Throwable error) {
            BydBatteryLog.add("table", "none;" + BydEnergyReader.describe(error));
            return null;
        }
        List<BydVehicleEnergyFile> tables = new ArrayList<>();
        // A table that is there but could not be read this time: the choice is not stored.
        boolean failed = false;
        for (String[] group : BydVehicleEnergyFile.TABLES) {
            boolean read = false, broken = false;
            for (String name : group) {
                try {
                    tables.add(open(assets, name + ".bin"));
                    read = true;
                    break;
                } catch (Throwable error) {
                    broken |= error instanceof IOException && !(error instanceof FileNotFoundException)
                            && !(error instanceof ObjectStreamException);
                    BydBatteryLog.add("table_" + name, BydEnergyReader.describe(error));
                }
            }
            failed |= broken && !read;
        }
        if (tables.isEmpty()) return null;
        String storedName = preferences().getString(KEY_TABLE, null);
        int stored = -1;
        int[] capacities = new int[tables.size()];
        for (int i = 0; i < tables.size(); i++) {
            capacities[i] = tables.get(i).fileCapacityWh;
            if (tables.get(i).table().equals(storedName)) stored = i;
        }
        BydVehicleEnergyFile chosen = tables.get(BydVehicleEnergyFile.chooseTable(capacities, stored, capacityWh, TABLE_MARGIN_WH));
        if (chosen.lacksDcCurve()) {
            try {
                chosen.borrowDcCurves(open(assets, BydVehicleEnergyFile.DC_CURVE_TABLE));
            } catch (Throwable error) {
                BydBatteryLog.add("table_dc_curve", BydEnergyReader.describe(error));
            }
        }
        if (!failed && !chosen.table().equals(storedName)) preferences().edit().putString(KEY_TABLE, chosen.table()).apply();
        BydBatteryLog.add("table", chosen.describe() + ";for_wh=" + capacityWh);
        return chosen;
    }

    private static BydVehicleEnergyFile open(AssetManager assets, String name) throws IOException {
        try (InputStream in = assets.open(name)) {
            return BydVehicleEnergyFile.read(in, name);
        }
    }

    private static void withdraw(String reason) {
        if (reading == null) return;
        reading = null;
        BydBatteryLog.add("withdrawn", reason);
        publish();
    }

    private static void publish() {
        List<Object> targets = new ArrayList<>();
        synchronized (providers) {
            for (Iterator<WeakReference<Object>> iterator = providers.iterator(); iterator.hasNext(); ) {
                Object target = iterator.next().get();
                if (target == null) iterator.remove();
                else targets.add(target);
            }
        }
        BydBatteryLog.add("providers", String.valueOf(targets.size()));
        for (Object target : targets) publish(target);
    }

    private static void publish(Object provider) {
        try {
            BydMapsBridge.publish(provider);
        } catch (Throwable error) {
            BydBatteryLog.add("publish_error", BydEnergyReader.describe(error));
        }
    }

    /** Whether Maps navigates in the background; Android lists only the app's own services here. */
    @SuppressWarnings("deprecation")
    private static boolean navigating() {
        ActivityManager manager = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (service.foreground && NAVIGATION_SERVICE.equals(service.service.getClassName())) return true;
        }
        return false;
    }

    private static SharedPreferences preferences() {
        return app.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static String systemProperty(String name) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, name);
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    private static boolean bydCar() {
        return byd(Build.MANUFACTURER) || byd(Build.BRAND) || byd(Build.MODEL);
    }

    private static boolean byd(String value) {
        return value != null && value.regionMatches(true, 0, "BYD", 0, 3);
    }

    /** Counts Maps' screens, and reads the car at once when Maps comes into sight. */
    private static final class Screens implements Application.ActivityLifecycleCallbacks {
        private int started;

        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
            screens = screens + 1;
        }

        @Override
        public void onActivityStarted(Activity activity) {
            if (started++ == 0) wake();
        }

        @Override
        public void onActivityStopped(Activity activity) {
            started--;
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            screens = screens - 1;
        }
    }
}
