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
import kotlin.test.*

class MessagesClientTest {
    private val portal = FakePortal()
    private var accounts = listOf(account("a", "box-1"))
    private val opened = mutableListOf<String>()
    private val needed = mutableListOf<String>()
    private var stored = emptyMap<String, FolderSync.Stored>()

    private fun account(id: String, box: String) = assertNotNull(MailboxBinding.parse(id,
        "{\"state\":0,\"pupil__id\":1,\"message_box\":\"{\\\"GlobalKey\\\":\\\"$box\\\"}\"}", 1, "city", "HebeCE", "https://m.vulcan.net.pl/city/api"))

    private val client = MessagesClient(object : MessagesClient.Host {
        override fun accounts() = accounts
        override fun open(binding: MailboxBinding): WebSession {
            opened += binding.account
            return WebSession(PortalSite(binding.tenant), binding.box, portal, FakePortal.Login(), CookieJar(), "TestAgent") { }
        }
        override fun stored(binding: MailboxBinding) = stored
        override fun loginNeeded(account: String) { needed += account }
    }, SendReconciliation(FakePortal.Journal()) { 0 })

    private fun call(operation: Operation = Operation.RECEIVED, box: String = "box-1", pupil: String = "1", lastId: String = "-2147483648") =
        MessagesBackend.Call(operation, mapOf("box" to box, "pupilId" to pupil, "lastId" to lastId, "pageSize" to "500"), null, 0)

    private fun row(id: Int, read: Boolean = true) = """{"apiGlobalKey":"m-$id","id":$id,"data":"2026-12-20T08:00:00+01:00",
        "temat":"Temat $id","korespondenci":"Nadawca","skrzynka":"Odbiorca","przeczytana":$read,"wazna":false,"wycofana":false,"hasZalaczniki":false}"""
    private fun details(id: Int, read: Boolean = true) = """{"apiGlobalKey":"m-$id","id":$id,"data":"2026-12-20T08:00:00+01:00",
        "temat":"Temat $id","nadawca":"Nadawca","odbiorcy":["Odbiorca"],"tresc":"<p>Treść $id</p>","odczytana":$read,"wycofana":false,"zalaczniki":[]}"""

    private fun serve(vararg ids: Int, box: String = "box-1") {
        portal.api = { path ->
            when {
                "Skrzynka?" in path -> {
                    val cursor = path.substringAfter("idLastWiadomosc=").substringBefore("&").toInt()
                    FakePortal.json(ids.filter { cursor == 0 || it <= cursor }.take(50).joinToString(",", "[", "]") { row(it) })
                }
                path.startsWith("WiadomoscOdpowiedzPrzekaz") -> FakePortal.json("""{"apiGlobalKey":"reply-key","id":${path.substringAfter("m-").toInt()},"nadawcaSkrzynkaGlobalKey":"sender-1","uzytkownikSkrzynkaGlobalKey":"$box"}""")
                path.startsWith("WiadomoscOdbiorcy") -> FakePortal.json("""[{"nazwa":"Odbiorca","dataPrzeczytania":null}]""")
                else -> FakePortal.json(details(path.substringAfter("m-").toInt()))
            }
        }
    }

    @Test
    fun `return every received page in order with every body`() {
        serve(*(120 downTo 1).toList().toIntArray())
        val rows = client.handle(call()).asJsonArray
        assertEquals((120 downTo 1).map { "m-$it" }, rows.map { it.asJsonObject["Id"].asString })
        assertEquals((120 downTo 1).map { "<p>Treść $it</p>" }, rows.map { it.asJsonObject["Content"].asString })
        assertTrue(portal.headers.keys.none { it.startsWith("PUT") })
        assertEquals(1, portal.logins.get())
    }

