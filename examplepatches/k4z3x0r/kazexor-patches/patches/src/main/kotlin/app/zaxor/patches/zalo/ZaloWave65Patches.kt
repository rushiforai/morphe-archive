/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloWave65Patches.kt
// Kotlin / Morphe Patcher 2.x / Wave-65 Zalo internal patches

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val scheduledMessagesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch, confirmSendGuardPatch, localMessageReminderPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.SCHEDULED_MESSAGES, selfReportedHook = true)
        attachZaxorSettings("attachScheduledMessages")
    }
}

internal val callAutomationPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch, callRecordingPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.CALL_AUTOMATION, selfReportedHook = true)
        attachZaxorSettings("attachCallAutomation")
        val route = resolveMuteBinding()
        if (route.isNotEmpty()) bakeStringStub("Lapp/zaxor/extension/zalo/call/CallMute;", "binding", route)
    }
}

internal val voiceNoteDspPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(highQualityVoiceMessagesPatch, voiceNoteToolsPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.VOICE_NOTE_DSP, selfReportedHook = true)
        attachZaxorSettings("attachVoiceNoteDsp")
        enableMessageMenuContributor("isVoiceDspPatchApplied")
    }
}
internal val mediaAutoPurgePatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.MEDIA_AUTO_PURGE, selfReportedHook = true)
        attachZaxorSettings("attachMediaAutoPurge")
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/CacheReview;", "appliedBinding", "ready")
    }
}

internal val hiddenChatShieldPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch, biometricAppLockPatch, messageBookmarksPatch, recentSearchFilterPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.HIDDEN_CHAT_SHIELD, selfReportedHook = true)
        attachZaxorSettings("attachHiddenChatShield")
    }
}
