package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Notification privacy shield (switch in Locket Extra, off by default):
 * while on, incoming push payloads are dropped at the
 * `WidgetPushService` handler, so no sender/message previews are shown.
 * Widget live updates pause too while the shield is on. Takes effect
 * immediately.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketNotificationShieldPatch = bytecodePatch(
    name = "Notification privacy shield",
    description = "Silences push notifications (no sender or message previews) " +
        "while on; widget updates pause too. Controlled by a Locket Extra " +
        "switch (off by default).",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markNotificationShieldPatchApplied()V")
        }

        LocketWidgetPushHandlerFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {}, $SETTINGS->isNotificationShieldActive()Z
                    move-result v0
                    if-eqz v0, :shield_off
                    return-void
                    :shield_off
                    nop
                """.trimIndent()
            )
        }
    }
}
