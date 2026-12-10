/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/widget/WidgetProAndEncryptedBackupPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / 1-Tap Widget Memory Shuffle, Quick Settings Blur Tile & AES-256-GCM .zaxor Archive

package app.zaxor.patches.locket.widget

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_WIDGET_ACTION_RECEIVER_NAME
import app.zaxor.patches.locket.shared.LOCKET_WIDGET_PRIVACY_TILE_SERVICE_NAME
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureQuickSettingsTileService
import app.zaxor.patches.locket.shared.ensureReceiverWithAction
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Registers `LocketWidgetActionReceiver` (1-tap Home Screen Widget memory shuffle) and
 * `LocketWidgetPrivacyTileService` (Quick Settings "Blur Widget" tile) in `AndroidManifest.xml`,
 * and unlocks AES-256-GCM + PBKDF2WithHmacSHA256 `.zaxor` All-in-One archive backup/restore inside
 * `LocketBackupDialog` (bundling Settings JSON + custom `.cube` LUT + custom `.ttf/.otf` Font).
 */
@Suppress("unused")
val widgetProAndEncryptedBackupPatch = patch(
    name = "Widget Shuffle, Privacy Blur Tile & .zaxor Backup",
    description = "Adds 1-tap Home Widget memory shuffle, a Quick Settings 'Blur Widget' privacy tile, and passphrase-encrypted AES-256-GCM .zaxor All-in-One archive backup bundling Settings, custom LUTs & Fonts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, vipWidgetStudioPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_PRO_ENCRYPTED_BACKUP)
        applyPatchDefaultInMainApplication(PatchOptionId.WIDGET_TAP_SHUFFLE, "false")
        applyPatchDefaultInMainApplication(PatchOptionId.WIDGET_PRIVACY_BLUR, "false")
        applyPatchDefaultInMainApplication(PatchOptionId.WIDGET_BLUR_STRENGTH, "70")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureReceiverWithAction(
                receiverName = LOCKET_WIDGET_ACTION_RECEIVER_NAME,
                actionName = "app.zaxor.extension.locket.WIDGET_SHUFFLE_MEMORY",
                exported = false,
            )
            application.ensureQuickSettingsTileService(
                serviceName = LOCKET_WIDGET_PRIVACY_TILE_SERVICE_NAME,
                label = "Locket Blur",
                iconRes = "@drawable/ic_locket_logomark",
            )
        }
    }
}
