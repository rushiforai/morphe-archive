package io.github.wunderwungiel.patches.eduvulcan

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.github.wunderwungiel.patches.eduvulcan.runtime.MessageMapper
import kotlin.test.*

class MessageMapperTest {
    private fun json(text: String) = JsonParser.parseString(text).asJsonObject
    private fun row(read: Boolean = false) = json("""{"apiGlobalKey":"m-1","id":7,"data":"2026-12-20T08:00:00+01:00","temat":"Zażółć",
        "korespondenci":"Nadawca","skrzynka":"Odbiorca","przeczytana":$read,"wazna":true,"wycofana":false,"hasZalaczniki":true}""")
    private val details = """{"apiGlobalKey":"m-1","id":7,"data":"2026-12-20T08:00:00+01:00","temat":"Zażółć","nadawca":"Jan Test",
        "odbiorcy":["Odbiorca"],"tresc":"<p>gęślą &amp; jaźń</p>","odczytana":false,"wycofana":false,
        "zalaczniki":[{"nazwaPliku":"plik.pdf","url":"https://files.example/1"}]}"""

    @Test
    fun `map an unread received message to the app fields`() {
        val message = MessageMapper.received(row(), json(details), "box-1", null)
        assertEquals(json("""{"Id":"m-1","GlobalKey":"m-1","ThreadKey":"m-1","Subject":"Zażółć","Content":"<p>gęślą &amp; jaźń</p>",
            "Status":1,"SentAt":"2026-12-20T08:00:00+01:00","ReadAt":null,
            "Sender":{"Id":"","GlobalKey":"","Name":"Jan Test","HasRead":0},
            "Receiver":[{"Id":"box-1","GlobalKey":"box-1","Name":"Odbiorca","HasRead":0}],
            "Attachments":[{"Name":"plik.pdf","Link":"https://files.example/1"}],"Folder":1,"Importance":1,"Withdrawn":false}"""), message)
    }

    @Test
    fun `mark a read message through the only field the app checks`() {
        assertEquals("2026-12-20T08:00:00+01:00", MessageMapper.received(row(read = true), json(details), "box-1", null)["ReadAt"].asString)
    }

    @Test
    fun `reply context must identify both the original message and its mailbox`() {
        val reply = json("""{"apiGlobalKey":"reply-key","id":7,"uzytkownikSkrzynkaGlobalKey":"box-1","nadawcaSkrzynkaGlobalKey":"sender-1"}""")
        assertEquals("sender-1", MessageMapper.received(row(), json(details), "box-1", reply)["Sender"].asJsonObject["GlobalKey"].asString)
        assertFails { MessageMapper.received(row(), json(details), "other-box", reply) }
        reply.addProperty("id", 8)
        assertFails { MessageMapper.received(row(), json(details), "box-1", reply) }
    }

    @Test
    fun `map a sent message with every recipient's read state`() {
        val readers = JsonParser.parseString("""[{"nazwa":"Żaneta Test","dataPrzeczytania":"2026-12-20T09:00:00+01:00"},
            {"nazwa":"Jan Test","dataPrzeczytania":null}]""").asJsonArray
        val message = MessageMapper.sent(row(), json(details), readers, "box-1")
        assertEquals(2, message["Folder"].asInt)
        assertEquals(json("""{"Id":"box-1","GlobalKey":"box-1","Name":"Jan Test","HasRead":0}"""), message["Sender"])
        assertEquals(JsonParser.parseString("""[{"Id":"","GlobalKey":"","Name":"Żaneta Test","HasRead":1},
            {"Id":"","GlobalKey":"","Name":"Jan Test","HasRead":0}]"""), message["Receiver"])
        // The app reads the first recipient of a sent message without checking that there is one.
        assertFailsWith<IllegalStateException> { MessageMapper.sent(row(), json(details), JsonArray(), "box-1") }
        readers[0].asJsonObject.remove("dataPrzeczytania")
        assertFailsWith<IllegalStateException> { MessageMapper.sent(row(), json(details), readers, "box-1") }
    }

    /** MessagesSyncWorker.doPostProcess: the recipients the app keeps for a deleted message. */
    private fun kept(message: JsonObject, owner: String): List<String> {
        val all = message["Receiver"].asJsonArray.map { it.asJsonObject }
        val own = message["Sender"].asJsonObject["GlobalKey"].asString == owner
        return all.filter { own || it["GlobalKey"].asString == owner }.map { it["Name"].asString }
    }

    @Test
    fun `a deleted received message keeps the owner as recipient`() {
        for (recipients in listOf("[\"Odbiorca\"]", "[\"Ala\",\"Odbiorca\"]", "[]")) {
            val message = MessageMapper.deleted(row(read = true), json(details.replace("[\"Odbiorca\"]", recipients)), "box-1")
            assertEquals(3, message["Folder"].asInt)
            assertEquals("Jan Test", message["Sender"].asJsonObject["Name"].asString)
            assertEquals(listOf("Odbiorca"), kept(message, "box-1"))
        }
    }

    @Test
    fun `a deleted sent message keeps all its recipients`() {
        val own = row().apply { addProperty("skrzynka", "Jan Test") }
        val message = MessageMapper.deleted(own, json(details.replace("[\"Odbiorca\"]", "[\"Ala\",\"Ola\"]")), "box-1")
        assertEquals("box-1", message["Sender"].asJsonObject["GlobalKey"].asString)
        assertEquals(listOf("Ala", "Ola"), kept(message, "box-1"))
        assertFailsWith<IllegalStateException> { MessageMapper.deleted(own, json(details.replace("[\"Odbiorca\"]", "[]")), "box-1") }
    }

    @Test
    fun `only a withdrawn message may lack its body`() {
        val empty = details.replace("\"<p>gęślą &amp; jaźń</p>\"", "null")
        val withdrawn = row().apply { addProperty("wycofana", true) }
        val message = MessageMapper.received(withdrawn, json(empty), "box-1", null)
        assertEquals("", message["Content"].asString)
        assertTrue(message["Withdrawn"].asBoolean)
        assertFailsWith<IllegalStateException> { MessageMapper.received(row(), json(empty), "box-1", null) }
    }

    @Test
    fun `refuse incomplete or mismatched answers`() {
        for (field in listOf("apiGlobalKey", "temat", "nadawca", "tresc", "zalaczniki", "data")) {
            val broken: JsonObject = json(details).apply { remove(field) }
            assertFailsWith<IllegalStateException>(field) { MessageMapper.received(row(), broken, "box-1", null) }
        }
        assertFailsWith<IllegalStateException> { MessageMapper.received(row().apply { remove("przeczytana") }, json(details), "box-1", null) }
        assertFailsWith<IllegalStateException> { MessageMapper.received(row(), json(details.replace("m-1", "m-2")), "box-1", null) }
    }
}
