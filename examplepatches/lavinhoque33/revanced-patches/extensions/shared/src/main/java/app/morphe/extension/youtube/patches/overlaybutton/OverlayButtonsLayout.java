/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-12-10.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.overlaybutton;

import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.general.ToolbarButtonOrder;
import app.morphe.extension.youtube.patches.player.PlayerPatch;
import app.morphe.extension.youtube.patches.utils.PlayerControlsPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ScrollableOverlayButtonsContainer;

/**
 * Sizes the overlay buttons and the space below them for the selected settings, and arranges the buttons
 * in the saved order.
 * <p>
 * The layouts of the patch are the default ones, so a setting that is left alone changes nothing.
 */
@SuppressWarnings("unused")
public final class OverlayButtonsLayout {

    public enum BottomMargin {
        DEFAULT(2.5f),
        MINIMUM(0.1f),
        WIDER(5.0f);

        final float dip;

        BottomMargin(float dip) {
            this.dip = dip;
        }
    }

    private static final float WIDER_BUTTON_DIP = 56;

    // The timestamps and the chapter title sit closer to the time bar than the app has them, unless the buttons
    // have more space between them.
    private static final float TIMESTAMPS_BOTTOM_PADDING_DIP = 14;
    private static final float CHAPTER_TITLE_BOTTOM_PADDING_DIP = 16;

    // The tag the patch gives the row of buttons of the legacy bottom controls, the other layout has another one.
    private static final String LEGACY_ROW_TAG = "morphe_legacy_overlay";

    private static final String ROW_ID = "revanced_overlay_buttons_scroll_view";
    private static final String BOTTOM_MARGIN_ID = "revanced_overlay_buttons_bottom_margin";
    private static final String TIMESTAMPS_ID = "timestamps_container";
    private static final String CHAPTER_TITLE_ID = "time_bar_chapter_title";

    // The native fullscreen button and the stub it is inflated from, which only the legacy controls resize.
    private static final String FULLSCREEN_BUTTON_ID = "fullscreen_button";
    private static final String FULLSCREEN_BUTTON_STUB_ID = "youtube_controls_fullscreen_button_stub";

    private static WeakReference<ScrollableOverlayButtonsContainer> lastRow = new WeakReference<>(null);
    private static WeakReference<View> lastTop = new WeakReference<>(null);
    private static final String TOP_ROW_TAG = "rvx_top_player_buttons";
    private static WeakReference<TopRow> paired = new WeakReference<>(null);

    /** Called at native button binding, which can precede our bottom inflation callback. */
    public static boolean isModernFullscreenAnchor(View button) {
        int id = ResourceUtils.getIdentifier(ROW_ID, ResourceType.ID, button.getContext());
        if (id == 0) return false;
        if (button.getParent() instanceof ViewGroup host) {
            View row = host.findViewById(id);
            if (row != null) return "morphe_modern_overlay".equals(row.getTag());
        }
        // A stub bound before attachment has no sibling yet. Use the selected control layout,
        // never the tag of a previous player. An omitted overlay patch has no row resource.
        return !PlayerControlsPatch.restoreOldPlayerButtons();
    }

    /** The selected style can force legacy controls, or the host may inflate them independently. */
    public static boolean fixedLayout() {
        View row = lastRow.get();
        return (row != null && LEGACY_ROW_TAG.equals(row.getTag())) || PlayerControlsPatch.restoreOldPlayerButtons();
    }

    public static final class ModernAvailability implements Setting.Availability {
        @Override
        public boolean isAvailable() {
            return !fixedLayout();
        }

        @Override
        public boolean isVisible() {
            return isAvailable();
        }
    }

    @Nullable
    private static ScrollableOverlayButtonsContainer topViewport() {
        View top = lastTop.get();
        View row = top == null ? null : top.findViewWithTag(TOP_ROW_TAG);
        return row != null && row.getParent() instanceof ScrollableOverlayButtonsContainer scroll ? scroll : null;
    }

    /** A zero-width row may never have measured its children. Invalidate the viewport itself. */
    public static void refreshLimits() {
        View bottom = lastRow.get();
        if (bottom != null) bottom.requestLayout();
        View top = topViewport();
        if (top != null) top.requestLayout();
    }

