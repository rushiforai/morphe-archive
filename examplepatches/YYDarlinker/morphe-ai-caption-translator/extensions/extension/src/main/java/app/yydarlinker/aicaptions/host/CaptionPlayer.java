package app.yydarlinker.aicaptions.host;

import app.yydarlinker.caption.contracts.CaptionContracts.Reason;
import app.yydarlinker.aicaptions.TranslationRuntime;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;

import android.app.Activity;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/** Player ownership, display permission, transition geometry and the official clock. */
public final class CaptionPlayer {
    public static final int UNKNOWN = 0, COMPACT = 1, TRANSITIONING_TO_REGULAR = 2,
            REGULAR = 3, CLOSED = 4, MINIPLAYER = 5;
    private static final String MINIMIZED = "WATCH_WHILE_MINIMIZED";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable WATCH_WINDOW = CaptionPlayer::watchWindow;
    private static volatile WeakReference<Activity> activity = new WeakReference<>(null);
    private static volatile String playerType = "";
    private static volatile int state = UNKNOWN;
    private static long shortsVisit = -1;
    private static boolean surfaceDirty, shortsKnown, shortsOpen, shortsOwner, layoutHidden;
    private static MorpheCaptionStyleMirror mirror;
    private static ViewTreeObserver playerLayouts;
    private static boolean androidPip, shortsWatchRequested;
    private static ViewTreeObserver shortsLayouts;
    private static final ViewTreeObserver.OnPreDrawListener ON_PLAYER_DRAW = () -> {
        Activity owner = activity();
        if (owner != null) {
            boolean pip = isActivityInPip(owner);
            if (androidPip != pip) {
                androidPip = pip;
                onNotification(playerType);
            } else if (MINIMIZED.equals(playerType)) reconcileMiniplayer(false);
        }
        return true;
    };
    private static final ViewTreeObserver.OnGlobalLayoutListener ON_PLAYER_LAYOUT = () -> {
        if (MINIMIZED.equals(playerType) && state != MINIPLAYER) reconcileMiniplayer(true);
    };
    private static final ViewTreeObserver.OnGlobalLayoutListener ON_SHORTS_LAYOUT =
            () -> CaptionSession.onReady(true);

    private CaptionPlayer() {}

    static Activity activity() { return activity.get(); }
    public static long ownerEpoch() { return CaptionSession.visitId(); }
    public static int state() { return state; }
    public static String playerType() { return playerType; }
    public static String shortId() { return "video=" + CaptionSession.video() + ";authority_epoch=" + ownerEpoch(); }

    public static String stateName() {
        switch (state) {
            case COMPACT: return "COMPACT";
            case TRANSITIONING_TO_REGULAR: return "TRANSITIONING_TO_REGULAR";
            case REGULAR: return "REGULAR";
            case MINIPLAYER: return "MINIPLAYER";
            case CLOSED: return "CLOSED";
            default: return "UNKNOWN";
        }
    }

    public static boolean displayPermitted() {
        return (state == REGULAR || state == MINIPLAYER) && ownerValid() && !inPip()
                && (!shortsOwner || CaptionSurface.isShorts());
    }

    // A temporary in-player relayout can retain the regular mask, never a mini mask.
    static int maskSurface() {
        return layoutHidden ? REGULAR : state;
    }

    static boolean maskPermitted() {
        return ownerValid() && !inPip()
                && (state == REGULAR || layoutHidden || state == MINIPLAYER);
    }

    private static boolean inPip() {
        return "WATCH_WHILE_PICTURE_IN_PICTURE".equals(playerType)
                || isActivityInPip(activity());
    }

    static boolean transitioning() {
        return state == COMPACT && !recoverShorts() || state == TRANSITIONING_TO_REGULAR;
    }

    public static boolean consumeSurfaceDirty() {
        boolean dirty = surfaceDirty;
        surfaceDirty = false;
        return dirty;
    }

    private static boolean ownerValid() {
        Activity owner = activity();
        return owner != null && !owner.isFinishing() && !owner.isDestroyed() && owner.getWindow() != null;
    }

