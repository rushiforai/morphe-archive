/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.maintabs

import app.morphe.util.names.origString
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.definitionReaches
import app.morphe.util.namedRegisters
import app.morphe.util.superclassChain
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull

private const val PATCH = "Hide Contacts tab"
internal const val MAIN_TABS = "$EXTENSION_PACKAGE/misc/MainTabs;"
private const val STRINGS = "Lorg/telegram/messenger/R\$string;->"
internal const val CONTACTS_LABEL = "${STRINGS}MainTabsContacts:I"
internal const val CALLS_LABEL = "${STRINGS}MainTabsCalls:I"
internal const val CONTACTS_SCREEN = "Lorg/telegram/ui/ContactsActivity;"
internal const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val CONTEXT = "Landroid/content/Context;"
private const val VIEW = "Landroid/view/View;"
private const val OBJECT = "Ljava/lang/Object;"
internal const val TABS_SHOWN = "$MAIN_TABS->tabsShown(Ljava/lang/Object;Z)V"
internal const val SWIPE_TARGET = "$MAIN_TABS->swipeTarget(Ljava/lang/Object;I)I"
internal const val BAR_POSITION = "$MAIN_TABS->barPosition(Ljava/lang/Object;F)F"

/**
 * The Contacts page, second on the main screen while Telegram shows Contacts rather than News
 * there. MainTabs.CONTACTS holds the same number.
 */
internal const val CONTACTS = 1

/** How many page numbers [pagesBuilt] tries. The main screen has four pages. */
private const val PAGES = 8

/** How many instructions [pagesBuilt] follows for one page number before it gives up. */
private const val WALK_STEPS = 4000

/** How many of the screen's own checks deep [pagesBuilt] follows a call for the answer it gives. */
private const val CHECK_DEPTH = 3

internal val CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)
private val MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val WAY_TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)
private val RETURNS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)
private val CHECK_RESULTS = setOf("Z", "I")
private val LITERAL_MATH: Map<Opcode, (Int, Int) -> Int> = mapOf(
    Opcode.XOR_INT_LIT8 to { a, b -> a xor b }, Opcode.XOR_INT_LIT16 to { a, b -> a xor b },
    Opcode.ADD_INT_LIT8 to { a, b -> a + b }, Opcode.ADD_INT_LIT16 to { a, b -> a + b },
)
private val REGISTER_MATH: Map<Opcode, (Int, Int) -> Int> = mapOf(
    Opcode.XOR_INT_2ADDR to { a, b -> a xor b }, Opcode.ADD_INT_2ADDR to { a, b -> a + b }, Opcode.SUB_INT_2ADDR to { a, b -> a - b },
)
private val COMPARES: Map<Opcode, (Int, Int) -> Boolean> = mapOf(
    Opcode.IF_EQ to { a, b -> a == b }, Opcode.IF_NE to { a, b -> a != b },
    Opcode.IF_LT to { a, b -> a < b }, Opcode.IF_GE to { a, b -> a >= b },
    Opcode.IF_GT to { a, b -> a > b }, Opcode.IF_LE to { a, b -> a <= b },
)
private val ZERO_TESTS = mapOf(
    Opcode.IF_EQZ to Opcode.IF_EQ, Opcode.IF_NEZ to Opcode.IF_NE, Opcode.IF_LTZ to Opcode.IF_LT,
    Opcode.IF_GEZ to Opcode.IF_GE, Opcode.IF_GTZ to Opcode.IF_GT, Opcode.IF_LEZ to Opcode.IF_LE,
)

@Suppress("unused")
val hideContactsTabPatch = bytecodePatch(
    name = PATCH,
    description = "Removes the Contacts tab from the bar at the bottom of the main screen, and swiping doesn't open its page " +
        "either. The Calls or Settings tab stays as Telegram has it, and the chat list's new message button still opens your " +
        "contacts. A second switch, Compact bottom bar, makes that bar shorter and only as wide as its tabs need. A third, " +
        "Side menu, brings back a menu that slides in when you swipe right on the chat list. All three start off. Turn them " +
        "on in HushTelegram settings > Chat list.",
    default = true,
) {
    category("Chats")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        val plan = resolveMainTabs()
        requireStatusMethod("hideNewsTab")
        requireStatusMethod("compactTabBar")
        requireStatusMethod("sideMenu")
        requireStatusMethod("hideNewMessage")
        requireStatusMethod("barOutline")
        requireStatusMethod("hideDownloadsButton")
        requireStatusMethod("alwaysShowDownloadsButton")
        requireStatusMethod("keepSearchField")
        val hideNews = resolveHideNewsTab(plan)
        val compact = resolveCompactBar(plan)
        val side = resolveSideMenu(plan)
        val newMessage = resolveNewMessageButton()
        val outline = resolveBarOutline(plan)
        val downloads = resolveDownloadsButton()
        val shown = resolveDownloadsShown(downloads)
        val icon = resolveDownloadsIcon()
        val pin = resolveSearchFieldPin()
        // Assembled on copies first, so a refusal leaves the app untouched.
        plan.insert { target, apply -> apply(MutableMethod(ImmutableMethod.of(target))) }
        hideNews.rehearse()
        compact.rehearse()
        side.rehearse()
        newMessage.rehearse()
        outline.rehearse()
        downloads.rehearse()
        shown.rehearse()
        pin.rehearse()
        downloads.redrawStub()?.let { writeStub(MAIN_TABS, "redrawDownloads", 1, it, install = false) }
        icon.stub()?.let { writeStub(MAIN_TABS, "settleDownloadsIcon", 2, it, install = false) }
        pin.againStub()?.let { writeStub(PINNED_SEARCH, "scrollAgain", 2, it, install = false) }
        writeMainTabsStubs(plan)
        plan.insert { target, apply -> apply(target) }
        // Each extra switch's own targets: a build where one changed keeps the Contacts switch.
        if (hideNews.missing == null) {
            hideNews.apply()
            enableCapability("hideNewsTab")
        } else {
            patchLog.warning("$PATCH: ${hideNews.missing}. The patch goes on without Hide News tab.")
        }
        if (compact.missing == null) {
            compact.apply()
            enableCapability("compactTabBar")
        } else {
            patchLog.warning("$PATCH: ${compact.missing}. The patch goes on without the compact bar.")
        }
        if (side.missing == null) {
            side.apply(this)
            enableCapability("sideMenu")
        } else {
            patchLog.warning("$PATCH: ${side.missing}. The patch goes on without the side menu.")
        }
        if (newMessage.missing == null) {
            newMessage.apply()
            enableCapability("hideNewMessage")
        } else {
            patchLog.warning("$PATCH: ${newMessage.missing}. The patch goes on without the new message switch.")
        }
        if (outline.missing == null) {
            outline.apply()
            enableCapability("barOutline")
        } else {
            patchLog.warning("$PATCH: ${outline.missing}. The patch goes on without the bar outline.")
        }
        if (downloads.missing == null) {
            downloads.apply()
            // The chat list under the settings draws its button again as they close, for both Downloads switches.
            val redraw = downloads.redrawStub()
            if (redraw != null) {
                writeStub(MAIN_TABS, "redrawDownloads", 1, redraw)
            } else {
                patchLog.warning("$PATCH: ${downloads.redrawMissing}. The Downloads switches go on from the chat list's next update.")
            }
            enableCapability("hideDownloadsButton")
        } else {
            patchLog.warning("$PATCH: ${downloads.missing}. The patch goes on without the Downloads switch.")
        }
        // After the Downloads switch's call, which sits further down the same method.
        if (shown.missing == null) {
            shown.apply()
            enableCapability("alwaysShowDownloadsButton")
            // The icon settles from the button's draw hook, which goes in with the redraw.
            val settle = icon.stub()
            if (settle != null && downloads.redrawMissing == null) {
                writeStub(MAIN_TABS, "settleDownloadsIcon", 2, settle)
            } else {
                patchLog.warning("$PATCH: ${icon.missing ?: downloads.redrawMissing}. Always show Downloads button keeps Telegram's looping arrow.")
            }
        } else {
            patchLog.warning("$PATCH: ${shown.missing}. The patch goes on without Always show Downloads button.")
        }
        if (pin.missing == null) {
            pin.apply()
            // The chat lists under the settings move their bars again as they close, so the switch takes hold both ways.
            val again = pin.againStub()
            if (again != null) {
                writeStub(PINNED_SEARCH, "scrollAgain", 2, again)
            } else {
                patchLog.warning("$PATCH: ${pin.againMissing}. Keep the search field showing goes on from the chat list's next scroll.")
            }
            enableCapability("keepSearchField")
        } else {
            patchLog.warning("$PATCH: ${pin.missing}. The patch goes on without Keep the search field showing.")
        }
        enableStatus("hideContactsTab")
    }
}

