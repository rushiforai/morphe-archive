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
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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

internal const val MESSAGES_TAB = "$EXTENSION_PACKAGE/ui/MessagesTab;"
internal const val MESSAGES_COUNT_HOOK = "$MESSAGES_TAB->countChanged(Landroid/view/View;)V"
internal const val MESSAGES_TOUCH_HOOK = "$MESSAGES_TAB->takesTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z"
internal const val CONVERSATIONS = "Lcom/pinterest/feature/conversation/screen/ConversationFeatureLocation;"
internal const val MESSAGES_SCREEN = "INBOX_MESSAGES_AND_CONTACTS"
internal const val INBOX_LABEL = "nav_bar_tab_label_inbox"
internal const val MESSAGES_COUNT = "messages_tooltip_count"
private const val NAVIGATION_IMPL = "Lcom/pinterest/navigation/NavigationImpl;"
private const val VIEW = "Landroid/view/View;"

/**
 * Messages tab: the bar has no tab of its own for [MESSAGES_SCREEN], Pinterest's conversation list,
 * so the extension adds one after the last. Four stubs give it Pinterest's code for the job. The bar
 * builds the view with the factory [replace] uses, from a copy of its Inbox tab's model that carries
 * our title. A tab shows its name through the call [replace] ends with. The list opens by posting its
 * navigation the way the bar posts a tap, without the tap Pinterest would log. The unread count is
 * the one the bar hands to [MESSAGES_COUNT]. Two hooks go first in methods of the bar: the one that
 * puts new counts on it, and its touch dispatch, since the floating bar looks a touch up among
 * Pinterest's own tabs and gives any other to the page underneath.
 */
