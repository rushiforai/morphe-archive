/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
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
 */

package app.morphe.extension.youtube.patches.overlaybutton;

import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Sizes the overlay buttons and the space below them for the selected settings.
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

    private static void applyLayout(View controlsView) {
        boolean widerSpace = Settings.OVERLAY_BUTTONS_WIDER_SPACE.get();

        View row = findView(controlsView, ROW_ID);
        boolean legacyControls = row != null && LEGACY_ROW_TAG.equals(row.getTag());
        if (legacyControls) {
            applyBottomMargin(controlsView);
            applyLegacyControls(controlsView, row, widerSpace);
        }

        if (widerSpace && controlsView instanceof ViewGroup controls) {
            widenButtons(controls, legacyControls);
        }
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
