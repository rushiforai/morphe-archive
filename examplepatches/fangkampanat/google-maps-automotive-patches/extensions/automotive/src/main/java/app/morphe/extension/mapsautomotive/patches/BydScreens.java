package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;

import dalvik.system.PathClassLoader;

/**
 * The head-up display and the instrument cluster of a BYD car, through the car's own BYD classes by reflection. Known from
 * a Sealion 7 (DiLink 5.0, Android 11); a car without these functions (DiLink 3) gets no call at all. The Sealion 7 does
 * not have the classes among an app's own, so the car's framework files are looked through too.
 * <p>
 * The cluster shows navigation from one source at a time: {@link #CARD}, BYD's turn card fed with values, or
 * {@link #PICTURE}, what an app draws on the cluster's display. All calls are made on {@link HudCluster}'s thread: some
 * wait for the car between two steps. No road name in the log or the report.
 */
final class BydScreens {
    static final int PICTURE = 1, CARD = 3;
    static final int UNKNOWN = -999;
    /** What the cluster shows where navigation goes: another card the driver chose, the turn card, a small or full picture. */
    static final int MODE_OTHER = 1, MODE_CARD = 2, MODE_SMALL = 3, MODE_FULL = 4;

    private static final String TAG = HudCluster.TAG;
    private static final String HUD_CLASS = "android.hardware.bydauto.whud.BYDAutoWhudDevice";
    private static final String CLUSTER_CLASS = "android.hardware.bydauto.instrument.BYDAutoInstrumentDevice";
    private static final String[] HUD_PERMISSIONS = {"android.permission.BYDAUTO_WHUD_COMMON",
            "android.permission.BYDAUTO_WHUD_GET", "android.permission.BYDAUTO_WHUD_SET"};
    private static final String[] CLUSTER_PERMISSIONS = {"android.permission.BYDAUTO_INSTRUMENT_COMMON",
            "android.permission.BYDAUTO_INSTRUMENT_GET", "android.permission.BYDAUTO_INSTRUMENT_SET"};
    /** Where a BYD car keeps the classes that an app does not get by itself. */
    private static final String[] FOLDERS = {"/system/framework", "/system_ext/framework", "/product/framework", "/vendor/framework"};
    private static final Class<?> INT = int.class, LONG = long.class, TEXT = String.class;
    private static final Class<?>[] CARD_VALUES = {INT, INT, TEXT, TEXT, TEXT, INT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT,
            TEXT, TEXT, TEXT};
    /** These carry the next road's name or the distance to it: an error's text could repeat them. */
    private static final Set<String> PRIVATE = new HashSet<>(Arrays.asList("setNameNextRoad", "sendTbtSimpleNaviInfo",
            "setNextRoadDistanceUnitDataLen", "setEasyNavGuideInfo"));
    private static final long REFOCUS_MS = 10_000L, REOPEN_MS = 3_000L, RETRY_MS = 30_000L;
    private static final int REFOCUS_TIMES = 3;

    private final Context context;
    private final List<String> files = new CopyOnWriteArrayList<>();
    private volatile ClassLoader carClasses;
    private volatile Device hud, cluster;
    private volatile boolean hudReady, cardReady, pictureReady;
    private volatile int lastMode = UNKNOWN, lastFocus = UNKNOWN;
    /** What the cluster was asked for ({@link #CARD} or {@link #PICTURE}); 0 while its class does not open. */
    private int asked;
    private boolean cardFilled;
    private int refocused;
    private long refocusedAt, reopenedAt;

    BydScreens(Context context) {
        this.context = context.getApplicationContext();
    }

    /** One of BYD's device classes and its single instance, made at the first call. */
    private final class Device {
        final Class<?> type;
        final String[] permissions;
        final Map<String, Method> methods = new HashMap<>();
        // Read by the report from another thread.
        final Map<String, Integer> counts = new ConcurrentSkipListMap<>();
        final Map<String, String> results = new ConcurrentSkipListMap<>();
        final Set<String> logged = new HashSet<>();
        volatile Object instance;
        volatile String problem;
        long retryAt;

        Device(Class<?> type, String[] permissions) {
            this.type = type;
            this.permissions = permissions;
        }

