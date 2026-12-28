/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

/*
 * Copyright (C) 2025-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-11-21.
 * Modified by lavinhoque33, 2026-12-01.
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

package app.morphe.extension.youtube.patches.general;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.Gravity;
import app.morphe.extension.shared.utils.Logger;
import android.view.ViewParent;
import android.widget.FrameLayout;

import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.ThemeUtils;

@SuppressWarnings("unused")
public final class SnackBarPatch {
    /**
     * Injection point, called after the snackbar container lays out its children.
     * <p>
     * Preserve YouTube's bottom padding: it can include the space above the app navigation bar,
     * not just the system window inset. Removing it can move snackbars behind the navigation bar.
     * Only compensate for the extra height added by the glass navigation bar.
     */
    public static void removeExtraBottomRoom(FrameLayout container) {
        try {
            final int offset = -GlassNavigationBar.getAddedRoomOnScreen();
            if (offset == 0) {
                return;
            }

            if (offset > 0) {
                // The moved snackbars are drawn over the padding.
                container.setClipToPadding(false);
            }
            for (int i = 0, count = container.getChildCount(); i < count; i++) {
                View child = container.getChildAt(i);
                if (child.getLayoutParams() instanceof FrameLayout.LayoutParams params
                        && (params.gravity & Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM) {
                    child.offsetTopAndBottom(offset);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "removeExtraBottomRoom failure", ex);
        }
    }

    private static final boolean HIDE_SNACK_BAR =
            Settings.HIDE_SNACK_BAR.get();
    private static final boolean HIDE_SERVER_SIDE_SNACK_BAR =
            Settings.HIDE_SERVER_SIDE_SNACK_BAR.get();
    private static final boolean GLASS_SNACK_BAR =
            !HIDE_SNACK_BAR && GlassMenusPatch.isSnackbarEnabled();
    // Keep custom fills saved, but do not paint one over the glass or its app-themed fallback.
    private static final boolean CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND =
            !GLASS_SNACK_BAR && !HIDE_SNACK_BAR && !HIDE_SERVER_SIDE_SNACK_BAR
                    && Settings.CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND.get();
    /**
     * Glass snack bars from the server (Elements) take the colors of the app, as the glass does: their fill and
     * text are those of the stock snack bar turned around, so a snack bar that cannot show glass stays readable.
     */
    private static final boolean THEME_SERVER_SIDE_SNACK_BAR =
            !HIDE_SNACK_BAR && !HIDE_SERVER_SIDE_SNACK_BAR && GLASS_SNACK_BAR;
    /**
     * True when the snack bars follow the theme of the app, not its inverse: the user chose Invert snack bar theme,
     * or the snack bars are glass, whose frost is as dark or as light as the app and so needs the same text.
     */
    private static final boolean INVERT_SNACK_BAR_THEME =
            !HIDE_SNACK_BAR && (Settings.INVERT_SNACK_BAR_THEME.get() || GLASS_SNACK_BAR);
    private static final boolean INVERT_SERVER_SIDE_SNACK_BAR_THEME =
            !HIDE_SERVER_SIDE_SNACK_BAR && INVERT_SNACK_BAR_THEME;
    private static final String YOUTUBE_SNACK_BAR_CLASS =
            "com.google.android.apps.youtube.app.common.ui.bottomui.YouTubeSnackbar";
    private static final String QUANTUM_SNACK_BAR_CLASS = "com.google.android.libraries.quantum.snackbar.Snackbar";
    private static final int SNACK_BAR_BLACK_COLOR = 0xFF0F0F0F;
    private static final int SNACK_BAR_WHITE_COLOR = 0xFFF1F1F1;
    private static int blackColor = 0;
    private static int whiteColor = 0;

    /**
     * Injection point.
     */
    public static boolean hideSnackbar(boolean skipDisplay) {
        return skipDisplay || Settings.HIDE_SNACK_BAR.get();
    }

    /**
     * Keeps the separate server-side option without skipping the container's callbacks.
     * YouTube can overwrite the layout parameters set during snackbar construction.
     */
    public static void hideSnackBar(View view) {
        if (view == null || !HIDE_SERVER_SIDE_SNACK_BAR) return;
        int tagKey = ResourceUtils.getDrawableIdentifier("snackbar_rounded_corners_background");
        if (tagKey != 0 && Boolean.TRUE.equals(view.getTag(tagKey))) {
            Utils.hideViewByLayoutParams(view);
        }
    }

    /** True when the snack bars follow the theme of the app: Invert snack bar theme, or glass snack bars. */
    public static boolean followsAppTheme() {
        return INVERT_SNACK_BAR_THEME;
    }

    /** True when the server-side snack bars get colors of their own: a custom background, or glass. */
    public static boolean themesServerSideText() {
        return CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND || THEME_SERVER_SIDE_SNACK_BAR;
    }

    /**
     * Injection point, called after the snackbar container has added a snackbar to itself.
     * Only the plain text snackbars and the server-driven (Elements) ones become glass: the container also
     * shows meal bars and surveys, which keep their own look.
     */
    public static void onSnackBarAdded(View view) {
        if (!GLASS_SNACK_BAR || view == null || !isGlassSnackBar(view)) return;

        Logger.printDebug(() -> "Glass snack bar: " + view.getClass().getName());
        GlassMenusPatch.onSnackbar(view);
    }

    private static boolean isGlassSnackBar(View view) {
        // The Elements snackbar is the plain FrameLayout that wraps its mounted content.
        if (view.getClass() == FrameLayout.class) return !HIDE_SERVER_SIDE_SNACK_BAR;

        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.equals(YOUTUBE_SNACK_BAR_CLASS) || name.equals(QUANTUM_SNACK_BAR_CLASS)) return true;
        }
        return false;
    }

    public static void hideLithoSnackBar(FrameLayout frameLayout) {
        if (HIDE_SERVER_SIDE_SNACK_BAR) {
            Utils.hideViewByLayoutParams(frameLayout);
        }
    }

    public static void setLithoSnackBarBackground(View view) {
        if (CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND) {
            int snackBarRoundedCornersBackgroundIdentifier =
                    ResourceUtils.getDrawableIdentifier("snackbar_rounded_corners_background");
            Context mContext = invertSnackBarTheme(view.getContext());
            Drawable snackBarRoundedCornersBackground = mContext.getDrawable(snackBarRoundedCornersBackgroundIdentifier);
            if (snackBarRoundedCornersBackground != null) {
                view.setBackground(snackBarRoundedCornersBackground);
            }
        }
    }

    private static final ThreadLocal<Boolean> isCreatingLithoSnackBar = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void enterLithoSnackBarCreation() {
        isCreatingLithoSnackBar.set(Boolean.TRUE);
    }

    public static void exitLithoSnackBarCreation() {
        isCreatingLithoSnackBar.set(Boolean.FALSE);
    }

    public static void setLithoSnackBarBackgroundColor(FrameLayout frameLayout, int color) {
        if (CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND) {
            return;
        }
        frameLayout.setBackgroundColor(THEME_SERVER_SIDE_SNACK_BAR ? toAppThemedFill(color) : color);
    }

    /** The stock snack bar fill is the inverse of the app theme; the glass one is as dark or as light as the app. */
    static int toAppThemedFill(int stockFill) {
        if (Color.alpha(stockFill) < 0xF0) return stockFill;

        int brightness = (Color.red(stockFill) + Color.green(stockFill) + Color.blue(stockFill)) / 3;
        return brightness >= 0x80 ? getBlackColor() : getWhiteColor();
    }

    public static Context invertSnackBarTheme(Context mContext) {
        if (INVERT_SNACK_BAR_THEME) {
            mContext = new ContextThemeWrapper(mContext, invertedSnackBarStyle());
        }

        return mContext;
    }

    /**
     * Match the snackbar's Chip role without re-theming the playlist background or its native tint.
     */
    static Resources.Theme invertPlaylistChipTheme(Resources.Theme theme) {
        if (!INVERT_SNACK_BAR_THEME) return theme;

        int style = invertedSnackBarStyle();
        if (style == 0) return theme;

        Resources.Theme inverted = theme.getResources().newTheme();
        inverted.setTo(theme);
        inverted.applyStyle(style, true);
        return inverted;
    }

    private static int invertedSnackBarStyle() {
        return ResourceUtils.getStyleIdentifier(ThemeUtils.isDarkModeEnabled()
                ? "Base.Theme.YouTube.Light"
                : "Base.Theme.YouTube.Dark");
    }

    public static Enum<?> invertSnackBarTheme(Enum<?> appTheme, Enum<?> darkTheme) {
        if (INVERT_SNACK_BAR_THEME) {
            return appTheme == darkTheme
                    ? null
                    : darkTheme;
        }

        return appTheme;
    }

    public static void setLithoSnackBarView(View view) {
        if (view != null) {
            int tagKey = ResourceUtils.getDrawableIdentifier("snackbar_rounded_corners_background");
            if (tagKey != 0) {
                view.setTag(tagKey, Boolean.TRUE);
            }
        }
    }

    public static int getLithoColor(Drawable drawable, int originalValue) {
        if ((CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND || THEME_SERVER_SIDE_SNACK_BAR)
                && (originalValue == SNACK_BAR_BLACK_COLOR || originalValue == SNACK_BAR_WHITE_COLOR)
                && isSnackbarDrawable(drawable)) {
            final boolean useLightFill = (originalValue == SNACK_BAR_WHITE_COLOR)
                    != INVERT_SERVER_SIDE_SNACK_BAR_THEME;
            int themedFill = useLightFill ? getWhiteColor() : getBlackColor();
            return CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND
                    ? SnackBarDrawable.resolveFill(useLightFill, themedFill) : themedFill;
        }

        return originalValue;
    }

    /** Keeps the Litho snackbar's separate clipping outline in sync with the background. */
    public static float getOutlineRadius(Resources resources, int resourceId) {
        float radius = SnackBarDrawable.radiusDp();
        return radius == Settings.SNACK_BAR_CORNER_RADIUS.defaultValue
                ? resources.getDimension(resourceId)
                : radius * resources.getDisplayMetrics().density;
    }

    private static boolean isSnackbarDrawable(Drawable drawable) {
        if (Boolean.TRUE.equals(isCreatingLithoSnackBar.get())) {
            return true;
        }
        if (drawable == null) {
            return false;
        }
        Drawable.Callback callback = drawable.getCallback();
        View view = getViewFromCallback(callback);
        if (view == null) {
            return false;
        }
        int tagKey = ResourceUtils.getDrawableIdentifier("snackbar_rounded_corners_background");
        int leadingAssetTagId = ResourceUtils.getIdIdentifier("elements_accessibility_view_tag_id");
        while (true) {
            if (tagKey != 0 && Boolean.TRUE.equals(view.getTag(tagKey))) {
                return true;
            }
            String className = view.getClass().getName();
            if (className.endsWith("BottomUiContainer")) {
                return true;
            }
            if (leadingAssetTagId != 0) {
                Object tag = view.getTag(leadingAssetTagId);
                if (tag != null && "eml.snackbar.leading_asset".equals(tag.toString())) {
                    return true;
                }
            }
            ViewParent parent = view.getParent();
            if (!(parent instanceof View)) {
                break;
            }
            view = (View) parent;
        }
        return false;
    }

    private static View getViewFromCallback(Drawable.Callback callback) {
        int depth = 0;
        while (callback != null && depth < 10) {
            if (callback instanceof View) {
                return (View) callback;
            }
            if (callback instanceof Drawable) {
                callback = ((Drawable) callback).getCallback();
            } else {
                break;
            }
            depth++;
        }
        return null;
    }

    private static int getBlackColor() {
        if (blackColor == 0) blackColor = ResourceUtils.getColor("revanced_snack_bar_color_dark");
        return blackColor;
    }

    private static int getWhiteColor() {
        if (whiteColor == 0) whiteColor = ResourceUtils.getColor("revanced_snack_bar_color_light");
        return whiteColor;
    }
}
