// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.options;

import java.util.regex.Pattern;

/**
 * Fix Imgur's "Imgur client ID" option. Imgur's client IDs are letters and digits; whitespace around one, as a paste
 * may bring, is dropped.
 */
public final class ImgurOptions {
    private ImgurOptions() {}

    /** rif's own client ID, which Imgur still accepts with its full quota. */
    public static final String RIF_DEFAULT_CLIENT_ID = "4d7e2f74f1a519c";

    /** RedReader's public client ID. Sync's own has no quota left (429). */
    public static final String SYNC_DEFAULT_CLIENT_ID = "c3713d9e7674477";

    private static final Pattern CLIENT_ID = Pattern.compile("[A-Za-z0-9]+");

    /** Null for a client ID the patch can use, else why it can't; a missing value is a problem. */
    public static String clientIdProblem(String clientId) {
        if (clientId == null || !CLIENT_ID.matcher(trim(clientId)).matches()) {
            return "Imgur client ID must be letters and digits only.";
        }
        return null;
    }

    /** The client ID the app sends: the option without its leading and trailing whitespace. Throws for a problem. */
    public static String clientId(String clientId) {
        String problem = clientIdProblem(clientId);
        if (problem != null) throw new IllegalArgumentException(problem);
        return trim(clientId);
    }

    /**
     * The value without the whitespace Kotlin's {@code String.trim()} drops ({@code Char.isWhitespace}), which the
     * Reseam patches used: no-break spaces too, which {@link String#trim()} keeps.
     */
    private static String trim(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && isWhitespace(value.charAt(start))) start++;
        while (end > start && isWhitespace(value.charAt(end - 1))) end--;
        return value.substring(start, end);
    }

    private static boolean isWhitespace(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }
}
