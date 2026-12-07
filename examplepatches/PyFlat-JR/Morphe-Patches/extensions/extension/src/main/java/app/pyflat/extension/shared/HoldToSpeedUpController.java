package app.pyflat.extension.shared;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import androidx.media3.common.Player;

import java.lang.ref.WeakReference;
import java.util.Objects;

/**
 * YouTube-style "hold to speed up" for Media3 players.
 * Main thread only; players on other loopers are ignored.
 */
public final class HoldToSpeedUpController {

    private static final String TAG = "PyFlat-HoldToSpeedUp";

    // Distances in dp, taken from Morphe's YouTube hold gesture.
    private static final float LOCK_ENTER = 26;
    private static final float LOCK_TRAVEL = 42;
    private static final float LOCK_TRAVEL_MIN = 16;
    private static final float LOCK_EDGE_MARGIN = 8;
    private static final float LOCK_LEAVE = 12;
    private static final float LOCK_DISARM = 6;

    private static final long LOCK_FLASH_MS = 1500;
    private static final long UNLOCK_FLASH_MS = 1200;
    private static final long BADGE_AFTER_TAP_MS = 3000;
    private static final long LOCK_CHECK_MS = 500;

    public interface PlayerProvider {
        Player getPlayer();
    }

    public interface Callback {
        void onBoostStarted();
    }

    private final PlayerProvider playerProvider;
    private final Callback callback;
    private final float speed;
    private final long holdDelayMs;
    private final boolean lockEnabled;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private View touchView;
    private float downX;
    private float downY;
    private float lastX;
    private float lastY;
    private int touchSlop = -1;
    private float density = 1;

    private Player boostedPlayer;
    private float previousSpeed = 1f;
    private boolean wasPaused;
    private boolean startedLocked;
    private float startX;
    private float startY;
    private float lockTravel;
    private boolean lockTargetShown;
    private boolean lockArmed;

    private WeakReference<Player> lockedPlayerRef = new WeakReference<>(null);
    private float speedBeforeLock = 1f;
    private Object lockedMediaItem;
    private boolean badgePressed;
    private long flashUntil;
    private boolean flashIsUnlock;
    private long tapBadgeUntil;

    private HoldToSpeedUpOverlay overlay;

    private final Runnable startBoostRunnable = this::startBoost;
    private final Runnable updateBadgeRunnable = this::updateBadge;
    private final Runnable checkLockRunnable = this::checkLock;

    public HoldToSpeedUpController(PlayerProvider playerProvider, Callback callback,
                                   float speed, long holdDelayMs, boolean lockEnabled) {
        this.playerProvider = playerProvider;
        this.callback = callback;
        this.speed = speed;
        this.holdDelayMs = holdDelayMs;
        this.lockEnabled = lockEnabled;
    }

    public boolean isBoosting() {
        return boostedPlayer != null;
    }

