package app.morphe.patches.music.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private val BLOCKED_QUIC_HINT_HOSTS = setOf(
    "www.googleadservices.com",
    "googleads.g.doubleclick.net",
    "csi.gstatic.com",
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
    description = "Removes ad and telemetry domains (googleadservices.com, doubleclick.net, csi.gstatic.com) " +
        "from Cronet QUIC preconnect hints, disables background NetworkQualityEstimator RTT polling, " +
        "and adds a PatchLab toggle to disable QUIC on congested or UDP-throttled networks without affecting HTTP/2.",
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
    }
}
