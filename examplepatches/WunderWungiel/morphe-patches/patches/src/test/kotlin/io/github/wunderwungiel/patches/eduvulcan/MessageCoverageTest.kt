package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesProtocol
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessagesProtocol.Operation
import kotlin.test.*

class MessageCoverageTest {
    private val base = "https://host.example/city/api/"
    private val routes = mapOf(
        "messages/received/byBox" to ("GET" to Operation.RECEIVED),
        "messages/sent/byBox" to ("GET" to Operation.SENT),
        "messages/deleted/byBox" to ("GET" to Operation.DELETED),
        "addressbook" to ("GET" to Operation.CONTACTS),
        "messages/status" to ("POST" to Operation.STATUS),
        "messages/statuses" to ("POST" to Operation.STATUSES),
        "messages/importance" to ("POST" to Operation.IMPORTANCE),
        "message/withdrawn" to ("POST" to Operation.WITHDRAW),
        "messages" to ("POST" to Operation.SEND),
    )

    @Test
    fun `every classified route has exactly one method and renamed path`() {
        assertEquals(Operation.entries.toSet(), routes.values.map { it.second }.toSet())
        for ((path, request) in routes) {
            val (method, operation) = request
            val renamed = "${base}webmsg/$path"
            assertTrue(MessagesProtocol.owns(renamed))
            assertEquals(operation, MessagesProtocol.operation(method, renamed))
            assertNull(MessagesProtocol.operation(if (method == "GET") "POST" else "GET", renamed))
            val original = "${base}mobile/$path"
            assertTrue(MessagesProtocol.owns(original))
            assertNull(MessagesProtocol.operation(method, original))
        }
    }

    @Test
    fun `integration - all message paths in the exact snapshot have a classified route and are renamed`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        val patched = MessageEdits.apply(original)
        fun paths(bytes: ByteArray, prefix: String) = Regex("$prefix/(?:messages?|addressbook)(?:/[A-Za-z]+)*")
            .findAll(String(bytes, Charsets.ISO_8859_1)).map { it.value.substringAfter('/') }.toList()
        assertEquals(routes.keys.sorted(), paths(original, "mobile").sorted())
        assertEquals(routes.keys.sorted(), paths(patched, "webmsg").sorted())
        assertTrue(paths(patched, "mobile").isEmpty())
    }
}
