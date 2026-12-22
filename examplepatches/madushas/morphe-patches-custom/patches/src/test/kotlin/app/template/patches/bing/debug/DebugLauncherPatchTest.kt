package app.template.patches.bing.debug

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class DebugLauncherPatchTest {
    @Test
    fun `debug launcher is exported and idempotent`() {
        val document = documentWithDebugActivity()

        applyBingDebugLauncher(document)
        applyBingDebugLauncher(document)

        val aliases = document.getElementsByTagName("activity-alias")
        assertEquals(1, aliases.length)
        val alias = aliases.item(0) as Element
        assertEquals("true", alias.getAttribute("android:exported"))
        assertEquals(DEBUG_ACTIVITY, alias.getAttribute("android:targetActivity"))
        assertEquals("Copilot Debug", alias.getAttribute("android:label"))
        assertEquals("android.intent.action.MAIN", (alias.getElementsByTagName("action").item(0) as Element).getAttribute("android:name"))
        assertEquals("android.intent.category.LAUNCHER", (alias.getElementsByTagName("category").item(0) as Element).getAttribute("android:name"))
    }

    @Test
    fun `missing debug activity fails closed`() {
        val xml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application /></manifest>"""
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        assertThrows(PatchException::class.java) {
            applyBingDebugLauncher(document)
        }
    }

    private fun documentWithDebugActivity() = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(
            ByteArrayInputStream(
                """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application>
                        <activity android:name="$DEBUG_ACTIVITY" />
                    </application>
                </manifest>
                """.trimIndent().toByteArray(),
            ),
        )
}
