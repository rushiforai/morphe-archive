package dev.jason.gboardpatches.extension.settingshomepage;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardSettingsHomepageSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches", VALUE_UNUSED = "__unused__";
    private static final long TRIAL_SCREEN_REFRESH_INTERVAL_MS = 1000L;

    private String headerBadge = "Rambler Bangla", entryTitle = "Settings Style", entrySummary = "Switch between new or legacy settings layout.";
    private String headerSummary = "Control whether Gboard settings use the new or legacy settings experience. Reopen Gboard settings after changing this option.";
    private String errorTitle = "Settings homepage unavailable", errorSummary = "The homepage selector failed to load. Reopen Gboard settings and try again.";
    private String safetyTitle = "Compatibility safeguard", recoveryTitle = "Crash safeguard", trialTitle = "Trial window";
    private String titleMode = "Settings style", titleCurrent = "Current active style";
    private String labelAuto = "Auto", labelNew = "New", labelLegacy = "Legacy", sectionStyle = "Style", sectionCurrentState = "Current state";

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.PALETTE; }
    @Override public String getEntryTone() { return "pink"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }

    @Override public String getEntryBadge(Context c) {
        SharedPreferences p = GboardPatchesSettings.preferencesOrNull(c); if (p == null) return null;
        String m = GboardSettingsHomepageSettings.readMode(p);
        return GboardSettingsHomepageSettings.MODE_FORCE_NEW.equals(m) ? labelNew : (GboardSettingsHomepageSettings.MODE_FORCE_LEGACY.equals(m) ? labelLegacy : labelAuto);
    }

    @Override public boolean isAvailable(Context c) {
        initializeText(c); return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_SETTINGS_HOMEPAGE);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context c = host.getContext(); initializeText(c);
            SharedPreferences prefs = GboardSettingsHomepageSettings.preferences(c);
            GboardSettingsHomepageSettings.ensureDefaults(prefs); GboardSettingsHomepageSettings.expireForceNewTrialIfNeeded(prefs);
            String mode = GboardSettingsHomepageSettings.readMode(prefs), activeLabel = GboardSettingsHomepageSettings.isCurrentHomepageNew(c) ? labelNew : labelLegacy;
            boolean supported = GboardSettingsHomepageSettings.isForceNewSupported(c), recovery = GboardSettingsHomepageSettings.isForceNewCrashRecoveryActive(prefs);
            boolean expired = GboardSettingsHomepageSettings.isForceNewTrialExpired(prefs) || GboardSettingsHomepageSettings.isForceNewTrialWindowExpired(prefs);
            boolean armed = GboardSettingsHomepageSettings.isForceNewTrialArmed(prefs) && !expired;
            long remSec = GboardSettingsHomepageSettings.readForceNewTrialRemainingSeconds(prefs);
            var preview = new GboardPatchesSettingsContract.PreviewSpec(titleMode, "", GboardPatchesSettingsContract.PreviewLayout.STACKED,
                    new GboardPatchesSettingsContract.PreviewImage("settings-previews/settingshomepage/settings_style_new.jpg", GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_preview_new)),
                    new GboardPatchesSettingsContract.PreviewImage("settings-previews/settingshomepage/settings_style_legacy.jpg", GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_preview_legacy)));
            List<GboardPatchesSettingsContract.StatusBlock> blocks = new ArrayList<>();
            if (GboardSettingsHomepageSettings.MODE_FORCE_NEW.equals(mode)) {
                if (!supported) addWarn(blocks, safetyTitle, GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_safeguard_summary));
                if (armed) addWarn(blocks, trialTitle, GboardSettingsText.format(c, R.string.gboard_patches_settings_homepage_trial_armed_summary, remSec));
                if (recovery) addWarn(blocks, recoveryTitle, GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_recovery_summary));
                if (expired) addWarn(blocks, trialTitle, GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_trial_expired_summary));
            }
            return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, headerSummary, blocks, Arrays.asList(
                    new GboardPatchesSettingsContract.Section(sectionStyle, Collections.singletonList(new GboardPatchesSettingsContract.SelectorRow(
                            titleMode, modeSummary(c, mode, supported, recovery, armed, expired), modeLabel(c, mode, recovery, armed, expired), true, () -> showModeDialog(host, prefs), preview))),
                    new GboardPatchesSettingsContract.Section(sectionCurrentState, Collections.singletonList(new GboardPatchesSettingsContract.DetailRow(
                            titleCurrent, currentHomepageSummary(c, activeLabel, mode, supported, recovery, armed, expired), true)))),
                    armed ? GboardPatchesSettingsContract.RefreshPolicy.liveStatusOnly(TRIAL_SCREEN_REFRESH_INTERVAL_MS) : GboardPatchesSettingsContract.RefreshPolicy.none());
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render settings homepage feature", throwable);
            return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, headerSummary,
                    Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
        }
    }

    private static void addWarn(List<GboardPatchesSettingsContract.StatusBlock> b, String t, String s) {
        b.add(new GboardPatchesSettingsContract.StatusBlock(t, s, GboardPatchesSettingsContract.StatusTone.WARNING));
    }

    private void showModeDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences prefs) {
        GboardPatchesSettingsContract.showChoiceDialog(host, titleMode, new String[] { labelAuto, labelNew, labelLegacy },
                new String[] { GboardSettingsHomepageSettings.MODE_AUTO, GboardSettingsHomepageSettings.MODE_FORCE_NEW, GboardSettingsHomepageSettings.MODE_FORCE_LEGACY },
                GboardSettingsHomepageSettings.readMode(prefs), VALUE_UNUSED, () -> {}, v -> GboardSettingsHomepageSettings.writeMode(host.getContext(), v));
    }

    private String modeLabel(Context c, String mode, boolean rec, boolean arm, boolean exp) {
        if (!GboardSettingsHomepageSettings.MODE_FORCE_NEW.equals(mode)) return GboardSettingsHomepageSettings.MODE_FORCE_LEGACY.equals(mode) ? labelLegacy : labelAuto;
        if (rec) return GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_mode_new_recovered);
        if (exp) return GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_mode_new_expired);
        return arm ? GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_mode_new_armed) : labelNew;
    }

    private String modeSummary(Context c, String mode, boolean sup, boolean rec, boolean arm, boolean exp) {
        if (!GboardSettingsHomepageSettings.MODE_FORCE_NEW.equals(mode)) {
            return GboardSettingsText.get(c, GboardSettingsHomepageSettings.MODE_FORCE_LEGACY.equals(mode)
                    ? R.string.gboard_patches_settings_homepage_mode_summary_legacy : R.string.gboard_patches_settings_homepage_mode_summary_auto);
        }
        int id = rec ? R.string.gboard_patches_settings_homepage_mode_summary_new_recovered : (exp ? R.string.gboard_patches_settings_homepage_mode_summary_new_expired
                : (arm ? R.string.gboard_patches_settings_homepage_mode_summary_new_armed
                        : (sup ? R.string.gboard_patches_settings_homepage_mode_summary_new : R.string.gboard_patches_settings_homepage_mode_summary_new_guarded)));
        return GboardSettingsText.get(c, id);
    }

    private String currentHomepageSummary(Context c, String activeLabel, String mode, boolean sup, boolean rec, boolean arm, boolean exp) {
        if (GboardSettingsHomepageSettings.MODE_FORCE_NEW.equals(mode)) {
            if (rec || exp) return GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_current_summary_guarded);
            if (arm) return GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_current_summary_queued);
            if (!sup) return GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_current_summary_protected);
        }
        return GboardSettingsText.format(c, R.string.gboard_patches_settings_homepage_current_summary_default, activeLabel);
    }

    private void initializeText(Context c) {
        headerBadge = GboardSettingsText.get(c, R.string.gboard_patches_header_badge); entryTitle = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_title);
        entrySummary = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_summary); headerSummary = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_header_summary);
        errorTitle = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_error_title); errorSummary = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_error_summary);
        safetyTitle = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_safeguard_title); recoveryTitle = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_recovery_title);
        trialTitle = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_trial_title); titleMode = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_mode_title);
        titleCurrent = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_current_title); labelAuto = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_label_auto);
        labelNew = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_label_new); labelLegacy = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_label_legacy);
        sectionStyle = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_section_style); sectionCurrentState = GboardSettingsText.get(c, R.string.gboard_patches_settings_homepage_section_current_state);
    }
}
