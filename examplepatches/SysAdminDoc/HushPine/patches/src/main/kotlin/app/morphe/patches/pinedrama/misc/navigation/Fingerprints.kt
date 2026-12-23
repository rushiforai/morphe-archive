/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.patches.pinedrama.misc.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patches.pinedrama.misc.settings.TOP_TAB_LAYOUT_ABILITY
import app.morphe.patches.pinedrama.misc.settings.isTopTabLayoutConstructor
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val MAIN_ACTIVITY = "Lcom/ss/android/ugc/aweme/main/MainActivity;"

/**
 * The main activity's onNewIntent, which a link reaches while the app is already running. The
 * feed lock reads it to let one linked video through. Not obfuscated: both the class and the
 * lifecycle method keep their names, and the method takes the Intent in p1.
 */
internal object MainNewIntentFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

// The tab lists.

internal const val TAB_ABILITY = "Lcom/ss/android/ugc/aweme/main/assems/tabs/TabAbilityAssem;"
private const val COPY_ON_WRITE = "Ljava/util/concurrent/CopyOnWriteArrayList;"
private const val TOP_TAB_SCENE = "scene_get_top_tab"
private const val BOTTOM_TAB_SCENE = "scene_get_bottom_tab"
private val LIST_QUESTIONS = setOf("isEmpty", "size")

/**
 * Whether the method is a tab list getter for [scene]: fill the tabs, hand back the list.
 *
 * `TabAbilityAssem` keeps its own name and carries several `()List` methods whose names R8
 * assigns, two of which the patch wants (`cr0` for the top and `Fb` for the bottom on 48.3.3).
 * Both have a fast path that hands back a cached list first, and the bottom one seeds both lists
 * on a cold launch when they're still empty, under a lock. What sets the two apart from the getter
 * beside them (`Eb`), which hands both lists to a rebuild, is that every read of an own
 * `CopyOnWriteArrayList` field goes straight to a return or to that list's own `isEmpty()` or
 * `size()`, the last return hands back one own list read just before it, and the getter calls an
 * own `()V` filler that reports `scene_get_top_tab` or `scene_get_bottom_tab`, in its own body or
 * through one of its own `()V` calls.
 */
private fun Method.isTabModelList(classDef: ClassDef, scene: String): Boolean {
    val instructions = implementation?.instructions?.toList() ?: return false
    fun ownListRead(index: Int) = instructions.getOrNull(index)?.let { instruction ->
        instruction.opcode == Opcode.IGET_OBJECT && instruction.getReference<FieldReference>()?.let { field ->
            field.definingClass == classDef.type && field.type == COPY_ON_WRITE
        } == true
    } == true
    val lastReturn = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (!ownListRead(lastReturn - 1)) return false
    val handedBack = instructions.indices
        .filter { instructions[it].opcode == Opcode.RETURN_OBJECT && ownListRead(it - 1) }
        .map { instructions[it - 1].getReference<FieldReference>()!!.name }
        .distinct()
    if (handedBack.size != 1) return false
    val readsStayPut = instructions.indices.filter(::ownListRead).all { index ->
        val list = (instructions[index] as TwoRegisterInstruction).registerA
        val next = instructions.getOrNull(index + 1) ?: return@all false
        when (next.opcode) {
            Opcode.RETURN_OBJECT -> (next as OneRegisterInstruction).registerA == list
            Opcode.INVOKE_VIRTUAL -> next.getReference<MethodReference>()?.let { call ->
                call.definingClass == COPY_ON_WRITE && call.name in LIST_QUESTIONS && call.parameterTypes.isEmpty()
            } == true && (next as FiveRegisterInstruction).registerCount == 1 && next.registerC == list
            else -> false
        }
    }
    if (!readsStayPut) return false
    val fillers = instructions.mapNotNull { it.getReference<MethodReference>() }.filter {
        it.definingClass == classDef.type && it.returnType == "V" && it.parameterTypes.isEmpty()
    }.map { it.name }.distinct()
    return fillers.any { classDef.fillerReportsScene(it, scene, hops = 1) }
}

