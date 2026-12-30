package com.zboard.extension.rambler;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.RecognizerIntent;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.zboard.extension.runtime.ZBoardKeyboardRuntime;
import com.zboard.extension.theme.ZBoardPrefs;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Native Z Rambler runtime for Z-Board.
 *
 * <p>Hooks into {@code InputView.dispatchTouchEvent} (via {@code ZBoardMotionRuntime}) so
 * holding the spacebar reliably triggers Gboard's live voice typing — bypassing Gboard's
 * custom touch handler which ignores {@code View.OnLongClickListener}.
 */
public final class ZBoardRamblerRuntime {
    private static final String PREF_TOTAL_SESSIONS = "z_rambler_total_sessions";
    private static final String PREF_TODAY_SESSIONS = "z_rambler_today_sessions";
    private static final String PREF_TODAY_KEY = "z_rambler_today_key";
    private static final String PREF_LAST_USED_MS = "z_rambler_last_used_ms";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<View> sMicButtonRef;
    private static WeakReference<View> sPendingInputViewRef;
    private static boolean sHoldArmed;
    private static boolean sHoldTriggered;
    private static boolean sDispatchingSynthetic;
    private static float sDownRawX;
    private static float sDownRawY;
    private static float sTouchSlop = -1f;
    private static float sLastMicRawX = -1f;
    private static float sLastMicRawY = -1f;

    private static final Runnable HOLD_RUNNABLE = () -> {
        if (!sHoldArmed || sHoldTriggered) return;
        sHoldTriggered = true;
        sHoldArmed = false;
        View inputView = sPendingInputViewRef != null ? sPendingInputViewRef.get() : null;
        if (inputView == null || !inputView.isAttachedToWindow()) return;
        try {
            Context ctx = inputView.getContext();
            if (!ZBoardPrefs.isUserUnlocked(ctx)) return;
            ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(ctx);
            if (!cfg.enabled || !cfg.zRamblerEnabled) return;
            inputView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            triggerDictation(ctx, inputView);
        } catch (Throwable ignored) {
        }
    };

    private ZBoardRamblerRuntime() {
    }

    /** Records the active keyboard mic button so spacebar hold can tap it directly. */
    public static void registerMicButton(View micView) {
        if (micView != null) {
            sMicButtonRef = new WeakReference<>(micView);
            if (micView.getWidth() > 0 && micView.getHeight() > 0 && micView.isAttachedToWindow()) {
                rememberMicBounds(micView);
            }
        }
    }

    /** Caches the mic button's last known window center so pause/close still works while strip is hidden. */
    public static void rememberMicBounds(View micView) {
        if (micView == null || micView.getWidth() <= 0 || micView.getHeight() <= 0) return;
        try {
            int[] loc = new int[2];
            micView.getLocationInWindow(loc);
            sLastMicRawX = loc[0] + micView.getWidth() * 0.5f;
            sLastMicRawY = loc[1] + micView.getHeight() * 0.5f;
        } catch (Throwable ignored) {
        }
    }

