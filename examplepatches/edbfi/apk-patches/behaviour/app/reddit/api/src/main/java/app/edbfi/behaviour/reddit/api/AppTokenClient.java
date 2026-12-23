// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Which client the app-only token rif caches was issued to. A token from another client (an earlier build with other
 * Spoof client options) would fail every logged-out request until it expired, up to a day, so the app gets a new one.
 * The extension keeps the note of the last token handed out.
 */
public final class AppTokenClient {
    private AppTokenClient() {}

    /** The note of {@code token}, issued to {@code clientId}: the ID and a hash, so only the app stores the token. */
    public static String issuedTo(String clientId, String token) {
        return clientId + ":" + sha256(token);
    }

    static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format(Locale.ROOT, "%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