    /** Use the actual host width and button margins, even when drafting moves between rows. */
    public static int previewCapacity(Resources resources, boolean above, List<OverlayButton> buttons) {
        int orientation = resources.getConfiguration().orientation;
        int maximum = ScrollableOverlayButtonsContainer.limit(above, orientation);
        if (maximum == 0 || buttons.isEmpty()) return 0;

        var upper = topViewport();
        var lower = lastRow.get();
        var viewport = above ? upper : lower;
        DisplayMetrics metrics = resources.getDisplayMetrics();
        var capacity = new ScrollableOverlayButtonsContainer.Capacity();
        boolean first = true;
        for (OverlayButton button : buttons) {
            View view = upper == null ? null : findView(upper, button.getViewIdName());
            if (view == null && lower != null) view = findView(lower, button.getViewIdName());
            int slot = view == null ? 0 : ScrollableOverlayButtonsContainer.slotWidth(view);
            if (slot <= 0) slot = defaultSlot(resources, button);
            if (first) {
                int available = viewport == null ? -1 : viewport.availableWidth(orientation, slot);
                int padding = 0;
                if (available < 0) {
                    // With no live host, estimate from the window and native action sizes.
                    available = Math.max(0, metrics.widthPixels - Math.round((above ? 96 : 60) * metrics.density));
                } else {
                    View row = viewport.getChildAt(0);
                    padding = viewport.getPaddingLeft() + viewport.getPaddingRight()
                            + row.getPaddingLeft() + row.getPaddingRight();
                }
                capacity.reset(above, available, maximum, padding);
                first = false;
            }
            if (!capacity.add(slot)) break;
        }
        return capacity.getCount();
    }

    private static int defaultSlot(Resources resources, OverlayButton button) {
        float density = resources.getDisplayMetrics().density;
        if (!button.startsOnTop()) return ScrollableOverlayButtonsContainer.bottomSlot(density);
        int sizeId = ResourceUtils.getDimenIdentifier("controls_overlay_action_button_size");
        int size = sizeId == 0 ? Math.round(48 * density) : resources.getDimensionPixelSize(sizeId);
        return switch (button) {
            case RELOAD, SB_CREATE, SB_VOTE -> size + Math.round(4 * density);
            default -> size;
        };
    }

    public static void initializeTop(View view) {
        try {
            unpair();
            lastTop = new WeakReference<>(view);
            scheduleRefresh(view);
        } catch (Exception ex) {
            Logger.printException(() -> "initializeTop failure", ex);
        }
    }

    // Only the latest inflation may run a posted arrangement. Wait for all button hooks to finish.
    private static void scheduleRefresh(View host) {
        var top = lastTop;
        var bottom = lastRow;
        host.post(() -> {
            if (lastTop == top && lastRow == bottom) refreshButtonOrder();
        });
    }

    private static void unpair() {
        TopRow previous = paired.get();
        if (previous == null) return;
        paired.clear();
        previous.restore();
    }

    private OverlayButtonsLayout() {
    }

    /**
     * Injection point.
     */
    public static void initializeButton(View controlsView) {
        try {
            applyLayout(controlsView);
        } catch (Exception ex) {
            Logger.printException(() -> "initializeButton failure", ex);
        }
    }

    /**
     * Injection point.
     */
    public static void setVisibilityNegatedImmediate() {
    }

    /**
     * Injection point.
     */
    public static void setVisibilityImmediate(boolean visible) {
    }

    /**
     * Injection point.
     */
    public static void setVisibility(boolean visible, boolean animated) {
    }

    /**
     * Arranges the buttons of the bottom controls that are showing, after the saved order changed.
     * The controls that are inflated later are arranged when they are inflated.
     */
    public static void refreshButtonOrder() {
        try {
            // Wait for the paired bottom layout: its tag is authoritative even if the top
            // inflation callback ran first. Never touch the stock chain in a fixed layout.
            var row = lastRow.get();
            if (row == null || !(row.getChildAt(0) instanceof LinearLayout bottom)) return;
            boolean fixed = fixedLayout();
            String saved = OverlayButtonOrder.effectiveOrder(Settings.OVERLAY_BUTTONS_ORDER.get(), fixed);
            View top = lastTop.get();
            boolean together = top != null && top.getRootView() == row.getRootView();
            if (fixed || !together) unpair();
            TopRow upper = fixed || !together ? null : topRow(top);
            if (upper != null) {
                if (paired.get() != upper) {
                    upper.bind(row, bottom);
                    paired = new WeakReference<>(upper);
                }
                arrangeRows(upper, bottom, view -> getIdName(row.getResources(), view), saved, upper.circle);
            } else if (!saved.contains("|") && (!fixed || !saved.isEmpty())) {
                arrangeButtons(bottom, view -> getIdName(row.getResources(), view), saved);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "refreshButtonOrder failure", ex);
        }
    }