    /** @return true if the event belongs to the hold and must not reach the app. */
    public boolean onTouchEvent(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchView = view;
                downX = lastX = event.getRawX();
                downY = lastY = event.getRawY();
                if (touchSlop < 0) {
                    touchSlop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                }
                handler.removeCallbacks(startBoostRunnable);
                if (lockedPlayer() != null && isOnBadge(downX, downY)) {
                    badgePressed = true;
                    return true;
                }
                handler.postDelayed(startBoostRunnable, holdDelayMs);
                if (lockedPlayer() != null) showBadgeAfterTap();
                return false;

            case MotionEvent.ACTION_MOVE:
                lastX = event.getRawX();
                lastY = event.getRawY();
                if (badgePressed) return true;
                if (!isBoosting()) {
                    if (Math.abs(lastX - downX) > touchSlop || Math.abs(lastY - downY) > touchSlop) {
                        // Drag, not a hold.
                        handler.removeCallbacks(startBoostRunnable);
                    }
                    return false;
                }
                moveHold();
                return true;

            case MotionEvent.ACTION_POINTER_DOWN:
                // Pinch to zoom.
                handler.removeCallbacks(startBoostRunnable);
                return isBoosting() || badgePressed;

            case MotionEvent.ACTION_UP:
                handler.removeCallbacks(startBoostRunnable);
                if (badgePressed) {
                    badgePressed = false;
                    if (isOnBadge(event.getRawX(), event.getRawY())) unlock();
                    return true;
                }
                if (isBoosting()) {
                    finishHold(true);
                    return true;
                }
                return false;

            case MotionEvent.ACTION_CANCEL:
                handler.removeCallbacks(startBoostRunnable);
                if (badgePressed) {
                    badgePressed = false;
                    return true;
                }
                if (isBoosting()) {
                    finishHold(false);
                    return true;
                }
                return false;

            default:
                return isBoosting() || badgePressed;
        }
    }

    public void cancel() {
        handler.removeCallbacks(startBoostRunnable);
        badgePressed = false;
        if (isBoosting()) finishHold(false);
    }

    private void startBoost() {
        View view = touchView;
        if (view == null) return;

        Player player;
        try {
            player = playerProvider.getPlayer();
        } catch (Exception ex) {
            Log.e(TAG, "Failed to get player", ex);
            return;
        }
        if (player == null) return;
        if (player.getApplicationLooper() != Looper.getMainLooper()) {
            Log.w(TAG, "Player is not on the main looper");
            return;
        }
        int state = player.getPlaybackState();
        if (state == Player.STATE_IDLE
                || state == Player.STATE_ENDED
                || player.isPlayingAd()
                || player.isCurrentMediaItemLive()) {
            return;
        }

        if (lockedPlayer() != null && (lockedPlayer() != player || player.getPlaybackParameters().speed != speed)) {
            endLock();
        }
        startedLocked = lockedPlayer() != null;

        previousSpeed = player.getPlaybackParameters().speed;
        boostedPlayer = player;
        player.setPlaybackSpeed(speed);
        // Like YouTube, holding a paused video plays it until released.
        wasPaused = !player.getPlayWhenReady();
        if (wasPaused) player.play();

        density = view.getResources().getDisplayMetrics().density;
        startX = lastX;
        startY = lastY;
        View root = view.getRootView();
        int[] rootLocation = new int[2];
        root.getLocationOnScreen(rootLocation);
        float roomBelow = (rootLocation[1] + root.getHeight() - startY) / density;
        lockTravel = Math.max(LOCK_TRAVEL_MIN, Math.min(LOCK_TRAVEL, roomBelow - LOCK_ENTER - LOCK_EDGE_MARGIN));
        lockTargetShown = false;
        lockArmed = false;

        vibrate(view);
        if (callback != null) callback.onBoostStarted();
        HoldToSpeedUpOverlay shownOverlay = attachOverlay(view);
        updateBadge();
        if (shownOverlay != null) shownOverlay.showPill(formatSpeed(speed), speed);
    }

    private void moveHold() {
        if (!lockEnabled) return;

        float dx = (lastX - startX) / density;
        float dy = (lastY - startY) / density;
        if (!lockTargetShown) {
            if (dy > LOCK_ENTER && dy > Math.abs(dx)) {
                lockTargetShown = true;
                if (overlay != null) overlay.showLockTarget();
                updateLock(dy);
            }
        } else if (dy < LOCK_ENTER - LOCK_LEAVE) {
            setLockProgress(0, false);
            lockTargetShown = false;
            if (overlay != null) overlay.hideLockTarget();
        } else {
            updateLock(dy);
        }
    }

    private void updateLock(float dy) {
        float pulled = dy - LOCK_ENTER;
        float progress = Math.max(0, Math.min(1, pulled / lockTravel));
        boolean armed = lockArmed ? pulled > lockTravel - LOCK_DISARM : pulled >= lockTravel;
        setLockProgress(armed ? 1 : progress, armed);
    }

    private void setLockProgress(float progress, boolean armed) {
        if (overlay != null) overlay.setLockProgress(progress, armed);
        if (armed != lockArmed) {
            lockArmed = armed;
            haptic(armed ? confirmHaptic() : HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    private void finishHold(boolean released) {
        Player player = boostedPlayer;
        boolean lock = released && lockTargetShown && lockArmed;
        boolean unlock = released && !lockTargetShown && startedLocked;
        boostedPlayer = null;
        lockTargetShown = false;
        lockArmed = false;
        if (overlay != null) {
            overlay.hidePill();
            overlay.hideLockTarget();
        }

        try {
            if (lock && speed != (lockedPlayer() != null ? speedBeforeLock : previousSpeed)) {
                lock(player);
            } else if (unlock) {
                unlock();
                if (wasPaused) player.pause();
            } else {
                player.setPlaybackSpeed(previousSpeed);
                if (wasPaused) player.pause();
            }
        } catch (Exception ex) {
            Log.e(TAG, "Failed to restore playback speed", ex);
        }
        updateBadge();
    }

    private void lock(Player player) {
        if (lockedPlayer() == null) {
            speedBeforeLock = previousSpeed;
            lockedPlayerRef = new WeakReference<>(player);
            lockedMediaItem = currentMediaItem(player);
            handler.removeCallbacks(checkLockRunnable);
            handler.postDelayed(checkLockRunnable, LOCK_CHECK_MS);
        }
        flash(false, LOCK_FLASH_MS);
    }

    private void unlock() {
        Player player = lockedPlayer();
        if (player == null) return;

        endLock();
        try {
            player.setPlaybackSpeed(speedBeforeLock);
        } catch (Exception ex) {
            Log.e(TAG, "Failed to restore playback speed", ex);
        }
        haptic(confirmHaptic());
        flash(true, UNLOCK_FLASH_MS);
    }

    private void endLock() {
        lockedPlayerRef = new WeakReference<>(null);
        lockedMediaItem = null;
        tapBadgeUntil = 0;
        handler.removeCallbacks(checkLockRunnable);
    }

    private void checkLock() {
        Player player = lockedPlayer();
        if (player == null) {
            updateBadge();
            return;
        }
        if (!isBoosting()) {
            try {
                if (player.getPlaybackState() == Player.STATE_IDLE
                        || player.getPlaybackParameters().speed != speed) {
                    endLock();
                    updateBadge();
                    return;
                }
                if (!Objects.equals(currentMediaItem(player), lockedMediaItem)) {
                    unlock();
                    return;
                }
            } catch (Exception ex) {
                Log.w(TAG, "Failed to check the locked player", ex);
                endLock();
                updateBadge();
                return;
            }
        }
        handler.postDelayed(checkLockRunnable, LOCK_CHECK_MS);
    }

    // The app's R8 may have removed Player methods it never calls itself.
    private static Object currentMediaItem(Player player) {
        try {
            return player.getCurrentMediaItem();
        } catch (Throwable ex) {
            return null;
        }
    }

    private void flash(boolean unlock, long duration) {
        flashIsUnlock = unlock;
        flashUntil = SystemClock.uptimeMillis() + duration;
        handler.postDelayed(updateBadgeRunnable, duration);
        updateBadge();
    }

    private void showBadgeAfterTap() {
        tapBadgeUntil = SystemClock.uptimeMillis() + BADGE_AFTER_TAP_MS;
        handler.postDelayed(updateBadgeRunnable, BADGE_AFTER_TAP_MS);
        updateBadge();
    }

    private void updateBadge() {
        if (overlay == null) return;

        long now = SystemClock.uptimeMillis();
        if (isBoosting()) {
            overlay.setBadge("", true, 0);
        } else if (now < flashUntil && flashIsUnlock) {
            overlay.setBadge(formatSpeed(speedBeforeLock), false, 1);
        } else if (lockedPlayer() != null && (now < flashUntil || now < tapBadgeUntil)) {
            overlay.setBadge(formatSpeed(speed), true, 1);
        } else {
            overlay.setBadge("", true, 0);
        }
    }

    private boolean isOnBadge(float rawX, float rawY) {
        if (overlay == null || !overlay.isAttachedToWindow()) return false;
        int[] location = new int[2];
        overlay.getLocationOnScreen(location);
        return overlay.isOnBadge(rawX - location[0], rawY - location[1]);
    }

    // LONG_PRESS is a weak double pulse on some ROMs (HyperOS), YouTube uses a single strong one.
    private static void vibrate(View view) {
        try {
            Vibrator vibrator = (Vibrator) view.getContext().getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(25, 255));
                return;
            }
        } catch (Exception ex) {
            Log.w(TAG, "Failed to vibrate", ex);
        }
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    @SuppressWarnings("deprecation")
    private void haptic(int constant) {
        View view = overlay != null && overlay.isAttachedToWindow() ? overlay : touchView;
        if (view != null) {
            view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        }
    }

    private static int confirmHaptic() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? HapticFeedbackConstants.CONFIRM
                : HapticFeedbackConstants.VIRTUAL_KEY;
    }

    private Player lockedPlayer() {
        return lockedPlayerRef.get();
    }

    private HoldToSpeedUpOverlay attachOverlay(View view) {
        FrameLayout parent = findFrameLayoutAncestor(view);
        if (parent == null) return null;

        if (overlay == null || overlay.getContext() != view.getContext()) {
            if (overlay != null && overlay.getParent() != null) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            overlay = new HoldToSpeedUpOverlay(view.getContext());
        }
        if (overlay.getParent() != parent) {
            if (overlay.getParent() != null) ((ViewGroup) overlay.getParent()).removeView(overlay);
            parent.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else if (parent.indexOfChild(overlay) != parent.getChildCount() - 1) {
            overlay.bringToFront();
        }
        return overlay;
    }

    private static FrameLayout findFrameLayoutAncestor(View view) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof FrameLayout) return (FrameLayout) parent;
        }
        return null;
    }

    private static String formatSpeed(float speed) {
        return speed == (int) speed ? (int) speed + "x" : speed + "x";
    }
}
