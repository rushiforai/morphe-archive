package dev.filmcraft.extension.neofilm;

import android.content.Context;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime controller for FilmCraft's Free-only mode.
 *
 * Strictly preserves NeoFilm's real subscription entitlement state: this class
 * passively observes NeoFilm's read-only {@code isProUser} status and never
 * alters or unlocks paid entitlements. When a legitimately purchased Pro
 * entitlement is active, all UI decluttering rules pause automatically.
 */
@SuppressWarnings("unused")
public final class FreeOnlyModeHook {
    private static volatile boolean observedProUser = false;
    private static volatile int cachedProDrawableId = -1;
    private static volatile int observedUserPresetCount = 0;

    private static volatile Method cachedIsProMethod;
    private static volatile Method cachedGetIdMethod;

    private static final Map<Object, Boolean> PRO_BADGE_PAINTERS =
        Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    private static final ThreadLocal<List<?>> LAST_MOOD_STOCKS = new ThreadLocal<List<?>>();

    private FreeOnlyModeHook() {
    }

    /**
     * Passively mirrors NeoFilm's real isProUser value without modifying it.
     */
    public static void observeRealProStatus(boolean isPro) {
        observedProUser = isPro;
    }

    public static boolean isObservedProUser() {
        return observedProUser;
    }

    private static boolean isActive() {
        return FilmCraftConfig.isFreeOnlyPatchInstalled()
            && !observedProUser
            && NeoFilmPrefs.isFreeOnlyMasterEnabled();
    }

    // -------------------------------------------------------------------------
    // Per-feature gates
    // -------------------------------------------------------------------------

    public static boolean shouldHideProPopups() {
        return isActive() && NeoFilmPrefs.isHideProPopups();
    }

    public static boolean shouldHideUpgradeBanners() {
        return isActive() && NeoFilmPrefs.isHideUpgradeBanners();
    }

    public static boolean shouldHideLockedPresets() {
        return isActive() && NeoFilmPrefs.isHideLockedPresets();
    }

    public static boolean shouldHideUnavailableRecipeControls() {
        return isActive() && NeoFilmPrefs.isHideUnavailableRecipeControls();
    }

    public static boolean shouldHideUnavailableDarkroomFeatures() {
        return isActive() && NeoFilmPrefs.isHideUnavailableDarkroomFeatures();
    }

    public static boolean shouldHideUpgradeButtons() {
        return isActive() && NeoFilmPrefs.isHideUpgradeButtons();
    }

    public static boolean shouldRemovePremiumBadges() {
        return isActive() && NeoFilmPrefs.isRemovePremiumBadges();
    }

    public static boolean shouldCollapseEmptySpaces() {
        return isActive() && NeoFilmPrefs.isCollapseEmptySpaces();
    }

    // -------------------------------------------------------------------------
    // Compound UI helpers for clean, low-overhead injected bytecode
    // -------------------------------------------------------------------------

    public static boolean shouldHideSettingsUpgradeRow(boolean isPro) {
        if (isPro) {
            observedProUser = true;
            return false;
        }
        return shouldHideUpgradeButtons();
    }

    public static boolean shouldCollapseUpgradeRowDivider(boolean isPro) {
        return !isPro && shouldHideUpgradeButtons() && shouldCollapseEmptySpaces();
    }

    public static boolean shouldHideStyleTile(boolean isLockedPro) {
        return isLockedPro && shouldHideUpgradeButtons();
    }

    public static boolean shouldCollapseStyleTileSlot(boolean isLockedPro) {
        return isLockedPro && shouldHideUpgradeButtons() && shouldCollapseEmptySpaces();
    }

    public static boolean shouldHideDarkroomMenuFeature(boolean isPro) {
        if (isPro) {
            observedProUser = true;
            return false;
        }
        return shouldHideUnavailableDarkroomFeatures();
    }

    public static boolean shouldHideRecipeImportButton(boolean isPro) {
        if (isPro) {
            observedProUser = true;
            return false;
        }
        return shouldHideUnavailableRecipeControls();
    }

    /**
     * Free users can save 1 custom recipe; once 1 custom preset already exists,
     * tapping Save in Recipe Lab only opens the paywall.
     */
    public static boolean shouldHideRecipeSaveWhenLimitReached() {
        return shouldHideUnavailableRecipeControls() && observedUserPresetCount >= 1;
    }

    public static boolean shouldHideProPillBadge(boolean isPro) {
        if (isPro) {
            observedProUser = true;
            return false;
        }
        return shouldRemovePremiumBadges();
    }

    public static boolean shouldCollapseBadgeSpacer(boolean isPro) {
        return !isPro && shouldRemovePremiumBadges() && shouldCollapseEmptySpaces();
    }

    public static boolean shouldCollapseBatchBadgeSpacer(boolean isProBatchLocked, boolean isExporting) {
        return isProBatchLocked && !isExporting && shouldRemovePremiumBadges() && shouldCollapseEmptySpaces();
    }

    /**
     * Collapses the Camera top-bar Pro upgrade slot and its vertical divider next to
     * the Settings gear for free users so no empty square remains beside Settings.
     */
    public static boolean shouldHideTopBarProSlot(boolean isPro) {
        if (isPro) {
            observedProUser = true;
            return false;
        }
        return shouldHideUpgradeButtons() && shouldCollapseEmptySpaces();
    }

    public static float resolveTopBarProSlotWidth(boolean isPro, float defaultWidthDp) {
        return shouldHideTopBarProSlot(isPro) ? 0.0f : defaultWidthDp;
    }

