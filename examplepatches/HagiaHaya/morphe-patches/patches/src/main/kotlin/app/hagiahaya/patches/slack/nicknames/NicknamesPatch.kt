package app.hagiahaya.patches.slack.nicknames

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/NicknamesPatch;"

@Suppress("unused")
val nicknamesPatch = patch(
    name = "Nicknames",
    description = "Adds a screen to the patch settings to give other members nicknames, " +
        "which Slack shows instead of their names, only on this device.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "getNickname")
        addPatchedFeature("nicknames")

        // getDisplayNamesInt() returns a different Pair from several return points, one per
        // kind of member, and R8 removed the getters of Pair, so its fields are read directly.
        //
        // The member parameter (p1) is reused as a scratch register on every path before the
        // method returns, so the nickname is read once into a register the method's own code
        // never touches, then used at every return point instead of the member itself.
        //
        // addFreeRegisters() moves the parameters up by one register and copies them back to
        // their original registers, so the pN names of the cloned method no longer point to the
        // parameters (its p1 then holds the first boolean). The member is read from the register
        // p1 had in the original method instead.
        GetDisplayNamesFingerprint.method.apply {
            val memberRegister = p0Register + 1
            val nicknameRegister = implementation!!.registerCount
            val (method, addedInstructions) = addFreeRegisters(1)

            method.addInstructions(
                addedInstructions,
                """
                    invoke-static/range { v$memberRegister .. v$memberRegister }, $EXTENSION_CLASS->getNickname(Lslack/model/Member;)Ljava/lang/String;
                    move-result-object v$nicknameRegister
                """
            )

            method.findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_OBJECT)).forEach { index ->
                val pairRegister = method.getInstruction<OneRegisterInstruction>(index).registerA
                val freeRegister = method.findFreeRegister(index, pairRegister, nicknameRegister)
                method.addInstructionsWithLabels(
                    index,
                    """
                        if-eqz v$nicknameRegister, :original
                        iget-object v$freeRegister, v$pairRegister, Lkotlin/Pair;->first:Ljava/lang/Object;
                        new-instance v$pairRegister, Lkotlin/Pair;
                        invoke-direct { v$pairRegister, v$nicknameRegister, v$freeRegister }, Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                        :original
                        nop
                    """
                )
            }
        }
    }
}
