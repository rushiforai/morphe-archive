package me.toidicakhia.patches.httpmock

import org.junit.jupiter.api.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ExtraPanelPatchTest {
    private fun parseManifest(): Document =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(InputSource(StringReader(
                """<?xml version="1.0" encoding="utf-8"?>
                <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                    package="com.anetcapture.mock">
                    <application android:name="com.mock.sample.CaptureApp">
                        <activity android:name="com.mock.sample.ui.main.MainActivity" android:exported="true" />
                    </application>
                </manifest>""",
            )))

    private fun Element.children(tag: String): List<Element> =
        (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
            .filter { it.tagName == tag }

    private fun Element.android(name: String): String =
        getAttributeNS("http://schemas.android.com/apk/res/android", name).ifEmpty { getAttribute("android:$name") }

    @Test
    fun `applyExtraPanelManifest adds deep-link activity and startup provider once`() {
        val document = parseManifest()
        applyExtraPanelManifest(document)
        applyExtraPanelManifest(document)

        val application = document.getElementsByTagName("application").item(0) as Element
        val activities = application.children("activity")
            .filter { it.android("name") == "me.toidicakhia.extension.httpmock.HttpMockExtraActivity" }
        assertEquals(1, activities.size)
        val activity = activities.single()
        assertEquals("true", activity.android("exported"))
        assertEquals("true", activity.android("excludeFromRecents"))
        val intentFilter = activity.children("intent-filter").single()
        assertEquals("android.intent.action.VIEW", intentFilter.children("action").single().android("name"))
        assertEquals(
            setOf("android.intent.category.DEFAULT", "android.intent.category.BROWSABLE"),
            intentFilter.children("category").map { it.android("name") }.toSet(),
        )
        val data = intentFilter.children("data").single()
        assertEquals("httpsniffer", data.android("scheme"))
        assertEquals("extra", data.android("host"))
        assertEquals("/open", data.android("path"))

        val providers = application.children("provider")
            .filter { it.android("name") == "me.toidicakhia.extension.httpmock.HttpMockExtraInitializer" }
        assertEquals(1, providers.size)
        val provider = providers.single()
        assertEquals("com.anetcapture.mock.httpmock.extra", provider.android("authorities"))
        assertEquals("false", provider.android("exported"))
        assertEquals("true", provider.android("enabled"))
        assertNotNull(application.children("activity")
            .firstOrNull { it.android("name") == "com.mock.sample.ui.main.MainActivity" })
        assertTrue(application.children("activity").size == 2)
    }
}
