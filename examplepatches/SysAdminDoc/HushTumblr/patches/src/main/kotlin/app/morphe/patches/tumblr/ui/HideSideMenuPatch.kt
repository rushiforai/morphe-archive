/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.flags.featureSwitchHookPatch
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Hide the side menu"
internal const val SIDE_MENU = "$EXTENSION_PACKAGE/ui/SideMenu;"
private const val ROW_HOOK_SHAPE = "(Ljava/util/List;Ljava/lang/Object;)Z"
internal const val SIDE_MENU_EXPLORE_HOOK = "$SIDE_MENU->explore$ROW_HOOK_SHAPE"
internal const val SIDE_MENU_COMMUNITIES_HOOK = "$SIDE_MENU->communities$ROW_HOOK_SHAPE"
internal const val SIDE_MENU_ACTIVITY_HOOK = "$SIDE_MENU->activity$ROW_HOOK_SHAPE"
internal const val SIDE_MENU_TUMBLRMART_HOOK = "$SIDE_MENU->tumblrMart$ROW_HOOK_SHAPE"
internal const val SIDE_MENU_PREMIUM_HOOK = "$SIDE_MENU->premium$ROW_HOOK_SHAPE"

private const val APP_STRINGS = "Lcom/tumblr/R\$string;"

/** The side menu's first row, Home, whose label only the menu's builder reads. */
internal const val SIDE_MENU_HOME = "side_nav_row_home"

/** The Go Premium row's label, which the builder's own row maker reads. */
internal const val SIDE_MENU_PREMIUM = "side_nav_row_go_premium"

/** The Communities and Activity rows' labels. */
internal const val SIDE_MENU_COMMUNITIES_LABEL = "$CORE_STRINGS->communities_title"
internal const val SIDE_MENU_ACTIVITY_LABEL = "$APP_STRINGS->activity"

/** The rows the builder makes in place, each by the label it reads, with the hook that adds it. */
internal val SIDE_MENU_LABELED_ROWS = listOf(
    "$APP_STRINGS->explore" to SIDE_MENU_EXPLORE_HOOK,
    SIDE_MENU_COMMUNITIES_LABEL to SIDE_MENU_COMMUNITIES_HOOK,
    SIDE_MENU_ACTIVITY_LABEL to SIDE_MENU_ACTIVITY_HOOK,
    "$APP_STRINGS->tumblrmart" to SIDE_MENU_TUMBLRMART_HOOK,
)

/** One `List.add` of the side menu's builder, its index there, the hook that replaces it and its two registers. */
internal class SideMenuSite(val method: MutableMethod, val at: Int, val hook: String, val list: Int, val row: Int)

/**
 * Tumblr 47.3.0.110's new dashboard header comes with a menu button and a side drawer behind the
 * server flag SIDE_NAVIGATION_DRAWER. The drawer lists Explore, Communities, Activity, TumblrMart and
 * Go Premium whatever the tab and TumblrMart switches say (#26).
 *
 * The flag goes in the extension's claim table, so the feature switch hook answers off while the
 * switch is on and the dashboard keeps its classic header. While the menu stays, its builder
 * (`g0k.a` in 47.4.1.100) adds each row with `List.add`; the adds of those five rows go through
 * `SideMenu`, which leaves a row out when the switch that hides that place elsewhere is on.
 */
@Suppress("unused")
val hideSideMenuPatch = bytecodePatch(
    name = PATCH,
    description = "Keeps the dashboard's classic header instead of Tumblr's new one with a menu button. While the" +
        " menu stays, it leaves out the tabs and TumblrMart you've hidden. Starts off. Turn it on in Tumblr settings >" +
        " HushTumblr > Interface.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch, featureSwitchHookPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideSideMenu")
        requireStatusMethod("sideMenuFlags")
        requireStatusMethod("sideMenuRows")
        // Found and checked before any edit, so a refusal leaves the APK as it was.
        val sites = resolveSideMenuRows()
        // Same-size swaps, so every index still holds.
        for (site in sites) site.method.replaceInstruction(site.at, "invoke-static {v${site.list}, v${site.row}}, ${site.hook}")
        enableCapability("sideMenuFlags")
        enableCapability("sideMenuRows")
        enableStatus("hideSideMenu")
    }
}

/**
 * The `List.add` of each hooked row in the side menu's builder, Explore, Communities, Activity,
 * TumblrMart and Go Premium in that order, throwing when the builder is missing or doubled, or when
 * a row isn't added the way the hooks expect.
 *
 * The builder is the one no-argument instance method returning a List that reads [SIDE_MENU_HOME].
 * A row it makes in place reads its label, makes the row and adds the result at once, before the
 * next label is read. Go Premium comes last, from a maker of the builder's own class that reads
 * [SIDE_MENU_PREMIUM].
 */
