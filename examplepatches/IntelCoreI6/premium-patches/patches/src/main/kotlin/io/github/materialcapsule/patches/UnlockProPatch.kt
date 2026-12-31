package io.github.materialcapsule.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.materialcapsule.patches.shared.Constants.COMPATIBILITY_MATERIAL_CAPSULE

/**
 * Private owner-testing build of Material Capsule with its Pro checks forced on.
 *
 * The app keeps its real entitlement in an encrypted DataStore value and
 * exposes it through t22.d(). The mapper in o22.b() converts DataStore
 * snapshots into the Boolean emitted by that flow. Returning true from the
 * mapper makes every feature that observes the flow treat the build as Pro,
 * without needing a key, a purchase, or a new UI screen.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Auto-unlock Pro features",
    description = "Automatically enables all Pro features and bypasses the Play license-check paywall. For private owner-testing builds only.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MATERIAL_CAPSULE)

    execute {
        // Resolve the collector field and call reference from the matched
        // method itself, so obfuscation renames across app builds do not break
        // the injected bytecode.
        val collectorField = EntitlementFlowMapperFingerprint.instructionMatches[1].fieldReference
        val collectorCall = EntitlementFlowMapperFingerprint.instructionMatches[3].methodReference

        // Any direct entitlement read (used while refreshing Play purchases)
        // reports an active Pro entitlement immediately.
        EntitlementReaderFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
            """,
        )

        // The DataStore -> Boolean mapper emits true regardless of its input.
        // Forward through the original downstream collector so Flow's
        // suspension protocol remains intact.
        EntitlementFlowMapperFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, ${collectorField.definingClass}->${collectorField.name}:${collectorField.type}
                const/4 v1, 0x1
                invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v1
                invoke-interface {v0, v1, p2}, $collectorCall
                move-result-object v0
                return-object v0
            """,
        )

        // Re-signing a Play-distributed APK makes PairIP's license check show
        // its "Get this app from Play" paywall. Disable the local entry point
        // so neither the Application nor the ContentProvider starts it.
        LicenseCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