/** Whether the own `()V` method [name] holds [scene], itself or within [hops] of its own `()V` calls. */
private fun ClassDef.fillerReportsScene(name: String, scene: String, hops: Int): Boolean {
    val filler = methods.firstOrNull {
        it.name == name && it.returnType == "V" && it.parameterTypes.none()
    } ?: return false
    val instructions = filler.implementation?.instructions?.toList() ?: return false
    if (instructions.any { it.getReference<StringReference>()?.string == scene }) return true
    if (hops == 0) return false
    return instructions.mapNotNull { it.getReference<MethodReference>() }
        .filter { it.definingClass == type && it.returnType == "V" && it.parameterTypes.isEmpty() && it.name != name }
        .any { fillerReportsScene(it.name, scene, hops - 1) }
}

/** The one getter for [scene], or nothing, so that a second appearing is a failure to read. */
private fun Method.isOnlyTabModelList(classDef: ClassDef, scene: String) =
    isTabModelList(classDef, scene) &&
        classDef.methods.count { it.isTabModelList(classDef, scene) } == 1

internal object TopTabModelListFingerprint : Fingerprint(
    definingClass = TAB_ABILITY,
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    custom = { method, classDef -> method.isOnlyTabModelList(classDef, TOP_TAB_SCENE) },
)

internal object BottomTabModelListFingerprint : Fingerprint(
    definingClass = TAB_ABILITY,
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    custom = { method, classDef -> method.isOnlyTabModelList(classDef, BOTTOM_TAB_SCENE) },
)

/** The ability that owns the strip of tab names above the feed. Its constructor takes the strip in p1. */
internal object TopTabLayoutConstructorFingerprint : Fingerprint(
    definingClass = TOP_TAB_LAYOUT_ABILITY,
    returnType = "V",
    custom = { method, _ -> isTopTabLayoutConstructor(method) },
)

/**
 * The bottom tab icon's badge setters. The icon class is renamed on every build, but its setters
 * keep their names, and each is the one method of that name and shape in the app. Every show of a
 * red count or a dot goes through them; the callers that fetch the views themselves animate them
 * and write no visibility.
 */
internal object TabCountDotVisibilityFingerprint : Fingerprint(
    name = "setCountDotVisibility",
    returnType = "V",
    parameters = listOf("I"),
)

/** Matched in the class [TabCountDotVisibilityFingerprint] found. */
internal object TabDotVisibilityFingerprint : Fingerprint(
    name = "setTabDotVisibility",
    returnType = "V",
    parameters = listOf("I"),
)

// The feed's refresh.

internal const val HOME_VIEW_PAGER_ASSEM = "Lcom/ss/android/ugc/aweme/main/assems/mainfragment/HomeViewPagerAssem;"

/**
 * The home pager's refresh of the tab on screen, which a tap on Home and a tap on the open tab
 * above the feed both come to, with what asked for it in p2 ("click_bottom_icon" or
 * "click_top_icon"). It works out which fragment is up and reloads that one, so it answers for
 * every tab above the feed. Its callers drop the answer. `RP` on 48.3.3.
 */
internal object HomeTapRefreshFingerprint : Fingerprint(
    definingClass = HOME_VIEW_PAGER_ASSEM,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z"),
    strings = listOf("homepage_refresh", "click_bottom_icon", "click_top_icon"),
)

private const val REFRESH_ABILITY = "Lcom/ss/android/ugc/feed/platform/panel/refreshpanel/IRefreshAbility;"
private const val EVENT_BUS_EVENT = "Lcom/ss/android/ugc/governance/eventbus/IEvent;"

/**
 * The For You fragment's own refresh. It's only read, for the way it ends a refresh asked for while
 * the feed is still loading ([refreshEnding]); its log lines find it.
 */