        boolean has(String name, Class<?>... values) {
            try {
                methods.put(name, type.getMethod(name, values));
                return true;
            } catch (NoSuchMethodException | LinkageError error) {
                results.put(name, "missing");
                return false;
            }
        }

        Object call(String name, Object... values) {
            Method method = methods.get(name);
            if (method == null || !opened()) return null;
            String result;
            Object answer = null;
            try {
                answer = method.invoke(instance, values);
                result = String.valueOf(answer);
            } catch (Throwable error) {
                result = PRIVATE.contains(name) ? "failed" : BydEnergyReader.describe(error);
                if (logged.add(name + result)) ReportLog.w(TAG, name + ": " + result);
            }
            Integer count = counts.get(name);
            counts.put(name, count == null ? 1 : count + 1);
            results.put(name, result);
            return answer;
        }

        private boolean opened() {
            if (instance != null) return true;
            long now = SystemClock.elapsedRealtime();
            if (retryAt != 0 && now < retryAt) return false;
            retryAt = now + RETRY_MS;
            try {
                Method method;
                try {
                    method = type.getMethod("getInstance", Context.class);
                } catch (NoSuchMethodException error) {
                    method = null;
                }
                instance = method == null ? type.getMethod("getInstance").invoke(null)
                        : method.invoke(null, new BydGear.ReadContext(context, permissions));
                problem = instance == null ? "no instance" : null;
            } catch (Throwable error) {
                problem = BydEnergyReader.describe(error);
            }
            if (problem != null) ReportLog.w(TAG, type.getSimpleName() + " did not open: " + problem);
            return instance != null;
        }

        int number(String name) {
            Object answer = call(name);
            return answer instanceof Number ? ((Number) answer).intValue() : UNKNOWN;
        }

        JSONObject report() throws JSONException {
            JSONObject calls = new JSONObject();
            for (Map.Entry<String, String> result : results.entrySet()) {
                Integer count = counts.get(result.getKey());
                calls.put(result.getKey(), count == null ? result.getValue() : result.getValue() + " (" + count + ")");
            }
            return new JSONObject()
                    .put("from", from(this) ? "framework files" : "app")
                    .put("open", instance != null)
                    .put("problem", problem == null ? JSONObject.NULL : problem)
                    .put("calls", calls);
        }
    }

    /** Looks for the classes and their functions; opens nothing in the car. */
    void find() {
        hud = device(HUD_CLASS, HUD_PERMISSIONS);
        cluster = device(CLUSTER_CLASS, CLUSTER_PERMISSIONS);
        if (!(from(hud) || from(cluster))) carClasses = null;
        if (hud != null) {
            hudReady = hud.has("setNaviState", INT) & hud.has("setEasyNavGuideInfo", INT, LONG, INT);
            hud.has("setOverseasMapSupplier", INT);
            hud.has("setNextRoadDistanceUnitDataLen", TEXT);
            hud.has("setNameNextRoad", TEXT);
        }
        if (cluster != null) {
            boolean shows = cluster.has("requestMapFocus", INT) & cluster.has("setInsNaviDisplayMode", INT)
                    & cluster.has("sendNaviState", INT, INT) & cluster.has("sendNaviPresentationState", INT, INT);
            cardReady = cluster.has("sendTbtSimpleNaviInfo", CARD_VALUES) & shows;
            pictureReady = shows;
            cluster.has("abandonMapFocus", INT);
            cluster.has("sendAutoNaviStatus", INT);
            cluster.has("sendDestinationSetStatus", INT);
            cluster.has("getFocusMapType");
            cluster.has("getInsNaviDisplayMode");
        }
        ReportLog.i(TAG, "car: head-up display " + (hud == null ? "no class" : hudReady ? "yes" : "functions missing")
                + ", cluster " + (cluster == null ? "no class" : "turn card " + cardReady + ", picture " + pictureReady));
    }

    // Whether the class came from the car's framework files.
    private boolean from(Device device) {
        return device != null && carClasses != null && device.type.getClassLoader() == carClasses;
    }

