package app.lowmist.extension.telegramx.links;

import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;

import androidx.annotation.Nullable;

import java.util.List;

import app.lowmist.extension.telegramx.settings.Settings;
import app.morphe.extension.shared.Logger;

/**
 * Cleans links when they leave the app. The messages themselves are not changed.
 */
@SuppressWarnings("unused")
public final class RemoveLinkTrackingPatch {

    private RemoveLinkTrackingPatch() {
    }

    /**
     * Injection point. Called with a link that the user opens.
     */
    @Nullable
    public static String cleanLink(@Nullable String link) {
        if (link == null || !Settings.REMOVE_LINK_TRACKING.get()) return link;
        try {
            return TrackingParameters.removeFromLink(link);
        } catch (Exception ex) {
            Logger.printException(() -> "cleanLink failure", ex);
            return link;
        }
    }

    /**
     * Injection point. Called with a text that the user copies or shares, which can be a whole message.
     */
    @Nullable
    public static CharSequence cleanText(@Nullable CharSequence text) {
        if (text == null || !Settings.REMOVE_LINK_TRACKING.get()) return text;
        try {
            List<TrackingParameters.Change> changes = TrackingParameters.findChanges(text);
            if (changes.isEmpty()) return text;

            // Keeps the formatting of the text.
            Editable result = new SpannableStringBuilder(text);
            for (TrackingParameters.Change change : changes) {
                result.replace(change.start, change.end, change.link);
            }
            // The app checks if a text has formatting, to copy it as HTML too.
            return text instanceof Spanned ? result : result.toString();
        } catch (Exception ex) {
            Logger.printException(() -> "cleanText failure", ex);
            return text;
        }
    }
}