    private static boolean isActivityInPip(Activity owner) {
        if (owner == null || owner.isFinishing() || owner.isDestroyed()) return false;
        Window window = owner.getWindow();
        if (window == null || window.peekDecorView() == null) return false;
        try {
            return owner.isInPictureInPictureMode();
        } catch (RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    public static void setOwner(Activity owner) {
        if (activity() == owner && state != CLOSED) return;
        stopPlayerWatch();
        activity = new WeakReference<>(owner);
        if (owner == null) mirror = null;
        // The owner hook can run before Activity.onCreate calls super.
        androidPip = false;
        CaptionSession.close(Reason.ACTIVITY_REPLACED);
        shortsKnown = shortsOpen = false;
        resetSurface(owner == null ? CLOSED : UNKNOWN);
        if (owner != null && AiCaptionHook.enabled()) MAIN.post(WATCH_WINDOW);
    }

    static void resetSurface(int next) {
        playerType = "";
        shortsOwner = layoutHidden = false;
        resetClock();
        stopWaitingForShorts();
        if (AiCaptionHook.enabled()) NativeCaptionBridge.resetFonts();
        state = next;
        NativeCaptionBridge.setOverlayOwnsDraw(false);
        surfaceDirty = true;
        if (AiCaptionHook.enabled()) CaptionOverlay.denyDisplay(ownerEpoch(), Reason.PLAYER_TRANSITION);
    }

    static boolean shortsSurfaceAllowed() { return !shortsKnown || shortsOpen; }

    public static boolean shortsExitBlocked() {
        return shortsKnown && !shortsOpen && shortsVisit == ownerEpoch()
                && state != REGULAR && state != MINIPLAYER;
    }

    static boolean shortsRecoveryCandidate() {
        return shortsSurfaceAllowed()
                && (shortsOwner || shortsOpen && (playerType.isEmpty() || "NONE".equals(playerType)));
    }

    static void onShortsStateChanged(boolean open) {
        if (shortsKnown && shortsOpen == open) return;
        boolean leaving = shortsOwner || shortsOpen && shortsVisit == ownerEpoch()
                && state != MINIPLAYER && (playerType.isEmpty() || isCompactType(playerType));
        if (open) shortsVisit = ownerEpoch();
        if (AiCaptionHook.enabled()) NativeCaptionBridge.resetFonts();
        shortsKnown = true;
        shortsOpen = open;
        CaptionSurface.shortsStateChanged();
        surfaceDirty = true;
        if (!open && leaving) {
            CaptionSession.onShortsClosed();
        } else if (open) CaptionSession.onReady(true);
    }

    static boolean recoverShorts() {
        if (inPip() || !shortsRecoveryCandidate()) return false;
        if (state == REGULAR && CaptionSurface.isShorts()) return true;
        if (!CaptionSurface.shortsSurfaceNow()) return false;
        noteShortsSurface();
        return state == REGULAR;
    }

    static void waitForShortsLayout() {
        if (!shortsRecoveryCandidate()) return;
        shortsWatchRequested = true;
        watchWindow();
    }

    static void stopWaitingForShorts() {
        shortsWatchRequested = false;
        if (shortsLayouts != null && shortsLayouts.isAlive())
            shortsLayouts.removeOnGlobalLayoutListener(ON_SHORTS_LAYOUT);
        shortsLayouts = null;
    }

    static void observeMiniplayer(MorpheCaptionStyleMirror styles) {
        mirror = styles;
        mirror.observeMiniplayer(() -> reconcileMiniplayer(true));
    }

    static void pauseObservers() {
        mirror = null;
        stopPlayerWatch();
        stopWaitingForShorts();
    }

    static void resumeObservers() {
        reconcileCurrentPlayerType();
        reconcileCurrentPlayerTypeIfUnsettled();
    }

    private static void watchWindow() {
        if (!AiCaptionHook.enabled() || !ownerValid()
                || playerLayouts != null && playerLayouts.isAlive()
                && (!shortsWatchRequested || shortsLayouts != null && shortsLayouts.isAlive())) return;
        try {
            Window window = activity().getWindow();
            View decor = window.peekDecorView();
            if (decor == null || !decor.isAttachedToWindow()) return;
            ViewTreeObserver layouts = decor.getViewTreeObserver();
            if (playerLayouts != layouts) {
                stopPlayerWatch();
                layouts.addOnGlobalLayoutListener(ON_PLAYER_LAYOUT);
                playerLayouts = layouts;
                layouts.addOnPreDrawListener(ON_PLAYER_DRAW);
            }
            if (shortsWatchRequested && shortsLayouts != layouts) {
                stopWaitingForShorts();
                shortsWatchRequested = true;
                layouts.addOnGlobalLayoutListener(ON_SHORTS_LAYOUT);
                shortsLayouts = layouts;
            }
        } catch (RuntimeException | LinkageError unavailable) {
            stopPlayerWatch();
            Log.w("AiCaptions", "Player window observation failed: "
                    + unavailable.getClass().getSimpleName());
        }
    }

    private static void stopPlayerWatch() {
        MAIN.removeCallbacks(WATCH_WINDOW);
        if (playerLayouts != null && playerLayouts.isAlive()) {
            playerLayouts.removeOnPreDrawListener(ON_PLAYER_DRAW);
            playerLayouts.removeOnGlobalLayoutListener(ON_PLAYER_LAYOUT);
        }
        playerLayouts = null;
    }

    public static void noteShortsSurface() {
        if (!shortsSurfaceAllowed() || !ownerValid() || inPip()) return;
        stopWaitingForShorts();
        boolean newlyFound = !shortsOwner;
        shortsVisit = ownerEpoch();
        shortsOwner = true;
        if (newlyFound && state == REGULAR) CaptionSession.onReady(true);
        moveTo(REGULAR);
    }

    public static void onNotification(String type) {
        String next = type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
        if (next.isEmpty()) return;
        watchWindow();
        boolean changed = !next.equals(playerType);
        boolean sliding = next.startsWith("WATCH_WHILE_SLIDING_");
        if (changed && AiCaptionHook.enabled()) NativeCaptionBridge.resetFonts();
        playerType = next;
        surfaceDirty = true;
        // During an in-player relayout the overlay can be hidden while the window stays masked.
        boolean pip = inPip();
        layoutHidden = !pip && state != MINIPLAYER
                && ("HIDDEN".equals(next) || "NONE".equals(next)
                        || sliding && !next.endsWith("_DISMISSED")) && maskPermitted();
        boolean closed = !ownerValid() || "CLOSED".equals(next);
        if (closed || CaptionSession.watchExit(next, shortsOwner || shortsOpen)) {
            CaptionSession.close(Reason.VISIT_EXIT);
            layoutHidden = false;
            moveTo(closed ? CLOSED : COMPACT);
        }
        else if (pip) moveTo(COMPACT);
        else if (MINIMIZED.equals(next)) reconcileMiniplayer(changed);
        else if (sliding) moveTo(next.endsWith("_DISMISSED") ? COMPACT : TRANSITIONING_TO_REGULAR);
        else if (shortsSurfaceAllowed() && (CaptionSurface.isShorts()
                || "NONE".equals(next) && CaptionSurface.shortsSurfaceNow())) noteShortsSurface();
        else if (isCompactType(next)) moveTo(COMPACT);
        else {
            shortsOwner = false;
            stopWaitingForShorts();
            CaptionSession.resumeVisit();
            if (state != REGULAR) moveTo(REGULAR);
            else if (changed) {
                CaptionButton.playerUnsettled();
                CaptionButton.playerStable();
                CaptionSession.onReady(true);
            }
        }
    }

    private static void reconcileMiniplayer(boolean discover) {
        if (!MINIMIZED.equals(playerType)) return;
        boolean visible = AiCaptionHook.enabled() && ownerValid() && !inPip() && !CaptionSession.video().isEmpty()
                && mirror != null && mirror.miniplayerAllowed()
                && CaptionSurface.miniplayerSurfaceVisible(discover) && !CaptionSurface.isShorts();
        moveTo(visible ? MINIPLAYER : COMPACT);
    }

    static boolean isCompactType(String type) {
        if (type.startsWith("WATCH_WHILE_SLIDING_")) return true;
        switch (type) {
            case "NONE":
            case "HIDDEN":
            case "INLINE_MINIMAL":
            case "WATCH_WHILE_MINIMIZED":
            case "WATCH_WHILE_PICTURE_IN_PICTURE":
                return true;
            default:
                return false;
        }
    }

    private static void moveTo(int next) {
        int previous = state;
        if (previous == next) {
            NativeCaptionBridge.syncDrawOwnership();
            return;
        }
        if (AiCaptionHook.enabled()) NativeCaptionBridge.resetFonts();
        state = next;
        surfaceDirty = true;
        if (next != REGULAR || previous == MINIPLAYER) CaptionOverlay.denyDisplay(ownerEpoch(), Reason.PLAYER_TRANSITION);
        NativeCaptionBridge.syncDrawOwnership();
        if (AiCaptionHook.enabled()) CaptionOverlay.traceDisplay("FROM_" + previous);
        if (next == REGULAR) {
            CaptionOverlay.requestPlayerRender();
            CaptionButton.playerStable();
            CaptionSession.onReady(true);
        } else {
            CaptionButton.playerUnsettled();
            if (next == MINIPLAYER) CaptionOverlay.requestPlayerRender();
        }
    }

    public static void reconcileCurrentPlayerType() {
        watchWindow();
        if (!ownerValid()) {
            CaptionSession.close(Reason.VISIT_EXIT);
            moveTo(CLOSED);
            return;
        }
        if (isActivityInPip(activity())) {
            layoutHidden = false;
            moveTo(COMPACT);
            return;
        }
        String type = Official.playerType();
        if (!type.isEmpty()
                && (!playerType.equals(type) || state == COMPACT && !isCompactType(type)))
            onNotification(type);
    }

    static void reconcileCurrentPlayerTypeIfUnsettled() {
        if (state == CLOSED || !ownerValid()) return;
        watchWindow();
        if (state == REGULAR && !inPip()) return;
        reconcileCurrentPlayerType();
        if (MINIMIZED.equals(playerType)) reconcileMiniplayer(false);
    }

    static String officialVideo() {
        try {
            Object id = Official.read(Official.ID);
            return id instanceof String ? ((String) id).trim() : "";
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            AiCaptionHook.failure("official_video", unavailable);
            return "";
        }
    }

    static TranslationRuntime.ClockSample clock(String expectedVideo) {
        long epoch = clockEpoch;
        long now = SystemClock.elapsedRealtime();
        try {
            Object id = Official.read(Official.ID);
            if (expectedVideo.isEmpty() || !expectedVideo.equals(id))
                return TranslationRuntime.ClockSample.UNAVAILABLE;
            Object position = Official.read(Official.TIME);
            if (!(position instanceof Number) || ((Number) position).longValue() < 0)
                return TranslationRuntime.ClockSample.UNAVAILABLE;
            Object rate = Official.read(Official.SPEED);
            float speed = rate instanceof Number ? ((Number) rate).floatValue() : 1f;
            if (!Float.isFinite(speed) || speed <= 0 || speed > 4)
                return TranslationRuntime.ClockSample.UNAVAILABLE;
            long at = ((Number) position).longValue();
            int state = playbackState(Official.read(Official.STATE));
            if (!expectedVideo.equals(Official.read(Official.ID)))
                return TranslationRuntime.ClockSample.UNAVAILABLE;
            synchronized (MOVEMENT) {
                if (epoch != clockEpoch || now < lastReadAt)
                    return TranslationRuntime.ClockSample.UNAVAILABLE;
                lastReadAt = now;
                state = observedPlayback(expectedVideo, at, now, speed, state);
            }
            return new TranslationRuntime.ClockSample(true, expectedVideo, at, now, state, speed);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            AiCaptionHook.failure("clock", unavailable);
            return TranslationRuntime.ClockSample.UNAVAILABLE;
        }
    }

    // Only movement inference is shared. No host reflection or callbacks under this lock.
    private static final Object MOVEMENT = new Object();
    private static volatile long clockEpoch;
    private static long lastReadAt;
    private static String clockVideo = "";
    private static long lastPosition, lastMovementAt;
    private static boolean advancing;

    static void resetClock() {
        synchronized (MOVEMENT) {
            clockEpoch++;
            clockVideo = "";
            lastReadAt = lastPosition = lastMovementAt = 0;
            advancing = false;
        }
    }

    // The regular watch player's PAUSED state can remain set while the Short advances.
    private static int observedPlayback(String owner, long position, long now,
            float speed, int state) {
        long elapsed = now - lastMovementAt, moved = position - lastPosition;
        boolean same = owner.equals(clockVideo) && elapsed >= 0 && elapsed <= 1500;
        if (!same || moved != 0) {
            advancing = same && moved > 0 && Math.abs(moved - elapsed * speed)
                    <= Math.max(120, elapsed * speed / 2);
            clockVideo = owner;
            lastPosition = position;
            lastMovementAt = now;
        } else if (elapsed > 500) advancing = false;
        return state == PlaybackState.STATE_PAUSED && advancing ? PlaybackState.STATE_PLAYING : state;
    }

    private static int playbackState(Object value) {
        String name = value == null ? "" : value.toString().toUpperCase(Locale.ROOT);
        if (name.contains("PAUSED")) return PlaybackState.STATE_PAUSED;
        if (name.contains("BUFFER")) return PlaybackState.STATE_BUFFERING;
        if (name.contains("ENDED")) return PlaybackState.STATE_STOPPED;
        if (name.contains("NEW") || name.contains("ERROR")) return PlaybackState.STATE_NONE;
        return PlaybackState.STATE_PLAYING;
    }

    private static final class Official {
        private static final String YOUTUBE = "app.morphe.extension.youtube.";
        private static final String INFO = YOUTUBE + "patches.VideoInformation";
        private static final String TYPE = YOUTUBE + "shared.PlayerType";
        static final Method ID = method(INFO, "getVideoId");
        static final Method TIME = method(INFO, "getVideoTime");
        static final Method SPEED = method(INFO, "getPlaybackSpeed");
        static final Method STATE = method(YOUTUBE + "shared.VideoState", "getCurrent");
        static final Method TYPE_GETTER = typeGetter();
        static final Field TYPE_FIELD = TYPE_GETTER == null ? typeField() : null;

        private static Method method(String owner, String name) {
            try {
                return Class.forName(owner).getMethod(name);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                if (!TYPE.equals(owner)) AiCaptionHook.failure("lookup_" + name, unavailable);
                return null;
            }
        }

        private static Method typeGetter() {
            Method getter = method(TYPE, "getCurrent");
            if (getter == null) getter = method(TYPE, "access$getCurrentPlayerType$cp");
            return getter == null ? method(TYPE, "getCurrentPlayerType") : getter;
        }

        private static Field typeField() {
            try {
                Field field = Class.forName(TYPE).getDeclaredField("currentPlayerType");
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                return null;
            }
        }

        static Object read(Method method) throws ReflectiveOperationException {
            return method == null ? null : method.invoke(null);
        }

        static String playerType() {
            try {
                Object type = TYPE_FIELD == null ? read(TYPE_GETTER) : TYPE_FIELD.get(null);
                return type instanceof Enum<?> ? ((Enum<?>) type).name() : "";
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                return "";
            }
        }
    }

    static void resetForTests() {
        stopPlayerWatch();
        stopWaitingForShorts();
        activity.clear();
        playerType = clockVideo = "";
        lastPosition = lastMovementAt = 0;
        state = UNKNOWN;
        mirror = null;
        androidPip = false;
        surfaceDirty = shortsKnown = shortsOpen = shortsOwner = layoutHidden = advancing = false;
    }
}