    // -------------------------------------------------------------------------
    // Dynamic R.drawable.pro Painter tracking (locale-independent, zero hardcoded IDs)
    // -------------------------------------------------------------------------

    public static void onPainterLoaded(int resId, Object painter) {
        onPainterLoaded(NeoFilmPrefs.getAppContext(), resId, painter);
    }

    public static void onPainterLoaded(Context context, int resId, Object painter) {
        if (painter == null || context == null || resId == 0) {
            return;
        }
        try {
            int proId = cachedProDrawableId;
            if (proId == -1) {
                proId = context.getResources().getIdentifier("pro", "drawable", context.getPackageName());
                cachedProDrawableId = proId;
            }
            if (proId != 0 && resId == proId) {
                PRO_BADGE_PAINTERS.put(painter, Boolean.TRUE);
            }
        } catch (Exception ignored) {
        }
    }

    public static boolean shouldSkipProBadgeImage(Object painter) {
        if (painter == null || !shouldRemovePremiumBadges()) {
            return false;
        }
        return Boolean.TRUE.equals(PRO_BADGE_PAINTERS.get(painter));
    }

    // -------------------------------------------------------------------------
    // Film preset list filtering (Camera Film Selector + Darkroom Film Picker)
    // -------------------------------------------------------------------------

    public static List<?> filterFilmStocks(List<?> stocks) {
        if (stocks == null || stocks.isEmpty()) {
            return stocks;
        }
        try {
            // Passively count user-created presets ("user_*") for Recipe Lab limit awareness.
            int userCount = 0;
            for (Object item : stocks) {
                if (item != null && isUserPresetItem(item)) {
                    userCount++;
                }
            }
            observedUserPresetCount = userCount;

            if (!shouldHideLockedPresets()) {
                return stocks;
            }

            List<Object> filtered = new ArrayList<Object>(stocks.size());
            for (Object item : stocks) {
                if (item != null && !isProFilmStock(item)) {
                    filtered.add(item);
                }
            }
            // Safety fallback: never return an empty catalog.
            List<?> result = filtered.isEmpty() ? stocks : filtered;
            LAST_MOOD_STOCKS.set(result);
            return result;
        } catch (Exception ignored) {
            return stocks;
        }
    }

    /**
     * Filters out mood tabs that contain zero visible film stocks once Pro-locked
     * presets are hidden, ensuring no empty mood tabs appear in Film Selector or Darkroom.
     */
    public static List<?> filterAvailableMoods(Object companion, List<?> moods) {
        List<?> stocks = LAST_MOOD_STOCKS.get();
        try {
            if (companion == null || stocks == null || moods == null || moods.isEmpty() || !shouldHideLockedPresets()) {
                return moods;
            }
            Method filterMethod = null;
            for (Method m : companion.getClass().getMethods()) {
                if ("filterStocks".equals(m.getName()) && m.getParameterTypes().length == 2) {
                    filterMethod = m;
                    break;
                }
            }
            if (filterMethod == null) {
                return moods;
            }
            List<Object> nonEmpty = new ArrayList<Object>(moods.size());
            for (Object mood : moods) {
                if (mood == null) {
                    continue;
                }
                if ("ALL".equals(mood.toString())) {
                    nonEmpty.add(mood);
                    continue;
                }
                Object matched = filterMethod.invoke(companion, stocks, mood);
                if (matched instanceof List && !((List<?>) matched).isEmpty()) {
                    nonEmpty.add(mood);
                }
            }
            return nonEmpty.isEmpty() ? moods : nonEmpty;
        } catch (Exception ignored) {
            return moods;
        } finally {
            LAST_MOOD_STOCKS.remove();
        }
    }

    /**
     * Filters Pro-locked style enum entries (CameraBodyFinish, ShutterButtonStyle,
     * LcdCounterStyle, ShutterSoundStyle) out of Settings carousels so hidden Pro
     * tiles leave zero empty boxes or trailing spacing.
     */
    public static List<?> filterProStyleEntries(List<?> entries) {
        if (entries == null || entries.isEmpty() || !shouldHideUpgradeButtons() || !shouldCollapseEmptySpaces()) {
            return entries;
        }
        try {
            List<Object> filtered = new ArrayList<Object>(entries.size());
            for (Object item : entries) {
                if (item != null && !invokeIsPro(item)) {
                    filtered.add(item);
                }
            }
            return filtered.isEmpty() ? entries : filtered;
        } catch (Exception ignored) {
            return entries;
        }
    }

    private static boolean invokeIsPro(Object item) {
        try {
            Method m = item.getClass().getMethod("isPro");
            Object result = m.invoke(item);
            return result instanceof Boolean && ((Boolean) result).booleanValue();
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean isProFilmStock(Object item) {
        try {
            Method m = cachedIsProMethod;
            if (m == null || !m.getDeclaringClass().isInstance(item)) {
                m = item.getClass().getMethod("isPro");
                cachedIsProMethod = m;
            }
            Object result = m.invoke(item);
            return result instanceof Boolean && ((Boolean) result).booleanValue();
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean isUserPresetItem(Object item) {
        try {
            Method m = cachedGetIdMethod;
            if (m == null || !m.getDeclaringClass().isInstance(item)) {
                m = item.getClass().getMethod("getId");
                cachedGetIdMethod = m;
            }
            Object id = m.invoke(item);
            return id instanceof String && ((String) id).startsWith("user_");
        } catch (Exception ignored) {
            return false;
        }
    }
}
