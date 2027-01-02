package app.aapam.patches.sunnxt.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

internal const val LIVE_AD_HELPER = "Lapp/aapam/extension/sunnxt/SunNxtLiveAdHelper;"

private fun invokeStaticOne(reg: Int, ref: ImmutableMethodReference): BuilderInstruction =
    if (reg < 16) {
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, reg, 0, 0, 0, 0, ref)
    } else {
        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, reg, 1, ref)
    }

internal val liveAdHooksPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        VideoPlaybackOnResumeFingerprint.method.let { method ->
            method.addInstruction(
                0,
                invokeStaticOne(
                    method.p0Register,
                    ImmutableMethodReference(LIVE_AD_HELPER, "setActivity", listOf("Landroid/app/Activity;"), "V"),
                ),
            )
        }

        VideoPlaybackOnStopFingerprint.method.let { method ->
            method.addInstruction(
                0,
                invokeStaticOne(
                    method.p0Register,
                    ImmutableMethodReference(LIVE_AD_HELPER, "clearActivity", listOf("Landroid/app/Activity;"), "V"),
                ),
            )
        }

        val attachRef = ImmutableMethodReference(LIVE_AD_HELPER, "attachExoPlayer", listOf("Ljava/lang/Object;"), "V")
        ExoPlayerBuilderBuildFingerprint.method.let { method ->
            method.findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_OBJECT)).forEach { idx ->
                val retReg = method.getInstruction<OneRegisterInstruction>(idx).registerA
                method.addInstruction(idx, invokeStaticOne(retReg, attachRef))
            }
        }

        val onParsedRef = ImmutableMethodReference(LIVE_AD_HELPER, "onManifestParsed", listOf("Ljava/lang/Object;"), "V")
        HlsManifestParserFingerprint.methodOrNull?.let { method ->
            method.findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_OBJECT)).forEach { idx ->
                val retReg = method.getInstruction<OneRegisterInstruction>(idx).registerA
                method.addInstruction(idx, invokeStaticOne(retReg, onParsedRef))
            }
        }
    }
}
