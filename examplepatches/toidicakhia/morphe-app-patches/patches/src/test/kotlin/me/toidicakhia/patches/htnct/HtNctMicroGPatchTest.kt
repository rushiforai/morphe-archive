package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import me.toidicakhia.patches.shared.gms.*
import org.w3c.dom.Element

class HtNctMicroGPatchTest {
    private fun parseXml(xml: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `patch metadata targets NCT and is opt-in`() {
        assertEquals("MicroG-RE support", htNctMicroGSupportPatch.name)
        assertFalse(htNctMicroGSupportPatch.default)
        assertNotNull(htNctMicroGSupportPatch.description)
        val compat = htNctMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "ht.nct" })
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = htNctMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = htNctMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(HTNCT_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        assertEquals("fe810b09d43113f8a5265c4a47efae26e9ad0dfe", sha1Opt.default)
        try {
            sha1Opt.value = "FE810B09D43113F8A5265C4A47EFAE26E9AD0DFE"
            assertEquals("FE810B09D43113F8A5265C4A47EFAE26E9AD0DFE", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "FE810B09D43113F8" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ810B09D43113F8A5265C4A47EFAE26E9AD0DFE"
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
    fun `manifest edits rewrite permissions, add queries, and spoof package and signature for NCT`() {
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
            </manifest>
            """.trimIndent(),
        )
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "org.microg") }
        applyMicroGManifestEdits(manifest, "org.microg", permReplacements, "ht.nct", HTNCT_ORIGINAL_CERT_SHA1)

        val perms = (0 until manifest.getElementsByTagName("uses-permission").length)
            .map { (manifest.getElementsByTagName("uses-permission").item(it) as Element).getAttribute("android:name") }
        assertTrue("org.microg.android.c2dm.permission.RECEIVE" in perms)
        assertTrue("org.microg.android.gms.permission.AD_ID" in perms)
        assertTrue("org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE" in perms)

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
        assertEquals("ht.nct", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(HTNCT_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `rewriteGmsString handles exact, content authority, and unrelated URIs`() {
        val vendor = "app.revanced"
        val exact = mapOf(
            "com.google" to vendor,
            "com.google.android.gms" to "$vendor.android.gms",
            "com.google.android.gms.auth.GOOGLE_SIGN_IN" to
                "$vendor.android.gms.auth.GOOGLE_SIGN_IN",
        )
        val auths = GmsConstants.AUTHORITIES.associateWith { it.replaceFirst("com.google", vendor) }

        assertEquals("$vendor.android.gms", rewriteGmsString("com.google.android.gms", exact, auths))
        assertEquals("$vendor.android.gms.auth.GOOGLE_SIGN_IN",
            rewriteGmsString("com.google.android.gms.auth.GOOGLE_SIGN_IN", exact, auths))
        assertEquals("content://app.revanced.android.gms.phenotype/foo?x=1",
            rewriteGmsString("content://com.google.android.gms.phenotype/foo?x=1", exact, auths))
        assertNull(rewriteGmsString("content://com.example/bar", exact, auths))
        assertNull(rewriteGmsString("ht.nct", exact, auths))
    }

    @Test
    fun `resource session reset clears pending vendor and spoof fields`() {
        MicroGResourceSession.pending = "org.microg" to emptyMap()
        MicroGResourceSession.spoofedPackageName = "ht.nct"
        MicroGResourceSession.spoofedSignatureSha1 = HTNCT_ORIGINAL_CERT_SHA1
        MicroGResourceSession.reset()
        assertNull(MicroGResourceSession.pending)
        assertEquals("", MicroGResourceSession.spoofedPackageName)
        assertEquals("", MicroGResourceSession.spoofedSignatureSha1)
    }

    @Test
    fun `shares microGResourcePatch and validates original cert SHA-1`() {
        assertTrue(microGResourcePatch in htNctMicroGSupportPatch.dependencies)
        assertTrue(CERT_SHA1_HEX.matches(HTNCT_ORIGINAL_CERT_SHA1))
        assertTrue(isValidSha1Hex(HTNCT_ORIGINAL_CERT_SHA1))
        assertFalse(isValidSha1Hex("bad-sha1"))
        assertEquals(HTNCT_ORIGINAL_CERT_SHA1.lowercase(), HTNCT_ORIGINAL_CERT_SHA1)
    }
}
