package app.template.patches.kimi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KimiTargetsTest {
    @Test
    fun `compatibility targets both signers of the analyzed build`() {
        assertEquals("com.moonshot.kimichat", KIMI_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKM, KIMI_COMPATIBILITY.apkFileType)
        assertEquals("3.2.3", KIMI_COMPATIBILITY.targets.single().version)
        assertEquals(26, KIMI_COMPATIBILITY.targets.single().minSdk)
        assertEquals(
            395,
            KIMI_COMPATIBILITY.targets.single().versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(2, KIMI_COMPATIBILITY.signatures.orEmpty().size)
    }

    @Test
    fun `license and central telemetry anchors are exact`() {
        assertTrue(KIMI_PAIRIP_EXTRA_NO_OPS.any { it.second == "handleTrialEnd" })
        assertFingerprint(kimiEventSink, "Luf/i;", "T", "V")
        assertFingerprint(
            kimiAppLogEventForwarder,
            "Ljv/b;",
            "h",
            "V",
            listOf("Ljava/lang/String;", "Lp00/i;"),
        )
        assertFingerprint(
            byteDanceAppLogEvent,
            "Lcom/bytedance/bdtracker/d;",
            "onEventV3",
            "V",
            listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
        )
        assertFingerprint(
            byteDanceActivateALink,
            "Lcom/bytedance/bdtracker/d;",
            "activateALink",
            "V",
            listOf("Landroid/net/Uri;"),
        )
        assertFingerprint(monitorCrashStart, "Lcom/apm/insight/MonitorCrash;", "start", "V")
        assertFingerprint(appsFlyerStart, "Lcom/appsflyer/internal/AFa1uSDK;", "start", "V")
        assertFingerprint(appsFlyerLogEvent, "Lcom/appsflyer/internal/AFa1uSDK;", "logEvent", "V")
        assertTrue(KIMI_TRACKER_COMPONENTS.contains("com.google.android.gms.measurement.AppMeasurementService"))
        assertTrue(KIMI_TRACKER_COMPONENTS.contains("com.bytedance.frameworks.core.apm.contentprovider.MonitorContentProvider"))
        assertTrue(KIMI_TRACKER_COMPONENTS.contains("com.bytedance.applog.collector.Collector"))
        assertTrue(KIMI_TRACKER_COMPONENTS.contains("com.bytedance.applog.migrate.MigrateDetectorActivity"))
        assertTrue(KIMI_AD_PERMISSIONS.contains("com.google.android.gms.permission.AD_ID"))
    }

    @Test
    fun `promotional and model anchors have the verified types`() {
        assertFingerprint(
            promotionalAssets,
            "Ljx/c;",
            "a",
            "Ljava/lang/Object;",
            listOf("Z", "Ldb0/c;"),
        )
        assertFingerprint(
            kimiModelAvailabilityGate,
            "Ll0/g;",
            "l",
            "Z",
            listOf("Lws/t2;", "Lxt/h2;"),
        )
    }

    @Test
    fun `promotions patch targets the new cache holder and clear method`() {
        val source = sourceFile(
            "patches/src/main/kotlin/app/template/patches/kimi/SuppressPremiumPromotionsPatch.kt",
        ).readText()
        assertTrue(source.contains("Lq00/b;->b:Lm00/a;"))
        assertTrue(source.contains("Lm00/a;->t(Ljava/lang/String;Ljava/lang/String;)Z"))
        assertFalse(source.contains("Lr00/b;->b:Lwf/g;"))
        assertFalse(source.contains("Lwf/g;->D"))
    }

    @Test
    fun `show gated models patch does not clear bodies or hook the free-tier predicate`() {
        val source = sourceFile(
            "patches/src/main/kotlin/app/template/patches/kimi/ShowGatedModelsPatch.kt",
        ).readText()
        assertTrue(source.contains("kimiModelAvailabilityGate.method.conditionalReturnTrue"))
        assertFalse(source.contains("clearBody"))
        assertFalse(source.contains("kimiAdvancedGate"))
        assertFalse(source.contains("y60/x"))
        assertFalse(source.contains("d70/y"))
    }

    @Test
    fun `ab variable and debug panel anchors match the recon seams`() {
        assertFingerprint(kimiAbPluginListGate, "Lcom/moonshot/kimichat/abconfig/a;", "a", "Z")
        assertFingerprint(kimiAbPluginEnabledGate, "Lcom/moonshot/kimichat/abconfig/a;", "c", "Z")
        assertFingerprint(kimiAudioTranscriptionGate, "Lcom/moonshot/kimichat/abconfig/a;", "b", "Z")
        assertFingerprint(kimiAbClawGroupGate, "Lcom/moonshot/kimichat/abconfig/a;", "d", "Z")
        assertFingerprint(kimiInternalFlavor, "Lh00/d;", "e", "Z")
        assertFingerprint(kimiAsrDebugPanel, "Lvv/v1;", "a", "Z")
    }

    @Test
    fun `in-app settings entry anchors are the verified Compose seams`() {
        // Kimi's in-app UI is Compose inside a single activity, driven by her own
        // navigator: the hub's row-click handler constructor is the add signal
        // (hub rows 0..9, drawer rows 10+) and the navigator's destination
        // operations the remove signal.
        assertFingerprint(
            kimiHubRowHandler,
            "Lp50/u1;",
            "<init>",
            "V",
            listOf("Lka/b0;", "I"),
        )
        assertFingerprint(
            kimiNavPush,
            "Lka/o;",
            "a",
            "V",
            listOf("Lka/l;"),
        )
        assertFingerprint(
            kimiNavPop,
            "Lka/o;",
            "c",
            "V",
            listOf("Lka/l;"),
        )
        assertFingerprint(
            kimiNavReplace,
            "Lka/o;",
            "f",
            "V",
            listOf("Lka/l;"),
        )
        assertFingerprint(kimiMainActivityOnCreate, "Lcom/moonshot/kimichat/MainActivity;", "onCreate", "V")
    }

    @Test
    fun `google sign-in anchors target the h6 and i6 credential types`() {
        assertFingerprint(
            kimiFrameworkCredentialGet,
            "Lh6/n;",
            "onGetCredential",
            "V",
            listOf("Landroid/content/Context;", "Lh6/q;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lh6/j;"),
        )
        assertFingerprint(
            kimiPlayServicesCredentialGet,
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onGetCredential",
            "V",
            listOf("Landroid/content/Context;", "Lh6/q;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lh6/j;"),
        )
    }

    private fun sourceFile(relative: String): java.io.File {
        var dir: java.io.File? = java.io.File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            val candidate = java.io.File(dir, relative)
            if (candidate.isFile) return candidate
            dir = dir.parentFile
        }
        return java.io.File(relative)
    }

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        owner: String,
        name: String,
        returnType: String,
        parameters: List<String> = emptyList(),
    ) {
        val description = fingerprint.toString()
        assertTrue(description.contains(owner))
        assertTrue(description.contains("name=$name"))
        assertTrue(description.contains(returnType))
        parameters.forEach { assertTrue(description.contains(it)) }
    }
}
