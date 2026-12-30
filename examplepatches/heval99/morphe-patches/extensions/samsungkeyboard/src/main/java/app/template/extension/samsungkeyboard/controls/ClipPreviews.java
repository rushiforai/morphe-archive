package app.template.extension.samsungkeyboard.controls;

import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide clipboard previews": the cards of the clipboard panel say "Hidden text" or "Hidden image" and when it was copied,
 * for the eye and for TalkBack, and so does the copied item on the suggestion strip. Only what is shown changes; a tap
 * still pastes the clip. While the switch is off every method answers with what the keyboard gave.
 *
 * The stubs at the end are finished by the patch (samsungkeyboard/features/ClipboardPatches.kt), because the card and
 * the clip are obfuscated classes. Nothing here logs or keeps a clip.
 */
@SuppressWarnings("unused")
public final class ClipPreviews {
    static final String FEATURE = "samsungkeyboard.hide_clip_previews";

    private static final String TEXT = "Hidden text";
    private static final String IMAGE = "Hidden image";

    /** The text a card shows and reads out; [clip] is the card's clip. */
    public static CharSequence text(CharSequence stock, Object clip) {
        if (!isOn()) return stock;
        return label(TEXT, clip);
    }

    /** Where a card loads the picture [uri]: its text says that there is one instead. */
    public static void image(Object card, Uri uri, Object clip) {
        if (!isOn()) {
            load(card, uri);
            return;
        }
        try {
            // The keyboard sets all of this again each time it fills a card, so a card is stock again once this is off.
            ImageView picture = pictureOf(card);
            picture.setImageDrawable(null);
            picture.setVisibility(View.GONE);
            TextView text = textOf(card);
            ViewGroup.LayoutParams size = text.getLayoutParams();
            if (size != null) size.height = ViewGroup.LayoutParams.MATCH_PARENT;
            text.setText(label(IMAGE, clip));
            text.setVisibility(View.VISIBLE);
        } catch (Throwable failure) {
            // An empty card, never the picture: the user asked for it to be hidden.
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    /** The label of the suggestion strip's [candidate], or null for the keyboard's own. */
    public static String strip(Object candidate) {
        if (!isOn()) return null;
        // Suggestions that are not from the clipboard (inline autofill, actions) stay as they are.
        return isCopiedText(candidate) ? TEXT : null;
    }

    /** The picture on the suggestion strip, which only a copied image has. */
    public static Uri stripImage(Uri stock) {
        return isOn() ? null : stock;
    }

    private static boolean isOn() {
        try {
            return HevalSettings.isEnabled(FEATURE);
        } catch (Throwable failure) {
            return false;
        }
    }

    private static String label(String what, Object clip) {
        try {
            return label(what, copied(clip), System.currentTimeMillis());
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return what;
        }
    }

    /** [what] with the time it was copied below it, to the second so that two cards differ, and the date unless today. */
    static String label(String what, long copied, long now) {
        if (copied <= 0) return what;
        Date date = new Date(copied);
        DateFormat format = sameDay(copied, now) ? DateFormat.getTimeInstance(DateFormat.MEDIUM)
                : DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM);
        return what + "\n" + format.format(date);
    }

    private static boolean sameDay(long one, long other) {
        Calendar a = Calendar.getInstance(), b = Calendar.getInstance();
        a.setTimeInMillis(one);
        b.setTimeInMillis(other);
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    /** Replaced by the patch: when the clip was copied. */
    private static long copied(Object clip) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: the card's own picture loading. */
    private static void load(Object card, Uri uri) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: the card's picture. */
    private static ImageView pictureOf(Object card) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: the card's text. */
    private static TextView textOf(Object card) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: whether a suggestion is a copied text, or a link, number or address found in one. */
    private static boolean isCopiedText(Object candidate) {
        throw new IllegalStateException("not finished by the patch");
    }

    private ClipPreviews() { }
}
