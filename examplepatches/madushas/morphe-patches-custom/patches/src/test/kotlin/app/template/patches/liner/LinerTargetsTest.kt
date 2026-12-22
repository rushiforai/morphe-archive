package app.template.patches.liner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.template.patches.shared.AD_ID_PERMISSIONS
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class LinerTargetsTest {
    @Test
    fun `compatibility targets both signers of the analyzed build`() {
        assertEquals("com.getliner.liner", LINER_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, LINER_COMPATIBILITY.apkFileType)
        assertEquals("26.45.0", LINER_COMPATIBILITY.targets.single().version)
        assertEquals(24, LINER_COMPATIBILITY.targets.single().minSdk)
        assertEquals(
            10151,
            LINER_COMPATIBILITY.targets.single().versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(2, LINER_COMPATIBILITY.signatures.orEmpty().size)
    }

    @Test
    fun `pairip license anchors are exact`() {
        assertTrue(LINER_PAIRIP_EXTRA_NO_OPS.any { it.second == "handleTrialEnd" })
        assertFingerprint(
            linerMainActivityOnCreate,
            "Lcom/getliner/liner/MainActivity;",
            "onCreate",
            "V",
            listOf("Landroid/os/Bundle;"),
        )
    }

    @Test
    fun `sign-in anchor matches the classic GSI bridge`() {
        assertFingerprint(
            linerPlayServicesAvailable,
            "Lcom/reactnativegooglesignin/RNGoogleSigninModule;",
            "playServicesAvailable",
            "V",
            listOf("Z", "Lcom/facebook/react/bridge/Promise;"),
        )
        // The bundled play-services-auth availability check decides between the real
        // sign-in intent and the NO_IMPL placeholder; both overloads must return 0.
        assertFingerprint(
            linerGmsAvailability1,
            "Lcom/google/android/gms/common/GoogleApiAvailability;",
            "isGooglePlayServicesAvailable",
            "I",
            listOf("Landroid/content/Context;"),
        )
        assertFingerprint(
            linerGmsAvailability2,
            "Lcom/google/android/gms/common/GoogleApiAvailability;",
            "isGooglePlayServicesAvailable",
            "I",
            listOf("Landroid/content/Context;", "I"),
        )
    }

    @Test
    fun `telemetry anchors have the verified types`() {
        assertFingerprint(
            linerSentryInit,
            "Lio/sentry/android/core/SentryAndroid;",
            "init",
            "V",
            listOf(
                "Landroid/content/Context;",
                "Lio/sentry/ILogger;",
                "Lio/sentry/Sentry\$OptionsConfiguration;",
            ),
        )
        assertFingerprint(
            linerAirbridgeInit,
            "Lco/ab180/airbridge/reactnative/AirbridgeReactNative;",
            "initializeSDK",
            "V",
            listOf(
                "Landroid/app/Application;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
            ),
        )
        assertFingerprint(
            linerFirebaseLogEvent,
            "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;",
            "logEvent",
            "V",
            listOf(
                "Ljava/lang/String;",
                "Lcom/facebook/react/bridge/ReadableMap;",
                "Lcom/facebook/react/bridge/Promise;",
            ),
        )
        assertTrue(LINER_TRACKER_COMPONENTS.contains(
            "com.google.android.gms.measurement.AppMeasurementReceiver",
        ))
    }

    @Test
    fun `Google Sign-In availability resolves Boolean TRUE`() {
        val method = ImmutableMethod(
            "Lcom/reactnativegooglesignin/RNGoogleSigninModule;",
            "playServicesAvailable",
            listOf(
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Lcom/facebook/react/bridge/Promise;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(3, emptyList(), null, null),
        ).toMutable()

        method.resolvePlayServicesAvailable()

        val references = method.implementation!!.instructions
            .filterIsInstance<ReferenceInstruction>()
            .map { it.reference }
        val field = references.filterIsInstance<com.android.tools.smali.dexlib2.iface.reference.FieldReference>()
            .single()
        assertEquals("Ljava/lang/Boolean;", field.definingClass)
        assertEquals("TRUE", field.name)
        val call = references.filterIsInstance<MethodReference>().single()
        assertEquals("Lcom/facebook/react/bridge/Promise;", call.definingClass)
        assertEquals("resolve", call.name)
    }

    @Test
    fun `velocity ads anchors have the verified types`() {
        assertFingerprint(
            linerVelocityInitSdk,
            "Lio/velocityads/sdk/VelocityAds;",
            "initSDK",
            "V",
            listOf(
                "Landroid/content/Context;",
                "Lio/velocityads/sdk/models/VelocityAdsInitRequest;",
                "Lio/velocityads/sdk/listeners/VelocityAdsInitListener;",
            ),
        )
        assertFingerprint(
            linerVelocityLoadAd,
            "Lio/velocityads/sdk/models/VelocityNativeAd;",
            "loadAd",
            "V",
            listOf("Lio/velocityads/sdk/listeners/VelocityNativeAdListener;"),
        )
    }

    @Test
    fun `ad identifier strip covers the analyzed manifest permissions`() {
        // Verified against the Liner 26.45.0 manifest dump.
        assertTrue(AD_ID_PERMISSIONS.containsAll(
            setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            ),
        ))
    }

    @Test
    fun `static JS analytics rewrite is same-length and unique-target literal`() {
        assertEquals(
            LINER_AMPLITUDE_UPLOAD_URL.length,
            LINER_AMPLITUDE_BLOCKED_URL.length,
        )
        assertTrue(LINER_AMPLITUDE_BLOCKED_URL.endsWith(".invalid/0000000000000000000"))
    }

    @Test
    fun `telemetry manifest flags and components are applied`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <meta-data android:name="firebase_analytics_collection_enabled" android:value="true" />
                    <meta-data android:name="google_analytics_adid_collection_enabled" android:value="true" />
                    <meta-data android:name="google_analytics_default_allow_analytics_storage" android:value="true" />
                    <receiver android:name="com.google.android.gms.measurement.AppMeasurementReceiver" android:enabled="true" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))
        applyLinerTelemetry(document)
        val metadata = document.getElementsByTagName("meta-data")
        val values = (0 until metadata.length).associate { i ->
            val e = metadata.item(i) as Element
            e.getAttribute("android:name") to e.getAttribute("android:value")
        }
        assertEquals("false", values["firebase_analytics_collection_enabled"])
        assertEquals("false", values["google_analytics_adid_collection_enabled"])
        assertEquals("false", values["google_analytics_default_allow_analytics_storage"])
        val receiver = document.getElementsByTagName("receiver").item(0) as Element
        assertEquals("false", receiver.getAttribute("android:enabled"))
    }

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        owner: String,
        name: String,
        returnType: String,
        parameters: List<String>,
    ) {
        val description = fingerprint.toString()
        assertTrue(description.contains(owner))
        assertTrue(description.contains(name))
        assertTrue(description.contains(returnType))
        parameters.forEach { assertTrue(description.contains(it)) }
    }
}
