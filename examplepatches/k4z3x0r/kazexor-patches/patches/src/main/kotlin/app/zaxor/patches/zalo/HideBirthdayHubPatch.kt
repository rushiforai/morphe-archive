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

// Gates Birthday Hub and all Contact-tab birthday red dots (a/b/d all delegate to c() first).
private object BirthdayHubEnableFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("features@contacttab@enable_birthday_hub")),
)

// Gates the daily "new birthday today" reminder notification.
private object BirthdayTodayNotiFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("LAST_TIME_SHOW_NOTI_NEW_BIRTHDAY_TODAY_")),
)

@Suppress("unused")
val hideBirthdayHubPatch = patch(
    name = "Hide Birthday hub",
    description = "Opt-in toggle in Zaxor Settings to hide the Birthday hub, Contacts birthday red dots, and daily birthday reminder notifications.",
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
        registerApplied(PatchId.HIDE_BIRTHDAY_HUB)
        val targets = listOf(
            BirthdayHubEnableFingerprint,
            BirthdayTodayNotiFingerprint,
        ).map { fp ->
            check(fp.matchAll(1..1).size == 1)
            fp.method
        }
        targets.forEachIndexed { idx, method ->
            val impl = method.implementation!!
            check(impl.registerCount >= 1)
            val first = impl.instructions.first()
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZAXOR_EXTRAS->isBirthdayHubHidden()Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_birthday_$idx
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_allow_birthday_$idx", first),
            )
        }
        registerHooks(PatchId.HIDE_BIRTHDAY_HUB, *targets.toTypedArray())
        attachZaxorSettings("attachHideBirthdayHub")
    }
}
