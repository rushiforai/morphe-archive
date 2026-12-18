package me.toidicakhia.patches.gnav

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.system.gnavMicroGSupportPatch
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import me.toidicakhia.patches.shared.gms.CERT_SHA1_HEX
import me.toidicakhia.patches.shared.gms.GmsConstants
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGResourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GNavMicroGPatchTest {
    private fun parseXml(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `patch metadata targets G Navigation, is opt-in, and declares dependencies`() {
        assertEquals("MicroG-RE support", gnavMicroGSupportPatch.name)
        assertFalse(gnavMicroGSupportPatch.default)
        assertNotNull(gnavMicroGSupportPatch.description)

        val compat = gnavMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.gnavigation.mobile" })
        assertTrue(gnavBypassIntegrityPatch in gnavMicroGSupportPatch.dependencies)
        assertTrue(microGResourcePatch in gnavMicroGSupportPatch.dependencies)
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = gnavMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
        assertEquals("app.revanced", vendorOpt.default)
        try {
            vendorOpt.value = "org.microg"
            assertEquals("org.microg", vendorOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "not valid package!"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google.fork"
            }
        } finally {
            vendorOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val sha1Opt = gnavMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(GNAV_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        assertTrue(CERT_SHA1_HEX.matches(GNAV_ORIGINAL_CERT_SHA1))
        assertTrue(isValidSha1Hex(GNAV_ORIGINAL_CERT_SHA1))
        assertEquals(GNAV_ORIGINAL_CERT_SHA1.lowercase(), GNAV_ORIGINAL_CERT_SHA1)
        try {
            sha1Opt.value = GNAV_ORIGINAL_CERT_SHA1.uppercase()
            assertEquals(GNAV_ORIGINAL_CERT_SHA1.uppercase(), sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = GNAV_ORIGINAL_CERT_SHA1.take(16)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ" + GNAV_ORIGINAL_CERT_SHA1.drop(2)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `manifest edits rewrite permissions, add queries, and spoof package and signature for G Navigation`() {
        val manifest = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
                <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
                <queries>
                    <package android:name="org.microg.gms"/>
                </queries>
                <application>
                    <receiver android:permission="com.google.android.c2dm.permission.SEND"/>
                </application>
            </manifest>""".trimIndent(),
        )
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "org.microg") }
        applyMicroGManifestEdits(
            manifest,
            "org.microg",
            permReplacements,
            GNAV_PACKAGE_NAME,
            GNAV_ORIGINAL_CERT_SHA1,
        )

        val perms = (0 until manifest.getElementsByTagName("uses-permission").length)
            .map { (manifest.getElementsByTagName("uses-permission").item(it) as Element).getAttribute("android:name") }
        assertTrue("org.microg.android.c2dm.permission.RECEIVE" in perms)
        assertTrue("org.microg.android.gms.permission.AD_ID" in perms)

        val receiver = manifest.getElementsByTagName("receiver").item(0) as Element
        assertEquals("org.microg.android.c2dm.permission.SEND", receiver.getAttribute("android:permission"))

        val pkgNames = (0 until manifest.getElementsByTagName("package").length)
            .map { (manifest.getElementsByTagName("package").item(it) as Element).getAttribute("android:name") }
        assertTrue("org.microg.android.gms" in pkgNames)
        assertTrue("app.revanced.android.gms" in pkgNames)
        assertTrue("com.mgoogle.android.gms" in pkgNames)
        assertEquals(1, pkgNames.count { it == "org.microg.gms" })

        val meta = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("com.gnavigation.mobile", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(GNAV_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `resource session reset clears pending vendor and spoof fields`() {
        MicroGResourceSession.pending = "org.microg" to emptyMap()
        MicroGResourceSession.spoofedPackageName = GNAV_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = GNAV_ORIGINAL_CERT_SHA1
        MicroGResourceSession.reset()
        assertNull(MicroGResourceSession.pending)
        assertEquals("", MicroGResourceSession.spoofedPackageName)
        assertEquals("", MicroGResourceSession.spoofedSignatureSha1)
    }
}
