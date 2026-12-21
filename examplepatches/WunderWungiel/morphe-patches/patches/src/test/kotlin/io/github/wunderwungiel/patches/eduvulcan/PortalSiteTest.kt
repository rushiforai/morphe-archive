package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalSite
import java.net.URI
import kotlin.test.*

class PortalSiteTest {
    private val site = PortalSite("test-city")
    private val app = URI("https://wiadomosci.eduvulcan.pl/test-city/App")

    @Test
    fun `allow only the selected site and trusted HTTPS SSO origins`() {
        assertTrue(site.allowed(app))
        assertTrue(site.allowed(URI("https://eduvulcan.pl/fs/ls")))
        assertTrue(site.allowed(URI("https://dziennik-logowanie.vulcan.net.pl/account/login")))
        for (url in listOf(
            "http://eduvulcan.pl/", "https://eduvulcan.pl.evil.test/", "https://eduvulcan.pl:8443/",
            "https://user@eduvulcan.pl/", "https://wiadomosci.eduvulcan.pl/other-city/App",
            "https://wiadomosci.eduvulcan.pl/test-city/../other-city/App", "https://wiadomosci.eduvulcan.pl/test-city/%2e%2e/other-city/App",
            "https://wiadomosci.edu.lublin.eu/test-city/App", "https://eduvulcan.pl/#fragment",
        )) assertFalse(site.allowed(URI(url)), url)
    }

    @Test
    fun `login HTML with status 200 and incomplete tokens do not establish session`() {
        assertNull(site.verification(app, "<form><input name='UserName'><input name='Password'></form>"))
        assertNull(site.verification(app, "<script>var VParam = { antiForgeryToken: 'test-token' };</script>"))
        assertNull(site.verification(app, "<script>var VParam = { antiForgeryToken: '', appGuid: 'test-guid' };</script>"))
        assertNull(site.verification(URI("https://eduvulcan.pl/logowanie"), validPage))
        assertContentEquals(arrayOf("test-token", "test-guid"), site.verification(app, validPage))
    }

    @Test
    fun `trusted hidden SSO form permits only known hidden fields`() {
        val origin = URI("https://dziennik-logowanie.vulcan.net.pl/fs/ls")
        val fixture = """<form name="hiddenform" method="post" action="${app}"><input type="hidden" name="wa" value="wsignin1.0"><input type="hidden" name="wresult" value="fixture&amp;value"><input type="hidden" name="wctx" value="test"></form>"""
        val form = assertNotNull(site.ssoForm(origin, fixture))
        assertEquals(app, form.action)
        assertEquals("wa=wsignin1.0&wresult=fixture%26value&wctx=test", form.body)
        // The live page carries an unnamed submit button, which browsers never send.
        val live = fixture.replace("</form>", """<noscript><p>Script is disabled</p><input type="submit" value="Submit" /></noscript></form>""")
        assertEquals(form.body, assertNotNull(site.ssoForm(origin, live)).body)
        assertNull(site.ssoForm(origin, live.replace("type=\"submit\"", "type=\"submit\" name=\"extra\"")))
        assertNull(site.ssoForm(origin, fixture.replace(app.toString(), "https://evil.test/App")))
        assertNull(site.ssoForm(origin, fixture.replace("type=\"hidden\" name=\"wctx\"", "type=\"text\" name=\"wctx\"")))
        assertNull(site.ssoForm(origin, fixture.replace("name=\"wctx\"", "name=\"password\"")))
    }

    private val validPage = "<script>var VParam = { antiForgeryToken: 'test-token', appGuid: 'test-guid' };</script>"
}
