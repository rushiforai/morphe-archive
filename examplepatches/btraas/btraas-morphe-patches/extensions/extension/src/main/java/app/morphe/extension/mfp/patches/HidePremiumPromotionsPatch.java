package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.content.Intent;

import java.io.Serializable;
import java.util.Set;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class HidePremiumPromotionsPatch {

    /**
     * Remote feature flags (without the "-android-YYYY-MM" suffix) that show
     * premium promotions, primers, nudges and upsell modals.
     * Flags that gate features, such as paywalls and trial length, are not included.
     */
    private static final String[] PROMO_FLAG_PREFIXES = {
            "premium-promo-",
            "premium-home-",
            "primer-spoke-everywhere-",
            "premium-welcome-back-promo-",
            "premium-food-logging-modal-",
            "premium-logging-nudges-",
            "premium-plus-post-reg-",
            "premium-plus-country-change-dialog-",
            "meal-planner-premium-primer-",
            "meal-planner-instacart-promo-",
            "plan-tab-upsell-modal-",
            "braze-promo-direct-purchase-",
    };

    /**
     * Upsell entry points that open automatically, not from a user tap.
     */
    private static final Set<String> AUTOMATIC_ENTRY_POINTS = Set.of(
            "NEW_USER",
            "PREMIUM_INTERSTITIAL",
            "INTERSTITIAL_LAUNCH",
            "WELCOME_BACK",
            "SECOND_SESSION",
            "PREMIUM_NUDGE",
            "FOOD_LOG_NUDGE",
            "DIARY_DAY_COMPLETE"
    );

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    private static boolean hidePromotions() {
        try {
            return Settings.HIDE_PREMIUM_PROMOTIONS.get();
        } catch (Exception ex) {
            return true;
        }
    }

    static boolean isPromoFlag(String flagName) {
        if (!isPatchIncluded() || !hidePromotions()) return false;
        for (String prefix : PROMO_FLAG_PREFIXES) {
            if (flagName.startsWith(prefix)) return true;
        }
        return false;
    }

    public static boolean hidePremiumFeatures() {
        try {
            return isPatchIncluded() && Settings.HIDE_PREMIUM_FEATURES.get();
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Injection point. Called with the Goals screen rows before they are shown.
     *
     * @return The rows without the ones locked behind premium (marked with a crown icon).
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static java.util.List filterLockedGoalRows(java.util.List rows) {
        if (rows == null || !hidePremiumFeatures()) return rows;
        try {
            int crown = app.morphe.extension.shared.ResourceUtils.getDrawableIdentifier("ic_crown");
            if (crown == 0) return rows;
            java.util.List result = new java.util.ArrayList();
            for (Object row : rows) {
                if (!hasIntField(row, crown)) result.add(row);
            }
            return result;
        } catch (Exception ex) {
            Logger.printException(() -> "filterLockedGoalRows failure", ex);
            return rows;
        }
    }

    private static boolean hasIntField(Object object, int value) throws IllegalAccessException {
        for (Class<?> c = object.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                if (field.getType() != int.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getInt(object) == value) return true;
            }
        }
        return false;
    }

    /**
     * Injection point. Called at the start of the "Foods Highest in ..." card shown to
     * non premium users (Nutrition screen), which advertises "Analyze My Foods".
     *
     * @return If the card should not be shown.
     */
    public static boolean hideFoodsHighestCard() {
        return hidePremiumFeatures();
    }

    /**
     * Injection point. Macronutrients editor: goes back to the Percentage page after a swipe
     * to the locked Grams page. Runs after the page change, which can't be undone while it
     * is still being delivered.
     *
     * @param selectPageMethod the editor's method that selects a page and updates its menu.
     */
    public static void selectFirstMacroPage(android.app.Activity activity, String selectPageMethod) {
        activity.getWindow().getDecorView().post(() -> {
            try {
                java.lang.reflect.Method method = activity.getClass().getDeclaredMethod(selectPageMethod, int.class);
                method.setAccessible(true);
                method.invoke(activity, 0);
            } catch (Exception ex) {
                Logger.printException(() -> "selectFirstMacroPage failure", ex);
            }
        });
    }

    /**
     * Injection point. Progress tab header "Export" button (a premium feature).
     */
    public static boolean hideProgressExport() {
        return hidePremiumFeatures();
    }

    /**
     * Injection point. Replaces WindowManager.addView() for feature highlight pop-ups
     * ("Timestamps for Food Entries. ... Go Premium" on Add Food). The highlight is added
     * hidden and not touchable, so the app can still remove it later.
     */
    public static void addFeatureHighlight(android.view.WindowManager windowManager,
                                           android.view.View view,
                                           android.view.ViewGroup.LayoutParams params) {
        // Only the food entry time highlight is added here, and it advertises premium.
        if (hidePromotions() && params instanceof android.view.WindowManager.LayoutParams) {
            android.view.WindowManager.LayoutParams windowParams =
                    (android.view.WindowManager.LayoutParams) params;
            windowParams.flags |= android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    | android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            windowParams.width = 0;
            windowParams.height = 0;
            view.setVisibility(android.view.View.GONE);
        }
        windowManager.addView(view, params);
    }

    private static java.util.Set<String> exportLabels;

    /**
     * Injection point. Called at the start of the "Go Premium" button composables.
     *
     * @return If the button should not be shown.
     */
    public static boolean hideGoPremiumButton() {
        return hidePromotions();
    }

    /**
     * Injection point. More menu: removes the "Go Premium" and free trial rows.
     * Premium subscribers keep their subscription row.
     */
    public static void removeGoPremiumMenuItems(java.util.List<?> items) {
        if (items == null || !hidePromotions()) return;
        try {
            java.util.Iterator<?> iterator = items.iterator();
            while (iterator.hasNext()) {
                Object item = iterator.next();
                if (!(item instanceof Enum)) continue;
                String name = ((Enum<?>) item).name();
                if (name.equals("PREMIUM_GO") || name.equals("PREMIUM_FREE_TRIAL")) iterator.remove();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "removeGoPremiumMenuItems failure", ex);
        }
    }

    private static volatile boolean customDailyGoalsUnlocked = true;

    /**
     * Injection point. Calorie and Macro Goals: whether custom daily goals are unlocked.
     */
    public static void setCustomDailyGoalsUnlocked(boolean unlocked) {
        customDailyGoalsUnlocked = unlocked;
    }

    /**
     * Injection point. Calorie and Macro Goals: removes the "Custom Daily Goals" section,
     * the "Craving flexibility? Add a daily goal!" premium card, when the feature is locked.
     */
    public static void filterCustomDailyGoalsSection(java.util.List<?> rows) {
        if (rows == null || customDailyGoalsUnlocked || !hidePromotions()) return;
        try {
            rows.clear();
        } catch (Exception ex) {
            Logger.printException(() -> "filterCustomDailyGoalsSection failure", ex);
        }
    }

    /**
     * Injection point. Called with the "user is premium" value the Goals screen uses
     * to decide if it shows its "Go Premium. Get Results" footer.
     * Only affects that footer, not the premium status of the user.
     *
     * @return True to not show the footer.
     */
    public static boolean hideGoalsPremiumFooter(boolean isPremium) {
        return isPremium || hidePromotions();
    }

    /**
     * Injection point. Called after the upsell screen is created.
     *
     * @return If the screen was opened automatically and should be closed.
     */
    public static boolean closeAutomaticUpsell(Activity activity) {
        try {
            if (!hidePromotions()) return false;
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Serializable entryPoint = intent.getSerializableExtra("entry_point");
            if (entryPoint instanceof Enum<?> && AUTOMATIC_ENTRY_POINTS.contains(((Enum<?>) entryPoint).name())) {
                Logger.printDebug(() -> "Closing automatic upsell: " + entryPoint);
                activity.finish();
                activity.overridePendingTransition(0, 0);
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "closeAutomaticUpsell failure", ex);
        }
        return false;
    }
}
