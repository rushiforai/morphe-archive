package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.fileWorkspace
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val VMRUNNER_INVOKE =
    "Lcom/pairip/VMRunner;->invoke(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;"
private const val PAIRIP_RESTORER =
    "Lio/github/slyakotdev/extension/weathernetwork/PairipRestorer;"

/** The virtualized app/SDK methods in 7.18.1.11215 (PairIP's VMRunner wrappers). */
private val VIRTUALIZED_TYPES = listOf(
    "Landroidx/appcompat/app/AppCompatDelegateImpl\$p\$a;",
    "Lcom/pelmorex/abl/activitydetection/ActivityRecognitionBroadcastReceiver;",
    "Lcom/pelmorex/abl/workers/HeartbeatWorker;",
    "Lcom/pelmorex/android/features/notification/manager/OnGoingNotificationUpdateWorker;",
    "Ldagger/android/DaggerBroadcastReceiver;",
    "Landroidx/media3/exoplayer/StreamVolumeManager\$VolumeChangeReceiver;",
    "Landroidx/work/impl/workers/CombineContinuationsWorker;",
    "Lcom/google/ads/interactivemedia/v3/internal/zzix;",
    "Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;",
    "Lcom/google/android/gms/internal/ads/zzayj;",
    "Lcom/google/android/gms/internal/ads/zzbas;",
    "Lcom/google/android/gms/internal/ads/zzed;",
    "Lcom/google/android/gms/internal/pal/zzea;",
    "Lcom/microsoft/clarity/workers/BaseWorker;",
    "Lcom/pelmorex/abl/locationproviders/LocationUpdatesBroadcastReceiver;",
    "Lcom/pelmorex/abl/workers/SavedLocationWorker;",
    "Lcom/pelmorex/abl/workers/UploadWorker;",
    "Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker\$broadcastReceiver\$1;",
    "Lcom/google/android/gms/ads/internal/util/zzcf;",
    "Lcom/google/android/gms/ads/internal/util/zzp;",
)

internal val weatherNetworkExtension = patch(
    description = "Runtime helpers for The Weather Network.",
) {
    extendWith("extensions/extension.mpe")
}

/**
 * Internal patch: removes PairIP protection from 7.18.1.11215 and 8.0.0.12544.
 *
 * 7.18 (native): PairIP wraps the APK in its own Application/provider, encrypts
 * the first 0xc7b0 bytes of .text in three native libraries, strips their GOT
 * relocations, hides static String constants in VM-only holder classes, and
 * virtualizes 20 app/SDK methods. This patch decrypts and relocates the three
 * native libraries, swaps libpairipcore.so for a no-op stub, restores the
 * hidden strings at startup through PairipRestorer, and replaces each
 * virtualized method with its equivalent (or a harmless minimal return for
 * the ads/telemetry receivers and workers).
 *
 * 8.0 (React Native): PairIP again wraps Application/provider and startup,
 * runs DT_INIT VM programs that decrypt small `.data` blocks in
 * libreactnative.so and libhermesvm.so, loads a hidden dex whose reflection
 * trampolines replace 10 framework methods, and virtualizes 20 more methods
 * through VMRunner. This patch swaps libpairipcore.so for the same stub,
 * applies the recovered `.data` plaintext patches, restores the 1,464 hidden
 * strings through PairipRestorerV8, and inlines the trampoline and
 * virtualized method bodies (see PairIp8Strip.kt).
 */
