// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.login;

/**
 * The URLs of Sync's login. Their host, ssl.reddit.com, answers 301 to www.reddit.com, which turns the token POSTs into
 * GETs, so the patches move them there. The authorize URL holds Sync's client ID. Volley caches a logged-out or refreshed
 * token's answer for an hour, by its URL: a fragment, which is never sent, names the client, so no other uses the token.
 */
public final class LoginUrls {
    private LoginUrls() {}

    /** How each literal the login holds on that host starts. */
    public static final String STOCK = "https://ssl.reddit.com/api/v1/";
    private static final String WWW = "https://www.reddit.com/api/v1/";
    private static final String CLIENT_ID = "client_id=";
    private static final String TOKEN = "access_token";

    /** The URL on www.reddit.com for this client ID, or null for a literal that isn't one of them. */
    public static String onWww(String literal, String clientId) {
        if (!literal.startsWith(STOCK)) return null;
        String url = WWW + literal.substring(STOCK.length()).replaceAll(CLIENT_ID + "[^&]*", CLIENT_ID + clientId);
        return url.endsWith(TOKEN) ? url + "#" + clientId : url;
    }
}