internal fun messagesTab(bar: MutableClass, model: ClassDef, replace: Method) {
    val what = "Messages tab"
    val screens = classDefByOrNull(CONVERSATIONS) ?: throw PatchException("$what: this build has no $CONVERSATIONS")
    val screen = screens.fields.filter {
        it.name == MESSAGES_SCREEN && it.type == CONVERSATIONS && AccessFlags.STATIC.isSet(it.accessFlags)
    }.one("$what: Pinterest's conversation list")
    if (SCREEN_LOCATION !in screens.interfaces) throw PatchException("$what: $CONVERSATIONS isn't a screen Pinterest can open")
    val tabOwner = replace.parameterTypes[0].toString()

    /** One of the bar's own no-argument methods answering [type], which the extension has to reach. */
    fun getter(type: String, from: Method, of: String): Method {
        val call = from.calls().filter {
            it.definingClass == bar.type && it.parameterTypes.isEmpty() && it.returnType == type
        }.distinctBy { it.toString() }.one("$what: $of")
        return bar.methods.filter {
            it.name == call.name && it.parameterTypes.isEmpty() && it.returnType == type && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }.one("$what: $of the extension can call")
    }

    // The Inbox tab's model, and which of its constructor's arguments are the tab's name.
    val inbox = bar.fields.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .flatMap { field ->
            classDefByOrNull(field.type)?.methods?.filter { method ->
                method.parameterTypes.isEmpty() && method.returnType == model.type && method.fields().any { it.name == INBOX_LABEL }
            }.orEmpty().map { field to it }
        }.one("$what: the bar's Inbox tab")
    val making = inbox.second.instructions()
    val make = making.filter { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.definingClass == model.type && it.name == "<init>"
        } == true
    }.one("$what: the Inbox tab's constructor call")
    val made = (make as? RegisterRangeInstruction)?.startRegister
        ?: throw PatchException("$what: the Inbox tab's constructor no longer takes a register range")
    val constructor = (make as ReferenceInstruction).reference as MethodReference
    val types = constructor.parameters()
    if (types.any { it == "J" || it == "D" } || types.size !in 3..12) {
        throw PatchException("$what: a tab's constructor takes ${types.size} arguments the copy can't line up")
    }
    val named = making.filter { it.opcode == Opcode.SGET && ((it as ReferenceInstruction).reference as FieldReference).name == INBOX_LABEL }
        .map { (it as OneRegisterInstruction).registerA - made - 1 }.toSet()
    if (named.isEmpty() || named.any { types.getOrNull(it) != "I" }) {
        throw PatchException("$what: the Inbox tab's name isn't one of its constructor's arguments")
    }
    val build = model.methods.filter { it.name == "<init>" && it.parameters() == types }.one("$what: a tab's constructor")
    val kept = types.indices.map { index ->
        build.instructions().filter { instruction ->
            instruction.opcode.name.startsWith("iput") &&
                (instruction as TwoRegisterInstruction).registerA == build.parameterRegisterNumber(index)
        }.map { it.opcode.name.replace("iput", "iget") to (it as ReferenceInstruction).reference as FieldReference }
            .one("$what: where a tab keeps argument $index of its constructor")
    }

    // The bar's factory for a tab's view, and what [replace] hands it besides the model.
    val factory = bar.methods.filter { method ->
        method.returnType == tabOwner && method.parameters().let { it.size == 4 && it[0] == model.type } &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) &&
            replace.calls().any { it.definingClass == bar.type && it.name == method.name && it.parameters() == method.parameters() }
    }.one("$what: the bar's tab factory")
    val (_, styleType, kindType, _) = factory.parameters()
    val style = replace.fields().filter { it.type == styleType }.distinctBy { it.toString() }.one("$what: the bar's style")
    val state = getter(style.definingClass, replace, "the bar's state")
    val kind = replace.calls().filter { it.returnType == kindType && it.parameterTypes.isEmpty() }
        .distinctBy { it.toString() }.one("$what: the bar's kind")
    val shown = replace.fields().filter { it.definingClass == bar.type && it.type == kind.definingClass }
        .distinctBy { it.toString() }.one("$what: the bar's look")
    val look = bar.fields.filter { it.name == shown.name && it.type == shown.type && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        .one("$what: the bar's look the extension can read")
    val view = replace.calls().filter {
        it.definingClass == tabOwner && it.parameterTypes.isEmpty() && it.returnType == VIEW
    }.distinctBy { it.toString() }.one("$what: a tab's view")
    // After the new view is in, [replace] shows its name on both of its ways and hides it on one.
    val body = replace.instructions()
    val asked = body.indices.filter { at ->
        ((body[at] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.name == factory.name && it.definingClass == bar.type && it.parameters() == factory.parameters()
        } == true
    }.one("$what: the bar's call to its tab factory")
    val showName = body.drop(asked + 1).mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.definingClass == tabOwner && it.parameterTypes.isEmpty() && it.returnType == "V" }
        .groupBy { it.toString() }.values.filter { it.size == 2 }.one("$what: the call that shows a tab's name").first()

    // A tap on a tab ends in one static method of the bar that posts the navigation.
    val post = bar.methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameters().take(2) == listOf(bar.type, NAVIGATION_IMPL)
    }.one("$what: the bar's way to open a screen")
    val send = post.calls().filter { it.returnType == "V" && it.parameters() == listOf("Ljava/lang/Object;") }
        .distinctBy { it.toString() }.one("$what: the post that opens a screen")
    val events = getter(send.definingClass, post, "the bar's events")
    val navigate = bar.methods.flatMap { it.calls() }.filter {
        it.definingClass == NAVIGATION && it.parameters() == listOf(SCREEN_LOCATION) && it.returnType == NAVIGATION_IMPL
    }.distinctBy { it.toString() }.one("$what: the navigation to a screen")

    // The bar words both of its counts in one method, and hands them over in another.
    val words = bar.methods.filter { method ->
        method.returnType == "V" && method.parameters() == listOf("I", "I") && method.fields().any { it.name == MESSAGES_COUNT }
    }.one("$what: the bar's words for its counts")
    val worded = words.instructions()
    val messages = worded.indices.filter { at ->
        worded[at].opcode == Opcode.SGET && ((worded[at] as ReferenceInstruction).reference as FieldReference).name == MESSAGES_COUNT
    }.one("$what: the words for unread messages")
    val quantity = worded.drop(messages + 1).firstOrNull {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getQuantityString"
    } as? FiveRegisterInstruction ?: throw PatchException("$what: the words for unread messages take no count")
    val argument = listOf(0, 1).filter { words.parameterRegisterNumber(it) == quantity.registerE }.one("$what: the count of unread messages")
    val changed = bar.methods.filter { method ->
        method.returnType == "V" && method.parameterTypes.isEmpty() && method.calls().any {
            it.definingClass == bar.type && it.name == words.name && it.parameters() == words.parameters()
        }
    }.one("$what: the bar's change of counts")
    val counted = changed.instructions()
    val handed = counted.indices.filter { at ->
        ((counted[at] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.definingClass == bar.type && it.name == words.name && it.parameters() == words.parameters()
        } == true
    }.one("$what: the counts the bar hands over")
    val register = (counted[handed] as? FiveRegisterInstruction)?.let { if (argument == 0) it.registerD else it.registerE }
        ?: throw PatchException("$what: the bar no longer hands its counts over in single registers")
    val read = counted.take(handed).last { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register }
    if (read.opcode != Opcode.IGET) throw PatchException("$what: the count of unread messages isn't read from a field")
    val unread = (read as ReferenceInstruction).reference as FieldReference
    val counts = getter(unread.definingClass, changed, "the bar's counts")

    val touch = bar.methods.filter {
        it.name == "dispatchTouchEvent" && it.returnType == "Z" && it.parameters() == listOf("Landroid/view/MotionEvent;")
    }.one("$what: the bar's touch dispatch")
    touch.requireLocals(what, 1)
    val passes = touch.instructions().indices.filter { at ->
        touch.instructions()[at].opcode.let { it == Opcode.INVOKE_SUPER || it == Opcode.INVOKE_SUPER_RANGE }
    }.one("$what: the plain way a touch goes through the bar")
    for (target in listOf(changed, touch)) {
        if ((target.implementation!!.instructions.first() as BuilderInstruction).location.labels.isNotEmpty()) {
            throw PatchException("$what: something in ${target.name} jumps back to its start")
        }
    }
    val inboxRegister = types.size + 1
    if (inboxRegister + 2 > 15) throw PatchException("$what: a tab's constructor takes too many arguments to copy")
    requireStatusMethod("messagesTab")
    listOf("newTab", "showName", "open", "unread").forEach { requireStub(MESSAGES_TAB, it) }

    fun call(reference: MethodReference) =
        if (AccessFlags.INTERFACE.isSet(classDefBy(reference.definingClass).accessFlags)) "invoke-interface" else "invoke-virtual"
    val arguments = kept.mapIndexed { index, (opcode, field) ->
        if (index in named) "move v${index + 1}, p1" else "$opcode v${index + 1}, v$inboxRegister, $field"
    }.joinToString("\n")
    writeStub(MESSAGES_TAB, "newTab", inboxRegister + 3, """
        check-cast p0, ${bar.type}
        iget-object v$inboxRegister, p0, ${inbox.first}
        invoke-virtual { v$inboxRegister }, ${inbox.second}
        move-result-object v$inboxRegister
        new-instance v0, ${model.type}
        $arguments
        invoke-direct/range { v0 .. v${types.size} }, $constructor
        invoke-virtual { p0 }, $state
        move-result-object v1
        iget-object v1, v1, $style
        const/4 v2, 0x0
        iget-object v3, p0, $look
        if-eqz v3, :hush_no_look
        ${call(kind)} { v3 }, $kind
        move-result-object v2
        :hush_no_look
        const/4 v3, 0x0
        invoke-virtual { p0, v0, v1, v2, v3 }, $factory
        move-result-object v0
        ${call(view)} { v0 }, $view
        move-result-object v0
        return-object v0
    """)
    writeStub(MESSAGES_TAB, "showName", 1, """
        check-cast p0, $tabOwner
        ${call(showName)} { p0 }, $showName
        return-void
    """)
    writeStub(MESSAGES_TAB, "open", 2, """
        check-cast p0, ${bar.type}
        sget-object v0, $screen
        invoke-static { v0 }, $navigate
        move-result-object v0
        invoke-virtual { p0 }, $events
        move-result-object p0
        invoke-virtual { p0, v0 }, $send
        return-void
    """)
    writeStub(MESSAGES_TAB, "unread", 1, """
        check-cast p0, ${bar.type}
        invoke-virtual { p0 }, $counts
        move-result-object p0
        iget p0, p0, $unread
        return p0
    """)
    changed.addInstructions(0, "invoke-static/range { p0 .. p0 }, $MESSAGES_COUNT_HOOK")
    touch.addInstructions(0, """
        invoke-static/range { p0 .. p1 }, $MESSAGES_TOUCH_HOOK
        move-result v0
        if-nez v0, :hush_messages_touch
    """, ExternalLabel("hush_messages_touch", touch.getInstruction(passes)))
    enableCapability("messagesTab")
}

