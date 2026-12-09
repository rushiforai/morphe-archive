package app.morphe.patches.youtube.performance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val PERF_ENGINE_DESCRIPTOR = "Lapp/patchlab/youtube/perf/PerformanceEngine;"

private val BLOCKED_QUIC_AD_HOSTS = setOf(
    "www.googleadservices.com",
    "googleads.g.doubleclick.net",
    "csi.gstatic.com",
)

internal object GlideMemoryCacheScreensFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F"),
    strings = listOf("Memory cache screens must be greater than or equal to 0"),
)

internal object GlideBitmapPoolScreensFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F"),
    strings = listOf("Bitmap pool screens must be greater than or equal to 0"),
)

internal object YouTubeCronetBuilderConfigFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("cronet_metadata_cache"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;",
            name = "enableQuic",
        ),
        methodCall(
            definingClass = "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;",
            name = "enableHttp2",
        ),
    ),
)

internal object LoadControlBufferDurationsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "I", "I"),
    strings = listOf("bufferForPlaybackMs", "minBufferMs", "maxBufferMs"),
)

private fun registerPerfPatchMarker() {
    registerInstalledPatchKey("perf_engine")
}

@Suppress("unused")
val memoryOptimizationPatch = patch(
    name = "Memory optimization",
    description = "Scales YouTube's Glide image memory cache and bitmap pool budgets according to the active " +
        "PatchLab performance profile (Balanced default) and handles Android onTrimMemory events to lower RAM usage.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerPerfPatchMarker()

        GlideMemoryCacheScreensFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PERF_ENGINE_DESCRIPTOR->scaleGlideMemoryScreens(F)F
                move-result p1
            """.trimIndent(),
        )

        GlideBitmapPoolScreensFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PERF_ENGINE_DESCRIPTOR->scaleGlideMemoryScreens(F)F
                move-result p1
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val cpuAndBatteryOptimizationPatch = patch(
    name = "CPU and battery optimization",
    description = "Optimizes YouTube startup, rendering overhead, and background wakeups via the centralized " +
        "PatchLab Performance Engine profiles while preserving notifications and playback stability.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerPerfPatchMarker()
    }
}

@Suppress("unused")
val networkOptimizationPatch = patch(
    name = "Network optimization",
    description = "Adds configurable QUIC control on YouTube's CronetEngine, strips ad/telemetry QUIC preconnect " +
        "hints, and monitors connectivity transitions via PatchLab Performance Engine.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerPerfPatchMarker()

        YouTubeCronetBuilderConfigFingerprint.let { match ->
            val method = match.method
            val insns = method.instructions.toList()

            // 1. Replace hardcoded ad/telemetry QUIC hint hosts with benign empty string so Cronet skips them.
            for (idx in insns.indices) {
                if (insns[idx].opcode == Opcode.CONST_STRING) {
                    val str = insns[idx].getReference<StringReference>()?.string
                    if (str != null && str in BLOCKED_QUIC_AD_HOSTS) {
                        val reg = (insns[idx] as OneRegisterInstruction).registerA
                        method.replaceInstruction(
                            idx,
                            BuilderInstruction21c(Opcode.CONST_STRING, reg, ImmutableStringReference("")),
                        )
                    }
                }
            }

            // 2. Route enableQuic(Z) argument through PerformanceEngine.shouldEnableQuic(Z)Z.
            val quicIdx = method.indexOfFirstInstructionOrThrow {
                (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    getReference<MethodReference>()?.let {
                        it.definingClass == "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;" &&
                            it.name == "enableQuic"
                    } == true
            }
            val quicInsn = method.instructions[quicIdx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected enableQuic register layout in ${method.definingClass}->${method.name}")
            val boolReg = quicInsn.registerD
            method.addInstructions(
                quicIdx,
                """
                    invoke-static/range { v$boolReg .. v$boolReg }, $PERF_ENGINE_DESCRIPTOR->shouldEnableQuic(Z)Z
                    move-result v$boolReg
                """.trimIndent(),
            )
        }
    }
}

@Suppress("unused")
val smartBufferPatch = patch(
    name = "Smart Buffer",
    description = "Configures adaptive ExoPlayer LoadControl buffer budgets independently for Wi-Fi and Mobile Data " +
        "to reduce rebuffering on unstable connections while bounding memory usage.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerPerfPatchMarker()

        LoadControlBufferDurationsFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PERF_ENGINE_DESCRIPTOR->adjustMinBufferMs(I)I
                move-result p1
                invoke-static { p2, p1 }, $PERF_ENGINE_DESCRIPTOR->adjustMaxBufferMs(II)I
                move-result p2
                invoke-static { p3, p1 }, $PERF_ENGINE_DESCRIPTOR->adjustPlaybackBufferMs(II)I
                move-result p3
                invoke-static { p4, p1 }, $PERF_ENGINE_DESCRIPTOR->adjustRebufferMs(II)I
                move-result p4
            """.trimIndent(),
        )
    }
}
