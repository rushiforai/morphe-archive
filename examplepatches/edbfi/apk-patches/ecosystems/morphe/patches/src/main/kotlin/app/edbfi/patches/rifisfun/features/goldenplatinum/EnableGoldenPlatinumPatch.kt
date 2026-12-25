// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.features.goldenplatinum

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.behaviour.rifisfun.platinum.ProScreens
import app.edbfi.behaviour.rifisfun.platinum.ProTexts
import app.edbfi.behaviour.xml.dom.DomNode
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.alwaysReturn
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.each
import app.edbfi.patches.shared.editXml
import app.edbfi.patches.shared.elements
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.localRegisters
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.smali
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Document
import org.w3c.dom.Element

@Suppress("unused")
val enableGoldenPlatinumPatch =
    catalogPatch(Catalog.GOLDENPLATINUM) {
        compatibleWith(RIF_IS_FUN)

        execute {
            unlockFeatures()
            skipRetiredRows()
            // The theme list stays empty, so the screen asks redditthemes.com for nothing.
            RifMembers.ASK_THEME_SHOP.mutable().alwaysReturn()

            document("res/values/strings.xml").use { strings ->
                val requiresAds = strings.elements("string").mapNotNull { text -> ProTexts.withoutRequiresAds(text.textContent)?.let { text to it } }
                if (requiresAds.size != ProTexts.REQUIRE_ADS) throw PatchException("Expected ${ProTexts.REQUIRE_ADS} settings that say they need ads on, found ${requiresAds.size}")
                requiresAds.forEach { (text, rest) -> text.textContent = rest }
                strings.named("string", "pref_ads_enabled").textContent = ProTexts.ADS_TITLE
                strings.named("string", "pref_ads_enabled_summary").textContent = ProTexts.ADS_SUMMARY
            }
            for (name in ProScreens.SCREENS) editXml("res/xml/$name.xml") { ProScreens.edit(name, it) }
            document("res/layout/theme_activity.xml").use { themes -> ProScreens.SHOP_VIEWS.forEach { ProScreens.hideShopView(DomNode(themes.withId(it))) } }
            document("res/menu/themeshop.xml").use { ProScreens.hideShopRefresh(DomNode(it.withId(ProScreens.SHOP_REFRESH))) }
        }
    }

/** Makes every pro check pass. Synccit and new post notifications need servers that are gone: they stay off. */
private fun unlockFeatures() {
    // `"…redditdonation".equals(packageName)` becomes the literal compared to itself: true.
    val equals = methodCall("Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
    for (member in RifMembers.PRO_METHODS) {
        val method = member.mutable()
        val literal = method.only("comparison to the paid package", string(RifMembers.PAID_PACKAGE))
        val receiver = method.registers(literal).first()
        // R8 loads the literal right before the comparison, or before the getPackageName() call and its result.
        val comparison = method.each(equals).filter { it in literal + 1..literal + 3 && method.registers(it).first() == receiver }
            .one("comparison to the paid package in $member")
        method.replace(comparison, "invoke-virtual { v$receiver, v$receiver }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
    }
    // As in the paid build, the settings screens don't grey out the pro settings while ads are off.
    for (member in RifMembers.GREYS_OUT_PRO) {
        val method = member.mutable()
        val result = method.only(
            "read of built_with_ads",
            methodCall(definingClass = "Landroid/content/res/Resources;", name = "getBoolean"),
            opcode(Opcode.MOVE_RESULT),
        ) + 1
        method.setResult(result, false)
    }
    // The free app opened albums only with ads on, so it always slotted ads between the images; with ads off now,
    // the slots would stay "Loading ad…". The method has no register of its own, and first overwrites its unused Activity
    // parameter, p1: the check can use that.
    val adapter = RifMembers.ALBUM_ADAPTER.mutable()
    if (0 !in adapter.each(opcode(Opcode.NEW_INSTANCE)) || adapter.registers(0).first() != adapter.localRegisters() + 1) {
        throw PatchException("${RifMembers.ALBUM_ADAPTER} doesn't start by overwriting its Activity parameter")
    }
    adapter.insert(
        0,
        """
            invoke-direct { p0 }, ${RifMembers.SHOWS_ALBUM_ADS.smali()}
            move-result p1
            if-nez p1, :original
            return-object p2
        """,
    )
    // synccit.com no longer answers (Cloudflare 522); rifnotifier.talklittle.com has no address. The new post setting
    // goes off too, so a new push token doesn't subscribe again and the drawer shows no notify badge.
    for (check in listOf(RifMembers.SYNCCIT_ENABLED, RifMembers.NEW_POSTS_ENABLED, RifMembers.NEW_POST_PUSH_AVAILABLE)) check.mutable().alwaysReturn(false)
}

private fun Document.named(
    tag: String,
    name: String,
): Element {
    val found = elements(tag).filter { it.getAttribute("name") == name }
    return found.one("$tag $name")
}

private fun Document.withId(id: String): Element {
    val found = elements("*").filter { it.getAttribute("android:id").substringAfter('/') == id }
    return found.one("element with id $id")
}

/** Skips rif's lookups of the rows [ProScreens] removes, which would crash without them. */
private fun skipRetiredRows() {
    for (member in RifMembers.SET_UP_SYNCCIT) {
        val method = member.mutable()
        method.insert(method.only("super's setup", opcode(Opcode.INVOKE_SUPER)) + 1, "return-void")
    }
    val setup = RifMembers.SET_UP_NOTIFICATIONS.mutable()
    setup.setResult(setup.only("check for new post push", callOf(RifMembers.NEW_POST_PUSH_AVAILABLE), opcode(Opcode.MOVE_RESULT)) + 1, true)
}

/** Makes the read of a call's boolean result at [index] a constant [value]. */
private fun MutableMethod.setResult(
    index: Int,
    value: Boolean,
) {
    val register = registers(index).first()
    replace(index, "const${if (register <= 15) "/4" else "/16"} v$register, ${if (value) "0x1" else "0x0"}")
}