internal object ForYouRefreshFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/ui/FeedRecommendFragment;",
    returnType = "Z",
    strings = listOf("[tryRefresh] view invalide", "[tryRefresh] presenter is null"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/**
 * PineDrama's refresh-end event and the bus call that posts it. A refresh that starts nothing stops
 * the refresh panel's spinner and posts the event, which turns the Home icon back from its refresh
 * arrow. Both are read off the method, since R8 renames them every build.
 */
internal class RefreshEnding(val eventInit: MethodReference, val post: MethodReference)

internal fun Method.refreshEnding(): RefreshEnding? {
    val instructions = implementation?.instructions?.toList() ?: return null
    val stop = instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { call -> call.definingClass == REFRESH_ABILITY && call.name == "setRefreshing" } == true
    }
    if (stop < 0) return null
    val after = instructions.drop(stop + 1)
    val init = after.firstOrNull {
        it.opcode == Opcode.INVOKE_DIRECT && it.getReference<MethodReference>()?.let { call ->
            call.name == "<init>" && call.parameterTypes.isEmpty()
        } == true
    }?.getReference<MethodReference>() ?: return null
    val post = after.firstOrNull {
        it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()?.let { call ->
            call.returnType == EVENT_BUS_EVENT && call.parameterTypes.map(CharSequence::toString) == listOf(EVENT_BUS_EVENT)
        } == true
    }?.getReference<MethodReference>() ?: return null
    return RefreshEnding(init, post)
}

internal const val REFRESH_PANEL = "Lcom/ss/android/ugc/feed/platform/panel/refreshpanel/RefreshPanelComponent;"

/**
 * The refresh panel's pull listener. A pull down that lets go past the threshold lands here: it
 * asks the panel's fragment to refresh, then tells the feed and the fragment's other refresh
 * listeners, any of which loads the feed on its own, so a kept pull ends before the first of them.
 * One listener serves every feed's panel. `LX/0GP5;->LJ()` on 48.3.3.
 */
internal object PullRefreshListenerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("slide_down", "pull_refresh"),
    custom = { method, _ -> method.refreshPanelField() != null },
)

/** The refresh panel the pull listener belongs to: the first field it reads off itself. */
internal fun Method.refreshPanelField(): FieldReference? =
    implementation?.instructions?.firstOrNull {
        it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.let { field ->
            field.type == REFRESH_PANEL && field.definingClass == definingClass
        } == true
    }?.getReference<FieldReference>()

// The feed's button row.

private const val A11Y_FEED_TOOL = "Lcom/ss/android/ugc/feed/platform/panel/accessibility/A11yFeedToolComponent;"

/**
 * The check PineDrama's feed button row makes before it shows: its own switch for the row, stored
 * as "settings_switch_on", and an accessibility service with touch exploration running. The row
 * (play and pause, previous, next) is built into every feed page and stays hidden when this says no.
 */
internal object FeedButtonsGateFingerprint : Fingerprint(
    definingClass = A11Y_FEED_TOOL,
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("settings_switch_on"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.getReference<MethodReference>()?.name == "isTouchExplorationEnabled"
        } == true
    },
)

/**
 * How PineDrama sets one of the feed row's buttons each time the row updates: its tint for whether
 * it can act and its accessibility state. Each button in the layout is focusable in touch mode, so
 * a tap on one that doesn't hold focus only takes it. A screen reader never meets that (it acts
 * on the button directly), a finger does. Called with the button and whether it can act.
 */
internal object FeedButtonStateFingerprint : Fingerprint(
    definingClass = A11Y_FEED_TOOL,
    returnType = "V",
    parameters = listOf("Lcom/bytedance/tux/icon/TuxIconView;", "Z"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.getReference<MethodReference>()?.name == "setTintColorRes"
        } == true
    },
)

/** The indexes of every instruction a branch, a switch case or an exception handler can land on. */
internal fun Method.branchTargets(): Set<Int> {
    val implementation = implementation ?: return emptySet()
    val instructions = implementation.instructions.toList()
    val addresses = IntArray(instructions.size)
    var address = 0
    instructions.forEachIndexed { index, instruction ->
        addresses[index] = address
        address += instruction.codeUnits
    }
    val indexAt = addresses.withIndex().associate { it.value to it.index }
    val targets = HashSet<Int>()
    instructions.forEachIndexed { index, instruction ->
        if (instruction !is OffsetInstruction) return@forEachIndexed
        val target = addresses[index] + instruction.codeOffset
        if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
            val payload = instructions[indexAt.getValue(target)] as SwitchPayload
            payload.switchElements.forEach { element -> indexAt[addresses[index] + element.offset]?.let(targets::add) }
        } else {
            indexAt[target]?.let(targets::add)
        }
    }
    implementation.tryBlocks.forEach { block ->
        block.exceptionHandlers.forEach { handler -> indexAt[handler.handlerCodeAddress]?.let(targets::add) }
    }
    return targets
}
