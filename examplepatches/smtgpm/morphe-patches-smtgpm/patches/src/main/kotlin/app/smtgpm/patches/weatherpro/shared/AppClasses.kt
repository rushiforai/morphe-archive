/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.weatherpro.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/*
 * Everything the WeatherPro patches rely on in the app, in one place. The app's own classes keep
 * their names (only the libraries are obfuscated), so the patches find them by name. After an app
 * update, check these names first (see docs/weatherpro.md).
 */

private const val APP = "Lcom/mg/android"

/** Starts the SDKs: initTaboola(), setupClaritySDK(). */
internal const val APPLICATION_STARTER = "$APP/appbase/ApplicationStarter;"

/** getIsAdsFreeUser(): true after the "ads free" purchase. */
internal const val USER_SETTINGS = "$APP/appbase/settings/UserSettings;"

/** replaceFragment(Fragment) shows each welcome page; startMainActivity(Boolean) ends them. */
internal const val ONBOARDING_ACTIVITY = "$APP/ui/activities/onboarding/OnboardingActivity;"

/** The welcome page that offers the premium subscription. */
internal const val ONBOARDING_GO_PREMIUM = "$APP/ui/fragments/onboarding/OnboardingFragmentGoPremium;"

/** Welcome pages with one button that only moves on to the next page. */
internal val ONBOARDING_INFO_PAGES = listOf(
    // "Welcome to the brand-new WeatherPro app!", button "Alright, lets go!"
    "$APP/ui/fragments/onboarding/OnboardingFragmentWelcome;",
    // "Fresh Interface and Modern Maps", button "Got it"
    "$APP/ui/fragments/onboarding/OnboardingFragmentNewInterface;",
)

/** shouldShowPromotions(PromotionObject) filters the promotion cards sent by WeatherPro's server. */
internal const val HOME_PRESENTER = "$APP/ui/fragments/home/mainfragment/HomeFragmentPresenter;"

/** The method [name] of [type], with [parameterCount] parameters if given. */
internal fun BytecodePatchContext.method(type: String, name: String, parameterCount: Int? = null): MutableMethod =
    mutableClassDefBy(type).methods.firstOrNull {
        it.name == name && it.implementation != null &&
            (parameterCount == null || it.parameterTypes.size == parameterCount)
    } ?: throw PatchException("$type.$name not found")

/**
 * Fails unless the (instance) method has [count] local registers, so v0 to v(count - 1) can be
 * used at its start.
 */
internal fun MutableMethod.requireLocalRegister(count: Int = 1): MutableMethod = apply {
    val parameterRegisters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L } + 1
    if ((implementation?.registerCount ?: 0) - parameterRegisters < count) {
        throw PatchException("$definingClass.$name has fewer than $count local registers")
    }
}

/** Makes the method [name] of [type] return at once, with [value] for a boolean method. */
internal fun BytecodePatchContext.returnEarly(type: String, name: String, value: Boolean? = null) {
    val method = method(type, name, parameterCount = 0)
    val expected = if (value == null) "V" else "Z"
    if (method.returnType != expected) {
        throw PatchException("$type.$name returns ${method.returnType}, expected $expected")
    }
    method.requireLocalRegister().addInstructions(
        0,
        when (value) {
            null -> "return-void"
            else -> """
                const/4 v0, ${if (value) "0x1" else "0x0"}
                return v0
            """
        },
    )
}
