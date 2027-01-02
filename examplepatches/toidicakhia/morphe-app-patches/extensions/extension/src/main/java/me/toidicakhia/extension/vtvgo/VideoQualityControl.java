package me.toidicakhia.extension.vtvgo;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ActionMode;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Unlocks the FullHD entry of VTVGo's own Flutter quality menu.
 * <p>
 * VTVGo renders the player controls and the quality picker in Dart. There is
 * no public API that lets a Java extension add a widget to that tree, so the
 * extension does not draw another button on top of the player. Instead it
 * watches taps on the Flutter quality list (the nodes are exposed through the
 * Flutter semantics bridge) and redirects a FullHD tap to the free "Tự động"
 * row. Flutter then closes the menu through its usual path and never selects
 * the locked row, so the premium upsell is not shown at all. The 1080p track
 * limits are applied to BetterPlayer by the same tap.
 * <p>
 * For VTV live channels the free master playlist is upgraded to the paid
 * master, which keeps 720p/480p/360p and adds the 1080p variants. Every row the
 * app handles itself is handed the size it asked for, so picking HD, SD or
 * 360p gives exactly that quality. The extension only fills the gap the app
 * leaves open, the unfiltered "Tự động" case, and keeps that at 720p until the
 * FullHD row is chosen.
 * <p>
 * The size the app passes is only a maximum, and media3 keeps renditions above
 * it eligible, so the extension also pins the video track group to the
 * renditions that fit. A 1080p request is the one case where every rendition
 * fits, so the group is pinned to the 1080p renditions explicitly instead of
 * leaving the player free to stay on 720p. Narrowing the set while a wider
 * rendition is on screen never finishes re-selecting, so that case reloads the
 * media source the player already prepared, which picks the narrower rendition
 * straight away.
 * <p>
 * The result is the app's real Flutter button and menu, with the same
 * show/hide animation and hit box, while the selected quality can exceed the
 * limit of the current package.
 */
public final class VideoQualityControl {

    private static final int FULL_HD_WIDTH = 1920;
    private static final int FULL_HD_HEIGHT = 1080;
    private static final int DEFAULT_LIVE_WIDTH = 1280;
    private static final int DEFAULT_LIVE_HEIGHT = 720;
    private static final int VIDEO_TYPE = 2;

    private static final class HandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static Handler handler() {
        return HandlerHolder.INSTANCE;
    }

    private static final class RectHolder {
        static final Rect FULL_HD_ROW = new Rect();
        static final Rect AUTO_ROW = new Rect();
        static final Rect UPSELL_DISMISS = new Rect();
        static final Rect ERROR_DISMISS = new Rect();
        static final Rect MODAL_CLOSE = new Rect();
        static final Rect MODAL_BOUNDS = new Rect();
        static final Rect LAST_DISMISSED_MODAL = new Rect();
    }

