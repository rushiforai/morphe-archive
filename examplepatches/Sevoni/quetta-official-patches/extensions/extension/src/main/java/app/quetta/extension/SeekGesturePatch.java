package app.quetta.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * YouTube-style accumulated double-tap seek indicator for Quetta's native players.
 *
 * Every double tap still jumps {@link #STEP_SECONDS} seconds (the player's own seek handler is
 * left untouched), but consecutive double taps in the same direction build a running total:
 * 10 s, 20 s, 30 s, ... The total resets to 10 s when the pause between double taps is longer
 * than {@link #RESET_TIMEOUT_MS} (the same 1000 ms the stock "10" indicator stayed on screen)
 * or when the seek direction changes.
 *
 * Replaces the stock static "10" vector icon (FastSeekWrapperView.a()/b()).
 *
 * The indicator is a translucent rounded pill positioned at the vertical center of the screen,
 * centered in the left quarter for backward seeks and in the right quarter for forward seeks
 * (same spots as YouTube's double-tap seek indicator).
 */
public final class SeekGesturePatch {
    private static final int STEP_SECONDS = 10;
    private static final long RESET_TIMEOUT_MS = 1000L;

    /** Background of the pill: 30% black (#4D000000), translucent so the video stays visible. */
    private static final int OVERLAY_BACKGROUND_COLOR = 0x4D000000;
    /** Horizontal center of the pill as a fraction of the content width. */
    private static final float BACKWARD_CENTER_FRACTION = 0.25f;
    private static final float FORWARD_CENTER_FRACTION = 0.75f;

    private static int sDirection;
    private static int sCount;
    private static long sLastTapMs;

    private static TextView sOverlay;
    private static Handler sHandler;

    private static final Runnable HIDE_OVERLAY = new Runnable() {
        @Override
        public void run() {
            removeOverlay();
        }
    };

    private SeekGesturePatch() {
    }

    /**
     * Called from both native players' onDoubleTap handlers instead of the stock icon call.
     *
     * @param anchor    any view of the player (used to find the activity content view)
     * @param direction -1 for seek backward, +1 for seek forward
     */
    public static void onDoubleTap(View anchor, int direction) {
        if (anchor == null || direction == 0) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (direction == sDirection && now - sLastTapMs <= RESET_TIMEOUT_MS) {
            if (sCount < Integer.MAX_VALUE) {
                sCount++;
            }
        } else {
            sDirection = direction;
            sCount = 1;
        }
        sLastTapMs = now;
        showOverlay(anchor, direction, sCount * STEP_SECONDS);
    }

    /** Clears the accumulated state (not strictly required, the timeout does the same). */
    public static void reset() {
        sDirection = 0;
        sCount = 0;
        sLastTapMs = 0L;
        removeOverlay();
    }

    private static void showOverlay(View anchor, int direction, int seconds) {
        Activity activity = findActivity(anchor.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        View root = activity.findViewById(android.R.id.content);
        if (!(root instanceof ViewGroup)) {
            return;
        }
        ViewGroup content = (ViewGroup) root;

        if (sHandler == null) {
            sHandler = new Handler(Looper.getMainLooper());
        }
        if (sOverlay == null || sOverlay.getParent() != content) {
            removeOverlay();
            sOverlay = createOverlay(activity);
            content.addView(sOverlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        String arrows = direction > 0 ? "\u25B6\u25B6" : "\u25C0\u25C0";
        String sign = direction > 0 ? "+" : "\u2212";
        sOverlay.setText(arrows + " " + sign + seconds + " \u0441");
        positionOverlay(content, direction);
        sOverlay.setVisibility(View.VISIBLE);

        sHandler.removeCallbacks(HIDE_OVERLAY);
        sHandler.postDelayed(HIDE_OVERLAY, RESET_TIMEOUT_MS);
    }

    /**
     * Places the pill at the vertical center of the content: centered at 25% of the width
     * for backward seeks and at 75% for forward seeks.
     */
    private static void positionOverlay(ViewGroup content, int direction) {
        TextView overlay = sOverlay;
        if (overlay == null) {
            return;
        }

        // Measure the wrap_content pill for the current text ("+10 с", "+100 с", ...).
        overlay.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int overlayWidth = overlay.getMeasuredWidth();

        int contentWidth = content.getWidth();
        if (contentWidth <= 0) {
            contentWidth = content.getResources().getDisplayMetrics().widthPixels;
        }

        float fraction = direction > 0 ? FORWARD_CENTER_FRACTION : BACKWARD_CENTER_FRACTION;
        int centerX = Math.round(contentWidth * fraction);
        int maxLeft = Math.max(0, contentWidth - overlayWidth);
        int leftMargin = Math.max(0, Math.min(maxLeft, centerX - overlayWidth / 2));

        ViewGroup.LayoutParams params = overlay.getLayoutParams();
        FrameLayout.LayoutParams layoutParams;
        if (params instanceof FrameLayout.LayoutParams) {
            layoutParams = (FrameLayout.LayoutParams) params;
        } else {
            layoutParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        layoutParams.gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;
        layoutParams.leftMargin = leftMargin;
        layoutParams.rightMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.bottomMargin = 0;
        overlay.setLayoutParams(layoutParams);
    }

    private static TextView createOverlay(Activity activity) {
        TextView view = new TextView(activity);
        view.setTextColor(Color.WHITE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setClickable(false);
        view.setFocusable(false);
        view.setPadding(dp(activity, 18), dp(activity, 8), dp(activity, 18), dp(activity, 8));

        GradientDrawable background = new GradientDrawable();
        background.setColor(OVERLAY_BACKGROUND_COLOR);
        background.setCornerRadius(dp(activity, 20));
        view.setBackground(background);
        view.setElevation(dp(activity, 6));
        return view;
    }

    private static void removeOverlay() {
        if (sHandler != null) {
            sHandler.removeCallbacks(HIDE_OVERLAY);
        }
        TextView overlay = sOverlay;
        sOverlay = null;
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
