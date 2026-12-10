package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Treats the account as a Locket Gold subscriber and unlocks subscriber-level
 * feature gates.
 *
 * <p>In 2.2.0 the native Gold decision reads the
 * `android_gold_subscription_override` Remote Config flag while building the
 * subscriber-facing GoldAccess value, and `android_feature_gates_override`
 * forces every feature gate to its subscriber state. Those flags live in the
 * native feature-configuration snapshot, so [locketConfigConstantsPatch]
 * publishes the Extra switch values into the snapshot map (see
 * `LocketRuntime.addGoldConfigConstants`). When Extra is paused, both values
 * are false.
 *
 * <p>`LocketApplication.onCreate` initializes the settings and marks this
 * patch as applied before the snapshot is built.
 */
@Suppress("unused")
val locketUnlockGoldPatch = bytecodePatch(
    name = "Unlock Locket Gold",
    description = "Treats the account as a Locket Gold subscriber and removes the paywall.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.GOLD)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markGoldPatchApplied()V")
        }
    }
}
