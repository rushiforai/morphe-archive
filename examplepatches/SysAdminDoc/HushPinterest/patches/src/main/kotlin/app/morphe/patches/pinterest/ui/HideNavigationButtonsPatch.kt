/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.localRegisterCount
import app.morphe.patches.pinterest.misc.extension.parameterRegister
import app.morphe.patches.pinterest.misc.extension.parameterRegisterNumber
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireParameterIntact
import app.morphe.patches.pinterest.misc.extension.requireLocals
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.requireThisIntact
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GREETING_ROW = "home_feed_greeting_header_icon_container"
internal const val GREETING_NEWSHUB = "home_feed_greeting_header_newshub_icon"
internal const val GREETING_CREATE = "home_feed_greeting_header_create_icon"
internal const val GREETING_HEADER_HOOK = "$INTERFACE_CONTROLS->greetingHeader(Landroid/view/View;)V"

internal const val TAB_LAYOUT = "Lcom/google/android/material/tabs/TabLayout;"
internal const val HOME_TABS_HOOK = "$INTERFACE_CONTROLS->homeTabsHeight(Landroid/view/View;II)I"
internal const val SEARCH_TAB_HOOK = "$INTERFACE_CONTROLS->searchTabPress(Landroid/view/View;Landroid/view/View;)I"
private const val NAVIGATION = "Lcom/pinterest/navigation/Navigation;"
private const val SCREEN_LOCATION = "Lcom/pinterest/framework/screens/ScreenLocation;"

internal class GreetingHeader(val builder: MutableMethod, val row: Int, val hookAt: Int)

/**
 * Home's greeting header, where 14.43.0 puts Create and Notifications (or Inbox) on accounts whose
 * bottom bar has neither. One method finds the button row by [GREETING_ROW], adds an optional tuner
 * and Create to it, then a frame it gave the id [GREETING_NEWSHUB] that holds the bell or inbox
 * button and its badge. Create gets [GREETING_CREATE] from its button state as it's built, so the
 * extension tells the two apart by name. The hook goes right after the call that adds the frame,
 * the last one on the row, so both buttons are in. The branch that skips the row when there is none
 * lands on the instruction after the hook: an inserted instruction takes no label, so it never runs
 * then.
 */
internal fun greetingHeader(): GreetingHeader {
    fun Method.reads(name: String) = implementation?.instructions?.any { instruction ->
        instruction.opcode == Opcode.SGET && ((instruction as ReferenceInstruction).reference as FieldReference).name == name
    } == true
    val found = mutableListOf<Method>()
    classDefForEach { owner ->
        owner.methods.filterTo(found) { it.returnType == "V" && it.reads(GREETING_ROW) && it.reads(GREETING_NEWSHUB) }
    }
    val builder = mutable(found.one("Greeting header builder"))
    val instructions = builder.instructions()
    fun call(at: Int) = (instructions.getOrNull(at) as? ReferenceInstruction)?.reference as? MethodReference
    fun loads(at: Int, name: String) = instructions[at].opcode == Opcode.SGET &&
        ((instructions[at] as ReferenceInstruction).reference as FieldReference).name == name
    val lookup = instructions.indices.filter { at ->
        at + 3 < instructions.size && loads(at, GREETING_ROW) && call(at + 1)?.name == "findViewById"
    }.one("Greeting header row lookup")
    val cast = instructions[lookup + 3]
    if (instructions[lookup + 2].opcode != Opcode.MOVE_RESULT_OBJECT || cast.opcode != Opcode.CHECK_CAST ||
        (cast as OneRegisterInstruction).registerA != (instructions[lookup + 2] as OneRegisterInstruction).registerA
    ) {
        throw PatchException("Greeting header: the row lookup's result isn't cast straight away")
    }
    val row = cast.registerA
    val newshub = (instructions[instructions.indices.filter { loads(it, GREETING_NEWSHUB) }.one("Greeting header bell id")]
        as ReferenceInstruction).reference as FieldReference
    if (classDefBy(newshub.definingClass).fields.none { it.name == GREETING_CREATE }) {
        throw PatchException("Greeting header: ${newshub.definingClass} has no $GREETING_CREATE id for Create")
    }
    val named = instructions.indices.filter { at ->
        call(at)?.let { it.name == "setId" && it.parameters() == listOf("I") } == true && at > 0 && loads(at - 1, GREETING_NEWSHUB) &&
            (instructions[at] as FiveRegisterInstruction).registerD == (instructions[at - 1] as OneRegisterInstruction).registerA
    }.one("Greeting header bell frame id")
    val frame = (instructions[named] as FiveRegisterInstruction).registerC
    val added = instructions.indices.filter { at ->
        call(at)?.let { it.definingClass == "Landroid/view/ViewGroup;" && it.name == "addView" &&
            it.parameters() == listOf("Landroid/view/View;") } == true &&
            (instructions[at] as FiveRegisterInstruction).registerC == row
    }
    val last = added.lastOrNull() ?: throw PatchException("Greeting header: nothing is added to the button row")
    if ((instructions[last] as FiveRegisterInstruction).registerD != frame || last + 1 >= instructions.size) {
        throw PatchException("Greeting header: the bell frame is no longer the last button added to the row")
    }
    return GreetingHeader(builder, row, last + 1)
}

