package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Injects a floating Samsung-style Backspace button in the bottom-right corner of Gboard's
 * Clipboard panel. Supports single tap and hold-to-repeat deletion.
 */
public final class GboardClipboardBackspaceButton {
    static final String BUTTON_TAG = "gboard_patches_clipboard_backspace_btn";
    private static final int BUTTON_SIZE_DP = 52;
    private static final int MARGIN_DP = 16;
    private static final int ICON_PADDING_DP = 14;
    private static final long INITIAL_REPEAT_DELAY_MS = 400L;
    private static final long REPEAT_INTERVAL_MS = 55L;

    private GboardClipboardBackspaceButton() {
    }

    static void sync(View recycler, Context context, boolean enabled) {
        if (recycler == null || context == null) {
            return;
        }
        try {
            FrameLayout host = findOverlayHost(recycler);
            if (host == null) {
                return;
            }
            // Remove any stale button that may have been left on a shared ancestor.
            removeStaleButtonsAbove(host);
            View existing = findDirectChildByTag(host, BUTTON_TAG);
            if (!enabled) {
                if (existing != null) {
                    removeFromParent(existing);
                }
                return;
            }
            boolean dark = isKeyboardDarkTheme(host, context);
            int bgColor = dark ? 0xFF2B2D33 : 0xFFFFFFFF;
            int strokeColor = dark ? 0x24FFFFFF : 0x1A000000;
            int iconColor = dark ? 0xFFF1F3F4 : 0xFF1C1B1F;
            if (existing instanceof BackspaceFab button) {
                updateButtonAppearance(button, bgColor, strokeColor, iconColor);
                button.bindTargetRecycler(recycler);
                button.setVisibility(View.VISIBLE);
                button.bringToFront();
                return;
            }
            if (existing != null) {
                removeFromParent(existing);
            }
            BackspaceFab button = createButton(context, bgColor, strokeColor, iconColor);
            button.bindTargetRecycler(recycler);
            attachButton(host, button);
        } catch (Throwable ignored) {
            // Never disrupt Gboard's stock clipboard layout.
        }
    }

    static boolean shouldKeepVisible(View recycler) {
        return recycler != null && recycler.isAttachedToWindow() && recycler.isShown();
    }

