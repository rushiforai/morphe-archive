package app.lowmist.patches.telegramx.reactions

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/reactions/HideReactionEffectsPatch;"

@Suppress("unused")
val hideReactionEffectsPatch = patch(
    name = "Hide reaction effects",
    description = "Adds an option to hide the effect around a new reaction."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_hide_reaction_effects",
            title = "Hide reaction effects",
            summary = "Nothing bursts out of a new reaction. Large reactions that you send by holding one stay."
        )

        AddReactionAnimationFingerprint.let {
            // It waits for the end of the movement if there is one, and otherwise for the end of the animation.
            val movementField = it.instructionMatches.first().getMethodCalled().instructions
                .filter { instruction -> instruction.opcode == Opcode.IGET_OBJECT }[1].getReference<FieldReference>()

            it.method.addInstructions(
                0,
                """
                    iget-object t0, p1, $movementField
                    invoke-static { t0 }, $EXTENSION_CLASS->isHidden(Ljava/lang/Object;)Z
                    move-result t0
                    if-eqz t0, :original
                    return-void
                    :original
                    nop
                """
            )
        }
    }
}
