/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches:
 * patches/src/main/kotlin/app/morphe/patches/pcapdroid/misc/premium/UnlockPremiumPatch.kt
 */
package app.fyfix.patches.pcapdroid.premium

import app.fyfix.internal.util.findElementByAttributeValueOrThrow
import app.fyfix.patches.pcapdroid.shared.Constants.COMPATIBILITY_PCAPDROID
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the firewall, malware detection and Pcapng format. Hides paid feature and donation links.",
) {
    compatibleWith(COMPATIBILITY_PCAPDROID)

    execute {
        // Always report a valid supporter licence.
        HasValidLicenseFingerprint.method.returnEarly(true)

        // Remove the "paid features" entry from the About menu.
        AboutMenuFingerprint.match().apply {
            val (inflateMenu) = instructionMatches
            method.addInstructions(
                inflateMenu.index + 1,
                """
                    const t0, ${resourceId(ResourceType.ID, "paid_features")}
                    invoke-interface {p1, t0}, Landroid/view/Menu;->removeItem(I)V
                """,
            )
        }

        // Drop the malware-detection docs preference row.
        document("res/xml/root_preferences.xml").use { document ->
            val malwareDocsPreference = document.getElementsByTagName("Preference")
                .findElementByAttributeValueOrThrow("app:key", "malware_detection_docs")
            malwareDocsPreference.parentNode.removeChild(malwareDocsPreference)
        }

        // Drop the donation entry from the navigation menu.
        document("res/menu/nav_items.xml").use { document ->
            val donateMenuItem = document.getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("android:id", "@id/action_donate")
            donateMenuItem.parentNode.removeChild(donateMenuItem)
        }
    }
}
