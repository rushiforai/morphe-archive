package app.template.extension.cleanlinks;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.PersistableBundle;

import java.util.regex.Pattern;

/** Stand-ins for the calls "Strip tracking parameters" redirects: the receiver comes first, then the call's own arguments. */
public final class LinkCalls {
    // ClipDescription.EXTRA_IS_SENSITIVE; apps set it on older Android versions too.
    private static final String IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";

    private static final Pattern ONLY_LINKS = Pattern.compile("(?i)\\s*https?://\\S+(\\s+https?://\\S+)*\\s*");

    private LinkCalls() { }

    /** For {@code clipboard.setPrimaryClip(clip)}. */
    public static void setPrimaryClip(ClipboardManager clipboard, ClipData clip) {
        clipboard.setPrimaryClip(clean(clip, isSensitive(clip)));
    }

    /** For {@code intent.putExtra(name, value)}; only the shared text itself is cleaned. */
    public static Intent putExtra(Intent intent, String name, String value) {
        return intent.putExtra(name, Intent.EXTRA_TEXT.equals(name) ? ShareHooks.sanitizeText(value) : value);
    }

    /**
     * The clip to copy: the same instance when it holds no link with tracking parameters. A sensitive clip is only
     * looked at when it is nothing but links: Firefox marks every link copied in a private tab. The mark stays.
     */
    static ClipData clean(ClipData clip, boolean sensitive) {
        if (sensitive && !holdsOnlyLinks(clip)) return clip;
        String link = linkIn(clip);
        if (link == null) return ShareHooks.sanitizeClip(clip);
        String clean = ShareHooks.sanitizeText(link);
        return link.equals(clean) ? clip : new ClipData(clip.getDescription(), new ClipData.Item(Uri.parse(clean)));
    }

    private static boolean holdsOnlyLinks(ClipData clip) {
        try {
            if (linkIn(clip) != null) return true;
            CharSequence text = clip.getItemCount() == 1 ? clip.getItemAt(0).getText() : null;
            return text != null && ONLY_LINKS.matcher(text).matches();
        } catch (Throwable unreadable) {
            return false;
        }
    }

    /** The web link of a clip that holds it as a Uri and has no text (Firefox Focus, custom tabs), else null. */
    private static String linkIn(ClipData clip) {
        try {
            if (clip == null || clip.getItemCount() != 1) return null;
            ClipData.Item item = clip.getItemAt(0);
            Uri uri = item.getUri();
            if (uri == null || item.getText() != null || item.getIntent() != null) return null;
            String link = uri.toString();
            return ONLY_LINKS.matcher(link).matches() ? link : null;
        } catch (Throwable unreadable) {
            return null;
        }
    }

    /** Passwords and other clips the app marks as sensitive. When the mark cannot be read, the clip is left alone. */
    private static boolean isSensitive(ClipData clip) {
        try {
            ClipDescription description = clip.getDescription();
            PersistableBundle extras = description == null ? null : description.getExtras();
            return extras != null && extras.getBoolean(IS_SENSITIVE, false);
        } catch (NoSuchMethodError before24) {
            return false; // clips have extras since Android 7: nothing can be marked
        } catch (Throwable unreadable) {
            return true;
        }
    }
}
