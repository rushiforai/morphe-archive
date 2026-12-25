package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import me.toidicakhia.patches.shared.gms.*
import org.w3c.dom.Element

class ShopeeMicroGPatchTest {
    private fun parseXml(xml: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `patch metadata targets Shopee and is opt-in`() {
        assertEquals("MicroG-RE support", shopeeMicroGSupportPatch.name)
        assertFalse(shopeeMicroGSupportPatch.default)
        assertNotNull(shopeeMicroGSupportPatch.description)
        val compat = shopeeMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.shopee.vn" })
        assertTrue(compat.any { it.packageName == "com.shopee.ph" })
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = shopeeMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = shopeeMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(SHOPEE_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        assertEquals("5c85fff9bcfe8d2da4700256f45abd2be210a31e", sha1Opt.default)
        try {
            sha1Opt.value = "5C85FFF9BCFE8D2DA4700256F45ABD2BE210A31E"
            assertEquals("5C85FFF9BCFE8D2DA4700256F45ABD2BE210A31E", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "5C85FFF9BCFE8D2D" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ85FFF9BCFE8D2DA4700256F45ABD2BE210A31E"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `shares microGResourcePatch and validates original cert SHA-1`() {
        assertTrue(microGResourcePatch in shopeeMicroGSupportPatch.dependencies)
        assertTrue(CERT_SHA1_HEX.matches(SHOPEE_ORIGINAL_CERT_SHA1))
        assertTrue(isValidSha1Hex(SHOPEE_ORIGINAL_CERT_SHA1))
        assertFalse(isValidSha1Hex("bad-sha1"))
        assertEquals(SHOPEE_ORIGINAL_CERT_SHA1.lowercase(), SHOPEE_ORIGINAL_CERT_SHA1)
    }

    @Test
    fun `manifest edits rewrite permissions, add queries, and spoof package and signature for Shopee`() {
        val manifest = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
                <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
                <application>
                    <receiver android:permission="com.google.android.c2dm.permission.SEND"/>
                </application>
            </manifest>
            """.trimIndent(),
        )
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "org.microg") }
        applyMicroGManifestEdits(manifest, "org.microg", permReplacements, "com.shopee.vn", SHOPEE_ORIGINAL_CERT_SHA1)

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

        val meta = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("com.shopee.vn", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(SHOPEE_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `manifest edits can spoof Shopee PH package with the same certificate`() {
        val manifest = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application/>
            </manifest>
            """.trimIndent(),
        )
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "org.microg") }
        applyMicroGManifestEdits(manifest, "org.microg", permReplacements, "com.shopee.ph", SHOPEE_ORIGINAL_CERT_SHA1)

        val meta = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("com.shopee.ph", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(SHOPEE_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
    }
}
