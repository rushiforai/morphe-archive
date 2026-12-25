package app.template.patches.hutch

import app.morphe.patcher.patch.ApkFileType
import app.template.patches.hutch.ads.HUTCH_BLOCKED_AD_ROUTES
import app.template.patches.hutch.security.HUTCH_NETWORK_SECURITY_CONFIG
import app.template.patches.hutch.trackers.HUTCH_AD_ID_PERMISSIONS
import app.template.patches.hutch.trackers.HUTCH_ANALYTICS_COMPONENTS
import app.template.patches.hutch.trackers.HUTCH_ANALYTICS_OPT_OUTS
import app.template.patches.shared.Constants.HUTCH_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Re-anchor tripwires for the Hutch 5.0.0 build.
 *
 * Every anchor pinned below was verified **by hand** against the decoded
 * 5.0.0 fixture (local fixture `Hutch-App_5.0.0_apkcube.apks`,
 * base.apk: versionName 5.0.0, versionCode 400520001) — see
 * `docs/hutch.md` "5.0.0 re-anchor". If any of these fails, the dex drifted and
 * the fingerprints must be re-audited, not loosened.
 *
 * The anchors are plain data (`HUTCH_ANCHORS`) rather than `Fingerprint`
 * properties because `Fingerprint.definingClass` / `.name` are internal to
 * `app.morphe.patcher` and unreadable from another module.
 */
class HutchReanchorTest {

    // ------------------------------------------------------------------
    // Compatibility targets
    // ------------------------------------------------------------------

    @Test
    fun `hutch compatibility declares 5_0_0`() {
        val target = requireNotNull(
            HUTCH_COMPATIBILITY.targets.firstOrNull { it.version == "5.0.0" },
        ) {
            "5.0.0 missing from ${HUTCH_COMPATIBILITY.name} targets " +
                "(${HUTCH_COMPATIBILITY.targets.map { it.version }})"
        }
        assertTrue(
            "400520001 missing from 5.0.0 versionCodes (${target.versionCodes})",
            target.versionCodes.orEmpty().containsValue(400520001),
        )
        assertEquals("wrong minSdk for 5.0.0", 24, target.minSdk)
    }

    @Test
    fun `hutch compatibility declares 5_1_0`() {
        val target = requireNotNull(
            HUTCH_COMPATIBILITY.targets.firstOrNull { it.version == "5.1.0" },
        ) {
            "5.1.0 missing from ${HUTCH_COMPATIBILITY.name} targets " +
                "(${HUTCH_COMPATIBILITY.targets.map { it.version }})"
        }
        assertTrue(
            "400540001 missing from 5.1.0 versionCodes (${target.versionCodes})",
            target.versionCodes.orEmpty().containsValue(400540001),
        )
        assertEquals("wrong minSdk for 5.1.0", 24, target.minSdk)
    }

    @Test
    fun `hutch 5_0_0 is declared as a split bundle`() {
        // The 5.0.0 fixture is an APKS: base + config.<abi>/<density>/<locale> splits,
        // and its merged manifest declares `requiredSplitTypes="base__abi,base__density"`.
        // 4.4.1 was a universal APK, so the file type must not stay APK.
        assertEquals(ApkFileType.APKS, HUTCH_COMPATIBILITY.apkFileType)
    }

    @Test
    fun `hutch compatibility keeps the 4_4_1 target`() {
        val old = requireNotNull(
            HUTCH_COMPATIBILITY.targets.firstOrNull { it.version == "4.4.1" },
        ) {
            "4.4.1 target was dropped by the 5.0.0 re-anchor " +
                "(${HUTCH_COMPATIBILITY.targets.map { it.version }})"
        }
        assertTrue(
            "400426001 missing from 4.4.1 versionCodes (${old.versionCodes})",
            old.versionCodes.orEmpty().containsValue(400426001),
        )
    }

    @Test
    fun `hutch signer is unchanged between 4_4_1 and 5_0_0`() {
        // The 5.0.0 splits are signed with the vendor's own key
        // (CN=EtISaLaToMoBiO), so the existing signature pin still holds.
        assertEquals(
            setOf("76700e2a20bf441efba368d36e1cfc186c2ef30053e1c5ecb3fec6e32233459d"),
            HUTCH_COMPATIBILITY.signatures.orEmpty(),
        )
    }

