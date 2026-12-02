package dev.jason.gboardpatches.extension.clipboard;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Removes known tracking-only query parameters from URLs inside a clipboard text item. */
final class GboardClipboardUrlCleaner {
    private static final String TAG = "GboardClipboard";
    private static final String TEXT_COLUMN = "text";
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\"']+",
            Pattern.CASE_INSENSITIVE);
    // Only parameters that never change what the page shows.
    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "yclid", "ttclid",
            "twclid", "igshid", "igsh", "mc_cid", "mc_eid", "_hsenc", "_hsmi", "mkt_tok",
            "li_fat_id", "srsltid"));
    // "si" is a share tracker on these hosts but can be a real parameter elsewhere.
    private static final Set<String> SI_HOSTS = new HashSet<>(Arrays.asList(
            "youtu.be", "youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com",
            "open.spotify.com"));

    private GboardClipboardUrlCleaner() {
    }

    static void beforeProviderInsert(Object providerObj, Object valuesObj) {
        try {
            if (!(providerObj instanceof ContentProvider provider)
                    || !(valuesObj instanceof ContentValues values)) {
                return;
            }
            Context context = provider.getContext();
            if (context == null || !GboardClipboardSettings.readClipboardStripUrlTracking(
                    GboardClipboardSettings.preferences(context))) {
                return;
            }
            String text = values.getAsString(TEXT_COLUMN);
            if (text == null || text.isEmpty()) {
                return;
            }
            String cleaned = clean(text);
            if (!cleaned.equals(text)) {
                values.put(TEXT_COLUMN, cleaned);
            }
        } catch (Throwable throwable) {
            // Never block the stock insert; worst case the clip is stored unchanged.
            Log.w(TAG, "URL tracking cleanup skipped", throwable);
        }
    }

    static String clean(String text) {
        Matcher matcher = URL.matcher(text);
        StringBuilder out = null;
        int last = 0;
        while (matcher.find()) {
            String url = matcher.group();
            String cleaned = cleanUrl(url);
            if (cleaned.equals(url)) {
                continue;
            }
            if (out == null) {
                out = new StringBuilder(text.length());
            }
            out.append(text, last, matcher.start()).append(cleaned);
            last = matcher.end();
        }
        if (out == null) {
            return text;
        }
        return out.append(text, last, text.length()).toString();
    }

    private static String cleanUrl(String url) {
        int queryStart = url.indexOf('?');
        if (queryStart < 0) {
            return url;
        }
        int fragmentStart = url.indexOf('#', queryStart);
        String fragment = fragmentStart < 0 ? "" : url.substring(fragmentStart);
        String query = url.substring(queryStart + 1,
                fragmentStart < 0 ? url.length() : fragmentStart);
        boolean stripSi = SI_HOSTS.contains(host(url, queryStart));

        StringBuilder kept = new StringBuilder(query.length());
        boolean removed = false;
        for (String pair : query.split("&", -1)) {
            int eq = pair.indexOf('=');
            String name = (eq < 0 ? pair : pair.substring(0, eq)).toLowerCase(Locale.ROOT);
            if (name.startsWith("utm_") || TRACKING_PARAMS.contains(name)
                    || (stripSi && name.equals("si"))) {
                removed = true;
                continue;
            }
            if (kept.length() > 0) {
                kept.append('&');
            }
            kept.append(pair);
        }
        if (!removed) {
            return url;
        }
        String base = url.substring(0, queryStart);
        return kept.length() == 0 ? base + fragment : base + '?' + kept + fragment;
    }

    private static String host(String url, int queryStart) {
        int hostStart = url.indexOf("://") + 3;
        int hostEnd = hostStart;
        while (hostEnd < queryStart && "/:#".indexOf(url.charAt(hostEnd)) < 0) {
            hostEnd++;
        }
        String host = url.substring(hostStart, hostEnd);
        int at = host.lastIndexOf('@');
        return (at < 0 ? host : host.substring(at + 1)).toLowerCase(Locale.ROOT);
    }
}
