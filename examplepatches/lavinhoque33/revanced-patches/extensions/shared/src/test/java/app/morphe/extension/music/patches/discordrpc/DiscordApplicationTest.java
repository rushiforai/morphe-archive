/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.music.patches.discordrpc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.net.Uri;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class DiscordApplicationTest {
    @Test
    public void theRedirectOfTheLoginPageIsRecognizedWithItsResult() {
        assertTrue(DiscordApplication.isRedirect(Uri.parse(DiscordApplication.REDIRECT_URI)));
        assertTrue(DiscordApplication.isRedirect(
                Uri.parse(DiscordApplication.REDIRECT_URI + "?code=abc&state=xyz")));
        assertTrue(DiscordApplication.isRedirect(
                Uri.parse(DiscordApplication.REDIRECT_URI + "?error=access_denied&state=xyz")));
    }

    @Test
    public void linksOfTheLoginPageAreNotTheRedirect() {
        assertFalse(DiscordApplication.isRedirect(null));
        assertFalse(DiscordApplication.isRedirect(Uri.parse("https://discord.com/oauth2/authorize")));
        // The redirect URI as the query of a page of Discord, as the login page carries it.
        assertFalse(DiscordApplication.isRedirect(Uri.parse(
                "https://discord.com/login?redirect_uri=" + Uri.encode(DiscordApplication.REDIRECT_URI))));
    }

    @Test
    public void aLinkThatOnlyStartsLikeTheRedirectIsNotTheRedirect() {
        assertFalse(DiscordApplication.isRedirect(Uri.parse(DiscordApplication.REDIRECT_URI + "/other")));
        assertFalse(DiscordApplication.isRedirect(Uri.parse(DiscordApplication.REDIRECT_URI + "evil")));
        assertFalse(DiscordApplication.isRedirect(Uri.parse("morphediscord://other/callback")));
        assertFalse(DiscordApplication.isRedirect(Uri.parse("otherscheme://oauth2/callback")));
    }
}
