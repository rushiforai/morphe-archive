package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ObjectStreamException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.shared.Utils;

/**
 * BYD battery for Maps' EV routing.
 * <p>
 * The AAOS build gets a car's energy model from an OEM ContentProvider: its listener reads an
 * energy-model proto from content://google_maps_energy/model, converts it to the model it attaches
 * to route requests, and withdraws the model when the provider returns nothing. On the Dolphin
 * (DiLink 3, no automotive feature) Maps sees no EV and creates no listener. While this is on, Maps
 * Car acts as that OEM source:
 * <ul>
 * <li>Maps' demo EV vehicle reports a BEV with Type 2 and CCS2 connectors ({@link #connectorTypes});</li>
 * <li>the listener uses this app's authority and needs no car permission ({@link #energyAuthority},
 * {@link #energyPermission}); Maps accepts the in-app provider ({@link #resolveProvider});</li>
 * <li>a worker reads the battery every 10 s, from the BYD SDK on DiLink 3 or, on DiLink 5, which has
 * none, from the TS car adapter ({@link TsEnergyReader}), and Maps reads the encoded model
 * ({@link #openEnergyModel}). A reading is fresh for 30 s; then the model is withdrawn.</li>
 * </ul>
 * The model is built from one of BYD DiCarServer's energy-model files as DiCarServer
 * builds one ({@link BydVehicleEnergyFile}), with this car's battery and outside temperature. The file
 * is the table whose own capacity is nearest the car's (420_1, 81_1 or 128_2; the one stored at an earlier start stays
 * unless another is clearly nearer, {@link #loadEnergyFile}), so other BYD cars get a table of their size; a road load
 * stored in km/h units is used in m/s; 81_1, which has AC charging curves only, also gets 420_1's DC curve. Charging curves are sent
 * to full, as Google's fields read (BYD stores them from empty). The mass is the table's, which includes the driver, plus the people the
 * user picks in the dialog. With 420_1, the Dolphin Standard Range's table, on the Dolphin (model id
 * 186) the Dolphin's motor power and charging rate are sent too. If no file can be used, Maps gets a fallback model: the road load
 * scaled to the learned consumption, and that curve times a traction factor measured against Maps' own
 * forecasts as with a table ({@link #encodeFallback}). With a file the learned consumption is only shown, for comparison.
 * Read-only: no ADB, no shell, no raw binder calls, no vehicle writes. Maps' uploads of the battery
 * percentage and of the model to the account need the car permission this app never holds; both go
 * while the dialog's Battery on the phone switch is on, the default ({@link PhoneBattery}).
 * <p>
 * On by default with the BYD SDK (DiLink 3) on the tested Dolphin (model id 186), on the reported models and, from
 * 0.2.0, on other models where BYD's DiCarServer tables are installed, unless the car's own data was found too far
 * from its table ({@link #checkMismatch}); off on DiLink 5, with an "untested" notice; the Settings row's choice is kept
 * and wins. Active only in the main process of such a car. Otherwise
 * every injection point returns the original value. A new choice applies after the app restarts,
 * because Maps reads the vehicle type and creates its listeners when it starts.
 * <p>
 * A plug-in hybrid (DiLink 3) gets its battery and fuel level only, and Maps nothing ({@link BydHybrid}).
 */
@SuppressWarnings("unused")
public final class BydBatteryPatch {
    private static final String TAG = "MorpheBydBattery";
    static final String PREFERENCES = "morphe_byd_battery";
    private static final String KEY_ENABLED = "enabled";
    private static final String BYD_SDK_CLASS = "android.hardware.bydauto.statistic.BYDAutoStatisticDevice";
    /** Connector names Maps' demo EV vehicle parses: Type 2 AC and CCS2 DC of the Thai Dolphin. */
    private static final String CONNECTORS = "MENNEKES,COMBO_2";
    /** Must match the provider authority the patch adds to the manifest. */
    private static final String AUTHORITY_SUFFIX = ".morphe_byd_energy";
    private static final String MODEL_PATH = "model";
    private static final long START_DELAY_MS = 1000, HUD_WAIT_MS = 250, POLL_MS = 10000, FRESH_MS = 30000, DIALOG_REFRESH_MS = 2000;
    /** The battery health and temperatures (dialog and report only): how often each is read. */
    private static final long HEALTH_EVERY_MS = 30 * 60 * 1000, TEMPERATURE_EVERY_MS = 60 * 1000;
    // Phone priors (fank-morphe-maps-patches 1.4.0): capacity below 10% SOC until one is measured, and
    // the road load that BydVehicleModel scales to the car's average and learned consumption.
    private static final float NOMINAL_WH = 50250f, ROLLING_N = 160f, LINEAR_N = 0f, DRAG_N = 0.35f;
    // The fallback model's vehicle values, those of Google's demo car that phone Maps sends: mass (kg),
    // peak motor power and maximum charging rate (W) (field meanings from DiCarServer's energy_model.proto).
    private static final int DEMO_MASS_KG = 2154, DEMO_PEAK_MOTOR_POWER_W = 170000, DEMO_MAX_CHARGING_RATE_W = 155000;
    // BYD's tables: BydVehicleEnergyFile.chooseTable picks the one nearest the car's capacity by the files' own
    // capacities (loadEnergyFile). DiCarServer has no file for the Dolphin's model id 186, and other cars' ids are not known.
    private static final String DICAR_PACKAGE = "com.byd.car.server";
    /**
     * The Dolphin Standard Range's table (48.3–48.9 kWh measured): sent with its motor power and charging
     * rate when the car is the Dolphin (an Atto 3 with 49.92 kWh also gets this table).
     */
    private static final String DOLPHIN_TABLE = "420_1.bin";
    /** The tested car's BYD model id (car settings model_value and persist.sys.vehicle_40d_code). */
    private static final int DOLPHIN_MODEL_ID = 186, MODEL_UNKNOWN = -1, MODEL_NOT_READ = Integer.MIN_VALUE;
    /**
     * On by default, a stored choice aside: the tested Dolphin, and the models whose owners' reports (0.1.4–0.1.5) show
     * BYD battery on without a crash from it: 128 (capacity 45–49 or 58–60 kWh, tables 420_1 and 81_1) and 138 (about
     * 76 kWh, table 128_2). Only the Dolphin gets its motor power and charging rate ({@link #sendsDolphinPower}).
     */
    private static final int[] DEFAULT_ON_MODEL_IDS = {DOLPHIN_MODEL_ID, 128, 138};
    /**
     * Other models with the BYD SDK and DiCarServer's tables start on as well (from 0.2.0), unless their own data
     * is further from BYD's table than the learning can correct: the speed bands outside these ratios, or BYD's trip log
     * (which reads high in stop-and-go traffic) outside its own. That verdict is kept and turns the default off from the
     * next start, with a notice; the owner's choice still wins.
     */
    // MISMATCH_BANDS_HIGH stayed 2.0 when the learning's upper bound went to 3.0 (0.2.2, BydCalibration): a model
    // outside the list that far from its table starts off with the notice, and the owner can turn it on. A verdict above
    // the high bounds stored before tables in km/h units were converted (0.2.2) is withdrawn once
    // (withdrawRoadUnitsVerdict).
    private static final double MISMATCH_BANDS_LOW = 0.6, MISMATCH_BANDS_HIGH = 2.0, MISMATCH_LOG_LOW = 0.5, MISMATCH_LOG_HIGH = 3.0;
    private static final String KEY_MISMATCH = "model_mismatch", KEY_MISMATCH_TEXT = "model_mismatch_text";
    /** The speed bands decide once they have this many finished pools (10 km each). */
    private static final int MISMATCH_POOLS = 2;
    /**
     * A capacity below this on a model outside {@link #DEFAULT_ON_MODEL_IDS}, without the owner's choice, is taken for a
     * plug-in hybrid (DM-i, 8–26.6 kWh on DiLink 3; BYD's smallest electric car, the Seagull, has about 29 usable): not
     * sent to Maps, its levels only (from 0.3.1), unless BYD's energy type says electric. {@link BydHybrid} also catches a
     * DM-i with a larger battery.
     */
    private static final int MIN_BEV_WH = 26000;
    /** Hybrid-size readings in a row (10 s apart) before the verdict is stored: one stale reading at boot is not one. */
    private static final int HYBRID_READINGS = 6;
    /**
     * The BYD SDK there but refusing every read (SecurityException "[getDouble] permission deny!" on DiLink 5.0 and 5.1
     * head units that ship it, in two owners' reports): this many refused reads in a row (10 s apart) before any
     * reading in the process store a verdict that turns the default off from the next start, with the reason in the
     * dialog. It holds for the head unit's build and the patches version it was found with (an update of either checks
     * again); a reading withdraws it; the owner's choice still wins.
     */
    private static final int DENIED_READS = 6;
    private static final String KEY_DENIED = "sdk_denied", KEY_DENIED_TEXT = "sdk_denied_text", KEY_DENIED_BUILD = "sdk_denied_build";
    /** BYD's trip log as last read: the table it was priced against (name and prediction hash), its summary and ratio (JSON). */
    private static final String KEY_TRIP_LOG = "trip_log";
    /**
     * The table last chosen from a measured capacity ("81_1"), kept at later starts unless another table is nearer by
     * more than {@link #TABLE_MARGIN_WH} past the midpoint: one owner's capacity estimate went 54.4–60.4 kWh from start to
     * start and flipped 420_1 and 81_1 twice in a day, each time starting the factor and the speed bands again.
     */
    private static final String KEY_TABLE = "byd_table";
    /** With 2.1.0's tables (45,120 / 60,900 / 74,880 Wh): 420_1 to 81_1 above 56.0 kWh and back below 50.0. */
    private static final int TABLE_MARGIN_WH = 3000;
    /**
     * Set once a verdict from before the km/h-units conversion ({@link BydVehicleEnergyFile#KMH_DRAG_BELOW}) was looked at
     * ({@link #withdrawRoadUnitsVerdict}).
     */
    private static final String KEY_ROAD_UNITS_CHECKED = "model_mismatch_road_units_checked";
    /**
     * "<prediction hash>,<wall ms>": the drive records before this time priced Maps' forecasts with another table (or the
     * same table read as stored), so a calibration replay for this table leaves them out ({@link #seedCalibration}).
     */
    private static final String KEY_RECORDS_FROM = "calibration_records_from";
    /**
     * The automatic read (at Maps' start, from the file or quietly through the car's ADB): at each start until one read
     * works, then at most this often; the owner's "Not now" on the dialog's card is kept.
     */
    private static final long TRIP_LOG_EVERY_MS = 20 * 3600 * 1000L;
    /**
     * The automatic read through the car's ADB waits this long after Maps' start. Quick Controls uses the car's loopback
     * ADB at boot (its watchdog, split screen with Maps) and could not connect while another ADB client was connected
     * (2026-11-18); the read itself takes a few seconds.
     */
    private static final long TRIP_LOG_ADB_DELAY_MS = 3 * 60 * 1000L;
    private static final String KEY_TRIP_LOG_DISMISSED = "trip_log_dismissed";
    /** A range's km per 1% (above 90%, or 90% and below) from its whole percents alone once this many are measured. */
    private static final int MIN_KM_LEVELS = 5;
    /** Accepted learning windows before the learned consumption gives the km per 1% (else the speed bands, else none). */
    private static final int MIN_KM_WINDOWS = 3;
    private static final String MODEL_PROPERTY = "persist.sys.vehicle_40d_code", CAR_SETTINGS_MODEL_KEY = "model_value";
    /** The head unit's software version on DiLink 3 ("dilink3.0_…" on the Dolphin); a report fact only. */
    private static final String FIRMWARE_PROPERTY = "persist.sys.gbClientVersion", VEHICLE_TYPE_PROPERTY = "ro.vehicle.type";
    private static final Uri CAR_SETTINGS = Uri.parse("content://carsettings/system_settings");
    // People and luggage above the table's mass, picked in the dialog. BYD's table masses are
    // the weight in the file name + 100 kg (81_1580/1620/1750: 1,680/1,720/1,850 kg), so they include
    // the driver. 75 kg per person: driver only (the default), 2 people, 2 people with luggage, 4-5
    // people with luggage.
    private static final int[] LOADS_KG = {0, 75, 125, 275};
    private static final int DEFAULT_LOAD_KG = 0, DRIVER_KG = 75;
    private static final String KEY_LOAD = "people_kg";
    private static final String KEY_RANGE_OPEN = "speed_range_open", KEY_RANGE_FROM = "speed_range_from";
    private static final String KEY_RANGE_TARGET = "speed_range_target";
    /** The last whole-percent step of SOC ({@link BydSocFraction}): the percent entered, its energy, the direction. */
    private static final String KEY_STEP_SOC = "soc_step", KEY_STEP_WH = "soc_step_wh", KEY_STEP_DOWN = "soc_step_down";
    /** Two readings at most this far apart are consecutive (one poll and a late one), so a change between them is a step. */
    private static final long STEP_GAP_MS = 25000;
    /** Whole percents driven through before their mean energy replaces the reading's own average. */
    private static final int MIN_LEVELS = 3;
    /** An older stored load above the car's 1,500 kg, driver included: read less the driver until a new choice. */
    private static final String KEY_OLD_LOAD = "load_kg";
    /** New Dolphin Standard Range (Rever Automotive's specification): 70 kW motor, 60 kW DC charging. */
    private static final int PEAK_MOTOR_POWER_W = 70000, MAX_CHARGING_RATE_W = 60000;
    // Protobuf wire types.
    private static final int VARINT = 0, LENGTH_DELIMITED = 2, FIXED32 = 5;
    // The model Maps receives: BYD's table adjusted with values measured on this car (BydCalibration: the auxiliary power
    // while standing, a traction factor from Maps' own forecasts); BYD's table itself only until the calibration is ready
    // or when the adjusted model fails (no choice; an "energy_model" preference left by a test build is ignored).
    private static final String MODEL_ADJUSTED = "adjusted", MODEL_TABLE = "table", MODEL_FALLBACK = "fallback";
    private static final String CALIBRATION_FILE = "morphe_byd_calibration.txt";
    /** The calibration is saved at most this often, and at once after a route. */
    private static final long CALIBRATION_SAVE_MS = 60000;
    /** The newest drive-record files replayed into a new calibration. */
    private static final int SEED_FILES = 8;

    private static volatile boolean active;
    private static volatile byte[] energyModel;
    // What a published energyModel is ("adjusted;factor=…;aux_w=…", MODEL_TABLE or MODEL_FALLBACK), set with it under
    // MODEL_LOCK; and what the model Maps last read was ("none" before a read), for Battery on the phone.
    private static final Object MODEL_LOCK = new Object();
    private static String energyModelKind = "none";
    private static volatile String mapsReadKind = "none";
    private static volatile double lastSoc = Double.NaN;
    private static volatile long lastSampleAt, lastMapsReadAt;
    // The last reading, kept for the Settings dialog after it turns stale.
    private static volatile double sampleSoc;
    private static volatile int sampleEnergyWh, sampleCapacityWh;
    // Where that capacity comes from (BydCapacityText.FROM_*): the reading itself at 10% SOC or more; below that the
    // capacity measured earlier, a legacy manual one, or the default before any was measured.
    private static volatile int sampleCapacityFrom = BydCapacityText.FROM_CAR;
    // BYD's model file once loaded (null: not loaded or unusable, then the fallback model), the capacity
    // it was chosen for, and the outside temperature of the last reading.
    private static volatile BydVehicleEnergyFile energyFile;
    private static volatile boolean energyFileChecked;
    private static volatile int energyFileCapacityWh;
    // Worker thread only: chosen from the nominal capacity (a new install below 10% SOC), so chosen
    // again once a capacity is measured.
    private static boolean energyFileProvisional;
    // The last table choice for the report (tables read, stored, chosen, kept by the margin); set before energyFile.
    private static volatile JSONObject tableChoice;
    private static volatile int sampleOutsideC = BydOutsideTemperature.UNAVAILABLE;
    private static volatile int loadKg = DEFAULT_LOAD_KG;
    private static volatile int bydModelId = MODEL_NOT_READ;
    private static volatile String bydModelSource = "unreadable";
    private static BydOutsideTemperature outsideTemperature;
    // The battery health and temperatures, DiLink 3's BYD SDK only; raw values, UNAVAILABLE before a read.
    private static volatile BydBatteryHealth health;
    private static volatile String healthStatus;
    private static volatile int sampleHealthRaw = BydBatteryHealth.UNAVAILABLE;
    private static volatile BydBatteryHealth.Raw sampleTemperatures;
    private static volatile long healthReadAt, temperatureReadAt;
    // Worker thread only.
    private static long nextHealthAt, nextTemperatureAt;
    private static boolean healthReadFailed;
    // Worker thread only: refused BYD SDK reads in a row, and whether a reading came in this process.
    private static int deniedReads;
    private static boolean readingSeen;
    /** Refused reads reached DENIED_READS in this process (the dialog, the Settings row and the report). */
    private static volatile boolean deniedNow;
    /** The refused-reads verdict as this process read it first: it decides the default until the next start. */
    private static Boolean startDenied;
    private static int loggedHealthRaw = BydBatteryHealth.UNAVAILABLE;
    private static Context context;
    private static String authority;
    private static Uri modelUri;
    private static Handler worker;
    // Volatile: the speed on the map reads it from its own thread.
    private static volatile BydBatterySource reader;
    private static String readerStatus;
    private static long lastRevision = -1;
    private static int lastLoggedSoc = -1, failures;
    // Worker thread only, restored before the worker starts.
    private static final BydSocFraction socFraction = new BydSocFraction();
    private static String lastLoggedSelection;
    // Maps' energy forecasts during guidance (BydForecast) and the guided drives they make; the drive records (BydDriveLog);
    // the optional signals (BydSignalProbe, DiLink 3 only). None of these changes what Maps receives.
    private static final String KEY_GUIDED = "guided_drives";
    // What the car's odometer and speed are in when it is not set to km (worker; the report reads it).
    private static final String KEY_CAR_UNITS = "car_units";
    private static volatile BydCarUnits carUnits;
    private static String carUnitsText;
    private static volatile BydForecast.Tracker guided = new BydForecast.Tracker();
    private static final AtomicLong forecastCount = new AtomicLong();
    private static volatile long lastForecastAt;
    private static volatile String lastForecastText;
    private static volatile int lastForecastStops = -1;
    // The last forecast logged (its charging plan decides the next line, BydForecast.Forecast.chargingPlanChanged), and
    // the newest charging stops seen (chargingText), the capacity then (-1 unknown) and when, for the report.
    private static volatile BydForecast.Forecast lastLoggedForecast;
    private static volatile String lastChargingText;
    private static volatile int lastChargingCapacityWh = -1;
    private static volatile long lastChargingAt;
    // Maps sends an empty forecast when its main process starts (MviControllerImpl.onCreate resets the listener). Until a
    // forecast with stops arrives in this process, empty ones do not end a guided drive restored from storage.
    private static volatile boolean forecastSeen;
    // Maps builds forecasts only when a system provider declares google_maps_energy (DiCarServer on the Dolphin);
    // checked once for the log and the report. Null: not checked yet.
    private static volatile Boolean forecastProvider;
    // Without such a provider (DiLink 5) Maps Car stands in when Maps builds its forecast sender (forecastLookup).
    private static volatile boolean forecastStandIn;
    static final double GPS_STANDSTILL_KMH = 3;
    private static int forecastFailures;
    private static volatile BydSignalProbe signals;
    private static volatile String signalStatus, signalFirst;
    // Worker thread only.
    private static String savedGuided = "";
    private static int recordFailures, sampleCount;
    // The adjusted model (BydCalibration): the calibration once the table is loaded, and what went to Maps with the last
    // reading (the adjusted model, its traction factor and auxiliary power).
    private static volatile BydCalibration calibration;
    private static volatile boolean adjustedSent;
    // The last reading's adjusted model failed to build (BYD's table went out instead), for the dialog.
    private static volatile boolean adjustedFailed;
    private static volatile double sentFactor = 1;
    private static volatile int sentAuxW = -1;
    // The A/C state of the last reading (null: unknown), for the dialog.
    private static volatile Boolean sampleAcOn;
    // The dialog's reset while the calibration is still being built: applied once it exists.
    private static volatile boolean calibrationResetPending;
    // Worker thread only.
    // BYD's trip log: the last summary (this process or stored), why the last read failed, and the reads in progress.
    private static volatile BydTripLog.Summary tripLog;
    private static volatile String tripLogError, tripLogSource, tripLogQuiet;
    private static volatile long tripLogAt;
    private static volatile boolean tripLogReading, tripLogPermissionAsked, tripLogTried, tripLogAuto, tripLogFileFailed;
    // The stored verdict as it was when this process started (the default it decided); a hybrid-size battery seen now.
    private static volatile Boolean startMismatch;
    private static volatile int smallBatteryWh;
    // Worker thread only: hybrid-size readings in a row (hybridBattery).
    private static int smallReadings;
    // DiCarServer holds one of the tables BYD battery reads (hasEnergyTables), checked once per process; null before.
    private static volatile Boolean energyTables;
    private static boolean calibrationTried, calibrationDirty, calibrationFailureLogged, adjustedFailureLogged, calibrationSaveFailureLogged;
    private static long calibrationSavedAt;
    private static BydVehicleEnergyFile calibrationFile;
    // The fallback model's calibration (cars without BYD's table such as DiLink 5; Automatic only): the
    // traction factor from Maps' forecasts times the learner's curve (BydCalibration.withoutAux). The curve follows the
    // learner until a route counts, then stays, as the factor is relative to it, until the dialog's reset. Its own file.
    private static final String FALLBACK_CALIBRATION_FILE = "morphe_byd_calibration_fallback.txt";
    private static volatile BydCalibration fallbackCalibration;
    private static volatile BydVehicleModel.Curve fallbackCurve;
    // The last reading sent the curve times the factor (fallbackFactor, the margin included).
    private static volatile boolean fallbackAdjusted;
    private static volatile double fallbackFactor = 1;
    // The dialog's reset, applied with the next reading.
    private static volatile boolean fallbackResetPending;
    // Worker thread only.
    private static boolean fallbackTried, fallbackDirty, fallbackFailureLogged, fallbackSaveFailureLogged;
    private static long fallbackSavedAt;
    // This car's DC curves in the last model sent (null for none), for the dialog and the report; the worker's log state.
    private static volatile DcSent dcSent;
    private static String dcLogged = "";
    private static boolean dcFailureLogged;
    // Why the last model has none of this car's curves (BydDcCharging.NONE_*), for the dialog.
    private static volatile int dcNone = BydDcCharging.NONE_PLAN;

    private BydBatteryPatch() {
    }