    /** Whether the car's class opened; false without one. */
    boolean open(boolean ofHud) {
        Device device = ofHud ? hud : cluster;
        return device != null && device.instance != null;
    }

    boolean hud() {
        return hudReady;
    }

    boolean card() {
        return cardReady;
    }

    boolean picture() {
        return pictureReady;
    }

    private Device device(String name, String[] permissions) {
        Class<?> type = load(name);
        return type == null ? null : new Device(type, permissions);
    }

    private Class<?> load(String name) {
        ClassLoader own = BydScreens.class.getClassLoader();
        try {
            return Class.forName(name, false, own);
        } catch (ClassNotFoundException | LinkageError ignored) {
        }
        try {
            if (carClasses == null) {
                if (files.isEmpty()) addFiles();
                if (files.isEmpty()) return null;
                carClasses = new PathClassLoader(String.join(File.pathSeparator, files), own);
            }
            return Class.forName(name, false, carClasses);
        } catch (ClassNotFoundException | LinkageError | RuntimeException error) {
            return null;
        }
    }

    // The car's framework files: BYD's, then those of the platform under it ("ts", as in ts-framework.jar).
    private void addFiles() {
        List<String> platform = new ArrayList<>();
        for (String folder : FOLDERS) {
            File[] found = new File(folder).listFiles();
            if (found == null) continue;
            Arrays.sort(found);
            for (File file : found) {
                String name = file.getName().toLowerCase(Locale.ROOT);
                if (!name.endsWith(".jar") || !file.canRead()) continue;
                if (name.contains("byd") || name.contains("auto") || name.contains("car")) files.add(file.getPath());
                else if (name.startsWith("ts")) platform.add(file.getPath());
            }
        }
        files.addAll(platform);
    }

    // Head-up display: its navigation state is 2 while it shows a turn and 4 when it ends; 10 stands for a foreign map app.

    void startHud() {
        hud.call("setNaviState", 2);
        hud.call("setOverseasMapSupplier", 10);
        SystemClock.sleep(220);
    }

    void hud(int icon, int meters, String distance, String road) {
        hud.call("setNaviState", 2);
        hud.call("setOverseasMapSupplier", 10);
        hud.call("setNextRoadDistanceUnitDataLen", distance);
        hud.call("setNameNextRoad", road);
        Object answer = hud.call("setEasyNavGuideInfo", icon, (long) Math.max(0, meters), 1);
        if (answer instanceof Number && ((Number) answer).intValue() < 0) hud.call("setEasyNavGuideInfo", icon, 0L, 0);
    }

    void stopHud() {
        if (hud == null) return;
        hud.call("setNaviState", 4);
        hud.call("setOverseasMapSupplier", 0);
    }

    // The cluster: ask for its navigation place, choose what it shows, say that navigation runs, then which view is up.

    void startCard() {
        asked = cluster.opened() ? CARD : 0;
        cardFilled = false;
        if (asked == 0) return;
        boolean had = cluster.number("getFocusMapType") == CARD;
        cluster.call("requestMapFocus", CARD);
        cluster.call("setInsNaviDisplayMode", MODE_CARD);
        cluster.call("sendNaviState", CARD, 1);
        cluster.call("sendNaviPresentationState", CARD, 7);
        if (!had) SystemClock.sleep(300);
    }

    void card(int icon, String road, String[] distance, String[] trip, String timeLeft, String arrival) {
        if (asked != CARD) {
            // Its class did not open when the card was started.
            startCard();
            if (asked != CARD) return;
        }
        Object[] values = {CARD, icon, road, distance[0], distance[1], 0, "", "", trip[0], trip[1], timeLeft, "", arrival, "", "", ""};
        cluster.call("sendTbtSimpleNaviInfo", values);
        if (cardFilled) return;
        // The card shows its first values only once its place was closed and opened again.
        cardFilled = true;
        cluster.call("setInsNaviDisplayMode", MODE_OTHER);
        SystemClock.sleep(150);
        cluster.call("setInsNaviDisplayMode", MODE_CARD);
        cluster.call("sendNaviPresentationState", CARD, 7);
        cluster.call("sendTbtSimpleNaviInfo", values);
    }

