/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.net.Uri;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class DiscordAuthTest {
    @Test
    public void theCodeChallengeIsTheS256OfTheVerifier() {
        // The example of RFC 7636, appendix B.
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
                DiscordAuth.codeChallenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"));
    }

    @Test
    public void theCodeChallengeHasNoPaddingOrUnsafeCharacters() {
        for (int i = 0; i < 50; i++) {
            final String challenge = DiscordAuth.codeChallenge("verifier-" + i);

            assertEquals(43, challenge.length());
            assertFalse(challenge, challenge.contains("="));
            assertFalse(challenge, challenge.contains("+"));
            assertFalse(challenge, challenge.contains("/"));
            assertFalse(challenge, challenge.contains("\n"));
        }
    }

    @Test
    public void theLoginPageGetsTheApplicationTheRedirectAndTheChallenge() {
        Uri url = Uri.parse(DiscordAuth.authorizeUrl("the-state", "the-challenge"));

        assertEquals("discord.com", url.getHost());
        assertEquals("/oauth2/authorize", url.getPath());
        assertEquals(DiscordApplication.APPLICATION_ID, url.getQueryParameter("client_id"));
        assertEquals("code", url.getQueryParameter("response_type"));
        assertEquals(DiscordApplication.REDIRECT_URI, url.getQueryParameter("redirect_uri"));
        assertEquals("the-state", url.getQueryParameter("state"));
        assertEquals("the-challenge", url.getQueryParameter("code_challenge"));
        assertEquals("S256", url.getQueryParameter("code_challenge_method"));
    }
}