/**
 * Every TabLayout asks the extension for its height first, and only Home's row gets a different
 * answer. The library class is the one place to do it: Pinterest's subclass can't override the final
 * onMeasure, and the row's container has no code of its own.
 */
private fun hideHomeTabs() {
    val tabs = classDefByOrNull(TAB_LAYOUT) ?: throw PatchException("this build has no $TAB_LAYOUT")
    val measure = mutableClassDefBy(tabs.type).methods.filter {
        it.name == "onMeasure" && it.returnType == "V" && it.parameters() == listOf("I", "I")
    }.one("TabLayout's onMeasure")
    measure.addInstructions(0, """
        invoke-static/range { p0 .. p2 }, $HOME_TABS_HOOK
        move-result p2
    """)
    enableCapability("homeTabs")
}

/**
 * The bottom bar is the click listener of every tab. Its handler asks the extension first, which
 * takes a second press on Search. The handler already reads the screen its navigation is on before
 * it decides anything, so the stub makes the same two calls.
 */
private fun searchTabKeyboard(bar: MutableClass) {
    requireStub(INTERFACE_CONTROLS, "currentLocation")
    val click = bar.methods.filter {
        it.name == "onClick" && it.returnType == "V" && it.parameters() == listOf("Landroid/view/View;")
    }.one("The bottom bar's onClick")
    click.requireLocals("Second Search tap", 1)
    val navigation = click.calls().filter {
        it.definingClass == bar.type && it.parameterTypes.isEmpty() && it.returnType == NAVIGATION
    }.distinctBy { it.toString() }.one("The bottom bar's navigation getter")
    val locationCalls = click.instructions().filter { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.definingClass == NAVIGATION && it.parameterTypes.isEmpty() && it.returnType == SCREEN_LOCATION
        } == true
    }
    val location = locationCalls.map { (it as ReferenceInstruction).reference.toString() }.distinct()
        .one("The navigation's current screen")
    val invoke = if (locationCalls.first().opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"
    writeStub(INTERFACE_CONTROLS, "currentLocation", 2, """
        check-cast p0, ${bar.type}
        invoke-virtual { p0 }, $navigation
        move-result-object v0
        if-eqz v0, :none
        $invoke { v0 }, $location
        move-result-object v0
        :none
        return-object v0
    """)
    click.addInstructions(0, """
        invoke-static/range { p0 .. p1 }, $SEARCH_TAB_HOOK
        move-result v0
        if-eqz v0, :hush_search_tab
        return-void
    """, ExternalLabel("hush_search_tab", click.getInstruction(0)))
    enableCapability("searchKeyboard")
}

internal const val GESTALT_INDICATOR = "Lcom/pinterest/gestalt/indicator/GestaltIndicator;"
internal const val NAV_BADGE_HOOK = "$INTERFACE_CONTROLS->navigationBadge(Landroid/view/View;I)V"

/**
 * #48: Pinterest's indicator, the dot or count on a button such as Notifications, puts on each new
 * state in one method that takes the old state and the new one, and calls setVisibility only when
 * the visibility the state asks for changed. Right before that method's one return, the extension
 * gets the view and the visibility its current state asks for, read through the indicator's state
 * getter, so it can keep the Notifications dot hidden or tint it. Nothing about the count changes.
 */
