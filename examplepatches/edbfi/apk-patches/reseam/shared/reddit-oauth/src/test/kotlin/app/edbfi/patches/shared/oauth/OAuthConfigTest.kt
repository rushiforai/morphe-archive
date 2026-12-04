// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.shared.oauth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OAuthConfigTest {
    private fun read(redirect: String) = OAuthConfig.read("Fixture_Client-1", redirect, "android:fixture:v1")

    @Test
    fun acceptsTheDefaultsAndOtherCallbacks() {
        val defaults = OAuthConfig.read(
            OAuthConfig.DEFAULT_CLIENT_ID, OAuthConfig.DEFAULT_REDIRECT_URI, OAuthConfig.DEFAULT_USER_AGENT,
        )
        assertEquals("redreader://rr_oauth_redir", defaults.redirect)
        for (redirect in listOf("fixture://callback", "fixture:/callback", "https://callback.example/path")) {
            assertEquals(redirect, read(redirect).redirect)
        }
    }

    @Test
    fun requiresEveryOption() {
        for ((id, redirect, agent) in listOf(
            Triple("", "", ""), Triple(" ", OAuthConfig.DEFAULT_REDIRECT_URI, OAuthConfig.DEFAULT_USER_AGENT),
            Triple(OAuthConfig.DEFAULT_CLIENT_ID, null, OAuthConfig.DEFAULT_USER_AGENT),
        )) {
            assertThrows(IllegalArgumentException::class.java) { OAuthConfig.read(id, redirect, agent) }
        }
    }

    @Test
    fun rejectsUserInfoFragmentsBadHostsAndUnsafeSchemes() {
        for (redirect in listOf(
            "https://bad_host.example/", "https://user@callback.example/", "fixture://user@callback",
            "fixture://callback#fragment", "file:///callback", "javascript:alert(1)", "fixture://", "callback",
            "redreader://user@rr_oauth_redir", "http:///path",
        )) {
            assertThrows(redirect, IllegalArgumentException::class.java) { read(redirect) }
        }
    }
}
