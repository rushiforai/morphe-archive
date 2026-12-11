/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.weatherpro.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.smtgpm.patches.weatherpro.shared.Constants.COMPATIBILITY_WEATHERPRO
import app.smtgpm.patches.weatherpro.shared.HOME_PRESENTER
import app.smtgpm.patches.weatherpro.shared.ONBOARDING_ACTIVITY
import app.smtgpm.patches.weatherpro.shared.ONBOARDING_GO_PREMIUM
import app.smtgpm.patches.weatherpro.shared.method
import app.smtgpm.patches.weatherpro.shared.requireLocalRegister

/**
 * Removes the "Go Premium" page and cards that show up without asking:
 *
 * - The last welcome page: when OnboardingActivity.replaceFragment is asked for the Go Premium
 *   page, it opens the home screen instead, as the page's "Not yet" button does
 *   (startMainActivity(false); true would open the Go Premium screen over it).
 * - The promotion cards that WeatherPro's server adds to the home screen:
 *   HomeFragmentPresenter.shouldShowPromotions returns false.
 *
 * The Go Premium screen still opens from "Premium Status" and from a tap on a locked feature.
 */
@Suppress("unused")
val hidePremiumPromotionsPatch = bytecodePatch(
    name = "Hide Go Premium promotions",
    description = "Removes the Go Premium page at the end of the welcome pages " +
        "and the promotion cards of the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERPRO)

    execute {
        // Fails here, not at run time, if startMainActivity is renamed.
        method(ONBOARDING_ACTIVITY, "startMainActivity", parameterCount = 1)

        val replaceFragment = method(ONBOARDING_ACTIVITY, "replaceFragment", parameterCount = 1)
            .requireLocalRegister()
        replaceFragment.addInstructionsWithLabels(
            0,
            """
                instance-of v0, p1, $ONBOARDING_GO_PREMIUM
                if-eqz v0, :show
                const/4 v0, 0x0
                invoke-virtual { p0, v0 }, $ONBOARDING_ACTIVITY->startMainActivity(Z)V
                return-void
            """,
            ExternalLabel("show", replaceFragment.getInstruction(0)),
        )

        method(HOME_PRESENTER, "shouldShowPromotions", parameterCount = 1).requireLocalRegister().addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
