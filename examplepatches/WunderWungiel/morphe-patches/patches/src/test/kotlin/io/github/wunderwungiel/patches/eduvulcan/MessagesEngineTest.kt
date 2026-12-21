package io.github.wunderwungiel.patches.eduvulcan

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesBackend
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesEngine
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesProtocol
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesProtocol.Operation
import java.net.URL
import java.nio.ByteBuffer
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import kotlin.test.*
import org.chromium.net.*

class MessagesEngineTest {
    private val base = "https://host.example/tenant/api/"

    @Test
    fun `match only renamed message paths and never pass an unknown one on`() {
        assertFalse(MessagesProtocol.owns(base + "mobile/school/lucky?pupilId=1"))
        assertFalse(MessagesProtocol.owns(base + "mobile/grade/byPupil?next=/webmsg/messages"))
        assertTrue(MessagesProtocol.owns(base + "webmsg/anything"))
        val expected = mapOf(
            "GET webmsg/messages/received/byBox" to Operation.RECEIVED,
            "GET webmsg/messages/sent/byBox" to Operation.SENT,
            "GET webmsg/messages/deleted/byBox" to Operation.DELETED,
            "GET webmsg/addressbook" to Operation.CONTACTS,
            "POST webmsg/messages/status" to Operation.STATUS,
            "POST webmsg/messages/statuses" to Operation.STATUSES,
            "POST webmsg/messages/importance" to Operation.IMPORTANCE,
            "POST webmsg/message/withdrawn" to Operation.WITHDRAW,
            "POST webmsg/messages" to Operation.SEND,
        )
        for ((request, operation) in expected) {
            val (method, path) = request.split(" ")
            assertEquals(operation, MessagesProtocol.operation(method, "$base$path?box=a%20b"))
            assertNull(MessagesProtocol.operation(if (method == "GET") "POST" else "GET", base + path))
        }
        assertNull(MessagesProtocol.operation("GET", base + "webmsg/messages/received/byBox/extra"))
        assertEquals(mapOf("box" to "a b", "lastId" to "-1"), MessagesProtocol.query(base + "webmsg/addressbook?box=a%20b&lastId=-1"))
    }

    @Test
    fun `other requests reach the original engine unchanged`() {
        val original = RecordingEngine()
        val engine = MessagesEngine(original, Backend { error("not called") }, 1000)
        val callback = Recorder()
        val direct = Executor { it.run() }
        assertSame(original.builder, engine.newUrlRequestBuilder(base + "mobile/school/lucky", callback, direct))
        assertSame(original.builder, engine.newUrlRequestBuilder(base + "mobile/grades/byPupil?next=/mobile/messages", callback, direct))
        assertEquals(listOf(base + "mobile/school/lucky", base + "mobile/grades/byPupil?next=/mobile/messages"), original.urls)
        assertSame(callback, original.callback)
        assertSame(direct, original.executor)
        engine.shutdown()
        assertTrue(original.stopped)
    }

    @Test
    fun `answer a list in small reads with the app envelope`() {
        val items = JsonArray().apply { repeat(40) { add("zażółć-$it") } }
        val result = run("GET", "webmsg/messages/received/byBox?box=B", backend = Backend { call ->
            assertEquals(Operation.RECEIVED, call.operation)
            assertEquals("B", call.query["box"])
            items
        })
        assertEquals("started,succeeded", result.events)
        assertEquals(200, result.status)
        val answer = JsonParser.parseString(result.text).asJsonObject
        assertEquals(items, answer["Envelope"])
        assertEquals(0, answer["Status"].asJsonObject["Code"].asInt)
    }

    @Test
    fun `pass the upload body and report failures without details`() {
        val sent = run("POST", "webmsg/messages/status", "{\"Envelope\":{\"Status\":1}}", Backend { call ->
            JsonPrimitive(call.body.asJsonObject["Envelope"].asJsonObject["Status"].asInt == 1)
        })
        assertTrue(JsonParser.parseString(sent.text).asJsonObject["Envelope"].asBoolean)
        for (failed in listOf(
            run("GET", "webmsg/addressbook", backend = Backend { throw IllegalStateException("secret detail") }),
            run("GET", "webmsg/unknown", backend = Backend { fail("not called") }),
            run("GET", "mobile/messages/unknown", backend = Backend { fail("not called") }),
            run("GET", "mobile/addressbook", backend = Backend { fail("not called") }),
            run("POST", "webmsg/messages/received/byBox", backend = Backend { fail("not called") }),
            run("POST", "webmsg/messages/status", "not json", Backend { fail("not called") }),
        )) {
            assertEquals("started,succeeded", failed.events)
            assertFalse(failed.text.contains("secret"))
            val status = JsonParser.parseString(failed.text).asJsonObject["Status"].asJsonObject
            assertFalse(status["Code"].asInt in setOf(0, 100, 108, 110, 111))
        }
    }

    @Test
    fun `time out once and ignore the late answer`() {
        val release = CountDownLatch(1)
        val result = run("GET", "webmsg/addressbook", backend = Backend { release.await(); JsonArray() }, timeout = 100)
        release.countDown()
        Thread.sleep(50)
        assertEquals("started,succeeded", result.events)
        assertNotEquals(0, JsonParser.parseString(result.text).asJsonObject["Status"].asJsonObject["Code"].asInt)
    }

