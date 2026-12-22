// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.ContentValues;
import android.view.View;
import app.edbfi.runtime.syncforreddit.mlkit.MlKitSheets;
import com.google.android.gms.tasks.OnSuccessListener;

/**
 * The messages Sync shows when Google's ML Kit fails it, which {@link MlKitSheets} makes. This passes it the calls
 * to Sync's sheets that MlKit.kt writes. Reseam's {@code MlKit.java} does the same: change both.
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
    public static void languageDetectionFailed(Object sheet, View view, OnSuccessListener<String> undetected, Exception failure) {
        MlKitSheets.languageDetectionFailed(SHEETS, sheet, view, undetected, failure);
    }

    /** Closes Extract text's sheet once it has settled: {@link MlKitSheets#closeExtractText}. */
    public static void closeExtractText(Object sheet, View view, String message) {
        MlKitSheets.closeExtractText(SHEETS, sheet, view, message);
    }

    /** Replaces Extract text's "Error extracting text" when recognition fails. */
    public static String textRecognitionFailed(Exception failure) {
        return MlKitSheets.textRecognitionFailed(failure);
    }

    /** Replaces Translate all's "Translation complete", given the translations it is about to save. */
    public static String translateAllFinished(ContentValues[] translations) {
        return MlKitSheets.translateAllFinished(translations);
    }

    /** Whether Sync's sheet still shows in a live activity: MlKit.kt makes it ask the sheet, by its name in Sync. */
    private static boolean isLive(Object sheet) {
        return false;
    }

    /** Sync's close of Extract text's sheet: its message, then dismissing it. MlKit.kt makes it call Sync's. */
    private static void closeSheet(Object sheet, String message) {}
}
