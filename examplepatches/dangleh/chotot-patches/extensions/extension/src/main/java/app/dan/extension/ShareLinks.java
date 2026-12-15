package app.dan.extension;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "Clean share links": removes tracking parameters from links the app shares or copies.
 *
 * Call sites of Intent.putExtra(String, String|CharSequence) and ClipData.newPlainText(...)
 * in app code are redirected here, so every share path (share sheet, Zalo/Messenger/SMS
 * buttons, copy link) is covered without hooking each screen.
 *
 * Rules:
 *  - Ad pages on Chợ Tốt hosts ({@code /<slug-or-id>.htm}) resolve without any query, so the
 *    whole query and fragment are dropped: {@code https://www.chotot.com/123456789.htm}.
 *  - Any other URL only loses well-known tracking parameters; functional parameters stay,
 *    so deep links and search links keep working.
 *  - Redirect links (Airbridge {@code *.abr.ge}) are left alone: their path is the target.
 */
@SuppressWarnings("unused")
public final class ShareLinks {
    private static final String TAG = "DanPatches";

    private static final Pattern URL = Pattern.compile("https?://[^\\s\"'<>]+", Pattern.CASE_INSENSITIVE);

    private static final String[] FIRST_PARTY_HOSTS = {
            "chotot.com", "nhatot.com", "chototxe.com", "vieclamtot.com", "chotot.vn",
    };

    private ShareLinks() {
    }

    static boolean enabled() {
        return PatchSettings.getBool(PatchSettings.KEY_CLEAN_SHARE_LINKS, true);
    }

    // ---- call-site replacements -------------------------------------------------------

    /** Replaces Intent.putExtra(String, String). */
    public static Intent putExtra(Intent intent, String name, String value) {
        return intent.putExtra(name, Intent.EXTRA_TEXT.equals(name) ? (String) cleanText(value) : value);
    }

    /** Replaces Intent.putExtra(String, CharSequence). */
    public static Intent putExtra(Intent intent, String name, CharSequence value) {
        return intent.putExtra(name, Intent.EXTRA_TEXT.equals(name) ? cleanText(value) : value);
    }

    /** Replaces ClipData.newPlainText(CharSequence, CharSequence). */
    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        return ClipData.newPlainText(label, cleanText(text));
    }

    /** Facebook ShareLinkContent.Builder.setContentUrl(Uri). */
    public static Uri cleanUri(Uri uri) {
        if (uri == null) return null;
        try {
            if (!enabled()) return uri;
            return Uri.parse(cleanUrl(uri.toString()));
        } catch (Throwable t) {
            Log.w(TAG, "share links: cleanUri", t);
            return uri;
        }
    }

    // ---- cleaning ---------------------------------------------------------------------

    static CharSequence cleanText(CharSequence text) {
        if (text == null) return null;
        try {
            if (!enabled()) return text;
            String s = text.toString();
            if (s.indexOf('?') < 0 && s.indexOf('#') < 0) return text; // nothing to clean
            Matcher m = URL.matcher(s);
            StringBuffer out = new StringBuffer(s.length());
            boolean changed = false;
            while (m.find()) {
                String url = m.group();
                String clean = cleanUrl(url);
                if (!clean.equals(url)) changed = true;
                m.appendReplacement(out, Matcher.quoteReplacement(clean));
            }
            if (!changed) return text;
            m.appendTail(out);
            Log.d(TAG, "share links: cleaned");
            // Keep the original type: callers may cast the result back to String.
            return text instanceof String ? out.toString() : out;
        } catch (Throwable t) {
            Log.w(TAG, "share links: cleanText", t);
            return text;
        }
    }

    static String cleanUrl(String url) {
        Uri uri = Uri.parse(url);
        String host = uri.getHost();
        if (host == null) return url;
        host = host.toLowerCase(Locale.ROOT);
        if (host.endsWith("abr.ge") || host.endsWith("airbridge.io")) return url;

        String path = uri.getPath();
        if (isFirstParty(host) && path != null && path.endsWith(".htm")) {
            return uri.buildUpon().clearQuery().fragment(null).build().toString();
        }
        if (uri.getQuery() == null) return url;

        Uri.Builder builder = uri.buildUpon().clearQuery();
        boolean removed = false;
        for (String name : uri.getQueryParameterNames()) {
            if (isTracking(name)) {
                removed = true;
                continue;
            }
            for (String value : uri.getQueryParameters(name)) {
                builder.appendQueryParameter(name, value);
            }
        }
        return removed ? builder.build().toString() : url;
    }

    private static boolean isFirstParty(String host) {
        for (String h : FIRST_PARTY_HOSTS) {
            if (host.equals(h) || host.endsWith("." + h)) return true;
        }
        return false;
    }

    static boolean isTracking(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.startsWith("utm_") || n.startsWith("af_") || n.startsWith("airbridge")
                || n.startsWith("abr_") || n.startsWith("_branch") || n.startsWith("mc_")
                || n.startsWith("pk_") || n.startsWith("hsa_")) {
            return true;
        }
        switch (n) {
            case "fbclid":
            case "gclid":
            case "gbraid":
            case "wbraid":
            case "dclid":
            case "msclkid":
            case "ttclid":
            case "twclid":
            case "igshid":
            case "zarsrc":      // Zalo
            case "zalo_source":
            case "_ga":
            case "_gl":
            case "ref_src":
            case "referrer":
            case "share_source":
            case "shared_from":
            case "from_share":
            case "deep_link_sub1":
            case "deep_link_sub2":
            case "deep_link_value":
                return true;
            default:
                return false;
        }
    }
}
