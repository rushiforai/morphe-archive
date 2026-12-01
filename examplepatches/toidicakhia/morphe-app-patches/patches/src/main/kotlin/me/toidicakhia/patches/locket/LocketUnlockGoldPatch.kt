package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/**
 * Makes Locket's own `androidGoldSubscriptionOverride()` and
 * `androidFeatureGatesOverride()` getters follow the Extra switches.
 *
 * <p>Locket 1.247.3 caches Remote Config values in JavaScript from its bundled
 * defaults. Adding the overrides while the native config cache is built is too
 * late for that JavaScript copy, so the native side publishes the two switch
 * values as RNFirebase config module constants instead. [locketGoldRuntimePatch]
 * rewrites the two Hermes getters to read those constants.
 *
 * <p>MainApplication.onCreate initializes the settings before the React Native
 * bridge reads the constants. When Extra is paused, both values are false.
 */
@Suppress("unused")
val locketUnlockGoldPatch = bytecodePatch(
    name = "Unlock Locket Gold",
    description = "Makes the app treat the signed-in account as a Locket Gold subscriber, " +
        "enabling the Gold-only feature gates and replacing the paywall with subscription " +
        "management. The runtime switches live in Locket Extra. Client-side only: features " +
        "validated by Locket's servers still need a real subscription.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketGoldRuntimePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize settings before the React Native bridge reads constants.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markGoldPatchApplied()V")
        }

        // RNFirebaseConfigModule exposes this map to JavaScript as the module
        // constants. Add the two switch values before the bridge reads it.
        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addConfigConstants(Ljava/util/Map;)V"
            )
        }
    }
}
