/*
 * Avenger EV battery bridge for Google Maps 26.44.06.1006895251 (GPL-3.0).
 *
 * Runtime half of the "Avenger EV battery bridge" Morphe patch. The patch calls:
 *   - init(Context)              at the end of the Maps Application onCreate
 *   - onBatteryRepository(Object) at the end of the aytv (BatteryLevelRepository) constructor
 *   - onVemHolder(Object)         at the end of the azus(bzkm, cumz) constructor (current VEM holder)
 *   - pickVem(Object)             before each azus.e(ayse) call in pjd (vehicle profile -> VEM)
 *   - gateN(boolean)              at each "force true" point (VemZero mode, GATES.md points)
 *
 * The companion app sends it.jeep.avenger.EV_STATE broadcasts (see CONTRATTO.md). Each one:
 *   (a) if an energy model (VEM, serialized cbrq) is known, sets ayse("it.jeep.avenger", cbrq, null)
 *       into azus, so Maps' EV routing has a model even where Google sends no vehicle profile;
 *   (b) calls aytv.d(battery_wh): the "user set" battery level Maps then tracks down while driving.
 *
 * Obfuscated names below are pinned to 26.44.06; the patch checks at patch time that every one of
 * them exists with the expected signature, so another Maps version fails to patch instead of
 * failing at runtime. Reflection is used because the extension is compiled without Maps' classes.
 *
 * Pattern credits: the extension-plus-static-hook layout follows Morphe's patches template and the
 * BYD battery patch of fangkampanat/google-maps-automotive-patches (GPL-3.0).
 */
package it.jeep.avenger.maps;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@SuppressWarnings({"unused", "JavaReflectionMemberAccess"})
public final class EvBridge {
    public static final String TAG = "EvBridge";
    public static final String ACTION = "it.jeep.avenger.EV_STATE";
    public static final String PROVIDER = "it.jeep.avenger";

    // Pinned Maps 26.44.06 names (verified by the patch).
    static final String CLS_BATTERY_REPO = "aytv";   // BatteryLevelRepository impl
    static final String M_INHIBIT = "c";             // inhibitBatteryLevelClearing()
    static final String M_SET_WH = "d";              // setBatteryLevel(int wh) -> UserSet
    static final String CLS_VEM_HOLDER = "azus";     // current VEM holder (MutableStateFlow<ayse>)
    static final String M_SET_VEM = "e";             // e(ayse)
    static final String CLS_VEM_TS = "ayse";         // VehicleEnergyModelWithTimestamp(String, cbrq, bgrt)
    static final String CLS_VEM = "cbrq";            // VehicleEnergyModel (protobuf-lite)
    static final String CLS_STOPWATCH = "bgrt";
    static final String CLS_PROTO_BASE = "cnbu";     // GeneratedMessageLite
    static final String F_DEFAULT_INSTANCE = "a";    // cbrq.a = default instance

    private static final String PREFS = "avenger_ev_bridge";
    private static final String K_VEM = "vem_b64";
    private static final String K_WH = "battery_wh";
    private static final String K_WH_TIME = "battery_wh_time";
    private static final String K_WH_ANY = "battery_wh_any_age";
    private static volatile boolean restoredAnyAge;
    private static final int DEFAULT_CAPACITY_WH = 51000;
    private static final int MODEL_CAPACITY_WH = 50800;   // 100 % point of the embedded energy model (vem/build_vem.py)

