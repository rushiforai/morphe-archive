package dev.jason.gboardpatches.extension.advancedvoice;

import android.content.*;
import android.content.res.Configuration;
import android.os.Build;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardAdvancedVoiceSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches",
            APKMIRROR_DOWNLOAD_URL = "https://www.apkmirror.com/apk/google-inc/gboard/gboard-the-google-keyboard-18-5-4-993608717-release/gboard-the-google-keyboard-18-5-4-993608717-release-arm64-v8a-2-android-apk-download/",
            ADVANCED_VOICE_GITHUB_URL = "https://github.com/muhib-karim/Rambler-Bangla";
    private final Context textContext;

    public GboardAdvancedVoiceSettingsFeature(Context context) { this.textContext = context; }
    private String t(int id) { return GboardSettingsText.get(textContext, id); }
    @Override public String getEntryTitle() { return t(R.string.gboard_patches_advanced_voice_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_advanced_voice_summary); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_ADVANCED_VOICE_TYPING);
    }
    @Override public boolean requiresOfflineSpeechLanguages() {
        return true;
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            Context context = host.getContext();
            SharedPreferences prefs = GboardAdvancedVoiceSettings.preferences(context);
            GboardAdvancedVoiceSettings.ensureDefaults(prefs);
            boolean en = GboardAdvancedVoiceSettings.readEnabled(prefs), zhTw = GboardAdvancedVoiceSettings.readZhTwPunctuationEnabled(prefs);
            var payloadDetection = GboardDictationPayloadDetector.detect(context, targetPackageNames(context));
            var speechStatus = GboardSpeechServicesDetector.detect(context);
            var offlineLangs = host.getOfflineSpeechLanguages();
            Log.i(TAG, "Loaded Advanced Voice Typing enabled=" + en + ", zhTwPunctuationEnabled=" + zhTw + ", payloadStatus="
                    + payloadDetection.getStatus() + ", payloadPackage=" + payloadDetection.getPackageName() + ", speechServicesStatus="
                    + speechStatus + ", offlineSpeechLanguagesStatus=" + (offlineLangs == null ? "null" : offlineLangs.getStatus()));

            List<GboardPatchesSettingsContract.Row> behaviorRows = Arrays.asList(
                    new GboardPatchesSettingsContract.ToggleRow(t(R.string.gboard_patches_advanced_voice_enabled_title),
                            t(R.string.gboard_patches_advanced_voice_enabled_summary), true, en, v -> {
                                try { GboardAdvancedVoiceSettings.writeEnabled(context, v); Log.i(TAG, "Saved Advanced Voice Typing enabled=" + v); }
                                catch (Throwable f) { Log.w(TAG, "Failed to save enhanced voice typing state", f); }
                                refreshSafely(host);
                            }).setRestartRequired(GboardAdvancedVoiceSettings.PREF_KEY_ENABLED),
                    new GboardPatchesSettingsContract.ToggleRow(t(R.string.gboard_patches_advanced_voice_zh_tw_punctuation_title),
                            t(R.string.gboard_patches_advanced_voice_zh_tw_punctuation_summary), en, zhTw, v -> {
                                try { GboardAdvancedVoiceSettings.writeZhTwPunctuationEnabled(context, v); Log.i(TAG, "Saved zh-TW punctuation enabled=" + v); }
                                catch (Throwable f) { Log.w(TAG, "Failed to save zh-TW punctuation state", f); }
                            }).setRestartRequired(GboardAdvancedVoiceSettings.PREF_KEY_ZH_TW_PUNCTUATION_ENABLED));

            String modesTitle = t(R.string.gboard_patches_advanced_voice_modes_title);
            String[] g;
            List<GboardPatchesSettingsContract.Row> informationRows = Arrays.asList(
                    new GboardPatchesSettingsContract.DetailRow(modesTitle, t(R.string.gboard_patches_advanced_voice_modes_summary), true),
                    new GboardPatchesSettingsContract.DetailRow((g = buildPayloadGuidance(payloadDetection))[0], g[1], true),
                    new GboardPatchesSettingsContract.CommandRow(g[2], g[3], true,
                            () -> GboardPatchesSettingsContract.openExternalUrl(host, APKMIRROR_DOWNLOAD_URL)));

            String sectionOfflineSpeechModel = t(R.string.gboard_patches_advanced_voice_section_offline_speech_model),
                    sectionSupportedLanguages = t(R.string.gboard_patches_advanced_voice_section_supported_languages);
            List<GboardPatchesSettingsContract.Row> offlineRows = Arrays.asList(
                    new GboardPatchesSettingsContract.CommandRow(t(speechStatus == GboardSpeechServicesDetector.Status.PRESENT
                            ? R.string.gboard_patches_advanced_voice_speech_services_present_title
                            : speechStatus == GboardSpeechServicesDetector.Status.ABSENT
                                    ? R.string.gboard_patches_advanced_voice_speech_services_absent_title
                                    : R.string.gboard_patches_advanced_voice_speech_services_unknown_title),
                            t(R.string.gboard_patches_advanced_voice_speech_services_status_summary), true,
                            () -> GboardPatchesSettingsContract.openSpeechRecognitionAndSynthesisStoreListing(host)),
                    new GboardPatchesSettingsContract.DetailRow(t(R.string.gboard_patches_advanced_voice_downloaded_languages_title),
                            downloadedLanguagesSummary(context, offlineLangs), true),
                    new GboardPatchesSettingsContract.CommandRow(t(R.string.gboard_patches_advanced_voice_live_transcribe_manage_title),
                            t(R.string.gboard_patches_advanced_voice_live_transcribe_manage_summary), true,
                            () -> GboardPatchesSettingsContract.openLiveTranscribeLanguageManager(host)));
            List<GboardPatchesSettingsContract.Row> supportedRows = Collections.singletonList(
                    new GboardPatchesSettingsContract.DetailRow(t(R.string.gboard_patches_advanced_voice_supported_languages_title),
                            t(R.string.gboard_patches_advanced_voice_supported_languages_summary), true));
            List<GboardPatchesSettingsContract.Row> githubStarRows = Collections.singletonList(
                    new GboardPatchesSettingsContract.CommandRow(t(R.string.gboard_patches_advanced_voice_github_star_title),
                            t(R.string.gboard_patches_advanced_voice_github_star_summary), true,
                            () -> GboardPatchesSettingsContract.openExternalUrl(host, ADVANCED_VOICE_GITHUB_URL)));

            return new GboardPatchesSettingsContract.Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge),
                    getEntryTitle(), t(R.string.gboard_patches_advanced_voice_header_summary), Collections.emptyList(), Arrays.asList(
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_advanced_voice_section_behavior), behaviorRows),
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_advanced_voice_section_information), informationRows),
                            new GboardPatchesSettingsContract.Section(sectionOfflineSpeechModel, offlineRows),
                            new GboardPatchesSettingsContract.Section(sectionSupportedLanguages, supportedRows),
                            new GboardPatchesSettingsContract.Section(null, githubStarRows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) { Log.w(TAG, "Failed to render Advanced Voice Typing settings screen", throwable); return buildErrorScreen(); }
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge),
                getEntryTitle(), t(R.string.gboard_patches_advanced_voice_header_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        t(R.string.gboard_patches_advanced_voice_error_title),
                        t(R.string.gboard_patches_advanced_voice_error_summary), GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private void refreshSafely(GboardPatchesSettingsContract.FeatureHost host) {
        try { GboardPatchesSettingsContract.refresh(host); } catch (Throwable f) { Log.w(TAG, "Failed to refresh Advanced Voice Typing settings", f); }
    }

    private String[] buildPayloadGuidance(GboardDictationPayloadDetector.Detection d) {
        boolean knownPkg = d != null && d.getPackageName() != null;
        if (knownPkg && d.getStatus() == GboardDictationPayloadDetector.Status.PRESENT) {
            return new String[]{t(R.string.gboard_patches_advanced_voice_payload_present_title),
                    String.format(t(R.string.gboard_patches_advanced_voice_payload_present_summary), d.getPackageName()),
                    t(R.string.gboard_patches_advanced_voice_payload_present_requirement_title),
                    t(R.string.gboard_patches_advanced_voice_payload_present_requirement_summary)};
        }
        if (knownPkg && d.getStatus() == GboardDictationPayloadDetector.Status.ABSENT) {
            return new String[]{t(R.string.gboard_patches_advanced_voice_payload_absent_title),
                    String.format(t(R.string.gboard_patches_advanced_voice_payload_absent_summary), d.getPackageName()),
                    t(R.string.gboard_patches_advanced_voice_payload_absent_requirement_title),
                    t(R.string.gboard_patches_advanced_voice_payload_absent_requirement_summary)};
        }
        return new String[]{t(R.string.gboard_patches_advanced_voice_payload_unknown_title),
                t(R.string.gboard_patches_advanced_voice_payload_unknown_summary),
                t(R.string.gboard_patches_advanced_voice_payload_unknown_requirement_title),
                t(R.string.gboard_patches_advanced_voice_payload_unknown_requirement_summary)};
    }

    private String downloadedLanguagesSummary(Context ctx, GboardPatchesSettingsContract.OfflineSpeechLanguages langs) {
        if (langs == null) return t(R.string.gboard_patches_advanced_voice_downloaded_languages_error_summary);
        return switch (langs.getStatus()) {
            case LOADING -> t(R.string.gboard_patches_advanced_voice_downloaded_languages_loading_summary);
            case UNSUPPORTED -> t(R.string.gboard_patches_advanced_voice_downloaded_languages_unsupported_summary);
            case UNAVAILABLE -> t(R.string.gboard_patches_advanced_voice_downloaded_languages_unavailable_summary);
            case ERROR -> t(R.string.gboard_patches_advanced_voice_downloaded_languages_error_summary);
            default -> {
                List<String> names = GboardOfflineSpeechLanguageFormatter.format(langs.getLanguageTags(), displayLocale(ctx));
                yield names.isEmpty() ? t(R.string.gboard_patches_advanced_voice_downloaded_languages_empty_summary)
                        : String.join(t(R.string.gboard_patches_advanced_voice_downloaded_languages_separator), names);
            }
        };
    }

    private static Locale displayLocale(Context ctx) {
        if (ctx == null || ctx.getResources() == null || ctx.getResources().getConfiguration() == null) return Locale.getDefault();
        Configuration configuration = ctx.getResources().getConfiguration();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) return configuration.getLocales().isEmpty() ? Locale.getDefault() : configuration.getLocales().get(0);
        return configuration.locale == null ? Locale.getDefault() : configuration.locale;
    }

    private static List<String> targetPackageNames(Context ctx) {
        String pkg = ctx == null ? null : ctx.getPackageName();
        return pkg != null && !pkg.isEmpty() ? Collections.singletonList(pkg) : Collections.emptyList();
    }
}
