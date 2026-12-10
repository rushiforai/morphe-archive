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

private object ZCloudTabMeRedDotFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        string("ZCLOUD_RED_DOT_TAB_ME_MIGRATE_SHOW_TIME_"),
        string("ZCLOUD_RED_DOT_ITEM_TAB_ME_MIGRATE_SHOWN_TIME_"),
    ),
)

private object ZCloudRemindSheetFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z", "Z", "Z", "Lcom/zing/zalo/zalocloud/remind/ZCloudRemindTabMeSession;"),
    filters = listOf(
        string("SMLZCloudRemindTabMe"),
        string("home: show remind sheet for "),
    ),
)

@Suppress("unused")
val hideZCloudPromptsPatch = patch(
    name = "Hide zCloud prompts",
    description = "Opt-in toggle in Zaxor Settings to hide zCloud upgrade/migration reminder sheets and Personal-tab red dots.",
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
        registerApplied(PatchId.HIDE_ZCLOUD_PROMPTS)

        check(ZCloudTabMeRedDotFingerprint.matchAll(1..1).size == 1)
        val redDotMethod = ZCloudTabMeRedDotFingerprint.method
        val redDotImpl = redDotMethod.implementation!!
        check(redDotImpl.registerCount - 1 >= 1) {
            "Hide zCloud prompts: ${redDotMethod.definingClass}->${redDotMethod.name} lacks a free local register"
        }
        redDotMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZCloudPromptsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_zcloud_red_dot
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_zcloud_red_dot", redDotImpl.instructions.first()),
        )

        check(ZCloudRemindSheetFingerprint.matchAll(1..1).size == 1)
        val remindMethod = ZCloudRemindSheetFingerprint.method
        val remindImpl = remindMethod.implementation!!
        val remindParamSlots = 1 + remindMethod.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        }
        check(remindImpl.registerCount - remindParamSlots >= 1) {
            "Hide zCloud prompts: ${remindMethod.definingClass}->${remindMethod.name} lacks a free local register"
        }
        remindMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZCloudPromptsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_zcloud_remind
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_allow_zcloud_remind", remindImpl.instructions.first()),
        )

        registerHooks(PatchId.HIDE_ZCLOUD_PROMPTS, redDotMethod, remindMethod)
        attachZaxorSettings("attachHideZCloudPrompts")
    }
}
