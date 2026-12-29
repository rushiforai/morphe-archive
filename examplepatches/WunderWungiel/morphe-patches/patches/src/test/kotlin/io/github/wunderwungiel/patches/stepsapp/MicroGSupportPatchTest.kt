package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*

class MicroGSupportPatchTest {
    @Test
    fun `MicroG is optional and uses the same restoration and builds as Premium`() {
        assertEquals("MicroG support", microGSupportPatch.name)
        assertEquals("Uses Morphe MicroG 8 for Google sign-in, maps and notifications. Google Fit is not supported.", microGSupportPatch.description)
        assertFalse(microGSupportPatch.default)
        assertEquals(StepsAppBuild.compatibility, microGSupportPatch.compatibility!!.single())
        assertEquals(setOf(removePairipPatch), microGSupportPatch.dependencies.toSet())
        assertTrue(microGSupportPatch.options.isEmpty())
    }

    @Test
    fun `MicroG separates push registration from the original store`() {
        for (suffix in listOf("appid", "appid-no-backup")) {
            assertEquals("app.morphe.android.gms.$suffix", MicroGEdits.names["com.google.android.gms.$suffix"])
        }
    }

    @Test
    fun `service routing agrees with manifest visibility and delivery`() {
        val services = "app.morphe.android.gms"
        assertEquals(services, MicroGEdits.names["com.google.android.gms"])
        assertEquals("$services.auth.api.identity.service.signin.START",
            MicroGEdits.names["com.google.android.gms.auth.api.identity.service.signin.START"])
        assertNull(MicroGEdits.names["com.google.android.gms.maps.internal.ICreator"])
        val manifest = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse("""
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <queries><package android:name="other.app"/></queries>
                    <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
                    <application>
                        <receiver android:permission="com.google.android.c2dm.permission.SEND">
                            <intent-filter><action android:name="com.google.android.c2dm.intent.RECEIVE"/></intent-filter>
                        </receiver>
                    </application>
                </manifest>
            """.trimIndent().byteInputStream())
        MicroGEdits.editManifest(manifest)
        fun element(tag: String, index: Int = 0) = manifest.getElementsByTagName(tag).item(index) as Element
        assertEquals("other.app", element("package").getAttribute("android:name"))
        assertEquals(services, element("package", 1).getAttribute("android:name"))
        assertEquals("app.morphe.android.c2dm.permission.RECEIVE", element("uses-permission").getAttribute("android:name"))
        assertEquals("app.morphe.android.c2dm.permission.SEND", element("receiver").getAttribute("android:permission"))
        assertEquals("app.morphe.android.c2dm.intent.RECEIVE", element("action").getAttribute("android:name"))
        val provider = element("provider")
        assertEquals("io.github.wunderwungiel.patches.stepsapp.runtime.MicroGStartupProvider", provider.getAttribute("android:name"))
        assertEquals("false", provider.getAttribute("android:exported"))
        assertEquals(Int.MAX_VALUE.toString(), provider.getAttribute("android:initOrder"))
        val metadata = (0..2).associate {
            val item = element("meta-data", it)
            item.getAttribute("android:name") to item.getAttribute("android:value")
        }
        assertEquals(services, metadata["app.revanced.MICROG_PACKAGE_NAME"])
        assertEquals(StepsAppBuild.packageName, metadata["$services.SPOOFED_PACKAGE_NAME"])
        assertEquals("1cb0961feb42be1d1b9e0f277b1fd217c1055bd4", metadata["$services.SPOOFED_PACKAGE_SIGNATURE"])
        assertFailsWith<PatchException> { MicroGEdits.editManifest(manifest) }
    }
}
