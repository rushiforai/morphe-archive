// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.mlkit.messages;

import static app.edbfi.behaviour.mlkit.messages.MlKitMessages.NOT_ML_KIT;
import static app.edbfi.behaviour.mlkit.messages.MlKitMessages.SUCCESS;
import static app.edbfi.behaviour.mlkit.messages.MlKitMessages.UNAVAILABLE;
import static app.edbfi.behaviour.mlkit.messages.MlKitMessages.languageDetectionFailed;
import static app.edbfi.behaviour.mlkit.messages.MlKitMessages.textRecognitionFailed;
import static app.edbfi.behaviour.mlkit.messages.MlKitMessages.translateAllFinished;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class MlKitMessagesTest {
    private static final int SERVICE_INVALID = 9;
    private static final String PENDING = "Waiting for the text optional module to be downloaded. Please wait.";

    @Test
    public void playServicesComesFirst() {
        // Without Play services, ML Kit's own error only says a module didn't load.
        assertEquals("Google Play services is unavailable, so the language can't be detected",
                languageDetectionFailed(SERVICE_INVALID, UNAVAILABLE, PENDING));
        assertEquals("Google Play services is unavailable, so text can't be extracted",
                textRecognitionFailed(SERVICE_INVALID, NOT_ML_KIT, MlKitMessages.MODULE_NOT_LOADED));
    }

    @Test
    public void namesEachPlayServicesStatus() {
        assertEquals("Google Play services is missing, so the language can't be detected", languageDetectionFailed(1, NOT_ML_KIT, null));
        assertEquals("Google Play services needs an update, so text can't be extracted", textRecognitionFailed(2, NOT_ML_KIT, null));
        assertEquals("Google Play services is disabled, so text can't be extracted", textRecognitionFailed(3, NOT_ML_KIT, null));
        assertEquals("Google Play services is updating, so the language can't be detected yet", languageDetectionFailed(18, NOT_ML_KIT, null));
    }

    @Test
    public void showsMlKitsWaitWhileAModuleDownloads() {
        assertEquals(PENDING, textRecognitionFailed(SUCCESS, UNAVAILABLE, PENDING));
        String language = "Waiting for the language identification module to be downloaded. Please wait.";
        assertEquals(language, languageDetectionFailed(SUCCESS, UNAVAILABLE, language));
        assertEquals("Text recognition isn't available yet. Try again later", textRecognitionFailed(SUCCESS, UNAVAILABLE, "Internal error"));
        assertEquals("Language detection isn't available yet. Try again later", languageDetectionFailed(SUCCESS, UNAVAILABLE, null));
        // Only while it is unavailable: the same words in another error aren't ML Kit's wait.
        assertEquals("Error extracting text: " + PENDING, textRecognitionFailed(SUCCESS, NOT_ML_KIT, PENDING));
    }

    @Test
    public void namesTheModuleThatDidntLoad() {
        assertEquals("The text recognition module didn't load. Try again later",
                textRecognitionFailed(SUCCESS, NOT_ML_KIT, MlKitMessages.MODULE_NOT_LOADED));
    }

    @Test
    public void otherwiseAddsTheErrorsOwnMessage() {
        assertEquals("Couldn't detect the language: Language identification failed", languageDetectionFailed(SUCCESS, 13, " Language identification failed "));
        assertEquals("Couldn't detect the language", languageDetectionFailed(SUCCESS, NOT_ML_KIT, null));
        assertEquals("Error extracting text", textRecognitionFailed(SUCCESS, NOT_ML_KIT, " "));
        assertEquals("Error extracting text: Image too small", textRecognitionFailed(SUCCESS, 3, "Image too small"));
    }

    @Test
    public void translateAllSaysWhyNothingWasTranslated() {
        assertEquals("Translation complete", translateAllFinished(1, SERVICE_INVALID));
        assertEquals("Translation complete", translateAllFinished(12, SUCCESS));
        assertEquals("Google Play services is unavailable, so the language can't be detected", translateAllFinished(0, SERVICE_INVALID));
        assertEquals("No new translations", translateAllFinished(0, SUCCESS));
    }
}
