/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.parameterRegister
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.ui.PIN_CLOSEUP_BASE_MODULE
import app.morphe.patches.pinterest.ui.collapseView
import app.morphe.patches.pinterest.ui.fields
import app.morphe.patches.pinterest.ui.one
import app.morphe.patches.pinterest.ui.optionalTarget
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.ClassDef

/** The component type Pinterest gives the Shop the look section under a pin (#6). Obfuscation leaves enum names alone. */
internal const val SHOP_THE_LOOK_COMPONENT = "STELA_PRODUCTS"

internal fun ClassDef.isShopTheLookModule() = methods.any { method ->
    method.name == "getComponentType" && method.parameterTypes.isEmpty() &&
        method.fields().any { it.name == SHOP_THE_LOOK_COMPONENT }
}

/**
 * The Shop the look section under a pin: its own closeup module, holding the section's title and
 * a carousel of products. Pinterest fills it from the pin itself, not from a feed story, so the
 * feed filter never sees it. Null, with a warning, when a build has no single such module, so the
 * feed part of Hide shopping still applies.
 */
internal fun shopTheLookModule(): MutableClass? {
    val modules = mutableListOf<ClassDef>()
    classDefForEach { if (it.isShopTheLookModule()) modules += it }
    val module = modules.singleOrNull()
    if (module == null) {
        patchLog.warning("Hide shopping: ${modules.size} closeup modules are $SHOP_THE_LOOK_COMPONENT, so Shop the look stays under pins.")
        return null
    }
    var parent = module.superclass
    val visited = mutableSetOf<String>()
    while (parent != PIN_CLOSEUP_BASE_MODULE && parent != null && visited.add(parent)) {
        parent = classDefByOrNull(parent)?.superclass
    }
    if (parent != PIN_CLOSEUP_BASE_MODULE) {
        patchLog.warning("Hide shopping: ${module.type} doesn't build on $PIN_CLOSEUP_BASE_MODULE, so Shop the look stays under pins.")
        return null
    }
    return mutableClassDefBy(module.type)
}

/** What Pinterest's answer with Home's extra tabs calls itself. The class is renamed in every build (`tjm` in 14.47.0). */
internal const val HOME_TABS_ANSWER = "HomeFeedTabsResponse(tabs="

internal const val DEAL_BOARD_HOOK = "$EXTENSION_PACKAGE/ads/Shopping;->withoutDealBoards(Ljava/util/List;)Ljava/util/List;"

private object HomeTabsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(HOME_TABS_ANSWER)),
)

/**
 * The Deal Board (`deal_ads_board`) is a tab Pinterest's server adds to Home beside For you, with no
 * switch of Pinterest's own that takes it out. The answer's one constructor hands its tabs to the
 * extension first thing, so what Home keeps, compares and draws never had the tab.
 */
internal fun installDealBoardTab() {
    val answer = HomeTabsToStringFingerprint.methodOrNull
        ?: throw PatchException("no class describes itself as Home's tabs")
    val constructor = mutableClassDefBy(answer.definingClass).methods.filter { method ->
        method.name == "<init>" && method.implementation != null &&
            method.parameterTypes.count { it.toString() == "Ljava/util/List;" } == 1
    }.one("constructor taking Home's tabs")
    val tabs = constructor.parameterRegister(constructor.parameterTypes.indexOfFirst { it.toString() == "Ljava/util/List;" })
    constructor.addInstructions(
        0,
        """
            invoke-static/range { $tabs .. $tabs }, $DEAL_BOARD_HOOK
            move-result-object $tabs
        """,
    )
}

@Suppress("unused")
val hideShoppingPatch = patch(
    name = "Hide shopping and product pins",
    description = "Hides shoppable pins, shopping stories, other people's shop boards, the Shop the look section under " +
        "a pin and a Deal Board tab on Home. Your own boards stay. A second switch hides pins tagged Paid link. " +
        "Good if you want to browse ideas, not products. Both start off. Turn them on in HushPinterest settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch, feedListHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("hideShopping")
        requireStatusMethod("feedShopping")
        requireStatusMethod("closeupShopping")
        requireStatusMethod("dealBoardTab")
        if (feedListHoldersHooked == 0) throw PatchException("Hide shopping: no list holder was hooked")
        val shopTheLook = shopTheLookModule()
        shopTheLook?.let { collapseView(it, "closeupShopping") }
        enableCapability("feedShopping")
        if (shopTheLook != null) enableCapability("closeupShopping")
        optionalTarget("Hide shopping", "the Deal Board tab on Home") {
            installDealBoardTab()
            enableCapability("dealBoardTab")
        }
        enableStatus("hideShopping")
    }
}
