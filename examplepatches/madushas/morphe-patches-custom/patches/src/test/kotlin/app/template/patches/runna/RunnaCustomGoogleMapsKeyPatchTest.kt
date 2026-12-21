package app.template.patches.runna

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchException
import app.template.patches.runna.shared.checkedMapsApiKey
import app.template.patches.runna.shared.customGoogleMapsKeyPatch
import app.template.patches.runna.shared.replaceMapsKeyString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class RunnaCustomGoogleMapsKeyPatchTest {
    private val validKey = "AIza" + "A".repeat(35)

    private fun stringsXml(body: String): Document {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        val resources = doc.createElement("resources")
        doc.appendChild(resources)
        resources.appendChild(doc.createElement("string").apply {
            setAttribute("name", "app_name")
            textContent = "Runna"
        })
        if (body.isNotEmpty()) {
            // Body is trusted test XML for the simple single-string shape.
            val wrapper = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(body.byteInputStream(Charsets.UTF_8)).documentElement
            resources.appendChild(doc.importNode(wrapper, true))
        }
        return doc
    }

    @Test
    fun `maps key patch is off by default and its option is optional`() {
        assertFalse(customGoogleMapsKeyPatch.default)
        assertEquals(setOf("apiKey"), customGoogleMapsKeyPatch.options.keys)
        @Suppress("UNCHECKED_CAST")
        val option = customGoogleMapsKeyPatch.options["apiKey"] as Option<String>
        assertFalse(option.required)
        assertEquals("", option.default)
        assertTrue(customGoogleMapsKeyPatch.description.orEmpty().contains("com.runbuddy.prod"))
    }

    @Test
    fun `blank option means stock key while invalid keys fail without echoing the input`() {
        assertNull(checkedMapsApiKey(null))
        assertNull(checkedMapsApiKey(""))
        assertNull(checkedMapsApiKey(" \t\r\n"))
        assertEquals(validKey, checkedMapsApiKey(" \t$validKey\r\n"))

        val badKey = "AIza" + "?".repeat(35)
        val error = assertThrows(PatchException::class.java) { checkedMapsApiKey(badKey) }
        assertFalse(error.message.orEmpty().contains(badKey.trim()))
        assertThrows(PatchException::class.java) { checkedMapsApiKey("AIza" + "A".repeat(34)) }
        assertThrows(PatchException::class.java) { checkedMapsApiKey("YOUR_GOOGLE_MAPS_API_KEY_HERE") }
        assertThrows(PatchException::class.java) { checkedMapsApiKey(validKey.dropLast(1)) }
        assertThrows(PatchException::class.java) { checkedMapsApiKey(validKey + "A") }
        assertThrows(PatchException::class.java) { checkedMapsApiKey("AIza" + "A".repeat(34) + "\n") }
    }

    @Test
    fun `replaceMapsKeyString updates only the Runna maps key entry`() {
        val doc = stringsXml(
            "<string name=\"google_maps_api_key_android\">STOCK_KEY_SENTINEL</string>",
        )
        replaceMapsKeyString(doc, validKey)
        val strings = doc.getElementsByTagName("string")
        val values = (0 until strings.length).associate {
            val el = strings.item(it) as Element
            el.getAttribute("name") to el.textContent
        }
        assertEquals("Runna", values["app_name"])
        assertEquals(validKey, values["google_maps_api_key_android"])
    }

    @Test
    fun `missing duplicate or non-literal maps key entries refuse without mutation`() {
        val missing = stringsXml("")
        assertThrows(PatchException::class.java) { replaceMapsKeyString(missing, validKey) }

        val duplicate = stringsXml(
            "<string name=\"google_maps_api_key_android\">ONE</string>",
        )
        duplicate.documentElement.appendChild(
            duplicate.createElement("string").apply {
                setAttribute("name", "google_maps_api_key_android")
                textContent = "TWO"
            },
        )
        assertThrows(PatchException::class.java) { replaceMapsKeyString(duplicate, validKey) }
        assertEquals(
            "ONE",
            (duplicate.getElementsByTagName("string").item(1) as Element).textContent,
        )

        val nested = stringsXml(
            "<string name=\"google_maps_api_key_android\"><b>ONE</b></string>",
        )
        assertThrows(PatchException::class.java) { replaceMapsKeyString(nested, validKey) }
        assertThrows(PatchException::class.java) { replaceMapsKeyString(stringsXml(
            "<string name=\"google_maps_api_key_android\">ONE</string>",
        ), "not-a-key") }
    }

    @Test
    fun `document with a DOCTYPE declaration refuses without editing`() {
        val docWithDoctype = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        docWithDoctype.appendChild(
            docWithDoctype.implementation.createDocumentType("resources", null, null),
        )
        val resources = docWithDoctype.createElement("resources")
        docWithDoctype.appendChild(resources)
        resources.appendChild(docWithDoctype.createElement("string").apply {
            setAttribute("name", "google_maps_api_key_android")
            textContent = "ONE"
        })
        assertThrows(PatchException::class.java) { replaceMapsKeyString(docWithDoctype, validKey) }
        assertEquals(
            "ONE",
            (docWithDoctype.getElementsByTagName("string").item(0) as Element).textContent,
        )
    }
}
