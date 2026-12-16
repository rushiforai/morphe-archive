package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import me.toidicakhia.patches.shared.gms.GmsConstants
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.microGResourcePatch
import me.toidicakhia.patches.shared.gms.rewriteGmsString
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VtvgoMicroGPatchTest {
    private fun parseXml(xml: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `patch metadata targets VTVGo and is opt-in`() {
        assertEquals("MicroG-RE support", vtvgoMicroGSupportPatch.name)
        assertFalse(vtvgoMicroGSupportPatch.default)
        assertNotNull(vtvgoMicroGSupportPatch.description)
        val compat = vtvgoMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "vn.vtv.vtvgo" })
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = vtvgoMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = vtvgoMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(VTVGO_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        try {
            sha1Opt.value = "4A659E758C7170C3A2252F21FAC6362DFA353FF5"
            assertEquals("4A659E758C7170C3A2252F21FAC6362DFA353FF5", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "4A659E758C7170C3" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ659E758C7170C3A2252F21FAC6362DFA353FF5"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `vendor group ID validation accepts MicroG vendors and rejects Google`() {
        assertTrue(isValidVendorGroupId("app.revanced"))
        assertTrue(isValidVendorGroupId("com.mgoogle"))
        assertTrue(isValidVendorGroupId("org.microg"))
        assertTrue(isValidVendorGroupId("  org.microg  "))
        assertFalse(isValidVendorGroupId("com.google"))
        assertFalse(isValidVendorGroupId("com.google.android.gms"))
        assertFalse(isValidVendorGroupId("orgmicrog"))
        assertFalse(isValidVendorGroupId(""))
        assertFalse(isValidVendorGroupId(null))
    }

    @Test
    fun `manifest edits rewrite permissions, add queries, and spoof package and signature for VTVGo`() {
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
            "vn.vtv.vtvgo",
            VTVGO_ORIGINAL_CERT_SHA1,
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
        // Pre-existing query package must not be duplicated.
        assertEquals(1, pkgNames.count { it == "org.microg.gms" })

        val meta = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("vn.vtv.vtvgo", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(VTVGO_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `rewriteGmsString handles exact, content authority, and unrelated URIs`() {
        val vendor = "app.revanced"
        val exact = mapOf(
            "com.google" to vendor,
            "com.google.android.gms" to "$vendor.android.gms",
            "com.google.android.gms.auth.api.signin.service.START" to
                "$vendor.android.gms.auth.api.signin.service.START",
        )
        val auths = GmsConstants.AUTHORITIES.associateWith { it.replaceFirst("com.google", vendor) }

        assertEquals("$vendor.android.gms", rewriteGmsString("com.google.android.gms", exact, auths))
        assertEquals(
            "$vendor.android.gms.auth.api.signin.service.START",
            rewriteGmsString("com.google.android.gms.auth.api.signin.service.START", exact, auths),
        )
        assertEquals(
            "content://app.revanced.android.gms.phenotype/foo?x=1",
            rewriteGmsString("content://com.google.android.gms.phenotype/foo?x=1", exact, auths),
        )
        assertNull(rewriteGmsString("content://com.example/bar", exact, auths))
        assertNull(rewriteGmsString("content://app.revanced.android.gms.phenotype/foo", exact, auths))
        assertNull(rewriteGmsString("vn.vtv.vtvgo", exact, auths))
    }

    @Test
    fun `resource session reset clears pending vendor and spoof fields`() {
        MicroGResourceSession.pending = "org.microg" to emptyMap()
        MicroGResourceSession.spoofedPackageName = "vn.vtv.vtvgo"
        MicroGResourceSession.spoofedSignatureSha1 = VTVGO_ORIGINAL_CERT_SHA1
        MicroGResourceSession.reset()
        assertNull(MicroGResourceSession.pending)
        assertEquals("", MicroGResourceSession.spoofedPackageName)
        assertEquals("", MicroGResourceSession.spoofedSignatureSha1)
    }

    @Test
    fun `shares microGResourcePatch and Firebase cert SHA-1 validator`() {
        assertTrue(microGResourcePatch in vtvgoMicroGSupportPatch.dependencies)
        @Suppress("UNCHECKED_CAST")
        val certOpt = vtvgoSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(VTVGO_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = "bad-sha1"
            }
        } finally {
            certOpt.reset()
        }
    }
}
