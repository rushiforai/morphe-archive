package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * Compact inline Pause button positioned directly to the left of Gboard's right-side circular
 * tick button on the Rambler bar as soon as dictation starts ({@code WAITING} or
 * {@code LISTENING}).
 *
 * <p>Matches {@link RamblerCloseButton}'s neutral monochrome header tint and stroke weight. When
 * tapped (or triggered via Spacebar swipe right), stops listening cleanly while capturing the
 * segment transcript in the background, and covers Gboard's header slot with an opaque in-place
 * bar matching the native Rambler bar geometry ({@code ✕}, {@code Paused · MM:SS}, {@code ▶},
 * circular {@code (✓)}).</p>
 */
public final class RamblerPauseButton extends View implements ViewTreeObserver.OnPreDrawListener {
    private static final String BAR_TAG = "rambler_pause_resume_bar";
    static final String PAUSE_PEEK_TAG = "rambler_pause_transcript_peek";
    private static final String WIDGET_SOFT_KEYBOARD_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.companionwidget.widget.WidgetSoftKeyboardView";
    private static final long MINIMIZE_FALLBACK_DELAY_MS = 350L;
    private static final long EXPAND_WIDGET_SUPPRESS_MS = 600L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<ViewGroup> lastAnchorRootRef;
    private static WeakReference<FrameLayout> lastFullHeaderRootRef;
    private static WeakReference<View> lastFullHeaderLeftAnchorRef;
    private static WeakReference<View> lastFullHeaderRightAnchorRef;
    private static WeakReference<View> lastFullHeaderWaveformRef;
    private static WeakReference<View> lastLeftAnchorRef;
    private static WeakReference<View> lastAnchorViewRef;
    private static WeakReference<View> lastWaveformViewRef;
    private static BarGeometry lastGeometry;
    private static BarGeometry lastFullHeaderGeometry;

    private static WeakReference<ViewGroup> activeBarHostRef;
    private static WeakReference<View> activeBarRef;
    private static WeakReference<View> activeFullHeaderLayoutRootRef;
    private static View.OnLayoutChangeListener activeFullHeaderLayoutListener;
    private static WeakReference<View> activeFullHeaderAttachRootRef;
    private static View.OnAttachStateChangeListener activeFullHeaderAttachListener;
    private static TextView activeStatusView;
    private static TextView activePeekView;
    private static boolean activeBarMinimized;
    private static View activeResumeView;
    private static Runnable pendingModeSwitchFallback;
    private static boolean pauseTransitionInProgress;
    private static long expandingToFullHeaderUntilMs;

    private static volatile Class<?> cachedAccessoryClass;
    private static volatile Method cachedMinimizeMethod;
    private static volatile Method cachedExpandMethod;
    static Consumer<Boolean> accessoryModeToggleOverrideForTesting;

