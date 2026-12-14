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
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PERF_ENGINE_DESCRIPTOR = "Lapp/patchlab/youtube/perf/PerformanceEngine;"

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

internal object CronetTelemetryListenerFingerprint : Fingerprint(
    returnType = "Lorg/chromium/net/CronetEngine;",
    strings = listOf("Could not create CronetEngine"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/net/CronetEngine;",
            name = "addRequestFinishedListener",
        ),
    ),
)

internal object YouTubePrimesNativeCrashSidecarFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;",
    returnType = "V",
    strings = listOf("Primes-nativecrash-sidecar"),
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
        "PatchLab performance profile (Balanced default) and trims PatchLab runtime caches on Android onTrimMemory events.",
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
    description = "Adjusts Cronet network thread priority based on the active PatchLab performance profile " +
        "(Battery Saver / Balanced / Performance), skips Cronet per-request telemetry listeners, and skips " +
        "spawning the high-priority Primes native-crash sidecar thread at startup to reduce CPU wakeups.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerPerfPatchMarker()

        // Hook every ExperimentalCronetEngine$Builder.setThreadPriority(I) call so Battery Saver /
        // Balanced / Performance profiles actively tune Cronet's background thread priority.
        YouTubeCronetBuilderConfigFingerprint.method.let { method ->
            val insns = method.instructions.toList()
            val prioSites = insns.indices.filter { idx ->
                val insn = insns[idx]
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn.getReference<MethodReference>()?.let {
                        it.definingClass == "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;" &&
                            it.name == "setThreadPriority"
                    } == true
            }
            for (idx in prioSites.asReversed()) {
                val prioReg = when (val insn = insns[idx]) {
                    is FiveRegisterInstruction -> insn.registerD
                    is RegisterRangeInstruction -> insn.startRegister + 1
                    else -> continue
                }
                method.addInstructions(
                    idx,
                    """
                        invoke-static/range { v$prioReg .. v$prioReg }, $PERF_ENGINE_DESCRIPTOR->adjustCronetThreadPriority(I)I
                        move-result v$prioReg
                    """.trimIndent(),
                )
            }
        }

        // Skip Cronet's per-request RequestFinishedInfo telemetry listener when CPU & Battery opt is active.
        CronetTelemetryListenerFingerprint.methodOrNull?.let { method ->
            val insns = method.instructions.toList()
            val listenerSites = insns.indices.filter { idx ->
                val insn = insns[idx]
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn.getReference<MethodReference>()?.let {
                        it.definingClass == "Lorg/chromium/net/CronetEngine;" &&
                            it.name == "addRequestFinishedListener"
                    } == true
            }
            for (idx in listenerSites.asReversed()) {
                when (val insn = insns[idx]) {
                    is FiveRegisterInstruction -> {
                        method.replaceInstruction(
                            idx,
                            "invoke-static { v${insn.registerC}, v${insn.registerD} }, " +
                                "$PERF_ENGINE_DESCRIPTOR->maybeAddRequestFinishedListener(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                    is RegisterRangeInstruction -> {
                        val s = insn.startRegister
                        method.replaceInstruction(
                            idx,
                            "invoke-static/range { v$s .. v${s + 1} }, " +
                                "$PERF_ENGINE_DESCRIPTOR->maybeAddRequestFinishedListener(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                }
            }
        }

        // Skip spawning the high-priority Primes native-crash sidecar thread at startup when CPU/battery opt is enabled.
        YouTubePrimesNativeCrashSidecarFingerprint.methodOrNull?.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PERF_ENGINE_DESCRIPTOR->shouldSkipPrimesSidecar()Z
                    move-result v0
                    if-eqz v0, :patchlab_yt_primes_continue
                    return-void
                    :patchlab_yt_primes_continue
                    nop
                """.trimIndent(),
            )
        }
    }
}

@Suppress("unused")
val networkOptimizationPatch = patch(
    name = "Network optimization",
    description = "Adds configurable QUIC control on YouTube's CronetEngine, skips ad/telemetry QUIC preconnect " +
        "hints cleanly without passing empty hosts to Cronet, and monitors connectivity transitions.",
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

            // 1. Guard addQuicHint(String host, int port, int alternatePort) cleanly via
            //    PerformanceEngine.shouldAllowQuicHint(host) instead of mutating host strings to "".
            val addHintIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn.getReference<MethodReference>()?.let {
                        it.definingClass == "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;" &&
                            it.name == "addQuicHint"
                    } == true
            }
            if (addHintIdx >= 0) {
                val hintInsn = insns[addHintIdx]
                val hostReg = when (hintInsn) {
                    is FiveRegisterInstruction -> hintInsn.registerD
                    is RegisterRangeInstruction -> hintInsn.startRegister + 1
                    else -> -1
                }
                if (hostReg >= 0) {
                    // Use the builder's unused return value (addQuicHint is chained only as statement inside loop)
                    // and reuse v0 or find a scratch register: actually replace addQuicHint with a static wrapper!
                    val builderReg = when (hintInsn) {
                        is FiveRegisterInstruction -> hintInsn.registerC
                        is RegisterRangeInstruction -> hintInsn.startRegister
                        else -> -1
                    }
                    val portReg = when (hintInsn) {
                        is FiveRegisterInstruction -> hintInsn.registerE
                        is RegisterRangeInstruction -> hintInsn.startRegister + 2
                        else -> -1
                    }
                    val altPortReg = when (hintInsn) {
                        is FiveRegisterInstruction -> hintInsn.registerF
                        is RegisterRangeInstruction -> hintInsn.startRegister + 3
                        else -> -1
                    }
                    if (builderReg >= 0 && portReg >= 0 && altPortReg >= 0 &&
                        builderReg <= 15 && hostReg <= 15 && portReg <= 15 && altPortReg <= 15
                    ) {
                        val nextIsMoveResult = addHintIdx + 1 < insns.size &&
                            insns[addHintIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                        if (nextIsMoveResult) {
                            method.replaceInstruction(
                                addHintIdx,
                                "invoke-static { v$builderReg, v$hostReg, v$portReg, v$altPortReg }, $PERF_ENGINE_DESCRIPTOR->maybeAddQuicHintReturn(Ljava/lang/Object;Ljava/lang/String;II)Ljava/lang/Object;",
                            )
                        } else {
                            method.replaceInstruction(
                                addHintIdx,
                                "invoke-static { v$builderReg, v$hostReg, v$portReg, v$altPortReg }, $PERF_ENGINE_DESCRIPTOR->maybeAddQuicHint(Ljava/lang/Object;Ljava/lang/String;II)V",
                            )
                        }
                    }
                }
            }

            // 2. Upgrade Cronet's HTTP_CACHE_DISK_NO_HTTP (2, 0L) into HTTP_CACHE_DISK (3, 8-32 MB)
            //    so thumbnails and static metadata reuse disk cache across sessions.
            val httpCacheIdx = method.instructions.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn.getReference<MethodReference>()?.let {
                        it.definingClass.endsWith("CronetEngine\$Builder;") &&
                            it.name == "enableHttpCache"
                    } == true
            }
            if (httpCacheIdx >= 0) {
                val curInsns = method.instructions.toList()
                val cacheInsn = curInsns[httpCacheIdx]
                val nextIsMoveResult = httpCacheIdx + 1 < curInsns.size &&
                    curInsns[httpCacheIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                val targetSig = if (nextIsMoveResult) {
                    "$PERF_ENGINE_DESCRIPTOR->maybeEnableHttpCacheReturn(Ljava/lang/Object;IJ)Ljava/lang/Object;"
                } else {
                    "$PERF_ENGINE_DESCRIPTOR->maybeEnableHttpCache(Ljava/lang/Object;IJ)V"
                }
                when (cacheInsn) {
                    is FiveRegisterInstruction -> {
                        method.replaceInstruction(
                            httpCacheIdx,
                            "invoke-static { v${cacheInsn.registerC}, v${cacheInsn.registerD}, v${cacheInsn.registerE}, v${cacheInsn.registerF} }, $targetSig",
                        )
                    }
                    is RegisterRangeInstruction -> {
                        val s = cacheInsn.startRegister
                        method.replaceInstruction(
                            httpCacheIdx,
                            "invoke-static/range { v$s .. v${s + 3} }, $targetSig",
                        )
                    }
                }
            }

            // 3. Route enableQuic(Z) argument through PerformanceEngine.shouldEnableQuic(Z)Z.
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

        // DefaultLoadControl$Builder.setBufferDurationsMs(min, max, playback, rebuffer) has 12 regs (p1..p4 <= v15),
        // and using move/from16 keeps it safe even if local register count grows in future versions.
        LoadControlBufferDurationsFingerprint.method.requireLocalRegisters(2)
        LoadControlBufferDurationsFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PERF_ENGINE_DESCRIPTOR->adjustMinBufferMs(I)I
                move-result p1
                move/from16 v0, p2
                move/from16 v1, p1
                invoke-static { v0, v1 }, $PERF_ENGINE_DESCRIPTOR->adjustMaxBufferMs(II)I
                move-result p2
                move/from16 v0, p3
                invoke-static { v0, v1 }, $PERF_ENGINE_DESCRIPTOR->adjustPlaybackBufferMs(II)I
                move-result p3
                move/from16 v0, p4
                invoke-static { v0, v1 }, $PERF_ENGINE_DESCRIPTOR->adjustRebufferMs(II)I
                move-result p4
            """.trimIndent(),
        )
    }
}