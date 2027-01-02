/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.refresh

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.GLASS_REFRESH_INDICATOR
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/GlassRefreshIndicatorPatch;"

@Suppress("unused")
val glassRefreshIndicatorPatch = bytecodePatch(
    name = GLASS_REFRESH_INDICATOR.title,
    description = GLASS_REFRESH_INDICATOR.summary,
) {
    dependsOn(sharedExtensionPatch, settingsPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        val constructor = SwipeRefreshLayoutConstructorFingerprint.matchOrNull()
        val call = constructor?.instructionMatches?.first()?.instruction as? FiveRegisterInstruction
        if (constructor == null || call == null) {
            return@execute printWarn("Glass refresh indicator: refresh circle not found; keeping the stock indicator.")
        }

        constructor.method.addInstruction(
            constructor.instructionMatches.first().index + 1,
            "invoke-static { v${call.registerD} }, $EXTENSION_CLASS->onRefreshIndicatorCreated(Landroid/view/View;)V"
        )
        addPreference(
            arrayOf("PREFERENCE_SCREEN: GENERAL", "SETTINGS: GLASS_REFRESH_INDICATOR"),
            GLASS_REFRESH_INDICATOR
        )
    }
}
