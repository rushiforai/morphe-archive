package dev.materialtidal.extension.tidal.sheets;

import android.app.Dialog;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Dalvik hook entrypoint for the Material 3 Expressive Bottom Sheets, Context Menus,
 * Popup/Dropdown Menus, and Dialogs patch.
 *
 * <p>Kept strictly Android-SDK-only so zero AndroidX/Compose/Kotlin classes leak into {@code tidal.mpe}.
 */
@SuppressWarnings("unused")
public final class ExpressiveSheetsBridge {

    private static final Map<Object, Boolean> SETTINGS_SHEET_CONSUMERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Integer> CARD_ROLE_BY_KEY =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Integer> SETTINGS_SHEET_DEPTH = new ThreadLocal<>();
    private static final ThreadLocal<Integer> PENDING_SETTINGS_CARD_ROLE = new ThreadLocal<>();
    private static volatile String settingsSectionClassName;
    private static volatile String settingsSpaceClassName;

    private ExpressiveSheetsBridge() {
    }

    // ---- Runtime Config Queries ----

    public static boolean isExpressiveSheetsEnabled() {
        return MaterialYouConfig.isExpressiveSheetsEnabled();
    }

    public static boolean isExpressivePopupMenusEnabled() {
        return MaterialYouConfig.isExpressivePopupMenusEnabled();
    }

    public static boolean isExpressiveDialogsEnabled() {
        return MaterialYouConfig.isExpressiveDialogsEnabled();
    }

    // ---- Compose Material 3 Dimension & Color Tokens ----