internal fun BytecodePatchContext.resolveSideMenuRows(): List<SideMenuSite> {
    (SIDE_MENU_LABELED_ROWS.map { it.second } + SIDE_MENU_PREMIUM_HOOK).forEach { requireExtensionHook(PATCH, it) }
    val (owner, builder) = sideMenuBuilder(PATCH)
    val body = builder.instructionList()
    val where = "${builder.definingClass}->${builder.name}"
    val adds = body.indices.filter { body[it].isListAdd() }
    val mutable = mutableOf(builder)

    val labeled = SIDE_MENU_LABELED_ROWS.map { (label, hook) ->
        val read = body.indices.filter { at -> body[at].fieldRef()?.let { "${it.definingClass}->${it.name}" == label } == true }
            .only(PATCH, "$where's read of $label")
        val add = adds.firstOrNull { it > read }
        requireShape(PATCH, add != null, "$where never adds the row it makes from $label")
        requireShape(PATCH, (read + 1 until add!!).none { body[it].readsAnyLabel() },
            "$where reads another row's label before adding the one it makes from $label")
        site(mutable, body, add, hook, where)
    }

    val last = adds.lastOrNull()
    requireShape(PATCH, last != null && last >= 2, "$where adds no row")
    val maker = body[last!! - 2].methodRef()
    // 47.4.1.100's builder holds 20 registers, so it calls the maker through invoke-direct/range.
    requireShape(PATCH, body[last - 2].opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) && maker != null &&
        maker.definingClass == builder.definingClass && maker.parameterTypes.isEmpty(),
        "$where's last row doesn't come from a maker of its own")
    val premiumMaker = owner.methods.singleOrNull { it.name == maker!!.name && it.parameterTypes.isEmpty() && it.returnType == maker!!.returnType }
    requireShape(PATCH, premiumMaker?.instructionList()?.any { it.readsLabel(CORE_STRINGS, SIDE_MENU_PREMIUM) } == true,
        "$where's last row isn't Go Premium")
    val sites = labeled + site(mutable, body, last, SIDE_MENU_PREMIUM_HOOK, where)
    requireShape(PATCH, sites.map { it.at }.zipWithNext().all { (a, b) -> a < b }, "$where doesn't add its rows in the order the hooks expect")
    requireShape(PATCH, sites.map { it.list }.toSet().size == 1, "$where adds its rows to more than one list")
    return sites
}

/** The side menu's rows' builder and its class, found by the Home label only it reads, for [patch]. */
internal fun BytecodePatchContext.sideMenuBuilder(patch: String): Pair<ClassDef, Method> {
    val builders = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in owner.methods) {
            if (!method.isStatic() && method.parameterTypes.isEmpty() && method.returnType == "Ljava/util/List;" &&
                method.instructionList().any { it.readsLabel(CORE_STRINGS, SIDE_MENU_HOME) }
            ) builders += owner to method
        }
    }
    return builders.only(patch, "the method that builds the side menu's rows")
}

/** The add at [at], checked to hand the list the row made right before it. */
private fun site(method: MutableMethod, body: List<Instruction>, at: Int, hook: String, where: String): SideMenuSite {
    val call = body[at] as FiveRegisterInstruction
    requireShape(PATCH, call.registerCount == 2, "$where's add at $at doesn't name a list and a row")
    val made = body[at - 1]
    requireShape(PATCH, made.opcode == Opcode.MOVE_RESULT_OBJECT && (made as OneRegisterInstruction).registerA == call.registerD,
        "$where's add at $at isn't handed the row made right before it")
    requireShape(PATCH, call.registerC <= 15 && call.registerD <= 15, "$where's add at $at names a register the hook call can't")
    return SideMenuSite(method, at, hook, call.registerC, call.registerD)
}

/** `List.add(Object)`, the call that adds a row. */
private fun Instruction.isListAdd(): Boolean = opcode == Opcode.INVOKE_INTERFACE && methodRef()?.let {
    it.definingClass == "Ljava/util/List;" && it.name == "add" && it.returnType == "Z" &&
        it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Object;")
} == true

/** An `sget` of the string resource [owner]->[name]. */
private fun Instruction.readsLabel(owner: String, name: String): Boolean =
    opcode == Opcode.SGET && fieldRef()?.let { it.definingClass == owner && it.name == name } == true

/** An `sget` of any of Tumblr's string resources, the label a row starts with. */
private fun Instruction.readsAnyLabel(): Boolean =
    opcode == Opcode.SGET && fieldRef()?.definingClass?.let { it == APP_STRINGS || it == CORE_STRINGS } == true
