/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

import static app.morphe.extension.music.patches.discordrpc.PresenceTransport.ACCOUNT;
import static app.morphe.extension.music.patches.discordrpc.PresenceTransport.APP;
import static app.morphe.extension.music.patches.discordrpc.PresenceTransport.NONE;
import static app.morphe.extension.music.patches.discordrpc.PresenceTransport.choose;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PresenceTransportTest {
    @Test
    public void theLoginIsUsedEvenIfTheDiscordAppIsInstalled() {
        assertEquals(ACCOUNT, choose(true, false, true));
        assertEquals(ACCOUNT, choose(true, false, false));
    }

    @Test
    public void theDiscordAppIsUsedWithoutALogin() {
        assertEquals(APP, choose(false, false, true));
    }

    @Test
    public void aLoginThatDiscordRefusedHandsOverToTheDiscordApp() {
        assertEquals(APP, choose(true, true, true));
    }

    @Test
    public void nothingShowsWithoutALoginAndWithoutTheDiscordApp() {
        assertEquals(NONE, choose(false, false, false));
        assertEquals(NONE, choose(true, true, false));
    }

    @Test
    public void aRefusalOfALoggedOutAccountChangesNothing() {
        assertEquals(APP, choose(false, true, true));
        assertEquals(NONE, choose(false, true, false));
    }
}
