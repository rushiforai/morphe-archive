package dev.jason.gboardpatches.extension.advancedvoice;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardSpeechServicesNavigationSourceTest {
    @Test public void activityOpensOfficialSpeechAppsWithStoreAndToastFallbacks() throws Exception {
        String activity = new String(Files.readAllBytes(repositoryRoot().resolve("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsActivity.java")), StandardCharsets.UTF_8);
        assertContainsAll(activity, "public void openSpeechRecognitionAndSynthesisStoreListing()", "public void openLiveTranscribeLanguageManager()");
        assertContainsAll(activity, "com.google.android.tts", "com.google.audio.hearing.visualization.accessibility.scribe");
        assertContainsAll(activity, "getLaunchIntentForPackage(", "market://details?id=", "com.android.vending");
        assertContainsAll(activity, "https://play.google.com/store/apps/details?id=com.google.android.tts", "tryStartActivity(", "showSafeToast(");
        assertContainsAll(activity, "GboardSettingsText.get(");
        assertContainsNone(activity, "getString(R.string.gboard_patches_advanced_voice_speech_services_open_failed)");
        assertContainsNone(activity, "getString(R.string.gboard_patches_advanced_voice_live_transcribe_open_failed)");
        assertContainsNone(activity, "com.google.recognition.action.DOWNLOAD_LANGUAGE", "su -c");
    }
    @Test public void navigationFailureToastCannotEscapeIntoTheHostApp() throws Exception {
        String activity = new String(Files.readAllBytes(repositoryRoot().resolve("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsActivity.java")), StandardCharsets.UTF_8);
        int helperStart = activity.indexOf("private void showSafeToast("); assertTrue("safe toast helper must exist", helperStart >= 0);
        int helperEnd = activity.indexOf("\n    }", helperStart);
        assertTrue("safe toast helper must have a body", helperEnd > helperStart); String helper = activity.substring(helperStart, helperEnd);
        assertContainsAll(helper, "try {", "catch (Throwable", "GboardSettingsText.get(", "Toast.makeText(");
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
