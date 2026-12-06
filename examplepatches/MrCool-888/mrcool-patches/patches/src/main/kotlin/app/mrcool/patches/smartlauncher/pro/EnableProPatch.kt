/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package app.mrcool.patches.smartlauncher.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.mrcool.patches.smartlauncher.shared.signature.disableSignatureCheckPatch
import app.mrcool.patches.smartlauncher.smartLauncher

@Suppress("unused")
val enableProPatch = bytecodePatch(
    name = "Enable Pro",
    description = "Enables app features locked behind the subscription paywall."
) {
    compatibleWith(smartLauncher)

    dependsOn(disableSignatureCheckPatch)

    execute {
        // Play Billing has no purchases for a sideloaded app, so every stored
        // PurchasableItem reads false. Enable them at the shared getter.
        PurchasableItemGetFingerprint.apply {
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent()
            )
        }

        // LicenseStatus is rebuilt from the raw purchase preferences and a
        // settings flow, bypassing the item getter. Features gated on
        // hasFeaturePack (glass themes, app gestures) read it, so force both
        // fields of every LicenseStatus.
        LicenseStatusConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
            """.trimIndent()
        )
    }
}
