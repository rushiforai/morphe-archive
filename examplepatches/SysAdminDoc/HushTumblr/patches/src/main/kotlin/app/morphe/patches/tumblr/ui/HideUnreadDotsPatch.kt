/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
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
import app.morphe.patches.tumblr.misc.extension.parameterRegister
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Hide unread dots"
internal const val BOTTOM_BAR = "$EXTENSION_PACKAGE/ui/BottomBar;"
internal const val UNREAD_BADGE_HOOK = "$BOTTOM_BAR->unreadBadge(Landroid/widget/TextView;)Landroid/widget/TextView;"

/** The dashboard tab's unread badge, a view id in [VIEW_IDS]. Resource names are kept. */
internal const val DASHBOARD_BADGE = "dashboard_badge"

/**
 * The three tabs' unread badges, view ids in [VIEW_IDS]. `BottomBar` tells them apart by these
 * names, one switch each, so the bar must look up every one of them.
 */
internal val UNREAD_BADGES = listOf(DASHBOARD_BADGE, "communities_badge", "notification_badge")

/** The hooks a side menu row's count goes through, one for each of the tabs with a badge. */
internal const val MENU_HOME_COUNT_HOOK = "$BOTTOM_BAR->menuHomeCount(I)I"
internal const val MENU_COMMUNITIES_COUNT_HOOK = "$BOTTOM_BAR->menuCommunitiesCount(I)I"
internal const val MENU_ACTIVITY_COUNT_HOOK = "$BOTTOM_BAR->menuActivityCount(I)I"

/** The side menu's rows for those three tabs, by the label each is built with, and the hook for its count. */
internal val MENU_COUNT_ROWS = listOf(
    "$CORE_STRINGS->$SIDE_MENU_HOME" to MENU_HOME_COUNT_HOOK,
    SIDE_MENU_COMMUNITIES_LABEL to MENU_COMMUNITIES_COUNT_HOOK,
    SIDE_MENU_ACTIVITY_LABEL to MENU_ACTIVITY_COUNT_HOOK,
)

/** Where a row's count is ready in the side menu's count method: right after its answer lands in [count]. */
internal class MenuCountSite(val method: MutableMethod, val at: Int, val hook: String, val count: Int)

private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val ANIMATION = "Landroid/view/animation/Animation;"

/**
 * Hands the bottom bar's badge pop-in the badge `BottomBar.unreadBadge` answers, null while that
 * badge's switch is on (after it hides the badge). The pop-in's own first instruction returns when
 * it has no badge, so the dot never starts its animation, and that animation's start is the only
 * place Tumblr makes a badge visible. The Dashboard, Communities and Notifications badges all go
 * through it each time Tumblr's unread counts come in, so a switch shows with the next count. The
 * extension tells the badges apart by their view ids, [UNREAD_BADGES] by name.
 *
 * The bar is the one class that looks up [DASHBOARD_BADGE], and it must look up each of
 * [UNREAD_BADGES]. The pop-in is its one instance method taking a TextView and an Animation that
 * starts the animation only on a view that isn't already showing (its `getVisibility` answer is
 * tested with `if-eqz`); the pop-out has the same shape with `if-nez`. Its first instruction must
 * be the null check on the badge. Found by reading Tumblr 46.5.0.109 (2026-10-11).
 *
 * Accounts with Tumblr's side menu have no Communities tab in the bar, and the menu's Home,
 * Communities and Activity rows carry the counts instead. One method of the menu builder's class
 * answers each row's count, so the same switches hand it zero there, which draws no count. Found
 * by reading Tumblr 47.6.0.109 (2026-12-22).
 */
@Suppress("unused")
val hideUnreadDotsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the unread dots and counts on the bottom bar's Dashboard, Communities and Notifications" +
        " tabs and their rows in the side menu, with a switch for each tab. Starts off. Turn it on in Tumblr settings >" +
        " HushTumblr > Interface.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideUnreadDots")
        requireStatusMethod("unreadDots")
        // Found and checked before the edit, so a refusal leaves the APK as it was.
        val popIn = resolveBadgePopIn()
        val counts = resolveMenuCounts()
        val badge = popIn.parameterRegister(0)
        popIn.addInstructions(
            0,
            """
                invoke-static {$badge}, $UNREAD_BADGE_HOOK
                move-result-object $badge
            """,
        )
        // Last row first, so the earlier indexes still hold.
        for (site in counts.sortedByDescending { it.at }) site.method.addInstructions(
            site.at,
            """
                invoke-static {v${site.count}}, ${site.hook}
                move-result v${site.count}
            """,
        )
        enableCapability("unreadDots")
        enableStatus("hideUnreadDots")
    }
}

/**
 * The bottom bar's badge pop-in, throwing when this build has no bar or several, a bar that doesn't
 * look up each of [UNREAD_BADGES], no pop-in or several, or one that doesn't start with its own
 * null check on the badge.
 */
