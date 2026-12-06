package app.waylo.patches.podcastaddict

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.waylo.patches.podcastaddict.Constants.COMPATIBILITY_PODCAST_ADDICT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val RECENT_NOTIFICATION_CLASS = "Lapp/waylo/extension/podcastaddict/RecentNotification;"

@Suppress("unused")
val recentNotificationPatch = patch(
    name = "New episodes notification opens recent episodes",
    description = "Tapping the notification for newly found episodes opens the Recent episodes list " +
            "instead of the New episodes list, where reviewing an episode removes it.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PODCAST_ADDICT)
    extendWith("extensions/extension.mpe")

    execute {
        val method = NewEpisodesNotificationFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // new Intent(context, NewEpisodesActivity.class): the notification's tap intent.
        var newEpisodesClassRegister = -1
        val hookIndices = mutableListOf<Pair<Int, Int>>()
        instructions.forEachIndexed { index, instruction ->
            when {
                instruction.opcode == Opcode.CONST_CLASS -> {
                    val type = ((instruction as ReferenceInstruction).reference as TypeReference).type
                    newEpisodesClassRegister =
                        if (type == NEW_EPISODES_ACTIVITY) (instruction as OneRegisterInstruction).registerA else -1
                }

                instruction.opcode == Opcode.INVOKE_DIRECT -> {
                    val reference = (instruction as ReferenceInstruction).reference as MethodReference
                    val call = instruction as FiveRegisterInstruction
                    if (reference.definingClass == "Landroid/content/Intent;" && reference.name == "<init>" &&
                        reference.parameterTypes.map { it.toString() } ==
                        listOf("Landroid/content/Context;", "Ljava/lang/Class;") &&
                        call.registerE == newEpisodesClassRegister
                    ) {
                        hookIndices += index to call.registerC
                    }
                }
            }
        }
        if (hookIndices.isEmpty()) throw PatchException("New episodes notification intent not found")

        hookIndices.reversed().forEach { (index, intentRegister) ->
            method.addInstructions(
                index + 1,
                "invoke-static { v$intentRegister }, $RECENT_NOTIFICATION_CLASS->redirect(Landroid/content/Intent;)V"
            )
        }
    }
}
