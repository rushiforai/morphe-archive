package app.template.extension.zalo.modernui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.List;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The menu of the floating chat header. It covers the window while open and holds one panel, which grows out of
 * the "more" button like a drop of water: width and height follow two springs that are slightly out of step, and
 * the rows drop in one after the other. Closing runs the same springs back to the button.
 *
 * <p>The panel is made of the button's glass, and the menu's own glass fades in over it as it grows: the panel
 * starts and ends looking exactly like the button it replaces.
 */
public final class HeaderMenu extends FrameLayout {
    /** One entry: a header button of Zalo or of another patch, clicked on the user's behalf. */
    static final class Item {
        final View button;
        final Drawable icon;
        final CharSequence label;
        final boolean redDot;

        Item(View button, Drawable icon, CharSequence label, boolean redDot) {
            this.button = button;
            this.icon = icon;
            this.label = label;
            this.redDot = redDot;
        }
    }

    static final float STIFFNESS = 340f;
    static final float DAMPING_RATIO = 0.58f;
    private static final float CLOSING_ROW_STIFFNESS = 900f;
    private static final float FIRST_ROW_DELAY_S = 0.05f;
    private static final float ROW_DELAY_S = 0.035f;
    /** The part of an overshoot that is shown, so the panel's edge does not swing far past the last row. */
    private static final float OVERSHOOT = 0.6f;
    /** The part of the growth over which the menu's glass takes over from the button's. */
    private static final float GLASS_FADE = 0.4f;
    private static final int ROW_DP = 48;
    private static final int PADDING_DP = 6;
    private static final int RADIUS_DP = 22;
    private static final int MIN_WIDTH_DP = 200;
    private static final int MAX_WIDTH_DP = 300;
    private static final int MIN_SIZE_DP = 34;

    private final LiquidGlassView panel;
    private final LiquidGlassView glass;
    private final LinearLayout rows;
    private final ImageView dots;
    private final View dot;
    private final Rect origin;
    private final Runnable onClosed;
    private final int panelWidth;
    private final int panelHeight;
    private final Spring width = new Spring();
    private final Spring height = new Spring();
    private final Spring[] rowSprings;
    private final Runnable tick = this::tick;
    private boolean open = true;
    private float openFor;
    private long last;
    private Object backCallback;

