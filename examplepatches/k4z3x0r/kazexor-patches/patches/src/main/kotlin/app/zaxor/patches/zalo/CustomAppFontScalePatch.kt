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

private object AppFontSizeRatioFingerprint : Fingerprint(
    returnType = "F",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("APP_FONT_SIZE_RATIO")),
)

private object OsFontSyncEnabledFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        string("SETTING_SYNC_FONT_SIZE_OS_\${UserID}"),
        string("APPLY_SYNC_FONT_SIZE_OS_\${UserID}"),
    ),
    custom = { method, _ -> method.implementation!!.instructions.count() <= 30 },
)

@Suppress("unused")
val customAppFontScalePatch = patch(
    name = "Custom app font scale",
    description = "Opt-in preset selector in Zaxor Settings (89%–160%) to override Zalo's global font scale ratio independently of Android system font size.",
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
        registerApplied(PatchId.CUSTOM_APP_FONT_SCALE)
        check(AppFontSizeRatioFingerprint.matchAll(1..1).size == 1)
        check(OsFontSyncEnabledFingerprint.matchAll(1..1).size == 1)

        val ratioMethod = AppFontSizeRatioFingerprint.method
        val ratioImpl = ratioMethod.implementation!!
        check(ratioImpl.registerCount >= 2) { "APP_FONT_SIZE_RATIO method needs at least 2 local registers" }

        ratioMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->customAppFontScaleOrZero()F
                move-result v0
                const/4 v1, 0x0
                cmpl-float v1, v0, v1
                if-lez v1, :zaxor_stock_font_scale
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_font_scale", ratioImpl.instructions.first()),
        )

        // When a custom scale preset is selected, disable Zalo's "Sync with OS font size" branch
        // so MainApplication takes the APP_FONT_SIZE_RATIO path even if OS sync was turned on.
        val syncMethod = OsFontSyncEnabledFingerprint.method
        val syncImpl = syncMethod.implementation!!
        check(syncImpl.registerCount >= 2) { "OS font sync check method needs at least 2 local registers" }

        syncMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->customAppFontScaleOrZero()F
                move-result v0
                const/4 v1, 0x0
                cmpl-float v1, v0, v1
                if-lez v1, :zaxor_stock_os_font_sync
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_os_font_sync", syncImpl.instructions.first()),
        )

        registerHooks(PatchId.CUSTOM_APP_FONT_SCALE, ratioMethod, syncMethod)
        attachZaxorSettings("attachCustomAppFontScale")
    }
}