/**
 * One of the pager's two swipe questions, overridden for the main screen: [method] answers whether
 * the page showing lets a swipe go [forward] (or back). They stay Telegram's; the side menu asks the
 * backward one.
 */
internal class SwipeGate(val method: MutableMethod, val forward: Boolean)

/**
 * Where the pager's start of a swipe keeps the page it turns to: the write at [at] of [method] puts
 * [value], the page showing plus or minus one, into [field] of the pager in [self].
 */
internal class SwipeNext(val method: MutableMethod, val at: Int, val self: Int, val value: Int, val field: String)

/**
 * Where the main screen's pager hands its screen the position the bar lights its tabs by: [method]
 * reads it into [position] with the instruction before [at] and calls the screen in [screen] at [at].
 */
internal class BarHighlight(val method: MutableMethod, val at: Int, val screen: Int, val position: Int)

/**
 * A call in the main screen's build, at [at] of [method], that sets the Contacts tab after the bar's
 * method already hid it. [self] holds the screen there and [animated] is the flag the call passes.
 */
internal class TabSetAgain(val method: MutableMethod, val at: Int, val self: Int, val animated: Int)

/**
 * What the main screen is made of, by the shapes that find it.
 *
 * @property screen the main screen's class
 * @property tabs its array of tab views
 * @property contactsTab where in [tabs] the Contacts tab sits
 * @property bar its tab bar
 * @property setTab the bar's call that shows or hides one tab view, with or without animation
 * @property shown the screen's method that sets which tabs the bar shows, and [shownAt] the
 *   instruction right after it sets the Contacts tab, where the hook goes
 * @property news the screen's own record of whether Telegram shows News where Contacts was
 * @property pager the screen's pager, a field of its superclass
 * @property pagerScreen the pager's field that holds the screen
 * @property position the pager's page showing now
 * @property slide the pager's animated turn to a page
 * @property set the pager's plain setter of the page, which the screen uses while it builds
 * @property mark the screen's marking of the selected tab
 * @property swipeStart the pager's start of a swipe, which takes the event and whether it goes forward
 * @property next where [swipeStart] keeps the page the swipe turns to, which the runtime moves past Contacts
 * @property highlight where the pager hands its screen the position the bar lights its tabs by
 * @property hostFlag the app's own switch that drops the Contacts page (Plus has one), or null
 * @property pins each read of [hostFlag] in the main screen and its pager, which reads off once patched
 * @property setAgain the build's own later settings of the Contacts tab, each followed by the hide
 */
internal class MainTabsPlan(
    val screen: String,
    val tabs: String,
    val contactsTab: Int,
    val bar: String,
    val setTab: String,
    val shown: MutableMethod,
    val shownAt: Int,
    val news: String,
    val pager: String,
    val pagerScreen: String,
    val position: String,
    val slide: String,
    val set: String,
    val mark: String,
    val gates: List<SwipeGate>,
    val swipeStart: String,
    val next: SwipeNext,
    val highlight: BarHighlight,
    val hostFlag: String? = null,
    val pins: List<Pair<MutableMethod, Int>> = emptyList(),
    val setAgain: List<TabSetAgain> = emptyList(),
) {
    /** The app's own switch read off, the way the patch leaves the main screen reading it. */
    val folds: Map<String, Int> get() = hostFlag?.let { mapOf(it to 0) }.orEmpty()

    /**
     * Hands each method that gets code to [change] with the edit that does it, copy or real. The
     * pins go first: they keep every index, and the inserts after them don't. The last of the
     * build's own settings goes in first, so the earlier ones keep their indices too.
     */
    fun insert(change: (MutableMethod, (MutableMethod) -> Unit) -> Unit) {
        pins.forEach { (method, at) -> change(method) { pin(it, at) } }
        change(shown) { tabsShown(it, shownAt) }
        change(next.method) { swipeTarget(it, next) }
        change(highlight.method) { barPosition(it, highlight) }
        setAgain.sortedByDescending { it.at }.forEach { again -> change(again.method) { hideAgain(it, again) } }
    }
}

