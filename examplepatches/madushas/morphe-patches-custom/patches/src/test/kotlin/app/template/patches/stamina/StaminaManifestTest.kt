package app.template.patches.stamina

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import javax.xml.parsers.DocumentBuilderFactory

/** Fail-closed contract of the DOM helpers every Stamina manifest patch uses. */
class StaminaManifestTest {

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(xml.trimIndent().byteInputStream())

    private val manifest = parse(
        """
        <?xml version="1.0" encoding="utf-8"?>
        <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.shuowang.stamina">
            <uses-permission android:name="android.permission.INTERNET"/>
            <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
            <application android:name="com.pairip.application.Application">
                <meta-data android:name="expo.modules.updates.ENABLED" android:value="true"/>
                <activity android:name="com.facebook.FacebookActivity"/>
                <receiver android:name="com.amazon.device.iap.ResponseReceiver" android:exported="true"/>
            </application>
        </manifest>
        """,
    )

    @Test
    fun `requireApplication finds the single application element`() {
        assertEquals("com.pairip.application.Application", manifest.requireApplication().getAttribute("android:name"))
    }

    @Test
    fun `setMetaData flips an existing value`() {
        manifest.setMetaData("expo.modules.updates.ENABLED", "false")
        val meta = manifest.androidElements("meta-data").single()
        assertEquals("false", meta.getAttribute("android:value"))
    }

    @Test(expected = PatchException::class)
    fun `setMetaData fails closed when the key is missing`() {
        manifest.setMetaData("expo.modules.updates.MISSING", "false")
    }

    @Test
    fun `disableComponents disables and unexports each named component`() {
        manifest.disableComponents(listOf("com.facebook.FacebookActivity", "com.amazon.device.iap.ResponseReceiver"))
        val activity = manifest.androidElements("activity").single()
        assertEquals("false", activity.getAttribute("android:enabled"))
        assertEquals("false", activity.getAttribute("android:exported"))
        val receiver = manifest.androidElements("receiver").single()
        assertEquals("false", receiver.getAttribute("android:enabled"))
        assertEquals("false", receiver.getAttribute("android:exported"))
    }

    @Test(expected = PatchException::class)
    fun `disableComponents fails closed when a component is missing`() {
        manifest.disableComponents(listOf("com.facebook.NotInThisBuild"))
    }

    @Test
    fun `removePermissions removes every named permission`() {
        manifest.removePermissions(listOf("com.google.android.gms.permission.AD_ID"))
        val names = manifest.androidElements("uses-permission").mapNotNull { androidName(it) }
        assertEquals(listOf("android.permission.INTERNET"), names)
    }

    @Test(expected = PatchException::class)
    fun `removePermissions fails closed when a permission is missing`() {
        manifest.removePermissions(listOf("com.google.android.gms.permission.NOT_THERE"))
    }

    @Test
    fun `androidName reads the qualified attribute`() {
        val receiver = manifest.androidElements("receiver").single()
        assertNotNull(androidName(receiver))
        assertTrue(androidName(receiver)!!.endsWith("ResponseReceiver"))
    }
}