internal fun navigationBadge() {
    val what = "The Notifications dot"
    val indicator = classDefByOrNull(GESTALT_INDICATOR) ?: throw PatchException("$what: this build has no $GESTALT_INDICATOR")
    val owner = mutableClassDefBy(indicator.type)
    val update = owner.methods.filter { method ->
        val types = method.parameterTypes.map(CharSequence::toString)
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && types.size == 2 &&
            types[0] == types[1] && types[0].startsWith("L") &&
            method.calls().any { it.name == "setVisibility" && it.parameters() == listOf("I") }
    }.one("$what: the indicator's state update")
    val state = update.parameterTypes[0].toString()
    val getter = owner.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == state
    }.one("$what: the indicator's state getter")
    val body = update.instructions()
    // The visibility a state asks for: an object field of the state whose getVisibility() gives an int.
    val visibility = body.indices.mapNotNull { at ->
        val call = (body[at] as? ReferenceInstruction)?.reference as? MethodReference
        val read = body.getOrNull(at - 1)
        val field = (read as? ReferenceInstruction)?.reference as? FieldReference
        if (call == null || field == null || body[at].opcode != Opcode.INVOKE_VIRTUAL || read?.opcode != Opcode.IGET_OBJECT ||
            call.name != "getVisibility" || call.returnType != "I" || call.parameterTypes.isNotEmpty() ||
            field.definingClass != state || field.type != call.definingClass
        ) return@mapNotNull null
        field.toString() to call.toString()
    }.distinct().one("$what: the visibility a state asks for")
    val returnAt = body.indices.filter { body[it].opcode == Opcode.RETURN_VOID }.one("$what: the state update's return")
    update.requireThisIntact(what, listOf(returnAt))
    val scratch = update.freeLocalsAt(what, returnAt, 1).single()
    // The hook's call names this in four bits; the scratch is already a local no higher than v15.
    if (update.localRegisterCount() > 15) {
        throw PatchException("$what: the state update's this is past v15, which the short call forms can't name")
    }
    requireStatusMethod("navBadge")
    update.addInstructionsAtControlFlowLabel(returnAt, """
        invoke-virtual { p0 }, $GESTALT_INDICATOR->${getter.name}()$state
        move-result-object v$scratch
        iget-object v$scratch, v$scratch, ${visibility.first}
        invoke-virtual { v$scratch }, ${visibility.second}
        move-result v$scratch
        invoke-static { p0, v$scratch }, $NAV_BADGE_HOOK
    """)
    enableCapability("navBadge")
}

internal const val LANDING_TAB = "$EXTENSION_PACKAGE/ui/LandingTab;"
internal const val LANDING_TAB_HOOK = "$LANDING_TAB->beforePendingTab(Landroid/app/Activity;Landroid/content/Intent;)V"
internal const val PENDING_TAB = "com.pinterest.EXTRA_PENDING_TAB"
internal const val PENDING_TAB_KEPT = "com.pinterest.EXTRA_DO_NOT_RESET_PENDING_TAB"

/**
 * Opening tab: Pinterest's main screen selects the bottom bar tab its intent names in [PENDING_TAB].
 * One instance method of the screen reads it. It takes the extra off, turns it into the tab enum
 * with `valueOf`, and hands the tab, its place and any extras to the bar through the bar's interface,
 * which adds a tab the bar doesn't have. One other method of the screen calls that reader, after
 * Pinterest's own signed-in check. The hook goes first in the reader, so the extension can fill the
 * extra in on a start from the icon, and two stubs give it that signed-in check and the bar's own
 * lookup of where a tab sits, so it never asks for a tab the bar would have to add.
 */
