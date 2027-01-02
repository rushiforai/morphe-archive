package dev.abotmaker.ramblerenhancements;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

/** Adds a cancel control beside the native minimize or expand key while dictation is active. */
public final class RamblerCloseButton extends View implements ViewTreeObserver.OnPreDrawListener {
    private final FrameLayout root;
    private final View anchor;
    private final View waveform;
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] rootLocation = new int[2];
    private final int[] anchorLocation = new int[2];
    private final int touchSize;
    private ViewTreeObserver observer;
    private boolean handlesTouch;

    private RamblerCloseButton(FrameLayout root, View anchor, View waveform, Runnable cancel) {
        super(root.getContext());
        this.root = root;
        this.anchor = anchor;
        this.waveform = waveform;
        touchSize = Math.round(44 * getResources().getDisplayMetrics().density);
        icon.setColor(RamblerWidgetThemeHelper.resolveControlColor(anchor));
        icon.setStrokeWidth(2 * getResources().getDisplayMetrics().density);
        icon.setStrokeCap(Paint.Cap.ROUND);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        setBackground(new RippleDrawable(
                ColorStateList.valueOf((icon.getColor() & 0x00FFFFFF) | 0x26000000), null, mask));
        setContentDescription(RamblerText.get(getContext(), R.string.rambler_close_cancel_dictation));
        setFocusable(true);
        setVisibility(INVISIBLE);
        setOnClickListener(view -> {
            clear(root);
            RamblerPauseResumeRuntime.cancelAndDiscard();
            cancel.run();
        });
    }

    public static void update(
            ViewGroup root, View waveform, int anchorId, Enum<?> state, Runnable cancel) {
        if (!(root instanceof FrameLayout frame)) {
            return;
        }
        RamblerPostDictationUndoChip.rememberFallbackHost(frame);
        try {
            if (!RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled() || !canCancel(state)
                    || cancel == null) {
                clear(frame);
                return;
            }
            View anchor = frame.findViewById(anchorId);
            RamblerCloseButton existing = find(frame);
            if (existing != null && existing.anchor == anchor && existing.waveform == waveform) {
                return;
            }
            clear(frame);
            if (anchor != null) {
                RamblerCloseButton button = new RamblerCloseButton(frame, anchor, waveform, cancel);
                frame.addView(button, new FrameLayout.LayoutParams(
                        button.touchSize, button.touchSize, Gravity.TOP | Gravity.LEFT));
            }
        } catch (RuntimeException exception) {
            RamblerLog.w("RamblerCloseButton", "Unable to update cancel dictation button", exception);
        }
    }

    private static boolean canCancel(Enum<?> state) {
        if (state == null) {
            return false;
        }
        return switch (state.name()) {
            case "WAITING", "LISTENING", "PROCESSING", "RETRYING" -> true;
            default -> false;
        };
    }

    public static void clear(ViewGroup root) {
        RamblerCloseButton button = find(root);
        if (button != null) {
            root.removeView(button);
        }
    }

    static Integer getRenderedIconColor(ViewGroup root) {
        RamblerCloseButton button = find(root);
        return button != null ? Integer.valueOf(button.icon.getColor()) : null;
    }

    private static RamblerCloseButton find(ViewGroup root) {
        if (root != null) {
            for (int i = root.getChildCount() - 1; i >= 0; i--) {
                if (root.getChildAt(i) instanceof RamblerCloseButton button) {
                    return button;
                }
            }
        }
        return null;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        observer = getViewTreeObserver();
        observer.addOnPreDrawListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (observer != null && observer.isAlive()) {
            observer.removeOnPreDrawListener(this);
        }
        observer = null;
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onPreDraw() {
        anchor.getLocationInWindow(anchorLocation);
        root.getLocationInWindow(rootLocation);
        int left = anchorLocation[0] - rootLocation[0];
        int top = anchorLocation[1] - rootLocation[1];
        int right = left + anchor.getWidth();
        // Use the physical position so the button sits inward even when a layout mirrors its keys.
        int x = left + right <= root.getWidth() ? right : left - touchSize;
        int y = Math.max(0, Math.min(root.getHeight() - touchSize,
                top + (anchor.getHeight() - touchSize) / 2));
        if (!anchor.isShown() || anchor.getAlpha() <= 0.05f || anchor.getWidth() == 0
                || x < 0 || x + touchSize > root.getWidth()) {
            setVisibility(INVISIBLE);
            return true;
        }
        setX(x);
        setY(y);
        setAlpha(anchor.getAlpha());
        setVisibility(VISIBLE);
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float arm = 5 * getResources().getDisplayMetrics().density;
        canvas.drawLine(centerX - arm, centerY - arm, centerX + arm, centerY + arm, icon);
        canvas.drawLine(centerX + arm, centerY - arm, centerX - arm, centerY + arm, icon);
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return "android.widget.Button";
    }

    public static boolean dispatchTouchEvent(ViewGroup root, MotionEvent event) {
        if (RamblerTinyAsrBar.dispatchTouchEvent(root, event)
                || RamblerPauseButton.dispatchActiveBarTouchEvent(root, event)) {
            return true;
        }
        RamblerCloseButton button = find(root);
        if (button == null) {
            return RamblerPauseButton.dispatchTouchEvent(root, event);
        }
        float x = button.getX() - root.getScrollX();
        float y = button.getY() - root.getScrollY();
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            button.handlesTouch = button.isShown()
                    && event.getX() >= x && event.getX() < x + button.getWidth()
                    && event.getY() >= y && event.getY() < y + button.getHeight();
        }
        if (!button.handlesTouch) {
            return RamblerPauseButton.dispatchTouchEvent(root, event);
        }
        button.handlesTouch = action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL;
        MotionEvent localEvent = MotionEvent.obtain(event);
        try {
            localEvent.offsetLocation(-x, -y);
            button.dispatchTouchEvent(localEvent);
        } finally {
            localEvent.recycle();
        }
        return true;
    }

    static void reserveWaveformSpace(View host, float density, float[] insets) {
        for (View view = host; view != null; view = view.getParent() instanceof View parent ? parent : null) {
            if (view instanceof FrameLayout frame) {
                RamblerCloseButton button = find(frame);
                if (button != null && button.waveform == host && button.isShown()) {
                    button.getLocationInWindow(button.rootLocation);
                    host.getLocationInWindow(button.anchorLocation);
                    int left = button.rootLocation[0] - button.anchorLocation[0];
                    int right = left + button.getWidth();
                    if (right <= 0 || left >= host.getWidth()) {
                        return;
                    }
                    if (left + right <= host.getWidth()) {
                        insets[0] = Math.max(insets[0], right / density);
                    } else {
                        insets[1] = Math.max(insets[1], (host.getWidth() - left) / density);
                    }
                    return;
                }
            }
        }
    }
}