    /**
     * Injection point: start of the Application's attachBaseContext. Maps' content providers and its
     * onCreate run later and may build the components that read the vehicle type, so the choice is
     * made here. The base context serves preferences and the content resolver.
     */
    public static void attachBaseContext(Context base) {
        try {
            if (reads() || base == null || !SafeMode.on(base, SafeMode.BYD_BATTERY) || !isEnabled(base) || !isByd()) return;
            if (!base.getPackageName().equals(Application.getProcessName())) return;
            // DiLink 3: the BYD SDK. DiLink 5 has none: the TS car adapter. Neither: not started.
            boolean sdk = hasBydSdk();
            if (!sdk) Class.forName(TsEnergyReader.ADAPTER_CLASS);
            context = base;
            if (sdk && knownHybrid(base)) {
                startLevels();
                return;
            }
            loadKg = storedLoad(base);
            restoreSocStep(base);
            authority = base.getPackageName() + AUTHORITY_SUFFIX;
            modelUri = new Uri.Builder().scheme("content").authority(authority).path(MODEL_PATH).build();
            BydVehicleModel.initialize(base, NOMINAL_WH, ROLLING_N, LINEAR_N, DRAG_N);
            BydSpeedBands.initialize(base);
            BydStandingDrain.initialize(base);
            BydDcCharging.initialize(base);
            BydDisplayCurve.setClock(SystemClock::elapsedRealtimeNanos);
            BydDisplayCurve.setBand(SafeMode.on(base, SafeMode.ARRIVAL_BAND));
            savedGuided = base.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_GUIDED, "");
            guided = BydForecast.Tracker.load(savedGuided);
            reader = sdk ? new BydEnergyReader() : new TsEnergyReader();
            startWorker();
            active = true;
            worker.post(() -> BydDriveLog.initialize(base));
            // The BYD SDK needs the application context, which exists once the Application is created.
            worker.postDelayed(BydBatteryPatch::poll, START_DELAY_MS);
            ReportLog.i(TAG, "BYD battery on" + (sdk ? "" : " (TS car adapter)") + ": " + modelUri);
        } catch (Throwable error) {
            active = false;
            ReportLog.w(TAG, "BYD battery not started", error);
        }
    }

    private static void startWorker() {
        HandlerThread thread = new HandlerThread(TAG, Process.THREAD_PRIORITY_BACKGROUND);
        thread.start();
        worker = new Handler(thread.getLooper());
    }

    // A hybrid by an earlier start's verdict: its levels only. Maps is told nothing, as with BYD battery off.
    private static void startLevels() {
        reader = new BydEnergyReader();
        startWorker();
        BydHybrid.start();
        worker.postDelayed(BydBatteryPatch::pollLevels, START_DELAY_MS);
        ReportLog.i(TAG, "BYD battery on for a hybrid (" + BydHybrid.stored(context) + "): the battery and fuel level only");
    }

    /**
     * Whether this car is a hybrid from an earlier look (BydHybrid): its levels only. Never on a model in
     * {@link #DEFAULT_ON_MODEL_IDS}; the battery's size alone gives way to an owner who turned BYD battery on (publish does
     * the same), not to one who turned it off.
     */
    private static boolean knownHybrid(Context context) {
        String verdict = BydHybrid.stored(context);
        return !verdict.isEmpty() && !(BydHybrid.bySize(verdict) && userChose(context) && isEnabled(context))
                && !defaultOnModel(modelId(context));
    }

    /** Whether BYD battery reads the car in this process: for Maps ({@link #isActive}), or a hybrid's levels alone. */
    static boolean reads() {
        return active || BydHybrid.fromStart();
    }

    /** Whether BYD battery feeds Maps in this process (on in Settings, its switch on, a BYD car, the main process). */
    static boolean isActive() {
        return active;
    }

    /** The dashboard percentage of the model Maps can read now, NaN while there is none (before a reading, or withdrawn). */
    /** Runs [task] on the BYD battery worker thread after [delayMs]; false when there is no worker (not running). */
    static boolean postToWorker(Runnable task, long delayMs) {
        Handler handler = worker;
        return handler != null && handler.postDelayed(task, delayMs);
    }

    static double modelSoc() {
        return energyModel != null ? sampleSoc : Double.NaN;
    }

    /** The outside temperature of the last reading (°C), {@link BydOutsideTemperature#UNAVAILABLE} without one. */
    static int outsideC() {
        return sampleOutsideC;
    }

    /** What the model Maps last read was: "adjusted;factor=…;aux_w=…", "table", "fallback", or "none" before a read. */
    static String mapsModel() {
        return mapsReadKind;
    }

    /** Injection point: each read of Maps' demo_ev_connector_types preference. */
    public static String connectorTypes(String original) {
        return active ? CONNECTORS : original;
    }

    /**
     * Injection point: whether Maps creates its energy-model listener. Maps creates it only for a BEV
     * outside the system user, because AAOS runs apps in a secondary user; DiLink runs them as user 0.
     */
    public static boolean energyListener(boolean original) {
        return active || original;
    }

    /** Injection point: the authority of Maps' energy-model listener (google_maps_energy). */
    public static String energyAuthority(String original) {
        return active ? authority : original;
    }

    /**
     * Injection point: the permission Maps checks before reading the energy model
     * (android.car.permission.CAR_ENERGY). DiLink does not define it; the source is this app.
     */
    public static String energyPermission(String original) {
        return active ? null : original;
    }

    /**
     * Injection point: the provider lookup when Maps connects its OEM listeners at start. Maps asks
     * for system providers only; this app's own energy provider is accepted as well.
     */
    public static ProviderInfo resolveProvider(PackageManager packageManager, String name, int flags) {
        if (active && authority.equals(name)) {
            return packageManager.resolveContentProvider(name, flags & ~PackageManager.MATCH_SYSTEM_ONLY);
        }
        return packageManager.resolveContentProvider(name, flags);
    }

    /**
     * Injection point: the energy forecast sender's provider lookup when Maps builds it. Maps builds forecasts only when
     * this finds a provider: a system app declaring google_maps_energy (DiCarServer on DiLink 3) gives Maps' own answer;
     * without one (DiLink 5), with BYD battery on, a placeholder stands in so that Maps builds them. The sender checks
     * only that the answer is not null, and {@link #forecastIntercept} keeps every forecast: nothing is written.
     */
    public static ProviderInfo forecastLookup(PackageManager packageManager, String name, int flags) {
        ProviderInfo found = packageManager.resolveContentProvider(name, flags);
        if (found != null || !active) return found;
        if (!forecastStandIn) {
            forecastStandIn = true;
            ReportLog.i(TAG, "energy forecast: no system provider declares " + name
                    + ", Maps Car stands in so Maps builds its forecasts (nothing is written)");
        }
        return new ProviderInfo();
    }

    /**
     * Injection point: whether Maps creates its energy forecast sender and guidance listener. As for the energy model,
     * Maps creates them only for a BEV outside the system user; with BYD battery on they exist so that the forecasts
     * reach {@link #captureForecast}.
     */
    public static boolean forecastListener(boolean original) {
        return active || original;
    }

    /**
     * Injection point: start of the forecast sender. True hands the forecast to {@link #captureForecast} and skips
     * the sender, which would write it to google_maps_energy (BYD's DiCarServer declares that authority): with BYD
     * battery on, nothing is sent to the car.
     */
    public static boolean forecastIntercept() {
        return active;
    }

    /**
     * The arrival band's stops from a forecast: each stop's arrival energy and, where Maps expects a charge, its minimum
     * departure energy ({@link BydDisplayCurve#NO_ARRIVAL} without one or out of reach).
     */
    private static void bandForecast(BydForecast.Forecast forecast, int capacityWh) {
        int count = forecast.stops.size();
        int[] arrivals = new int[count], departures = new int[count];
        for (int i = 0; i < count; i++) {
            BydForecast.Stop stop = forecast.stops.get(i);
            arrivals[i] = stop.hasArrival && stop.arrivalWh > 0 ? stop.arrivalWh : BydDisplayCurve.NO_ARRIVAL;
            departures[i] = stop.charging && stop.minDepartureWh > 0 ? stop.minDepartureWh : BydDisplayCurve.NO_ARRIVAL;
        }
        BydDisplayCurve.onForecast(arrivals, departures, capacityWh);
    }

    /**
     * Injection point: Maps' energy forecast (VehicleEnergyForecast bytes) on the sender's thread. Kept on the car:
     * the guided drives (Maps' battery on arrival against the battery on arrival) and the drive records. Never throws.
     */
    public static void captureForecast(byte[] proto) {
        try {
            if (!active || proto == null) return;
            BydForecast.Forecast forecast = BydForecast.parse(proto);
            long wall = System.currentTimeMillis(), now = SystemClock.elapsedRealtime();
            boolean fresh = lastSampleAt != 0 && now - lastSampleAt <= FRESH_MS;
            int batteryWh = fresh ? sampleEnergyWh : -1;
            if (!forecast.isEmpty()) forecastSeen = true;
            // The guided stops for the arrival band, before the figure below (the dialog prints the one shown).
            bandForecast(forecast, sampleCapacityWh);
            // The start-up reset is recorded below but does not close a drive restored after a restart.
            if (forecastSeen) {
                // The percentage Maps shows for the arrival (above 90% on the car's curve), so the dialog prints the same.
                int shown = fresh ? BydDisplayCurve.shown(forecast.finalArrivalWh(), sampleCapacityWh) : -1;
                guided.onForecast(wall, now, forecast, batteryWh, fresh ? sampleSoc : Double.NaN, fresh ? sampleCapacityWh : -1,
                        shown);
            }
            // The calibration's traction factor compares Maps' forecasts with the battery used: with BYD's table its own,
            // without one the fallback model's.
            BydCalibration calibrating = energyFile != null ? calibration : fallbackCalibration;
            if (calibrating != null) {
                int arrival = forecast.finalArrivalWh();
                calibrating.onForecast(wall, forecast.isEmpty(), forecast.stops.size(),
                        arrival == BydForecast.NO_ENERGY ? BydCalibration.UNKNOWN : arrival, forecast.totalDistanceM(),
                        forecast.totalTimeS(), batteryWh);
            }
            // File writes stay on the worker thread, in order with the readings.
            String line = BydForecast.eventLine(wall, forecast, batteryWh);
            worker.post(() -> BydDriveLog.event(wall, line));
            long count = forecastCount.incrementAndGet();
            String text = forecast.describe();
            int stops = forecast.isEmpty() ? 0 : forecast.stops.size();
            // The first forecast, the end of guidance, changes in the stops and new charging plans against the last one
            // logged; every forecast is in the drive records.
            if (count == 1 || stops != lastForecastStops || forecast.chargingPlanChanged(lastLoggedForecast)) {
                ReportLog.i(TAG, "energy forecast " + count + ": " + text + (fresh ? " battery_wh=" + batteryWh : " battery=stale"));
                lastLoggedForecast = forecast;
            }
            lastForecastStops = stops;
            if (forecast.chargeStops() > 0) {
                // Kept after guidance ends (its empty forecast has no stop) for the report.
                lastChargingText = forecast.chargingText();
                lastChargingCapacityWh = fresh ? sampleCapacityWh : -1;
                lastChargingAt = now;
            }
            lastForecastText = text;
            lastForecastAt = now;
        } catch (Throwable error) {
            if (forecastFailures++ % 50 == 0) ReportLog.w(TAG, "energy forecast not read: " + BydEnergyReader.describe(error));
        }
    }

    /** Injection point: whether a listener read is for this app's energy model. */
    public static boolean ownsEnergyModel(Uri uri) {
        return active && modelUri.equals(uri);
    }

    /** Injection point: the energy model for Maps' listener, or null when there is no fresh reading. */
    public static InputStream openEnergyModel(Uri uri) {
        byte[] model;
        String kind;
        synchronized (MODEL_LOCK) {
            model = energyModel;
            kind = energyModelKind;
        }
        if (model == null) return null;
        lastMapsReadAt = SystemClock.elapsedRealtime();
        mapsReadKind = kind;
        // Battery on the phone: a lower whole percent in Maps' model makes Maps upload it soon (never throws).
        PhoneBattery.modelRead(sampleSoc);
        return new ByteArrayInputStream(model);
    }

    // Worker thread only.
    private static void openReader() {
        if (reader.ready()) return;
        String status = reader.init(context);
        if (!status.equals(readerStatus)) ReportLog.i(TAG, (reader instanceof BydEnergyReader ? "BYD SDK " : "") + status);
        readerStatus = status;
    }

    // Worker thread only: a hybrid (startLevels, or found by poll). Back to poll when later readings say it is none.
    private static void pollLevels() {
        try {
            openReader();
            hybridLevels();
        } catch (Throwable error) {
            if (failures++ % 30 == 0) ReportLog.w(TAG, "BYD levels failed: " + BydEnergyReader.describe(error));
        }
        ReportBuilder.saveSnapshot(context, false);
        if (active && !BydHybrid.found()) worker.postDelayed(BydBatteryPatch::poll, POLL_MS);
        else worker.postDelayed(BydBatteryPatch::pollLevels, POLL_MS);
    }

    // Worker thread only, DiLink 3: the look for a hybrid and its levels (BydHybrid). True once the car is one: Maps then gets
    // nothing. The car's units are read with the levels, for its speed on the map and in Maps' position.
    private static boolean hybridLevels() throws JSONException {
        if (!(reader instanceof BydEnergyReader) || !reader.ready()) return false;
        BydEnergyReader.Sample levels = BydHybrid.look(context, (BydEnergyReader) reader, MIN_BEV_WH, defaultOnModel(modelId(context)));
        if (levels == null || !BydHybrid.found() && !BydHybrid.fromStart()) return false;
        if (levels.refused != null && levels.fuel < 0) readingDenied(levels.refused);
        else readingAllowed();
        levels.gpsKmh = BydAltitude.speedKmh(context);
        toKilometres(levels);
        MapsUnits.store(context);
        return true;
    }

    // Worker thread only.
    private static void poll() {
        // DiLink 5's head-up display opens before this connects to the car: both use the same adapter.
        if (reader instanceof TsEnergyReader && !reader.ready() && HudCluster.opensFirst(context)) {
            worker.postDelayed(BydBatteryPatch::poll, HUD_WAIT_MS);
            return;
        }
        try {
            openReader();
            if (hybridLevels()) {
                withdrawModel();
                ReportBuilder.saveSnapshot(context, true);
                worker.postDelayed(BydBatteryPatch::pollLevels, POLL_MS);
                return;
            }
            // After the reader, which usually creates the instrument device; one attempt per process. DiLink 3 only.
            if (outsideTemperature == null && reader instanceof BydEnergyReader && reader.ready()) {
                outsideTemperature = new BydOutsideTemperature();
                ReportLog.i(TAG, "outside temperature " + outsideTemperature.init(context));
            }
            // The same for the battery health and temperatures (dialog and report only).
            if (health == null && reader instanceof BydEnergyReader && reader.ready()) {
                BydBatteryHealth created = new BydBatteryHealth();
                healthStatus = created.init(context);
                health = created;
                ReportLog.i(TAG, "battery health " + healthStatus);
            }
            if (forecastProvider == null) {
                boolean found;
                try {
                    found = context.getPackageManager().resolveContentProvider("google_maps_energy",
                            PackageManager.MATCH_SYSTEM_ONLY) != null;
                } catch (RuntimeException error) {
                    found = false;
                }
                forecastProvider = found;
                ReportLog.i(TAG, "energy forecast " + (found ? "on: a system provider declares google_maps_energy (nothing is written to it)"
                        : forecastStandIn ? "on: no system provider declares google_maps_energy, Maps Car stands in"
                        : "waiting: no system provider declares google_maps_energy, Maps Car stands in when Maps asks"));
            }
            // The optional signals for the drive records (battery current, A/C, the car's energy split); read-only.
            if (signals == null && reader instanceof BydEnergyReader && reader.ready()) {
                BydSignalProbe created = new BydSignalProbe();
                signalStatus = created.init(context);
                signals = created;
                ReportLog.i(TAG, "signals " + signalStatus);
            }
            BydEnergyReader.Sample sample = reader.read();
            if (sample == null) {
                BydVehicleModel.unavailable("sdk_unavailable");
                BydSpeedBands.unavailable();
                // The raw values reach the report even when no reading passes (the TS adapter's, BydHybrid's).
                ReportBuilder.saveSnapshot(context, false);
            } else {
                if (reader instanceof BydEnergyReader) readingAllowed();
                // Data only (the learning windows' speed, the standing drain, DiLink 5's drive records): never decides a reading.
                sample.gpsKmh = BydAltitude.speedKmh(context);
                toKilometres(sample);
                MapsUnits.store(context);
                publish(sample);
                failures = 0;
                // BYD's trip log, once a day after the table is chosen: the file with the storage permission (DiLink 3)
                // at once, else the car's ADB without asking, TRIP_LOG_ADB_DELAY_MS later (quietTripLog). Neither: the
                // dialog's card asks the owner once.
                if (!tripLogTried && !tripLogReading && energyFile != null) {
                    // tripLogAuto first: the card stays hidden until the automatic attempt is over (no flash while the
                    // stored summary is restored).
                    tripLogAuto = true;
                    tripLogTried = true;
                    restoreTripLog(energyFile);
                    if (!tripLogDue()) {
                        tripLogAuto = false;
                    } else if (BydTripLogReader.storageRoute() && BydTripLogReader.permitted(context)) {
                        readTripLog(BydTripLogReader.FILE);
                    } else if (!postToWorker(BydBatteryPatch::quietTripLog, TRIP_LOG_ADB_DELAY_MS)) {
                        tripLogAuto = false;
                    }
                }
            }
        } catch (Throwable error) {
            BydVehicleModel.unavailable("sdk_error");
            BydSpeedBands.unavailable();
            if (failures++ % 30 == 0) ReportLog.w(TAG, "BYD read failed: " + BydEnergyReader.describe(error));
            if (reader instanceof BydEnergyReader) readingDenied(error);
        }
        readHealth();
        if (energyModel != null && SystemClock.elapsedRealtime() - lastSampleAt > FRESH_MS) {
            energyModel = null;
            adjustedSent = false;
            fallbackAdjusted = false;
            lastSoc = Double.NaN;
            BydDisplayCurve.clear();
            notifyModelChanged();
            ReportLog.i(TAG, "battery reading is stale, energy model withdrawn");
        }
        worker.postDelayed(BydBatteryPatch::poll, POLL_MS);
    }

    // A car set to miles: its odometer and speed in km before anything uses them (BydCarUnits).
    private static void toKilometres(BydEnergyReader.Sample sample) throws JSONException {
        BydCarUnits units = carUnits;
        if (units == null) {
            carUnits = units = new BydCarUnits(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                    .getString(KEY_CAR_UNITS, null));
        }
        int changed = units.apply(sample);
        if (reader instanceof BydEnergyReader) ((BydEnergyReader) reader).speedUnit = units.speed();
        if (changed != BydCarUnits.UNCHANGED) {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY_CAR_UNITS, units.save()).apply();
        }
        // What was stored of the odometer was in the car's miles, taken as km.
        if (changed == BydCarUnits.ODOMETER_CHANGED) {
            guided.forgetOdometer();
            BydCalibration c = calibration, fc = fallbackCalibration;
            if (c != null) c.forgetOdometer();
            if (fc != null) fc.forgetOdometer();
        }
        String text = units.describe();
        if (!text.equals(carUnitsText)) {
            carUnitsText = text;
            ReportLog.i(TAG, "car units: " + text);
        }
    }

    private static void publish(BydEnergyReader.Sample sample) {
        int current = (int) Math.round(sample.energy * 1000);
        BydVehicleModel.Model model = BydVehicleModel.activatePending();
        // BYD reports whole SOC percents and Maps floors percentages. Placing the pair inside its
        // percent makes Maps show the dashboard value (as in phone Maps); where inside follows the energy
        // used since the last step (BydSocFraction), the midpoint until a step is seen.
        boolean inPercent = sample.soc >= 10 && sample.soc < 100 && sample.soc == Math.rint(sample.soc);
        boolean consecutive = lastSampleAt != 0 && SystemClock.elapsedRealtime() - lastSampleAt <= STEP_GAP_MS;
        boolean stepped = socFraction.observe(consecutive ? lastSoc : Double.NaN, sample.soc, current);
        double fraction = inPercent ? socFraction.fraction(sample.soc, current, whPerPercent(sample.soc, current)) : Double.NaN;
        boolean located = !Double.isNaN(fraction);
        if (inPercent && !located) fraction = BydSocFraction.MIDPOINT;
        double capacity = sample.soc >= 10 ? current * 100.0 / (inPercent ? sample.soc + fraction : sample.soc)
                : BydVehicleModel.lowSocCapacity(model);
        if (!(capacity >= 5000 && capacity <= 150000 && current <= capacity + 500)) {
            throw new IllegalArgumentException("inconsistent SOC " + sample.soc + " and energy " + current);
        }
        if (stepped) saveSocStep();
        int capacityWh = Math.max(current, (int) Math.round(capacity));
        // Below 10% the size does not show: a battery that read small until then still is. A car that says it is electric
        // has a small one after as many readings (fewer can be stale ones at boot).
        boolean small = sample.soc >= 10 ? capacityWh < MIN_BEV_WH : smallReadings >= HYBRID_READINGS;
        if (small && !userChose(context) && !defaultOnModel(modelId(context))
                && !(BydHybrid.electric() && smallReadings >= HYBRID_READINGS)) {
            hybridBattery(sample.soc >= 10 ? capacityWh : smallBatteryWh);
            return;
        }
        // Published from here (the hybrid notice goes); a full-size reading also undoes the hybrid count and its verdict.
        if (smallReadings > 0 || smallBatteryWh > 0) fullSizeBattery(sample.soc >= 10 && capacityWh >= MIN_BEV_WH ? capacityWh : 0);
        int outsideC = outsideTemperature != null ? outsideTemperature.read() : BydOutsideTemperature.UNAVAILABLE;
        // The table is chosen at the first reading, and once more at the first measured capacity after a choice from the
        // nominal one (the stored table unless another is clearly nearer, loadEnergyFile).
        boolean nominal = sample.soc < 10 && "nominal_fallback".equals(BydVehicleModel.lowSocCapacityBasis(model));
        if (!energyFileChecked || energyFileProvisional && !nominal) {
            energyFile = loadEnergyFile(capacityWh, nominal);
            energyFileCapacityWh = capacityWh;
            energyFileProvisional = nominal;
            energyFileChecked = true;
        }
        BydVehicleEnergyFile file = energyFile;
        // The optional signals, read once per reading for the drive record and the calibration (battery current, A/C).
        String signalText = readSignals();
        Boolean acOn = BydCalibration.acState(signalValue(signalText, "acstate"));
        sampleAcOn = acOn;
        if (file != null) observeCalibration(file, sample, current, outsideC, signalText, acOn);
        else adjustedSent = false;
        // DC charges for the curves (data only, never throws); a charge counted now applies to this reading's model.
        BydDcCharging.observe(sample.wall, sample.elapsed, current, sample.soc, sample.mileage,
                Double.isNaN(sample.speedKmh) ? standstillAsZero(sample.gpsKmh) : sample.speedKmh);
        DcSent dc = file != null ? dcFor(file, capacityWh) : null;
        byte[] encoded = file != null ? encodeModel(file, current, capacityWh, outsideC, acOn, sample.wall, dc) : null;
        if (encoded == null) {
            file = null;
            dc = dcFor(null, capacityWh);
            encoded = encodeFallback(sample, current, capacityWh, outsideC, signalText, acOn, model, dc);
        } else {
            fallbackAdjusted = false;
        }
        sentDc(dc);
        boolean resumed = energyModel == null;
        String kind = file == null ? (fallbackAdjusted ? String.format(Locale.ROOT, "%s;factor=%.3f", MODEL_FALLBACK, fallbackFactor)
                : MODEL_FALLBACK) : !adjustedSent ? MODEL_TABLE
                : String.format(Locale.ROOT, "%s;factor=%.3f;aux_w=%d", MODEL_ADJUSTED, sentFactor, sentAuxW);
        synchronized (MODEL_LOCK) {
            energyModelKind = kind;
            energyModel = encoded;
        }
        sampleSoc = sample.soc;
        sampleEnergyWh = current;
        sampleCapacityWh = capacityWh;
        sampleCapacityFrom = sample.soc >= 10 ? BydCapacityText.FROM_CAR
                : BydCapacityText.from(BydVehicleModel.lowSocCapacityBasis(model));
        sampleOutsideC = outsideC;
        lastSampleAt = SystemClock.elapsedRealtime();
        lastSoc = sample.soc;
        // Maps' percentages on this car's curve (more energy per percent above 90%).
        BydSpeedBands.LevelStatus high = BydSpeedBands.levelStatus()[0];
        BydDisplayCurve.set(current, capacityWh, high.count, high.kwhPerPercent * 1000);
        // The first reading at once: the start's first snapshot, taken before it, would hold the report for 60 s.
        // A new model too (a learning reset or a learned value), so the report shows its consumption.
        ReportBuilder.saveSnapshot(context, resumed || model.revision != lastRevision);
        // A new read also restarts the model's age that Maps sends with each request.
        notifyModelChanged();
        BydVehicleModel.Curve curve = fallbackCurve;
        String source = file == null ? "source=fallback;" + model.describe() + (fallbackAdjusted && curve != null
                ? String.format(Locale.ROOT, ";calibrated=%s;factor=%.3f", curve.identity(), fallbackFactor) : "")
                : "source=byd_file:" + file.name + ";chosen_for_wh=" + energyFileCapacityWh + ";mass_kg=" + massKg(file)
                + ";power_w=" + powerText(sendsDolphinPower(file), dc)
                + ";outside_c=" + bydTemperature(file, outsideC)
                + ";temp_source=" + (outsideC != BydOutsideTemperature.UNAVAILABLE ? "sdk" : "file") + ";"
                + file.describeSelection(bydTemperature(file, outsideC)) + sentModelText() + ";bytes=" + encoded.length;
        if (resumed || model.revision != lastRevision || (int) sample.soc != lastLoggedSoc || !source.equals(lastLoggedSelection)) {
            lastRevision = model.revision;
            lastLoggedSoc = (int) sample.soc;
            lastLoggedSelection = source;
            ReportLog.i(TAG, "energy model: soc=" + sample.soc + " energy_wh=" + current + " capacity_wh=" + capacityWh
                    + " capacity_basis=" + (sample.soc < 10 ? BydVehicleModel.lowSocCapacityBasis(model)
                    : !inPercent ? "soc" : located ? String.format(Locale.ROOT, "soc_step_%s;soc_fraction=%.2f",
                    socFraction.fromAbove() ? "down" : "up", fraction) : "soc_midpoint") + " " + source
                    + (file == null ? "" : ";measured_kwh_100km=" + model.consumption + ";model_revision=" + model.revision));
        }
        record(sample, current, capacityWh, outsideC, file, signalText);
        // Data only, never touches the reading: the drain while standing (the car's speed, else the GPS speed).
        BydStandingDrain.observe(sample.wall, sample.elapsed, current, sample.soc, sample.mileage,
                Double.isNaN(sample.speedKmh) ? standstillAsZero(sample.gpsKmh) : sample.speedKmh,
                outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : BydStandingDrain.UNKNOWN, acOn);
        // Learning cannot invalidate the published reading.
        try {
            BydVehicleModel.observe(sample, current);
        } catch (Throwable error) {
            BydVehicleModel.unavailable("learning_error");
            ReportLog.w(TAG, "learning failed: " + BydEnergyReader.describe(error));
        }
        // Speed bands compare with BYD's table (the dialog, the factor's wider bounds); the whole percents count also
        // without a table (the km per 1%, the battery's place inside its percent, Maps' percentages above 90%).
        try {
            BydSpeedBands.observe(sample, current, capacityWh, file, file != null ? massKg(file) : 0,
                    file != null ? bydTemperature(file, outsideC) : outsideC);
            if (file != null) checkMismatch(BydSpeedBands.speedRatio(), false);
        } catch (Throwable error) {
            BydSpeedBands.unavailable();
            ReportLog.w(TAG, "speed bands failed: " + BydEnergyReader.describe(error));
        }
    }

    // Worker thread only. The guided drives and the drive records for this reading; a failure never touches the reading.
    private static void record(BydEnergyReader.Sample sample, int currentWh, int capacityWh, int outsideC, BydVehicleEnergyFile file,
                               String signalText) {
        try {
            BydForecast.Tracker tracker = guided;
            tracker.onSample(sample.wall, sample.elapsed, currentWh, sample.soc, capacityWh, sample.mileage);
            List<String> notes = tracker.drainNotes();
            for (String note : notes) ReportLog.i(TAG, note);
            // A drive that opened or closed is saved at once (written before the next reading); other changes about once a minute.
            boolean event = !notes.isEmpty();
            if ((event || ++sampleCount % 6 == 0) && tracker.takeChanged()) {
                String text = tracker.save();
                if (!text.equals(savedGuided)) {
                    SharedPreferences.Editor editor = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                            .putString(KEY_GUIDED, text);
                    if (event) editor.commit();
                    else editor.apply();
                    savedGuided = text;
                }
            }
            BydDriveLog.Sample record = new BydDriveLog.Sample();
            record.wall = sample.wall;
            record.elapsed = sample.elapsed;
            record.energyWh = currentWh;
            record.soc = sample.soc;
            record.mileage01km = sample.mileage;
            // DiLink 5's TS adapter gives no speed: its drive records take the GPS speed, so drives get speed bands too.
            record.speedKmh = Double.isNaN(sample.speedKmh) && reader instanceof TsEnergyReader
                    ? standstillAsZero(sample.gpsKmh) : sample.speedKmh;
            if (outsideC != BydOutsideTemperature.UNAVAILABLE) record.outsideC = outsideC;
            BydBatteryHealth.Raw temperatures = sampleTemperatures;
            if (temperatures != null && temperatures.average != BydBatteryHealth.UNAVAILABLE) record.batteryTempRaw = temperatures.average;
            record.altitudeM = BydAltitude.read(context);
            BydSignalProbe probe = signals;
            if (probe != null) {
                record.signals = signalText;
                if (signalFirst == null) {
                    signalFirst = probe.firstReport();
                    ReportLog.i(TAG, "signals first read: " + signalFirst);
                }
            }
            // The table, its drain at time and the mass Maps got (the table's + people), so a replay can rebuild the model;
            // with the adjusted model also its traction factor and auxiliary power (":A1.046/868"), and a flag while a
            // route's change waits for Maps' answer or the route is quiet after one (BydCalibration.tagFlag).
            // The fallback model with its factor: the consumption its curve came from and the factor (":q24.00:F1.030"), with
            // the same flag. Neither carries ":A", so a table's replay does not count these readings.
            BydCalibration c = calibration, fc = fallbackCalibration;
            BydVehicleModel.Curve curve = fallbackCurve;
            record.model = file == null ? "fallback" + (fallbackAdjusted && curve != null
                    ? String.format(Locale.ROOT, ":q%.2f:F%.3f", curve.consumption, fallbackFactor) + (fc != null ? fc.tagFlag(sample.wall) : "")
                    : "")
                    : file.name + ":" + file.drainAtTimeText(bydTemperature(file, outsideC))
                    + ":m" + massKg(file) + (adjustedSent ? String.format(Locale.ROOT, ":A%.3f/%d", sentFactor, sentAuxW)
                    + (c != null ? c.tagFlag(sample.wall) : "") : "");
            BydDriveLog.sample(record);
        } catch (Throwable error) {
            if (recordFailures++ % 30 == 0) ReportLog.w(TAG, "drive records failed: " + BydEnergyReader.describe(error));
        }
    }

    // Worker thread only. The battery health every 30 minutes (every minute until it gives a value) and the
    // temperatures every minute; a failure never touches the battery reading.
    private static void readHealth() {
        BydBatteryHealth source = health;
        if (source == null || !source.ready()) return;
        try {
            long now = SystemClock.elapsedRealtime();
            boolean first = false;
            if (healthReadAt == 0 || now >= nextHealthAt) {
                int raw = source.readHealth();
                boolean valid = BydBatteryHealth.healthPercent(raw) != BydBatteryHealth.UNAVAILABLE;
                if (healthReadAt == 0 || raw != loggedHealthRaw) {
                    ReportLog.i(TAG, "battery health raw " + (raw == BydBatteryHealth.UNAVAILABLE ? "unavailable" : raw)
                            + (valid ? "" : " (no reading)"));
                    loggedHealthRaw = raw;
                }
                first = healthReadAt == 0;
                // A failed re-read keeps the last value (and its time); the next try is in a minute.
                if (valid || BydBatteryHealth.healthPercent(sampleHealthRaw) == BydBatteryHealth.UNAVAILABLE) {
                    sampleHealthRaw = raw;
                    healthReadAt = now;
                }
                nextHealthAt = now + (valid ? HEALTH_EVERY_MS : TEMPERATURE_EVERY_MS);
            }
            if (temperatureReadAt == 0 || now >= nextTemperatureAt) {
                BydBatteryHealth.Raw raw = source.readTemperatures(new BydBatteryHealth.Raw());
                if (temperatureReadAt == 0) {
                    ReportLog.i(TAG, "battery temperatures raw average " + rawText(raw.average) + ", highest " + rawText(raw.highest)
                            + ", lowest " + rawText(raw.lowest));
                    first = true;
                }
                sampleTemperatures = raw;
                temperatureReadAt = now;
                nextTemperatureAt = now + TEMPERATURE_EVERY_MS;
            }
            // The report screen reads the main process's snapshot, saved before these reads at the first battery reading.
            if (first) ReportBuilder.saveSnapshot(context, true);
        } catch (Throwable error) {
            if (!healthReadFailed) ReportLog.w(TAG, "battery health read failed: " + BydEnergyReader.describe(error));
            healthReadFailed = true;
        }
    }

    private static String rawText(int raw) {
        return raw == BydBatteryHealth.UNAVAILABLE ? "unavailable" : String.valueOf(raw);
    }

    private static void notifyModelChanged() {
        try {
            context.getContentResolver().notifyChange(modelUri, null);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "energy model change not delivered", error);
        }
    }

    /**
     * Reads BYD's tables in DiCarServer's APK (each table's first usable name) and picks one by their own capacities
     * ({@link BydVehicleEnergyFile#chooseTable}): the nearest the car's capacity, except that the stored table
     * ({@link #KEY_TABLE}) stays unless another is nearer by more than {@link #TABLE_MARGIN_WH} past the midpoint; from
     * the nominal capacity ({@code nominal}) the stored table when there is one. A choice from a measured capacity is
     * stored. Null, and the fallback model, if no table can be used.
     */
    private static BydVehicleEnergyFile loadEnergyFile(int capacityWh, boolean nominal) {
        AssetManager assets;
        try {
            assets = context.createPackageContext(DICAR_PACKAGE, 0).getAssets();
        } catch (Throwable error) {
            ReportLog.w(TAG, "BYD energy-model files unavailable, using the fallback model: " + BydEnergyReader.describe(error));
            return null;
        }
        List<BydVehicleEnergyFile> tables = new ArrayList<>();
        // A table that is there but could not be read this time (an I/O error, not a missing file or one the checks refuse,
        // which stay so): the choice is not stored, so a one-off failure is not kept by the margin.
        boolean failed = false;
        for (String[] group : BydVehicleEnergyFile.TABLES) {
            boolean read = false, broken = false;
            for (String table : group) {
                String name = table + ".bin";
                try (InputStream in = assets.open(name)) {
                    tables.add(BydVehicleEnergyFile.read(in, name));
                    read = true;
                    break;
                } catch (Throwable error) {
                    broken |= error instanceof IOException && !(error instanceof FileNotFoundException)
                            && !(error instanceof ObjectStreamException);
                    ReportLog.w(TAG, "BYD energy-model file " + name + " unusable: " + BydEnergyReader.describe(error));
                }
            }
            failed |= broken && !read;
        }
        if (tables.isEmpty()) {
            ReportLog.w(TAG, "No BYD energy-model file usable, using the fallback model");
            return null;
        }
        String storedName = storedTable();
        int stored = -1;
        int[] capacities = new int[tables.size()];
        JSONArray found = new JSONArray();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < tables.size(); i++) {
            BydVehicleEnergyFile table = tables.get(i);
            capacities[i] = table.fileCapacityWh;
            if (table.table().equals(storedName)) stored = i;
            text.append(i == 0 ? "" : ",").append(table.table()).append(':').append(table.fileCapacityWh)
                    .append(table.roadLoadKmh ? ":" + table.roadUnits() : "");
            try {
                found.put(new JSONObject().put("table", table.table()).put("capacity_wh", table.fileCapacityWh)
                        .put("road_units", table.roadUnits()));
            } catch (JSONException ignored) {
                // Not reached: only strings and numbers.
            }
        }
        int nearest = BydVehicleEnergyFile.chooseTable(capacities, -1, capacityWh, 0);
        int chosen = nominal && stored >= 0 ? stored : BydVehicleEnergyFile.chooseTable(capacities, stored, capacityWh, TABLE_MARGIN_WH);
        BydVehicleEnergyFile file = tables.get(chosen);
        if (file.lacksDcCurve()) borrowDcCurves(assets, file);
        boolean store = !nominal && !file.table().equals(storedName);
        if (store && !failed) storeTable(file.table());
        String stays = chosen != nearest ? "stored_kept;nearest=" + tables.get(nearest).table() : nominal ? "nominal" : "nearest";
        try {
            tableChoice = new JSONObject().put("capacity_wh", capacityWh).put("tables", found)
                    .put("stored", storedName != null ? storedName : JSONObject.NULL).put("chosen", file.table())
                    .put("nearest", tables.get(nearest).table()).put("nominal", nominal).put("read_failed", failed);
        } catch (JSONException ignored) {
            // Not reached: only strings, numbers and booleans.
        }
        ReportLog.i(TAG, "BYD energy-model file for " + capacityWh + " Wh: " + file.describe() + ";tables=" + text
                + ";stored=" + (storedName == null ? "none" : storedName) + ";choice=" + stays + (store && failed ? ";not_stored=read_failed" : ""));
        return file;
    }

    /** The table stored by {@link #loadEnergyFile} (as {@link BydVehicleEnergyFile#table()}), null for none. */
    private static String storedTable() {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_TABLE, null);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not read the stored table", error);
            return null;
        }
    }

    private static void storeTable(String name) {
        try {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY_TABLE, name).apply();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not store the table", error);
        }
    }

    /**
     * A table without a DC charging curve (every 81_* table stops at 11 kW AC, so Maps timed every charging stop at
     * 11 kW) takes the DC curve of 420_1 in the same DiCarServer; if that cannot be read, the table is sent as it is.
     */
    private static void borrowDcCurves(AssetManager assets, BydVehicleEnergyFile file) {
        try (InputStream in = assets.open(BydVehicleEnergyFile.DC_CURVE_TABLE)) {
            file.borrowDcCurves(BydVehicleEnergyFile.read(in, BydVehicleEnergyFile.DC_CURVE_TABLE));
        } catch (Throwable error) {
            ReportLog.w(TAG, "No DC charging curve for " + file.name + ": " + BydVehicleEnergyFile.DC_CURVE_TABLE + " "
                    + BydEnergyReader.describe(error));
        }
    }

    /** The Dolphin's motor power and charging rate go with its table on the Dolphin only. */
    private static boolean sendsDolphinPower(BydVehicleEnergyFile file) {
        return DOLPHIN_TABLE.equals(file.name) && testedModel(context);
    }

    /** The table's mass, which includes the driver, plus the people and luggage picked in the dialog. */
    private static int massKg(BydVehicleEnergyFile file) {
        return file.fileMassKg + loadKg;
    }

    /** The stored preset, or an older stored load less the driver; without one (or an unknown value) the driver only. */
    private static int storedLoad(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            int load = preferences.contains(KEY_LOAD) ? preferences.getInt(KEY_LOAD, DEFAULT_LOAD_KG)
                    : Math.max(0, preferences.getInt(KEY_OLD_LOAD, DEFAULT_LOAD_KG) - DRIVER_KG);
            for (int preset : LOADS_KG) if (preset == load) return load;
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not read the load", error);
        }
        return DEFAULT_LOAD_KG;
    }

    private static void restoreSocStep(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            socFraction.restore(preferences.getInt(KEY_STEP_SOC, -1), preferences.getInt(KEY_STEP_WH, 0),
                    preferences.getBoolean(KEY_STEP_DOWN, true));
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not read the SOC step", error);
        }
    }

    // Worker thread only. The step outlives the process, so a drive after parking starts placed in its percent.
    private static void saveSocStep() {
        try {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_STEP_SOC, socFraction.soc())
                    .putInt(KEY_STEP_WH, socFraction.entryWh()).putBoolean(KEY_STEP_DOWN, socFraction.fromAbove()).apply();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "SOC step not saved: " + BydEnergyReader.describe(error));
        }
    }

    /**
     * The energy of one percent: the mean of the whole percents driven through in that SOC range
     * (above 90% the BMS holds more per percent), otherwise the reading's own average.
     */
    private static double whPerPercent(double soc, int currentWh) {
        BydSpeedBands.LevelStatus level = BydSpeedBands.levelStatus()[soc > BydSpeedBands.HIGH_SOC ? 0 : 1];
        return level.count >= MIN_LEVELS ? level.kwhPerPercent * 1000 : currentWh / (soc + BydSocFraction.MIDPOINT);
    }

    /** GPS speed below 3 km/h is a standing car (GPS drifts at a standstill); NaN stays NaN. */
    static double standstillAsZero(double gpsKmh) {
        return gpsKmh < GPS_STANDSTILL_KMH ? 0 : gpsKmh;
    }

    /** The outside temperature, or the file's own (23 °C) when the car does not report it. */
    private static int bydTemperature(BydVehicleEnergyFile file, int outsideC) {
        return outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : Math.round(file.fileExternalTemp);
    }

    /** BYD's model for this reading; null after a failure, which also turns the file off for this process. */
    private static byte[] encodeBydModel(BydVehicleEnergyFile file, int currentWh, int capacityWh, int outsideC, DcSent dc) {
        try {
            boolean dolphin = sendsDolphinPower(file);
            return file.encode(massKg(file), currentWh, capacityWh, bydTemperature(file, outsideC),
                    dolphin ? PEAK_MOTOR_POWER_W : 0, maxChargingRateW(dolphin, dc), dc != null ? dc.curves : null);
        } catch (Throwable error) {
            energyFile = null;
            ReportLog.w(TAG, "BYD energy model failed, using the fallback model: " + BydEnergyReader.describe(error));
            return null;
        }
    }

    /**
     * BYD's table with the values measured on this car ({@link BydCalibration#model}: frozen during a route, on a long
     * open-road route the speed relation's factor from its first forecast, from {@link BydCalibration#TRIP_FROM_KM} the
     * route's own, always times {@link BydCalibration#SAFE_MARGIN}); BYD's table
     * itself before the calibration is ready and when the adjusted model fails.
     */
    private static byte[] encodeModel(BydVehicleEnergyFile file, int currentWh, int capacityWh, int outsideC, Boolean acOn, long wall,
                                      DcSent dc) {
        BydCalibration c = calibration;
        adjustedSent = false;
        if (c != null) {
            try {
                int temp = bydTemperature(file, outsideC);
                BydModelParts.Sent sent = c.model(true, massKg(file), temp, acOn, wall);
                if (!sent.isTable()) {
                    boolean dolphin = sendsDolphinPower(file);
                    byte[] bytes = file.encodeLearned(massKg(file), currentWh, capacityWh, temp, dolphin ? PEAK_MOTOR_POWER_W : 0,
                            maxChargingRateW(dolphin, dc), sent, dc != null ? dc.curves : null);
                    sentFactor = sent.rolling;
                    sentAuxW = sent.drainAtTime[1][0];
                    adjustedSent = true;
                    adjustedFailed = false;
                    return bytes;
                }
            } catch (Throwable error) {
                adjustedFailed = true;
                c.modelFailed(massKg(file), wall);
                if (!adjustedFailureLogged) {
                    adjustedFailureLogged = true;
                    ReportLog.w(TAG, "adjusted model failed, BYD's table sent: " + BydEnergyReader.describe(error));
                }
            }
        }
        return encodeBydModel(file, currentWh, capacityWh, outsideC, dc);
    }

    // For the "energy model:" log line: the peak motor power and the max charging rate a table's model sends.
    private static String powerText(boolean dolphin, DcSent dc) {
        int rate = maxChargingRateW(dolphin, dc);
        return rate == 0 ? "none" : (dolphin ? PEAK_MOTOR_POWER_W : 0) + "/" + rate;
    }

    /** The max charging rate a table's model sends: this car's peak with its DC curves, else the Dolphin's, else none. */
    private static int maxChargingRateW(boolean dolphin, DcSent dc) {
        return dc != null ? dc.plan.peakW : dolphin ? MAX_CHARGING_RATE_W : 0;
    }

    /** This car's DC curves for one model ({@link BydDcCharging}): the plan, the shape and the curves. */
    private static final class DcSent {
        final BydDcCurve.Plan plan;
        final BydDcCurve.Shape shape;
        final List<byte[]> curves;

        DcSent(BydDcCurve.Plan plan, BydDcCurve.Shape shape, List<byte[]> curves) {
            this.plan = plan;
            this.shape = shape;
            this.curves = curves;
        }

        String describe() {
            return "source=" + plan.source + ";peak_w=" + plan.peakW + ";shape=" + shape.name + ";curves=" + curves.size();
        }
    }

    /**
     * Worker thread. This car's DC curves for the model being built (a table's, or the fallback's when [file] is null):
     * null without a plan (Auto with nothing learned, the switch off), for a table that keeps its per-temperature curves,
     * or when building them fails (logged once); {@link #dcNone} says which. The shape is the table's DC curve, else
     * {@link BydDcCurve#GENERIC}. AC curves too when the table has none (the fallback has no table).
     */
    private static DcSent dcFor(BydVehicleEnergyFile file, int capacityWh) {
        dcNone = BydDcCharging.NONE_PLAN;
        try {
            if (file != null && !file.takesDcCurves()) {
                dcNone = BydDcCharging.NONE_TABLE;
                return null;
            }
            BydDcCurve.Shape shape = file != null ? file.dcShape() : null;
            if (shape == null) shape = BydDcCurve.GENERIC;
            BydDcCurve.Plan plan = BydDcCharging.plan(shape);
            if (plan == null) return null;
            return new DcSent(plan, shape, BydDcCurve.curves(shape, plan, capacityWh, file == null || !file.hasAcCurve()));
        } catch (Throwable error) {
            dcNone = BydDcCharging.NONE_FAILED;
            if (!dcFailureLogged) {
                dcFailureLogged = true;
                ReportLog.w(TAG, "DC charging curves not built: " + BydEnergyReader.describe(error));
            }
            return null;
        }
    }

    // Worker thread: what this reading's model carries, for the dialog and the report; logged when it changes.
    private static void sentDc(DcSent dc) {
        dcSent = dc;
        String text = dc == null ? "none;" + BydDcCharging.NONE_NAMES[dcNone] : dc.describe() + ";" + dc.shape;
        if (!text.equals(dcLogged)) {
            dcLogged = text;
            ReportLog.i(TAG, "dc charging curves: " + text);
        }
    }

    // For the "energy model:" log line; the auxiliary power rounded so standing readings do not log every 10 s.
    private static String sentModelText() {
        return adjustedSent ? String.format(Locale.ROOT, ";model=adjusted;factor=%.3f;aux_w=%d", sentFactor, sentAuxW / 50 * 50)
                : ";model=table";
    }

    // Worker thread only. Feeds the calibration (built once the table is loaded) and saves it; a failure never touches the reading.
    private static void observeCalibration(BydVehicleEnergyFile file, BydEnergyReader.Sample sample, int currentWh, int outsideC,
                                           String signalText, Boolean acOn) {
        try {
            BydCalibration c = calibration;
            if (c != null && calibrationFile != file) {
                // Another table (chosen again once a capacity was measured): the factor is relative to its traction.
                saveCalibration(c);
                calibration = null;
                calibrationTried = false;
                c = null;
            }
            if (c == null) {
                if (!calibrationTried) {
                    calibrationTried = true;
                    BydCalibration loaded = loadCalibration(file);
                    // A saved one starts now, so this reading's model, the first Maps reads, is the adjusted one: Maps
                    // uploads the model for phone Maps 5 seconds after it starts, then every 2 hours. One that needs the
                    // drive records replayed starts after this reading, so the first model goes to Maps before the replay.
                    if (loaded != null && loaded.seeded()) startCalibration(file, loaded);
                    else if (loaded != null) worker.post(() -> startCalibration(file, loaded));
                }
                return;
            }
            BydCalibration.Reading r = new BydCalibration.Reading();
            r.wall = sample.wall;
            r.elapsed = sample.elapsed;
            r.energyWh = currentWh;
            r.soc = sample.soc;
            r.mileage01km = sample.mileage;
            r.speedKmh = sample.speedKmh;
            r.outsideC = outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : BydCalibration.UNKNOWN;
            r.currentRaw = signalInt(signalText, "current");
            r.vmaxMv = signalInt(signalText, "vmax");
            r.vminMv = signalInt(signalText, "vmin");
            r.acOn = acOn;
            r.massKg = massKg(file);
            c.setSpeedRatio(BydSpeedBands.speedRatio());
            c.observe(r);
            boolean routeEnded = false;
            for (String note : c.drainNotes()) {
                ReportLog.i(TAG, note);
                if (note.startsWith("calib_route") || note.startsWith("calib_reset")) routeEnded = true;
            }
            if (c.takeChanged()) calibrationDirty = true;
            if (calibrationDirty && (routeEnded || SystemClock.elapsedRealtime() - calibrationSavedAt >= CALIBRATION_SAVE_MS)) {
                saveCalibration(c);
            }
        } catch (Throwable error) {
            if (!calibrationFailureLogged) {
                calibrationFailureLogged = true;
                ReportLog.w(TAG, "calibration failed: " + BydEnergyReader.describe(error));
            }
        }
    }

    // Worker thread only. The saved calibration (a new one when none is saved or it does not load), with the stored trip
    // log's ratio; null when it cannot be built.
    private static BydCalibration loadCalibration(BydVehicleEnergyFile file) {
        try {
            BydVehicleEnergyFile.Predictor predictor = file.predictor();
            BydModelParts.Params prior = BydModelParts.Params.table(predictor);
            File stored = new File(context.getFilesDir(), CALIBRATION_FILE);
            String text = stored.isFile() ? readText(stored) : null;
            String before = BydCalibration.savedIdentity(text);
            // Another table, or the same table's values converted: the drive records so far priced Maps' forecasts with
            // the other one, so a later replay (a new calibration) starts from now.
            if (before != null && !before.equals(predictor.identity())) setRecordsFrom(predictor.identity());
            BydCalibration loaded = BydCalibration.load(text, prior, predictor.identity());
            loaded.setTripLogRatio(restoreTripLog(file));
            return loaded;
        } catch (Throwable error) {
            ReportLog.w(TAG, "calibration not started: " + BydEnergyReader.describe(error));
            return null;
        }
    }

    // Worker thread only. Uses the loaded calibration, first replaying the drive records already on the car into it when
    // it has not been seeded.
    private static void startCalibration(BydVehicleEnergyFile file, BydCalibration created) {
        try {
            if (!created.seeded()) seedCalibration(created, recordsFrom(file.predictionSha256));
            if (calibrationResetPending) {
                calibrationResetPending = false;
                created.reset();
            }
            for (String note : created.drainNotes()) ReportLog.i(TAG, note);
            // As each reading sets it before the calibration observes it, so a model built before the next reading has it too.
            created.setSpeedRatio(BydSpeedBands.speedRatio());
            calibrationFile = file;
            calibration = created;
            saveCalibration(created);
            ReportLog.i(TAG, "calibration: " + created.status().describe);
        } catch (Throwable error) {
            ReportLog.w(TAG, "calibration not started: " + BydEnergyReader.describe(error));
        }
    }

    // The newest drive-record files, oldest first, line by line (only S and F lines matter), from fromWall on (0: all).
    private static void seedCalibration(BydCalibration created, long fromWall) throws IOException {
        File[] files = new File(context.getFilesDir(), BydDriveLog.DIR).listFiles((dir, name) -> name.startsWith("records-")
                && name.endsWith(".csv"));
        if (files != null) {
            Arrays.sort(files, (a, b) -> a.getName().compareTo(b.getName()));
            for (int i = Math.max(0, files.length - SEED_FILES); i < files.length; i++) {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(files[i]), StandardCharsets.UTF_8))) {
                    for (String line; (line = in.readLine()) != null; ) {
                        // A line without a time goes through: seedLine judges it.
                        if ((line.startsWith("S,") || line.startsWith("F,"))
                                && (fromWall <= 0 || BydCalibration.recordWall(line) >= fromWall)) {
                            created.seedLine(line);
                        }
                    }
                }
            }
        }
        if (fromWall > 0) ReportLog.i(TAG, "calibration replay from " + fromWall + " (records priced with another table left out)");
        created.finishSeed();
    }

    /**
     * Worker thread only. Records from now on for the table identity {@code identity} ({@link #KEY_RECORDS_FROM}), set
     * when the calibration moves to another table or to the same table's converted values: the later of now and the
     * newest drive's end, so a head-unit clock still behind at the start lets none of the other table's drives through.
     * Written at once (commit), before the calibration saved with the new identity can make the change look done.
     */
    private static void setRecordsFrom(String identity) {
        try {
            long from = System.currentTimeMillis();
            BydDriveLog.Drive open = BydDriveLog.current();
            if (open != null) from = Math.max(from, open.endWall + 1);
            for (BydDriveLog.Drive drive : BydDriveLog.recent(1)) from = Math.max(from, drive.endWall + 1);
            boolean saved = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                    .putString(KEY_RECORDS_FROM, identity + "," + from).commit();
            ReportLog.i(TAG, "calibration records from " + from + " for this table" + (saved ? "" : " (not saved)"));
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not store where the records start", error);
        }
    }

    // The wall time from which the records were priced with this table identity; 0 for all.
    private static long recordsFrom(String identity) {
        try {
            String value = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_RECORDS_FROM, null);
            if (value == null || !value.startsWith(identity + ",")) return 0;
            return Long.parseLong(value.substring(identity.length() + 1));
        } catch (RuntimeException error) {
            return 0;
        }
    }

    // Worker thread only. Written to a temporary file and renamed over the old one.
    private static void saveCalibration(BydCalibration c) {
        calibrationSavedAt = SystemClock.elapsedRealtime();
        calibrationDirty = false;
        File target = new File(context.getFilesDir(), CALIBRATION_FILE), temp = new File(context.getFilesDir(), CALIBRATION_FILE + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(c.save().getBytes(StandardCharsets.UTF_8));
                out.flush();
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) throw new IOException("rename failed");
        } catch (Throwable error) {
            if (!calibrationSaveFailureLogged) {
                calibrationSaveFailureLogged = true;
                ReportLog.w(TAG, "calibration not saved: " + BydEnergyReader.describe(error));
            }
        }
    }

    /**
     * Worker thread only. The fallback model for this reading: in Automatic the fallback calibration's curve times its
     * factor, the calibration fed with this reading first (observeFallback); the learner's own model before the
     * calibration exists, in Fixed or Manual, or when the factor cannot be applied.
     */
    private static byte[] encodeFallback(BydEnergyReader.Sample sample, int currentWh, int capacityWh, int outsideC,
                                         String signalText, Boolean acOn, BydVehicleModel.Model model, DcSent dc) {
        boolean auto = model.mode == BydVehicleModel.AUTO;
        if (auto) observeFallback(sample, currentWh, outsideC, signalText, acOn, model);
        BydCalibration c = fallbackCalibration;
        BydVehicleModel.Curve curve = fallbackCurve;
        if (c != null && curve != null && auto) {
            try {
                double factor = c.fallbackFactor(curve.identity(), sample.wall);
                byte[] bytes = encodeEnergyModel(currentWh, capacityWh, (float) (curve.a * factor), (float) (curve.b * factor),
                        (float) (curve.c * factor), dc);
                // Set once, so the dialog and the report never see this reading half done.
                fallbackFactor = factor;
                fallbackAdjusted = true;
                return bytes;
            } catch (Throwable error) {
                if (!fallbackFailureLogged) {
                    fallbackFailureLogged = true;
                    ReportLog.w(TAG, "fallback calibration not applied: " + BydEnergyReader.describe(error));
                }
            }
        }
        fallbackAdjusted = false;
        // Maps gets a model the calibration did not price: nothing counts until it gets one again.
        if (c != null) c.notPriced(BydVehicleModel.Curve.of(model).identity(), sample.wall);
        return encodeEnergyModel(currentWh, capacityWh, model, dc);
    }

    // Worker thread only. Loads the fallback calibration once; while no route counted and none is open it follows the
    // learner's curve; applies the dialog's reset; then feeds this reading (the GPS speed where the car gives none, as
    // DiLink 5's drive records take it) and saves at most once a minute and after a route. A failure never touches the reading.
    private static void observeFallback(BydEnergyReader.Sample sample, int currentWh, int outsideC, String signalText,
                                        Boolean acOn, BydVehicleModel.Model model) {
        try {
            BydVehicleModel.Curve learner = BydVehicleModel.Curve.of(model);
            BydCalibration c = fallbackCalibration;
            if (c == null) {
                if (fallbackTried) return;
                fallbackTried = true;
                c = loadFallback(learner);
                if (c == null) return;
            }
            BydVehicleModel.Curve curve = fallbackCurve;
            if (fallbackResetPending) {
                fallbackResetPending = false;
                c = startFallback(null, learner, "reset");
            } else if ((curve == null || !learner.identity().equals(curve.identity())) && c.canChangeCurve()) {
                c = startFallback(null, learner, "learner");
            }
            BydCalibration.Reading r = new BydCalibration.Reading();
            r.wall = sample.wall;
            r.elapsed = sample.elapsed;
            r.energyWh = currentWh;
            r.soc = sample.soc;
            r.mileage01km = sample.mileage;
            r.speedKmh = Double.isNaN(sample.speedKmh) ? standstillAsZero(sample.gpsKmh) : sample.speedKmh;
            r.outsideC = outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : BydCalibration.UNKNOWN;
            // The current only tells charging while standing; no auxiliary power is learned.
            r.currentRaw = signalInt(signalText, "current");
            r.vmaxMv = signalInt(signalText, "vmax");
            r.vminMv = signalInt(signalText, "vmin");
            r.acOn = acOn;
            r.massKg = DEMO_MASS_KG;
            c.observe(r);
            boolean routeEnded = false;
            for (String note : c.drainNotes()) {
                ReportLog.i(TAG, "fallback " + note);
                if (note.startsWith("calib_route") || note.startsWith("calib_reset")) routeEnded = true;
            }
            if (c.takeChanged()) fallbackDirty = true;
            if (fallbackDirty && (routeEnded || SystemClock.elapsedRealtime() - fallbackSavedAt >= CALIBRATION_SAVE_MS)) {
                saveFallback(c);
            }
        } catch (Throwable error) {
            if (!fallbackFailureLogged) {
                fallbackFailureLogged = true;
                ReportLog.w(TAG, "fallback calibration failed: " + BydEnergyReader.describe(error));
            }
        }
    }

    // Worker thread only. The saved fallback calibration with the curve it was measured on; a new one on the learner's
    // curve when none is saved or its curve does not read. Null when it cannot be read at all.
    private static BydCalibration loadFallback(BydVehicleModel.Curve learner) {
        try {
            File stored = new File(context.getFilesDir(), FALLBACK_CALIBRATION_FILE);
            String text = stored.isFile() ? readText(stored) : null;
            BydVehicleModel.Curve saved = BydVehicleModel.Curve.parse(BydCalibration.savedIdentity(text));
            return startFallback(text, saved != null ? saved : learner, text == null ? "new" : "loaded");
        } catch (Throwable error) {
            ReportLog.w(TAG, "fallback calibration not started: " + BydEnergyReader.describe(error));
            return null;
        }
    }

    // Worker thread only. The fallback calibration for a curve, from the saved text (null: a new one), in use and saved.
    private static BydCalibration startFallback(String saved, BydVehicleModel.Curve curve, String why) {
        BydCalibration created = BydCalibration.withoutAux(saved, curve.identity());
        for (String note : created.drainNotes()) ReportLog.i(TAG, "fallback " + note);
        fallbackCurve = curve;
        fallbackCalibration = created;
        saveFallback(created);
        ReportLog.i(TAG, "fallback calibration (" + why + "): " + curve.identity() + ";" + created.status().describe);
        return created;
    }

    // Worker thread only. Written to a temporary file and renamed over the old one.
    private static void saveFallback(BydCalibration c) {
        fallbackSavedAt = SystemClock.elapsedRealtime();
        fallbackDirty = false;
        File target = new File(context.getFilesDir(), FALLBACK_CALIBRATION_FILE);
        File temp = new File(context.getFilesDir(), FALLBACK_CALIBRATION_FILE + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(c.save().getBytes(StandardCharsets.UTF_8));
                out.flush();
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) throw new IOException("rename failed");
        } catch (Throwable error) {
            if (!fallbackSaveFailureLogged) {
                fallbackSaveFailureLogged = true;
                ReportLog.w(TAG, "fallback calibration not saved: " + BydEnergyReader.describe(error));
            }
        }
    }

    private static String readText(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    // Worker thread only. BydSignalProbe's key=value list for this reading, "" without the probe; never throws.
    private static String readSignals() {
        BydSignalProbe probe = signals;
        if (probe == null) return "";
        try {
            String text = probe.read();
            return text == null ? "" : text;
        } catch (Throwable error) {
            return "";
        }
    }

    /** One value of BydSignalProbe's "key=value|key=value" text; null when missing. */
    private static String signalValue(String text, String key) {
        if (text == null || text.isEmpty()) return null;
        int from = 0;
        while (from <= text.length()) {
            int end = text.indexOf('|', from);
            if (end < 0) end = text.length();
            if (end - from > key.length() && text.startsWith(key, from) && text.charAt(from + key.length()) == '=') {
                return text.substring(from + key.length() + 1, end);
            }
            from = end + 1;
        }
        return null;
    }

    /** A signal as an int, BydCalibration.UNKNOWN when missing or not a number ("unavailable"). */
    private static int signalInt(String text, String key) {
        String value = signalValue(text, key);
        return value == null ? BydCalibration.UNKNOWN : BydCalibration.integer(value);
    }

    /**
     * The fallback model in Maps' OEM energy-model proto: 1 vehicle info {2 mass,
     * 3 battery level, 4 capacity: {1 mean}; 9 peak motor power, 10 maximum charging rate}, 2 road load
     * {1 rolling N, 2 linear N/(m/s), 3 drag N/(m/s)^2: {1 float}}; with this car's DC curves ([dc], null for none) also
     * 8 charging curves, and the car's peak as the maximum charging rate instead of Google's demo value.
     */
    private static byte[] encodeEnergyModel(int currentWh, int capacityWh, BydVehicleModel.Model model, DcSent dc) {
        return encodeEnergyModel(currentWh, capacityWh, model.a, model.b, model.c, dc);
    }

    /** The fallback model with this road load (the fallback calibration's curve times its factor). */
    private static byte[] encodeEnergyModel(int currentWh, int capacityWh, float a, float b, float c, DcSent dc) {
        ByteArrayOutputStream battery = new ByteArrayOutputStream();
        writeMessage(battery, 2, energy(DEMO_MASS_KG));
        writeMessage(battery, 3, energy(currentWh));
        writeMessage(battery, 4, energy(capacityWh));
        writeVarintField(battery, 9, DEMO_PEAK_MOTOR_POWER_W);
        writeVarintField(battery, 10, dc != null ? dc.plan.peakW : DEMO_MAX_CHARGING_RATE_W);
        ByteArrayOutputStream roadLoad = new ByteArrayOutputStream();
        writeMessage(roadLoad, 1, force(a));
        writeMessage(roadLoad, 2, force(b));
        writeMessage(roadLoad, 3, force(c));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeMessage(out, 1, battery.toByteArray());
        writeMessage(out, 2, roadLoad.toByteArray());
        if (dc != null) writeMessage(out, 8, BydDcCurve.message(dc.curves));
        return out.toByteArray();
    }

    private static byte[] energy(int wattHours) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeVarintField(out, 1, wattHours);
        return out.toByteArray();
    }

    private static byte[] force(float value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeVarint(out, 1 << 3 | FIXED32);
        int bits = Float.floatToIntBits(value);
        for (int shift = 0; shift < 32; shift += 8) out.write(bits >>> shift);
        return out.toByteArray();
    }

    private static void writeMessage(ByteArrayOutputStream out, int field, byte[] message) {
        writeVarint(out, field << 3 | LENGTH_DELIMITED);
        writeVarint(out, message.length);
        out.write(message, 0, message.length);
    }

    private static void writeVarintField(ByteArrayOutputStream out, int field, int value) {
        writeVarint(out, field << 3 | VARINT);
        writeVarint(out, value);
    }

    private static void writeVarint(ByteArrayOutputStream out, int value) {
        while ((value & ~0x7F) != 0) {
            out.write(value & 0x7F | 0x80);
            value >>>= 7;
        }
        out.write(value);
    }

    // BYD's trip log (BydTripLog): read by itself at Maps' start (poll), or from the dialog's card on the owner's tap.

    // Worker thread: the automatic read through the car's ADB, TRIP_LOG_ADB_DELAY_MS after the table was chosen at
    // Maps' start; not when BYD battery went off meanwhile or a read already gave a summary.
    private static void quietTripLog() {
        if (tripLogReading || !active || energyFile == null || !tripLogDue()) {
            tripLogAuto = false;
            return;
        }
        readTripLog(BydTripLogReader.ADB_QUIET);
    }

    // Worker thread only. No summary priced against this table (restoreTripLog), or the last one is older than
    // TRIP_LOG_EVERY_MS.
    private static boolean tripLogDue() {
        BydTripLog.Summary s = tripLog;
        long at = tripLogAt, now = System.currentTimeMillis();
        return s == null || at <= 0 || at > now || now - at >= TRIP_LOG_EVERY_MS;
    }

    /** The card: no summary yet, the automatic attempt over, and no "Not now". */
    private static boolean tripLogCardWanted(Context context) {
        if (!active || energyFile == null || tripLog != null || !tripLogTried || tripLogAuto) return false;
        try {
            return !context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_TRIP_LOG_DISMISSED, false);
        } catch (RuntimeException error) {
            return false;
        }
    }

    private static void dismissTripLogCard(Context context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_TRIP_LOG_DISMISSED, true).apply();
        ReportLog.i(TAG, "BYD trip log card: not now");
    }

    /** From the card's Allow: the storage permission first where it works (DiLink 3), else the car's ADB. Main thread. */
    private static void requestTripLog(Activity activity) {
        if (tripLogReading || !active) return;
        boolean storage = BydTripLogReader.storageRoute();
        if (storage && !BydTripLogReader.permitted(activity) && !tripLogPermissionAsked) {
            // Android's own dialog; the battery dialog reads the log once the answer is Allow.
            tripLogPermissionAsked = true;
            try {
                BydTripLogReader.requestPermission(activity);
                return;
            } catch (RuntimeException error) {
                ReportLog.w(TAG, "storage permission not requested", error);
            }
        }
        // A file that could not be read (or no storage route): the car's ADB.
        readTripLog(storage && BydTripLogReader.permitted(activity) && !tripLogFileFailed ? BydTripLogReader.FILE
                : BydTripLogReader.ADB_ASK);
    }

    // The file on the worker; the car's ADB on a background thread (asking, it may wait up to a minute for Allow), then
    // the worker.
    private static void readTripLog(int route) {
        tripLogReading = true;
        tripLogTried = true;
        boolean adb = route != BydTripLogReader.FILE;
        Runnable read = () -> {
            List<BydTripLog.Trip> trips = null;
            String error = null;
            try {
                trips = BydTripLogReader.read(context, route);
            } catch (Throwable failure) {
                error = BydEnergyReader.describe(failure);
            }
            List<BydTripLog.Trip> result = trips;
            String failure = error;
            if (!postToWorker(() -> tripLogDone(result, failure, route), 0)) tripLogReading = false;
        };
        if (adb) Utils.runOnBackgroundThread(read);
        else if (!postToWorker(read, 0)) tripLogReading = false;
    }

    // Worker thread only. Prices the trips against the table Maps gets, keeps the summary and gives the calibration its ratio.
    private static void tripLogDone(List<BydTripLog.Trip> trips, String error, int route) {
        try {
            tripLogDoneLocked(trips, error, route);
        } finally {
            // Last, so the dialog never sees the read over without its result.
            tripLogAuto = false;
            tripLogReading = false;
        }
    }

    private static void tripLogDoneLocked(List<BydTripLog.Trip> trips, String error, int route) {
        String source = BydTripLogReader.ROUTES[route];
        if (trips == null) {
            // The last good summary keeps its own time and source. A quiet attempt that could not read is no error to
            // show: the card asks instead (and the next start tries again).
            if (route == BydTripLogReader.ADB_QUIET) tripLogQuiet = error;
            else tripLogError = error;
            if (route == BydTripLogReader.FILE) tripLogFileFailed = true;
            ReportLog.i(TAG, "BYD trip log not read (" + source + "): " + error);
            return;
        }
        long now = System.currentTimeMillis();
        try {
            BydVehicleEnergyFile file = energyFile;
            BydTripLog.Summary summary = BydTripLog.summarize(trips, file != null ? file.predictor() : null,
                    file != null ? massKg(file) : 0, file != null ? bydTemperature(file, sampleOutsideC) : 0, sampleEnergyWh,
                    sampleCapacityWh, now);
            if (summary.clockBehind()) {
                // Every trip later than now: the head unit's clock is behind (before its time is set). The last good summary
                // and the factor's centre stay; the next start reads again.
                String behind = "the head unit's clock is behind (" + summary.future + " trips dated after today)";
                if (route == BydTripLogReader.ADB_QUIET) tripLogQuiet = behind;
                else tripLogError = behind;
                ReportLog.i(TAG, "BYD trip log not used (" + source + "): " + behind);
                return;
            }
            tripLogAt = now;
            tripLogSource = source;
            tripLog = summary;
            tripLogError = null;
            ReportLog.i(TAG, "BYD trip log (" + tripLogSource + "): " + summary.describe() + (file != null ? ";table=" + file.name : ""));
            BydCalibration c = calibration;
            if (c != null && file != null && calibrationFile == file) c.setTripLogRatio(summary.ratio);
            if (file != null) {
                JSONObject stored = new JSONObject().put("table", file.name).put("prediction", file.predictionSha256)
                        .put("source", tripLogSource).put("at", tripLogAt)
                        .put("trips", summary.trips).put("km", summary.km).put("kwh", summary.kwh).put("used", summary.used)
                        .put("used_km", summary.usedKm).put("used_kwh", summary.usedKwh).put("table_kwh", summary.tableKwh)
                        .put("newest", summary.newestMs);
                if (!Double.isNaN(summary.ratio)) stored.put("ratio", summary.ratio);
                context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY_TRIP_LOG, stored.toString()).apply();
                checkMismatch(summary.ratio, true);
            }
        } catch (Throwable failure) {
            tripLogError = BydEnergyReader.describe(failure);
            ReportLog.w(TAG, "BYD trip log not used: " + tripLogError);
        }
    }

    // Worker thread only. The stored summary when it was priced against [file]'s table: shown in the dialog, its ratio returned.
    private static double restoreTripLog(BydVehicleEnergyFile file) {
        try {
            String text = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_TRIP_LOG, null);
            if (text == null) return Double.NaN;
            JSONObject stored = new JSONObject(text);
            if (!file.name.equals(stored.optString("table"))) return Double.NaN;
            // Priced against this table's data: the prediction hash from 0.2.2 on; a summary stored before it only
            // for a table read as stored (one in km/h units was priced against its unconverted road load).
            String prediction = stored.optString("prediction", "");
            if (prediction.isEmpty() ? file.roadLoadKmh : !prediction.equals(file.predictionSha256)) return Double.NaN;
            BydTripLog.Summary summary = new BydTripLog.Summary();
            summary.trips = stored.optInt("trips");
            summary.km = stored.optDouble("km", 0);
            summary.kwh = stored.optDouble("kwh", 0);
            summary.used = stored.optInt("used");
            summary.usedKm = stored.optDouble("used_km", 0);
            summary.usedKwh = stored.optDouble("used_kwh", 0);
            summary.tableKwh = stored.optDouble("table_kwh", 0);
            summary.newestMs = stored.optLong("newest");
            summary.ratio = stored.optDouble("ratio", Double.NaN);
            if (tripLog == null) {
                tripLog = summary;
                tripLogAt = stored.optLong("at");
                tripLogSource = stored.optString("source", "file");
            }
            return summary.ratio;
        } catch (Throwable error) {
            ReportLog.w(TAG, "stored BYD trip log not read: " + BydEnergyReader.describe(error));
            return Double.NaN;
        }
    }

    // Worker thread only. Models outside DEFAULT_ON_MODEL_IDS: a ratio (the speed bands', else the trip log's) further from
    // BYD's table than the learning covers keeps the default off from the next start; a ratio within keeps it on.
    private static void checkMismatch(double ratio, boolean tripLogRatio) {
        if (Double.isNaN(ratio) || defaultOnModel(modelId(context))) return;
        // The speed bands decide once they have MISMATCH_POOLS pools; the trip log only before.
        boolean bands = BydSpeedBands.speedPools() >= MISMATCH_POOLS;
        if (tripLogRatio ? bands : !bands) return;
        boolean far = tripLogRatio ? ratio < MISMATCH_LOG_LOW || ratio > MISMATCH_LOG_HIGH
                : ratio < MISMATCH_BANDS_LOW || ratio > MISMATCH_BANDS_HIGH;
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        if (preferences.getBoolean(KEY_MISMATCH, false) == far) return;
        String text = String.format(Locale.ROOT, "%s ×%.2f", tripLogRatio ? "trip_log" : "speed_bands", ratio);
        preferences.edit().putBoolean(KEY_MISMATCH, far).putString(KEY_MISMATCH_TEXT, text).apply();
        ReportLog.i(TAG, "model check: " + text + (far ? ", far from BYD's table: off by default from the next start"
                : ", within what the learning covers: on by default"));
    }

    // Worker thread only. A hybrid-size battery (MIN_BEV_WH): Maps gets no model while the readings say so (withdrawn if it
    // had one) and the levels show; HYBRID_READINGS in a row store the verdict, which holds from the next start.
    private static void hybridBattery(int capacityWh) {
        boolean electric = BydHybrid.electric();
        if (++smallReadings == HYBRID_READINGS && !electric && BydHybrid.stored(context).isEmpty()) {
            BydHybrid.store(context, BydHybrid.sizeVerdict(capacityWh), HYBRID_READINGS + " readings of a hybrid's size");
        }
        smallBatteryWh = capacityWh;
        BydHybrid.small(!electric);
        withdrawModel();
    }

    // Worker thread only: Maps gets no model, and the one it had is taken back.
    private static void withdrawModel() {
        BydDisplayCurve.clear();
        if (energyModel != null) {
            energyModel = null;
            adjustedSent = false;
            fallbackAdjusted = false;
            notifyModelChanged();
        }
    }

    // Worker thread only. A refused BYD SDK read before any reading in this process: DENIED_READS in a row store the verdict,
    // which keeps the default off from the next start. Another failure starts the count again.
    private static void readingDenied(Throwable error) {
        if (readingSeen || !(error instanceof SecurityException)) {
            deniedReads = 0;
            return;
        }
        if (++deniedReads != DENIED_READS) return;
        deniedNow = true;
        String text = BydEnergyReader.describe(error);
        if (text.length() > 120) text = text.substring(0, 120);
        try {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_DENIED, true)
                    .putString(KEY_DENIED_TEXT, text).putString(KEY_DENIED_BUILD, deniedBuild()).apply();
        } catch (RuntimeException ignored) {
            // The notice still shows in this process.
        }
        ReportLog.i(TAG, "BYD SDK refused " + DENIED_READS + " reads in a row (" + text
                + "): not supported on this car, off by default from the next start");
        ReportBuilder.saveSnapshot(context, true);
    }

    // Worker thread only. The first BYD SDK reading in this process withdraws a refused-reads verdict.
    private static void readingAllowed() {
        if (readingSeen) return;
        readingSeen = true;
        deniedReads = 0;
        boolean stored = storedDenied(context);
        if (!deniedNow && !stored) return;
        deniedNow = false;
        try {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_DENIED, false).apply();
        } catch (RuntimeException ignored) {
            // Withdrawn at the next start's reading.
        }
        ReportLog.i(TAG, "BYD SDK reading works: the refused-reads verdict is withdrawn");
    }

    /** The refused-reads verdict as this process started with it (see {@link #readingDenied}). */
    private static boolean denied(Context context) {
        Boolean value = startDenied;
        if (value != null) return value;
        value = storedDenied(context);
        startDenied = value;
        return value;
    }

    // The stored verdict, when it was found on this head unit build with this patches version.
    private static boolean storedDenied(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            return preferences.getBoolean(KEY_DENIED, false) && deniedBuild().equals(preferences.getString(KEY_DENIED_BUILD, ""));
        } catch (RuntimeException error) {
            return false;
        }
    }

    private static String deniedBuild() {
        return Build.FINGERPRINT + " " + Utils.getPatchesReleaseVersion();
    }

    private static String deniedText(Context context) {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_DENIED_TEXT, "");
        } catch (RuntimeException error) {
            return "";
        }
    }

    // Worker thread only. A reading published after hybrid-size ones: the dialog's hybrid notice goes. A full-size one
    // ([capacityWh] above 0: SOC 10% or more, at least MIN_BEV_WH) shows those were not this car's battery: the count starts
    // again and a verdict they stored in this process is withdrawn. 0: published for another reason (the owner's choice,
    // SOC below 10%), the count stays.
    private static void fullSizeBattery(int capacityWh) {
        smallBatteryWh = 0;
        BydHybrid.small(false);
        if (capacityWh <= 0) return;
        boolean stored = smallReadings >= HYBRID_READINGS;
        smallReadings = 0;
        String text = String.format(Locale.ROOT, "full_size_kwh %.1f", capacityWh / 1000.0);
        if (stored && BydHybrid.bySize(BydHybrid.stored(context))) BydHybrid.store(context, "", text);
        ReportLog.i(TAG, "model check: " + text + " after hybrid-size readings");
    }

    /** The owner turned BYD battery on or off in the dialog (the stored choice wins over every default). */
    private static boolean userChose(Context context) {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).contains(KEY_ENABLED);
        } catch (RuntimeException error) {
            return false;
        }
    }

    /**
     * The stored verdict (see {@link #checkMismatch}) as this process read it first: it decides the default at the start
     * and keeps deciding it until the next start, so a verdict found while running turns nothing off mid-drive.
     */
    private static boolean mismatch(Context context) {
        Boolean value = startMismatch;
        if (value != null) return value;
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            // Maps' other processes only read: one writing its older copy of the file could undo the main process's keys.
            if (context.getPackageName().equals(Application.getProcessName())) withdrawRoadUnitsVerdict(context, preferences);
            // Up to 0.3.0 a hybrid's battery size was kept here (BydHybrid.stored).
            value = preferences.getBoolean(KEY_MISMATCH, false) && !BydHybrid.bySize(preferences.getString(KEY_MISMATCH_TEXT, ""));
        } catch (RuntimeException error) {
            value = false;
        }
        startMismatch = value;
        return value;
    }

    /**
     * Once per install, in the main process ({@link #KEY_ROAD_UNITS_CHECKED}): a stored verdict that BYD's table predicted
     * far too little (the speed bands' or the trip log's ratio above 1) is withdrawn when the table it was measured on
     * stores its road load in km/h units ({@link BydVehicleEnergyFile#KMH_DRAG_BELOW}). Up to 0.2.1 such a table was
     * read as m/s and predicted too little at speed; the check decides again from this car's data on the converted
     * table. A verdict measured on a table read as stored, or whose table is not known, stays.
     */
    private static void withdrawRoadUnitsVerdict(Context context, SharedPreferences preferences) {
        if (preferences.getBoolean(KEY_ROAD_UNITS_CHECKED, false)) return;
        String text = preferences.getString(KEY_MISMATCH_TEXT, "");
        String table = preferences.getBoolean(KEY_MISMATCH, false) && predictedTooLittle(text) ? verdictTable(context, text) : null;
        Boolean kmh = table != null ? storedInKmh(context, table) : Boolean.FALSE;
        if (kmh == null) {
            // The table could not be read: checked again at the next start.
            ReportLog.i(TAG, "model check: " + text + " not checked: " + table + " not readable");
            return;
        }
        SharedPreferences.Editor edit = preferences.edit().putBoolean(KEY_ROAD_UNITS_CHECKED, true);
        if (kmh) edit.putBoolean(KEY_MISMATCH, false).putString(KEY_MISMATCH_TEXT, "road_units_withdrawn (" + text + ")");
        edit.apply();
        if (table != null) {
            ReportLog.i(TAG, "model check: " + text + (kmh ? " withdrawn once: measured on " + table
                    + ", whose road load in km/h units is now read in m/s" : " kept: measured on " + table + ", read as stored"));
        }
    }

    /** A verdict text of {@link #checkMismatch} ("speed_bands ×2.12", "trip_log ×3.20") on the side of a table predicting too little. */
    static boolean predictedTooLittle(String text) {
        int at = text.indexOf('×');
        if (at < 0 || !text.startsWith("speed_bands ") && !text.startsWith("trip_log ")) return false;
        try {
            return Double.parseDouble(text.substring(at + 1).trim()) > 1;
        } catch (NumberFormatException error) {
            return false;
        }
    }

    /** The table (asset name) a verdict was measured on: the speed bands' saved table, or the stored trip log's; null if not known. */
    private static String verdictTable(Context context, String text) {
        try {
            if (text.startsWith("speed_bands ")) return BydSpeedBands.savedTable(context);
            String log = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_TRIP_LOG, null);
            String table = log == null ? "" : new JSONObject(log).optString("table", "");
            return table.isEmpty() ? null : table;
        } catch (Throwable error) {
            return null;
        }
    }

    /** Whether DiCarServer's table {@code name} stores its road load in km/h units; null if it cannot be read. */
    private static Boolean storedInKmh(Context context, String name) {
        try (InputStream in = context.createPackageContext(DICAR_PACKAGE, 0).getAssets().open(name)) {
            return BydVehicleEnergyFile.read(in, name).roadLoadKmh;
        } catch (Throwable error) {
            return null;
        }
    }

    // The dialog's line: the summary, the read in progress, why it failed, or how to read it.
    private static String tripLogText(AppLanguage.Language language, MapsUnits.Shown u) {
        if (tripLogReading) return language.choose("Reading…", "กำลังอ่าน…", "Leyendo…");
        BydTripLog.Summary s = tripLog;
        String error = tripLogError;
        StringBuilder text = new StringBuilder();
        if (s != null && s.km > 0) {
            text.append(String.format(Locale.ROOT, language.choose(
                    "%.1f" + NBSP + u.per100 + " over %d trips, %.0f" + NBSP + u.distance + " in 120 days",
                    "%.1f" + NBSP + u.per100 + " จาก %d ทริป %.0f" + NBSP + u.distance + " ใน 120 วัน",
                    "%.1f" + NBSP + u.per100 + " en %d trayectos, %.0f" + NBSP + u.distance + " en 120 días"),
                    u.consumption(s.consumption()), s.trips, u.of(s.km)));
            if (!Double.isNaN(s.ratio)) {
                text.append(String.format(Locale.ROOT, language.choose(
                        "\nTrips averaging %d" + NBSP + u.speed + " or more used ×%.2f of BYD's table",
                        "\nทริปเฉลี่ย %d" + NBSP + u.speed + " ขึ้นไป ใช้ไฟ ×%.2f ของตาราง BYD",
                        "\nTrayectos con media de %d" + NBSP + u.speed + " o más usaron ×%.2f de la tabla de BYD"),
                        Math.round(u.of(20)), s.ratio));
            }
        } else if (s != null) {
            text.append(language.choose("No trips in 120 days", "ไม่มีทริปใน 120 วัน", "Sin trayectos en 120 días"));
        }
        if (error != null) {
            if (text.length() > 0) text.append('\n');
            text.append(language.choose("Not read: ", "อ่านไม่ได้: ", "No leído: ")).append(error);
        }
        if (text.length() > 0) return text.toString();
        return language.choose("Not read yet", "ยังไม่ได้อ่าน", "Aún no leído");
    }

    // The card's text: what Allow does on this car, or why the last tap did not read it.
    private static String tripLogCardText(AppLanguage.Language language) {
        if (tripLogReading) return language.choose("Reading the car's trip log…", "กำลังอ่านบันทึกทริปของรถ…",
                "Leyendo el registro de viajes del coche…");
        StringBuilder text = new StringBuilder(language.choose(
                "Let Maps read the car's trip log, so the battery is accurate from day one.",
                "ให้ Maps อ่านบันทึกทริปของรถ เพื่อให้แบตแม่นตั้งแต่วันแรก",
                "Permite que Maps lea el registro de viajes del coche para que la batería sea precisa desde el primer día."));
        boolean storage = BydTripLogReader.storageRoute() && !BydTripLogReader.permitted(context) && !tripLogPermissionAsked;
        if (!storage) {
            text.append(language.choose(" Maps reads it through the car's ADB. If Android asks \"Allow USB debugging?\", tap Allow.",
                    " Maps อ่านผ่าน ADB ของรถ ถ้า Android ถามเรื่องการแก้ไขข้อบกพร่องผ่าน USB ให้กด อนุญาต",
                    " Maps lo lee mediante el ADB del coche. Si Android pregunta \"¿Permitir depuración USB?\", toca Permitir."));
        }
        String error = tripLogError;
        if (error != null) text.append(language.choose("\nNot read: ", "\nอ่านไม่ได้: ", "\nNo leído: ")).append(error);
        return text.toString();
    }

    /** The battery's share above 90% (91 to 100%), for the km per 1% of the whole battery. */
    private static final double HIGH_SHARE = (100 - BydSpeedBands.HIGH_SOC) / 100.0;

    /**
     * The dialog's km per 1%, one value for the whole battery, so it no longer changes when the battery passes 90% (Details
     * keeps the two ranges): each range weighted by its share of the battery, 10% above 90% and
     * 90% below, so where the owner drove (a charge to 100%) does not pull it up. A range's value: its whole percents once
     * {@link #MIN_KM_LEVELS}; else its energy per percent (its percents once {@link #MIN_LEVELS}; below 90% else the
     * reading's own average) over the speed bands' measured consumption, or the learned one after {@link #MIN_KM_WINDOWS}
     * windows. Without a value for 90% and below: NaN (learning); without one above 90%: the value below alone. The
     * learner's starting value alone gave 4.5 where one car did 3.2.
     */
    static double kmPerPercent(double soc, int energyWh, BydVehicleModel.Status model) {
        BydSpeedBands.LevelStatus[] levels = BydSpeedBands.levelStatus();
        double consumption = BydSpeedBands.speedConsumption();
        if (!(consumption > 0) && model.windows >= MIN_KM_WINDOWS) consumption = model.consumption;
        double below = rangeKm(levels[1], consumption, energyWh / (soc + BydSocFraction.MIDPOINT));
        if (Double.isNaN(below)) return Double.NaN;
        double above = rangeKm(levels[0], consumption, Double.NaN);
        return Double.isNaN(above) ? below : HIGH_SHARE * above + (1 - HIGH_SHARE) * below;
    }

    // One range's km per 1%: measured, else its energy per percent ([fallbackWh] with too few percents) over
    // [consumption] (kWh/100 km); NaN without either.
    private static double rangeKm(BydSpeedBands.LevelStatus level, double consumption, double fallbackWh) {
        if (level.count >= MIN_KM_LEVELS && level.kmPerPercent > 0) return level.kmPerPercent;
        double wh = level.count >= MIN_LEVELS ? level.kwhPerPercent * 1000 : fallbackWh;
        return consumption > 0 && wh > 0 ? wh / (consumption * 10) : Double.NaN;
    }

    /** The whole battery's kWh per 1% for Details, weighted as {@link #kmPerPercent}; NaN before 3 percents at 90% and below. */
    static double kwhPerPercent() {
        BydSpeedBands.LevelStatus[] levels = BydSpeedBands.levelStatus();
        if (levels[1].count < MIN_LEVELS) return Double.NaN;
        if (levels[0].count < MIN_LEVELS) return levels[1].kwhPerPercent;
        return HIGH_SHARE * levels[0].kwhPerPercent + (1 - HIGH_SHARE) * levels[1].kwhPerPercent;
    }

    // Only the dialog requests this cache. A reset or a different table detaches even an unfinished read.
    private static RangeData rangeData;

    private static final class RangeData {
        static final long REUSE_MS = 15 * 60 * 1000;
        final BydVehicleEnergyFile file;
        final boolean miles;
        final long startedAt = SystemClock.elapsedRealtime();
        // The reader publishes both fields by writing measured last.
        BydVehicleEnergyFile.Predictor predictor;
        volatile BydSpeedRange measured;

        RangeData(BydVehicleEnergyFile file, boolean miles) {
            this.file = file;
            this.miles = miles;
        }

        void read(File dir, long fromWall) {
            new Thread(() -> {
                try {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                    predictor = file.predictor();
                    measured = BydSpeedRange.read(dir, fromWall, miles);
                } catch (Exception error) {
                    ReportLog.w(TAG, "speed range unavailable from records", error);
                    measured = new BydSpeedRange(miles);
                }
            }, "BydSpeedRange").start();
        }
    }

    // Settings row. The patch adds it to Maps' Settings list, before About & help.

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("BYD battery", "แบตเตอรี่ BYD", "Batería BYD");
    }

    /** Injection point: the row subtitle, the current state. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!SafeMode.on(context, SafeMode.BYD_BATTERY)) {
            return language.choose("Off for now (back on in ", "ปิดชั่วคราว (เปิดคืนใน ", "Desactivado por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        if (!isEnabled(context)) {
            if (isByd() && hasBydSdk() && denied(context)) return language.choose("Off · the car refuses battery reads",
                    "ปิด · ระบบรถไม่ให้อ่านแบต", "Desactivado · el coche no permite leer la batería");
            if (untestedByd(context) && mismatch(context)) return language.choose("Off · car data does not fit",
                    "ปิด · ข้อมูลรถไม่เข้ากัน", "Desactivado · los datos del coche no encajan");
            if (untestedByd(context)) return language.choose("Off · model not tested", "ปิด · ยังไม่ได้ทดสอบรุ่นนี้",
                    "Desactivado · modelo no probado");
            return language.choose("Off", "ปิด", "Desactivado");
        }
        if (deniedNow) return language.choose("On · the car refuses battery reads", "เปิด · ระบบรถไม่ให้อ่านแบต",
                "Activado · el coche no permite leer la batería");
        if (BydHybrid.on()) return language.choose("On · hybrid, levels only", "เปิด · รถไฮบริด แสดงเฉพาะระดับ",
                "Activado · híbrido, solo niveles");
        if (!active) return language.choose("On · no BYD system found", "เปิด · ไม่พบระบบรถ BYD",
                "Activado · no se encontró el sistema BYD");
        double soc = lastSoc;
        if (Double.isNaN(soc)) return language.choose("On · waiting for the battery", "เปิด · รอแบตเตอรี่",
                "Activado · esperando la batería");
        // With BYD's table the load preset, which the user changes before a trip.
        if (energyFile != null) {
            return String.format(Locale.ROOT, language.choose("On · %.0f%% · %s", "เปิด · %.0f%% · %s", "Activado · %.0f%% · %s"), soc,
                    loadName(loadKg, language).toLowerCase(Locale.ROOT));
        }
        BydVehicleModel.Status status = BydVehicleModel.status();
        MapsUnits.Shown u = MapsUnits.shown(language);
        return String.format(Locale.ROOT, "%s · %.0f%% · %.1f " + u.per100Plain,
                language.choose("On", "เปิด", "Activado"), soc, u.consumption(status.consumption));
    }

    /**
     * Injection point: the row's click action. The container view of the Settings screen, if the
     * patch found one, gives the activity when the given context is not one.
     */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> showDialog(context, container);
    }

    // The dialog: an on/off switch, the battery, the choices made before a trip (the load presets, the battery on
    // arrival), the battery on the phone and the last guided drive; then, on request, the details: the earlier drives, the model Maps gets, the
    // consumption measured against BYD's table per speed band, and the car's values. It is built once and refreshed in
    // place while open.
    private static void showDialog(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the BYD battery dialog: " + context);
            return;
        }
        Activity host = activity;
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        // The builder's context and colors (Maps' night or day), so the views match the dialog.
        BatteryDialog views = new BatteryDialog(host, builder.getContext(), builder.colors());
        builder.setView(views.root).setPositiveButton(views.language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null);
        M3.Dialog dialog = builder.create();
        Handler main = new Handler(Looper.getMainLooper());
        Runnable refresh = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                views.update();
                main.postDelayed(this, DIALOG_REFRESH_MS);
            }
        };
        dialog.setOnShowListener(shown -> main.postDelayed(refresh, DIALOG_REFRESH_MS));
        dialog.setOnDismissListener(dismissed -> {
            main.removeCallbacks(refresh);
            views.dismissRangeMenu();
        });
        dialog.show();
    }

    /**
     * The dialog's views, in Material 3 (M3): Maps' night or day colors; sizes are for a head unit at arm's
     * length. [primary] and [secondary] are the text colors, [accent] the scheme's primary.
     */
    private static final class BatteryDialog {
        private static final float NAME_WEIGHT = 1.4f;
        final AppLanguage.Language language;
        // Miles or km as Maps shows them when the dialog opens.
        private final MapsUnits.Shown u;
        final ScrollView root;
        private final Activity host;
        private final Context themed;
        private final M3.Colors colors;
        private final int primary, secondary, accent;
        private final LinearLayout content, battery, tripLogCard, load, arrival, phone, phoneDetails, lastSection, guidedSection, modelSection,
                tripLogSection, usage, carSection, bandTable, levelTable;
        private final M3.Switch toggle, phoneToggle;
        private final M3.LevelBar levelBar;
        private final View tripLogButtons;
        private final View batteryDivider, detailsDivider;
        // On a hybrid the battery card holds the battery and the fuel level alone.
        private final LinearLayout fuel;
        private final TextView switchTitle, fuelPercent;
        private final M3.LevelBar fuelBar;
        // The two pairs of badges share a row when the card is wide enough.
        private final Badge kmBadge, healthBadge, temperatureBadge, outsideBadge;
        private final LinearLayout badges, badgeRowTop, badgeRowBottom;
        private final LinearLayout range, rangeTable, loadChoices;
        private static final int[] RANGE_TARGETS = {0, 5, 10, 20};
        private final TextView rangeToggle, rangeStart, rangeTarget, rangeNote, loadToggle;
        private final TextView[] distances = new TextView[BydSpeedRange.COLUMNS];
        private boolean rangeOpen, loadOpen, compact;
        private int targetPercent;
        private PopupWindow rangeMenu;
        private RangeData displayedRange;
        private final TextView status, intro, percent, energy, batteryNote, fallbackUsage, modelNotice, loadCaption,
                arrivalCaption, phoneStatus, phoneCaption, lastText, guidedText, guidedCaption, modelCaption, tripLogCaption, tripLogCardText,
                usageHeader, usageCaption, detailsToggle, details;
        // The last export's result, shown under the guided drives until the dialog closes.
        private String exportStatus;
        private final TextView[] chips = new TextView[LOADS_KG.length];
        private final TextView[] chargingStopChips = new TextView[ArrivalBattery.CHARGING_STOP_CHOICES.length];
        private final TextView[] destinationChips = new TextView[ArrivalBattery.DESTINATION_CHOICES.length];
        // Charging stops Maps adds by itself (ChargingStops): "Maps adds them", then "Don't add".
        private final TextView[] stopsChips = new TextView[2];
        private TextView stopsCaption;
        private int paintedChargingStop = -1, paintedDestination = -1, paintedStops = -1;
        // The car's fastest DC charging (BydDcCharging): Auto, then kW; only while its switch is on.
        private final TextView[] dcChips = new TextView[BydDcCharging.CHOICES_KW.length];
        private TextView dcCaption;
        private int paintedDc = -1;
        // The average over all speeds, then city, mixed, highway and above 90% SOC.
        private final Row[] rows = new Row[5];
        // Per 1% of SOC: above 90%, 90% and below, then the whole battery (the main view's km per 1%).
        private final Row[] levelRows = new Row[3];
        private int paintedLoad = -1;
        private boolean detailsOpen;

        private static final class Row {
            TextView sub, measured, table, difference, pending;
        }

        /** A value in a rounded tile tinted by its level (BydBadge): a small label above it. */
        private static final class Badge {
            LinearLayout box;
            TextView label, value;
            GradientDrawable shape;
            int valueSp;
        }

        // A badge's value: a number, or a word (learning) a size smaller so it fits half the card.
        private static final int BADGE_SP = 24, BADGE_WORD_SP = 17;

        BatteryDialog(Activity host, Context themed, M3.Colors colors) {
            this.host = host;
            this.themed = themed;
            this.colors = colors;
            language = UiDensityPatch.language(host);
            u = MapsUnits.shown(language);
            primary = colors.onSurface;
            secondary = colors.onSurfaceVariant;
            accent = colors.primary;

            content = vertical();
            content.setPadding(0, 0, 0, px(8));
            LinearLayout switchRow = horizontal();
            root = new ScrollView(themed) {
                @Override
                protected void onMeasure(int widthSpec, int heightSpec) {
                    boolean shortWindow = MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED
                            && MeasureSpec.getSize(heightSpec) < px(380);
                    if (compact != shortWindow) fitBatteryCard(switchRow, shortWindow);
                    super.onMeasure(widthSpec, heightSpec);
                }
            };
            root.addView(content);

            // On/off. The whole row is the touch target; the switch shows the stored choice, which
            // changes only after the restart is confirmed.
            switchRow.setMinimumHeight(px(56));
            switchRow.setPadding(px(24), px(4), px(16), px(4));
            selectable(switchRow);
            LinearLayout switchText = vertical();
            switchTitle = text(18, primary, false);
            status = text(14, secondary, false);
            switchText.addView(switchTitle);
            switchText.addView(status);
            switchRow.addView(switchText, weight(1));
            toggle = new M3.Switch(themed, colors);
            toggle.setClickable(false);
            toggle.setFocusable(false);
            toggle.setChecked(isEnabled(host));
            switchRow.addView(toggle, wrap());
            switchRow.setOnClickListener(view -> confirmRestart(host, !isEnabled(host)));
            content.addView(switchRow);

            // Off, or no BYD system: what the switch does.
            intro = text(15, secondary, false);
            intro.setLineSpacing(0, 1.2f);
            intro.setPadding(px(24), px(4), px(24), px(8));
            content.addView(intro);

            // Space above the battery card (shown with it).
            batteryDivider = new View(themed);
            content.addView(batteryDivider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(4)));

            // Keep the two temperatures together. The speed table always follows the badges.
            battery = vertical();
            M3.card(battery, colors);
            battery.setPadding(px(20), px(12), px(20), px(12));
            LinearLayout batteryTop = horizontal();
            batteryTop.setGravity(Gravity.TOP);
            percent = text(44, primary, true);
            percent.setIncludeFontPadding(false);
            batteryTop.addView(percent, wrap());
            energy = text(17, primary, false);
            energy.setPadding(px(12), 0, 0, 0);
            batteryTop.addView(energy, weight(1));
            battery.addView(batteryTop);
            levelBar = new M3.LevelBar(themed, colors);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            barParams.setMargins(0, px(8), 0, px(8));
            battery.addView(levelBar, barParams);
            fuel = vertical();
            LinearLayout fuelTop = horizontal();
            fuelTop.setGravity(Gravity.TOP);
            fuelPercent = text(44, primary, true);
            fuelPercent.setIncludeFontPadding(false);
            fuelTop.addView(fuelPercent, wrap());
            TextView fuelLabel = text(17, primary, false);
            fuelLabel.setPadding(px(12), 0, 0, 0);
            fuelLabel.setText(language.choose("Fuel", "น้ำมัน", "Combustible"));
            fuelTop.addView(fuelLabel, weight(1));
            fuel.addView(fuelTop);
            fuelBar = new M3.LevelBar(themed, colors);
            LinearLayout.LayoutParams fuelBarParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            fuelBarParams.setMargins(0, px(8), 0, px(8));
            fuel.addView(fuelBar, fuelBarParams);
            LinearLayout.LayoutParams fuelParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            fuelParams.setMargins(0, px(8), 0, 0);
            battery.addView(fuel, fuelParams);
            batteryNote = text(14, secondary, false);
            LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            noteParams.setMargins(0, 0, 0, px(8));
            battery.addView(batteryNote, noteParams);
            kmBadge = badge(language.choose("per 1%", "ต่อ 1%", "por 1%"), BydBadgeIcon.ROAD);
            healthBadge = badge(language.choose("Battery health", "สุขภาพแบต", "Salud de batería"), BydBadgeIcon.HEALTH);
            temperatureBadge = badge(language.choose("Battery temp.", "อุณหภูมิแบต", "Temp. batería"), BydBadgeIcon.THERMOMETER);
            outsideBadge = badge(language.choose("Outside", "นอกรถ", "Exterior"), BydBadgeIcon.SUN);
            badgeRowTop = badgeRow(kmBadge, healthBadge);
            badgeRowBottom = badgeRow(temperatureBadge, outsideBadge);
            badges = new LinearLayout(themed) {
                @Override
                protected void onMeasure(int widthSpec, int heightSpec) {
                    // Use the card's actual width, including after a split-screen resize. Allow for larger fonts.
                    int minWidth = Math.max(px(104), Math.round(TypedValue.applyDimension(
                            TypedValue.COMPLEX_UNIT_SP, 104, getResources().getDisplayMetrics())));
                    boolean wide = MeasureSpec.getSize(widthSpec) >= 4 * minWidth + 3 * px(8);
                    setOrientation(wide ? HORIZONTAL : VERTICAL);
                    sizeBadgePair(badgeRowTop, wide, 0);
                    sizeBadgePair(badgeRowBottom, wide, badgeRowTop.getVisibility() == VISIBLE ? px(8) : 0);
                    super.onMeasure(widthSpec, heightSpec);
                }
            };
            badges.setBaselineAligned(false);
            badges.addView(badgeRowTop);
            badges.addView(badgeRowBottom);
            battery.addView(badges);
            range = vertical();
            LinearLayout.LayoutParams rule = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, px(1)));
            rule.setMargins(0, px(8), 0, 0);
            range.addView(M3.divider(themed, colors), rule);
            SharedPreferences prefs = host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            rangeOpen = prefs.getBoolean(KEY_RANGE_OPEN, true);
            int savedTarget = prefs.getInt(KEY_RANGE_TARGET, 0);
            for (int choice : RANGE_TARGETS) if (choice == savedTarget) targetPercent = choice;
            LinearLayout rangeHeader = horizontal();
            rangeToggle = disclosure(accent);
            rangeToggle.setText(language.choose("Range by speed", "ระยะทางตามความเร็ว", "Autonomía por velocidad"));
            rangeToggle.setOnClickListener(view -> {
                rangeOpen = !rangeOpen;
                prefs.edit().putBoolean(KEY_RANGE_OPEN, rangeOpen).apply();
                update();
            });
            LinearLayout title = horizontal();
            title.addView(rangeToggle, wrap());
            rangeHeader.addView(title, weight(1));
            rangeStart = text(16, secondary, false);
            rangeHeader.addView(rangeStart, after());
            rangeTarget = text(16, colors.onSecondaryContainer, true);
            rangeTarget.setMinHeight(px(48));
            rangeTarget.setMinWidth(px(72));
            rangeTarget.setGravity(Gravity.CENTER);
            rangeTarget.setBackground(new InsetDrawable(M3.ripple(colors, M3.shape(colors.secondaryContainer, px(20)), px(20)),
                    0, px(4), 0, px(4)));
            rangeTarget.setPadding(px(10), 0, px(6), 0);
            rangeTarget.setOnClickListener(view -> showRangeMenu());
            rangeHeader.addView(rangeTarget, after());
            range.addView(rangeHeader);
            rangeTable = speedTable();
            range.addView(rangeTable);
            rangeNote = text(13, secondary, false);
            rangeNote.setPadding(0, px(4), 0, px(8));
            range.addView(rangeNote);
            battery.addView(range);
            content.addView(battery, cardParams(8));

            // Keep the current load visible without spending a row of chips on a setting that rarely changes.
            load = vertical();
            M3.card(load, colors);
            load.setPadding(px(20), 0, px(20), 0);
            loadToggle = disclosure(primary);
            loadToggle.setOnClickListener(view -> {
                loadOpen = !loadOpen;
                update();
            });
            load.addView(loadToggle);
            loadChoices = vertical();
            for (int i = 0; i < LOADS_KG.length; i += 2) {
                LinearLayout pair = horizontal();
                for (int j = i; j < Math.min(i + 2, LOADS_KG.length); j++) {
                    int preset = LOADS_KG[j];
                    TextView chip = text(15, primary, false);
                    chip.setGravity(Gravity.CENTER);
                    chip.setMinHeight(px(48));
                    chip.setPadding(px(8), px(4), px(8), px(4));
                    chip.setText(chipName(preset, language));
                    chip.setOnClickListener(view -> selectLoad(preset));
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
                    params.setMargins(j == i ? 0 : px(8), px(4), 0, px(4));
                    pair.addView(chip, params);
                    chips[j] = chip;
                }
                loadChoices.addView(pair);
            }
            loadCaption = text(14, secondary, false);
            loadCaption.setPadding(0, px(4), 0, px(12));
            loadChoices.addView(loadCaption);
            load.addView(loadChoices);
            content.addView(load, cardParams(8));

            // BYD's trip log, once: only when Maps could not read it by itself (tripLogCardWanted).
            tripLogCard = vertical();
            M3.card(tripLogCard, colors);
            tripLogCard.setPadding(px(20), px(16), px(20), px(16));
            tripLogCardText = text(15, primary, false);
            tripLogCardText.setLineSpacing(0, 1.2f);
            tripLogCard.addView(tripLogCardText);
            LinearLayout cardButtons = horizontal();
            cardButtons.setGravity(Gravity.END);
            cardButtons.setPadding(0, px(12), 0, 0);
            Button notNow = M3.button(themed, colors, language.choose("Not now", "ไม่ต้อง", "Ahora no"), M3.GRAY);
            notNow.setOnClickListener(view -> {
                dismissTripLogCard(host);
                update();
            });
            cardButtons.addView(notNow, wrap());
            Button allow = M3.button(themed, colors, language.choose("Allow", "อนุญาต", "Permitir"), M3.FILLED);
            allow.setOnClickListener(view -> {
                requestTripLog(host);
                update();
            });
            cardButtons.addView(allow, after());
            tripLogCard.addView(cardButtons);
            tripLogButtons = cardButtons;
            content.addView(tripLogCard, cardParams(12));

            // Without BYD's table: the consumption Maps plans with, which is the whole model there.
            fallbackUsage = text(15, primary, false);
            fallbackUsage.setPadding(px(24), px(8), px(24), 0);
            content.addView(fallbackUsage);
            // The model, only while Maps does not get the adjusted one; its values are in the details.
            modelNotice = text(14, secondary, false);
            modelNotice.setLineSpacing(0, 1.2f);
            modelNotice.setPadding(px(24), px(8), px(24), 0);
            content.addView(modelNotice);

            // Battery on arrival: the levels Maps plans its charging stops for, one tap per choice.
            arrival = section(language.choose("Battery on arrival", "แบตเมื่อไปถึง", "Batería al llegar"));
            arrivalChips(ArrivalBattery.CHARGING_STOP, chargingStopChips,
                    language.choose("At charging stops, at least", "ที่จุดชาร์จ อย่างน้อย", "En paradas de carga, al menos"));
            arrivalChips(ArrivalBattery.DESTINATION, destinationChips,
                    language.choose("At the destination, at least", "ที่ปลายทาง อย่างน้อย", "En destino, al menos"));
            arrivalCaption = text(14, secondary, false);
            arrival.addView(arrivalCaption);
            stopsRow();
            if (BydDcCharging.on()) dcRow();

            // Battery on the phone (PhoneBattery), one switch, on by default: Maps' uploads to the Google account carry the
            // battery percentage and the car's energy model while it is on. A change applies at Maps' next upload of each.
            phone = section(language.choose("Battery on the phone", "แบตบนมือถือ", "Batería en el teléfono"));
            phoneStatus = text(14, secondary, false);
            phoneStatus.setLineSpacing(0, 1.2f);
            phoneToggle = new M3.Switch(themed, colors);
            phoneToggle.setChecked(PhoneBattery.isOn(host));
            phone.addView(phoneSwitch(language.choose("Show the battery in Google Maps on the phone",
                    "แสดงแบตใน Google Maps บนมือถือ", "Mostrar la batería en Google Maps del teléfono"),
                    phoneStatus, phoneToggle, () -> PhoneBattery.choose(host, !PhoneBattery.isOn(host))));
            phoneCaption = text(14, secondary, false);
            phoneCaption.setLineSpacing(0, 1.2f);
            phoneCaption.setText(language.choose(
                    "While it runs, Maps sends the battery percentage to your Google account every 2 minutes and again when the"
                    + " percentage drops, and this car's energy model when it starts and every 2 hours. Maps sends nothing while the car's screen is off. The model holds"
                    + " capacity, weight, power limits, consumption and charging curves, without the battery level or the outside"
                    + " temperature. Google Maps on a phone signed in to the same account can then show this car's battery and"
                    + " the battery on arrival.",
                    "ขณะแอปทำงาน Maps ส่ง % แบตเข้าบัญชี Google ทุก 2 นาทีและทุกครั้งที่ % ลดลง และส่งโมเดลพลังงานของรถตอนเปิดแอปและทุก 2 ชั่วโมง"
                    + " ไม่ส่งขณะจอรถดับ โมเดลมีความจุ น้ำหนัก กำลังสูงสุด อัตราสิ้นเปลือง และกราฟการชาร์จ"
                    + " ไม่มีระดับแบตหรืออุณหภูมิภายนอก Google Maps บนมือถือที่ลงชื่อบัญชีเดียวกันจึงแสดงแบตของรถคันนี้"
                    + " และแบตเมื่อถึงปลายทางได้",
                    "Mientras funciona, Maps envía el porcentaje de batería a tu cuenta de Google cada 2 minutos y de nuevo"
                    + " cuando baja el porcentaje, y el modelo de energía de este coche al iniciarse y cada 2 horas. No envía"
                    + " nada con la pantalla del coche apagada. El modelo incluye capacidad, peso, límites de potencia, consumo"
                    + " y curvas de carga, sin el nivel de batería ni la temperatura exterior. Google Maps en un teléfono con la"
                    + " misma cuenta puede entonces mostrar la batería de este coche y la batería al llegar."));
            // The explanation goes under Details (phoneDetails, below the toggle).


            // The details, closed until asked for.
            detailsDivider = divider();
            content.addView(detailsDivider);
            // A list row: the word, and a chevron at the end (down closed, up open; update()).
            detailsToggle = text(16, primary, false);
            detailsToggle.setMinHeight(px(56));
            detailsToggle.setGravity(Gravity.CENTER_VERTICAL);
            detailsToggle.setPadding(px(24), 0, px(20), 0);
            selectable(detailsToggle);
            detailsToggle.setOnClickListener(view -> {
                detailsOpen = !detailsOpen;
                update();
                if (detailsOpen) root.post(() -> root.smoothScrollTo(0, detailsToggle.getTop()));
            });
            content.addView(detailsToggle);

            // Details (the main view keeps what is set before a trip): the last guided drive, Maps' battery on arrival at
            // its start against the battery on arrival.
            lastSection = section(language.choose("Last guided drive", "ทริปนำทางล่าสุด", "Último trayecto guiado"));
            lastText = text(15, primary, false);
            lastText.setLineSpacing(0, 1.2f);
            lastSection.addView(lastText);

            // Details: what the phone gets while its switch is on.
            phoneDetails = section(language.choose("Battery on the phone", "แบตบนมือถือ", "Batería en el teléfono"));
            phoneDetails.addView(phoneCaption);

            // Details: the guided drives before the last one (kept on the car), and the export of the drive records.
            guidedSection = section(language.choose("Earlier drives", "ทริปก่อนหน้า", "Trayectos anteriores"));
            guidedText = text(15, primary, false);
            guidedText.setLineSpacing(0, 1.2f);
            guidedSection.addView(guidedText);
            LinearLayout guidedFooter = horizontal();
            guidedFooter.setGravity(Gravity.CENTER_VERTICAL);
            guidedCaption = text(13, secondary, false);
            guidedFooter.addView(guidedCaption, weight(1));
            Button export = M3.button(themed, colors, language.choose("Export records", "ส่งออกบันทึก", "Exportar registros"), M3.OUTLINED);
            export.setOnClickListener(view -> exportRecords());
            guidedFooter.addView(export, after());
            guidedSection.addView(guidedFooter);

            // Details: the model Maps receives, BYD's table adjusted with the values learned on this car.
            modelSection = section(language.choose("Model sent to Maps", "โมเดลที่ส่งให้ Maps", "Modelo enviado a Maps"));
            modelCaption = text(14, secondary, false);
            modelCaption.setLineSpacing(0, 1.2f);
            modelSection.addView(modelCaption);

            // Details: what BYD's own trip log says (read by itself, or after the card's Allow).
            tripLogSection = section(language.choose("BYD's trip log", "บันทึกทริปของ BYD", "Registro de viajes de BYD"));
            tripLogCaption = text(14, secondary, false);
            tripLogCaption.setLineSpacing(0, 1.2f);
            tripLogSection.addView(tripLogCaption);

            // Details: the consumption.
            usage = section("");
            usageHeader = (TextView) usage.getChildAt(0);
            bandTable = vertical();
            LinearLayout heading = horizontal();
            heading.addView(cell(u.per100Plain, Gravity.START), weight(NAME_WEIGHT));
            heading.addView(cell(language.choose("Measured", "วัดได้", "Medido"), Gravity.END), weight(1));
            heading.addView(cell(language.choose("BYD table", "ตาราง BYD", "Tabla BYD"), Gravity.END), weight(1));
            heading.addView(cell(language.choose("Difference", "ต่างกัน", "Diferencia"), Gravity.END), weight(1));
            bandTable.addView(heading);
            rows[0] = row(bandTable, language.choose("All speeds", "ทุกความเร็ว", "Todas las velocidades"), "");
            long mixed = Math.round(u.of(60)), highway = Math.round(u.of(80));
            rows[1] = row(bandTable, language.choose("City", "ในเมือง", "Ciudad"),
                    language.choose("below ", "ต่ำกว่า ", "menos de ") + mixed + " " + u.speed);
            rows[2] = row(bandTable, language.choose("Mixed", "ปานกลาง", "Mixta"), mixed + "–" + highway + " " + u.speed);
            rows[3] = row(bandTable, language.choose("Highway", "ทางหลวง", "Autovía"),
                    highway + " " + u.speed + language.choose(" and above", " ขึ้นไป", " o más"));
            rows[4] = row(bandTable, language.choose("Battery above 90%", "แบตมากกว่า 90%", "Batería por encima del 90%"),
                    language.choose("any speed, kept out of the rows above", "ทุกความเร็ว แยกจากแถวบน",
                            "cualquier velocidad, fuera de las filas anteriores"));
            usage.addView(bandTable);
            // Distance and energy per 1% of the battery, the user's own measure.
            levelTable = vertical();
            levelTable.setPadding(0, px(12), 0, 0);
            LinearLayout levelHeading = horizontal();
            levelHeading.addView(cell(language.choose("Per 1% of battery", "ต่อแบต 1%", "Por 1% de batería"), Gravity.START), weight(NAME_WEIGHT));
            levelHeading.addView(cell(u.distance, Gravity.END), weight(1));
            levelHeading.addView(cell("kWh", Gravity.END), weight(1));
            levelHeading.addView(cell(language.choose("Measured", "วัดแล้ว", "Medido"), Gravity.END), weight(1));
            levelTable.addView(levelHeading);
            levelRows[0] = row(levelTable, language.choose("Above 90%", "แบตมากกว่า 90%", "Por encima del 90%"), null);
            levelRows[1] = row(levelTable, language.choose("90% and below", "แบต 90% ลงมา", "90% o menos"), null);
            levelRows[2] = row(levelTable, language.choose("Whole battery", "เฉลี่ยทั้งแบต", "Batería completa"),
                    language.choose("nine parts at 90% and below, one above", "90% ลงมา 9 ส่วน เกิน 90% 1 ส่วน",
                            "nueve partes al 90% o menos, una por encima"));
            usage.addView(levelTable);
            LinearLayout footer = horizontal();
            footer.setGravity(Gravity.CENTER_VERTICAL);
            usageCaption = text(13, secondary, false);
            footer.addView(usageCaption, weight(1));
            Button reset = M3.button(themed, colors, language.choose("Reset", "ล้างค่า", "Restablecer"), M3.OUTLINED);
            reset.setOnClickListener(view -> confirmResetLearning(host, this::update));
            footer.addView(reset, after());
            usage.addView(footer);

            // Details: the car and its battery.
            carSection = section(language.choose("Car and battery", "รถและแบต", "Coche y batería"));
            details = text(14, primary, false);
            details.setLineSpacing(0, 1.2f);
            carSection.addView(details);
            carSection.setPadding(px(24), px(16), px(24), px(8));
            update();
        }

        // Of everything that comes with a battery Maps knows, only [views].
        private void showOnly(View... views) {
            dismissRangeMenu();
            List<View> shown = Arrays.asList(views);
            for (View view : new View[]{batteryDivider, battery, tripLogCard, fallbackUsage, modelNotice, load, arrival, phone,
                    lastSection, phoneDetails, detailsDivider, detailsToggle, guidedSection, modelSection, tripLogSection, usage,
                    carSection}) {
                show(view, shown.contains(view));
            }
        }

        // A hybrid (BydHybrid): the two levels, and why there is nothing else.
        private void showLevels() {
            int batteryNow = BydHybrid.percent(), fuelNow = BydHybrid.fuel();
            status.setText(deniedNow ? language.choose("On · the car refuses battery reads", "เปิด · ระบบรถไม่ให้อ่านแบต",
                            "Activado · el coche no permite leer la batería")
                    : batteryNow < 0 && fuelNow < 0 ? language.choose("On · waiting for the car's levels", "เปิด · รออ่านระดับจากรถ",
                    "Activado · esperando los niveles del coche")
                    : language.choose("On · hybrid, levels only", "เปิด · รถไฮบริด แสดงเฉพาะระดับ", "Activado · híbrido, solo niveles"));
            intro.setText(language.choose(
                    "Shows the battery and fuel level only. Maps can't calculate the battery on arrival for a car that also uses fuel.",
                    "แสดงเฉพาะระดับแบตและน้ำมัน Maps คำนวณแบตตอนถึงปลายทางให้รถที่ใช้น้ำมันด้วยไม่ได้",
                    "Muestra solo el nivel de batería y combustible. Maps no puede calcular la batería al llegar para un coche que también usa combustible."));
            show(intro, true);
            showOnly(batteryDivider, battery);
            setLevel(percent, levelBar, batteryNow);
            energy.setText(language.choose("Battery", "แบตเตอรี่", "Batería"));
            setLevel(fuelPercent, fuelBar, fuelNow);
            for (View view : new View[]{batteryNote, badges, range}) show(view, false);
        }

        private void setLevel(TextView number, M3.LevelBar bar, int level) {
            number.setText(level >= 0 ? level + "%" : "–");
            number.setTextColor(level >= 0 ? primary : secondary);
            bar.setLevel(level >= 0 ? level / 100f : Float.NaN, colors);
        }

        void update() {
            boolean enabled = isEnabled(host);
            if (toggle.isChecked() != enabled) toggle.setChecked(enabled);
            boolean hybrid = BydHybrid.on() || knownHybrid(host);
            switchTitle.setText(hybrid ? language.choose("Show the battery and fuel level", "แสดงระดับแบตและน้ำมัน",
                            "Mostrar el nivel de batería y combustible")
                    : language.choose("Use the car's battery in Maps", "ใช้แบตเตอรี่รถใน Maps", "Usar la batería del coche en Maps"));
            show(fuel, BydHybrid.on());
            if (enabled && BydHybrid.on()) {
                showLevels();
                return;
            }
            if (!enabled || !active) {
                boolean refused = !enabled && isByd() && hasBydSdk() && denied(host);
                boolean untested = !enabled && !refused && untestedByd(host), far = untested && mismatch(host);
                status.setText(!enabled ? (refused ? language.choose("Off · the car refuses battery reads", "ปิด · ระบบรถไม่ให้อ่านแบต",
                                "Desactivado · el coche no permite leer la batería")
                        : far ? language.choose("Off · the car's data does not fit", "ปิด · ข้อมูลรถไม่เข้ากัน",
                        "Desactivado · los datos del coche no encajan")
                        : untested ? language.choose("Off · not tested on this car model", "ปิด · ยังไม่ได้ทดสอบกับรถรุ่นนี้",
                        "Desactivado · no probado en este modelo de coche")
                        : language.choose("Off", "ปิด", "Desactivado"))
                        : language.choose("On · no BYD vehicle system (BYD SDK) found", "เปิด · ไม่พบระบบรถ BYD (BYD SDK)",
                        "Activado · no se encontró el sistema del vehículo BYD (SDK BYD)"));
                intro.setText(!enabled
                        ? (hybrid ? language.choose("Turn on to see the battery and fuel level on the map. The app restarts after a change.",
                        "เปิดเพื่อดูระดับแบตและน้ำมันบนแผนที่ เปลี่ยนแล้วแอปจะเริ่มใหม่",
                        "Actívalo para ver el nivel de batería y combustible en el mapa. La app se reinicia tras un cambio.")
                        : language.choose("Turn on so Maps knows the battery level, shows the battery on arrival and plans charging stops."
                        + " The app restarts after a change.",
                        "เปิดเพื่อให้ Maps รู้ระดับแบต แสดงแบตเมื่อถึงปลายทาง และวางจุดแวะชาร์จ"
                        + " เปลี่ยนแล้วแอปจะเริ่มใหม่",
                        "Actívalo para que Maps conozca el nivel de batería, muestre la batería al llegar y planifique"
                        + " paradas de carga. La app se reinicia tras un cambio."))
                        + (!refused ? "" : language.choose(
                        "\n\nThis car's system did not let apps read the battery, so this starts off. Turn it on to check again.",
                        "\n\nระบบของรถคันนี้ไม่ให้แอปอ่านแบต จึงปิดไว้ เปิดเพื่อลองอ่านอีกครั้งได้",
                        "\n\nEl sistema de este coche no permitió a las apps leer la batería, así que empieza desactivado."
                        + " Actívalo para volver a comprobarlo."))
                        + (!far ? "" : language.choose(
                        "\n\nThis car's own data does not fit BYD battery (" + mismatchShown(host, language)
                        + "), so this starts off. You can turn it on, but the battery on arrival may be far off.",
                        "\n\nข้อมูลที่วัดจากรถคันนี้ไม่เข้ากับ BYD battery (" + mismatchShown(host, language)
                        + ") จึงปิดไว้ เปิดเองได้ แต่แบตเมื่อถึงปลายทางอาจคลาดเคลื่อนมาก",
                        "\n\nLos datos medidos de este coche no encajan con Batería BYD (" + mismatchShown(host, language)
                        + "), así que empieza desactivado. Puedes activarlo, pero la batería al llegar puede diferir mucho."))
                        + (!untested || far ? "" : language.choose(
                        "\n\nThis car model (" + modelText(host, language) + ") has no test results yet, so this starts off."
                        + " You can turn it on, but the battery on arrival may be less accurate."
                        + (hasBydSdk() ? " A plug-in hybrid (DM-i) shows its battery and fuel level only."
                        : " Plug-in hybrids (DM-i) are not supported."),
                        "\n\nรถรุ่นนี้ (" + modelText(host, language) + ") ยังไม่มีผลทดสอบ จึงปิดไว้ก่อน เปิดเองได้"
                        + " แต่แบตเมื่อถึงปลายทางอาจคลาดเคลื่อน " + (hasBydSdk() ? "รถปลั๊กอินไฮบริด (DM-i) จะเห็นเฉพาะระดับแบตและน้ำมัน"
                        : "ไม่รองรับปลั๊กอินไฮบริด (DM-i)"),
                        "\n\nEste modelo de coche (" + modelText(host, language) + ") aún no tiene resultados de prueba, así que"
                        + " empieza desactivado. Puedes activarlo, pero la batería al llegar puede ser menos precisa."
                        + (hasBydSdk() ? " Un híbrido enchufable (DM-i) solo muestra el nivel de batería y combustible."
                        : " No se admiten híbridos enchufables (DM-i).")))
                        : language.choose("No BYD vehicle system found, so Maps gets no battery data. Turn this off on other cars.",
                        "ไม่พบระบบรถ BYD จึงไม่ได้ส่งข้อมูลแบตให้ Maps ปิดได้ถ้าไม่ใช่รถ BYD",
                        "No se encontró el sistema del vehículo BYD, así que Maps no recibe datos de batería. Desactívalo en otros coches."));
                show(intro, true);
                showOnly();
                return;
            }
            show(intro, false);
            long now = SystemClock.elapsedRealtime();
            boolean fresh = energyModel != null;
            long sampledAt = lastSampleAt, readAt = lastMapsReadAt;
            status.setText(fresh
                    ? readAt == 0 ? language.choose("On · waiting for Maps to read", "เปิด · รอ Maps อ่านข้อมูล",
                    "Activado · esperando que Maps lea")
                    : language.choose("On · sent to Maps", "เปิด · ส่งให้ Maps แล้ว", "Activado · enviado a Maps")
                    : deniedNow ? language.choose("On · the car refuses battery reads", "เปิด · ระบบรถไม่ให้อ่านแบต",
                    "Activado · el coche no permite leer la batería")
                    : sampledAt == 0 ? language.choose("On · waiting for the car's battery", "เปิด · รออ่านแบตเตอรี่จากรถ",
                    "Activado · esperando la batería del coche")
                    : language.choose("On · no recent reading, withdrawn from Maps", "เปิด · ไม่มีข้อมูลล่าสุด ถอนข้อมูลจาก Maps แล้ว",
                    "Activado · sin lectura reciente, retirado de Maps"));
            BydVehicleModel.Status model = BydVehicleModel.status();
            BydVehicleEnergyFile file = energyFile;

            show(batteryDivider, true);
            show(battery, true);
            if (sampledAt == 0) {
                percent.setText("–");
                percent.setTextColor(secondary);
                levelBar.setLevel(Float.NaN, colors);
                energy.setText(language.choose("Waiting for the car's battery", "รออ่านแบตเตอรี่จากรถ", "Esperando la batería del coche"));
                show(batteryNote, false);
                show(kmBadge.box, false);
                show(outsideBadge.box, false);
            } else {
                percent.setText(String.format(Locale.ROOT, "%.0f%%", sampleSoc));
                percent.setTextColor(fresh ? primary : secondary);
                levelBar.setLevel((float) (sampleSoc / 100), colors);
                energy.setText(BydCapacityText.energyLine(sampleEnergyWh, sampleCapacityWh, sampleCapacityFrom, language));
                // How old the reading is once Maps no longer has it; every badge is gray then.
                if (!fresh) batteryNote.setText(language.choose("read ", "อ่านเมื่อ ", "leído ") + ago(now - sampledAt, language));
                show(batteryNote, !fresh);
                // The distance per 1%, the user's own rule of thumb: measured on this car (kmPerPercent), "learning" before.
                double km = kmPerPercent(sampleSoc, sampleEnergyWh, model);
                if (Double.isNaN(km)) {
                    setBadge(kmBadge, language.choose("learning", "กำลังเรียนรู้", "aprendiendo"), null, BydBadge.NONE);
                } else {
                    // One rounding for the text and its level (in miles the level's own, still in km).
                    double shown = Math.round(km * 10) / 10.0;
                    setBadge(kmBadge, String.format(Locale.ROOT, "%.1f", u.miles ? u.of(km) : shown), u.distance,
                            fresh ? BydBadge.kmPerPercent(shown) : BydBadge.NONE);
                }
                show(kmBadge.box, true);
                int outsideC = sampleOutsideC;
                boolean outside = outsideC != BydOutsideTemperature.UNAVAILABLE;
                if (outside) setBadge(outsideBadge, String.valueOf(outsideC), "°C", fresh ? BydBadge.outside(outsideC) : BydBadge.NONE);
                show(outsideBadge.box, outside);
            }
            int soh = BydBatteryHealth.healthPercent(sampleHealthRaw);
            if (soh != BydBatteryHealth.UNAVAILABLE) setBadge(healthBadge, String.valueOf(soh), "%", fresh ? BydBadge.health(soh) : BydBadge.NONE);
            show(healthBadge.box, soh != BydBatteryHealth.UNAVAILABLE);
            setTemperatureBadge(fresh);
            layoutBadges();

            boolean canEstimate = fresh && sampledAt > 0 && now - sampledAt <= FRESH_MS && file != null && smallBatteryWh <= 0;
            show(range, canEstimate);
            if (canEstimate) updateRange(file, now);
            else dismissRangeMenu();

            show(load, file != null);
            if (file != null) {
                disclosureText(loadToggle, language.choose("People and luggage", "ผู้โดยสารและสัมภาระ", "Pasajeros y equipaje"),
                        loadName(loadKg, language), loadOpen);
                show(loadChoices, loadOpen);
                if (loadOpen && paintedLoad != loadKg) paintChips();
                String kg = language.choose(NBSP + "kg", NBSP + "กก.", NBSP + "kg");
                loadCaption.setText(language.choose("Maps plans with ", "Maps คิดน้ำหนักรถ ", "Maps calcula con ")
                        + grouped(massKg(file)) + kg
                        + (loadKg == 0 ? language.choose(" (driver included)", " (รวมคนขับ)", " (conductor incluido)")
                        : " (" + grouped(file.fileMassKg) + " + " + loadKg + ")"));
            }

            // The table is chosen with the first reading; until then nothing is known about the model.
            boolean fallback = energyFileChecked && file == null;
            show(fallbackUsage, fallback);
            if (fallback) {
                // Once Maps' forecasts counted, the curve stays at the consumption it came from and Maps gets it times the factor.
                BydCalibration c = fallbackCalibration;
                BydVehicleModel.Curve curve = fallbackCurve;
                BydCalibration.Status s = fallbackAdjusted && c != null && curve != null ? c.status() : null;
                fallbackUsage.setText(s != null && s.tractionWh > 0
                        ? String.format(Locale.ROOT, language.choose(
                        "Consumption Maps uses: %.1f" + NBSP + u.per100 + " ×%.2f from Maps' forecasts, %d routes",
                        "อัตรากินไฟที่ Maps ใช้ %.1f" + NBSP + u.per100 + " ×%.2f จากค่าทำนายของ Maps %d เส้นทาง",
                        "Consumo que usa Maps: %.1f" + NBSP + u.per100 + " ×%.2f de las previsiones de Maps, %d rutas"),
                        u.consumption(curve.consumption), s.factor, s.routes)
                        : String.format(Locale.ROOT, language.choose("Consumption Maps uses: ", "อัตรากินไฟที่ Maps ใช้ ",
                        "Consumo que usa Maps: ") + "%.1f" + NBSP + u.per100 + " · %s",
                        u.consumption(model.consumption), sourceText(model, language)));
            }
            String notice = file != null ? modelNotice(language) : null;
            modelNotice.setText(notice);
            show(modelNotice, notice != null);

            show(arrival, true);
            int chargingStop = ArrivalBattery.stored(host, ArrivalBattery.CHARGING_STOP);
            int destination = ArrivalBattery.stored(host, ArrivalBattery.DESTINATION);
            if (paintedChargingStop != chargingStop) {
                paintedChargingStop = chargingStop;
                paintChoices(chargingStopChips, ArrivalBattery.CHARGING_STOP_CHOICES, chargingStop);
            }
            if (paintedDestination != destination) {
                paintedDestination = destination;
                paintChoices(destinationChips, ArrivalBattery.DESTINATION_CHOICES, destination);
            }
            arrivalCaption.setText(arrivalCaption(language));
            int stops = ChargingStops.added(host) ? 0 : 1;
            if (paintedStops != stops) {
                paintedStops = stops;
                for (int i = 0; i < stopsChips.length; i++) M3.chip(stopsChips[i], colors, i == stops);
            }
            if (dcCaption != null) {
                int dc = BydDcCharging.choice();
                if (paintedDc != dc) {
                    paintedDc = dc;
                    for (int i = 0; i < dcChips.length; i++) M3.chip(dcChips[i], colors, BydDcCharging.CHOICES_KW[i] == dc);
                }
                DcSent sent = dcSent;
                dcCaption.setText(BydDcCharging.caption(language, sent != null ? sent.plan : null, dcNone));
            }

            show(phone, true);
            boolean phoneOn = PhoneBattery.isOn(host);
            if (phoneToggle.isChecked() != phoneOn) phoneToggle.setChecked(phoneOn);
            phoneStatus.setText(PhoneBattery.status(host, language));
            // What the phone gets, in the details: the switch and its state are enough on the main view.
            show(phoneDetails, detailsOpen);

            show(lastSection, detailsOpen);
            lastText.setText(lastDriveText(language));

            show(detailsDivider, true);
            show(detailsToggle, true);
            detailsToggle.setText(language.choose("Details", "รายละเอียด", "Detalles"));
            detailsToggle.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                    new M3.Chevron(px(24), secondary, detailsOpen), null);

            show(guidedSection, detailsOpen);
            guidedText.setText(earlierDrivesText(language));
            guidedCaption.setText(exportStatus != null ? exportStatus : "");

            show(modelSection, detailsOpen && file != null);
            if (detailsOpen && file != null) modelCaption.setText(modelDetails(file, language));

            // After Android's Allow for the storage permission, read the log once.
            if (tripLogPermissionAsked && !tripLogReading && BydTripLogReader.permitted(host)) {
                tripLogPermissionAsked = false;
                readTripLog(BydTripLogReader.FILE);
            }
            boolean card = tripLogCardWanted(host);
            show(tripLogCard, card);
            if (card) {
                tripLogCardText.setText(tripLogCardText(language));
                show(tripLogButtons, !tripLogReading);
            }
            show(tripLogSection, detailsOpen && file != null);
            if (detailsOpen) tripLogCaption.setText(tripLogText(language, u));

            show(usage, detailsOpen && energyFileChecked);
            if (file != null) {
                usageHeader.setText(language.choose("Measured consumption (for comparison, not sent to Maps)",
                        "อัตรากินไฟที่วัดได้ (ใช้เทียบ ไม่ได้ส่งให้ Maps)",
                        "Consumo medido (para comparar, no se envía a Maps)"));
                show(bandTable, true);
                rows[0].sub.setText(sourceText(model, language));
                values(rows[0], number(u.consumption(model.consumption)), "", "");
                BydSpeedBands.Status[] bands = BydSpeedBands.status();
                for (int i = 0; i < bands.length; i++) {
                    BydSpeedBands.Status band = bands[i];
                    if (band.pools > 0) {
                        double ratio = band.ratio();
                        values(rows[i + 1], number(u.consumption(band.measured)), number(u.consumption(band.predicted)), Double.isNaN(ratio) ? ""
                                : String.format(Locale.ROOT, "%+.0f%%", (ratio - 1) * 100));
                    } else {
                        pending(rows[i + 1], band.poolKm > 0
                                ? String.format(Locale.ROOT, language.choose("%.1f of %s" + NBSP + u.distance,
                                "สะสม %.1f / %s" + NBSP + u.distance, "%.1f de %s" + NBSP + u.distance),
                                u.of(band.poolKm), tenKm())
                                : language.choose("no data yet", "ยังไม่มีข้อมูล", "aún no hay datos"));
                    }
                }
                usageCaption.setText("");
            } else {
                // The value itself is on the main view; here how it is learned, and the reset.
                usageHeader.setText(language.choose("Consumption Maps uses", "อัตรากินไฟที่ Maps ใช้", "Consumo que usa Maps"));
                show(bandTable, false);
                // No-break spaces keep "5% per segment" on one line.
                usageCaption.setText(language.choose(
                        "Adjusted from continuous driving segments of " + tenKm() + " " + u.distance + " and 5 minutes or more, at most 5%" + NBSP + "per" + NBSP
                        + "segment, or 25% when two segments in a row differ by more than 15% the same way.",
                        "ปรับอัตโนมัติจากการขับต่อเนื่องช่วงละ " + tenKm() + " " + u.distance + " และ 5 นาทีขึ้นไป ไม่เกิน" + NBSP + "5%" + NBSP + "ต่อช่วง"
                        + " หรือ 25% เมื่อสองช่วงติดกันต่างไปทางเดียวกันเกิน 15%",
                        "Ajustado con tramos de conducción continua de " + tenKm() + " " + u.distance + " y 5 minutos o más, como"
                        + " máximo 5%" + NBSP + "por" + NBSP + "tramo, o 25% cuando dos tramos seguidos difieren más del 15%"
                        + " en el mismo sentido."));
            }
            // The whole percents need no table (DiLink 5 too).
            show(levelTable, true);
            BydSpeedBands.LevelStatus[] levels = BydSpeedBands.levelStatus();
            for (int i = 0; i < levels.length; i++) {
                BydSpeedBands.LevelStatus level = levels[i];
                if (level.count > 0) {
                    values(levelRows[i], String.format(Locale.ROOT, "%.1f", u.of(level.kmPerPercent)),
                            String.format(Locale.ROOT, "%.2f", level.kwhPerPercent),
                            language.choose(level.count + "×", level.count + " ครั้ง", level.count + "×"));
                } else {
                    pending(levelRows[i], language.choose("no data yet", "ยังไม่มีข้อมูล", "aún no hay datos"));
                }
            }
            // The whole battery: the main view's value (the two ranges weighted 1 to 9), so the two always agree.
            double wholeKm = kmPerPercent(sampleSoc, sampleEnergyWh, model), wholeKwh = kwhPerPercent();
            long counted = levels[0].count + levels[1].count;
            if (Double.isNaN(wholeKm)) {
                pending(levelRows[2], language.choose("no data yet", "ยังไม่มีข้อมูล", "aún no hay datos"));
            } else {
                values(levelRows[2], String.format(Locale.ROOT, "%.1f", u.of(wholeKm)),
                        Double.isNaN(wholeKwh) ? "–" : String.format(Locale.ROOT, "%.2f", wholeKwh),
                        language.choose(counted + "×", counted + " ครั้ง", counted + "×"));
            }

            show(carSection, detailsOpen);
            if (detailsOpen) details.setText(detailsText(file, model, sampledAt, language));
        }

        /** The main view: the newest guided drive in two short lines, or why there is none. */
        private String lastDriveText(AppLanguage.Language language) {
            List<BydForecast.Guided> drives = guided.recent(1);
            if (drives.isEmpty() && Boolean.FALSE.equals(forecastProvider) && !forecastStandIn) {
                return language.choose("Maps makes no battery forecast on this car (no system google_maps_energy provider).",
                        "Maps ไม่ทำนายแบตบนรถคันนี้ (ระบบรถไม่มี google_maps_energy)",
                        "Maps no hace previsión de batería en este coche (el sistema no tiene proveedor google_maps_energy).");
            }
            if (drives.isEmpty()) return language.choose("None yet · shows when guidance ends", "ยังไม่มี · ผลจะขึ้นเมื่อจบการนำทาง",
                    "Aún no hay · aparece al terminar la navegación");
            return driveText(drives.get(0), language, true);
        }

        /** The details: the guided trips before the newest (up to 9), newest first, with the energies. */
        private String earlierDrivesText(AppLanguage.Language language) {
            List<BydForecast.Guided> drives = guided.recent(10);
            StringBuilder out = new StringBuilder();
            for (int i = 1; i < drives.size(); i++) {
                if (out.length() > 0) out.append("\n\n");
                out.append(driveText(drives.get(i), language, false));
            }
            return out.length() > 0 ? out.toString() : language.choose("None yet", "ยังไม่มี", "Aún no hay");
        }

        /**
         * A guided trip: start and end with how it ended, its distance, the stops added and a charge; then Maps' battery
         * on arrival at the start and 2 min later against the battery on arrival (or, while guiding, Maps' latest), and the
         * route preview before it. Brief: percentages and the difference only.
         */
        private String driveText(BydForecast.Guided drive, AppLanguage.Language language, boolean brief) {
            StringBuilder out = new StringBuilder();
            boolean open = "open".equals(drive.endReason), paused = drive.pausedWall != 0;
            out.append(dayClock(drive.startWall)).append(open ? language.choose(" · guiding", " · กำลังนำทาง", " · navegando")
                    : paused ? " – " + clock(drive.endWall) + language.choose(" · guidance paused", " · หยุดนำทางชั่วคราว", " · navegación en pausa")
                    : " – " + clock(drive.endWall) + " · " + endReasonText(drive.endReason, language));
            double km = drive.km();
            if (km > 0) out.append(String.format(Locale.ROOT, " · %.0f" + NBSP + u.distance, u.of(km)));
            int waypoints = drive.waypoints();
            if (waypoints > 0) {
                out.append(language.choose(" · " + waypoints + NBSP + (waypoints == 1 ? "stop" : "stops"),
                        " · แวะ " + waypoints + NBSP + "จุด",
                        " · " + waypoints + NBSP + (waypoints == 1 ? "parada" : "paradas")));
            }
            if (drive.chargeStop) out.append(language.choose(" · charging stop on the route", " · มีจุดชาร์จในเส้นทาง",
                    " · parada de carga en la ruta"));
            else if (drive.charged) out.append(language.choose(" · charged on the way", " · ชาร์จระหว่างทาง", " · carga durante el trayecto"));
            if (!brief && drive.resumes > 0) {
                out.append(String.format(Locale.ROOT, language.choose(" · guidance restarted %d×", " · นำทางต่อ %d ครั้ง",
                        " · navegación reiniciada %d×"), drive.resumes));
            }
            String first = levelText(drive.firstArrivalWh, drive.firstShownPercent, drive.capacityWh, brief);
            out.append('\n').append(brief ? language.choose("Maps forecast ", "Maps ทำนาย ", "Maps previó ")
                            : language.choose("Maps at the start ", "Maps ทำนายตอนออก ", "Maps al salir "))
                    .append(first);
            // Maps' figure 2 min later, where a long route's start factor shows (brief: only when it reads otherwise).
            if (drive.twoMinWall != 0 && drive.twoMinArrivalWh != BydForecast.NO_ENERGY) {
                String later = levelText(drive.twoMinArrivalWh, drive.twoMinShownPercent, drive.capacityWh, brief);
                if (!brief || !later.equals(first)) out.append(language.choose(" · 2 min later ", " · 2 นาทีต่อมา ", " · 2 min después "))
                        .append(later);
            }
            if (open) {
                out.append(language.choose(" · latest ", " · ล่าสุด ", " · última "))
                        .append(levelText(drive.lastArrivalWh, drive.lastShownPercent, drive.capacityWh, brief));
                if (!brief) out.append(String.format(Locale.ROOT, language.choose(" · %d updates", " · อัปเดต %d ครั้ง",
                        " · %d actualizaciones"), drive.updates));
            } else if (drive.endBatteryWh >= 0) {
                boolean arrived = BydForecast.ARRIVED.equals(drive.endReason);
                // The dashboard's whole percent when known, else the energy floored as Maps shows it.
                String end = !Double.isNaN(drive.endSoc) && drive.endSoc >= 0
                        ? brief ? String.format(Locale.ROOT, "%.0f%%", Math.floor(drive.endSoc))
                        : String.format(Locale.ROOT, "%.0f%% (%.1f" + NBSP + "kWh)", Math.floor(drive.endSoc), drive.endBatteryWh / 1000.0)
                        : levelText(drive.endBatteryWh, -1, drive.capacityWh, brief);
                out.append(arrived ? language.choose(" · arrived with ", " · ถึงจริง ", " · llegó con ")
                                : language.choose(" · battery at the end ", " · แบตตอนจบ ", " · batería al final "))
                        .append(end);
                int error = drive.errorWh();
                if (arrived && error != BydForecast.NO_ENERGY) {
                    long tenths = Math.round(error / 100.0);
                    out.append(" (").append(tenths == 0 ? "0.0" : String.format(Locale.ROOT, "%+.1f", tenths / 10.0))
                            .append(NBSP + "kWh)");
                }
            }
            if (drive.previewWall != 0 && drive.previewArrivalWh != BydForecast.NO_ENERGY) {
                out.append('\n').append(language.choose("Route preview ", "ตอนดูเส้นทาง ", "Vista previa de ruta "))
                        .append(clock(drive.previewWall))
                        .append(language.choose(": ", " ทำนาย ", ": "))
                        .append(levelText(drive.previewArrivalWh, drive.previewShownPercent, drive.capacityWh, brief));
            }
            return out.toString();
        }

        // "41% (20.1 kWh)"; brief: "41%" (kWh alone without a capacity, as in the full text). The percentage Maps showed
        // when it is known (above 90% each percent holds more, BydDisplayCurve), else energy × 100 / capacity.
        private String levelText(int wattHours, int shownPercent, int capacityWh, boolean brief) {
            if (shownPercent >= 0 && wattHours != Integer.MIN_VALUE) {
                return brief ? shownPercent + "%"
                        : String.format(Locale.ROOT, "%d%% (%.1f" + NBSP + "kWh)", shownPercent, wattHours / 1000.0);
            }
            if (!brief || wattHours == Integer.MIN_VALUE || capacityWh <= 0) return energyText(wattHours, capacityWh);
            return String.format(Locale.ROOT, "%.0f%%", Math.floor(wattHours * 100.0 / capacityWh));
        }

        private String endReasonText(String reason, AppLanguage.Language language) {
            switch (reason == null ? "" : reason) {
                case "arrived": return language.choose("arrived", "ถึงปลายทาง", "llegada");
                case "changed": return language.choose("destination changed", "เปลี่ยนปลายทาง", "destino cambiado");
                case "no_forecast": return language.choose("forecast stopped", "ไม่มีค่าทำนายต่อ", "previsión detenida");
                case "restarted": return language.choose("Maps restarted during guidance", "Maps เริ่มใหม่ระหว่างนำทาง",
                        "Maps se reinició durante la navegación");
                default: return language.choose("guidance stopped early", "หยุดนำทางก่อนถึง", "navegación detenida antes de llegar");
            }
        }

        private void exportRecords() {
            Handler main = new Handler(Looper.getMainLooper());
            Context application = host.getApplicationContext();
            exportStatus = language.choose("Exporting…", "กำลังส่งออก…", "Exportando…");
            update();
            Runnable job = () -> {
                String result;
                try {
                    result = language.choose("Exported to ", "ส่งออกแล้วที่ ", "Exportado en ") + BydDriveLog.export(application);
                } catch (Throwable error) {
                    ReportLog.w(TAG, "drive records export failed: " + BydEnergyReader.describe(error));
                    result = language.choose("Export failed: ", "ส่งออกไม่ได้: ", "Error al exportar: ") + BydEnergyReader.describe(error);
                }
                ReportLog.i(TAG, "drive records export: " + result);
                String text = result;
                main.post(() -> {
                    exportStatus = text;
                    update();
                });
            };
            // On the worker, after any write of the drive records in progress.
            Handler work = worker;
            if (work != null) work.post(job);
            else new Thread(job, TAG + "-export").start();
        }

        private TextView disclosure(int color) {
            TextView row = text(16, color, true);
            row.setMinHeight(px(52));
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setCompoundDrawablePadding(px(4));
            selectable(row);
            return row;
        }

        private void disclosureText(TextView row, String label, String value, boolean open) {
            SpannableStringBuilder line = new SpannableStringBuilder(label).append("  ·  ");
            int start = line.length();
            line.append(value);
            line.setSpan(new ForegroundColorSpan(secondary), start, line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            row.setText(line);
            row.setContentDescription(line + (open ? language.choose(", collapse", " พับ", ", contraer")
                    : language.choose(", expand", " ขยาย", ", ampliar")));
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, new M3.Chevron(px(24), secondary, open), null);
        }

        // This preference is local to the table. Zero here means using all remaining energy.
        private void showRangeMenu() {
            if (rangeMenu != null || !rangeTarget.isAttachedToWindow()) return;
            LinearLayout menu = vertical();
            menu.setPadding(px(12), px(10), px(12), px(12));
            TextView label = text(16, primary, true);
            label.setText(language.choose("Battery to keep", "ให้แบตเหลือ", "Batería a conservar"));
            label.setPadding(0, 0, 0, px(8));
            menu.addView(label);
            LinearLayout choices = horizontal();
            menu.addView(choices);
            for (int target : RANGE_TARGETS) {
                TextView choice = text(15, primary, true);
                choice.setGravity(Gravity.CENTER);
                choice.setMinHeight(px(48));
                choice.setPadding(px(4), 0, px(4), 0);
                choice.setText(target + "%");
                M3.chip(choice, colors, target == targetPercent);
                choice.setOnClickListener(view -> {
                    targetPercent = target;
                    rangeOpen = true;
                    host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                            .putInt(KEY_RANGE_TARGET, target).putBoolean(KEY_RANGE_OPEN, true).apply();
                    dismissRangeMenu();
                    update();
                });
                LinearLayout.LayoutParams params = weight(1);
                if (choices.getChildCount() != 0) params.setMarginStart(px(6));
                choices.addView(choice, params);
            }
            int width = Math.min(root.getWidth() - px(16), px(320));
            menu.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            rangeMenu = new PopupWindow(menu, width, menu.getMeasuredHeight(), true);
            rangeMenu.setBackgroundDrawable(M3.shape(colors.surface, px(16)));
            rangeMenu.setElevation(px(8));
            rangeMenu.setOutsideTouchable(true);
            rangeMenu.setOnDismissListener(() -> {
                rangeMenu = null;
                targetArrow(false);
            });
            targetArrow(true);
            rangeMenu.showAsDropDown(rangeTarget, 0, -rangeTarget.getHeight() - menu.getMeasuredHeight() - px(4), Gravity.END);
        }

        private void targetArrow(boolean up) {
            rangeTarget.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                    new M3.Chevron(px(20), colors.onSecondaryContainer, up), null);
        }

        private void dismissRangeMenu() {
            if (rangeMenu != null) rangeMenu.dismiss();
        }

        private LinearLayout speedTable() {
            LinearLayout table = vertical();
            LinearLayout speeds = horizontal(), values = horizontal();
            for (LinearLayout row : new LinearLayout[]{speeds, values}) {
                GradientDrawable line = M3.shape(colors.outlineVariant, 0);
                line.setSize(Math.max(1, px(1)), 0);
                row.setDividerDrawable(line);
                row.setDividerPadding(px(2));
                row.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
            }
            speeds.addView(cell(u.speed, Gravity.START), weight(1.2f));
            values.addView(cell(u.distance, Gravity.START), weight(1.2f));
            for (int i = 0; i < distances.length; i++) {
                TextView header = text(16, secondary, true);
                header.setText(String.valueOf(BydSpeedRange.shownSpeed(i, u.miles)));
                header.setGravity(Gravity.CENTER);
                speeds.addView(header, weight(1));
                TextView value = text(22, primary, true);
                value.setGravity(Gravity.CENTER);
                value.setMaxLines(1);
                value.setAutoSizeTextTypeUniformWithConfiguration(12, 22, 1, TypedValue.COMPLEX_UNIT_SP);
                values.addView(value, weight(1));
                distances[i] = value;
            }
            speeds.setPadding(0, 0, 0, px(4));
            values.setPadding(0, px(4), 0, 0);
            table.addView(speeds);
            table.addView(M3.divider(themed, colors), new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    Math.max(1, px(1))));
            table.addView(values);
            return table;
        }

        private void updateRange(BydVehicleEnergyFile file, long now) {
            long soc = Math.round(sampleSoc);
            rangeToggle.setContentDescription(rangeToggle.getText()
                    + (rangeOpen ? language.choose(", collapse", " พับ", ", contraer")
                    : language.choose(", expand", " ขยาย", ", ampliar")));
            rangeToggle.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, new M3.Chevron(px(22), accent, rangeOpen), null);
            rangeStart.setText(soc + "% →");
            rangeTarget.setText(targetPercent + "%");
            rangeTarget.setContentDescription(language.choose("Battery to keep: ", "ให้แบตเหลือ ", "Batería a conservar: ")
                    + targetPercent + "%");
            targetArrow(rangeMenu != null);
            int energyWh = sampleEnergyWh, capacityWh = sampleCapacityWh;
            int availableWh = BydSpeedRange.availableWh(energyWh, capacityWh, soc, targetPercent);
            show(rangeTable, rangeOpen && availableWh > 0);
            show(rangeNote, rangeOpen);
            if (!rangeOpen) {
                displayedRange = null;
                return;
            }
            if (availableWh == 0) {
                rangeNote.setText(soc < targetPercent
                        ? language.choose("Battery is below the selected level", "แบตต่ำกว่าระดับที่เลือกแล้ว",
                        "La batería está por debajo del nivel elegido")
                        : language.choose("Battery has reached the selected level", "แบตถึงระดับที่เลือกแล้ว",
                        "La batería ha alcanzado el nivel elegido"));
                return;
            }
            // Reuse a recent read across dialog opens. The two-second refresh only reprices the current energy.
            if (rangeData == null || rangeData.file != file || rangeData.miles != u.miles || (displayedRange != rangeData
                    && rangeData.measured != null && now - rangeData.startedAt > RangeData.REUSE_MS)) {
                rangeData = new RangeData(file, u.miles);
                long since = host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getLong(KEY_RANGE_FROM, 0);
                rangeData.read(new File(host.getFilesDir(), BydDriveLog.DIR), since);
            }
            displayedRange = rangeData;
            BydSpeedRange data = displayedRange.measured;
            if (data == null) {
                for (TextView value : distances) {
                    value.setText("–");
                    value.setContentDescription(null);
                }
                rangeNote.setText(language.choose("Reading trips…", "กำลังอ่านข้อมูลทริป…", "Leyendo trayectos…"));
                return;
            }
            int outsideC = bydTemperature(file, sampleOutsideC);
            BydCalibration c = calibration;
            double auxW = c == null ? Double.NaN : c.auxWatts(outsideC, sampleAcOn);
            int modelCount = 0, tripCount = 0;
            for (int i = 0; i < distances.length; i++) {
                double rate = data.measuredWhKm(i);
                boolean model = Double.isNaN(rate);
                if (model && displayedRange.predictor != null) {
                    rate = data.modelWhKm(i, displayedRange.predictor, outsideC, auxW, energyWh, capacityWh);
                }
                int distance = data.distance(availableWh, rate);
                if (distance >= 0) {
                    if (model) modelCount++;
                    else tripCount++;
                }
                String value = distance < 0 ? "–" : String.valueOf(distance);
                distances[i].setText(model && distance >= 0 ? value + "*" : value);
                distances[i].setContentDescription(BydSpeedRange.shownSpeed(i, u.miles) + " " + u.speed + " "
                        + (distance < 0 ? language.choose("unavailable", "ไม่มีข้อมูล", "no disponible")
                        : value + " " + u.distance + (model ? language.choose(" from the BYD model", " จากแบบจำลอง BYD",
                        " del modelo BYD") : "")));
            }
            if (tripCount == 0 && modelCount == 0) {
                rangeNote.setText(language.choose("Range unavailable", "ยังไม่มีข้อมูลระยะทาง", "Autonomía no disponible"));
            } else if (tripCount == 0) {
                rangeNote.setText(language.choose("* Estimated from the BYD model", "* ประมาณจากแบบจำลอง BYD",
                        "* Estimado del modelo BYD"));
            } else if (modelCount == 0) {
                rangeNote.setText(language.choose("Estimated from your trips", "ประมาณจากทริปจริง", "Estimado de tus trayectos"));
            } else {
                rangeNote.setText(language.choose("Estimated from your trips · * BYD model", "ประมาณจากทริปจริง · * จากแบบจำลอง BYD",
                        "Estimado de tus trayectos · * modelo BYD"));
            }
        }

        private void selectLoad(int preset) {
            BydVehicleEnergyFile file = energyFile;
            loadOpen = false;
            if (file == null || preset == loadKg) {
                update();
                return;
            }
            loadKg = preset;
            host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_LOAD, preset).apply();
            ReportLog.i(TAG, "load " + preset + " kg, mass " + massKg(file) + " kg from the next reading");
            update();
            // A report opened right after the choice reads the main process's snapshot.
            ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
        }

        // The main view, only while Maps does not get the adjusted model: its values are not ready, or building it failed.
        private String modelNotice(AppLanguage.Language language) {
            if (calibration == null) {
                return language.choose("The values measured on this car are not ready yet; Maps gets BYD's table.",
                        "ค่าที่วัดจากรถคันนี้ยังไม่พร้อม Maps ได้ตาราง BYD",
                        "Los valores medidos en este coche aún no están listos; Maps usa la tabla de BYD.");
            }
            // Only a real failure: right after the calibration starts, the last reading may still have sent the table.
            if (adjustedFailed && !adjustedSent && energyModel != null) {
                return language.choose("Maps gets BYD's table because the adjusted model failed.",
                        "Maps ได้ตาราง BYD เพราะสร้างโมเดลที่ปรับไม่ได้",
                        "Maps usa la tabla de BYD porque falló el modelo ajustado.");
            }
            return null;
        }

        // The details, what Maps gets: the auxiliary power measured while standing (estimated from the measured
        // temperatures where this one is not measured yet), the traction factor from Maps' forecasts, and from when new
        // values apply.
        private CharSequence modelDetails(BydVehicleEnergyFile file, AppLanguage.Language language) {
            String notice = modelNotice(language);
            BydCalibration c = calibration;
            if (c == null) return notice;
            SpannableStringBuilder text = new SpannableStringBuilder();
            if (notice != null) text.append(notice).append('\n');
            BydCalibration.Status s = c.status();
            int temp = bydTemperature(file, sampleOutsideC);
            Boolean acOn = sampleAcOn;
            // Measured here: the A/C-off power when the A/C is off and that was measured, else the knots around this temperature.
            double[] weights = BydModelParts.knotWeights(temp);
            double measuredShare = 0, minutes = 0, tooHigh = 0;
            for (int i = 0; i < weights.length; i++) {
                if (weights[i] == 0) continue;
                if (s.auxLearned[i]) measuredShare += weights[i];
                // A mean above the plausible limit is not used (BydCalibration.PLAUSIBLE_AUX_W): said, so the reason
                // shows, and its standing minutes are not counted as measured.
                if (s.auxMeasuredW[i] > BydCalibration.PLAUSIBLE_AUX_W) tooHigh = Math.max(tooHigh, s.auxMeasuredW[i]);
                else minutes += s.auxMinutes[i];
            }
            // With the A/C off, an A/C-off mean above the limit, which is not used either.
            if (Boolean.FALSE.equals(acOn) && s.auxOffMeasuredW > BydCalibration.PLAUSIBLE_AUX_W) {
                tooHigh = Math.max(tooHigh, s.auxOffMeasuredW);
            }
            boolean off = Boolean.FALSE.equals(acOn) && !Double.isNaN(s.auxOffW);
            boolean measured = off || measuredShare >= 0.5, anyMeasured = false;
            for (boolean learned : s.auxLearned) anyMeasured |= learned;
            if (off) minutes = s.auxOffMinutes;
            line(text, language.choose("A/C and electronics", "แอร์และอุปกรณ์", "A/A y electrónica"), String.format(Locale.ROOT,
                    language.choose("%d" + NBSP + "W at %d" + NBSP + "°C", "%d" + NBSP + "W ที่ %d" + NBSP + "°C",
                            "%d" + NBSP + "W a %d" + NBSP + "°C"), Math.round(c.auxWatts(temp, acOn)), temp)
                    + (off ? language.choose(", A/C off", " แอร์ปิด", ", A/A apagado") : "")
                    + (measured ? String.format(Locale.ROOT, language.choose(" (measured standing, %.0f" + NBSP + "min)",
                    " (วัดตอนจอด %.0f" + NBSP + "นาที)", " (medido parado, %.0f" + NBSP + "min)"), minutes)
                    : anyMeasured ? language.choose(" (estimated from the measured temperatures)",
                    " (ประมาณจากที่วัดได้ที่อุณหภูมิอื่น)", " (estimado a partir de las temperaturas medidas)")
                    : language.choose(" (BYD's value, not measured yet)", " (ค่าตาราง BYD ยังไม่ได้วัด)",
                    " (valor de BYD, aún sin medir)"))
                    + (off || !(tooHigh > 0) ? "" : String.format(Locale.ROOT, language.choose(
                    " · measured %d" + NBSP + "W, above the %d" + NBSP + "W limit, not used",
                    " · วัดได้ %d" + NBSP + "W เกินเกณฑ์ %d" + NBSP + "W ไม่นำมาใช้",
                    " · medido %d" + NBSP + "W, por encima del límite de %d" + NBSP + "W, no usado"), Math.round(tooHigh),
                    Math.round(BydCalibration.PLAUSIBLE_AUX_W))));
            line(text, language.choose("Road load and losses", "แรงต้านและการสูญเสีย", "Resistencia y pérdidas"), (s.tractionWh > 0
                    ? String.format(Locale.ROOT, language.choose(
                    "×%.2f from Maps' forecasts over %.0f" + NBSP + u.distance + ", %d routes",
                    "×%.2f จากค่าทำนายของ Maps %.0f" + NBSP + u.distance + " %d เส้นทาง",
                    "×%.2f de las previsiones de Maps en %.0f" + NBSP + u.distance + ", %d rutas"),
                    s.factor, u.of(s.km), s.routes)
                    : s.center != 1 ? String.format(Locale.ROOT, language.choose(
                    "×%.2f from BYD's trip log (no Maps forecast to compare yet)",
                    "×%.2f จากบันทึกทริปของ BYD (ยังไม่มีค่าทำนายของ Maps ให้เทียบ)",
                    "×%.2f del registro de viajes de BYD (aún no hay previsión de Maps para comparar)"), s.factor)
                    : language.choose("×1.00 (no Maps forecast to compare yet)",
                    "×1.00 (ยังไม่มีค่าทำนายของ Maps ให้เทียบ)", "×1.00 (aún no hay previsión de Maps para comparar)"))
                    // With routes the factor moves from its centre, which BYD's trip log may have set.
                    + (s.tractionWh > 0 && s.center != 1 ? String.format(Locale.ROOT, language.choose(
                    " · started at ×%.2f from BYD's trip log", " · เริ่มที่ ×%.2f จากบันทึกทริปของ BYD",
                    " · empezó en ×%.2f del registro de viajes de BYD"), s.center) : "")
                    + (s.learning ? language.choose(" · still learning", " · ยังเรียนรู้", " · aún aprendiendo") : "")
                    + wideText(s.wideBy, language));
            // The speed relation (BydCalibration.RELATION_*): the factor a long open-road route starts with at Maps' base road load
            // per km (at factor 1).
            line(text, language.choose("Long open roads", "ทางไกลถนนโล่ง", "Carreteras abiertas largas"), relationText(s, language));
            // After a failure Maps has the table, so nothing "applies" yet. During a route: its start's factor (on a long
            // open-road route the speed relation's), then the one it may follow from TRIP_FROM_KM (one stop, the odometer
            // known, Maps taking it); Maps gets either times SAFE_MARGIN.
            if (notice == null) {
                double start = !Double.isNaN(s.routeStartFactor) ? s.routeStartFactor : s.factor;
                double back = !Double.isNaN(s.tripFactor) ? s.tripFactor : start;
                // The route is on the speed relation's factor (Maps took it, no later change yet).
                boolean onSpeed = "follows".equals(s.speedStart) && s.tripFactor == s.routeSpeedFactor;
                text.append(!s.route ? language.choose("New values apply from the next route",
                                "ค่าใหม่ใช้ตั้งแต่เส้นทางถัดไป", "Los valores nuevos se aplican desde la próxima ruta")
                        : "ignores".equals(s.tripMaps) ? String.format(Locale.ROOT, language.choose(
                        "Maps did not take a change; this route is back on ×%.2f",
                        "Maps ไม่รับค่าที่ปรับ เส้นทางนี้กลับไปใช้ ×%.2f",
                        "Maps no aceptó un cambio; esta ruta vuelve a ×%.2f"), back)
                        : "pending".equals(s.speedStart) ? String.format(Locale.ROOT, language.choose(
                        "This route is trying ×%.2f for Maps' base road load of %.1f" + NBSP + u.per100
                        + " and checking that Maps takes it",
                        "เส้นทางนี้กำลังลอง ×%.2f ตามแรงต้านพื้นฐานของ Maps %.1f" + NBSP + u.per100 + " รอดูว่า Maps รับไหม",
                        "Esta ruta prueba ×%.2f para la resistencia base de Maps de %.1f" + NBSP + u.per100
                        + " y comprueba que Maps lo acepte"), s.routeSpeedFactor, u.consumption(s.routeWhKm / 10))
                        : onSpeed ? String.format(Locale.ROOT, language.choose(
                        "This route starts with ×%.2f for Maps' base road load of %.1f" + NBSP + u.per100
                        + " and may follow its own use after %.0f" + NBSP + u.distance,
                        "เส้นทางนี้เริ่มที่ ×%.2f ตามแรงต้านพื้นฐานของ Maps %.1f" + NBSP + u.per100 + " อาจปรับตามที่ใช้จริงหลัง %.0f" + NBSP + u.distance,
                        "Esta ruta empieza con ×%.2f para la resistencia base de Maps de %.1f" + NBSP + u.per100
                        + " y puede seguir su uso real tras %.0f" + NBSP + u.distance),
                        s.routeSpeedFactor, u.consumption(s.routeWhKm / 10), u.of(BydCalibration.TRIP_FROM_KM))
                        : "pending".equals(s.tripMaps) && !Double.isNaN(s.tripFactor) ? String.format(Locale.ROOT, language.choose(
                        "This route is trying ×%.2f and checking that Maps takes it",
                        "เส้นทางนี้กำลังลองค่าใหม่ (×%.2f) รอดูว่า Maps รับไหม",
                        "Esta ruta prueba ×%.2f y comprueba que Maps lo acepte"), s.tripFactor)
                        : !Double.isNaN(s.tripFactor) ? String.format(Locale.ROOT, language.choose(
                        "This route now follows its own use (×%.2f)",
                        "เส้นทางนี้ปรับตามที่ใช้จริงแล้ว (×%.2f)",
                        "Esta ruta ya sigue su uso real (×%.2f)"), s.tripFactor)
                        : String.format(Locale.ROOT, language.choose(
                        "This route starts with ×%.2f and may follow its own use after %.0f" + NBSP + u.distance,
                        "เส้นทางนี้ใช้ค่าตอนเริ่ม (×%.2f) อาจปรับตามที่ใช้จริงหลัง %.0f" + NBSP + u.distance,
                        "Esta ruta empieza con ×%.2f y puede seguir su uso real tras %.0f" + NBSP + u.distance),
                        start, u.of(BydCalibration.TRIP_FROM_KM)))
                        .append(String.format(Locale.ROOT, language.choose(
                                " · Maps gets it with %d%% to spare",
                                " · Maps ได้ค่าที่เผื่อไว้อีก %d%%",
                                " · Maps lo recibe con un %d%% de margen"),
                                Math.round((BydCalibration.SAFE_MARGIN - 1) * 100)));
            } else if (text.length() > 0 && text.charAt(text.length() - 1) == '\n') {
                text.delete(text.length() - 1, text.length());
            }
            return text;
        }

        // The four load presets, two chips per row.
        private void paintChips() {
            paintedLoad = loadKg;
            for (int i = 0; i < chips.length; i++) {
                M3.chip(chips[i], colors, LOADS_KG[i] == loadKg);
            }
        }

        // A switch row of Battery on the phone: the title and [statusText] on the left, [toggle] on the right. The whole
        // row is the touch target; [flip] stores the new choice, then the dialog refreshes.
        private LinearLayout phoneSwitch(String title, TextView statusText, M3.Switch toggle, Runnable flip) {
            LinearLayout row = horizontal();
            row.setMinimumHeight(px(56));
            row.setPadding(0, px(4), 0, px(4));
            selectable(row);
            LinearLayout texts = vertical();
            TextView titleText = text(16, primary, false);
            titleText.setText(title);
            texts.addView(titleText);
            texts.addView(statusText);
            row.addView(texts, weight(1));
            toggle.setClickable(false);
            toggle.setFocusable(false);
            row.addView(toggle, wrap());
            row.setOnClickListener(view -> {
                flip.run();
                update();
            });
            return row;
        }

        // A label and one chip per choice of [level] (Auto, then the percentages), added to the arrival section.
        private void arrivalChips(String level, TextView[] levelChips, String label) {
            TextView caption = text(14, secondary, false);
            caption.setText(label);
            caption.setPadding(0, px(8), 0, 0);
            arrival.addView(caption);
            int[] choices = ArrivalBattery.choices(level);
            // Filter chips, as tall as the tallest of the row.
            LinearLayout chipRow = horizontal();
            for (int i = 0; i < choices.length; i++) {
                int choice = choices[i];
                TextView chip = text(15, primary, false);
                chip.setGravity(Gravity.CENTER);
                chip.setMinHeight(px(48));
                chip.setPadding(px(6), px(4), px(6), px(4));
                chip.setText(choice == ArrivalBattery.AUTO ? language.choose("Auto", "อัตโนมัติ", "Automático") : choice + "%");
                chip.setOnClickListener(view -> selectArrival(level, choice));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT,
                        choice == ArrivalBattery.AUTO ? 1.6f : 1);
                params.setMargins(i == 0 ? 0 : px(4), px(4), i == choices.length - 1 ? 0 : px(4), px(4));
                chipRow.addView(chip, params);
                levelChips[i] = chip;
            }
            arrival.addView(chipRow);
        }

        // Charging stops Maps adds by itself: two chips; a change restarts Maps (it builds its EV features at its start).
        private void stopsRow() {
            TextView caption = text(14, secondary, false);
            caption.setText(language.choose("Charging stops on the way", "จุดชาร์จระหว่างทาง", "Paradas de carga en la ruta"));
            caption.setPadding(0, px(8), 0, 0);
            arrival.addView(caption);
            LinearLayout chipRow = horizontal();
            String[] labels = language.choose(new String[]{"Maps adds them", "Don't add"},
                    new String[]{"ให้ Maps เพิ่มเอง", "ไม่ต้องเพิ่ม"}, new String[]{"Maps las añade", "No añadir"});
            for (int i = 0; i < stopsChips.length; i++) {
                boolean add = i == 0;
                TextView chip = text(15, primary, false);
                chip.setGravity(Gravity.CENTER);
                chip.setMinHeight(px(48));
                chip.setPadding(px(6), px(4), px(6), px(4));
                chip.setText(labels[i]);
                chip.setOnClickListener(view -> {
                    if (ChargingStops.added(host) != add) confirmChargingStops(host, add);
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
                params.setMargins(i == 0 ? 0 : px(4), px(4), i == stopsChips.length - 1 ? 0 : px(4), px(4));
                chipRow.addView(chip, params);
                stopsChips[i] = chip;
            }
            arrival.addView(chipRow);
            stopsCaption = text(14, secondary, false);
            stopsCaption.setText(language.choose(
                    "Don't add: Maps plans the route without adding charging stops. You can still add a charger by search.",
                    "ไม่ต้องเพิ่ม: Maps วางเส้นทางโดยไม่เพิ่มจุดชาร์จเอง ยังค้นหาสถานีชาร์จแล้วเพิ่มเป็นจุดแวะได้",
                    "No añadir: Maps planifica la ruta sin añadir paradas de carga. Aún puedes añadir un cargador buscándolo."));
            arrival.addView(stopsCaption);
        }

        // The car's fastest DC charging: Auto (learned from its DC charges), then the peak in kW; the next reading sends it.
        private void dcRow() {
            TextView caption = text(14, secondary, false);
            caption.setText(language.choose("The car's fastest DC charging, kW", "ชาร์จเร็ว (DC) สูงสุดของรถ, kW",
                    "Carga rápida (DC) máxima del coche, kW"));
            caption.setPadding(0, px(8), 0, 0);
            arrival.addView(caption);
            LinearLayout chipRow = horizontal();
            int[] choices = BydDcCharging.CHOICES_KW;
            for (int i = 0; i < choices.length; i++) {
                int choice = choices[i];
                TextView chip = text(15, primary, false);
                chip.setGravity(Gravity.CENTER);
                chip.setMinHeight(px(48));
                chip.setPadding(px(6), px(4), px(6), px(4));
                chip.setText(choice == BydDcCharging.AUTO ? language.choose("Auto", "อัตโนมัติ", "Automático") : String.valueOf(choice));
                chip.setOnClickListener(view -> {
                    BydDcCharging.choose(host, choice);
                    update();
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT,
                        choice == BydDcCharging.AUTO ? 1.6f : 1);
                params.setMargins(i == 0 ? 0 : px(4), px(4), i == choices.length - 1 ? 0 : px(4), px(4));
                chipRow.addView(chip, params);
                dcChips[i] = chip;
            }
            arrival.addView(chipRow);
            dcCaption = text(14, secondary, false);
            dcCaption.setLineSpacing(0, 1.2f);
            arrival.addView(dcCaption);
        }

        private void selectArrival(String level, int choice) {
            if (ArrivalBattery.stored(host, level) == choice) return;
            ArrivalBattery.choose(host, level, choice);
            update();
        }

        private void paintChoices(TextView[] levelChips, int[] choices, int selected) {
            for (int i = 0; i < levelChips.length; i++) M3.chip(levelChips[i], colors, choices[i] == selected);
        }

        // What Auto is, and Google's levels once Maps used them (the labels above the chips say what the choices do).
        private String arrivalCaption(AppLanguage.Language language) {
            int chargingStop = ArrivalBattery.googleDefault(ArrivalBattery.CHARGING_STOP);
            int destination = ArrivalBattery.googleDefault(ArrivalBattery.DESTINATION);
            String google = chargingStop < 0 && destination < 0 ? ""
                    : language.choose(" (charging stops ", " (จุดชาร์จ ", " (paradas de carga ")
                    + (chargingStop < 0 ? "–" : chargingStop + "%")
                    + language.choose(", destination ", " · ปลายทาง ", ", destino ")
                    + (destination < 0 ? "–" : destination + "%") + ")";
            return language.choose("Auto = Google's level", "อัตโนมัติ = ค่าของ Google", "Automático = nivel de Google") + google;
        }

        // The battery temperature badge: the average, else the lowest to the highest (its level by the highest); hidden
        // with neither. Details keeps all three.
        private void setTemperatureBadge(boolean fresh) {
            BydBatteryHealth.Raw raw = sampleTemperatures;
            int average = raw == null ? BydBatteryHealth.UNAVAILABLE : BydBatteryHealth.celsius(raw.average);
            int highest = raw == null ? BydBatteryHealth.UNAVAILABLE : BydBatteryHealth.celsius(raw.highest);
            int lowest = raw == null ? BydBatteryHealth.UNAVAILABLE : BydBatteryHealth.celsius(raw.lowest);
            boolean range = highest != BydBatteryHealth.UNAVAILABLE && lowest != BydBatteryHealth.UNAVAILABLE && lowest <= highest;
            if (average != BydBatteryHealth.UNAVAILABLE) {
                setBadge(temperatureBadge, String.valueOf(average), "°C",
                        fresh ? BydBadge.batteryTemperature(average) : BydBadge.NONE);
            } else if (range) {
                setBadge(temperatureBadge, lowest == highest ? String.valueOf(highest) : lowest + "–" + highest, "°C",
                        fresh ? BydBadge.batteryTemperature(highest) : BydBadge.NONE);
            }
            show(temperatureBadge.box, average != BydBatteryHealth.UNAVAILABLE || range);
        }

        private Badge badge(String labelText, int icon) {
            Badge badge = new Badge();
            badge.box = vertical();
            badge.shape = M3.shape(BydBadge.fill(BydBadge.NONE, colors.night), px(12));
            badge.box.setBackground(badge.shape);
            badge.box.setPadding(px(8), px(6), px(8), px(6));
            badge.label = text(13, secondary, false);
            badge.label.setText(labelText);
            badge.label.setMaxLines(1);
            badge.label.setAutoSizeTextTypeUniformWithConfiguration(10, 13, 1, TypedValue.COMPLEX_UNIT_SP);
            badge.box.addView(badge.label);
            badge.value = text(BADGE_SP, primary, true);
            badge.value.setForeground(new BydBadgeIcon(icon, badge.value, badge.label));
            badge.valueSp = BADGE_SP;
            // A number's line tall, the word (learning) on its bottom: the row keeps its height and its values line up.
            badge.value.setMinHeight(badge.value.getLineHeight());
            badge.value.setGravity(Gravity.BOTTOM | Gravity.START);
            badge.box.addView(badge.value, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            // Read once, as the box's description.
            badge.label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            badge.value.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            return badge;
        }

        // Two badges side by side, as tall as the taller.
        private LinearLayout badgeRow(Badge first, Badge second) {
            LinearLayout row = horizontal();
            row.setBaselineAligned(false);
            row.addView(first.box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
            row.addView(second.box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
            return row;
        }

        // [number] large, [unit] (null: none; a word such as "learning" shows smaller) smaller and regular, the colors
        // of [level] (BydBadge).
        private void setBadge(Badge badge, String number, String unit, int level) {
            SpannableStringBuilder value = new SpannableStringBuilder(number);
            if (unit != null) {
                int start = value.length();
                value.append("%".equals(unit) ? unit : NBSP + unit);
                value.setSpan(new RelativeSizeSpan(0.6f), start, value.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                value.setSpan(new TypefaceSpan("sans-serif"), start, value.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            int sp = unit == null ? BADGE_WORD_SP : BADGE_SP;
            if (badge.valueSp != sp) {
                badge.value.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
                badge.valueSp = sp;
            }
            badge.value.setText(value);
            boolean night = colors.night;
            badge.shape.setColor(BydBadge.fill(level, night));
            badge.label.setTextColor(BydBadge.label(level, night));
            badge.value.setTextColor(BydBadge.value(level, night));
            badge.box.setContentDescription(badge.label.getText() + " " + value);
        }

        // A short window keeps the same order, type sizes and 48 dp touch targets.
        private void fitBatteryCard(LinearLayout switchRow, boolean small) {
            compact = small;
            switchRow.setMinimumHeight(px(small ? 48 : 56));
            int padding = small ? 0 : px(4);
            switchRow.setPadding(px(24), padding, px(16), padding);
            LinearLayout.LayoutParams card = (LinearLayout.LayoutParams) battery.getLayoutParams();
            card.topMargin = small ? 0 : px(8);
            battery.setPadding(px(20), px(small ? 8 : 12), px(20), px(small ? 8 : 12));
            LinearLayout.LayoutParams bar = (LinearLayout.LayoutParams) levelBar.getLayoutParams();
            bar.topMargin = px(small ? 4 : 8);
            bar.bottomMargin = px(small ? 4 : 8);
            rangeToggle.setMinHeight(px(small ? 48 : 52));
            rangeNote.setPadding(0, px(4), 0, small ? 0 : px(8));
        }

        private static void sizeBadgePair(LinearLayout pair, boolean wide, int gap) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) pair.getLayoutParams();
            params.width = wide ? 0 : LinearLayout.LayoutParams.MATCH_PARENT;
            params.height = wide ? LinearLayout.LayoutParams.MATCH_PARENT : LinearLayout.LayoutParams.WRAP_CONTENT;
            params.weight = wide ? 1 : 0;
            params.setMarginStart(wide ? gap : 0);
            params.resolveLayoutDirection(pair.getLayoutDirection());
            params.topMargin = wide ? 0 : gap;
        }

        private void layoutBadges() {
            boolean top = pairBadges(badgeRowTop, kmBadge, healthBadge);
            boolean bottom = pairBadges(badgeRowBottom, temperatureBadge, outsideBadge);
            show(badges, top || bottom);
        }

        private boolean pairBadges(LinearLayout row, Badge first, Badge second) {
            boolean one = first.box.getVisibility() == View.VISIBLE, two = second.box.getVisibility() == View.VISIBLE;
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) second.box.getLayoutParams();
            int margin = one && two ? px(8) : 0;
            if (params.getMarginStart() != margin) {
                params.setMarginStart(margin);
                second.box.setLayoutParams(params);
            }
            show(row, one || two);
            return one || two;
        }

        private String healthDetails(AppLanguage.Language language) {
            if (health == null || !health.ready()) return language.choose("not available on this car",
                    "ไม่มีข้อมูลบนรถคันนี้", "no disponible en este coche");
            if (healthReadAt == 0) return language.choose("not read yet", "ยังไม่ได้อ่าน", "aún no leído");
            int raw = sampleHealthRaw, soh = BydBatteryHealth.healthPercent(raw);
            String age = ago(SystemClock.elapsedRealtime() - healthReadAt, language);
            if (soh != BydBatteryHealth.UNAVAILABLE) {
                return soh + "% · " + language.choose("from the car's BMS · read ", "จาก BMS ของรถ · อ่านเมื่อ ",
                        "del BMS del coche · leído ") + age;
            }
            return language.choose("not reported by the car", "รถไม่ได้ส่งค่า", "no lo indica el coche")
                    + (raw == BydBatteryHealth.UNAVAILABLE ? "" : language.choose(" (raw ", " (ค่าดิบ ", " (valor bruto ") + raw + ")");
        }

        private String temperatureDetails(AppLanguage.Language language) {
            if (health == null || !health.ready()) return language.choose("not available on this car",
                    "ไม่มีข้อมูลบนรถคันนี้", "no disponible en este coche");
            BydBatteryHealth.Raw raw = sampleTemperatures;
            if (raw == null) return language.choose("not read yet", "ยังไม่ได้อ่าน", "aún no leído");
            int average = BydBatteryHealth.celsius(raw.average), highest = BydBatteryHealth.celsius(raw.highest),
                    lowest = BydBatteryHealth.celsius(raw.lowest);
            if (average == BydBatteryHealth.UNAVAILABLE && highest == BydBatteryHealth.UNAVAILABLE
                    && lowest == BydBatteryHealth.UNAVAILABLE) {
                return language.choose("not reported by the car", "รถไม่ได้ส่งค่า", "no lo indica el coche");
            }
            return String.format(Locale.ROOT, language.choose(
                            "average %s, highest %s, lowest %s" + NBSP + "°C",
                            "เฉลี่ย %s · สูงสุด %s · ต่ำสุด %s" + NBSP + "°C",
                            "media %s, máx. %s, mín. %s" + NBSP + "°C"),
                    celsiusText(average), celsiusText(highest), celsiusText(lowest));
        }

        private String celsiusText(int celsius) {
            return celsius == BydBatteryHealth.UNAVAILABLE ? "–" : String.valueOf(celsius);
        }

        // The car's values, one labelled line each. With BYD's table the learner's own lines are left to the report: the
        // consumption table above shows what it measured.
        private CharSequence detailsText(BydVehicleEnergyFile file, BydVehicleModel.Status model, long sampledAt, AppLanguage.Language language) {
            SpannableStringBuilder text = new SpannableStringBuilder();
            String support = modelSupport(modelId(host));
            line(text, language.choose("BYD model", "รุ่นรถ BYD", "Modelo BYD"), modelText(host, language) + ("tested".equals(support)
                    ? language.choose(" · tested (Dolphin)", " · ทดสอบแล้ว (Dolphin)", " · probado (Dolphin)")
                    : "reported".equals(support) ? language.choose(" · reported working", " · มีรายงานว่าใช้ได้", " · funciona según usuarios")
                    : language.choose(" · untested", " · ยังไม่ได้ทดสอบ", " · sin probar")));
            if (sampledAt != 0) {
                // The capacity Maps gets. The measured one shows here only while it is used (below 10% SOC); the report
                // always has it.
                int from = sampleCapacityFrom;
                line(text, BydCapacityText.label(from, language), BydCapacityText.usable(sampleCapacityWh, from, language));
            }
            if (energyFileChecked) {
                line(text, language.choose("Model Maps uses", "แบบจำลองที่ Maps ใช้", "Modelo que usa Maps"), file != null
                        ? String.format(Locale.ROOT, language.choose(
                        "BYD %s tables (DiCarServer) · chosen for %.1f" + NBSP + "kWh",
                        "ตาราง BYD %s (DiCarServer) · เลือกจากความจุ %.1f" + NBSP + "kWh",
                        "Tablas BYD %s (DiCarServer) · elegida para %.1f" + NBSP + "kWh"),
                        file.table(), energyFileCapacityWh / 1000.0)
                        + (!file.lossesReordered ? "" : language.choose(" · transposed values put back",
                        " · เรียงค่าตารางที่สลับกลับแล้ว", " · valores transpuestos restaurados"))
                        + (file.borrowedDcTable() == null ? "" : language.choose(" · DC charging curve from ",
                        " · โค้งชาร์จ DC จากตาราง ", " · curva de carga DC de la tabla ") + file.borrowedDcTable())
                        + (!sendsDolphinPower(file) ? "" : String.format(Locale.ROOT, language.choose(
                        " · motor %d" + NBSP + "kW · DC charging %d" + NBSP + "kW",
                        " · มอเตอร์ %d" + NBSP + "kW · ชาร์จ DC %d" + NBSP + "kW",
                        " · motor %d" + NBSP + "kW · carga DC %d" + NBSP + "kW"),
                        PEAK_MOTOR_POWER_W / 1000, MAX_CHARGING_RATE_W / 1000))
                        : language.choose("fallback (BYD's tables unavailable)", "แบบสำรอง (ใช้ตาราง BYD ไม่ได้)",
                        "respaldo (tablas de BYD no disponibles)"));
            }
            if (file != null && sampledAt != 0) {
                int outsideC = sampleOutsideC;
                // The drain at time between BYD's two nearest temperature sets ("23/35@0.25"), or one set.
                String drain = file.drainAtTimeText(bydTemperature(file, outsideC));
                String tables = "";
                if (drain != null) {
                    int at = drain.indexOf('@');
                    tables = at < 0
                            ? String.format(Locale.ROOT, language.choose(" · %s" + NBSP + "°C tables",
                            " · ใช้ตารางชุด %s" + NBSP + "°C", " · tablas de %s" + NBSP + "°C"), drain)
                            : String.format(Locale.ROOT, language.choose(" · A/C drain between the %s" + NBSP + "°C sets (%.0f%%)",
                            " · ไฟแอร์ระหว่างชุด %s" + NBSP + "°C (%.0f%%)",
                            " · consumo del A/A entre los conjuntos de %s" + NBSP + "°C (%.0f%%)"),
                            drain.substring(0, at).replace('/', '–'), Double.parseDouble(drain.substring(at + 1)) * 100);
                }
                line(text, language.choose("Outside temperature", "อุณหภูมินอกรถ", "Temperatura exterior"),
                        outsideC != BydOutsideTemperature.UNAVAILABLE
                        ? String.format(Locale.ROOT, "%d" + NBSP + "°C%s", outsideC, tables)
                        : String.format(Locale.ROOT, language.choose("unavailable · the tables' %d" + NBSP + "°C%s",
                        "อ่านไม่ได้ · ใช้ %d" + NBSP + "°C ของตาราง%s",
                        "no disponible · %d" + NBSP + "°C de las tablas%s"), Math.round(file.fileExternalTemp), tables));
            }
            line(text, language.choose("Battery health (SOH)", "สุขภาพแบต (SOH)", "Salud de batería (SOH)"),
                    healthDetails(language));
            line(text, language.choose("Battery temperature", "อุณหภูมิแบต", "Temperatura de batería"),
                    temperatureDetails(language));
            line(text, language.choose("Car's average", "ค่าเฉลี่ยจากรถ", "Media del coche"),
                    Double.isNaN(model.carTotal) && Double.isNaN(model.carRecent)
                    ? language.choose("unavailable", "ไม่มีข้อมูล", "no disponible")
                    : String.format(Locale.ROOT, language.choose("%s total · %s recent (", "%s สะสม · %s ล่าสุด (",
                    "%s total · %s reciente (") + u.per100Plain + ")",
                    number(u.consumption(model.carTotal)), number(u.consumption(model.carRecent))));
            long readAt = lastMapsReadAt;
            line(text, language.choose("Maps last read", "Maps อ่านล่าสุด", "Maps leyó por última vez"),
                    readAt == 0 ? language.choose("not read yet", "ยังไม่ได้อ่าน", "aún no leído")
                    : ago(SystemClock.elapsedRealtime() - readAt, language));
            if (file == null) {
                // The fallback model is this learner, so its state stays in view.
                line(text, language.choose("Learning", "การเรียนรู้", "Aprendizaje"),
                        learningText(model.learning, language));
                line(text, language.choose("Last measured segment", "ช่วงล่าสุดที่วัดได้", "Último tramo medido"),
                        Double.isNaN(model.lastWindow)
                        ? language.choose("none yet", "ยังไม่มี", "ninguno aún")
                        : String.format(Locale.ROOT, "%.1f " + u.per100Plain + " · %.1f" + NBSP + u.distance + " · %s",
                        u.consumption(model.lastWindow), u.of(model.lastWindowMetres / 1000.0), model.lastWindowAccepted
                                ? language.choose("learned", "นำมาเรียนรู้แล้ว", "aprendido")
                                : language.choose("failed the checks, not used", "ไม่ผ่านการตรวจ ไม่นำมาใช้",
                                "no superó las comprobaciones, no usado")));
                fallbackDetails(text, language);
            }
            if (text.length() > 0 && text.charAt(text.length() - 1) == '\n') text.delete(text.length() - 1, text.length());
            return text;
        }

        // The fallback model's calibration: the factor from Maps' forecasts and the curve it multiplies, the current route's
        // factor, and the speed relation once it is used.
        private void fallbackDetails(SpannableStringBuilder text, AppLanguage.Language language) {
            BydCalibration c = fallbackCalibration;
            BydVehicleModel.Curve curve = fallbackCurve;
            if (c == null || curve == null) {
                line(text, language.choose("Against Maps' forecasts", "เทียบกับค่าทำนายของ Maps", "Frente a las previsiones de Maps"),
                        language.choose("not started", "ยังไม่เริ่ม", "no iniciado"));
                return;
            }
            BydCalibration.Status s = c.status();
            line(text, language.choose("Against Maps' forecasts", "เทียบกับค่าทำนายของ Maps", "Frente a las previsiones de Maps"),
                    (s.tractionWh > 0
                    ? String.format(Locale.ROOT, language.choose(
                    "×%.2f over %.0f" + NBSP + u.distance + ", %d routes · on %.1f" + NBSP + u.per100 + ", kept since the first route",
                    "×%.2f จาก %.0f" + NBSP + u.distance + " %d เส้นทาง · ใช้กับ %.1f" + NBSP + u.per100 + " ที่ตรึงไว้ตั้งแต่เส้นทางแรก",
                    "×%.2f en %.0f" + NBSP + u.distance + ", %d rutas · en %.1f" + NBSP + u.per100 + ", mantenido desde la primera ruta"),
                    s.factor, u.of(s.km), s.routes, u.consumption(curve.consumption))
                    : language.choose("×1.00 (no Maps forecast to compare yet)", "×1.00 (ยังไม่มีค่าทำนายของ Maps ให้เทียบ)",
                    "×1.00 (aún no hay previsión de Maps para comparar)"))
                    + (s.tractionWh > 0 && s.learning ? language.choose(" · still learning", " · ยังเรียนรู้", " · aún aprendiendo") : "")
                    + wideText(s.wideBy, language)
                    + (s.route && !Double.isNaN(s.tripFactor) ? String.format(Locale.ROOT, language.choose(
                    " · this route ×%.2f from its own use", " · เส้นทางนี้ ×%.2f ตามที่ใช้จริง",
                    " · esta ruta ×%.2f según su propio uso"), s.tripFactor) : ""));
            if (!Double.isNaN(s.relationAtMean)) line(text, language.choose("Long open roads", "ทางไกลถนนโล่ง",
                    "Carreteras abiertas largas"), relationText(s, language));
        }

        // The learning segment's length.
        private String tenKm() {
            return u.miles ? String.format(Locale.ROOT, "%.1f", u.of(10)) : "10";
        }

        // The speed relation's line (BydCalibration.RELATION_*): the factor a long open-road route starts with when Maps'
        // base road load (at factor 1) is the learned routes' mean and RELATION_SHOWN_SPREAD either side, or how many long
        // drives it still needs.
        private String relationText(BydCalibration.Status s, AppLanguage.Language language) {
            double mean = u.consumption(s.relationMeanWhKm / 10), spread = BydCalibration.RELATION_SHOWN_SPREAD;
            return !Double.isNaN(s.relationAtMean) ? String.format(Locale.ROOT, language.choose(
                    "×%.2f when Maps' base road load is %.1f" + NBSP + u.per100 + " · ×%.2f at %.1f · ×%.2f at %.1f (from %d long drives)",
                    "×%.2f เมื่อแรงต้านพื้นฐานของ Maps %.1f" + NBSP + u.per100 + " · ×%.2f ที่ %.1f · ×%.2f ที่ %.1f (จากการขับไกล %d ครั้ง)",
                    "×%.2f cuando la resistencia base de Maps es %.1f" + NBSP + u.per100 + " · ×%.2f a %.1f · ×%.2f a %.1f (de %d trayectos largos)"),
                    s.relationAtLow, mean * (1 - spread), s.relationAtMean, mean, s.relationAtHigh, mean * (1 + spread), s.relationRoutes)
                    : String.format(Locale.ROOT, language.choose(
                    "One factor until %d long drives are learned (%d so far)",
                    "ใช้ค่าเดียวจนกว่าจะได้การขับไกล %d ครั้ง (ตอนนี้ %d)",
                    "Un factor hasta aprender %d trayectos largos (%d hasta ahora)"),
                    BydCalibration.RELATION_MIN_ROUTES, s.relationRoutes);
        }

        // A row of the given table; without a sub line when sub is null.
        private Row row(LinearLayout table, String name, String sub) {
            Row row = new Row();
            LinearLayout line = horizontal();
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setMinimumHeight(px(44));
            LinearLayout names = vertical();
            TextView title = text(16, primary, false);
            title.setText(name);
            row.sub = text(13, secondary, false);
            row.sub.setText(sub);
            if (sub == null) row.sub.setVisibility(View.GONE);
            names.addView(title);
            names.addView(row.sub);
            line.addView(names, weight(NAME_WEIGHT));
            row.measured = text(17, primary, true);
            row.table = text(16, primary, false);
            row.difference = text(16, secondary, false);
            row.pending = text(14, secondary, false);
            for (TextView cell : new TextView[]{row.measured, row.table, row.difference, row.pending}) cell.setGravity(Gravity.END);
            line.addView(row.measured, weight(1));
            line.addView(row.table, weight(1));
            line.addView(row.difference, weight(1));
            line.addView(row.pending, weight(3));
            table.addView(line);
            return row;
        }

        private void values(Row row, String measured, String table, String difference) {
            row.measured.setText(measured);
            row.table.setText(table);
            row.difference.setText(difference);
            for (TextView cell : new TextView[]{row.measured, row.table, row.difference}) show(cell, true);
            show(row.pending, false);
        }

        private void pending(Row row, String text) {
            row.pending.setText(text);
            for (TextView cell : new TextView[]{row.measured, row.table, row.difference}) show(cell, false);
            show(row.pending, true);
        }

        private TextView cell(String value, int gravity) {
            TextView cell = text(13, secondary, false);
            cell.setText(value);
            cell.setGravity(gravity);
            return cell;
        }

        // A section: its label (M3: primary, medium), then what the caller adds.
        private LinearLayout section(String title) {
            LinearLayout section = vertical();
            section.setPadding(px(24), px(20), px(24), 0);
            TextView header = M3.label(themed, colors, title);
            header.setPadding(0, 0, 0, px(8));
            section.addView(header);
            content.addView(section);
            return section;
        }

        private View divider() {
            View divider = M3.divider(themed, colors);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, px(1)));
            params.setMargins(0, px(16), 0, 0);
            divider.setLayoutParams(params);
            return divider;
        }

        // A card's place in the content: the dialog's side margins, [top] dp above.
        private LinearLayout.LayoutParams cardParams(int top) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(px(24), px(top), px(24), 0);
            return params;
        }

        // [medium] is M3's medium weight (the old bold).
        private TextView text(int sp, int color, boolean medium) {
            return M3.text(themed, sp, color, medium);
        }

        private LinearLayout vertical() {
            LinearLayout layout = new LinearLayout(themed);
            layout.setOrientation(LinearLayout.VERTICAL);
            return layout;
        }

        private LinearLayout horizontal() {
            LinearLayout layout = new LinearLayout(themed);
            layout.setOrientation(LinearLayout.HORIZONTAL);
            layout.setGravity(Gravity.CENTER_VERTICAL);
            return layout;
        }

        private void selectable(View view) {
            M3.selectable(view, colors);
        }

        private int px(int dp) {
            return dp(themed, dp);
        }

        private static LinearLayout.LayoutParams weight(float weight) {
            return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        }

        private static LinearLayout.LayoutParams wrap() {
            return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        // A button after a caption or another button: 8 dp apart.
        private LinearLayout.LayoutParams after() {
            LinearLayout.LayoutParams params = wrap();
            params.setMarginStart(px(8));
            return params;
        }

        private static void show(View view, boolean visible) {
            int visibility = visible ? View.VISIBLE : View.GONE;
            if (view.getVisibility() != visibility) view.setVisibility(visibility);
        }
    }

    private static String loadName(int load, AppLanguage.Language language) {
        switch (load) {
            case 0: return language.choose("Driver only", "คนขับคนเดียว", "Solo conductor");
            case 75: return language.choose("2 people", "2 คน", "2 personas");
            case 125: return language.choose("2 people + luggage", "2 คน + ของ", "2 personas + equipaje");
            default: return language.choose("4–5 people + luggage", "4–5 คน + ของ", "4–5 personas + equipaje");
        }
    }

    /** The preset's short name for its chip. */
    private static String chipName(int load, AppLanguage.Language language) {
        if (language.isThai()) return loadName(load, language);
        if (language.isSpanish()) {
            switch (load) {
                case 0: return "Conductor";
                case 75: return "2 personas";
                case 125: return "2 + equipaje";
                default: return "4–5 + equipaje";
            }
        }
        switch (load) {
            case 0: return "Driver";
            case 75: return "2 people";
            case 125: return "2 + luggage";
            default: return "4–5 + luggage";
        }
    }

    // Where the consumption comes from: learned segments, else the car's own average or the start value.
    private static String sourceText(BydVehicleModel.Status status, AppLanguage.Language language) {
        return status.windows > 0
                ? language.choose("learned from " + status.windows + " segments", "เรียนรู้จากการขับ " + status.windows + " ช่วง",
                "aprendido de " + status.windows + (status.windows == 1 ? " tramo" : " tramos"))
                : "car_recent".equals(status.seedSource) ? language.choose("the car's recent average", "ค่าเฉลี่ยล่าสุดของรถ",
                "la media reciente del coche")
                : "car_total".equals(status.seedSource) ? language.choose("the car's total average", "ค่าเฉลี่ยสะสมของรถ",
                "la media total del coche")
                : language.choose("starting value (no car average yet)", "ค่าตั้งต้น (ยังไม่มีค่าเฉลี่ยจากรถ)",
                "valor inicial (aún sin media del coche)");
    }

    /** Thousands separators in both languages ("1,650"). */
    private static String grouped(int value) {
        return String.format(Locale.US, "%,d", value);
    }

    private static final String NBSP = " ";

    private static void line(SpannableStringBuilder text, String label, String value) {
        int start = text.length();
        text.append(label).append(": ");
        text.setSpan(new StyleSpan(Typeface.BOLD), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append(value).append('\n');
    }

    /** Local time of day, HH:mm. */
    private static String clock(long wall) {
        if (wall <= 0) return "–";
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(wall);
        return String.format(Locale.ROOT, "%02d:%02d", calendar.get(java.util.Calendar.HOUR_OF_DAY), calendar.get(java.util.Calendar.MINUTE));
    }

    /** As {@link #clock}, with the day and month ("21/11 18:31") when it is not today. */
    private static String dayClock(long wall) {
        if (wall <= 0) return "–";
        java.util.Calendar then = java.util.Calendar.getInstance(), now = java.util.Calendar.getInstance();
        then.setTimeInMillis(wall);
        boolean today = then.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
                && then.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR);
        return today ? clock(wall) : String.format(Locale.ROOT, "%d/%d %s", then.get(java.util.Calendar.DAY_OF_MONTH),
                then.get(java.util.Calendar.MONTH) + 1, clock(wall));
    }

    /** "41% (20.1 kWh)", or kWh alone without a capacity. */
    // Why the factor's wider range applies: what agreed with the routes (BydCalibration.Status.wideBy); "" when it does not.
    private static String wideText(String by, AppLanguage.Language language) {
        if (by == null) return "";
        switch (by) {
            case "speed_bands":
                return language.choose(" · wider range (routes and speed records agree)",
                        " · ขยายช่วงแล้ว (เส้นทางกับช่วงความเร็วตรงกัน)",
                        " · rango más amplio (rutas y registros de velocidad coinciden)");
            case "trip_log":
                return language.choose(" · wider range (routes and BYD's trip log agree)",
                        " · ขยายช่วงแล้ว (เส้นทางกับบันทึกทริปของ BYD ตรงกัน)",
                        " · rango más amplio (rutas y registro de viajes de BYD coinciden)");
            default:
                // BydCalibration.WIDE_ALONE_WH: no speed records or trip log to compare, enough routes alone.
                String kwh = String.format(Locale.ROOT, "%.0f", BydCalibration.WIDE_ALONE_WH / 1000);
                return language.choose(" · wider range (" + kwh + NBSP + "kWh of routes)",
                        " · ขยายช่วงแล้ว (เส้นทางรวม " + kwh + NBSP + "kWh)",
                        " · rango más amplio (" + kwh + NBSP + "kWh de rutas)");
        }
    }

    private static String energyText(int wattHours, int capacityWh) {
        if (wattHours == Integer.MIN_VALUE) return "–";
        String kwh = String.format(Locale.ROOT, "%.1f" + NBSP + "kWh", wattHours / 1000.0);
        return capacityWh > 0 ? String.format(Locale.ROOT, "%.0f%% (%s)", Math.floor(wattHours * 100.0 / capacityWh), kwh) : kwh;
    }

    private static String ago(long millis, AppLanguage.Language language) {
        long seconds = Math.max(0, millis / 1000);
        if (seconds < 120) return language.choose(seconds + " s ago", seconds + " วินาทีก่อน", "hace " + seconds + " s");
        return language.choose(seconds / 60 + " min ago", seconds / 60 + " นาทีก่อน", "hace " + seconds / 60 + " min");
    }

    private static String number(double value) {
        return Double.isNaN(value) ? "–" : String.format(Locale.ROOT, "%.1f", value);
    }

    // BydVehicleModel keeps the phone's English states.
    private static String learningText(String state, AppLanguage.Language language) {
        if (language == AppLanguage.Language.ENGLISH || state == null) return state;
        switch (state) {
            case "Waiting for trip data": return language.choose("", "รอข้อมูลการขับ", "Esperando datos de viaje");
            case "Waiting for the car's distance unit": return language.choose("", "รอหน่วยระยะทางจากรถ",
                    "Esperando la unidad de distancia del coche");
            case "Waiting for continuous data": return language.choose("", "รอข้อมูลต่อเนื่อง (หยุดระหว่างชาร์จหรือเมื่อข้อมูลขาด)",
                    "Esperando datos continuos (se detiene al cargar o si faltan datos)");
            case "Waiting for a new trip segment": return language.choose("", "รอเริ่มช่วงการขับใหม่",
                    "Esperando un nuevo tramo de viaje");
            case "Kept current value, waiting for more data": return language.choose("", "คงค่าเดิม รอข้อมูลเพิ่ม",
                    "Se mantiene el valor actual; esperando más datos");
            case "Updated from measured energy and distance": return language.choose("", "อัปเดตจากพลังงานและระยะทางที่วัดได้",
                    "Actualizado con energía y distancia medidas");
            case "Started from the car's average; learning from trips": return language.choose("",
                    "ตั้งต้นจากค่าเฉลี่ยของรถ กำลังเรียนรู้จากการขับ", "Empezó con la media del coche; aprendiendo de los trayectos");
            default: return state;
        }
    }

    private static void confirmResetLearning(Activity activity, Runnable done) {
        AppLanguage.Language language = UiDensityPatch.language(activity);
        boolean comparison = energyFile != null;
        new M3.Builder(activity)
                .setDestructive()
                .setTitle(comparison ? language.choose("Reset the measured values?", "ล้างค่าที่วัดได้?", "¿Restablecer los valores medidos?")
                        : language.choose("Reset learning?", "ล้างค่าที่เรียนรู้?", "¿Restablecer el aprendizaje?"))
                .setMessage(comparison
                        ? language.choose("Everything measured on this car (consumption, A/C and electronics, the factor) starts again."
                        + " The usable capacity is not affected.",
                        "ค่าที่วัดจากรถคันนี้ทั้งหมด (อัตรากินไฟ แอร์และอุปกรณ์ ตัวคูณ) จะเริ่มวัดใหม่ ความจุที่ใช้ได้ไม่เปลี่ยน",
                        "Todo lo medido en este coche (consumo, A/A y electrónica, el factor) vuelve a empezar."
                        + " La capacidad utilizable no cambia.")
                        : language.choose("The learned consumption starts again from the car's average, and so does the factor from Maps' forecasts."
                        + " The usable capacity is not affected. Maps gets the new value with the next battery reading.",
                        "อัตรากินไฟที่เรียนรู้จะเริ่มใหม่จากค่าเฉลี่ยของรถ และตัวคูณที่เทียบกับ Maps ก็เริ่มใหม่ ความจุที่ใช้ได้ไม่เปลี่ยน"
                        + " Maps จะได้ค่าใหม่ในการอ่านแบตครั้งถัดไป",
                        "El consumo aprendido vuelve a empezar desde la media del coche, y el factor de las previsiones de Maps"
                        + " también. La capacidad utilizable no cambia. Maps recibe el nuevo valor en la próxima lectura de batería."))
                .setPositiveButton(language.choose("Reset", "ล้างค่า", "Restablecer"), (dialog, which) -> {
                    try {
                        BydVehicleModel.resetLearning();
                        BydSpeedBands.reset();
                        activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                                .putLong(KEY_RANGE_FROM, System.currentTimeMillis()).apply();
                        rangeData = null;
                        // Without BYD's table the fallback model's factor starts again with the next reading.
                        if (!comparison) fallbackResetPending = true;
                        BydCalibration calibrating = calibration;
                        if (calibrating != null) calibrating.reset();
                        else calibrationResetPending = true;
                    } catch (RuntimeException error) {
                        ReportLog.w(TAG, "learning reset failed", error);
                    }
                    done.run();
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }

    // Maps builds its EV features at its start, so a new charging stops choice restarts the app. Cancel changes nothing.
    private static void confirmChargingStops(Activity activity, boolean add) {
        AppLanguage.Language language = UiDensityPatch.language(activity);
        new M3.Builder(activity)
                .setTitle(add ? language.choose("Let Maps add charging stops?", "ให้ Maps เพิ่มจุดชาร์จเอง?",
                                "¿Dejar que Maps añada paradas de carga?")
                        : language.choose("Stop Maps from adding charging stops?", "ไม่ให้ Maps เพิ่มจุดชาร์จเอง?",
                        "¿Impedir que Maps añada paradas de carga?"))
                .setMessage(language.choose("Maps restarts. Active navigation stops.",
                        "Maps จะเริ่มใหม่ การนำทางที่กำลังทำงานจะหยุด", "Maps se reinicia. La navegación activa se detiene."))
                .setPositiveButton(language.choose("Change and restart", "เปลี่ยนและเริ่มใหม่", "Cambiar y reiniciar"), (dialog, which) -> {
                    if (ChargingStops.choose(activity, add)) Utils.restartApp(activity);
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    // Maps reads the vehicle type and creates its listeners at start, so the app restarts. The battery
    // dialog stays open behind this one, so Cancel returns to it unchanged.
    private static void confirmRestart(Activity activity, boolean enable) {
        AppLanguage.Language language = UiDensityPatch.language(activity);
        boolean hybrid = BydHybrid.on() || knownHybrid(activity);
        new M3.Builder(activity)
                .setTitle(hybrid ? enable ? language.choose("Show the battery and fuel level?", "แสดงระดับแบตและน้ำมัน?",
                                "¿Mostrar el nivel de batería y combustible?")
                        : language.choose("Stop showing the battery and fuel level?", "เลิกแสดงระดับแบตและน้ำมัน?",
                        "¿Dejar de mostrar el nivel de batería y combustible?")
                        : enable ? language.choose("Use the car's battery in Maps?", "เปิดใช้แบตเตอรี่รถใน Maps?",
                        "¿Usar la batería del coche en Maps?")
                        : language.choose("Stop using the car's battery in Maps?", "เลิกใช้แบตเตอรี่รถใน Maps?",
                        "¿Dejar de usar la batería del coche en Maps?"))
                .setMessage(language.choose("Maps restarts. Active navigation stops."
                                + (enable || hybrid ? "" : " Maps will no longer know the car's battery level."),
                        "Maps จะเริ่มใหม่ การนำทางที่กำลังทำงานจะหยุด"
                                + (enable || hybrid ? "" : " หลังจากนี้ Maps จะไม่รู้ระดับแบตของรถ"),
                        "Maps se reinicia. La navegación activa se detiene."
                                + (enable || hybrid ? "" : " Maps ya no conocerá el nivel de batería del coche.")))
                .setPositiveButton(enable ? language.choose("Turn on and restart", "เปิดและเริ่มใหม่", "Activar y reiniciar")
                        : language.choose("Turn off and restart", "ปิดและเริ่มใหม่", "Desactivar y reiniciar"), (dialog, which) -> {
                    // Off before a hybrid-size battery was stored: on again must show the levels, not feed Maps.
                    if (!enable && BydHybrid.on() && smallBatteryWh > 0 && BydHybrid.stored(activity).isEmpty()) {
                        BydHybrid.store(activity, BydHybrid.sizeVerdict(smallBatteryWh), "turned off by the owner");
                    }
                    SharedPreferences.Editor edit = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit();
                    // A hybrid goes back to the default: "on" as the owner's choice would feed Maps a hybrid-size battery.
                    if (enable && hybrid && defaultOn(activity)) edit.remove(KEY_ENABLED);
                    else edit.putBoolean(KEY_ENABLED, enable);
                    // commit, not apply: the process exits right after.
                    boolean saved = edit.commit();
                    ReportLog.i(TAG, "BYD battery " + (enable ? "on" : "off") + " (saved " + saved + "), restarting");
                    Utils.restartApp(activity);
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    /**
     * The stored choice; without one, on for the default-on models (the tested Dolphin and the models
     * reported working) with the BYD SDK and off on other BYD models, which are untested.
     */
    private static boolean isEnabled(Context context) {
        boolean byDefault = isByd() && defaultOn(context);
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, byDefault);
        } catch (RuntimeException exception) {
            ReportLog.w(TAG, "Could not read the BYD battery choice", exception);
            return byDefault;
        }
    }

    private static boolean hasBydSdk() {
        try {
            Class.forName(BYD_SDK_CLASS);
            return true;
        } catch (Throwable error) {
            return false;
        }
    }

    public static boolean isByd() {
        return startsByd(Build.MANUFACTURER) || startsByd(Build.BRAND) || startsByd(Build.MODEL);
    }

    /** For the speed and battery on the map: the dashboard's whole percent while BYD battery runs with a fresh reading, else -1. */
    static int shownPercent() {
        int hybrid = BydHybrid.percent();
        if (hybrid >= 0) return hybrid;
        double soc = lastSoc;
        long at = lastSampleAt;
        if (!active || at == 0 || Double.isNaN(soc) || SystemClock.elapsedRealtime() - at > FRESH_MS) return -1;
        return (int) Math.round(soc);
    }

    /** For the same: a hybrid's fuel level, whole percent, -1 without a fresh one and on every other car. */
    static int shownFuel() {
        return BydHybrid.fuel();
    }

    /** Whether BYD battery runs and reads the TS car adapter (DiLink 5), which then keeps the adapter connected. */
    static boolean usesTsAdapter() {
        BydBatterySource source = reader;
        return active && source instanceof TsEnergyReader && source.ready();
    }

    /** Whether BYD battery runs with the BYD SDK's reader, which reads the display speed ({@link #speedKmh}). */
    static boolean readsBydSpeed() {
        return reads() && reader instanceof BydEnergyReader;
    }

    /** For the speed on the map: the car's display speed, km/h, one BYD SDK call on the caller's thread; NaN when unknown. */
    static double speedKmh() {
        BydBatterySource source = reader;
        return source instanceof BydEnergyReader ? ((BydEnergyReader) source).speedKmh() : Double.NaN;
    }

    private static boolean startsByd(String value) {
        return value != null && value.regionMatches(true, 0, "BYD", 0, 3);
    }

    /**
     * A BYD with the BYD SDK or the TS car adapter where the battery is off by default: with the BYD SDK the models
     * outside {@link #DEFAULT_ON_MODEL_IDS}; with the TS car adapter alone (DiLink 5) every model.
     */
    private static boolean untestedByd(Context context) {
        return isByd() && (hasBydSdk() || hasTsAdapter()) && !defaultOn(context);
    }

    private static boolean hasTsAdapter() {
        try {
            Class.forName(TsEnergyReader.ADAPTER_CLASS);
            return true;
        } catch (Throwable error) {
            return false;
        }
    }

    /** DiLink 5 as on the Sealion 7: a BYD with the TS car adapter and without the BYD SDK. */
    static boolean tsAdapterCar() {
        return isByd() && !hasBydSdk() && hasTsAdapter();
    }

    /**
     * The Dolphin, the only model tested on the car: its motor power and charging rate, with the Dolphin's own BYD
     * table. The texts say "tested" from {@link #modelSupport}, which also needs the BYD SDK.
     */
    private static boolean testedModel(Context context) {
        return modelId(context) == DOLPHIN_MODEL_ID;
    }

    /**
     * Whether BYD battery starts on without a stored choice, with the BYD SDK (the DiLink 3 platform it was tested and
     * reported on): a model in {@link #DEFAULT_ON_MODEL_IDS}, a hybrid (its levels only), or another one with
     * DiCarServer's tables and no mismatch verdict ({@link #checkMismatch}). Wider than {@link #testedModel}, never used
     * for it.
     */
    private static boolean defaultOn(Context context) {
        if (!hasBydSdk() || denied(context)) return false;
        return defaultOnModel(modelId(context)) || !BydHybrid.stored(context).isEmpty()
                || hasEnergyTables(context) && !mismatch(context);
    }

    /**
     * BYD's DiCarServer is installed and holds at least one of the energy tables BYD battery reads
     * ({@link BydVehicleEnergyFile#TABLES}); checked once per process. DiCarServer without them would run on the
     * fallback model, whose demo-car values no check here can turn off.
     */
    private static boolean hasEnergyTables(Context context) {
        Boolean known = energyTables;
        if (known != null) return known;
        boolean found = false;
        String detail;
        try {
            AssetManager assets = context.createPackageContext(DICAR_PACKAGE, 0).getAssets();
            List<String> names = new ArrayList<>();
            for (String[] group : BydVehicleEnergyFile.TABLES) for (String table : group) names.add(table + ".bin");
            detail = "none of " + names;
            for (String name : names) {
                try (InputStream in = assets.open(name)) {
                    found = true;
                    detail = name;
                    break;
                } catch (IOException missing) {
                    // The next table.
                }
            }
        } catch (Throwable error) {
            detail = BydEnergyReader.describe(error);
        }
        energyTables = found;
        ReportLog.i(TAG, "BYD energy tables in " + DICAR_PACKAGE + ": " + (found ? "found (" + detail + ")" : "not found (" + detail + ")"));
        return found;
    }

    private static boolean defaultOnModel(int id) {
        for (int known : DEFAULT_ON_MODEL_IDS) if (known == id) return true;
        return false;
    }

    /**
     * For the log, the report and the texts: "tested" (the Dolphin), "reported" (on by default from owners' reports)
     * or "untested". Both were on DiLink 3, so without the BYD SDK (the TS car adapter of DiLink 5) every model is untested.
     */
    private static String modelSupport(int id) {
        if (!hasBydSdk()) return "untested";
        return id == DOLPHIN_MODEL_ID ? "tested" : defaultOnModel(id) ? "reported" : "untested";
    }

    /**
     * The car's BYD model id, read once: the system property, else BYD's car settings provider (both
     * 186 on the Dolphin). MODEL_UNKNOWN when neither can be read; the car then counts as untested.
     */
    private static int modelId(Context context) {
        int id = bydModelId;
        if (id != MODEL_NOT_READ) return id;
        String source = "property";
        id = parseModelId(systemProperty(MODEL_PROPERTY));
        if (id == MODEL_UNKNOWN && context != null) {
            source = "car settings";
            id = carSettingsModelId(context);
        }
        bydModelSource = id == MODEL_UNKNOWN ? "unreadable" : source.equals("property") ? "property" : "car_settings";
        bydModelId = id;
        String support = modelSupport(id);
        ReportLog.i(TAG, id == MODEL_UNKNOWN ? "BYD model id unknown, untested"
                : "BYD model id " + id + " (" + source + ")" + ("tested".equals(support) ? ", the tested Dolphin"
                : "reported".equals(support) ? ", reported working, on by default"
                : defaultOnModel(id) ? ", untested without the BYD SDK" : ", untested"));
        return id;
    }

    private static String systemProperty(String name) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, name);
        } catch (Throwable error) {
            ReportLog.w(TAG, "Could not read " + name + ": " + BydEnergyReader.describe(error));
            return null;
        }
    }

    /** The head unit's ro.vehicle.type (the Sealion 7's is Di5.0_DXF_W), or null when unreadable or empty. No log line. */
    static String vehicleType() {
        return quietProperty(VEHICLE_TYPE_PROPERTY);
    }

    // Without a log line, for the crash handler. Null when unreadable or empty.
    private static String quietProperty(String name) {
        try {
            String value = (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, name);
            return value == null || value.isEmpty() ? null : value;
        } catch (Throwable error) {
            return null;
        }
    }

    /**
     * For crash files, from any process and the crashing thread: the BYD model id (the property, never
     * BYD's provider), the firmware and the vehicle type. Build.MODEL names only the DiLink platform.
     */
    static String describeCar() {
        try {
            if (!isByd()) return "not a BYD";
            int id = bydModelId != MODEL_NOT_READ ? bydModelId : parseModelId(quietProperty(MODEL_PROPERTY));
            String firmware = quietProperty(FIRMWARE_PROPERTY), type = quietProperty(VEHICLE_TYPE_PROPERTY);
            String support = modelSupport(id);
            return "BYD, model id " + (id == MODEL_UNKNOWN ? "unknown" : Integer.toString(id))
                    + ("tested".equals(support) ? " (the tested Dolphin)" : "reported".equals(support) ? " (reported working)" : " (untested)")
                    + ", firmware " + (firmware != null ? firmware : "unknown")
                    + ", vehicle type " + (type != null ? type : "unknown");
        } catch (RuntimeException error) {
            return "unknown";
        }
    }

    private static int carSettingsModelId(Context context) {
        try (Cursor cursor = context.getContentResolver().query(CAR_SETTINGS, null, null, null, null)) {
            if (cursor == null) return MODEL_UNKNOWN;
            int key = cursor.getColumnIndex("key"), value = cursor.getColumnIndex("value");
            if (key < 0 || value < 0) return MODEL_UNKNOWN;
            while (cursor.moveToNext()) {
                if (CAR_SETTINGS_MODEL_KEY.equals(cursor.getString(key))) return parseModelId(cursor.getString(value));
            }
        } catch (Throwable error) {
            ReportLog.w(TAG, "Could not read BYD's car settings: " + BydEnergyReader.describe(error));
        }
        return MODEL_UNKNOWN;
    }

    private static int parseModelId(String value) {
        if (value == null) return MODEL_UNKNOWN;
        try {
            int id = Integer.parseInt(value.trim());
            return id > 0 ? id : MODEL_UNKNOWN;
        } catch (NumberFormatException error) {
            return MODEL_UNKNOWN;
        }
    }

    /** The stored mismatch verdict as it is now (mismatch() keeps the one this process started with). */
    private static boolean storedMismatch(Context context) {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_MISMATCH, false);
        } catch (RuntimeException error) {
            return false;
        }
    }

    /** The stored mismatch verdict's numbers ("speed_bands ×2.31"), for the notice. */
    private static String mismatchText(Context context) {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_MISMATCH_TEXT, "");
        } catch (RuntimeException error) {
            return "";
        }
    }

    /** The verdict for the notice: "speed records ×2.31 the table" ("ช่วงความเร็ว ×2.31 ของตาราง"). */
    private static String mismatchShown(Context context, AppLanguage.Language language) {
        String text = mismatchText(context);
        int at = text.indexOf(' ');
        if (at < 0) return text;
        String source = text.substring(0, at), value = text.substring(at + 1);
        boolean log = source.equals("trip_log");
        return language.choose((log ? "BYD's trip log " : "speed records ") + value + " the table",
                (log ? "บันทึกทริปของ BYD " : "ช่วงความเร็ว ") + value + " ของตาราง",
                (log ? "El registro de viajes de BYD marca " : "Los registros de velocidad marcan ") + value
                        + " frente a la tabla");
    }

    /** "รหัสรุ่น 123" for the untested notices, or that the id could not be read. */
    private static String modelText(Context context, AppLanguage.Language language) {
        int id = modelId(context);
        if (id == MODEL_UNKNOWN) return language.choose("model id unreadable", "อ่านรหัสรุ่นไม่ได้",
                "no se pudo leer el id de modelo");
        return language.choose("model id ", "รหัสรุ่น ", "id de modelo ") + id;
    }

    // Problem report (ReportBuilder): the state as it is, without reading the car again.

    /** The car's BYD model, or null on a car that is not a BYD, whose model id is then never read. */
    static JSONObject reportByd(Context context) throws JSONException {
        if (!isByd()) return null;
        int id = modelId(context);
        String vehicleType = systemProperty(VEHICLE_TYPE_PROPERTY);
        String firmware = quietProperty(FIRMWARE_PROPERTY);
        return new JSONObject()
                .put("is_byd", true)
                .put("sdk_present", hasBydSdk())
                .put("ts_adapter_present", hasTsAdapter())
                .put("model_id", id == MODEL_UNKNOWN ? JSONObject.NULL : id)
                .put("model_id_source", bydModelSource)
                .put("tested_model", id == DOLPHIN_MODEL_ID)
                .put("model_support", modelSupport(id))
                .put("vehicle_type", vehicleType == null || vehicleType.isEmpty() ? JSONObject.NULL : vehicleType)
                .put("firmware", firmware != null ? firmware : JSONObject.NULL);
    }

    /**
     * The battery health and temperatures as read (raw) and as shown; null before the reader started (it starts
     * with the BYD SDK's battery reader, so never on DiLink 5).
     */
    private static Object healthReport(long now) throws JSONException {
        String status = healthStatus;
        if (status == null) return JSONObject.NULL;
        int raw = sampleHealthRaw, soh = BydBatteryHealth.healthPercent(raw);
        long healthAt = healthReadAt, temperatureAt = temperatureReadAt;
        BydBatteryHealth.Raw temperatures = sampleTemperatures;
        JSONObject json = new JSONObject()
                .put("status", status)
                .put("soh_raw", healthAt != 0 && raw != BydBatteryHealth.UNAVAILABLE ? raw : JSONObject.NULL)
                .put("soh_percent", soh != BydBatteryHealth.UNAVAILABLE ? soh : JSONObject.NULL)
                .put("soh_read_age_s", healthAt != 0 ? (now - healthAt) / 1000 : JSONObject.NULL)
                .put("temp_read_age_s", temperatureAt != 0 ? (now - temperatureAt) / 1000 : JSONObject.NULL);
        if (temperatures == null) return json.put("temp_raw", JSONObject.NULL).put("temp_c", JSONObject.NULL);
        return json.put("temp_raw", new JSONObject()
                        .put("average", rawOrNull(temperatures.average))
                        .put("highest", rawOrNull(temperatures.highest))
                        .put("lowest", rawOrNull(temperatures.lowest)))
                .put("temp_c", new JSONObject()
                        .put("average", rawOrNull(BydBatteryHealth.celsius(temperatures.average)))
                        .put("highest", rawOrNull(BydBatteryHealth.celsius(temperatures.highest)))
                        .put("lowest", rawOrNull(BydBatteryHealth.celsius(temperatures.lowest))));
    }

    private static Object rawOrNull(int value) {
        return value == BydBatteryHealth.UNAVAILABLE ? JSONObject.NULL : value;
    }

    /** BYD battery's choice and its last reading; null fields when it is off or has not read yet. */
    static JSONObject reportBattery(Context context) throws JSONException {
        boolean stored;
        try {
            stored = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).contains(KEY_ENABLED);
        } catch (RuntimeException error) {
            stored = false;
        }
        long now = SystemClock.elapsedRealtime(), sampledAt = lastSampleAt, readAt = lastMapsReadAt;
        boolean on = active, sampled = on && sampledAt != 0;
        BydVehicleEnergyFile file = on ? energyFile : null;
        boolean dolphin = file != null && sendsDolphinPower(file);
        DcSent dc = on ? dcSent : null;
        BydBatterySource source = on ? reader : null;
        JSONObject tsRaw = source instanceof TsEnergyReader ? ((TsEnergyReader) source).reportRaw() : null;
        int outsideC = sampleOutsideC;
        double learned = Double.NaN;
        if (on) {
            try {
                learned = BydVehicleModel.status().consumption;
            } catch (RuntimeException ignored) {
                // Not initialized.
            }
        }
        return new JSONObject()
                .put("enabled", isEnabled(context))
                .put("enabled_source", stored ? "stored" : "default")
                .put("active", on)
                .put("source", source == null ? JSONObject.NULL : source instanceof TsEnergyReader ? "ts_car_adapter" : "byd_sdk")
                .put("ts_raw", tsRaw != null ? tsRaw : JSONObject.NULL)
                .put("soc", sampled ? sampleSoc : JSONObject.NULL)
                .put("energy_wh", sampled ? sampleEnergyWh : JSONObject.NULL)
                .put("capacity_wh", sampled ? sampleCapacityWh : JSONObject.NULL)
                .put("measured_capacity_wh", on ? measuredCapacityWh() : JSONObject.NULL)
                .put("model_source", !on || !energyFileChecked ? "none" : file != null ? "byd_file" : "fallback")
                .put("table", file != null ? file.table() : JSONObject.NULL)
                .put("table_road_units", file != null ? file.roadUnits() : JSONObject.NULL)
                // A copy: the report's redaction rewrites strings in place.
                .put("table_choice", on && tableChoice != null ? new JSONObject(tableChoice.toString()) : JSONObject.NULL)
                .put("dc_curve", file != null ? file.dcCurveSource() : JSONObject.NULL)
                .put("curves_to_full", file != null ? file.curvesToFullText() : JSONObject.NULL)
                .put("table_losses", file != null ? (file.lossesReordered ? "reordered" : "as_stored") : JSONObject.NULL)
                .put("mass_kg", file != null ? massKg(file) : JSONObject.NULL)
                .put("load_kg", on ? loadKg : JSONObject.NULL)
                .put("peak_motor_power_w", dolphin ? PEAK_MOTOR_POWER_W : JSONObject.NULL)
                .put("max_charging_rate_w", dc != null ? dc.plan.peakW : dolphin ? MAX_CHARGING_RATE_W : JSONObject.NULL)
                .put("outside_c", sampled && outsideC != BydOutsideTemperature.UNAVAILABLE ? outsideC : JSONObject.NULL)
                .put("health", on ? healthReport(now) : JSONObject.NULL)
                .put("last_reading_age_s", sampled ? (now - sampledAt) / 1000 : JSONObject.NULL)
                .put("last_maps_read_age_s", on && readAt != 0 ? (now - readAt) / 1000 : JSONObject.NULL)
                .put("learned_kwh_100km", Double.isNaN(learned) ? JSONObject.NULL : learned)
                .put("learner", on ? learnerReport() : JSONObject.NULL)
                .put("speed_bands", on ? speedBandsReport() : JSONObject.NULL)
                .put("arrival", ArrivalBattery.report(context))
                .put("charging_stops", ChargingStops.report(context))
                .put("dc_charging", on ? BydDcCharging.report(dc == null ? null : new JSONObject()
                        .put("source", dc.plan.source).put("peak_w", dc.plan.peakW).put("shape", dc.shape.toString())
                        .put("curves", dc.curves.size()), dcNone) : JSONObject.NULL)
                .put("phone", PhoneBattery.report(context))
                .put("forecasts", on ? forecastReport(now) : JSONObject.NULL)
                .put("route_update", on ? RouteUpdate.report() : JSONObject.NULL)
                .put("guided_drives", on ? guidedReport() : JSONObject.NULL)
                .put("drives", on ? drivesReport() : JSONObject.NULL)
                .put("calibration", on ? calibrationReport() : JSONObject.NULL)
                .put("fallback_calibration", on && energyFileChecked && file == null ? fallbackCalibrationReport() : JSONObject.NULL)
                .put("trip_log", on ? tripLogReport() : JSONObject.NULL)
                .put("display_curve", on ? BydDisplayCurve.status() : JSONObject.NULL)
                .put("arrival_band", on ? BydDisplayCurve.bandStatus() : JSONObject.NULL)
                .put("units", MapsUnits.report().put("car", carUnits != null ? carUnits.report() : JSONObject.NULL))
                .put("km_per_percent", on && sampled ? finiteOrNull(kmPerPercent(sampleSoc, sampleEnergyWh, BydVehicleModel.status()))
                        : JSONObject.NULL)
                .put("model_mismatch", mismatch(context) ? mismatchText(context) : JSONObject.NULL)
                // The stored verdict now (found or withdrawn while running), which decides the next start.
                .put("model_mismatch_stored", storedMismatch(context) ? mismatchText(context) : JSONObject.NULL)
                .put("model_check_text", mismatchText(context).isEmpty() ? JSONObject.NULL : mismatchText(context))
                .put("small_battery_wh", smallBatteryWh > 0 ? smallBatteryWh : JSONObject.NULL)
                // The battery and fuel level only, and the values the car gives for them.
                .put("hybrid", hasBydSdk() ? BydHybrid.report(context, reader) : JSONObject.NULL)
                // BYD SDK reads refused: the verdict this process started with, and whether this process saw them.
                .put("sdk_denied", denied(context) ? deniedText(context) : JSONObject.NULL)
                .put("sdk_denied_now", deniedNow)
                .put("energy_tables", energyTables != null ? energyTables : JSONObject.NULL)
                .put("drive_log", on ? BydDriveLog.status() : JSONObject.NULL)
                .put("standing", on ? BydStandingDrain.report() : JSONObject.NULL)
                .put("ts_offer", source instanceof TsEnergyReader ? ((TsEnergyReader) source).offer() : JSONObject.NULL)
                .put("signals", on && signalStatus != null ? new JSONObject().put("status", signalStatus)
                        .put("first", signalFirst != null ? keyValues(signalFirst) : JSONObject.NULL) : JSONObject.NULL);
    }

    /** The capacity measured at 50% SOC or more (used below 10% SOC), rounded to Wh; null before one or uninitialized. */
    private static Object measuredCapacityWh() {
        try {
            double measured = BydVehicleModel.status().measuredCapacity;
            return Double.isNaN(measured) ? JSONObject.NULL : (Object) Math.round(measured);
        } catch (RuntimeException notInitialized) {
            return JSONObject.NULL;
        }
    }

    /**
     * The learner (BydVehicleModel), which the dialog shows only with the fallback model: its state, the windows it
     * learned from, what it started from, and the last finished window. Null before it is initialized.
     */
    private static Object learnerReport() throws JSONException {
        BydVehicleModel.Status model;
        try {
            model = BydVehicleModel.status();
        } catch (RuntimeException notInitialized) {
            return JSONObject.NULL;
        }
        boolean window = !Double.isNaN(model.lastWindow);
        return new JSONObject()
                .put("learning", model.learning != null ? model.learning : JSONObject.NULL)
                .put("windows", model.windows)
                .put("seed_source", model.seedSource != null ? model.seedSource : JSONObject.NULL)
                .put("last_window_kwh_100km", finiteOrNull(model.lastWindow))
                .put("last_window_km", window ? (Object) (Math.round(model.lastWindowMetres / 100.0) / 10.0) : JSONObject.NULL)
                .put("last_window_accepted", window ? (Object) model.lastWindowAccepted : JSONObject.NULL)
                // The last 20 windows with their speed (odometer mean, GPS mean and RMS), accepted or not.
                .put("recent_windows", BydVehicleModel.recentWindows());
    }

    /**
     * Consumption per speed band against BYD's table (BydSpeedBands), which the dialog's table shows only in part:
     * per band the finished pools and their totals, the pools that failed the checks and the pool being filled; per
     * whole percent of SOC above 90% and at 90% and below, the count and the distance and energy of one percent.
     */
    private static JSONObject speedBandsReport() throws JSONException {
        String[] names = {"city", "mixed", "highway", "above_90"}, groups = {"above_90", "90_and_below"};
        JSONArray bands = new JSONArray(), levels = new JSONArray();
        BydSpeedBands.Status[] status = BydSpeedBands.status();
        for (int i = 0; i < status.length && i < names.length; i++) {
            BydSpeedBands.Status band = status[i];
            bands.put(new JSONObject()
                    .put("band", names[i])
                    .put("pools", band.pools)
                    .put("rejected", band.rejected)
                    .put("total_km", Math.round(band.totalKm * 10) / 10.0)
                    .put("measured_kwh_100km", finiteOrNull(band.measured))
                    .put("predicted_kwh_100km", finiteOrNull(band.predicted))
                    .put("pool_km", Math.round(band.poolKm * 10) / 10.0));
        }
        BydSpeedBands.LevelStatus[] percents = BydSpeedBands.levelStatus();
        for (int i = 0; i < percents.length && i < groups.length; i++) {
            levels.put(new JSONObject()
                    .put("group", groups[i])
                    .put("count", percents[i].count)
                    .put("km_per_percent", finiteOrNull(percents[i].kmPerPercent))
                    .put("kwh_per_percent", finiteOrNull(percents[i].kwhPerPercent)));
        }
        return new JSONObject().put("bands", bands).put("soc_levels", levels);
    }

    /** The adjusted model: what Maps got last, and the values measured on this car. */
    private static JSONObject calibrationReport() throws JSONException {
        JSONObject out = new JSONObject().put("model_now", energyModel == null ? "none" : energyFile == null ? MODEL_FALLBACK
                : adjustedSent ? MODEL_ADJUSTED : MODEL_TABLE)
                .put("sent_factor", adjustedSent ? (Object) sentFactor : JSONObject.NULL)
                .put("sent_aux_w", adjustedSent ? (Object) sentAuxW : JSONObject.NULL);
        BydCalibration c = calibration;
        if (c == null) return out.put("status", "not_started");
        BydCalibration.Status s = c.status();
        JSONArray knots = new JSONArray(), aux = new JSONArray(), minutes = new JSONArray(), learned = new JSONArray(),
                measured = new JSONArray();
        for (int i = 0; i < s.auxW.length; i++) {
            knots.put(BydModelParts.AUX_KNOTS_C[i]);
            aux.put(Math.round(s.auxW[i]));
            minutes.put(Math.round(s.auxMinutes[i] * 10) / 10.0);
            learned.put(s.auxLearned[i]);
            // As measured, also a mean above the plausible limit, which is not used (aux_learned false).
            measured.put(Double.isNaN(s.auxMeasuredW[i]) || Double.isInfinite(s.auxMeasuredW[i]) ? JSONObject.NULL
                    : (Object) Math.round(s.auxMeasuredW[i]));
        }
        return out.put("status", "on")
                .put("pack_factor", finiteOrNull(s.packFactor))
                .put("pack_wh", Math.round(s.packWh))
                .put("aux_knots_c", knots).put("aux_w", aux).put("aux_minutes", minutes).put("aux_learned", learned)
                .put("aux_measured_w", measured).put("aux_plausible_max_w", Math.round(BydCalibration.PLAUSIBLE_AUX_W))
                .put("aux_off_w", finiteOrNull(s.auxOffW)).put("aux_off_minutes", Math.round(s.auxOffMinutes * 10) / 10.0)
                .put("aux_off_measured_w", finiteOrNull(s.auxOffMeasuredW))
                .put("factor", s.factor)
                .put("factor_raw", finiteOrNull(s.factorRaw))
                .put("maps_traction_wh", Math.round(s.tractionWh))
                .put("km", Math.round(s.km * 10) / 10.0)
                .put("routes", s.routes)
                .put("last_route_ratio", finiteOrNull(s.lastRouteRatio))
                .put("route_active", s.route)
                .put("safe_margin", BydCalibration.SAFE_MARGIN)
                .put("route_start_factor", finiteOrNull(s.routeStartFactor))
                .put("trip_factor", finiteOrNull(s.tripFactor))
                .put("trip_km", finiteOrNull(s.tripKm))
                .put("trip_maps", s.tripMaps)
                .put("route_speed_kmh", finiteOrNull(s.routeSpeedKmh))
                .put("route_wh_km", finiteOrNull(s.routeWhKm))
                .put("route_speed_factor", finiteOrNull(s.routeSpeedFactor))
                .put("speed_start", s.speedStart)
                .put("speed_relation", new JSONObject()
                        .put("routes", s.relationRoutes)
                        .put("slope", finiteOrNull(s.relationSlope))
                        .put("mean_wh_km", finiteOrNull(s.relationMeanWhKm))
                        .put("own_wh_km", finiteOrNull(s.relationOwnWhKm))
                        .put("factor_15_below_mean", finiteOrNull(s.relationAtLow))
                        .put("factor_at_mean", finiteOrNull(s.relationAtMean))
                        .put("factor_15_above_mean", finiteOrNull(s.relationAtHigh)))
                .put("seeded", s.seeded)
                .put("factor_center", s.center)
                .put("trip_log_ratio", finiteOrNull(s.tripLogRatio))
                .put("speed_ratio", finiteOrNull(s.speedRatio))
                .put("factor_wide", s.wide)
                .put("factor_wide_by", s.wideBy != null ? s.wideBy : JSONObject.NULL)
                .put("factor_learning", s.learning);
    }

    /** The fallback model's calibration (cars without BYD's table): the curve, the factor sent and what it learned. */
    private static JSONObject fallbackCalibrationReport() throws JSONException {
        BydCalibration c = fallbackCalibration;
        BydVehicleModel.Curve curve = fallbackCurve;
        JSONObject out = new JSONObject().put("adjusted", fallbackAdjusted)
                .put("sent_factor", fallbackAdjusted ? (Object) fallbackFactor : JSONObject.NULL);
        if (c == null || curve == null) return out.put("status", "not_started");
        BydCalibration.Status s = c.status();
        return out.put("status", "on")
                .put("curve", new JSONObject().put("kwh_100km", Math.round(curve.consumption * 100) / 100.0)
                        .put("a", Math.round(curve.a * 10000.0) / 10000.0).put("b", Math.round(curve.b * 10000.0) / 10000.0)
                        .put("c", Math.round(curve.c * 10000.0) / 10000.0))
                .put("curve_kept", s.routes > 0 || s.tractionWh > 0)
                .put("factor", s.factor)
                .put("factor_raw", finiteOrNull(s.factorRaw))
                .put("maps_traction_wh", Math.round(s.tractionWh))
                .put("km", Math.round(s.km * 10) / 10.0)
                .put("routes", s.routes)
                .put("last_route_ratio", finiteOrNull(s.lastRouteRatio))
                .put("route_active", s.route)
                .put("route_start_factor", finiteOrNull(s.routeStartFactor))
                .put("trip_factor", finiteOrNull(s.tripFactor))
                .put("trip_km", finiteOrNull(s.tripKm))
                .put("trip_maps", s.tripMaps)
                .put("route_speed_kmh", finiteOrNull(s.routeSpeedKmh))
                .put("route_wh_km", finiteOrNull(s.routeWhKm))
                .put("route_speed_factor", finiteOrNull(s.routeSpeedFactor))
                .put("speed_start", s.speedStart)
                .put("speed_relation", new JSONObject()
                        .put("routes", s.relationRoutes)
                        .put("slope", finiteOrNull(s.relationSlope))
                        .put("mean_wh_km", finiteOrNull(s.relationMeanWhKm))
                        .put("own_wh_km", finiteOrNull(s.relationOwnWhKm))
                        .put("factor_15_below_mean", finiteOrNull(s.relationAtLow))
                        .put("factor_at_mean", finiteOrNull(s.relationAtMean))
                        .put("factor_15_above_mean", finiteOrNull(s.relationAtHigh)))
                .put("factor_wide", s.wide)
                .put("factor_wide_by", s.wideBy != null ? s.wideBy : JSONObject.NULL)
                .put("factor_learning", s.learning);
    }

    private static JSONObject tripLogReport() throws JSONException {
        BydTripLog.Summary s = tripLog;
        JSONObject out = new JSONObject().put("storage_permission", BydTripLogReader.permitted(context))
                .put("source", tripLogSource != null ? tripLogSource : JSONObject.NULL)
                .put("read_at", tripLogAt != 0 ? (Object) tripLogAt : JSONObject.NULL)
                .put("error", tripLogError != null ? tripLogError : JSONObject.NULL)
                .put("quiet_adb", tripLogQuiet != null ? tripLogQuiet : JSONObject.NULL);
        if (s == null) return out;
        return out.put("trips", s.trips).put("km", Math.round(s.km)).put("kwh", Math.round(s.kwh * 10) / 10.0)
                .put("kwh_100km", finiteOrNull(s.consumption())).put("used", s.used).put("used_km", Math.round(s.usedKm))
                .put("used_kwh", Math.round(s.usedKwh * 10) / 10.0).put("table_kwh", Math.round(s.tableKwh * 10) / 10.0)
                .put("ratio", finiteOrNull(s.ratio));
    }

    private static Object finiteOrNull(double value) {
        return Double.isNaN(value) || Double.isInfinite(value) ? JSONObject.NULL : (Object) (Math.round(value * 1000) / 1000.0);
    }

    /** "a=1|b=unavailable" as an object, so no report field holds the whole line. */
    private static JSONObject keyValues(String text) throws JSONException {
        JSONObject out = new JSONObject();
        for (String part : text.split("\\|")) {
            int at = part.indexOf('=');
            if (at > 0) out.put(part.substring(0, at), part.substring(at + 1));
        }
        return out;
    }

    private static JSONObject forecastReport(long now) throws JSONException {
        long at = lastForecastAt, chargingAt = lastChargingAt;
        String charging = lastChargingText;
        int chargingCapacity = lastChargingCapacityWh;
        return new JSONObject()
                .put("provider", forecastProvider != null ? forecastProvider : JSONObject.NULL)
                // Maps Car stood in for the missing provider (DiLink 5), so Maps builds forecasts there too.
                .put("stand_in", forecastStandIn)
                .put("count", forecastCount.get())
                .put("last", lastForecastText != null ? lastForecastText : JSONObject.NULL)
                .put("last_age_s", at != 0 ? (now - at) / 1000 : JSONObject.NULL)
                // The newest charging stops Maps planned (BydForecast.Forecast.chargingText) and the capacity then.
                .put("last_charging", charging != null ? charging : JSONObject.NULL)
                .put("last_charging_capacity_wh", charging != null && chargingCapacity >= 0 ? chargingCapacity : JSONObject.NULL)
                .put("last_charging_age_s", charging != null && chargingAt != 0 ? (now - chargingAt) / 1000 : JSONObject.NULL);
    }

    /** The last 20 drive summaries (no altitude profile), the drive in progress first when there is one. */
    private static JSONArray drivesReport() throws JSONException {
        JSONArray out = new JSONArray();
        BydDriveLog.Drive open = BydDriveLog.current();
        if (open != null) out.put(open.json());
        for (BydDriveLog.Drive drive : BydDriveLog.recent(20)) out.put(drive.json());
        return out;
    }

    private static Object energyOrNull(int wattHours) {
        return wattHours == BydForecast.NO_ENERGY ? JSONObject.NULL : wattHours;
    }

    /**
     * The last 10 guided trips: Maps' battery on arrival at the start, 2 min later and last, and the battery when guidance
     * ended; the route preview before each, the stops, restarts and charges.
     */
    private static JSONArray guidedReport() throws JSONException {
        JSONArray out = new JSONArray();
        for (BydForecast.Guided drive : guided.recent(10)) {
            out.put(new JSONObject()
                    .put("start", drive.startWall)
                    .put("end", drive.endWall > 0 ? drive.endWall : JSONObject.NULL)
                    .put("end_reason", drive.endReason)
                    .put("capacity_wh", drive.capacityWh >= 0 ? drive.capacityWh : JSONObject.NULL)
                    .put("start_wh", drive.startBatteryWh >= 0 ? drive.startBatteryWh : JSONObject.NULL)
                    .put("start_soc", Double.isNaN(drive.startSoc) ? JSONObject.NULL : drive.startSoc)
                    .put("first_arrival_wh", energyOrNull(drive.firstArrivalWh))
                    .put("first_arrival_shown_percent", drive.firstShownPercent >= 0 ? drive.firstShownPercent : JSONObject.NULL)
                    .put("first_distance_m", drive.firstDistanceM)
                    .put("first_time_s", drive.firstTimeS)
                    .put("first_stops", drive.firstStops)
                    .put("first_quality", drive.firstQuality)
                    .put("two_min_wall", drive.twoMinWall != 0 ? drive.twoMinWall : JSONObject.NULL)
                    .put("two_min_arrival_wh", drive.twoMinWall != 0 ? energyOrNull(drive.twoMinArrivalWh) : JSONObject.NULL)
                    .put("two_min_arrival_shown_percent", drive.twoMinWall != 0 && drive.twoMinShownPercent >= 0
                            ? drive.twoMinShownPercent : JSONObject.NULL)
                    .put("last_arrival_wh", energyOrNull(drive.lastArrivalWh))
                    .put("last_arrival_shown_percent", drive.lastShownPercent >= 0 ? drive.lastShownPercent : JSONObject.NULL)
                    .put("last_distance_m", drive.lastDistanceM)
                    .put("last_time_s", drive.lastTimeS)
                    .put("last_forecast_battery_wh", drive.lastForecastBatteryWh >= 0 ? drive.lastForecastBatteryWh : JSONObject.NULL)
                    .put("updates", drive.updates)
                    .put("min_arrival_wh", energyOrNull(drive.minArrivalWh))
                    .put("max_arrival_wh", energyOrNull(drive.maxArrivalWh))
                    .put("end_wh", drive.endBatteryWh >= 0 ? drive.endBatteryWh : JSONObject.NULL)
                    .put("end_soc", Double.isNaN(drive.endSoc) ? JSONObject.NULL : drive.endSoc)
                    .put("km", Double.isNaN(drive.km()) ? JSONObject.NULL : drive.km())
                    .put("error_wh", BydForecast.ARRIVED.equals(drive.endReason) && drive.errorWh() != BydForecast.NO_ENERGY
                            ? drive.errorWh() : JSONObject.NULL)
                    .put("stops_max", drive.maxStops)
                    .put("resumes", drive.resumes)
                    .put("charged", drive.charged)
                    .put("charge_stop", drive.chargeStop)
                    .put("paused", drive.pausedWall != 0)
                    .put("preview_wall", drive.previewWall != 0 ? drive.previewWall : JSONObject.NULL)
                    .put("preview_arrival_wh", drive.previewWall != 0 ? energyOrNull(drive.previewArrivalWh) : JSONObject.NULL)
                    .put("preview_shown_percent", drive.previewWall != 0 && drive.previewShownPercent >= 0
                            ? drive.previewShownPercent : JSONObject.NULL)
                    .put("preview_battery_wh", drive.previewWall != 0 && drive.previewBatteryWh >= 0
                            ? drive.previewBatteryWh : JSONObject.NULL)
                    .put("preview_distance_m", drive.previewWall != 0 ? drive.previewDistanceM : JSONObject.NULL));
        }
        return out;
    }
}