/** The app's own Contacts switch, read at [at], reads off: the same register gets a zero of the same length. */
private fun pin(target: MutableMethod, at: Int) {
    val register = target.getInstruction(at).namedRegisters()[0]
    target.replaceInstruction(at, "const/16 v$register, 0x0")
    if (target.getInstruction(at).opcode != Opcode.CONST_16) {
        throw PatchException("$PATCH: the app's own Contacts switch at ${target.origString()} [$at] didn't read off")
    }
}

/**
 * Right after the tab method sets the Contacts tab: the extension gets the screen and whether
 * Telegram animates the change, and hides Contacts the same way. The method goes on to set the
 * tabs after it, which never touches Contacts again.
 */
private fun tabsShown(target: MutableMethod, at: Int) {
    val self = target.localRegisterCount()
    target.addInstructionsAtControlFlowLabel(at, "invoke-static {v$self, v${target.parameterRegisterNumber(0)}}, $TABS_SHOWN")
}

/** Right behind the build's own setting of the Contacts tab: the same hook, so the hide has the last word. */
private fun hideAgain(target: MutableMethod, again: TabSetAgain) {
    target.addInstructionsAtControlFlowLabel(again.at + 1, "invoke-static {v${again.self}, v${again.animated}}, $TABS_SHOWN")
}

/**
 * Right after the swipe start keeps the page it turns to: the pager and that page go to the
 * extension, and its answer is kept in the same place. A swipe that would land on the hidden
 * Contacts page goes on to the page past it, before the pager loads the page it turns to.
 */
private fun swipeTarget(target: MutableMethod, next: SwipeNext) {
    target.addInstructions(next.at + 1, """
        invoke-static {v${next.self}, v${next.value}}, $SWIPE_TARGET
        move-result v${next.value}
        iput v${next.value}, v${next.self}, ${next.field}
    """)
}

/** Right before the pager hands its screen the bar's position: the extension gets the screen and that position first. */
private fun barPosition(target: MutableMethod, highlight: BarHighlight) {
    target.addInstructions(highlight.at, """
        invoke-static {v${highlight.screen}, v${highlight.position}}, $BAR_POSITION
        move-result v${highlight.position}
    """)
}

/**
 * Telegram's main screen builds its bar from tab views it keeps in an array, labelled Chats, News,
 * Contacts, Settings, Calls and Profile, and one method of the screen shows or hides each of the
 * middle ones. News takes Contacts' place when Telegram turns it on, a choice the screen keeps in a
 * field. Its pages sit in a pager its superclass holds, a subclass of Telegram's swipeable pager
 * that asks the page in view before a swipe goes on or back.
 */
