package tw.pamogug.manager

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import tw.pamogug.manager.install.AppRecord
import tw.pamogug.manager.install.InstallSource
import tw.pamogug.manager.install.Phone
import tw.pamogug.manager.install.sha256
import tw.pamogug.manager.microg.Downloader
import tw.pamogug.manager.microg.MICROG_7
import tw.pamogug.manager.microg.Microg
import tw.pamogug.manager.microg.MicrogFlow
import tw.pamogug.manager.microg.MicrogState
import tw.pamogug.manager.microg.MicrogStep
import tw.pamogug.manager.microg.Problem
import tw.pamogug.manager.microg.Release
import java.io.File
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.net.URL
import java.util.Collections
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** What the server does with one request. */
internal data class Reply(
    val code: Int = 200,
    val body: ByteArray = ByteArray(0),
    /** Bytes after which the connection is cut, although more were announced. */
    val cutAt: Int = Int.MAX_VALUE,
    val location: String? = null,
    val ignoreRange: Boolean = false,
    /** Keeps the connection open and silent after [cutAt]. */
    val stall: Boolean = false,
)

internal class Server : AutoCloseable {
    private val socket = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
    val port get() = socket.localPort
    /** Request line and headers, lower case, of every request. */
    val requests: MutableList<List<String>> = Collections.synchronizedList(mutableListOf())
    val replies = ArrayDeque<Reply>()

    init {
        thread(isDaemon = true) {
            try {
                while (true) socket.accept().let { client -> thread(isDaemon = true) { answer(client) } }
            } catch (_: SocketException) {
            }
        }
    }

    private fun answer(client: Socket) = client.use {
        val lines = generateSequence(client.getInputStream().bufferedReader()::readLine).takeWhile { it.isNotEmpty() }.map { it.lowercase() }.toList()
        if (lines.isEmpty()) return@use
        requests += lines
        val reply = synchronized(replies) { if (replies.size > 1) replies.removeFirst() else replies.first() }
        val from = lines.firstNotNullOfOrNull { Regex("range: bytes=(\\d+)-").matchEntire(it)?.groupValues?.get(1)?.toInt() }
            ?.takeUnless { reply.ignoreRange || reply.code != 200 }
        val body = reply.body.drop(from ?: 0).toByteArray()
        val head = buildString {
            append("HTTP/1.1 ${if (from != null) 206 else reply.code} x\r\nConnection: close\r\nContent-Length: ${body.size}\r\n")
            if (from != null) append("Content-Range: bytes $from-${reply.body.size - 1}/${reply.body.size}\r\n")
            reply.location?.let { append("Location: $it\r\n") }
            append("\r\n")
        }
        val out = client.getOutputStream()
        out.write(head.toByteArray())
        out.write(body, 0, minOf(body.size, reply.cutAt))
        out.flush()
        if (reply.stall) Thread.sleep(30_000)
    }

    override fun close() = socket.close()
}

private class MicrogPhone : Phone {
    var microg: AppRecord? = null
    var older: AppRecord? = null
    var archive: AppRecord? = null
    override fun installed(packageName: String) = listOfNotNull(microg, older).find { it.packageName == packageName }
    override fun installSource(packageName: String): InstallSource? = null
    override fun archive(apk: File) = archive
}

