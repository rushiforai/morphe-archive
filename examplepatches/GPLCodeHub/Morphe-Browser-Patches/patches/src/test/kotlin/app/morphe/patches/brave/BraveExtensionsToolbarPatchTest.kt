package app.morphe.patches.brave

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BraveExtensionsToolbarPatchTest {
    private fun parseXml(xml: String) =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))

    @Test
    fun `patch metadata targets Brave Nightly and Beta APK and APKM with resource dependency`() {
        assertEquals("Brave Extensions toolbar button", braveExtensionsToolbarPatch.name)
        assertFalse(braveExtensionsToolbarPatch.default)
        assertTrue(braveExtensionsToolbarPatch.dependencies.isNotEmpty())

        val compat = braveExtensionsToolbarPatch.compatibility.orEmpty().toList()
        assertEquals(4, compat.size)
        assertEquals(
            setOf("com.brave.browser_nightly", "com.brave.browser_beta"),
            compat.mapNotNull { it.packageName }.toSet(),
        )
        assertEquals(setOf(ApkFileType.APK, ApkFileType.APKM), compat.mapNotNull { it.apkFileType }.toSet())
        for (entry in compat) {
            assertEquals(BRAVE_APP_ICON_COLOR, entry.appIconColor)
            val target = entry.targets.single()
            assertEquals(null, target.version)
            assertTrue(target.isExperimental)
        }
    }

    @Test
    fun `min version check enforces Nightly and Beta minimums`() {
        assertEquals(0, EnableBraveExtensionsFlagHelper.compareVersions("1.103.15", "1.103.15"))
        assertTrue(EnableBraveExtensionsFlagHelper.compareVersions("1.104.29", "1.103.15") > 0)
        assertTrue(EnableBraveExtensionsFlagHelper.compareVersions("1.103.14", "1.103.15") < 0)

        EnableBraveExtensionsFlagHelper.checkMinVersionStrings("com.brave.browser_nightly", "1.103.15")
        EnableBraveExtensionsFlagHelper.checkMinVersionStrings("com.brave.browser_beta", "1.103.51")

        assertFailsWith<PatchException> {
            EnableBraveExtensionsFlagHelper.checkMinVersionStrings("com.brave.browser_nightly", "1.103.14")
        }
        assertFailsWith<PatchException> {
            EnableBraveExtensionsFlagHelper.checkMinVersionStrings("com.brave.browser_beta", "1.103.50")
        }
    }

    @Test
    fun `addExtensionsButton clones back button before tab switcher using tablet icon and label`() {
        val phone = parseXml(
            """
            <org.chromium.chrome.browser.toolbar.top.ToolbarPhone>
              <LinearLayout android:id="@id/toolbar_buttons">
                <org.chromium.ui.widget.ChromeImageButton android:id="@id/back_button" />
                <View android:id="@id/tab_switcher_button" />
              </LinearLayout>
            </org.chromium.chrome.browser.toolbar.top.ToolbarPhone>
            """.trimIndent(),
        )
        val tablet = parseXml(
            """
            <org.chromium.chrome.browser.toolbar.top.ToolbarTablet>
              <org.chromium.ui.widget.ChromeImageButton
                  android:id="@id/extensions_menu_button"
                  android:src="@drawable/ic_extensions"
                  android:tooltipText="@string/extensions_title" />
            </org.chromium.chrome.browser.toolbar.top.ToolbarTablet>
            """.trimIndent(),
        )

        addExtensionsButton(phone, tablet)

        val buttons = phone.getElementsByTagName("org.chromium.ui.widget.ChromeImageButton")
        assertEquals(2, buttons.length)
        val inserted = buttons.item(1) as org.w3c.dom.Element
        assertEquals("@id/brave_extensions_menu_id", inserted.getAttribute("android:id"))
        assertEquals("morphe_brave_extensions", inserted.getAttribute("android:tag"))
        assertEquals("@drawable/ic_extensions", inserted.getAttribute("android:src"))
        assertEquals("@string/extensions_title", inserted.getAttribute("android:tooltipText"))
        assertEquals("@string/extensions_title", inserted.getAttribute("android:contentDescription"))
        assertEquals("gone", inserted.getAttribute("android:visibility"))
        assertEquals(
            "tab_switcher_button",
            (inserted.nextSibling as org.w3c.dom.Element)
                .getAttribute("android:id").removePrefix("@id/"),
        )
    }
}