internal fun BytecodePatchContext.resolveBadgePopIn(): MutableMethod {
    requireExtensionHook(PATCH, UNREAD_BADGE_HOOK)
    val bars = mutableListOf<ClassDef>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        if (owner.methods.any { method -> method.instructionList().any { it.isDashboardBadge() } }) bars += owner
    }
    val bar = bars.distinctBy { it.type }.only(PATCH, "the bottom bar that looks up the dashboard's unread badge")
    val badges = bar.methods.flatMap { method -> method.instructionList().mapNotNull { it.viewIdRead() } }.toSet()
    val unknown = UNREAD_BADGES.filterNot { it in badges }
    requireShape(
        PATCH,
        unknown.isEmpty(),
        "the bottom bar doesn't look up the unread badges ${unknown.joinToString()} by those names",
    )
    val popIn = bar.methods
        .filter { method ->
            !method.isStatic() && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(TEXT_VIEW, ANIMATION) && method.popsInHidden()
        }
        .only(PATCH, "the bottom bar's badge pop-in")
    val method = mutableOf(popIn)
    val first = method.instructionList().firstOrNull()
    val badge = method.parameterRegisterNumber(0)
    requireShape(PATCH, badge <= 15, "the bottom bar's badge pop-in keeps its badge in v$badge, past what the added call can name")
    requireShape(
        PATCH,
        first?.opcode == Opcode.IF_EQZ && (first as OneRegisterInstruction).registerA == badge,
        "the bottom bar's badge pop-in doesn't start by checking it has a badge",
    )
    return method
}

/**
 * Where each of [MENU_COUNT_ROWS] gets its count, throwing when this build has no side menu or when
 * its counts aren't answered the way the hooks expect.
 *
 * The menu's builder reads the constant that names a row's place right before the row's label. One
 * other method of its class takes such a place, compares it with each place's constant in turn and
 * asks that place's unread count, an `()I` interface call, before it reads the next constant.
 */
internal fun BytecodePatchContext.resolveMenuCounts(): List<MenuCountSite> {
    MENU_COUNT_ROWS.forEach { requireExtensionHook(PATCH, it.second) }
    val (owner, builder) = sideMenuBuilder(PATCH)
    val rows = builder.instructionList()
    val places = MENU_COUNT_ROWS.map { (label, _) ->
        val read = rows.indices.filter { at -> rows[at].fieldRef()?.let { "${it.definingClass}->${it.name}" == label } == true }
            .only(PATCH, "the side menu's read of $label")
        val place = rows.getOrNull(read - 1)?.takeIf { it.opcode == Opcode.SGET_OBJECT }?.fieldRef()?.toString()
        requireShape(PATCH, place != null, "the side menu's row for $label isn't built with its place right before its label")
        place!!
    }
    val counter = owner.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.size == 1 &&
            method.instructionList().mapNotNull { if (it.opcode == Opcode.SGET_OBJECT) it.fieldRef()?.toString() else null }.containsAll(places)
    }.only(PATCH, "the method that answers the side menu's counts")
    val body = counter.instructionList()
    val where = "${counter.definingClass}->${counter.name}"
    val mutable = mutableOf(counter)
    return MENU_COUNT_ROWS.zip(places).map { (row, place) ->
        val read = body.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.toString() == place }
        val next = (read + 1 until body.size).firstOrNull { body[it].opcode == Opcode.SGET_OBJECT } ?: body.size
        val asked = (read + 1 until next).filter { at ->
            body[at].opcode == Opcode.INVOKE_INTERFACE && body[at].methodRef()?.let { it.returnType == "I" && it.parameterTypes.isEmpty() } == true
        }.only(PATCH, "$where's count for ${row.first}")
        val answer = body.getOrNull(asked + 1)
        requireShape(PATCH, answer?.opcode == Opcode.MOVE_RESULT, "$where doesn't keep its count for ${row.first}")
        val count = (answer as OneRegisterInstruction).registerA
        requireShape(PATCH, count <= 15, "$where keeps its count for ${row.first} in v$count, past what the added call can name")
        MenuCountSite(mutable, asked + 2, row.second, count)
    }
}

internal fun Instruction.isDashboardBadge(): Boolean = viewIdRead() == DASHBOARD_BADGE

/** The name of the view id this reads, or null when it reads none. */
internal fun Instruction.viewIdRead(): String? =
    if (opcode == Opcode.SGET) fieldRef()?.takeIf { it.definingClass == VIEW_IDS }?.name else null

/** Whether the method starts an animation only when its view's visibility isn't VISIBLE (zero). */
private fun Method.popsInHidden(): Boolean {
    val body = instructionList()
    val asked = body.indexOfFirst { it.methodRef()?.name == "getVisibility" }
    val answer = body.getOrNull(asked + 1)
    val test = body.getOrNull(asked + 2)
    return asked >= 0 &&
        answer?.opcode == Opcode.MOVE_RESULT && test?.opcode == Opcode.IF_EQZ &&
        (answer as OneRegisterInstruction).registerA == (test as OneRegisterInstruction).registerA &&
        body.any { it.methodRef()?.name == "startAnimation" }
}
