package dev.electroundead.gboardvoice;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

public final class VoiceSpacebarRuntime {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long HOLD_DELAY_MS = 260L;

    private static View sActiveSpaceView;
    private static boolean sHoldingVoice = false;
    private static boolean sDispatchingCancel = false;
    private static float sDownX;
    private static float sDownY;
    private static Runnable sHoldRunnable;

    private VoiceSpacebarRuntime() {}

    /** Wired by VoiceSpacebarHookPatch at patch time as fallback to Gboard's internal voice trigger. */
    public static boolean dispatchVoiceImeViaGboard(InputMethodService ims) {
        return false;
    }

    public static void afterSoftKeyBind(View softKeyView) {
        if (softKeyView == null) return;
        Context ctx = softKeyView.getContext();
        VoiceRuntime.seedAppContext(ctx);
        try { dev.electroundead.gboardvoice.yandexdict.GboardYandexDictRuntime.onSoftKeyBound(softKeyView); } catch (Throwable ignored) {}
        String name = resolveViewIdName(softKeyView);
        if (name == null) return;
        if ("key_pos_space".equals(name) || name.contains("space_bar")) {
            sActiveSpaceView = softKeyView;
        }
        if (VoiceSettings.isHideHeaderMic(ctx) &&
                ("key_pos_header_voice".equals(name) || "key_pos_header_power_key".equals(name))) {
            CharSequence desc = softKeyView.getContentDescription();
            if ("key_pos_header_voice".equals(name) ||
                    (desc != null && (desc.toString().toLowerCase().contains("voice")
                            || desc.toString().toLowerCase().contains("РіРѕР»РѕСЃ")))) {
                softKeyView.setVisibility(View.INVISIBLE);
                softKeyView.setEnabled(false);
            }
        }
    }

    public static boolean onHolderTouch(View holder, MotionEvent event) {
        if (holder == null || event == null || sDispatchingCancel) return false;
        Context ctx = holder.getContext();
        VoiceRuntime.seedAppContext(ctx);
        if (!VoiceSettings.isSpacebarVoiceEnabled(ctx) || !VoiceSettings.isInterceptEnabled(ctx)) {
            return false;
        }
        View space = findSpaceView(holder);
        if (space == null || !space.isShown() || space.getWidth() <= 0) return false;

        int[] holderLoc = new int[2];
        int[] spaceLoc = new int[2];
        holder.getLocationOnScreen(holderLoc);
        space.getLocationOnScreen(spaceLoc);
        float localX = event.getRawX() - spaceLoc[0];
        float localY = event.getRawY() - spaceLoc[1];
        boolean inRightHalf = localX >= space.getWidth() * 0.55f && localX <= space.getWidth()
                && localY >= 0 && localY <= space.getHeight();

        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN && inRightHalf) {
            sDownX = event.getRawX();
            sDownY = event.getRawY();
            sHoldingVoice = false;
            cancelHoldTimer();
            sHoldRunnable = () -> {
                sHoldingVoice = true;
                try {
                    sDispatchingCancel = true;
                    long now = android.os.SystemClock.uptimeMillis();
                    MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0);
                    holder.dispatchTouchEvent(cancel);
                    cancel.recycle();
                } catch (Throwable ignored) {
                } finally {
                    sDispatchingCancel = false;
                }
                space.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                VoiceRuntime.startFromSpacebar(ctx);
            };
            MAIN.postDelayed(sHoldRunnable, HOLD_DELAY_MS);
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (!sHoldingVoice && sHoldRunnable != null) {
                float dx = Math.abs(event.getRawX() - sDownX);
                float dy = Math.abs(event.getRawY() - sDownY);
                if (dx > 24f || dy > 24f) {
                    cancelHoldTimer();
                }
            }
            return sHoldingVoice;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            cancelHoldTimer();
            if (sHoldingVoice) {
                sHoldingVoice = false;
                // Push-to-talk: releasing the spacebar always stops and inserts.
                VoiceRuntime.stopFromSpacebar();
                return true;
            }
        }
        return false;
    }

    private static void cancelHoldTimer() {
        if (sHoldRunnable != null) {
            MAIN.removeCallbacks(sHoldRunnable);
            sHoldRunnable = null;
        }
    }

    private static View findSpaceView(View root) {
        if (sActiveSpaceView != null && sActiveSpaceView.isAttachedToWindow()) {
            return sActiveSpaceView;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                String name = resolveViewIdName(c);
                if (name != null && ("key_pos_space".equals(name) || name.contains("space_bar"))) {
                    sActiveSpaceView = c;
                    return c;
                }
                View found = findSpaceView(c);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String resolveViewIdName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return null;
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
