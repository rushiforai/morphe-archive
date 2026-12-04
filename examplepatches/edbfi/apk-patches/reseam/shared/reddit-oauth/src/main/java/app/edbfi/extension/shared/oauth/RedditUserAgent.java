// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.shared.oauth;

import app.reseam.runtime.Export;

/**
 * The User-Agent an app sends Reddit, for requests an extension sends Reddit itself. Spoof client sets it when the app
 * starts where it changes the User-Agent of the app's Reddit requests without changing the app's own method for it.
 */
public final class RedditUserAgent {
    private static volatile String configured;

    private RedditUserAgent() {}

    @Export
    public static void set(String agent) {
        configured = agent;
    }

    /** Spoof client's User-Agent, or {@code stock}, the app's own, without it. */
    @Export
    public static String orElse(String stock) {
        String agent = configured;
        return agent != null ? agent : stock;
    }
}