/**
 * Search bar at the top answers the tests behind the bottom layout. One that Pinterest has finished with
 * costs nothing, since no account can be in it. With all of them gone the switch has nothing to do.
 */
private fun searchBarTop() {
    if (BOTTOM_SEARCH_EXPERIMENTS.none { pinterestReads(it) }) {
        throw PatchException("Hide navigation buttons: Pinterest checks none of ${BOTTOM_SEARCH_EXPERIMENTS.joinToString()} any more")
    }
    askExtensionFirstForExperiments()
    enableCapability("searchBarTop")
}

internal const val BAR_NAMES_HOOK = "$INTERFACE_CONTROLS->barNames(I)Z"
/** The feature Pinterest asks about before it puts names under the bottom bar's icons; enum names survive. */
internal const val BAR_NAMES_FEATURE = "NAV_BAR_LABEL"

/** One place Pinterest asks about [BAR_NAMES_FEATURE]: the [moveResult] index whose [register] takes the answer. */
internal class BarNamesRead(val method: Method, val moveResult: Int, val register: Int)

/**
 * Every place Pinterest asks whether the bottom bar wears names: the feature's enum value loaded,
 * handed straight to a check that takes only that enum and answers a boolean, and the answer moved
 * into a register. 14.47.0 asks twice, where the main screen sets the bar up and in the lazy value
 * that picks each tab's size and style. Places that only store or list the value don't match.
 */
