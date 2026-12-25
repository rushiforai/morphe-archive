package app.morphe.extension.mfp.settings.preference;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import app.morphe.extension.mfp.patches.ClassicDashboard;
import app.morphe.extension.mfp.patches.ClassicDiary;
import app.morphe.extension.mfp.patches.CustomWeeklyGoalPatch;
import app.morphe.extension.mfp.patches.HideAdsPatch;
import app.morphe.extension.mfp.patches.HidePremiumPromotionsPatch;
import app.morphe.extension.mfp.patches.HideRecipeSuggestionsPatch;
import app.morphe.extension.mfp.patches.QuickLogPatch;
import app.morphe.extension.mfp.patches.TabBarPatch;
import app.morphe.extension.mfp.patches.TodayLayoutPatch;
import app.morphe.extension.mfp.patches.WeightChart;
import app.morphe.extension.mfp.settings.MorpheSettingsActivity;
import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.Logger;

/**
 * Preference fragment for MyFitnessPal Morphe settings.
 */
@SuppressWarnings("deprecation")
public class MfpPreferenceFragment extends PreferenceFragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            initialize();
        } catch (Exception ex) {
            Logger.printException(() -> "MfpPreferenceFragment initialize failure", ex);
        }
    }

    private void initialize() {
        Context context = getContext();

        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
        setPreferenceScreen(screen);

        String subScreen = getArguments() == null ? null
                : getArguments().getString(MorpheSettingsActivity.EXTRA_SCREEN);
        if (MorpheSettingsActivity.SCREEN_TODAY_LAYOUT.equals(subScreen)) {
            TodayLayoutPreferences.addTo(context, screen);
            return;
        }

        if (TodayLayoutPatch.isPatchIncluded() || ClassicDashboard.isPatchIncluded() || ClassicDiary.isPatchIncluded()) {
            PreferenceCategory layout = new PreferenceCategory(context);
            layout.setTitle("Layout");
            screen.addPreference(layout);
            if (TodayLayoutPatch.isPatchIncluded()) {
                layout.addPreference(TodayLayoutPreferences.createLink(context));
                if (HideRecipeSuggestionsPatch.isPatchIncluded()) {
                    layout.addPreference(switchFor(context, Settings.HIDE_RECIPE_SUGGESTIONS));
                }
            }
            if (ClassicDashboard.isPatchIncluded()) {
                layout.addPreference(switchFor(context, Settings.CLASSIC_DASHBOARD));
            }
            if (ClassicDiary.isPatchIncluded()) {
                layout.addPreference(switchFor(context, Settings.CLASSIC_DIARY));
            }
        }

        if (QuickLogPatch.isPreventDoubleLoggingIncluded() || QuickLogPatch.isUndoIncluded()) {
            PreferenceCategory logging = new PreferenceCategory(context);
            logging.setTitle(str("morphe_mfp_screen_logging_title"));
            screen.addPreference(logging);
            if (QuickLogPatch.isPreventDoubleLoggingIncluded()) {
                logging.addPreference(switchFor(context, Settings.PREVENT_DOUBLE_LOGGING));
            }
            if (QuickLogPatch.isUndoIncluded()) {
                logging.addPreference(switchFor(context, Settings.QUICK_LOG_UNDO));
            }
        }

        if (WeightChart.isPatchIncluded()) {
            PreferenceCategory chart = new PreferenceCategory(context);
            chart.setTitle("Weight chart");
            screen.addPreference(chart);
            chart.addPreference(labelsList(context, Settings.WEIGHT_CHART_Y_LABELS, "Weight labels",
                    "Labels and grid lines on the measurements screen's weight axis"));
            chart.addPreference(labelsList(context, Settings.WEIGHT_CHART_X_LABELS, "Date labels",
                    "Labels on the measurements screen's date axis"));
        }

        if (CustomWeeklyGoalPatch.isPatchIncluded()) {
            PreferenceCategory goals = new PreferenceCategory(context);
            goals.setTitle("Goals");
            screen.addPreference(goals);
            goals.addPreference(switchFor(context, Settings.CUSTOM_WEEKLY_GOAL_OPTIONS));
        }

        if (TabBarPatch.isPatchIncluded()) {
            PreferenceCategory tabBar = new PreferenceCategory(context);
            tabBar.setTitle(str("morphe_mfp_screen_tab_bar_title"));
            screen.addPreference(tabBar);
            tabBar.addPreference(switchFor(context, Settings.TAB_BAR_SHOW_DIARY));
            tabBar.addPreference(switchFor(context, Settings.TAB_BAR_SHOW_PLAN));
            tabBar.addPreference(switchFor(context, Settings.TAB_BAR_SHOW_PROGRESS));
            tabBar.addPreference(switchFor(context, Settings.TAB_BAR_SHOW_ADD_BUTTON));
        }

        if (HideAdsPatch.isPatchIncluded()) {
            PreferenceCategory ads = new PreferenceCategory(context);
            ads.setTitle(str("morphe_mfp_screen_ads_title"));
            screen.addPreference(ads);
            ads.addPreference(switchFor(context, Settings.HIDE_ADS));
        }

        if (HidePremiumPromotionsPatch.isPatchIncluded()) {
            PreferenceCategory premium = new PreferenceCategory(context);
            premium.setTitle(str("morphe_mfp_screen_premium_title"));
            screen.addPreference(premium);
            premium.addPreference(switchFor(context, Settings.HIDE_PREMIUM_PROMOTIONS));
            premium.addPreference(switchFor(context, Settings.HIDE_PREMIUM_FEATURES));
        }
    }

    /** A choice of the number of axis labels, or the app's. */
    private static ListPreference labelsList(Context context, StringSetting setting, String title, String summary) {
        ListPreference pref = new ListPreference(context);
        String[] values = {"0", "3", "4", "5", "6", "8", "10", "12"};
        String[] names = {"App default", "3", "4", "5", "6", "8", "10", "12"};
        pref.setTitle(title);
        pref.setDialogTitle(title);
        pref.setEntries(names);
        pref.setEntryValues(values);
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setValue(setting.get());
        pref.setSummary(summary + ": %s");
        pref.setOnPreferenceChangeListener((preference, value) -> {
            setting.save((String) value);
            ((ListPreference) preference).setValue((String) value);
            return true;
        });
        return pref;
    }

    private static SwitchPreference switchFor(Context context, BooleanSetting setting) {
        SwitchPreference pref = new SwitchPreference(context);
        pref.setTitle(str(setting.key + "_title"));
        pref.setSummary(str(setting.key + "_summary"));
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setChecked(setting.get());
        pref.setOnPreferenceChangeListener((preference, value) -> {
            setting.save((Boolean) value);
            return true;
        });
        return pref;
    }
}