@RunWith(RobolectricTestRunner::class)
class MicrogFlowTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val dir = context.filesDir.resolve("microg")
    private val server = Server()
    private val content = Random(1).nextBytes(300_000)
    private val release = Release("https://example.test/a.apk", content.size.toLong(), sha256(content), "the.app", 7, "7", "us")
    private val expected = AppRecord("the.app", "7", 7, setOf("us"))
    private val phone = MicrogPhone().apply { archive = expected }
    private val visited = Collections.synchronizedList(mutableListOf<String>())
    private val job = Job()

    private val part = dir.resolve("7.part")
    private val apk = dir.resolve("7.apk")

    /** Every HTTPS address leads to the local server, which speaks plain HTTP. */
    private fun connect(url: URL): HttpURLConnection {
        visited += url.toString()
        return URL("http://127.0.0.1:${server.port}${url.path}").openConnection() as HttpURLConnection
    }

    private fun process(job: Job = this.job) = MicrogFlow(
        dir, context.getSharedPreferences("m", Context.MODE_PRIVATE), phone, CoroutineScope(job + Dispatchers.Default), release, Dispatchers.IO,
    ) { Downloader(release, it, retryDelayMs = 1, timeoutMs = 2000, ::connect) }

    private fun replies(vararg replies: Reply) = server.replies.run { clear(); addAll(replies) }

    private fun MicrogFlow.until(test: (MicrogState) -> Boolean) = runBlocking { withTimeout(20_000) { state.first(test) } }
    private fun MicrogFlow.outcome() = until { it.step is MicrogStep.Ready || it.step is MicrogStep.Failed }

    private fun assertRefused(problem: Problem) {
        val state = process().apply { start() }.outcome()
        assertEquals(MicrogStep.Failed(problem), state.step)
        assertFalse(state.installNow)
        assertFalse(part.exists() || apk.exists())
    }

    @After fun close() {
        job.cancel()
        server.close()
    }

    @Test fun `the pinned file is ready for the installer, and gone once installed`() {
        replies(Reply(302, location = "https://files.example.test/b.apk"), Reply(body = content))
        val flow = process().apply { start() }
        val state = flow.outcome()
        assertEquals(MicrogStep.Ready(apk), state.step)
        assertTrue(state.installNow)
        assertContentEquals(content, apk.readBytes())
        assertEquals(listOf("https://example.test/a.apk", "https://files.example.test/b.apk"), visited)

        flow.installStarting()
        phone.microg = expected
        flow.refresh()
        assertTrue(flow.until { it.present is Microg.Current }.justInstalled)
        assertFalse(apk.exists())
    }

    @Test fun `the new one is installed beside an older one, which is left alone`() {
        replies(Reply(body = content))
        val old = AppRecord(MICROG_7, "7.3.0", 9, setOf("them")).also { phone.older = it }
        val flow = process().apply { start() }
        assertEquals(MicrogStep.Ready(apk), flow.outcome().step)
        flow.installStarting()
        phone.microg = expected
        flow.refresh()
        assertTrue(flow.until { it.present == Microg.Both(expected, old) }.justInstalled)
        assertFalse(apk.exists())
    }

    @Test fun `requests carry a general user agent and nothing about the phone`() {
        replies(Reply(body = content))
        process().apply { start() }.outcome()
        val headers = server.requests.single().drop(1).map { it.substringBefore(':') }.toSet()
        assertTrue("user-agent: mozilla/5.0 (linux; android 10; k)" in server.requests.single())
        assertEquals(emptySet(), headers - setOf("user-agent", "accept-encoding", "host", "connection", "accept"))
    }

    @Test fun `a broken connection is resumed where it stopped`() {
        replies(Reply(body = content, cutAt = 100_000), Reply(body = content))
        assertIs<MicrogStep.Ready>(process().apply { start() }.outcome().step)
        val range = server.requests[1].single { it.startsWith("range: ") }.removePrefix("range: bytes=").removeSuffix("-").toInt()
        assertTrue(range in 1..100_000, "$range")
        assertContentEquals(content, apk.readBytes())
    }

    @Test fun `a server that ignores the range makes it start over`() {
        dir.mkdirs()
        part.writeBytes(content.copyOf(1000))
        replies(Reply(body = content, ignoreRange = true))
        assertIs<MicrogStep.Ready>(process().apply { start() }.outcome().step)
        assertContentEquals(content, apk.readBytes())
    }

    @Test fun `what arrived survives a failure and the end of the process`() {
        replies(Reply(body = content, cutAt = 100_000), Reply(503))
        val step = assertIs<MicrogStep.Failed>(process().apply { start() }.outcome().step)
        assertEquals(Problem.CONNECTION, step.problem)
        assertEquals(part.length(), step.arrived)
        assertTrue(step.arrived > 0)

        replies(Reply(body = content))
        val again = process(Job(job))
        assertEquals(MicrogStep.Idle(step.arrived), again.state.value.step)
        again.start()
        assertIs<MicrogStep.Ready>(again.outcome().step)
        assertContentEquals(content, apk.readBytes())
    }

    @Test fun `a truncated file from the server is not accepted`() {
        replies(Reply(body = content.copyOf(200_000)), Reply(416))
        val step = assertIs<MicrogStep.Failed>(process().apply { start() }.outcome().step)
        assertEquals(Problem.CONNECTION, step.problem)
        assertFalse(apk.exists())
    }

    @Test fun `a redirect to http is not followed`() {
        replies(Reply(302, location = "http://example.test/b.apk"), Reply(body = content))
        assertRefused(Problem.INSECURE)
        assertEquals(1, server.requests.size)
    }

    @Test fun `a missing file is not tried again`() {
        replies(Reply(404))
        assertRefused(Problem.REFUSED)
        assertEquals(1, server.requests.size)
    }

    @Test fun `another hash`() {
        replies(Reply(body = content.clone().also { it[5] = (it[5] + 1).toByte() }))
        assertRefused(Problem.CORRUPT)
    }

    @Test fun `too large`() {
        replies(Reply(body = content + 1))
        assertRefused(Problem.CORRUPT)
    }

    @Test fun `another package, version or signer, or no app at all`() {
        replies(Reply(body = content))
        for (wrong in listOf(expected.copy(packageName = "other"), expected.copy(versionCode = 6), expected.copy(signers = setOf("them")), expected.copy(signers = setOf("us", "them")), null)) {
            phone.archive = wrong
            assertRefused(Problem.WRONG_APP)
        }
    }

    @Test fun `a file changed after its check is caught before the next install`() {
        replies(Reply(body = content))
        val flow = process().apply { start() }
        flow.outcome()
        flow.installStarting()
        apk.writeBytes(content.reversedArray())
        flow.start()
        assertEquals(MicrogStep.Failed(Problem.CORRUPT), flow.until { it.step is MicrogStep.Failed }.step)
        assertFalse(apk.exists())
    }

    @Test fun `nothing is downloaded over another signer's app or a current one`() = runBlocking {
        replies(Reply(body = content))
        for (present in listOf(expected.copy(signers = setOf("them")), expected.copy(versionCode = 8))) {
            phone.microg = present
            val flow = process().apply { start() }
            flow.until { it.present != null }
            Thread.sleep(100)
            assertEquals(MicrogStep.Idle(), flow.state.value.step)
        }
        assertEquals(0, server.requests.size)
    }

    @Test fun `cancelling removes the file and does not connect again`() {
        replies(Reply(body = content, cutAt = 100_000, stall = true))
        val flow = process().apply { start() }
        flow.until { (it.step as? MicrogStep.Downloading)?.arrived ?: 0 > 0 }
        flow.cancel()
        flow.until { it.step == MicrogStep.Idle() }
        assertFalse(part.exists())
        assertEquals(1, server.requests.size)
    }
}