    @Test
    fun `read every folder from its own list`() {
        serve(2, 1)
        val working = portal.api
        val paths = java.util.Collections.synchronizedList(mutableListOf<String>())
        portal.api = { paths += it; working(it) }
        for ((operation, list, folder) in listOf(
            Triple(Operation.RECEIVED, "OdebraneSkrzynka", 1),
            Triple(Operation.SENT, "WyslaneSkrzynka", 2),
            Triple(Operation.DELETED, "UsunieteSkrzynka", 3),
        )) {
            paths.clear()
            val rows = client.handle(call(operation)).asJsonArray.map { it.asJsonObject }
            assertEquals(listOf("m-2", "m-1"), rows.map { it["Id"].asString })
            assertTrue(rows.all { it["Folder"].asInt == folder })
            assertEquals("$list?globalKeySkrzynka=box-1&idLastWiadomosc=0&pageSize=50", paths.first())
            assertEquals(if (operation == Operation.SENT) 2 else 0, paths.count { it.startsWith("WiadomoscOdbiorcy") })
        }
        assertEquals(1, portal.logins.get())
        assertTrue(portal.sent.none { it.startsWith("PUT") })
    }

    @Test
    fun `skip messages that the app already has`() {
        serve(2, 1)
        stored = mapOf("m-1" to FolderSync.Stored(1, true, false, false, 0, 1, true))
        assertEquals(listOf("m-2"), client.handle(call()).asJsonArray.map { it.asJsonObject["Id"].asString })
    }

    @Test
    fun `answer the app's own next page with nothing`() {
        // The app asks for one when an answer happens to hold exactly as many messages as its page size.
        serve(2, 1)
        assertEquals(0, client.handle(call(lastId = "m-1")).asJsonArray.size())
        assertTrue(portal.sent.isEmpty())
    }

    @Test
    fun `an empty folder is not a failure`() {
        serve()
        for (operation in listOf(Operation.RECEIVED, Operation.SENT, Operation.DELETED)) {
            assertEquals(0, client.handle(call(operation)).asJsonArray.size())
        }
    }

    @Test
    fun `a sent message without recipients is left out`() {
        serve(2, 1)
        val working = portal.api
        portal.api = { if (it.startsWith("WiadomoscOdbiorcy") && it.endsWith("m-1")) FakePortal.json("[]") else working(it) }
        assertEquals(listOf("m-2"), client.handle(call(Operation.SENT)).asJsonArray.map { it.asJsonObject["Id"].asString })
    }

    @Test
    fun `one failed body leaves out only its message`() {
        serve(3, 2, 1)
        val working = portal.api
        for (broken in listOf(FakePortal.json("null"), FakePortal.json(details(9)), WebSession.Response(500, null, null, emptyList(), ""))) {
            portal.api = { if (it.endsWith("m-2")) broken else working(it) }
            assertEquals(listOf("m-3", "m-1"), client.handle(call()).asJsonArray.map { it.asJsonObject["Id"].asString })
        }
    }