internal fun BytecodePatchContext.resolveMainTabs(): MainTabsPlan {
    requireStatusMethod("hideContactsTab")
    controlHook(MAIN_TABS, "tabsShown", listOf(OBJECT, "Z"), "V")
    controlHook(MAIN_TABS, "swipeTarget", listOf(OBJECT, "I"), "I")
    controlHook(MAIN_TABS, "barPosition", listOf(OBJECT, "F"), "F")
    controlHook(MAIN_TABS, "hideContacts", listOf(OBJECT, "Z"), "Z")
    controlHook(MAIN_TABS, "page", listOf(OBJECT), "I")
    controlHook(MAIN_TABS, "showChats", listOf(OBJECT, "Z"), "V")
    controlHook(MAIN_TABS, "hostHidesContacts", listOf(), "Z")
    controlHook(MAIN_TABS, "contactsShown", listOf(OBJECT), "Z")
    controlHook(MAIN_TABS, "pagerScreen", listOf(OBJECT), OBJECT)

    // The main screen: the one view that labels both the Contacts and the Calls tab as it builds.
    val screens = mutableListOf<String>()
    forEachClassMentioning(Mention.allReferences(listOf(CONTACTS_LABEL, CALLS_LABEL))) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        if (cls.methods.any { m -> isBuild(m) && m.controlBody().let { body ->
                listOf(CONTACTS_LABEL, CALLS_LABEL).all { ref -> body.any { it.controlRef() == ref } } } }) {
            screens += cls.type
        }
    }
    shape(screens.size == 1, "the main screen is missing or ambiguous (${screens.size})")
    val screenType = screens.single()
    val screen = tgMutableClassDefBy(screenType)
    val build = screen.methods.single(::isBuild)
    val body = build.controlBody()
    val flow = ControlFlow.of(build)

    // Its tab views: the array it makes and keeps, and where in it the Contacts tab goes.
    val kept = body.indices.mapNotNull { i ->
        val array = body[i]
        val store = body.getOrNull(i + 1) ?: return@mapNotNull null
        val field = store.controlField()
        if (array.opcode == Opcode.NEW_ARRAY && store.opcode == Opcode.IPUT_OBJECT && field?.origDefiningClass == screenType &&
            field.origType == array.controlRef() && store.namedRegisters()[0] == array.namedRegisters()[0]) field.toString() else null
    }.distinct()
    shape(kept.size == 1, "the main screen no longer keeps one array of tabs (${kept.size})")
    val tabs = kept.single()
    val tabType = tabs.substringAfter(":[")
    val contactsReads = body.indices.filter { body[it].controlRef() == CONTACTS_LABEL }
    shape(contactsReads.size == 1, "the main screen labels Contacts more than once")
    val label = contactsReads.single()
    val stored = (label + 1 until body.size).firstOrNull { body[it].opcode == Opcode.APUT_OBJECT }
        ?: throw shapeError("the Contacts tab is no longer stored with the tabs")
    shape((label + 1 until stored).none { body[it].controlRef()?.startsWith(STRINGS) == true },
        "another tab is labelled before the Contacts tab is stored")
    val (tab, array, index) = body[stored].namedRegisters()
    val labelRegister = body[label].namedRegisters()[0]
    val result = defined(flow, stored, tab)
    shape(result != null && body[result].opcode == Opcode.MOVE_RESULT_OBJECT && result > label + 1 &&
        labelRegister in body[result - 1].namedRegisters() && flow.definitionReaches(label, result - 1, labelRegister),
        "the tab stored after the Contacts label isn't the one made with it")
    val tabsRead = defined(flow, stored, array)
    shape(tabsRead != null && body[tabsRead].opcode == Opcode.IGET_OBJECT && body[tabsRead].controlRef() == tabs,
        "the Contacts tab no longer goes into the kept tabs")
    // The stub hands the place to the bar with a four-bit constant.
    val contactsTab = constant(body, flow, stored, index)?.takeIf { it in 0..7 }
        ?: throw shapeError("the Contacts tab no longer has a plain place among the tabs")

    // Plus has a switch of its own that drops the Contacts page, which its page builder reads, or
    // one of the screen's checks it calls does.
    val builder = pageBuilder(screen) ?: throw shapeError("the main screen no longer builds its Contacts page from a page number")
    val hostFlags = pageChecks(screen, builder).flatMap { m -> m.controlBody().filter { it.opcode == Opcode.SGET_BOOLEAN } }
        .mapNotNull { it.controlRef() }.distinct()
    shape(hostFlags.size <= 1, "the main screen's pages follow more than one switch of the app's own (${hostFlags.size})")
    val hostFlag = hostFlags.singleOrNull()
    val folds = hostFlag?.let { mapOf(it to 0) }.orEmpty()

    // The method that sets which tabs the bar shows, called with whether to animate once the bar
    // is built: it shows or hides tab views from the kept array, the Contacts tab once.
    val toggles = body.indices.mapNotNull { at ->
        val c = body[at].call()
        if (body[at].opcode != Opcode.INVOKE_VIRTUAL || c == null || c.origDefiningClass != screenType ||
            c.origParameterTypes != listOf("Z") || c.origReturnType != "V") null else body[at].controlRef()
    }.distinct().mapNotNull { ref ->
        screen.methods.singleOrNull { signature(it) == ref && !AccessFlags.STATIC.isSet(it.accessFlags) }?.takeIf { m ->
            val code = m.controlBody()
            val codeFlow = ControlFlow.of(m)
            code.indices.any { tabShown(code, codeFlow, it, tabs) != null }
        }
    }
    shape(toggles.size == 1, "the main screen no longer sets its tabs in one method (${toggles.size})")
    val shown = toggles.single()
    val shownRef = signature(shown)
    val shownBody = shown.controlBody()
    val shownFlow = ControlFlow.of(shown)
    val tabCalls = shownBody.indices.filter { tabShown(shownBody, shownFlow, it, tabs) != null }
    shape(tabCalls.map { shownBody[it].controlRef() }.distinct().size == 1, "the main screen's tabs are no longer shown by one call")
    val setTab = shownBody[tabCalls.first()].controlRef()!!
    val bars = tabCalls.map { at ->
        val barRead = defined(shownFlow, at, shownBody[at].namedRegisters()[0]) ?: throw shapeError("the tabs are no longer shown by one bar")
        shape(shownBody[barRead].opcode == Opcode.IGET_OBJECT && shownBody[barRead].controlField()?.origDefiningClass == screenType,
            "the tabs are no longer shown by the screen's own bar")
        shownBody[barRead].controlRef()!!
    }.distinct()
    shape(bars.size == 1, "the main screen's tabs are shown by different bars")
    val bar = bars.single()
    val barType = bar.substringAfter(":")
    shape(setTab.substringBefore("->") in superclassChain(barType).toList(), "the tab bar can't show or hide its tabs")
    val contactsCalls = tabCalls.filter { tabShown(shownBody, shownFlow, it, tabs) == contactsTab }
    shape(contactsCalls.size == 1, "the tab method no longer sets the Contacts tab once (${contactsCalls.size})")
    val shownAt = contactsCalls.single() + 1
    val self = shown.localRegisterCount()
    val animated = shown.parameterRegisterNumber(0)
    shape(self <= 15 && animated <= 15, "the tab method's registers are out of a call's reach")
    shown.requireThisIntact(PATCH, listOf(shownAt))
    shown.requireParameterIntact(PATCH, 0, listOf(shownAt))

    // With News on, Telegram builds the News page in Contacts' place and shows its tab instead. The
    // screen keeps that choice in a field the tab method reads: off, Contacts is the second page,
    // and on, there's no Contacts page at all.
    val newsChoices = shownBody.filter { it.opcode == Opcode.IGET_BOOLEAN && it.controlField()?.origDefiningClass == screenType }
        .mapNotNull { it.controlRef() }.distinct().filter { field ->
            pagesBuilt(screen, CONTACTS_SCREEN, folds + (field to 0)) == listOf(CONTACTS) &&
                pagesBuilt(screen, CONTACTS_SCREEN, folds + (field to 1)) == emptyList<Int>()
        }
    shape(newsChoices.size == 1, "the main screen no longer trades Contacts for News by one choice (${newsChoices.size})")
    val news = newsChoices.single()

    // A build that goes on to set the Contacts tab once that method has run would bring the tab
    // back, so the hide comes again right behind each such call.
    val firstShown = body.indices.first { body[it].controlRef() == shownRef }
    val setAgain = body.indices.filter { at ->
        at > firstShown && body[at].opcode == Opcode.INVOKE_VIRTUAL && body[at].controlRef() == setTab &&
            tabShown(body, flow, at, tabs) == contactsTab
    }.map { at ->
        val registers = body[at].namedRegisters()
        val animatedHere = registers[3]
        val barRead = defined(flow, at, registers[0])
        shape(barRead != null && body[barRead].opcode == Opcode.IGET_OBJECT && body[barRead].controlRef() == bar,
            "the Contacts tab is set again by something other than the screen's bar")
        val holder = body[barRead!!].namedRegisters()[1]
        shape(holdsThis(build, body, flow, at, holder), "the screen is out of reach where the Contacts tab is set again")
        shape(holder <= 15 && animatedHere <= 15, "the registers where the Contacts tab is set again are out of a call's reach")
        TabSetAgain(build, at, holder, animatedHere)
    }

    // The pager: the superclass's one field whose type answers the two swipe questions for this screen.
    val superType = screen.superclass ?: throw shapeError("the main screen has no superclass")
    val holder = tgClassDefByOrNull(superType) ?: throw shapeError("the main screen's superclass is missing")
    val pagers = holder.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.origType.startsWith("L") }.mapNotNull { field ->
        val type = tgClassDefByOrNull(field.type) ?: return@mapNotNull null
        val base = type.superclass?.let(::classDefByOrNull) ?: return@mapNotNull null
        val turn = swipeTurn(base) ?: return@mapNotNull null
        val own = listOf(turn.forward, turn.backward).map { name -> type.methods.singleOrNull { gateShape(it, name) } }
        if (own.any { it == null }) null else Triple(field, type, turn)
    }
    shape(pagers.size == 1, "the main screen's pager is missing or ambiguous (${pagers.size})")
    val (pagerField, pagerClass, turn) = pagers.single()
    val pager = "${pagerField.definingClass}->${pagerField.name}:${pagerField.type}"
    val pagerChain = superclassChain(pagerClass.type).toList()

    val gates = listOf(true to turn.forward, false to turn.backward).map { (forward, name) ->
        val method = tgMutableClassDefBy(pagerClass.type).methods.single { gateShape(it, name) }
        val what = "the pager's ${if (forward) "forward" else "backward"} swipe question"
        // Only the main screen's pages answer it, which makes it the main screen's pager alone.
        shape(method.controlBody().any { it.opcode == Opcode.CHECK_CAST && it.controlRef() == screenType },
            "$what no longer belongs to the main screen")
        SwipeGate(method, forward)
    }

    // A swipe goes past the hidden Contacts page rather than stopping, so the page the swipe start
    // turns to goes to the runtime, and the bar's light follows the pager past Contacts too.
    val start = tgMutableClassDefBy(turn.start.substringBefore("->")).methods.single { signature(it) == turn.start }
    val next = swipeNext(start, turn.position)
    val highlight = barHighlight(tgMutableClassDefBy(pagerClass.type).methods, screenType)

    // The pager's way back to its screen: the field its swipe questions read and cast to the screen.
    val pagerScreens = gates.flatMap { gate ->
        val code = gate.method.controlBody()
        code.indices.filter { at ->
            code[at].opcode == Opcode.IGET_OBJECT && code[at].controlField()?.origType == superType &&
                code.getOrNull(at + 1)?.let { it.opcode == Opcode.CHECK_CAST && it.controlRef() == screenType } == true
        }.map { code[it].controlRef()!! }
    }.distinct()
    shape(pagerScreens.size == 1, "the pager no longer knows its screen (${pagerScreens.size})")
    val pagerScreen = pagerScreens.single()

    // The pager's animated turn to a page, which the screen uses to slide to the page a tab opens.
    val slides = screen.methods.flatMap { m ->
        m.controlBody().filter { call ->
            call.opcode == Opcode.INVOKE_VIRTUAL && call.call()?.let { c ->
                c.origDefiningClass in pagerChain && c.origParameterTypes == listOf("I") && c.origReturnType == "Z"
            } == true
        }.mapNotNull { it.controlRef() }
    }.distinct()
    shape(slides.size == 1, "the main screen no longer slides its pager to a page one way (${slides.size})")
    val slide = slides.single()

    // The mark on the selected tab: the build's first call of the screen's own after the tab
    // method that takes the page the pager shows and whether to animate.
    val markAt = (firstShown + 1 until body.size).firstOrNull { at ->
        body[at].opcode == Opcode.INVOKE_VIRTUAL && body[at].call()?.let { c ->
            c.origDefiningClass == screenType && c.origParameterTypes == listOf("I", "Z") && c.origReturnType == "V"
        } == true
    } ?: throw shapeError("the main screen no longer marks a tab once its tabs are set")
    val pageRead = defined(flow, markAt, body[markAt].namedRegisters()[1])
    shape(pageRead != null && body[pageRead].opcode == Opcode.MOVE_RESULT && body[pageRead - 1].call()?.let { c ->
        c.origDefiningClass in pagerChain && c.origParameterTypes.isEmpty() && c.origReturnType == "I"
    } == true, "the main screen no longer marks the tab of the page its pager shows")
    val mark = body[markAt].controlRef()!!

    // The pager's plain page setter: the superclass sets the page it keeps with it while it builds the view.
    val holderBuild = holder.methods.filter(::isBuild)
    shape(holderBuild.size == 1, "the main screen's superclass no longer builds the pager")
    val holderBody = holderBuild.single().controlBody()
    val holderFlow = ControlFlow.of(holderBuild.single())
    val sets = holderBody.indices.filter { at ->
        val c = holderBody[at].call()
        holderBody[at].opcode == Opcode.INVOKE_VIRTUAL && c != null && c.origDefiningClass in pagerChain &&
            c.origParameterTypes == listOf("I") && c.origReturnType == "V" &&
            holderFlow.writesReaching(at, holderBody[at].namedRegisters()[1]).any { write ->
                write >= 0 && holderBody[write].opcode == Opcode.IGET &&
                    holderBody[write].controlField()?.let { it.origDefiningClass == superType && it.origType == "I" } == true
            }
    }.map { holderBody[it].controlRef()!! }.distinct()
    shape(sets.size == 1, "the pager's first page is no longer set while the screen builds (${sets.size})")
    val set = sets.single()

    // The app's own switch reads off wherever the main screen, its superclass, its pager and what
    // the superclass builds read it, so the pages stay Telegram's and the extension hides
    // Contacts for either switch. Its settings row and the rest of the app keep reading it.
    val pins = hostFlag?.let { flag ->
        val built = holderBody.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.controlRef() }
        val owners = (listOf(screenType, superType, pagerClass.type) + built).mapNotNull { tgMutableClassDefByOrNull(it) }
        owners.distinctBy { it.type }.flatMap { cls ->
            cls.methods.flatMap { m ->
                val code = m.controlBody()
                shape(code.none { it.opcode == Opcode.SPUT_BOOLEAN && it.controlRef() == flag },
                    "the main screen sets the app's own Contacts switch")
                code.indices.filter { code[it].opcode == Opcode.SGET_BOOLEAN && code[it].controlRef() == flag }.map { m to it }
            }
        }
    }.orEmpty()

    // Everything the extension's stubs name has to be reachable from it.
    listOf(tabs, bar, pager, turn.position, news, pagerScreen).forEach { requireReachable(it, static = false) }
    listOf(setTab, slide, set, mark).forEach { requireReachable(it, static = false) }
    hostFlag?.let { requireReachable(it, static = true) }
    shape(tgClassDefByOrNull(tabType)?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } == true, "the tab views are inaccessible")

    return MainTabsPlan(screenType, tabs, contactsTab, bar, setTab, shown, shownAt, news, pager, pagerScreen, turn.position, slide, set,
        mark, gates, turn.start, next, highlight, hostFlag, pins, setAgain)
}