internal fun landingTab() {
    val what = "Opening tab"
    val reader = methodsWithString(PENDING_TAB).filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameters() == listOf("Landroid/content/Intent;") && PENDING_TAB_KEPT in method.strings()
    }.one("$what: the main screen's pending tab reader")
    val tab = reader.calls().filter { call ->
        call.name == "valueOf" && call.parameters() == listOf("Ljava/lang/String;") && call.returnType == call.definingClass
    }.distinctBy { it.toString() }.one("$what: the tab the reader turns the extra into")
    val tabType = tab.definingClass
    val tabs = classDefByOrNull(tabType)?.fields?.map { it.name }.orEmpty()
    if (!tabs.containsAll(listOf("HOME", "PROFILE", "SEARCH", "NOTIFICATIONS"))) {
        throw PatchException("$what: $tabType isn't the bottom bar's tab enum")
    }
    val select = reader.calls().filter { call ->
        call.parameters() == listOf(tabType, "I", "Landroid/os/Bundle;", "Z") && call.returnType == "V"
    }.distinctBy { it.toString() }.one("$what: the bar's tab selection")
    val bar = select.definingClass
    if (classDefByOrNull(bar)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } != true) {
        throw PatchException("$what: $bar isn't the bar's interface")
    }
    val field = reader.fields().filter { it.type == bar }.distinctBy { it.toString() }.one("$what: the screen's bar")
    val place = classDefBy(bar).methods.filter { method ->
        method.parameters() == listOf(tabType) && method.returnType == "I"
    }.one("$what: the bar's lookup of where a tab sits")
    val screen = classDefBy(reader.definingClass)
    val caller = screen.methods.filter { method ->
        method.calls().any { it.name == reader.name && it.definingClass == screen.type && it.parameters() == reader.parameters() }
    }.one("$what: the call into the pending tab reader")
    val beforeReader = caller.instructions().takeWhile { instruction ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        call == null || call.name != reader.name || call.definingClass != screen.type
    }
    val signedIn = beforeReader.filter { it.opcode == Opcode.INVOKE_STATIC }.mapNotNull {
        ((it as ReferenceInstruction).reference as? MethodReference)?.takeIf { call ->
            call.parameterTypes.isEmpty() && call.returnType == "Z"
        }
    }.distinctBy { it.toString() }.one("$what: Pinterest's signed-in check before the reader")
    val target = mutable(reader)
    if ((target.implementation!!.instructions[0] as BuilderInstruction).location.labels.isNotEmpty()) {
        throw PatchException("$what: something in the reader jumps back to its start")
    }
    requireStatusMethod("landingTab")
    requireStub(LANDING_TAB, "signedIn")
    requireStub(LANDING_TAB, "tabIndex")

    writeStub(LANDING_TAB, "signedIn", 1, """
        invoke-static { }, $signedIn
        move-result v0
        return v0
    """)
    writeStub(LANDING_TAB, "tabIndex", 4, """
        check-cast p0, ${field.definingClass}
        iget-object v0, p0, $field
        if-eqz v0, :hush_no_bar
        invoke-static { p1 }, $tab
        move-result-object v1
        invoke-interface { v0, v1 }, $bar->${place.name}($tabType)I
        move-result v0
        return v0
        :hush_no_bar
        const/4 v0, -0x1
        return v0
    """)
    target.addInstructions(0, "invoke-static/range { p0 .. p1 }, $LANDING_TAB_HOOK")
    enableCapability("landingTab")
}

