package dev.jason.gboardpatches.extension.advancedvoice;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import dev.jason.gboardpatches.extension.settings.GboardSettingsTextFiles;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardAdvancedVoiceSettingsSourceTest {
    @Test public void settingsFeaturePreservesAcceptedRowsAndGuidance() throws Exception {
        Path root = repositoryRoot();
        String feature = read(root, "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "advancedvoice/GboardAdvancedVoiceSettingsFeature.java");
        String keyboardGroup = read(root, "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "keyboard/GboardAiVoiceSettingsGroupFeature.java");
        String availability = read(root, "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesFeatureAvailability.java");
        String settingsText = GboardSettingsTextFiles.englishAndTraditionalChinese();
        assertTrue(keyboardGroup.contains("new GboardAdvancedVoiceSettingsFeature(context)")); int informationRows = feature.indexOf("informationRows =");
        int modesDetailRow = feature.indexOf("modesTitle,", informationRows);
        int payloadGuidance = feature.indexOf("buildPayloadGuidance(", informationRows);
        assertTrue("modes detail row must lead the information section", informationRows > 0 && modesDetailRow > informationRows && payloadGuidance > modesDetailRow);
        assertContainsAll(settingsText);
        assertContainsAll(settingsText, "Voice typing has three modes: Standard, Standard - Advanced features " + "(colorful microphone), and Rambler.");
        assertContainsAll(settingsText, "語音輸入分為三種：標準、標準-進階功能（彩色麥克風）以及 Rambler。");
        assertEquals(2, count(feature, "new GboardPatchesSettingsContract.ToggleRow("));
        assertEquals(0, count(feature, "new GboardPatchesSettingsContract.SelectorRow("));
        assertEquals(0, count(feature, "GboardPatchesSettingsContract.showChoiceDialog(host"));
        assertFalse("Rambler Auto Stop belongs in Rambler Enhancements → Dictation & reliability", feature.contains("GboardRamblerAutoStopSettings"));
        assertContainsNone(feature, "GboardAdvancedVoiceSettings.readBackend(", "showBackendDialog(", "saveBackend(");
        assertTrue(feature.contains("refreshSafely(")); assertFalse(feature.contains("BACKEND_RAMBLER"));
        assertContainsAll(feature, "new GboardPatchesSettingsContract.DetailRow(", "new GboardPatchesSettingsContract.CommandRow(");
        assertContainsAll(feature, "GboardDictationPayloadDetector.detect(", "targetPackageNames(context)");
        assertContainsAll(feature, "GboardPatchesSettingsContract.openExternalUrl(host, APKMIRROR_DOWNLOAD_URL)");
        assertContainsAll(feature, "GboardSpeechServicesDetector.detect(context)", "host.getOfflineSpeechLanguages()");
        assertContainsAll(feature, "public boolean requiresOfflineSpeechLanguages()", "GboardOfflineSpeechLanguageFormatter.format(");
        assertContainsAll(feature, "Build.VERSION.SDK_INT >= Build.VERSION_CODES.N", "configuration.locale");
        assertContainsAll(feature, "GboardPatchesSettingsContract.openSpeechRecognitionAndSynthesisStoreListing(" + "host)");
        assertContainsAll(feature, "GboardPatchesSettingsContract.openLiveTranscribeLanguageManager(host)", "sectionOfflineSpeechModel");
        assertContainsAll(feature, "sectionSupportedLanguages", "ADVANCED_VOICE_GITHUB_URL");
        assertContainsAll(feature, "() -> GboardPatchesSettingsContract.openExternalUrl(" + "host, ADVANCED_VOICE_GITHUB_URL)");
        assertTrue(feature.matches("(?s).*new GboardPatchesSettingsContract\\.Section\\(" + "\\s*null,\\s*githubStarRows\\).*"));
        assertTrue(feature.contains("18-5-4-993608717-release-arm64-v8a-2"));
        assertContainsAll(availability, "FEATURE_ADVANCED_VOICE_TYPING", "dev.jason.gboardpatches.feature.advanced_voice_typing");
        assertFalse(settingsText.contains("Experimental Rambler"));
    }
    private static int count(String source, String needle) {
        int result = 0; int offset = 0;
        while ((offset = source.indexOf(needle, offset)) >= 0) { result++; offset += needle.length(); }
        return result;
    }
    private static String read(Path root, String relativePath) throws Exception {
        return new String(Files.readAllBytes(root.resolve(relativePath)), StandardCharsets.UTF_8);
    }
    private static Path repositoryRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("settings.gradle.kts"))) { return current; }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root");
    }
}