    private final FrameLayout root;
    private final View rightAnchor;
    private final View waveform;
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] rootLocation = new int[2];
    private final int[] anchorLocation = new int[2];
    private final int touchSize;
    private ViewTreeObserver observer;
    private boolean handlesTouch;

    private static final class BarGeometry {
        final WeakReference<FrameLayout> hostRef;
        final WeakReference<Context> uiContextRef;
        final boolean minimized;
        final boolean showLeftToggle;
        final int rootLeft;
        final int rootTop;
        final int rootWidth;
        final int rootHeight;
        final int leftBtnLeft;
        final int leftBtnTop;
        final int leftBtnWidth;
        final int leftBtnHeight;
        final CharSequence leftToggleCd;
        final int cancelLeft;
        final int cancelTop;
        final int pauseLeft;
        final int rightBtnLeft;
        final int rightBtnTop;
        final int rightBtnWidth;
        final int rightBtnHeight;
        final int pillHeight;
        final int neutralFg;
        final boolean dark;
        final int pillBg;
        final int circleBg;
        final float density;

        BarGeometry(
                FrameLayout host,
                Context uiContext,
                boolean minimized,
                boolean showLeftToggle,
                int rootLeft,
                int rootTop,
                int rootWidth,
                int rootHeight,
                int leftBtnLeft,
                int leftBtnTop,
                int leftBtnWidth,
                int leftBtnHeight,
                CharSequence leftToggleCd,
                int cancelLeft,
                int cancelTop,
                int pauseLeft,
                int rightBtnLeft,
                int rightBtnTop,
                int rightBtnWidth,
                int rightBtnHeight,
                int pillHeight,
                int neutralFg,
                boolean dark,
                int pillBg,
                int circleBg,
                float density) {
            this.hostRef = new WeakReference<FrameLayout>(host);
            this.uiContextRef = new WeakReference<Context>(uiContext);
            this.minimized = minimized;
            this.showLeftToggle = showLeftToggle;
            this.rootLeft = rootLeft;
            this.rootTop = rootTop;
            this.rootWidth = rootWidth;
            this.rootHeight = rootHeight;
            this.leftBtnLeft = leftBtnLeft;
            this.leftBtnTop = leftBtnTop;
            this.leftBtnWidth = leftBtnWidth;
            this.leftBtnHeight = leftBtnHeight;
            this.leftToggleCd = leftToggleCd;
            this.cancelLeft = cancelLeft;
            this.cancelTop = cancelTop;
            this.pauseLeft = pauseLeft;
            this.rightBtnLeft = rightBtnLeft;
            this.rightBtnTop = rightBtnTop;
            this.rightBtnWidth = rightBtnWidth;
            this.rightBtnHeight = rightBtnHeight;
            this.pillHeight = pillHeight;
            this.neutralFg = neutralFg;
            this.dark = dark;
            this.pillBg = pillBg;
            this.circleBg = circleBg;
            this.density = density;
        }

        BarGeometry withHost(FrameLayout host, Context uiContext) {
            return new BarGeometry(
                    host, uiContext, minimized, showLeftToggle,
                    0, 0, rootWidth, rootHeight,
                    leftBtnLeft, leftBtnTop, leftBtnWidth, leftBtnHeight, leftToggleCd,
                    cancelLeft, cancelTop, pauseLeft,
                    rightBtnLeft, rightBtnTop, rightBtnWidth, rightBtnHeight,
                    pillHeight, neutralFg, dark, pillBg, circleBg, density);
        }
    }

    private RamblerPauseButton(
            FrameLayout root, View leftAnchor, View rightAnchor, View waveform) {
        super(root.getContext());
        this.root = root;
        this.rightAnchor = rightAnchor;
        this.waveform = waveform;
        float d = getResources().getDisplayMetrics().density;
        touchSize = Math.round(44 * d);
        icon.setColor(resolveMatchedIconColor(root, leftAnchor));
        icon.setStrokeWidth(2.0f * d);
        icon.setStrokeCap(Paint.Cap.ROUND);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        setBackground(new RippleDrawable(
                ColorStateList.valueOf((icon.getColor() & 0x00FFFFFF) | 0x26000000), null, mask));
        setContentDescription(RamblerText.get(getContext(), R.string.rambler_pause_btn_cd));
        setFocusable(true);
        setVisibility(INVISIBLE);
        setOnClickListener(view -> {
            Context clickCtx = getContext();
            BarGeometry geom = captureGeometry(root, rightAnchor, waveform, this);
            lastAnchorRootRef = new WeakReference<ViewGroup>(root);
            lastAnchorViewRef = new WeakReference<View>(rightAnchor);
            lastWaveformViewRef = new WeakReference<View>(waveform);
            lastGeometry = geom;
            clear(root);
            boolean paused;
            pauseTransitionInProgress = true;
            try {
                paused = RamblerPauseResumeRuntime.pauseFromLiveSession(clickCtx);
            } finally {
                pauseTransitionInProgress = false;
            }
            if (paused) {
                showPausedBar(clickCtx, geom);
            }
        });
    }

    public static void update(ViewGroup root, View waveform, int rightAnchorId, Enum<?> state) {
        update(root, waveform, 0, rightAnchorId, state);
    }

    public static void update(
            ViewGroup root, View waveform, int leftAnchorId, int rightAnchorId, Enum<?> state) {
        if (!(root instanceof FrameLayout frame)) {
            return;
        }
        try {
            if (!RamblerDynamicConfig.FEATURE_PAUSE_RESUME
                    || !RamblerEnhancementsSettings.readPauseResumeEnabled(frame.getContext())
                    || rightAnchorId == 0) {
                clear(frame);
                return;
            }
            boolean waitingOrListening = isWaitingOrListening(state);
            boolean widgetRoot = isWidgetRoot(frame);
            if (!widgetRoot) {
                lastFullHeaderRootRef = new WeakReference<FrameLayout>(frame);
                View fullLeft = leftAnchorId != 0 ? frame.findViewById(leftAnchorId) : null;
                View fullRight = rightAnchorId != 0 ? frame.findViewById(rightAnchorId) : null;
                if (fullLeft != null) {
                    lastFullHeaderLeftAnchorRef = new WeakReference<View>(fullLeft);
                }
                if (fullRight != null) {
                    lastFullHeaderRightAnchorRef = new WeakReference<View>(fullRight);
                }
                if (waveform != null) {
                    lastFullHeaderWaveformRef = new WeakReference<View>(waveform);
                }
            }
            View leftAnchor = (waitingOrListening && leftAnchorId != 0)
                    ? frame.findViewById(leftAnchorId) : null;
            View rightAnchor = waitingOrListening ? frame.findViewById(rightAnchorId) : null;
            if (waitingOrListening && rightAnchor != null) {
                lastAnchorRootRef = new WeakReference<ViewGroup>(frame);
                lastLeftAnchorRef = new WeakReference<View>(leftAnchor);
                lastAnchorViewRef = new WeakReference<View>(rightAnchor);
                lastWaveformViewRef = new WeakReference<View>(waveform);
            }
            if (!waitingOrListening) {
                clear(frame);
                RamblerPauseResumeRuntime.returnToPausedIfStopped();
                if (!widgetRoot
                        && !pauseTransitionInProgress
                        && RamblerPauseResumeRuntime.isPausedOrPausing()
                        && !isActiveBarAttachedTo(frame)) {
                    mountPausedBarOnFullHeaderImmediately(frame.getContext());
                }
                return;
            }
            RamblerPauseResumeRuntime.State rtState = RamblerPauseResumeRuntime.getState();
            if (rtState == RamblerPauseResumeRuntime.State.PAUSED) {
                // Resuming via Spacebar or mic tap preserves buffered segments.
                RamblerPauseResumeRuntime.prepareResumeForExternalTrigger();
            } else if (rtState == RamblerPauseResumeRuntime.State.RESUMED_LISTENING) {
                dismissPausedBar();
            }
            RamblerPauseButton existing = find(frame);
            if (existing != null && existing.rightAnchor == rightAnchor
                    && existing.waveform == waveform) {
                return;
            }
            clear(frame);
            if (rightAnchor != null) {
                RamblerPauseButton button = new RamblerPauseButton(frame, leftAnchor, rightAnchor, waveform);
                frame.addView(button, new FrameLayout.LayoutParams(
                        button.touchSize, button.touchSize, Gravity.TOP | Gravity.LEFT));
            }
        } catch (RuntimeException exception) {
            RamblerLog.w("RamblerPauseButton", "Unable to update pause dictation button", exception);
        }
    }

    static int resolveMatchedIconColor(FrameLayout root, View leftAnchor) {
        Integer closeColor = RamblerCloseButton.getRenderedIconColor(root);
        if (closeColor != null) {
            return closeColor.intValue();
        }
        if (leftAnchor != null) {
            return RamblerWidgetThemeHelper.resolveControlColor(leftAnchor);
        }
        return RamblerWidgetThemeHelper.resolveHeaderIconColor(root);
    }

    /** Triggered by Spacebar swipe-right gesture while dictation is waiting or listening. */
    static boolean triggerPauseFromGesture(Context context) {
        ViewGroup root = lastAnchorRootRef != null ? lastAnchorRootRef.get() : null;
        View rightAnchor = lastAnchorViewRef != null ? lastAnchorViewRef.get() : null;
        View waveform = lastWaveformViewRef != null ? lastWaveformViewRef.get() : null;
        RamblerPauseButton existing = find(root);
        BarGeometry geom = (root instanceof FrameLayout frame && frame.isAttachedToWindow())
                ? captureGeometry(frame, rightAnchor, waveform, existing)
                : lastGeometry;
        if (geom != null) {
            lastGeometry = geom;
        }
        if (root != null) {
            clear(root);
        }
        boolean paused;
        pauseTransitionInProgress = true;
        try {
            paused = RamblerPauseResumeRuntime.pauseFromLiveSession(context);
        } finally {
            pauseTransitionInProgress = false;
        }
        if (paused) {
            showPausedBar(context, geom);
            return true;
        }
        return false;
    }

    static void reshowPausedBar(long elapsedMs) {
        BarGeometry geom = lastGeometry;
        Context ctx = geom != null ? geom.uiContextRef.get() : null;
        if (ctx != null && geom != null) {
            showPausedBar(ctx, geom);
        }
    }

    private static boolean isWaitingOrListening(Enum<?> state) {
        return state != null && ("WAITING".equals(state.name()) || "LISTENING".equals(state.name()));
    }

    public static void clear(ViewGroup root) {
        RamblerPauseButton button = find(root);
        if (button != null) {
            root.removeView(button);
        }
    }

    private static RamblerPauseButton find(ViewGroup root) {
        if (root != null) {
            for (int i = root.getChildCount() - 1; i >= 0; i--) {
                if (root.getChildAt(i) instanceof RamblerPauseButton button) {
                    return button;
                }
            }
        }
        return null;
    }

    private static RamblerCloseButton findCloseButton(ViewGroup root) {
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
        rightAnchor.getLocationInWindow(anchorLocation);
        root.getLocationInWindow(rootLocation);
        int left = anchorLocation[0] - rootLocation[0];
        int top = anchorLocation[1] - rootLocation[1];
        int right = left + rightAnchor.getWidth();
        // Always place directly to the left of the right-side tick button (or inward if mirrored).
        int x = left + right >= root.getWidth() ? left - touchSize : right;
        int y = Math.max(0, Math.min(root.getHeight() - touchSize,
                top + (rightAnchor.getHeight() - touchSize) / 2));
        if (!rightAnchor.isShown() || rightAnchor.getAlpha() <= 0.05f
                || rightAnchor.getWidth() == 0 || x < 0 || x + touchSize > root.getWidth()) {
            setVisibility(INVISIBLE);
            return true;
        }
        setX(x);
        setY(y);
        setAlpha(rightAnchor.getAlpha());
        setVisibility(VISIBLE);
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        drawPause(canvas, cx, cy, d, icon);
    }

    private static void drawPause(Canvas canvas, float cx, float cy, float d, Paint paint) {
        float halfH = 5.5f * d;
        float offset = 3.0f * d;
        paint.setStrokeWidth(2.0f * d);
        canvas.drawLine(cx - offset, cy - halfH, cx - offset, cy + halfH, paint);
        canvas.drawLine(cx + offset, cy - halfH, cx + offset, cy + halfH, paint);
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return "android.widget.Button";
    }

    static boolean dispatchActiveBarTouchEvent(ViewGroup root, MotionEvent event) {
        if (root == null || event == null
                || activeBarRef == null
                || !(activeBarRef.get() instanceof ViewGroup bar)
                || bar.getParent() != root
                || !bar.isShown()) {
            return false;
        }
        MotionEvent localEvent = MotionEvent.obtain(event);
        try {
            localEvent.offsetLocation(
                    -(bar.getX() - root.getScrollX()),
                    -(bar.getY() - root.getScrollY()));
            bar.dispatchTouchEvent(localEvent);
        } finally {
            localEvent.recycle();
        }
        return true;
    }

    public static boolean dispatchTouchEvent(ViewGroup root, MotionEvent event) {
        if (dispatchActiveBarTouchEvent(root, event)) {
            return true;
        }
        RamblerPauseButton button = find(root);
        if (button == null) {
            return false;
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
            return false;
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
                RamblerPauseButton button = find(frame);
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

    // ---- In-Bar Paused UI matching Gboard's Rambler header ----

    static boolean isWidgetRoot(View view) {
        return view != null && WIDGET_SOFT_KEYBOARD_VIEW_CLASS.equals(view.getClass().getName());
    }

    private static boolean isActiveBarAttachedTo(ViewGroup host) {
        return host != null
                && activeBarHostRef != null
                && activeBarHostRef.get() == host
                && activeBarRef != null
                && activeBarRef.get() != null
                && activeBarRef.get().getParent() == host;
    }

    private static boolean isDescendantOf(View view, ViewGroup root) {
        if (view == null || root == null) {
            return false;
        }
        if (view == root) {
            return true;
        }
        View cur = view;
        while (cur.getParent() instanceof View parent) {
            if (parent == root) {
                return true;
            }
            cur = parent;
        }
        return false;
    }

    /**
     * Called right after {@code WidgetSoftKeyboardView.onLayout} so minimizing the keyboard while
     * paused mounts the compact Paused bar directly on the floating voice pill.
     */
    static void onCollapsedWidgetLayout(View widgetView) {
        if (SystemClock.elapsedRealtime() < expandingToFullHeaderUntilMs) {
            return;
        }
        if (!RamblerPauseResumeRuntime.isPausedOrPausing()
                || !(widgetView instanceof FrameLayout widgetFrame)
                || !widgetFrame.isAttachedToWindow()
                || widgetFrame.getWidth() <= 0
                || widgetFrame.getHeight() <= 0) {
            return;
        }
        if (isActiveBarAttachedTo(widgetFrame)) {
            return;
        }
        BarGeometry widgetGeom = captureCollapsedWidgetGeometry(widgetFrame);
        lastGeometry = widgetGeom;
        showPausedBarOnMain(widgetFrame.getContext(), widgetGeom);
    }

    private static int clampBarHeightPx(int rawHeightPx, float d) {
        int maxH = Math.round(72f * d);
        int fallbackH = Math.round(48f * d);
        if (rawHeightPx <= 0 || rawHeightPx > maxH) {
            return (lastFullHeaderGeometry != null
                    && lastFullHeaderGeometry.rootHeight > 0
                    && lastFullHeaderGeometry.rootHeight <= maxH)
                    ? lastFullHeaderGeometry.rootHeight
                    : fallbackH;
        }
        return Math.max(Math.round(36f * d), rawHeightPx);
    }

    private static BarGeometry captureCollapsedWidgetGeometry(FrameLayout widgetFrame) {
        Context uiCtx = widgetFrame.getContext();
        float d = Math.max(1f, uiCtx.getResources().getDisplayMetrics().density);
        int touchPx = Math.round(44f * d);
        int padL = widgetFrame.getPaddingLeft();
        int padR = widgetFrame.getPaddingRight();
        int padT = widgetFrame.getPaddingTop();
        int padB = widgetFrame.getPaddingBottom();
        int w = Math.max(0, widgetFrame.getWidth() - padL - padR);
        int h = clampBarHeightPx(widgetFrame.getHeight() - padT - padB, d);
        BarGeometry prior = lastFullHeaderGeometry;
        int neutralFg = prior != null ? prior.neutralFg : RamblerWidgetThemeHelper.resolveHeaderIconColor(widgetFrame);
        boolean dark = prior != null ? prior.dark : relativeLuminance(neutralFg) >= 0.45;
        int pillBg = RamblerWidgetThemeHelper.resolveHeaderPillColor(widgetFrame, dark);
        int circleBg = prior != null
                ? prior.circleBg
                : RamblerWidgetThemeHelper.resolveCircleButtonBackgroundColor(widgetFrame, dark);
        boolean showLeftToggle = RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled();

        int btnSize = RamblerWidgetThemeHelper.resolveCircleButtonDiameterPx(widgetFrame, h, d);
        int btnTop = Math.max(0, (h - btnSize) / 2);
        int leftBtnLeft = Math.round(6f * d);
        int rightBtnLeft = Math.max(0, w - btnSize - Math.round(6f * d));
        int cancelLeft = showLeftToggle ? (leftBtnLeft + btnSize) : Math.round(4f * d);
        int cancelTop = Math.max(0, (h - touchPx) / 2);
        int pauseLeft = Math.max(cancelLeft + touchPx / 2, rightBtnLeft - touchPx);
        CharSequence leftCd = prior != null ? prior.leftToggleCd
                : RamblerText.get(uiCtx, R.string.rambler_beh_minimize_btn_title);

        return new BarGeometry(
                widgetFrame, uiCtx, true, showLeftToggle,
                0, 0, w, h,
                leftBtnLeft, btnTop, btnSize, btnSize, leftCd,
                cancelLeft, cancelTop, pauseLeft,
                rightBtnLeft, btnTop, btnSize, btnSize,
                h, neutralFg, dark, pillBg, circleBg, d);
    }

    private static BarGeometry captureGeometry(
            FrameLayout root, View rightAnchor, View waveform, RamblerPauseButton pauseBtn) {
        Context uiCtx = root.getContext();
        float d = Math.max(1f, uiCtx.getResources().getDisplayMetrics().density);
        int touchPx = Math.round(44f * d);
        boolean minimized = isWidgetRoot(root);
        boolean showLeftToggle = RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled();
        int padL = root.getPaddingLeft();
        int padR = root.getPaddingRight();
        int padT = root.getPaddingTop();
        int padB = root.getPaddingBottom();
        int availW = Math.max(0, root.getWidth() - padL - padR);
        int availH = clampBarHeightPx(root.getHeight() - padT - padB, d);
        int[] rootLoc = new int[2];
        int[] anchorLoc = new int[2];
        root.getLocationInWindow(rootLoc);

        int rightBtnWidth = RamblerWidgetThemeHelper.resolveCircleButtonDiameterPx(
                rightAnchor, availH, d);
        int rightBtnHeight = rightBtnWidth;
        int rightBtnLeft = Math.max(0, availW - rightBtnWidth - Math.round(8f * d));
        int rightBtnTop = Math.max(0, (availH - rightBtnHeight) / 2);
        if (rightAnchor != null && rightAnchor.isAttachedToWindow()
                && rightAnchor.getWidth() > 0 && rightAnchor.getHeight() > 0) {
            rightAnchor.getLocationInWindow(anchorLoc);
            int relL = anchorLoc[0] - rootLoc[0] - padL;
            int relT = anchorLoc[1] - rootLoc[1] - padT;
            rightBtnLeft = Math.max(0, Math.min(Math.max(0, availW - rightBtnWidth),
                    relL + (rightAnchor.getWidth() - rightBtnWidth) / 2));
            rightBtnTop = Math.max(0, Math.min(Math.max(0, availH - rightBtnHeight),
                    relT + (rightAnchor.getHeight() - rightBtnHeight) / 2));
        }

        View leftAnchor = null;
        if (!minimized) {
            View fullLeft = lastFullHeaderLeftAnchorRef != null ? lastFullHeaderLeftAnchorRef.get() : null;
            if (fullLeft != null && isDescendantOf(fullLeft, root)) {
                leftAnchor = fullLeft;
            }
        }
        if (leftAnchor == null) {
            View fallbackLeft = lastLeftAnchorRef != null ? lastLeftAnchorRef.get() : null;
            if (fallbackLeft != null && isDescendantOf(fallbackLeft, root)) {
                leftAnchor = fallbackLeft;
            }
        }
        int leftBtnWidth = RamblerWidgetThemeHelper.resolveCircleButtonDiameterPx(
                leftAnchor, availH, d);
        int leftBtnHeight = leftBtnWidth;
        int leftBtnLeft = Math.round(8f * d);
        int leftBtnTop = Math.max(0, (availH - leftBtnHeight) / 2);
        CharSequence leftToggleCd = null;
        if (leftAnchor != null && leftAnchor.isAttachedToWindow()
                && leftAnchor.getWidth() > 0 && leftAnchor.getHeight() > 0) {
            leftAnchor.getLocationInWindow(anchorLoc);
            int relL = anchorLoc[0] - rootLoc[0] - padL;
            int relT = anchorLoc[1] - rootLoc[1] - padT;
            leftBtnLeft = Math.max(0, Math.min(Math.max(0, availW - leftBtnWidth),
                    relL + (leftAnchor.getWidth() - leftBtnWidth) / 2));
            leftBtnTop = Math.max(0, Math.min(Math.max(0, availH - leftBtnHeight),
                    relT + (leftAnchor.getHeight() - leftBtnHeight) / 2));
            leftToggleCd = leftAnchor.getContentDescription();
        }
        if (leftToggleCd == null || leftToggleCd.length() == 0) {
            leftToggleCd = RamblerText.get(uiCtx, R.string.rambler_beh_minimize_btn_title);
        }

        int pauseLeft = (pauseBtn != null && pauseBtn.getWidth() > 0 && pauseBtn.isShown())
                ? Math.max(0, Math.round(pauseBtn.getX()) - padL)
                : Math.max(0, rightBtnLeft - touchPx);

        RamblerCloseButton closeBtn = findCloseButton(root);
        int cancelLeft = (closeBtn != null && closeBtn.getWidth() > 0 && closeBtn.isShown())
                ? Math.max(0, Math.round(closeBtn.getX()) - padL)
                : (showLeftToggle ? (leftBtnLeft + leftBtnWidth) : Math.round(6f * d));
        int cancelTop = Math.max(0, (availH - touchPx) / 2);

        int pillHeight = availH;
        if (waveform != null && waveform.getHeight() > 0) {
            pillHeight = Math.min(availH, waveform.getHeight());
        }

        int neutralFg = resolveMatchedIconColor(root, leftAnchor);
        boolean dark = relativeLuminance(neutralFg) >= 0.45;
        int pillBg = RamblerWidgetThemeHelper.resolveHeaderPillColor(root, dark);
        int circleBg = RamblerWidgetThemeHelper.resolveCircleButtonBackgroundColor(
                leftAnchor != null ? leftAnchor : rightAnchor, dark);

        BarGeometry geom = new BarGeometry(
                root, uiCtx, minimized, showLeftToggle,
                0, 0, availW, availH,
                leftBtnLeft, leftBtnTop, leftBtnWidth, leftBtnHeight, leftToggleCd,
                cancelLeft, cancelTop, pauseLeft,
                rightBtnLeft, rightBtnTop, rightBtnWidth, rightBtnHeight,
                pillHeight, neutralFg, dark, pillBg, circleBg, d);
        if (!minimized && availW > 0 && root.isShown()) {
            lastFullHeaderRootRef = new WeakReference<FrameLayout>(root);
            lastFullHeaderGeometry = geom;
        }
        return geom;
    }

    private static void showPausedBar(Context context, BarGeometry geom) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showPausedBarOnMain(context, geom);
        } else {
            MAIN.post(() -> showPausedBarOnMain(context, geom));
        }
    }

    private static void showPausedBarOnMain(Context context, BarGeometry geom) {
        dismissPausedBarUiOnly();

        final boolean minimized = geom != null && geom.minimized;
        FrameLayout host = (geom != null && geom.hostRef.get() != null
                && geom.hostRef.get().isAttachedToWindow())
                ? geom.hostRef.get()
                : null;
        if (host == null && !minimized) {
            FrameLayout fullRoot = lastFullHeaderRootRef != null ? lastFullHeaderRootRef.get() : null;
            if (fullRoot != null && fullRoot.isAttachedToWindow()) {
                host = fullRoot;
            }
        }
        if (host == null) {
            RamblerLog.w("RamblerPauseButton", "Unable to show paused bar: no attached overlay host");
            return;
        }

        View stale = host.findViewWithTag(BAR_TAG);
        if (stale != null) {
            host.removeView(stale);
        }
        RamblerCloseButton.clear(host);

        final Context uiCtx = host.getContext() != null ? host.getContext() : context;
        final float d = geom != null ? geom.density : Math.max(1f, uiCtx.getResources().getDisplayMetrics().density);
        final int padL = host.getPaddingLeft();
        final int padR = host.getPaddingRight();
        final int padT = host.getPaddingTop();
        final int padB = host.getPaddingBottom();
        // Always mount directly inside the keyboard header host with explicit pixel bounds.
        final int barW = (geom != null && geom.rootWidth > 0)
                ? geom.rootWidth
                : Math.max(0, host.getWidth() - padL - padR);
        final int barH = clampBarHeightPx(
                (geom != null && geom.rootHeight > 0)
                        ? geom.rootHeight
                        : Math.max(0, host.getHeight() - padT - padB),
                d);
        final int effectiveH = barH;
        final int neutralFg = geom != null ? geom.neutralFg : 0xFFE3E3E3;
        final boolean dark = geom != null ? geom.dark : true;
        final int pillBg = geom != null ? geom.pillBg : (dark ? 0xFF121212 : 0xFFF2F4F8);
        final int circleBg = geom != null ? geom.circleBg : (dark ? 0xFF4E5256 : 0xFFD7DCE4);
        final int ripple = (neutralFg & 0x00FFFFFF) | 0x26000000;
        final int touchPx = Math.round(44f * d);
        final boolean showLeftToggle = geom != null
                ? geom.showLeftToggle
                : RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled();

        // Keep outer wrapper transparent so no mismatched rectangle peeks past the rounded pill.
        FrameLayout bar = new FrameLayout(uiCtx);
        bar.setTag(BAR_TAG);
        bar.setClickable(true);
        bar.setFocusable(false);
        bar.setElevation(8f * d);

        // Full-bleed flat pill matching Gboard's normal header bar color (no tint shift or stroke).
        int pillH = (geom != null && geom.pillHeight > 0 && geom.pillHeight <= barH)
                ? geom.pillHeight
                : barH;
        View pillView = new View(uiCtx);
        GradientDrawable pillDrawable = new GradientDrawable();
        pillDrawable.setShape(GradientDrawable.RECTANGLE);
        pillDrawable.setCornerRadius(pillH * 0.5f);
        pillDrawable.setColor(pillBg);
        pillView.setBackground(pillDrawable);
        bar.addView(pillView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Optional far-left circular Minimize (⌄⌄) / Expand (⌃⌃) button.
        int leftToggleRight = 0;
        if (showLeftToggle) {
            int leftW = geom != null ? geom.leftBtnWidth : Math.round(36f * d);
            int leftH = geom != null ? geom.leftBtnHeight : Math.round(36f * d);
            int leftX = geom != null ? geom.leftBtnLeft : Math.round(8f * d);
            int leftY = geom != null ? geom.leftBtnTop : Math.max(0, (effectiveH - leftH) / 2);
            leftToggleRight = leftX + leftW;
            View modeBtn = new GlyphButtonView(
                    uiCtx,
                    minimized ? GlyphButtonView.GLYPH_EXPAND : GlyphButtonView.GLYPH_MINIMIZE,
                    neutralFg,
                    circleBg,
                    ripple,
                    d);
            modeBtn.setContentDescription(geom != null && geom.leftToggleCd != null
                    ? geom.leftToggleCd
                    : RamblerText.get(uiCtx, R.string.rambler_beh_minimize_btn_title));
            modeBtn.setOnClickListener(v -> {
                RamblerDictationHaptics.playDetentCue(uiCtx);
                if (!minimized) {
                    expandingToFullHeaderUntilMs = 0L;
                    if (geom != null) {
                        lastFullHeaderGeometry = geom;
                    }
                    dismissPausedBarUiOnly();
                    invokeAccessoryModeToggle(true);
                    scheduleMinimizeFallback(uiCtx, geom);
                } else {
                    dismissPausedBarUiOnly();
                    expandingToFullHeaderUntilMs = SystemClock.elapsedRealtime() + EXPAND_WIDGET_SUPPRESS_MS;
                    mountPausedBarOnFullHeaderImmediately(uiCtx);
                    invokeAccessoryModeToggle(false);
                }
            });
            FrameLayout.LayoutParams modeLp = new FrameLayout.LayoutParams(
                    leftW, leftH, Gravity.TOP | Gravity.LEFT);
            modeLp.leftMargin = leftX;
            modeLp.topMargin = leftY;
            bar.addView(modeBtn, modeLp);
        }

        // Left Cancel (✕) aligned with live RamblerCloseButton.
        int cancelLeft = geom != null ? geom.cancelLeft
                : (showLeftToggle ? leftToggleRight : Math.round(6f * d));
        int cancelTop = geom != null ? geom.cancelTop : Math.max(0, (effectiveH - touchPx) / 2);
        View cancelBtn = new GlyphButtonView(uiCtx, GlyphButtonView.GLYPH_CANCEL, neutralFg, 0, ripple, d);
        cancelBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_close_cancel_dictation));
        cancelBtn.setOnClickListener(v -> {
            RamblerDictationHaptics.playCue(uiCtx, RamblerDictationHaptics.Cue.CANCEL);
            RamblerPauseResumeRuntime.cancelAndDiscard();
            dismissPausedBarOnMain();
        });
        FrameLayout.LayoutParams cancelLp = new FrameLayout.LayoutParams(touchPx, touchPx, Gravity.TOP | Gravity.LEFT);
        cancelLp.leftMargin = cancelLeft;
        cancelLp.topMargin = cancelTop;
        bar.addView(cancelBtn, cancelLp);

        // Far-right circular Done (✓) matching Gboard's circular tick button.
        int rightBtnW = geom != null ? geom.rightBtnWidth : Math.round(36f * d);
        int rightBtnH = geom != null ? geom.rightBtnHeight : Math.round(36f * d);
        int rightBtnLeft = geom != null ? geom.rightBtnLeft
                : Math.max(0, barW - rightBtnW - Math.round(8f * d));
        int rightBtnTop = geom != null ? geom.rightBtnTop : Math.max(0, (effectiveH - rightBtnH) / 2);
        View doneBtn = new GlyphButtonView(uiCtx, GlyphButtonView.GLYPH_DONE, neutralFg, circleBg, ripple, d);
        doneBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_pause_done_cd));
        doneBtn.setOnClickListener(v -> {
            RamblerDictationHaptics.playCue(uiCtx, RamblerDictationHaptics.Cue.STOP);
            RamblerPauseResumeRuntime.finishAndCommit(uiCtx);
        });
        FrameLayout.LayoutParams doneLp = new FrameLayout.LayoutParams(rightBtnW, rightBtnH, Gravity.TOP | Gravity.LEFT);
        doneLp.leftMargin = rightBtnLeft;
        doneLp.topMargin = rightBtnTop;
        bar.addView(doneBtn, doneLp);

        // Resume (▶) aligned directly left of Done (exact same X as live ⏸).
        int pauseLeft = geom != null ? geom.pauseLeft : Math.max(0, rightBtnLeft - touchPx);
        View resumeBtn = new GlyphButtonView(uiCtx, GlyphButtonView.GLYPH_PLAY, neutralFg, 0, ripple, d);
        resumeBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_pause_resume_cd));
        resumeBtn.setOnClickListener(v -> RamblerPauseResumeRuntime.resumeLiveSession(uiCtx));
        FrameLayout.LayoutParams resumeLp = new FrameLayout.LayoutParams(touchPx, touchPx, Gravity.TOP | Gravity.LEFT);
        resumeLp.leftMargin = pauseLeft;
        resumeLp.topMargin = Math.max(0, (effectiveH - touchPx) / 2);
        bar.addView(resumeBtn, resumeLp);

        // Centered status label (and optional opt-in captured-text peek) between Cancel and Resume.
        boolean enablePeek = !minimized && RamblerEnhancementsSettings.readPauseTranscriptPeek(uiCtx);
        TextView statusView = new TextView(uiCtx);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        statusView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        statusView.setTextColor((neutralFg & 0x00FFFFFF) | 0xE0000000);
        statusView.setSingleLine(true);
        statusView.setEllipsize(TextUtils.TruncateAt.END);
        statusView.setGravity(Gravity.CENTER);

        FrameLayout.LayoutParams statusLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL);
        statusLp.leftMargin = Math.max(Math.round(52f * d), cancelLeft + touchPx);
        statusLp.rightMargin = Math.max(Math.round(92f * d),
                (barW - pauseLeft) + Math.round(4f * d));

        TextView peekView = null;
        if (enablePeek) {
            LinearLayout statusStack = new LinearLayout(uiCtx);
            statusStack.setOrientation(LinearLayout.VERTICAL);
            statusStack.setGravity(Gravity.CENTER);
            statusStack.addView(statusView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            peekView = new TextView(uiCtx);
            peekView.setTag(PAUSE_PEEK_TAG);
            peekView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            peekView.setTextColor((neutralFg & 0x00FFFFFF) | 0xB8000000);
            peekView.setSingleLine(true);
            peekView.setEllipsize(TextUtils.TruncateAt.START);
            peekView.setGravity(Gravity.CENTER);
            peekView.setIncludeFontPadding(false);
            peekView.setVisibility(View.GONE);
            statusStack.addView(peekView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            bar.addView(statusStack, statusLp);
        } else {
            bar.addView(statusView, statusLp);
        }

        activeBarHostRef = new WeakReference<ViewGroup>(host);
        activeBarRef = new WeakReference<View>(bar);
        activeStatusView = statusView;
        activePeekView = peekView;
        activeBarMinimized = minimized;
        activeResumeView = resumeBtn;

        updateBarContent(uiCtx, RamblerPauseResumeRuntime.getState(),
                RamblerPauseResumeRuntime.currentElapsedSpeakingMs(), false);

        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                barW, barH, Gravity.TOP | Gravity.LEFT);
        barLp.leftMargin = 0;
        barLp.topMargin = 0;
        host.addView(bar, barLp);
        bar.bringToFront();
        int exact = View.MeasureSpec.EXACTLY;
        bar.measure(
                View.MeasureSpec.makeMeasureSpec(barW, exact),
                View.MeasureSpec.makeMeasureSpec(barH, exact));
        bar.layout(padL, padT, padL + barW, padT + barH);
        if (!minimized) {
            expandingToFullHeaderUntilMs = 0L;
        }
        RamblerLog.i("RamblerEnhancements", "PauseBar: shown minimized=" + minimized + " size=" + barW + "x" + barH);

        RamblerPauseResumeRuntime.setListener((s, elapsedMs, finishing) -> {
            if (s == RamblerPauseResumeRuntime.State.IDLE
                    || s == RamblerPauseResumeRuntime.State.RESUMED_LISTENING) {
                dismissPausedBarOnMain();
            } else {
                updateBarContent(uiCtx, s, elapsedMs, finishing);
            }
        });
    }

    private static void mountPausedBarOnFullHeaderImmediately(Context uiCtx) {
        cancelPendingModeSwitchFallback();
        clearFullHeaderAttachListener();
        FrameLayout fullRoot = lastFullHeaderRootRef != null ? lastFullHeaderRootRef.get() : null;
        if (fullRoot == null) {
            return;
        }
        if (!fullRoot.isAttachedToWindow()) {
            final Context fallbackCtx = uiCtx;
            View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    if (activeFullHeaderAttachListener != this) {
                        v.removeOnAttachStateChangeListener(this);
                        return;
                    }
                    clearFullHeaderAttachListener();
                    if (!RamblerPauseResumeRuntime.isPausedOrPausing()) {
                        return;
                    }
                    mountPausedBarOnFullHeaderImmediately(
                            v.getContext() != null ? v.getContext() : fallbackCtx);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                }
            };
            activeFullHeaderAttachRootRef = new WeakReference<View>(fullRoot);
            activeFullHeaderAttachListener = attachListener;
            fullRoot.addOnAttachStateChangeListener(attachListener);
            return;
        }
        Context resolvedCtx = fullRoot.getContext() != null ? fullRoot.getContext() : uiCtx;
        View rightAnchor = lastFullHeaderRightAnchorRef != null ? lastFullHeaderRightAnchorRef.get() : null;
        if (rightAnchor != null && !isDescendantOf(rightAnchor, fullRoot)) {
            rightAnchor = null;
        }
        View waveform = lastFullHeaderWaveformRef != null ? lastFullHeaderWaveformRef.get() : null;
        if (waveform != null && !isDescendantOf(waveform, fullRoot)) {
            waveform = null;
        }
        int padW = Math.max(0, fullRoot.getWidth() - fullRoot.getPaddingLeft() - fullRoot.getPaddingRight());
        int padH = Math.max(0, fullRoot.getHeight() - fullRoot.getPaddingTop() - fullRoot.getPaddingBottom());
        boolean wasShown = fullRoot.isShown();
        boolean anchorsAttached = (rightAnchor == null || rightAnchor.isAttachedToWindow());
        BarGeometry geom;
        if (wasShown && anchorsAttached && padW > 0 && padH > 0) {
            geom = captureGeometry(fullRoot, rightAnchor, waveform, null);
        } else if (lastFullHeaderGeometry != null) {
            geom = lastFullHeaderGeometry.withHost(fullRoot, resolvedCtx);
        } else {
            geom = captureGeometry(fullRoot, rightAnchor, waveform, null);
        }
        lastGeometry = geom;
        showPausedBarOnMain(resolvedCtx, geom);

        final int mountedW = geom.rootWidth;
        final int mountedH = geom.rootHeight;
        final float density = geom.density;
        final View finalRightAnchor = rightAnchor;
        final View finalWaveform = waveform;
        View.OnLayoutChangeListener listener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (activeFullHeaderLayoutListener != this) {
                    v.removeOnLayoutChangeListener(this);
                    return;
                }
                if (!RamblerPauseResumeRuntime.isPausedOrPausing()) {
                    clearFullHeaderLayoutListener();
                    return;
                }
                int newPadW = Math.max(0, v.getWidth() - v.getPaddingLeft() - v.getPaddingRight());
                int newPadH = clampBarHeightPx(
                        Math.max(0, v.getHeight() - v.getPaddingTop() - v.getPaddingBottom()), density);
                if (!v.isShown() || newPadW <= 0) {
                    return;
                }
                clearFullHeaderLayoutListener();
                if (mountedW <= 0 || newPadW != mountedW || newPadH != mountedH) {
                    BarGeometry fresh = captureGeometry(fullRoot, finalRightAnchor, finalWaveform, null);
                    lastGeometry = fresh;
                    showPausedBarOnMain(v.getContext() != null ? v.getContext() : resolvedCtx, fresh);
                }
            }
        };
        activeFullHeaderLayoutRootRef = new WeakReference<View>(fullRoot);
        activeFullHeaderLayoutListener = listener;
        fullRoot.addOnLayoutChangeListener(listener);
    }

    private static void clearFullHeaderLayoutListener() {
        View.OnLayoutChangeListener listener = activeFullHeaderLayoutListener;
        View root = activeFullHeaderLayoutRootRef != null ? activeFullHeaderLayoutRootRef.get() : null;
        activeFullHeaderLayoutListener = null;
        activeFullHeaderLayoutRootRef = null;
        if (root != null && listener != null) {
            root.removeOnLayoutChangeListener(listener);
        }
    }

    private static void clearFullHeaderAttachListener() {
        View.OnAttachStateChangeListener listener = activeFullHeaderAttachListener;
        View root = activeFullHeaderAttachRootRef != null ? activeFullHeaderAttachRootRef.get() : null;
        activeFullHeaderAttachListener = null;
        activeFullHeaderAttachRootRef = null;
        if (root != null && listener != null) {
            root.removeOnAttachStateChangeListener(listener);
        }
    }

    private static void scheduleMinimizeFallback(Context uiCtx, BarGeometry geom) {
        cancelPendingModeSwitchFallback();
        Runnable fallback = () -> {
            pendingModeSwitchFallback = null;
            if (!RamblerPauseResumeRuntime.isPausedOrPausing()) {
                return;
            }
            View current = activeBarRef != null ? activeBarRef.get() : null;
            if (current != null && current.isAttachedToWindow()) {
                return;
            }
            if (geom != null) {
                showPausedBarOnMain(uiCtx, geom);
            }
        };
        pendingModeSwitchFallback = fallback;
        MAIN.postDelayed(fallback, MINIMIZE_FALLBACK_DELAY_MS);
    }

    private static void cancelPendingModeSwitchFallback() {
        Runnable pending = pendingModeSwitchFallback;
        pendingModeSwitchFallback = null;
        if (pending != null) {
            MAIN.removeCallbacks(pending);
        }
    }

    /** Whether this Gboard lets us switch between the full keyboard and the small bar. */
    static boolean canToggleKeyboardSize() {
        return RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled()
                && (accessoryModeToggleOverrideForTesting != null
                        || (!RamblerDynamicConfig.ACCESSORY_MODE_CLASS.isEmpty()
                                && !RamblerDynamicConfig.ACCESSORY_MODE_MINIMIZE_METHOD.isEmpty()
                                && !RamblerDynamicConfig.ACCESSORY_MODE_EXPAND_METHOD.isEmpty()));
    }

    static boolean invokeAccessoryModeToggle(boolean minimize) {
        Consumer<Boolean> override = accessoryModeToggleOverrideForTesting;
        if (override != null) {
            override.accept(Boolean.valueOf(minimize));
            return true;
        }
        String className = RamblerDynamicConfig.ACCESSORY_MODE_CLASS;
        String methodName = minimize
                ? RamblerDynamicConfig.ACCESSORY_MODE_MINIMIZE_METHOD
                : RamblerDynamicConfig.ACCESSORY_MODE_EXPAND_METHOD;
        if (className == null || className.isEmpty() || methodName == null || methodName.isEmpty()) {
            return false;
        }
        try {
            Class<?> cls = cachedAccessoryClass;
            if (cls == null || !className.equals(cls.getName())) {
                cls = Class.forName(className, false, RamblerPauseButton.class.getClassLoader());
                cachedAccessoryClass = cls;
                cachedMinimizeMethod = null;
                cachedExpandMethod = null;
            }
            Method method = minimize ? cachedMinimizeMethod : cachedExpandMethod;
            if (method == null || !methodName.equals(method.getName())) {
                method = cls.getMethod(methodName);
                method.setAccessible(true);
                if (minimize) {
                    cachedMinimizeMethod = method;
                } else {
                    cachedExpandMethod = method;
                }
            }
            method.invoke(null);
            return true;
        } catch (Throwable err) {
            RamblerLog.w("RamblerPauseButton", "Unable to toggle keyboard minimize mode", err);
            return false;
        }
    }

    private static void updateBarContent(
            Context ctx, RamblerPauseResumeRuntime.State s, long elapsedMs, boolean finishing) {
        TextView status = activeStatusView;
        TextView peek = activePeekView;
        View resume = activeResumeView;
        if (status == null || resume == null) {
            return;
        }
        String timer = RamblerPauseResumeRuntime.formatDuration(elapsedMs);
        if (finishing) {
            status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            status.setText(RamblerText.get(ctx, R.string.rambler_pause_status_sending));
            if (peek != null) {
                peek.setVisibility(View.GONE);
            }
            resume.setEnabled(false);
            resume.setAlpha(0.45f);
        } else {
            status.setText(RamblerText.format(ctx, R.string.rambler_pause_status_paused, timer));
            if (peek != null && !activeBarMinimized) {
                String peekText = formatPausedPeekText(ctx, RamblerPauseResumeRuntime.currentCapturedText());
                if (peekText.isEmpty()) {
                    peek.setVisibility(View.GONE);
                    status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                } else {
                    peek.setText(peekText);
                    peek.setVisibility(View.VISIBLE);
                    status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                }
            }
            boolean resumePending = RamblerPauseResumeRuntime.isResumePending();
            resume.setEnabled(!resumePending);
            resume.setAlpha(resumePending ? 0.45f : 1.0f);
        }
    }

    /**
     * Formats the paused bar's second line: word count when Live Preview is already showing the
     * transcript, or the tail snippet of captured words when Live Preview is off.
     */
    static String formatPausedPeekText(Context ctx, String captured) {
        if (captured == null || captured.trim().isEmpty()) {
            return "";
        }
        String clean = captured.trim().replaceAll("\\s+", " ");
        if (ctx != null && RamblerEnhancementsSettings.readLivePreviewEnabled(ctx)) {
            int words = RamblerDictationStats.countWords(clean);
            if (words <= 0) {
                return "";
            }
            return RamblerText.quantity(
                    ctx,
                    R.plurals.rambler_stats_word_count,
                    words,
                    RamblerDictationStats.formatCount(words));
        }
        final int maxChars = 44;
        if (clean.length() <= maxChars) {
            return clean;
        }
        String tail = clean.substring(clean.length() - maxChars);
        int firstSpace = tail.indexOf(' ');
        if (firstSpace > 0 && firstSpace < tail.length() - 6) {
            tail = tail.substring(firstSpace + 1);
        }
        return "\u2026" + tail.trim();
    }

    static void dismissPausedBar() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dismissPausedBarOnMain();
        } else {
            MAIN.post(RamblerPauseButton::dismissPausedBarOnMain);
        }
    }

    private static void dismissPausedBarOnMain() {
        expandingToFullHeaderUntilMs = 0L;
        cancelPendingModeSwitchFallback();
        dismissPausedBarUiOnly();
    }

    private static void dismissPausedBarUiOnly() {
        clearFullHeaderLayoutListener();
        clearFullHeaderAttachListener();
        RamblerPauseResumeRuntime.setListener(null);
        ViewGroup host = activeBarHostRef != null ? activeBarHostRef.get() : null;
        View bar = activeBarRef != null ? activeBarRef.get() : null;
        activeBarHostRef = null;
        activeBarRef = null;
        activeStatusView = null;
        activePeekView = null;
        activeBarMinimized = false;
        activeResumeView = null;
        if (host != null && bar != null) {
            try {
                host.removeView(bar);
            } catch (Throwable ignored) {
            }
        }
    }

    private static double relativeLuminance(int color) {
        return 0.2126 * (Color.red(color) / 255.0)
                + 0.7152 * (Color.green(color) / 255.0)
                + 0.0722 * (Color.blue(color) / 255.0);
    }

    /** The buttons of the bars that stand in for Gboard's own. Same icons, same sizes. */
    static final class GlyphButtonView extends View {
        static final int GLYPH_CANCEL = 1;
        static final int GLYPH_PLAY = 2;
        static final int GLYPH_DONE = 3;
        static final int GLYPH_MINIMIZE = 4;
        static final int GLYPH_EXPAND = 5;
        static final int GLYPH_PAUSE = 6;

        private int glyph;
        private final int circleBg;
        private final float d;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        GlyphButtonView(Context ctx, int glyph, int fgColor, int circleBg, int rippleColor, float d) {
            super(ctx);
            this.glyph = glyph;
            this.circleBg = circleBg;
            this.d = d;
            paint.setColor(fgColor);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);

            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask));
            setFocusable(true);
        }

        void setGlyph(int value) {
            if (glyph != value) {
                glyph = value;
                invalidate();
            }
        }

        int getGlyph() {
            return glyph;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            if (circleBg != 0) {
                int savedColor = paint.getColor();
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(circleBg);
                canvas.drawCircle(cx, cy, Math.min(getWidth(), getHeight()) * 0.5f, paint);
                paint.setColor(savedColor);
            }
            if (glyph == GLYPH_CANCEL) {
                float arm = 5.0f * d;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.0f * d);
                canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, paint);
                canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, paint);
            } else if (glyph == GLYPH_PLAY) {
                path.reset();
                float w = 4.8f * d;
                float h = 5.8f * d;
                path.moveTo(cx - w * 0.72f, cy - h);
                path.lineTo(cx + w * 1.05f, cy);
                path.lineTo(cx - w * 0.72f, cy + h);
                path.close();
                paint.setStyle(Paint.Style.FILL_AND_STROKE);
                paint.setStrokeWidth(1.0f * d);
                canvas.drawPath(path, paint);
            } else if (glyph == GLYPH_DONE) {
                path.reset();
                // Measured from Gboard's own icon, and the arrows below too.
                path.moveTo(cx - 6.7f * d, cy + 0.3f * d);
                path.lineTo(cx - 2.45f * d, cy + 4.55f * d);
                path.lineTo(cx + 6.7f * d, cy - 4.6f * d);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.0f * d);
                canvas.drawPath(path, paint);
            } else if (glyph == GLYPH_MINIMIZE || glyph == GLYPH_EXPAND) {
                float down = glyph == GLYPH_MINIMIZE ? d : -d;
                float halfW = 4.6f * d;
                path.reset();
                path.moveTo(cx - halfW, cy - 5.0f * down);
                path.lineTo(cx, cy - 0.4f * down);
                path.lineTo(cx + halfW, cy - 5.0f * down);
                path.moveTo(cx - halfW, cy + 1.0f * down);
                path.lineTo(cx, cy + 5.6f * down);
                path.lineTo(cx + halfW, cy + 1.0f * down);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.0f * d);
                canvas.drawPath(path, paint);
            } else if (glyph == GLYPH_PAUSE) {
                drawPause(canvas, cx, cy, d, paint);
            }
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Button";
        }
    }
}
