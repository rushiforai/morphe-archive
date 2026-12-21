package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import twitchster.patches.twitch.Constants.HOME_LAYOUT
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

private const val HOME_ACTIVITY = "Ltv/twitch/android/feature/viewer/landing/ViewerLandingActivity;"

private fun Instruction.isGetBoolean(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.definingClass == "Landroid/content/res/Resources;" && call.name == "getBoolean" &&
        call.returnType == "Z" && call.parameterTypes.map { it.toString() } == listOf("I")
}

/**
 * The home activity reads bool/following_drawer_use_sidebar to choose between the permanent
 * side panel and the drawer. Its Resources.getBoolean calls go through the extension, which
 * answers false for that resource.
 */
@Suppress("unused")
val hideFollowingSidebarPatch = patch(
    name = "Hide following sidebar",
    description = "Removes the permanent \"Live Following Channels\" panel beside the home screen on wide " +
        "screens and in landscape. Twitch then uses its narrow-screen layout: the navigation moves from the " +
        "left edge to the bottom.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch)

    execute {
        val home = mutableClassDefByOrNull(HOME_ACTIVITY) ?: throw PatchException("Home activity not found")
        var hooked = 0
        home.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.filter { code[it].isGetBoolean() }.forEach { index ->
                val call = code[index]
                val target = "$HOME_LAYOUT->getBoolean(Landroid/content/res/Resources;I)Z"
                val smali = if (call.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val start = (call as RegisterRangeInstruction).startRegister
                    "invoke-static/range {v$start .. v${start + 1}}, $target"
                } else {
                    call as FiveRegisterInstruction
                    "invoke-static {v${call.registerC}, v${call.registerD}}, $target"
                }
                method.replaceInstruction(index, smali)
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("The home activity no longer reads the sidebar setting")
        enableFeature("enableHideSidebar")
    }
}
