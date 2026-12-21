package io.github.wunderwungiel.patches.eduvulcan

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import io.github.wunderwungiel.patches.eduvulcan.runtime.AttachmentReader
import kotlin.test.*

class AttachmentReaderTest {
    private fun attachment(url: String, name: String = "Zażółć.pdf") = JsonObject().apply {
        addProperty("url", url)
        addProperty("nazwaPliku", name)
    }

    @Test
    fun `preserve signed URLs and duplicate filenames for the external launcher`() {
        val urls = listOf("https://files.example/1?sig=a%2Fb&expires=123", "https://files.example/2#view")
        val links = AttachmentReader.links(JsonArray().apply { urls.forEach { add(attachment(it)) } })
        assertEquals(urls, links.map { it.asJsonObject["Link"].asString })
        assertEquals(listOf("Zażółć.pdf", "Zażółć.pdf"), links.map { it.asJsonObject["Name"].asString })
    }

    @Test
    fun `escape characters that a browser would accept`() {
        val links = AttachmentReader.links(JsonArray().apply { add(attachment("https://files.example/my file|1.pdf?a=%20")) })
        assertEquals("https://files.example/my%20file%7C1.pdf?a=%20", links.single().asJsonObject["Link"].asString)
    }

    @Test
    fun `never pass on non web schemes embedded credentials and unexpected ports`() {
        for (url in listOf("http://files.example/a", "file:///data/local/a", "intent://a", "javascript:alert(1)",
            "https://user:password@files.example/a", "https://files.example:8080/a", "//files.example/a", "https:///a", "https://files.example/%zz")) {
            // The message and its other attachments stay readable, and the name shows that something is missing.
            val links = AttachmentReader.links(JsonArray().apply { add(attachment(url)); add(attachment("https://files.example/ok", "ok")) })
            assertEquals(listOf("https://eduvulcan.pl/", "https://files.example/ok"), links.map { it.asJsonObject["Link"].asString }, url)
            assertEquals("Zażółć.pdf (otwórz na eduvulcan.pl)", links[0].asJsonObject["Name"].asString)
        }
    }
}