/**
 * Where the pager's start of a swipe keeps the page it turns to: its one write of a page number of
 * its own other than the page showing, which only the page showing plus or minus one reaches, put
 * on the pager itself before it loads that page.
 */
private fun swipeNext(start: MutableMethod, position: String): SwipeNext {
    val body = start.controlBody()
    val flow = ControlFlow.of(start)
    val writes = body.indices.filter { at ->
        val field = body[at].controlField()
        body[at].opcode == Opcode.IPUT && field?.definingClass == start.definingClass && field.type == "I" &&
            body[at].controlRef() != position && flow.writesReaching(at, body[at].namedRegisters()[0]).let { reaching ->
                reaching.isNotEmpty() && reaching.all { it >= 0 && body[it].opcode == Opcode.ADD_INT_2ADDR }
            }
    }
    shape(writes.size == 1, "the pager's start of a swipe no longer keeps the page it turns to in one place (${writes.size})")
    val at = writes.single()
    val (value, self) = body[at].namedRegisters()
    shape(self == start.localRegisterCount(), "the pager's start of a swipe keeps the page it turns to off the pager")
    start.requireThisIntact(PATCH, listOf(at))
    shape(value <= 15 && self <= 15, "the page the pager's start of a swipe turns to is out of a call's reach")
    shape(fallsOnlyInto(flow, at + 1), "something jumps in right after the pager's start of a swipe keeps the page it turns to")
    return SwipeNext(start, at, self, value, body[at].controlRef()!!)
}