    private static void applyLayout(View controlsView) {
        boolean widerSpace = Settings.OVERLAY_BUTTONS_WIDER_SPACE.get();

        if (!(findView(controlsView, ROW_ID) instanceof ScrollableOverlayButtonsContainer row)) return;
        unpair();
        lastRow = new WeakReference<>(row);
        boolean legacyControls = LEGACY_ROW_TAG.equals(row.getTag());
        scheduleRefresh(row);
        if (legacyControls) {
            applyBottomMargin(controlsView);
            applyLegacyControls(controlsView, row, widerSpace);
        }

        if (widerSpace && controlsView instanceof ViewGroup controls) {
            widenButtons(controls, legacyControls);
        }
    }

    /**
     * Puts the buttons of a row in the saved order. A button and its placeholder move together, and a view
     * that is not one of the buttons keeps its place, so the order is only ever applied to the buttons.
     * <p>
     * A button that is hidden stays hidden, because only the positions change. Arranging a row again changes
     * nothing, and a row that is already in order is left alone.
     *
     * @param idNameOf The name of the id of a view, or null for a view without one.
     * @return If the row was changed.
     */
    static boolean arrangeButtons(ViewGroup buttons, Function<View, String> idNameOf, String savedOrder) {
        List<List<View>> units = groupButtons(buttons, idNameOf);

        List<OverlayButton> defaultOrder = presentButtons(units, idNameOf);
        List<OverlayButton> order = OverlayButtonOrder.editorOrder(savedOrder, defaultOrder);

        List<List<View>> arranged = ToolbarButtonOrder.arrangeByRank(units, unit -> {
            OverlayButton button = OverlayButton.fromViewIdName(idNameOf.apply(unit.get(0)));
            return button == null ? null : order.indexOf(button);
        });
        if (arranged.equals(units)) return false;

        buttons.removeAllViews();
        for (List<View> unit : arranged) {
            for (View view : unit) {
                buttons.addView(view);
            }
        }
        return true;
    }

    /** Replace the contiguous extension portion of the top START_OF chain, never a native control. */
    @Nullable
    private static TopRow topRow(View controls) {
        TopRow existing = controls.findViewWithTag(TOP_ROW_TAG);
        if (existing != null) return existing;
        View start = findView(controls, "music_app_deeplink_button");
        if (start == null) start = findView(controls, "music_app_deeplink_button_view");
        if (start == null || !(start.getParent() instanceof RelativeLayout parent)) return null;
        return groupTopButtons(parent, start, view -> getIdName(parent.getResources(), view));
    }

