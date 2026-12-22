/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.videooverlays

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction

internal object FullscreenEntranceFingerprint : Fingerprint(
    definingClass = FULLSCREEN_COMPONENT,
    custom = { method, _ -> isFullscreenBind(method) },
)

internal object LocationBadgeListFingerprint : Fingerprint(
    filters = listOf(fieldAccess(definingClass = MULTI_TAG)),
    custom = { method, _ -> isLocationBadgeListFactory(method) },
)

internal object FeedReportButtonGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf(FEED_REPORT_GATE_KEY),
    custom = { method, _ -> isFeedReportButtonGate(method) },
)

/**
 * The part of Hushfeed's Hide video overlays that PineDrama 48.3.3 has a native hook for: the
 * Full screen pill's own slot, the regional Report button's gate and the list the badge renderer
 * draws. Hushfeed's location cards (PoiAnchorView2, PoiDealAnchorView) aren't in 48.3.3, and its
 * view-id hides (caption, music line, right column, surveys) were read off TikTok's live view
 * tree, which PineDrama's cells don't share, so neither is here.
 */
@Suppress("unused")
val hideVideoOverlaysPatch = bytecodePatch(
    name = "Hide video overlays",
    description = "Lets you hide the Full screen button and place badges over videos, plus the " +
        "Report button some regions get above the creator's picture. Each has its own switch. " +
        "Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Every contract is checked before the first write, so a changed one leaves PineDrama as it was.
        val fullscreen = resolveFullscreen(FullscreenEntranceFingerprint.method) { classDefByOrNull(it) }
        val badgeList = LocationBadgeListFingerprint.method.resolveLocationBadgeList()
        val reportGate = FeedReportButtonGateFingerprint.method

        fullscreen()
        badgeList()
        reportGate.hideReportButton()
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableVideoOverlays()V",
        )
    }
}
