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
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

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

internal val confirmUnfriendLeaveGroupPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CONFIRM_UNFRIEND_LEAVE_GROUP, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CONFIRM_UNFRIEND_LEAVE_GROUP)
        attachZaxorSettings("attachConfirmUnfriendLeave")
    }
}

internal val autoSaveChatDraftsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.AUTO_SAVE_CHAT_DRAFTS, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.AUTO_SAVE_CHAT_DRAFTS)
        attachZaxorSettings("attachAutoSaveChatDrafts")
    }
}

internal val cleanTextQuickCopyPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CLEAN_TEXT_QUICK_COPY, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CLEAN_TEXT_QUICK_COPY)
        attachZaxorSettings("attachCleanTextQuickCopy")
    }
}

internal val quickJumpPinnedMessagesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.QUICK_JUMP_PINNED_MESSAGES, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.QUICK_JUMP_PINNED_MESSAGES)
        attachZaxorSettings("attachQuickJumpPinned")
    }
}

internal val compactStickerPickerBarPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.COMPACT_STICKER_PICKER_BAR, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.COMPACT_STICKER_PICKER_BAR)
        attachZaxorSettings("attachCompactStickerBar")
    }
}

internal val callNetworkQualityHudPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CALL_NETWORK_QUALITY_HUD, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CALL_NETWORK_QUALITY_HUD)
        attachZaxorSettings("attachCallNetworkHud")
    }
}

internal val chatMediaCacheBreakdownPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CHAT_MEDIA_CACHE_BREAKDOWN, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CHAT_MEDIA_CACHE_BREAKDOWN)
        attachZaxorSettings("attachChatMediaCacheBreakdown")
    }
}

internal val highContrastChatTimestampsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.HIGH_CONTRAST_CHAT_TIMESTAMPS, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.HIGH_CONTRAST_CHAT_TIMESTAMPS)
        attachZaxorSettings("attachHighContrastTimestamps")
    }
}

internal val miniChatBoundsRotationGuardPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, chatHeadsPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.MINI_CHAT_BOUNDS_ROTATION_GUARD, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.MINI_CHAT_BOUNDS_ROTATION_GUARD)
        attachZaxorSettings("attachMiniChatBoundsGuard")
    }
}
