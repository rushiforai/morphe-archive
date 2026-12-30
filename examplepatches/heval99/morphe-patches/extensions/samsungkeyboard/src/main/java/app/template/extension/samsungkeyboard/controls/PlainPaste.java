package app.template.extension.samsungkeyboard.controls;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.Spanned;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Paste as plain text": a tap on a formatted text clip pastes only its text. The keyboard's card for such a clip already
 * has both ways; the patch lets it take the plain one (samsungkeyboard/features/ClipboardPatches.kt). The Paste button of
 * {@link TextEditing} follows the same switch.
 */
@SuppressWarnings("unused")
public final class PlainPaste {
    static final String FEATURE = "samsungkeyboard.paste_plain";

    /** Where the card decides: [stock] is not 0 when it would paste with formatting, [text] is what the clip says. */
    public static int mode(int stock, String text) {
        try {
            return choose(stock, text, HevalSettings.isEnabled(FEATURE));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return stock;
        }
    }

    /** A clip without text (only a picture) keeps the keyboard's own way, or nothing would be pasted. */
    static int choose(int stock, String text, boolean plain) {
        return plain && text != null && !text.isEmpty() ? 0 : stock;
    }

    /**
     * What the Paste button of the text editing row writes itself: the text of the copied item, when that has formatting
     * and the switch is on. Null leaves it to the app: also for a picture, a file or a link, which have no text here.
     */
    static String forButton(Context context) {
        try {
            if (!HevalSettings.isEnabled(FEATURE)) return null;
            ClipData clip = context.getSystemService(ClipboardManager.class).getPrimaryClip();
            if (clip == null) return null;
            boolean formatted = clip.getDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML);
            CharSequence[] texts = new CharSequence[clip.getItemCount()];
            for (int i = 0; i < texts.length; i++) {
                ClipData.Item item = clip.getItemAt(i);
                texts[i] = item.getText();
                formatted |= item.getHtmlText() != null || hasSpans(texts[i]);
            }
            return formatted ? join(texts) : null;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return null;
        }
    }

    private static boolean hasSpans(CharSequence text) {
        return text instanceof Spanned && ((Spanned) text).getSpans(0, text.length(), Object.class).length > 0;
    }

    /** The items' texts on a line each, as Android pastes them; null when one of them has no text. */
    static String join(CharSequence[] texts) {
        StringBuilder joined = new StringBuilder();
        for (CharSequence text : texts) {
            if (text == null || text.length() == 0) return null;
            if (joined.length() > 0) joined.append('\n');
            joined.append(text);
        }
        return joined.length() == 0 ? null : joined.toString();
    }

    private PlainPaste() { }
}
