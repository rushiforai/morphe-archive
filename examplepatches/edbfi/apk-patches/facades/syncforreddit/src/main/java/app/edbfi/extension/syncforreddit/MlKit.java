// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.ContentValues;
import android.view.View;
import app.edbfi.runtime.syncforreddit.mlkit.MlKitSheets;
import app.reseam.runtime.Export;
import com.google.android.gms.tasks.OnSuccessListener;

/**
 * Translate and Extract text run Google's ML Kit on the device; detecting a language and recognizing text need Google
 * Play services. Enable Sync Ultra keeps Sync's own code and fixes where it fails without them, or late:
 *
 * <ul>
 *   <li>Translations end in plain "Translated by Google": Sync's badge was an image on its server.
 *   <li>A failed language detection names its cause and opens Sync's "Translate from" picker, as Sync does when it
 *       detects no language, instead of ending in "Error detecting language". Neither happens once the sheet is gone.
 *   <li>A translation that finishes after its sheet closed, or was recreated on rotation, is saved without closing the
 *       sheet, which crashed.
 *   <li>Translate all ends with "Translation complete" only when it translated something, else with why it didn't.
 *   <li>Extract text names why recognition failed, closes with "Error extracting text" when the image fails to load
 *       instead of spinning, and drops an image or result that arrives after its sheet closed or was recreated on
 *       rotation, which crashed. It closes once the sheet has settled, which an image held in memory doesn't wait for.
 * </ul>
 *
 * {@link MlKitSheets} makes the messages. This passes it the calls to Sync's sheets that the patch writes.
 */
public final class MlKit {
    private static final MlKitSheets.Sheets SHEETS = new MlKitSheets.Sheets() {
        @Override
        public boolean isLive(Object sheet) {
            return MlKit.isLive(sheet);
        }

        @Override
        public void close(Object sheet, String message) {
            closeSheet(sheet, message);
        }
    };

    private MlKit() {}

    /** Replaces Translate's "Error detecting language": {@link MlKitSheets#languageDetectionFailed}. */
    @Export
    public static void languageDetectionFailed(Object sheet, View view, OnSuccessListener<String> undetected, Exception failure) {
        MlKitSheets.languageDetectionFailed(SHEETS, sheet, view, undetected, failure);
    }

    /** Closes Extract text's sheet once it has settled: {@link MlKitSheets#closeExtractText}. */
    @Export
    public static void closeExtractText(Object sheet, View view, String message) {
        MlKitSheets.closeExtractText(SHEETS, sheet, view, message);
    }

    /** Replaces Extract text's "Error extracting text" when recognition fails. */
    @Export
    public static String textRecognitionFailed(Exception failure) {
        return MlKitSheets.textRecognitionFailed(failure);
    }

    /** Replaces Translate all's "Translation complete", given the translations it is about to save. */
    @Export
    public static String translateAllFinished(ContentValues[] translations) {
        return MlKitSheets.translateAllFinished(translations);
    }

    /** Whether Sync's sheet still shows in a live activity: the patch makes it ask the sheet, by its name in Sync. */
    @Export
    private static native boolean isLive(Object sheet);

    /** Sync's close of Extract text's sheet: its message, then dismissing it. The patch makes it call Sync's. */
    @Export
    private static native void closeSheet(Object sheet, String message);
}
