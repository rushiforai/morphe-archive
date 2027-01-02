/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7239
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.topbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.compatibility.Constants.YOUTUBE_PACKAGE_NAME
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.GLASS_TOP_BAR
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.insertLiteralOverride
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/GlassTopBarPatch;"

@Suppress("unused")
val glassTopBarPatch = bytecodePatch(
    name = GLASS_TOP_BAR.title,
    description = GLASS_TOP_BAR.summary,
) {
    dependsOn(sharedExtensionPatch, settingsPatch, versionCheckPatch, resourceMappingPatch)
    val minimumTarget = AppTarget(version = "21.49.00", minSdk = 29)
    compatibleWith(
        Compatibility(
            name = "YouTube",
            packageName = YOUTUBE_PACKAGE_NAME,
            targets = COMPATIBILITY_YOUTUBE.targets.orEmpty().filter { it >= minimumTarget },
        )
    )

    execute {
        // Earlier releases do not consistently extend the Home feed under the status bar.
        if (!is_21_49_or_greater) {
            return@execute printWarn("Glass top bar requires YouTube 21.49 or later; keeping the stock top bar.")
        }

        fun unavailable() = printWarn("Glass top bar: incomplete frosted backdrop hooks; keeping the stock top bar.")
        if (!hasResourceId(ResourceType.ID, "frosted_top_bar_backdrop") ||
            !hasResourceId(ResourceType.ID, "frosted_top_bar_backdrop_stub")
        ) return@execute unavailable()

        val update = TopBarUpdateFingerprint.matchOrNull() ?: return@execute unavailable()
        val show = FrostedTopBarShowFingerprint.methodOrNull ?: return@execute unavailable()
        val frosted = BrowsePageFrostedTopBarFingerprint.methodOrNull ?: return@execute unavailable()
        val translucent = BrowsePageTranslucentTopBarFingerprint.methodOrNull ?: return@execute unavailable()
        val supported = TopBarBlurSupportedFingerprint.methodOrNull ?: return@execute unavailable()
        val constructor = FrostedTopBarBackdropFingerprint.methodOrNull ?: return@execute unavailable()
        val bounds = FrostedTopBarBoundsFingerprint.matchOrNull() ?: return@execute unavailable()
        val backgrounds = FrostedTopBarBackgroundFingerprint.matchAllOrNull() ?: return@execute unavailable()
        val flags = TopBarFeatureFlagsFingerprint.matchAllOrNull() ?: return@execute unavailable()
        if (backgrounds.size < 2 || frosted.implementation!!.registerCount < 2 ||
            supported.implementation!!.registerCount < 2
        ) return@execute unavailable()

        // Both the scroll update and teardown set the background. Replace every write before adding instructions.
        val setBackground = methodCall(
            smali = "Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V"
        )
        for (match in backgrounds) {
            val method = match.method
            for (index in method.findInstructionIndicesReversed(setBackground)) {
                val call = method.getInstruction<FiveRegisterInstruction>(index)
                method.replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, $EXTENSION_CLASS->" +
                        "setGlassBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V"
                )
            }
        }

        val bottom = bounds.instructionMatches.last()
        val register = (bottom.instruction as OneRegisterInstruction).registerA
        bounds.method.addInstructions(
            bottom.index + 1,
            """
                invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getGlassBottom(I)I
                move-result v$register
            """
        )
        constructor.addInstruction(
            0,
            "invoke-static/range { p3 .. p4 }, $EXTENSION_CLASS->" +
                "setGlassSource(Landroid/view/View;Landroid/view/View;)V"
        )
        update.method.addInstruction(
            update.instructionMatches.first().index,
            "invoke-static { }, $EXTENSION_CLASS->onTopBarChanged()V"
        )
        show.addInstruction(0, "invoke-static { }, $EXTENSION_CLASS->onFrostedTopBarShown()V")

        for (match in flags) {
            val method = match.method
            val indices = method.findInstructionIndicesReversed {
                opcode == Opcode.CONST_WIDE_32 && (this as WideLiteralInstruction).wideLiteral in TOP_BAR_FEATURE_FLAGS
            }
            for (index in indices) {
                val hook = when (method.getInstruction<WideLiteralInstruction>(index).wideLiteral) {
                    FROSTED_TOP_BAR_FLAG -> "useFrostedTopBar"
                    in TOP_BAR_STYLE_FLAGS -> "useTopBarStyle"
                    else -> "useTranslucentTopBar"
                }
                method.insertLiteralOverride(index, "$EXTENSION_CLASS->$hook(Z)Z")
            }
        }

        // Home asks before the page is shown. Keep its native page check, not the shared channel flag.
        frosted.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->isEnabled()Z
                move-result v0
                if-eqz v0, :stock
                invoke-virtual/range { p0 .. p0 }, $translucent
                move-result v0
                return v0
            """,
            ExternalLabel("stock", frosted.getInstruction(0))
        )
        // The in-window effect does not need Android's cross-window blur permission.
        supported.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->isEnabled()Z
                move-result v0
                if-eqz v0, :stock
                return v0
            """,
            ExternalLabel("stock", supported.getInstruction(0))
        )
        setExtensionIsPatchIncluded(EXTENSION_CLASS)
        addPreference(arrayOf("PREFERENCE_SCREEN: GENERAL", "SETTINGS: GLASS_TOP_BAR"), GLASS_TOP_BAR)
    }
}
