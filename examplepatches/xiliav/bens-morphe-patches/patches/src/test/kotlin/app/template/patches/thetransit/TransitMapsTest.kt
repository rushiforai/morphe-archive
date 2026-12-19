package app.template.patches.thetransit

import org.junit.Assert.*
import org.junit.Test
import java.io.StringWriter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

class TransitMapsTest {
    private val custom = "AIza" + "x".repeat(35)
    private val legacy = "com.google.android.maps.v2.API_KEY"
    private val modern = "com.google.android.geo.API_KEY"
    private fun parse(xml: String, aware: Boolean) = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = aware
    }.newDocumentBuilder().parse(xml.byteInputStream())

    private fun entry(name: String) = """<meta-data android:name="$name" android:value="old"/>"""
    private fun manifest(entries: String, aware: Boolean = true) = parse("""
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">
          <application>$entries<activity>${entry(legacy)}</activity></application>
        </manifest>
    """, aware)

    @Test fun blankOptionUsesBundledKey() {
        for (option in listOf(null, "", "  ")) {
            assertTrue(transitMapsKey(option) == bundledTransitMapsKey)
            assertTrue(transitMapsKey(option).matches(Regex("AIza[A-Za-z0-9_-]{35}")))
        }
        assertEquals(custom, transitMapsKey(" $custom "))
    }

    @Test fun persistsAfterReopeningAndLeavesNestedMetadataAlone() {
        for (name in listOf(legacy, modern)) for (aware in listOf(true, false)) {
            val doc = manifest(entry(name), aware)
            configureMaps(doc, custom)
            val out = StringWriter()
            TransformerFactory.newInstance().newTransformer().transform(DOMSource(doc), StreamResult(out))
            val entries = parse(out.toString(), aware).getElementsByTagName("meta-data")
            assertEquals(custom, entries.item(0).attributes.getNamedItem("android:value").nodeValue)
            assertEquals("old", entries.item(1).attributes.getNamedItem("android:value").nodeValue)
        }
    }

    @Test fun rejectsAmbiguousOrMissingKeys() {
        for (entries in listOf("", entry(legacy) + entry(modern))) {
            assertThrows(IllegalStateException::class.java) { configureMaps(manifest(entries), custom) }
        }
        assertThrows(IllegalArgumentException::class.java) { configureMaps(manifest(entry(legacy)), "") }
    }
}
