// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.app;

/**
 * The keys rif stores its app-only token under. It keeps one for up to a day, and one issued to another client would fail
 * every logged-out request until then: with the client in its keys, rif finds only a token of its own client, and gets a
 * new one after a change of client as it does on its first start.
 */
public final class AppTokenKeys {
    private AppTokenKeys() {}

    public static final String TOKEN = "installedClientAccessToken";
    public static final String EXPIRY = "installedClientAccessTokenExpiration";

    /** The key for this client's token, or null for a literal that is neither key. */
    public static String ofClient(String literal, String clientId) {
        return literal.equals(TOKEN) || literal.equals(EXPIRY) ? literal + "." + clientId : null;
    }
}
