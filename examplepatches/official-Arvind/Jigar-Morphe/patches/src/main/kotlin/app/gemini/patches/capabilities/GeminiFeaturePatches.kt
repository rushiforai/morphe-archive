/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gemini.patches.capabilities

import app.gemini.patches.settings.geminiNativeSettingsPatch
import app.gemini.patches.shared.Constants
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val hideDisclaimerBanners = bytecodePatch {
    dependsOn(geminiCapabilityHook)
    execute {
        val targets = setOf(
            "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/common/disclaimerbanner/DisclaimerBannerView;",
            "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/common/disclaimerbanner/PuntDisclaimerView;",
        )
        classDefForEach { def ->
            if (def.type !in targets) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            mutable.methods.filter {
                it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }.forEach { method ->
                method.addInstructions(
                    0,
                    "invoke-static {p0}, Lapp/jigar/extension/GeminiSettingsInjector;->maybeHideBanner(Landroid/view/View;)V",
                )
            }
        }
    }
}

val geminiWebFeaturesPatch = bytecodePatch(
    name = "Unlock Gemini web features",
    description = "Unlocks Canvas, Deep Research, Deep Zoom, Scheduled Actions, Projects, Storybook, Learning Mode, Temp Chat, Keep, and Agent Mode.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(geminiCapabilityHook, menuPatch, geminiNativeSettingsPatch, menuFlagPatch("app.jigar.menu.geminiweb"))
    execute { }
}

val geminiAllRegionsPatch = bytecodePatch(
    name = "Unlock all-region features (Gemini)",
    description = "Enables Memory Page, Saved Info, LLM/NotebookLM Import, Gems & Skills, Live Translation, and clears region/upload restrictions.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(geminiCapabilityHook, menuPatch, geminiNativeSettingsPatch, menuFlagPatch("app.jigar.menu.geminiregion"))
    execute { }
}

val geminiMediaGenPatch = bytecodePatch(
    name = "Unlock media generation tools (Gemini)",
    description = "Enables Image templates, Video Gen, Music Gen, Audio Overview, Podcasts, Video Trimmer, and creative editing tools.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(geminiCapabilityHook, menuPatch, geminiNativeSettingsPatch, menuFlagPatch("app.jigar.menu.geminimedia"))
    execute { }
}

val geminiModePickerPatch = bytecodePatch(
    name = "Unlock mode picker (Gemini)",
    description = "Shows the model/mode picker in both the chat header and input bar on mobile.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(geminiCapabilityHook, menuPatch, geminiNativeSettingsPatch, menuFlagPatch("app.jigar.menu.geminimodepicker"))
    execute { }
}

val geminiCleanUiPatch = bytecodePatch(
    name = "Hide disclaimers and upsells (Gemini)",
    description = "Hides bottom AI disclaimer banners, Google One / Workspace upgrade prompts, and deprecation banners.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(
        geminiCapabilityHook,
        hideDisclaimerBanners,
        menuPatch,
        geminiNativeSettingsPatch,
        menuFlagPatch("app.jigar.menu.geminiclean"),
    )
    execute { }
}
