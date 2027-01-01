package io.github.slyakotdev.patches.tunein.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val TUNEIN_PAIRIP8_RESTORER =
    "Lio/github/slyakotdev/extension/tunein/PairipRestorerV8;"
private const val TUNEIN_BOOTSTRAP =
    "Lio/github/slyakotdev/extension/tunein/TuneInBootstrap;"

private const val VMRUNNER_INVOKE =
    "Lcom/pairip/VMRunner;->invoke(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;"

private fun replaceVirtualizedBody(
    className: String,
    methodName: String,
    parameterTypes: List<String>,
    returnType: String,
    body: String,
) {
    val classDef = mutableClassDefBy(className)
    val candidates = classDef.methods.filter { method ->
        method.name == methodName &&
            method.parameterTypes.map { it.toString() } == parameterTypes &&
            method.returnType == returnType
    }
    check(candidates.size == 1) {
        "Expected one $className.$methodName$parameterTypes$returnType, found ${candidates.size}"
    }
    val method = candidates.single()
    val instructionCount = method.implementation?.instructions?.count() ?: 0
    if (instructionCount > 0) {
        method.removeInstructions(0, instructionCount)
    }
    method.addInstructions(0, body)
}

internal val tuneInExtension = patch(
    description = "Runtime helpers for TuneIn Radio.",
) {
    extendWith("extensions/extension.mpe")
}

/**
 * Internal patch: removes PairIP's startup/license checks and restores the hidden
 * static String fields on TuneIn 43.0.1. On 40.0 (pre-PairIP) there is nothing to do.
 */
