package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PIP_CLASS = "Lapp/zaxor/extension/maps/MapsPictureInPicture;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val PARAMS = "Landroid/app/PictureInPictureParams;"
private const val PARAMS_BUILDER = "Landroid/app/PictureInPictureParams\$Builder;"
private const val ENTER = "enterPictureInPictureMode"
private const val AUTO_ENTER = "setAutoEnterEnabled"
private val VIRTUAL_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)

private class PipSite(val method: Method, val index: Int, val call: MethodReference)

private fun Instruction.pipMethodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.pipRegs(): List<Int>? = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> null
}

private fun BytecodePatchContext.isActivitySubclass(type: String): Boolean {
    var cur: String? = type
    val seen = mutableSetOf<String>()
    while (cur != null && seen.add(cur)) {
        if (cur == ACTIVITY) return true
        cur = classDefByOrNull(cur)?.superclass
    }
    return false
}

/**
 * Adds a live Picture-in-Picture ON/OFF toggle in Customization Hub.
 * Routes both explicit Activity.enterPictureInPictureMode(PictureInPictureParams) in onUserLeaveHint()
 * and Android 12+ PictureInPictureParams.Builder.setAutoEnterEnabled(boolean) through MapsPictureInPicture.
 * Based on fangkampanat/gmaps-patches (GPL-3.0).
 */
@Suppress("unused")
val pictureInPictureTogglePatch = bytecodePatch(
    name = "Picture-in-picture toggle",
    description = "Adds a live Picture-in-picture ON/OFF switch in Customization. Turn it off so navigation does " +
        "not open a floating mini window when leaving Maps (default ON, matching stock Maps).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        val leaveHint = findMapsActivityMethod("onUserLeaveHint")
        val calls = mapOf(ENTER to mutableListOf<PipSite>(), AUTO_ENTER to mutableListOf<PipSite>())
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                m.implementation?.instructions?.forEachIndexed { idx, insn ->
                    val ref = insn.pipMethodRef() ?: return@forEachIndexed
                    calls[ref.name]?.add(PipSite(m, idx, ref))
                }
            }
        }

        val enter = calls.getValue(ENTER).singleOrNull()
            ?: throw PatchException("Picture-in-picture: expected 1 $ENTER call, found ${calls.getValue(ENTER).size}")
        val autoEnter = calls.getValue(AUTO_ENTER).singleOrNull()
            ?: throw PatchException("Picture-in-picture: expected 1 $AUTO_ENTER call, found ${calls.getValue(AUTO_ENTER).size}")

        if (enter.method.definingClass != leaveHint.definingClass || enter.method.name != leaveHint.name) {
            throw PatchException("Picture-in-picture: explicit entry outside onUserLeaveHint (${enter.method})")
        }
        if (enter.call.parameterTypes.map(CharSequence::toString) != listOf(PARAMS) ||
            enter.call.returnType != "Z" || !isActivitySubclass(enter.call.definingClass)
        ) {
            throw PatchException("Picture-in-picture: unexpected explicit entry call ${enter.call}")
        }
        if (autoEnter.call.definingClass != PARAMS_BUILDER || autoEnter.call.returnType != PARAMS_BUILDER ||
            autoEnter.call.parameterTypes.map(CharSequence::toString) != listOf("Z")
        ) {
            throw PatchException("Picture-in-picture: unexpected auto-enter call ${autoEnter.call}")
        }

        val enterMethod = mutableClassDefBy(enter.method.definingClass).methods.single {
            it.name == enter.method.name && it.returnType == enter.method.returnType &&
                it.parameterTypes == enter.method.parameterTypes
        }
        val enterCall = enterMethod.implementation!!.instructions[enter.index]
        val enterRegs = enterCall.pipRegs()
        if (enterCall.opcode !in VIRTUAL_CALLS || enterRegs?.size != 2) {
            throw PatchException("Picture-in-picture: unexpected explicit entry operands at ${enter.index}")
        }

        val autoMethod = mutableClassDefBy(autoEnter.method.definingClass).methods.single {
            it.name == autoEnter.method.name && it.returnType == autoEnter.method.returnType &&
                it.parameterTypes == autoEnter.method.parameterTypes
        }
        val autoCode = autoMethod.implementation!!.instructions
        val autoCall = autoCode[autoEnter.index]
        val autoRegs = autoCall.pipRegs()
        val autoMove = autoCode.getOrNull(autoEnter.index + 1)
        val autoRet = autoCode.getOrNull(autoEnter.index + 2)
        if (autoCall.opcode !in VIRTUAL_CALLS || autoRegs?.size != 2 || autoRegs[1] > 255 ||
            autoMove?.opcode != Opcode.MOVE_RESULT_OBJECT || autoRet?.opcode != Opcode.RETURN_OBJECT ||
            (autoMove as OneRegisterInstruction).registerA != (autoRet as OneRegisterInstruction).registerA ||
            autoCall.location.labels.isNotEmpty()
        ) {
            throw PatchException("Picture-in-picture: unexpected auto-enter wrapper shape in ${autoMethod.definingClass}")
        }

        val enterStatic = if (enterCall.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
            "invoke-static/range { v${enterRegs.first()} .. v${enterRegs.last()} }, " +
                "$PIP_CLASS->enterPictureInPictureMode($ACTIVITY$PARAMS)Z"
        } else {
            "invoke-static { v${enterRegs[0]}, v${enterRegs[1]} }, " +
                "$PIP_CLASS->enterPictureInPictureMode($ACTIVITY$PARAMS)Z"
        }
        enterMethod.replaceInstruction(enter.index, enterStatic)

        val valueReg = autoRegs[1]
        val filterCall = if (valueReg <= 15) {
            "invoke-static { v$valueReg }, $PIP_CLASS->autoEnter(Z)Z"
        } else {
            "invoke-static/range { v$valueReg .. v$valueReg }, $PIP_CLASS->autoEnter(Z)Z"
        }
        autoMethod.addInstructions(
            autoEnter.index,
            """
                $filterCall
                move-result v$valueReg
            """,
        )

        markZaxorPatched("pipPatched")
    }
}