/** Fold tabs visually without changing their indexes or the host's navigation models. */
@Suppress("unused")
val hideNavigationButtonsPatch = patch(
    name = "Hide navigation buttons",
    description = "Lets you hide the Create, Notifications and Search buttons in the bottom bar, each with its own " +
        "switch. The Create and Notifications switches also cover those buttons at the top of Home. Home and " +
        "Profile stay. Two more switches take the row of tabs off the top of Home and make a second press on " +
        "Search open the keyboard. Another hides the red dot on Notifications, and a color row paints that dot " +
        "when it shows. An Opening tab row picks the tab Pinterest opens on when you start it from its icon, and an " +
        "Opening board row names the board tab Home opens on instead of All. " +
        "Starts off. Turn them on in HushPinterest settings > Interface.",
) {
    category("Navigation")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("hideNavigationButtons")
        requireStatusMethod("navigationButtons")
        requireStatusMethod("homeTabs")
        requireStatusMethod("searchKeyboard")
        val modelDescription = methodsWithString("BottomNavTabModel(type=").filter { it.name == "toString" }
            .one("Bottom navigation tab model")
        val model = classDefBy(modelDescription.definingClass)
        val tab = model.fields.filter { field ->
            val enum = classDefByOrNull(field.type)
            enum?.superclass == "Ljava/lang/Enum;" &&
                enum.fields.map { it.name }.containsAll(listOf("HOME", "PROFILE", "CREATE", "NOTIFICATIONS", "SEARCH"))
        }.one("Bottom navigation tab identity")
        val navigationType = methodsWithString("BottomNavBar tab insertion out of range").map { it.definingClass }
            .distinct().one("Bottom navigation view")
        val navigation = mutableClassDefBy(navigationType)
        val bind = navigation.methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.firstOrNull()?.toString() == model.type &&
                method.parameterTypes.getOrNull(1)?.toString() == "I" &&
                method.calls().any { it.name == "setId" && it.parameters() == listOf("I") }
        }.one("Bottom navigation tab binding")
        val at = bind.instructions().indices.filter { index ->
            val call = ((bind.instructions()[index] as? ReferenceInstruction)?.reference as? MethodReference)
            call?.name == "setId" && call.parameters() == listOf("I")
        }.one("Bottom navigation tab ID assignment")
        val viewRegister = (bind.instructions()[at] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("Navigation setId is no longer a short-register invocation")
        val insertion = at + 1
        bind.requireParameterIntact("Navigation tab identity", 0, listOf(insertion))
        if (bind.parameterRegisterNumber(0) > 15 || viewRegister > 15) {
            throw PatchException("Navigation tab binding registers no longer fit its field access")
        }
        val scratch = bind.freeLocalsAt("Navigation tab binding", insertion, 1, reads = listOf(viewRegister)).single()
        // Pinterest also swaps a live tab for a freshly built view, as it does with Search when a pin
        // closeup returns. That view gets its ID here, never through the binding above.
        val replace = navigation.methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() }.let { it.size == 2 && it[1] == "I" } &&
                method.parameterTypes[0].toString() != model.type &&
                method.calls().any { it.name == "setId" && it.parameters() == listOf("I") } &&
                method.calls().any { it.name == "removeViewAt" && it.parameters() == listOf("I") }
        }.one("Bottom navigation tab replacement")
        val tabOwner = replace.parameterTypes[0].toString()
        val identity = replace.calls().filter { call ->
            call.definingClass == tabOwner && call.parameterTypes.isEmpty() && call.returnType == tab.type
        }.distinctBy { it.toString() }.one("Bottom navigation tab identity getter")
        val replaced = replace.instructions().indices.filter { index ->
            val call = ((replace.instructions()[index] as? ReferenceInstruction)?.reference as? MethodReference)
            call?.name == "setId" && call.parameters() == listOf("I")
        }.one("Bottom navigation replacement ID assignment")
        val replacedView = (replace.instructions()[replaced] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("Navigation replacement setId is no longer a short-register invocation")
        val replacedAt = replaced + 1
        replace.requireParameterIntact("Navigation replacement tab", 0, listOf(replacedAt))
        if (replace.parameterRegisterNumber(0) > 15 || replacedView > 15) {
            throw PatchException("Navigation tab replacement registers no longer fit its interface call")
        }
        val replacedScratch = replace.freeLocalsAt("Navigation tab replacement", replacedAt, 1, reads = listOf(replacedView)).single()
        requireOverride(navigation, "onMeasure", listOf("I", "I"))
        val greeting = greetingHeader()
        val parameter = bind.parameterRegister(0)
        bind.addInstructions(insertion, """
            iget-object v$scratch, $parameter, $tab
            invoke-static { v$viewRegister, v$scratch }, $INTERFACE_CONTROLS->bindNavigation(Landroid/view/View;Ljava/lang/Object;)V
        """)
        replace.addInstructions(replacedAt, """
            invoke-interface { ${replace.parameterRegister(0)} }, $identity
            move-result-object v$replacedScratch
            invoke-static { v$replacedView, v$replacedScratch }, $INTERFACE_CONTROLS->bindNavigation(Landroid/view/View;Ljava/lang/Object;)V
        """)
        refreshOnMeasure(navigation, "refreshNavigation")
        greeting.builder.addInstructions(greeting.hookAt,
            "invoke-static/range { v${greeting.row} .. v${greeting.row} }, $GREETING_HEADER_HOOK")
        optionalTarget("Hide navigation buttons", "Hide Home tabs") { hideHomeTabs() }
        optionalTarget("Hide navigation buttons", "Second Search tap") { searchTabKeyboard(navigation) }
        optionalTarget("Hide navigation buttons", "Hide Notifications dot") { navigationBadge() }
        optionalTarget("Hide navigation buttons", "Opening tab") { landingTab() }
        enableCapability("navigationButtons")
        enableStatus("hideNavigationButtons")
    }
}