    public static float getSheetCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
            return 28f;
        }
        int style = MaterialYouConfig.getSheetCornerStyle();
        if (style == MaterialYouConfig.SHEET_CORNER_EXTRA_EXPRESSIVE) {
            return 32f;
        }
        if (style == MaterialYouConfig.SHEET_CORNER_ROUNDED) {
            return 20f;
        }
        return 28f;
    }

    public static float getMenuCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressivePopupMenusEnabled()) {
            return 4f;
        }
        int style = MaterialYouConfig.getSheetCornerStyle();
        if (style == MaterialYouConfig.SHEET_CORNER_EXTRA_EXPRESSIVE) {
            return 24f;
        }
        if (style == MaterialYouConfig.SHEET_CORNER_ROUNDED) {
            return 16f;
        }
        return 22f;
    }

    public static float getDialogCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveDialogsEnabled()) {
            return 28f;
        }
        int style = MaterialYouConfig.getSheetCornerStyle();
        if (style == MaterialYouConfig.SHEET_CORNER_EXTRA_EXPRESSIVE) {
            return 32f;
        }
        if (style == MaterialYouConfig.SHEET_CORNER_ROUNDED) {
            return 22f;
        }
        return 28f;
    }

    public static float getDragHandleWidthDp() {
        return MaterialYouConfig.isExpressiveSheetsEnabled() ? 36f : 32f;
    }

    public static float getDragHandleHeightDp() {
        return 4f;
    }

    public static float getMenuItemHorizontalPaddingDp() {
        return MaterialYouConfig.isExpressivePopupMenusEnabled() ? 16f : 12f;
    }

    private static long toComposeColor(int argb) {
        return (((long) argb) & 0xFFFFFFFFL) << 32;
    }

    private static boolean isOpaqueOrNearlyOpaque(long composeColor) {
        if (composeColor == 0L) {
            return false;
        }
        int argb = (int) (composeColor >>> 32);
        return ((argb >>> 24) & 0xFF) >= 0xE0;
    }

    public static int resolveSheetBackgroundColor(boolean lightMode) {
        return ExpressiveBottomSheetStyler.resolveSheetBackgroundColor(lightMode);
    }

    public static int resolveOptionCardColor(boolean lightMode) {
        return ExpressiveBottomSheetStyler.resolveOptionCardColor(lightMode);
    }

    public static long resolveSheetContainerColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled() || !isOpaqueOrNearlyOpaque(original)) {
            return original;
        }
        return toComposeColor(ExpressiveBottomSheetStyler.resolveSheetBackgroundColor(
                MaterialYouColorEngine.isLightMode()));
    }

    public static long resolveSheetContentColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled() || !isOpaqueOrNearlyOpaque(original)) {
            return original;
        }
        return toComposeColor(MaterialYouColorEngine.getOnSurface());
    }

    public static long resolveMenuContainerColorCompose(long original) {
        if (!MaterialYouConfig.isExpressivePopupMenusEnabled() || !isOpaqueOrNearlyOpaque(original)) {
            return original;
        }
        return toComposeColor(MaterialYouColorEngine.getSurfaceContainerHigh());
    }

    public static long resolveDialogContainerColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveDialogsEnabled() || !isOpaqueOrNearlyOpaque(original)) {
            return original;
        }
        return toComposeColor(MaterialYouColorEngine.getSurfaceContainerHigh());
    }

    // ---- Audio Settings & Compose Settings Bottom Sheet Styling ----

    public static void setSettingsNonCardClasses(String sectionClassName, String spaceClassName) {
        settingsSectionClassName = sectionClassName;
        settingsSpaceClassName = spaceClassName;
    }

    public static void registerSettingsScreenConsumer(Object parentType, Object eventConsumer) {
        if (eventConsumer == null) {
            return;
        }
        boolean isBottomSheet = parentType instanceof Enum<?>
                && "BOTTOM_SHEET".equals(((Enum<?>) parentType).name());
        if (isBottomSheet && MaterialYouConfig.isExpressiveSheetsEnabled()) {
            SETTINGS_SHEET_CONSUMERS.put(eventConsumer, Boolean.TRUE);
        } else {
            SETTINGS_SHEET_CONSUMERS.remove(eventConsumer);
        }
    }

    public static boolean isSettingsSheetConsumer(Object eventConsumer) {
        return eventConsumer != null
                && MaterialYouConfig.isExpressiveSheetsEnabled()
                && Boolean.TRUE.equals(SETTINGS_SHEET_CONSUMERS.get(eventConsumer));
    }

    public static void pushSettingsSheetComposition() {
        Integer cur = SETTINGS_SHEET_DEPTH.get();
        SETTINGS_SHEET_DEPTH.set(cur == null ? 1 : cur + 1);
    }

    public static void popSettingsSheetComposition() {
        Integer cur = SETTINGS_SHEET_DEPTH.get();
        if (cur == null || cur <= 1) {
            SETTINGS_SHEET_DEPTH.remove();
        } else {
            SETTINGS_SHEET_DEPTH.set(cur - 1);
        }
    }

    public static boolean isSettingsSheetActive() {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
            return false;
        }
        Integer cur = SETTINGS_SHEET_DEPTH.get();
        return cur != null && cur > 0;
    }

    public static long getSettingsSheetBgCompose() {
        return toComposeColor(ExpressiveBottomSheetStyler.resolveSheetBackgroundColor(
                MaterialYouColorEngine.isLightMode()));
    }

    public static long resolveSettingsSheetSurfaceCompose(long original) {
        if (!isSettingsSheetActive()) {
            return original;
        }
        return getSettingsSheetBgCompose();
    }

    public static float resolveSettingsSheetElevationDp(float original) {
        return isSettingsSheetActive() ? 0f : original;
    }

    public static long getSettingsOptionCardColorCompose() {
        return toComposeColor(ExpressiveBottomSheetStyler.resolveOptionCardColor(
                MaterialYouColorEngine.isLightMode()));
    }

    private static boolean isSettingsCardItem(Object item) {
        if (item == null) {
            return false;
        }
        String cls = item.getClass().getName();
        String sec = settingsSectionClassName;
        if (sec != null && sec.equals(cls)) {
            return false;
        }
        String spc = settingsSpaceClassName;
        if (spc != null && spc.equals(cls)) {
            return false;
        }
        return true;
    }

    public static void clearPendingSettingsCardRole() {
        PENDING_SETTINGS_CARD_ROLE.remove();
    }

    public static void setPendingSettingsCardRole(Object eventConsumer, List<?> items, int index) {
        if (!isSettingsSheetConsumer(eventConsumer) || items == null || index < 0 || index >= items.size()) {
            PENDING_SETTINGS_CARD_ROLE.set(-1);
            return;
        }
        if (!isSettingsCardItem(items.get(index))) {
            PENDING_SETTINGS_CARD_ROLE.set(-1);
            return;
        }
        boolean prevIsCard = index > 0 && isSettingsCardItem(items.get(index - 1));
        boolean nextIsCard = (index + 1) < items.size() && isSettingsCardItem(items.get(index + 1));
        int role;
        if (!prevIsCard && !nextIsCard) {
            role = 0; // SINGLE
        } else if (!prevIsCard) {
            role = 1; // FIRST
        } else if (!nextIsCard) {
            role = 3; // LAST
        } else {
            role = 2; // MIDDLE
        }
        PENDING_SETTINGS_CARD_ROLE.set(role);
    }

    public static int resolveSettingsCardRole(Object stableKey) {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
            PENDING_SETTINGS_CARD_ROLE.remove();
            return -1;
        }
        Integer pending = PENDING_SETTINGS_CARD_ROLE.get();
        if (pending != null) {
            PENDING_SETTINGS_CARD_ROLE.remove();
            if (stableKey != null) {
                CARD_ROLE_BY_KEY.put(stableKey, pending);
            }
            return pending;
        }
        if (stableKey != null) {
            Integer cached = CARD_ROLE_BY_KEY.get(stableKey);
            if (cached != null) {
                return cached;
            }
        }
        return -1;
    }

    public static int consumePendingSettingsCardRole() {
        Integer role = PENDING_SETTINGS_CARD_ROLE.get();
        PENDING_SETTINGS_CARD_ROLE.remove();
        return role == null ? -1 : role;
    }

    public static float getSettingsCardTopRadiusDp(int role) {
        return (role == 0 || role == 1) ? 20f : 6f;
    }

    public static float getSettingsCardBottomRadiusDp(int role) {
        return (role == 0 || role == 3) ? 20f : 6f;
    }

    public static float getSettingsCardBottomGapDp(int role) {
        return (role == 1 || role == 2) ? 3f : 0f;
    }

    public static float getSettingsSectionTopPaddingDp(float original) {
        return isSettingsSheetActive() ? 10f : original;
    }

    public static float getSettingsSectionBottomPaddingDp(float original) {
        return isSettingsSheetActive() ? 4f : original;
    }

    public static float getSettingsSectionHorizontalPaddingDp(float original) {
        return isSettingsSheetActive() ? 8f : original;
    }

    public static float getSettingsSpacerHeightDp(float original) {
        return isSettingsSheetActive() ? Math.min(original, 4f) : original;
    }

    public static float getSettingsRowHorizontalPaddingDp(float original) {
        return isSettingsSheetActive() ? 14f : original;
    }

    public static float getSettingsTextRowVerticalPaddingDp(float original) {
        return isSettingsSheetActive() ? 15f : original;
    }

    public static float getSettingsToggleRowVerticalPaddingDp(float original) {
        return isSettingsSheetActive() ? 6f : original;
    }

    // ---- Quality Selector Bottom Sheet Contrast & Card Helpers ----

    public static float getQualityHorizontalPaddingDp(float original) {
        return isSettingsSheetActive() ? 12f : original;
    }

    public static float getQualityCardCornerRadiusDp(float original) {
        return MaterialYouConfig.isExpressiveSheetsEnabled() ? 20f : original;
    }

    public static long resolveQualityCardColorCompose(long original) {
        return MaterialYouConfig.isExpressiveSheetsEnabled()
                ? getSettingsOptionCardColorCompose()
                : original;
    }

    public static long resolveQualityTitleColorCompose(long original) {
        return MaterialYouConfig.isExpressiveSheetsEnabled()
                ? getOnSurfaceCompose()
                : original;
    }

    public static long resolveQualitySubtitleColorCompose(long original) {
        return MaterialYouConfig.isExpressiveSheetsEnabled()
                ? toComposeColor(MaterialYouColorEngine.getOnSurfaceVariant())
                : original;
    }

    public static long resolveQualityDropdownBgCompose(long original) {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
            return original;
        }
        return toComposeColor(MaterialYouColorEngine.isLightMode()
                ? MaterialYouColorEngine.getSurfaceContainerHigh()
                : MaterialYouColorEngine.getSurfaceContainerHighest());
    }

    public static long resolveQualityDragHandleColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
            return original;
        }
        return toComposeColor(MaterialYouColorEngine.withAlpha(
                MaterialYouColorEngine.getOnSurfaceVariant(), 0x8A));
    }

    public static long resolveQualityDividerColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
            return original;
        }
        return toComposeColor(MaterialYouColorEngine.withAlpha(
                MaterialYouColorEngine.getOutlineVariant(), 0x38));
    }

    public static long getOnSurfaceCompose() {
        return toComposeColor(MaterialYouColorEngine.getOnSurface());
    }

    public static long getPrimaryAccentCompose() {
        return toComposeColor(MaterialYouColorEngine.getPrimaryAccent());
    }

    // ---- Material 3 Switch Colors (all 16 SwitchColors slots) ----

    public static long getM3SwitchColorCompose(int slot) {
        boolean light = MaterialYouColorEngine.isLightMode();
        int primary = MaterialYouColorEngine.getPrimaryAccent();
        int onPrimary = MaterialYouColorEngine.getOnPrimary();
        int onSurface = MaterialYouColorEngine.getOnSurface();
        int surfaceHighest = MaterialYouColorEngine.getSurfaceContainerHighest();
        int surfaceBase = MaterialYouColorEngine.getSurfaceBase();
        int outline = MaterialYouColorEngine.getOutline();
        int uncheckedTrack = light
                ? surfaceHighest
                : MaterialYouColorEngine.blendRgb(
                        surfaceBase,
                        MaterialYouColorEngine.getSurfaceContainer(),
                        0.7f
                );

        int argb;
        switch (slot) {
            case 0: // checkedThumbColor
                argb = onPrimary;
                break;
            case 1: // checkedTrackColor
                argb = primary;
                break;
            case 2: // checkedBorderColor (Transparent)
                return 0L;
            case 3: // checkedIconColor
                argb = primary;
                break;
            case 4: // uncheckedThumbColor
                argb = outline;
                break;
            case 5: // uncheckedTrackColor
                argb = uncheckedTrack;
                break;
            case 6: // uncheckedBorderColor
                argb = outline;
                break;
            case 7: // uncheckedIconColor
                argb = uncheckedTrack;
                break;
            case 8: // disabledCheckedThumbColor
                argb = light ? surfaceBase : MaterialYouColorEngine.blendRgb(surfaceBase, onSurface, 0.38f);
                break;
            case 9: // disabledCheckedTrackColor
                argb = MaterialYouColorEngine.withAlpha(onSurface, 0x1F);
                break;
            case 10: // disabledCheckedBorderColor (Transparent)
                return 0L;
            case 11: // disabledCheckedIconColor
                argb = MaterialYouColorEngine.withAlpha(onSurface, 0x61);
                break;
            case 12: // disabledUncheckedThumbColor
                argb = MaterialYouColorEngine.withAlpha(onSurface, 0x61);
                break;
            case 13: // disabledUncheckedTrackColor
                argb = MaterialYouColorEngine.withAlpha(surfaceHighest, 0x1F);
                break;
            case 14: // disabledUncheckedBorderColor
                argb = MaterialYouColorEngine.withAlpha(onSurface, 0x1F);
                break;
            case 15: // disabledUncheckedIconColor
                argb = MaterialYouColorEngine.withAlpha(surfaceHighest, 0x61);
                break;
            default:
                return 0L;
        }
        return toComposeColor(argb);
    }

    // ---- Android View / Material Dialog / Popup / Adapter Lifecycle Hooks ----

    public static void onBottomSheetDialogStart(Dialog dialog) {
        try {
            ExpressiveBottomSheetStyler.styleBottomSheetDialog(dialog);
        } catch (Throwable ignored) {
        }
    }

    public static void onContextMenuItemBound(Object adapter, Object viewHolder, int position) {
        try {
            ExpressiveBottomSheetStyler.styleContextMenuRow(adapter, viewHolder, position);
        } catch (Throwable ignored) {
        }
    }

    public static void onListPopupWindowBeforeBuild(Object listPopupWindow) {
        try {
            ExpressiveMenuAndDialogStyler.prepareListPopupWindow(listPopupWindow);
        } catch (Throwable ignored) {
        }
    }

    public static void onListPopupWindowAfterBuild(Object listPopupWindow) {
        try {
            ExpressiveMenuAndDialogStyler.styleListPopupDropDown(listPopupWindow);
        } catch (Throwable ignored) {
        }
    }

    public static void onPopupMenuItemView(Object menuAdapter, View itemView, int position) {
        try {
            ExpressiveMenuAndDialogStyler.stylePopupMenuItem(menuAdapter, itemView, position);
        } catch (Throwable ignored) {
        }
    }

    public static void onAlertControllerInstalled(Object alertController) {
        try {
            ExpressiveMenuAndDialogStyler.styleAlertController(alertController);
        } catch (Throwable ignored) {
        }
    }

    private static final Set<Dialog> OPEN_SHEETS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /**
     * Finds the Compose bottom sheet dialog hosting {@code content}, or {@code null}.
     * Ported from memehammad/CiderTidal (GPL-3.0).
     */
    public static Dialog findSheetOf(View content) {
        View root = content != null ? content.getRootView() : null;
        if (root == null) {
            return null;
        }
        synchronized (OPEN_SHEETS) {
            for (Dialog d : OPEN_SHEETS) {
                Window w = d != null ? d.getWindow() : null;
                if (w != null && w.peekDecorView() == root) {
                    return d;
                }
            }
        }
        return null;
    }

    /**
     * Clears backdrop blur/dim on full-screen sheet windows so the GPU does not blur hidden content.
     * Ported from memehammad/CiderTidal (GPL-3.0).
     */
    public static void clearBackdrop(Dialog dialog) {
        Window window = dialog != null ? dialog.getWindow() : null;
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.flags &= ~(WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                | WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        lp.dimAmount = 0f;
        window.setAttributes(lp);
    }

    public static void onComposeBottomSheetWindowCreated(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        OPEN_SHEETS.add(dialog);
        try {
            Window window = dialog.getWindow();
            MaterialYouColorEngine.installTouchTracker(window);
            if (window != null
                    && dev.materialtidal.extension.tidal.navbar.ExpressiveScaffoldBridge.isPendingInstantSheetSnap()) {
                window.setWindowAnimations(0);
            }
            if (!MaterialYouConfig.isExpressiveSheetsEnabled()) {
                return;
            }
            float density = dialog.getContext().getResources().getDisplayMetrics().density;
            ExpressiveBlurKit.applyWindowBackdropBlur(window, 22, 0, 0.36f, 0.65f, density);
            MaterialYouColorEngine.applySystemBarAppearance(window, MaterialYouColorEngine.isLightMode(dialog.getContext()));
        } catch (Throwable ignored) {
        }
    }

    public static void onComposeDialogWindowCreated(Dialog dialog) {
        if (dialog == null || !MaterialYouConfig.isExpressiveDialogsEnabled()) {
            return;
        }
        try {
            Window window = dialog.getWindow();
            MaterialYouColorEngine.installTouchTracker(window);
            float density = dialog.getContext().getResources().getDisplayMetrics().density;
            ExpressiveBlurKit.applyWindowBackdropBlur(window, 18, 0, 0.45f, 0.65f, density);
            MaterialYouColorEngine.applySystemBarAppearance(window, MaterialYouColorEngine.isLightMode(dialog.getContext()));
        } catch (Throwable ignored) {
        }
    }
}
