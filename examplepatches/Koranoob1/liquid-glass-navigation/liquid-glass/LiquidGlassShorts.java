/*
 * Parts of this file are from the ShortsActionButtonsPatch of Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.ui.Dim.dp;

import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.airbnb.lottie.LottieAnimationView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.RenderNextElementsPatch;
import app.morphe.extension.shared.ui.ViewParents;
import app.morphe.extension.shared.ui.ViewTree;
import app.morphe.extension.youtube.patches.components.ShortsFilter;

/**
 * V12.53: finds the action buttons of the Shorts player and places their glass before each frame. The official
 * patch that adds buttons to the player only calls the two methods marked as connections.
 * The circles are drawn by {@link LiquidGlassButtons.ShortsLayer}.
 * <p>
 * No frame is ever requested here: the buttons are found again in frames that are drawn anyway.
 */
public final class LiquidGlassShorts {
    private static final int ACTION_BUTTON_END = dp(48);
    private static final int MAX_ACTION_BUTTON_WIDTH = dp(110);
    private static final int MIN_ACTION_BUTTON_HEIGHT = dp(28);
    private static final int MAX_ACTION_BUTTON_HEIGHT = dp(140);
    /** The action buttons are in the lower part of the Short. */
    private static final float ACTION_BUTTONS_MIN_TOP_FRACTION = 0.25f;
    /** Other views on the right side are fewer. Fewer action buttons than this are only found in the footer. */
    private static final int MIN_ACTION_BUTTONS = 3;
    private static final int MAX_ICON_COLUMN_OFFSET = dp(1);
    /** Element key of the RenderNext view that draws the icon of an action button that can be animated (like). */
    private static final String ANIMATED_ICON_KEY = "reel_action_button.leading_asset_animated_asset";
    private static final long SCAN_INTERVAL_MILLISECONDS = 250;

    private static final int OVERLAY_CONTAINER_ID = ResourceUtils.getIdIdentifier("reel_player_overlay_container");
    private static final int FOOTER_CONTAINER_ID = ResourceUtils.getIdIdentifier("reel_player_footer_container");

    /** The official patch then moves the action buttons closer together. */
    private static final boolean HIDE_LABELS = ShortsFilter.isHideShortsActionButtonLabelsEnabled();

    /** Roots of the Shorts fragments with a listener. */
    private static final Map<View, Boolean> roots = new WeakHashMap<>();
    /** The columns of buttons that the official patch added. */
    private static final Map<View, Boolean> addedColumns = new WeakHashMap<>();

    private LiquidGlassShorts() {}

    /** Connection: the view of a Shorts fragment is created. Called before the official patch adds its listener. */
    public static void onShortsViewCreated(View view) {
        try {
            if (!LiquidGlassButtons.isPatchIncluded() || !(view instanceof ViewGroup root) || roots.containsKey(root)) {
                return;
            }
            roots.put(root, Boolean.TRUE);
            root.addOnAttachStateChangeListener(new Page(root));
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts glass failure", ex);
        }
    }

    /** Connection: the official patch puts its column of buttons on a Short. */
    public static void onButtonsAdded(View column) {
        if (!LiquidGlassButtons.isPatchIncluded() || addedColumns.put(column, Boolean.TRUE) != null) return;
        if (!(column instanceof ViewGroup cells)) return;
        for (int i = 0; i < cells.getChildCount(); i++) {
            // The view count is not a button.
            if (cells.getChildAt(i) instanceof ViewGroup cell && cell.isClickable())
                LiquidGlassButtons.styleShorts(cell, cell.getChildAt(0));
        }
    }

    /** The Shorts of one fragment. The draw listeners are on the observer of the window, so only while attached. */
    private static final class Page implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup root;
        private final Map<ViewGroup, Buttons> shorts = new WeakHashMap<>();
        private final ViewTreeObserver.OnPreDrawListener afterMove = () -> {
            place();
            return true;
        };
        private long lastScan;
        private boolean laidOut, movedLast;

        Page(ViewGroup root) {
            this.root = root;
            if (root.isAttachedToWindow()) onViewAttachedToWindow(root);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            ViewTreeObserver observer = view.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
            laidOut = true;
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            ViewTreeObserver observer = view.getViewTreeObserver();
            observer.removeOnGlobalLayoutListener(this);
            observer.removeOnPreDrawListener(this);
            observer.removeOnPreDrawListener(afterMove);
            movedLast = false;
        }

        @Override
        public void onGlobalLayout() {
            laidOut = true;
        }

