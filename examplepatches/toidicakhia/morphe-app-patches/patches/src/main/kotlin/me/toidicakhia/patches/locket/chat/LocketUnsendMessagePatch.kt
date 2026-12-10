package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Adds an "Unsend message" switch to Locket Extra. The switch defaults to on;
 * turning it off disables the Undo Send action in a chat message's long-press
 * menu. In 2.2.0 the action is a native menu item whose enabled flag follows
 * this switch; the stock 24-hour window and the server-side acceptance are
 * unchanged, so the patch remains experimental.
 */
@Suppress("unused")
val locketUnsendMessagePatch = bytecodePatch(
    name = "Enable unsend message",
    description = "Shows Undo Send for your own chat messages within Locket's 24-hour window. " +
        "A Locket Extra switch can turn it off. Experimental: the server must accept the unsend.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markUnsendMessagePatchApplied()V")
        }

        // p1 is the action id, p5 its enabled flag.
        LocketMessageActionInitFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p1, p5}, $SETTINGS->applyUnsendGate(Ljava/lang/String;Z)Z
                    move-result p5
                """.trimIndent()
            )
        }
    }
}