    @Test
    fun `tell the backend when the request began and not when its body was read`() {
        var started = 0L
        val slow = object : UploadDataProvider() {
            override fun getLength() = 2L
            override fun read(sink: UploadDataSink, buffer: ByteBuffer) {
                Thread.sleep(300)
                buffer.put("{}".toByteArray())
                sink.onReadSucceeded(false)
            }
            override fun rewind(sink: UploadDataSink) = error("unused")
        }
        val callback = Recorder()
        val request = MessagesEngine(RecordingEngine(), Backend { started = it.started; JsonArray() }, 5000)
            .newUrlRequestBuilder(base + "webmsg/messages/status", callback, pool).setHttpMethod("POST").setUploadDataProvider(slow, pool).build()
        val before = System.currentTimeMillis()
        request.start()
        assertTrue(callback.done.await(5, TimeUnit.SECONDS))
        assertTrue(started - before in 0..200, "${started - before}")
    }

    @Test
    fun `cancel completes exactly once`() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val callback = Recorder()
        val request = MessagesEngine(RecordingEngine(), Backend { entered.countDown(); release.await(); JsonArray() }, 5000)
            .newUrlRequestBuilder(base + "webmsg/addressbook", callback, pool).build()
        request.start()
        assertTrue(entered.await(5, TimeUnit.SECONDS))
        request.cancel()
        request.cancel()
        assertTrue(callback.done.await(5, TimeUnit.SECONDS))
        release.countDown()
        Thread.sleep(50)
        assertEquals("canceled", callback.events)
        assertTrue(request.isDone)
        assertFailsWith<IllegalStateException> { request.start() }
    }

    @Test
    fun `survive an executor that has shut down`() {
        val request = MessagesEngine(RecordingEngine(), Backend { JsonArray() }, 1000)
            .newUrlRequestBuilder(base + "webmsg/addressbook", Recorder(), Executor { throw RejectedExecutionException() }).build()
        request.start()
        for (i in 0 until 100) { if (request.isDone) break; Thread.sleep(10) }
        assertTrue(request.isDone)
    }

    private val pool = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }

    private fun run(method: String, path: String, body: String? = null, backend: MessagesBackend, timeout: Long = 5000): Recorder {
        val callback = Recorder()
        val builder = MessagesEngine(RecordingEngine(), backend, timeout).newUrlRequestBuilder(base + path, callback, pool)
            .setHttpMethod(method).addHeader("a", "b")
        if (body != null) builder.setUploadDataProvider(UploadDataProviders.create(body.toByteArray()), pool)
        builder.build().start()
        assertTrue(callback.done.await(5, TimeUnit.SECONDS))
        return callback
    }

    private class Backend(val answer: (MessagesBackend.Call) -> JsonElement) : MessagesBackend {
        override fun handle(call: MessagesBackend.Call) = answer(call)
    }

    private class Recorder : UrlRequest.Callback() {
        private val log = java.util.Collections.synchronizedList(mutableListOf<String>())
        private val bytes = java.io.ByteArrayOutputStream()
        val done = CountDownLatch(1)
        var status = 0
        val events get() = log.joinToString(",")
        val text get() = bytes.toString(Charsets.UTF_8)
        override fun onRedirectReceived(request: UrlRequest, info: UrlResponseInfo, location: String) { log += "redirect" }
        override fun onResponseStarted(request: UrlRequest, info: UrlResponseInfo) {
            log += "started"
            status = info.httpStatusCode
            assertEquals(listOf("application/json; charset=utf-8"), info.allHeaders["content-type"])
            request.read(ByteBuffer.allocateDirect(32))
        }
        override fun onReadCompleted(request: UrlRequest, info: UrlResponseInfo, buffer: ByteBuffer) {
            buffer.flip()
            val chunk = ByteArray(buffer.remaining()).also { buffer.get(it) }
            bytes.write(chunk)
            buffer.clear()
            request.read(buffer)
        }
        override fun onSucceeded(request: UrlRequest, info: UrlResponseInfo) { log += "succeeded"; done.countDown() }
        override fun onFailed(request: UrlRequest, info: UrlResponseInfo?, error: CronetException) { log += "failed"; done.countDown() }
        override fun onCanceled(request: UrlRequest, info: UrlResponseInfo?) { log += "canceled"; done.countDown() }
    }

    private class RecordingEngine : CronetEngine() {
        val urls = mutableListOf<String>()
        var callback: UrlRequest.Callback? = null
        var executor: Executor? = null
        var stopped = false
        val builder = object : UrlRequest.Builder() {
            override fun setHttpMethod(method: String) = this
            override fun addHeader(header: String, value: String) = this
            override fun disableCache() = this
            override fun setPriority(priority: Int) = this
            override fun setUploadDataProvider(provider: UploadDataProvider, executor: Executor) = this
            override fun allowDirectExecutor() = this
            override fun build() = error("unused")
        }
        override fun newUrlRequestBuilder(url: String, callback: UrlRequest.Callback, executor: Executor): UrlRequest.Builder {
            urls += url; this.callback = callback; this.executor = executor
            return builder
        }
        override fun getVersionString() = "test"
        override fun shutdown() { stopped = true }
        override fun startNetLogToFile(fileName: String, logAll: Boolean) = Unit
        override fun stopNetLog() = Unit
        override fun getGlobalMetricsDeltas() = ByteArray(0)
        override fun openConnection(url: URL) = error("unused")
        override fun createURLStreamHandlerFactory() = error("unused")
    }
}
