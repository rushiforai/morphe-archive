package app.voidhack.patches.applemusic.integrations

import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class WearOsMediaControlsPatchTest {
    private val listener = "android.service.notification.NotificationListenerService"
    private val companion = "android.companion.CompanionDeviceService"

    private fun manifest(contents: String): Document {
        val xml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android">$contents</manifest>"""
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
    }

    private fun assertWatchQueries(manifest: Document) {
        val queries = manifest.getElementsByTagName("queries")
        assertEquals(1, queries.length)
        val intents = (queries.item(0) as Element).getElementsByTagName("intent")
        assertEquals(2, intents.length)
        val actions = (0 until intents.length).map { index ->
            val intent = intents.item(index) as Element
            val names = intent.getElementsByTagName("action")
            assertEquals(1, names.length)
            (names.item(0) as Element).getAttribute("android:name")
        }
        assertEquals(setOf(listener, companion), actions.toSet())
        assertEquals(0, manifest.getElementsByTagName("uses-permission").length)
    }

    @Test
    fun addsSeparateQueriesForBothCompanionTypes() {
        val manifest = manifest("<application/>")
        manifest.addWatchControllerQueries()
        assertWatchQueries(manifest)
    }

    @Test
    fun preservesExistingQueriesAndIgnoresActionsOutsideQueries() {
        val manifest = manifest("""
            <queries>
                <package android:name="com.discord"/>
                <intent><action android:name="$listener"/></intent>
            </queries>
            <application><service><intent-filter><action android:name="$companion"/></intent-filter></service></application>
        """)
        repeat(2) { manifest.addWatchControllerQueries() }

        assertWatchQueries(manifest)
        val packages = manifest.getElementsByTagName("package")
        assertEquals("com.discord", (packages.item(0) as Element).getAttribute("android:name"))
    }
}
