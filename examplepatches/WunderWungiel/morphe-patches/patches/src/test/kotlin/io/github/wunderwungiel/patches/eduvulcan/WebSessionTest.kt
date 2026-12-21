package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.CookieJar
import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalLogin.Outcome
import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalSite
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason
import io.github.wunderwungiel.patches.eduvulcan.runtime.WebSession
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlin.test.*

class WebSessionTest {
    private val portal = FakePortal()
    private val login = FakePortal.Login()
    private val waits = mutableListOf<Long>()
    @Volatile private var now = 0L

    private fun session(jar: CookieJar = CookieJar()) =
        WebSession(PortalSite("city"), "box-1", portal, login, jar, "TestAgent", { waits += it }) { now }

    private fun reason(block: () -> Unit) = assertFailsWith<SessionException> { block() }.reason

    @Test
    fun `log in once and reuse the session`() {
        portal.api = { FakePortal.json("""["$it"]""") }
        val session = session()
        assertEquals("""["Test?a=1"]""", session.get("api/Test?a=1").toString())
        session.get("api/Test")
        assertEquals(1, portal.logins.get())
        assertEquals(listOf(Outcome.SUCCESS), login.outcomes)
        val headers = portal.headers.getValue("GET /city/api/Test")
        assertEquals("XMLHttpRequest", headers["X-Requested-With"])
        assertEquals("https://wiadomosci.eduvulcan.pl/city/App", headers["Referer"])
        assertFalse("portal=" in headers.getValue("Cookie"))
    }

    @Test
    fun `saved cookies avoid a login after a restart`() {
        session().get("api/Test")
        session(CookieJar.parse(assertNotNull(login.cookies))).get("api/Test")
        assertEquals(1, portal.logins.get())
    }

    @Test
    fun `concurrent requests share one renewal`() {
        val session = session()
        session.get("api/Test")
        portal.expire()
        val pool = Executors.newFixedThreadPool(8)
        val ready = CountDownLatch(8)
        try {
            (1..8).map { pool.submit(Callable { ready.countDown(); ready.await(); session.get("api/Test") }) }.forEach { it.get() }
        } finally { pool.shutdownNow() }
        assertEquals(2, portal.logins.get())
        // The mailbox check runs once per opened session.
        assertEquals(2, portal.sent.count { it.endsWith("api/Skrzynki") })
    }

    @Test
    fun `stop after one recovery when the session is refused again`() {
        portal.api = { FakePortal.page(FakePortal.LOGIN) }
        assertEquals(Reason.UNAVAILABLE, reason { session().get("api/Test") })
        assertTrue(portal.logins.get() <= 2)
    }

    @Test
    fun `refuse a session without the expected mailbox and forget its cookies`() {
        portal.mailboxes = """[{"globalKey":"box-other"}]"""
        val session = session()
        assertEquals(Reason.IDENTITY, reason { session.get("api/Test") })
        assertFalse(portal.sent.any { it.endsWith("api/Test") })
        assertFalse("messages=" in login.cookies.orEmpty())
    }

    @Test
    fun `keep a missing login apart from a network failure`() {
        login.user = null
        assertEquals(Reason.LOGIN_NEEDED, reason { session().get("api/Test") })
        assertEquals(0, login.attempts)
        portal.offline = true
        login.user = "user"
        assertEquals(Reason.UNAVAILABLE, reason { session().get("api/Test") })
        assertEquals(0, login.attempts)
    }

    @Test
    fun `contact nobody without cookies and a usable login`() {
        login.user = null
        assertEquals(Reason.LOGIN_NEEDED, reason { session().get("api/Test") })
        assertTrue(portal.sent.isEmpty())
    }

    @Test
    fun `contact the portal once when the saved cookies are dead and no login is usable`() {
        session().get("api/Test")
        portal.expire()
        login.user = null
        val session = session(CookieJar.parse(assertNotNull(login.cookies)))
        assertEquals(Reason.LOGIN_NEEDED, reason { session.get("api/Test") })
        val before = portal.sent.size
        assertEquals(Reason.LOGIN_NEEDED, reason { session.get("api/Test") })
        // A restart must not try the dead cookies again either.
        assertEquals(Reason.LOGIN_NEEDED, reason { session(CookieJar.parse(assertNotNull(login.cookies))).get("api/Test") })
        assertEquals(before, portal.sent.size)
    }

    @Test
    fun `living cookies work without a usable login`() {
        session().get("api/Test")
        login.user = null
        session(CookieJar.parse(assertNotNull(login.cookies))).get("api/Test")
        assertEquals(1, portal.logins.get())
    }

    @Test
    fun `stop when the portal needs the owner`() {
        for ((answer, outcome) in listOf(
            FakePortal.page(FakePortal.REJECTED) to Outcome.REJECTED,
            FakePortal.redirect("/konto/weryfikacja") to Outcome.VERIFICATION_REQUIRED,
            FakePortal.redirect("/konto/zgody") to Outcome.CONSENT_REQUIRED,
            FakePortal.redirect("/konto/zmianaHasla") to Outcome.PASSWORD_CHANGE_REQUIRED,
        )) {
            login.user = "user"
            portal.loginAnswer = { answer }
            val session = session()
            assertEquals(Reason.LOGIN_NEEDED, reason { session.get("api/Test") })
            val before = portal.sent.size
            assertEquals(Reason.LOGIN_NEEDED, reason { session.get("api/Test") })
            assertEquals(before, portal.sent.size)
            assertEquals(outcome, login.outcomes.last())
        }
    }

