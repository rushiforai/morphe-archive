package app.schweizerle.patches.beeper.glass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val SCHEME_CLASS = "${EXTENSION_PACKAGE}SchemeColors;"

@Suppress("unused")
val translucentSurfacesPatch = patch(
    name = "Translucent surfaces",
    description = "Makes bubbles, fields and cards see-through so the chat background shines through, " +
        "like glass without the blur. The opacity is set in the patch settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // The constructor has no local registers, so every color is rewritten in place:
        // color i lives in the register pair p(1 + 2i), p(2 + 2i). p0 is `this`.
        val rewrites = (0 until COLOR_SCHEME_COLOR_COUNT).joinToString("\n") { role ->
            val register = 1 + 2 * role
            """
                invoke-static/range { p$register .. p${register + 1} }, $SCHEME_CLASS->role$role(J)J
                move-result-wide p$register
            """
        }
        ColorSchemeConstructorFingerprint.method.addInstructions(0, rewrites)

        // Beeper builds light, dark and preview schemes. Only the one of the window counts.
        for (owner in listOf("Leb6;", "Lg61;")) {
            val fingerprint = RootThemeFingerprint(owner)
            for (call in fingerprint.instructionMatches.asReversed()) {
                val settings = call.getInstruction<FiveRegisterInstruction>().registerC
                fingerprint.method.addInstructions(
                    call.index,
                    "invoke-static { v$settings }, $SCHEME_CLASS->root(Ljava/lang/Object;)V",
                )
            }
        }
        val (provided, content) = ThemeFingerprint.instructionMatches
        val settings = provided.getInstruction<FiveRegisterInstruction>().registerD
        val scheme = content.getInstruction<FiveRegisterInstruction>().registerD
        ThemeFingerprint.method.addInstructions(
            content.index,
            "invoke-static { v$settings, v$scheme }, " +
                "$SCHEME_CLASS->provide(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