/**
 * Where the main screen's pager hands its screen the position the bar lights its tabs by: its one
 * method calling the screen with whether to animate and that position, which it hands on as soon
 * as it reads it.
 */
private fun barHighlight(methods: Collection<MutableMethod>, screenType: String): BarHighlight {
    fun hands(it: Instruction) = it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.let { c ->
        c.origDefiningClass == screenType && c.origParameterTypes == listOf("Z", "F") && c.origReturnType == "V"
    } == true
    fun reads(it: Instruction) = it.call()?.let { c -> c.origReturnType == "F" && c.origParameterTypes.isEmpty() } == true
    val updates = methods.filter { m -> m.controlBody().let { code -> code.any(::hands) && code.any(::reads) } }
    shape(updates.size == 1, "the main screen's pager no longer hands its screen the bar's position in one place (${updates.size})")
    val update = updates.single()
    val body = update.controlBody()
    val at = body.indexOfFirst(::reads) + 2
    shape(body.getOrNull(at - 1)?.opcode == Opcode.MOVE_RESULT && body.getOrNull(at)?.let(::hands) == true,
        "the main screen's pager no longer hands its screen the bar's position as it reads it")
    val position = body[at - 1].namedRegisters().single()
    val (screen, _, handed) = body[at].namedRegisters()
    shape(handed == position, "the main screen's pager hands its screen another position than the one it reads")
    shape(fallsOnlyInto(ControlFlow.of(update), at), "something jumps in where the main screen's pager hands its screen the bar's position")
    return BarHighlight(update, at, screen, position)
}

/** Whether the only way into [index] is falling through from the instruction before it. */
private fun fallsOnlyInto(flow: ControlFlow, index: Int) = flow.exceptional.none { index in it } &&
    flow.normal.indices.all { from -> flow.normal[from].count { it == index } <= (if (from == index - 1) 1 else 0) }

/**
 * The place in the kept [tabs] of the tab view the bar call at [at] shows or hides, by a plain
 * constant, or null when [at] isn't such a call.
 */
private fun tabShown(body: List<Instruction>, flow: ControlFlow, at: Int, tabs: String): Int? {
    if (body[at].opcode != Opcode.INVOKE_VIRTUAL) return null
    val c = body[at].call() ?: return null
    if (c.origParameterTypes != listOf(VIEW, "Z", "Z") || c.origReturnType != "V") return null
    val view = defined(flow, at, body[at].namedRegisters()[1])?.takeIf { body[it].opcode == Opcode.AGET_OBJECT } ?: return null
    val (_, array, index) = body[view].namedRegisters()
    val read = defined(flow, view, array) ?: return null
    if (body[read].opcode != Opcode.IGET_OBJECT || body[read].controlRef() != tabs) return null
    return constant(body, flow, view, index)
}

/** Whether [register] holds `this` at [use]: it's the parameter itself, or the one copy of it that reaches there. */
private fun holdsThis(method: Method, body: List<Instruction>, flow: ControlFlow, use: Int, register: Int): Boolean {
    val self = method.localRegisterCount()
    if (register == self) return true
    val copy = defined(flow, use, register) ?: return false
    return body[copy].opcode in OBJECT_MOVES && body[copy].namedRegisters()[1] == self
}

/**
 * The stubs' bodies: hide the Contacts tab, read the page showing, turn the screen to Chats, say
 * whether Telegram shows Contacts at all, and find the screen behind its pager.
 */
internal fun BytecodePatchContext.writeMainTabsStubs(plan: MainTabsPlan) {
    val pagerType = plan.pager.substringAfter(":")
    writeStub(MAIN_TABS, "hideContacts", 6, """
        check-cast p0, ${plan.screen}
        iget-object v0, p0, ${plan.bar}
        if-eqz v0, :hush_none
        iget-object v1, p0, ${plan.tabs}
        if-eqz v1, :hush_none
        array-length v2, v1
        const/4 v3, ${plan.contactsTab}
        if-le v2, v3, :hush_none
        aget-object v1, v1, v3
        if-eqz v1, :hush_none
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2, p1}, ${plan.setTab}
        const/4 v0, 0x1
        return v0
        :hush_none
        const/4 v0, 0x0
        return v0
    """)
    writeStub(MAIN_TABS, "page", 2, """
        check-cast p0, ${plan.screen}
        iget-object v0, p0, ${plan.pager}
        if-eqz v0, :hush_none
        iget v0, v0, ${plan.position}
        return v0
        :hush_none
        const/4 v0, -0x1
        return v0
    """)
    writeStub(MAIN_TABS, "showChats", 4, """
        check-cast p0, ${plan.screen}
        iget-object v0, p0, ${plan.pager}
        if-eqz v0, :hush_done
        const/4 v1, 0x0
        if-eqz p1, :hush_still
        invoke-virtual {v0, v1}, ${plan.slide}
        goto :hush_mark
        :hush_still
        invoke-virtual {v0, v1}, ${plan.set}
        :hush_mark
        invoke-virtual {p0, v1, p1}, ${plan.mark}
        :hush_done
        return-void
    """)
    writeStub(MAIN_TABS, "contactsShown", 2, """
        instance-of v0, p0, ${plan.screen}
        if-eqz v0, :hush_none
        check-cast p0, ${plan.screen}
        iget-boolean v0, p0, ${plan.news}
        xor-int/lit8 v0, v0, 0x1
        return v0
        :hush_none
        const/4 v0, 0x0
        return v0
    """)
    writeStub(MAIN_TABS, "pagerScreen", 3, """
        instance-of v0, p0, $pagerType
        if-eqz v0, :hush_none
        check-cast p0, $pagerType
        iget-object v0, p0, ${plan.pagerScreen}
        instance-of v1, v0, ${plan.screen}
        if-eqz v1, :hush_none
        return-object v0
        :hush_none
        const/4 v0, 0x0
        return-object v0
    """)
    plan.hostFlag?.let { flag ->
        writeStub(MAIN_TABS, "hostHidesContacts", 1, """
            sget-boolean v0, $flag
            return v0
        """)
    }
}

