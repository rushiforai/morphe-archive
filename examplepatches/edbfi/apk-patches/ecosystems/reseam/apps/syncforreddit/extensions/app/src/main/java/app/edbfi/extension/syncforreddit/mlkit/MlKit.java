// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.mlkit;

import android.content.ContentValues;
import android.view.View;
import app.edbfi.runtime.syncforreddit.mlkit.MlKitSheets;
import app.reseam.runtime.Export;
import com.google.android.gms.tasks.OnSuccessListener;

/**
 * The messages Sync shows when Google's ML Kit fails it, which {@link MlKitSheets} makes. This passes it the calls
 * to Sync's sheets that MlKitEdits.kt writes. Morphe's {@code MlKit.java} does the same: change both.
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

    /** Whether Sync's sheet still shows in a live activity: MlKitEdits.kt writes its body. */
    @Export
    private static native boolean isLive(Object sheet);

    /** Sync's close of Extract text's sheet: its message, then dismissing it. MlKitEdits.kt writes its body. */
    @Export
    private static native void closeSheet(Object sheet, String message);
}
