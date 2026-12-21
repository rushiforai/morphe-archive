package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalLogin
import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalLogin.Outcome
import io.github.wunderwungiel.patches.eduvulcan.runtime.SecretBox
import java.net.URI
import java.security.GeneralSecurityException
import javax.crypto.KeyGenerator
import kotlin.test.*

class PortalLoginTest {
    @Test
    fun `solve proof of work vectors`() {
        assertEquals("8;58;1", PortalLogin.solve("test-challenge", 268435456, 3))
        assertEquals("78943;15825;70186;3331;23778;27945;60743;9911;24161;88387;54895;65879;39708;10697;133355",
            PortalLogin.solve("ebfaa169-9ed1-4116-ab83-9dde475ef182", 100000, 15))
    }

    @Test
    fun `reject unreasonable proof of work parameters`() {
        for ((difficulty, rounds) in listOf(0L to 1, 100L to 15, 100000L to 0, 100000L to 1000)) {
            assertFailsWith<IllegalStateException> { PortalLogin.solve("x", difficulty, rounds) }
        }
    }

    @Test
    fun `parse only a complete login form`() {
        val form = assertNotNull(PortalLogin.parseForm(page))
        assertEquals("fixture-token", form.token)
        assertEquals("fixture-challenge", form.challenge)
        assertEquals(100000, form.difficulty)
        assertEquals(15, form.rounds)
        assertNull(PortalLogin.parseForm(page.replace("fixture-token", "")))
        assertNull(PortalLogin.parseForm(page.replace("name=\"Password\"", "name=\"Other\"")))
        assertNull(PortalLogin.parseForm("<html>Przerwa techniczna</html>"))
        assertNull(assertNotNull(PortalLogin.parseForm(page.replace("data-challenge", "data-other"))).challenge)
    }

    @Test
    fun `credentials are encoded and only sent to the portal login address`() {
        assertEquals("https://eduvulcan.pl/logowanie?ReturnUrl=%2Fdostep-do-dziennika%2F", PortalLogin.LOGIN.toString())
        assertEquals("UserName=a%40b.test&Password=p%26%C4%85+%3D&captcha-response=1%3B2&__RequestVerificationToken=t",
            PortalLogin.body("a@b.test", "p&ą =", "1;2", "t"))
    }

    @Test
    fun `classify login responses`() {
        fun redirect(target: String) = PortalLogin.classify(302, URI(target), "")
        assertEquals(Outcome.SUCCESS, redirect("https://eduvulcan.pl/dostep-do-dziennika/"))
        assertEquals(Outcome.VERIFICATION_REQUIRED, redirect("https://eduvulcan.pl/konto/weryfikacja"))
        assertEquals(Outcome.CONSENT_REQUIRED, redirect("https://eduvulcan.pl/konto/zgody"))
        assertEquals(Outcome.PASSWORD_CHANGE_REQUIRED, redirect("https://eduvulcan.pl/konto/zmianaHasla"))
        assertEquals(Outcome.UNKNOWN_STEP, redirect("https://eduvulcan.pl/logowanie"))
        for (target in listOf("https://evil.test/dostep-do-dziennika/", "http://eduvulcan.pl/dostep-do-dziennika/")) {
            assertEquals(Outcome.UNKNOWN_STEP, redirect(target))
        }
        assertEquals(Outcome.UNKNOWN_STEP, PortalLogin.classify(302, null, ""))
        assertEquals(Outcome.REJECTED, PortalLogin.classify(200, null, FakePortal.REJECTED))
        assertEquals(Outcome.REJECTED, PortalLogin.classify(200, null, page + "<span class='field-validation-error'>Niepoprawne hasło</span>"))
        // A refused captcha or an expired form says nothing about the password.
        for (other in listOf("", "<div class='message-snackbar-error'>Nieprawidłowy kod captcha</div>",
            "<div class='message-error' style='display: none'>Podaj hasło</div>", "<div class='message-error'></div>")) {
            assertEquals(Outcome.RETURNED, PortalLogin.classify(200, null, page + other), other)
        }
        for (status in listOf(408, 429, 500)) assertEquals(Outcome.UNAVAILABLE, PortalLogin.classify(status, null, FakePortal.REJECTED))
        // These count toward the limit of three attempts but never delete the saved login.
        for (status in listOf(400, 401, 403, 404)) assertEquals(Outcome.RETURNED, PortalLogin.classify(status, null, FakePortal.REJECTED))
        assertEquals(Outcome.VERIFICATION_REQUIRED, PortalLogin.classify(200, null, "<form id='formTwoFactor'></form>"))
        assertEquals(Outcome.CONSENT_REQUIRED, PortalLogin.classify(200, null, "<form id='formConsents'></form>"))
        assertEquals(Outcome.PASSWORD_CHANGE_REQUIRED, PortalLogin.classify(200, null, "<form id='formChangePassword'></form>"))
        assertEquals(Outcome.UNKNOWN_STEP, PortalLogin.classify(200, null, "<html></html>"))
        assertEquals(Outcome.UNAVAILABLE, PortalLogin.classify(503, null, ""))
    }

    @Test
    fun `only outages may be retried without the owner`() {
        assertEquals(setOf(Outcome.SUCCESS, Outcome.UNAVAILABLE, Outcome.RETURNED), Outcome.entries.filterNot { it.needsOwner }.toSet())
    }

    @Test
    fun `sealed secrets hide the text and fail closed`() {
        val keys = KeyGenerator.getInstance("AES").apply { init(256) }
        val key = keys.generateKey()
        val sealed = SecretBox.seal(key, "hasło-fixture")
        assertEquals("hasło-fixture", SecretBox.open(key, sealed))
        assertFalse(String(sealed, Charsets.UTF_8).contains("fixture"))
        assertFalse(sealed.contentEquals(SecretBox.seal(key, "hasło-fixture")))
        assertFailsWith<GeneralSecurityException> { SecretBox.open(keys.generateKey(), sealed) }
        for (i in sealed.indices) {
            val changed = sealed.clone().also { it[i] = (it[i].toInt() xor 1).toByte() }
            assertFailsWith<GeneralSecurityException> { SecretBox.open(key, changed) }
        }
        assertFailsWith<GeneralSecurityException> { SecretBox.open(key, ByteArray(5)) }
    }

    @Test
    fun `only a secret that can never be read again counts as unreadable`() {
        val keys = KeyGenerator.getInstance("AES").apply { init(256) }
        val sealed = SecretBox.seal(keys.generateKey(), "x")
        for (broken in listOf(sealed, ByteArray(5))) {
            assertTrue(SecretBox.unreadable(assertFailsWith<GeneralSecurityException> { SecretBox.open(keys.generateKey(), broken) }))
        }
        assertFalse(SecretBox.unreadable(java.security.KeyStoreException("busy")))
        assertFalse(SecretBox.unreadable(java.security.ProviderException("busy")))
    }

    private val page = """<form id="form1" method="post"><input name="UserName"><input name="Password" type="password">
        <div class="captcha-wrapper" data-challenge="fixture-challenge" data-difficulty="100000" data-rounds="15"></div>
        <input name="__RequestVerificationToken" type="hidden" value="fixture-token"></form>"""
}
