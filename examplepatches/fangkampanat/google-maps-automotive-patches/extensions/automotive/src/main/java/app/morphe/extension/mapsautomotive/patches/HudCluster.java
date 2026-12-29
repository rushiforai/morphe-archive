package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.mapsautomotive.patches.TurnReader.Turn;

/**
 * Patch "HUD and instrument cluster": during guidance, Maps' next turn on a BYD car's head-up display, and on its instrument
 * cluster BYD's own turn card or Google's cluster map ({@link ClusterMap}). Two choices in Maps' Settings, both off at
 * first, in a row that only cars with these functions show ({@link BydScreens}).
 * <p>
 * Maps hands over each new state of its guidance ({@link #onGuidance}) and tells when guidance starts and ends
 * ({@link #guidance}). One thread of its own, there only while something is chosen, compares twice a second what the car
 * should show with what it shows, sends what changed, and takes everything off again when guidance ends, when Maps' data
 * stops, and at the next start when Maps ended without doing so.
 * <p>
 * The cluster map is not possible: the turn card for the rest of the trip. Maps crashed while the map was up: the turn card
 * is chosen from then on ({@link #onCrash}, {@link #onCrashesChecked}).
 * <p>
 * Road names go to the car only. The log and the report have kinds of turns, numbers of arrows and the car's answers.
 */
@SuppressWarnings("unused")
public final class HudCluster {
    static final String TAG = "MorpheHudCluster";
    private static final String OFF = "off", ON = "on", CARD = "card", SMALL = "small", FULL = "full";
    private static final String PREFERENCES = "morphe_hud_cluster", KEY_HUD = "hud", KEY_CLUSTER = "cluster", KEY_CAR = "car_has",
            KEY_CAR_TEXT = "car_report", KEY_CAR_OF = "car_of", KEY_LEFT = "left_on", KEY_MAP_SINCE = "map_since", KEY_MAP_UNTIL = "map_until",
            KEY_MAP_CRASHED = "map_crashed";
    /** Goes up when {@link BydScreens#find} looks for something else, so every car is looked at once more. */
    private static final int LOOK_VERSION = 1;
    /** What a car has, and what was on when Maps ended. */
    private static final int HUD_BIT = 1, CARD_BIT = 2, MAP_BIT = 4;
    private static final long TICK_MS = 500, FRESH_MS = 15_000, GIVE_UP_MS = 120_000, STALE_TICK_MS = 5_000, RESEND_MS = 10_000,
            KEEP_MS = 1_000, MAP_DELAY_MS = 2_000, REOPEN_MS = 1_000, LOOK_DELAY_MS = 4_000, CRASH_CHECK_MS = 30_000;
    private static final int CARD_LETTERS = 13, MAP_REOPENS = 3;

    /** Null in other processes and on other cars. */
    private static volatile Application app;
    /** The thread's; null while nothing is chosen or shown. */
    private static volatile Handler worker;
    /** Null until this run of Maps looked at the car. */
    private static volatile BydScreens screens;
    private static volatile boolean allowed, wanted, looking, guiding, ticking, crashesChecked, mapOpened;
    private static volatile Turn turn;
    private static volatile long turnAt, startedAt;
    // The worker's own.
    private static final Runnable tick = HudCluster::tick;
    private static long activeSince, hudSentAt, cardSentAt, keptAt;
    private static volatile boolean hudRunning;
    private static volatile String showing = OFF, mapProblem;
    private static String hudSent, cardSent, cardRoad = "";
    private static int cardStep, mapLost, leftOn;
    // For the report.
    private static volatile int readings;
    private static volatile String problem;

    private HudCluster() {
    }

    /**
     * Replaced by the patch: Maps' names, separated by spaces: the guidance's current state, then in the state the step ahead,
     * the meters to it, the meters to the next destination and the method for the seconds to it.
     */
    public static String guidanceNames() {
        return "";
    }

    /**
     * Replaced by the patch: Maps' names in a step: its kind, its side, how sharp it is, the roundabout's exit, the method
     * for the cue of the road it leads to, and that cue's method for the name.
     */
    public static String stepNames() {
        return "";
    }

    /** Replaced by the patch: the class of androidx that turns an activity's callbacks into its lifecycle. */
    public static String lifecycleCallbacks() {
        return "";
    }

