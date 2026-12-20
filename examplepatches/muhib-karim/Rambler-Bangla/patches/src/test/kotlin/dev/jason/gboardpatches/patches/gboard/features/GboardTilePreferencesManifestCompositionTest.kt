package dev.jason.gboardpatches.patches.gboard.features

import dev.jason.gboardpatches.patches.gboard.features.lanftp.applyGboardLanFtpManifest
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.applyGboardWebClipboardManifest
import dev.jason.gboardpatches.patches.gboard.shared.parseTestXml
import dev.jason.gboardpatches.patches.gboard.shared.testAndroidAttr
import dev.jason.gboardpatches.patches.gboard.shared.xmlElementsByTag
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class GboardTilePreferencesManifestCompositionTest {
    @Test
    fun `FTP alone registers exactly one generic dispatcher`() {
        val manifest = manifest().also(::applyGboardLanFtpManifest)
        assertDispatcher(manifest)
        assertTilePath(manifest, FTP_TILE, FTP_PATH)
    }

    @Test
    fun `Web Clipboard alone registers exactly one generic dispatcher`() {
        val manifest = manifest().also(::applyGboardWebClipboardManifest)
        assertDispatcher(manifest)
        assertTilePath(manifest, WEB_TILE, WEB_PATH)
    }

    @Test
    fun `both patches share one dispatcher in either order`() {
        for (ftpFirst in listOf(true, false)) {
            val manifest = manifest()
            if (ftpFirst) {
                applyGboardLanFtpManifest(manifest); applyGboardWebClipboardManifest(manifest)
            } else {
                applyGboardWebClipboardManifest(manifest); applyGboardLanFtpManifest(manifest)
            }
            assertDispatcher(manifest)
            assertTilePath(manifest, FTP_TILE, FTP_PATH)
            assertTilePath(manifest, WEB_TILE, WEB_PATH)
        }
    }

    private fun assertDispatcher(document: Document) {
        val dispatcher = document.xmlElementsByTag("activity").filter { it.testAndroidAttr("name") == DISPATCHER }
            .also { assertEquals(1, it.size) }.single()
        val filters = children(dispatcher, "intent-filter").filter { filter ->
            children(filter, "action").any { it.testAndroidAttr("name") == "android.service.quicksettings.action.QS_TILE_PREFERENCES" }
        }
        assertEquals(1, filters.size)
        assertEquals("android.permission.BIND_QUICK_SETTINGS_TILE", dispatcher.testAndroidAttr("permission"))
    }

    private fun assertTilePath(document: Document, tileClass: String, expected: String) {
        val tile = document.xmlElementsByTag("service").single { it.testAndroidAttr("name") == tileClass }
        val metadata = children(tile, "meta-data").single { it.testAndroidAttr("name") == "dev.jason.gboardpatches.tile.NAVIGATION_PATH" }
        assertEquals(expected, metadata.testAndroidAttr("value"))
    }

    private fun manifest(): Document =
        parseTestXml("""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin"><application /></manifest>""")

    private fun children(parent: Element, tag: String): List<Element> =
        (0 until parent.childNodes.length).map { parent.childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

    private companion object {
        const val DISPATCHER = "dev.jason.gboardpatches.extension.settings.GboardTilePreferencesActivity"
        const val FTP_TILE = "dev.jason.gboardpatches.extension.lanftp.android.LanFtpTileService"
        const val WEB_TILE = "dev.jason.gboardpatches.extension.webclipboard.WebClipboardTileService"
        const val FTP_PATH = "dev.jason.gboardpatches.extension.lanftp.settings.GboardLanFtpSettingsFeature"
        const val WEB_PATH = "dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettingsFeature;dev.jason.gboardpatches.extension.clipboard.GboardWebClipboardSettingsFeature"
    }
}