    @Test
    fun `parallel requests share one failed login and the next attempt waits`() {
        for (failure in listOf<() -> WebSession.Response>(
            { WebSession.Response(503, null, null, emptyList(), "") },
            { throw java.io.IOException("answer lost") },
            { FakePortal.page(FakePortal.LOGIN) },
        )) {
            now = 0
            login.attempts = 0
            portal.loginAnswer = failure
            val session = session()
            val pool = Executors.newFixedThreadPool(4)
            try {
                (1..4).map { pool.submit(Callable { reason { session.get("api/Test") } }) }.forEach { assertEquals(Reason.UNAVAILABLE, it.get()) }
            } finally { pool.shutdownNow() }
            assertEquals(1, login.attempts)
            now = 29_999
            assertEquals(Reason.UNAVAILABLE, reason { session.get("api/Test") })
            assertEquals(1, login.attempts)
            now = 30_000
            assertEquals(Reason.UNAVAILABLE, reason { session.get("api/Test") })
            assertEquals(2, login.attempts)
            // The pause doubles.
            now = 89_999
            assertEquals(Reason.UNAVAILABLE, reason { session.get("api/Test") })
            assertEquals(2, login.attempts)
            now = 90_000
            portal.loginAnswer = { FakePortal.redirect("/dostep-do-dziennika", "portal=${portal.logins.get()}; path=/") }
            session.get("api/Test")
            assertEquals(3, login.attempts)
            portal.expire()
        }
    }

    @Test
    fun `report an outage during the login as one`() {
        portal.loginAnswer = { throw java.io.IOException("answer lost") }
        assertEquals(Reason.UNAVAILABLE, reason { session().get("api/Test") })
        assertEquals(listOf(Outcome.UNAVAILABLE), login.outcomes)
    }

    @Test
    fun `ask for a login during the pause once none is usable`() {
        portal.loginAnswer = { FakePortal.page(FakePortal.LOGIN) }
        val session = session()
        assertEquals(Reason.UNAVAILABLE, reason { session.get("api/Test") })
        login.user = null
        assertEquals(Reason.LOGIN_NEEDED, reason { session.get("api/Test") })
    }

    @Test
    fun `tell a write that was never processed from an uncertain one`() {
        val body = com.google.gson.JsonObject()
        fun unprocessed(answer: () -> WebSession.Response): Boolean {
            portal.write = { answer() }
            return assertFailsWith<SessionException> { session().write("POST", "api/Test", body) }.unprocessed
        }
        fun status(code: Int) = WebSession.Response(code, null, null, emptyList(), "")
        for (code in listOf(400, 401, 403, 404, 429)) assertTrue(unprocessed { status(code) }, "$code")
        for (code in listOf(408, 409, 500, 503)) assertFalse(unprocessed { status(code) }, "$code")
        assertTrue(unprocessed { throw WebSession.NotSentException(java.io.IOException("no route")) })
        assertFalse(unprocessed { throw java.io.IOException("answer lost") })
        portal.offline = true
        assertTrue(assertFailsWith<SessionException> { session().write("POST", "api/Test", body) }.unprocessed)
    }

    @Test
    fun `wait two seconds once for a busy mailbox`() {
        var calls = 0
        portal.api = { if (++calls == 1) WebSession.Response(409, null, null, emptyList(), "") else FakePortal.json("[1]") }
        assertEquals("[1]", session().get("api/Test").toString())
        assertEquals(listOf(2000L), waits)
        portal.api = { WebSession.Response(409, null, null, emptyList(), "") }
        assertEquals(Reason.UNAVAILABLE, reason { session().get("api/Test") })
    }

    @Test
    fun `server errors and broken JSON are failures and cause no login`() {
        val session = session()
        for (answer in listOf(WebSession.Response(500, null, null, emptyList(), ""), FakePortal.json("{broken"), FakePortal.json(""))) {
            portal.api = { answer }
            assertEquals(Reason.UNAVAILABLE, reason { session.get("api/Test") })
        }
        assertEquals(1, portal.logins.get())
    }

    @Test
    fun `a closed session rejects a late answer and saves nothing more`() {
        val session = session()
        session.get("api/Test")
        login.cookies = null
        portal.api = { session.close(); FakePortal.json("[]") }
        assertEquals(Reason.CLOSED, reason { session.get("api/Test") })
        assertEquals(Reason.CLOSED, reason { session.get("api/Test") })
        assertNull(login.cookies)
    }

    @Test
    fun `an unexpected error during a renewal leaves the write unprocessed`() {
        for (problem in listOf(java.security.KeyStoreException("busy"), IllegalStateException("Login attempt not saved"))) {
            val saved = FakePortal.Login()
            var broken = false
            val session = WebSession(PortalSite("city"), "box-1", portal, object : WebSession.Login by saved {
                override fun load() = if (broken) throw problem else saved.load()
            }, CookieJar(), "TestAgent", { }) { now }
            session.get("api/Test")
            portal.write = { error("not reached") }
            portal.expire()
            broken = true
            val failure = assertFailsWith<SessionException> { session.write("POST", "api/Test", com.google.gson.JsonObject()) }
            assertEquals(Reason.UNAVAILABLE, failure.reason)
            assertTrue(failure.unprocessed)
            assertEquals(Reason.UNAVAILABLE, reason { session.get("api/Test") })
        }
    }
}
