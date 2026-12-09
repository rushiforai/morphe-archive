package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.backuprestore.GboardBackupRestoreSettingsFeature;
import dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettingsFeature;
import dev.jason.gboardpatches.extension.developeroptions.GboardDeveloperOptionsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAiVoiceSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAtMentionSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardFloatingVoiceToolbarSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardHelpFeedbackSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardAppearanceSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardLayoutSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardToolsSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardLauncherIconSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerCustomInstructionsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerEnhancementsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerUpdatesSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardWaveformAnimationSettingsFeature;
import dev.jason.gboardpatches.extension.lanftp.settings.GboardLanFtpSettingsFeature;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelSettingsFeature;
import dev.jason.gboardpatches.extension.settingshomepage.GboardSettingsHomepageSettingsFeature;
import dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettingsFeature;

public final class GboardPatchesSettingsFeatureRegistry {
    private static final String TAG = "GboardPatches";

    private GboardPatchesSettingsFeatureRegistry() {
    }

    public static List<GboardPatchesSettingsContract.Feature> features(Context context) {
        List<GboardPatchesSettingsContract.Feature> features =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature feature : allFeatures(context)) {
            addIfAvailable(context, features, feature);
        }
        return Collections.unmodifiableList(features);
    }

    /** Every home-page feature in display order, before availability filtering. */
    public static List<GboardPatchesSettingsContract.Feature> allFeatures(Context context) {
        return Collections.unmodifiableList(Arrays.asList(
                // Rambler & Voice
                new GboardRamblerEnhancementsSettingsFeature(context),
                new GboardFloatingVoiceToolbarSettingsFeature(context),
                new GboardWaveformAnimationSettingsFeature(context),
                new GboardRamblerCustomInstructionsSettingsFeature(context),
                new GboardAiVoiceSettingsGroupFeature(context),
                new GboardLanguageModelSettingsFeature(context),
                // Keyboard
                new GboardKeyboardAppearanceSettingsGroupFeature(context),
                new GboardKeyboardLayoutSettingsGroupFeature(context),
                new GboardKeyboardToolsSettingsGroupFeature(context),
                new GboardAtMentionSettingsFeature(context),
                new GboardSwiftKeySettingsFeature(context),
                // Clipboard & Sharing
                new GboardClipboardSettingsFeature(),
                new GboardLanFtpSettingsFeature(context),
                // System & Preferences
                new GboardSettingsHomepageSettingsFeature(),
                new GboardLauncherIconSettingsFeature(context),
                new GboardBackupRestoreSettingsFeature(context),
                new GboardRamblerUpdatesSettingsFeature(context),
                new GboardHelpFeedbackSettingsFeature(context),
                new GboardDeveloperOptionsSettingsFeature(context)));
    }

    private static void addIfAvailable(Context context,
            List<GboardPatchesSettingsContract.Feature> features,
            GboardPatchesSettingsContract.Feature feature) {
        try {
            if (feature.isAvailable(context)) {
                features.add(feature);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to evaluate feature availability: " + feature.getClass().getName(),
                    throwable);
        }
    }
}
