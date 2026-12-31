package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.ActivityManager;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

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
 * Closed from the recent apps, Maps ends its guidance itself and tells so ({@link #tasksLeft}, {@link #closed}). When the car
 * stops Maps by force instead, nothing of it runs any more: the last turn stays until Maps' next start.
 * <p>
 * On a Sealion 7 all of it went from the head-up display when the cluster's map came up. The same values sent again did not
 * bring it back, switching it off and on by hand did; how the car decides that is not known. So the map opens first and the head-up display starts after it
 * ({@link #mapFirst}), or once more when it is on already ({@link #hud}).
 * <p>
 * The cluster map is not possible: the turn card for the rest of the trip. Maps crashed while the map was up: the turn card
 * is chosen from then on ({@link #onCrash}, {@link #onCrashesChecked}).
 * <p>
 * Road names and Maps' words go to the car only. The log and the report have kinds of turns, numbers of arrows and the car's
 * answers.
 */
@SuppressWarnings("unused")
public final class HudCluster {
    static final String TAG = "MorpheHudCluster";
    private static final String OFF = "off", ON = "on", CARD = "card", SMALL = "small", FULL = "full";
    private static final String PREFERENCES = "morphe_hud_cluster", KEY_HUD = "hud", KEY_CLUSTER = "cluster", KEY_CAR = "car_has",
            KEY_CAR_TEXT = "car_report", KEY_CAR_OF = "car_of", KEY_LEFT = "left_on", KEY_MAP_SINCE = "map_since", KEY_MAP_UNTIL = "map_until",
            KEY_MAP_CRASHED = "map_crashed";
    /** Goes up when {@link BydScreens#find} looks for something else, so every car is looked at once more. */
    private static final int LOOK_VERSION = 2;
    /** What a car has, and what was on when Maps ended. */
    private static final int HUD_BIT = 1, CARD_BIT = 2, MAP_BIT = 4;
    private static final long TICK_MS = 500, FRESH_MS = 15_000, GIVE_UP_MS = 120_000, STALE_TICK_MS = 5_000, RESEND_MS = 10_000,
            KEEP_MS = 1_000, MAP_DELAY_MS = 2_000, REOPEN_MS = 1_000, LOOK_DELAY_MS = 4_000, CRASH_CHECK_MS = 30_000;
    /** An arrow that is not sent again can go from the head-up display (seen on a Sealion 7): with the tick, never over 2 s apart. */
    private static final long HUD_RESEND_MS = 1_500;
    /** From the open map to the head-up display's start; and how long that waits at most for a map that does not open. */
    private static final long HUD_AFTER_MAP_MS = 2_000, MAP_WAIT_MS = 8_000;
    /** So often in a trip the head-up display starts again at once for a map that came after it; then once in so long. */
    private static final int HUD_RESTARTS = 5;
    private static final long HUD_REST_MS = 60_000;
    /** At least so long between its end and its next start. */
    private static final long HUD_PAUSE_MS = 1_000;
    /** No call to the car so soon after Maps' start: the car itself may be starting, and a call that is too early can cost the whole run. */
    private static final long CAR_START_MS = 15_000;
    /** The readers of the car's shared adapter wait no longer than this for the head-up display. */
    private static final long FIRST_MS = 30_000;
    private static final int CARD_LETTERS = 13, MAP_REOPENS = 3, PICTURES = 16;

    /** Null in other processes and on other cars. */
    private static volatile Application app;
    /** The thread's; null while nothing is chosen or shown. */
    private static volatile Handler worker;
    /** Null until this run of Maps looked at the car. */
    private static volatile BydScreens screens;
    private static volatile boolean allowed, wanted, looking, guiding, ticking, crashesChecked, mapOpened;
    /** This car has something to show turns on, as this run or an earlier one found. */
    private static volatile boolean equipped;
    /** What the car shows, and what Maps said last: the same but for a state without a distance ({@link #onGuidance}). */
    private static volatile Turn turn, said;
    private static volatile long turnAt, startedAt, firstAskedAt;
    /** The head-up display's class opened, or will not in this run's start. */
    private static volatile boolean settled;
    private static volatile long readersWaited;
    // The worker's own.
    private static final Runnable tick = HudCluster::tick;
    private static long activeSince, cardSentAt, keptAt;
    /**
     * When the cluster's map opened or the car was told of it again, 0 without one; the same, but kept when the map goes; when
     * the head-up display started and ended, and since when it waits for the map.
     */
    private static long mapUpAt, pictureAt, hudStartedAt, hudEndedAt, hudHeldSince;
    private static int hudRestarts;
    private static volatile boolean hudRunning;
    private static volatile String showing = OFF, mapProblem;
    private static String cardSent, cardRoad = "";
    /** The arrow on the head-up display, null without one, and when it was sent last. The report reads them too. */
    private static volatile String hudSent;
    private static volatile long hudSentAt;
    private static int cardStep, mapLost;
    /** On in the car as far as this run knows; of these, what a class that did not open keeps for the next start. */
    private static int leftOn, notOpened;
    // For the report.
    private static volatile int readings, withoutDistance, offRouteWithDistance, closings, hudAgain;
    /** The longest time between two arrows on the head-up display, ms; not where none was to be shown. */
    private static volatile long hudGap;
    /** The last arrows sent to the car, each once: the number and the kind of turn. */
    private static final Set<String> pictures = new LinkedHashSet<>();
    private static volatile String problem;

    private HudCluster() {
    }

    /**
     * Replaced by the patch: Maps' names, separated by spaces: the guidance's current state, then in the state the step ahead,
     * the meters to it, the meters to the next destination, the method for the seconds to it, whether the car is on the
     * route and ever was, and the meters to the end of the route.
     */
    public static String guidanceNames() {
        return "";
    }

    /**
     * Replaced by the patch: Maps' names in a step: its kind, its side, how sharp it is, the roundabout's exit, the method
     * for the cue of the road it leads to, that cue's method for the name, and in the step again the side of the traffic and
     * Maps' words for it.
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
            equipped = preferences.getInt(KEY_CAR, 0) != 0;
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

    /** elapsedRealtime at Maps' start. */
    static long startedAt() {
        return startedAt;
    }

    /**
     * Whether the head-up display's class still has to open. The readers of the TS car adapter (BYD battery, WheelSpeed,
     * CarSpeedProbe) ask before their first use of it and wait while this says yes: the display's library hears of the
     * adapter's connection only at the moment it is made (BydScreens' link). Yes only at a start of Maps with the display
     * chosen, on a car that has one, and for half a minute at most. Any thread, also before Application.onCreate.
     */
    static boolean opensFirst(Context context) {
        if (settled) return false;
        try {
            long now = SystemClock.elapsedRealtime();
            if (firstAskedAt == 0) firstAskedAt = now;
            if (now - firstAskedAt < FIRST_MS && hudChosen(context) && (preferences(context).getInt(KEY_CAR, 0) & HUD_BIT) != 0
                    && SafeMode.on(context, SafeMode.HUD_CLUSTER)) return true;
        } catch (Throwable error) {
            ReportLog.w(TAG, "the head-up display is not waited for: " + BydEnergyReader.describe(error));
        }
        settle();
        return false;
    }

    // It opened, cannot open now, or is not chosen: the readers of the car's adapter go on.
    private static void settle() {
        if (settled) return;
        settled = true;
        if (firstAskedAt != 0) readersWaited = SystemClock.elapsedRealtime() - firstAskedAt;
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

    // What this car has, and what an earlier run of Maps left on: clear() takes that off, also with the feature switched off or
    // in safe mode.
    private static void look() {
        try {
            if (screens == null) {
                BydScreens found = new BydScreens(app);
                found.find();
                int has = (found.hud() ? HUD_BIT : 0) | (found.card() ? CARD_BIT : 0) | (found.picture() ? MAP_BIT : 0);
                equipped = has != 0;
                SharedPreferences preferences = preferences(app);
                leftOn = preferences.getInt(KEY_LEFT, 0) & has;
                preferences.edit().putInt(KEY_CAR, has).putString(KEY_CAR_TEXT, found.report().toString()).putString(KEY_CAR_OF, thisCar())
                        .putInt(KEY_LEFT, leftOn).commit();
                if (leftOn != 0) ReportLog.i(TAG, "left on by an earlier run: " + leftOn);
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
        // Also before something is chosen, on a car that has it: in a parked car Maps gives a distance only at the trip's
        // start, and that arrow is the one to show when the driver chooses the display later.
        if (!wanted && !(allowed && equipped)) return;
        try {
            Turn read = TurnReader.read(guidance, guidanceNames(), stepNames());
            if (read == null) return;
            long now = SystemClock.elapsedRealtime(), before = turnAt;
            said = read;
            readings++;
            if (!read.shows()) {
                // Maps has no distance while the car is not on the route yet, as in the parking space where the trip starts:
                // the last arrow stays, and is sent again. Not one of a route that the driver left, nor of an earlier trip.
                withoutDistance++;
                Turn last = turn;
                if (last != null && last.shows() && !read.offRoute() && (guiding || now - before <= STALE_TICK_MS)) read = last;
            } else if (read.offRoute()) {
                offRouteWithDistance++;
            }
            turn = read;
            turnAt = now;
            if (!ticking || now - before > FRESH_MS) wake();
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

    /**
     * Injection point: the app's tasks after one was removed, as from the recent apps. Maps ends its guidance only when none is
     * left. The report screen's card or the one in the floating window would keep it going with no Maps in sight, and with it
     * the turns in front of the driver: while something is chosen here, these two do not count. Main thread.
     */
    public static List<ActivityManager.AppTask> tasksLeft(List<ActivityManager.AppTask> tasks) {
        if (!wanted) return tasks;
        try {
            List<ActivityManager.AppTask> left = new ArrayList<>();
            int ours = 0;
            for (ActivityManager.AppTask task : tasks) {
                try {
                    if (FloatingMaps.isOurTask(task.getTaskInfo())) ours++;
                    else left.add(task);
                } catch (IllegalArgumentException gone) {
                    // Removed in the meantime, as when everything is closed at once.
                }
            }
            ReportLog.i(TAG, "a task was removed; left: " + left.size() + " of Maps, " + ours + " of ours");
            return left;
        } catch (Throwable error) {
            problem("tasks not read: " + BydEnergyReader.describe(error));
            return tasks;
        }
    }

    /**
     * Injection point: no task of Maps is left ({@link #tasksLeft}), and its navigation service is about to end the guidance.
     * Maps itself can live on after that, but {@link #guidance} would not be told: what calls it went with the screen.
     */
    public static void closed() {
        closings++;
        ReportLog.i(TAG, guiding ? "Maps closed during guidance" : "Maps closed");
        guidance(false);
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
        boolean clearing = false, opening = false;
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
                hudRestarts = 0;
                mapProblem = null;
                mapLost = 0;
            } else if (activeSince == 0) {
                activeSince = now;
            }
            boolean hud = car != null && car.hud() && hudChosen(app);
            // Opened as soon as they are chosen, so they are connected when guidance starts.
            // Followed until connected: a missed connection is told before the first turn.
            if (hud && wanted) opening = !car.takesCalls(true) && car.connecting(true);
            settle();
            if (car != null && wanted && !clusterChosen(app).equals(OFF)) car.takesCalls(false);
            String view = active ? view(car) : OFF;
            boolean waits = hud(car, active && hud, view, current, now);
            cluster(car, view, current, now);
            clearing = clear(car, now);
            ticking = active;
            if (stale && !waits) next = hudRunning ? HUD_RESEND_MS : STALE_TICK_MS;
        } catch (Throwable error) {
            problem("update failed: " + BydEnergyReader.describe(error));
            next = STALE_TICK_MS;
        }
        if (ticking || clearing || opening) handler.postDelayed(tick, ticking ? next : TICK_MS);
        else rest();
    }

    // Takes off what an earlier run of Maps left on, once the car's classes take calls; whether that still waits.
    private static boolean clear(BydScreens car, long now) {
        int left = car == null ? 0 : leftOn & ~notOpened & ((hudRunning ? 0 : HUD_BIT) | (showing.equals(OFF) ? CARD_BIT | MAP_BIT : 0));
        if (left == 0) return false;
        if (now - startedAt < CAR_START_MS) return true;
        // The car's service can be away for a moment (the camera in R ends it): the display would not hear this.
        boolean deaf = (left & HUD_BIT) != 0 && car.hudDeaf();
        if (deaf && car.hudDownFor(GIVE_UP_MS)) {
            // Still marked: the next start of Maps takes it off.
            ReportLog.i(TAG, "head-up display not taken off: no connection to the car");
            notOpened |= HUD_BIT;
            left &= ~HUD_BIT;
            deaf = false;
        }
        // Not kept while the classes open and answer: if that ends Maps, it does so once.
        keep(leftOn & ~(deaf ? left & ~HUD_BIT : left));
        boolean waits = false;
        for (int bit : new int[]{HUD_BIT, CARD_BIT, MAP_BIT}) {
            if ((left & bit) == 0) continue;
            boolean ofHud = bit == HUD_BIT;
            if (ofHud && deaf) {
                waits = true;
            } else if (car.takesCalls(ofHud)) {
                leftOn &= ~bit;
                if (ofHud) car.stopHud();
                else car.stopCluster(bit == CARD_BIT ? BydScreens.CARD : BydScreens.PICTURE);
                ReportLog.i(TAG, (ofHud ? "head-up display" : "cluster") + " of an earlier run off, the car's answers: " + car.answers(ofHud));
            } else if (car.connecting(ofHud)) {
                waits = true;
            } else {
                notOpened |= bit;
                keep(leftOn & (~left | notOpened | (deaf ? HUD_BIT : 0)));
            }
        }
        return waits;
    }

    /** Whether it waits for the cluster's map. */
    private static boolean hud(BydScreens car, boolean show, String view, Turn turn, long now) {
        if (!show) {
            hudHeldSince = 0;
            if (hudRunning) endHud(car);
            return false;
        }
        // The car was told of a map after the head-up display's start, even if that map failed or is gone by now. Ended here,
        // started with a later tick. Without its connection the car would hear neither.
        if (hudRunning && pictureAt >= hudStartedAt && now - pictureAt >= HUD_AFTER_MAP_MS && !(isMap(view) && mapUpAt == 0)
                && (hudRestarts < HUD_RESTARTS || now - hudStartedAt >= HUD_REST_MS) && !car.hudDeaf()) {
            hudRestarts++;
            hudAgain++;
            ReportLog.i(TAG, "head-up display starts again: a map came to the cluster after it");
            endHud(car);
            return true;
        }
        if (!hudRunning) {
            if (now - startedAt < CAR_START_MS || !car.takesCalls(true)) return false;
            if (mapFirst(view, now) || hudEndedAt != 0 && now - hudEndedAt < HUD_PAUSE_MS) return true;
            leftOn(HUD_BIT, true);
            notOpened &= ~HUD_BIT;
            car.startHud();
            hudRunning = true;
            hudStartedAt = now;
            hudHeldSince = 0;
            hudSent = null;
            ReportLog.i(TAG, "head-up display on");
            ReportBuilder.saveSnapshot(app, true);
        }
        if (!turn.shows()) {
            hudSent = null;
            return false;
        }
        int icon = turn.icon();
        String[] distance = TurnReader.distance(turn.meters, MapsUnits.miles());
        String sent = icon + "|" + String.join(" ", distance) + "|" + turn.road;
        if (sent.equals(hudSent) && now - hudSentAt < HUD_RESEND_MS) return false;
        if (hudSent != null) hudGap = Math.max(hudGap, now - hudSentAt);
        hudSentAt = now;
        hudSent = sent;
        car.hud(icon, turn.meters, distance, turn.road);
        remember(turn);
        return false;
    }

    private static void endHud(BydScreens car) {
        hudRunning = false;
        hudSent = null;
        hudEndedAt = SystemClock.elapsedRealtime();
        car.stopHud();
        // Said again by clear() when it did not hear it.
        if (!car.hudDeaf()) leftOn(HUD_BIT, false);
        stopped("head-up display off, the car's answers: " + car.answers(true));
    }

    // Whether the head-up display, not started yet, waits for the map that is about to open on the cluster.
    private static boolean mapFirst(String view, long now) {
        // That map itself waits for the look at the last run, which can take long.
        if (!isMap(view) || !crashesChecked && now - startedAt < CRASH_CHECK_MS) return false;
        if (mapUpAt != 0 && view.equals(showing)) return now - mapUpAt < HUD_AFTER_MAP_MS;
        if (hudHeldSince == 0) hudHeldSince = now;
        return now - hudHeldSince < MAP_WAIT_MS;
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
            if (view.equals(OFF) || car != null && (now - startedAt < CAR_START_MS || car.connecting(false))) return;
            // Maps is busy when guidance starts, and the map waits for the look at how the last run of Maps ended.
            if (isMap(view) && (now - activeSince < MAP_DELAY_MS || !crashesChecked && now - startedAt < CRASH_CHECK_MS)) return;
            showing = view;
            if (isMap(view)) {
                if (car != null && car.picture()) {
                    leftOn(MAP_BIT, true);
                    car.startPicture(view.equals(SMALL));
                    pictureAt = now;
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
            if (car.keepPicture(view.equals(SMALL))) {
                pictureAt = now;
                if (mapUpAt != 0) mapUpAt = now;
            }
        }
    }

    private static void leave(BydScreens car) {
        String was = showing;
        showing = OFF;
        if (was.equals(OFF)) return;
        boolean map = isMap(was);
        if (map) {
            mapUpAt = 0;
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
                post(() -> {
                    if (view.equals(showing)) mapUpAt = pictureAt = SystemClock.elapsedRealtime();
                }, 0);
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
                    mapUpAt = 0;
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
        if (!turn.shows()) return;
        boolean miles = MapsUnits.miles();
        int icon = turn.icon();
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
        remember(turn);
    }

    // For the report: a driver who saw a wrong arrow sends it later, often after the trip. Each kind once, so that many plain
    // turns do not push out a rare one; the report has them sorted and without times, as their order would tell the route.
    private static void remember(Turn turn) {
        String picture = turn.icon() + " " + turn.type + " " + turn.side + " " + turn.sharpness + " " + turn.exit
                + (turn.leftTraffic ? " traffic left" : " traffic right");
        synchronized (pictures) {
            pictures.remove(picture);
            if (pictures.size() == PICTURES) pictures.remove(pictures.iterator().next());
            pictures.add(picture);
        }
    }

    // Written before the car shows something, so the next start can take it off when Maps ends in between.
    private static void leftOn(int bit, boolean on) {
        leftOn = on ? leftOn | bit : leftOn & ~bit;
        keep(leftOn);
    }

    private static void keep(int bits) {
        SharedPreferences preferences = preferences(app);
        if (preferences.getInt(KEY_LEFT, 0) != bits) preferences.edit().putInt(KEY_LEFT, bits).commit();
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

    static SharedPreferences preferences(Context context) {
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
        return UiDensityPatch.language(context).choose("HUD and instrument cluster", "HUD และหน้าปัดรถ",
                "HUD y cuadro de instrumentos");
    }

    /** Injection point: the row subtitle. */
    public static String getSettingsSummary(Context context) {
        return summary(context, UiDensityPatch.language(context));
    }

    // The row's own text (the row is found by it to change it in place).
    private static String summary(Context context, AppLanguage.Language language) {
        if (!SafeMode.on(context, SafeMode.HUD_CLUSTER)) {
            return language.choose("Off for now (back on in ", "ปิดชั่วคราว (เปิดคืนใน ", "Desactivado por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        int has = has(context);
        List<String> shown = new ArrayList<>();
        if ((has & HUD_BIT) != 0 && hudChosen(context)) shown.add("HUD");
        String view = offered(has, clusterChosen(context));
        if (!view.equals(OFF)) shown.add(language.choose("cluster: ", "หน้าปัด: ", "cuadro: ") + name(view, language).toLowerCase(Locale.ROOT));
        if (shown.isEmpty()) return language.choose("Off · no guidance on the HUD or the cluster",
                "ปิด · ไม่แสดงการนำทางบน HUD และหน้าปัด", "Desactivado · sin indicaciones en el HUD ni en el cuadro");
        return language.choose("During guidance · ", "ตอนนำทาง · ", "Durante la navegación · ") + String.join(", ", shown);
    }

    private static String offered(int has, String view) {
        if (isMap(view)) return (has & MAP_BIT) != 0 ? view : OFF;
        return view.equals(CARD) && (has & CARD_BIT) != 0 ? CARD : OFF;
    }

    private static String name(String view, AppLanguage.Language language) {
        switch (view) {
            case CARD:
                return language.choose("Turn card", "การ์ดเลี้ยว", "Tarjeta de giro");
            case SMALL:
                return language.choose("Small map", "แผนที่เล็ก", "Mapa pequeño");
            case FULL:
                return language.choose("Full map", "แผนที่เต็ม", "Mapa completo");
            default:
                return language.choose("Off", "ปิด", "Desactivado");
        }
    }

    private static String caption(String view, AppLanguage.Language language) {
        switch (view) {
            case CARD:
                return language.choose("BYD's own card: arrow, distance, next road and arrival time",
                        "การ์ดของ BYD: ลูกศร ระยะ ถนนถัดไป และเวลาถึง",
                        "La tarjeta propia de BYD: flecha, distancia, próxima calle y hora de llegada");
            case SMALL:
                return language.choose("Google's map in the cluster's navigation area",
                        "แผนที่ Google ในช่องนำทางของหน้าปัด",
                        "El mapa de Google en el área de navegación del cuadro");
            case FULL:
                return language.choose("Google's map across the cluster", "แผนที่ Google เต็มหน้าปัด",
                        "El mapa de Google en todo el cuadro");
            default:
                return language.choose("The cluster as it is", "หน้าปัดเหมือนเดิม", "El cuadro tal como está");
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
        AppLanguage.Language language = UiDensityPatch.language(host);
        String before = summary(host, language);
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        String close = language.choose("Close", "ปิดหน้าต่าง", "Cerrar");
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
        content.addView(line(themed, colors, language.choose("Shown during guidance only", "แสดงเฉพาะตอนนำทาง",
                "Se muestra solo durante la navegación")));
        int has = has(host);
        if ((has & HUD_BIT) != 0) {
            content.addView(TrafficDelay.choice(host, themed, colors, "HUD", new String[]{OFF, ON},
                    new String[]{language.choose("Off", "ปิด", "Desactivado"), language.choose("On", "เปิด", "Activado")},
                    new String[]{language.choose("The HUD as it is", "HUD เหมือนเดิม", "El HUD tal como está"),
                            language.choose("Arrow, distance and next road", "ลูกศร ระยะ และถนนถัดไป", "Flecha, distancia y próxima calle")},
                    () -> hudChosen(host) ? ON : OFF, value -> setHud(host, value.equals(ON))));
        }
        TextView crashed = line(themed, colors, language.choose(
                "Maps crashed while its map was on the cluster, so the map was turned off. Choose a map to try again.",
                "Maps ปิดตัวเองตอนแสดงแผนที่บนหน้าปัด จึงหยุดแสดงแผนที่ไว้ เลือกแผนที่อีกครั้งเพื่อลองใหม่",
                "Maps se cerró al mostrar el mapa en el cuadro, así que se desactivó el mapa. Elige un mapa para reintentar."));
        View permission = permission(host, themed, colors, language);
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
                names[i] = name(views.get(i), language);
                captions[i] = caption(views.get(i), language);
            }
            content.addView(TrafficDelay.choice(host, themed, colors, language.choose("Instrument cluster", "หน้าปัดรถ", "Cuadro de instrumentos"), views.toArray(new String[0]),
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
                    if (row != null) row.setText(summary(host, language));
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
    private static View permission(Activity host, Context themed, M3.Colors colors, AppLanguage.Language language) {
        LinearLayout section = new LinearLayout(themed);
        section.setOrientation(LinearLayout.VERTICAL);
        Intent page = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + host.getPackageName()));
        if (page.resolveActivity(host.getPackageManager()) == null) {
            TextView command = line(themed, colors, (language.choose("The map needs \"Display over other apps\". Run this once over ADB:\n",
                    "แผนที่ต้องได้สิทธิ์แสดงทับแอปอื่น สั่งครั้งเดียวผ่าน ADB:\n",
                    "El mapa necesita \"Mostrar sobre otras apps\". Ejecuta esto una vez por ADB:\n")
                    + "adb shell appops set " + host.getPackageName() + " SYSTEM_ALERT_WINDOW allow"));
            command.setTextIsSelectable(true);
            section.addView(command);
            return section;
        }
        section.addView(line(themed, colors, language.choose(
                "The map needs \"Display over other apps\". Tap Allow, then turn it on for Maps on the page that opens.",
                "แผนที่ต้องได้สิทธิ์แสดงทับแอปอื่น กด อนุญาต แล้วเปิดสวิตช์ของ Maps ในหน้าที่เปิดขึ้น",
                "El mapa necesita \"Mostrar sobre otras apps\". Toca Permitir y actívalo para Maps en la página que se abre.")));
        TextView allow = M3.text(themed, 16, colors.primary, true);
        allow.setText(language.choose("Allow", "อนุญาต", "Permitir"));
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
        Turn current = turn, last = said;
        BydScreens car = screens;
        long sinceArrow = hudRunning && hudSent != null ? SystemClock.elapsedRealtime() - hudSentAt : 0;
        JSONArray arrows = new JSONArray();
        synchronized (pictures) {
            for (String picture : new TreeSet<>(pictures)) arrows.put(picture);
        }
        return new JSONObject()
                .put("on", SafeMode.on(context, SafeMode.HUD_CLUSTER))
                .put("hud", hudChosen(context))
                .put("cluster", clusterChosen(context))
                .put("map_crashed", preferences(context).getBoolean(KEY_MAP_CRASHED, false))
                .put("guiding", guiding)
                .put("readings", readings)
                .put("hud_running", hudRunning)
                .put("readers_waited_ms", readersWaited)
                .put("without_distance", withoutDistance)
                .put("off_route_with_distance", offRouteWithDistance)
                .put("hud_longest_gap_ms", Math.max(hudGap, sinceArrow))
                .put("hud_started_again", hudAgain)
                .put("closed", closings)
                .put("cluster_shows", showing)
                .put("map_problem", mapProblem == null ? JSONObject.NULL : mapProblem)
                .put("problem", problem == null ? JSONObject.NULL : problem)
                .put("maps_says", last == null ? JSONObject.NULL : new JSONObject()
                        .put("type", last.type)
                        .put("distance_known", last.meters >= 0)
                        .put("trip_distance_known", last.tripMeters > 0)
                        .put("on_route", last.onRoute)
                        .put("been_on_route", last.beenOnRoute))
                .put("turn", current == null ? JSONObject.NULL : new JSONObject()
                        .put("type", current.type)
                        .put("side", current.side)
                        .put("sharpness", current.sharpness)
                        .put("exit", current.exit)
                        .put("left_traffic", current.leftTraffic)
                        .put("icon", current.icon())
                        .put("road_known", !current.road.isEmpty())
                        .put("trip_distance_known", current.tripMeters > 0)
                        .put("age_s", (SystemClock.elapsedRealtime() - turnAt) / 1000))
                .put("pictures", arrows)
                .put("car", car != null ? car.report() : stored(context))
                .put("map", ClusterMap.report(context));
    }
}
