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
    fun `compatibility targets both signers of the analyzed builds`() {
        assertEquals("com.moonshot.kimichat", KIMI_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKM, KIMI_COMPATIBILITY.apkFileType)
        val targets = KIMI_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(setOf("3.2.3", "3.2.5", "3.2.6"), targets.keys)
        val target = targets.getValue("3.2.6")
        assertEquals(26, target.minSdk)
        assertEquals(
            398,
            target.versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(397, targets.getValue("3.2.5").versionCodes.orEmpty()[SupportedAbi.ARM64_V8A])
        assertEquals(2, KIMI_COMPATIBILITY.signatures.orEmpty().size)
    }

    @Test
    fun `license and central telemetry anchors are exact`() {
        assertTrue(KIMI_PAIRIP_EXTRA_NO_OPS.any { it.second == "handleTrialEnd" })
        assertTrue(matchesKimiEventSink("Loq/w0;", "o", "V", emptyList()))
        assertTrue(matchesKimiEventSink("Luf/i;", "T", "V", emptyList()))
        assertTrue(matchesKimiAppLogEventForwarder(
            "Lkv/b;", "h", "V", listOf("Ljava/lang/String;", "Lt00/h;"),
        ))
        assertTrue(matchesKimiAppLogEventForwarder(
            "Ljv/b;", "h", "V", listOf("Ljava/lang/String;", "Lp00/i;"),
        ))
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
        assertTrue(matchesPromotionalAssets(
            "Llx/c;", "a", "Ljava/lang/Object;", listOf("Z", "Lrb0/c;"),
        ))
        assertTrue(matchesPromotionalAssets(
            "Ljx/c;", "a", "Ljava/lang/Object;", listOf("Z", "Ldb0/c;"),
        ))
        assertTrue(matchesKimiModelAvailabilityGate(
            "Ljq/t6;", "n", "Z", listOf("Lws/t2;", "Lxt/i2;"),
        ))
        assertTrue(matchesKimiModelAvailabilityGate(
            "Ll0/g;", "l", "Z", listOf("Lws/t2;", "Lxt/h2;"),
        ))
    }

    @Test
    fun `promotions patch targets the new cache holder and clear method`() {
        val source = sourceFile(
            "patches/src/main/kotlin/app/template/patches/kimi/SuppressPremiumPromotionsPatch.kt",
        ).readText()
        assertTrue(source.contains("Lu00/c;->b:Lmg/b;"))
        assertTrue(source.contains("Lmg/b;->y(Ljava/lang/String;Ljava/lang/String;)Z"))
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
        assertTrue(matchesKimiInternalFlavor("Ll00/c;", "e", "Z", emptyList()))
        assertTrue(matchesKimiInternalFlavor("Lh00/d;", "e", "Z", emptyList()))
        assertTrue(matchesKimiAsrDebugPanel("Lwv/m2;", "a", "Z", emptyList()))
        assertTrue(matchesKimiAsrDebugPanel("Lvv/v1;", "a", "Z", emptyList()))
    }

    @Test
    fun `in-app settings entry anchors are the verified Compose seams`() {
        // Kimi's in-app UI is Compose inside a single activity, driven by her own
        // navigator: the hub's row-click handler constructor is the add signal
        // (hub rows 0..9, drawer rows 10+) and the navigator's destination
        // operations the remove signal.
        val fpSource = sourceFile("patches/src/main/kotlin/app/template/patches/kimi/Fingerprints.kt").readText()
        assertTrue(fpSource.contains("Lp50/u1;") && fpSource.contains("Lp50/t1;"))
        assertTrue(fpSource.contains("Lt50/b;") && fpSource.contains("Lka/c0;"))
        assertTrue(fpSource.contains("Lka/o;") && fpSource.contains("Lkao;"))
        assertTrue(fpSource.contains("Lka/b0;") && fpSource.contains("Lka/l;"))
        assertFingerprint(kimiMainActivityOnCreate, "Lcom/moonshot/kimichat/MainActivity;", "onCreate", "V")
    }

    @Test
    fun `google sign-in instrumentation keeps non-Google requests stock and uses the request client id`() {
        val patch = sourceFile(
            "patches/src/main/kotlin/app/template/patches/kimi/GoogleSignInPatch.kt",
        ).readText()
        assertTrue(patch.contains("KimiHooks;->handleGoogleSignIn"))
        assertTrue(patch.contains("move-result v0"))
        // if-eqz: value 0 (not handled) jumps to stock; handled (true) returns before it.
        assertTrue(patch.contains("if-eqz v0, :kimi_stock_credential"))
        assertFalse(patch.contains("if-nez v0, :kimi_stock_credential"))
        assertTrue(patch.contains("return-void"))
        val handledReturn = patch.indexOf("if-eqz v0, :kimi_stock_credential")
        val returnVoid = patch.indexOf("return-void", handledReturn)
        val stockLabel = patch.indexOf(":kimi_stock_credential\n", returnVoid + 1)
        assertTrue(handledReturn >= 0 && returnVoid > handledReturn)
        assertTrue(stockLabel > returnVoid)
        assertFalse(patch.contains("startNativeSignIn"))
    }

    @Test
    fun `kimi sign-in activity resolves the patched microg vendor and request client id`() {
        val activity = sourceFile(
            "extensions/extension/src/main/java/app/template/extension/phaseai/kimi/KimiGoogleSignInActivity.java",
        ).readText()
        assertTrue(activity.contains("GmsCoreSupportPatch.getGmsCorePackageName()"))
        assertTrue(activity.contains("KimiHooks.readPendingClientId()"))
        assertFalse(activity.contains("app.revanced.android.gms"))
        assertFalse(activity.contains("app.morphe.android.gms"))
        assertFalse(activity.contains("626581754197-"))
        val sharedVendor = sourceFile(
            "patches/src/main/kotlin/app/template/patches/shared/gms/GmsCoreSupportPatch.kt",
        ).readText()
        assertTrue(sharedVendor.contains("const val DEFAULT_GMS_CORE_VENDOR = \"app.morphe.android.gms\""))
    }

    @Test
    fun `google sign-in anchors reject mismatched credential layouts`() {
        val newParams = listOf("Landroid/content/Context;", "Lh6/p;",
            "Landroid/os/CancellationSignal;", "Ljava/util/concurrent/Executor;", "Lh6/i;")
        val oldParams = listOf("Landroid/content/Context;", "Lh6/q;",
            "Landroid/os/CancellationSignal;", "Ljava/util/concurrent/Executor;", "Lh6/j;")
        assertTrue(matchesKimiFrameworkCredentialGet("Lh6/m;", "onGetCredential", "V", newParams))
        assertFalse(matchesKimiFrameworkCredentialGet("Lh6/n;", "onGetCredential", "V", newParams))
        assertFalse(matchesKimiFrameworkCredentialGet("Lh6/m;", "onGetCredential", "Z", newParams))
        assertTrue(matchesKimiPlayServicesCredentialGet(
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onGetCredential", "V", oldParams,
        ))
        assertFalse(matchesKimiPlayServicesCredentialGet(
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onClearCredential", "V", oldParams,
        ))
        assertFalse(matchesKimiPlayServicesCredentialGet(
            "Lsome/Other;", "onGetCredential", "V", oldParams,
        ))
    }

    @Test
    fun `google sign-in anchors target the h6 credential types across releases`() {
        assertTrue(matchesKimiFrameworkCredentialGet(
            "Lh6/m;", "onGetCredential", "V",
            listOf("Landroid/content/Context;", "Lh6/p;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lh6/i;"),
        ))
        assertTrue(matchesKimiFrameworkCredentialGet(
            "Lh6/n;", "onGetCredential", "V",
            listOf("Landroid/content/Context;", "Lh6/q;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lh6/j;"),
        ))
        assertTrue(matchesKimiPlayServicesCredentialGet(
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onGetCredential", "V",
            listOf("Landroid/content/Context;", "Lh6/p;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lh6/i;"),
        ))
        assertTrue(matchesKimiPlayServicesCredentialGet(
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onGetCredential", "V",
            listOf("Landroid/content/Context;", "Lh6/q;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lh6/j;"),
        ))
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