/**
 * The two swipe questions Telegram's pager asks before a swipe moves a page, where it keeps the page
 * showing, and [start], the method that asks them.
 */
internal class SwipeTurn(val forward: String, val backward: String, val position: String, val start: String)

/**
 * The pager's start of a swipe takes the event and whether it goes forward. It refuses at either
 * end, comparing the page showing with the page count less one, then tests the way once more and
 * asks one question on the forward side of that test and another on the backward side.
 */
private fun swipeTurn(base: ClassDef): SwipeTurn? {
    val starts = base.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "Z" &&
            m.origParameterTypes == listOf(MOTION_EVENT, "Z") && m.controlBody().isNotEmpty()
    }
    val found = starts.mapNotNull { start ->
        val body = start.controlBody()
        val flow = ControlFlow.of(start)
        val way = start.parameterRegisterNumber(1)
        fun question(at: Int): String? = body.getOrNull(at)?.takeIf { asked ->
            asked.opcode == Opcode.INVOKE_VIRTUAL && asked.call()?.let { c ->
                c.origDefiningClass == base.origType && c.origParameterTypes == listOf(MOTION_EVENT) && c.origReturnType == "Z"
            } == true
        }?.call()?.name
        val tests = body.indices.filter { body[it].opcode in WAY_TESTS && body[it].namedRegisters() == listOf(way) }.mapNotNull { at ->
            val jump = flow.normal[at].singleOrNull { it != at + 1 } ?: return@mapNotNull null
            val (onward, back) = if (body[at].opcode == Opcode.IF_EQZ) (at + 1) to jump else jump to (at + 1)
            Triple(at, question(onward) ?: return@mapNotNull null, question(back) ?: return@mapNotNull null)
        }
        val (test, forward, backward) = tests.singleOrNull() ?: return@mapNotNull null
        val positions = body.indices.filter { it < test && body[it].opcode == Opcode.IF_EQ }.mapNotNull { at ->
            val (shown, last) = body[at].namedRegisters()
            val read = defined(flow, at, shown)?.let { body[it] }
            val less = defined(flow, at, last)?.let { body[it] }
            val field = read?.controlField()
            val lessOne = when (less?.opcode) {
                Opcode.SUB_INT_2ADDR -> less.namedRegisters()[0] == last
                Opcode.ADD_INT_LIT8, Opcode.ADD_INT_LIT16 -> (less as NarrowLiteralInstruction).narrowLiteral == -1
                else -> false
            }
            if (read?.opcode == Opcode.IGET && field?.origDefiningClass == base.origType && field.origType == "I" && lessOne) field.toString() else null
        }.distinct()
        val position = positions.singleOrNull() ?: return@mapNotNull null
        SwipeTurn(forward, backward, position, signature(start))
    }
    return found.singleOrNull()
}

/** A swipe question as a subclass answers it: an instance method of [name] taking the event and answering a boolean. */
private fun gateShape(m: Method, name: String) = m.origName == name && !AccessFlags.STATIC.isSet(m.accessFlags) &&
    m.origReturnType == "Z" && m.origParameterTypes == listOf(MOTION_EVENT) && m.controlBody().isNotEmpty()

/** The screen's page builder: its one instance method that takes a page number and makes the Contacts screen. */
private fun pageBuilder(screen: ClassDef): Method? = screen.methods.filter { m ->
    !AccessFlags.STATIC.isSet(m.accessFlags) && m.origParameterTypes == listOf("I") &&
        m.origReturnType.startsWith("L") && m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == CONTACTS_SCREEN }
}.singleOrNull()

/** The page builder and the screen's own checks it calls, theirs too, as deep as [CHECK_DEPTH]. */
private fun pageChecks(screen: ClassDef, builder: Method): List<Method> {
    val found = linkedMapOf(signature(builder) to builder)
    var round = listOf(builder)
    repeat(CHECK_DEPTH) {
        round = round.flatMap { m -> m.controlBody().mapNotNull { checkCalled(screen, it) } }
            .filter { found.putIfAbsent(signature(it), it) == null }
    }
    return found.values.toList()
}

/** The screen's own check [instruction] calls: an instance method of the screen that takes nothing and answers a boolean or a number. */
private fun checkCalled(screen: ClassDef, instruction: Instruction): Method? {
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_DIRECT) return null
    val c = instruction.call() ?: return null
    if (c.origDefiningClass != screen.type || c.origParameterTypes.isNotEmpty() || c.origReturnType !in CHECK_RESULTS) return null
    val ref = instruction.controlRef() ?: return null
    return screen.methods.singleOrNull { signature(it) == ref && !AccessFlags.STATIC.isSet(it.accessFlags) && it.controlBody().isNotEmpty() }
}

/**
 * The number of the page the screen builds a [type] screen for, or null when that isn't one page.
 * [folded] reads the screen's fields and the app's switches it names as the values given.
 */
internal fun pageBuilt(screen: ClassDef, type: String, folded: Map<String, Int> = emptyMap()): Int? =
    pagesBuilt(screen, type, folded)?.singleOrNull()

/**
 * The numbers of the pages the screen builds a [type] screen for, or null when the walk can't tell.
 * Each page number runs through the page builder from its start, following what constants, the
 * [folded] fields and switches, and the screen's own checks decide. A test on anything else goes
 * both ways, so a page counts when either way makes the screen.
 */
internal fun pagesBuilt(screen: ClassDef, type: String, folded: Map<String, Int> = emptyMap()): List<Int>? {
    val builder = pageBuilder(screen) ?: return null
    if (builder.controlBody().none { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == type }) return null
    val walk = Walk(screen, folded)
    val page = builder.parameterRegisterNumber(0)
    val built = (0 until PAGES).map { walk.makes(builder, page, it, type) ?: return null }
    return built.indices.filter { built[it] }
}

