/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private fun installWaveVLifecycleHook(patchId: String, appliedFlag: String) {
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
    markWaveVFeatureApplied(appliedFlag)
}

internal val confirmUnfriendLeaveGroupPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CONFIRM_UNFRIEND_LEAVE_GROUP, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CONFIRM_UNFRIEND_LEAVE_GROUP, "bakedRelationshipGuard")
        attachZaxorSettings("attachConfirmUnfriendLeave")
    }
}

internal val autoSaveChatDraftsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.AUTO_SAVE_CHAT_DRAFTS, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.AUTO_SAVE_CHAT_DRAFTS, "bakedDrafts")
        attachZaxorSettings("attachAutoSaveChatDrafts")
    }
}

internal val cleanTextQuickCopyPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CLEAN_TEXT_QUICK_COPY, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CLEAN_TEXT_QUICK_COPY, "bakedClipboard")
        attachZaxorSettings("attachCleanTextQuickCopy")
    }
}

internal val quickJumpPinnedMessagesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.QUICK_JUMP_PINNED_MESSAGES, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.QUICK_JUMP_PINNED_MESSAGES, "bakedPinnedJump")
        attachZaxorSettings("attachQuickJumpPinned")
    }
}

internal val compactStickerPickerBarPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.COMPACT_STICKER_PICKER_BAR, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.COMPACT_STICKER_PICKER_BAR, "bakedCompactStickers")
        attachZaxorSettings("attachCompactStickerBar")
    }
}

internal val callNetworkQualityHudPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CALL_NETWORK_QUALITY_HUD, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CALL_NETWORK_QUALITY_HUD, "bakedCallHud")
        attachZaxorSettings("attachCallNetworkHud")
    }
}

internal val chatMediaCacheBreakdownPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CHAT_MEDIA_CACHE_BREAKDOWN, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.CHAT_MEDIA_CACHE_BREAKDOWN, "bakedCacheBreakdown")
        attachZaxorSettings("attachChatMediaCacheBreakdown")
    }
}

internal val highContrastChatTimestampsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.HIGH_CONTRAST_CHAT_TIMESTAMPS, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.HIGH_CONTRAST_CHAT_TIMESTAMPS, "bakedTimestamps")
        attachZaxorSettings("attachHighContrastTimestamps")
    }
}

internal val miniChatBoundsRotationGuardPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, chatHeadsPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.MINI_CHAT_BOUNDS_ROTATION_GUARD, selfReportedHook = true)
        installWaveVLifecycleHook(PatchId.MINI_CHAT_BOUNDS_ROTATION_GUARD, "bakedMiniChatBounds")
        attachZaxorSettings("attachMiniChatBoundsGuard")
    }
}

private fun markWaveVFeatureApplied(name: String) {
    val owner = mutableClassDefBy(WAVE_V_ZALO_SUITE)
    val flag = owner.methods.single {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }
    val body = checkNotNull(flag.implementation)
    check(body.instructions.map { it.opcode } == listOf(Opcode.CONST_4, Opcode.RETURN))
    flag.replaceInstruction(0, "const/4 v0, 0x1")
}
