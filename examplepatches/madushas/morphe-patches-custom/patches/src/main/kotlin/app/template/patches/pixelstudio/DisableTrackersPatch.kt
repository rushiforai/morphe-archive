package app.template.patches.pixelstudio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.iface.Method
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.enablePhaseAiStatus

private const val LIFEBOAT =
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"

/** Completes Clearcut uploads locally and disables the Primes lifeboat process. */

@Suppress("unused")
val pixelStudioDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Returns an already-completed future from Primes' Clearcut snapshot " +
        "transmitter, drops the Apps Framework ClientLoggingBackend Clearcut log call, and " +
        "disables LifeboatReceiver, preventing those metrics uploads and the separate " +
        "primes_lifeboat process; switchable from Morphe settings at runtime. AiCore, accounts " +
        "and model-delivery services are preserved.",
    default = true,
) {
    compatibleWith(PIXEL_STUDIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/pixelstudio/PixelStudioSettingsStatus;", "telemetry")
        // The transmitter returns qnn (ListenableFuture): when the settings gate is on, hand
        // back the app's own completed future via kig.bP (same helper the unguarded patch
        // used) without touching Clearcut; otherwise run the original body.
        clearcutUpload.method.returnCompletedFuture(completedFutureFactory.method)
        directClearcutLog.method.conditionalReturnVoid(
            "Lapp/template/extension/phaseai/pixelstudio/PixelStudioHooks;",
            "telemetryDisabled",
        )
        document("AndroidManifest.xml").use(::applyPixelTelemetry)
    }
}

internal fun MutableMethod.returnCompletedFuture(factory: Method) {
    // The gate result and the empty list go into registers proven free by liveness analysis;
    // the factory call uses the range form because free registers can exceed 15. If liveness
    // cannot prove two free registers, fail the patch at patch time rather than silently
    // replacing the method with an ungated body (which would ignore the runtime switch).
    val registers = runCatching { getFreeRegisterProvider(0, 2) }.getOrElse {
        throw PatchException("Disable trackers: could not allocate free registers for Clearcut runtime gate")
    }
    val gate = "v${registers.getFreeRegister()}"
    val future = "v${registers.getFreeRegister()}"
    addInstructions(
        0,
        """
        invoke-static {}, Lapp/template/extension/phaseai/pixelstudio/PixelStudioHooks;->telemetryDisabled()Z
        move-result $gate
        if-eqz $gate, :morphe_original
        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
        move-result-object $future
        invoke-static/range {$future .. $future}, ${factory.definingClass}->${factory.name}(Ljava/lang/Iterable;)${factory.returnType}
        move-result-object $future
        return-object $future
        :morphe_original
        """.trimIndent(),
    )
}

internal fun applyPixelTelemetry(document: Document) {
    val receivers = document.getElementsByTagName("receiver")
    val matches = (0 until receivers.length)
        .map { receivers.item(it) as? Element }
        .filterNotNull()
        .filter { it.getAttribute("android:name") == LIFEBOAT }
    if (matches.size != 1) {
        throw PatchException("Disable trackers: expected one Primes LifeboatReceiver")
    }
    matches.single().setAttribute("android:enabled", "false")
    matches.single().setAttribute("android:exported", "false")
}
