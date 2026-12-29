package app.template.patches.pdb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class PdbManifestTest {
    private fun parse(xml: String): Document {
        val factory = DocumentBuilderFactory.newInstance()
        return factory.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray()))
    }

    private fun names(doc: Document, tag: String): List<String> {
        val nodes = doc.getElementsByTagName(tag)
        return (0 until nodes.length).mapNotNull { (nodes.item(it) as? org.w3c.dom.Element)?.let(::pdbElementName) }
    }

    private val manifest = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="pdb.app" android:requiredSplitTypes="base__abi,base__density">
          <uses-permission android:name="android.permission.INTERNET"/>
          <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
          <uses-permission android:name="android.permission.ACCESS_ADSERVICES_AD_ID"/>
          <uses-permission android:name="android.permission.ACCESS_ADSERVICES_ATTRIBUTION"/>
          <uses-permission android:name="android.permission.ACCESS_ADSERVICES_TOPICS"/>
          <uses-permission android:name="com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"/>
          <uses-permission android:name="com.amazon.privacypass.ATTEST"/>
          <application>
            <meta-data android:name="com.google.android.gms.ads.AD_MANAGER_APP" android:value="true"/>
            <provider android:name="com.google.android.gms.ads.MobileAdsInitProvider" android:authorities="pdb.app.mobileadsinitprovider"/>
            <provider android:name="com.applovin.sdk.AppLovinInitProvider" android:authorities="pdb.app.applovininitprovider"/>
            <provider android:name="com.vungle.ads.VungleProvider" android:authorities="pdb.app.vungle-provider"/>
            <provider android:name="com.yandex.mobile.ads.core.initializer.YandexAdsInitializeProvider" android:authorities="pdb.app.YandexAdsInitializeProvider"/>
            <provider android:name="com.google.firebase.provider.FirebaseInitProvider" android:authorities="pdb.app.firebaseinitprovider"/>
            <service android:name="com.google.android.gms.ads.AdService"/>
            <provider android:name="androidx.startup.InitializationProvider" android:authorities="pdb.app.androidx-startup">
              <meta-data android:name="com.unity3d.services.core.configuration.AdsSdkInitializer" android:value="androidx.startup"/>
              <meta-data android:name="androidx.work.WorkManagerInitializer" android:value="androidx.startup"/>
            </provider>
            <receiver android:name="com.google.android.gms.measurement.AppMeasurementReceiver"/>
            <service android:name="com.google.android.gms.measurement.AppMeasurementService"/>
            <service android:name="com.google.android.gms.measurement.AppMeasurementJobService"/>
            <provider android:name="io.appmetrica.analytics.internal.PreloadInfoContentProvider" android:authorities="pdb.app.appmetrica.preloadinfo.retail"/>
            <service android:name="io.appmetrica.analytics.internal.AppMetricaService"/>
          </application>
        </manifest>
    """.trimIndent()

    @Test
    fun `standalone install removes split requirements from manifest`() {
        val doc = parse(manifest)
        val removed = applyPdbStandaloneSplitRemoval(doc)
        assertEquals(listOf("android:requiredSplitTypes"), removed)
        val root = doc.documentElement
        assertFalse(root.hasAttribute("android:requiredSplitTypes"))
    }

    @Test
    fun `ad disables cover providers, service, unity startup and AD_MANAGER_APP`() {
        val doc = parse(manifest)
        val handled = applyPdbAdDisables(doc)
        for (provider in PdbAnchors.AD_INIT_PROVIDERS) assertTrue(provider in handled)
        assertTrue(PdbAnchors.ADS_SERVICE in handled)
        assertTrue(PdbAnchors.UNITY_ADS_STARTUP in handled)
        assertTrue("com.google.android.gms.ads.AD_MANAGER_APP" in handled)
        val services = doc.getElementsByTagName("service")
        for (i in 0 until services.length) {
            val el = services.item(i) as org.w3c.dom.Element
            if (pdbElementName(el) == PdbAnchors.ADS_SERVICE) {
                assertEquals("false", el.getAttribute("android:enabled"))
            }
        }
        val metas = doc.getElementsByTagName("meta-data")
        var unityPresent = false
        for (i in 0 until metas.length) {
            val el = metas.item(i) as org.w3c.dom.Element
            if (pdbElementName(el) == PdbAnchors.UNITY_ADS_STARTUP) unityPresent = true
            if (pdbElementName(el) == "com.google.android.gms.ads.AD_MANAGER_APP") {
                assertEquals("false", el.getAttribute("android:value"))
            }
        }
        assertFalse("Unity Ads startup meta-data must be removed", unityPresent)
        // Push core stays enabled.
        assertTrue(names(doc, "provider").contains("com.google.firebase.provider.FirebaseInitProvider"))
    }

    @Test
    fun `tracker disables keep Firebase Init and set collection opt-outs plus permissions`() {
        val doc = parse(manifest)
        val handled = applyPdbTrackerDisables(doc)
        for (component in PdbAnchors.TRACKER_COMPONENTS) assertTrue(component in handled)
        for (permission in PdbAnchors.AD_IDENTIFIER_PERMISSIONS) {
            assertTrue(permission in handled)
            assertFalse(names(doc, "uses-permission").contains(permission))
        }
        assertTrue(names(doc, "uses-permission").contains("android.permission.INTERNET"))
        assertTrue(names(doc, "provider").contains("com.google.firebase.provider.FirebaseInitProvider"))
        val metas = doc.getElementsByTagName("meta-data")
        val values = mutableMapOf<String, String>()
        for (i in 0 until metas.length) {
            val el = metas.item(i) as org.w3c.dom.Element
            values[pdbElementName(el)] = el.getAttribute("android:value")
        }
        assertEquals("false", values["firebase_analytics_collection_enabled"])
        assertEquals("false", values["firebase_performance_collection_enabled"])
        assertEquals("false", values["firebase_crashlytics_collection_enabled"])
        assertEquals("false", values["firebase_in_app_messaging_auto_init_enabled"])
        assertEquals("false", values["google_analytics_automatic_screen_reporting_enabled"])
    }

    @Test
    fun `settings manifest registers settings history and init only, no FAB or home hook`() {
        val doc = parse(manifest)
        installPdbSettingsManifest(doc)
        installPdbSettingsManifest(doc) // idempotent
        val activities = names(doc, "activity")
        assertEquals(1, activities.count { it == PdbAnchors.SETTINGS_ACTIVITY })
        assertEquals(1, activities.count { it == PdbAnchors.SOUL_HISTORY_ACTIVITY })
        val providers = names(doc, "provider")
        assertEquals(1, providers.count { it == PdbAnchors.INIT_PROVIDER })
        assertFalse(providers.any { it.contains("MorpheMenuProvider") })
        assertFalse(providers.any { it.contains("PdbBubble") })
        assertFalse(names(doc, "service").contains("app.template.extension.pdb.PdbBubble"))
    }

    @Test
    fun `settings layout section is injected at top with Morphe settings row`() {
        val layout = """
            <LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
                xmlns:app="http://schemas.android.com/apk/res-auto"
                android:id="@+id/contentLayout" android:orientation="vertical">
              <TextView android:id="@+id/original_first" android:text="Original"/>
            </LinearLayout>
        """.trimIndent()
        val doc = parse(layout)
        assertTrue(addPdbSettingsSection(doc))
        assertTrue(addPdbSettingsSection(doc)) // idempotent
        val content = doc.documentElement
        val children = pdbChildElements(content)
        val first = children[0]
        assertEquals("pdb.app.base.wigets.PBDTextView", first.tagName)
        val second = children[1]
        assertEquals("LinearLayout", second.tagName)
        assertEquals("@+id/original_first", children[2].getAttribute("android:id"))
        val entry = second.getElementsByTagName("pdb.app.base.wigets.ActionCell").item(0) as org.w3c.dom.Element
        assertNotNull(entry)
        assertEquals("@+id/${PdbAnchors.SETTINGS_ENTRY_ID}", entry.getAttribute("android:id"))
        assertEquals(PdbAnchors.SETTINGS_ENTRY_LABEL, entry.getAttribute("app:ac_text"))
    }

    @Test
    fun `settings layout helper fails closed when contentLayout is absent`() {
        val doc = parse("<LinearLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"/>")
        assertFalse(addPdbSettingsSection(doc))
    }
}