    /**
     * Picks the innermost FrameLayout ancestor inside the Clipboard panel rather than climbing
     * to the shared keyboard-base-area container (which stays visible on QWERTY).
     */
    static FrameLayout findOverlayHost(View recycler) {
        View current = recycler;
        FrameLayout sharedFallback = null;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                if (parent instanceof FrameLayout frame) {
                    if (isSharedKeyboardContainer(frame)) {
                        if (sharedFallback == null) {
                            sharedFallback = frame;
                        }
                        break;
                    }
                    return frame;
                }
                current = parent;
            } else {
                break;
            }
        }
        return sharedFallback;
    }

    static boolean isSharedKeyboardContainer(View view) {
        Object tag = view == null ? null : view.getTag();
        if (!(tag instanceof String s)) {
            return false;
        }
        return s.contains("keyboard-base-area") || s.contains("keyboard-outline");
    }

    private static void removeStaleButtonsAbove(View host) {
        View current = host;
        for (int depth = 0; depth < 6 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                View stale = findDirectChildByTag(parent, BUTTON_TAG);
                if (stale != null) {
                    parent.removeView(stale);
                }
                current = parent;
            } else {
                break;
            }
        }
    }

    private static View findDirectChildByTag(ViewGroup parent, String tag) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (tag.equals(child.getTag())) {
                return child;
            }
        }
        return null;
    }

    private static void removeFromParent(View view) {
        if (view != null && view.getParent() instanceof ViewGroup parent) {
            parent.removeView(view);
        }
    }

    private static BackspaceFab createButton(Context context, int bgColor, int strokeColor, int iconColor) {
        BackspaceFab button = new BackspaceFab(context);
        button.setTag(BUTTON_TAG);
        button.setContentDescription(isRussian(context) ? "Удалить символ" : "Backspace");
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int padPx = dpToPx(context, ICON_PADDING_DP);
        button.setPadding(padPx, padPx, padPx, padPx);
        button.setElevation(dpToPx(context, 2));
        updateButtonAppearance(button, bgColor, strokeColor, iconColor);
        installTouchRepeatHandler(button);
        return button;
    }

    private static void updateButtonAppearance(ImageButton button, int bgColor, int strokeColor, int iconColor) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        circle.setStroke(dpToPx(button.getContext(), 1), strokeColor);
        button.setBackground(circle);
        if (button.getDrawable() instanceof BackspaceIconDrawable icon) {
            icon.setColor(iconColor);
            button.invalidate();
        } else {
            button.setImageDrawable(new BackspaceIconDrawable(iconColor));
        }
    }

    private static void attachButton(FrameLayout host, ImageButton button) {
        Context context = host.getContext();
        int sizePx = dpToPx(context, BUTTON_SIZE_DP);
        int marginPx = dpToPx(context, MARGIN_DP);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                sizePx, sizePx, Gravity.BOTTOM | Gravity.END);
        params.setMargins(0, 0, marginPx, marginPx);
        host.addView(button, params);
        button.bringToFront();
    }

    private static void installTouchRepeatHandler(ImageButton button) {
        Handler handler = new Handler(Looper.getMainLooper());
        final boolean[] pressed = new boolean[1];
        Runnable repeatRunnable = new Runnable() {
            @Override
            public void run() {
                if (!pressed[0] || !button.isAttachedToWindow()) {
                    return;
                }
                dispatchBackspace(button);
                handler.postDelayed(this, REPEAT_INTERVAL_MS);
            }
        };
        button.setOnTouchListener((v, event) -> {
            if (!v.isEnabled() || v.getAlpha() < 0.1f) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed[0] = true;
                    v.setPressed(true);
                    v.animate().cancel();
                    v.animate().scaleX(0.89f).scaleY(0.89f).setDuration(75L).setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f)).start();
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    dispatchBackspace(v);
                    handler.removeCallbacks(repeatRunnable);
                    handler.postDelayed(repeatRunnable, INITIAL_REPEAT_DELAY_MS);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    pressed[0] = false;
                    v.setPressed(false);
                    v.animate().cancel();
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200L).setInterpolator(new PathInterpolator(0.2f, 1.15f, 0.3f, 1f)).start();
                    handler.removeCallbacks(repeatRunnable);
                    return true;
                default:
                    return false;
            }
        });
    }

    static void dispatchBackspace(View view) {
        try {
            InputMethodService service = resolveInputMethodService(view);
            if (service != null) {
                service.sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
            }
        } catch (Throwable ignored) {
            // Never crash IME on dispatch failure.
        }
    }

    private static InputMethodService resolveInputMethodService(View view) {
        Context context = view == null ? null : view.getContext();
        for (int depth = 0; depth < 12 && context != null; depth++) {
            if (context instanceof InputMethodService ims) {
                return ims;
            }
            if (context instanceof ContextWrapper wrapper) {
                context = wrapper.getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static boolean isKeyboardDarkTheme(View host, Context context) {
        View current = host;
        for (int depth = 0; depth < 6 && current != null; depth++) {
            Drawable bg = current.getBackground();
            if (bg instanceof ColorDrawable colorDrawable) {
                int c = colorDrawable.getColor();
                if (Color.alpha(c) > 128) {
                    return Color.luminance(c) < 0.45f;
                }
            }
            if (current.getParent() instanceof View parent) {
                current = parent;
            } else {
                break;
            }
        }
        TextView sample = findSampleTextView(host);
        if (sample != null) {
            int tc = sample.getCurrentTextColor();
            if (Color.alpha(tc) > 128) {
                return Color.luminance(tc) > 0.5f;
            }
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static TextView findSampleTextView(View view) {
        if (view instanceof TextView tv && tv.getVisibility() == View.VISIBLE
                && tv.getText() != null && tv.getText().length() > 0) {
            return tv;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findSampleTextView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isRussian(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().isEmpty()
                ? Locale.getDefault()
                : context.getResources().getConfiguration().getLocales().get(0);
        return locale != null && "ru".equalsIgnoreCase(locale.getLanguage());
    }

    private static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(dp * density));
    }

    /**
     * Self-policing FAB that automatically removes itself the instant the Clipboard RecyclerView
     * is hidden, detached, or replaced by the main QWERTY layout.
     */
    public static float computeHorizontalClampShift(int left, int width, int rootWidth, int marginPx) {
        if (width <= 0 || rootWidth <= 0) {
            return 0f;
        }
        int maxRight = rootWidth - marginPx;
        int overflow = (left + width) - maxRight;
        if (overflow <= 0) {
            return 0f;
        }
        int maxLeftShift = Math.max(0, left - marginPx);
        return -Math.min(overflow, maxLeftShift);
    }

    /**
     * Computes the horizontal translation needed to bring a [preview card + action menu] group
     * inside [marginPx, rootWidth - marginPx] without clipping the leftmost card off the left edge.
     */
    public static float computeGroupHorizontalClampShift(
            int groupMinLeft, int menuRight, int rootWidth, int marginPx) {
        if (rootWidth <= 0) {
            return 0f;
        }
        int maxRight = rootWidth - marginPx;
        int overflow = menuRight - maxRight;
        if (overflow <= 0) {
            return 0f;
        }
        int maxLeftShift = Math.max(0, groupMinLeft - marginPx);
        return -Math.min(overflow, maxLeftShift);
    }

    private static View findVisibleClipboardPopup(View root, View recycler) {
        if (!(root instanceof ViewGroup rootGroup) || recycler == null) {
            return null;
        }
        return scanForPopup(rootGroup, recycler, 0);
    }

    private static View scanForPopup(ViewGroup group, View recycler, int depth) {
        if (depth > 8 || group == recycler || group.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (isPopupContainer(group, recycler)) {
            return group;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup childGroup && childGroup.getVisibility() == View.VISIBLE) {
                if (childGroup == recycler || isAncestorOf(childGroup, recycler)) {
                    View nested = scanForPopup(childGroup, recycler, depth + 1);
                    if (nested != null) {
                        return nested;
                    }
                    continue;
                }
                if (isPopupContainer(childGroup, recycler)) {
                    return childGroup;
                }
                View nested = scanForPopup(childGroup, recycler, depth + 1);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static boolean isPopupContainer(ViewGroup group, View recycler) {
        if (group.getChildCount() == 0 || group.getWidth() <= 0 || group.getHeight() <= 0) {
            return false;
        }
        if (isAncestorOf(group, recycler) || isAncestorOf(recycler, group)) {
            return false;
        }
        if (BUTTON_TAG.equals(group.getTag()) || isSharedKeyboardContainer(group)) {
            return false;
        }
        if (!hasVisibleChildren(group)) {
            return false;
        }
        // Release Gboard obfuscates resource names (0_resource_name_obfuscated) and class names,
        // so detect the clipboard long-press scrim/overlay structurally: a visible sibling/overlay
        // ViewGroup covering >= 70% of the clipboard RecyclerView's area with interactive children.
        int rW = recycler.getWidth();
        int rH = recycler.getHeight();
        if (rW > 0 && rH > 0
                && group.getWidth() >= (int) (rW * 0.70f)
                && group.getHeight() >= (int) (rH * 0.55f)
                && hasClickableMenuDescendant(group, 0)) {
            return true;
        }
        String cls = group.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return cls.contains("popup");
    }

    private static boolean hasClickableMenuDescendant(ViewGroup group, int depth) {
        if (depth > 5) {
            return false;
        }
        int clickableSiblings = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0 || child.getHeight() <= 0) {
                continue;
            }
            if (child.isClickable()) {
                clickableSiblings++;
            }
            if (clickableSiblings >= 3) {
                return true;
            }
            if (child instanceof ViewGroup sub && hasClickableMenuDescendant(sub, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasVisibleChildren(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0 && child.getHeight() > 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAncestorOf(View candidate, View target) {
        View current = target;
        for (int i = 0; i < 16 && current != null; i++) {
            if (current == candidate) {
                return true;
            }
            if (current.getParent() instanceof View parent) {
                current = parent;
            } else {
                break;
            }
        }
        return false;
    }

    /**
     * Finds the narrow Paste/Pin/Edit/Delete action menu AND its companion expanded preview card
     * inside the popup (never touching any fullscreen dismiss scrim with width >= 85% of screen),
     * and shifts both together ONCE so the middle column fits cleanly side-by-side without overlap.
     */
    private static List<WeakReference<View>> findAndClampPopupGroupOnce(
            View popup, int rootWidth, int marginPx) {
        List<WeakReference<View>> shifted = new ArrayList<>();
        if (!(popup instanceof ViewGroup popupGroup) || rootWidth <= 0) {
            return shifted;
        }
        int maxMenuWidth = (int) (rootWidth * 0.65f);
        int maxNonScrimWidth = (int) (rootWidth * 0.85f);
        View menu = findNarrowActionMenu(popupGroup, maxMenuWidth, 0);
        if (menu == null) {
            return shifted;
        }

        // Climb to the highest non-fullscreen ancestor of the action menu strictly below popup.
        View menuBranch = menu;
        while (menuBranch.getParent() instanceof View parent && parent != popupGroup) {
            if (parent.getWidth() > 0 && parent.getWidth() < maxNonScrimWidth) {
                menuBranch = parent;
            } else {
                break;
            }
        }

        // Collect non-fullscreen companion views (the expanded preview card) to shift together.
        List<View> groupViews = new ArrayList<>();
        groupViews.add(menuBranch);

        if (menuBranch.getParent() instanceof ViewGroup branchParent) {
            for (int i = 0; i < branchParent.getChildCount(); i++) {
                View sibling = branchParent.getChildAt(i);
                if (sibling != menuBranch
                        && sibling.getVisibility() == View.VISIBLE
                        && sibling.getWidth() > 0
                        && sibling.getWidth() < maxNonScrimWidth
                        && sibling.getHeight() > 0) {
                    groupViews.add(sibling);
                }
            }
        }

        // Reset any previous translation before measuring true layout coordinates.
        for (View v : groupViews) {
            v.setTranslationX(0f);
        }

        int[] menuLoc = new int[2];
        menuBranch.getLocationOnScreen(menuLoc);
        int menuTop = menuLoc[1];
        int menuBottom = menuTop + menuBranch.getHeight();

        // Fallback: if preview card lives in a sibling fullscreen layer inside popup, locate it.
        if (groupViews.size() == 1) {
            collectCompanionCards(popupGroup, menuBranch, maxNonScrimWidth, menuTop, menuBottom, groupViews, 0);
            for (int i = 1; i < groupViews.size(); i++) {
                groupViews.get(i).setTranslationX(0f);
            }
        }

        int menuRight = menuLoc[0] + menuBranch.getWidth();
        int maxRight = rootWidth - marginPx;
        int overflow = menuRight - maxRight;
        if (overflow <= 0) {
            return shifted;
        }

        int groupMinLeft = menuLoc[0];
        int[] loc = new int[2];
        for (int i = 1; i < groupViews.size(); i++) {
            groupViews.get(i).getLocationOnScreen(loc);
            if (loc[0] < groupMinLeft) {
                groupMinLeft = loc[0];
            }
        }

        float groupShift = computeGroupHorizontalClampShift(groupMinLeft, menuRight, rootWidth, marginPx);
        float extraMenuShift = 0f;
        float remainingOverflow = overflow + groupShift;
        if (remainingOverflow > 0.5f) {
            extraMenuShift = -Math.min(remainingOverflow, Math.max(0, menuLoc[0] + groupShift - marginPx));
        }

        for (View v : groupViews) {
            float applied = (v == menuBranch) ? (groupShift + extraMenuShift) : groupShift;
            if (applied < -0.5f) {
                if (v.getParent() instanceof ViewGroup parentGroup) {
                    parentGroup.setClipChildren(false);
                }
                v.setTranslationX(applied);
                shifted.add(new WeakReference<>(v));
            }
        }
        if (extraMenuShift < -0.5f) {
            menuBranch.bringToFront();
        }
        return shifted;
    }

    private static void collectCompanionCards(
            ViewGroup group,
            View menuBranch,
            int maxNonScrimWidth,
            int menuTop,
            int menuBottom,
            List<View> out,
            int depth) {
        if (depth > 4) {
            return;
        }
        int[] loc = new int[2];
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == menuBranch
                    || child.getVisibility() != View.VISIBLE
                    || child.getWidth() <= 0
                    || child.getHeight() <= 0
                    || isAncestorOf(child, menuBranch)
                    || isAncestorOf(menuBranch, child)) {
                continue;
            }
            if (child.getWidth() < maxNonScrimWidth) {
                child.getLocationOnScreen(loc);
                int cTop = loc[1];
                int cBottom = cTop + child.getHeight();
                if (cTop < menuBottom && cBottom > menuTop) {
                    out.add(child);
                }
            } else if (child instanceof ViewGroup sub) {
                collectCompanionCards(sub, menuBranch, maxNonScrimWidth, menuTop, menuBottom, out, depth + 1);
            }
        }
    }

    private static View findNarrowActionMenu(ViewGroup group, int maxMenuWidth, int depth) {
        if (depth > 5) {
            return null;
        }
        int clickableChildren = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0 && child.getHeight() > 0
                    && child.isClickable()) {
                clickableChildren++;
            }
        }
        if (clickableChildren >= 3 && group.getWidth() > 0 && group.getWidth() <= maxMenuWidth) {
            return group;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup sub && sub.getVisibility() == View.VISIBLE) {
                View found = findNarrowActionMenu(sub, maxMenuWidth, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static final class BackspaceFab extends ImageButton {
        private static volatile Interpolator iosSpringPopup;
        private static volatile Interpolator iosEaseOut;
        private WeakReference<View> targetRecyclerRef = new WeakReference<>(null);
        private WeakReference<View> activePopupRef = new WeakReference<>(null);
        private List<WeakReference<View>> clampedViews = new ArrayList<>();
        private boolean suppressedByPopup;

        private static Interpolator iosSpringPopup() {
            Interpolator cached = iosSpringPopup;
            if (cached == null) {
                cached = new PathInterpolator(0.18f, 1.06f, 0.32f, 1.0f);
                iosSpringPopup = cached;
            }
            return cached;
        }

        private static Interpolator iosEaseOut() {
            Interpolator cached = iosEaseOut;
            if (cached == null) {
                cached = new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f);
                iosEaseOut = cached;
            }
            return cached;
        }

        private static void resetClampedViews(List<WeakReference<View>> refs) {
            if (refs == null || refs.isEmpty()) {
                return;
            }
            for (WeakReference<View> ref : refs) {
                View prev = ref == null ? null : ref.get();
                if (prev != null && prev.getTranslationX() != 0f) {
                    prev.setTranslationX(0f);
                }
            }
            refs.clear();
        }

        private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            View recycler = targetRecyclerRef.get();
            if (!shouldKeepVisible(recycler)) {
                resetClampedViews(clampedViews);
                setVisibility(View.GONE);
                post(() -> removeFromParent(BackspaceFab.this));
                return false;
            }
            View root = getRootView();
            View popup = findVisibleClipboardPopup(root, recycler);
            if (popup != null) {
                if (!suppressedByPopup) {
                    suppressedByPopup = true;
                    setClickable(false);
                    setEnabled(false);
                    animate().cancel();
                    animate().alpha(0f).scaleX(0.84f).scaleY(0.84f)
                            .setDuration(110L).setInterpolator(iosEaseOut()).start();
                }
                if (activePopupRef.get() != popup) {
                    resetClampedViews(clampedViews);
                    activePopupRef = new WeakReference<>(popup);
                    int rootWidth = root != null ? root.getWidth() : 0;
                    clampedViews = findAndClampPopupGroupOnce(popup, rootWidth, dpToPx(getContext(), 8));
                    // Clean GPU fade-in on popup without touching scrim bounds or hitboxes
                    popup.animate().cancel();
                    popup.setAlpha(0f);
                    popup.animate()
                            .alpha(1f)
                            .setDuration(170L)
                            .setInterpolator(iosEaseOut())
                            .start();
                }
            } else if (suppressedByPopup) {
                suppressedByPopup = false;
                resetClampedViews(clampedViews);
                activePopupRef = new WeakReference<>(null);
                setClickable(true);
                setEnabled(true);
                animate().cancel();
                animate().alpha(1f).scaleX(1f).scaleY(1f)
                        .setDuration(190L).setInterpolator(iosSpringPopup()).start();
            }
            return true;
        };

        BackspaceFab(Context context) {
            super(context);
        }

        void bindTargetRecycler(View recycler) {
            targetRecyclerRef = new WeakReference<>(recycler);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
                vto.addOnPreDrawListener(preDrawListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
            }
            super.onDetachedFromWindow();
        }
    }

    /** Crisp Material-style Backspace vector icon drawn directly via Canvas. */
    static final class BackspaceIconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path outline = new Path();

        BackspaceIconDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;
            paint.setStrokeWidth(Math.max(1.8f, s * 0.085f));

            outline.reset();
            outline.moveTo(ox + s * 0.34f, oy + s * 0.22f);
            outline.lineTo(ox + s * 0.86f, oy + s * 0.22f);
            outline.lineTo(ox + s * 0.86f, oy + s * 0.78f);
            outline.lineTo(ox + s * 0.34f, oy + s * 0.78f);
            outline.lineTo(ox + s * 0.12f, oy + s * 0.50f);
            outline.close();
            canvas.drawPath(outline, paint);

            canvas.drawLine(ox + s * 0.48f, oy + s * 0.38f, ox + s * 0.70f, oy + s * 0.62f, paint);
            canvas.drawLine(ox + s * 0.70f, oy + s * 0.38f, ox + s * 0.48f, oy + s * 0.62f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
