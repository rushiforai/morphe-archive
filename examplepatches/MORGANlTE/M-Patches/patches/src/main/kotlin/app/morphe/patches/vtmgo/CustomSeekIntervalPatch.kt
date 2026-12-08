package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val TEN_SECONDS_DOUBLE_BITS = 0x4024000000000000L // 10.0d

@Suppress("unused")
val customSeekIntervalPatch = patch(
    name = "Custom seek interval",
    description = "Lets you customize the forward/backward skip and double-tap seek interval " +
            "(5s, 10s, 15s, 20s, or 30s) in M-Patches settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        replaceSeekIntervalConstant(BaseVideoPlayerViewSeekForwardFingerprint.method)
        replaceSeekIntervalConstant(BaseVideoPlayerViewSeekBackwardFingerprint.method)
    }
}

private fun replaceSeekIntervalConstant(method: MutableMethod) {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("${method.name} has no implementation")
    val constIdx = instructions.indexOfFirst {
        it is WideLiteralInstruction && it.wideLiteral == TEN_SECONDS_DOUBLE_BITS
    }
    if (constIdx == -1) {
        throw PatchException("10.0d constant not found in ${method.name}")
    }
    val reg = (instructions[constIdx] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Unexpected instruction format for 10.0d in ${method.name}")
    method.removeInstructions(constIdx, 1)
    method.addInstructions(
        constIdx,
        """
            invoke-static {}, $VTMGO_EXTENSION_SETTINGS->getSeekIntervalSeconds()D
            move-result-wide v$reg
        """
    )
}
