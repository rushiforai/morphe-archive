package me.toidicakhia.patches.claude

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import me.toidicakhia.patches.claude.network.claudeSpoofFirebaseCertPatch
import me.toidicakhia.patches.claude.system.CLAUDE_ORIGINAL_CERT_SHA1
import me.toidicakhia.patches.claude.system.claudeMicroGSupportPatch
import me.toidicakhia.patches.locket.network.locketSpoofFirebaseCertPatch
import me.toidicakhia.patches.shared.gms.CERT_SHA1_HEX
import me.toidicakhia.patches.shared.gms.GmsConstants
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.isValidVendorGroupId
import me.toidicakhia.patches.shared.gms.microGResourcePatch
import me.toidicakhia.patches.shared.gms.microGExactStringReplacements
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClaudeMicroGPatchTest {
    private fun parseXml(xml: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `patch metadata targets Claude and is opt-in`() {
        assertEquals("MicroG-RE support", claudeMicroGSupportPatch.name)
        assertFalse(claudeMicroGSupportPatch.default)
        assertNotNull(claudeMicroGSupportPatch.description)
        val compat = claudeMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.anthropic.claude" })
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = claudeMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = claudeMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        // Default is the lowercase form of the SHA-1 the Spoof Firebase
        // signing certificate patch reports (verified with apksigner
        // against the 1.261211.51 base APK).
        assertEquals("A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D", sha1Opt.default!!.uppercase())
        try {
            sha1Opt.value = "A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D"
            assertEquals("A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "A2FC9DB5A6A9FE2E" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZFC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D"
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
    fun `manifest edits rewrite permissions, add queries, and spoof package and signature for Claude`() {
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
            "com.anthropic.claude",
            CLAUDE_ORIGINAL_CERT_SHA1,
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
        assertEquals("com.anthropic.claude", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `GMS name sets cover upstream GmsCore actions and permissions`() {
        // Aligned with upstream Morphe's GmsCore name sets (via
        // hxreborn/morphe-patches): the credential-manager firstparty
        // service is the AndroidX Play Services provider entry point,
        // so leaving it stock made Google Sign-In bind to real GMS.
        assertTrue("com.google.android.gms.credential.manager.service.firstparty.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.fido.credentialstore.internal_service.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.auth.proximity.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.permission.CAR_SPEED" in GmsConstants.PERMISSIONS)
        assertTrue("com.google.android.gms.permission.CAR_VENDOR_EXTENSION" in GmsConstants.PERMISSIONS)
        // Local additions are retained alongside the upstream set.
        assertTrue("com.google.android.c2dm.intent.REGISTRATION" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.auth.account.workaccount.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.auth.api.signin.permission.REVOCATION_NOTIFICATION" in GmsConstants.PERMISSIONS)

        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "app.revanced") }
        val replacements = microGExactStringReplacements("app.revanced", permReplacements)
        assertEquals(
            "app.revanced.android.gms.credential.manager.service.firstparty.START",
            replacements["com.google.android.gms.credential.manager.service.firstparty.START"],
        )
    }

    @Test
    fun `exact replacements rewrite the Google ID credential type to the vendor prefix`() {
        // Regression test: GmsCore's credential chooser compares the
        // option type against "${BASE_PACKAGE_NAME}.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL".
        // Leaving the stock "com.google..." type in place made sign-in
        // finish immediately with NoCredentialException("Unsupported type")
        // on device, before any account was consulted. The bundle keys
        // and the SIWG subtype keep their stock names on both sides.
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
    fun `original cert SHA-1 constant is well-formed`() {
        assertTrue(CERT_SHA1_HEX.matches(CLAUDE_ORIGINAL_CERT_SHA1))
        assertTrue(isValidSha1Hex(CLAUDE_ORIGINAL_CERT_SHA1))
        assertFalse(isValidSha1Hex("short"))
        assertFalse(isValidSha1Hex(null))
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1.lowercase(), CLAUDE_ORIGINAL_CERT_SHA1)
        assertTrue(microGResourcePatch in claudeMicroGSupportPatch.dependencies)
    }

    @Test
    fun `Firebase cert spoof patches enforce SHA-1 option validation`() {
        @Suppress("UNCHECKED_CAST")
        val claudeOpt = claudeSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1.uppercase(), claudeOpt.default)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                claudeOpt.value = "not-a-sha1"
            }
        } finally {
            claudeOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val locketOpt = locketSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertTrue(isValidSha1Hex(locketOpt.default))
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                locketOpt.value = "ZZ7A27D3D7364A044307F56E66230F973DCCD5B7"
            }
        } finally {
            locketOpt.reset()
        }
    }

    @Test
    fun `resource session reset clears pending vendor and spoof fields`() {
        MicroGResourceSession.pending = "org.microg" to emptyMap()
        MicroGResourceSession.spoofedPackageName = "com.anthropic.claude"
        MicroGResourceSession.spoofedSignatureSha1 = CLAUDE_ORIGINAL_CERT_SHA1
        MicroGResourceSession.reset()
        assertNull(MicroGResourceSession.pending)
        assertEquals("", MicroGResourceSession.spoofedPackageName)
        assertEquals("", MicroGResourceSession.spoofedSignatureSha1)
    }
}
