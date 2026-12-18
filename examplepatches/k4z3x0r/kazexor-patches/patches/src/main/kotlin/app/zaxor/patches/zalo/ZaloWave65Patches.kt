/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloWave65Patches.kt
// Kotlin / Morphe Patcher 2.x / Clean-room Wave-65 Zalo internal patches

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val scheduledMessagesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch)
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
    }
}

internal val voiceNoteDspPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch, highQualityVoiceMessagesPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.VOICE_NOTE_DSP, selfReportedHook = true)
        attachZaxorSettings("attachVoiceNoteDsp")
    }
}

internal val mediaAutoPurgePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.MEDIA_AUTO_PURGE, selfReportedHook = true)
        attachZaxorSettings("attachMediaAutoPurge")
    }
}

internal val hiddenChatShieldPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch, biometricAppLockPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.HIDDEN_CHAT_SHIELD, selfReportedHook = true)
        attachZaxorSettings("attachHiddenChatShield")
    }
}
