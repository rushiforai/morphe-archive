package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val ACCOUNT_PRIVACY =
    "Lme/toidicakhia/extension/locket/privacy/LocketAccountPrivacy;"

@Suppress("unused")
val locketHideAccountDetailsPatch = bytecodePatch(
    name = "[Indev] Hide email & phone in settings",
    description = "[Indev] Covers your email address and phone number on the stock settings " +
        "screen with opaque overlays. Best effort via the semantics tree; controlled by a " +
        "Locket Extra switch (off by default).",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markHideAccountDetailsPatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $ACCOUNT_PRIVACY->apply(Landroid/app/Activity;)V")
        }
    }
}