    void startPicture(boolean small) {
        asked = cluster.opened() ? PICTURE : 0;
        if (asked == 0) return;
        cluster.call("requestMapFocus", PICTURE);
        cluster.call("setInsNaviDisplayMode", small ? MODE_SMALL : MODE_FULL);
        cluster.call("sendNaviState", PICTURE, 1);
        SystemClock.sleep(120);
        cluster.call("sendNaviPresentationState", PICTURE, small ? 5 : 6);
        lastMode = small ? MODE_SMALL : MODE_FULL;
        lastFocus = PICTURE;
        refocused = 0;
        refocusedAt = 0;
    }

    /**
     * About once a second while a picture is up. A card that the driver chose instead stays; a place that closed by itself
     * is opened again, and another app's claim is answered three times at most.
     */
    void keepPicture(boolean small) {
        if (asked != PICTURE) {
            startPicture(small);
            return;
        }
        int before = lastMode, mode = cluster.number("getInsNaviDisplayMode"), focus = cluster.number("getFocusMapType");
        if (mode != lastMode || focus != lastFocus) {
            ReportLog.i(TAG, "cluster place " + lastMode + " -> " + mode + ", source " + lastFocus + " -> " + focus);
        }
        lastMode = mode;
        lastFocus = focus;
        if (mode == UNKNOWN || mode == MODE_OTHER) return;
        long now = SystemClock.elapsedRealtime();
        if (mode == MODE_SMALL || mode == MODE_FULL) {
            boolean back = before == MODE_OTHER;
            if (!back) {
                if (focus == PICTURE || focus == UNKNOWN || refocused >= REFOCUS_TIMES || now - refocusedAt < REFOCUS_MS) return;
                refocused++;
                refocusedAt = now;
            }
            if (focus != PICTURE) cluster.call("requestMapFocus", PICTURE);
            cluster.call("sendNaviState", PICTURE, 1);
            cluster.call("sendNaviPresentationState", PICTURE, small ? 5 : 6);
            return;
        }
        if (mode != 0 && mode != MODE_CARD || now - reopenedAt < REOPEN_MS) return;
        reopenedAt = now;
        if (focus != PICTURE) cluster.call("requestMapFocus", PICTURE);
        cluster.call("setInsNaviDisplayMode", small ? MODE_SMALL : MODE_FULL);
        cluster.call("sendNaviState", PICTURE, 1);
        cluster.call("sendNaviPresentationState", PICTURE, small ? 5 : 6);
        lastMode = small ? MODE_SMALL : MODE_FULL;
    }

    /** Gives the cluster's place back; [source] is {@link #CARD} or {@link #PICTURE}. */
    void stopCluster(int source) {
        asked = 0;
        if (cluster == null) return;
        cluster.call("sendNaviPresentationState", source, 1);
        cluster.call("sendAutoNaviStatus", 4);
        cluster.call("sendDestinationSetStatus", 1);
        cluster.call("sendNaviState", source, 2);
        cluster.call("abandonMapFocus", source);
        cluster.call("setInsNaviDisplayMode", MODE_OTHER);
        SystemClock.sleep(150);
        lastMode = cluster.number("getInsNaviDisplayMode");
        if (lastMode <= MODE_OTHER) return;
        cluster.call("sendNaviPresentationState", source, 1);
        cluster.call("sendNaviState", source, 2);
        cluster.call("abandonMapFocus", source);
        cluster.call("setInsNaviDisplayMode", MODE_OTHER);
        lastMode = cluster.number("getInsNaviDisplayMode");
    }

    /** The last answer to each call, for the log. */
    String answers(boolean fromHud) {
        Device device = fromHud ? hud : cluster;
        return device == null ? "none" : device.results.toString();
    }

    JSONObject report() throws JSONException {
        JSONArray names = new JSONArray();
        for (String file : files) names.put(file);
        return new JSONObject()
                .put("hud", hud == null ? "no class" : hud.report())
                .put("cluster", cluster == null ? "no class" : cluster.report())
                .put("framework_files", names)
                .put("place", lastMode == UNKNOWN ? JSONObject.NULL : lastMode)
                .put("source", lastFocus == UNKNOWN ? JSONObject.NULL : lastFocus);
    }
}
