/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val ZALO_WAVE_V_COMPAT = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(
        AppTarget(version = "26.12.01", minSdk = 32),
        AppTarget(version = null, minSdk = 26, isExperimental = true),
    ),
)

private fun installWaveVLifecycleHook(patchId: String) {
    val attach = mainApplicationAttachBaseContext()
    val targetRef = "$WAVE_V_ZALO_SUITE->install(Landroid/content/Context;)V"
    val alreadyInjected = attach.implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference?.toString() == targetRef
    }
    if (!alreadyInjected) {
        var insertIndex = attachBaseContextSuperIndex(attach) + 1
        if ((attach.implementation!!.instructions.getOrNull(insertIndex) as? ReferenceInstruction)
                ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
            insertIndex++
        }
        attach.addInstructions(
            insertIndex,
            "invoke-static/range {p0 .. p0}, $targetRef",
        )
    }
    registerTouched(patchId, attach)
}

@Suppress("unused")
val confirmUnfriendLeaveGroupPatch = patch(
    name = "Confirm unfriend leave group",
    description = "Adds a two-tap safety confirmation guard before irreversible unfriend, leave-group, or chat-wipe actions.",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.CONFIRM_UNFRIEND_LEAVE_GROUP, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CONFIRM_UNFRIEND_LEAVE_GROUP)
        attachZaxorSettings("attachConfirmUnfriendLeave")
    }
}

@Suppress("unused")
val voicePlaybackSpeedMemoryPatch = patch(
    name = "Voice playback speed memory",
    description = "Remembers your preferred voice message playback speed (1.25x / 1.5x / 2.0x) across sessions instead of resetting to 1.0x.",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch, voiceNoteToolsPatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.VOICE_PLAYBACK_SPEED_MEMORY, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.VOICE_PLAYBACK_SPEED_MEMORY)
        attachZaxorSettings("attachVoiceSpeedMemory")
    }
}

@Suppress("unused")
val autoSaveChatDraftsPatch = patch(
    name = "Auto save chat drafts",
    description = "Automatically caches unsent composer drafts locally when pausing a chat and restores them upon return (100% on-device).",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.AUTO_SAVE_CHAT_DRAFTS, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.AUTO_SAVE_CHAT_DRAFTS)
        attachZaxorSettings("attachAutoSaveChatDrafts")
    }
}

@Suppress("unused")
val cleanTextQuickCopyPatch = patch(
    name = "Clean text quick copy",
    description = "Strips invisible zero-width tracking characters and redundant blank lines when copying chat text.",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.CLEAN_TEXT_QUICK_COPY, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CLEAN_TEXT_QUICK_COPY)
        attachZaxorSettings("attachCleanTextQuickCopy")
    }
}

@Suppress("unused")
val quickJumpPinnedMessagesPatch = patch(
    name = "Quick jump pinned messages",
    description = "Enhances the chat pinned-message banner for faster jumping to pinned conversation messages.",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.QUICK_JUMP_PINNED_MESSAGES, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.QUICK_JUMP_PINNED_MESSAGES)
        attachZaxorSettings("attachQuickJumpPinned")
    }
}

@Suppress("unused")
val compactStickerPickerBarPatch = patch(
    name = "Compact sticker picker bar",
    description = "Caps oversized sticker and GIF suggestion tray height inside chats to keep more conversation visible.",
    default = false,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.COMPACT_STICKER_PICKER_BAR, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.COMPACT_STICKER_PICKER_BAR)
        attachZaxorSettings("attachCompactStickerBar")
    }
}

@Suppress("unused")
val callNetworkQualityHudPatch = patch(
    name = "Call network quality HUD",
    description = "Displays a compact non-root Wi-Fi / 4G-5G link quality pill on VoIP call screens without touching native audio engines.",
    default = false,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.CALL_NETWORK_QUALITY_HUD, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CALL_NETWORK_QUALITY_HUD)
        attachZaxorSettings("attachCallNetworkHud")
    }
}

@Suppress("unused")
val chatMediaCacheBreakdownPatch = patch(
    name = "Chat media cache breakdown",
    description = "Computes a categorized storage breakdown (Images, Videos, Voice, Stickers, Other) of Zalo's app-private cache in Zaxor Settings.",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.CHAT_MEDIA_CACHE_BREAKDOWN, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CHAT_MEDIA_CACHE_BREAKDOWN)
        attachZaxorSettings("attachChatMediaCacheBreakdown")
    }
}

@Suppress("unused")
val highContrastChatTimestampsPatch = patch(
    name = "High contrast chat timestamps",
    description = "Boosts chat timestamp and date divider legibility to WCAG AA contrast across dark and light themes.",
    default = false,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.HIGH_CONTRAST_CHAT_TIMESTAMPS, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.HIGH_CONTRAST_CHAT_TIMESTAMPS)
        attachZaxorSettings("attachHighContrastTimestamps")
    }
}

@Suppress("unused")
val miniChatBoundsRotationGuardPatch = patch(
    name = "Mini Chat bounds rotation guard",
    description = "Clamps floating Zalo Mini Chat coordinates inside active display bounds after screen rotation or foldable resize, and clears saved overlay state on window detach.",
    default = true,
) {
    compatibleWith(ZALO_WAVE_V_COMPAT)
    dependsOn(nativeSignaturePatch, chatHeadsPatch)
    extendWith("extensions/zalo.mpe")
    execute {
        registerApplied(PatchId.MINI_CHAT_BOUNDS_ROTATION_GUARD, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.MINI_CHAT_BOUNDS_ROTATION_GUARD)
        attachZaxorSettings("attachMiniChatBoundsGuard")
    }
}
