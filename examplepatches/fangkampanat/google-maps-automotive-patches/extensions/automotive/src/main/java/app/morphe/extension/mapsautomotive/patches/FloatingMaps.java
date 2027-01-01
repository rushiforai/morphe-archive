package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.util.Rational;
import android.content.ComponentCallbacks2;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.RectF;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;

/**
 * Floating Maps window (patch "Floating Maps window", switch "floating_maps").
 * <p>
 * During guidance, while none of Maps' screens is in front (BYD's camera, another app full screen, Home), a small
 * window over the other app shows Google's compact guidance screen: LimitedMapsActivity, which Maps declares for a
 * launcher's map card (next turn, map, arrival). The card runs on a private virtual display that Maps Car owns, and the
 * window shows that display's picture.
 * <ul>
 * <li>The card is started once, during guidance, while a Maps screen is in front with the input focus. Starting an activity
 * on another display can move the input focus there; if Maps loses it, Maps' task is moved to the front again, so no
 * other app is left without the focus. Not in R or once another screen (BYD's camera) came up over Maps: the move would
 * cover it. A start the system drops is tried again on a new display, later each time.</li>
 * <li>After guidance the card stays open, hidden, for the next one, so Maps' own map stands still only the first time
 * (Maps declares it for a launcher, where it stays open all the time). It goes when Maps' own screen is closed or made
 * anew, when the system is short of memory outside guidance, and when Maps is left while the card did not go to sleep
 * (a card that is only paused would keep Maps' process as important as one on screen).</li>
 * <li>The card is a second map, and opening it holds Maps' own map still for about a second. So it waits 8 s after
 * guidance began, while Maps zooms in, and then for the car to stand still; from 30 s on it no longer waits for that.
 * If Maps is left before, the window shows only after Maps was in front again.</li>
 * <li>The card draws 20 frames a second, Maps' own map 30: the picture is small, and it takes a third less work.</li>
 * <li>Except under the reverse camera, on a BYD from Android 10 on: when R brought the camera up over Maps before the
 * card opened, the card opens as the gear goes from R to D, while the camera still covers Maps. (In R itself BYD's
 * system drops every start but the camera's.) Maps' task is not moved then: the camera stays, and Maps gets the input
 * focus back once it is in front again. Until then, or until the screen is touched, hardware keys go to the card; the
 * camera's own button does not need the focus (the system broadcasts it).</li>
 * <li>The display has no surface until the window shows, and the card draws nothing meanwhile. The system does not
 * always stop it, though: it laid its screen out again with every guidance update, once a second. So its layout is
 * held while no window shows (Android 10 on).</li>
 * <li>Guidance: Maps' own navigation notification, ongoing and with an action (its exit button). Maps posts the same
 * notification without actions in its driving mode, which is not guidance. The end counts only when a second look 2 s
 * later agrees, since Maps replaces the notification at times.</li>
 * <li>The window starts at the bottom right, medium size (640×540 px), 24 px from the edges. Dragging moves it, its
 * top-left corner resizes it, and both are saved. A tap opens Maps; taps do not reach the map. The X hides it until a
 * Maps screen is in front again.</li>
 * <li>On BYD, it shows only in D (M and S count as D; the owner can turn that off): not in P, R or N, so never over the
 * rear camera (the gear is read every 0.5 s while it shows), and after another gear only once D has held 30 s, so it
 * does not flicker while parking.</li>
 * <li>The owner can keep it off Home: while the home app's task is the most recent of the tasks Android lists to this
 * app (the home app's and Maps' own).</li>
 * <li>It needs "Display over other apps" (SYSTEM_ALERT_WINDOW, which the patch declares), granted on the system's page
 * from the Settings dialog. The dialog also turns the window on or off and sets its size and opacity.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class FloatingMaps {
    private static final String TAG = "MorpheFloatingMaps";
    /** Must match the activity the patch checks in the manifest. */
    static final String CARD_ACTIVITY = "com.google.android.apps.gmm.car.embedded.activity.LimitedMapsActivity";
    private static final String PREFERENCES = "morphe_floating_maps", KEY_ON = "on", KEY_RIGHT = "right", KEY_BOTTOM = "bottom",
            KEY_WIDTH = "width", KEY_HEIGHT = "height", KEY_OPACITY = "opacity", KEY_ONLY_D = "only_in_d",
            KEY_HIDE_P_R = "hide_in_p_r", KEY_NOT_OVER_HOME = "hide_over_home", KEY_PIP = "picture_in_picture",
            KEY_PIP_RATIO = "pip_ratio";
    /**
     * The system refused the card's start with a SecurityException (Android 12 on a DiLink 5.0 Yuan Up, an owner's report:
     * "Permission Denial: starting Intent … with launchDisplayId", at every try; Android 10 allows it): the error text and
     * the Android version it came on, after CARD_REFUSALS in a row (Android 10 throws the same once when the display is
     * gone). While the version is the same no card is started; turning the window off and on in Settings tries again.
     */
    private static final String KEY_REFUSED = "card_refused", KEY_REFUSED_SDK = "card_refused_sdk";
    private static final int CARD_REFUSALS = 3;
    /** The window's sizes in px: small, medium (the default), large. */
    static final int[][] SIZES = {{480, 400}, {640, 540}, {800, 680}};
    static final int DEFAULT_WIDTH = 640, DEFAULT_HEIGHT = 540, MARGIN = 24, MIN_WIDTH = 320, MIN_HEIGHT = 180;
    /** The window's opacity choices in percent; the first is the default. */
    static final int[] OPACITIES = {100, 75, 50, 25};
    private static final int CARD_DPI = 160;
    /**
     * The card's frames a second (Maps' screens draw 30 without it), in the extra that they read in onCreate; the patch
     * checks that they still do. At 60 Hz the frame rates that come out even are 30, 20 and 15.
     */
    static final int CARD_FPS = 20;
    private static final String CARD_FPS_EXTRA = "updateFrameRate";
    /** DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY and the hidden DESTROY_CONTENT_ON_REMOVAL (1 << 8). */
    private static final int DISPLAY_FLAGS = DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY | 1 << 8;
    /** Notification.CATEGORY_NAVIGATION (an API 29 constant). */
    private static final String NAVIGATION = "navigation";
    static final long WATCH_MS = 2000, GUIDING_WATCH_MS = 5000, QUICK_WATCH_MS = 1000, COVER_DELAY_MS = 700,
            FOCUS_CHECK_MS = 600, RELEASE_TIMEOUT_MS = 3000, CARD_START_MS = 10_000, CARD_RETRY_MAX_MS = 60_000,
            OFF_CONFIRM_MS = 2000, RECENT_GUIDANCE_MS = 10 * 60_000, D_HOLD_MS = 30_000;
    /**
     * After guidance began: no card before CARD_SETTLE_MS (Maps zooms in); until CARD_LATEST_MS only while the car stands
     * still, up to STILL_KMH (a GPS speed is not exactly 0 then).
     */
    static final long CARD_SETTLE_MS = 8000, CARD_LATEST_MS = 30_000;
    static final double STILL_KMH = 3;
    /** The card's layout is held this long after it was created or paused or its window went, once its screen is built. */
    static final long CARD_HOLD_MS = 2000;
    /** Outside guidance with Maps left, a kept card must have stopped (its display is off) after this long. */
    static final long CARD_SLEEP_MS = 5000;
    /**
     * R read within CAMERA_COVER_MS after Maps was left (the first look or two): the reverse camera covers Maps. It is
     * taken to be there still for CAMERA_MS after the last R.
     */
    static final long CAMERA_COVER_MS = 2000, CAMERA_MS = 5000;
    /** Failed gear readings in a row that keep the last gear before it counts as unknown. */
    static final int GEAR_MISSES = 5;
    /** While PiP may open under the gear rule and Maps is on screen (full or in PiP): the gear this often (a look is 1 s). */
    static final long PIP_GEAR_MS = 500;
    /** While the window shows over another screen and the gear is watched: the gear this often (a look is 1 s). */
    static final long WINDOW_GEAR_MS = 500;
    /** Must match the report screen and its launcher entry in the manifest; it runs in its own process, outside [inFront]. */
    private static final String REPORT_ACTIVITY = "app.morphe.extension.mapsautomotive.patches.ReportActivity",
            REPORT_LAUNCHER = "app.morphe.extension.mapsautomotive.patches.ReportLauncher";

    // Main thread only.
    private static Application application;
    private static Handler main;
    private static boolean installed, guiding, dismissed, cardRequested, noCardLogged, gearTried, homeTried, lastHome, cardRefused;
    /** Maps' own screen was closed or made anew since the card opened: the card is not kept for the next guidance. */
    private static boolean cardOutdated;
    /** The card is stopped, not only paused. Read by the problem report too. */
    private static volatile boolean cardStopped;
    /** On a BYD, no window before this: guidance was first seen with Maps covered, maybe by the camera. Uptime, 0: none. */
    private static long coveredStartHold;
    /** A card was started under the reverse camera, so Maps may lack the input focus when it comes back. */
    private static boolean focusOwed;
    private static int startFailures, lastGear = BydGear.UNKNOWN, gearMisses, refusals;
    /**
     * [offSince]: when guidance was first missed (0: not missed); [retryAt]: no card start before this; [driveSince]:
     * when D (or M, S) began, 0 in other gears; [guidingSince]: when this guidance was first seen; [coveredSince]: when the
     * last of Maps' screens was left; [reverseAt]: the last R read under the reverse camera (0: none). Uptime.
     */
    private static long cardRequestedAt, offSince, lastGuidingAt, retryAt, driveSince, guidingSince, coveredSince, reverseAt;
    private static BydGear gear;
    private static String homePackage;
    /** Maps' screens that are started (visible), the card excepted. */
    private static final Set<Activity> inFront = Collections.newSetFromMap(new WeakHashMap<>());
    /** Maps' screens between onPause and onResume, the card excepted. */
    private static final Set<Activity> paused = Collections.newSetFromMap(new WeakHashMap<>());
    private static WeakReference<Activity> card;
    /** The card's display; [retiring] is the previous one, released once its card is gone. */
    private static VirtualDisplay display, retiring;
    private static View window;
    private static WindowManager.LayoutParams windowParams;
    /** The screen the window was last fitted to. */
    private static Point windowScreen;
    private static SurfaceView picture;

    // For the problem report, read from another thread.
    private static volatile boolean reportGuiding, reportCard, reportShowing, reportHome, reportHeld;
    private static volatile int cardStarts, cardReuses, shown, closedByX, focusRestores, droppedStarts, taps, reportFlags = -1, reportActions;
    /** Maps' memory in MB before the card opened, and after a guidance with the card kept; 0: not read. */
    private static volatile long memoryBefore, memoryKept;
    /** Why the last card went. */
    private static volatile String cardGone;
    private static volatile String lastError, reportGear, gearStatus, reportRefused;

    private static final Runnable watcher = FloatingMaps::watch;
    private static final Runnable coverCheck = FloatingMaps::watch;
    private static final Runnable windowGearCheck = FloatingMaps::checkWindowGear;
    private static final Runnable cardHold = FloatingMaps::holdCard;
    private static final Runnable cardSleepCheck = FloatingMaps::checkCardSleeps;

    // Picture-in-picture, an option for systems where the card cannot start (Android 11+ refuses an app's activity on
    // its own untrusted virtual display, e.g. DiLink 5): during guidance MapsActivity (which declares
    // supportsPictureInPicture) has the system's auto-enter turned on, so leaving Maps for Home or another app shrinks
    // Maps itself into the PiP window. No card is started then. Off by default: the card stays the floating window.
    static final int[][] PIP_RATIOS = {{3, 4}, {9, 16}, {1, 2}};
    private static volatile boolean usePip;
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final Set<Activity> pipOn = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Activity> pipOff = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean lastInPip;
    private static volatile boolean pipSupported, pipAuto;
    private static volatile int pipEntered, pipSets;
    private static volatile String pipError;
    // In PiP only the map and a small direction strip show; the strip's text size follows the Size chips.
    private static final float[] PIP_TEXT = {0.85f, 1f, 1.25f};
    private static final String PIP_STRIP_TAG = "morphe_pip_directions";
    private static final Set<Activity> pipWatched = Collections.newSetFromMap(new WeakHashMap<>());
    private static final java.util.Map<View, Integer> pipHidden = new WeakHashMap<>();
    private static volatile int pipHides;
    private static volatile String pipMap, pipStrip;
    // Back from PiP to full screen, Maps opens itself again like a tap on its icon: BYD's DiLink keeps its Home dock
    // (app shortcuts, car widgets) over Maps otherwise, since a PiP window going full screen is not an app start to it.
    private static final Set<Activity> pipWasOn = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile int pipReopens;
    private static volatile String pipReopen;
    private static volatile String pipCover;
    private static View coverView;
    private static Bitmap coverBitmap;
    // The gear rule in PiP: a PiP window cannot be hidden for a while as the card is, only closed, and it stays above the
    // rear camera. So with "Only in D" on a BYD it may open only once D has held 30 s, never without a gear reading (a
    // BYD without a working gear reader included), and P, R or N close it at once, as the end of guidance does. It opens
    // again the next time Maps is left.
    private static final Runnable pipGearCheck = FloatingMaps::checkPipGear;
    /** Seen in PiP since it last left PiP or stopped: the gear is read once at each entry. A close leaves it set. */
    private static final Set<Activity> pipEntrySeen = Collections.newSetFromMap(new WeakHashMap<>());
    private static long pipClosedAt;
    private static volatile int pipCloses;
    private static volatile String pipWait, pipClose;

    private FloatingMaps() {
    }

    /** Injection point: start of MapsActivity's onCreate. */
    public static void install(Activity activity) {
        try {
            if (installed || !SafeMode.on(activity, SafeMode.FLOATING_MAPS)) return;
            installed = true;
            application = activity.getApplication();
            main = new Handler(Looper.getMainLooper());
            application.registerActivityLifecycleCallbacks(new Lifecycle());
            application.registerComponentCallbacks(new Memory());
            reportRefused = refusal(activity);
            cardRefused = reportRefused != null;
            pipSupported = pipAvailable(activity);
            usePip = pipSupported && preference(activity, KEY_PIP, false);
            ReportLog.i(TAG, "picture-in-picture " + (pipSupported ? "supported" : "not supported by this system")
                    + (usePip ? ", chosen instead of the card" : ""));
            ReportLog.i(TAG, "Floating Maps window " + (userOn(activity) ? "on" : "off in Settings")
                    + ", display over other apps " + (Settings.canDrawOverlays(activity) ? "allowed" : "not allowed")
                    + (cardRefused ? "; the system refused the card at an earlier start, none is started (" + reportRefused + ")" : ""));
        } catch (Throwable error) {
            note("not installed", error);
        }
    }

    // Main thread.
    private static final class Memory implements ComponentCallbacks2 {
        @Override
        public void onTrimMemory(int level) {
            // Outside guidance nothing needs the card: it goes before the system closes Maps itself. During guidance the
            // level is looked at when it ends: the system sends each level once.
            if (!guiding && display != null && memoryShort(level)) tearDown("memory low, level " + level);
        }

        @Override
        public void onLowMemory() {
            if (!guiding && display != null) tearDown("memory low");
        }

        @Override
        public void onConfigurationChanged(Configuration configuration) {
            fitWindow();
        }
    }

    /**
     * The system is short of memory. Not TRIM_MEMORY_UI_HIDDEN (each time Maps is left) nor TRIM_MEMORY_BACKGROUND (Maps
     * is the last it would close). Plain Java.
     */
    static boolean memoryShort(int level) {
        return level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL || level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE;
    }

    // Why the card is not kept as guidance ends, or null.
    private static String memoryShortNow() {
        try {
            ActivityManager.RunningAppProcessInfo state = new ActivityManager.RunningAppProcessInfo();
            ActivityManager.getMyMemoryState(state);
            if (memoryShort(state.lastTrimLevel)) return "memory low, level " + state.lastTrimLevel;
            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            ((ActivityManager) application.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(memory);
            return memory.lowMemory ? "memory low" : null;
        } catch (Throwable error) {
            note("memory state not read", error);
            return null;
        }
    }

    // The map on the instrument cluster is left out: Maps itself can be covered all the same.
    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
            if (isOurCard(activity)) {
                card = new WeakReference<>(activity);
                cardStopped = false;
                reportCard = true;
                ReportLog.i(TAG, "card created on display " + displayId(activity));
                holdCardLater();
                ReportBuilder.saveSnapshot(application, true);
            }
        }

        @Override
        public void onActivityStarted(Activity activity) {
            if (ClusterMap.hosts(activity)) return;
            if (isOurCard(activity)) {
                if (card() == activity) cardStopped = false;
                return;
            }
            inFront.add(activity);
            mapsInFront();
        }

        @Override
        public void onActivityStopped(Activity activity) {
            if (ClusterMap.hosts(activity)) return;
            if (isOurCard(activity)) {
                if (card() == activity) cardStopped = true;
                return;
            }
            inFront.remove(activity);
            // Stopped while in PiP: the PiP window was closed (by its own close button or by us), so Maps' next start is
            // no return from PiP.
            if (activity.isInPictureInPictureMode()) pipWasOn.remove(activity);
            pipEntrySeen.remove(activity);
            if (inFront.isEmpty()) {
                coveredSince = SystemClock.uptimeMillis();
                main.removeCallbacks(coverCheck);
                main.postDelayed(coverCheck, COVER_DELAY_MS);
                checkCardSleepsLater();
            }
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (ClusterMap.hosts(activity)) return;
            Activity current = card != null ? card.get() : null;
            if (current == activity) {
                card = null;
                reportCard = false;
                reportHeld = false;
                // A relaunch for a configuration change: the new card registers itself on the same display.
                if (activity.isChangingConfigurations()) {
                    ReportLog.i(TAG, "card relaunched for a configuration change");
                    return;
                }
                cardRequested = false;
                ReportLog.i(TAG, "card closed" + (activity.isFinishing() ? "" : " by the system"));
                hideWindow("card closed");
                releaseRetiring();
                // Kept after guidance and closed by the system: the next guidance gets a new display.
                if (!guiding) tearDown("card closed");
                ReportBuilder.saveSnapshot(application, true);
                return;
            }
            inFront.remove(activity);
            paused.remove(activity);
            if (MAPS_ACTIVITY.equals(activity.getClass().getName())) {
                if (guiding) cardOutdated = display != null;
                else tearDown("Maps' screen closed");
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (ClusterMap.hosts(activity)) return;
            paused.remove(activity);
            // Back from a page that only paused Maps (the system's permission page can): a look at once.
            if (!isOurCard(activity) && inFront.contains(activity)) {
                watch();
                if (focusOwed) keepFocusLater(activity);
            }
            // Back from PiP to full screen: the PiP view is undone (also re-checked shortly after).
            if (usePip || !pipHidden.isEmpty()) schedulePipView(activity);
        }
        @Override
        public void onActivityPaused(Activity activity) {
            if (ClusterMap.hosts(activity)) return;
            if (isOurCard(activity)) holdCardLater();
            else paused.add(activity);
            // Entering PiP pauses Maps.
            if (usePip) schedulePipView(activity);
        }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    }

    // The card this class started: LimitedMapsActivity on our display (or the one being released). On another display
    // (a launcher's), it is a Maps screen like the others.
    private static boolean isOurCard(Activity activity) {
        if (card != null && card.get() == activity) return true;
        if (!CARD_ACTIVITY.equals(activity.getClass().getName())) return false;
        int shownOn = displayId(activity);
        return shownOn >= 0 && (shownOn == idOf(display) || shownOn == idOf(retiring));
    }

    private static int idOf(VirtualDisplay virtual) {
        Display shown = virtual != null ? virtual.getDisplay() : null;
        return shown != null ? shown.getDisplayId() : -2;
    }

    private static int displayId(Activity activity) {
        try {
            Display shown = activity.getWindowManager().getDefaultDisplay();
            return shown != null ? shown.getDisplayId() : -1;
        } catch (RuntimeException error) {
            return -1;
        }
    }

    private static Activity card() {
        Activity current = card != null ? card.get() : null;
        return current == null || current.isDestroyed() ? null : current;
    }

    private static void mapsInFront() {
        main.removeCallbacks(coverCheck);
        dismissed = false;
        reverseAt = 0;
        coveredStartHold = 0;
        hideWindow("Maps in front");
        watch();
    }

    // Runs while a Maps screen is in front (to see guidance start), during guidance, while a card's start is awaited, and
    // for a while after guidance while Maps is covered, so guidance seen again shows the window without Maps coming to the
    // front. A card kept after guidance needs no look.
    private static void watch() {
        main.removeCallbacks(watcher);
        try {
            if (!userOn(application)) {
                tearDown("turned off");
                main.removeCallbacks(pipGearCheck);
                if (!pipOn.isEmpty()) updatePip(false);
                closePip("turned off");
                return;
            }
            boolean front = !inFront.isEmpty();
            // PiP needs no "Display over other apps": only the card's window does.
            if (!usePip && !Settings.canDrawOverlays(application)) {
                tearDown("not allowed");
                // Looked at again while a Maps screen is in front: the owner may be back from the system's page.
                if (front) main.postDelayed(watcher, WATCH_MS);
                return;
            }
            long now = SystemClock.uptimeMillis();
            int[] navigation = navigation();
            int flags = navigation[0], actions = navigation[1];
            boolean seen = isGuidance(flags, actions);
            if (seen) {
                lastGuidingAt = now;
                offSince = 0;
            } else if (guiding && offSince == 0) {
                offSince = now;
            }
            boolean next = keepGuiding(guiding, seen, offSince, now);
            reportFlags = flags;
            reportActions = actions;
            if (next != guiding) {
                guiding = next;
                reportGuiding = next;
                guidingSince = now;
                noCardLogged = false;
                startFailures = 0;
                retryAt = 0;
                offSince = 0;
                ReportLog.i(TAG, "guidance " + (next ? "on" : "off") + " (" + notificationText(flags, actions) + ")");
                // A new guidance reads the gear afresh: its first reading counts as the first.
                lastGear = BydGear.UNKNOWN;
                gearMisses = 0;
                driveSince = 0;
                reverseAt = 0;
                // The card may still be open from before, so the window could show at once: with Maps covered as guidance is
                // first seen, the first reading must not count D as held.
                coveredStartHold = next && !front ? now + D_HOLD_MS : 0;
                if (next && card() != null && display != null) {
                    cardReuses++;
                    ReportLog.i(TAG, "the card is still open from an earlier guidance");
                }
                if (!next) {
                    keepCard();
                    if (usePip) {
                        updatePip(false);
                        closePip("guidance ended");
                    }
                }
                ReportBuilder.saveSnapshot(application, true);
            }
            if (cardRequested && card() == null && now - cardRequestedAt > CARD_START_MS) {
                // The system dropped the start: the display is released (which destroys whatever it holds), and a later
                // try gets a new one.
                startFailures++;
                droppedStarts++;
                refusals = 0;
                retryAt = now + retryDelay(startFailures);
                note("card did not start (" + startFailures + ")", new IllegalStateException("no card after " + CARD_START_MS + " ms"));
                tearDown("card did not start");
            }
            // The gear at every look in guidance (Maps in front too), so D's start is known before Maps is covered.
            boolean gearKnown = guiding && gearWatched();
            if (gearKnown) readGear(now);
            // PiP on leaving Maps: in guidance, and with "Only in D" on a BYD only once D has held 30 s (never without a
            // gear reading). A PiP window on screen closes in P, R or N (checked every PIP_GEAR_MS meanwhile), so it never
            // stays over the rear camera, and outside guidance (one that opened as guidance ended included).
            if (usePip) {
                String wait = !guiding ? "no guidance" : !pipGearRule() ? null
                        : gearKnown ? pipGearWait(lastGear, driveSince, now) : "no gear reading";
                if (!java.util.Objects.equals(wait, pipWait)) {
                    pipWait = wait;
                    if (guiding) ReportLog.i(TAG, "picture-in-picture " + (wait == null ? "may open" : "waits: " + wait));
                }
                updatePip(wait == null);
                main.removeCallbacks(pipGearCheck);
                if (wait == null) {
                    if (gearKnown && front) main.postDelayed(pipGearCheck, PIP_GEAR_MS);
                } else {
                    closePip(wait);
                }
            }
            boolean watchCover = false;
            long settles = guiding && !usePip && front && card() == null ? guidingSince + CARD_SETTLE_MS - now : 0;
            if (guiding && !usePip) {
                if (front) {
                    // Not while a missed guidance waits to be confirmed: the card would open only to be closed again.
                    if (seen && card() == null && !cardRequested && cardDue(now - guidingSince, FloatingMaps::speed)) startCard();
                } else {
                    if (gearKnown) {
                        reverseAt = lastReverse(reverseAt, lastGear, coveredSince, now);
                        if (seen && card() == null && !cardRequested
                                && cardDueUnderCamera(lastGear, reverseAt)) {
                            reverseAt = 0;
                            startCardUnderCamera();
                        }
                    }
                    boolean overHome = hideOverHome(application);
                    watchCover = gearKnown || overHome;
                    String away = gearKnown && (now < coveredStartHold || !gearAllows(lastGear, driveSince, now))
                            ? (BydGear.driving(lastGear) ? "until 30 s in D" : "gear " + BydGear.name(lastGear))
                            : screenInFront(overHome);
                    if (away != null) {
                        hideWindow(away);
                    } else if (seen && !dismissed) {
                        // Not while a missed guidance waits to be confirmed: on arrival the window would open for those
                        // 2 s only. A window already on screen stays.
                        showWindow();
                    }
                    // This look read the gear: the next reading in WINDOW_GEAR_MS while the window shows.
                    main.removeCallbacks(windowGearCheck);
                    if (window != null && gearKnown) main.postDelayed(windowGearCheck, WINDOW_GEAR_MS);
                }
            }
            boolean recent = lastGuidingAt != 0 && now - lastGuidingAt < RECENT_GUIDANCE_MS;
            if (front || guiding || cardRequested && card() == null || recent) {
                long delay = watchDelay(offSince != 0, guiding, front && card() == null && settles <= 0, watchCover);
                main.postDelayed(watcher, settles > 0 ? Math.min(delay, settles) : delay);
            }
        } catch (Throwable error) {
            note("watch failed", error);
        }
    }

    /**
     * The card may open [guidingFor] ms into this guidance: not while Maps zooms in, then at a standstill (an unknown
     * speed, NaN, counts as one), and from CARD_LATEST_MS on at any speed. [speed] in km/h, read only when it decides.
     * Plain Java.
     */
    static boolean cardDue(long guidingFor, DoubleSupplier speed) {
        if (guidingFor < CARD_SETTLE_MS) return false;
        return guidingFor >= CARD_LATEST_MS || !(speed.getAsDouble() > STILL_KMH);
    }

    /**
     * When R was last read with Maps under the reverse camera, after a reading of [gear] with Maps covered; 0: none, or
     * longer ago than CAMERA_MS. The first R counts only within CAMERA_COVER_MS after Maps was left: later, the camera may
     * be over another app. Plain Java.
     */
    static long lastReverse(long before, int gear, long coveredSince, long now) {
        if (before != 0 && now - before > CAMERA_MS) before = 0;
        if (gear != BydGear.REVERSE) return before;
        return before != 0 || now - coveredSince <= CAMERA_COVER_MS ? now : 0;
    }

    /**
     * The card may open under the reverse camera: in D (or M, S) right after R, while the camera still covers Maps.
     * Plain Java.
     */
    static boolean cardDueUnderCamera(int gear, long reverseAt) {
        return reverseAt != 0 && BydGear.driving(gear);
    }

    // km/h now: the car's own speed on a BYD whose battery is read, else the last GPS fix's; NaN when neither is known.
    private static double speed() {
        double kmh = BydBatteryPatch.speedKmh();
        return Double.isNaN(kmh) ? BydAltitude.speedKmh(application) : kmh;
    }

    /** Guidance as kept: on while seen, and for OFF_CONFIRM_MS after it was first missed. Plain Java. */
    static boolean keepGuiding(boolean guiding, boolean seen, long offSince, long now) {
        return seen || guiding && offSince != 0 && now - offSince < OFF_CONFIRM_MS;
    }

    /**
     * The next look: soon to confirm a missed guidance; every second while Maps waits for its card or, over another
     * screen, the gear or Home is watched; else every 5 s in guidance and every 2 s outside. Plain Java.
     */
    static long watchDelay(boolean confirming, boolean guiding, boolean waitingForCard, boolean watchingCover) {
        if (confirming) return OFF_CONFIRM_MS;
        if (guiding && (waitingForCard || watchingCover)) return QUICK_WATCH_MS;
        return guiding ? GUIDING_WATCH_MS : WATCH_MS;
    }

    /**
     * The window may show in this gear: always without a reading; in D (or M, S) once it has held [D_HOLD_MS];
     * never in P, R or N. Plain Java.
     */
    static boolean gearAllows(int gear, long driveSince, long now) {
        if (gear == BydGear.UNKNOWN) return true;
        return BydGear.driving(gear) && now - driveSince >= D_HOLD_MS;
    }

    /**
     * Under the gear rule, why PiP may not open, or null once D (or M, S) has held [D_HOLD_MS]. Unlike the card's rule,
     * no reading means no PiP: a PiP window can only be closed, not hidden for a while, and it would stay over the rear
     * camera. Plain Java.
     */
    static String pipGearWait(int gear, long driveSince, long now) {
        if (gear == BydGear.UNKNOWN) return "no gear reading";
        if (!BydGear.driving(gear)) return "gear " + BydGear.name(gear);
        return now - driveSince >= D_HOLD_MS ? null : "until 30 s in D";
    }

    /**
     * The gear the rule uses after reading [read]: a failed reading (unknown) keeps [last] until [misses] failed
     * readings in a row reach GEAR_MISSES. Plain Java.
     */
    static int gearAfter(int last, int read, int misses) {
        if (read != BydGear.UNKNOWN) return read;
        return misses < GEAR_MISSES ? last : BydGear.UNKNOWN;
    }

    /**
     * When D (or M, S) began after a reading of [current]: 0 outside them; unchanged while driving; now after P, R or N;
     * already held when the first reading of the guidance is D (it started while driving). Plain Java.
     */
    static long nextDriveSince(int previous, int current, long driveSince, long now) {
        if (!BydGear.driving(current)) return 0;
        if (BydGear.driving(previous)) return driveSince;
        return previous == BydGear.UNKNOWN ? now - D_HOLD_MS : now;
    }

    /** After the [failures]th dropped card start: 10 s, 20 s, 40 s, then every 60 s. Plain Java. */
    static long retryDelay(int failures) {
        long delay = CARD_START_MS;
        for (int i = 1; i < failures && delay < CARD_RETRY_MAX_MS; i++) delay *= 2;
        return Math.min(delay, CARD_RETRY_MAX_MS);
    }

    // Maps' navigation notification for guidance, or null.
    private static Notification guidanceNotification() {
        NotificationManager notifications = (NotificationManager) application.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notifications == null) return null;
        for (StatusBarNotification posted : notifications.getActiveNotifications()) {
            Notification notification = posted.getNotification();
            if (notification != null && NAVIGATION.equals(notification.category)
                    && isGuidance(notification.flags, actionCount(notification))) {
                return notification;
            }
        }
        return null;
    }

    // The flags and the number of actions of Maps' navigation notification (the guidance one first), or {-1, 0}.
    private static int[] navigation() {
        Notification guidance = guidanceNotification();
        if (guidance != null) return new int[]{guidance.flags, actionCount(guidance)};
        NotificationManager notifications = (NotificationManager) application.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notifications == null) return new int[]{-1, 0};
        for (StatusBarNotification posted : notifications.getActiveNotifications()) {
            Notification notification = posted.getNotification();
            if (notification != null && NAVIGATION.equals(notification.category)) {
                return new int[]{notification.flags, actionCount(notification)};
            }
        }
        return new int[]{-1, 0};
    }

    private static int actionCount(Notification notification) {
        return notification.actions != null ? notification.actions.length : 0;
    }

    /**
     * Guidance: a navigation notification of Maps that is ongoing and has an action. In guidance Maps adds its exit
     * button (with the next road, the arrival and a turn arrow); its driving mode posts the same notification (id,
     * channel, category, 0x16a or 0x10a) with none of them. The foreground-service flag goes after a route change, so
     * it is not required. Plain Java.
     */
    static boolean isGuidance(int flags, int actions) {
        return flags >= 0 && actions > 0
                && (flags & (Notification.FLAG_ONGOING_EVENT | Notification.FLAG_FOREGROUND_SERVICE)) != 0;
    }

    private static String notificationText(int flags, int actions) {
        return flags < 0 ? "no navigation notification"
                : "navigation notification 0x" + Integer.toHexString(flags) + ", " + actions + (actions == 1 ? " action" : " actions");
    }

    // The owner's choice on, and a gear the BYD SDK reports.
    private static boolean gearWatched() {
        return onlyInDrive(application) && gearReader() != null;
    }

    // The gear rule for PiP: the owner's choice on, on a BYD. Without a gear reader PiP waits for a reading.
    private static boolean pipGearRule() {
        return onlyInDrive(application) && BydBatteryPatch.isByd();
    }

    // A gear reading in up to 3 tries.
    private static boolean readsGear() {
        BydGear reader = gearReader();
        for (int i = 0; reader != null && i < 3; i++) {
            if (reader.read() != BydGear.UNKNOWN) return true;
        }
        return false;
    }

    // The gear now, and when D (or M, S) began.
    private static void readGear(long now) {
        BydGear reader = gearReader();
        int read = reader != null ? reader.read() : BydGear.UNKNOWN;
        gearMisses = read == BydGear.UNKNOWN ? gearMisses + 1 : 0;
        int value = gearAfter(lastGear, read, gearMisses);
        driveSince = nextDriveSince(lastGear, value, driveSince, now);
        if (value != lastGear) {
            boolean waits = BydGear.driving(value) && !BydGear.driving(lastGear) && lastGear != BydGear.UNKNOWN;
            lastGear = value;
            reportGear = BydGear.name(value);
            ReportLog.i(TAG, "gear " + reportGear + (waits ? " (the window waits 30 s)" : ""));
        }
    }

    // Over another screen: why the window stays away, or null. Maps' report screen (its own process, so not one of
    // the screens followed here) always; Home when the owner chose it.
    private static String screenInFront(boolean overHome) {
        ComponentName top = topTask();
        if (isReportScreen(top)) {
            return "report screen in front";
        }
        String home = overHome ? homePackage() : null;
        boolean found = home != null && top != null && home.equals(top.getPackageName());
        if (overHome) {
            reportHome = found;
            if (found != lastHome) {
                lastHome = found;
                ReportLog.i(TAG, "Home in front: " + found);
            }
        }
        return found ? "Home in front" : null;
    }

    private static boolean isReportScreen(ComponentName screen) {
        return screen != null && (REPORT_ACTIVITY.equals(screen.getClassName()) || REPORT_LAUNCHER.equals(screen.getClassName()));
    }

    /** Whether this task is one that Maps has only by our patches: the report screen's, or the floating window's card, gone or not. */
    static boolean isOurTask(ActivityManager.RecentTaskInfo task) {
        ComponentName opened = task.baseIntent.getComponent();
        return isReportScreen(opened) || opened != null && CARD_ACTIVITY.equals(opened.getClassName());
    }

    // The top activity of the most recent task Android lists to Maps (the home app's and Maps' own; the card's is
    // skipped), or null. After an app is opened from Home, Home is still the most recent of them.
    @SuppressWarnings("deprecation")
    private static ComponentName topTask() {
        try {
            ActivityManager activities = (ActivityManager) application.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningTaskInfo> tasks = activities.getRunningTasks(8);
            for (ActivityManager.RunningTaskInfo task : tasks) {
                ComponentName top = task.topActivity;
                if (top == null || CARD_ACTIVITY.equals(top.getClassName())) continue;
                return top;
            }
        } catch (Throwable error) {
            note("tasks not read", error);
        }
        return null;
    }

    // The default home app's package, resolved once; null if there is none or the system asks the user.
    private static String homePackage() {
        if (!homeTried) {
            homeTried = true;
            try {
                ResolveInfo info = application.getPackageManager().resolveActivity(
                        new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY);
                String name = info != null && info.activityInfo != null ? info.activityInfo.packageName : null;
                homePackage = "android".equals(name) ? null : name;
            } catch (Throwable error) {
                note("home app not resolved", error);
            }
            ReportLog.i(TAG, "home app: " + homePackage);
        }
        return homePackage;
    }

    // A tap on the window: Maps' guidance screen, as a tap on its notification opens it; else Maps' launcher entry.
    private static void openMaps() {
        try {
            Notification guidance = guidanceNotification();
            PendingIntent target = guidance != null ? guidance.contentIntent : null;
            if (target != null) {
                target.send();
            } else {
                Intent launch = application.getPackageManager().getLaunchIntentForPackage(application.getPackageName());
                if (launch == null) return;
                application.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            }
            taps++;
            ReportLog.i(TAG, "window tapped: Maps opened" + (target != null ? "" : " (launcher entry)"));
        } catch (Throwable error) {
            note("Maps not opened from the window", error);
        }
    }

    // Made once, on BYD only.
    private static BydGear gearReader() {
        if (!gearTried) {
            gearTried = true;
            if (BydBatteryPatch.isByd()) {
                BydGear reader = new BydGear();
                gearStatus = reader.init(application);
                if (reader.ready()) gear = reader;
            } else {
                gearStatus = "not BYD";
            }
            ReportLog.i(TAG, "gear for D: " + gearStatus);
        }
        return gear;
    }

    // A Maps screen in front that has the input focus, or null.
    private static Activity focusedMaps() {
        for (Activity activity : inFront) {
            if (!activity.isFinishing() && !activity.isDestroyed() && activity.hasWindowFocus()) return activity;
        }
        return null;
    }

    // While PiP may open under the gear rule and Maps is on screen (full or in PiP): the gear every PIP_GEAR_MS, so P, R
    // or N close a PiP window at once (the camera comes up with R). Stops when PiP waits or Maps is behind (no PiP window
    // can open then); the next look starts it again.
    private static void checkPipGear() {
        main.removeCallbacks(pipGearCheck);
        try {
            if (!usePip || !guiding || inFront.isEmpty() || !userOn(application) || !gearWatched()) return;
            long now = SystemClock.uptimeMillis();
            readGear(now);
            String wait = pipGearWait(lastGear, driveSince, now);
            if (wait == null) {
                main.postDelayed(pipGearCheck, PIP_GEAR_MS);
                return;
            }
            pipWait = wait;
            ReportLog.i(TAG, "picture-in-picture waits: " + wait);
            updatePip(false);
            closePip(wait);
        } catch (Throwable error) {
            note("PiP gear check failed", error);
        }
    }

    // While the window shows over another screen and the gear is watched: the gear every WINDOW_GEAR_MS between looks,
    // so R hides the window soon after the rear camera comes up (a look alone reads it every second). Stops with the
    // window; the next look that leaves it shown starts it again.
    private static void checkWindowGear() {
        main.removeCallbacks(windowGearCheck);
        try {
            if (window == null || usePip || !guiding || !inFront.isEmpty() || !userOn(application) || !gearWatched()) return;
            long now = SystemClock.uptimeMillis();
            readGear(now);
            if (gearAllows(lastGear, driveSince, now)) {
                main.postDelayed(windowGearCheck, WINDOW_GEAR_MS);
                return;
            }
            hideWindow((BydGear.driving(lastGear) ? "until 30 s in D" : "gear " + BydGear.name(lastGear)) + ", gear check");
        } catch (Throwable error) {
            note("window gear check failed", error);
        }
    }

    // Closes a PiP window on screen: Maps' task goes behind, as with the PiP window's own close button (Android removes
    // the pinned task when it moves to the back). Auto-enter goes off first, so going behind makes no new PiP window.
    // The still picture of a switch back from PiP goes too.
    private static void closePip(String reason) {
        removeCover();
        for (Activity activity : new java.util.ArrayList<>(inFront)) {
            if (activity.isFinishing() || activity.isDestroyed() || !activity.isInPictureInPictureMode()) continue;
            try {
                if (Build.VERSION.SDK_INT >= 31) {
                    activity.setPictureInPictureParams(new PictureInPictureParams.Builder().setAutoEnterEnabled(false).build());
                }
                pipOn.remove(activity);
                pipOff.add(activity);
                // Closed, not back to full screen: Maps' next start is no return from PiP.
                pipWasOn.remove(activity);
                boolean behind = activity.moveTaskToBack(true);
                // A close the system does not carry out is tried again at every look: logged once.
                long now = SystemClock.uptimeMillis();
                String result = reason + (behind ? "" : " (not moved behind)");
                boolean again = result.equals(pipClose) && now - pipClosedAt < 10_000;
                pipCloses++;
                pipClose = result;
                pipClosedAt = now;
                if (!again) ReportLog.i(TAG, "picture-in-picture closed: " + result);
            } catch (Throwable error) {
                pipError = String.valueOf(error);
                note("picture-in-picture not closed", error);
            }
        }
    }

    // Auto-enter PiP on (in guidance) or off for each MapsActivity on screen; it stays set while Maps is covered. Also
    // notes when Maps goes into or out of the PiP window.
    private static void updatePip(boolean want) {
        boolean inPip = false;
        for (Activity activity : inFront) {
            if (activity.isFinishing() || activity.isDestroyed() || !MAPS_ACTIVITY.equals(activity.getClass().getName())) continue;
            if (activity.isInPictureInPictureMode()) inPip = true;
            watchPipLayout(activity);
            applyPipView(activity);
            if ((want ? pipOn : pipOff).contains(activity)) continue;
            try {
                int[] ratio = PIP_RATIOS[pipRatioChoice(activity)];
                PictureInPictureParams.Builder params = new PictureInPictureParams.Builder()
                        .setAspectRatio(new Rational(ratio[0], ratio[1]));
                if (Build.VERSION.SDK_INT >= 31) params.setAutoEnterEnabled(want).setSeamlessResizeEnabled(true);
                activity.setPictureInPictureParams(params.build());
                pipSets++;
                pipAuto = want;
                ReportLog.i(TAG, "picture-in-picture on leaving Maps: " + (want ? "on, " + ratio[0] + ":" + ratio[1] : "off"));
            } catch (Throwable error) {
                pipError = String.valueOf(error);
                note("picture-in-picture not set", error);
            }
            (want ? pipOn : pipOff).add(activity);
            (want ? pipOff : pipOn).remove(activity);
        }
        if (inPip != lastInPip) {
            lastInPip = inPip;
            if (inPip) pipEntered++;
            ReportLog.i(TAG, "picture-in-picture " + (inPip ? "entered" : "left"));
            ReportBuilder.saveSnapshot(application, true);
        }
    }

    /** The direction strip's text size in PiP, from the Size chips (Small, Medium, Large). */
    static float pipTextScale(Context context) {
        int choice = savedSizeChoice(context);
        return choice >= 0 && choice < PIP_TEXT.length ? PIP_TEXT[choice] : PIP_TEXT[1];
    }

    // The window's size changes on entering and leaving PiP: the PiP view is set (or undone) right after.
    private static void watchPipLayout(Activity activity) {
        if (pipWatched.contains(activity)) return;
        pipWatched.add(activity);
        try {
            View decor = activity.getWindow().getDecorView();
            WeakReference<Activity> owner = new WeakReference<>(activity);
            decor.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                if (right - left == oldRight - oldLeft && bottom - top == oldBottom - oldTop) return;
                Activity current = owner.get();
                if (current != null) schedulePipView(current);
            });
        } catch (Throwable error) {
            note("PiP layout not watched", error);
        }
    }

    // The PiP mode flag can change after the window's new size is laid out (and the other way round), so the view is
    // checked now and again shortly after any change.
    private static void schedulePipView(Activity activity) {
        if (main == null || !MAPS_ACTIVITY.equals(activity.getClass().getName())) return;
        WeakReference<Activity> owner = new WeakReference<>(activity);
        Runnable check = () -> {
            Activity current = owner.get();
            if (current != null && !current.isDestroyed()) applyPipView(current);
        };
        main.post(check);
        main.postDelayed(check, 300);
        main.postDelayed(check, 1000);
    }

    // In PiP only Maps' map view stays: every view beside it, on the way up to the content view, is made invisible (the
    // buttons, cards and banners), and a small direction strip from Maps' guidance notification goes on top. Nothing is
    // resized. Out of PiP the hidden views come back and the strip goes.
    private static void applyPipView(Activity activity) {
        try {
            View decorView = activity.getWindow().getDecorView();
            if (!(decorView instanceof FrameLayout)) return;
            FrameLayout decor = (FrameLayout) decorView;
            ViewGroup content = decor.findViewById(android.R.id.content);
            if (content == null) return;
            if (!activity.isInPictureInPictureMode()) {
                pipEntrySeen.remove(activity);
                restorePipView(decor);
                if (pipWasOn.remove(activity)) reopenAfterPip(activity);
                return;
            }
            pipWasOn.add(activity);
            // Just in PiP: the gear at once, so a PiP window that opened as R came up closes without waiting for the next
            // reading (PIP_GEAR_MS). Once per entry: closePip runs this view code again and clears pipWasOn, not this.
            if (pipEntrySeen.add(activity) && usePip) main.post(pipGearCheck);
            View map = largestMapView(content);
            if (map == null) {
                pipMap = "none";
            } else {
                pipMap = map.getClass().getName() + " " + map.getWidth() + "x" + map.getHeight();
                View child = map;
                for (ViewParent parent = map.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
                    ViewGroup group = (ViewGroup) parent;
                    for (int i = 0; i < group.getChildCount(); i++) {
                        View sibling = group.getChildAt(i);
                        if (sibling == child || sibling.getVisibility() != View.VISIBLE) continue;
                        pipHidden.put(sibling, View.VISIBLE);
                        sibling.setVisibility(View.INVISIBLE);
                        pipHides++;
                    }
                    if (group == content) break;
                    child = group;
                }
            }
            showPipStrip(activity, decor);
        } catch (Throwable error) {
            pipError = String.valueOf(error);
            note("PiP view not set", error);
        }
    }

    // Shortly after PiP ends: if Maps is full screen with the focus (not closed from PiP), Maps' task goes behind Home
    // for a moment and its launch intent brings it back, a real switch from Home to Maps as a tap on Maps' icon makes.
    // (Starting it while it is already in front changes nothing for DiLink.) Auto-enter PiP is off meanwhile, so going
    // behind Home doesn't make a PiP window; the next look sets it again.
    // So the switch can't be seen, a still picture of Maps covers the screen meanwhile, both steps run without
    // animations, and the picture goes once Maps is back with the focus.
    // Only with "Display over other apps": without it Android 10+ may refuse the start from behind Home (a background
    // activity start) and leave Maps behind Home, so Maps stays as it is (BYD's dock may stay over it).
    private static void reopenAfterPip(Activity activity) {
        if (!Settings.canDrawOverlays(application)) {
            pipReopen = "skipped (display over other apps not allowed)";
            ReportLog.i(TAG, "back from PiP: no switch from Home, display over other apps not allowed");
            return;
        }
        WeakReference<Activity> owner = new WeakReference<>(activity);
        waitForFocusThenBounce(owner, SystemClock.uptimeMillis());
    }

    // Maps gets the focus a moment after the PiP window grows; checked every 50 ms for up to 1.5 s.
    private static void waitForFocusThenBounce(WeakReference<Activity> owner, long since) {
        main.postDelayed(() -> {
            Activity maps = owner.get();
            if (maps == null || maps.isFinishing() || maps.isDestroyed() || maps.isInPictureInPictureMode()) return;
            if (inFront.contains(maps) && maps.hasWindowFocus()) {
                coverThen(maps, () -> bounce(owner));
            } else if (SystemClock.uptimeMillis() - since > 1500) {
                pipReopen = "skipped (closed or no focus)";
            } else {
                waitForFocusThenBounce(owner, since);
            }
        }, 50);
    }

    private static void bounce(WeakReference<Activity> owner) {
        Activity maps = owner.get();
        if (maps == null || maps.isFinishing() || maps.isDestroyed() || maps.isInPictureInPictureMode()) {
            removeCover();
            return;
        }
        try {
            Intent intent = maps.getPackageManager().getLaunchIntentForPackage(maps.getPackageName());
            if (intent == null) {
                intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClass(maps, maps.getClass());
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                    | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            Intent launch = intent;
            if (Build.VERSION.SDK_INT >= 31) {
                maps.setPictureInPictureParams(new PictureInPictureParams.Builder().setAutoEnterEnabled(false).build());
            }
            pipOn.remove(maps);
            pipOff.remove(maps);
            boolean behind = maps.moveTaskToBack(true);
            maps.overridePendingTransition(0, 0);
            main.postDelayed(() -> {
                try {
                    // R meanwhile: the rear camera comes up, so Maps stays behind it (its icon opens it later).
                    if (reversing()) {
                        removeCover();
                        pipReopen = "not reopened: gear R";
                        ReportLog.i(TAG, "back from PiP: Maps not opened again, gear R");
                        return;
                    }
                    application.startActivity(launch, ActivityOptions.makeCustomAnimation(application, 0, 0).toBundle());
                    pipReopens++;
                    pipReopen = behind ? "switched" : "started (not moved behind)";
                    ReportLog.i(TAG, "back from PiP: Maps switched to again from Home (" + pipReopens + ")");
                    removeCoverWhenBack(SystemClock.uptimeMillis());
                } catch (Throwable error) {
                    pipReopen = String.valueOf(error);
                    note("Maps not opened again after PiP", error);
                    removeCover();
                }
            }, 150);
        } catch (Throwable error) {
            pipReopen = String.valueOf(error);
            note("Maps not opened again after PiP", error);
            removeCover();
        }
    }

    // R now, read from the car whether or not "Only in D" is on (a failed reading keeps a last R); false without a reader.
    private static boolean reversing() {
        BydGear reader = gearReader();
        if (reader == null) return false;
        int read = reader.read();
        return read == BydGear.REVERSE || read == BydGear.UNKNOWN && lastGear == BydGear.REVERSE;
    }

    // Copies Maps' window into a bitmap (and the map's SurfaceView, if it is one, under the window's picture, which is
    // see-through there) and shows it in an overlay at the window's place, then runs next. Without the permission, or if
    // a copy fails, next runs at once (the switch is then seen, but still works).
    private static void coverThen(Activity maps, Runnable next) {
        try {
            removeCover();
            if (Build.VERSION.SDK_INT < 26 || !Settings.canDrawOverlays(application)) {
                pipCover = "none (display over other apps not allowed)"; ReportLog.i(TAG, "switch cover: " + pipCover);
                next.run();
                return;
            }
            View decor = maps.getWindow().getDecorView();
            int width = decor.getWidth(), height = decor.getHeight();
            if (width <= 0 || height <= 0) {
                pipCover = "none (no window size)"; ReportLog.i(TAG, "switch cover: " + pipCover);
                next.run();
                return;
            }
            int[] where = new int[2];
            decor.getLocationOnScreen(where);
            View map = largestMapView(decor);
            SurfaceView surface = map instanceof SurfaceView && map.getWidth() > 0 && map.getHeight() > 0
                    ? (SurfaceView) map : null;
            Bitmap windowPicture = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            PixelCopy.request(maps.getWindow(), windowPicture, windowResult -> {
                if (windowResult != PixelCopy.SUCCESS) {
                    windowPicture.recycle();
                    pipCover = "none (window copy failed " + windowResult + ")"; ReportLog.i(TAG, "switch cover: " + pipCover);
                    next.run();
                    return;
                }
                if (surface == null) {
                    showCover(windowPicture, width, height, where, next);
                    return;
                }
                try {
                    int[] at = new int[2];
                    surface.getLocationInWindow(at);
                    int[] decorAt = new int[2];
                    decor.getLocationInWindow(decorAt);
                    Bitmap mapPicture = Bitmap.createBitmap(surface.getWidth(), surface.getHeight(), Bitmap.Config.ARGB_8888);
                    PixelCopy.request(surface, mapPicture, mapResult -> {
                        if (mapResult != PixelCopy.SUCCESS) {
                            mapPicture.recycle();
                            windowPicture.recycle();
                            pipCover = "none (map copy failed " + mapResult + ")"; ReportLog.i(TAG, "switch cover: " + pipCover);
                            next.run();
                            return;
                        }
                        try {
                            Bitmap picture = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                            Canvas canvas = new Canvas(picture);
                            canvas.drawColor(Color.BLACK);
                            canvas.drawBitmap(mapPicture, at[0] - decorAt[0], at[1] - decorAt[1], null);
                            canvas.drawBitmap(windowPicture, 0, 0, null);
                            mapPicture.recycle();
                            windowPicture.recycle();
                            showCover(picture, width, height, where, next);
                        } catch (Throwable error) {
                            pipCover = "none (" + error + ")"; ReportLog.i(TAG, "switch cover: " + pipCover);
                            next.run();
                        }
                    }, main);
                } catch (Throwable error) {
                    windowPicture.recycle();
                    pipCover = "none (" + error + ")"; ReportLog.i(TAG, "switch cover: " + pipCover);
                    next.run();
                }
            }, main);
        } catch (Throwable error) {
            pipCover = "none (" + error + ")"; ReportLog.i(TAG, "switch cover: " + pipCover);
            next.run();
        }
    }

    private static void showCover(Bitmap bitmap, int width, int height, int[] where, Runnable next) {
        try {
            WindowManager windows = (WindowManager) application.getSystemService(Context.WINDOW_SERVICE);
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    // Touchable: Android 12 keeps a window that passes touches through at most 80% opaque (Home
                    // would show through); a touch meanwhile is simply dropped.
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.OPAQUE);
            params.gravity = Gravity.TOP | Gravity.LEFT;
            params.x = where[0];
            params.y = where[1];
            params.windowAnimations = 0;
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            params.setTitle("Maps Car switch cover");
            ImageView view = new ImageView(application);
            view.setOnTouchListener((touched, event) -> true);
            view.setScaleType(ImageView.ScaleType.FIT_XY);
            view.setImageBitmap(bitmap);
            windows.addView(view, params);
            coverView = view;
            coverBitmap = bitmap;
            pipCover = "shown"; ReportLog.i(TAG, "switch cover: " + pipCover);
            main.postDelayed(() -> { if (coverView == view) removeCover(); }, 5000);
            // Two frames so the picture is on screen before Maps goes behind Home.
            view.postOnAnimation(() -> view.postOnAnimation(next));
        } catch (Throwable error) {
            bitmap.recycle();
            pipCover = "none (" + error + ")"; ReportLog.i(TAG, "switch cover: " + pipCover);
            next.run();
        }
    }

    // Once a Maps screen is in front with the focus, the picture goes after a short wait for Maps' first frames;
    // after 3 s it goes anyway.
    private static void removeCoverWhenBack(long since) {
        if (coverView == null) return;
        boolean back = false;
        for (Activity activity : inFront) {
            if (!activity.isFinishing() && activity.hasWindowFocus() && !activity.isInPictureInPictureMode()) back = true;
        }
        if (back) {
            main.postDelayed(FloatingMaps::removeCover, 120);
        } else if (SystemClock.uptimeMillis() - since > 3000) {
            pipCover = "removed after timeout"; ReportLog.i(TAG, "switch cover: " + pipCover);
            removeCover();
        } else {
            main.postDelayed(() -> removeCoverWhenBack(since), 30);
        }
    }

    private static void removeCover() {
        View view = coverView;
        Bitmap bitmap = coverBitmap;
        coverView = null;
        coverBitmap = null;
        if (view != null) {
            try {
                ((WindowManager) application.getSystemService(Context.WINDOW_SERVICE)).removeViewImmediate(view);
                ReportLog.i(TAG, "switch cover removed");
            } catch (Throwable error) {
                note("switch cover not removed", error);
            }
        }
        if (bitmap != null) bitmap.recycle();
    }

    // The biggest visible TextureView or SurfaceView: Maps' map (a GL texture view).
    private static View largestMapView(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        View best = (view instanceof android.view.TextureView || view instanceof SurfaceView) ? view : null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = largestMapView(group.getChildAt(i));
                if (found != null && (best == null
                        || (long) found.getWidth() * found.getHeight() > (long) best.getWidth() * best.getHeight())) {
                    best = found;
                }
            }
        }
        return best;
    }

    private static void restorePipView(FrameLayout decor) {
        View strip = decor.findViewWithTag(PIP_STRIP_TAG);
        if (strip != null) decor.removeView(strip);
        if (pipHidden.isEmpty()) return;
        for (java.util.Map.Entry<View, Integer> hidden : pipHidden.entrySet()) {
            View view = hidden.getKey();
            // Maps may have hidden it itself meanwhile (GONE): left as Maps set it.
            if (view != null && view.getVisibility() == View.INVISIBLE) view.setVisibility(hidden.getValue());
        }
        pipHidden.clear();
        ReportLog.i(TAG, "PiP view undone");
    }

    // The direction strip: turn icon, title and text of Maps' guidance notification, refreshed at every look.
    private static void showPipStrip(Activity activity, FrameLayout decor) {
        View existing = decor.findViewWithTag(PIP_STRIP_TAG);
        Notification guidance = guidanceNotification();
        if (guidance == null) {
            if (existing != null) existing.setVisibility(View.GONE);
            pipStrip = "no guidance";
            return;
        }
        // The strip follows the PiP window's width (Android makes it about 270 dp wide on a 1080p car screen, less at
        // higher densities) and the Size chips.
        android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        float density = metrics.density;
        int windowDp = activity.getResources().getConfiguration().screenWidthDp;
        float text = pipTextScale(activity) * Math.max(0.75f, Math.min(1.25f, windowDp > 0 ? windowDp / 270f : 1f));
        LinearLayout strip;
        if (existing instanceof LinearLayout) {
            strip = (LinearLayout) existing;
        } else {
            strip = new LinearLayout(activity);
            strip.setTag(PIP_STRIP_TAG);
            strip.setOrientation(LinearLayout.HORIZONTAL);
            strip.setGravity(Gravity.CENTER_VERTICAL);
            android.graphics.drawable.GradientDrawable box = new android.graphics.drawable.GradientDrawable();
            box.setColor(0xF0127D61);
            box.setCornerRadius(12 * density);
            strip.setBackground(box);
            strip.setElevation(4 * density);
            android.widget.ImageView icon = new android.widget.ImageView(activity);
            icon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            strip.addView(icon, new LinearLayout.LayoutParams(0, 0));
            LinearLayout lines = new LinearLayout(activity);
            lines.setOrientation(LinearLayout.VERTICAL);
            lines.addView(stripLine(activity, Color.WHITE, true));
            lines.addView(stripLine(activity, 0xE6FFFFFF, false));
            strip.addView(lines, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
            int margin = Math.round(6 * density);
            params.setMargins(margin, margin, margin, margin);
            decor.addView(strip, params);
        }
        int pad = Math.round(8 * density * text), iconSize = Math.round(32 * density * text);
        strip.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams iconParams = (LinearLayout.LayoutParams) strip.getChildAt(0).getLayoutParams();
        iconParams.width = iconSize;
        iconParams.height = iconSize;
        iconParams.rightMargin = pad;
        strip.getChildAt(0).setLayoutParams(iconParams);
        strip.setVisibility(View.VISIBLE);
        android.os.Bundle extras = guidance.extras != null ? guidance.extras : new android.os.Bundle();
        CharSequence head = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence body = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence big = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (!blank(big) && (blank(body) || big.length() > body.length())) body = big;
        if (blank(head)) {
            head = body;
            body = null;
        }
        android.graphics.drawable.Drawable picture = null;
        android.graphics.drawable.Icon large = guidance.getLargeIcon();
        if (large != null) picture = large.loadDrawable(activity);
        if (picture == null && guidance.getSmallIcon() != null) {
            picture = guidance.getSmallIcon().loadDrawable(activity);
            if (picture != null) {
                picture = picture.mutate();
                picture.setTint(Color.WHITE);
            }
        }
        android.widget.ImageView icon = (android.widget.ImageView) strip.getChildAt(0);
        icon.setImageDrawable(picture);
        icon.setVisibility(picture != null ? View.VISIBLE : View.GONE);
        LinearLayout lines = (LinearLayout) strip.getChildAt(1);
        // Room for the text: the window less the strip's margins, padding and icon.
        int room = decor.getWidth() - Math.round(12 * density) - 2 * pad - (picture != null ? iconSize + pad : 0);
        CharSequence title = blank(head) ? UiDensityPatch.language(activity).choose("Navigating", "กำลังนำทาง", "Navegando") : head;
        setStripLine((TextView) lines.getChildAt(0), title, 16 * text, room, metrics);
        setStripLine((TextView) lines.getChildAt(1), body, 12 * text, room, metrics);
        pipStrip = (blank(head) ? "" : "title ") + (blank(body) ? "" : "text ") + (large != null ? "large_icon" : "small_icon");
    }

    private static TextView stripLine(Context context, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setTextColor(color);
        if (bold) view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        view.setMaxLines(1);
        view.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return view;
    }

    private static boolean blank(CharSequence text) {
        return text == null || text.toString().trim().isEmpty();
    }

    // One line at the given size, made up to a quarter smaller when it doesn't fit; cut with "…" only past that.
    private static void setStripLine(TextView view, CharSequence text, float sp, int room,
            android.util.DisplayMetrics metrics) {
        view.setVisibility(blank(text) ? View.GONE : View.VISIBLE);
        if (blank(text)) return;
        view.setText(text);
        float size = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, sp, metrics);
        float smallest = size * 0.75f;
        android.text.TextPaint paint = new android.text.TextPaint(view.getPaint());
        String line = text.toString();
        while (room > 0 && size > smallest) {
            paint.setTextSize(size);
            if (paint.measureText(line) <= room) break;
            size = Math.max(smallest, size - metrics.density / 2);
        }
        view.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
    }

    // Not in R, where BYD's system drops the start.
    private static void startCard() {
        Activity maps = cardRefused ? null : focusedMaps();
        if (maps != null && !reversing() && startCard(maps, "")) keepFocusLater(maps);
    }

    // The camera is in front and stays there: nothing is moved now, and Maps gets the focus back when it is resumed.
    private static void startCardUnderCamera() {
        if (startCard(application, ", under the reverse camera")) focusOwed = true;
    }

    private static boolean startCard(Context from, String where) {
        if (cardRefused || SystemClock.uptimeMillis() < retryAt) return false;
        try {
            if (display == null) {
                Point size = savedSize(application);
                DisplayManager displays = (DisplayManager) application.getSystemService(Context.DISPLAY_SERVICE);
                // No surface yet: the display is off and the card draws nothing until the window shows.
                display = displays.createVirtualDisplay("Maps Car floating window", size.x, size.y, CARD_DPI, null, DISPLAY_FLAGS);
            }
            Display target = display.getDisplay();
            Intent intent = new Intent(Intent.ACTION_MAIN)
                    .setClassName(application.getPackageName(), CARD_ACTIVITY)
                    .putExtra(CARD_FPS_EXTRA, CARD_FPS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_ACTIVITY_NO_USER_ACTION);
            ActivityOptions options = ActivityOptions.makeBasic().setLaunchDisplayId(target.getDisplayId());
            from.startActivity(intent, options.toBundle());
            cardRequested = true;
            cardRequestedAt = SystemClock.uptimeMillis();
            cardOutdated = false;
            cardStarts++;
            if (memoryBefore == 0) readMemory(false);
            refusals = 0;
            noCardLogged = false;
            ReportLog.i(TAG, "card started on display " + target.getDisplayId() + " (" + CARD_DPI + " dpi, " + CARD_FPS + " fps), "
                    + (cardRequestedAt - guidingSince) / 1000 + " s into guidance" + where);
            return true;
        } catch (Throwable error) {
            startFailures++;
            droppedStarts++;
            retryAt = SystemClock.uptimeMillis() + retryDelay(startFailures);
            note("card not started (" + startFailures + ")", error);
            refusals = error instanceof SecurityException ? refusals + 1 : 0;
            if (refusals >= CARD_REFUSALS) refuse(error);
            return false;
        }
    }

    private static void keepFocusLater(Activity maps) {
        WeakReference<Activity> screen = new WeakReference<>(maps);
        main.postDelayed(() -> keepFocus(screen, false, false), FOCUS_CHECK_MS);
    }

    // The system refuses to start the card on our display: no more tries while Android's version stays (KEY_REFUSED).
    private static void refuse(Throwable error) {
        String text = error.getClass().getSimpleName() + " " + CARD_REFUSALS + " times on SDK " + Build.VERSION.SDK_INT;
        cardRefused = true;
        reportRefused = text;
        try {
            application.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY_REFUSED, text)
                    .putInt(KEY_REFUSED_SDK, Build.VERSION.SDK_INT).apply();
        } catch (RuntimeException ignored) {
            // This process stops trying anyway.
        }
        ReportLog.i(TAG, "the system refuses the card on a display of this app (" + text + "): no more tries on this Android version");
        tearDown("card refused");
        ReportBuilder.saveSnapshot(application, true);
    }

    /** The stored refusal for this Android version, else null. */
    static String refusal(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            String text = preferences.getString(KEY_REFUSED, null);
            return text != null && preferences.getInt(KEY_REFUSED_SDK, -1) == Build.VERSION.SDK_INT ? text : null;
        } catch (RuntimeException error) {
            return null;
        }
    }

    // After the card's start (or, for a card started under the reverse camera, after Maps came back): if Maps lost the
    // input focus to the card's display, Maps' task to the front again. Never over
    // a screen that came up over Maps meanwhile (BYD's camera opens by itself, often just as guidance starts): the move
    // would cover it, and that screen has brought the focus back to the main display anyway. In R the camera is about to
    // come up, so the move waits. [last]: the look right before the move, posted behind the messages already waiting:
    // starting the card keeps this thread busy for up to a second, and Maps' pause may be among them.
    private static void keepFocus(WeakReference<Activity> starter, boolean waited, boolean last) {
        try {
            Activity maps = starter.get();
            if (maps == null || maps.isDestroyed()) return;
            if (covered(inFront.contains(maps), paused.contains(maps))) {
                ReportLog.i(TAG, "Maps' task not moved to the front: another screen came up over Maps");
                return;
            }
            if (maps.hasWindowFocus()) {
                focusOwed = false;
                ReportLog.i(TAG, "Maps kept the input focus");
                return;
            }
            if (reversing()) {
                if (!waited) ReportLog.i(TAG, "Maps' task not moved to the front yet: gear R");
                main.postDelayed(() -> keepFocus(starter, true, false), FOCUS_CHECK_MS);
                return;
            }
            if (!last) {
                main.post(() -> keepFocus(starter, waited, true));
                return;
            }
            ActivityManager activities = (ActivityManager) application.getSystemService(Context.ACTIVITY_SERVICE);
            activities.moveTaskToFront(maps.getTaskId(), 0);
            focusOwed = false;
            focusRestores++;
            ReportLog.i(TAG, "the card's display took the input focus: Maps' task moved to the front again");
            main.postDelayed(() -> ReportLog.i(TAG, "Maps has the input focus: " + (!maps.isDestroyed() && maps.hasWindowFocus())),
                    FOCUS_CHECK_MS);
        } catch (Throwable error) {
            note("input focus not restored", error);
        }
    }

    /**
     * Another screen is over Maps' screen: it is stopped, or paused, which the card's start on its own display does not
     * cause. Plain Java.
     */
    static boolean covered(boolean started, boolean paused) {
        return !started || paused;
    }

    private static void holdCardLater() {
        main.removeCallbacks(cardHold);
        main.postDelayed(cardHold, CARD_HOLD_MS);
    }

    // No window shows the card: its layout is held.
    private static void holdCard() {
        if (window == null) holdLayout(card(), true);
    }

    // Holds the layout of the card's screen, or lets it run again. Paused with its display off, the card still laid out
    // with every guidance update, in half of the starts recorded on the Dolphin. Held, the content view keeps its first
    // layout request, so the views under it no longer reach the window with theirs; letting it run lays out once for all
    // of them.
    private static void holdLayout(Activity activity, boolean hold) {
        if (activity == null) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            ((ViewGroup) content).suppressLayout(hold);
            if (!hold) content.requestLayout();
            reportHeld = hold;
        } catch (Throwable error) {
            note(hold ? "card's layout not held" : "card's layout still held", error);
        }
    }

    private static void showWindow() {
        if (window != null) return;
        if (card() == null || display == null) {
            if (!noCardLogged) ReportLog.i(TAG, "Maps covered " + (SystemClock.uptimeMillis() - guidingSince) / 1000
                    + " s into guidance, no card yet (it opens while Maps is in front with the focus)");
            noCardLogged = true;
            return;
        }
        main.removeCallbacks(cardHold);
        holdLayout(card(), false);
        try {
            WindowManager windows = (WindowManager) application.getSystemService(Context.WINDOW_SERVICE);
            Point screen = screenSize(windows);
            windowScreen = screen;
            Spot spot = Spot.load(application, screen);
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(spot.width, spot.height,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
            params.gravity = Gravity.BOTTOM | Gravity.RIGHT;
            params.x = spot.right;
            params.y = spot.bottom;
            params.alpha = opacity(application) / 100f;
            params.setTitle("Maps Car floating window");

            Context context = application;
            float density = context.getResources().getDisplayMetrics().density;
            int button = Math.round(40 * density);
            FrameLayout root = new FrameLayout(context);
            root.setBackgroundColor(Color.BLACK);
            SurfaceView view = new SurfaceView(context);
            view.getHolder().setFixedSize(spot.width, spot.height);
            view.getHolder().addCallback(new Picture());
            root.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(new Border(context, density), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            Corner close = new Corner(context, true);
            close.setOnClickListener(clicked -> {
                dismissed = true;
                closedByX++;
                hideWindow("X");
            });
            root.addView(close, new FrameLayout.LayoutParams(button, button, Gravity.TOP | Gravity.RIGHT));
            Corner grip = new Corner(context, false);
            grip.setOnTouchListener(new Drag(windows, true));
            root.addView(grip, new FrameLayout.LayoutParams(button, button, Gravity.TOP | Gravity.LEFT));
            root.setOnTouchListener(new Drag(windows, false));

            windows.addView(root, params);
            window = root;
            windowParams = params;
            picture = view;
            reportShowing = true;
            shown++;
            ReportLog.i(TAG, "window shown: " + spot);
            ReportBuilder.saveSnapshot(application, true);
        } catch (Throwable error) {
            window = null;
            picture = null;
            holdCardLater();
            note("window not shown", error);
        }
    }

    // The screen turned: the window goes to its saved place, kept on the screen as it is now. The saved place stays, for when
    // the screen turns back.
    private static void fitWindow() {
        View current = window;
        WindowManager.LayoutParams params = windowParams;
        SurfaceView shownPicture = picture;
        if (current == null || params == null) return;
        try {
            WindowManager windows = (WindowManager) application.getSystemService(Context.WINDOW_SERVICE);
            Point screen = screenSize(windows);
            // Day/night and other changes come here too, and must not move a window that is being dragged.
            if (screen.equals(windowScreen)) return;
            windowScreen = screen;
            Spot spot = Spot.load(application, screen);
            if (params.x == spot.right && params.y == spot.bottom && params.width == spot.width && params.height == spot.height) return;
            boolean resized = params.width != spot.width || params.height != spot.height;
            params.x = spot.right;
            params.y = spot.bottom;
            params.width = spot.width;
            params.height = spot.height;
            windows.updateViewLayout(current, params);
            if (resized && shownPicture != null) shownPicture.getHolder().setFixedSize(spot.width, spot.height);
            ReportLog.i(TAG, "window fitted to the screen, now " + screen.x + "x" + screen.y + ": " + spot);
        } catch (Throwable error) {
            note("window not fitted to the screen", error);
        }
    }

    private static void hideWindow(String reason) {
        View current = window;
        if (current == null) return;
        window = null;
        picture = null;
        reportShowing = false;
        main.removeCallbacks(windowGearCheck);
        try {
            ((WindowManager) application.getSystemService(Context.WINDOW_SERVICE)).removeView(current);
        } catch (Throwable error) {
            note("window not removed", error);
        }
        detach();
        holdCardLater();
        ReportLog.i(TAG, "window hidden (" + reason + ")");
        ReportBuilder.saveSnapshot(application, false);
    }

    // Guidance ended: the window goes, the card stays for the next one. Not a card that is only asked for yet, nor one from
    // before Maps' own screen was made anew.
    private static void keepCard() {
        String low = card() == null || display == null || cardOutdated ? "" : memoryShortNow();
        if (low != null) {
            tearDown(low.isEmpty() ? "guidance ended" : low);
            return;
        }
        hideWindow("guidance ended");
        ReportLog.i(TAG, "card kept for the next guidance");
        readMemory(true);
        checkCardSleepsLater();
    }

    private static void checkCardSleepsLater() {
        main.removeCallbacks(cardSleepCheck);
        main.postDelayed(cardSleepCheck, CARD_SLEEP_MS);
    }

    private static void checkCardSleeps() {
        if (!guiding && inFront.isEmpty() && card() != null && display != null && !cardStopped) tearDown("Maps left, card not asleep");
    }

    // For the report, on a thread of its own: the system counts Maps' memory pages for it.
    private static void readMemory(boolean kept) {
        new Thread(() -> {
            try {
                long megabytes = Debug.getPss() / 1024;
                if (kept) memoryKept = megabytes;
                else memoryBefore = megabytes;
            } catch (Throwable error) {
                ReportLog.w(TAG, "memory not read", error);
            }
        }, "MorpheMemory").start();
    }

    // The window goes, the card is finished and its display released once the card is gone (or after a timeout); the next
    // card gets a new display.
    private static void tearDown(String reason) {
        hideWindow(reason);
        cardRequested = false;
        cardOutdated = false;
        if (display == null) return;
        cardGone = reason;
        ReportLog.i(TAG, "card and display go (" + reason + ")");
        releaseRetiring();
        retiring = display;
        display = null;
        Activity current = card();
        if (current != null) {
            try {
                current.finishAndRemoveTask();
            } catch (Throwable error) {
                note("card not finished", error);
            }
            main.postDelayed(FloatingMaps::releaseRetiring, RELEASE_TIMEOUT_MS);
        } else {
            releaseRetiring();
        }
    }

    // The display flag destroys whatever is still on it, so nothing moves to the main display.
    private static void releaseRetiring() {
        VirtualDisplay current = retiring;
        if (current == null) return;
        retiring = null;
        try {
            current.release();
            ReportLog.i(TAG, "display released");
        } catch (Throwable error) {
            note("display not released", error);
        }
    }

    private static void attach(SurfaceHolder holder) {
        VirtualDisplay current = display;
        if (current != null) current.setSurface(holder.getSurface());
    }

    private static void detach() {
        VirtualDisplay current = display;
        try {
            if (current != null) current.setSurface(null);
        } catch (Throwable error) {
            note("picture not detached", error);
        }
    }

    /** The window's surface becomes the display's: the card wakes up and draws into it, until it goes. */
    private static final class Picture implements SurfaceHolder.Callback {
        @Override
        public void surfaceCreated(SurfaceHolder holder) {
            attach(holder);
        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            VirtualDisplay current = display;
            if (current == null || width <= 0 || height <= 0) return;
            current.resize(width, height, CARD_DPI);
            attach(holder);
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            detach();
        }
    }

    /** Moves the window (the body) or resizes it from the top-left corner (the grip); the bottom-right corner stays. */
    private static final class Drag implements View.OnTouchListener {
        private final WindowManager windows;
        private final boolean resize;
        private final int slop;
        /** The screen when the finger came down. A drag ends without a saved place when the screen turns. */
        private Point screen;
        private float downX, downY;
        private int startRight, startBottom, startWidth, startHeight;
        private boolean moved;

        Drag(WindowManager windows, boolean resize) {
            this.windows = windows;
            this.resize = resize;
            this.slop = Math.round(8 * application.getResources().getDisplayMetrics().density);
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            WindowManager.LayoutParams params = windowParams;
            View current = window;
            if (params == null || current == null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    fitWindow();
                    screen = windowScreen;
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startRight = params.x;
                    startBottom = params.y;
                    startWidth = params.width;
                    startHeight = params.height;
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    if (screen == null || screen != windowScreen) return true;
                    int dx = Math.round(event.getRawX() - downX), dy = Math.round(event.getRawY() - downY);
                    if (!moved && Math.abs(dx) + Math.abs(dy) < slop) return true;
                    moved = true;
                    if (resize) {
                        params.width = Spot.clamp(startWidth - dx, MIN_WIDTH, screen.x - params.x);
                        params.height = Spot.clamp(startHeight - dy, MIN_HEIGHT, screen.y - params.y);
                    } else {
                        params.x = Spot.clamp(startRight - dx, 0, screen.x - params.width);
                        params.y = Spot.clamp(startBottom - dy, 0, screen.y - params.height);
                    }
                    windows.updateViewLayout(current, params);
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (screen != windowScreen) return true;
                    if (!moved && !resize && event.getActionMasked() == MotionEvent.ACTION_UP
                            && event.getEventTime() - event.getDownTime() < ViewConfiguration.getLongPressTimeout()) {
                        openMaps();
                        return true;
                    }
                    if (moved) {
                        Spot spot = new Spot(params.x, params.y, params.width, params.height);
                        spot.save(application);
                        // The card is laid out again for the new size once, at the end.
                        SurfaceView shownPicture = picture;
                        if (resize && shownPicture != null) shownPicture.getHolder().setFixedSize(params.width, params.height);
                        ReportLog.i(TAG, (resize ? "window resized: " : "window moved: ") + spot);
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    /** The window's place: offsets from the right and bottom edges, and its size, in px. */
    static final class Spot {
        final int right, bottom, width, height;

        Spot(int right, int bottom, int width, int height) {
            this.right = right;
            this.bottom = bottom;
            this.width = width;
            this.height = height;
        }

        /** The saved place on a screen of [screen] px, or the default: bottom right, 640×540, 24 px from the edges. */
        static Spot load(Context context, Point screen) {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            return fit(preferences.getInt(KEY_RIGHT, MARGIN), preferences.getInt(KEY_BOTTOM, MARGIN),
                    preferences.getInt(KEY_WIDTH, DEFAULT_WIDTH), preferences.getInt(KEY_HEIGHT, DEFAULT_HEIGHT), screen.x, screen.y);
        }

        /** Kept on a screen of [screenWidth]×[screenHeight]. Plain Java. */
        static Spot fit(int right, int bottom, int width, int height, int screenWidth, int screenHeight) {
            int w = clamp(width, MIN_WIDTH, Math.max(MIN_WIDTH, screenWidth));
            int h = clamp(height, MIN_HEIGHT, Math.max(MIN_HEIGHT, screenHeight));
            return new Spot(clamp(right, 0, Math.max(0, screenWidth - w)), clamp(bottom, 0, Math.max(0, screenHeight - h)), w, h);
        }

        static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        void save(Context context) {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                    .putInt(KEY_RIGHT, right).putInt(KEY_BOTTOM, bottom).putInt(KEY_WIDTH, width).putInt(KEY_HEIGHT, height).apply();
        }

        @Override
        public String toString() {
            return width + "x" + height + ", right " + right + ", bottom " + bottom;
        }
    }

    private static Point savedSize(Context context) {
        WindowManager windows = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Spot spot = Spot.load(context, screenSize(windows));
        return new Point(spot.width, spot.height);
    }

    private static Point screenSize(WindowManager windows) {
        Point size = new Point();
        windows.getDefaultDisplay().getRealSize(size);
        return size;
    }

    /** A thin frame around the picture. */
    private static final class Border extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();

        Border(Context context, float density) {
            super(context);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2, Math.round(density * 1.5f)));
            paint.setColor(0x99FFFFFF);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float inset = paint.getStrokeWidth() / 2;
            bounds.set(inset, inset, getWidth() - inset, getHeight() - inset);
            canvas.drawRect(bounds, paint);
        }
    }

    /** The X (close) at the top right, or the resize grip at the top left. */
    private static final class Corner extends View {
        private final boolean close;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);

        Corner(Context context, boolean close) {
            super(context);
            this.close = close;
            fill.setColor(0xB3000000);
            line.setColor(Color.WHITE);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeWidth(Math.max(2, Math.round(2.5f * context.getResources().getDisplayMetrics().density)));
            setContentDescription(close ? "Close" : "Resize");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2;
            canvas.drawCircle(w / 2, h / 2, r * 0.8f, fill);
            float a = r * 0.35f;
            if (close) {
                canvas.drawLine(w / 2 - a, h / 2 - a, w / 2 + a, h / 2 + a, line);
                canvas.drawLine(w / 2 + a, h / 2 - a, w / 2 - a, h / 2 + a, line);
            } else {
                // Two diagonal strokes pointing to the top-left corner.
                canvas.drawLine(w / 2 - a, h / 2 + a * 0.2f, w / 2 + a * 0.2f, h / 2 - a, line);
                canvas.drawLine(w / 2 - a * 0.1f, h / 2 + a, w / 2 + a, h / 2 - a * 0.1f, line);
            }
        }
    }

    private static void note(String what, Throwable error) {
        lastError = what + ": " + error;
        ReportLog.w(TAG, what, error);
    }

    // The owner's choices, from the Settings dialog: the window on (by default), only in D (by default), kept off Home
    // (not by default), its size, opacity and place. A change applies the next time the window shows.

    static boolean userOn(Context context) {
        return preference(context, KEY_ON, true);
    }

    /** Only in D; a test build's "Hide in P and R" choice carries over until this one is set. */
    static boolean onlyInDrive(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            return preferences.getBoolean(KEY_ONLY_D, preferences.getBoolean(KEY_HIDE_P_R, true));
        } catch (RuntimeException error) {
            return true;
        }
    }

    static boolean hideOverHome(Context context) {
        return preference(context, KEY_NOT_OVER_HOME, false);
    }

    /** The PiP window's shape: an index into PIP_RATIOS (3:4 by default). */
    static int pipRatioChoice(Context context) {
        try {
            int choice = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_PIP_RATIO, 0);
            return choice >= 0 && choice < PIP_RATIOS.length ? choice : 0;
        } catch (RuntimeException error) {
            return 0;
        }
    }

    /** Android's PiP with auto-enter: Android 12 (API 31) or later, on a system that has the feature. */
    static boolean pipAvailable(Context context) {
        try {
            return Build.VERSION.SDK_INT >= 31
                    && context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE);
        } catch (RuntimeException error) {
            return false;
        }
    }

    /** PiP chosen in Settings, on a system that has it. */
    static boolean pipChosen(Context context) {
        return pipAvailable(context) && preference(context, KEY_PIP, false);
    }

    private static boolean preference(Context context, String key, boolean fallback) {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(key, fallback);
        } catch (RuntimeException error) {
            return fallback;
        }
    }

    static int opacity(Context context) {
        try {
            return opacityChoice(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_OPACITY, OPACITIES[0]));
        } catch (RuntimeException error) {
            return OPACITIES[0];
        }
    }

    /** A stored opacity kept to the nearest choice (an earlier version's 85, 70 or 55 included). Plain Java. */
    static int opacityChoice(int stored) {
        int nearest = OPACITIES[0];
        for (int choice : OPACITIES) {
            if (Math.abs(choice - stored) < Math.abs(nearest - stored)) nearest = choice;
        }
        return nearest;
    }

    /** The size choice [width]×[height] is, or -1 for a size set by dragging. Plain Java. */
    static int sizeChoice(int width, int height) {
        for (int i = 0; i < SIZES.length; i++) {
            if (SIZES[i][0] == width && SIZES[i][1] == height) return i;
        }
        return -1;
    }

    private static void setUserOn(Activity host, boolean on) {
        SharedPreferences.Editor edit = host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_ON, on);
        // On again after a refusal: try the card again.
        boolean retry = on && (cardRefused || refusal(host) != null);
        if (retry) edit.remove(KEY_REFUSED).remove(KEY_REFUSED_SDK);
        edit.apply();
        if (retry) {
            cardRefused = false;
            reportRefused = null;
            startFailures = 0;
            refusals = 0;
            retryAt = 0;
        }
        ReportLog.i(TAG, "Floating Maps window turned " + (on ? "on" : "off") + " in Settings" + (retry ? ", the card is tried again" : ""));
        if (!installed) return;
        // Off: the look takes the window down, turns PiP's auto-enter off and closes a PiP window at once.
        watch();
    }

    private static void setOnlyInDrive(Activity host, boolean only) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_ONLY_D, only).apply();
        ReportLog.i(TAG, "only in D " + (only ? "on" : "off") + " in Settings");
    }

    // Card or PiP. The other one is stopped at once; the chosen one starts at the next look.
    private static void setUsePip(Activity host, boolean pip) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_PIP, pip).apply();
        ReportLog.i(TAG, "picture-in-picture " + (pip ? "chosen instead of the card" : "off, the card again") + " in Settings");
        if (!installed) return;
        if (pip) {
            tearDown("picture-in-picture chosen");
            usePip = pipSupported;
        } else {
            if (!pipOn.isEmpty()) updatePip(false);
            usePip = false;
        }
        pipOn.clear();
        pipOff.clear();
        watch();
    }

    private static void setPipRatio(Activity host, int choice) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_PIP_RATIO, choice).apply();
        ReportLog.i(TAG, "PiP shape " + PIP_RATIOS[choice][0] + ":" + PIP_RATIOS[choice][1] + " in Settings");
        // Set again with the new shape at the next look (a PiP window on screen changes at once).
        pipOn.clear();
        pipOff.clear();
        if (installed) watch();
    }

    private static void setHideOverHome(Activity host, boolean hide) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_NOT_OVER_HOME, hide).apply();
        ReportLog.i(TAG, "hidden over Home " + (hide ? "on" : "off") + " in Settings");
    }

    private static void setSize(Activity host, int choice) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                .putInt(KEY_WIDTH, SIZES[choice][0]).putInt(KEY_HEIGHT, SIZES[choice][1]).apply();
        ReportLog.i(TAG, "window size " + SIZES[choice][0] + "x" + SIZES[choice][1] + " in Settings");
    }

    // The saved size's choice, or -1.
    private static int savedSizeChoice(Context context) {
        try {
            Point size = savedSize(context);
            return sizeChoice(size.x, size.y);
        } catch (RuntimeException error) {
            return -1;
        }
    }

    private static void setOpacity(Activity host, int percent) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_OPACITY, opacityChoice(percent)).apply();
        ReportLog.i(TAG, "window opacity " + opacityChoice(percent) + "% in Settings");
    }

    private static void resetSpot(Activity host) {
        host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                .remove(KEY_RIGHT).remove(KEY_BOTTOM).remove(KEY_WIDTH).remove(KEY_HEIGHT).apply();
        ReportLog.i(TAG, "window place reset");
    }

    // Settings row. The patch adds it to Maps' Settings list.

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Floating window", "หน้าต่างลอย", "Ventana flotante");
    }

    /** Injection point: the row subtitle, the state. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!SafeMode.on(context, SafeMode.FLOATING_MAPS)) {
            return language.choose("Off for now (back on in ", "ปิดชั่วคราว (เปิดคืนใน ", "Desactivado por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        if (!userOn(context)) return language.choose("Off", "ปิด", "Desactivado");
        if (pipChosen(context)) return language.choose("On · picture-in-picture", "เปิด · ภาพซ้อนภาพ", "Activado · imagen en imagen");
        if (refusal(context) != null) {
            return pipAvailable(context)
                    ? language.choose("On · this system refuses the window, try picture-in-picture",
                    "เปิด · ระบบนี้ไม่ยอมเปิดหน้าต่าง ลองใช้ภาพซ้อนภาพ",
                    "Activado · este sistema rechaza la ventana; prueba imagen en imagen")
                    : language.choose("On · this system refuses the window", "เปิด · ระบบนี้ไม่ยอมเปิดหน้าต่าง",
                    "Activado · este sistema rechaza la ventana");
        }
        if (!Settings.canDrawOverlays(context)) {
            return language.choose("On · not allowed yet", "เปิด · ยังไม่ได้อนุญาต", "Activado · aún sin permiso");
        }
        return language.choose("On", "เปิด", "Activado");
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> showSettings(context, container);
    }

    private static void showSettings(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the floating window settings: " + context);
            return;
        }
        Activity host = activity;
        AppLanguage.Language language = UiDensityPatch.language(host);
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        if (!SafeMode.on(host, SafeMode.FLOATING_MAPS)) {
            builder.setMessage(language.choose("It is switched off in ", "ตอนนี้ปิดอยู่ในสวิตช์ของ ", "Está desactivado en ")
                            + ReportPatch.reportPlace(host, language) + language.choose(".", "", "."))
                    .setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null)
                    .show();
            return;
        }
        // The builder's context and colors (Maps' night or day), so the views match the dialog.
        SettingsViews views = new SettingsViews(host, builder.getContext(), builder.colors());
        M3.Dialog dialog = builder.setView(views.root)
                .setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null).create();
        views.dialog = dialog;
        views.update();
        dialog.show();
    }

    private static Intent overlayPage(Context context) {
        return new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.getPackageName()));
    }

    /**
     * The Settings dialog: the on/off switch, "Display over other apps" while it is missing, then the window's choices
     * (only in D, off Home, size, opacity, place). Every tap applies at once. Material 3 (M3) in Maps' night or
     * day colors; sizes are for a head unit at arm's length, as in BYD battery's dialog. [primary] and [secondary] are
     * the text colors, [accent] the scheme's primary.
     */
    private static final class SettingsViews {
        final ScrollView root;
        M3.Dialog dialog;
        private final Activity host;
        private final Context themed;
        private final M3.Colors colors;
        private final AppLanguage.Language language;
        private final boolean hasPage, gearAvailable, gearReadable, byd;
        private final int primary, secondary, accent;
        private final LinearLayout content, permission, windowSection, homeRow, gearRow;
        private final M3.Switch toggle, gearToggle, homeToggle, pipToggle;
        private final TextView status, intro, gearStatusText, homeStatusText, pipStatusText, resetCaption, reset, handling,
                sizeTitle;
        private final TextView[] sizeChips, opacityChips, ratioChips;
        private final View[] cardOnly, pipOnly;

        SettingsViews(Activity host, Context themed, M3.Colors colors) {
            this.host = host;
            this.themed = themed;
            this.colors = colors;
            language = UiDensityPatch.language(host);
            primary = colors.onSurface;
            secondary = colors.onSurfaceVariant;
            accent = colors.primary;
            Intent page = overlayPage(host);
            hasPage = page.resolveActivity(host.getPackageManager()) != null;
            gearAvailable = installed && gearReader() != null;
            byd = installed && BydBatteryPatch.isByd();
            // Where PiP is possible, readings now, so the PiP row can say at once that PiP would wait for a gear that
            // never comes (also on a BYD without a gear reader).
            gearReadable = pipSupported && gearAvailable && readsGear();

            content = vertical();
            content.setPadding(0, px(4), 0, px(8));
            root = new ScrollView(themed);
            root.addView(content);

            // On/off. The whole row is the touch target.
            status = text(14, secondary, false);
            toggle = new M3.Switch(themed, colors);
            LinearLayout switchRow = switchRow(language.choose("Show during guidance", "แสดงระหว่างนำทาง", "Mostrar durante la navegación"),
                    18, status, toggle,
                    () -> setUserOn(host, !userOn(host)));
            switchRow.setMinimumHeight(px(64));
            switchRow.setPadding(px(24), px(8), px(16), px(8));
            content.addView(switchRow);

            intro = text(15, secondary, false);
            intro.setLineSpacing(0, 1.2f);
            intro.setPadding(px(24), px(4), px(24), px(8));
            content.addView(intro);

            // "Display over other apps", only while it is missing.
            permission = vertical();
            permission.setPadding(px(24), 0, px(24), px(8));
            TextView permissionText = text(15, primary, false);
            permissionText.setLineSpacing(0, 1.2f);
            permission.addView(permissionText);
            if (hasPage) {
                permissionText.setText(language.choose(
                        "The window needs \"Display over other apps\". Tap Allow, then turn it on for Maps on the page that opens.",
                        "หน้าต่างต้องได้สิทธิ์แสดงทับแอปอื่น กด อนุญาต แล้วเปิดสวิตช์ของ Maps ในหน้าที่เปิดขึ้น",
                        "La ventana necesita \"Mostrar sobre otras apps\". Toca Permitir y actívalo para Maps en la página que se abre."));
                TextView allow = text(16, accent, true);
                allow.setText(language.choose("Allow", "อนุญาต", "Permitir"));
                allow.setMinHeight(px(48));
                allow.setGravity(Gravity.CENTER_VERTICAL);
                selectable(allow);
                allow.setOnClickListener(view -> openPage(page));
                permission.addView(allow);
            } else {
                permissionText.setText(language.choose(
                        "The window needs \"Display over other apps\". Run this once over ADB:\n",
                        "หน้าต่างต้องได้สิทธิ์แสดงทับแอปอื่น สั่งครั้งเดียวผ่าน ADB:\n",
                        "La ventana necesita \"Mostrar sobre otras apps\". Ejecuta esto una vez por ADB:\n")
                        + "adb shell appops set " + host.getPackageName() + " SYSTEM_ALERT_WINDOW allow");
                permissionText.setTextIsSelectable(true);
            }
            content.addView(permission);

            content.addView(divider());

            // The window's choices.
            windowSection = vertical();
            windowSection.setPadding(px(24), px(20), px(24), 0);
            TextView header = M3.label(themed, colors, language.choose("Window", "หน้าต่าง", "Ventana"));
            header.setPadding(0, 0, 0, px(8));
            windowSection.addView(header);

            // Card or picture-in-picture.
            pipStatusText = text(14, secondary, false);
            pipToggle = new M3.Switch(themed, colors);
            LinearLayout pipRow = switchRow(language.choose("Use picture-in-picture", "ใช้ภาพซ้อนภาพ (PiP)", "Usar imagen en imagen (PiP)"),
                    16, pipStatusText, pipToggle,
                    () -> setUsePip(host, !preference(host, KEY_PIP, false)));
            pipRow.setMinimumHeight(px(56));
            pipRow.setPadding(0, px(4), 0, px(4));
            windowSection.addView(pipRow);
            String[] ratioNames = new String[PIP_RATIOS.length];
            for (int i = 0; i < PIP_RATIOS.length; i++) ratioNames[i] = PIP_RATIOS[i][0] + ":" + PIP_RATIOS[i][1];
            ratioChips = chipRow(language.choose("PiP window shape", "สัดส่วนหน้าต่าง PiP", "Forma de la ventana PiP"),
                    ratioNames, choice -> setPipRatio(host, choice));
            View ratioTitle = windowSection.getChildAt(windowSection.getChildCount() - 2);
            View ratioRow = windowSection.getChildAt(windowSection.getChildCount() - 1);

            gearStatusText = text(14, secondary, false);
            gearToggle = new M3.Switch(themed, colors);
            // On BYD. Without a gear reader only with PiP, whose rule waits for a reading.
            gearRow = byd ? switchRow(language.choose("Only in D", "แสดงเฉพาะเกียร์ D", "Solo en D"), 16, gearStatusText, gearToggle,
                    () -> setOnlyInDrive(host, !onlyInDrive(host))) : null;
            if (gearRow != null) {
                gearRow.setMinimumHeight(px(56));
                gearRow.setPadding(0, px(4), 0, px(4));
                windowSection.addView(gearRow);
            }

            homeStatusText = text(14, secondary, false);
            homeToggle = new M3.Switch(themed, colors);
            homeRow = switchRow(language.choose("Hide over Home", "ซ่อนบนหน้า Home", "Ocultar sobre Inicio"), 16, homeStatusText, homeToggle,
                    () -> setHideOverHome(host, !hideOverHome(host)));
            homeRow.setMinimumHeight(px(56));
            homeRow.setPadding(0, px(4), 0, px(4));
            windowSection.addView(homeRow);

            String[] sizeNames = language.choose(new String[]{"Small", "Medium", "Large"},
                    new String[]{"เล็ก", "กลาง", "ใหญ่"}, new String[]{"Pequeña", "Mediana", "Grande"});
            sizeChips = chipRow(language.choose("Size", "ขนาด", "Tamaño"), sizeNames, choice -> setSize(host, choice));
            sizeTitle = (TextView) windowSection.getChildAt(windowSection.getChildCount() - 2);
            String[] opacityNames = new String[OPACITIES.length];
            for (int i = 0; i < OPACITIES.length; i++) opacityNames[i] = OPACITIES[i] + "%";
            opacityChips = chipRow(language.choose("Opacity", "ความทึบ", "Opacidad"), opacityNames,
                    choice -> setOpacity(host, OPACITIES[choice]));
            View opacityTitle = windowSection.getChildAt(windowSection.getChildCount() - 2);
            View opacityRow = windowSection.getChildAt(windowSection.getChildCount() - 1);

            reset = text(16, accent, true);
            reset.setText(language.choose("Reset place", "ตำแหน่งเริ่มต้น", "Restablecer posición"));
            reset.setMinHeight(px(48));
            reset.setGravity(Gravity.CENTER_VERTICAL);
            reset.setPadding(0, px(8), 0, 0);
            selectable(reset);
            resetCaption = text(14, secondary, false);
            resetCaption.setLineSpacing(0, 1.2f);
            reset.setOnClickListener(view -> {
                resetSpot(host);
                resetCaption.setText(language.choose(
                        "The window goes back to the bottom right at medium size the next time it shows.",
                        "หน้าต่างจะกลับไปมุมขวาล่าง ขนาดกลาง ตั้งแต่ครั้งถัดไปที่แสดง",
                        "La ventana vuelve a la esquina inferior derecha en tamaño mediano la próxima vez que se muestre."));
                update();
            });
            windowSection.addView(reset);
            windowSection.addView(resetCaption);

            handling = text(14, secondary, false);
            handling.setLineSpacing(0, 1.2f);
            handling.setPadding(0, px(8), 0, 0);
            windowSection.addView(handling);
            content.addView(windowSection);
            // What only the card's window uses, and what only PiP uses.
            cardOnly = new View[]{homeRow, opacityTitle, opacityRow, reset, resetCaption};
            pipOnly = new View[]{ratioTitle, ratioRow};
        }

        void update() {
            boolean on = userOn(host), pip = pipChosen(host), refusedBefore = refusal(host) != null, only = onlyInDrive(host);
            // The card's refusal matters only while the card is the window.
            boolean refused = !pip && refusedBefore, allowed = pip || Settings.canDrawOverlays(host);
            // PiP under the gear rule waits for a gear reading; some cars give Maps none.
            boolean noGear = pip && only && byd && !gearReadable;
            String version = "(Android " + Build.VERSION.RELEASE + ")";
            toggle.setChecked(on);
            status.setText(!on ? language.choose("Off", "ปิด", "Desactivado")
                    : refused && pipSupported ? language.choose(
                    "This system refuses the floating window " + version + ". Use picture-in-picture below instead.",
                    "ระบบนี้ไม่ยอมเปิดหน้าต่างลอย " + version + " ใช้ภาพซ้อนภาพด้านล่างแทนได้",
                    "Este sistema rechaza la ventana flotante " + version + ". Usa imagen en imagen abajo.")
                    : refused ? language.choose(
                    "This system refuses the floating window " + version + ". Turn it off and on to try again.",
                    "ระบบนี้ไม่ยอมเปิดหน้าต่างลอย " + version + " ปิดแล้วเปิดสวิตช์เพื่อลองใหม่",
                    "Este sistema rechaza la ventana flotante " + version + ". Desactívala y actívala para reintentar.")
                    : allowed ? language.choose("On · shows when another screen covers Maps",
                    "เปิด · ขึ้นเมื่อหน้าจออื่นบัง Maps", "Activado · aparece cuando otra pantalla cubre Maps")
                    : language.choose("On · not allowed to display over other apps yet",
                    "เปิด · ยังไม่ได้อนุญาตให้แสดงทับแอปอื่น", "Activado · aún sin permiso para mostrar sobre otras apps"));
            permission.setVisibility(on && !allowed ? View.VISIBLE : View.GONE);
            intro.setText(pip
                    ? language.choose("When you leave Maps during guidance, Maps shrinks into Android's picture-in-picture window"
                            + " with the map and the next turn.",
                    "เมื่อออกจาก Maps ระหว่างนำทาง Maps จะย่อเป็นหน้าต่างภาพซ้อนภาพของ Android แสดงแผนที่และจุดเลี้ยวถัดไป",
                    "Al salir de Maps durante la navegación, Maps se reduce a la ventana de imagen en imagen de Android"
                            + " con el mapa y el próximo giro.")
                    : language.choose("When the camera, another app or Home covers Maps, a small window shows the next turn, the map"
                            + " and the arrival time.",
                    "เมื่อกล้อง แอปอื่น หรือหน้า Home บัง Maps หน้าต่างเล็กจะแสดงจุดเลี้ยวถัดไป แผนที่ และเวลาถึง",
                    "Cuando la cámara, otra app o Inicio cubren Maps, una ventana pequeña muestra el próximo giro, el mapa"
                            + " y la hora de llegada."));
            pipToggle.setChecked(pip);
            pipStatusText.setText(!pipSupported
                    ? (Build.VERSION.SDK_INT >= 31 ? language.choose("Not available on this system", "ระบบนี้ไม่รองรับ",
                    "No disponible en este sistema")
                    : language.choose("Not available on this system (needs Android 12+)", "ระบบนี้ไม่รองรับ (ต้องใช้ Android 12 ขึ้นไป)",
                    "No disponible en este sistema (requiere Android 12+)"))
                    : noGear ? language.choose(
                    "Not shown: Maps can't read this car's gear. To show it in every gear, reversing included, turn off \"Only in D\".",
                    "ยังไม่ขึ้น: Maps อ่านเกียร์ของรถคันนี้ไม่ได้ ถ้าจะให้ขึ้นทุกเกียร์ (รวมตอนถอย) ให้ปิด \"แสดงเฉพาะเกียร์ D\"",
                    "No se muestra: Maps no puede leer la marcha de este coche. Para mostrarla en todas las marchas,"
                            + " incluida la marcha atrás, desactiva \"Solo en D\".")
                    : pip ? language.choose("Instead of the floating window", "ใช้แทนหน้าต่างลอย", "En lugar de la ventana flotante")
                    : refusedBefore ? language.choose("Recommended: this system refuses the floating window",
                    "แนะนำ: ระบบนี้ไม่ยอมเปิดหน้าต่างลอย", "Recomendado: este sistema rechaza la ventana flotante")
                    : language.choose("If the floating window doesn't show in your car",
                    "ถ้าหน้าต่างลอยไม่ขึ้นในรถของคุณ", "Si la ventana flotante no aparece en tu coche"));
            for (View view : cardOnly) view.setVisibility(pip ? View.GONE : View.VISIBLE);
            for (View view : pipOnly) view.setVisibility(pip ? View.VISIBLE : View.GONE);
            sizeTitle.setText(pip ? language.choose("Directions size in PiP", "ขนาดข้อความบอกทางใน PiP",
                    "Tamaño de las indicaciones en PiP") : language.choose("Size", "ขนาด", "Tamaño"));
            handling.setText(pip
                    ? language.choose("Tap the PiP window for its buttons, then the middle one to go back to full screen. Drag it"
                            + " to move it.",
                    "แตะหน้าต่าง PiP เพื่อดูปุ่ม แล้วกดปุ่มตรงกลางเพื่อกลับไปเต็มจอ ลากเพื่อย้าย",
                    "Toca la ventana PiP para ver sus botones y luego el central para volver a pantalla completa."
                            + " Arrástrala para moverla.")
                    : language.choose("Tap the window to open Maps. Drag it to move it, drag its top-left corner to resize it, and"
                            + " tap X to hide it until you are back in Maps.",
                    "แตะหน้าต่างเพื่อเปิด Maps ลากเพื่อย้าย ลากมุมซ้ายบนเพื่อปรับขนาด และกด X เพื่อซ่อนจนกว่าจะกลับมาที่ Maps",
                    "Toca la ventana para abrir Maps. Arrástrala para moverla, arrastra su esquina superior izquierda para"
                            + " cambiar el tamaño y toca X para ocultarla hasta volver a Maps."));
            paintSegments(ratioChips, pipRatioChoice(host));
            if (gearRow != null) gearRow.setVisibility(gearAvailable || pip ? View.VISIBLE : View.GONE);
            gearToggle.setChecked(only);
            gearStatusText.setText(!only ? language.choose("Shown in every gear", "แสดงทุกเกียร์", "Se muestra en todas las marchas")
                    : pip ? language.choose("Closes in P, R and N; opens again when you leave Maps after 30 s in D",
                    "ปิดตอน P, R และ N · เปิดอีกครั้งเมื่อออกจาก Maps หลังอยู่ D ครบ 30 วินาที",
                    "Se cierra en P, R y N; se abre de nuevo al salir de Maps tras 30 s en D")
                    : language.choose("Hidden in P, R and N; shows again after 30 s in D",
                    "ซ่อนตอน P, R และ N · กลับมาเมื่ออยู่ D ครบ 30 วินาที", "Oculta en P, R y N; vuelve a mostrarse tras 30 s en D"));
            boolean offHome = hideOverHome(host);
            homeToggle.setChecked(offHome);
            homeStatusText.setText(offHome ? language.choose("Hidden while Home is on screen", "ซ่อนขณะอยู่หน้า Home",
                    "Oculta mientras Inicio está en pantalla")
                    : language.choose("Shown over Home too", "แสดงบนหน้า Home ด้วย", "También se muestra sobre Inicio"));
            paintSegments(sizeChips, savedSizeChoice(host));
            int chosen = opacity(host), chosenIndex = -1;
            for (int i = 0; i < OPACITIES.length; i++) if (OPACITIES[i] == chosen) chosenIndex = i;
            paintSegments(opacityChips, chosenIndex);
            // Off: the choices stay visible but cannot be changed.
            windowSection.setAlpha(on ? 1f : 0.4f);
            enable(windowSection, on);
            if (!pipSupported) enable((View) pipToggle.getParent(), false);
        }

        private void openPage(Intent page) {
            try {
                host.startActivity(page);
                ReportLog.i(TAG, "display over other apps page opened");
                // The state shown here would be old when the owner comes back: the dialog closes.
                if (dialog != null) dialog.dismiss();
            } catch (RuntimeException error) {
                note("display over other apps page not opened", error);
            }
        }

        // A switch row: the title and [statusText] on the left, [toggle] on the right. The whole row is the touch
        // target; [flip] stores the new choice, then the dialog shows it.
        private LinearLayout switchRow(String title, int titleSp, TextView statusText, M3.Switch toggleView, Runnable flip) {
            LinearLayout row = horizontal();
            selectable(row);
            LinearLayout texts = vertical();
            TextView titleText = text(titleSp, primary, false);
            titleText.setText(title);
            texts.addView(titleText);
            texts.addView(statusText);
            row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            toggleView.setClickable(false);
            toggleView.setFocusable(false);
            row.addView(toggleView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(view -> {
                flip.run();
                update();
            });
            return row;
        }

        // A label and a segmented button, one segment per name; [pick] stores the chosen index, then the dialog shows it.
        private TextView[] chipRow(String label, String[] names, IntConsumer pick) {
            TextView title = text(14, secondary, false);
            title.setText(label);
            title.setPadding(0, px(12), 0, 0);
            windowSection.addView(title);
            LinearLayout row = horizontal();
            TextView[] chips = new TextView[names.length];
            for (int i = 0; i < names.length; i++) {
                int choice = i;
                TextView chip = text(15, primary, false);
                chip.setGravity(Gravity.CENTER);
                chip.setMinHeight(px(48));
                chip.setPadding(px(8), px(4), px(8), px(4));
                chip.setText(names[i]);
                chip.setOnClickListener(view -> {
                    pick.accept(choice);
                    update();
                });
                // The segments share their borders: each after the first overlaps the one before by the stroke.
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
                params.setMargins(i == 0 ? 0 : -Math.max(1, px(1)), px(4), 0, px(4));
                row.addView(chip, params);
                chips[i] = chip;
            }
            windowSection.addView(row);
            return chips;
        }

        private void paintSegments(TextView[] segments, int selected) {
            for (int i = 0; i < segments.length; i++) {
                M3.segment(segments[i], colors, i == selected, i == 0, i == segments.length - 1);
            }
        }

        private static void enable(View view, boolean enabled) {
            view.setEnabled(enabled);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) enable(group.getChildAt(i), enabled);
            }
        }

        private View divider() {
            View divider = M3.divider(themed, colors);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, px(1)));
            params.setMargins(0, px(8), 0, 0);
            divider.setLayoutParams(params);
            return divider;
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
            return Math.round(dp * themed.getResources().getDisplayMetrics().density);
        }
    }

    private static String sizeName(int choice) {
        return choice == 0 ? "small" : choice == 1 ? "medium" : choice == 2 ? "large" : "dragged";
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        String error = lastError;
        Spot spot;
        try {
            spot = Spot.load(context, screenSize((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)));
        } catch (RuntimeException failure) {
            spot = null;
        }
        return new JSONObject()
                .put("on", userOn(context))
                .put("allowed", Settings.canDrawOverlays(context))
                .put("guidance", reportGuiding)
                .put("card", reportCard)
                .put("showing", reportShowing)
                .put("card_held", reportHeld)
                .put("card_starts", cardStarts)
                .put("card_reuses", cardReuses)
                .put("card_stopped", reportCard ? (Object) cardStopped : JSONObject.NULL)
                .put("card_gone", cardGone != null ? cardGone : JSONObject.NULL)
                .put("card_fps", CARD_FPS)
                .put("memory_before_card_mb", memoryBefore != 0 ? (Object) memoryBefore : JSONObject.NULL)
                .put("memory_card_kept_mb", memoryKept != 0 ? (Object) memoryKept : JSONObject.NULL)
                .put("dropped_starts", droppedStarts)
                .put("shown", shown)
                .put("closed_by_x", closedByX)
                .put("focus_restores", focusRestores)
                .put("notification", reportFlags >= 0 ? "0x" + Integer.toHexString(reportFlags) : JSONObject.NULL)
                .put("notification_actions", reportActions)
                .put("taps", taps)
                .put("opacity", opacity(context))
                .put("size", spot != null ? sizeName(sizeChoice(spot.width, spot.height)) : JSONObject.NULL)
                .put("only_in_d", onlyInDrive(context))
                .put("hide_over_home", hideOverHome(context))
                .put("home_in_front", reportHome)
                .put("gear", reportGear != null ? reportGear : JSONObject.NULL)
                .put("gear_reader", gearStatus != null ? gearStatus : JSONObject.NULL)
                .put("place", spot != null ? spot.toString() : JSONObject.NULL)
                .put("card_refused", reportRefused != null ? reportRefused : JSONObject.NULL)
                .put("last_error", error != null ? error : JSONObject.NULL)
                .put("pip_supported", pipSupported)
                .put("pip_chosen", usePip)
                .put("pip_ratio", PIP_RATIOS[pipRatioChoice(context)][0] + ":" + PIP_RATIOS[pipRatioChoice(context)][1])
                .put("pip_auto", pipAuto)
                .put("pip_sets", pipSets)
                .put("pip_entered", pipEntered)
                .put("pip_error", pipError != null ? pipError : JSONObject.NULL)
                .put("pip_text_scale", pipTextScale(context))
                .put("pip_map", pipMap != null ? pipMap : JSONObject.NULL)
                .put("pip_hides", pipHides)
                .put("pip_strip", pipStrip != null ? pipStrip : JSONObject.NULL)
                .put("pip_reopens", pipReopens)
                .put("pip_reopen", pipReopen != null ? pipReopen : JSONObject.NULL)
                .put("pip_cover", pipCover != null ? pipCover : JSONObject.NULL)
                .put("pip_wait", pipWait != null ? pipWait : JSONObject.NULL)
                .put("pip_closes", pipCloses)
                .put("pip_close", pipClose != null ? pipClose : JSONObject.NULL);
    }
}