    private static final List<WeakReference<Object>> PLAYERS = new CopyOnWriteArrayList<>();
    private static final Runnable DISMISS_UPSELL = VideoQualityControl::dismissUpsell;
    private static final Runnable START_CALLBACK = new Runnable() {
        @Override
        public void run() {
            Activity activity = activityRef.get();
            if (activityPaused || activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            installTouchCallback(activity);
            enableSemantics(activity);
            handler().removeCallbacks(KEEP_CALLBACK);
            handler().postDelayed(KEEP_CALLBACK, 1000);
        }
    };
    private static final Runnable KEEP_CALLBACK = new Runnable() {
        @Override
        public void run() {
            Activity activity = activityRef.get();
            if (activityPaused || activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            installTouchCallback(activity);
            keepSemanticsAlive(activity);
            if (dismissPrompts) {
                maybeDismissPrompts(activity);
            }
            handler().postDelayed(this, 1000);
        }
    };
    private static final Pattern FREE_LIVE_MASTER = Pattern.compile("(/hls/vtv/live/[^/]+)/free/(master\\.m3u8)");
    private static final List<WeakReference<Object>> LIVE_PLAYERS = new CopyOnWriteArrayList<>();

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static boolean lifecycleRegistered;
    private static volatile boolean activityPaused;
    private static volatile boolean preferFullHd;
    private static boolean pendingFullHd;
    private static final Map<String, Long> REPREPARED = new ConcurrentHashMap<>();
    private static final long REPREPARE_QUIET_MS = 3000;

    private static WeakReference<Object> semanticsBridge = new WeakReference<>(null);
    private static WeakReference<Object> flutterJni = new WeakReference<>(null);
    private static long lastSemanticsAttempt;

    private static final List<Rect> otherQualityRows = new ArrayList<>();
    private static volatile long autoRowSelectedAt;
    private static final long AUTO_GRACE_MS = 1500;
    private static final int MAX_DISMISS_ATTEMPTS = 200;
    private static int dismissAttempts;
    private static boolean upsellSeen;
    private static boolean loginPrompt;
    private static boolean premiumPrompt;

    private static volatile boolean dismissPrompts;
    private static boolean errorPopover;
    private static boolean modalPresent;
    private static long lastModalDismissAt;
    private static long lastPromptDismissAt;
    private static final long PROMPT_DISMISS_THROTTLE_MS = 2500;
    private static final long MODAL_REDISMISS_QUIET_MS = 10000;

    private VideoQualityControl() {}

    /**
     * Upgrades a free VTV live master playlist to the paid master. The paid
     * master keeps every quality (1080p, 720p, 480p, 360p), so the app's own
     * quality menu and lower presets keep working.
     */
    public static String rewriteStreamUrl(Object player, String url) {
        if (url == null || !url.contains("/hls/vtv/live/")) {
            return url;
        }
        Matcher matcher = FREE_LIVE_MASTER.matcher(url);
        if (!matcher.find()) {
            return url;
        }
        markLive(player);
        String upgraded = matcher.replaceFirst("$1/$2");
        return upgraded;
    }

    /**
     * Returns the parameters that the patched BetterPlayer.setTrackParameters
     * call should apply.
     * <p>
     * The app keeps ownership of every explicit choice: when the user picks HD,
     * SD or 360p the app sends the matching limits and they pass through
     * untouched, so every row keeps behaving the way it did before the patch.
     * Only "Tự động" (no limits at all) needs a decision, because an upgraded
     * VTV live stream would otherwise settle on its highest rendition. It stays
     * capped at 720p until the FullHD row is chosen. VOD shares the automatic
     * rule (explicit VOD picks pass through): when the on-demand master
     * carries a 1080p rendition, the FullHD tap can pin it the same way.
     */
    public static int[] resolve(Object player, int width, int height, int bitrate) {
        boolean unconstrained = width == 0 && height == 0 && bitrate == 0;
        boolean auto = unconstrained || recentlyPickedAuto();
        boolean live = isLive(player);
        if (!auto) {
            // Explicit picks keep passing through untouched for VOD. Live
            // picks additionally pin the track group, because media3 keeps
            // renditions above the requested maximum eligible there.
            if (live) {
                applyCap(player, width, height);
            }
            return new int[] {width, height, bitrate};
        }
        // The app follows the "Tự động" selection with the size of the row it
        // used before, so the automatic case has to win for a short while.
        int w = preferFullHd ? FULL_HD_WIDTH : DEFAULT_LIVE_WIDTH;
        int h = preferFullHd ? FULL_HD_HEIGHT : DEFAULT_LIVE_HEIGHT;
        applyCap(player, w, h);
        return new int[] {w, h, 0};
    }

    private static boolean recentlyPickedAuto() {
        long at = autoRowSelectedAt;
        return at != 0 && SystemClock.elapsedRealtime() - at < AUTO_GRACE_MS;
    }

    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        registerLifecycleCallbacks(activity);
        activityRef = new WeakReference<>(activity);
        activityPaused = false;
        clearViewRefs();
        lastSemanticsAttempt = 0;
        handler().removeCallbacks(START_CALLBACK);
        handler().removeCallbacks(KEEP_CALLBACK);
        handler().post(START_CALLBACK);
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        synchronized (VideoQualityControl.class) {
            if (lifecycleRegistered) {
                return;
            }
            Application app = activity.getApplication();
            if (app == null) {
                return;
            }
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity a, Bundle savedInstanceState) {}

                @Override
                public void onActivityStarted(Activity a) {}

                @Override
                public void onActivityResumed(Activity a) {
                    if (a == activityRef.get()) {
                        activityPaused = false;
                        handler().removeCallbacks(KEEP_CALLBACK);
                        handler().postDelayed(KEEP_CALLBACK, 1000);
                    }
                }

                @Override
                public void onActivityPaused(Activity a) {
                    if (a == activityRef.get()) {
                        activityPaused = true;
                        handler().removeCallbacks(START_CALLBACK);
                        handler().removeCallbacks(KEEP_CALLBACK);
                    }
                }

                @Override
                public void onActivityStopped(Activity a) {}

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle outState) {}

                @Override
                public void onActivityDestroyed(Activity a) {
                    if (a == activityRef.get()) {
                        activityPaused = true;
                        handler().removeCallbacks(START_CALLBACK);
                        handler().removeCallbacks(KEEP_CALLBACK);
                        handler().removeCallbacks(DISMISS_UPSELL);
                        clearViewRefs();
                        activityRef = new WeakReference<>(null);
                    }
                }
            });
        }
    }

    static void clearViewRefs() {
        semanticsBridge = new WeakReference<>(null);
        flutterJni = new WeakReference<>(null);
    }

    /**
     * Starts the heartbeat in prompt-dismissal mode: the Hide upgrade prompts
     * patch calls this from onResume. Sticky — once enabled it stays enabled
     * for the process, matching install() being called from the same hook.
     */
    public static void installDismissal(Activity activity) {
        if (activity == null) {
            return;
        }
        dismissPrompts = true;
        install(activity);
    }

    /**
     * Dismisses premium/login upgrade sheets (by their own labelled dismiss
     * button, or Back when there is none) and centred popup dialogs (by an
     * unlabelled close icon in the dialog's top-right corner, or a labelled
     * close button inside the dialog). Server-side entitlements are not
     * affected — this only closes the sheet.
     */
    private static void maybeDismissPrompts(Activity activity) {
        readNodes(activity);
        long now = SystemClock.elapsedRealtime();
        boolean prompt = loginPrompt || premiumPrompt;
        Rect target = null;
        boolean fromModal = false;
        if (prompt) {
            target = RectHolder.UPSELL_DISMISS.isEmpty() ? null : RectHolder.UPSELL_DISMISS;
        } else if (errorPopover && !RectHolder.ERROR_DISMISS.isEmpty()) {
            // Error popovers (e.g. catch-up window expired) are bottom-anchored
            // cards, outside the centred-modal heuristic above.
            target = RectHolder.ERROR_DISMISS;
        } else if (modalPresent) {
            fromModal = true;
            if (!RectHolder.MODAL_CLOSE.isEmpty()) {
                target = RectHolder.MODAL_CLOSE;
            } else if (!RectHolder.UPSELL_DISMISS.isEmpty()
                    && RectHolder.MODAL_BOUNDS.contains(RectHolder.UPSELL_DISMISS.centerX(),
                            RectHolder.UPSELL_DISMISS.centerY())) {
                target = RectHolder.UPSELL_DISMISS;
            }
        }
        if (target == null) {
            // VTVGo's compact dialogs (event popups, "Đã hiểu" notices) are
            // laid out without a container node large enough for the modal
            // area heuristic above, so their own centred action button is the
            // signal that a dialog is on screen.
            android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
            if (isCenteredDialogAction(RectHolder.ERROR_DISMISS, metrics.widthPixels, metrics.density)) {
                target = RectHolder.ERROR_DISMISS;
            } else if (isCenteredDialogAction(RectHolder.UPSELL_DISMISS, metrics.widthPixels, metrics.density)) {
                target = RectHolder.UPSELL_DISMISS;
            }
        }
        if (target != null) {
            if (fromModal
                    && RectHolder.MODAL_BOUNDS.equals(RectHolder.LAST_DISMISSED_MODAL)
                    && now - lastModalDismissAt < MODAL_REDISMISS_QUIET_MS) {
                return;
            }
            if (now - lastPromptDismissAt < PROMPT_DISMISS_THROTTLE_MS) {
                return;
            }
            lastPromptDismissAt = now;
            if (fromModal) {
                RectHolder.LAST_DISMISSED_MODAL.set(RectHolder.MODAL_BOUNDS);
                lastModalDismissAt = now;
            }
            tap(activity, target.centerX(), target.centerY());
            return;
        }
        // Back only closes a floating dialog. A full-screen login page can
        // mention the same prompt texts and must stay reachable.
        if (prompt && modalPresent && now - lastPromptDismissAt >= PROMPT_DISMISS_THROTTLE_MS) {
            lastPromptDismissAt = now;
            sendBack(activity);
        }
    }

    private static void markLive(Object player) {
        if (player == null) {
            return;
        }
        if (!isLive(player)) {
            LIVE_PLAYERS.add(new WeakReference<>(player));
        }
    }

    /**
     * BetterPlayer derives hashCode from its exoPlayer and surface fields, and
     * both change while the player is being prepared. A hashed map therefore
     * loses the instance after the first setDataSource, so players are tracked
     * in a list and compared by identity instead.
     */
    private static boolean isLive(Object player) {
        return indexOfLive(player) >= 0;
    }

    static int indexOfLive(Object player) {
        if (player == null) {
            return -1;
        }
        LIVE_PLAYERS.removeIf(ref -> ref.get() == null);
        int index = 0;
        for (WeakReference<Object> ref : LIVE_PLAYERS) {
            if (ref.get() == player) {
                return index;
            }
            index++;
        }
        return -1;
    }

    private static void unmarkLive(Object player) {
        LIVE_PLAYERS.removeIf(ref -> {
            Object marked = ref.get();
            return marked == null || marked == player;
        });
    }

    public static void register(Object player) {
        if (player == null) {
            return;
        }
        for (WeakReference<Object> reference : PLAYERS) {
            if (reference.get() == player) {
                return;
            }
        }
        PLAYERS.add(new WeakReference<>(player));
    }

    public static void unregister(Object player) {
        PLAYERS.removeIf(ref -> {
            Object registered = ref.get();
            return registered == null || registered == player;
        });
        unmarkLive(player);
    }

    static boolean shouldCommitFullHd(int action, boolean pending, boolean moved) {
        return action == MotionEvent.ACTION_UP && pending && !moved;
    }

    static void restoreFullHdIfAborted(boolean fullHdGesture, boolean commit,
            boolean savedPreferFullHd, long savedAutoRowSelectedAt) {
        if (fullHdGesture && !commit) {
            preferFullHd = savedPreferFullHd;
            autoRowSelectedAt = savedAutoRowSelectedAt;
        }
    }

    static int registeredPlayerCount() {
        PLAYERS.removeIf(ref -> ref.get() == null);
        return PLAYERS.size();
    }

    static int livePlayerCount() {
        LIVE_PLAYERS.removeIf(ref -> ref.get() == null);
        return LIVE_PLAYERS.size();
    }

    static void resetForTest() {
        PLAYERS.clear();
        LIVE_PLAYERS.clear();
        REPREPARED.clear();
        activityRef = new WeakReference<>(null);
        activityPaused = false;
        preferFullHd = false;
        pendingFullHd = false;
        autoRowSelectedAt = 0;
        clearViewRefs();
        lastSemanticsAttempt = 0;
        dismissPrompts = false;
        dismissAttempts = 0;
        upsellSeen = false;
        loginPrompt = false;
        premiumPrompt = false;
        errorPopover = false;
        modalPresent = false;
        lastModalDismissAt = 0;
        lastPromptDismissAt = 0;
    }

    /**
     * Wraps the window callback once so every touch passes through the helper
     * before Flutter receives it. The callback is restored on the next resume
     * if another part of the app replaces it.
     */
    private static void installTouchCallback(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        Window.Callback current = window.getCallback();
        if (current instanceof TouchCallback) {
            ((TouchCallback) current).activityRef = new WeakReference<>(activity);
            return;
        }
        Window.Callback delegate = current != null ? current : activity;
        window.setCallback(new TouchCallback(delegate, activity));
    }

    private static final class TouchCallback implements Window.Callback {

        private final Window.Callback delegate;
        private WeakReference<Activity> activityRef;
        private boolean redirecting;
        private float redirectDx;
        private float redirectDy;
        private float downX;
        private float downY;
        private boolean moved;
        private boolean fullHdGesture;
        private boolean savedPreferFullHd;
        private long savedAutoRowSelectedAt;

        TouchCallback(Window.Callback delegate, Activity activity) {
            this.delegate = delegate;
            this.activityRef = new WeakReference<>(activity);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            Activity activity = activityRef.get();
            if (activity == null
                    || activity.isFinishing()
                    || activity.isDestroyed()
                    || activity.isInPictureInPictureMode()) {
                return delegate.dispatchTouchEvent(event);
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                pendingFullHd = false;
                savedPreferFullHd = preferFullHd;
                savedAutoRowSelectedAt = autoRowSelectedAt;
                Rect target = observeTap(activity, event);
                fullHdGesture = pendingFullHd;
                redirecting = target != null;
                downX = event.getRawX();
                downY = event.getRawY();
                moved = false;
                if (redirecting) {
                    redirectDx = target.centerX() - downX;
                    redirectDy = target.centerY() - downY;
                }
            } else if (action == MotionEvent.ACTION_MOVE && !moved) {
                int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
                moved = Math.abs(event.getRawX() - downX) > slop || Math.abs(event.getRawY() - downY) > slop;
            }
            boolean ended = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL;
            try {
                if (!redirecting) {
                    return delegate.dispatchTouchEvent(event);
                }
                MotionEvent redirected = MotionEvent.obtain(event);
                redirected.setLocation(event.getX() + redirectDx, event.getY() + redirectDy);
                try {
                    return delegate.dispatchTouchEvent(redirected);
                } finally {
                    redirected.recycle();
                }
            } finally {
                if (ended) {
                    // A scroll that starts on a quality row is not a choice,
                    // so the FullHD limits are only committed for a real tap.
                    boolean commit = shouldCommitFullHd(action, pendingFullHd, moved);
                    boolean wasFullHdGesture = fullHdGesture;
                    pendingFullHd = false;
                    fullHdGesture = false;
                    redirecting = false;
                    if (commit) {
                        applyToAll(FULL_HD_WIDTH, FULL_HD_HEIGHT);
                    }
                    restoreFullHdIfAborted(wasFullHdGesture, commit, savedPreferFullHd, savedAutoRowSelectedAt);
                }
            }
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return delegate.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return delegate.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return delegate.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return delegate.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return delegate.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return delegate.onCreatePanelView(featureId);
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return delegate.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return delegate.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return delegate.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return delegate.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            delegate.onWindowAttributesChanged(attrs);
        }

        @Override
        public void onContentChanged() {
            delegate.onContentChanged();
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            delegate.onWindowFocusChanged(hasFocus);
        }

        @Override
        public void onAttachedToWindow() {
            delegate.onAttachedToWindow();
        }

        @Override
        public void onDetachedFromWindow() {
            delegate.onDetachedFromWindow();
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            delegate.onPanelClosed(featureId, menu);
        }

        @Override
        public boolean onSearchRequested() {
            return delegate.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return delegate.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return delegate.onWindowStartingActionMode(callback);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return delegate.onWindowStartingActionMode(callback, type);
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            delegate.onActionModeStarted(mode);
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            delegate.onActionModeFinished(mode);
        }

        @Override
        public void onPointerCaptureChanged(boolean hasCapture) {
            delegate.onPointerCaptureChanged(hasCapture);
        }

        @Override
        public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            delegate.onProvideKeyboardShortcuts(data, menu, deviceId);
        }
    }

    /**
     * The app's quality list is a Flutter overlay, not an Android dialog. Its
     * rows are clickable semantics nodes, so the extension can recognise the
     * FullHD row without changing the widget tree.
     * <p>
     * Returns the row the touch should be redirected to, or null to let it
     * through untouched. A FullHD tap is redirected to the free "Tự động" row:
     * Flutter then closes the menu through its normal path, while the resolve
     * hook forces the automatic selection to 1080p. The app never selects its
     * locked FullHD row, so the upgrade sheet is never opened.
     */
    private static Rect observeTap(Activity activity, MotionEvent event) {
        boolean active = hasActivePlayer();
        if (!active) {
            return null;
        }
        readNodes(activity);
        int x = (int) event.getRawX();
        int y = (int) event.getRawY();
        if (RectHolder.FULL_HD_ROW.contains(x, y)) {
            preferFullHd = true;
            pendingFullHd = true;
            if (!RectHolder.AUTO_ROW.isEmpty()) {
                autoRowSelectedAt = SystemClock.elapsedRealtime();
                return new Rect(RectHolder.AUTO_ROW);
            }
            // No automatic row to redirect to: let the app show its sheet and
            // close it from the semantics tree.
            scheduleUpsellDismiss();
            return null;
        }
        for (Rect row : otherQualityRows) {
            if (row.contains(x, y)) {
                // The app applies the limits of the row the user picked, so the
                // only state to drop here is the pending FullHD preference.
                preferFullHd = false;
                pendingFullHd = false;
                if (RectHolder.AUTO_ROW.contains(x, y)) {
                    autoRowSelectedAt = SystemClock.elapsedRealtime();
                }
                return null;
            }
        }
        return null;
    }

    private static void scheduleUpsellDismiss() {
        dismissAttempts = 0;
        upsellSeen = false;
        RectHolder.UPSELL_DISMISS.setEmpty();
        handler().removeCallbacks(DISMISS_UPSELL);
        handler().postDelayed(DISMISS_UPSELL, 40);
    }

    private static void dismissUpsell() {
        Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (dismissAttempts++ >= MAX_DISMISS_ATTEMPTS) {
            return;
        }
        readNodes(activity);
        // Press the sheet's own dismiss button first. Back only closes it when
        // the Flutter sheet is a route; a plain overlay ignores it.
        if (!RectHolder.UPSELL_DISMISS.isEmpty()) {
            upsellSeen = true;
            tap(activity, RectHolder.UPSELL_DISMISS.centerX(), RectHolder.UPSELL_DISMISS.centerY());
            handler().postDelayed(DISMISS_UPSELL, 100);
            return;
        }
        if (loginPrompt || premiumPrompt) {
            upsellSeen = true;
            sendBack(activity);
            // Verify on the next pass: another back is only sent while the
            // prompt is still on screen.
            handler().postDelayed(DISMISS_UPSELL, 150);
            return;
        }
        if (upsellSeen) {
            return;
        }
        handler().postDelayed(DISMISS_UPSELL, 50);
    }

    private static void sendBack(Activity activity) {
        long now = SystemClock.uptimeMillis();
        KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK, 0);
        KeyEvent up = new KeyEvent(now, now + 30, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK, 0);
        activity.dispatchKeyEvent(down);
        activity.dispatchKeyEvent(up);
    }

    private static void tap(Activity activity, int screenX, int screenY) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        int[] location = new int[2];
        decor.getLocationOnScreen(location);
        float x = screenX - location[0];
        float y = screenY - location[1];
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 40, MotionEvent.ACTION_UP, x, y, 0);
        down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        activity.dispatchTouchEvent(down);
        activity.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
    }

    private static void readNodes(Activity activity) {
        RectHolder.FULL_HD_ROW.setEmpty();
        RectHolder.AUTO_ROW.setEmpty();
        otherQualityRows.clear();
        RectHolder.UPSELL_DISMISS.setEmpty();
        loginPrompt = false;
        premiumPrompt = false;
        RectHolder.MODAL_CLOSE.setEmpty();
        modalPresent = false;
        RectHolder.MODAL_BOUNDS.setEmpty();
        RectHolder.ERROR_DISMISS.setEmpty();
        errorPopover = false;
        ensureSemantics(activity);
        Object bridge = semanticsBridge.get();
        if (bridge == null) {
            return;
        }
        try {
            HashMap<?, ?> nodes = findSemanticsNodes(bridge);
            if (nodes == null) {
                reenableSemantics();
                return;
            }
            ReflectMethod create = Reflect.findMethod(
                    bridge.getClass(), "createAccessibilityNodeInfo", int.class);
            if (create == null) {
                return;
            }
            android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
            int screenW = metrics.widthPixels;
            int screenH = metrics.heightPixels;
            int screenArea = screenW * screenH;
            Rect largestModal = new Rect();
            int largestModalArea = 0;
            List<Rect> unlabeledClickables = new ArrayList<>();
            Rect rect = new Rect();
            for (Object key : nodes.keySet()) {
                AccessibilityNodeInfo node = null;
                try {
                    node = (AccessibilityNodeInfo) create.invoke(bridge, (Integer) key);
                    if (node == null) {
                        continue;
                    }
                    node.getBoundsInScreen(rect);
                    // Track centred floating dialogs (margins on all sides,
                    // containing the screen centre) for popup dismissal.
                    // Edge-to-edge containers (player, settings, drawer)
                    // are excluded so their corner controls are never tapped.
                    if (screenArea > 0 && !rect.isEmpty()) {
                        int area = rect.width() * rect.height();
                        boolean touchesEdge = rect.left <= screenW * 3 / 100
                                || rect.top <= screenH * 3 / 100
                                || rect.right >= screenW * 97 / 100
                                || rect.bottom >= screenH * 97 / 100;
                        if (!touchesEdge && rect.contains(screenW / 2, screenH / 2) && area > largestModalArea) {
                            largestModalArea = area;
                            largestModal.set(rect);
                        }
                    }
                    String text = labelOf(node);
                    if (node.isClickable() && (text == null || text.isEmpty())) {
                        unlabeledClickables.add(new Rect(rect));
                    }
                    if (text == null) {
                        continue;
                    }
                    node.getBoundsInScreen(rect);
                    if (text.contains("Bạn phải đăng nhập")) {
                        loginPrompt = true;
                    }
                    if (text.contains("Nâng cấp gói dịch vụ")
                            || text.contains("Nâng cấp để xem")
                            || text.contains("Upgrade your service package")
                            || text.contains("Upgrade to watch")
                            || text.equals("Nâng cấp ngay")) {
                        premiumPrompt = true;
                    }
                    if (text.equals("Để sau")
                            || text.equals("Bỏ qua")
                            || text.equals("Đóng")
                            || text.equals("Later")
                            || text.equals("Skip")
                            || text.equals("Close")) {
                        RectHolder.UPSELL_DISMISS.set(rect);
                    }
                    if (text.contains("ErrorPopoverDialog")) {
                        errorPopover = true;
                    }
                    if (text.equals("Đã hiểu")) {
                        RectHolder.ERROR_DISMISS.set(rect);
                    }
                    if (!node.isClickable()) {
                        continue;
                    }
                    if (isFullHd(text)) {
                        RectHolder.FULL_HD_ROW.set(rect);
                    } else if (isOtherQuality(text)) {
                        if (isAutoQuality(text)) {
                            RectHolder.AUTO_ROW.set(rect);
                        }
                        otherQualityRows.add(new Rect(rect));
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (node != null) {
                        node.recycle();
                    }
                }
            }
            if (screenArea > 0 && largestModalArea > screenArea / 6 && largestModalArea < screenArea * 9 / 10) {
                modalPresent = true;
                RectHolder.MODAL_BOUNDS.set(largestModal);
                int maxCloseSizePx = maxCloseButtonSizePx(metrics.density);
                for (Rect candidate : unlabeledClickables) {
                    if (candidate.width() <= maxCloseSizePx
                            && candidate.height() <= maxCloseSizePx
                            && candidate.centerX() > largestModal.left + largestModal.width() * 2 / 3
                            && candidate.centerY() < largestModal.top + largestModal.height() / 4
                            && largestModal.contains(candidate.centerX(), candidate.centerY())) {
                        RectHolder.MODAL_CLOSE.set(candidate);
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
            semanticsBridge = new WeakReference<>(null);
        }
    }

    static int maxCloseButtonSizePx(float density) {
        return Math.round(64f * (density > 0f ? density : 1f));
    }

    /**
     * A dialog action is a wide, horizontally centred button, like the "Đóng"
     * and "Đã hiểu" buttons of VTVGo's compact event and notice dialogs. Those
     * dialogs do not always expose a container node tall enough for the modal
     * area heuristic, so their action button is what marks the dialog.
     */
    static boolean isCenteredDialogAction(Rect rect, int screenW, float density) {
        return rect != null && !rect.isEmpty()
                && isCenteredDialogAction(rect.width(), rect.height(), rect.centerX(), screenW, density);
    }

    static boolean isCenteredDialogAction(int width, int height, int centerX, int screenW, float density) {
        if (width <= 0 || height <= 0 || screenW <= 0) {
            return false;
        }
        float scale = density > 0f ? density : 1f;
        int minHeight = Math.round(36f * scale);
        int maxHeight = Math.round(96f * scale);
        return width >= screenW / 2
                && Math.abs(centerX - screenW / 2) <= screenW / 10
                && height >= minHeight
                && height <= maxHeight;
    }

    /**
     * Flutter exposes a row that merges its children as a content description,
     * while a plain text label, the way a row that keeps its title in a
     * separate widget is drawn, is exposed as text. Both have to be read,
     * otherwise the 1080p row is only recognised in one of the two layouts.
     */
    private static String labelOf(AccessibilityNodeInfo node) {
        CharSequence description = node.getContentDescription();
        if (description != null && description.length() > 0) {
            return description.toString();
        }
        CharSequence text = node.getText();
        if (text != null && text.length() > 0) {
            return text.toString();
        }
        return null;
    }

    /**
     * The app labels the 1080p row in three different ways across its widgets
     * and locales: "FullHD", "FULL HD" and "FULLHD". A row may also repeat the
     * resolution, so the comparison ignores case and spaces.
     */
    private static boolean isFullHd(String text) {
        String normalized = normalizeLabel(text);
        return normalized.startsWith("fullhd") || normalized.contains("1080");
    }

    private static boolean isOtherQuality(String text) {
        String normalized = normalizeLabel(text);
        if (normalized.contains("chatluong")) {
            return false;
        }
        return isAutoQuality(normalized) || startsWithAny(normalized, "hd", "sd", "360", "480", "720");
    }

    private static boolean isAutoQuality(String text) {
        String normalized = normalizeLabel(text);
        return normalized.contains("tudong") || normalized.contains("auto");
    }

    private static boolean startsWithAny(String text, String... prefixes) {
        for (String prefix : prefixes) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Lower-cases the label, strips the Vietnamese diacritics and drops every
     * character that is not an ASCII letter or digit, so "Tự động (720p)",
     * "FULL HD" and "FullHD" compare equal to their plain form no matter how
     * the app spells or punctuates them.
     */
    private static String normalizeLabel(String text) {
        if (text == null) {
            return "";
        }
        String lower = Normalizer.normalize(text, Normalizer.Form.NFD).toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (c == 'đ') {
                builder.append('d');
            } else if (Character.isLetterOrDigit(c) && c < 128) {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private static HashMap<?, ?> findSemanticsNodes(Object bridge) {
        for (ReflectField field : Reflect.declaredFields(bridge.getClass())) {
            Object value = field.get(bridge);
            if (value instanceof HashMap && !((HashMap<?, ?>) value).isEmpty()) {
                Object first = ((HashMap<?, ?>) value).values().iterator().next();
                if (first != null && isNamed(first.getClass(), "io.flutter.view.c")) {
                    return (HashMap<?, ?>) value;
                }
            }
        }
        return null;
    }

    /**
     * Turns Flutter semantics on through the engine, so the quality rows are
     * available even when no accessibility service is running.
     */
    private static void ensureSemantics(Activity activity) {
        if (semanticsBridge.get() != null) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastSemanticsAttempt < 1500) {
            return;
        }
        lastSemanticsAttempt = now;
        enableSemantics(activity);
    }

    private static void enableSemantics(Activity activity) {
        try {
            ViewGroup content = activity.findViewById(android.R.id.content);
            ViewGroup flutterView = content == null ? null : findFlutterView(content);
            if (flutterView == null) {
                return;
            }
            for (ReflectField field : Reflect.declaredFields(flutterView.getClass())) {
                Object value = field.get(flutterView);
                if (value != null && isNamed(value.getClass(), "io.flutter.view.d")) {
                    semanticsBridge = new WeakReference<>(value);
                    break;
                }
            }
            Object jni = findNestedFieldValue(flutterView, "io.flutter.embedding.engine.FlutterJNI");
            flutterJni = new WeakReference<>(jni);
            if (jni != null) {
                ReflectMethod method = Reflect.findMethod(jni.getClass(), "setSemanticsEnabled", boolean.class);
                if (method != null) {
                    method.invoke(jni, true);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Flutter turns the semantics tree off when no accessibility client is
     * connected. The quality rows are only exposed through that tree, so the
     * heartbeat keeps it enabled while the player is in the foreground.
     */
    private static void keepSemanticsAlive(Activity activity) {
        try {
            Object jni = flutterJni.get();
            if (jni == null) {
                enableSemantics(activity);
                jni = flutterJni.get();
            }
            if (jni != null) {
                ReflectMethod method = Reflect.findMethod(jni.getClass(), "setSemanticsEnabled", boolean.class);
                if (method != null) {
                    method.invoke(jni, true);
                }
            }
            Object bridge = semanticsBridge.get();
            if (bridge != null && findSemanticsNodes(bridge) == null) {
                reenableSemantics();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void reenableSemantics() {
        long now = SystemClock.uptimeMillis();
        Object jni = flutterJni.get();
        if (now - lastSemanticsAttempt < 2000 || jni == null) {
            return;
        }
        lastSemanticsAttempt = now;
        try {
            ReflectMethod method = Reflect.findMethod(jni.getClass(), "setSemanticsEnabled", boolean.class);
            if (method != null) {
                method.invoke(jni, true);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Object findNestedFieldValue(Object target, String typeName) {
        Class<?> type = target.getClass();
        while (type != null) {
            for (ReflectField field : Reflect.declaredFields(type)) {
                try {
                    Object value = field.get(target);
                    if (value == null) {
                        continue;
                    }
                    if (isNamed(value.getClass(), typeName)) {
                        return value;
                    }
                    Class<?> innerType = value.getClass();
                    while (innerType != null) {
                        for (ReflectField inner : Reflect.declaredFields(innerType)) {
                            try {
                                Object nested = inner.get(value);
                                if (nested != null && isNamed(nested.getClass(), typeName)) {
                                    return nested;
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                        innerType = innerType.getSuperclass();
                    }
                } catch (Throwable ignored) {
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    private static boolean isNamed(Class<?> type, String name) {
        while (type != null) {
            if (name.equals(type.getName())) {
                return true;
            }
            type = type.getSuperclass();
        }
        return false;
    }

    /**
     * The Flutter view class name is obfuscated in release builds, so it is
     * identified by its rendering surface child instead.
     */
    private static ViewGroup findFlutterView(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (!(child instanceof ViewGroup)) {
                continue;
            }
            ViewGroup group = (ViewGroup) child;
            for (int j = 0; j < group.getChildCount(); j++) {
                View surface = group.getChildAt(j);
                if (surface instanceof SurfaceView || surface instanceof TextureView || surface instanceof ImageView) {
                    return group;
                }
            }
        }
        return null;
    }

    private static boolean hasActivePlayer() {
        PLAYERS.removeIf(ref -> ref.get() == null);
        for (WeakReference<Object> ref : PLAYERS) {
            Object player = ref.get();
            if (player != null && isPlayerActive(player)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlayerActive(Object player) {
        try {
            Object exoPlayer = getExoPlayer(player);
            if (exoPlayer == null) {
                return false;
            }
            int state = getPlaybackState(exoPlayer);
            if (state == 2 || state == 3) { // BUFFERING or READY
                return true;
            }
            ReflectMethod playWhenReadyMethod = Reflect.method(exoPlayer.getClass(), "getPlayWhenReady");
            return playWhenReadyMethod.invoke(exoPlayer);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static Object getExoPlayer(Object player) {
        return Reflect.declaredField(player.getClass(), "exoPlayer").get(player);
    }

    private static int getPlaybackState(Object exoPlayer) {
        ReflectMethod stateMethod = Reflect.method(exoPlayer.getClass(), "getPlaybackState");
        return stateMethod.invoke(exoPlayer);
    }

    private static void applyToAll(int width, int height) {
        for (WeakReference<Object> reference : PLAYERS) {
            Object player = reference.get();
            if (player != null) {
                applyTo(player, width, height);
            }
        }
    }

    /**
     * media3 only uses the maximum video size to rank renditions, and it keeps
     * formats above that size eligible on purpose. Every VTV rendition lives in
     * one track group, so the adaptive selection spans all of them and keeps
     * playing the 1080p variant. Pinning the group to the renditions that fit
     * the requested size is what actually switches the quality.
     * <p>
     * For 1080p nothing is "above" the cap, so every rendition fits and the
     * player is free to stay on 720p. That is the one case where the cap alone
     * cannot express the choice, so the group is pinned to the 1080p renditions
     * explicitly.
     */
    private static void applyCap(Object player, int width, int height) {
        try {
            Object selector = getTrackSelector(player);
            Object mapped = Reflect.method(
                            selector.getClass(), "getCurrentMappedTrackInfo")
                    .invoke(selector);
            if (mapped == null) {
                return;
            }
            int rendererCount = Reflect.method(mapped.getClass(), "getRendererCount").invoke(mapped);
            Object groups = null;
            for (int i = 0; i < rendererCount; i++) {
                int type = Reflect.method(mapped.getClass(), "getRendererType", int.class)
                        .invoke(mapped, i);
                if (type == VIDEO_TYPE) {
                    groups = Reflect.method(mapped.getClass(), "getTrackGroups", int.class)
                            .invoke(mapped, i);
                    break;
                }
            }
            if (groups == null) {
                return;
            }
            int groupCount = Reflect.field(groups.getClass(), "length").getInt(groups);
            boolean wantFullHd = width >= FULL_HD_WIDTH || height >= FULL_HD_HEIGHT;
            Object target = null;
            Object[] targetFormats = null;
            List<Integer> targetTracks = null;
            for (int g = 0; g < groupCount; g++) {
                Object group = Reflect.method(groups.getClass(), "get", int.class).invoke(groups, g);
                Object[] formats = formatArray(group);
                if (formats == null || formats.length == 0) {
                    continue;
                }
                List<Integer> within = new ArrayList<>();
                for (int t = 0; t < formats.length; t++) {
                    boolean selected = wantFullHd ? formatIsFullHd(formats[t]) : formatFits(formats[t], width, height);
                    if (selected) {
                        within.add(Integer.valueOf(t));
                    }
                }
                if (within.isEmpty()) {
                    continue;
                }
                // Prefer the group that covers the most renditions the request
                // allows. A master playlist keeps every rendition in one group,
                // so this is the group the adaptive selection is spanning; a
                // 1080p request only matches groups that hold 1080p renditions,
                // which keeps 720p out of the set it pins to.
                if (targetTracks == null || within.size() > targetTracks.size()) {
                    target = group;
                    targetFormats = formats;
                    targetTracks = within;
                }
            }
            Object parameters = Reflect.method(selector.getClass(), "getParameters").invoke(selector);
            Object builder = Reflect.method(parameters.getClass(), "buildUpon").invoke(parameters);
            Reflect.method(builder.getClass(), "clearOverridesOfType", int.class)
                    .invoke(builder, Integer.valueOf(VIDEO_TYPE));
            boolean pinned = target != null && targetTracks != null && targetTracks.size() < targetFormats.length;
            if (pinned) {
                Class<?> overrideType = addOverrideType(builder);
                if (overrideType == null) {
                    return;
                }
                ReflectConstructor overrideCtor =
                        Reflect.findConstructor(overrideType, target.getClass(), List.class);
                if (overrideCtor == null) {
                    return;
                }
                Object override = overrideCtor.newInstance(target, targetTracks);
                Reflect.method(builder.getClass(), "addOverride", overrideType)
                        .invoke(builder, override);
            }
            Object built = Reflect.method(builder.getClass(), "build").invoke(builder);
            ReflectMethod setParameters = null;
            for (ReflectMethod method : Reflect.methods(selector.getClass())) {
                if (!method.getName().equals("setParameters") || method.getParameterCount() != 1) {
                    continue;
                }
                Class<?> accepted = method.getParameterTypes()[0];
                if (accepted.isInstance(built)
                        && (setParameters == null || setParameters.getParameterTypes()[0].isAssignableFrom(accepted))) {
                    setParameters = method;
                }
            }
            if (setParameters == null) {
                return;
            }
            setParameters.invoke(selector, built);
            if (pinned && playingAbove(player, width)) {
                reprepare(player, width, height);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean playingAbove(Object player, int width) {
        try {
            Object exo = getExoPlayer(player);
            Object format = Reflect.method(exo.getClass(), "getVideoFormat").invoke(exo);
            if (format == null) {
                return false;
            }
            int playing = formatWidth(format);
            return playing > 0 && width > 0 && playing > width;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Narrowing the rendition set while a wider rendition is on screen never
     * finishes re-selecting: the decoders are flushed and the player stays in
     * buffering. Re-preparing the same media source with the override already
     * in place selects the new rendition from scratch and plays immediately.
     */
    private static void reprepare(Object player, int width, int height) {
        String token = System.identityHashCode(player) + "@" + width + "x" + height;
        long now = SystemClock.elapsedRealtime();
        Long last = REPREPARED.get(token);
        if (last != null && now - last < REPREPARE_QUIET_MS) {
            return;
        }
        final Object source;
        try {
            source = Reflect.declaredField(player.getClass(), "contentMediaSource").get(player);
        } catch (Throwable ignored) {
            return;
        }
        if (source == null) {
            return;
        }
        recordReprepare(token, now);
        handler().post(() -> {
            try {
                Object exo = getExoPlayer(player);
                ReflectMethod set = null;
                for (ReflectMethod method : Reflect.methods(exo.getClass())) {
                    if (!method.getName().equals("setMediaSource") || method.getParameterCount() != 1) {
                        continue;
                    }
                    if (method.getParameterTypes()[0].isInstance(source)) {
                        set = method;
                        break;
                    }
                }
                if (set == null) {
                    return;
                }
                set.invoke(exo, source);
                Reflect.method(exo.getClass(), "prepare").invoke(exo);
                Reflect.method(exo.getClass(), "play").invoke(exo);
            } catch (Throwable ignored) {
            }
        });
    }

    static void recordReprepare(String token, long nowElapsedMs) {
        REPREPARED.entrySet().removeIf(entry -> {
            Long at = entry.getValue();
            return at == null || nowElapsedMs - at >= REPREPARE_QUIET_MS;
        });
        REPREPARED.put(token, Long.valueOf(nowElapsedMs));
    }

    static int repreparedCount() {
        return REPREPARED.size();
    }

    private static Class<?> addOverrideType(Object builder) {
        for (ReflectMethod method : Reflect.methods(builder.getClass())) {
            if (method.getName().equals("addOverride") && method.getParameterCount() == 1) {
                return method.getParameterTypes()[0];
            }
        }
        return null;
    }

    private static Object[] formatArray(Object group) {
        for (ReflectField field : Reflect.declaredFields(group.getClass())) {
            if (!field.getType().isArray()) {
                continue;
            }
            Class<?> component = field.getType().getComponentType();
            if (component.isPrimitive()) {
                continue;
            }
            boolean isFormat = false;
            for (String name : new String[] {"w", "x"}) {
                if (Reflect.findField(component, name) == null) {
                    isFormat = false;
                    break;
                }
                isFormat = true;
            }
            if (!isFormat) {
                continue;
            }
            try {
                Object value = field.get(group);
                if (value instanceof Object[]) {
                    return (Object[]) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int formatWidth(Object format) {
        try {
            ReflectField field = Reflect.findField(format.getClass(), "w");
            return field != null ? field.getInt(format) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int formatHeight(Object format) {
        try {
            ReflectField field = Reflect.findField(format.getClass(), "x");
            return field != null ? field.getInt(format) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean formatFits(Object format, int width, int height) {
        int w = formatWidth(format);
        int h = formatHeight(format);
        if (w <= 0 || h <= 0) {
            return true;
        }
        return (width <= 0 || w <= width) && (height <= 0 || h <= height);
    }

    /**
     * The paid master mixes two 1080p entries: the highest bitrate variant and
     * a second one served from the channel directory. Both report 1920x1080, so
     * matching on width is enough to pin the group to either of them.
     */
    private static boolean formatIsFullHd(Object format) {
        int w = formatWidth(format);
        int h = formatHeight(format);
        if (w <= 0 || h <= 0) {
            return false;
        }
        return w >= FULL_HD_WIDTH || h >= FULL_HD_HEIGHT;
    }

    private static Object getTrackSelector(Object player) {
        return Reflect.declaredField(player.getClass(), "trackSelector").get(player);
    }

    private static void applyTo(Object player, int width, int height) {
        try {
            ReflectMethod method = Reflect.method(
                    player.getClass(), "setTrackParameters", int.class, int.class, int.class);
            method.invoke(player, width, height, 0);
        } catch (Throwable ignored) {
        }
    }
}
