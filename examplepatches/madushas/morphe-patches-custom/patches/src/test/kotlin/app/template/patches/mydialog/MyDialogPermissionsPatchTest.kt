package app.template.patches.mydialog

import app.template.patches.mydialog.trackers.MyDialogTelemetryPermissions
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Focused RED-first tests for the conservative telemetry permission strip:
 * exactly the over-reaching ad/attribution cluster goes, everything a user-facing
 * feature needs stays, and a changed manifest fails closed rather than shipping
 * half a removal.
 */
class MyDialogPermissionsPatchTest {

    private val manifest18dot7dot3 = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="net.omobio.dialogsc">
            <uses-permission android:name="android.permission.INTERNET"/>
            <uses-permission android:name="android.permission.CAMERA"/>
            <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
            <uses-permission android:name="android.permission.READ_SMS"/>
            <uses-permission android:name="android.permission.READ_PHONE_STATE"/>
            <uses-permission android:name="android.permission.READ_CONTACTS"/>
            <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
            <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
            <uses-permission android:name="android.permission.ACCESS_ADSERVICES_AD_ID"/>
            <uses-permission android:name="android.permission.ACCESS_ADSERVICES_ATTRIBUTION"/>
            <uses-permission android:name="android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE"/>
            <uses-permission android:name="android.permission.ACCESS_ADSERVICES_TOPICS"/>
            <uses-permission android:name="com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"/>
            <application android:label="Dialog">
                <meta-data android:name="keep.me" android:value="1"/>
            </application>
        </manifest>
    """.trimIndent()

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

    private fun Document.permissionNames(): Set<String> {
        val names = LinkedHashSet<String>()
        val nodes = getElementsByTagName("uses-permission")
        for (i in 0 until nodes.length) {
            names.add((nodes.item(i) as Element).getAttribute("android:name"))
        }
        return names
    }

    @Test
    fun `strips exactly the six over-reaching ad permissions`() {
        val doc = parse(manifest18dot7dot3)
        val removed = MyDialogTelemetryPermissions.remove(doc)
        assertEquals(6, removed.size)
        assertTrue(removed.containsAll(MyDialogTelemetryPermissions.REMOVE))
        val names = doc.permissionNames()
        for (permission in MyDialogTelemetryPermissions.REMOVE) {
            assertFalse("$permission should be gone", names.contains(permission))
        }
    }

    @Test
    fun `keeps every permission a feature needs`() {
        val doc = parse(manifest18dot7dot3)
        MyDialogTelemetryPermissions.remove(doc)
        val names = doc.permissionNames()
        for (permission in listOf(
            "android.permission.INTERNET",
            "android.permission.CAMERA",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.READ_SMS",
            "android.permission.READ_PHONE_STATE",
            "android.permission.READ_CONTACTS",
            "android.permission.POST_NOTIFICATIONS",
        )) {
            assertTrue("$permission must stay", names.contains(permission))
        }
    }

    @Test
    fun `leaves application children alone`() {
        val doc = parse(manifest18dot7dot3)
        MyDialogTelemetryPermissions.remove(doc)
        val app = doc.getElementsByTagName("application").item(0) as Element
        assertTrue(app.getElementsByTagName("meta-data").length == 1)
    }

    @Test
    fun `flips both analytics collection off switches in place without duplication`() {
        val targets = setOf(
            "firebase_analytics_collection_enabled",
            "google_analytics_adid_collection_enabled",
        )
        val doc = parse(manifestWithAnalyticsSwitches)
        MyDialogTelemetryPermissions.disableAnalyticsCollection(doc)
        val app = doc.getElementsByTagName("application").item(0) as Element
        val entries = (0 until app.getElementsByTagName("meta-data").length)
            .map { app.getElementsByTagName("meta-data").item(it) as Element }
        // each target appears exactly once, now false; stock entries untouched
        for (name in targets) {
            val matches = entries.filter { it.getAttribute("android:name") == name }
            assertEquals("$name should appear exactly once", 1, matches.size)
            assertEquals("false", matches[0].getAttribute("android:value"))
        }
        val untouched = entries.filterNot { it.getAttribute("android:name") in targets }
            .map { it.getAttribute("android:name") }.toSet()
        assertEquals(setOf("keep.me", "firebase_analytics_collection_deactivated"), untouched)

        MyDialogTelemetryPermissions.disableAnalyticsCollection(doc)
        assertEquals("idempotent", 4, app.getElementsByTagName("meta-data").length)
    }

    @Test
    fun `fails closed when the manifest lacks an expected permission`() {
        val doc = parse(manifest18dot7dot3.replace(AD_ID_LINE, ""))
        val failure = runCatching { MyDialogTelemetryPermissions.remove(doc, failClosed = true) }
            .exceptionOrNull()
        assertTrue("expected a fail-closed PatchException, got $failure", failure != null)
    }

    @Test
    fun `strips the vendor-rewritten AD_ID when GmsCore support ran first`() {
        val doc = parse(
            manifest18dot7dot3.replace(
                AD_ID_LINE,
                """<uses-permission android:name="app.revanced.android.gms.permission.AD_ID"/>""",
            ),
        )
        val removed = MyDialogTelemetryPermissions.remove(doc)
        assertEquals(6, removed.size)
        val names = doc.permissionNames()
        assertFalse(names.contains("app.revanced.android.gms.permission.AD_ID"))
        assertFalse(names.contains("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"))
    }

    @Test
    fun `fails closed when both stock and vendor AD_ID are absent`() {
        val doc = parse(manifest18dot7dot3.replace(AD_ID_LINE, ""))
        val failure = runCatching {
            MyDialogTelemetryPermissions.remove(doc, failClosed = true)
        }.exceptionOrNull()
        assertTrue("expected a fail-closed PatchException, got $failure", failure != null)
    }

    @Test
    fun `missing permission is tolerated when failClosed is off`() {
        val doc = parse(manifest18dot7dot3.replace(BIND_REFERRER_LINE, ""))
        MyDialogTelemetryPermissions.remove(doc, failClosed = false)
        val names = doc.permissionNames()
        assertFalse(names.contains("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"))
        // everything else of the cluster is still gone and the feature ones remain
        assertEquals(5, MyDialogTelemetryPermissions.REMOVE.size - 1)
        for (permission in MyDialogTelemetryPermissions.REMOVE - setOf(
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )) {
            assertFalse(names.contains(permission))
        }
    }

    private val manifestWithAnalyticsSwitches = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="net.omobio.dialogsc">
            <application android:label="Dialog">
                <meta-data android:name="keep.me" android:value="1"/>
                <meta-data android:name="firebase_analytics_collection_enabled" android:value="true"/>
                <meta-data android:name="google_analytics_adid_collection_enabled" android:value="true"/>
                <meta-data android:name="firebase_analytics_collection_deactivated" android:value="false"/>
            </application>
        </manifest>
    """.trimIndent()

    private val AD_ID_LINE =
        """<uses-permission android:name="com.google.android.gms.permission.AD_ID"/>"""
    private val BIND_REFERRER_LINE =
        """<uses-permission android:name="com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"/>"""
}