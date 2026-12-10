package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Adds a "Disable History ads" switch to Locket Extra. The switch defaults to
 * blocking ads; turning it off publishes `android_history_ads_enabled=true`
 * to the native feature configuration (see
 * `LocketRuntime.addHistoryAdsConfigConstant`), which the History feed reads
 * when it builds its ad slots. The value applies after an app restart.
 */
@Suppress("unused")
val locketDisableHistoryAdsPatch = bytecodePatch(
    name = "Disable History ads",
    description = "Forces Locket's History feed ads off. A Locket Extra switch can allow them again.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markHistoryAdsPatchApplied()V")
        }
    }
}
