/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private object UpdateRedDotFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        string("HAD_SHOWN_UPDATE_VERSION"),
        string("yyyy/MM/dd"),
        string("GMT+7:00"),
    ),
)

private object UpdateNotifPushFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        string("yyyy/MM/dd"),
        string("GMT+7:00"),
        string("TIMESTAMP_PUSH_NOTI_UPDATE_VERSION"),
    ),
)

private object UpdateConfigHandlerFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(
        string("android"),
        string("last_modified"),
        string("version_code"),
        string("TIMESTAMP_PUSH_NOTI_UPDATE_VERSION"),
        string("HAD_SHOWN_UPDATE_VERSION"),
    ),
)

private object PlayCoreCompleteUpdateFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("PlayCore"),
        string("completeUpdate(%s)"),
    ),
)

@Suppress("unused")
val hideUpdatePromptsPatch = patch(
    name = "Hide Zalo update prompts",
    description = "Suppresses Zalo's native in-app update reminders, red warning badges, and Play Core update prompts, toggleable in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.HIDE_ZALO_UPDATE_PROMPTS)
        check(UpdateRedDotFingerprint.matchAll(1..1).size == 1)
        check(UpdateNotifPushFingerprint.matchAll(1..1).size == 1)
        check(UpdateConfigHandlerFingerprint.matchAll(1..1).size == 1)
        check(PlayCoreCompleteUpdateFingerprint.matchAll(1..1).size == 1)

        // 1. Suppress update warning red-dot badge check (azn.b()Z).
        val redDot = UpdateRedDotFingerprint.method
        check(redDot.implementation!!.registerCount >= 1)
        val redDotFirst = redDot.implementation!!.instructions.first()
        redDot.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZaloUpdatePromptsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_orig_update_reddot
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_orig_update_reddot", redDotFirst),
        )

        // 2. Suppress native update reminder push/dialog trigger (zyn.a()V).
        val pushNotif = UpdateNotifPushFingerprint.method
        check(pushNotif.implementation!!.registerCount >= 1)
        val pushFirst = pushNotif.implementation!!.instructions.first()
        pushNotif.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZaloUpdatePromptsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_orig_update_push
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_orig_update_push", pushFirst),
        )

        // 3. Suppress server app-update version config ingestion (zyn.c(JSONObject)V).
        val configHandler = UpdateConfigHandlerFingerprint.method
        check(configHandler.implementation!!.registerCount >= 2)
        val configFirst = configHandler.implementation!!.instructions.first()
        configHandler.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZaloUpdatePromptsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_orig_update_config
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_orig_update_config", configFirst),
        )

        // 4. Suppress Play Core in-app update completion popup (ip00.a()V).
        val playComplete = PlayCoreCompleteUpdateFingerprint.method
        check(playComplete.implementation!!.registerCount >= 2)
        val playFirst = playComplete.implementation!!.instructions.first()
        playComplete.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZaloUpdatePromptsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_orig_play_update
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_orig_play_update", playFirst),
        )

        registerHooks(PatchId.HIDE_ZALO_UPDATE_PROMPTS, redDot, pushNotif, configHandler, playComplete)
        attachZaxorSettings("attachHideUpdatePrompts")
    }
}
