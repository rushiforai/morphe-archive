package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.CookieJar
import io.github.wunderwungiel.patches.eduvulcan.runtime.FolderSync
import io.github.wunderwungiel.patches.eduvulcan.runtime.MailboxBinding
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesBackend
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesClient
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesProtocol.Operation
import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalSite
import io.github.wunderwungiel.patches.eduvulcan.runtime.SendReconciliation
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason
import io.github.wunderwungiel.patches.eduvulcan.runtime.WebSession
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.*

class BackgroundMessagesTest {
    private val portal = FakePortal()
    private val login = FakePortal.Login()
    private val binding = assertNotNull(MailboxBinding.parse("account",
        """{"state":0,"pupil__id":1,"message_box":"{\"GlobalKey\":\"box-1\"}"}""",
        1, "city", "HebeCE", "https://m.vulcan.net.pl/city/api"))
    @Volatile private var accounts = listOf(binding)
    private val sessions = AtomicInteger()
    private val host = object : MessagesClient.Host {
        override fun accounts() = accounts
        override fun open(binding: MailboxBinding): WebSession {
            sessions.incrementAndGet()
            return WebSession(PortalSite(binding.tenant), binding.box, portal, login,
                CookieJar.parse(login.cookies ?: "[]"), "TestAgent") { }
        }
        override fun stored(binding: MailboxBinding) = emptyMap<String, FolderSync.Stored>()
        override fun loginNeeded(account: String) { assertEquals(binding.account, account) }
    }

    private fun client() = MessagesClient(host, SendReconciliation(FakePortal.Journal()) { 0 })

    private val received = MessagesBackend.Call(Operation.RECEIVED,
        mapOf("box" to "box-1", "pupilId" to "1", "lastId" to "-2147483648"), null, 0)

    @Test
    fun `foreground and worker requests share one renewed session`() {
        val client = client()
        client.handle(received)
        portal.expire()
        val workers = Executors.newFixedThreadPool(2)
        val ready = CountDownLatch(2)
        try {
            val requests = List(2) {
                workers.submit(Callable {
                    ready.countDown()
                    assertTrue(ready.await(5, TimeUnit.SECONDS))
                    client.handle(received)
                })
            }
            requests.forEach { assertEquals("[]", it.get(5, TimeUnit.SECONDS).toString()) }
        } finally {
            workers.shutdownNow()
        }
        assertEquals(1, sessions.get())
        assertEquals(2, portal.logins.get())
        assertTrue(portal.writes.isEmpty())
    }

    @Test
    fun `a fresh process renews the expired saved session without an activity`() {
        client().handle(received)
        portal.expire()
        assertEquals("[]", client().handle(received).toString())
        assertEquals(2, sessions.get())
        assertEquals(2, portal.logins.get())
    }

    @Test
    fun `a background request with no usable login makes no repeated portal calls`() {
        login.user = null
        val client = client()
        repeat(2) {
            assertEquals(Reason.LOGIN_NEEDED, assertFailsWith<SessionException> { client.handle(received) }.reason)
        }
        assertTrue(portal.sent.isEmpty())
        assertEquals(0, login.attempts)
    }

    @Test
    fun `a blocked background login stays blocked after restarting the client`() {
        portal.loginAnswer = { FakePortal.redirect("/konto/weryfikacja") }
        assertEquals(Reason.LOGIN_NEEDED, assertFailsWith<SessionException> { client().handle(received) }.reason)
        val requests = portal.sent.size
        assertEquals(Reason.LOGIN_NEEDED, assertFailsWith<SessionException> { client().handle(received) }.reason)
        assertEquals(requests, portal.sent.size)
        assertEquals(1, login.attempts)
    }

    @Test
    fun `account removal during a background request closes its session`() {
        val client = client()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        portal.api = {
            entered.countDown()
            assertTrue(release.await(5, TimeUnit.SECONDS))
            FakePortal.json("[]")
        }
        val worker = Executors.newSingleThreadExecutor()
        try {
            val response = worker.submit(Callable { assertFailsWith<SessionException> { client.handle(received) }.reason })
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            accounts = emptyList()
            client.retain(accounts)
            release.countDown()
            assertEquals(Reason.CLOSED, response.get(5, TimeUnit.SECONDS))
            val previous = portal.sent.size
            assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> { client.handle(received) }.reason)
            assertEquals(previous, portal.sent.size)
        } finally {
            release.countDown()
            worker.shutdownNow()
        }
    }
}
