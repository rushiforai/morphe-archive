package app.template.patches.shared

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Registration of the shared native-themed Morphe settings surface + menu provider. */
class MorpheMenuManifestTest {

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

    private fun Document.elements(tag: String): List<Element> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    private val baseManifest = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="com.example.app">
            <application android:label="Example" android:theme="@style/AppTheme">
                <activity android:name="com.example.app.MainActivity" android:exported="true"/>
            </application>
        </manifest>
    """.trimIndent()

    @Test
    fun `registers the shared settings activity and startup provider`() {
        val doc = parse(baseManifest)
        installMorpheMenuManifest(doc)
        val activity = doc.elements("activity").single {
            it.getAttribute("android:name") == HOST_MORPHE_SETTINGS_ACTIVITY
        }
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("Morphe settings", activity.getAttribute("android:label"))
        val provider = doc.elements("provider").single {
            it.getAttribute("android:name") == MORPHE_MENU_PROVIDER
        }
        assertEquals("com.example.app.morphe.menu", provider.getAttribute("android:authorities"))
        assertEquals("false", provider.getAttribute("android:exported"))
    }

    @Test
    fun `is idempotent`() {
        val doc = parse(baseManifest)
        installMorpheMenuManifest(doc)
        installMorpheMenuManifest(doc)
        assertEquals(1, doc.elements("activity").count {
            it.getAttribute("android:name") == HOST_MORPHE_SETTINGS_ACTIVITY
        })
        assertEquals(1, doc.elements("provider").count {
            it.getAttribute("android:name") == MORPHE_MENU_PROVIDER
        })
        assertTrue(doc.elements("activity").any {
            it.getAttribute("android:name") == "com.example.app.MainActivity"
        })
    }
}
