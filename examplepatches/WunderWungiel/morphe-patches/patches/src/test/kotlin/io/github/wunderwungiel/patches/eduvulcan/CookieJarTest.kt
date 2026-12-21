package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.CookieJar
import java.net.URI
import kotlin.test.*

class CookieJarTest {
    private val portal = URI("https://eduvulcan.pl/logowanie")
    private val messages = URI("https://wiadomosci.eduvulcan.pl/city/App")
    private val now = 1_800_000_000_000L

    @Test
    fun `send cookies only to their own host and path`() {
        val jar = CookieJar()
        jar.store(portal, listOf("host=1; path=/; secure; HttpOnly", "wide=2; domain=.eduvulcan.pl; path=/", "deep=3; path=/konto"), now)
        jar.store(messages, listOf("local=4; path=/city"), now)
        assertEquals("host=1; wide=2", jar.header(portal, now))
        assertEquals("wide=2; local=4", jar.header(messages, now))
        assertEquals("wide=2", jar.header(URI("https://wiadomosci.eduvulcan.pl/cityx/App"), now))
        assertEquals("", jar.header(URI("https://noteduvulcan.pl/"), now))
        assertTrue("deep=3" in jar.header(URI("https://eduvulcan.pl/konto/zgody"), now))
    }

    @Test
    fun `reject foreign domains and malformed cookies`() {
        val jar = CookieJar()
        jar.store(portal, listOf("a=1; domain=evil.test", "b=2; domain=pl", "c=3; domain=wiadomosci.eduvulcan.pl", "novalue", "=x"), now)
        assertEquals("", jar.header(portal, now))
        assertEquals("", jar.header(messages, now))
    }

    @Test
    fun `replace expire and delete cookies`() {
        val jar = CookieJar()
        jar.store(portal, listOf("a=1; path=/", "b=1; path=/; max-age=60", "c=1; path=/; expires=Fri, 15-Jan-2027 08:01:00 GMT"), now)
        jar.store(portal, listOf("a=x=y; path=/"), now)
        assertEquals("b=1; c=1; a=x=y", jar.header(portal, now))
        assertEquals("a=x=y", jar.header(portal, now + 61_000))
        jar.store(portal, listOf("a=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT"), now)
        assertEquals("b=1; c=1", jar.header(portal, now))
        assertFalse(jar.isEmpty())
        jar.clear()
        assertTrue(jar.isEmpty())
        assertEquals("", jar.header(portal, now))
    }

    @Test
    fun `survive saving and loading`() {
        val jar = CookieJar()
        jar.store(portal, listOf("a=1; path=/", "b=2; domain=eduvulcan.pl; path=/; max-age=60"), now)
        val copy = CookieJar.parse(jar.toJson())
        assertEquals("a=1; b=2", copy.header(portal, now))
        assertEquals("b=2", copy.header(messages, now))
        assertEquals("a=1", copy.header(portal, now + 61_000))
        assertEquals("", CookieJar.parse("broken").header(portal, now))
    }
}
