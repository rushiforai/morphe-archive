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

private object NotificationRulesPostFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("com.zing.zalo.intent.action.OPEN_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_AUTO_CANCEL"),
    ),
)

@Suppress("unused")
val notificationRulesPatch = patch(
    name = "Notification rules",
    description = "Opt-in keyword and sender allow/block notification filter engine with Vietnamese diacritic-insensitive matching. Allow rules override block rules and active calls are never muted.",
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
        registerApplied(PatchId.NOTIFICATION_RULES)
        check(NotificationRulesPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationRulesPostFingerprint.method
        registerHooks(PatchId.NOTIFICATION_RULES, post)
        attachZaxorSettings("attachNotificationRules")
    }

    // Insert at index 0 in finalize so Notification Rules always runs BEFORE Notification Cooldown
    // and Notification History (blocked notifications never trip cooldown or pollute history).
    finalize {
        val post = NotificationRulesPostFingerprint.method
        check(post.implementation!!.registerCount >= 5)
        val first = post.implementation!!.instructions.first()
        post.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p2}, $NOTIFICATION_RULES->shouldBlockNotification(ILandroid/app/Notification;)Z
                move-result v0
                if-eqz v0, :zaxor_notif_rules_allow
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_notif_rules_allow", first),
        )
    }
}
