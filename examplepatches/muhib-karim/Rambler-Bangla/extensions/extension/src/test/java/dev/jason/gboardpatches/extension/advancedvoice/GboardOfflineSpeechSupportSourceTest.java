package dev.jason.gboardpatches.extension.advancedvoice;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardOfflineSpeechSupportSourceTest {
    @Test public void activityQueriesExplicitSpeechServicesRecognizerAndScopesLifecycle() throws Exception {
        Path root = repositoryRoot();
        String contract = read(root, "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsContract.java");
        String feature = read(root, "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "advancedvoice/GboardAdvancedVoiceSettingsFeature.java");
        String activity = read(root, "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsActivity.java");
        assertContainsAll(contract, "default boolean requiresOfflineSpeechLanguages()", "class OfflineSpeechLanguages", "LOADING", "AVAILABLE");
        assertContainsAll(contract, "UNSUPPORTED", "UNAVAILABLE", "ERROR"); assertTrue(feature.contains("return true;"));
        assertContainsAll(activity, "GoogleTTSRecognitionService", "SpeechRecognizer.createSpeechRecognizer(");
        assertContainsAll(activity, "RecognizerIntent.ACTION_RECOGNIZE_SPEECH", "RecognizerIntent.LANGUAGE_MODEL_FREE_FORM");
        assertContainsAll(activity, "RecognizerIntent.EXTRA_PREFER_OFFLINE", "getInstalledOnDeviceLanguages()");
        assertContainsAll(activity, "OFFLINE_SPEECH_LANGUAGE_QUERY_TIMEOUT_MS = 10_000L", "offlineSpeechLanguageQueryGeneration");
        assertContainsAll(activity, "waiting for timeout or a later support result", "refreshOfflineSpeechLanguagesForCurrentFeature();");
        assertContainsAll(activity, "offlineSpeechRecognizer.destroy()"); assertFalse(activity.contains("createOnDeviceSpeechRecognizer("));
    }
    private static String read(Path root, String relativePath) throws Exception {
        return new String(Files.readAllBytes(root.resolve(relativePath)), StandardCharsets.UTF_8).replace("\r\n", "\n");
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
