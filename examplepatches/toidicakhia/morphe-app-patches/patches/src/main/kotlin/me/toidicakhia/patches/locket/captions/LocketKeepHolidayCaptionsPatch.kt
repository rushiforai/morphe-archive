package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Keeps holiday and other dated Remote Config captions available outside
 * their date window. The date-window fields are stripped from the native
 * overlay catalog while this patch is applied (see
 * `LocketRuntime.addOverlayItemsConfigConstant`), so the catalog's own date
 * filter no longer excludes them. Applies after restart.
 */
@Suppress("unused")
val locketKeepHolidayCaptionsPatch = bytecodePatch(
    name = "Keep holiday captions",
    description = "Keeps holiday and other dated Remote Config captions available outside " +
        "their date window. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markKeepHolidayCaptionsPatchApplied()V")
        }
    }
}