@Suppress("unused")
internal val pairIpStripPatch = patch(
    description = "Removes PairIP packaging protection so the re-signed app can start.",
) {
    dependsOn(weatherNetworkExtension)

    execute {
        if (mutableClassDefByOrNull("Lcom/pelmorex/gap/MainApplication;") != null) {
            applyPairIp8Strip()
            return@execute
        }

        // 1. Remove PairIP's manifest hook points. TwnApplication is the real
        //    app class (com.pairip.application.Application only extends it to run
        //    SignatureCheck and VMRunner setup).
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            check(application.attribute("android:name") == "com.pairip.application.Application") {
                "Unexpected application class: ${application.attribute("android:name")}"
            }
            application.setAttribute(
                "android:name",
                "com.pelmorex.weathereyeandroid.unified.TwnApplication",
            )
            manifest.elements("activity")
                .filter { it.attribute("android:name") == "com.pairip.licensecheck.LicenseActivity" }
                .toList()
                .forEach { it.remove() }
            manifest.elements("provider")
                .filter {
                    it.attribute("android:name") == "com.pairip.licensecheck.LicenseContentProvider"
                }
                .toList()
                .forEach { it.remove() }
        }

        // 2. Replace libpairipcore.so with the no-op stub (it still exports the
        //    ExecuteProgram symbol the three libraries import).
        val stub = PairipNativeLibraryPatcher.pairipcoreStub()
        resourceFile("lib/arm64-v8a/libpairipcore.so").writeBytes(stub)

        // 3. Decrypt/relocate the three PairIP-protected native libraries.
        val workspace = fileWorkspace
        for (spec in PairipNativeLibraryPatcher.libraries) {
            val library = resourceFile("lib/arm64-v8a/${spec.fileName}")
            PairipNativeLibraryPatcher.patch(library, spec, workspace)
        }

        // 4. Neutralise the PairIP Java entry points.
        mutableClassDefBy("Lcom/pairip/VMRunner;").apply {
            methods.single { it.name == "<clinit>" }.returnEarly()
            methods.single { it.name == "invoke" }.returnEarly(null as Void?)
        }
        mutableClassDefBy("Lcom/pairip/licensecheck/LicenseClient;")
            .methods.single { it.name == "initializeLicenseCheck" }
            .returnEarly()
        mutableClassDefByOrNull("Lcom/pairip/application/Application;")?.let { application ->
            // Usually unused after the manifest points at TwnApplication; make the
            // override harmless in case anything still loads it.
            application.virtualMethods
                .filter { it.name == "attachBaseContext" }
                .forEach { it.returnEarly() }
        }

        // StartupLauncher.launch previously invoked the PairIP VM startup program
        // (which filled the hidden static strings). Run our restorer there instead.
        val launch = mutableClassDefBy("Lcom/pairip/StartupLauncher;")
            .methods.single { it.name == "launch" }
        val invokeIndex = launch.implementation!!.instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == VMRUNNER_INVOKE
        }
        check(invokeIndex >= 0) { "Could not find VMRunner.invoke in StartupLauncher.launch" }
        launch.replaceInstruction(
            invokeIndex,
            "invoke-static {}, $PAIRIP_RESTORER->restore()V",
        )

        // 5. Replace each virtualized method. Most are ads/telemetry receivers or
        //    workers; app-critical wrappers call the same helpers their original
        //    bodies used (visible as synthetic accessors in the unvirtualized bytecode).
        for (type in VIRTUALIZED_TYPES) {
            val classDef = mutableClassDefByOrNull(type)
                ?: error("Could not locate virtualized class $type")
            val virtualized = classDef.methods.filter { method ->
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference?.toString() == VMRUNNER_INVOKE
                } == true
            }
            check(virtualized.size == 1) {
                "Expected one virtualized method in $type, found ${virtualized.size}"
            }
            virtualized.single().restoreVirtualizedMethod(type)
        }
    }
}

