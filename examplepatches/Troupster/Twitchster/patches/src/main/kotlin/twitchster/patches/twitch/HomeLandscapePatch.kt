package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import twitchster.patches.twitch.Constants.ORIENTATION
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

/** Classes that are certainly activities, so the receiver can be passed as android.app.Activity. */
private val ACTIVITY_TYPES = setOf(
    "Landroid/app/Activity;",
    "Landroidx/activity/ComponentActivity;",
    "Landroidx/fragment/app/FragmentActivity;",
    "Landroidx/appcompat/app/AppCompatActivity;",
)

private fun Instruction.isOrientationRequest(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.name == "setRequestedOrientation" && call.returnType == "V" &&
        call.parameterTypes.map { it.toString() } == listOf("I") && call.definingClass in ACTIVITY_TYPES
}

/**
 * Twitch locks its home screen to portrait with Activity.setRequestedOrientation. Every such
 * call in the app is sent through the extension, which turns a portrait lock of the home
 * activity into "follow the system's auto-rotate".
 *
 * The approach is the one of ReTwitch's home orientation patch (GPLv3), see NOTICE.
 */
@Suppress("unused")
val homeLandscapePatch = patch(
    name = "Home screen in landscape",
    description = "Lets the home screen (browsing, following, mini player) turn to landscape with the " +
        "system's auto-rotate instead of being locked to portrait.",
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        var hooked = 0
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Ltwitchster/")) return@classDefForEach
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.isOrientationRequest() } == true }) {
                owners += classDef.type
            }
        }
        owners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val code = method.implementation?.instructions?.toList() ?: return@forEach
                code.indices.filter { code[it].isOrientationRequest() }.forEach { index ->
                    val call = code[index]
                    val smali = if (call.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val start = (call as RegisterRangeInstruction).startRegister
                        "invoke-static/range {v$start .. v${start + 1}}, $ORIENTATION->request(Landroid/app/Activity;I)V"
                    } else {
                        call as FiveRegisterInstruction
                        "invoke-static {v${call.registerC}, v${call.registerD}}, $ORIENTATION->request(Landroid/app/Activity;I)V"
                    }
                    method.replaceInstruction(index, smali)
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("No screen orientation requests found")

        enableFeature("enableHomeLandscape")
    }
}
