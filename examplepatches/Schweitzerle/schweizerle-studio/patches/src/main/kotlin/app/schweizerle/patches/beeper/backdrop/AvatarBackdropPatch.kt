package app.schweizerle.patches.beeper.backdrop

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.schweizerle.patches.beeper.glass.translucentSurfacesPatch
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BACKDROP_CLASS = "${EXTENSION_PACKAGE}AvatarBackdrop;"

@Suppress("unused")
val avatarBackdropPatch = patch(
    name = "Avatar backdrop",
    description = "Choose a local illustrated landscape or the blurred chat picture. Adjust grain, light and motion in settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsPatch, translucentSurfacesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val matches = ConversationBackgroundFingerprint.instructionMatches
        val method = ConversationBackgroundFingerprint.method

        // Later index first, so the earlier index stays valid.
        // The lookup result is replaced by the source of the backdrop shader.
        val lookupIndex = matches[2].index
        val sourceRegister = method.implementation!!.instructions.elementAt(lookupIndex + 1)
            .let { it as OneRegisterInstruction }.registerA
        method.addInstructions(
            lookupIndex + 2,
            """
                invoke-static { v$sourceRegister }, $BACKDROP_CLASS->shaderSource(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$sourceRegister
            """,
        )

        // The shader name is made non-empty, so the app does not return before the lookup.
        val nameRegister = matches[1].getInstruction<FiveRegisterInstruction>().registerC
        method.addInstructions(
            matches[1].index,
            """
                invoke-static { v$nameRegister }, $BACKDROP_CLASS->shaderName(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$nameRegister
            """,
        )

        // At this point the register holds the layout result. p1 is the newest timeline item.
        // Leave the original snapshot, key, read state and visibility callback untouched.
        val viewport = ConversationViewportFingerprint.method
        val resultIndex = ConversationViewportFingerprint.instructionMatches.single().index + 1
        val layout = (viewport.implementation!!.instructions.elementAt(resultIndex) as OneRegisterInstruction).registerA
        viewport.addInstruction(
            resultIndex + 1,
            "invoke-static { v$layout, p1 }, ${EXTENSION_PACKAGE}ChatMotion;->sample(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        ShaderColorUniformFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $BACKDROP_CLASS->onShaderSetup(Landroid/graphics/RuntimeShader;)V",
        )
        ShaderDrawFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $BACKDROP_CLASS->onDraw(Landroid/graphics/RuntimeShader;)V",
        )
    }
}
