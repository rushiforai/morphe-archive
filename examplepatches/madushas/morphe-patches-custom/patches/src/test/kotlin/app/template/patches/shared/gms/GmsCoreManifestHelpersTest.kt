package app.template.patches.shared.gms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class GmsCoreManifestHelpersTest {

    @Test
    fun `startup provider is injected once and reuses the existing declaration`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.strava">
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        installGmsCoreStartupProvider(document)
        installGmsCoreStartupProvider(document)

        val providers = document.getElementsByTagName("provider")
        assertEquals(1, providers.length)
        val provider = providers.item(0) as Element
        assertEquals(GMS_CORE_INIT_PROVIDER, provider.getAttribute("android:name"))
        assertEquals("com.strava.morphe.gmscore.init", provider.getAttribute("android:authorities"))
        assertEquals("false", provider.getAttribute("android:exported"))
    }

    @Test
    fun `default vendor targets Morphe MicroG 8_0`() {
        assertEquals("app.morphe.android.gms", DEFAULT_GMS_CORE_VENDOR)
        assertEquals("app.morphe", gmsVendorGroup(DEFAULT_GMS_CORE_VENDOR))
    }

    @Test
    fun `run state reset clears leaked suffix permissions and authorities`() {
        activityClassSuffix = "/LeakedActivity;"
        APP_PERMISSIONS += "com.example.leaked.permission"
        APP_AUTHORITIES += "com.example.leaked.authority"

        resetGmsCoreRunState()

        assertNull(activityClassSuffix)
        assertFalse("com.example.leaked.permission" in APP_PERMISSIONS)
        assertTrue("org.microg.gms.STATUS_BROADCAST" in APP_PERMISSIONS)
        assertTrue("org.microg.gms.EXTENDED_ACCESS" in APP_PERMISSIONS)
        assertTrue("org.microg.gms.PROVISION" in APP_PERMISSIONS)
        assertTrue(APP_AUTHORITIES.isEmpty())
    }

    @Test
    fun `EXTENDED_ACCESS permission follows the selected vendor`() {
        assertEquals("app.revanced.gms.EXTENDED_ACCESS", gmsExtendedAccessPermission("app.revanced.android.gms"))
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", gmsExtendedAccessPermission("app.morphe.android.gms"))
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", gmsExtendedAccessPermission("app.morphe.manager"))
        assertEquals("app.revanced.gms.EXTENDED_ACCESS", gmsExtendedAccessPermission("app.revanced.manager"))
        assertEquals("app.rvx.gms.EXTENDED_ACCESS", gmsExtendedAccessPermission("app.rvx.manager"))
        assertEquals("org.microg.gms.EXTENDED_ACCESS", gmsExtendedAccessPermission("org.microg.gms"))
        assertNull(gmsExtendedAccessPermission("com.google.android.gms"))
    }

    @Test
    fun `microG permission list derives vendor group and includes both FAKE_PACKAGE_SIGNATURE forms`() {
        val default = gmsMicroGPermissions("app.revanced.android.gms")
        assertTrue("org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE" in default)
        assertTrue("android.permission.FAKE_PACKAGE_SIGNATURE" in default)
        assertTrue("app.revanced.gms.EXTENDED_ACCESS" in default)
        assertTrue("com.google.android.providers.gsf.permission.READ_GSERVICES" in default)
        assertTrue("app.revanced.android.providers.gsf.permission.READ_GSERVICES" in default)

        val morphe = gmsMicroGPermissions("app.morphe.android.gms")
        assertTrue("app.morphe.gms.EXTENDED_ACCESS" in morphe)
        assertFalse("app.revanced.gms.EXTENDED_ACCESS" in morphe)
        assertTrue("app.morphe.android.providers.gsf.permission.READ_GSERVICES" in morphe)

        val stock = gmsMicroGPermissions("com.google.android.gms")
        assertFalse(stock.any { it.contains("EXTENDED_ACCESS") })
    }

    @Test
    fun `c2dm replacement uses vendor group and skips stock or microg vendors`() {
        assertEquals("app.revanced.android.c2dm", gmsC2dmReplacement("app.revanced.android.gms"))
        assertEquals("app.morphe.android.c2dm", gmsC2dmReplacement("app.morphe.android.gms"))
        assertEquals("app.revanced.android.c2dm", gmsC2dmReplacement("app.revanced.manager"))
        assertNull(gmsC2dmReplacement("com.google.android.gms"))
        assertNull(gmsC2dmReplacement("org.microg.gms"))
    }

    @Test
    fun `location manager action follows vendors that namespace GmsService actions`() {
        val google = "com.google.android.location.internal.GoogleLocationManagerService.START"

        assertEquals(
            google to "app.revanced.android.location.internal.GoogleLocationManagerService.START",
            gmsLocationManagerActionReplacement("app.revanced.android.gms"),
        )
        assertEquals(
            google to "app.morphe.android.location.internal.GoogleLocationManagerService.START",
            gmsLocationManagerActionReplacement("app.morphe.android.gms"),
        )
        // Official MicroG and stock GMS declare the Google literal, so rewriting would
        // break the very binding it is meant to repair.
        assertNull(gmsLocationManagerActionReplacement("org.microg.gms"))
        assertNull(gmsLocationManagerActionReplacement("com.google.android.gms"))
    }
}
