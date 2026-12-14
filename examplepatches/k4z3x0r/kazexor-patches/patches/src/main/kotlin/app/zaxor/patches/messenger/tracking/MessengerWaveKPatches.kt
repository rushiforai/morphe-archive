/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/tracking/MessengerWaveKPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave K: Power Utilities, Contacts & Deep Telemetry Firewall (4 curated patches covering 9 Hub toggles)

package app.zaxor.patches.messenger.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.media.fixPhotosPickerPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETTINGS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE14_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.applyMessengerDefault
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rContactsSecureStorageToolkitPatch = bytecodePatch(
    name = "Contacts & Secure Storage toolkit",
    description = "Enables sending Instants from device Gallery, surfaces direct Remove Contact actions, and unlocks E2EE Secure Storage reset controls. [Toggle in Settings: Live/Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SEND_INSTANTS_FROM_GALLERY)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_REMOVE_CONTACT)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_UNLOCK_SECURE_STORAGE_DELETE)
    }
}

@Suppress("unused")
val x0rPatchUpdateCheckerPatch = bytecodePatch(
    name = "In-app patch update checker",
    description = "Adds an on-demand KazeXor GitHub Releases update checker directly inside Messenger X0R Settings Hub (Zero PII). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETTINGS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_PATCH_UPDATE_CHECKER)
    }
}

@Suppress("unused")
val x0rCustomPhotosPickerPkgPatch = bytecodePatch(
    name = "Custom Gallery picker package",
    description = "Targets a specific external Gallery or Photos app package (e.g. Google Photos or Samsung Gallery) when launching the media picker. [Packaging option]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch, fixPhotosPickerPatch)
    extendWith(EXTENSION_FILE)

    val pickerPackage by stringOption(
        key = "pickerPackage",
        default = "com.google.android.apps.photos",
        title = "Target Gallery package name",
        description = "Android package name of your preferred external Gallery / Photos app.",
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CUSTOM_PHOTOS_PICKER_PKG)
        val pkg = pickerPackage?.trim().orEmpty()
        if (pkg.isNotEmpty()) {
            applyMessengerDefault("msg_x0r_custom_picker_pkg", pkg)
            val onCreate = ensureMessengerLifecycleHooked()
            onCreate.addInstructions(
                0,
                """
                    const-string v0, "$pkg"
                    invoke-static {v0}, $WAVE14_CLASS->setCustomPickerPackage(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }
}

@Suppress("unused")
val x0rDeepTelemetryDwellShieldPatch = bytecodePatch(
    name = "Deep telemetry & dwell-time shield",
    description = "Drops attention/dwell-time analytics, inbox ad-click telemetry, MQTT live-connection logs, and installed-app/device-ID scans via individual Hub switches. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(
        messengerSettingsMenuPatch,
        blockAnalyticsUploadsPatch,
        stopMqttTelemetryPatch,
        stopPhoneIdSyncPatch,
        x0rDeepPrivacyFirewallPatch,
    )
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BLOCK_ATTENTION_LOGGING)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BLOCK_INBOX_AD_LOGGING)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BLOCK_LIVE_CONN_LOGGING)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BLOCK_APPLIST_DEVICE_ID)
    }
}
