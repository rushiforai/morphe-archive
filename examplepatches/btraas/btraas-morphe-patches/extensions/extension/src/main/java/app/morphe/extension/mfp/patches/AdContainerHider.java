package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Cleans up View based screens on every layout pass, because the screens show
 * these views again after layout changes:
 * <ul>
 *     <li>Hide ads: collapses ad containers, such as the Measurements footer
 *     ("No Ads. Go Premium.") and the inline ad on Add Food.</li>
 *     <li>Hide premium promotions: dismisses "feature highlight" pop-ups that
 *     advertise premium features, such as the food entry time pop-up on Add Food.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class AdContainerHider implements Application.ActivityLifecycleCallbacks {

    private static final String[] AD_CONTAINER_IDS = {
            "ad_element_container",
            "banner_ads_container",
            "viewInlineAdaptiveAdContainer",
            "adViewDivider",
    };

    private static final String HIGHLIGHT_POSITIVE_ID = "feature_highlight_positive_button";
    private static final String HIGHLIGHT_NEGATIVE_ID = "feature_highlight_negative_button";

    private int[] containerIds;
    private int highlightPositiveId = -1;
    private int highlightNegativeId = -1;

    private static volatile boolean registered;

    /**
     * Registers once, using the application context set by the Morphe extension.
     * Called from the feature flag hook, which runs early at app start.
     */
    static void ensureRegistered() {
        if (registered) return;
        if (!HideAdsPatch.isPatchIncluded() && !HidePremiumPromotionsPatch.isPatchIncluded()) return;
        synchronized (AdContainerHider.class) {
            if (registered) return;
            try {
                Context context = Utils.getContext();
                if (context == null) return;
                Context app = context.getApplicationContext();
                if (app instanceof Application) {
                    ((Application) app).registerActivityLifecycleCallbacks(new AdContainerHider());
                    registered = true;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "AdContainerHider register failure", ex);
            }
        }
    }

    private static boolean hideAds() {
        return HideAdsPatch.isPatchIncluded() && HideAdsPatch.blockBannerAd();
    }

    private static boolean hidePromotions() {
        return HidePremiumPromotionsPatch.isPatchIncluded() && HidePremiumPromotionsPatch.hideGoPremiumButton();
    }

    private int[] getContainerIds() {
        if (containerIds == null) {
            containerIds = new int[AD_CONTAINER_IDS.length];
            for (int i = 0; i < AD_CONTAINER_IDS.length; i++) {
                containerIds[i] = ResourceUtils.getIdIdentifier(AD_CONTAINER_IDS[i]);
            }
        }
        return containerIds;
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (!hideAds() && !hidePromotions() && !HidePremiumPromotionsPatch.hidePremiumFeatures()) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor.getTag(TAG_KEY) != null) return;
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> clean(decor);
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            decor.setTag(TAG_KEY, listener);
            clean(decor);
        } catch (Exception ex) {
            Logger.printException(() -> "AdContainerHider failure", ex);
        }
    }

    // Any unique id works as a view tag key.
    private static final int TAG_KEY = 0x7E0FADC0;

    private void clean(View root) {
        if (hideAds()) {
            for (int id : getContainerIds()) {
                if (id == 0) continue;
                View view = root.findViewById(id);
                if (view != null && view.getVisibility() != View.GONE) {
                    view.setVisibility(View.GONE);
                }
            }
        }

        if (hidePromotions()) {
            dismissPremiumHighlight(root);
        }

        if (HidePremiumPromotionsPatch.hidePremiumFeatures()) {
            hideLockedFeatures(root, root);
            hideLockedGoalColumns(root);
            hideFileExport(root);
            hideLockedMacroTabs(root);
        }
    }

    // region Hide premium features

    private android.graphics.drawable.Drawable.ConstantState[] crownStates;

    private boolean isCrown(android.graphics.drawable.Drawable drawable) {
        if (drawable == null) return false;
        if (crownStates == null) {
            String[] names = {"ic_crown", "ic_crown_no_padding"};
            crownStates = new android.graphics.drawable.Drawable.ConstantState[names.length];
            for (int i = 0; i < names.length; i++) {
                int id = ResourceUtils.getDrawableIdentifier(names[i]);
                if (id == 0) continue;
                try {
                    android.graphics.drawable.Drawable crown = root().getContext().getDrawable(id);
                    crownStates[i] = crown == null ? null : crown.getConstantState();
                } catch (Exception ignored) {
                }
            }
        }
        android.graphics.drawable.Drawable.ConstantState state = drawable.getConstantState();
        if (state == null) return false;
        for (android.graphics.drawable.Drawable.ConstantState crown : crownStates) {
            if (crown != null && crown.equals(state)) return true;
        }
        return false;
    }

    private View rootView;

    private View root() {
        return rootView;
    }

    private boolean showsCrown(View view) {
        if (view instanceof android.widget.ImageView) {
            return isCrown(((android.widget.ImageView) view).getDrawable());
        }
        if (view instanceof TextView) {
            for (android.graphics.drawable.Drawable d : ((TextView) view).getCompoundDrawablesRelative()) {
                if (isCrown(d)) return true;
            }
            for (android.graphics.drawable.Drawable d : ((TextView) view).getCompoundDrawables()) {
                if (isCrown(d)) return true;
            }
        }
        return false;
    }

    /**
     * Hides items marked with a premium crown: list rows, full width rows,
     * and single locked columns such as "Carbs" in "Percent of Your Daily Goals".
     */
    private void hideLockedFeatures(View root, View view) {
        rootView = root;
        if (view.getVisibility() == View.GONE) return;
        if (showsCrown(view)) {
            View target = lockedItemFor(root, view);
            if (target != null) target.setVisibility(View.GONE);
            return;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                hideLockedFeatures(root, group.getChildAt(i));
            }
        }
    }

    private static View lockedItemFor(View root, View crown) {
        int rootWidth = root.getWidth();
        View view = crown;
        while (view.getParent() instanceof View && view != root) {
            View parent = (View) view.getParent();
            String name = idName(view);
            if (name != null && name.startsWith("progress_")) return view;
            if (parent instanceof android.widget.AdapterView
                    || parent.getClass().getName().endsWith("RecyclerView")) {
                return view;
            }
            if (rootWidth > 0 && view.getWidth() >= rootWidth * 0.9f) return view;
            view = parent;
        }
        return null;
    }

    private static String idName(View view) {
        if (view.getId() == View.NO_ID) return null;
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (Exception ex) {
            return null;
        }
    }

    private static final String[] GOAL_COLUMN_IDS = {"progress_carbs", "progress_fat", "progress_protein"};
    private int[] goalColumnIds;

    /**
     * Add Food "Percent of Your Daily Goals": hides macro columns that show a crown
     * instead of a value (locked for non premium users).
     */
    private void hideLockedGoalColumns(View root) {
        if (goalColumnIds == null) {
            goalColumnIds = new int[GOAL_COLUMN_IDS.length];
            for (int i = 0; i < GOAL_COLUMN_IDS.length; i++) {
                goalColumnIds[i] = ResourceUtils.getIdIdentifier(GOAL_COLUMN_IDS[i]);
            }
        }
        for (int id : goalColumnIds) {
            if (id == 0) continue;
            View column = root.findViewById(id);
            if (column != null && column.getVisibility() != View.GONE && showsImage(column)) {
                column.setVisibility(View.GONE);
            }
        }
    }

    private static boolean showsImage(View view) {
        if (view instanceof android.widget.ImageView) {
            return view.getVisibility() == View.VISIBLE
                    && ((android.widget.ImageView) view).getDrawable() != null;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (showsImage(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private int macroTabsId = -1;
    private int macroPagerId;

    /**
     * Macronutrients goal editor: hides the Percentage / Grams tabs when Grams
     * is locked (its label then ends with a crown image). The locked Grams page can't be opened
     * by swiping, so only Percentage is left.
     */
    private void hideLockedMacroTabs(View root) {
        if (macroTabsId == -1) {
            macroTabsId = ResourceUtils.getIdIdentifier("tabLayout");
            macroPagerId = ResourceUtils.getIdIdentifier("pagerMacros");
        }
        if (macroTabsId == 0 || macroPagerId == 0) return;
        if (root.findViewById(macroPagerId) == null) return;
        View tabs = root.findViewById(macroTabsId);
        if (tabs != null && tabs.getVisibility() != View.GONE
                && showsTextImage(tabs)) {
            tabs.setVisibility(View.GONE);
        }
    }

    /** True when a TextView in the view tree shows an image in its text, such as a crown. */
    private static boolean showsTextImage(View view) {
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE) {
            CharSequence text = ((TextView) view).getText();
            if (text instanceof android.text.Spanned) {
                android.text.Spanned spanned = (android.text.Spanned) text;
                if (spanned.getSpans(0, spanned.length(), android.text.style.DynamicDrawableSpan.class).length > 0) {
                    return true;
                }
            }
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (showsTextImage(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private String fileExportLabel;

    /**
     * Hides the "File Export" app bar button (a premium feature).
     */
    private void hideFileExport(View root) {
        if (fileExportLabel == null) {
            int id = ResourceUtils.getStringIdentifier("file_export");
            fileExportLabel = id == 0 ? "" : root.getContext().getString(id);
        }
        if (fileExportLabel.isEmpty()) return;
        java.util.ArrayList<View> found = new java.util.ArrayList<>();
        root.findViewsWithText(found, fileExportLabel, View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        for (View view : found) {
            if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
        }
    }

    // endregion

    /**
     * Presses "No thanks" on feature highlight pop-ups whose action is "Go Premium",
     * so the app records the pop-up as dismissed.
     */
    private void dismissPremiumHighlight(View root) {
        if (highlightPositiveId == -1) {
            highlightPositiveId = ResourceUtils.getIdIdentifier(HIGHLIGHT_POSITIVE_ID);
            highlightNegativeId = ResourceUtils.getIdIdentifier(HIGHLIGHT_NEGATIVE_ID);
        }
        if (highlightPositiveId == 0 || highlightNegativeId == 0) return;

        View positive = root.findViewById(highlightPositiveId);
        if (!(positive instanceof TextView) || !positive.isShown()) return;
        CharSequence text = ((TextView) positive).getText();
        if (text == null || !text.toString().toLowerCase(Locale.ROOT).contains("premium")) return;

        View negative = root.findViewById(highlightNegativeId);
        if (negative != null && negative.isShown()) {
            negative.post(negative::performClick);
        }
    }

    @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
    @Override public void onActivityDestroyed(Activity activity) {}
}
