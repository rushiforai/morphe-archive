package io.github.luckylunch6727.twitch.patches.layout.landscapechat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.luckylunch6727.twitch.patches.misc.settings.settingsPatch
import io.github.luckylunch6727.twitch.patches.shared.Constants.COMPATIBILITY_TWITCH
import io.github.luckylunch6727.twitch.patches.shared.Constants.THEATRE_HOOKS_CLASS
import io.github.luckylunch6727.twitch.patches.shared.enableFeature
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch
import io.github.luckylunch6727.twitch.patches.theatre.PlayerOverlayChatModeButtonFingerprint
import io.github.luckylunch6727.twitch.patches.theatre.TheatreChatViewModelToStringFingerprint
import io.github.luckylunch6727.twitch.patches.theatre.TheatreRenderFingerprint
import io.github.luckylunch6727.twitch.patches.theatre.theatreIsPortraitField
import io.github.luckylunch6727.twitch.patches.theatre.theatreRenderHookPatch

@Suppress("unused")
val hideLandscapeChatPatch = bytecodePatch(
    name = "Hide landscape chat",
    description = "Hides the column chat, the overlaid chat, the chat input and the chat button " +
        "while watching in landscape. Portrait is not changed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(sharedExtensionPatch, settingsPatch, theatreRenderHookPatch)

    execute {
        enableFeature("hideLandscapeChat")

        // region Force the chat state the theatre renders to "Hidden" in landscape.

        val chatViewModelClass = TheatreChatViewModelToStringFingerprint.classDef
        val chatViewModelType = chatViewModelClass.type

        // TheatreChatViewModel(LandscapeChatMode mode, boolean x8)
        val constructor = chatViewModelClass.methods.singleOrNull { method ->
            method.name == "<init>" &&
                method.parameterTypes.size == 9 &&
                method.parameterTypes.drop(1).all { it.toString() == "Z" }
        } ?: throw PatchException("TheatreChatViewModel constructor not found")
        val chatModeType = constructor.parameterTypes.first().toString()

        // Returns a copy with mode Hidden and every "force column chat" flag cleared,
        // or the original when the chat must not be hidden.
        val overrideMethod = chatViewModelClass.addMethod(
            name = "patch_hideLandscapeChat",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = chatViewModelType,
            parameters = listOf(chatViewModelType, "Z"),
            smali = """
                invoke-static { p1 }, $THEATRE_HOOKS_CLASS->shouldHideLandscapeChat(Z)Z
                move-result v0
                if-eqz v0, :keep
                const-string v0, "Hidden"
                invoke-static { v0 }, $chatModeType->valueOf(Ljava/lang/String;)$chatModeType
                move-result-object v1
                const/4 v2, 0x0
                const/4 v3, 0x0
                const/4 v4, 0x0
                const/4 v5, 0x0
                const/4 v6, 0x0
                const/4 v7, 0x0
                const/4 v8, 0x0
                const/4 v9, 0x0
                new-instance v0, $chatViewModelType
                invoke-direct/range { v0 .. v9 }, $constructor
                return-object v0
                :keep
                return-object p0
            """,
        )

        val isPortraitField = theatreIsPortraitField()

        TheatreRenderFingerprint.method.apply {
            // The render method reads the chat view model from the state once, at the start.
            val readIndex = implementation!!.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.getReference<FieldReference>()?.type == chatViewModelType
            }
            if (readIndex < 0) throw PatchException("Chat view model read not found in theatre render")

            val read = getInstruction<TwoRegisterInstruction>(readIndex)
            val valueRegister = read.registerA
            val stateRegister = read.registerB
            val freeRegister = findFreeRegister(readIndex + 1, valueRegister, stateRegister)
            if (valueRegister > 15 || stateRegister > 15 || freeRegister > 15) {
                throw PatchException("Theatre render registers are out of range")
            }

            addInstructions(
                readIndex + 1,
                """
                    iget-boolean v$freeRegister, v$stateRegister, $isPortraitField
                    invoke-static { v$valueRegister, v$freeRegister }, $overrideMethod
                    move-result-object v$valueRegister
                """,
            )
        }

        // endregion

        // region Hide the landscape chat mode button of the player overlay.

        PlayerOverlayChatModeButtonFingerprint.let {
            val setListener = it.instructionMatches.last()
            val buttonRegister = setListener.getInstruction<FiveRegisterInstruction>().registerC

            it.method.addInstruction(
                setListener.index + 1,
                "invoke-static { v$buttonRegister }, $THEATRE_HOOKS_CLASS->onChatModeButtonBound(Landroid/view/View;)V",
            )
        }

        // endregion
    }
}
