/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Intent;
import android.net.Uri;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strips Google Maps share-link tracking parameters (g_st, entry, coh, utm_*, etc.)
 * from outgoing ACTION_SEND share Intents when Clean Share Links is enabled.
 */
public final class MapsCleanShare {
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+");
    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "g_st", "entry", "coh", "g_ep", "utm_source", "utm_medium", "utm_campaign",
            "utm_term", "utm_content", "fbclid", "gclid", "srsltid", "ved", "ei"
    ));

    private MapsCleanShare() {}

    /** Hooked at Intent.createChooser(Intent, ...) and Activity.startActivity(Intent). */
    public static Intent sanitizeIntent(Intent intent) {
        if (intent == null || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.CLEAN_SHARE) {
            return intent;
        }
        try {
            String action = intent.getAction();
            if (Intent.ACTION_CHOOSER.equals(action)) {
                Intent inner = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                if (inner != null) sanitizeSendIntent(inner);
            } else if (Intent.ACTION_SEND.equals(action)) {
                sanitizeSendIntent(intent);
            }
        } catch (Throwable ignored) {}
        return intent;
    }

    private static void sanitizeSendIntent(Intent send) {
        if (!Intent.ACTION_SEND.equals(send.getAction())) return;
        CharSequence raw = send.getCharSequenceExtra(Intent.EXTRA_TEXT);
        if (raw == null) return;
        String orig = raw.toString();
        String cleaned = cleanText(orig);
        if (!orig.equals(cleaned)) {
            send.putExtra(Intent.EXTRA_TEXT, cleaned);
            ZaxorMapsPrefs.recordHit("share.cleaned");
        }
    }

    public static String cleanText(String text) {
        if (text == null || text.isEmpty()) return text;
        Matcher m = URL_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (m.find()) {
            String raw = m.group();
            int end = raw.length();
            while (end > 0 && isTrailingPunctuation(raw.charAt(end - 1))) {
                end--;
            }
            String url = raw.substring(0, end);
            String trailing = raw.substring(end);
            String cleaned = cleanUrl(url) + trailing;
            if (!raw.equals(cleaned)) changed = true;
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) return text;
        m.appendTail(sb);
        return sb.toString();
    }

    private static boolean isTrailingPunctuation(char c) {
        return c == '.' || c == ',' || c == ';' || c == ')' || c == ']' || c == '!' || c == '?';
    }

    static boolean isMapsShareUrl(String url) {
        if (url == null) return false;
        try {
            URI u = new URI(url);
            String scheme = u.getScheme();
            if (scheme == null) return false;
            String s = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(s) && !"https".equals(s)) return false;
            String host = u.getHost();
            if (host == null || host.isEmpty()) return false;
            String h = host.toLowerCase(Locale.ROOT);
            String path = u.getRawPath();
            String p = path != null ? path.toLowerCase(Locale.ROOT) : "";
            if ("maps.app.goo.gl".equals(h)) return true;
            if ("goo.gl".equals(h) && (p.equals("/maps") || p.startsWith("/maps/"))) return true;
            if (h.startsWith("maps.google.")) return true;
            boolean isGoogleDomain = h.equals("google.com")
                    || h.startsWith("www.google.")
                    || h.startsWith("m.google.")
                    || h.startsWith("google.co.")
                    || h.startsWith("google.com.");
            return isGoogleDomain && (p.equals("/maps") || p.startsWith("/maps/"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String cleanUrl(String url) {
        if (url == null || !url.contains("?") || !isMapsShareUrl(url)) return url;
        try {
            Uri uri = Uri.parse(url);
            Set<String> names = uri.getQueryParameterNames();
            if (names == null || names.isEmpty()) return url;
            Uri.Builder builder = uri.buildUpon().clearQuery();
            boolean stripped = false;
            for (String key : names) {
                String low = key.toLowerCase(Locale.ROOT);
                if (TRACKING_PARAMS.contains(low) || low.startsWith("utm_")) {
                    stripped = true;
                    continue;
                }
                for (String val : uri.getQueryParameters(key)) {
                    builder.appendQueryParameter(key, val);
                }
            }
            return stripped ? builder.build().toString() : url;
        } catch (Throwable ignored) {
            return stripQueryFallback(url);
        }
    }

    /** Pure-Java fallback so unit tests outside Robolectric can verify URL stripping too. */
    static String stripQueryFallback(String url) {
        int q = url.indexOf('?');
        if (q < 0) return url;
        int hash = url.indexOf('#', q);
        String base = url.substring(0, q);
        String query = hash >= 0 ? url.substring(q + 1, hash) : url.substring(q + 1);
        String frag = hash >= 0 ? url.substring(hash) : "";
        String[] parts = query.split("&");
        StringBuilder kept = new StringBuilder();
        boolean stripped = false;
        for (String p : parts) {
            if (p.isEmpty()) continue;
            int eq = p.indexOf('=');
            String key = (eq >= 0 ? p.substring(0, eq) : p).toLowerCase(java.util.Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_")) {
                stripped = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(p);
        }
        if (!stripped) return url;
        return kept.length() == 0 ? (base + frag) : (base + "?" + kept + frag);
    }
}
