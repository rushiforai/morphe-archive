/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

/**
 * How the presence reaches Discord. Only one is used at a time, so the presence is never shown twice.
 */
enum PresenceTransport {
    /**
     * Nothing can show the presence: neither a usable Discord login nor a Discord app that accepts it.
     */
    NONE,
    /**
     * The Discord login of the user, through the Discord gateway.
     */
    ACCOUNT,
    /**
     * The Discord app on this device, which shows it on the account that app is logged in to.
     */
    APP;

    /**
     * The login the user chose on purpose wins over the Discord app. If Discord finally refused the login,
     * the Discord app takes over until the login works again.
     *
     * @param loggedIn       If the user logged in to Discord.
     * @param accountRefused If Discord refused the login for good, so connecting again can not succeed.
     * @param appUsable      If the Discord app is installed and did not refuse the presence.
     */
    static PresenceTransport choose(boolean loggedIn, boolean accountRefused, boolean appUsable) {
        if (loggedIn && !accountRefused) return ACCOUNT;
        return appUsable ? APP : NONE;
    }
}
