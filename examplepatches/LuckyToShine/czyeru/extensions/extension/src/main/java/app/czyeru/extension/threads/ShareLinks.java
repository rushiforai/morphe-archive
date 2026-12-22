package app.czyeru.extension.threads;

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
 * Removes tracking parameters from Threads links before they are shared or copied. The patch sends the app's
 * Intent.putExtra and ClipData.newPlainText calls here; only the text of a share (EXTRA_TEXT) and of a copy
 * changes, and only links to Threads's own domains. Parameters that open the right page are kept.
 */
@SuppressWarnings("unused")
public final class ShareLinks {
    private static final Pattern URL = Pattern.compile("https?://[^\\s\"'<>]+");
    private static final String[] HOSTS = {"threads.net", "threads.com"};
    private static final Set<String> TRACKING = new HashSet<>(Arrays.asList("xmt", "slof", "igsh", "igshid", "fbclid"));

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

    /** The text with each Threads link cleaned. Text without such a link comes back as it was. */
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
        if (host == null || !isOwnHost(host.toLowerCase()) || uri.getEncodedQuery() == null) return link;
        Uri.Builder builder = uri.buildUpon().clearQuery();
        boolean removed = false;
        for (String name : uri.getQueryParameterNames()) {
            if (isTracking(name)) {
                removed = true;
                continue;
            }
            List<String> values = uri.getQueryParameters(name);
            for (String value : values) builder.appendQueryParameter(name, value);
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
        return lower.startsWith("utm_") || TRACKING.contains(lower);
    }
}
