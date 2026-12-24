// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.ultra.PurchaseSite
import app.edbfi.behaviour.syncforreddit.ultra.RemoteFlag
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.reseam.patch.MethodTarget
import app.reseam.patch.PointTarget
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.buildInstructions
import app.reseam.patch.dex.opcode
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.methods
import app.reseam.patch.points

private const val SHARED_PREFERENCES = "android.content.SharedPreferences"
private const val MANAGE_CARD = "ultra_manage_preference"
private const val RESET_BUTTON = "com.laurencedawson.reddit_sync.ui.preferences.custom.ultra.UltraResetPreference"

private val ultraHelper = klass("Sync Ultra helper") { sourceFile("UltraHelper.java") }

/** Whether the app holds a Play purchase token for Ultra. */
private val hasPurchase = methods("Check for a stored Ultra purchase") {
    inClass(ultraHelper)
    flags(AccessFlags.PUBLIC or AccessFlags.STATIC)
    params()
    returns(Type.Boolean)
    calls {
        owner(SHARED_PREFERENCES)
        name("contains")
        params(Type.String)
        returns(Type.Boolean)
    }
}.single()

/** `UltraHelper.isUltra()`, the check every Ultra feature asks: it only returns the purchase check. */
private val isUltra = methods("Check for Sync Ultra") { calls(hasPurchase) }.single()

/** A Firebase Remote Config flag's getter, which reads the app's copy of the flag. */
private fun remoteFlag(key: String) = methods("Read the $key Remote Config flag") {
    strings("RemoteConfigHelper", key)
    flags(AccessFlags.PUBLIC or AccessFlags.STATIC)
    params()
    returns(Type.Boolean)
    calls {
        owner(SHARED_PREFERENCES)
        name("getBoolean")
        params(Type.String, Type.Boolean)
        returns(Type.Boolean)
    }
}.single()

/** The one method of the class compiled from [sourceFile] that holds every one of [strings]. */
private fun methodIn(sourceFile: String, vararg strings: String) =
    methods("The ${sourceFile.removeSuffix(".java")} method with ${strings.joinToString()}") {
        inClass(klass("The $sourceFile class with ${strings.joinToString()}") {
            sourceFile(sourceFile)
            strings(*strings)
        })
        strings(*strings)
    }.single()

private val purchaseSites = PurchaseSite.ALL.map { methodIn(it.sourceFile, *it.literals.toTypedArray()) to it.checks }

/** Draws a `translate` link as its badge. */
private val translateBadge = methodIn("SyncHtmlToSpannedConverter.java", *TranslationCredit.BADGES.toTypedArray())

/** The Manage card's request for the subscription, a Firebase function on Sync's servers. */
private val subscriptionRequest = methodIn("UltraManagePreference.java", "getSubscriptionInformationCallable")

/** The Ultra page showing its cloud section, the one place a preference's visibility setter is called by key. */
internal val cloudSectionVisibility = ultraSettings.points("Show the Ultra cloud section") {
    string(UltraScreens.SUBSCRIBER_SECTION)
    then {
        invokeVirtual {
            params("java.lang.CharSequence")
            returns(PREFERENCE)
        }
        argument(1) { string(UltraScreens.SUBSCRIBER_SECTION) }
    }
    then { opcode(Opcode.MOVE_RESULT_OBJECT) }
    then {
        invokeVirtual {
            owner(PREFERENCE)
            params(Type.Boolean)
            returns(Type.Void)
        }
        argument(0) { resultOf(PREFERENCE) }
    }
}.single()

/** `Preference.setVisible(boolean)`, renamed by R8. */
internal val setPreferenceVisible = cloudSectionVisibility.callee("Set a preference's visibility")

/**
 * Makes every Ultra feature run, as in Morphe: `isUltra()` passes, and the sites that need Sync's servers ask the
 * purchase check instead, so they keep meaning "bought". The Ultra page shows the Manage card and the debug Reset
 * button only after a purchase.
 */
internal fun unlockUltra() {
    val helper = ultraHelper.descriptor
    check(isUltra.owner == helper && hasPurchase.owner == helper) { "Expected the Ultra check beside the purchase check" }
    check(isUltra.method.instructions.map { it.opcode } == listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN)) {
        "UltraHelper's Ultra check does more than return the purchase check"
    }
    check(isUltra.parameterTypes.isEmpty() && isUltra.returnType == Type.Boolean) { "Unexpected Ultra check" }
    val flags = RemoteFlag.ALL.map { remoteFlag(it.key) to it.value }

    val checks = purchaseSites.flatMap { (site, count) ->
        site.points("Ask for Sync Ultra") { calls(isUltra) }.all.also {
            check(it.size == count) { "Expected $count Ultra checks in ${site.descriptor}, found ${it.size}" }
        }
    }

    check(
        subscriptionRequest.parameterTypes.isEmpty() && subscriptionRequest.returnType == Type.Void &&
            !subscriptionRequest.method.isStatic
    ) { "Unexpected Manage card subscription request" }

    val findPreference = cloudSectionVisibility.previous {
        invokeVirtual {
            params("java.lang.CharSequence")
            returns(PREFERENCE)
        }
    }.callee("Find a preference by key")
    val resetKey = ultraSettings.field("UltraResetPreference's key") {
        owner(RESET_BUTTON)
        type(Type.String)
    }
    ultraSettings.points("Find the Manage card") { string(MANAGE_CARD) }.all.also {
        check(it.isNotEmpty()) { "The Ultra page no longer looks up its Manage card" }
    }

    isUltra.alwaysReturn(true)
    flags.forEach { (flag, value) -> flag.alwaysReturn(value) }
    checks.forEach { it.callInstead(hasPurchase) }
    // An empty image fails in Glide without a request; translations here end in plain text instead.
    TranslationCredit.BADGES.forEach { url -> check(translateBadge.method.replaceAllStrings(url, "") == 1) }
    subscriptionRequest.before { whenFalse(call(hasPurchase)) { returnVoid() } }
    // The card names a subscription and the button revokes a purchase.
    ultraSettings.after {
        val bought = call(hasPurchase)
        thisObject.call(findPreference, string(MANAGE_CARD)).call(setPreferenceVisible, bought)
        thisObject.call(findPreference, staticField(resetKey)).call(setPreferenceVisible, bought)
    }
}

/** Replaces the call at this point with a call to [instead], a static method with the same prototype. */
private fun PointTarget.callInstead(instead: MethodTarget) {
    // As redirectTo does for an extension: the registers stay, and the instruction keeps its branches and anchors.
    method.method.replaceInstruction(index, buildInstructions { invokeStatic(instead.owner, instead.name, instead.proto) }.single())
}
