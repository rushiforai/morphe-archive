package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import me.toidicakhia.patches.shared.gms.GmsConstants
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.microGExactStringReplacements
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

class WiFiKeyMicroGPatchTest {
    private fun parseXml(xml: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `microG patch metadata targets WiFi Master and is opt-in`() {
        assertEquals("MicroG-RE support", wifiKeyMicroGSupportPatch.name)
        assertFalse(wifiKeyMicroGSupportPatch.default)
        assertNotNull(wifiKeyMicroGSupportPatch.description)
        val compat = wifiKeyMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.halo.wifikey.wifilocating" })
    }

    @Test
    fun `microG patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = wifiKeyMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = wifiKeyMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        // Default is the lowercase form of the SHA-1 the Spoof Firebase
        // signing certificate patch reports (verified with apksigner
        // against the 5.6.7 base APK).
        assertEquals("0227113EC27989FCF07860430D8D7FB2ADB5E150", sha1Opt.default!!.uppercase())
        try {
            sha1Opt.value = "0227113EC27989FCF07860430D8D7FB2ADB5E150"
            assertEquals("0227113EC27989FCF07860430D8D7FB2ADB5E150", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "0227113EC27989FC" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ27113EC27989FCF07860430D8D7FB2ADB5E150"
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
    fun `manifest edits rewrite permissions, add queries, and spoof package and signature for WiFi Master`() {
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
            "com.halo.wifikey.wifilocating",
            WIFIMASTER_ORIGINAL_CERT_SHA1,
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
        assertEquals("com.halo.wifikey.wifilocating", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `exact replacements rewrite the Google ID credential type to the vendor prefix`() {
        // GmsCore's credential chooser compares the option type against
        // "${BASE_PACKAGE_NAME}.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL".
        // Leaving the stock "com.google..." type in place makes sign-in
        // finish immediately with NoCredentialException("Unsupported type")
        // before any account is consulted. The bundle keys and the SIWG
        // subtype keep their stock names on both sides.
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "app.revanced") }
        val replacements = microGExactStringReplacements("app.revanced", permReplacements)

        assertEquals(
            "app.revanced.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
            replacements["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"],
        )
        assertEquals(
            "org.microg.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
            microGExactStringReplacements("org.microg", permReplacements)["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"],
        )
        assertNull(replacements["com.google.android.libraries.identity.googleid.BUNDLE_KEY_SERVER_CLIENT_ID"])
        assertNull(replacements["com.google.android.libraries.identity.googleid.siwg.BUNDLE_KEY_SERVER_CLIENT_ID"])
        assertNull(replacements["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL"])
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
            "content://app.revanced.android.gms.phenotype/foo?x=1",
            rewriteGmsString("content://com.google.android.gms.phenotype/foo?x=1", exact, auths),
        )
        assertNull(rewriteGmsString("content://com.example/bar", exact, auths))
        assertNull(rewriteGmsString("com.halo.wifikey.wifilocating", exact, auths))
    }

    @Test
    fun `original cert SHA-1 constant is well-formed and matches the Firebase spoof default`() {
        assertTrue(WIFIMASTER_CERT_SHA1_HEX.matches(WIFIMASTER_ORIGINAL_CERT_SHA1))
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1.lowercase(), WIFIMASTER_ORIGINAL_CERT_SHA1)

        @Suppress("UNCHECKED_CAST")
        val certOpt = wifiKeySpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
    }

    @Test
    fun `spoof Firebase cert patch metadata targets WiFi Master and is on by default`() {
        assertEquals("Spoof Firebase signing certificate", wifiKeySpoofFirebaseCertPatch.name)
        assertTrue(wifiKeySpoofFirebaseCertPatch.default)
        assertNotNull(wifiKeySpoofFirebaseCertPatch.description)
        val compat = wifiKeySpoofFirebaseCertPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.halo.wifikey.wifilocating" })
    }

    @Test
    fun `resource session reset clears pending vendor and spoof fields`() {
        MicroGResourceSession.pending = "org.microg" to emptyMap()
        MicroGResourceSession.spoofedPackageName = "com.halo.wifikey.wifilocating"
        MicroGResourceSession.spoofedSignatureSha1 = WIFIMASTER_ORIGINAL_CERT_SHA1
        MicroGResourceSession.reset()
        assertNull(MicroGResourceSession.pending)
        assertEquals("", MicroGResourceSession.spoofedPackageName)
        assertEquals("", MicroGResourceSession.spoofedSignatureSha1)
    }
}
