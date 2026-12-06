// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.ContentValues;
import android.view.View;
import android.widget.Toast;
import app.edbfi.behaviour.mlkit.messages.MlKitMessages;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.common.MlKitException;
import com.laurencedawson.reddit_sync.RedditApplication;

/**
 * The messages Sync shows when Google's ML Kit fails it: language detection, which Translate runs first, Extract text,
 * and the end of Translate all. Both need Google Play services; each message names what failed. Reseam's
 * {@code MlKit.java} does the same: change both.
 */
public final class MlKit {
    // ConnectionResult.SERVICE_INVALID, also what a device without the Play Store reports.
    private static final int SERVICE_INVALID = 9;
    // How long Sync waits before closing a sheet with an error.
    private static final long SETTLE_MS = 200;

    private MlKit() {}

    /**
     * Replaces Translate's "Error detecting language", which closed the sheet: names the cause, then runs {@code
     * undetected}, Sync's handler for no detected language, which offers its "Translate from" picker and closes the
     * sheet. Both wait until the sheet has settled, as Sync's own error does: closing a sheet still sliding in leaves
     * it open. Nothing happens once the sheet is dismissed or recreated by a rotation.
     */
    public static void languageDetectionFailed(Object sheet, View view, OnSuccessListener<String> undetected, Exception failure) {
        if (view == null) return;
        String message = MlKitMessages.languageDetectionFailed(playServices(), errorCode(failure), message(failure));
        view.postDelayed(() -> {
            if (!view.isAttachedToWindow() || !isLive(sheet)) return;
            Toast.makeText(view.getContext().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
            undetected.onSuccess("und");
        }, SETTLE_MS);
    }

    /**
     * Closes Extract text's sheet with {@code message}, its error or "No text found", once it has settled, as {@link
     * #languageDetectionFailed} does: an image Glide holds in memory is recognized while the sheet still slides in,
     * when closing it leaves it open. Nothing happens once the sheet is dismissed or recreated by a rotation.
     */
    public static void closeExtractText(Object sheet, View view, String message) {
        if (view == null) return;
        view.postDelayed(() -> {
            if (!view.isAttachedToWindow() || !isLive(sheet)) return;
            closeSheet(sheet, message);
        }, SETTLE_MS);
    }

    /** Replaces Extract text's "Error extracting text" when recognition fails. */
    public static String textRecognitionFailed(Exception failure) {
        return MlKitMessages.textRecognitionFailed(playServices(), errorCode(failure), message(failure));
    }

    /** Replaces Translate all's "Translation complete", given the translations it is about to save. */
    public static String translateAllFinished(ContentValues[] translations) {
        int translated = 0;
        if (translations != null) {
            for (ContentValues translation : translations) {
                if (translation != null) translated++;
            }
        }
        return MlKitMessages.translateAllFinished(translated, translated > 0 ? MlKitMessages.SUCCESS : playServices());
    }

    /** Whether Sync's sheet still shows in a live activity: MlKit.kt makes it ask the sheet, by its name in Sync. */
    private static boolean isLive(Object sheet) {
        return false;
    }

    /** Sync's close of Extract text's sheet: its message, then dismissing it. MlKit.kt makes it call Sync's. */
    private static void closeSheet(Object sheet, String message) {}

    private static int playServices() {
        try {
            return GoogleApiAvailability.q().i(RedditApplication.f());
        } catch (RuntimeException error) {
            return SERVICE_INVALID;
        }
    }

    private static int errorCode(Exception failure) {
        return failure instanceof MlKitException ? ((MlKitException) failure).a() : MlKitMessages.NOT_ML_KIT;
    }

    private static String message(Exception failure) {
        return failure == null ? null : failure.getMessage();
    }
}
