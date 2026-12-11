/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.weatherpro.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.weatherpro.shared.Constants.COMPATIBILITY_WEATHERPRO
import app.smtgpm.patches.weatherpro.shared.ONBOARDING_INFO_PAGES
import app.smtgpm.patches.weatherpro.shared.requireLocalRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIEW_DATA_BINDING = "Landroidx/databinding/ViewDataBinding;"

/**
 * The first launch (and the first launch after an update) shows two information pages with one
 * button each: "Welcome to the brand-new WeatherPro app!" ("Alright, lets go!") and "Fresh
 * Interface and Modern Maps" ("Got it"). Each page sets up its view in initFragmentParamsAndView,
 * which the patch changes in two places:
 *
 * - At the start, the page's view is made invisible, so the page is never seen: only the
 *   background that all welcome pages share shows for an instant.
 * - Right after the button's click listener is set, the button is clicked, so the app moves on to
 *   its next step as if it was tapped (the app keeps deciding which page comes next).
 *
 * The location pages in between are kept.
 */
@Suppress("unused")
val skipWelcomePagesPatch = bytecodePatch(
    name = "Skip welcome pages",
    description = "Skips the \"Welcome to the brand-new WeatherPro app!\" and " +
        "\"Fresh Interface and Modern Maps\" pages of the first launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERPRO)

    execute {
        ONBOARDING_INFO_PAGES.forEach { page ->
            // initFragmentParamsAndView(<page's binding>); a bridge method takes ViewDataBinding.
            val setUp = mutableClassDefBy(page).methods.firstOrNull {
                it.name == "initFragmentParamsAndView" && it.implementation != null &&
                    it.parameterTypes.singleOrNull()?.toString() != VIEW_DATA_BINDING
            } ?: throw PatchException("$page.initFragmentParamsAndView not found")

            val index = setUp.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "setOnClickListener"
            }
            if (index < 0) throw PatchException("$page: setOnClickListener call not found")
            val button = (setUp.instructions[index] as FiveRegisterInstruction).registerC

            setUp.addInstruction(index + 1, "invoke-virtual { v$button }, Landroid/view/View;->performClick()Z")

            // p1 is the page's data binding; View.INVISIBLE = 4.
            setUp.requireLocalRegister(2).addInstructions(
                0,
                """
                    invoke-virtual { p1 }, $VIEW_DATA_BINDING->getRoot()Landroid/view/View;
                    move-result-object v0
                    const/4 v1, 0x4
                    invoke-virtual { v0, v1 }, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }
    }
}