    /** Injection point: the start of Maps' Application.onCreate. */
    public static void onApplicationCreate(Application application) {
        try {
            String process = Application.getProcessName();
            if (process == null || !process.equals(application.getPackageName())) return;
            if (!BydBatteryPatch.isByd()) return;
            app = application;
            startedAt = SystemClock.elapsedRealtime();
            allowed = SafeMode.on(application, SafeMode.HUD_CLUSTER);
            if (!allowed) ReportLog.i(TAG, "switched off in the report screen");
            wanted = allowed && chosen(application);
            SharedPreferences preferences = preferences(application);
            // The run that had the map up ended before this moment: a crash after it is not the map's.
            if (preferences.getLong(KEY_MAP_SINCE, 0) > 0 && !preferences.contains(KEY_MAP_UNTIL)) {
                preferences.edit().putLong(KEY_MAP_UNTIL, System.currentTimeMillis()).commit();
            }
            // Once per software of the car this only looks what the car has, a little after Maps' own start.
            boolean now = wanted || preferences.getInt(KEY_LEFT, 0) != 0;
            if (now || allowed && !thisCar().equals(preferences.getString(KEY_CAR_OF, null))) begin(now ? 0 : LOOK_DELAY_MS);
        } catch (Throwable error) {
            ReportLog.w(TAG, "start failed", error);
        }
    }

    private static String thisCar() {
        return LOOK_VERSION + " " + Build.FINGERPRINT + " " + Build.TIME;
    }

    private static synchronized void begin(long delay) {
        looking = true;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        worker = new Handler(thread.getLooper());
        worker.postDelayed(HudCluster::look, delay);
    }

    // Nothing to look at, chosen or shown: no thread.
    private static synchronized void rest() {
        Handler handler = worker;
        if (handler == null || looking || wanted || hudRunning || !showing.equals(OFF)) return;
        worker = null;
        handler.getLooper().quitSafely();
    }

    // What this car has; then off with what an earlier run of Maps left on, also with the feature switched off or in safe mode.
    private static void look() {
        try {
            if (screens == null) {
                BydScreens found = new BydScreens(app);
                found.find();
                int has = (found.hud() ? HUD_BIT : 0) | (found.card() ? CARD_BIT : 0) | (found.picture() ? MAP_BIT : 0);
                SharedPreferences preferences = preferences(app);
                int left = has == 0 ? 0 : preferences.getInt(KEY_LEFT, 0);
                // Forgotten before the car is asked, so an answer that ends Maps cannot do so at every start.
                preferences.edit().putInt(KEY_CAR, has).putString(KEY_CAR_TEXT, found.report().toString()).putString(KEY_CAR_OF, thisCar())
                        .putInt(KEY_LEFT, 0).commit();
                if ((left & HUD_BIT) != 0) found.stopHud();
                if ((left & CARD_BIT) != 0) found.stopCluster(BydScreens.CARD);
                if ((left & MAP_BIT) != 0) found.stopCluster(BydScreens.PICTURE);
                // A class that did not open took nothing off: once more at the next start.
                leftOn = (found.open(true) ? 0 : left & HUD_BIT) | (found.open(false) ? 0 : left & (CARD_BIT | MAP_BIT));
                if (leftOn != 0) preferences.edit().putInt(KEY_LEFT, leftOn).apply();
                if (left != 0) ReportLog.i(TAG, "left on by an earlier run: " + left + ", still on: " + leftOn);
                screens = found;
            }
        } catch (Throwable error) {
            problem("car not read: " + BydEnergyReader.describe(error));
        }
        looking = false;
        tick();
    }

    /** Injection point: the end of every constructor of Maps' guidance, with its new state. */
    public static void onGuidance(Object guidance) {
        if (!wanted) return;
        try {
            Turn read = TurnReader.read(guidance, guidanceNames(), stepNames());
            if (read == null) return;
            long now = SystemClock.elapsedRealtime();
            boolean late = now - turnAt > FRESH_MS;
            turn = read;
            turnAt = now;
            readings++;
            if (!ticking || late) wake();
        } catch (Throwable error) {
            problem("guidance not read: " + BydEnergyReader.describe(error));
        }
    }

