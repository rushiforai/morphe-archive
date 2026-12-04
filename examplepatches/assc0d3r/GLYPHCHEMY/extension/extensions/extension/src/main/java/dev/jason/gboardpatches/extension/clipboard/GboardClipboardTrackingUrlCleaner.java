package dev.jason.gboardpatches.extension.clipboard;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Removes common tracking query parameters from a copied HTTP(S) URL. */
final class GboardClipboardTrackingUrlCleaner {
    private static final Set<String> TRACKING_PARAMETERS = new HashSet<String>(Arrays.asList(
            "si",
            "fbclid",
            "gclid",
            "dclid",
            "gbraid",
            "wbraid",
            "igshid",
            "mc_cid",
            "mc_eid",
            "msclkid",
            "twclid",
            "ttclid",
            "yclid",
            "_ga",
            "_gl"));

    private GboardClipboardTrackingUrlCleaner() {
    }

    static String clean(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        int start = 0;
        int end = text.length();
        while (start < end && Character.isWhitespace(text.charAt(start))) {
            start++;
        }
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) {
            end--;
        }
        String candidate = text.substring(start, end);

        final URI uri;
        try {
            uri = new URI(candidate);
        } catch (Exception malformed) {
            return text;
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        String query = uri.getRawQuery();
        if (scheme == null || host == null || query == null
                || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            return text;
        }

        String normalizedHost = host.toLowerCase(Locale.ROOT);
        List<String> keptParameters = new ArrayList<String>();
        String[] parameters = query.split("&", -1);
        for (String parameter : parameters) {
            int equals = parameter.indexOf('=');
            String rawName = equals >= 0 ? parameter.substring(0, equals) : parameter;
            String name = decodeName(rawName).toLowerCase(Locale.ROOT);
            if (!isTrackingParameter(name, normalizedHost)) {
                keptParameters.add(parameter);
            }
        }
        if (keptParameters.size() == parameters.length) {
            return text;
        }

        int queryStart = candidate.indexOf('?');
        int fragmentStart = candidate.indexOf('#', queryStart);
        String prefix = candidate.substring(0, queryStart);
        String fragment = fragmentStart >= 0 ? candidate.substring(fragmentStart) : "";
        StringBuilder cleaned = new StringBuilder(prefix);
        if (!keptParameters.isEmpty()) {
            cleaned.append('?');
            for (int index = 0; index < keptParameters.size(); index++) {
                if (index > 0) {
                    cleaned.append('&');
                }
                cleaned.append(keptParameters.get(index));
            }
        }
        cleaned.append(fragment);
        return text.substring(0, start) + cleaned + text.substring(end);
    }

    private static boolean isTrackingParameter(String name, String host) {
        if (name.startsWith("utm_") || TRACKING_PARAMETERS.contains(name)) {
            return true;
        }
        if (isHostOrSubdomain(host, "x.com") || isHostOrSubdomain(host, "twitter.com")) {
            return "s".equals(name) || "t".equals(name);
        }
        return isHostOrSubdomain(host, "amazon.com")
                && ("ref".equals(name) || "tag".equals(name) || "linkcode".equals(name)
                        || "creative".equals(name) || "camp".equals(name)
                        || name.startsWith("ref_") || "ascsubtag".equals(name));
    }

    private static boolean isHostOrSubdomain(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    private static String decodeName(String rawName) {
        try {
            return URLDecoder.decode(rawName, StandardCharsets.UTF_8.name());
        } catch (Exception malformed) {
            return rawName;
        }
    }
}