private fun MutableMethod.restoreVirtualizedMethod(type: String) {
    val successResult = """
        invoke-static {}, Landroidx/work/p${'$'}a;->c()Landroidx/work/p${'$'}a;
        move-result-object v0
        return-object v0
    """.trimIndent()

    val body = when (type) {
        "Ldagger/android/DaggerBroadcastReceiver;" -> """
            invoke-static {p0, p1}, Ln10/a;->c(Landroid/content/BroadcastReceiver;Landroid/content/Context;)V
            return-void
        """

        "Landroidx/appcompat/app/AppCompatDelegateImpl${'$'}p${'$'}a;" -> """
            iget-object v0, p0, Landroidx/appcompat/app/AppCompatDelegateImpl${'$'}p${'$'}a;->a:Landroidx/appcompat/app/AppCompatDelegateImpl${'$'}p;
            invoke-static {v0}, Landroidx/appcompat/app/AppCompatDelegateImpl${'$'}p${'$'}a;->d${'$'}001(Landroidx/appcompat/app/AppCompatDelegateImpl${'$'}p;)V
            return-void
        """

        "Lcom/pelmorex/abl/activitydetection/ActivityRecognitionBroadcastReceiver;" -> """
            sget-object v0, Lcom/pelmorex/abl/activitydetection/b;->a:Lcom/pelmorex/abl/activitydetection/b;
            invoke-virtual {v0, p1, p2}, Lcom/pelmorex/abl/activitydetection/b;->c(Landroid/content/Context;Landroid/content/Intent;)V
            return-void
        """

        "Lcom/pelmorex/abl/locationproviders/LocationUpdatesBroadcastReceiver;" -> """
            sget-object v0, Lcom/pelmorex/abl/locationproviders/b;->a:Lcom/pelmorex/abl/locationproviders/b;
            invoke-virtual {v0, p1, p2}, Lcom/pelmorex/abl/locationproviders/b;->e(Landroid/content/Context;Landroid/content/Intent;)V
            return-void
        """

        "Landroidx/media3/exoplayer/StreamVolumeManager${'$'}VolumeChangeReceiver;" -> """
            iget-object v0, p0, Landroidx/media3/exoplayer/StreamVolumeManager${'$'}VolumeChangeReceiver;->this${'$'}0:Landroidx/media3/exoplayer/StreamVolumeManager;
            invoke-static {v0}, Landroidx/media3/exoplayer/StreamVolumeManager;->access${'$'}100(Landroidx/media3/exoplayer/StreamVolumeManager;)Landroid/os/Handler;
            move-result-object v0
            iget-object v1, p0, Landroidx/media3/exoplayer/StreamVolumeManager${'$'}VolumeChangeReceiver;->this${'$'}0:Landroidx/media3/exoplayer/StreamVolumeManager;
            new-instance v2, Landroidx/media3/exoplayer/s2;
            invoke-direct {v2, v1}, Landroidx/media3/exoplayer/s2;-><init>(Landroidx/media3/exoplayer/StreamVolumeManager;)V
            invoke-virtual {v0, v2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
            return-void
        """

        "Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker${'$'}broadcastReceiver${'$'}1;" -> """
            iget-object v0, p0, Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker${'$'}broadcastReceiver${'$'}1;->a:Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker;
            invoke-virtual {v0, p2}, Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker;->k(Landroid/content/Intent;)V
            return-void
        """

        "Landroidx/work/impl/workers/CombineContinuationsWorker;" -> """
            invoke-virtual {p0}, Landroidx/work/p;->getInputData()Landroidx/work/g;
            move-result-object v0
            invoke-static {v0}, Landroidx/work/p${'$'}a;->d(Landroidx/work/g;)Landroidx/work/p${'$'}a;
            move-result-object v0
            return-object v0
        """

        "Lcom/pelmorex/abl/workers/HeartbeatWorker;" -> """
            iget-object v0, p0, Lcom/pelmorex/abl/workers/HeartbeatWorker;->heartbeatUploadService:Lml/u;
            invoke-virtual {p0}, Landroidx/work/p;->getApplicationContext()Landroid/content/Context;
            move-result-object v1
            invoke-virtual {v0, v1}, Lml/u;->c(Landroid/content/Context;)V
            $successResult
        """

        "Lcom/pelmorex/abl/workers/SavedLocationWorker;" -> """
            iget-object v0, p0, Lcom/pelmorex/abl/workers/SavedLocationWorker;->savedLocUploadService:Lml/z;
            invoke-virtual {p0}, Landroidx/work/p;->getApplicationContext()Landroid/content/Context;
            move-result-object v1
            invoke-virtual {v0, v1}, Lml/z;->c(Landroid/content/Context;)V
            $successResult
        """

        "Lcom/pelmorex/abl/workers/UploadWorker;" -> """
            iget-object v0, p0, Lcom/pelmorex/abl/workers/UploadWorker;->breadcrumbUploadService:Lml/b;
            invoke-virtual {p0}, Landroidx/work/p;->getApplicationContext()Landroid/content/Context;
            move-result-object v1
            invoke-interface {v0, v1}, Lml/b;->a(Landroid/content/Context;)V
            $successResult
        """

        "Lcom/pelmorex/android/features/notification/manager/OnGoingNotificationUpdateWorker;" -> """
            sget-object v0, Lbo/c0;->a:Lbo/c0;
            invoke-virtual {v0, p0}, Lbo/c0;->b(Landroidx/work/Worker;)V
            invoke-virtual {p0}, Lcom/pelmorex/android/features/notification/manager/OnGoingNotificationUpdateWorker;->c()Los/c;
            move-result-object v0
            invoke-virtual {v0}, Los/c;->i()V
            $successResult
        """

        "Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;",
        "Lcom/microsoft/clarity/workers/BaseWorker;",
        -> successResult

        else -> "return-void"
    }
    replaceInstructions(0, body.trimIndent())
}