    private static int startOf(View child) {
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) child.getLayoutParams();
        int relative = params.getRule(RelativeLayout.START_OF);
        if (relative != 0) return relative;
        // RelativeLayout resolves START_OF into an absolute rule on the first measure. The posted
        // callback runs after that pass when the other row was inflated later.
        int left = params.getRule(RelativeLayout.LEFT_OF);
        return left != 0 ? left : params.getRule(RelativeLayout.RIGHT_OF);
    }

    /** Keep the native ripple with its action while the bottom row supplies a different background. */
    private static final class TopActionParams extends LinearLayout.LayoutParams {
        @Nullable final Drawable original;
        final RelativeLayout.LayoutParams nativeParams;
        final int nativeIndex;

        TopActionParams(View button, int index) {
            super((ViewGroup.MarginLayoutParams) button.getLayoutParams());
            original = button.getBackground();
            nativeParams = (RelativeLayout.LayoutParams) button.getLayoutParams();
            nativeIndex = index;
        }
    }

    /**
     * Each inflation owns its original views, even when the other host is displaying them.
     * Both hosts retain this binding, not the static hook. Replacing either host first returns
     * the borrowed actions (including placeholders) and restores the native top constraints.
     */
    static final class TopRow extends LinearLayout implements View.OnAttachStateChangeListener {
        private final RelativeLayout parent;
        private final View start;
        private final int firstId;
        private final ScrollableOverlayButtonsContainer scroll;
        private final List<View> originals;
        private final List<View> bottomChildren = new ArrayList<>();
        private LinearLayout bottom;
        private int circle;
        private View heading;
        private int headingTarget;
        private OnLayoutChangeListener protect;
        private final Runnable remeasureTitle = () -> heading.requestLayout();

        TopRow(RelativeLayout parent, View start, ScrollableOverlayButtonsContainer scroll, List<View> originals) {
            super(parent.getContext());
            this.parent = parent;
            this.start = start;
            this.scroll = scroll;
            this.originals = originals;
            firstId = startOf(start);
            setTag(TOP_ROW_TAG);
            setGravity(Gravity.CENTER_VERTICAL);
        }

        void bind(ScrollableOverlayButtonsContainer row, LinearLayout buttons) {
            bottom = buttons;
            circle = ResourceUtils.getDrawableIdentifier("revanced_overlay_button_background");
            for (int i = 0; i < buttons.getChildCount(); i++) bottomChildren.add(buttons.getChildAt(i));
            addOnAttachStateChangeListener(this);
            row.addOnAttachStateChangeListener(this);
        }

        void watchTitle(View title, int next) {
            heading = title;
            headingTarget = startOf(title);
            if (headingTarget == next && next != 0) anchorTitle(title, start);
            protect = (v, l, t, r, b, oldL, oldT, oldR, oldB) -> protectTitle(title, start, scroll, remeasureTitle);
            title.addOnLayoutChangeListener(protect);
            start.addOnLayoutChangeListener(protect);
            scroll.addOnLayoutChangeListener(protect);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            if (paired.get() == this) scheduleRefresh(view);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            // Never mutate the children while Android is traversing them for detach.
            Utils.runOnMainThread(() -> {
                if (paired.get() != this || view.isAttachedToWindow()) return;
                unpair();
                scheduleRefresh(view == this ? parent : view);
            });
        }

        void restore() {
            removeOnAttachStateChangeListener(this);
            View viewport = lastRow.get();
            if (viewport != null) viewport.removeOnAttachStateChangeListener(this);
            if (heading != null) {
                heading.removeCallbacks(remeasureTitle);
                heading.removeOnLayoutChangeListener(protect);
                start.removeOnLayoutChangeListener(protect);
                scroll.removeOnLayoutChangeListener(protect);
                if (startOf(heading) == start.getId() && headingTarget != start.getId()) {
                    setStartOf(heading, headingTarget);
                }
            }
            parent.removeView(scroll);
            setStartOf(start, firstId);
            // Indices were captured immediately before removal. Undo those removals in reverse.
            for (int i = originals.size() - 1; i >= 0; i--) {
                View child = originals.get(i);
                TopActionParams params = (TopActionParams) child.getLayoutParams();
                if (child.getParent() != this) styleAction(child, true, circle);
                if (child.getParent() instanceof ViewGroup owner) owner.removeView(child);
                parent.addView(child, Math.min(params.nativeIndex, parent.getChildCount()), params.nativeParams);
            }
            for (int i = 0; i < bottomChildren.size(); i++) {
                View child = bottomChildren.get(i);
                if (bottom.getChildAt(i) == child) continue;
                if (child.getParent() != bottom) styleAction(child, false, circle);
                if (child.getParent() instanceof ViewGroup owner) owner.removeView(child);
                bottom.addView(child, i);
            }
        }
    }

    private static void setStartOf(View view, int id) {
        var params = (RelativeLayout.LayoutParams) view.getLayoutParams();
        params.removeRule(RelativeLayout.LEFT_OF);
        params.removeRule(RelativeLayout.RIGHT_OF);
        params.addRule(RelativeLayout.START_OF, id);
        view.setLayoutParams(params);
    }

    static TopRow groupTopButtons(RelativeLayout parent, View start, Function<View, String> idNameOf) {
        int next = startOf(start);
        List<View> chain = new ArrayList<>();
        while (next != 0) {
            View child = parent.findViewById(next);
            if (child == null || child.getParent() != parent) break;
            OverlayButton button = OverlayButton.fromViewIdName(idNameOf.apply(child));
            if (button == null || !button.startsOnTop()) break;
            chain.add(child);
            next = startOf(child);
        }
        var scroll = new ScrollableOverlayButtonsContainer(parent.getContext());
        scroll.setTopRow(true);
        scroll.setId(View.generateViewId());
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        TopRow top = new TopRow(parent, start, scroll, chain);
        scroll.addView(top);
        for (View child : chain) {
            var params = new TopActionParams(child, parent.indexOfChild(child));
            parent.removeView(child);
            top.addView(child, params);
        }
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.START_OF, next);
        params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        params.alignWithParent = true;
        setStartOf(start, scroll.getId());
        parent.addView(scroll, params);
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if ("player_video_heading".equals(idNameOf.apply(child))) {
                // Install the constraint before the first measure. A requestLayout made from the
                // parent's layout callback can be consumed by the very pass it needs to invalidate.
                top.watchTitle(child, next);
                break;
            }
        }
        return top;
    }

    private static void anchorTitle(View heading, View start) {
        var params = (RelativeLayout.LayoutParams) heading.getLayoutParams();
        if (params.getRule(RelativeLayout.BELOW) != 0 || startOf(heading) == start.getId()) return;

        setStartOf(heading, start.getId());
    }

    private static void protectTitle(View heading, View start, View scroll, Runnable remeasure) {
        if (heading.getVisibility() == View.GONE || scroll.getWidth() == 0
                || heading.getLeft() >= scroll.getRight() || heading.getRight() <= scroll.getLeft()
                || heading.getTop() >= scroll.getBottom() || heading.getBottom() <= scroll.getTop()) return;
        var params = (RelativeLayout.LayoutParams) heading.getLayoutParams();
        if (params.getRule(RelativeLayout.BELOW) != 0 || startOf(heading) == start.getId()) return;

        anchorTitle(heading, start);
        // Clip this frame to the free span, then remeasure the text against the corrected rule
        // outside the current layout pass so it ellipsizes instead of drawing under a button.
        boolean rtl = scroll.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        View edge = start.getVisibility() == View.GONE ? scroll : start;
        if (rtl) {
            heading.setLeft(Math.min(heading.getRight(), Math.max(scroll.getRight(), edge.getRight())));
        } else {
            heading.setRight(Math.max(heading.getLeft(), Math.min(scroll.getLeft(), edge.getLeft())));
        }
        heading.post(remeasure);
    }

    private static void styleAction(View button, boolean above, int bottomBackground) {
        if (!(button instanceof ImageView action)) return;
        Drawable original = button.getLayoutParams() instanceof TopActionParams params ? params.original : null;
        PlayerPatch.styleMovedOverlayButton(action, above, original, bottomBackground);
    }
    static void arrangeRows(LinearLayout top, LinearLayout bottom, Function<View, String> idNameOf,
                            String saved, int bottomBackground) {
        var groups = new EnumMap<OverlayButton, List<View>>(OverlayButton.class);
        for (LinearLayout parent : List.of(top, bottom)) {
            for (List<View> unit : groupButtons(parent, idNameOf)) {
                OverlayButton button = OverlayButton.fromViewIdName(idNameOf.apply(unit.get(0)));
                if (button != null) groups.put(button, unit);
            }
        }
        var order = OverlayButtonOrder.rows(saved, new ArrayList<>(groups.keySet()));
        int topIndex = 0;
        int bottomIndex = 0;
        for (int i = 0; i < order.buttons().size(); i++) {
            boolean above = i < order.topCount();
            LinearLayout target = above ? top : bottom;
            List<View> unit = groups.get(order.buttons().get(i));
            View button = unit.get(0);
            if (button.getParent() != target) styleAction(button, above, bottomBackground);
            for (View child : unit) {
                int index = above ? topIndex++ : bottomIndex++;
                if (target.getChildAt(index) == child) continue;
                ((ViewGroup) child.getParent()).removeView(child);
                target.addView(child, index);
            }
        }
    }

    // A button followed by its placeholder is one unit. Anything else is a unit of its own.
    private static List<List<View>> groupButtons(ViewGroup buttons, Function<View, String> idNameOf) {
        List<List<View>> units = new ArrayList<>();

        for (int i = 0; i < buttons.getChildCount(); i++) {
            View child = buttons.getChildAt(i);
            List<View> unit = new ArrayList<>(2);
            unit.add(child);

            OverlayButton button = OverlayButton.fromViewIdName(idNameOf.apply(child));
            if (button != null && i + 1 < buttons.getChildCount()) {
                View next = buttons.getChildAt(i + 1);
                if (button.getPlaceholderIdName().equals(idNameOf.apply(next))) {
                    unit.add(next);
                    i++;
                }
            }
            units.add(unit);
        }
        return units;
    }

    // The buttons the row has, in their default order.
    private static List<OverlayButton> presentButtons(List<List<View>> units, Function<View, String> idNameOf) {
        List<OverlayButton> present = new ArrayList<>();
        for (List<View> unit : units) {
            OverlayButton button = OverlayButton.fromViewIdName(idNameOf.apply(unit.get(0)));
            if (button != null) present.add(button);
        }

        List<OverlayButton> defaultOrder = new ArrayList<>(OverlayButton.defaultOrder());
        defaultOrder.retainAll(present);
        return defaultOrder;
    }

    // The buttons of the modern controls are beside the fullscreen button, and the space below the legacy ones
    // is the view that this sizes, so the modern controls keep the default one.
    private static void applyBottomMargin(View controlsView) {
        View bottomMargin = findView(controlsView, BOTTOM_MARGIN_ID);
        if (bottomMargin != null) {
            setHeight(bottomMargin, Settings.OVERLAY_BUTTONS_BOTTOM_MARGIN.get().dip);
        }
    }

    private static void applyLegacyControls(View controlsView, View row, boolean widerSpace) {
        if (widerSpace) {
            setHeight(row, WIDER_BUTTON_DIP);
            return;
        }

        setBottomPadding(findView(controlsView, CHAPTER_TITLE_ID), CHAPTER_TITLE_BOTTOM_PADDING_DIP);
        setBottomPadding(findView(controlsView, TIMESTAMPS_ID), TIMESTAMPS_BOTTOM_PADDING_DIP);
    }

    private static void widenButtons(ViewGroup parent, boolean legacyControls) {
        Resources resources = parent.getResources();

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);

            String name = getIdName(resources, child);
            if (name != null && isWidenedButton(name, child, legacyControls)) {
                ViewGroup.LayoutParams params = child.getLayoutParams();
                params.width = dimensionPixelSize(WIDER_BUTTON_DIP);
                params.height = dimensionPixelSize(WIDER_BUTTON_DIP);
                child.setLayoutParams(params);
            }

            if (child instanceof ViewGroup group) {
                widenButtons(group, legacyControls);
            }
        }
    }

    private static boolean isWidenedButton(String name, View view, boolean legacyControls) {
        // A placeholder takes the place of a button while it fades out.
        if (name.endsWith("_placeholder")) return true;

        boolean isNativeFullscreenButton = name.equals(FULLSCREEN_BUTTON_ID) || name.equals(FULLSCREEN_BUTTON_STUB_ID);
        boolean isButton = isNativeFullscreenButton
                ? legacyControls
                : name.endsWith("_button") && !name.equals("multiview_button");
        if (!isButton) return false;

        // A size of 0 lets the constraints decide, which the buttons that fill their space need.
        ViewGroup.LayoutParams params = view.getLayoutParams();
        return params != null && params.width != 0 && params.height != 0;
    }

    @Nullable
    private static String getIdName(Resources resources, View view) {
        int id = view.getId();
        if (id == View.NO_ID) return null;

        try {
            return resources.getResourceEntryName(id);
        } catch (Resources.NotFoundException ex) {
            // An id that is not in the resources, one that was made for the view.
            return null;
        }
    }

    @Nullable
    private static View findView(View parent, String idName) {
        int id = ResourceUtils.getIdIdentifier(idName);
        return id == 0 ? null : parent.findViewById(id);
    }

    private static void setHeight(View view, float dip) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        params.height = dimensionPixelSize(dip);
        view.setLayoutParams(params);
    }

    private static void setBottomPadding(@Nullable View view, float dip) {
        if (view == null) return;

        view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(),
                dimensionPixelSize(dip));
    }

    /**
     * The size a layout gets for a dimension, rounded and never 0 unless the dimension is.
     */
    private static int dimensionPixelSize(float dip) {
        DisplayMetrics metrics = Utils.getResources().getDisplayMetrics();
        int pixels = Math.round(dip * metrics.density);
        if (pixels != 0 || dip == 0) return pixels;

        return dip > 0 ? 1 : -1;
    }
}
