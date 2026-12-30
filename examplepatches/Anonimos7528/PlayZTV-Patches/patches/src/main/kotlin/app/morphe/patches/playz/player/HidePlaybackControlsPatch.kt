package app.morphe.patches.playz.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private val playzTvCompatibility = Compatibility(
    name = "PlayZ TV",
    packageName = "com.playz.tv",
    targets = listOf(AppTarget(version = "2.6")),
)

private val setControllerAutoShowFingerprint = Fingerprint(
    definingClass = "/PlayerActivity;",
    filters = listOf(
        methodCall(
            name = "setControllerAutoShow",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

@Suppress("unused")
val hidePlaybackControlsPatch = patch(
    name = "Hide playback controls at stream open",
    description = "Prevents automatic controls from appearing when a stream opens or switches between fullscreen and embedded.",
    default = true,
) {
    compatibleWith(playzTvCompatibility)

    execute {
        val method = setControllerAutoShowFingerprint.method
        val instructions = method.implementation?.instructions ?: return@execute

        for (i in 1 until instructions.size) {
            val ins = instructions[i]
            if (ins is FiveRegisterInstruction && ins.toString().contains("setControllerAutoShow")) {
                val targetReg = ins.registerC
                val prev = instructions[i - 1]
                val prevText = prev.toString()
                // En PlayerActivity.smali (~7498): const/4 p2, 0x1 justo antes de invoke-virtual
                if (prevText.contains("const/4") && prevText.endsWith(", 0x1")) {
                    val regPrefix = if (prevText.contains("p")) "p" else "v"
                    method.replaceInstruction(i - 1, "const/4 $regPrefix$targetReg, 0x0")
                }
            }
        }
    }
}
