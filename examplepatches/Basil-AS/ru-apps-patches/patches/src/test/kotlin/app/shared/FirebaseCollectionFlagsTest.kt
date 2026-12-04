package app.shared

import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*

class FirebaseCollectionFlagsTest {
    private fun application(): Element =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument().createElement("application")

    private fun Element.metadata(name: String): Element? =
        childrenNamed("meta-data").singleOrNull { it.getAttribute("android:name") == name }

    @Test
    fun `global collection and messaging consent remain unchanged for every initial state`() {
        val global = "firebase_data_collection_default_enabled"
        val messaging = "firebase_messaging_auto_init_enabled"
        for (globalValue in listOf(null, "true", "false")) {
            for (messagingValue in listOf(null, "true", "false")) {
                val app = application()
                globalValue?.let { app.setApplicationMetaData(global, it) }
                messagingValue?.let { app.setApplicationMetaData(messaging, it) }

                app.disableFirebaseAnalyticsCollection()

                assertEquals(globalValue, app.metadata(global)?.getAttribute("android:value"))
                assertEquals(messagingValue, app.metadata(messaging)?.getAttribute("android:value"))
                assertEquals("false", app.metadata("firebase_analytics_collection_enabled")?.getAttribute("android:value"))
                assertEquals("false", app.metadata("firebase_crashlytics_collection_enabled")?.getAttribute("android:value"))
                assertEquals("false", app.metadata("firebase_performance_collection_enabled")?.getAttribute("android:value"))
            }
        }
    }

    @Test
    fun `global resource setting and messaging service are preserved`() {
        val app = application()
        val consent = app.ownerDocument.createElement("meta-data").also {
            it.setAttribute("android:name", "firebase_data_collection_default_enabled")
            it.setAttribute("android:resource", "@bool/firebase_consent")
            app.appendChild(it)
        }
        val service = app.ownerDocument.createElement("service").also {
            it.setAttribute("android:name", "example.PushService")
            it.setAttribute("android:exported", "false")
            app.appendChild(it)
        }

        app.disableFirebaseAnalyticsCollection()

        assertSame(consent, app.metadata("firebase_data_collection_default_enabled"))
        assertEquals("@bool/firebase_consent", consent.getAttribute("android:resource"))
        assertFalse(consent.hasAttribute("android:value"))
        assertSame(service, app.childrenNamed("service").single())
        assertFalse(service.hasAttribute("android:enabled"))
        assertEquals("false", service.getAttribute("android:exported"))
    }
}