    /** {@code panel} has the button's glass, {@code glass} the menu's; {@code origin} is the button's place in {@code root}. */
    HeaderMenu(ViewGroup root, LiquidGlassView panel, LiquidGlassView glass, ModernChat.Look look, List<Item> items, Drawable dotsIcon,
            Rect origin, Runnable onClosed) {
        super(root.getContext());
        this.panel = panel;
        this.glass = glass;
        this.origin = origin;
        this.onClosed = onClosed;
        Context context = panel.getContext();
        rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, dp(PADDING_DP), 0, dp(PADDING_DP));
        rowSprings = new Spring[items.size()];
        for (int index = 0; index < rowSprings.length; index++) {
            rowSprings[index] = new Spring();
            rows.addView(row(context, look, items.get(index)),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ROW_DP)));
        }
        rows.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
        int widest = Math.min(dp(MAX_WIDTH_DP), origin.right - (root.getWidth() - origin.right));
        panelWidth = Math.min(widest, Math.max(dp(MIN_WIDTH_DP), rows.getMeasuredWidth()));
        panelHeight = rows.getMeasuredHeight();
        dots = new ImageView(context);
        dots.setImageDrawable(dotsIcon);
        dots.setScaleType(ImageView.ScaleType.CENTER);
        dots.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        // The panel has the shadow and the edge.
        glass.setElevation(0f);
        glass.setLensHairline(false);
        panel.addView(glass, new LayoutParams(panelWidth, panelHeight));
        panel.addView(rows, new LayoutParams(panelWidth, panelHeight, Gravity.TOP | Gravity.RIGHT));
        panel.addView(dots, new LayoutParams(origin.width(), origin.height(), Gravity.TOP | Gravity.RIGHT));
        dot = redDot(context);
        boolean anyDot = false;
        for (Item item : items) anyDot |= item.redDot;
        dot.setVisibility(anyDot ? VISIBLE : GONE);
        panel.addView(dot, FloatingHeader.redDotParams(context));
        addView(panel, new LayoutParams(panelWidth, panelHeight));
        setFocusableInTouchMode(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) setAccessibilityPaneTitle(ModernChatHeader.moreLabel(context));
    }

    void show(ViewGroup root) {
        root.addView(this, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // With the keyboard up, taking the focus would close it; Back then closes the keyboard first.
        if (!keyboardShown(root)) requestFocus();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerBack();
        width.target = 1f;
        height.target = 1f;
        run();
    }

    void close() {
        if (!open) return;
        open = false;
        width.target = 0f;
        height.target = 0f;
        for (Spring row : rowSprings) row.target = 0f;
        clearFocus();
        unregisterBack();
        run();
    }

    /** Removes the menu without an animation. */
    void dismiss() {
        open = false;
        removeCallbacks(tick);
        unregisterBack();
        if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
        onClosed.run();
    }

    // ==================== rows ====================

    private View row(Context context, ModernChat.Look look, Item item) {
        LinearLayout row = new LinearLayout(context) {
            @Override
            public CharSequence getAccessibilityClassName() {
                return Button.class.getName();
            }
        };
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(18), 0, dp(18), 0);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            row.setBackgroundResource(ripple.resourceId);
        }
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(item.icon);
        row.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView label = new TextView(context);
        label.setText(item.label);
        label.setTextColor(look.headerTitle);
        label.setTextSize(16f);
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.leftMargin = dp(14);
        row.addView(label, labelParams);
        if (item.redDot) {
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(8), dp(8));
            dotParams.leftMargin = dp(12);
            row.addView(redDot(context), dotParams);
        }
        row.setOnClickListener(view -> {
            if (!open) return;
            close();
            item.button.performClick();
        });
        return row;
    }

    static View redDot(Context context) {
        View dot = new View(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFFE5342A);
        dot.setBackground(circle);
        return dot;
    }

    // ==================== motion ====================

    private void run() {
        if (!animationsOn(getContext())) {
            width.settle();
            height.settle();
            for (Spring row : rowSprings) {
                row.target = open ? 1f : 0f;
                row.settle();
            }
            place();
            if (!open) dismiss();
            return;
        }
        last = AnimationUtils.currentAnimationTimeMillis();
        removeCallbacks(tick);
        postOnAnimation(tick);
    }

    private void tick() {
        long now = AnimationUtils.currentAnimationTimeMillis();
        float seconds = Math.min(now - last, 40L) / 1000f;
        last = now;
        openFor += seconds;
        width.step(seconds, STIFFNESS * 1.5f, Math.min(1f, DAMPING_RATIO * 1.1f));
        height.step(seconds, STIFFNESS, DAMPING_RATIO);
        boolean rest = width.atRest() && height.atRest();
        for (int index = 0; index < rowSprings.length; index++) {
            Spring row = rowSprings[index];
            if (open && openFor > FIRST_ROW_DELAY_S + index * ROW_DELAY_S) row.target = 1f;
            if (open) row.step(seconds, STIFFNESS * 1.2f, DAMPING_RATIO);
            else row.step(seconds, CLOSING_ROW_STIFFNESS, 1f);
            rest &= row.atRest() && (!open || row.target == 1f);
        }
        if (rest) {
            width.settle();
            height.settle();
            for (Spring row : rowSprings) row.settle();
        }
        place();
        if (!rest) postOnAnimation(tick);
        else if (!open) dismiss();
    }

    static float shown(float progress) {
        return progress > 1f ? 1f + (progress - 1f) * OVERSHOOT : progress;
    }

    /** Lays the panel out directly: a requestLayout per frame would measure the whole window. */
    private void place() {
        int w = Math.max(dp(MIN_SIZE_DP), Math.round(origin.width() + (panelWidth - origin.width()) * shown(width.value)));
        int h = Math.max(dp(MIN_SIZE_DP), Math.round(origin.height() + (panelHeight - origin.height()) * shown(height.value)));
        // Smaller than the button: shrink around the button's centre.
        int insetX = Math.max(0, (origin.width() - w) / 2);
        int insetY = Math.max(0, (origin.height() - h) / 2);
        float radius = Math.min(dp(RADIUS_DP), Math.min(w, h) / 2f);
        panel.setCornerRadius(radius);
        panel.layout(origin.right - insetX - w, origin.top + insetY, origin.right - insetX, origin.top + insetY + h);

        float progress = Math.max(0f, Math.min(1f, height.value));
        glass.setCornerRadius(radius);
        glass.layout(0, 0, w, h);
        glass.setAlpha(Math.min(1f, progress / GLASS_FADE));
        panel.setDynamicBackground(progress < GLASS_FADE);
        dots.setRotation(progress * 90f);
        for (View view : new View[] { dots, dot }) {
            view.setAlpha(Math.max(0f, 1f - progress * 4f));
            view.setTranslationX(insetX);
            view.setTranslationY(-insetY);
        }
        for (int index = 0; index < rowSprings.length; index++) {
            float shown = rowSprings[index].value;
            View row = rows.getChildAt(index);
            row.setAlpha(Math.max(0f, Math.min(1f, shown)));
            row.setTranslationY((1f - shown) * -dp(RADIUS_DP));
            row.setScaleX(0.8f + 0.2f * shown);
            row.setScaleY(0.8f + 0.2f * shown);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        place();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Rotated or resized: the button is somewhere else now.
        if (oldW != 0 && w != oldW) post(this::dismiss);
    }

    public static boolean animationsOn(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) return ValueAnimator.areAnimatorsEnabled();
        return Settings.Global.getFloat(context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f;
    }

    // ==================== closing ====================

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        // While it shrinks back, the chat below is already usable.
        return open && super.dispatchTouchEvent(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) close();
        return true;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (open && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP) close();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private static boolean keyboardShown(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false;
        WindowInsets insets = view.getRootWindowInsets();
        return insets != null && insets.isVisible(WindowInsets.Type.ime());
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.TIRAMISU)
    private void registerBack() {
        OnBackInvokedDispatcher dispatcher = findOnBackInvokedDispatcher();
        if (dispatcher == null) return;
        OnBackInvokedCallback callback = this::close;
        dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
        backCallback = callback;
    }

    private void unregisterBack() {
        if (backCallback == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        OnBackInvokedDispatcher dispatcher = findOnBackInvokedDispatcher();
        if (dispatcher != null) dispatcher.unregisterOnBackInvokedCallback((OnBackInvokedCallback) backCallback);
        backCallback = null;
    }

    private int dp(int value) {
        return ZaloUi.px(getContext(), value);
    }
}