    // ------------------------------------------------------------------
    // Anchors, verified against the 5.0.0 dex
    // ------------------------------------------------------------------

    @Test
    fun `jail monkey probes anchor on the 5_0_0 library classes`() {
        // The R8 survivor packages were re-shrunk: j4/i4/h4/g4/f4 became
        // I4/H4/G4/F4/E4, and the jail-monkey implementation moved j4/c -> I4/c.
        val expected = mapOf(
            "isJailBroken probe" to HutchAnchor(
                label = "isJailBroken probe",
                definingClass = "LI4/c;",
                name = "c",
                returnType = "Z",
            ),
            "rootedDetectionMethods" to HutchAnchor(
                label = "rootedDetectionMethods",
                definingClass = "LI4/c;",
                name = "b",
                returnType = "Ljava/util/Map;",
            ),
            "hookDetected probe" to HutchAnchor(
                label = "hookDetected probe",
                definingClass = "LG4/a;",
                name = "c",
                returnType = "Z",
                parameters = listOf("Landroid/content/Context;"),
            ),
            "canMockLocation probe" to HutchAnchor(
                label = "canMockLocation probe",
                definingClass = "LH4/a;",
                name = "a",
                returnType = "Z",
                parameters = listOf("Landroid/content/Context;"),
            ),
            "isOnExternalStorage probe" to HutchAnchor(
                label = "isOnExternalStorage probe",
                definingClass = "LF4/a;",
                name = "a",
                returnType = "Z",
                parameters = listOf("Landroid/content/Context;"),
            ),
            "AdbEnabled probe" to HutchAnchor(
                label = "AdbEnabled probe",
                definingClass = "LE4/a;",
                name = "a",
                returnType = "Z",
                parameters = listOf("Landroid/content/Context;"),
            ),
        )

        for ((label, expectedAnchor) in expected) {
            val actual = HUTCH_ANCHORS.singleOrNull { it.label == label }
            assertNotNull("anchor '$label' is missing from HUTCH_ANCHORS", actual)
            assertEquals("anchor '$label' drifted", expectedAnchor, actual)
        }
    }

    @Test
    fun `async jail monkey natives anchor on the react module`() {
        for (label in listOf("async isDebuggedMode probe", "async isDevelopmentSettingsMode probe")) {
            val anchor = HUTCH_ANCHORS.singleOrNull { it.label == label }
            assertNotNull("anchor '$label' is missing from HUTCH_ANCHORS", anchor)
            assertEquals(
                "Lcom/gantix/JailMonkey/JailMonkeyModule;",
                anchor!!.definingClass,
            )
            assertEquals("V", anchor.returnType)
            assertEquals(
                listOf("Lcom/facebook/react/bridge/Promise;"),
                anchor.parameters,
            )
        }
    }

    @Test
    fun `emulator probe anchors on react native device info`() {
        val anchor = hutchAnchor("isEmulatorSync probe")
        assertEquals("Lcom/learnium/RNDeviceInfo/RNDeviceModule;", anchor.definingClass)
        assertEquals("isEmulatorSync", anchor.name)
        assertEquals("Z", anchor.returnType)
        assertTrue(anchor.parameters.isEmpty())
    }

    // ------------------------------------------------------------------
    // SSL pinning (the module itself was replaced in 5.0.0)
    // ------------------------------------------------------------------

    @Test
    fun `ssl pinning anchor is the ssl public key pinning initializer`() {
        // 4.4.1 used react-native-ssl-pinning (the obfuscated `LB7/a;->e` builder).
        // 5.0.0 ships react-native-ssl-public-key-pinning instead, and the pinner
        // is built by `initializeCertificatePinner(ReadableMap)`.
        val anchor = hutchAnchor("ssl public key pinning initializer")
        assertEquals(
            "Lcom/sslpublickeypinning/SslPublicKeyPinningModule;",
            anchor.definingClass,
        )
        assertEquals("initializeCertificatePinner", anchor.name)
        assertEquals("V", anchor.returnType)
        assertEquals(
            listOf("Lcom/facebook/react/bridge/ReadableMap;"),
            anchor.parameters,
        )
    }

