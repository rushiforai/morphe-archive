package dev.mozkey.panta.patches.branding

import com.akshaykadam.pixelboard.patches.gboard.shared.ANDROID_NS
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class PantaLauncherIconTest {
    private fun launcher(doc: org.w3c.dom.Document): Element {
        val list = doc.getElementsByTagName("activity")
        return (0 until list.length).map { list.item(it) as Element }.single {
            it.getAttributeNS(ANDROID_NS, "name").endsWith(".launcher.LauncherActivity")
        }
    }

    @Test
    fun `launcher entry decoded with a resource value is enabled`() {
        val bytes = javaClass.classLoader
            .getResourceAsStream("gboard/18.0.3/package-rename/AndroidManifest.normalized.xml")!!
            .use { it.readBytes() }
        val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(bytes.inputStream())
        assertEquals("@bool/show_launcher_icon", launcher(doc).getAttributeNS(ANDROID_NS, "enabled"))

        assertTrue(showLauncherIconFromInstall(doc))
        assertEquals("", launcher(doc).getAttributeNS(ANDROID_NS, "enabled"))
        assertEquals(false, showLauncherIconFromInstall(doc))
    }
}