internal fun barNamesReads(): List<BarNamesRead> {
    val found = mutableListOf<BarNamesRead>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        for (method in owner.methods) {
            val body = method.instructions()
            for (at in 0 until body.size - 2) {
                if (body[at].opcode != Opcode.SGET_OBJECT) continue
                val field = (body[at] as ReferenceInstruction).reference as FieldReference
                if (field.name != BAR_NAMES_FEATURE || field.type != field.definingClass) continue
                val feature = (body[at] as OneRegisterInstruction).registerA
                val check = (body[at + 1] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (check.returnType != "Z" || check.parameters() != listOf(field.type)) continue
                val passes = when (val call = body[at + 1]) {
                    is FiveRegisterInstruction -> call.registerCount == 2 && call.registerD == feature
                    is RegisterRangeInstruction -> call.registerCount == 2 && call.startRegister + 1 == feature
                    else -> false
                }
                if (!passes || body[at + 2].opcode != Opcode.MOVE_RESULT) continue
                found += BarNamesRead(method, at + 2, (body[at + 2] as OneRegisterInstruction).registerA)
            }
        }
    }
    return found
}

/**
 * #67: Hide bottom bar names answers no each time Pinterest asks whether the bottom bar wears
 * names. Pinterest then builds the bar it had before names came in, icons only at the shorter
 * height, so the dark area behind it shrinks too. The answer goes through the extension right
 * after Pinterest moves it into its register, so a branch that lands past the read keeps
 * Pinterest's own value. Pinterest asks while it builds the bar, so the switch takes a restart.
 */
internal fun barNames() {
    val reads = barNamesReads()
    if (reads.isEmpty()) throw PatchException("Hide navigation buttons: Pinterest no longer asks about $BAR_NAMES_FEATURE")
    requireStatusMethod("barNames")
    for ((method, inMethod) in reads.groupBy { it.method }) {
        val target = mutable(method)
        for (read in inMethod.sortedByDescending { it.moveResult }) {
            target.addInstructions(read.moveResult + 1, """
                invoke-static/range { v${read.register} .. v${read.register} }, $BAR_NAMES_HOOK
                move-result v${read.register}
            """)
        }
    }
    enableCapability("barNames")
}

/** Fold tabs visually without changing their indexes or the host's navigation models. */
@Suppress("unused")
val hideNavigationButtonsPatch = patch(
    name = "Hide navigation buttons",
    description = "Lets you hide the Create, Notifications and Search buttons in the bottom bar, each with its own " +
        "switch. The Create and Notifications switches also cover those buttons at the top of Home. Home and " +
        "Profile stay. Two more switches take the row of tabs off the top of Home and make a second press on " +
        "Search open the keyboard. Another hides the red dot on Notifications, and a color row paints that dot " +
        "when it shows. One more adds a Messages tab at the end of the bar that opens Pinterest's list of " +
        "conversations, and another takes the names out from under the bar's icons so the bar is shorter again. " +
        "The last puts the search bar back at the top on accounts where Pinterest moved it to the " +
        "bottom. An Opening tab row picks the tab Pinterest opens on when you start it from its icon, and an " +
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
        requireStatusMethod("searchBarTop")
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
        optionalTarget("Hide navigation buttons", "Messages tab") { messagesTab(navigation, model, replace) }
        optionalTarget("Hide navigation buttons", "Search bar at the top") { searchBarTop() }
        optionalTarget("Hide navigation buttons", "Hide bottom bar names") { barNames() }
        enableCapability("navigationButtons")
        enableStatus("hideNavigationButtons")
    }
}
