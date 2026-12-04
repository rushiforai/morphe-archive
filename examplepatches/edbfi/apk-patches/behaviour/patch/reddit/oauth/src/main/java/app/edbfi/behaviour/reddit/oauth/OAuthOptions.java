// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.oauth;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Spoof client's options: the Reddit OAuth client an app logs in with. Each problem method returns null for a value
 * the patch can use, else why it can't; a missing value is a problem.
 */
public final class OAuthOptions {
    private OAuthOptions() {}

    // RedReader's public installed-app client, its registered redirect URI and the User-Agent it sends.
    public static final String DEFAULT_CLIENT_ID = "yH0aTnJEt6qUgGn835B4vg";
    public static final String DEFAULT_REDIRECT_URI = "redreader://rr_oauth_redir";
    public static final String DEFAULT_USER_AGENT = "org.quantumbadger.redreader/1.27";

    private static final Pattern CLIENT_ID = Pattern.compile("[A-Za-z0-9_-]+");

    // A scheme, then only characters that need no URL encoding: the apps put the URI in the authorize URL as it is.
    // So no query, fragment, user info or percent escape.
    private static final Pattern REDIRECT_URI = Pattern.compile("([A-Za-z][A-Za-z0-9.-]*):([A-Za-z0-9._~/:-]+)");

    // Schemes that load or run something in the login WebView instead of reaching the redirect.
    private static final List<String> UNSAFE_SCHEMES =
            Arrays.asList("about", "blob", "content", "data", "file", "intent", "javascript");

    private static final Pattern USER_AGENT = Pattern.compile("[ -~]+");

    public static String clientIdProblem(String clientId) {
        if (clientId == null || !CLIENT_ID.matcher(clientId).matches()) {
            return "OAuth client ID must be a Reddit client ID: letters, digits, _ and -.";
        }
        return null;
    }

    public static String redirectUriProblem(String redirect) {
        Matcher uri = redirect == null ? null : REDIRECT_URI.matcher(redirect);
        if (uri == null || !uri.matches()) {
            return "Redirect URI must be a scheme and a path without characters that need URL encoding.";
        }
        String scheme = uri.group(1).toLowerCase(Locale.ROOT);
        String rest = uri.group(2);
        if (UNSAFE_SCHEMES.contains(scheme)) return "Redirect URI can't use the " + scheme + ": scheme.";
        // The apps read the callback's query, which only a hierarchical URI has.
        if (!rest.startsWith("/")) return "Redirect URI must be hierarchical: its scheme followed by / or //.";
        // The WebView rewrites or refuses an HTTP(S) URI without a host (http:/path, http://:8080/), so its
        // callback never matches. The charset has no [, so the first : starts the port.
        if (scheme.equals("http") || scheme.equals("https")) {
            int end = rest.indexOf('/', 2);
            String authority = !rest.startsWith("//") ? "" : end < 0 ? rest.substring(2) : rest.substring(2, end);
            int port = authority.indexOf(':');
            String host = port < 0 ? authority : authority.substring(0, port);
            if (host.isEmpty()) return "An HTTP(S) Redirect URI must name a host.";
            // A port, if any, is a number the WebView accepts; an empty one means the scheme's default.
            String number = port < 0 ? "" : authority.substring(port + 1);
            if (!number.isEmpty() && (!number.matches("[0-9]{1,5}") || Integer.parseInt(number) > 65535)) {
                return "An HTTP(S) Redirect URI's port must be a number up to 65535.";
            }
        }
        return null;
    }

    public static String userAgentProblem(String userAgent) {
        // Printable ASCII, then not blank: only spaces are trimmed, never tabs or line breaks.
        if (userAgent == null || !USER_AGENT.matcher(userAgent).matches()) return "User-Agent must be printable ASCII.";
        if (userAgent.trim().isEmpty()) return "User-Agent must not be blank.";
        return null;
    }

    /** The User-Agent to send: the option without its leading and trailing spaces. */
    public static String userAgent(String userAgent) {
        return userAgent.trim();
    }

    /** Throws {@link IllegalArgumentException} with every problem the options have. */
    public static void check(String clientId, String redirect, String userAgent) {
        StringBuilder problems = new StringBuilder();
        for (String problem : Arrays.asList(clientIdProblem(clientId), redirectUriProblem(redirect), userAgentProblem(userAgent))) {
            if (problem == null) continue;
            if (problems.length() > 0) problems.append(' ');
            problems.append(problem);
        }
        if (problems.length() > 0) throw new IllegalArgumentException(problems.toString());
    }

    /** The Basic credentials of an installed app's client, which has no secret: {@code <id>:} in Base64. */
    public static String basicCredentials(String clientId) {
        return Base64.getEncoder().encodeToString((clientId + ":").getBytes(StandardCharsets.US_ASCII));
    }

    /** The {@code Authorization} header of the client's token requests. */
    public static String basicAuthorization(String clientId) {
        return "Basic " + basicCredentials(clientId);
    }
}