/**
 * Follows the main screen's code where what it knows decides: constants, sums and flips of them,
 * the [folded] fields and switches, and the answer of a check of the screen's own when every way
 * through that check gives the same one.
 */
private class Walk(private val screen: ClassDef, private val folded: Map<String, Int>) {
    /**
     * Whether [method] makes a [type] screen when [register] holds [value]: true when some way
     * through does, false when none does, null when the walk can't tell.
     */
    fun makes(method: Method, register: Int, value: Int, type: String): Boolean? {
        var made = false
        val clear = walk(method, mapOf(register to value), CHECK_DEPTH) { instruction, _ ->
            if (instruction.opcode == Opcode.NEW_INSTANCE && instruction.controlRef() == type) {
                made = true
                Step.STOP
            } else {
                Step.ON
            }
        }
        return if (made) true else if (clear) false else null
    }

    /** What the check [call] makes answers, when every way through it answers the same known value. */
    private fun answer(call: Instruction, depth: Int): Int? {
        if (depth <= 0) return null
        val check = checkCalled(screen, call) ?: return null
        val answers = HashSet<Int?>()
        val clear = walk(check, emptyMap(), depth - 1) { instruction, known ->
            if (instruction.opcode != Opcode.RETURN) return@walk Step.ON
            answers += known[instruction.namedRegisters()[0]]
            Step.END
        }
        return if (clear) answers.singleOrNull() else null
    }

    /**
     * Walks [method] from its start knowing [start], handing [seen] each instruction reached with
     * what's known there. False when the walk can't tell where a way goes: a switch table, a jump
     * out of the method, or too long a walk.
     */
    private fun walk(method: Method, start: Map<Int, Int>, depth: Int, seen: (Instruction, Map<Int, Int>) -> Step): Boolean {
        val body = method.controlBody()
        val addresses = IntArray(body.size)
        var address = 0
        for (at in body.indices) {
            addresses[at] = address
            address += body[at].codeUnits
        }
        val atAddress = body.indices.associateBy { addresses[it] }
        fun target(at: Int) = atAddress[addresses[at] + (body[at] as OffsetInstruction).codeOffset]
        val visited = HashSet<Pair<Int, Map<Int, Int>>>()
        val ways = ArrayDeque<Pair<Int, Map<Int, Int>>>()
        ways += 0 to start
        var steps = 0
        while (ways.isNotEmpty()) {
            val (at, known) = ways.removeLast()
            if (at !in body.indices || !visited.add(at to known)) continue
            if (++steps > WALK_STEPS) return false
            val instruction = body[at]
            when (seen(instruction, known)) {
                Step.STOP -> return true
                Step.END -> continue
                Step.ON -> Unit
            }
            val opcode = instruction.opcode
            val registers = instruction.namedRegisters()
            when {
                opcode in RETURNS || opcode == Opcode.THROW || opcode.format.isPayloadFormat -> continue
                opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH -> return false
                opcode in GOTOS -> ways += (target(at) ?: return false) to known
                opcode in COMPARES || opcode in ZERO_TESTS -> {
                    val test = COMPARES.getValue(ZERO_TESTS[opcode] ?: opcode)
                    val left = known[registers[0]]
                    val right = if (opcode in ZERO_TESTS) 0 else known[registers[1]]
                    val jump = target(at) ?: return false
                    if (left == null || right == null) {
                        ways += (at + 1) to known
                        ways += jump to known
                    } else {
                        ways += (if (test(left, right)) jump else at + 1) to known
                    }
                }
                else -> ways += (at + 1) to after(body, at, known, depth)
            }
        }
        return true
    }

    /** What's known once the instruction at [at] has run. */
    private fun after(body: List<Instruction>, at: Int, known: Map<Int, Int>, depth: Int): Map<Int, Int> {
        val instruction = body[at]
        val opcode = instruction.opcode
        val registers = instruction.namedRegisters()
        val value = when (opcode) {
            in CONSTANTS -> (instruction as NarrowLiteralInstruction).narrowLiteral
            in MOVES -> known[registers[1]]
            Opcode.IGET_BOOLEAN, Opcode.SGET_BOOLEAN -> instruction.controlRef()?.let { folded[it] }
            in LITERAL_MATH.keys -> known[registers[1]]?.let {
                LITERAL_MATH.getValue(opcode)(it, (instruction as NarrowLiteralInstruction).narrowLiteral)
            }
            in REGISTER_MATH.keys -> known[registers[0]]?.let { left ->
                known[registers[1]]?.let { right -> REGISTER_MATH.getValue(opcode)(left, right) }
            }
            Opcode.MOVE_RESULT -> body.getOrNull(at - 1)?.let { answer(it, depth) }
            else -> null
        }
        return when {
            value != null -> known + (registers[0] to value)
            opcode.setsWideRegister() -> known - registers[0] - (registers[0] + 1)
            opcode.setsRegister() -> known - registers[0]
            else -> known
        }
    }
}

/** How a walk goes on from an instruction it reached. */
private enum class Step { ON, END, STOP }

/** Whether [m] is a view's build: an instance `createView` taking a context. */
internal fun isBuild(m: Method) = m.origName == "createView" && !AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == VIEW &&
    m.origParameterTypes == listOf(CONTEXT) && m.controlBody().isNotEmpty()

/** The one instruction before [use] whose write of [register] reaches it on every path, or null. */
internal fun defined(flow: ControlFlow, use: Int, register: Int): Int? = (use - 1 downTo 0).firstOrNull { at ->
    val instruction = flow.instructions[at]
    val destination = instruction.namedRegisters().firstOrNull()
    instruction.opcode.setsRegister() && (destination == register || instruction.opcode.setsWideRegister() && destination?.plus(1) == register)
}?.takeIf { flow.definitionReaches(it, use, register) }

/** The constant [register] holds at [use], when one plain constant is all that reaches it. */
internal fun constant(body: List<Instruction>, flow: ControlFlow, use: Int, register: Int): Int? {
    val at = defined(flow, use, register) ?: return null
    return if (body[at].opcode in CONSTANTS) (body[at] as NarrowLiteralInstruction).narrowLiteral else null
}

private fun signature(m: Method) = m.origString()

private fun shapeError(what: String) = PatchException("$PATCH: $what (before editing)")

private fun shape(ok: Boolean, what: String) {
    if (!ok) throw shapeError(what)
}