        /**
         * Runs before the official listener, which places the added buttons above the icon that the glass can move up.
         */
        @Override
        public boolean onPreDraw() {
            try {
                final long now = SystemClock.uptimeMillis();
                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;
                LiquidGlassButtons.onShortsFrame(scan);
                if (scan) {
                    laidOut = false;
                    lastScan = now;
                    findShorts(root);
                }
                for (Buttons buttons : shorts.values()) buttons.update(scan);
                if (HIDE_LABELS && !movedLast) {
                    // The official listener moves the action buttons, so the glass is placed again after it.
                    // Added in a frame, this one is always the last.
                    movedLast = true;
                    root.getViewTreeObserver().addOnPreDrawListener(afterMove);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Shorts glass failure", ex);
            }
            return true;
        }

        private void place() {
            try {
                for (Buttons buttons : shorts.values()) buttons.place();
            } catch (Exception ex) {
                Logger.printException(() -> "Shorts glass failure", ex);
            }
        }

        private void findShorts(ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getId() == OVERLAY_CONTAINER_ID && child instanceof FrameLayout overlay) {
                    if (!shorts.containsKey(overlay)) shorts.put(overlay, new Buttons(overlay));
                } else if (child instanceof ViewGroup childGroup) {
                    LiquidGlassButtons.notePostRoot(childGroup);
                    findShorts(childGroup);
                }
            }
        }
    }

    /** The action buttons of one Short. */
    private static final class Buttons {
        private final WeakReference<ViewGroup> overlayRef;
        private final LiquidGlassButtons.ShortsLayer layer;
        /** From top to bottom, found by the last scan. The last one is the sound button. */
        private List<WeakReference<View>> buttonRefs = new ArrayList<>();
        /** The app replaces the icon of the like button when it is liked or unliked. */
        private WeakReference<View> topIconRef = new WeakReference<>(null);
        private WeakReference<View> footerRef = new WeakReference<>(null);

        Buttons(ViewGroup overlay) {
            overlayRef = new WeakReference<>(overlay);
            layer = new LiquidGlassButtons.ShortsLayer(overlay);
        }

        void place() {
            ViewGroup overlay = overlayRef.get();
            if (overlay != null && overlay.isAttachedToWindow()) layer.updateGeometry();
        }

        void update(boolean scan) {
            ViewGroup overlay = overlayRef.get();
            if (overlay == null || !overlay.isAttachedToWindow()) return;
            // The official patch also looks for new buttons between scans if it placed any.
            if (scan || (HIDE_LABELS || !addedColumns.isEmpty()) && isChanged(overlay)) {
                final boolean kept = areButtonsKept(overlay);
                View footer = overlay.findViewById(FOOTER_CONTAINER_ID);
                footerRef = new WeakReference<>(footer);
                List<View> found = findActionButtons(overlay, footer);
                final boolean drawn = findDrawnButtons(overlay, footer, found);
                // If none are found, such as while the app animates them, the last ones are kept.
                if (found.isEmpty() && !drawn && kept) {
                    found = new ArrayList<>(buttonRefs.size());
                    for (WeakReference<View> ref : buttonRefs) {
                        View button = ref.get();
                        if (button != null) found.add(button);
                    }
                }
                layer.scan(overlay, found);
                buttonRefs = new ArrayList<>(found.size());
                for (View button : found) buttonRefs.add(new WeakReference<>(button));
                topIconRef = new WeakReference<>(found.isEmpty() ? null : findImage(found.get(0)));
            }
            layer.updateGeometry();
        }

        private boolean isChanged(ViewGroup overlay) {
            if (!areButtonsKept(overlay)) return true;
            if (!buttonRefs.isEmpty()) return false;
            View footer = footerRef.get();
            return footer == null || isOutside(overlay, footer);
        }

        /** If all buttons of the last scan are still in the overlay, with the same icon of the topmost one. */
        private boolean areButtonsKept(ViewGroup overlay) {
            for (int i = 0, count = buttonRefs.size(); i < count; i++) {
                View button = buttonRefs.get(i).get();
                if (button == null || isOutside(overlay, button)) return false;
            }
            if (buttonRefs.isEmpty()) return true;
            View topButton = buttonRefs.get(0).get(), topIcon = topIconRef.get();
            return topIcon != null && topButton != null && (topIcon == topButton || !isOutside(topButton, topIcon));
        }
    }

    // Finding the buttons, the same way as the official patch does it.

    private static List<View> findActionButtons(ViewGroup overlay, View footer) {
        List<View> buttons = new ArrayList<>();
        final int width = overlay.getWidth(), height = overlay.getHeight();
        if (width <= 0 || height <= 0) return buttons;
        collectActionButtons(overlay, 0, 0, width, height, buttons);
        if (buttons.size() < MIN_ACTION_BUTTONS && !isInFooter(footer, buttons)) {
            buttons.clear();
            return buttons;
        }
        buttons.sort(Comparator.comparingDouble(button -> getPositionInOverlay(overlay, button)[1]));
        return buttons;
    }

    private static void collectActionButtons(ViewGroup group, int offsetX, int offsetY,
                                             int overlayWidth, int overlayHeight, List<View> buttons) {
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || addedColumns.containsKey(child)) continue;
            final int left = offsetX + child.getLeft() + Math.round(child.getTranslationX());
            final int top = offsetY + child.getTop() + Math.round(child.getTranslationY());
            if (isActionButton(child, left, top, overlayWidth, overlayHeight)) {
                // Views inside a button are part of it.
                buttons.add(child);
            } else if (child instanceof ViewGroup childGroup) {
                collectActionButtons(childGroup, left - child.getScrollX(), top - child.getScrollY(),
                        overlayWidth, overlayHeight, buttons);
            }
        }
    }

    private static boolean isActionButton(View view, int left, int top, int overlayWidth, int overlayHeight) {
        final int width = view.getWidth(), height = view.getHeight();
        return width > 0 && width <= MAX_ACTION_BUTTON_WIDTH
                && height >= MIN_ACTION_BUTTON_HEIGHT && height <= MAX_ACTION_BUTTON_HEIGHT
                && left + width >= overlayWidth - ACTION_BUTTON_END && left >= overlayWidth / 2
                && top >= overlayHeight * ACTION_BUTTONS_MIN_TOP_FRACTION && top + height <= overlayHeight
                && (view.isClickable() || Utils.isNotEmpty(view.getContentDescription()));
    }

    /**
     * RenderNext only makes views for some of the buttons, depending on the Short, and one view draws the others.
     *
     * @param buttons The buttons with a view of their own. Those that are not in the column of the action buttons
     *                are removed, if any action button is drawn by another view.
     * @return If any action button is drawn by another view.
     */
    private static boolean findDrawnButtons(ViewGroup overlay, View footer, List<View> buttons) {
        Map<View, List<RectF>> icons = new LinkedHashMap<>();
        collectDrawnButtons(overlay, overlay, buttons, icons);
        if (icons.isEmpty()) return false;
        List<View> views = new ArrayList<>(icons.keySet());
        views.sort(Comparator.comparingInt(view -> -icons.get(view).size()));

        // The icons of the action buttons are in one column, which has more icons than other views on the right side.
        List<RectF> allIcons = new ArrayList<>();
        for (View button : buttons) allIcons.add(getIconInOverlay(overlay, findImage(button)));
        for (View view : views) allIcons.addAll(icons.get(view));
        float most = 0;
        int maxCount = 0;
        for (RectF icon : allIcons) {
            int iconCount = 0;
            for (RectF other : allIcons) if (isInColumn(other, icon.centerX())) iconCount++;
            if (iconCount > maxCount) {
                maxCount = iconCount;
                most = icon.centerX();
            }
        }
        final float column = most;
        int count = 0;
        List<View> drawing = new ArrayList<>();
        for (View view : views) {
            int inColumn = 0;
            for (RectF icon : icons.get(view)) if (isInColumn(icon, column)) inColumn++;
            if (inColumn > 0) drawing.add(view);
            count += inColumn;
        }
        if (drawing.isEmpty()) return false;
        buttons.removeIf(button -> !isInColumn(getIconInOverlay(overlay, findImage(button)), column));
        return count + buttons.size() >= MIN_ACTION_BUTTONS || isInFooter(footer, drawing);
    }

    private static boolean isInColumn(RectF icon, float centerX) {
        return Math.abs(icon.centerX() - centerX) <= MAX_ICON_COLUMN_OFFSET;
    }

    private static void collectDrawnButtons(ViewGroup overlay, ViewGroup group, List<View> buttons,
                                            Map<View, List<RectF>> found) {
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            // Views inside a button are part of it.
            if (child.getVisibility() != View.VISIBLE || buttons.contains(child)) continue;
            List<RectF> icons = getDrawnIcons(overlay, child);
            if (!icons.isEmpty()) found.put(child, icons);
            if (child instanceof ViewGroup childGroup) collectDrawnButtons(overlay, childGroup, buttons, found);
        }
    }

    /** Where the RenderNext view draws icons of action buttons itself in the overlay. */
    private static List<RectF> getDrawnIcons(ViewGroup overlay, View view) {
        List<RectF> icons = new ArrayList<>();
        if (view instanceof ImageView && RenderNextElementsPatch.isRenderNextView(view.getParent()))
            icons.add(new RectF(0, 0, view.getWidth(), view.getHeight()));
        for (Object unit : RenderNextElementsPatch.getDrawnUnits(view)) {
            RectF icon = getIconBounds(view, unit);
            if (icon != null && (!RenderNextElementsPatch.isAnimation(unit) || isAnimatedIcon(view))) icons.add(icon);
        }
        if (icons.isEmpty()) return icons;
        float[] position = getPositionInOverlay(overlay, view);
        for (RectF icon : icons) icon.offset(position[0], position[1]);
        icons.removeIf(icon -> icon.isEmpty()
                || icon.left < overlay.getWidth() - MAX_ACTION_BUTTON_WIDTH
                || icon.right > overlay.getWidth()
                || icon.height() > MAX_ACTION_BUTTON_HEIGHT
                || icon.top < overlay.getHeight() * ACTION_BUTTONS_MIN_TOP_FRACTION
                || icon.bottom > overlay.getHeight());
        return icons;
    }

    /** Other animations are not icons, such as the hearts that rise from the like button of some Shorts. */
    private static boolean isAnimatedIcon(View view) {
        String keyPath = RenderNextElementsPatch.getElementKeyPath(view);
        return keyPath != null && keyPath.startsWith(ANIMATED_ICON_KEY);
    }

    // The icon of a button.

    /** The view of the icon, or the view itself if it has none, or its parent if the image is larger than it. */
    static View findIcon(View view) {
        View image = findImage(view);
        // The parent of a like animation that is larger than the icon has the icon's size and place.
        return image != view && image instanceof ImageView && image.getParent() instanceof View parent
                && parent != view && extendsPastParent(image, parent) ? parent : image;
    }

    /** The same, but a like animation is the icon itself. */
    private static View findImage(View view) {
        View image = ViewTree.find(view, v -> v instanceof ImageView || getDrawnIconBounds(v) != null);
        if (image == null) return view;
        return image != view && !(image instanceof LottieAnimationView)
                && image.getParent() instanceof View parent && extendsPastParent(image, parent) ? parent : image;
    }

    private static boolean extendsPastParent(View view, View parent) {
        return view.getLeft() < 0 || view.getTop() < 0
                || view.getRight() > parent.getWidth() || view.getBottom() > parent.getHeight();
    }

    /** Where the icon is in its view: the whole view, unless it is an animation or the view draws more than it. */
    static RectF findIconBounds(View icon) {
        RectF bounds = getDrawnIconBounds(icon);
        if (bounds == null) {
            bounds = new RectF(0, 0, icon.getWidth(), icon.getHeight());
            if (icon instanceof LottieAnimationView) setAnimatedIconBounds(bounds);
        }
        return bounds;
    }

    private static RectF getDrawnIconBounds(View view) {
        for (Object unit : RenderNextElementsPatch.getDrawnUnits(view)) {
            RectF bounds = getIconBounds(view, unit);
            if (bounds != null) return bounds;
        }
        return null;
    }

    private static RectF getIconBounds(View view, Object unit) {
        final boolean isAnimation = RenderNextElementsPatch.isAnimation(unit);
        if ((!isAnimation && !(unit instanceof RenderNextElementsPatch.ImagePaintUnitInterface))
                || !RenderNextElementsPatch.hasBounds(unit)) return null;
        RectF bounds = new RectF(RenderNextElementsPatch.getBounds(view, unit));
        if (isAnimation) setAnimatedIconBounds(bounds);
        return bounds.isEmpty() ? null : bounds;
    }

    /** The app draws an animation twice as large as the icon it replaces and centered on it. */
    private static void setAnimatedIconBounds(RectF animation) {
        animation.inset(animation.width() / 4, animation.height() / 4);
    }

    private static RectF getIconInOverlay(ViewGroup overlay, View icon) {
        float[] position = getPositionInOverlay(overlay, icon);
        RectF bounds = findIconBounds(icon);
        bounds.offset(position[0], position[1]);
        return bounds;
    }

    private static boolean isInFooter(View footer, List<View> buttons) {
        if (footer == null || buttons.isEmpty()) return false;
        for (View button : buttons) if (isOutside(footer, button)) return false;
        return true;
    }

    private static boolean isOutside(View ancestor, View view) {
        return !ViewParents.isInside(ViewParents.parentOf(view), ancestor);
    }

    /** The position of the view in the overlay, as it is drawn now. */
    private static float[] getPositionInOverlay(ViewGroup overlay, View view) {
        float x = 0, y = 0;
        View current = view;
        while (current != null && current != overlay) {
            x += current.getLeft() + current.getTranslationX();
            y += current.getTop() + current.getTranslationY();
            View parent = ViewParents.parentOf(current);
            if (parent != null) {
                x -= parent.getScrollX();
                y -= parent.getScrollY();
            }
            current = parent;
        }
        return new float[]{x, y};
    }
}
