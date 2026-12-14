package com.nth.patches.videoconverter.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.shared.misc.pairip.removePairipProtectionPatch
import com.nth.patches.videoconverter.fingerprints.*
import com.nth.patches.videoconverter.shared.VideoConverterConstants.COMPATIBILITY_VIDEO_CONVERTER

@Suppress("unused")
val videoConverterProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro / Premium features and removes restrictions in Video Converter.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VIDEO_CONVERTER)
    dependsOn(removePairipProtectionPatch)

    execute {
        val returnTrueSmali = """
            const/4 v0, 0x1
            return v0
        """.trimIndent()

        listOf(
            // Primary UserUtils (v3 & v1) & ja.c
            VideoConverterUserUtilsV3IsSubscribedFingerprint,
            VideoConverterUserUtilsV3IsLifetimeFingerprint,
            VideoConverterUserUtilsV3IsSubscribedLifetimeFingerprint,
            VideoConverterUserUtilsV3IsSubscribedYearFingerprint,
            VideoConverterUserUtilsV3IsSubscribedMonthFingerprint,
            VideoConverterUserUtilsV3IsSubscribedWeekFingerprint,
            VideoConverterUserUtilsV3IsLifeTimeMinuteFingerprint,
            VideoConverterUserUtilsV3IsSubscribedMinutesFingerprint,
            VideoConverterUserUtilsV3IsSubscribeForOldPurchaseModelFingerprint,
            VideoConverterUserUtilsV1IsSubscribedFingerprint,
            VideoConverterUserUtilsV1IsLifetimeFingerprint,
            VideoConverterUserUtilsV1IsLifeTimeMinuteFingerprint,
            VideoConverterUserUtilsV1IsSubscribedMinutesFingerprint,
            VideoConverterUserUtilsV1IsSubscribeForMinutePurchaseModelFingerprint,
            VideoConverterUserUtilsV1IsSubscribeForOldPurchaseModelFingerprint,
            VideoConverterJaCFingerprint,
            // Billing Manager A8.c
            VideoConverterA8cBFingerprint,
            VideoConverterA8cFingerprint,
            VideoConverterA8cDFingerprint,
            VideoConverterA8cEFingerprint,
            VideoConverterA8cGFingerprint,
            // SharedPreferences helper ra.l
            VideoConverterRaLa0Fingerprint,
            VideoConverterRaLZFingerprint,
            VideoConverterRaLd0Fingerprint,
            VideoConverterRaLUFingerprint,
            // State Manager C9.h
            VideoConverterC9hNFingerprint,
            VideoConverterC9hOFingerprint,
            VideoConverterC9hPFingerprint,
            // SharedPreferences manager gd.b
            VideoConverterGdbVFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, returnTrueSmali)
        }
    }
}
