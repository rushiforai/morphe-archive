package app.morphe.patches.music.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private val BLOCKED_QUIC_HINT_HOSTS = setOf(
    "www.googleadservices.com",
    "googleads.g.doubleclick.net",
    "csi.gstatic.com",
    "pagead2.googlesyndication.com",
    "adservice.google.com",
    "app-measurement.com",
    "www.google-analytics.com",
)

internal object MusicCronetTelemetryListenerFingerprint : Fingerprint(
    returnType = "Lorg/chromium/net/CronetEngine;",
    strings = listOf("Could not create CronetEngine"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/net/CronetEngine;",
            name = "addRequestFinishedListener",
        ),
    ),
)

internal object MusicCronetSecondaryBuilderTelemetryFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("Failed to construct CronetEngine with "),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/net/CronetEngine;",
            name = "addRequestFinishedListener",
        ),
    ),
)

internal object MusicCronetWrapperTelemetryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lorg/chromium/net/CronetEngine;",
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/net/CronetEngine;",
            name = "addRequestFinishedListener",
        ),
    ),
)

internal object CronetBuilderConfigFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf(
        "cronet_metadata_cache",
        "www.googleadservices.com",
        "googleads.g.doubleclick.net",
    ),
    filters = listOf(
        methodCall(definingClass = "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;", name = "enableQuic"),
        methodCall(definingClass = "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;", name = "enableNetworkQualityEstimator"),
        methodCall(definingClass = "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;", name = "addQuicHint"),
    ),
)

@Suppress("unused")
val optimizeNetworkAndQuicPatch = patch(
    name = "Optimize network and QUIC",
    description = "Removes ad and telemetry domains (googleadservices.com, doubleclick.net, csi.gstatic.com, " +
        "googlesyndication.com) from Cronet QUIC preconnect hints, disables background NetworkQualityEstimator RTT " +
        "polling, skips per-request Cronet RequestFinishedInfo telemetry listeners, and adds a PatchLab toggle to " +
        "disable QUIC on congested or UDP-throttled networks without affecting HTTP/2.",
    default = true,
) {
    category("Network")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        val method = CronetBuilderConfigFingerprint.method

        // 1. Replace hardcoded ad/telemetry QUIC hint domains with youtubei.googleapis.com (deduplicated by Cronet).
        val replacementHost = ImmutableStringReference("youtubei.googleapis.com")
        method.instructions.toList().forEachIndexed { index, insn ->
            if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                val str = ((insn as ReferenceInstruction).reference as? StringReference)?.string
                if (str in BLOCKED_QUIC_HINT_HOSTS) {
                    method.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            (insn as OneRegisterInstruction).registerA,
                            replacementHost,
                        ),
                    )
                }
            }
        }

        // 2. Hook enableNetworkQualityEstimator(Z) and enableQuic(Z) in reverse index order.
        val nqeIdx = method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.let {
                    it.definingClass == "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;" &&
                        it.name == "enableNetworkQualityEstimator"
                } == true
        }
        val quicIdx = method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.let {
                    it.definingClass == "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;" &&
                        it.name == "enableQuic"
                } == true
        }

        val hooks = listOf(
            nqeIdx to "effectiveNetworkQualityEstimator",
            quicIdx to "effectiveEnableQuic",
        ).sortedByDescending { it.first }

        for ((idx, helperName) in hooks) {
            val insn = method.instructions[idx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected Cronet builder call at $idx in ${method.definingClass}->${method.name}")
            val boolReg = insn.registerD
            // Preserve `const/4 v5, 0x1` after enableQuic so subsequent enableHttp2(v5) keeps HTTP/2 enabled.
            if (helperName == "effectiveEnableQuic") {
                val afterCallIdx = if (idx + 1 < method.instructions.size &&
                    method.instructions[idx + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                ) {
                    idx + 2
                } else {
                    idx + 1
                }
                method.addInstructions(afterCallIdx, "const/4 v$boolReg, 0x1")
            }
            method.addInstructions(
                idx,
                """
                    invoke-static/range { v$boolReg .. v$boolReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->$helperName(Z)Z
                    move-result v$boolReg
                """.trimIndent(),
            )
        }

        // 3. Skip per-request Cronet RequestFinishedInfo telemetry listeners when Network/QUIC optimization is enabled.
        listOf(
            MusicCronetTelemetryListenerFingerprint,
            MusicCronetSecondaryBuilderTelemetryFingerprint,
            MusicCronetWrapperTelemetryFingerprint,
        ).forEach { fp ->
            val m = fp.methodOrNull ?: return@forEach
            val cls = fp.classDef
            val insns = m.instructions.toList()
            val listenerSites = insns.indices.filter { idx ->
                val insn = insns[idx]
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn.getReference<MethodReference>()?.let {
                        it.definingClass == "Lorg/chromium/net/CronetEngine;" &&
                            it.name == "addRequestFinishedListener"
                    } == true
            }
            if (listenerSites.isNotEmpty()) {
                val firstRef = insns[listenerSites.first()].getReference<MethodReference>()!!
                val listenerParamType = firstRef.parameterTypes.first().toString()
                val helperName = "patchlab_musicMaybeAddRequestFinishedListener"
                if (cls.methods.none { it.name == helperName }) {
                    cls.methods.add(
                        ImmutableMethod(
                            cls.type,
                            helperName,
                            listOf(
                                ImmutableMethodParameter("Lorg/chromium/net/CronetEngine;", null, null),
                                ImmutableMethodParameter(listenerParamType, null, null),
                            ),
                            "V",
                            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                            null,
                            null,
                            MutableMethodImplementation(4),
                        ).toMutable().apply {
                            addInstructionsWithLabels(
                                0,
                                """
                                    invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isOptNetworkQuic()Z
                                    move-result v0
                                    if-eqz v0, :allow_listener
                                    return-void
                                    :allow_listener
                                    invoke-virtual { p0, p1 }, Lorg/chromium/net/CronetEngine;->addRequestFinishedListener($listenerParamType)V
                                    return-void
                                """.trimIndent(),
                            )
                        },
                    )
                }
                for (idx in listenerSites.asReversed()) {
                    when (val insn = insns[idx]) {
                        is FiveRegisterInstruction -> m.replaceInstruction(
                            idx,
                            "invoke-static { v${insn.registerC}, v${insn.registerD} }, ${cls.type}->$helperName(Lorg/chromium/net/CronetEngine;$listenerParamType)V",
                        )
                        is RegisterRangeInstruction -> {
                            val s = insn.startRegister
                            m.replaceInstruction(
                                idx,
                                "invoke-static/range { v$s .. v${s + 1} }, ${cls.type}->$helperName(Lorg/chromium/net/CronetEngine;$listenerParamType)V",
                            )
                        }
                    }
                }
            }
        }
    }
}
