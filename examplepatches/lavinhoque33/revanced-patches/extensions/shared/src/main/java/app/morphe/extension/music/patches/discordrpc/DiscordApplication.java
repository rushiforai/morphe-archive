/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.music.patches.discordrpc;

import android.net.Uri;

import androidx.annotation.Nullable;

/**
 * The Discord application that Discord Rich Presence signs in to and shows the presence for.
 * <p>
 * OWNER ACTION REQUIRED: these values are the application of Morphe, so the sign-in and the native Discord
 * app path work, but Discord's sign-in page names that application and its OAuth redirect is registered to
 * Morphe's scheme. To use an application of this fork, register one at https://discord.com/developers
 * (public client, redirect {@link #REDIRECT_URI}, so no client secret is needed), then replace
 * {@link #APPLICATION_ID} and the redirect values.
 */
final class DiscordApplication {

    /**
     * Application the presence belongs to, and that the user authorizes.
     * Its external assets endpoint turns artwork URLs into images Discord can show.
     */
    static final String APPLICATION_ID = "1520733289256845464";

    static final String REDIRECT_SCHEME = "morphediscord";
    static final String REDIRECT_HOST = "oauth2";
    static final String REDIRECT_PATH = "/callback";

    /**
     * Registered with the Discord application. {@link DiscordLoginDialog} reads it in its WebView.
     */
    static final String REDIRECT_URI = REDIRECT_SCHEME + "://" + REDIRECT_HOST + REDIRECT_PATH;

    /**
     * Name the app shows to Discord, in the gateway identify payload and the HTTP user agent.
     */
    static final String CLIENT_NAME = "RVX";

    private DiscordApplication() {
    }

    /**
     * @return If the uri is the redirect of the login page, which has the result of the login as its query.
     */
    static boolean isRedirect(@Nullable Uri uri) {
        return uri != null
                && REDIRECT_SCHEME.equalsIgnoreCase(uri.getScheme())
                && REDIRECT_HOST.equalsIgnoreCase(uri.getHost())
                && REDIRECT_PATH.equals(uri.getPath());
    }
}