@Suppress("unused")
internal val pairIpStripPatch = patch(
    description = "Removes PairIP startup and license checks so a re-signed TuneIn 43.0.1 can start.",
) {
    dependsOn(tuneInExtension)

    execute {
        if (mutableClassDefByOrNull("Lcom/pairip/StartupLauncher;") == null) {
            // 40.0 has no PairIP wrapper.
            return@execute
        }

        // Keep com.pairip.application.Application in the manifest: its
        // attachBaseContext calls VMRunner.setContext, which initializes
        // libpairipcore for the native libraries that import it (Bugsnag).
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            check(application.attribute("android:name") == "com.pairip.application.Application") {
                "Unexpected application class: ${application.attribute("android:name")}"
            }
            manifest.elements("activity")
                .filter { it.attribute("android:name") == "com.pairip.licensecheck.LicenseActivity" }
                .toList()
                .forEach { it.remove() }
            manifest.elements("provider")
                .filter { it.attribute("android:name") == "com.pairip.licensecheck.LicenseContentProvider" }
                .toList()
                .forEach { it.remove() }
        }

        // A re-signed APK fails the PairIP certificate/license checks.
        mutableClassDefBy("Lcom/pairip/SignatureCheck;").methods
            .filter { it.name == "verifyIntegrity" }
            .forEach { it.returnEarly() }
        mutableClassDefBy("Lcom/pairip/licensecheck/LicenseClient;").methods
            .filter { it.name == "checkLicense" || it.name == "initializeLicenseCheck" }
            .forEach { it.returnEarly() }

        // PairIP's VM no longer executes anything.
        mutableClassDefByOrNull("Lcom/pairip/VMRunner;")?.apply {
            methods.filter { it.name == "<clinit>" }.forEach { it.returnEarly() }
            methods.filter { it.name == "invoke" }.forEach { it.returnEarly(null as Void?) }
        }

        // The three Bugsnag native libraries are encrypted by PairIP and rely on
        // libpairipcore's ExecuteProgram to decrypt their .text at load time.
        // Bugsnag already handles missing native libraries (its exitinfo/apphang
        // libraries are absent), so replace these with invalid ELF stubs; the
        // load failures are caught by Bugsnag and the Java SDK continues.
        val bugsnagLibs = listOf(
            "libbugsnag-ndk.so",
            "libbugsnag-plugin-android-anr.so",
            "libbugsnag-root-detection.so",
        )
        val invalid = "not a shared library".toByteArray()
        for (abi in listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")) {
            for (lib in bugsnagLibs) {
                runCatching { resourceFile("lib/$abi/$lib").writeBytes(invalid) }
            }
        }

        // Restore the 1,495 PairIP-hidden strings in place of the startup VM.
        val launch = mutableClassDefBy("Lcom/pairip/StartupLauncher;")
            .methods.single { it.name == "launch" }
        val invokeIndex = launch.implementation!!.instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == VMRUNNER_INVOKE
        }
        check(invokeIndex >= 0) { "Could not find VMRunner.invoke in StartupLauncher.launch" }
        launch.replaceInstruction(
            invokeIndex,
            "invoke-static {}, $TUNEIN_PAIRIP8_RESTORER->restore()V",
        )

        // Rebuild TuneInApplication.onCreate() (the PairIP VM wrapper) around
        // the traced initialization, with super.onCreate() kept in smali.
        val onCreate = mutableClassDefBy("Ltunein/library/common/TuneInApplication;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        val instructionCount = onCreate.implementation?.instructions?.count() ?: 0
        if (instructionCount > 0) {
            onCreate.removeInstructions(0, instructionCount)
        }
        onCreate.addInstructions(
            0,
            """
                invoke-static {p0}, $TUNEIN_BOOTSTRAP->beforeSuper(Landroid/content/Context;)V
                invoke-super {p0}, Lc57;->onCreate()V
                invoke-static {p0}, $TUNEIN_BOOTSTRAP->afterSuper(Landroid/content/Context;)V
                return-void
            """.trimIndent(),
        )

        // Replace the remaining PairIP VMRunner wrappers. SDK receivers and
        // activities only need safe no-op/super implementations; the OneTrust
        // consent workers report success.
        val contextIntent = listOf("Landroid/content/Context;", "Landroid/content/Intent;")
        for (receiverClass in listOf(
            "Lcy;",
            "Lq72;",
            "Lref;",
            "Lcom/facebook/internal/d;",
            "Lcom/fyber/inneractive/sdk/bidder/f;",
            "Lcom/mapbox/common/movement/GoogleActivityRecognition${'$'}broadcast${'$'}1;",
        )) {
            replaceVirtualizedBody(receiverClass, "onReceive", contextIntent, "V", "return-void")
        }

        // The app's own AlarmReceiver fires the sleep timer and the alarm clock.
        replaceVirtualizedBody(
            "Ltunein/alarm/AlarmReceiver;",
            "onReceive",
            contextIntent,
            "V",
            """
                invoke-static {p1, p2}, Lio/github/slyakotdev/extension/tunein/AlarmReceiverHelper;->onReceive(Landroid/content/Context;Landroid/content/Intent;)V
                return-void
            """.trimIndent(),
        )

        replaceVirtualizedBody(
            "Lx37;",
            "doInBackground",
            listOf("[Ljava/lang/Object;"),
            "Ljava/lang/Object;",
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )

        val activityOnCreate = listOf(
            "Lcom/android/billingclient/api/ProxyBillingActivity;" to "Landroid/app/Activity;",
            "Lcom/applovin/adview/AppLovinFullscreenActivity;" to "Landroid/app/Activity;",
            "Lcom/fyber/inneractive/sdk/activities/InneractiveFullscreenAdActivity;" to
                "Lcom/fyber/inneractive/sdk/activities/InneractiveBaseActivity;",
            "Lcom/inmobi/ads/rendering/InMobiAdActivity;" to "Landroid/app/Activity;",
            "Lcom/mbridge/msdk/reward/player/MBRewardVideoActivity;" to
                "Lcom/mbridge/msdk/video/signal/activity/AbstractJSActivity;",
            "Ltunein/ui/activities/upsell/UpsellForwardActivity;" to "Landroid/app/Activity;",
            "Ltunein/ui/activities/upsell/UpsellWebViewActivity;" to
                "Ltunein/ui/activities/BaseViewModelActivity;",
        )
        for ((className, superClass) in activityOnCreate) {
            replaceVirtualizedBody(
                className,
                "onCreate",
                listOf("Landroid/os/Bundle;"),
                "V",
                """
                    invoke-super {p0, p1}, $superClass->onCreate(Landroid/os/Bundle;)V
                    return-void
                """.trimIndent(),
            )
        }

        val activityOnDestroy = listOf(
            "Lcom/inmobi/ads/rendering/InMobiAdActivity;" to "Landroid/app/Activity;",
            "Lcom/mbridge/msdk/reward/player/MBRewardVideoActivity;" to
                "Lcom/mbridge/msdk/video/signal/activity/AbstractJSActivity;",
        )
        for ((className, superClass) in activityOnDestroy) {
            replaceVirtualizedBody(
                className,
                "onDestroy",
                emptyList(),
                "V",
                """
                    invoke-super {p0}, $superClass->onDestroy()V
                    return-void
                """.trimIndent(),
            )
        }

        for (workerClass in listOf(
            "Lcom/onetrust/otpublishers/headless/Internal/Network/ConsentUploadWorker;",
            "Lcom/onetrust/otpublishers/headless/cmp/api/OTCMPConsentLoggingWorker;",
        )) {
            replaceVirtualizedBody(
                workerClass,
                "doWork",
                emptyList(),
                "Lnd6;",
                """
                    invoke-static {}, Lnd6;->b()Lmd6;
                    move-result-object v0
                    check-cast v0, Lnd6;
                    return-object v0
                """.trimIndent(),
            )
        }
    }
}