    /** Our own release number: bump it for every APK handed out, and add a line to maps-ev/VERSIONI.md. */
    public static final String VERSION = "1.0";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** One background thread for disk, Base64, proto parsing and system services. */
    private static final java.util.concurrent.ExecutorService BG =
            java.util.concurrent.Executors.newSingleThreadExecutor(new java.util.concurrent.ThreadFactory() {
                @Override public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "avenger-bg");
                    t.setDaemon(true);
                    return t;
                }
            });

    /**
     * Same calls as android.util.Log, plus a copy of the last lines kept in memory for "Diagnostica": some
     * phones (Honor, Huawei) give an app no access to the system log, not even to its own lines.
     */
    private static final class Log {
        private static final java.util.ArrayDeque<String> RING = new java.util.ArrayDeque<>();
        private static final long T0 = System.currentTimeMillis();

        private static void keep(char level, String msg, Throwable t) {
            String line = String.format(java.util.Locale.US, "%7.1fs %c %s", (System.currentTimeMillis() - T0) / 1000.0, level, msg);
            if (t != null) {
                StringBuilder b = new StringBuilder(line).append(" | ").append(t);
                StackTraceElement[] st = t.getStackTrace();
                for (int i = 0; i < st.length && i < 6; i++) b.append(" < ").append(st[i]);
                if (t.getCause() != null) b.append(" | cause ").append(t.getCause());
                line = b.toString();
            }
            if (line.length() > 700) line = line.substring(0, 700);
            synchronized (RING) {
                RING.add(line);
                while (RING.size() > 400) RING.poll();
            }
        }

        static java.util.List<String> lines() {
            synchronized (RING) {
                return new java.util.ArrayList<>(RING);
            }
        }

        static int d(String tag, String msg) { keep('D', msg, null); return android.util.Log.d(tag, msg); }
        static int i(String tag, String msg) { keep('I', msg, null); return android.util.Log.i(tag, msg); }
        static int w(String tag, String msg) { keep('W', msg, null); return android.util.Log.w(tag, msg); }
        static int w(String tag, String msg, Throwable t) { keep('W', msg, t); return android.util.Log.w(tag, msg, t); }
        static int e(String tag, String msg) { keep('E', msg, null); return android.util.Log.e(tag, msg); }
        static int e(String tag, String msg, Throwable t) { keep('E', msg, t); return android.util.Log.e(tag, msg, t); }
    }

    private static volatile Context appContext;
    private static volatile boolean registered;
    private static volatile Object batteryRepo;   // aytv
    private static volatile Object vemHolder;     // azus
    private static volatile boolean inhibited;
    private static volatile byte[] vemBytes;
    private static volatile Object cbrq;          // parsed VEM (cbrq)
    private static volatile Object ownVem;        // ayse built from cbrq
    private static volatile int pendingWh = -1;
    private static volatile long lastIntentMs;
    private static final boolean[] gateLogged = new boolean[16];

    private EvBridge() {}

    // ---------------------------------------------------------------- patch-configurable values

    /** Replaced by the patch option "token" (const-string rewrite). */
    static String configuredToken() {
        return "__MAPS_EV_TOKEN_UNSET__";
    }

    /** True when the build was not given a token: every EV_STATE broadcast is then refused. */
    static boolean tokenUnset() {
        return configuredToken().startsWith("__MAPS_EV_TOKEN_");
    }

    /** Constant-time comparison with the configured token. */
    static boolean tokenOk(String token) {
        if (token == null || tokenUnset()) return false;
        return java.security.MessageDigest.isEqual(
                token.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                configuredToken().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    // ---------------------------------------------------------------- hooks

    /** Application.onCreate (every process; the receiver is registered in the main one only). */
    public static void init(Context context) {
        try {
            if (registered || context == null) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            String process = Build.VERSION.SDK_INT >= 28 ? Application.getProcessName() : null;
            if (process != null && !process.equals(app.getPackageName())) return;
            appContext = app;
            registered = true;
            // Only cheap calls on the main thread here: Application.onCreate also runs when Maps is started for
            // BOOT_COMPLETED, and prefs + Base64 + proto parsing + ShortcutManager there caused a 4 s ANR.
            final String ownPackage = app.getPackageName();
            IntentFilter filter = new IntentFilter(ACTION);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent intent) {
                    // Only explicit broadcasts addressed to this package (CONTRATTO.md), and only with the token.
                    if (intent == null || !ownPackage.equals(intent.getPackage())) {
                        Log.w(TAG, "EV_STATE ignored: not addressed to " + ownPackage);
                        return;
                    }
                    handle(intent);
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(receiver, filter, 0x2 /* Context.RECEIVER_EXPORTED */);
            } else {
                app.registerReceiver(receiver, filter);
            }
            phoneUi((Application) app);
            final Context bgApp = app;
            BG.execute(new Runnable() {
                @Override public void run() {
                    try {
                        bgApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE);   // loads the file off the main thread
                        loadStoredVem(bgApp);
                        addBatteryShortcut(bgApp);
                        Log.i(TAG, "ready in " + bgApp.getPackageName() + " (token " + (tokenUnset() ? "NOT SET" : "set") + ")");
                    } catch (Throwable t) {
                        Log.e(TAG, "background init failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "init failed", t);
        }
    }

    /** End of aytv.<init>. */
    public static void onBatteryRepository(Object repo) {
        batteryRepo = repo;
        Log.i(TAG, "battery repository captured");
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                int wh = pendingWh;
                if (wh < 0 && bcastMs == 0) {
                    // Crash/restart mid-trip: reuse the companion's last level only if under 10 min old.
                    int r = restoreRecentWh();
                    if (r >= 0) { bcastWh = r; bcastMs = restoredMs; bcastAnyAge = restoredAnyAge; }
                }
                if (wh < 0 && broadcastFresh()) wh = bcastWh;
                if (wh >= 0) setBatteryWh(wh);
                appliedVemZero = null;          // new repository instance: push the mode again
                applyVemZero();
                MAIN.removeCallbacks(POLL);     // one poll chain only
                MAIN.postDelayed(POLL, 3000);
            }
        });
    }

    // ---------------------------------------------------------------- battery precedence

    private static volatile int bcastWh = -1;      // last companion level
    private static volatile long bcastMs;          // when it arrived (0 = never)
    private static volatile long restoredMs;
    private static volatile int ourSetWh = -1;     // last value we put into aytv.d
    private static volatile int userWh = -1;       // last aytv value not written by us (prompt / Maps tracking)
    private static volatile long userMs;
    private static volatile Object lastState;
    private static final long FRESH_MS = 10 * 60 * 1000L;

    private static volatile boolean bcastAnyAge;   // source "server"/"manual": valid start level at any age

    /**
     * Timestamp of a level, as epoch milliseconds of when the value was true. Missing (<= 0) or in the future
     * (clock skew, bad sender) -> now. Used for every stored and compared time, so datetimes are only ever
     * compared with datetimes of the same kind.
     */
    static long dataTime(long ts, long now) {
        return ts > 0 && ts <= now ? ts : now;
    }

    /** Broadcast level vs level typed/tracked in Maps: both are data times in epoch ms (dataTime). */
    static boolean broadcastNewerThanUser() {
        return bcastMs >= userMs;
    }

    /** "obd" (or no source) must be < 10 min old; "server"/"manual" (Uconnect SoC while parked) never expire. */
    static boolean broadcastFresh() {
        return bcastMs > 0 && (bcastAnyAge || System.currentTimeMillis() - bcastMs < FRESH_MS);
    }

    /** aytv.e.e(): aytn(UserSet) / aytr(Tracked) -> Wh, aytm/aytl (none) -> -1. */
    static int repoWh() {
        Object repo = batteryRepo;
        if (repo == null) return -1;
        try {
            Object st = stateOf(repo);
            if (st == null) return -1;
            String n = st.getClass().getName();
            if (n.equals("aytn") || n.equals("aytr")) {
                Field a = st.getClass().getDeclaredField("a");
                a.setAccessible(true);
                return a.getInt(st);
            }
        } catch (Throwable t) {
            Log.e(TAG, "aytv state read failed", t);
        }
        return -1;
    }

    private static Object stateOf(Object repo) throws Exception {
        Field e = repo.getClass().getDeclaredField("e");
        e.setAccessible(true);
        Object flow = e.get(repo);
        return flow.getClass().getMethod("e").invoke(flow);
    }

    /**
     * The one start level used everywhere (aytv and every injected VEM):
     * the newer of (fresh companion broadcast) and (user-set/tracked value in aytv); with no broadcast
     * in the last 10 min, aytv's own value (the "Add current battery" input, then Maps' own tracking).
     */
    static int chosenWh() {
        int repo = repoWh();
        if (broadcastFresh() && broadcastNewerThanUser()) return bcastWh;
        if (repo >= 0) return repo;
        return broadcastFresh() ? bcastWh : -1;
    }

    /**
     * Manual (VemZero) mode: Maps shows its own "Start with N%" row and battery editor. Off only while a LIVE
     * level is coming in (OBD broadcast under 10 min old, or the car's own value): a "server"/"manual" level is
     * just a start value, so the driver must still be able to change it from the car screen.
     */
    static boolean manualMode() {
        boolean liveBroadcast = bcastMs > 0 && !bcastAnyAge && System.currentTimeMillis() - bcastMs < FRESH_MS;
        return !liveBroadcast && !carFresh();
    }

    /** pjd default branch: isCarVemZeroModeEnabled value -> on in manual mode. */
    public static boolean vemZero(boolean original) {
        return original || manualMode();
    }

    /** swx: show Maps' "Add current battery" card in manual mode while aytv holds no level. */
    public static boolean promptGate(boolean original) {
        return original || (manualMode() && repoWh() < 0);
    }

    private static volatile Object batteryEditor;   // rqp(plo, siy, aytp): opens qls with a qlq mode

    /** sjm(..., p10 isFocusable, ..., p12 isTappable): on in manual mode so the row opens the battery editor. */
    public static boolean rowClickable(boolean original) {
        return original || (manualMode() && batteryEditor != null);
    }

    public static void onBatteryEditor(Object rqp) {
        batteryEditor = rqp;
    }

    /** sjl.onClick (AA route card battery row). true = handled: opened the start-battery editor (qlo). */
    public static boolean batteryRowClick(Object listener) {
        if (!manualMode()) return false;
        Object ed = batteryEditor;
        if (ed == null) return false;
        try {
            // sjl's own booleans: target-charge editor at stops / "add the charging stops back". Leave those to Maps.
            for (Field f : listener.getClass().getDeclaredFields()) {
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    if (f.getBoolean(listener)) return false;
                }
            }
            Object uvu = null;
            for (Field f : listener.getClass().getDeclaredFields()) {
                if (f.getType().getName().equals("uvu")) { f.setAccessible(true); uvu = f.get(listener); }
            }
            if (uvu == null) return false;
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> qlq = Class.forName("qlq", true, cl);
            Object qlo = Class.forName("qlo", true, cl).getField("a").get(null);
            Method e = ed.getClass().getMethod("e", Class.forName("uvu", true, cl), qlq, Runnable.class);
            e.invoke(ed, uvu, qlo, new Runnable() { @Override public void run() { } });
            Log.i(TAG, "battery row: start-battery editor opened");
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "battery editor open failed", t);
            return false;
        }
    }

    private static volatile Boolean appliedVemZero;

    /** Sets ajlq.f (aytv.j.f) directly too, since pjd only re-evaluates on vehicle changes. */
    private static void applyVemZero() {
        Object repo = batteryRepo;
        if (repo == null) return;
        boolean want = manualMode();
        if (appliedVemZero != null && appliedVemZero == want) return;
        try {
            Field j = repo.getClass().getDeclaredField("j");
            j.setAccessible(true);
            Object ajlq = j.get(repo);
            Field f = ajlq.getClass().getDeclaredField("f");
            f.setAccessible(true);
            Object flow = f.get(ajlq);
            Class<?> cutq = Class.forName("cutq", true, EvBridge.class.getClassLoader());
            cutq.getMethod("f", Object.class).invoke(flow, Boolean.valueOf(want));
            appliedVemZero = want;
            Log.i(TAG, "VemZero (manual battery) mode " + (want ? "on" : "off"));
        } catch (Throwable t) {
            Log.e(TAG, "ajlq.f set failed", t);
        }
    }

    private static final Runnable POLL = new Runnable() {
        @Override
        public void run() {
            try {
                poll();
            } finally {
                MAIN.postDelayed(this, 3000);
            }
        }
    };

    /** Watches aytv: user input / Maps tracking re-drive the injected VEM; stale broadcast -> manual. */
    private static void poll() {
        Object repo = batteryRepo;
        if (repo == null) return;
        Object st;
        try {
            st = stateOf(repo);
        } catch (Throwable t) {
            return;
        }
        boolean changed = st != lastState && (st == null || !st.equals(lastState));
        if (changed) {
            lastState = st;
            int wh = repoWh();
            boolean ours = wh >= 0 && wh == ourSetWh;
            if (wh >= 0 && !ours) {
                // A value we did not write (prompt input aytn, or Maps' own tracking aytr) is newer state:
                // it beats any older companion level (server SoC can be hours old).
                userMs = System.currentTimeMillis();
                userWh = wh;
                if (st != null && st.getClass().getName().equals("aytn")) {
                    // Typed in Maps' editor (car screen): keep it across restarts like a "manual" broadcast.
                    bcastWh = wh;
                    bcastMs = userMs;
                    bcastAnyAge = true;
                    storeWh(wh);
                }
            }
            Log.d(TAG, "aytv " + (st == null ? "null" : st.getClass().getName()) + " wh=" + wh + (ours ? " (ours)" : ""));
        }
        applyVemZero();
        checkSensors();
        // A fresh broadcast wins but aytv lost it (VemZero toggle resets aytv to none): set it again.
        // (ajlq.f changes reset aytv.) Otherwise keep the level in use, e.g. Maps' own tracking mid-trip.
        if (repoWh() < 0) {
            int keep = broadcastFresh() && broadcastNewerThanUser() ? bcastWh : lastWh;
            if (keep >= 0) setBatteryWh(keep);
        }
        int chosen = chosenWh();
        if (chosen != lastWh) {
            lastWh = chosen;
            pushLive();
        }
    }

    /** End of azus.<init>(bzkm, cumz). */
    /** Every azus created by Maps (phone profile, VemZero, demo...). Used so the
     *  model is also injected on the phone without an Android Auto session. */
    private static final java.util.List<java.lang.ref.WeakReference<Object>> allHolders =
            new java.util.concurrent.CopyOnWriteArrayList<>();

    public static void onVemHolder(Object holder) {
        vemHolder = holder;
        allHolders.add(new java.lang.ref.WeakReference<>(holder));
        Log.i(TAG, "VEM holder captured");
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                lastWh = chosenWh();
                pushLive();
            }
        });
    }

    /**
     * Before every azus.e(ayse) in pjd: Maps sets the VEM from the chosen vehicle profile, or null
     * when the car is not a recognised (qit) vehicle -- always null in Europe today. Ours wins.
     */
    public static Object pickVem(Object original) {
        Object own = ownVem;
        return own != null ? own : original;
    }

    // Force-true points. The patch maps each point to one gateN; a point stays on unless disabled
    // in the patch. Logged once per process so logcat shows which points are reached.
    public static boolean gate0(boolean v) { return gate(0, v); }
    public static boolean gate1(boolean v) { return gate(1, v); }
    public static boolean gate2(boolean v) { return gate(2, v); }
    public static boolean gate3(boolean v) { return gate(3, v); }
    public static boolean gate4(boolean v) { return gate(4, v); }
    public static boolean gate5(boolean v) { return gate(5, v); }
    public static boolean gate6(boolean v) { return gate(6, v); }
    public static boolean gate7(boolean v) { return gate(7, v); }
    public static boolean gate8(boolean v) { return gate(8, v); }
    public static boolean gate9(boolean v) { return gate(9, v); }
    public static boolean gate10(boolean v) { return gate(10, v); }
    public static boolean gate11(boolean v) { return gate(11, v); }
    public static boolean gate12(boolean v) { return gate(12, v); }
    public static boolean gate13(boolean v) { return gate(13, v); }
    public static boolean gate14(boolean v) { return gate(14, v); }
    public static boolean gate15(boolean v) { return gate(15, v); }

    private static boolean gate(int index, boolean original) {
        if (!gateLogged[index]) {
            gateLogged[index] = true;
            Log.i(TAG, "gate " + index + " reached (was " + original + ") -> true");
        }
        return true;
    }

    // Same idea for points that must be forced false (e.g. "not supported in this country").
    public static boolean deny0(boolean v) { return deny(0, v); }
    public static boolean deny1(boolean v) { return deny(1, v); }
    public static boolean deny2(boolean v) { return deny(2, v); }
    public static boolean deny3(boolean v) { return deny(3, v); }
    public static boolean deny4(boolean v) { return deny(4, v); }
    public static boolean deny5(boolean v) { return deny(5, v); }
    public static boolean deny6(boolean v) { return deny(6, v); }
    public static boolean deny7(boolean v) { return deny(7, v); }

    private static final boolean[] denyLogged = new boolean[8];

    private static boolean deny(int index, boolean original) {
        if (!denyLogged[index]) {
            denyLogged[index] = true;
            Log.i(TAG, "deny " + index + " reached (was " + original + ") -> false");
        }
        return false;
    }

    // ---------------------------------------------------------------- live VEM mode (GATES.md G1-G3, G5)

    private static volatile Object liveHolder;    // qhn.f (azus): top-priority VEM source in plc
    private static volatile Object projectedCar;  // tql
    private static volatile Object lifecycle;     // akvk
    private static volatile int lastWh = -1;

    /** End of qhn.<init>: keep its azus (field f). */
    public static void onDemoSource(Object qhn) {
        try {
            Field f = qhn.getClass().getDeclaredField("f");
            f.setAccessible(true);
            liveHolder = f.get(qhn);
            Log.i(TAG, "live VEM holder (qhn.f) captured");
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    lastWh = chosenWh();
                    pushLive();
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "qhn capture failed", t);
        }
    }

    /** End of tql.<init>: mark the (empty) projected car info as loaded, synchronously. */
    public static void onProjectedCarInfo(Object tql) {
        projectedCar = tql;
        try {
            Field c = tql.getClass().getDeclaredField("c");
            c.setAccessible(true);
            Object loaded = c.get(tql);
            loaded.getClass().getMethod("c", Object.class).invoke(loaded, Boolean.TRUE);
            Log.i(TAG, "projected car info: forced EV, carInfoLoaded=true");
        } catch (Throwable t) {
            Log.e(TAG, "tql carInfoLoaded failed", t);
        }
    }

    /** End of akvk.<init>(pxq, pji, cumz): projection lifecycle, only logged. */
    public static void onLifecycle(Object akvk) {
        lifecycle = akvk;
    }

    private static String lifecycleState() {
        Object l = lifecycle;
        if (l == null) return "?";
        try {
            return String.valueOf(l.getClass().getMethod("E").invoke(l));
        } catch (Throwable t) {
            return "err";
        }
    }

    /** tql.d(): UNKNOWN -> CAR (plq.b). */
    public static Object carType(Object original) {
        try {
            Class<?> plq = Class.forName("plq", true, EvBridge.class.getClassLoader());
            Object unknown = plq.getField("a").get(null);
            if (original == null || original == unknown) return plq.getField("b").get(null);
        } catch (Throwable t) {
            Log.e(TAG, "carType failed", t);
        }
        return original;
    }

    /** tql.g(): no fuel types -> [ELECTRIC]. */
    public static Object fuelTypes(Object original) {
        if (original instanceof java.util.Collection && !((java.util.Collection<?>) original).isEmpty()) return original;
        try {
            ClassLoader cl = EvBridge.class.getClassLoader();
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object electric = Enum.valueOf((Class) Class.forName("pkm", true, cl), "ELECTRIC");
            return immutableList(electric);
        } catch (Throwable t) {
            Log.e(TAG, "fuelTypes failed", t);
            return original;
        }
    }

    /** tql.f(): no connectors -> [MENNEKES (2), COMBO_2 (5)] in CarInfo numbering. */
    public static Object connectorTypes(Object original) {
        if (original instanceof java.util.Collection && !((java.util.Collection<?>) original).isEmpty()) return original;
        try {
            return immutableList(2, 5);
        } catch (Throwable t) {
            Log.e(TAG, "connectorTypes failed", t);
            return original;
        }
    }

    private static Object immutableList(Object... items) throws Exception {
        Class<?> il = Class.forName("com.google.common.collect.ImmutableList", true, EvBridge.class.getClassLoader());
        return il.getMethod("copyOf", Object[].class).invoke(null, (Object) items);
    }

    /** awfg.b(): minimum % at charging stops; 0 (no EU server default) -> 10. */
    public static int chargerArrivalPct(int original) {
        return original > 0 ? original : 10;
    }

    /** awfg.c(): target % at the destination; 0 -> 20. */
    public static int destinationArrivalPct(int original) {
        return original > 0 ? original : 20;
    }

    /** qhn's azus <- ayse("projected", rxc.ci(cbrq, wh), new bgrt(null, 3)); fresh every time. */
    private static void pushLive() {
        Object model = cbrq;
        int wh = lastWh;
        if (model == null) return;
        java.util.List<Object> targets = new java.util.ArrayList<>();
        if (liveHolder != null) targets.add(liveHolder);
        if (vemHolder != null && !targets.contains(vemHolder)) targets.add(vemHolder);
        for (java.lang.ref.WeakReference<Object> r : allHolders) {
            Object h = r.get();
            if (h != null && !targets.contains(h)) targets.add(h);
        }
        try {
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> vemClass = Class.forName(CLS_VEM, true, cl);
            Object withBattery = wh < 0 ? withoutBattery(model)
                    : Class.forName("rxc", true, cl).getMethod("ci", vemClass, int.class).invoke(null, model, wh);
            Class<?> stopwatchClass = Class.forName(CLS_STOPWATCH, true, cl);
            Object stopwatch = stopwatchClass
                    .getDeclaredConstructor(Class.forName("j$.time.Duration", true, cl), int.class)
                    .newInstance(null, 3);
            Class<?> tsClass = Class.forName(CLS_VEM_TS, true, cl);
            Object ayse = tsClass.getConstructor(String.class, vemClass, stopwatchClass)
                    .newInstance("projected", withBattery, stopwatch);
            ownVem = ayse;   // pickVem / pushVem use the very same model and start level
            if (targets.isEmpty()) return;
            for (Object holder : targets) {
                holder.getClass().getMethod(M_SET_VEM, tsClass).invoke(holder, ayse);
            }
            Log.d(TAG, "VEM pushed to " + targets.size() + " holder(s), wh=" + wh);
        } catch (Throwable t) {
            Log.e(TAG, "live VEM push failed", t);
        }
    }

    /** Like qhw.a() for aytm: the VEM with no battery level (cbrq.c cbrs.d cleared), so Maps asks for one. */
    private static Object withoutBattery(Object model) {
        try {
            Field c = model.getClass().getDeclaredField("c");
            c.setAccessible(true);
            Object cbrs = c.get(model);
            if (cbrs == null) return model;
            Object sb = cbrs.getClass().getMethod("toBuilder").invoke(cbrs);
            sb.getClass().getMethod("copyOnWrite").invoke(sb);
            Field inst = findField(sb.getClass(), "instance");
            Object si = inst.get(sb);
            Field d = si.getClass().getDeclaredField("d");
            d.setAccessible(true);
            d.set(si, null);
            Field b = si.getClass().getDeclaredField("b");
            b.setAccessible(true);
            b.setInt(si, b.getInt(si) & ~2);
            Object newCbrs = sb.getClass().getMethod("build").invoke(sb);
            Object mb = model.getClass().getMethod("toBuilder").invoke(model);
            mb.getClass().getMethod("copyOnWrite").invoke(mb);
            Object mi = findField(mb.getClass(), "instance").get(mb);
            c.set(mi, newCbrs);
            return mb.getClass().getMethod("build").invoke(mb);
        } catch (Throwable t) {
            Log.e(TAG, "strip battery failed", t);
            return model;
        }
    }

    private static Field findField(Class<?> k, String name) throws NoSuchFieldException {
        for (Class<?> x = k; x != null; x = x.getSuperclass()) {
            try {
                Field f = x.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    // ---------------------------------------------------------------- broadcast handling

    static void handle(Intent intent) {
        try {
            if (!tokenOk(intent.getStringExtra("token"))) {
                Log.w(TAG, tokenUnset() ? "EV_STATE ignored: this build has no token" : "EV_STATE ignored: wrong token");
                return;
            }
            lastIntentMs = System.currentTimeMillis();
            byte[] vem = intent.getByteArrayExtra("vem");
            String vemB64 = intent.getStringExtra("vem_b64");   // test aid: adb can't send byte[]
            if (vem == null && vemB64 != null) vem = android.util.Base64.decode(vemB64, android.util.Base64.DEFAULT);
            if (vem != null && vem.length > 0 && (vemBytes == null || !java.util.Arrays.equals(vem, vemBytes))) {
                if (setVemBytes(vem)) {
                    storeVem(vem);
                    Log.i(TAG, "new VEM from companion: " + vem.length + " bytes");
                }
            }
            int capacity = intent.getIntExtra("capacity_wh", DEFAULT_CAPACITY_WH);
            if (capacity <= 0) capacity = DEFAULT_CAPACITY_WH;
            int wh = intent.getIntExtra("battery_wh", -1);
            float soc = intent.getFloatExtra("soc_pct", -1f);
            if (wh < 0 && soc >= 0f) wh = Math.round(soc / 100f * capacity);
            if (wh < 0) {
                Log.w(TAG, "EV_STATE without battery_wh / soc_pct");
                pushVem();
                return;
            }
            if (wh > capacity * 2) wh = capacity;
            boolean wasManual = manualMode();
            lastCapacity = capacity;
            // Data time, not arrival time: a stale server SoC re-sent every 15 s must not beat the user's input.
            // Every comparison below is epoch ms of the data against epoch ms of the data (dataTime()).
            long now = System.currentTimeMillis();
            long dataMs = dataTime(intent.getLongExtra("timestamp_ms", 0L), now);
            if (carFresh() && dataMs < carMs) {
                Log.d(TAG, "EV_STATE level ignored: car head unit value is newer");
                pushVem();
                return;
            }
            wh = Math.min(wh, MODEL_CAPACITY_WH);
            if (broadcastFresh() && dataMs < bcastMs) {
                // Older than the level we already have (e.g. server fallback hours old after a live OBD value).
                pushVem();
                return;
            }
            bcastWh = wh;
            bcastMs = dataMs;
            String src = intent.getStringExtra("source");
            bcastAnyAge = "server".equals(src) || "manual".equals(src);
            storeWh(wh);
            if (wasManual) applyVemZero();
            if (chosenWh() == wh && wh != ourSetWh) setBatteryWh(wh);
            lastWh = chosenWh();
            pushLive();
            Log.d(TAG, "EV_STATE live=" + (liveHolder != null) + " car=" + (projectedCar != null)
                    + " projection=" + lifecycleState());
            Log.d(TAG, "EV_STATE soc=" + soc + "% wh=" + wh + " cap=" + capacity
                    + " repo=" + (batteryRepo != null) + " holder=" + (vemHolder != null) + " vem=" + (ownVem != null));
        } catch (Throwable t) {
            Log.e(TAG, "EV_STATE failed", t);
        }
    }

    /** Level typed on the phone (Maps EV settings, CustomizationActivity): same as a companion "manual" broadcast. */
    public static void setManualPct(float pct) {
        if (pct < 0f || pct > 100f) return;
        Intent i = new Intent();
        i.putExtra("token", configuredToken());
        i.putExtra("soc_pct", pct);
        i.putExtra("capacity_wh", lastCapacity > 0 ? lastCapacity : DEFAULT_CAPACITY_WH);
        i.putExtra("timestamp_ms", System.currentTimeMillis());
        i.putExtra("source", "manual");
        handle(i);
    }

    /** Start level Maps is using now, in percent; -1 when none is set. */
    public static int currentPct() {
        int wh = chosenWh();
        if (wh < 0 && bcastMs == 0) wh = restoreRecentWh();   // stored level, before Maps created its battery repository
        int cap = lastCapacity > 0 ? lastCapacity : DEFAULT_CAPACITY_WH;
        return wh < 0 ? -1 : Math.round(wh * 100f / cap);
    }

    /** wqz.a(): start level the phone's directions sheet shows ("Start with N% charge"; Maps' default is 90). */
    private static volatile long traceMs;

    /** One line for "Diagnostica" each time something happens on a route, at most one per event kind per second. */
    private static void trace(String what) {
        long now = System.currentTimeMillis();
        if (now - traceMs < 1000 && what.equals(lastTrace)) return;
        traceMs = now;
        lastTrace = what;
        Log.d(TAG, what);
    }
    private static volatile String lastTrace;

    public static int departurePct(int original) {
        try {
            int pct = currentPct();
            trace("directions: start battery asked (" + pct + "%, Maps " + original + ")");
            return pct < 0 ? original : pct;
        } catch (Throwable t) {
            return original;
        }
    }

    // ---------------------------------------------------------------- phone: battery typed by hand

    private static final String EXTRA_SET_BATTERY = "avenger_set_battery";
    private static boolean askedOnce;

    /**
     * Phone screen, no companion app needed: a launcher shortcut ("Batteria attuale", long-press the Maps EV icon)
     * opens a small dialog to type the battery; the same dialog is offered once per start when Maps has no level at all.
     */
    private static void phoneUi(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(final android.app.Activity a) {
                if (!a.getClass().getName().endsWith(".MapsActivity")) return;
                mapsActivity = new java.lang.ref.WeakReference<>(a);
                Intent i = a.getIntent();
                if (i != null && i.getBooleanExtra(EXTRA_SET_BATTERY, false)) {
                    i.removeExtra(EXTRA_SET_BATTERY);
                    askBattery(a);
                } else if (!askedOnce) {
                    askedOnce = true;
                    // Give the companion app / the car a moment to send a level first. Weak: no Activity kept alive.
                    final java.lang.ref.WeakReference<android.app.Activity> weak = new java.lang.ref.WeakReference<>(a);
                    MAIN.postDelayed(new Runnable() {
                        @Override public void run() {
                            android.app.Activity act = weak.get();
                            if (act != null && currentPct() < 0 && !carFresh()) askBattery(act);
                        }
                    }, 8000);
                }
            }
            @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) { }
            @Override public void onActivityStarted(android.app.Activity a) { }
            @Override public void onActivityPaused(android.app.Activity a) { }
            @Override public void onActivityStopped(android.app.Activity a) { }
            @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) { }
            @Override public void onActivityDestroyed(android.app.Activity a) {
                java.lang.ref.WeakReference<android.app.Activity> ref = mapsActivity;
                if (ref != null && ref.get() == a) mapsActivity = null;
            }
        });
    }

    /** Launcher shortcut "Batteria e ricariche". Background thread (ShortcutManager is a binder call). */
    private static void addBatteryShortcut(Context app) {
        try {
            if (Build.VERSION.SDK_INT < 25) return;
            android.content.pm.ShortcutManager sm = app.getSystemService(android.content.pm.ShortcutManager.class);
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (sm == null || launch == null) return;
            launch.setAction(Intent.ACTION_MAIN).putExtra(EXTRA_SET_BATTERY, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            sm.addDynamicShortcuts(java.util.Collections.singletonList(
                    new android.content.pm.ShortcutInfo.Builder(app, "avenger_battery")
                            .setShortLabel("Batteria e ricariche")
                            .setLongLabel("Batteria, trip planner e rete di ricarica")
                            .setIcon(android.graphics.drawable.Icon.createWithResource(app, android.R.drawable.ic_lock_idle_charging))
                            .setIntent(launch)
                            .build()));
        } catch (Throwable t) {
            Log.w(TAG, "battery shortcut not added: " + t);
        }
    }

    // ---- settings shared by the phone dialog and the car screen

    private static final String K_PLANNER = "trip_planner";
    private static final String K_NETWORK = "charging_network";
    /** Charging networks the driver can prefer; index 0 = no preference. Stored by name. */
    static final String[] NETWORKS = {"Qualsiasi rete", "Tesla Supercharger"};

    /** Trip planner (automatic charging stops) on/off; on by default. */
    public static boolean tripPlanner() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(K_PLANNER, true);
    }

    public static void setTripPlanner(boolean on) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putBoolean(K_PLANNER, on).apply();
        Log.i(TAG, "trip planner " + (on ? "on" : "off"));
    }

    /** Preferred charging network name, or null for any. */
    public static String chargingNetwork() {
        SharedPreferences p = prefs();
        String n = p == null ? null : p.getString(K_NETWORK, null);
        return n == null || n.isEmpty() || n.equals(NETWORKS[0]) ? null : n;
    }

    public static void setChargingNetwork(String name) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putString(K_NETWORK, name == null ? "" : name).apply();
        Log.i(TAG, "charging network: " + (name == null ? "any" : name));
        applyNetwork(name);
    }

    // ---- Maps' own "EV payment networks" (avrh/avrl/clpa): the only network notion its stop planner knows.

    private static volatile Object paymentNets;                       // avrh
    private static volatile java.util.Map<String, String> netNames;
    private static volatile boolean networkReapplied;   // id -> name, from Maps' server list

    /** End of avrh.<init>: keep Maps' payment-network service started (Maps stops it with the phone screen). */
    public static void onPaymentNetworks(final Object avrh) {
        paymentNets = avrh;
        MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    methodRet(avrh.getClass(), "i", void.class).invoke(avrh);
                    Log.i(TAG, "payment networks service started");
                } catch (Throwable t) {
                    Log.w(TAG, "payment networks start: " + t);
                }
                ensureNetworks();
                loadNetworks(null);
                MAIN.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (netNames == null) {
                            ensureNetworks();
                            loadNetworks(null);
                        }
                    }
                }, 20000);
            }
        }, 5000);
    }

    /**
     * Maps builds its per-account network store (avrl) only when the account observable fires after avrh.i();
     * when the account was already known nothing fires. Deliver the current account to avrh's own listener.
     * Main thread.
     */
    private static void ensureNetworks() {
        try {
            Object h = paymentNets;
            if (h == null || fieldOfType(h, "avrl") != null) return;
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> bnjo = Class.forName("bnjo", true, cl);
            Object accounts = null, listener = null;
            for (Field f : h.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                String t = f.getType().getName();
                if (t.equals("akqm")) {
                    Object akqm = f.get(h);
                    accounts = methodRet(Class.forName("akqm", true, cl), "h", bnjo).invoke(akqm);
                } else if (t.equals("bnjv")) {
                    listener = f.get(h);
                }
            }
            if (accounts == null || listener == null) {
                StringBuilder sb = new StringBuilder(h.getClass().getName()).append(':');
                for (Field f : h.getClass().getDeclaredFields()) {
                    f.setAccessible(true);
                    Object v = java.lang.reflect.Modifier.isStatic(f.getModifiers()) ? "static" : f.get(h);
                    sb.append(' ').append(f.getType().getName()).append(' ').append(f.getName()).append('=')
                            .append(v == null ? "null" : v instanceof Number ? v.toString() : "set");
                }
                Log.w(TAG, "payment networks: no account observable/listener (" + accounts + ", " + listener + ") " + sb);
                return;
            }
            methodRet(Class.forName("bnjv", true, cl), "L", void.class, bnjo).invoke(listener, accounts);
            Log.i(TAG, "payment networks: account delivered, store " + (fieldOfType(h, "avrl") != null ? "ready" : "still missing"));
        } catch (Throwable t) {
            Log.w(TAG, "payment networks ensure: " + t + (t.getCause() != null ? " / " + t.getCause() : ""));
        }
    }

    /** Dex allows methods that differ only by return type; getMethod() then picks any. Match the return type too. */
    private static Method methodRet(Class<?> k, String name, Class<?> ret, Class<?>... params) throws NoSuchMethodException {
        for (Method m : k.getMethods()) {
            if (m.getName().equals(name) && java.util.Arrays.equals(m.getParameterTypes(), params)
                    && (ret == void.class ? m.getReturnType() == void.class : ret.isAssignableFrom(m.getReturnType()))) return m;
        }
        throw new NoSuchMethodException(k.getName() + "." + name + " -> " + ret.getName());
    }

    private static Object fieldOfType(Object o, String type) throws Exception {
        for (Field f : o.getClass().getDeclaredFields()) {
            if (f.getType().getName().equals(type)) {
                f.setAccessible(true);
                return f.get(o);
            }
        }
        return null;
    }

    /** aysa.<init> (options of every charging-stop planning request): with a preferred network, filter on. */
    public static boolean networkFilter(boolean z) {
        return z || (chargingNetwork() != null && netNames != null);
    }

    /** aysa.<init> defaults mask: bit 2 means "ignore enablePaymentFiltering"; clear it when we filter. */
    public static int networkMask(int mask) {
        return chargingNetwork() != null && netNames != null ? mask & ~2 : mask;
    }

    /** Loaded list as clpa (blocking, call off the main thread); null when Maps has none yet. */
    private static Object networksModel() throws Exception {
        Object h = paymentNets;
        if (h == null) return null;
        Object avrl = fieldOfType(h, "avrl");
        if (avrl == null) return null;
        Object fu = null;
        for (Method m : avrl.getClass().getMethods()) {   // several f() differ only by return type
            if (m.getName().equals("f") && m.getParameterTypes().length == 0
                    && java.util.concurrent.Future.class.isAssignableFrom(m.getReturnType())) fu = m.invoke(avrl);
        }
        if (fu == null) return null;
        return ((java.util.concurrent.Future<?>) fu).get(15, java.util.concurrent.TimeUnit.SECONDS);
    }

    @SuppressWarnings("unchecked")
    private static void loadNetworks(final Runnable then) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object clpa = networksModel();
                    if (clpa != null) {
                        Object e = findField(clpa.getClass(), "e").get(clpa);
                        if (e instanceof java.util.Map) {
                            netNames = new java.util.HashMap<>((java.util.Map<String, String>) e);
                            Log.i(TAG, "payment networks from Maps: " + netNames.size());
                            // A network chosen while the list was missing (or on another account): apply it once.
                            String want = chargingNetwork();
                            if (want != null && !networkReapplied) {
                                networkReapplied = true;
                                Object sel = null;
                                for (Method m : clpa.getClass().getMethods()) {
                                    if (m.getName().equals("Y") && m.getParameterTypes().length == 0
                                            && java.util.Collection.class.isAssignableFrom(m.getReturnType())) sel = m.invoke(clpa);
                                }
                                if (sel == null || ((java.util.Collection<?>) sel).isEmpty()) applyNetwork(want);
                            }
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "payment networks list: " + t);
                }
                if (then != null) MAIN.post(then);
            }
        }, "avenger-networks").start();
    }

    /** Names for the phone picker: no preference, then Tesla (if Maps knows it), then the rest by name. */
    static String[] networkNames() {
        java.util.List<String> out = new java.util.ArrayList<>();
        out.add(NETWORKS[0]);
        java.util.Map<String, String> m = netNames;
        if (m == null || m.isEmpty()) {
            out.add(NETWORKS[1]);
        } else {
            java.util.TreeSet<String> rest = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (String n : m.values()) {
                if (n == null || n.isEmpty()) continue;
                if (n.toLowerCase().contains("tesla")) out.add(n); else rest.add(n);
            }
            out.addAll(rest);
        }
        String cur = chargingNetwork();
        if (cur != null && !out.contains(cur)) out.add(cur);
        return out.toArray(new String[0]);
    }

    /** Tell Maps' planner: prefer only this network (filter on), or none (filter off). */
    private static void applyNetwork(final String name) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object model = networksModel();
                    if (model == null) {
                        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
                        MAIN.post(new Runnable() {
                            @Override public void run() {
                                ensureNetworks();
                                done.countDown();
                            }
                        });
                        done.await(5, java.util.concurrent.TimeUnit.SECONDS);
                        model = networksModel();
                    }
                    final Object clpa = model;
                    if (clpa == null) {
                        Log.w(TAG, "charging network not applied: Maps has no payment network list");
                        if (name != null) MAIN.post(new Runnable() {
                            @Override public void run() {
                                Context c = appContext;
                                if (c != null) android.widget.Toast.makeText(c,
                                        "Rete salvata, ma Maps non ha ancora l'elenco delle reti (serve l'accesso con account Google)",
                                        android.widget.Toast.LENGTH_LONG).show();
                            }
                        });
                        return;
                    }
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, String> all = (java.util.Map<String, String>) findField(clpa.getClass(), "e").get(clpa);
                    final java.util.List<String> ids = new java.util.ArrayList<>();
                    if (name != null) {
                        String want = name.toLowerCase();
                        for (java.util.Map.Entry<String, String> en : all.entrySet()) {
                            String n = String.valueOf(en.getValue()).toLowerCase();
                            if (n.equals(want) || (want.contains("tesla") && n.contains("tesla"))) ids.add(en.getKey());
                        }
                    }
                    MAIN.post(new Runnable() {
                        @Override public void run() {
                            try {
                                ClassLoader cl = EvBridge.class.getClassLoader();
                                Method ab = methodRet(clpa.getClass(), "ab", void.class, String.class, boolean.class);
                                Object sel = null;
                                for (Method m : clpa.getClass().getMethods()) {
                                    if (m.getName().equals("Y") && m.getParameterTypes().length == 0
                                            && java.util.Collection.class.isAssignableFrom(m.getReturnType())) sel = m.invoke(clpa);
                                }
                                for (Object id : new java.util.ArrayList<>((java.util.Collection<?>) sel)) ab.invoke(clpa, id, false);
                                for (String id : ids) ab.invoke(clpa, id, true);
                                Object h = paymentNets;
                                Object avrl = fieldOfType(h, "avrl");
                                methodRet(avrl.getClass(), "l", void.class, clpa.getClass()).invoke(avrl, clpa);
                                Class<?> avpr = Class.forName("avpr", true, cl);
                                @SuppressWarnings({"unchecked", "rawtypes"})
                                Object mode = Enum.valueOf((Class) avpr, ids.isEmpty() ? "FILTER_OFF" : "FILTER_ON");
                                methodRet(avrl.getClass(), "k", void.class, avpr).invoke(avrl, mode);
                                Log.i(TAG, "charging network applied: " + (name == null ? "any" : name) + " ids=" + ids);
                                if (name != null && ids.isEmpty()) Log.w(TAG, "charging network \"" + name + "\" is not in Maps' list");
                            } catch (Throwable t) {
                                Log.w(TAG, "charging network apply: " + t);
                            }
                        }
                    });
                } catch (Throwable t) {
                    Log.w(TAG, "charging network: " + t);
                }
            }
        }, "avenger-network").start();
    }

    /**
     * sth.a (decides whether guidance may start by itself, e.g. navigation intent or a recent destination):
     * Maps holds the start when the server says charging is needed, but in manual-battery mode the server does not
     * know the level. Do the same check with the level typed by the driver (ayrf.d, as ssw.k does), so the route
     * card stays up and Maps' own planner (ssw) adds the charging stops before the driver presses Start.
     */
    public static boolean holdAutoStart(Object sth, Object rft) {
        try {
            Log.d(TAG, "auto start check (planner " + tripPlanner() + ", manual " + manualMode() + ")");
            if (!tripPlanner() || !manualMode() || sth == null || rft == null) return false;
            int wh = chosenWh();
            if (wh < 0) return false;
            Object cqsl = rft.getClass().getMethod("p").invoke(rft);
            if (cqsl == null) return false;
            Field c = sth.getClass().getDeclaredField("c");
            c.setAccessible(true);
            Object ayrf = c.get(sth);
            ClassLoader cl = EvBridge.class.getClassLoader();
            Method d = ayrf.getClass().getMethod("d", Class.forName("cqsl", true, cl), int.class, int.class, boolean.class, Integer.class);
            Object ayrd = d.invoke(ayrf, cqsl, wh, MODEL_CAPACITY_WH, false, null);
            Field g = ayrd.getClass().getDeclaredField("g");
            g.setAccessible(true);
            String status = String.valueOf(g.get(ayrd));
            boolean hold = status.contains("CHARGING_STOP_REQUIRED") || status.contains("LOW_BATTERY");
            Log.i(TAG, "auto start " + (hold ? "held" : "allowed") + ": " + status + " with " + wh + " Wh");
            return hold;
        } catch (Throwable t) {
            Log.w(TAG, "holdAutoStart: " + t);
            return false;
        }
    }

    /**
     * Start of ssw.k / thv.k (Maps' automatic charging-stop planners on the car screen). Trip planner switched
     * off: put a fresh trip into Maps' own "charging removed" state (pyr, what the "Remove charging" action does)
     * and make k return, so no stops are added by themselves while "Add charging" stays one tap away.
     */
    public static boolean plannerSkip(Object mgr, Object combined) {
        try {
            if (tripPlanner() || mgr == null || combined == null) return false;   // combined is null on coroutine resume
            Object st = combined.getClass().getField("b").get(combined);          // pzb
            String n = st == null ? "" : st.getClass().getName();
            if (!n.equals("pza") && !n.equals("pyz")) return false;               // pyx/pyy: the driver asked for charging
            Object rfu = combined.getClass().getField("a").get(combined);
            Object qvs = rfu.getClass().getField("b").get(rfu);
            Object dests = qvs.getClass().getField("a").get(qvs);
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> il = Class.forName("com.google.common.collect.ImmutableList", true, cl);
            Object stops = Class.forName("rxc", true, cl).getMethod("am", il).invoke(null, dests);
            Object pyr = Class.forName("pyr", true, cl).getConstructor(il).newInstance(stops);
            mgr.getClass().getMethod("n", Class.forName("pzb", true, cl)).invoke(mgr, pyr);
            Log.i(TAG, "trip planner off: " + mgr.getClass().getName() + " " + n + " -> charging removed");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "plannerSkip: " + t);
            return false;
        }
    }

    // ---- toll estimate: Google sends no toll prices for Spain/France/Italy, so estimate them ourselves:
    // km driven on steps Google marks with a TOLL notice x EUR/km of that motorway (or of the country).

    /**
     * EUR per km on toll motorways, class 1 car, 2026 tariffs (docs/pedaggi-tariffe.md). Index: Spain, France, Italy.
     * TOLL_RATE is the fallback when the road is not in TOLL_ROADS. E-numbers are what Google shows on some
     * stretches (e.g. E80 = A8 in France, A10 in Liguria), mapped to the usual motorway behind them.
     */
    static final double[] TOLL_RATE = {0.14, 0.10, 0.08};
    private static final String[] TOLL_ROADS = {
            // Spain (most AP- roads are free now; Google does not mark those as toll)
            "AP-7=.10 AP-6=.22 AP-51=.12 AP-61=.17 AP-9=.12 AP-66=.20 AP-71=.16 AP-53=.12 AP-46=.23 AP-36=.11 AP-41=.11 "
                    + "R-2=.11 R-3=.11 R-4=.11 R-5=.11 M-12=.18 AP-1=.21 AP-8=.16 AP-15=.12 C-32=.23 C-16=.30",
            // France
            "A1=.086 A4=.09 A5=.068 A6=.089 A7=.093 A8=.115 A9=.106 A10=.105 A11=.113 A13=.139 A16=.08 A31=.076 A36=.089 "
                    + "A39=.085 A40=.14 A41=.14 A43=.154 A49=.1185 A51=.099 A54=.07 A61=.107 A62=.093 A63=.071 A64=.064 "
                    + "A71=.093 A83=.089 A89=.115 E80=.105 E15=.10 E714=.093 E712=.099 E70=.115 E25=.14 E72=.093",
            // Italy
            "A1=.0787 A3=.039 A4=.085 A5=.15 A6=.083 A7=.082 A8=.06 A9=.084 A10=.119 A12=.117 A13=.0787 A14=.0787 A16=.09 "
                    + "A21=.099 A22=.07 A24=.099 A25=.099 A26=.099 A32=.162 E80=.119 E70=.099 E35=.0787 E45=.075 E25=.099 "
                    + "E55=.0787 E64=.085 E612=.15 E717=.083",
    };
    /** Fixed-price crossings, one way: lat, lng, EUR. Added when a toll stretch passes within about 8 km. */
    private static final double[][] TOLL_FIXED = {
            {45.10, 6.69, 56.4},     // Frejus tunnel
            {45.83, 6.95, 55.8},     // Mont Blanc tunnel
            {44.0775, 3.0227, 11.3}, // Millau viaduct
    };
    private static final java.util.regex.Pattern ROAD_REF = java.util.regex.Pattern.compile("\\b(AP-\\d+|[ACRM]-?\\s?\\d+|E\\s?\\d+)\\b");
    private static volatile java.util.Map<String, Double>[] tollRoads;

    /** EUR/km of a toll stretch: the road's own tariff when known, else the country's average. */
    @SuppressWarnings("unchecked")
    static double tollRate(int c, String road) {
        java.util.Map<String, Double>[] t = tollRoads;
        if (t == null) {
            t = new java.util.Map[3];
            for (int i = 0; i < 3; i++) {
                t[i] = new java.util.HashMap<>();
                for (String kv : TOLL_ROADS[i].split(" ")) {
                    int eq = kv.indexOf('=');
                    t[i].put(kv.substring(0, eq), Double.parseDouble(kv.substring(eq + 1)));
                }
            }
            tollRoads = t;
        }
        if (road != null) {
            java.util.regex.Matcher m = ROAD_REF.matcher(road);
            while (m.find()) {
                Double r = t[c].get(m.group(1).replace(" ", ""));
                if (r != null) return r;
            }
        }
        return TOLL_RATE[c];
    }

    /** Estimate text per route (key: the route proto cqsl, and its TOLL notices cjcb for the phone card). */
    private static final java.util.Map<Object, String> TOLLS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<Object, String>());
    private static volatile int tollLogs;

    private static Field fieldTyped(Class<?> k, String name, String type) throws NoSuchFieldException {
        for (Field f : k.getDeclaredFields()) {
            if (f.getName().equals(name) && f.getType().getName().equals(type)) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException(k.getName() + "." + name + ":" + type);
    }

    /** 0 Spain, 1 France, 2 Italy, -1 elsewhere. Coarse borders, good enough to pick a rate. */
    static int country(double lat, double lng) {
        // Spain: south of the Pyrenees line (Irun -1.8,43.35 -> Portbou 3.2,42.43); Portugal cut out roughly.
        if (lng > -9.5 && lng < 3.4 && lat > 35.9 && lat < 42.43 + (3.2 - lng) * 0.184) {
            return lng < -7.0 && lat < 42.0 ? -1 : 0;
        }
        // Italy: east of Ventimiglia, plus western Piedmont / Aosta behind the Alpine tunnels.
        if (lat > 36.5 && lat < 47.1 && lng > 6.6 && lng < 18.6) {
            if (lng > 7.6) {
                if (lat > 46.0 && lng < 10.5) return -1;   // Switzerland
                if (lat > 46.7) return -1;                 // Austria
                return 2;
            }
            if (lat > 44.2 && lat < 45.9 && lng > 6.75) return 2;
        }
        // France.
        if (lat > 42.3 && lat < 51.1 && lng > -4.8 && lng < 8.25) {
            if (lat > 45.9 && lat < 47.6 && lng > 6.9) return -1;   // Switzerland
            if (lat > 49.5 && lng > 6.4) return -1;                 // Germany, Luxembourg
            return 1;
        }
        return -1;
    }

    /** End of ycj.<init> (a built route): compute and remember its toll estimate. Any thread. */
    public static void onRoute(Object ycj) {
        try {
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> k = ycj.getClass();
            Object[] steps = (Object[]) fieldTyped(k, "j", "[Lycx;").get(ycj);
            trace("route built: " + (steps == null ? 0 : steps.length) + " steps, thread " + Thread.currentThread().getName());
            if (steps == null || steps.length < 2) return;
            Object route = fieldTyped(k, "ae", "cqsl").get(ycj);
            if (route == null || TOLLS.containsKey(route)) return;
            Class<?> ycx = Class.forName("ycx", true, cl), bjpk = Class.forName("bjpk", true, cl);
            Method cum = methodRet(k, "a", double.class, int.class);
            Field off = fieldTyped(ycx, "j", "int"), notes = fieldTyped(ycx, "D", "java.util.List");
            Class<?> ycy = Class.forName("ycy", true, cl);
            Method cue = methodRet(ycx, "b", ycy), cueName = methodRet(ycy, "e", String.class);
            double eur = 0;
            boolean[] fixed = new boolean[TOLL_FIXED.length];
            Method lat = methodRet(bjpk, "b", double.class), lng = methodRet(bjpk, "d", double.class);
            Field noteType = fieldTyped(Class.forName("cjcb", true, cl), "g", "int");
            Class<?> bjpp = Class.forName("bjpp", true, cl);
            Object line = fieldTyped(k, "k", "bjpp").get(ycj);
            Method vertex = methodRet(bjpp, "n", bjpk, int.class);
            double[] km = new double[3];
            for (int i = 0; i + 1 < steps.length; i++) {
                // Google marks each step that runs on a toll road with a TOLL (2) / PARTIAL_TOLL (3) notice.
                boolean toll = false;
                Object ns = notes.get(steps[i]);
                if (ns instanceof java.util.List) {
                    for (Object n : (java.util.List<?>) ns) {
                        int t = noteType.getInt(n);
                        if (t == 2 || t == 3) toll = true;
                    }
                }
                if (!toll) continue;
                Object q = cue.invoke(steps[i]);
                String road = q == null ? null : (String) cueName.invoke(q);
                int from = off.getInt(steps[i]), to = off.getInt(steps[i + 1]);
                if (to <= from) continue;
                // A step can cross a border (e.g. 225 km of A9 starting at La Jonquera): split it in up to 24 pieces.
                int stride = Math.max(1, (to - from + 23) / 24);
                for (int v = from; v < to; v += stride) {
                    int w = Math.min(to, v + stride);
                    double m = (Double) cum.invoke(ycj, w) - (Double) cum.invoke(ycj, v);
                    Object p = vertex.invoke(line, (v + w) / 2);
                    if (p == null || m <= 0) continue;
                    double la = (Double) lat.invoke(p), lo = (Double) lng.invoke(p);
                    for (int f = 0; f < TOLL_FIXED.length; f++) {
                        if (!fixed[f] && Math.abs(la - TOLL_FIXED[f][0]) < 0.08 && Math.abs(lo - TOLL_FIXED[f][1]) < 0.11) {
                            fixed[f] = true;
                            eur += TOLL_FIXED[f][2];
                        }
                    }
                    int c = country(la, lo);
                    if (c < 0) continue;
                    km[c] += m / 1000.0;
                    eur += m / 1000.0 * tollRate(c, road);
                }
            }
            if (eur < 0.5) return;
            String text = "~" + Math.round(eur) + " \u20ac";
            TOLLS.put(route, text);
            try {   // the phone trip card is built from the route's own TOLL notices
                Class<?> cqsl = Class.forName("cqsl", true, cl), cjdw = Class.forName("cjdw", true, cl);
                Object sum = methodRet(cqsl, "A", cjdw).invoke(route);
                Object list = fieldTyped(cjdw, "k", "cncl").get(sum);
                for (Object n : (java.util.List<?>) list) {
                    int t = noteType.getInt(n);
                    if (t == 2 || t == 3) TOLLS.put(n, text);
                }
            } catch (Throwable t) {
                Log.w(TAG, "toll notices: " + t);
            }
            Log.d(TAG, String.format(java.util.Locale.US, "toll estimate: ES %.0f km, FR %.0f km, IT %.0f km -> %s", km[0], km[1], km[2], text));
        } catch (Throwable t) {
            if (tollLogs < 5) {
                tollLogs++;
                Log.w(TAG, "toll estimate: " + t);
            }
        }
    }

    /** Start of rhf.t(rfu) (per-leg toll prices for the car card): our estimate, or null to let Maps answer. */
    public static java.util.List<String> tollOverride(Object rfu) {
        try {
            if (rfu == null || TOLLS.isEmpty()) return null;
            Class<?> cqsl = Class.forName("cqsl", true, EvBridge.class.getClassLoader());
            Object route = methodRet(rfu.getClass(), "p", cqsl).invoke(rfu);
            String text = route == null ? null : TOLLS.get(route);
            return text == null ? null : java.util.Collections.singletonList(text);
        } catch (Throwable t) {
            return null;
        }
    }

    /** End of wfn.<init> (phone trip card toll notice). The estimate is shown by phoneBatteryNotice instead. */
    public static String phoneToll(Object cjcb, String text) {
        return text;
    }

    private static final java.util.Map<Object, Object> NOTICE_ROUTE =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<Object, Object>());

    /** Start of wfd.<init>(zlf, cqsl) (phone trip card battery notice): remember which route it belongs to. */
    public static void phoneBatteryNoticeRoute3(Object wfd, Object zlf, Object route) {
        if (wfd != null && route != null) NOTICE_ROUTE.put(wfd, route);
    }

    /**
     * End of wfd.g() (text of the battery notice, "20% on arrival" / "Multiple charges needed"): the same text
     * plus the toll estimate. Maps drops its own toll notice from that row on long
     * trips, the battery one stays.
     */
    public static CharSequence phoneBatteryNotice(CharSequence cur) {
        try {
            if (cur == null || cur.length() == 0 || cur.toString().contains("€")) return cur;
            // g() has a single register, so only its text reaches us: find the notice that owns it.
            Object route = null;
            Field df = null;
            synchronized (NOTICE_ROUTE) {
                for (java.util.Map.Entry<Object, Object> e : NOTICE_ROUTE.entrySet()) {
                    Object k = e.getKey();
                    if (k == null) continue;
                    if (df == null) df = fieldTyped(k.getClass(), "d", "java.lang.CharSequence");
                    if (df.get(k) == cur) {
                        route = e.getValue();
                        break;
                    }
                }
            }
            String est = route == null ? null : TOLLS.get(route);
            if (est == null && route != null) {   // another copy of the route proto: look its toll notices up
                ClassLoader cl = EvBridge.class.getClassLoader();
                Class<?> cqsl = Class.forName("cqsl", true, cl), cjdw = Class.forName("cjdw", true, cl);
                Object list = fieldTyped(cjdw, "k", "cncl").get(methodRet(cqsl, "A", cjdw).invoke(route));
                for (Object n : (java.util.List<?>) list) {
                    est = TOLLS.get(n);
                    if (est != null) break;
                }
            }
            if (est == null) return cur;
            return android.text.TextUtils.concat(cur, " · pedaggi " + est);
        } catch (Throwable t) {
            Log.w(TAG, "toll on battery notice: " + t);
            return cur;
        }
    }

    /**
     * Start of xlo.a(bhhr) (text getters of the phone's expanded directions sheet). Getter 6 on a toll notice
     * row is "This route has tolls.": the same text plus our estimate. Null lets Maps answer.
     */
    public static Object sheetToll(Object xlo, Object vm) {
        try {
            if (vm == null || TOLLS.isEmpty() || !"atuw".equals(vm.getClass().getName())) return null;
            if (fieldTyped(xlo.getClass(), "$cid", "int").getInt(xlo) != 6) return null;
            Class<?> k = vm.getClass();
            if (fieldTyped(k, "b", "java.lang.Object").get(vm) != null) return null;   // the server sent a price
            Object notice = fieldTyped(k, "e", "java.lang.Object").get(vm);
            String est = notice == null ? null : TOLLS.get(notice);
            if (est == null) return null;
            Field hf = notice.getClass().getDeclaredField("h");
            hf.setAccessible(true);
            Object text = hf.get(notice);
            if (!(text instanceof String) || ((String) text).contains("€")) return null;
            return text + " Stima: " + est;
        } catch (Throwable t) {
            return null;
        }
    }

    // ---- car screen: two rows of ours in Maps' Settings (gear icon), built in tyj.a(rgr)

    private static volatile Object settingsTyj;   // tyj
    private static volatile Object settingsUvu;   // uvu (screen navigator) of the settings dialog

    /** Start of tyj.a(rgr). */
    public static void onSettingsBuild(Object tyj, Object rgr) {
        try {
            settingsTyj = tyj;
            settingsUvu = rgr.getClass().getField("b").get(rgr);
        } catch (Throwable t) {
            Log.w(TAG, "onSettingsBuild: " + t);
        }
    }

    /** Before tyi.a = list: append "Trip planner" (switch) and "Batteria attuale" (opens Maps' battery editor). */
    public static Object settingsRows(Object list) {
        try {
            final ClassLoader cl = EvBridge.class.getClassLoader();
            java.util.List<Object> rows = new java.util.ArrayList<>((java.util.Collection<?>) list);
            Class<?> cqsc = Class.forName("cqsc", true, cl);
            Constructor<?> item = cqsc.getConstructor(int.class, Object.class);
            Class<?> bwhm = Class.forName("bwhm", true, cl);
            Class<?> uat = Class.forName("uat", true, cl);
            Class<?> bxyl = Class.forName("bxyl", true, cl);
            Class<?> bhoc = Class.forName("bhoc", true, cl);

            java.lang.reflect.InvocationHandler h = new java.lang.reflect.InvocationHandler() {
                @Override public Object invoke(Object proxy, Method m, Object[] args) {
                    String n = m.getName();
                    if (n.equals("equals")) return proxy == args[0];
                    if (n.equals("hashCode")) return System.identityHashCode(proxy);
                    if (n.equals("toString")) return "AvengerTripPlanner";
                    if (m.getReturnType() == void.class) {              // uat.a(boolean)
                        if (args != null && args.length == 1 && args[0] instanceof Boolean) setTripPlanner((Boolean) args[0]);
                        return null;
                    }
                    if (m.getReturnType() == boolean.class) return Boolean.FALSE;
                    return Boolean.valueOf(tripPlanner());              // bwhm.vs()
                }
            };
            Object state = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{bwhm}, h);
            Object listener = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{uat}, h);
            Object toggle = Class.forName("uau", true, cl)
                    .getConstructor(bwhm, uat, bxyl, CharSequence.class, CharSequence.class, int.class)
                    .newInstance(state, listener, null, "Trip planner", "Aggiunge da solo le soste di ricarica", 0);
            int at = Math.min(1, rows.size());   // right after "Guidance audio", visible without scrolling
            rows.add(at, item.newInstance(1, toggle));

            final StringBuilder sub = new StringBuilder();
            int pct = currentPct();
            sub.append(pct < 0 ? "Non impostata" : pct + " %");
            final Object[] rowRef = new Object[1];
            Runnable open = new Runnable() {
                @Override public void run() {
                    openBatteryEditor(new Runnable() {
                        @Override public void run() {
                            try {
                                int p2 = currentPct();
                                sub.setLength(0);
                                sub.append(p2 < 0 ? "Non impostata" : p2 + " %");
                                Class<?> bhhr = Class.forName("bhhr", true, cl);
                                setRowSubtitle(rowRef[0], sub.toString());
                                Class.forName("bhhy", true, cl).getMethod("a", bhhr).invoke(null, rowRef[0]);
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                }
            };
            Object battery = Class.forName("uar", true, cl)
                    .getConstructor(CharSequence.class, Runnable.class, CharSequence.class, bhoc, bxyl)
                    .newInstance("Batteria attuale", open, sub, null, null);
            rowRef[0] = battery;
            rows.add(at + 1, item.newInstance(3, battery));

            // "Rete di ricarica": each tap moves to the next network of the list.
            final StringBuilder net = new StringBuilder(chargingNetwork() == null ? NETWORKS[0] : chargingNetwork());
            final Object[] netRef = new Object[1];
            Runnable next = new Runnable() {
                @Override public void run() {
                    try {
                        int i = 0;
                        for (int k = 0; k < NETWORKS.length; k++) if (NETWORKS[k].contentEquals(net)) i = k;
                        i = (i + 1) % NETWORKS.length;
                        setChargingNetwork(i == 0 ? null : NETWORKS[i]);
                        net.setLength(0);
                        net.append(NETWORKS[i]);
                        Class<?> bhhr = Class.forName("bhhr", true, cl);
                        setRowSubtitle(netRef[0], net.toString());
                        Class.forName("bhhy", true, cl).getMethod("a", bhhr).invoke(null, netRef[0]);
                    } catch (Throwable t) {
                        Log.w(TAG, "network row: " + t);
                    }
                }
            };
            Object netRow = Class.forName("uar", true, cl)
                    .getConstructor(CharSequence.class, Runnable.class, CharSequence.class, bhoc, bxyl)
                    .newInstance("Rete di ricarica", next, net, null, null);
            netRef[0] = netRow;
            rows.add(at + 2, item.newInstance(3, netRow));

            Class<?> il = Class.forName("com.google.common.collect.ImmutableList", true, cl);
            return il.getMethod("copyOf", java.util.Collection.class).invoke(null, rows);
        } catch (Throwable t) {
            Log.w(TAG, "settingsRows: " + t);
            return list;
        }
    }

    /** A settings row (uar) keeps its subtitle in a holder (tyg.a); the binder skips an unchanged object, so swap it. */
    private static void setRowSubtitle(Object row, String text) {
        try {
            for (Field f : row.getClass().getDeclaredFields()) {
                if (!f.getType().getName().equals("bwhm")) continue;
                f.setAccessible(true);
                Object holder = f.get(row);
                if (holder == null) continue;
                for (Field h : holder.getClass().getDeclaredFields()) {
                    if (h.getType() == CharSequence.class || h.getType() == Object.class) {
                        h.setAccessible(true);
                        h.set(holder, text);
                        return;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "row subtitle: " + t);
        }
    }

    /** Opens Maps' "Set starting battery" editor from the settings dialog; done runs after the driver confirms. */
    private static void openBatteryEditor(Runnable done) {
        try {
            ClassLoader cl = EvBridge.class.getClassLoader();
            Object ed = batteryEditor;
            if (ed == null) {
                // No route screen built yet: tyj.u (siy) -> siy.a (now) -> now.b (nsu) -> nsu.at() = new rqp.
                Object tyj = settingsTyj;
                Object siy = findField(tyj.getClass(), "u").get(tyj);
                Object now = findField(siy.getClass(), "a").get(siy);
                Object nsu = findField(now.getClass(), "b").get(now);
                ed = nsu.getClass().getMethod("at").invoke(nsu);
                batteryEditor = ed;
            }
            Object uvu = settingsUvu;
            if (ed == null || uvu == null) return;
            Object qlo = Class.forName("qlo", true, cl).getField("a").get(null);
            Method e = ed.getClass().getMethod("e", Class.forName("uvu", true, cl), Class.forName("qlq", true, cl), Runnable.class);
            e.invoke(ed, uvu, qlo, done);
        } catch (Throwable t) {
            Log.e(TAG, "battery editor from settings failed", t);
        }
    }

    private static final String EV_MENU = "Auto elettrica";
    private static volatile java.lang.ref.WeakReference<android.view.Menu> lastMenu;
    private static volatile java.lang.ref.WeakReference<android.app.Activity> mapsActivity;

    /**
     * Before PopupMenu.show() in Maps' own code (the three-dot menu of the directions screen): append
     * "Auto elettrica", which opens the battery / trip planner / charging network dialog.
     */
    public static void onPopupMenu(Object popup) {
        try {
            if (!(popup instanceof android.widget.PopupMenu)) return;
            java.lang.ref.WeakReference<android.app.Activity> ref = mapsActivity;
            final android.app.Activity a = ref == null ? null : ref.get();
            if (a == null) return;
            android.view.Menu m = ((android.widget.PopupMenu) popup).getMenu();
            if (m.size() < 4) return;   // small context menus are left alone
            int id = a.getResources().getIdentifier("directions_header_preference_action_button", "id", a.getPackageName());
            android.view.View dir = id == 0 ? null : a.findViewById(id);
            if (dir == null || !dir.isShown()) return;   // only the three-dot menu of the directions screen
            for (int i = 0; i < m.size(); i++) {
                if (EV_MENU.contentEquals(String.valueOf(m.getItem(i).getTitle()))) return;
            }
            lastMenu = new java.lang.ref.WeakReference<>(m);
            final java.lang.ref.WeakReference<android.app.Activity> weak = new java.lang.ref.WeakReference<>(a);
            m.add(EV_MENU).setOnMenuItemClickListener(new android.view.MenuItem.OnMenuItemClickListener() {
                @Override public boolean onMenuItemClick(android.view.MenuItem item) {
                    android.app.Activity act = weak.get();
                    if (act != null) askBattery(act);
                    return true;
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "EV menu item not added: " + t);
        }
    }

    /**
     * After the dialog changed something while a route is on screen: run Maps' own "Refresh" entry of the
     * directions three-dot menu (string id MANUAL_REFRESH_ACTION_TEXT), so the route is requested again with
     * the new battery / network / planner setting.
     */
    private static volatile java.lang.ref.WeakReference<Object> directionsState;   // wqz

    /** wqz.<init>, right after super(): the phone's directions request state (start battery in wqz.h). */
    public static void onDirectionsState(Object wqz) {
        directionsState = new java.lang.ref.WeakReference<>(wqz);
    }

    /**
     * Makes Maps request the route on screen again, the way its own "Start with N% charge" editor does: the
     * request is rebuilt whenever wqz.h (start battery chosen by the driver) changes. Maps' "Refresh" entry is
     * not enough, it repeats the request with the start battery it already had.
     */
    private static boolean restartDirections() {
        try {
            java.lang.ref.WeakReference<Object> ref = directionsState;
            Object wqz = ref == null ? null : ref.get();
            int pct = currentPct();
            if (wqz == null || pct < 0) return false;
            Object h = fieldTyped(wqz.getClass(), "h", "bnjr").get(wqz);
            Method set = methodRet(h.getClass(), "c", void.class, Object.class);
            Object was = methodRet(h.getClass(), "vs", Object.class).invoke(h);
            Integer now = Integer.valueOf(pct);
            if (now.equals(was)) set.invoke(h, (Object) null);   // same value: clear first so the change is seen
            set.invoke(h, now);
            Log.i(TAG, "directions restarted with start battery " + pct + "% (was " + was + ")");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "directions restart failed: " + t);
            return false;
        }
    }

    private static void refreshRoute(android.app.Activity activity) {
        final java.lang.ref.WeakReference<android.app.Activity> weak = new java.lang.ref.WeakReference<>(activity);
        MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    final android.app.Activity a = weak.get();
                    java.lang.ref.WeakReference<android.view.Menu> ref = lastMenu;
                    android.view.Menu m = ref == null ? null : ref.get();
                    if (m == null || a == null || a.isFinishing() || a.isDestroyed()) return;
                    int id = a.getResources().getIdentifier("directions_header_preference_action_button", "id", a.getPackageName());
                    android.view.View dir = id == 0 ? null : a.findViewById(id);
                    if (dir == null || !dir.isShown()) return;   // not on the directions screen any more
                    if (restartDirections()) return;
                    for (int i = 0; i < m.size(); i++) {
                        int iid = m.getItem(i).getItemId();
                        String name;
                        try {
                            name = a.getResources().getResourceEntryName(iid);
                        } catch (Throwable ignored) {
                            continue;
                        }
                        if ("MANUAL_REFRESH_ACTION_TEXT".equals(name)) {
                            boolean done = m.performIdentifierAction(iid, 0);
                            Log.i(TAG, "route refresh after settings change: " + done);
                            return;
                        }
                    }
                    Log.w(TAG, "route refresh: Refresh entry not found");
                } catch (Throwable t) {
                    Log.w(TAG, "route refresh failed: " + t);
                }
            }
        }, 400);
    }

    /**
     * "Diagnostica" in the dialog. Nothing leaves the phone without an explicit confirmation: first a dialog says
     * what the text contains, then Android's share sheet lets the user pick (or cancel) the destination.
     * The text holds versions, settings and this app's own log lines; coordinates, e-mail addresses, phone numbers,
     * URLs and long numbers are masked. The system log is read only for this process (own PID), warnings/errors.
     */
    private static void confirmDiagnostics(android.app.Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final java.lang.ref.WeakReference<android.app.Activity> weak = new java.lang.ref.WeakReference<>(activity);
        new android.app.AlertDialog.Builder(activity)
                .setTitle("Condividere la diagnostica?")
                .setMessage("Verra' preparato un testo con: versione di Maps EV, Maps, Android e microG, modello del telefono, "
                        + "impostazioni EV (batteria, trip planner, rete) e righe di log di Maps EV. Posizioni, indirizzi e-mail, "
                        + "numeri di telefono e link vengono oscurati. Dopo scegli tu a chi mandarlo, oppure annulli.\n\n"
                        + "A diagnostics text (versions, EV settings, Maps EV log lines; locations, e-mails, phone numbers and "
                        + "links masked) will be prepared. You then choose where to send it, or cancel.")
                .setPositiveButton("Prepara", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        android.app.Activity act = weak.get();
                        if (act != null) shareDiagnostics(act);
                    }
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private static final java.util.regex.Pattern[] REDACT = {
            java.util.regex.Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"),           // e-mail
            java.util.regex.Pattern.compile("(?i)\\b(?:(?:https?|content|file)://|geo:)\\S+"),                   // links
            java.util.regex.Pattern.compile("-?\\d{1,3}\\.\\d{3,}\\s*[,;/ ]\\s*-?\\d{1,3}\\.\\d{3,}"),         // lat,lng
            java.util.regex.Pattern.compile("(?i)(?:lat|lng|lon|latitude|longitude)[=: ]+-?\\d+\\.\\d+"),     // lat=..
            java.util.regex.Pattern.compile("\\+?\\d[\\d \\-]{7,}\\d"),                                             // phone / ids
    };

    static String redact(String line) {
        String out = line;
        for (java.util.regex.Pattern p : REDACT) out = p.matcher(out).replaceAll("[hidden]");
        return out;
    }

    private static void shareDiagnostics(android.app.Activity activity) {
        final java.lang.ref.WeakReference<android.app.Activity> weak = new java.lang.ref.WeakReference<>(activity);
        final Context app = activity.getApplicationContext();
        // The main thread's stack is taken here, on the main thread's own caller side, before the worker starts.
        final java.util.Map<Thread, StackTraceElement[]> stacks = Thread.getAllStackTraces();
        BG.execute(new Runnable() {
            @Override public void run() {
                final StringBuilder out = new StringBuilder();
                final char nl = (char) 10;
                try {
                    android.content.pm.PackageManager pm = app.getPackageManager();
                    out.append("Maps EV v").append(VERSION).append(" / Maps ").append(pm.getPackageInfo(app.getPackageName(), 0).versionName)
                            .append(", Android ").append(Build.VERSION.RELEASE).append(", ").append(Build.MODEL).append(nl);
                    String gms = "not installed";
                    try {
                        android.content.pm.PackageInfo g = pm.getPackageInfo("app.revanced.android.gms", 0);
                        gms = g.versionName + " (" + g.versionCode + ")";
                    } catch (Throwable ignored) { }
                    out.append("microG: ").append(gms).append(nl);
                    out.append("state: battery ").append(currentPct()).append("%, planner ").append(tripPlanner())
                            .append(", network ").append(chargingNetwork()).append(", networks loaded ")
                            .append(netNames == null ? 0 : netNames.size()).append(", token ")
                            .append(tokenUnset() ? "not set" : "set").append(nl);
                } catch (Throwable t) {
                    out.append("header failed: ").append(t).append(nl);
                }
                out.append(nl).append("-- EvBridge (seconds since app start)").append(nl);
                java.util.List<String> ours = Log.lines();
                int from = 0, size = 0;
                for (int i = ours.size() - 1; i >= 0; i--) {   // newest lines win when the text gets long
                    size += ours.get(i).length() + 1;
                    if (size > 30000) { from = i + 1; break; }
                }
                for (int i = from; i < ours.size(); i++) out.append(redact(ours.get(i))).append(nl);

                out.append(nl).append("-- threads: ").append(stacks.size()).append(nl);
                try {
                    for (java.util.Map.Entry<Thread, StackTraceElement[]> e : stacks.entrySet()) {
                        Thread th = e.getKey();
                        boolean main = th == Looper.getMainLooper().getThread();
                        if (!main && th.getState() != Thread.State.BLOCKED) continue;
                        out.append(th.getName()).append(' ').append(th.getState()).append(nl);
                        StackTraceElement[] st = e.getValue();
                        for (int i = 0; i < st.length && i < (main ? 30 : 12); i++) out.append("  ").append(st[i]).append(nl);
                    }
                } catch (Throwable t) {
                    out.append("threads failed: ").append(t).append(nl);
                }

                out.append(nl).append("-- system log, this process only, warnings/errors (often empty)").append(nl);
                try {
                    Process p = Runtime.getRuntime().exec(new String[] {"logcat", "-d", "-v", "time", "-t", "4000",
                            "--pid=" + android.os.Process.myPid(), "*:W"});
                    java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
                    java.util.ArrayDeque<String> keep = new java.util.ArrayDeque<>();
                    int kept = 0;
                    String line;
                    while ((line = r.readLine()) != null) {
                        if (line.contains(TAG)) continue;   // already above
                        if (line.length() > 300) line = line.substring(0, 300);
                        line = redact(line);
                        keep.add(line);
                        kept += line.length() + 1;
                        while (kept > 12000) kept -= keep.poll().length() + 1;
                    }
                    r.close();
                    for (String l : keep) out.append(l).append(nl);
                } catch (Throwable t) {
                    out.append("log not readable: ").append(t).append(nl);
                }
                android.util.Log.i(TAG, "diagnostics: " + out.length() + " chars, " + ours.size() + " own lines");
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        android.app.Activity a = weak.get();
                        if (a == null || a.isFinishing() || a.isDestroyed()) return;   // user left: nothing is shared
                        try {
                            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                                    .putExtra(Intent.EXTRA_SUBJECT, "Maps EV diagnostica")
                                    .putExtra(Intent.EXTRA_TEXT, out.toString());
                            a.startActivity(Intent.createChooser(send, "Invia diagnostica"));
                        } catch (Throwable t) {
                            Log.w(TAG, "diagnostics share failed: " + t);
                        }
                    }
                });
            }
        });
    }

    private static void askBattery(final android.app.Activity a) {
        try {
            if (a.isFinishing() || a.isDestroyed()) return;
            int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
            android.widget.LinearLayout box = new android.widget.LinearLayout(a);
            box.setOrientation(android.widget.LinearLayout.VERTICAL);
            box.setPadding(pad, pad / 2, pad, 0);

            android.widget.TextView l1 = new android.widget.TextView(a);
            l1.setText("Batteria attuale (%)");
            box.addView(l1);
            final android.widget.EditText input = new android.widget.EditText(a);
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(3)});
            int now = currentPct();
            input.setHint(now >= 0 ? "Ora: " + now + " %" : "0-100");
            box.addView(input);

            final android.widget.Switch planner = new android.widget.Switch(a);
            planner.setText("Trip planner: aggiungi da solo le soste di ricarica");
            planner.setChecked(tripPlanner());
            planner.setPadding(0, pad / 2, 0, pad / 2);
            box.addView(planner);

            android.widget.TextView l2 = new android.widget.TextView(a);
            l2.setText("Rete di ricarica preferita");
            box.addView(l2);
            final android.widget.Spinner network = new android.widget.Spinner(a);
            final String[] names = networkNames();
            network.setAdapter(new android.widget.ArrayAdapter<>(a, android.R.layout.simple_spinner_dropdown_item, names));
            final String cur = chargingNetwork();
            for (int i = 0; i < names.length; i++) if (names[i].equals(cur)) network.setSelection(i);
            box.addView(network);

            final boolean plannerWas = planner.isChecked();
            new android.app.AlertDialog.Builder(a)
                    .setTitle("Auto elettrica  ·  v" + VERSION)
                    .setView(box)
                    .setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
                        @Override public void onClick(android.content.DialogInterface d, int w) {
                            boolean changed = planner.isChecked() != plannerWas;
                            setTripPlanner(planner.isChecked());
                            int sel = network.getSelectedItemPosition();
                            String pick = sel <= 0 ? null : names[sel];
                            if (pick == null ? cur != null : !pick.equals(cur)) {
                                setChargingNetwork(pick);
                                changed = true;
                            }
                            String txt = input.getText().toString().trim();
                            if (txt.isEmpty()) {
                                if (changed) refreshRoute(a);
                                return;
                            }
                            try {
                                float pct = Float.parseFloat(txt);
                                if (pct < 0f || pct > 100f) throw new NumberFormatException();
                                setManualPct(pct);
                                refreshRoute(a);
                                android.widget.Toast.makeText(a, "Batteria di partenza: " + Math.round(pct) + " %",
                                        android.widget.Toast.LENGTH_SHORT).show();
                            } catch (NumberFormatException e) {
                                android.widget.Toast.makeText(a, "Batteria: scrivi un numero da 0 a 100", android.widget.Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton("Annulla", null)
                    .setNeutralButton("Diagnostica", new android.content.DialogInterface.OnClickListener() {
                        @Override public void onClick(android.content.DialogInterface d, int w) {
                            confirmDiagnostics(a);
                        }
                    })
                    .show();
        } catch (Throwable t) {
            Log.e(TAG, "battery dialog failed", t);
        }
    }

    // ---------------------------------------------------------------- car sensors (head unit)

    private static volatile int lastCapacity = DEFAULT_CAPACITY_WH;
    private static volatile long carMs;            // last battery/fuel % from the head unit
    private static volatile boolean carToastShown;
    private static final int[] EXTRA_SENSORS = {4, 5, 10};   // gms car: ODOMETER, FUEL_LEVEL, ENVIRONMENT
    private static final android.util.SparseArray<String> lastSensor = new android.util.SparseArray<>();
    private static final String K_SENSORS = "car_sensors";

    static boolean carFresh() {
        return carMs > 0 && System.currentTimeMillis() - carMs < FRESH_MS;
    }

    /** End of pyi.<init>: add listeners for sensors Maps does not use (registered when the car connects). */
    private static volatile Object sensorHub;      // pyi
    private static volatile Object sensorMgrSeen;  // besz we already checked

    /** From poll(): once Maps has the CarSensorManager (pyi.f), log what the car supports and
     *  (re)register our listeners with pyi.d(besz, pyj) for the sensors it has. */
    private static void checkSensors() {
        Object hub = sensorHub;
        if (hub == null) return;
        try {
            Field ff = hub.getClass().getDeclaredField("f");
            ff.setAccessible(true);
            Object besz = ff.get(hub);
            if (besz == null || besz == sensorMgrSeen) return;
            sensorMgrSeen = besz;
            Field cf = hub.getClass().getDeclaredField("c");
            cf.setAccessible(true);
            Object map = cf.get(hub);
            Method get = map.getClass().getMethod("p", int.class);
            Class<?> pyj = Class.forName("pyj", true, EvBridge.class.getClassLoader());
            Method d = hub.getClass().getMethod("d", besz.getClass(), pyj);
            for (int type : EXTRA_SENSORS) {
                Object l = get.invoke(map, type);
                if (l == null) continue;
                try {
                    d.invoke(hub, besz, l);
                } catch (Throwable t) {
                    Log.w(TAG, "sensor " + type + " register failed: " + t.getCause());
                }
            }
            Log.i(TAG, "car sensor manager ready; listeners (re)registered");
        } catch (Throwable t) {
            Log.e(TAG, "sensor check failed", t);
        }
    }

    public static void onSensorHub(Object pyi) {
        sensorHub = pyi;
        try {
            Field cf = pyi.getClass().getDeclaredField("c");
            cf.setAccessible(true);
            Object map = cf.get(pyi);
            Class<?> pyj = Class.forName("pyj", true, EvBridge.class.getClassLoader());
            Method has = map.getClass().getMethod("c", int.class);
            Method put = map.getClass().getMethod("a", int.class, Object.class);
            for (final int type : EXTRA_SENSORS) {
                if ((Boolean) has.invoke(map, type)) continue;
                Object proxy = java.lang.reflect.Proxy.newProxyInstance(EvBridge.class.getClassLoader(), new Class<?>[]{pyj},
                        new java.lang.reflect.InvocationHandler() {
                            @Override
                            public Object invoke(Object self, Method m, Object[] args) {
                                switch (m.getName()) {
                                    case "b": return type;
                                    case "hashCode": return System.identityHashCode(self);
                                    case "equals": return self == args[0];
                                    case "toString": return "EvBridgeSensor" + type;
                                    default: return null;   // c(event): handled in onCarSensorMessage; d(); nW()
                                }
                            }
                        });
                put.invoke(map, type, proxy);
            }
            Log.i(TAG, "car sensor listeners added: odometer, fuel, environment");
        } catch (Throwable t) {
            Log.e(TAG, "pyi sensor hook failed", t);
        }
    }

    /** Start of besy.handleMessage: every CarSensorEvent from the head unit. */
    public static void onCarSensorMessage(android.os.Message msg) {
        try {
            if (msg.what != 0 || msg.obj == null) return;
            Object ev = msg.obj;
            Class<?> c = ev.getClass();
            int type = c.getField("b").getInt(ev);
            float[] f = (float[]) c.getField("d").get(ev);
            byte[] b = (byte[]) c.getField("e").get(ev);
            String v = "type=" + type + " f=" + java.util.Arrays.toString(f)
                    + (b != null && b.length > 0 && b.length <= 64 ? " b=" + java.util.Arrays.toString(b) : (b != null ? " b[" + b.length + "]" : ""));
            if (!v.equals(lastSensor.get(type))) {
                // Location/speed/accel/gyro change constantly: log those only once.
                boolean noisy = type == 2 || type == 13 || type == 18 || type == 19 || type == 20;
                if (!noisy || lastSensor.get(type) == null) {
                    Log.i(TAG, "car sensor " + v);
                    storeSensor(type, v);
                }
                lastSensor.put(type, v);
            }
            if (type == 5 && f != null && f.length > 0 && f[0] >= 0f && f[0] <= 100f) onCarBattery(f[0]);
        } catch (Throwable t) {
            Log.e(TAG, "car sensor read failed", t);
        }
    }

    /** Fuel level % from the head unit (on a BEV: battery %). Top precedence while fresh. */
    private static void onCarBattery(final float pct) {
        int wh = Math.round(pct / 100f * lastCapacity);
        carMs = System.currentTimeMillis();
        boolean wasManual = manualMode();
        bcastWh = wh;
        bcastMs = carMs;
        bcastAnyAge = false;
        storeWh(wh);
        if (wasManual) applyVemZero();
        if (chosenWh() == wh && wh != ourSetWh) setBatteryWh(wh);
        lastWh = chosenWh();
        pushLive();
        if (!carToastShown && appContext != null) {
            carToastShown = true;
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    android.widget.Toast.makeText(appContext, "Batteria da auto: " + Math.round(pct) + "%",
                            android.widget.Toast.LENGTH_LONG).show();
                }
            });
            Log.i(TAG, "Batteria da auto: " + pct + "%");
        }
    }

    private static void storeSensor(int type, String v) {
        SharedPreferences p = prefs();
        if (p == null) return;
        String all = p.getString(K_SENSORS, "");
        StringBuilder sb = new StringBuilder();
        for (String line : all.split("\n")) {
            if (line.isEmpty() || line.startsWith("type=" + type + " ")) continue;
            sb.append(line).append('\n');
        }
        sb.append(v).append(" @").append(new java.util.Date());
        p.edit().putString(K_SENSORS, sb.toString()).apply();
    }

    // ---- Car App Library hardware host ("hardware"): EnergyLevel / EnergyProfile / Mileage from the head unit.
    // Called by the native-navigation adapter (gearslip NativeCarService.create) with the ICarHost binder.
    // Wire: ICarHost.getHost=3 ("hardware"); ICarHardwareHost get=2 / subscribe=3 (int type, Bundleable params, ICarHardwareResult);
    // ICarHardwareResult.onCarHardwareResult=2 (int type, boolean supported, Bundleable result, IOnDoneCallback).
    private static final int HW_ENERGY_PROFILE = 2, HW_ENERGY_LEVEL = 4, HW_MILEAGE = 6;
    private static volatile android.os.IBinder hwResult;

    public static void onCarHost(android.os.IBinder host) {
        try {
            android.os.IBinder hw = transactBinder(host, "androidx.car.app.ICarHost", 3, "hardware");
            if (hw == null) { Log.w(TAG, "car host: no hardware service"); return; }
            if (hwResult == null) hwResult = new HwResult();
            hwCall(hw, 2, HW_ENERGY_PROFILE);
            hwCall(hw, 3, HW_ENERGY_LEVEL);
            hwCall(hw, 3, HW_MILEAGE);
            Log.i(TAG, "car hardware: subscribed energy level / mileage, asked energy profile");
        } catch (Throwable t) {
            Log.e(TAG, "car hardware subscribe failed", t);
            storeSensor(-1, "type=-1 car hardware failed: " + t);
        }
    }

    private static android.os.IBinder transactBinder(android.os.IBinder target, String desc, int code, String arg) throws Exception {
        android.os.Parcel d = android.os.Parcel.obtain(), r = android.os.Parcel.obtain();
        try {
            d.writeInterfaceToken(desc);
            d.writeString(arg);
            target.transact(code, d, r, 0);
            r.readException();
            return r.readStrongBinder();
        } finally { d.recycle(); r.recycle(); }
    }

    private static void hwCall(android.os.IBinder hw, int code, int type) {
        android.os.Parcel d = android.os.Parcel.obtain(), r = android.os.Parcel.obtain();
        try {
            d.writeInterfaceToken("androidx.car.app.hardware.ICarHardwareHost");
            d.writeInt(type);
            d.writeInt(0);                      // Bundleable params = null
            d.writeStrongBinder(hwResult);
            hw.transact(code, d, r, 0);
            if (r.dataSize() > 0) r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "car hardware call " + code + "/" + type + " failed: " + t);
            storeSensor(-100 - type, "type=" + (-100 - type) + " hardware " + type + " failed: " + t);
        } finally { d.recycle(); r.recycle(); }
    }

    private static final class HwResult extends android.os.Binder {
        static final String D = "androidx.car.app.hardware.ICarHardwareResult";
        HwResult() { attachInterface(null, D); }
        @Override
        protected boolean onTransact(int code, android.os.Parcel data, android.os.Parcel reply, int flags) {
            if (code == INTERFACE_TRANSACTION) { if (reply != null) reply.writeString(D); return true; }
            try {
                data.enforceInterface(D);
                if (code == 16777215) { if (reply != null) { reply.writeNoException(); reply.writeInt(1); } return true; }
                if (code != 2) return false;
                int type = data.readInt();
                boolean supported = data.readInt() != 0;
                android.os.Bundle res = data.readInt() == 0 ? null : data.readBundle(EvBridge.class.getClassLoader());
                android.os.IBinder done = data.readStrongBinder();
                onHardware(type, supported, res);
                if (reply != null) reply.writeNoException();
                if (done != null) {
                    android.os.Parcel d = android.os.Parcel.obtain(), r = android.os.Parcel.obtain();
                    try {
                        d.writeInterfaceToken("androidx.car.app.IOnDoneCallback");
                        d.writeInt(0);
                        done.transact(2, d, r, 0);
                    } finally { d.recycle(); r.recycle(); }
                }
            } catch (Throwable t) {
                Log.e(TAG, "car hardware result failed", t);
            }
            return true;
        }
    }

    private static void onHardware(int type, boolean supported, android.os.Bundle res) {
        String dump = res == null ? "null" : flat(res, new StringBuilder(), "").toString();
        String v = "type=hw" + type + " supported=" + supported + " " + dump;
        String key = v.replaceAll("mTimestampMillis\\.tag_value=\\d+ ", "");
        if (!key.equals(lastSensor.get(1000 + type))) {
            lastSensor.put(1000 + type, key);
            Log.i(TAG, "car hardware " + v);
            storeSensor(1000 + type, v);
        }
        if (type == HW_ENERGY_LEVEL && res != null) {
            Object pct = find(res, "mBatteryPercent");
            if (!(pct instanceof Number)) pct = find(res, "mFuelPercent");
            if (pct instanceof Number) {
                final float f = ((Number) pct).floatValue();
                if (f >= 0f && f <= 100f) MAIN.post(new Runnable() { @Override public void run() { onCarBattery(f); } });
            }
        }
    }

    /** "k=v" pairs of a Bundler tree (keys shortened to the field name). */
    private static StringBuilder flat(android.os.Bundle b, StringBuilder sb, String prefix) {
        String cls = b.getString("tag_class_name", "");
        for (String k : b.keySet()) {
            Object o = b.get(k);
            String name = k.startsWith(cls) && !cls.isEmpty() ? k.substring(cls.length()) : k;
            if (name.equals("tag_class_name") || name.equals("tag_class_type")) continue;
            if (o instanceof android.os.Bundle) flat((android.os.Bundle) o, sb, prefix + name + ".");
            else sb.append(prefix).append(name).append('=').append(o).append(' ');
        }
        return sb;
    }

    /** Value of field `name` (a CarValue: its mValue) anywhere in a Bundler tree, as a primitive. */
    private static Object find(android.os.Bundle b, String name) {
        for (String k : b.keySet()) {
            Object o = b.get(k);
            if (!(o instanceof android.os.Bundle)) continue;
            android.os.Bundle sub = (android.os.Bundle) o;
            if (k.endsWith(name)) {
                Object val = find(sub, "mValue");
                if (val != null) return val;
                return sub.get("tag_value");
            }
            if (k.endsWith("mValue") && sub.containsKey("tag_value")) {
                if (name.equals("mValue")) return sub.get("tag_value");
            }
            Object r = find(sub, name);
            if (r != null) return r;
        }
        return null;
    }

    // ---------------------------------------------------------------- Maps calls (reflection)

    private static void setBatteryWh(int wh) {
        Object repo = batteryRepo;
        if (repo == null) {
            pendingWh = wh;
            return;
        }
        try {
            if (!inhibited) {
                // aytv.d() only accepts a value while battery-level clearing is inhibited; Maps does this
                // around its own "add current battery" prompt. Inhibit once for the life of the process.
                Method inhibit = repo.getClass().getMethod(M_INHIBIT);
                inhibit.invoke(repo);
                inhibited = true;
            }
            Method set = repo.getClass().getMethod(M_SET_WH, int.class);
            ourSetWh = wh;
            set.invoke(repo, wh);
            pendingWh = -1;
        } catch (Throwable t) {
            Log.e(TAG, "aytv.d failed", t);
        }
    }

    private static void pushVem() {
        Object holder = vemHolder;
        Object vem = ownVem;
        if (holder == null || vem == null) return;
        try {
            Method set = holder.getClass().getMethod(M_SET_VEM, vem.getClass());
            set.invoke(holder, vem);
        } catch (Throwable t) {
            Log.e(TAG, "azus.e failed", t);
        }
    }

    /** Parses bytes as cbrq and builds ayse(PROVIDER, cbrq, stopwatch). False if they do not parse. */
    private static boolean setVemBytes(byte[] bytes) {
        Object parsed = parseVem(bytes);
        return parsed != null && applyVem(parsed, bytes);
    }

    /** Pure protobuf parse (no Maps state touched): safe on any thread. */
    private static Object parseVem(byte[] bytes) {
        try {
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> vemClass = Class.forName(CLS_VEM, true, cl);
            Class<?> base = Class.forName(CLS_PROTO_BASE, true, cl);
            Field def = vemClass.getDeclaredField(F_DEFAULT_INSTANCE);
            def.setAccessible(true);
            Object defaultInstance = def.get(null);
            Method parse = base.getMethod("parseFrom", base, byte[].class);
            Object parsed = parse.invoke(null, defaultInstance, bytes);
            String text = String.valueOf(parsed);
            Log.i(TAG, "VEM parsed (" + bytes.length + " bytes): "
                    + (text.length() > 600 ? text.substring(0, 600) + "..." : text));
            return parsed;
        } catch (Throwable t) {
            Log.e(TAG, "VEM does not parse as cbrq (" + bytes.length + " bytes)", t);
            return null;
        }
    }

    /** Main thread: installs a parsed model. */
    private static boolean applyVem(Object parsed, byte[] bytes) {
        try {
            cbrq = parsed;
            vemBytes = bytes;
            lastWh = chosenWh();
            pushLive();
            return ownVem != null || renewOwnVem();
        } catch (Throwable t) {
            Log.e(TAG, "VEM not applied", t);
            return false;
        }
    }

    /**
     * ayse(PROVIDER, cbrq, new bgrt(null, 3)) -- a fresh "since creation" stopwatch, as Maps' own demo
     * and fake profiles build it. Renewed on every EV_STATE so the model never looks stale.
     */
    private static boolean renewOwnVem() {
        Object model = cbrq;
        if (model == null) return false;
        try {
            ClassLoader cl = EvBridge.class.getClassLoader();
            Class<?> stopwatchClass = Class.forName(CLS_STOPWATCH, true, cl);
            Object stopwatch = stopwatchClass
                    .getDeclaredConstructor(Class.forName("j$.time.Duration", true, cl), int.class)
                    .newInstance(null, 3);
            Class<?> tsClass = Class.forName(CLS_VEM_TS, true, cl);
            Constructor<?> ctor = tsClass.getConstructor(String.class, model.getClass(), stopwatchClass);
            ownVem = ctor.newInstance(PROVIDER, model, stopwatch);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "cannot build ayse", t);
            return false;
        }
    }

    // ---------------------------------------------------------------- persistence

    private static SharedPreferences prefs() {
        Context c = appContext;
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Background thread: decode and parse the stored (or embedded) model, then apply it on the main thread. */
    private static void loadStoredVem(Context c) {
        String stored = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(K_VEM, null);
        if (stored != null) {
            try {
                if (loadVemInBackground(Base64.decode(stored, Base64.DEFAULT), "VEM restored from storage")) return;
            } catch (Throwable ignored) {
            }
        }
        String embedded = embeddedVem();
        if (embedded != null) {
            try {
                loadVemInBackground(Base64.decode(embedded, Base64.DEFAULT), "using the embedded default VEM");
            } catch (Throwable t) {
                Log.e(TAG, "embedded VEM is not base64", t);
            }
        }
    }

    private static boolean loadVemInBackground(final byte[] bytes, final String what) {
        final Object parsed = parseVem(bytes);
        if (parsed == null) return false;
        MAIN.post(new Runnable() {
            @Override public void run() {
                if (vemBytes != null) return;   // a companion model arrived meanwhile: it wins
                if (applyVem(parsed, bytes)) Log.i(TAG, what);
            }
        });
        return true;
    }

    static String embeddedVem() {
        StringBuilder sb = new StringBuilder();
        for (String part : DefaultVem.B64) sb.append(part);
        return sb.length() == 0 ? null : sb.toString();
    }

    private static void storeVem(byte[] bytes) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putString(K_VEM, Base64.encodeToString(bytes, Base64.NO_WRAP)).apply();
    }

    private static void storeWh(int wh) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(K_WH, wh).putLong(K_WH_TIME, bcastMs > 0 ? bcastMs : System.currentTimeMillis())
                .putBoolean(K_WH_ANY, bcastAnyAge).apply();
    }

    /** Last level from the companion if it is under 10 minutes old (e.g. Maps restarted mid-trip). */
    private static int restoreRecentWh() {
        SharedPreferences p = prefs();
        if (p == null) return -1;
        long t = dataTime(p.getLong(K_WH_TIME, 0), System.currentTimeMillis());
        restoredAnyAge = p.getBoolean(K_WH_ANY, false);
        if (!restoredAnyAge && System.currentTimeMillis() - t > 10 * 60 * 1000L) return -1;
        restoredMs = t;
        return p.getInt(K_WH, -1);
    }
}