    /** Injection point: whether Maps guides now. */
    public static void guidance(boolean on) {
        if (on == guiding) return;
        // A turn from an earlier trip must not show again.
        if (!on || SystemClock.elapsedRealtime() - turnAt > STALE_TICK_MS) turn = null;
        guiding = on;
        wake();
    }

    private static void wake() {
        Handler handler = worker;
        if (handler == null) return;
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    private static void post(Runnable run, long delay) {
        Handler handler = worker;
        if (handler != null) handler.postDelayed(run, delay);
    }

    private static void tick() {
        Handler handler = worker;
        if (handler == null) return;
        handler.removeCallbacks(tick);
        long next = TICK_MS;
        try {
            BydScreens car = screens;
            Turn current = turn;
            long now = SystemClock.elapsedRealtime();
            long age = now - turnAt;
            boolean stale = age > FRESH_MS;
            // Maps can have nothing new to say in a standing car; an old distance must not stay for good.
            boolean active = wanted && guiding && current != null && (!stale || age < GIVE_UP_MS && LocationKeeper.guidance(app));
            if (!active) {
                activeSince = 0;
                mapProblem = null;
                mapLost = 0;
            } else if (activeSince == 0) {
                activeSince = now;
            }
            hud(car, active && hudChosen(app) && car != null && car.hud(), current, now);
            cluster(car, active ? view(car) : OFF, current, now);
            ticking = active;
            if (stale) next = STALE_TICK_MS;
        } catch (Throwable error) {
            problem("update failed: " + BydEnergyReader.describe(error));
            next = STALE_TICK_MS;
        }
        if (ticking) handler.postDelayed(tick, next);
        else rest();
    }

    private static void hud(BydScreens car, boolean show, Turn turn, long now) {
        if (!show) {
            if (!hudRunning) return;
            hudRunning = false;
            car.stopHud();
            leftOn(HUD_BIT, false);
            stopped("head-up display off, the car's answers: " + car.answers(true));
            return;
        }
        if (!hudRunning) {
            leftOn(HUD_BIT, true);
            car.startHud();
            hudRunning = true;
            hudSent = null;
            ReportLog.i(TAG, "head-up display on");
        }
        // Without a next step the last arrow stays.
        if (turn.type.isEmpty() || turn.meters < 0) return;
        int icon = TurnReader.hudIcon(TurnReader.cardIcon(turn.type, turn.side, turn.sharpness, turn.exit));
        String distance = String.join(" ", TurnReader.distance(turn.meters, MapsUnits.miles()));
        String sent = icon + "|" + distance + "|" + turn.road;
        if (sent.equals(hudSent) && now - hudSentAt < RESEND_MS) return;
        hudSent = sent;
        hudSentAt = now;
        car.hud(icon, turn.meters, distance, turn.road);
    }

    /** What the cluster should show now: the choice, or the turn card where the map is not possible. */
    private static String view(BydScreens car) {
        String chosen = clusterChosen(app);
        if (isMap(chosen) && mapProblem == null && (car != null && car.picture() || ClusterMap.simulated(app))) return chosen;
        return !chosen.equals(OFF) && car != null && car.card() ? CARD : OFF;
    }

    private static boolean isMap(String view) {
        return view.equals(SMALL) || view.equals(FULL);
    }

    private static void cluster(BydScreens car, String view, Turn turn, long now) {
        if (!view.equals(showing)) {
            leave(car);
            // Maps is busy when guidance starts, and the map waits for the look at how the last run of Maps ended.
            if (view.equals(OFF) || isMap(view) && (now - activeSince < MAP_DELAY_MS || !crashesChecked && now - startedAt < CRASH_CHECK_MS)) return;
            showing = view;
            if (isMap(view)) {
                if (car != null && car.picture()) {
                    leftOn(MAP_BIT, true);
                    car.startPicture(view.equals(SMALL));
                }
                mapOpened = true;
                preferences(app).edit().putLong(KEY_MAP_SINCE, System.currentTimeMillis()).remove(KEY_MAP_UNTIL).commit();
                openMap(view);
            } else {
                leftOn(CARD_BIT, true);
                car.startCard();
                cardSent = null;
            }
            ReportLog.i(TAG, "cluster: " + view);
        }
        if (view.equals(CARD)) {
            card(car, turn, now);
        } else if (isMap(view) && car != null && car.picture() && now - keptAt >= KEEP_MS) {
            keptAt = now;
            car.keepPicture(view.equals(SMALL));
        }
    }

    private static void leave(BydScreens car) {
        String was = showing;
        showing = OFF;
        if (was.equals(OFF)) return;
        boolean map = isMap(was);
        if (map) {
            ClusterMap.close("cluster off");
            preferences(app).edit().remove(KEY_MAP_SINCE).apply();
        }
        if (car != null && (map ? car.picture() : car.card())) {
            car.stopCluster(map ? BydScreens.PICTURE : BydScreens.CARD);
            leftOn(map ? MAP_BIT : CARD_BIT, false);
            stopped("cluster off, the car's answers: " + car.answers(false));
        } else {
            stopped("cluster off");
        }
    }

    private static void stopped(String text) {
        ReportLog.i(TAG, text);
        ReportBuilder.saveSnapshot(app, true);
    }

    private static void openMap(String view) {
        ClusterMap.open(app, view.equals(SMALL), new ClusterMap.Listener() {
            @Override
            public void opened() {
                ReportBuilder.saveSnapshot(app, true);
            }

            @Override
            public void failed(String why) {
                post(() -> noMap(view, why), 0);
            }

            @Override
            public void lost(String why) {
                post(() -> {
                    if (!view.equals(showing)) return;
                    if (++mapLost > MAP_REOPENS) noMap(view, why);
                    else openMap(view);
                }, REOPEN_MS);
            }
        });
    }

    private static void noMap(String view, String why) {
        if (!view.equals(showing)) return;
        mapProblem = why;
        ReportLog.w(TAG, "no map on the cluster: " + why);
        wake();
    }

    private static void card(BydScreens car, Turn turn, long now) {
        if (turn.type.isEmpty() || turn.meters < 0) return;
        boolean miles = MapsUnits.miles();
        int icon = TurnReader.cardIcon(turn.type, turn.side, turn.sharpness, turn.exit);
        String[] distance = TurnReader.distance(turn.meters, miles);
        String[] trip = turn.tripMeters < 0 ? new String[]{"", ""} : TurnReader.distance(turn.tripMeters, miles);
        String left = "", arrival = "";
        if (turn.tripSeconds >= 0) {
            left = Math.max(1, (turn.tripSeconds + 30) / 60) + "Min";
            arrival = new SimpleDateFormat("HH:mm", Locale.US).format(new Date(System.currentTimeMillis() + turn.tripSeconds * 1000L));
        }
        if (!turn.road.equals(cardRoad)) {
            cardRoad = turn.road;
            cardStep = 0;
        }
        // The card has room for a short name: a longer one moves through it, a letter at a time.
        String road = TurnReader.window(turn.road, CARD_LETTERS, cardStep++);
        String sent = icon + "|" + road + "|" + String.join(" ", distance) + "|" + String.join(" ", trip) + "|" + left + "|" + arrival;
        if (sent.equals(cardSent) && now - cardSentAt < RESEND_MS) return;
        cardSent = sent;
        cardSentAt = now;
        car.card(icon, road, distance, trip, left, arrival);
    }

    // Written before the car shows something, so the next start can take it off when Maps ends in between.
    private static void leftOn(int bit, boolean on) {
        leftOn = on ? leftOn | bit : leftOn & ~bit;
        SharedPreferences.Editor editor = preferences(app).edit().putInt(KEY_LEFT, leftOn);
        if (on) editor.commit();
        else editor.apply();
    }

    private static void problem(String text) {
        if (text.equals(problem)) return;
        problem = text;
        ReportLog.w(TAG, text);
    }

    // Crashes while the map was up.

    /** From the crash handler, in the crashing process; what comes after it there must run in any case. */
    static void onCrash(Context context) {
        try {
            if (ClusterMap.isOpen()) mapCrashed(context);
        } catch (Throwable ignored) {
            // The crash is counted next.
        }
    }

    /**
     * At each start of Maps, once the crashes of the run before are known (a crash of Maps' libraries leaves its trace in the
     * system's log only, and the report screen may have found it first): did that run end in one with the map up? Any thread.
     */
    static void onCrashesChecked(Context context) {
        try {
            if (crashesChecked || !BydBatteryPatch.isByd()) return;
            SharedPreferences preferences = preferences(context);
            long since = preferences.getLong(KEY_MAP_SINCE, 0);
            // Not when this run has opened the map already (the look took too long): the time is its own then.
            if (since > 0 && !mapOpened) {
                if (SafeMode.crashedBetween(context, since, preferences.getLong(KEY_MAP_UNTIL, Long.MAX_VALUE))) mapCrashed(context);
                preferences.edit().remove(KEY_MAP_SINCE).remove(KEY_MAP_UNTIL).apply();
            }
        } catch (Throwable error) {
            ReportLog.w(TAG, "crash of the last run not looked for", error);
        }
        crashesChecked = true;
        wake();
    }

    private static void mapCrashed(Context context) {
        ReportLog.w(TAG, "Maps crashed while its map was on the cluster: the turn card from now on");
        preferences(context).edit().putString(KEY_CLUSTER, CARD).putBoolean(KEY_MAP_CRASHED, true).commit();
    }

    // The choices.

    private static SharedPreferences preferences(Context context) {
        Context application = context.getApplicationContext();
        return (application == null ? context : application).getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static boolean hudChosen(Context context) {
        return preferences(context).getBoolean(KEY_HUD, false);
    }

    private static String clusterChosen(Context context) {
        return preferences(context).getString(KEY_CLUSTER, OFF);
    }

    private static boolean chosen(Context context) {
        return hudChosen(context) || !clusterChosen(context).equals(OFF);
    }

    private static void setHud(Context context, boolean on) {
        preferences(context).edit().putBoolean(KEY_HUD, on).apply();
        apply(context, "head-up display " + (on ? ON : OFF));
    }

    private static void setCluster(Context context, String view) {
        preferences(context).edit().putString(KEY_CLUSTER, view).remove(KEY_MAP_CRASHED).apply();
        apply(context, "cluster " + view);
    }

    private static synchronized void apply(Context context, String what) {
        ReportLog.i(TAG, "chosen: " + what);
        wanted = allowed && chosen(context);
        if (worker == null) {
            if (wanted) begin(0);
            return;
        }
        // A new choice tries the map again.
        post(() -> mapProblem = null, 0);
        wake();
    }

    /** What this car can show, as bits; what an earlier run found while this one has not looked yet. */
    private static int has(Context context) {
        if (!BydBatteryPatch.isByd()) return 0;
        BydScreens car = screens;
        int has = car == null ? preferences(context).getInt(KEY_CAR, 0)
                : (car.hud() ? HUD_BIT : 0) | (car.card() ? CARD_BIT : 0) | (car.picture() ? MAP_BIT : 0);
        return ClusterMap.simulated(context) ? has | MAP_BIT : has;
    }

    // Settings.

    /** Injection point: the row title; null leaves the row out, on a car without these functions. */
    public static String getSettingsTitle(Context context) {
        if (has(context) == 0) return null;
        return UiDensityPatch.isThai(context) ? "HUD และหน้าปัดรถ" : "HUD and instrument cluster";
    }

    /** Injection point: the row subtitle. */
    public static String getSettingsSummary(Context context) {
        return summary(context, UiDensityPatch.isThai(context));
    }

    // The row's own text (the row is found by it to change it in place).
    private static String summary(Context context, boolean thai) {
        if (!SafeMode.on(context, SafeMode.HUD_CLUSTER)) {
            return (thai ? "ปิดชั่วคราว (เปิดคืนใน " : "Off for now (back on in ") + ReportPatch.reportPlace(context, thai) + ")";
        }
        int has = has(context);
        List<String> shown = new ArrayList<>();
        if ((has & HUD_BIT) != 0 && hudChosen(context)) shown.add("HUD");
        String view = offered(has, clusterChosen(context));
        if (!view.equals(OFF)) shown.add((thai ? "หน้าปัด: " : "cluster: ") + name(view, thai).toLowerCase(Locale.ROOT));
        if (shown.isEmpty()) return thai ? "ปิด · ไม่แสดงการนำทางบน HUD และหน้าปัด" : "Off · no guidance on the HUD or the cluster";
        return (thai ? "ตอนนำทาง · " : "During guidance · ") + String.join(", ", shown);
    }

    private static String offered(int has, String view) {
        if (isMap(view)) return (has & MAP_BIT) != 0 ? view : OFF;
        return view.equals(CARD) && (has & CARD_BIT) != 0 ? CARD : OFF;
    }

    private static String name(String view, boolean thai) {
        switch (view) {
            case CARD:
                return thai ? "การ์ดเลี้ยว" : "Turn card";
            case SMALL:
                return thai ? "แผนที่เล็ก" : "Small map";
            case FULL:
                return thai ? "แผนที่เต็ม" : "Full map";
            default:
                return thai ? "ปิด" : "Off";
        }
    }

    private static String caption(String view, boolean thai) {
        switch (view) {
            case CARD:
                return thai ? "การ์ดของ BYD: ลูกศร ระยะ ถนนถัดไป และเวลาถึง" : "BYD's own card: arrow, distance, next road and arrival time";
            case SMALL:
                return thai ? "แผนที่ Google ในช่องนำทางของหน้าปัด" : "Google's map in the cluster's navigation area";
            case FULL:
                return thai ? "แผนที่ Google เต็มหน้าปัด" : "Google's map across the cluster";
            default:
                return thai ? "หน้าปัดเหมือนเดิม" : "The cluster as it is";
        }
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> show(context, container);
    }

    private static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the HUD and cluster dialog: " + context);
            return;
        }
        Activity host = activity;
        boolean thai = UiDensityPatch.isThai(host);
        String before = summary(host, thai);
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        String close = thai ? "ปิดหน้าต่าง" : "Close";
        if (!SafeMode.on(host, SafeMode.HUD_CLUSTER)) {
            builder.setMessage(before).setPositiveButton(close, null).show();
            return;
        }
        Context themed = builder.getContext();
        M3.Colors colors = builder.colors();
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
        ScrollView root = new ScrollView(themed);
        root.addView(content);
        content.addView(line(themed, colors, thai ? "แสดงเฉพาะตอนนำทาง" : "Shown during guidance only"));
        int has = has(host);
        if ((has & HUD_BIT) != 0) {
            content.addView(TrafficDelay.choice(host, themed, colors, "HUD", new String[]{OFF, ON},
                    new String[]{thai ? "ปิด" : "Off", thai ? "เปิด" : "On"},
                    new String[]{thai ? "HUD เหมือนเดิม" : "The HUD as it is",
                            thai ? "ลูกศร ระยะ และถนนถัดไป" : "Arrow, distance and next road"},
                    () -> hudChosen(host) ? ON : OFF, value -> setHud(host, value.equals(ON))));
        }
        TextView crashed = line(themed, colors, thai
                ? "Maps ปิดตัวเองตอนแสดงแผนที่บนหน้าปัด จึงหยุดแสดงแผนที่ไว้ เลือกแผนที่อีกครั้งเพื่อลองใหม่"
                : "Maps crashed while its map was on the cluster, so the map was turned off. Choose a map to try again.");
        View permission = permission(host, themed, colors, thai);
        Runnable update = () -> {
            crashed.setVisibility(preferences(host).getBoolean(KEY_MAP_CRASHED, false) ? View.VISIBLE : View.GONE);
            permission.setVisibility(isMap(clusterChosen(host)) && !Settings.canDrawOverlays(host) ? View.VISIBLE : View.GONE);
        };
        List<String> views = new ArrayList<>();
        for (String view : new String[]{OFF, CARD, SMALL, FULL}) {
            if (view.equals(OFF) || !offered(has, view).equals(OFF)) views.add(view);
        }
        if (views.size() > 1) {
            String[] names = new String[views.size()], captions = new String[views.size()];
            for (int i = 0; i < names.length; i++) {
                names[i] = name(views.get(i), thai);
                captions[i] = caption(views.get(i), thai);
            }
            content.addView(TrafficDelay.choice(host, themed, colors, thai ? "หน้าปัดรถ" : "Instrument cluster", views.toArray(new String[0]),
                    names, captions, () -> offered(has, clusterChosen(host)), value -> {
                        setCluster(host, value);
                        update.run();
                    }));
        }
        content.addView(crashed);
        content.addView(permission);
        update.run();
        // Back from the system's permission page.
        root.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> update.run());
        builder.setView(root)
                .setPositiveButton(close, null)
                .setOnDismissListener(dialog -> {
                    // Maps builds the row once per visit: its subtitle is changed in place.
                    TextView row = TrafficDelay.findText(container != null ? container : host.getWindow().getDecorView(), before);
                    if (row != null) row.setText(summary(host, thai));
                })
                .show();
    }

    private static TextView line(Context themed, M3.Colors colors, String text) {
        TextView line = M3.text(themed, 14, colors.onSurfaceVariant, false);
        line.setLineSpacing(0, 1.2f);
        line.setPadding(0, M3.px(themed, 4), 0, M3.px(themed, 8));
        line.setText(text);
        return line;
    }

    // "Display over other apps", which the map's window needs on some cars; shown while it is missing.
    private static View permission(Activity host, Context themed, M3.Colors colors, boolean thai) {
        LinearLayout section = new LinearLayout(themed);
        section.setOrientation(LinearLayout.VERTICAL);
        Intent page = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + host.getPackageName()));
        if (page.resolveActivity(host.getPackageManager()) == null) {
            TextView command = line(themed, colors, (thai ? "แผนที่ต้องได้สิทธิ์แสดงทับแอปอื่น สั่งครั้งเดียวผ่าน ADB:\n"
                    : "The map needs \"Display over other apps\". Run this once over ADB:\n")
                    + "adb shell appops set " + host.getPackageName() + " SYSTEM_ALERT_WINDOW allow");
            command.setTextIsSelectable(true);
            section.addView(command);
            return section;
        }
        section.addView(line(themed, colors, thai
                ? "แผนที่ต้องได้สิทธิ์แสดงทับแอปอื่น กด อนุญาต แล้วเปิดสวิตช์ของ Maps ในหน้าที่เปิดขึ้น"
                : "The map needs \"Display over other apps\". Tap Allow, then turn it on for Maps on the page that opens."));
        TextView allow = M3.text(themed, 16, colors.primary, true);
        allow.setText(thai ? "อนุญาต" : "Allow");
        allow.setMinHeight(M3.px(themed, 48));
        allow.setGravity(Gravity.CENTER_VERTICAL);
        M3.selectable(allow, colors);
        allow.setOnClickListener(view -> {
            try {
                host.startActivity(page);
            } catch (RuntimeException error) {
                ReportLog.w(TAG, "permission page not opened", error);
            }
        });
        section.addView(allow);
        return section;
    }

    // What the last look at the car found, on a run of Maps without one.
    private static Object stored(Context context) throws JSONException {
        String text = preferences(context).getString(KEY_CAR_TEXT, null);
        return text == null ? JSONObject.NULL : new JSONObject(text).put("stored", true);
    }

    /** For the problem report (main process). No road, distance or place. */
    static JSONObject report(Context context) throws JSONException {
        Turn current = turn;
        BydScreens car = screens;
        return new JSONObject()
                .put("on", SafeMode.on(context, SafeMode.HUD_CLUSTER))
                .put("hud", hudChosen(context))
                .put("cluster", clusterChosen(context))
                .put("map_crashed", preferences(context).getBoolean(KEY_MAP_CRASHED, false))
                .put("guiding", guiding)
                .put("readings", readings)
                .put("hud_running", hudRunning)
                .put("cluster_shows", showing)
                .put("map_problem", mapProblem == null ? JSONObject.NULL : mapProblem)
                .put("problem", problem == null ? JSONObject.NULL : problem)
                .put("turn", current == null ? JSONObject.NULL : new JSONObject()
                        .put("type", current.type)
                        .put("side", current.side)
                        .put("sharpness", current.sharpness)
                        .put("exit", current.exit)
                        .put("icon", TurnReader.cardIcon(current.type, current.side, current.sharpness, current.exit))
                        .put("road_known", !current.road.isEmpty())
                        .put("age_s", (SystemClock.elapsedRealtime() - turnAt) / 1000))
                .put("car", car != null ? car.report() : stored(context))
                .put("map", ClusterMap.report(context));
    }
}