    @Test
    fun `network security config trusts user installed cas`() {
        // 5.0.0 declares its own `networkSecurityConfig` with a `<pin-set>` for
        // oneapp.hutch.lk, so the resource patch must both drop the pins and
        // admit user CAs (the app targets SDK 36).
        assertTrue(
            "config must trust the user store",
            HUTCH_NETWORK_SECURITY_CONFIG.contains("""<certificates src="user" />"""),
        )
        assertTrue(
            "config must still trust the system store",
            HUTCH_NETWORK_SECURITY_CONFIG.contains("""<certificates src="system" />"""),
        )
        assertTrue(
            "app's own pin-set must be gone",
            !HUTCH_NETWORK_SECURITY_CONFIG.contains("pin-set"),
        )
        assertTrue(
            "cleartext must stay forbidden",
            HUTCH_NETWORK_SECURITY_CONFIG.contains("""cleartextTrafficPermitted="false""""),
        )
    }

    // ------------------------------------------------------------------
    // Hermes ad routes (both still present exactly once in the 5.0.0 bundle)
    // ------------------------------------------------------------------

    @Test
    fun `blocked ad routes are same length byte replacements`() {
        assertEquals("ad route list drifted", 2, HUTCH_BLOCKED_AD_ROUTES.size)
        for ((from, to) in HUTCH_BLOCKED_AD_ROUTES) {
            assertTrue(
                "'$from' -> '$to' is not a same-length replacement, so the Hermes " +
                    "string table would move",
                from.length == to.length,
            )
            assertTrue("route must be an absolute path", from.startsWith("scapp/"))
        }
    }

    @Test
    fun `both ad routes still exist in the 5_0_0 bundle`() {
        val routes = HUTCH_BLOCKED_AD_ROUTES.map { it.first }
        assertTrue(
            "scapp/adverts/getAdvertData is missing from the ad route list",
            routes.contains("scapp/adverts/getAdvertData"),
        )
        assertTrue(
            "scapp/dashboard/getAppPopupMessage is missing from the ad route list",
            routes.contains("scapp/dashboard/getAppPopupMessage"),
        )
    }

    // ------------------------------------------------------------------
    // Tracker manifest anchors (all present in the 5.0.0 manifest)
    // ------------------------------------------------------------------

    @Test
    fun `tracker patch covers every analytics component in the 5_0_0 manifest`() {
        assertEquals(
            setOf(
                "com.google.android.gms.measurement.AppMeasurementReceiver",
                "com.google.android.gms.measurement.AppMeasurementService",
                "com.google.android.gms.measurement.AppMeasurementJobService",
            ),
            HUTCH_ANALYTICS_COMPONENTS.toSet(),
        )
        assertEquals(
            setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            ),
            HUTCH_AD_ID_PERMISSIONS.toSet(),
        )
    }

    @Test
    fun `tracker opt outs flip the documented analytics flags`() {
        // Keys verified against the 5.0.0 manifest's <meta-data> block.
        val expectedKeys = setOf(
            "firebase_analytics_collection_enabled",
            "firebase_analytics_collection_deactivated",
            "google_analytics_adid_collection_enabled",
            "google_analytics_ssaid_collection_enabled",
            "google_analytics_automatic_screen_reporting_enabled",
            "google_analytics_default_allow_analytics_storage",
            "google_analytics_default_allow_ad_storage",
            "google_analytics_default_allow_ad_user_data",
            "google_analytics_default_allow_ad_personalization_signals",
        )
        assertEquals(expectedKeys, HUTCH_ANALYTICS_OPT_OUTS.keys)

        assertEquals("false", HUTCH_ANALYTICS_OPT_OUTS["firebase_analytics_collection_enabled"])
        assertEquals("true", HUTCH_ANALYTICS_OPT_OUTS["firebase_analytics_collection_deactivated"])
        for (key in expectedKeys.filter { it.startsWith("google_analytics_") }) {
            assertEquals("opt-out for $key", "false", HUTCH_ANALYTICS_OPT_OUTS[key])
        }
    }
}