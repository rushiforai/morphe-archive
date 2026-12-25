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
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.general.ToolbarButtonOrder;
import app.morphe.extension.youtube.settings.Settings;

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

    // The bottom controls the buttons were last arranged in, to arrange them again when the order is saved.
    @Nullable
    private static WeakReference<View> lastControls;
    private static WeakReference<View> lastTop = new WeakReference<>(null);
    private static final String TOP_ROW_TAG = "rvx_top_player_buttons";

    public static void initializeTop(View view) {
        lastTop = new WeakReference<>(view);
        if (Settings.OVERLAY_BUTTONS_ORDER.get().contains("|")) view.post(OverlayButtonsLayout::refreshButtonOrder);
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
            View controlsView = lastControls == null ? null : lastControls.get();
            if (controlsView == null) return;

            View row = findView(controlsView, ROW_ID);
            View top = lastTop.get();
            String saved = Settings.OVERLAY_BUTTONS_ORDER.get();
            if (top != null && top.getRootView() == controlsView.getRootView()
                    && row instanceof ViewGroup scroll && scroll.getChildAt(0) instanceof LinearLayout bottom
                    && (saved.contains("|") || top.findViewWithTag(TOP_ROW_TAG) != null)) {
                LinearLayout upper = topRow(top);
                if (upper != null) {
                    int circle = LEGACY_ROW_TAG.equals(row.getTag()) ? 0
                            : ResourceUtils.getDrawableIdentifier("revanced_overlay_button_background");
                    arrangeRows(upper, bottom, view -> getIdName(row.getResources(), view), saved, circle);
                    return;
                }
            }
            arrangeButtons(row, true);
        } catch (Exception ex) {
            Logger.printException(() -> "refreshButtonOrder failure", ex);
        }
    }

    private static void applyLayout(View controlsView) {
        boolean widerSpace = Settings.OVERLAY_BUTTONS_WIDER_SPACE.get();

        View row = findView(controlsView, ROW_ID);
        lastControls = new WeakReference<>(controlsView);
        if (Settings.OVERLAY_BUTTONS_ORDER.get().contains("|")) {
            // Wait for the individual button hooks to capture their views and placeholders first.
            controlsView.post(OverlayButtonsLayout::refreshButtonOrder);
        } else {
            arrangeButtons(row, false);
        }

        boolean legacyControls = row != null && LEGACY_ROW_TAG.equals(row.getTag());
        if (legacyControls) {
            applyBottomMargin(controlsView);
            applyLegacyControls(controlsView, row, widerSpace);
        }

        if (widerSpace && controlsView instanceof ViewGroup controls) {
            widenButtons(controls, legacyControls);
        }
    }

    /**
     * @param row           The scrolling row of the buttons, or null for controls without it.
     * @param restoreLayout If the buttons are put back in the order of the layout when no order is saved,
     *                      which is needed once the buttons of showing controls were arranged.
     */
    private static void arrangeButtons(@Nullable View row, boolean restoreLayout) {
        if (!(row instanceof ViewGroup scroll) || !(scroll.getChildAt(0) instanceof ViewGroup buttons)) return;

        String savedOrder = Settings.OVERLAY_BUTTONS_ORDER.get();
        if (savedOrder.isEmpty() && !restoreLayout) return;

        Resources resources = row.getResources();
        arrangeButtons(buttons, view -> getIdName(resources, view), savedOrder);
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
    private static LinearLayout topRow(View controls) {
        LinearLayout existing = controls.findViewWithTag(TOP_ROW_TAG);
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

    static LinearLayout groupTopButtons(RelativeLayout parent, View start, Function<View, String> idNameOf) {
        RelativeLayout.LayoutParams anchor = (RelativeLayout.LayoutParams) start.getLayoutParams();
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
        HorizontalScrollView scroll = new HorizontalScrollView(parent.getContext()) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                // Leave room for collapse, cast, settings and the native player controls on narrow screens.
                int limit = MeasureSpec.getSize(widthSpec) / 2;
                super.onMeasure(MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST), heightSpec);
            }
        };
        scroll.setId(View.generateViewId());
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout top = new LinearLayout(parent.getContext());
        top.setTag(TOP_ROW_TAG);
        top.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(top);
        for (View child : chain) {
            parent.removeView(child);
            top.addView(child, new LinearLayout.LayoutParams(child.getLayoutParams()));
        }
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.START_OF, next);
        params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        params.alignWithParent = true;
        anchor.removeRule(RelativeLayout.LEFT_OF);
        anchor.removeRule(RelativeLayout.RIGHT_OF);
        anchor.addRule(RelativeLayout.START_OF, scroll.getId());
        start.setLayoutParams(anchor);
        parent.addView(scroll, params);
        return top;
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
            if (button.getParent() != target) button.setBackgroundResource(above ? 0 : bottomBackground);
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
