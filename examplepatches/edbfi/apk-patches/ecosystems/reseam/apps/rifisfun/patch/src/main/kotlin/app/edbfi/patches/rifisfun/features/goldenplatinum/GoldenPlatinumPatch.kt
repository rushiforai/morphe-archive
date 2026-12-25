// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.features.goldenplatinum

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.behaviour.rifisfun.platinum.ProScreens
import app.edbfi.behaviour.rifisfun.platinum.ProTexts
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.node
import app.edbfi.patches.shared.rootNode
import app.edbfi.patches.shared.target
import app.reseam.patch.PatchRuntime
import app.reseam.patch.Type
import app.reseam.patch.XmlDocument
import app.reseam.patch.XmlElement
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.opcode
import app.reseam.patch.patch
import app.reseam.patch.points

/**
 * Makes every pro check pass. Synccit and new post notifications need servers that are gone: they stay off, and their
 * settings go.
 */
val goldenPlatinum = patch(RifPatchStrings.goldenplatinum) {
    description(RifPatchStrings.goldenplatinumDescription)
    compatibleWith(rifIsFun)

    execute {
        // `"…redditdonation".equals(packageName)`, whose result is what the check reads.
        val paid = RifMembers.PRO_METHODS.map { method ->
            method.target().points("Compare the package name to the paid build's") {
                invokeVirtual { owner("java.lang.String"); name("equals"); params("java.lang.Object"); returns(Type.Boolean) }
                argument(0) { string(RifMembers.PAID_PACKAGE) }
                then { opcode(Opcode.MOVE_RESULT) }
            }.single().captureAs("paid", Type.Boolean)
        }
        val builtWithAds = RifMembers.GREYS_OUT_PRO.map { method ->
            method.target().points("Read built_with_ads") {
                invokeVirtual { owner("android.content.res.Resources"); name("getBoolean") }
                then { opcode(Opcode.MOVE_RESULT) }
            }.single().captureAs("builtWithAds", Type.Boolean)
        }
        paid.forEach { it.after { capture("paid").assign(bool(true)) } }
        // As in the paid build, the settings screens don't grey out the pro settings while ads are off.
        builtWithAds.forEach { it.after { capture("builtWithAds").assign(bool(false)) } }
        // The free app opened albums only with ads on, so it always slotted ads between the images; with ads off now,
        // the slots would stay "Loading ad…".
        RifMembers.ALBUM_ADAPTER.target().before { whenFalse(thisObject.call(RifMembers.SHOWS_ALBUM_ADS.target())) { returnValue(param(1)) } }
        // synccit.com no longer answers (Cloudflare 522); rifnotifier.talklittle.com has no address. The new post
        // setting goes off too, so a new push token doesn't subscribe again and the drawer shows no notify badge.
        for (check in listOf(RifMembers.SYNCCIT_ENABLED, RifMembers.NEW_POSTS_ENABLED, RifMembers.NEW_POST_PUSH_AVAILABLE)) check.target().alwaysReturn(false)
        // The theme list stays empty, so the screen asks redditthemes.com for nothing.
        RifMembers.ASK_THEME_SHOP.target().alwaysReturn()
        // rif would crash looking up the rows the settings screens lose.
        RifMembers.SET_UP_SYNCCIT.forEach { setup -> setup.target().points("super's setup") { opcode(Opcode.INVOKE_SUPER) }.single().after { returnVoid() } }
        RifMembers.SET_UP_NOTIFICATIONS.target().points("Check for new post push") {
            calls(RifMembers.NEW_POST_PUSH_AVAILABLE.target())
            then { opcode(Opcode.MOVE_RESULT) }
        }.single().captureAs("available", Type.Boolean).after { capture("available").assign(bool(true)) }
        editSettings()
    }
}

/** Removes and rewords rif's settings and hides the theme screen's shop. */
private fun PatchRuntime.editSettings() {
    val requiresAds = resources.names("string").mapNotNull { name ->
        resources.getString(name)?.let(ProTexts::withoutRequiresAds)?.let { name to it }
    }
    check(requiresAds.size == ProTexts.REQUIRE_ADS) { "Expected ${ProTexts.REQUIRE_ADS} settings that say they need ads on, found ${requiresAds.size}" }
    (requiresAds + listOf("pref_ads_enabled" to ProTexts.ADS_TITLE, "pref_ads_enabled_summary" to ProTexts.ADS_SUMMARY)).forEach { (name, text) ->
        check(resources.setString(name, text)) { "No string $name" }
    }
    ProScreens.SCREENS.forEach { name -> resources.editXml("xml", name) { ProScreens.edit(name, rootNode()) } }
    resources.editXml("layout", "theme_activity") { ProScreens.SHOP_VIEWS.forEach { ProScreens.hideShopView(withId(viewId(it)).node()) } }
    resources.editXml("menu", "themeshop") { ProScreens.hideShopRefresh(withId(viewId(ProScreens.SHOP_REFRESH)).node()) }
}

private fun PatchRuntime.viewId(name: String) = checkNotNull(resources.id("id", name)) { "No id $name" }

private fun XmlDocument.withId(id: UInt): XmlElement {
    val reference = "@0x" + id.toString(16).padStart(8, '0')
    return findByAttribute("android:id", reference).singleOrNull() ?: error("Expected one element with id $reference")
}