    @Test
    fun `refuse unknown mailboxes before any request`() {
        assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> { client.handle(call(box = "box-2")) }.reason)
        assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> { client.handle(call(pupil = "2")) }.reason)
        assertTrue(portal.sent.isEmpty())
    }

    @Test
    fun `discard a page when its account disappears meanwhile`() {
        serve(1)
        val working = portal.api
        portal.api = { accounts = emptyList(); working(it) }
        assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> { client.handle(call()) }.reason)
    }

    @Test
    fun `replace the session of a changed identity and drop a forgotten one`() {
        serve(1)
        client.handle(call())
        client.handle(call())
        assertEquals(listOf("a"), opened)
        client.forget("a")
        client.handle(call())
        assertEquals(listOf("a", "a"), opened)
        accounts = listOf(account("a", "box-other"))
        serve(1, box = "box-other")
        client.handle(call(box = "box-other"))
        assertEquals(3, opened.size)
    }

    @Test
    fun `report the account whose login is needed`() {
        portal.loginAnswer = { FakePortal.page(FakePortal.REJECTED) }
        assertEquals(Reason.LOGIN_NEEDED, assertFailsWith<SessionException> { client.handle(call()) }.reason)
        assertEquals(listOf("a"), needed)
    }

    @Test
    fun `refuse missing write bodies without a request`() {
        assertFailsWith<SessionException> { client.handle(call(Operation.WITHDRAW)) }
        assertFailsWith<SessionException> { client.handle(call(Operation.SEND)) }
        assertTrue(portal.sent.isEmpty())
    }

    @Test
    fun `fetch contacts for each requested mailbox and refuse an unknown mailbox`() {
        accounts = listOf(account("a", "box-1"), account("b", "box-other"))
        portal.api = { path ->
            val box = path.substringAfter('=')
            val category = path.substringBefore('?')
            assertTrue(category in setOf("Pracownicy", "Uczniowie", "Opiekunowie"))
            assertTrue(path.contains("?globalKeySkrzynka="))
            FakePortal.json(if (box == "box-other" && category != "Pracownicy") "[]" else
                """[{"skrzynkaGlobalKey":"$category-$box","nazwa":"Recipient","oddzial":"2A"}]""")
        }
        for (box in listOf("box-1", "box-other")) {
            val contacts = client.handle(call(Operation.CONTACTS, box)).asJsonArray
            val categories = if (box == "box-1") mapOf("Pracownicy" to "P", "Uczniowie" to "U", "Opiekunowie" to "O") else mapOf("Pracownicy" to "P")
            assertEquals(categories.mapKeys { (category, _) -> "$category-$box" },
                contacts.associate { it.asJsonObject["GlobalKey"].asString to it.asJsonObject["Group"].asString })
        }
        assertEquals(listOf("a", "b"), opened)
        assertFailsWith<SessionException> { client.handle(call(Operation.CONTACTS, "unknown")) }
        assertTrue(portal.writes.isEmpty())
    }

    @Test
    fun `reject contacts when their account is removed during the request`() {
        portal.api = {
            accounts = emptyList()
            FakePortal.json(if (it.startsWith("Pracownicy?")) """[{"skrzynkaGlobalKey":"recipient","nazwa":"Recipient"}]""" else "[]")
        }
        assertFailsWith<SessionException> { client.handle(call(Operation.CONTACTS)) }
    }

    @Test
    fun `refresh stored received messages missing their reply mailbox`() {
        serve(1)
        stored = mapOf("m-1" to FolderSync.Stored(1, true, false, false, 0, 1, false))
        val message = client.handle(call()).asJsonArray.single().asJsonObject
        assertEquals("sender-1", message["Sender"].asJsonObject["GlobalKey"].asString)
        assertTrue(portal.writes.isEmpty())
    }

    /** The app sends the payload inside an envelope with its own metadata. */
    private fun change(operation: Operation, body: String) =
        MessagesBackend.Call(operation, emptyMap(), com.google.gson.JsonParser.parseString("""{"AppName":"x","RequestId":"r","Envelope":$body}"""), 0)

    private fun item(key: String, extra: String) = """{"BoxKey":"box-1","MessageKey":"$key",$extra}"""

    /** A mutable web: the received list and the trash, which writes change as the real portal would. */
    private class Web(var read: Boolean = false, var important: Boolean = false, var trashed: Boolean = false) {
        fun row() = """{"apiGlobalKey":"m-1","id":1,"przeczytana":$read,"wazna":$important,"wycofana":false}"""
        fun list(path: String) = when {
            "OdebraneSkrzynka" in path -> if (trashed) "[]" else "[${row()}]"
            "UsunieteSkrzynka" in path -> if (trashed) "[${row()}]" else "[]"
            else -> error(path)
        }
    }

    private fun serve(web: Web, onWrite: (String) -> Unit = { }) {
        portal.api = { FakePortal.json(web.list(it)) }
        portal.write = {
            onWrite(it)
            WebSession.Response(200, null, null, emptyList(), "")
        }
    }

    private fun withdrawal(key: String = "m-1", pupil: String = "1", box: String = "box-1") =
        change(Operation.WITHDRAW, """{"BoxKey":"$box","MessageKey":"$key","PupilId":$pupil}""")

    @Test
    fun `withdraw sent mail once and return the app boolean only after confirmation`() {
        var withdrawn = false
        portal.api = { path ->
            assertTrue(path.startsWith("WyslaneSkrzynka?globalKeySkrzynka=box-1&"))
            FakePortal.json("""[{"apiGlobalKey":"m-1","id":1,"wycofana":$withdrawn}]""")
        }
        portal.write = {
            withdrawn = true
            WebSession.Response(204, null, null, emptyList(), "")
        }
        assertTrue(client.handle(withdrawal()).asBoolean)
        client.forget("a")
        assertTrue(client.handle(withdrawal(pupil = "null")).asBoolean)
        assertTrue(client.handle(change(Operation.WITHDRAW, """{"BoxKey":"box-1","MessageKey":"m-1"}""")).asBoolean)
        assertEquals(listOf("""PUT WiadomoscWycofaj {"apiGlobalKey":"m-1"}"""), portal.writes)
    }

    @Test
    fun `do not withdraw from a different mailbox or pupil or a different folder`() {
        portal.api = { path ->
            assertTrue(path.startsWith("WyslaneSkrzynka?"))
            FakePortal.json("[]")
        }
        assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> { client.handle(withdrawal(pupil = "2")) }.reason)
        assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> { client.handle(withdrawal(box = "box-other")) }.reason)
        assertTrue(portal.sent.isEmpty())
        assertFailsWith<SessionException> { client.handle(withdrawal()) }
        assertTrue(portal.writes.isEmpty())
    }

    @Test
    fun `fail when withdrawal is rejected or sent mail remains visible`() {
        portal.api = { FakePortal.json("""[{"apiGlobalKey":"m-1","id":1,"wycofana":false}]""") }
        portal.write = { WebSession.Response(500, null, null, emptyList(), "") }
        assertFailsWith<SessionException> { client.handle(withdrawal()) }
        portal.write = { WebSession.Response(200, null, null, emptyList(), "") }
        assertFailsWith<SessionException> { client.handle(withdrawal()) }
        assertEquals(2, portal.writes.size)
    }

    @Test
    fun `a lost withdrawal answer is reconciled on the next request without another write`() {
        var withdrawn = false
        portal.api = { FakePortal.json("""[{"apiGlobalKey":"m-1","id":1,"wycofana":$withdrawn}]""") }
        portal.write = {
            withdrawn = true
            throw java.io.IOException("lost response")
        }
        assertFailsWith<SessionException> { client.handle(withdrawal()) }
        assertTrue(client.handle(withdrawal()).asBoolean)
        assertEquals(1, portal.writes.size)
    }

    @Test
    fun `mark a message read once and confirm it on the web`() {
        val web = Web()
        serve(web) { web.read = true }
        client.handle(change(Operation.STATUS, item("m-1", "\"Status\":1")))
        assertEquals(listOf("""PUT WiadomoscSzczegoly {"apiGlobalKey":"m-1"}"""), portal.writes)
        assertEquals("test-token", portal.headers["PUT /city/api/WiadomoscSzczegoly"]!!["X-V-RequestVerificationToken"])
        assertEquals("test-guid", portal.headers["PUT /city/api/WiadomoscSzczegoly"]!!["X-V-AppGuid"])
        client.handle(change(Operation.STATUS, item("m-1", "\"Status\":1")))
        assertEquals(1, portal.writes.size)
    }

    @Test
    fun `fail when the web does not show the message as read`() {
        serve(Web())
        assertFailsWith<SessionException> { client.handle(change(Operation.STATUS, item("m-1", "\"Status\":1"))) }
        assertEquals(1, portal.writes.size)
    }

    @Test
    fun `fail without a write when the message is not found or the status is unknown`() {
        serve(Web())
        assertFailsWith<SessionException> { client.handle(change(Operation.STATUS, item("m-9", "\"Status\":1"))) }
        assertFailsWith<UnsupportedOperationException> { client.handle(change(Operation.STATUS, item("m-1", "\"Status\":0"))) }
        assertTrue(portal.writes.isEmpty())
    }

    @Test
    fun `toggle importance only when it differs from the wanted state`() {
        val web = Web()
        serve(web) { web.important = !web.important }
        client.handle(change(Operation.IMPORTANCE, item("m-1", "\"Importance\":false")))
        assertTrue(portal.writes.isEmpty())
        client.handle(change(Operation.IMPORTANCE, item("m-1", "\"Importance\":true")))
        client.handle(change(Operation.IMPORTANCE, item("m-1", "\"Importance\":true")))
        assertEquals(listOf("""PUT WiadomoscWazna {"apiGlobalKey":"m-1"}"""), portal.writes)
        client.handle(change(Operation.IMPORTANCE, item("m-1", "\"Importance\":false")))
        assertEquals(2, portal.writes.size)
        assertFalse(web.important)
    }

    @Test
    fun `move to the trash and remove from it with confirmation`() {
        val web = Web()
        serve(web) { web.trashed = it.startsWith("POST MoveTrash") }
        client.handle(change(Operation.STATUSES, "[" + item("m-1", "\"Status\":2") + "]"))
        assertEquals("""POST MoveTrash ["m-1"]""", portal.writes.single())
        assertTrue(web.trashed)
        serve(web) { web.trashed = !it.startsWith("POST Delete") }
        client.handle(change(Operation.STATUSES, "[" + item("m-1", "\"Status\":3") + "]"))
        assertEquals("""POST Delete ["m-1"]""", portal.writes.last())
        assertFalse(web.trashed)
    }

    @Test
    fun `refuse a removal that does not fit the folder or mixes statuses`() {
        val web = Web()
        serve(web)
        assertFailsWith<SessionException> { client.handle(change(Operation.STATUSES, "[" + item("m-1", "\"Status\":3") + "]")) }
        assertFailsWith<SessionException> {
            client.handle(change(Operation.STATUSES, "[" + item("m-1", "\"Status\":2") + "," + item("m-2", "\"Status\":3") + "]"))
        }
        assertTrue(portal.writes.isEmpty())
    }

    /** A trash of many rows, which a write changes before its answer is lost if wanted. */
    private inner class Trash(var trashed: List<Int>, var others: List<Int> = emptyList(), var lose: Boolean = false) {
        var reads = 0
        init {
            portal.api = { path ->
                val rows = when {
                    "UsunieteSkrzynka" in path -> trashed.also { reads++ }
                    "OdebraneSkrzynka" in path -> others
                    else -> emptyList()
                }
                val cursor = path.substringAfter("idLastWiadomosc=").substringBefore("&").toInt()
                FakePortal.json(rows.sortedDescending().filter { cursor == 0 || it <= cursor }.take(50).joinToString(",", "[", "]") { row(it) })
            }
            portal.write = { request ->
                val ids = Regex("m-(\\d+)").findAll(request).map { it.groupValues[1].toInt() }.toList()
                if (request.startsWith("POST MoveTrash")) { others = others - ids.toSet(); trashed = trashed + ids } else trashed = trashed - ids.toSet()
                if (lose) throw java.io.IOException("answer lost")
                WebSession.Response(204, null, null, emptyList(), "")
            }
        }
        fun remove(status: Int, ids: List<Int>) =
            client.handle(change(Operation.STATUSES, ids.joinToString(",", "[", "]") { item("m-$it", "\"Status\":$status") }))
    }

    @Test
    fun `a removal whose answer was lost succeeds on the next attempt without another write`() {
        for (status in listOf(2, 3)) {
            portal.writes.clear()
            val web = if (status == 2) Trash(listOf(1), listOf(5), lose = true) else Trash(listOf(5, 1), lose = true)
            assertFailsWith<SessionException> { web.remove(status, listOf(5)) }
            web.remove(status, listOf(5))
            assertEquals(1, portal.writes.size)
        }
    }

    @Test
    fun `write only the messages that are not removed yet`() {
        val web = Trash(listOf(7), listOf(6, 5))
        web.remove(2, listOf(7, 6))
        assertEquals("""POST MoveTrash ["m-6"]""", portal.writes.single())
        portal.writes.clear()
        web.remove(3, listOf(7, 9))
        assertEquals("""POST Delete ["m-7"]""", portal.writes.single())
    }

    @Test
    fun `a large batch reads the trash once before and once after the write`() {
        val web = Trash((1..120).toList(), (201..250).toList())
        web.remove(2, (201..250).toList())
        assertEquals(1, portal.writes.size)
        assertTrue(web.reads <= 8, "${web.reads}")
        web.reads = 0
        web.remove(3, (1..50).toList())
        assertTrue(web.reads <= 8, "${web.reads}")
    }

    @Test
    fun `do not call a message deleted when the trash is too long to know`() {
        val web = Trash((1000..1600).toList())
        assertFailsWith<SessionException> { web.remove(3, listOf(5)) }
        assertTrue(portal.writes.isEmpty())
    }

    @Test
    fun `an unusual attachment link does not stop the folder`() {
        serve(2, 1)
        val working = portal.api
        portal.api = { path ->
            if (path == "WiadomoscSzczegoly?apiGlobalKey=m-2") FakePortal.json(details(2).replace("\"zalaczniki\":[]",
                "\"zalaczniki\":[{\"nazwaPliku\":\"a\",\"url\":\"http://files.example/a b\"}]")) else working(path)
        }
        assertEquals(listOf("m-2", "m-1"), client.handle(call()).asJsonArray.map { it.asJsonObject["Id"].asString })
    }

    @Test
    fun `refuse a write for another mailbox without any request`() {
        assertEquals(Reason.IDENTITY, assertFailsWith<SessionException> {
            client.handle(change(Operation.STATUS, """{"BoxKey":"box-other","MessageKey":"m-1","Status":1}"""))
        }.reason)
        assertTrue(portal.sent.isEmpty())
    }

    @Test
    fun `repeat a write only after a refusal and never after a lost answer`() {
        val web = Web()
        serve(web) { web.read = true }
        var refusals = 1
        val accept = portal.write
        portal.write = { if (refusals-- > 0) WebSession.Response(401, null, null, emptyList(), "") else accept(it) }
        client.handle(change(Operation.STATUS, item("m-1", "\"Status\":1")))
        assertEquals(2, portal.writes.size)
        web.read = false
        portal.write = { throw java.io.IOException("lost") }
        assertFailsWith<SessionException> { client.handle(change(Operation.STATUS, item("m-1", "\"Status\":1"))) }
        assertEquals(3, portal.writes.size)
    }

    @Test
    fun `a message whose request always fails does not fail every later sync`() {
        serve(3, 2, 1)
        val working = portal.api
        portal.api = { if (it.endsWith("m-2")) WebSession.Response(500, null, null, emptyList(), "") else working(it) }
        assertEquals(2, client.handle(call()).asJsonArray.size())
        stored = listOf("m-3", "m-1").associateWith { FolderSync.Stored(1, true, false, false, 0, 1, true) }
        assertEquals(0, client.handle(call()).asJsonArray.size())
        portal.api = working
        assertEquals(listOf("m-2"), client.handle(call()).asJsonArray.map { it.asJsonObject["Id"].asString })
    }

    @Test
    fun `do not call a message deleted when another folder is too long to know`() {
        val web = Trash(listOf(7), (1000..1600).toList() + 5)
        assertFailsWith<SessionException> { web.remove(3, listOf(5)) }
        assertTrue(portal.writes.isEmpty())
    }
}
