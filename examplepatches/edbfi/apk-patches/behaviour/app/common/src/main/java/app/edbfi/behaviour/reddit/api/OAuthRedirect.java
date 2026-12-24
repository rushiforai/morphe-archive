// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reddit's answer to a login, the navigation to the redirect URI the login WebView catches: whether a navigation is
 * to the redirect URI's exact address, and whether it carries a state and either a code or an error.
 */
public final class OAuthRedirect {
    /** The app's own check of a state it reads from the callback. */
    public interface LoginState {
        /** Whether {@code state} is the login's that is open. */
        boolean matches(String state);
    }

    private OAuthRedirect() {}

    /**
     * Whether the login WebView ignores a navigation, staying where it is: one to the {@code redirect}'s address that
     * isn't Reddit's answer, or an error whose state isn't the login's, so a forged redirect can't end the login. A code
     * with another state still gets the app's own error: the app may have lost its state with its process.
     */
    public static boolean ignores(String callback, String redirect, LoginState login) {
        if (!matchesEndpoint(callback, redirect)) return false;
        Map<String, String> answer = answer(callback);
        return answer == null || answer.containsKey("error") && !login.matches(decode(answer.get("state")));
    }

    /** A query parameter's value as {@code Uri.getQueryParameter} decodes it. {@link #answer} refused broken escapes. */
    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (UnsupportedEncodingException impossible) {
            throw new AssertionError(impossible);
        }
    }

    /**
     * Whether {@code callback} is a navigation to the registered {@code redirect}'s address, as a browser would
     * normalize it, whatever its query or fragment.
     */
    public static boolean matchesEndpoint(String callback, String redirect) {
        if (callback == null) return false;
        // Match the address even when the query or fragment is syntactically invalid.
        String actual = endpoint(callback);
        String registered = endpoint(redirect);
        if (actual.equals(registered)) return true;

        try {
            URI origin = new URI(registered);
            boolean https = "https".equalsIgnoreCase(origin.getScheme());
            if (!https && !"http".equalsIgnoreCase(origin.getScheme())) return false;

            URI candidate = new URI(actual);
            int defaultPort = https ? 443 : 80;
            String registeredPath = path(origin);
            String actualPath = path(candidate);
            return origin.getScheme().equalsIgnoreCase(candidate.getScheme())
                && sameHost(origin.getHost(), candidate.getHost())
                && candidate.getRawUserInfo() == null
                && port(origin, defaultPort) == port(candidate, defaultPort)
                && (registeredPath.equals(actualPath) || browserPath(registeredPath).equals(actualPath));
        } catch (URISyntaxException ignored) {
            return false;
        }
    }

    private static String endpoint(String address) {
        int end = address.length();
        int query = address.indexOf('?');
        int fragment = address.indexOf('#');
        if (query >= 0) end = query;
        if (fragment >= 0 && fragment < end) end = fragment;
        return address.substring(0, end);
    }

    private static int port(URI uri, int defaultPort) {
        return uri.getPort() == -1 ? defaultPort : uri.getPort();
    }

    private static boolean sameHost(String registered, String actual) {
        if (registered == null || actual == null) return false;
        if (registered.equalsIgnoreCase(actual)) return true;
        // URI has already validated the literals. Keep IPv4-mapped addresses in the IPv6 address space.
        return registered.startsWith("[") && actual.startsWith("[")
            && registered.indexOf('%') < 0 && actual.indexOf('%') < 0
            && Arrays.equals(ipv6(registered), ipv6(actual));
    }

    private static int[] ipv6(String host) {
        String address = host.substring(1, host.length() - 1);
        int compressed = address.indexOf("::");
        int[] groups = new int[8];
        if (compressed < 0) {
            readGroups(address, groups, false);
        } else {
            readGroups(address.substring(0, compressed), groups, false);
            readGroups(address.substring(compressed + 2), groups, true);
        }
        return groups;
    }

    private static void readGroups(String address, int[] groups, boolean alignRight) {
        if (address.isEmpty()) return;
        String[] parts = address.split(":");
        boolean ipv4Tail = parts[parts.length - 1].indexOf('.') >= 0;
        int offset = alignRight ? groups.length - parts.length - (ipv4Tail ? 1 : 0) : 0;
        for (int i = 0; i < parts.length - (ipv4Tail ? 1 : 0); i++) {
            groups[offset + i] = Integer.parseInt(parts[i], 16);
        }
        if (ipv4Tail) {
            String[] octets = parts[parts.length - 1].split("\\.");
            groups[6] = Integer.parseInt(octets[0]) * 256 + Integer.parseInt(octets[1]);
            groups[7] = Integer.parseInt(octets[2]) * 256 + Integer.parseInt(octets[3]);
        }
    }

    private static String path(URI uri) {
        String path = uri.getRawPath();
        return path == null || path.isEmpty() ? "/" : path;
    }

    private static String browserPath(String path) {
        String[] segments = path.substring(1).split("/", -1);
        List<String> result = new ArrayList<>();
        for (int i = 0; i < segments.length; i++) {
            String segment = segments[i];
            boolean parent = segment.equals("..") || segment.equalsIgnoreCase(".%2e")
                || segment.equalsIgnoreCase("%2e.") || segment.equalsIgnoreCase("%2e%2e");
            if (parent || segment.equals(".") || segment.equalsIgnoreCase("%2e")) {
                if (parent && !result.isEmpty()) result.remove(result.size() - 1);
                if (i == segments.length - 1) result.add("");
            } else {
                result.add(segment);
            }
        }
        StringBuilder normalized = new StringBuilder();
        for (String segment : result) normalized.append('/').append(segment);
        return normalized.toString();
    }

    /**
     * The {@code state} and the {@code code} or {@code error}, still encoded, of {@code callback}, a navigation {@link
     * #matchesEndpoint} matched, or null when it isn't Reddit's answer: one nonempty state and one nonempty code or error,
     * with names the app's handler looks up literally, and no fragment but the one Reddit ends it with. A redirect URI has
     * no query of its own.
     */
    static Map<String, String> answer(String callback) {
        String query;
        try {
            URI uri = new URI(callback);
            // Reddit ends its authorization redirect with "#_"; any other fragment isn't Reddit's answer.
            String fragment = uri.getRawFragment();
            if (fragment != null && !fragment.equals("_")) return null;
            query = uri.getRawQuery();
            if (query == null) return null;
        } catch (URISyntaxException ignored) {
            return null;
        }

        Map<String, String> answer = new HashMap<>();
        for (String parameter : query.split("&", -1)) {
            int separator = parameter.indexOf('=');
            String name = separator < 0 ? parameter : parameter.substring(0, separator);
            // The native handlers look up the literal query names.
            if (name.isEmpty() || name.indexOf('%') >= 0) return null;
            if (!name.equals("state") && !name.equals("code") && !name.equals("error")) continue;
            if (separator < 0 || separator == parameter.length() - 1) return null;
            if (answer.put(name, parameter.substring(separator + 1)) != null) return null;
        }
        return answer.size() == 2 && answer.containsKey("state") ? answer : null;
    }
}
