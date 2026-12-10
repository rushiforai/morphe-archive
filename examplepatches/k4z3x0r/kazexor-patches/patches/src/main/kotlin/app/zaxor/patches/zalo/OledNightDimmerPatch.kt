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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val oledNightDimmerPatch = patch(
    name = "OLED night dimmer",
    description = "Per-app OLED ultra-dimmer & warm amber blue-light filter scoped strictly to Zalo Activities with zero overlay permissions, safety-capped dim intensity (max 75%), optional 22:00-06:00 night schedule, and instant live preview.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.01", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.OLED_NIGHT_DIMMER, selfReportedHook = true)
        val attach = mainApplicationAttachBaseContext()
        var insertIndex = attachBaseContextSuperIndex(attach) + 1
        if ((attach.implementation!!.instructions.getOrNull(insertIndex) as? ReferenceInstruction)
                ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
            insertIndex++
        }
        attach.addInstructions(
            insertIndex,
            "invoke-static {p0}, $OLED_NIGHT_DIMMER->install(Landroid/content/Context;)V",
        )
        registerTouched(PatchId.OLED_NIGHT_DIMMER, attach)
        attachZaxorSettings("attachOledNightDimmer")
    }
}
