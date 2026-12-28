package dev.abotmaker.ramblerenhancements;

import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Short messages while someone is typing.
 *
 * <p>Android 13 and later drops a keyboard's toasts unless it may send notifications, and a freshly
 * patched keyboard may not. The same text is then shown in a bubble above the keys instead.</p>
 */
final class RamblerKeyboardMessage {
    private static final String TAG = "RamblerEnhancements";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long SHORT_MS = 2500L;
    private static final long LONG_MS = 4500L;
    /** Longer texts take two lines and need more time. */
    private static final int SHORT_TEXT = 40;

    private static WeakReference<Toast> lastToast;
    private static PopupWindow bubble;
    private static final Runnable HIDE = RamblerKeyboardMessage::hideBubble;

    private RamblerKeyboardMessage() {
    }

    static void show(Context context, String message) {
        show(context, message, false);
    }

    static void showLong(Context context, String message) {
        show(context, message, true);
    }

    private static void show(Context context, String message, boolean longer) {
        if (context == null || message == null || message.isEmpty()) {
            return;
        }
        Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showOnMain(app, message, longer);
        } else {
            MAIN.post(() -> showOnMain(app, message, longer));
        }
    }

    private static void showOnMain(Context app, String message, boolean askedLonger) {
        boolean longer = askedLonger || message.length() > SHORT_TEXT;
        try {
            hideBubble();
            Toast previous = lastToast == null ? null : lastToast.get();
            if (previous != null) {
                previous.cancel();
            }
            if (!toastsAllowed(app) && showBubble(message, longer)) {
                return;
            }
            Toast toast = Toast.makeText(
                    app, message, longer ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT);
            lastToast = new WeakReference<Toast>(toast);
            toast.show();
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to show a message", err);
        }
    }

    private static boolean toastsAllowed(Context app) {
        NotificationManager manager = app.getSystemService(NotificationManager.class);
        return manager == null || manager.areNotificationsEnabled();
    }

    private static boolean showBubble(String message, boolean longer) {
        View keyboard = RamblerPostDictationUndoChip.resolveKeyboardTopView();
        if (keyboard == null || keyboard.getWidth() <= 0) {
            return false;
        }
        Context context = keyboard.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int side = Math.round(16f * density);
        int vertical = Math.round(10f * density);

        TextView text = new TextView(context);
        text.setText(message);
        text.setTextColor(Color.WHITE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        text.setGravity(Gravity.CENTER);
        text.setPadding(side, vertical, side, vertical);
        text.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xF2303134);
        background.setCornerRadius(20f * density);
        text.setBackground(background);
        text.measure(
                View.MeasureSpec.makeMeasureSpec(
                        keyboard.getWidth() - 2 * side, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));

        int[] at = new int[2];
        keyboard.getLocationInWindow(at);
        PopupWindow popup = new PopupWindow(
                text, text.getMeasuredWidth(), text.getMeasuredHeight(), false);
        popup.setTouchable(false);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
        popup.setClippingEnabled(false);
        popup.setAnimationStyle(android.R.style.Animation_Toast);
        popup.showAtLocation(
                keyboard,
                Gravity.TOP | Gravity.LEFT,
                at[0] + (keyboard.getWidth() - text.getMeasuredWidth()) / 2,
                at[1] - text.getMeasuredHeight() - Math.round(12f * density));
        bubble = popup;
        MAIN.postDelayed(HIDE, longer ? LONG_MS : SHORT_MS);
        return true;
    }

    private static void hideBubble() {
        MAIN.removeCallbacks(HIDE);
        PopupWindow popup = bubble;
        bubble = null;
        try {
            if (popup != null) {
                popup.dismiss();
            }
        } catch (Throwable ignored) {
            // The keyboard window is already gone, and the bubble with it.
        }
    }

    static String bubbleTextForTesting() {
        return bubble == null ? null : ((TextView) bubble.getContentView()).getText().toString();
    }
}
