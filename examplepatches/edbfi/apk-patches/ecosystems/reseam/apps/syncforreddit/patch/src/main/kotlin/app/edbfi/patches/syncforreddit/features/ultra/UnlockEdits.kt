// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.behaviour.syncforreddit.ultra.PurchaseSite
import app.edbfi.behaviour.syncforreddit.ultra.RemoteFlag
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.edbfi.patches.shared.target
import app.reseam.patch.MethodTarget
import app.reseam.patch.PointTarget
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.buildInstructions
import app.reseam.patch.points

/**
 * Makes every Ultra feature run, as in Morphe: `isUltra()` passes, and the sites that need Sync's servers ask the
 * purchase check instead, so they keep meaning "bought". The Ultra page shows the Manage card and the debug Reset
 * button only after a purchase.
 */
internal fun unlockUltra() {
    val hasPurchase = UltraMembers.HAS_PURCHASE.target()
    val isUltra = UltraMembers.IS_ULTRA.target()
    val checks = PurchaseSite.ALL.flatMap { site ->
        site.method.target().points("Ask for Sync Ultra") { calls(isUltra) }.all.also {
            check(it.size == site.checks) { "Expected ${site.checks} Ultra checks in ${site.method}, found ${it.size}" }
        }
    }

    isUltra.alwaysReturn(true)
    RemoteFlag.ALL.forEach { it.getter.target().alwaysReturn(it.value) }
    checks.forEach { it.callInstead(hasPurchase) }
    // An empty image fails in Glide without a request; translations here end in plain text instead.
    TranslationCredit.BADGES.forEach { url -> check(SyncMembers.RENDER_HTML.target().method.replaceAllStrings(url, "") == 1) }
    UltraMembers.SUBSCRIPTION_REQUEST.target().before { whenFalse(call(hasPurchase)) { returnVoid() } }
    // The card names a subscription and the button revokes a purchase.
    val findPreference = UltraMembers.FIND_PREFERENCE.target()
    val setVisible = UltraMembers.SET_VISIBLE.target()
    UltraMembers.SET_UP_ULTRA.target().after {
        val bought = call(hasPurchase)
        thisObject.call(findPreference, string(UltraScreens.MANAGE_CARD)).call(setVisible, bought)
        thisObject.call(findPreference, staticField(UltraMembers.RESET_KEY.target())).call(setVisible, bought)
    }
}

/** Replaces the call at this point with a call to [instead], a static method with the same prototype. */
private fun PointTarget.callInstead(instead: MethodTarget) {
    // As redirectTo does for an extension: the registers stay, and the instruction keeps its branches and anchors.
    method.method.replaceInstruction(index, buildInstructions { invokeStatic(instead.owner, instead.name, instead.proto) }.single())
}