    /** Called from ZBoardMotionRuntime.onInputViewTouchEvent on every InputView touch event. */
    public static void onInputViewTouch(View inputView, MotionEvent event) {
        if (sDispatchingSynthetic || inputView == null || event == null) return;
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                cancelHold();
                Context ctx = inputView.getContext();
                if (!ZBoardPrefs.isUserUnlocked(ctx)) return;
                ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(ctx);
                if (!cfg.enabled || !cfg.zRamblerEnabled) return;
                float rx = event.getRawX();
                float ry = event.getRawY();
                if (ZBoardKeyboardRuntime.isPointInSpacebar(rx, ry)) {
                    if (sTouchSlop < 0f) {
                        sTouchSlop = Math.max(18f, ViewConfiguration.get(ctx).getScaledTouchSlop() * 1.4f);
                    }
                    sDownRawX = rx;
                    sDownRawY = ry;
                    sPendingInputViewRef = new WeakReference<>(inputView);
                    sHoldArmed = true;
                    sHoldTriggered = false;
                    long delayMs = Math.max(380L, Math.min(550L, ViewConfiguration.getLongPressTimeout()));
                    MAIN.postDelayed(HOLD_RUNNABLE, delayMs);
                }
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (sHoldArmed) {
                    float dx = event.getRawX() - sDownRawX;
                    float dy = event.getRawY() - sDownRawY;
                    if (dx * dx + dy * dy > sTouchSlop * sTouchSlop) {
                        // User is sliding cursor on spacebar — cancel voice hold immediately.
                        cancelHold();
                    }
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                    || action == MotionEvent.ACTION_POINTER_DOWN) {
                cancelHold();
            }
        } catch (Throwable ignored) {
            cancelHold();
        }
    }

    private static void cancelHold() {
        sHoldArmed = false;
        sHoldTriggered = false;
        MAIN.removeCallbacks(HOLD_RUNNABLE);
    }

    /** Backwards-compatible no-op; hold detection is handled in InputView.dispatchTouchEvent. */
    public static void attachSpacebarTrigger(View spacebarView) {
        // Handled globally by onInputViewTouch to avoid Gboard overriding OnLongClickListener.
    }

    /**
     * Triggers real voice dictation by tapping the VISIBLE live microphone key first (never
     * obstructing Android's hit-testing!). Once Gboard starts listening, its hooked
     * {@code RecognizerCallback.onListening()} automatically displays {@link ZBoardRamblerOverlay}
     * synced directly to Gboard's own {@code onSpeechLevelUpdate(int)} stream.
     */
    public static boolean triggerDictation(Context context, View searchRoot) {
        if (context == null) return false;
        if (ZBoardRamblerOverlay.isShowing() && ZBoardRamblerOverlay.isVoiceActive()) {
            // Holding spacebar again stops the active session cleanly without restarting the mic
            boolean stopped = ZBoardRamblerOverlay.stopActiveVoiceSession();
            ZBoardRamblerOverlay.hide();
            if (stopped) {
                return true;
            }
            return tapMicOnly(context, searchRoot, true);
        }
        if (ZBoardRamblerOverlay.isShowing()) {
            ZBoardRamblerOverlay.hide();
        }
        recordDictationSession(context);
        return tapMicOnly(context, searchRoot, false);
    }

    public static boolean tapMicOnly(Context context, View searchRoot) {
        return tapMicOnly(context, searchRoot, false);
    }

    /**
     * Dispatches a synthetic tap on the keyboard's live microphone key (so Gboard's custom
     * touch handler accepts it). When {@code avoidActivityFallback} is true (used by pause/close
     * buttons on the waveform bar), cached window coordinates are tapped even if the strip is
     * currently hidden, and Android's speech recognizer dialog is never launched by accident.
     */
    public static boolean tapMicOnly(Context context, View searchRoot, boolean avoidActivityFallback) {
        if (context == null) return false;

        View mic = ZBoardKeyboardRuntime.getActiveMicView();
        if (mic == null || !mic.isAttachedToWindow() || mic.getVisibility() != View.VISIBLE) {
            mic = sMicButtonRef != null ? sMicButtonRef.get() : null;
        }
        if (mic == null || !mic.isAttachedToWindow() || mic.getVisibility() != View.VISIBLE) {
            mic = findMicButton(searchRoot);
            if (mic != null) {
                sMicButtonRef = new WeakReference<>(mic);
            }
        }

        if (mic != null && mic.isAttachedToWindow()) {
            View target = findSoftKeyOrClickable(mic);
            if (mic.getVisibility() == View.VISIBLE) {
                rememberMicBounds(target != null ? target : mic);
            }
            if (searchRoot != null && dispatchSyntheticTap(searchRoot, target)) {
                return true;
            }
            if (target != null && target.performClick()) {
                return true;
            }
            if (mic.performClick()) {
                return true;
            }
        }

        // Cached coordinate fallback (works even while header strip children are INVISIBLE)
        if (searchRoot != null && sLastMicRawX > 0f && sLastMicRawY > 0f) {
            if (dispatchSyntheticTapAtWindowPoint(searchRoot, sLastMicRawX, sLastMicRawY)) {
                return true;
            }
        }

        if (avoidActivityFallback) {
            return false;
        }

        // Fallback: Android speech recognizer intent
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Z Rambler — Speak now");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Toast.makeText(context, "Z Rambler: tap the mic key to dictate", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static boolean dispatchSyntheticTapAtWindowPoint(View root, float winX, float winY) {
        if (root == null) return false;
        try {
            int[] rootLoc = new int[2];
            root.getLocationInWindow(rootLoc);
            float localX = winX - rootLoc[0];
            float localY = winY - rootLoc[1];
            if (localX < 0 || localY < 0 || localX > root.getWidth() || localY > root.getHeight()) {
                return false;
            }
            long now = SystemClock.uptimeMillis();
            sDispatchingSynthetic = true;
            try {
                MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, localX, localY, 0);
                root.dispatchTouchEvent(cancel);
                cancel.recycle();

                MotionEvent down = MotionEvent.obtain(now + 10, now + 10, MotionEvent.ACTION_DOWN, localX, localY, 0);
                MotionEvent up = MotionEvent.obtain(now + 10, now + 35, MotionEvent.ACTION_UP, localX, localY, 0);
                boolean handled = root.dispatchTouchEvent(down);
                root.dispatchTouchEvent(up);
                down.recycle();
                up.recycle();
                return handled;
            } finally {
                sDispatchingSynthetic = false;
            }
        } catch (Throwable ignored) {
            sDispatchingSynthetic = false;
            return false;
        }
    }

    private static boolean dispatchSyntheticTap(View root, View target) {
        if (root == null || target == null || target.getWidth() <= 0 || target.getHeight() <= 0) {
            return false;
        }
        try {
            int[] rootLoc = new int[2];
            int[] targetLoc = new int[2];
            root.getLocationInWindow(rootLoc);
            target.getLocationInWindow(targetLoc);
            float localX = (targetLoc[0] - rootLoc[0]) + target.getWidth() * 0.5f;
            float localY = (targetLoc[1] - rootLoc[1]) + target.getHeight() * 0.5f;

            long now = SystemClock.uptimeMillis();
            sDispatchingSynthetic = true;
            try {
                // Cancel any active spacebar gesture first so Gboard doesn't insert a space.
                MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, localX, localY, 0);
                root.dispatchTouchEvent(cancel);
                cancel.recycle();

                MotionEvent down = MotionEvent.obtain(now + 10, now + 10, MotionEvent.ACTION_DOWN, localX, localY, 0);
                MotionEvent up = MotionEvent.obtain(now + 10, now + 35, MotionEvent.ACTION_UP, localX, localY, 0);
                boolean handled = root.dispatchTouchEvent(down);
                root.dispatchTouchEvent(up);
                down.recycle();
                up.recycle();
                return handled;
            } finally {
                sDispatchingSynthetic = false;
            }
        } catch (Throwable ignored) {
            sDispatchingSynthetic = false;
            return false;
        }
    }

    private static View findSoftKeyOrClickable(View v) {
        View cur = v;
        for (int depth = 0; depth < 5 && cur != null; depth++) {
            String cls = cur.getClass().getName();
            if (cls.endsWith(".SoftKeyView") || cls.endsWith(".AccessPointsBarItemSoftKeyView")) {
                return cur;
            }
            if (cur.isClickable()) return cur;
            if (cur.getParent() instanceof View p) {
                cur = p;
            } else {
                break;
            }
        }
        return v;
    }

    private static View findMicButton(View root) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        CharSequence cd = root.getContentDescription();
        if (cd != null) {
            String lower = cd.toString().toLowerCase(Locale.ROOT);
            if ((lower.contains("voice") || lower.contains("mic") || lower.contains("dictat"))
                    && !lower.contains("settings") && !lower.contains("stop") && !lower.contains("pause")) {
                return root;
            }
        }
        Object rawTag = root.getTag();
        if (rawTag instanceof String tag) {
            String lower = tag.toLowerCase(Locale.ROOT);
            if (lower.contains("voice-input") || lower.contains("for-voice") || lower.contains("mic")) {
                if (root instanceof ImageView || root.isClickable()) {
                    return root;
                }
            }
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View found = findMicButton(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void recordDictationSession(Context context) {
        try {
            SharedPreferences sp = ZBoardPrefs.prefs(context);
            if (sp == null) return;
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            int total = sp.getInt(PREF_TOTAL_SESSIONS, 0) + 1;
            String prevDay = sp.getString(PREF_TODAY_KEY, "");
            int todayCount = today.equals(prevDay) ? sp.getInt(PREF_TODAY_SESSIONS, 0) + 1 : 1;
            sp.edit()
                    .putInt(PREF_TOTAL_SESSIONS, total)
                    .putInt(PREF_TODAY_SESSIONS, todayCount)
                    .putString(PREF_TODAY_KEY, today)
                    .putLong(PREF_LAST_USED_MS, System.currentTimeMillis())
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static String getStatsSummary(Context context) {
        try {
            SharedPreferences sp = ZBoardPrefs.prefs(context);
            if (sp == null) return "Total: 0  ·  Today: 0";
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            int total = sp.getInt(PREF_TOTAL_SESSIONS, 0);
            String prevDay = sp.getString(PREF_TODAY_KEY, "");
            int todayCount = today.equals(prevDay) ? sp.getInt(PREF_TODAY_SESSIONS, 0) : 0;
            long lastMs = sp.getLong(PREF_LAST_USED_MS, 0L);
            String last = lastMs > 0L
                    ? new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(lastMs))
                    : "Never";
            return "Total: " + total + "  ·  Today: " + todayCount + "  ·  Last: " + last;
        } catch (Throwable ignored) {
            return "Total: 0  ·  Today: 0";
        }
    }

    public static void resetStats(Context context) {
        try {
            SharedPreferences sp = ZBoardPrefs.prefs(context);
            if (sp == null) return;
            sp.edit()
                    .remove(PREF_TOTAL_SESSIONS)
                    .remove(PREF_TODAY_SESSIONS)
                    .remove(PREF_TODAY_KEY)
                    .remove(PREF_LAST_USED_MS)
                    .commit();
        } catch (Throwable ignored) {
        }
    }
}
