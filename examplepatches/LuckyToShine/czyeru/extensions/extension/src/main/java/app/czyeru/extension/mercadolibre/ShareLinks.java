package app.czyeru.extension.mercadolibre;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes tracking parameters from Mercado Libre links before they are shared or copied. The patch sends the app's
 * Intent.putExtra and ClipData.newPlainText calls here; only the text of a share (EXTRA_TEXT) and of a copy
 * changes, and only links to Mercado Libre's own domains. Parameters that open the right page are kept. Mercado Libre
 * also puts tracking after the # (as in #position=13&tracking_id=...), so that part is cleaned the same way.
 */
@SuppressWarnings("unused")
public final class ShareLinks {
    private static final Pattern URL = Pattern.compile("https?://[^\\s\"'<>]+");
    private static final String[] HOSTS = {
            "mercadolibre.com",
            "mercadolivre.com.br",
            "mercadolibre.com.ar",
            "mercadolibre.com.bo",
            "mercadolibre.cl",
            "mercadolibre.com.co",
            "mercadolibre.co.cr",
            "mercadolibre.com.do",
            "mercadolibre.com.ec",
            "mercadolibre.com.gt",
            "mercadolibre.com.hn",
            "mercadolibre.com.mx",
            "mercadolibre.com.ni",
            "mercadolibre.com.pa",
            "mercadolibre.com.py",
            "mercadolibre.com.pe",
            "mercadolibre.com.sv",
            "mercadolibre.com.uy",
            "mercadolibre.com.ve"
    };
    // From the ClearURLs rule for Mercado Libre, which checks that each one only tracks.
    private static final Set<String> TRACKING = new HashSet<>(Arrays.asList(
            "deal_id", "l", "s", "t", "v", "pdp_filters", "position", "search_layout", "tracking_id", "type",
            "ad_click_id"));
    private static final String[] TRACKING_PREFIXES = {"utm_", "c_", "reco_", "me."};

    private ShareLinks() {
    }

    public static Intent putExtra(Intent intent, String key, String value) {
        return intent.putExtra(key, Intent.EXTRA_TEXT.equals(key) ? clean(value) : value);
    }

    public static Intent putExtra(Intent intent, String key, CharSequence value) {
        return intent.putExtra(key, Intent.EXTRA_TEXT.equals(key) ? clean(value) : value);
    }

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        return ClipData.newPlainText(label, clean(text));
    }

    /** The text with each Mercado Libre link cleaned. Text without such a link comes back as it was. */
    public static CharSequence clean(CharSequence text) {
        if (text == null) return null;
        try {
            String original = text.toString();
            Matcher matcher = URL.matcher(original);
            StringBuffer out = new StringBuffer();
            boolean changed = false;
            while (matcher.find()) {
                String link = matcher.group();
                String cleaned = cleanLink(link);
                changed |= !cleaned.equals(link);
                matcher.appendReplacement(out, Matcher.quoteReplacement(cleaned));
            }
            if (!changed) return text;
            matcher.appendTail(out);
            return out.toString();
        } catch (Throwable ignored) {
            return text;
        }
    }

    public static String clean(String text) {
        CharSequence cleaned = clean((CharSequence) text);
        return cleaned == null ? null : cleaned.toString();
    }

    private static String cleanLink(String link) {
        Uri uri = Uri.parse(link);
        String host = uri.getHost();
        if (host == null || !isOwnHost(host.toLowerCase())) return link;
        boolean removed = false;
        Uri.Builder builder = uri.buildUpon();
        if (uri.getEncodedQuery() != null) {
            builder.clearQuery();
            for (String name : uri.getQueryParameterNames()) {
                if (isTracking(name)) {
                    removed = true;
                    continue;
                }
                List<String> values = uri.getQueryParameters(name);
                for (String value : values) builder.appendQueryParameter(name, value);
            }
        }
        String fragment = uri.getEncodedFragment();
        if (fragment != null && fragment.contains("=")) {
            StringBuilder kept = new StringBuilder();
            for (String pair : fragment.split("&")) {
                int equals = pair.indexOf('=');
                String name = Uri.decode(equals < 0 ? pair : pair.substring(0, equals));
                if (isTracking(name)) {
                    removed = true;
                    continue;
                }
                if (kept.length() > 0) kept.append('&');
                kept.append(pair);
            }
            builder.encodedFragment(kept.length() == 0 ? null : kept.toString());
        }
        return removed ? builder.build().toString() : link;
    }

    private static boolean isOwnHost(String host) {
        for (String own : HOSTS) {
            if (host.equals(own) || host.endsWith("." + own)) return true;
        }
        return false;
    }

    private static boolean isTracking(String name) {
        String lower = name.toLowerCase();
        if (TRACKING.contains(lower)) return true;
        for (String prefix : TRACKING_PREFIXES) {
            if (lower.startsWith(prefix)) return true;
        }
        return false;
    }
}
