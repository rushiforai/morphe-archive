package app.southstar21.patches.x.layout.navbar

import app.morphe.patcher.patch.BytecodePatchContext
import app.southstar21.patches.x.shared.COMPOSER
import app.southstar21.patches.x.shared.FUNCTION1
import app.southstar21.patches.x.shared.FUNCTION2
import app.southstar21.patches.x.shared.FUNCTION3
import app.southstar21.patches.x.shared.MODIFIER
import app.southstar21.patches.x.shared.OBJECT
import app.southstar21.patches.x.shared.call
import app.southstar21.patches.x.shared.classOf
import app.southstar21.patches.x.shared.classWithString
import app.southstar21.patches.x.shared.code
import app.southstar21.patches.x.shared.field
import app.southstar21.patches.x.shared.fieldOfType
import app.southstar21.patches.x.shared.hasString
import app.southstar21.patches.x.shared.isStatic
import app.southstar21.patches.x.shared.method
import app.southstar21.patches.x.shared.orChanged
import app.southstar21.patches.x.shared.parameters1
import app.southstar21.patches.x.shared.string
import app.southstar21.patches.x.shared.takes
import app.southstar21.patches.x.shared.theOnly
import app.southstar21.patches.x.shared.toStringCode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAP = "Ljava/util/Map;"
private const val LIST = "Ljava/util/List;"
private const val SET = "Ljava/util/Set;"
private const val RENDER_NODE = "Landroid/graphics/RenderNode;"

/** Whether [type] is [wanted], or extends or implements it, as far as X's own classes go. */
context(patchContext: BytecodePatchContext)
private fun isA(type: String, wanted: String): Boolean {
    if (type == wanted) return true
    val classDef = patchContext.classDefByOrNull(type) ?: return false
    return classDef.interfaces.any { isA(it, wanted) } || classDef.superclass?.let { isA(it, wanted) } == true
}

/** X's glass bar: the function that draws the pill, and the types its parameters say. */
internal class Pill(val method: Method) {
    val fraction = method.parameters1[1]
    val haze = method.parameters1[3]
    val tab = method.parameters1[13]
    val expand = method.parameters1[14]
    val state = method.parameters1[15]
}

/** The pill is the function that names its press animation. */
context(_: BytecodePatchContext)
internal fun findPill(): Pill {
    val press = "GlassBottomBarPress"
    val pill = classWithString(press).method("glass bar") { it.hasString(press) }
    // Everything the hook hands over, by its place. Names change with every version of X, places don't
    // without the function itself changing.
    val types = pill.parameters1
    val expected = mapOf(
        2 to "Z", 4 to "Z", 6 to LIST, 7 to "Z", 8 to MAP, 9 to FUNCTION1, 10 to FUNCTION1, 11 to FUNCTION1,
        17 to MODIFIER, 18 to COMPOSER, 19 to "I", 20 to "I",
    )
    val fits = pill.isStatic && pill.returnType == "V" && types.size == 21 &&
        expected.all { (at, type) -> types[at] == type } &&
        types.withIndex().all { (at, type) -> at in expected || type.startsWith("L") }
    if (!fits) null.orChanged("the glass bar with the parameters it had")
    // The hook's answer needs a register of its own.
    if ((pill.implementation?.registerCount ?: 0) <= types.size) null.orChanged("a free register in the glass bar")
    return Pill(pill)
}

/** Tells the size of what it's put on: X keeps the room under its pages from it. */
internal fun findOnSized(pill: Pill): MethodReference = pill.method.code.mapNotNull { it.call }
    .filter {
        it.definingClass.startsWith("Landroidx/compose/ui/layout/") && it.returnType == MODIFIER &&
            it.parameterTypes.map(CharSequence::toString) == listOf(MODIFIER, FUNCTION1)
    }
    .distinctBy { it.toString() }.theOnly("size listener on the glass bar")

/** Compose's graphicsLayer with a block, which gives what it's put on a layer of its own. */
context(patchContext: BytecodePatchContext)
internal fun findOwnLayer(): Method {
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith("Landroidx/compose/ui/graphics/")) return@classDefForEach
        found += classDef.methods.filter { it.isStatic && it.returnType == MODIFIER && it.takes(MODIFIER, FUNCTION1) }
    }
    return found.theOnly("function that gives a layer of its own")
}

/** Compose's zIndex. */
context(patchContext: BytecodePatchContext)
internal fun findZIndex(): Method {
    val element = classWithString("ZIndexElement(zIndex=").type
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith("Landroidx/compose/ui/")) return@classDefForEach
        found += classDef.methods.filter { method ->
            method.isStatic && method.returnType == MODIFIER && method.takes(MODIFIER, "F") &&
                method.code.any { (it as? ReferenceInstruction)?.reference.toString() == element }
        }
    }
    return found.theOnly("function that raises what it's put on")
}

/** Where the page with the bar has raised its compose button: [register] holds the button's modifier at [after]. */
internal class Button(val page: Method, val after: Int, val register: Int)

context(_: BytecodePatchContext)
internal fun findButton(pill: Pill): Button {
    val bar = pill.method.toString()
    val page = classOf(pill.method.definingClass).method("page with the glass bar") { method ->
        method.name != pill.method.name && method.implementation != null && method.code.any { it.call?.toString() == bar }
    }
    val code = page.code
    val pillAt = code.indexOfFirst { it.call?.toString() == bar }
    val button = code.take(pillAt).withIndex().filter { (_, one) ->
        val types = one.call?.parameterTypes?.map(CharSequence::toString).orEmpty()
        pill.haze in types && MODIFIER in types && FUNCTION3 in types
    }.theOnly("compose button beside the glass bar").index
    val raise = findZIndex().toString()
    val at = code.take(button).indexOfLast { it.call?.toString() == raise }
    val result = code.getOrNull(at + 1)
    if (at < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT) null.orChanged("the compose button's place above the page")
    return Button(page, at + 2, (result as OneRegisterInstruction).registerA)
}

/** Where the page gives the glass bar its place: the call at [at] keeps the room at the bar's sides free. */
internal class Sides(
    val page: Method,
    val at: Int,
    val register: Int,
    val call: MethodReference,
    val tabs: Int,
    /** Compose's padding with a size for each side, and a bit for each that has none. */
    val padding: Method,
)

context(_: BytecodePatchContext)
internal fun findSides(pill: Pill): Sides {
    val bar = pill.method.toString()
    val page = findButton(pill).page
    val code = page.code
    val pillAt = code.indexOfFirst { it.call?.toString() == bar }
    // X's own function on the glass bar's modifier, the last of its kind before the bar.
    val at = code.take(pillAt).indexOfLast {
        val call = it.call
        call != null && it.opcode == Opcode.INVOKE_STATIC && call.returnType == MODIFIER &&
            call.definingClass.substringBeforeLast('/') == pill.method.definingClass.substringBeforeLast('/') &&
            call.parameterTypes.map(CharSequence::toString) == listOf(MODIFIER)
    }
    val call = code.getOrNull(at)?.call.orChanged("the room at the sides of the glass bar")
    // It has to be the room at the sides, and nothing else: a padding, a greatest width and as wide as that.
    val own = classOf(call.definingClass).method("room at the sides of the glass bar") {
        it.name == call.name && it.takes(MODIFIER) && it.returnType == MODIFIER
    }.code.mapNotNull { it.call }.filter { it.returnType == MODIFIER }
    if (own.size != 3 || own.any { !it.definingClass.startsWith("Landroidx/compose/foundation/layout/") }) {
        null.orChanged("the room at the sides of the glass bar as three steps")
    }
    val register = (code[at] as FiveRegisterInstruction).registerC
    val result = code.getOrNull(at + 1)
    if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) null.orChanged("the glass bar's place with its sides")
    // The tabs are the page's own parameter, handed on to the bar as they are.
    val tabs = page.parameters1.withIndex().filter { it.value == LIST }.theOnly("list of tabs of the page").index
    if (page.parameters1.any { it == "J" || it == "D" }) null.orChanged("the page's parameters, one register each")
    val padding = classOf(own.first().definingClass).method("padding of each side") {
        it.isStatic && it.returnType == MODIFIER && it.takes(MODIFIER, "F", "F", "F", "F", "I")
    }
    return Sides(page, at, register, call, tabs, padding)
}

/** What X puts between Compose's size and its listener, which takes the height as an Integer. */
internal class SizeListener(val make: MethodReference, val kind: Int)

/**
 * X never gives the bar's listener to Compose as it is: `Adapter(listener, kind)` stands between them.
 * Ours is made the way the bar makes its own, right before its size listener.
 */
context(_: BytecodePatchContext)
internal fun findSizeListener(pill: Pill): SizeListener {
    val code = pill.method.code
    val sized = findOnSized(pill).toString()
    val end = code.indexOfFirst { it.call?.toString() == sized }
    val at = code.take(end).indexOfLast { it.call?.name == "<init>" }
    val make = code.getOrNull(at)
    val call = make?.call
    if (make !is FiveRegisterInstruction || call == null ||
        call.parameterTypes.map(CharSequence::toString) != listOf(FUNCTION1, "B") ||
        !isA(call.definingClass, FUNCTION1)
    ) {
        null.orChanged("the step between the glass bar's size and its listener")
    }
    val before = code.take(at)
    // The listener has to be the pill's own parameter 11, and the kind a number written right there.
    val listener = before.lastOrNull { (it as? TwoRegisterInstruction)?.registerA == make.registerD }
        .orChanged("the glass bar's height listener") as TwoRegisterInstruction
    val parameter = pill.method.implementation!!.registerCount - pill.method.parameters1.size + 11
    if (!listener.opcode.name.startsWith("move-object") || listener.registerB != parameter) {
        null.orChanged("the glass bar's height listener as its parameter 11")
    }
    val kind = before.lastOrNull { (it as? OneRegisterInstruction)?.registerA == make.registerE } as? NarrowLiteralInstruction
    return SizeListener(call, kind.orChanged("the kind of the step to the glass bar's height").narrowLiteral)
}

/** What says whether the bar is open, and the type of the state that holds it. */
internal class Expand(val isOpen: Method, val writable: String)

context(_: BytecodePatchContext)
internal fun findExpand(pill: Pill): Expand {
    val controller = classOf(pill.expand)
    val answers = controller.virtualMethods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }
    val opens = { method: Method -> method.code.any { it.field?.name == "TRUE" } }
    val open = answers.filter(opens).theOnly("method that opens the glass bar")
    val writable = open.code.mapNotNull { it.call }
        .filter { it.name == "setValue" }.theOnly("write that opens the glass bar").definingClass
    return Expand(answers.filterNot(opens).theOnly("method that says the glass bar is open"), writable)
}

/** Kotlin's Unit. Its class keeps its name in X, its field doesn't. */
context(_: BytecodePatchContext)
internal fun findUnit(): FieldReference {
    val unit = "Lkotlin/Unit;"
    return classOf(unit).staticFields.filter { it.type == unit }.theOnly("Kotlin's Unit")
}

internal class ComposeView(val make: Method, val show: Method)

/** The view that shows a composable. */
context(_: BytecodePatchContext)
internal fun findComposeView(): ComposeView = classOf("Landroidx/compose/ui/platform/ComposeView;").run {
    ComposeView(
        method("constructor") { it.name == "<init>" && it.takes("Landroid/content/Context;") },
        method("setContent") { it.name == "setContent" && it.takes(FUNCTION2) },
    )
}

/** Compose's mutableStateOf. */
context(patchContext: BytecodePatchContext)
internal fun findNewState(writable: String): Method {
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith("Landroidx/compose/runtime/")) return@classDefForEach
        found += classDef.methods.filter {
            it.isStatic && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.takes(OBJECT) && isA(it.returnType, writable)
        }
    }
    return found.theOnly("function that makes a Compose state")
}

/** Compose's modifier that changes nothing: the object everything else is added to. */
context(_: BytecodePatchContext)
internal fun findEmptyModifier(): Field {
    val empty = classWithString("Modifier") { classDef ->
        MODIFIER in classDef.interfaces.map(CharSequence::toString) &&
            classDef.methods.any { it.name == "toString" && it.hasString("Modifier") }
    }
    return empty.staticFields.filter { it.type == empty.type }.theOnly("empty modifier")
}

/** Compose's AndroidView with a factory, a modifier and an update. */
context(patchContext: BytecodePatchContext)
internal fun findAndroidView(): Method {
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith("Landroidx/compose/ui/viewinterop/")) return@classDefForEach
        found += classDef.methods.filter { it.isStatic && it.takes(FUNCTION1, MODIFIER, FUNCTION1, COMPOSER, "I", "I") }
    }
    return found.theOnly("AndroidView")
}

/** What the tabs hold: their data in the bar's order, and the number and the dot on each. */
internal class Badges(val state: ClassDef, val tabs: FieldReference, val count: FieldReference, val unread: FieldReference)

context(_: BytecodePatchContext)
internal fun findBadges(): Badges {
    val state = classWithString("LandingBadgesState(accountBadgeCounts=")
    val data = classWithString("TabData(badgeCount=")
    return Badges(state, state.fieldOfType("Ljava/util/LinkedHashMap;"), data.fieldOfType("I"), data.fieldOfType("Z"))
}

/** Every tab X knows, as its Kotlin enum lists them. */
context(_: BytecodePatchContext)
internal fun findAllTabs(pill: Pill): Method = classOf(pill.tab).method("list of X's tabs") {
    it.isStatic && it.parameterTypes.isEmpty() && it.returnType == "Lkotlin/enums/EnumEntries;"
}

/** The page with the bar: what calls the glass bar with the badges in hand. */
context(patchContext: BytecodePatchContext)
internal fun findLanding(pill: Pill, badges: Badges): Method {
    val glass = classOf(pill.method.definingClass)
    val whole = glass.method("glass layout around the bar") { method ->
        method.implementation != null && method.code.any {
            val call = it.call
            call != null && call.definingClass == pill.method.definingClass && call.name == pill.method.name &&
                call.parameterTypes.map(CharSequence::toString) == pill.method.parameters1
        }
    }.toString()
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (classDef.type == glass.type) return@classDefForEach
        found += classDef.methods.filter { method ->
            method.isStatic && method.implementation != null &&
                method.parameters1.firstOrNull() == badges.state.type && method.code.any { it.call?.toString() == whole }
        }
    }
    return found.theOnly("page that shows the glass bar")
}

/** One tab as X draws it: where its name, its pictures and its colors come from. */
internal class TabLook(
    val label: MethodReference,
    val selected: MethodReference,
    val unselected: MethodReference,
    /** Grok's own picture in the glass bar. */
    val grok: FieldReference,
    val iconId: FieldReference,
    val palette: Palette,
)

/** X's colors: how to get them in a composition, and the ones a bar needs. */
internal class Palette(
    val key: FieldReference,
    val read: MethodReference,
    val type: String,
    val light: FieldReference,
    val ink: FieldReference,
    val background: FieldReference,
    val accent: FieldReference,
    /** What X fills its floating buttons with, and what stands on that. */
    val brand: FieldReference,
    val onBrand: FieldReference,
)

context(_: BytecodePatchContext)
internal fun findTabLook(pill: Pill, landing: Method): TabLook {
    val badges = classWithString("TabData(badgeCount=").type
    val iconType = { call: MethodReference? ->
        call != null && call.parameterTypes.map(CharSequence::toString) == listOf(pill.tab) && call.returnType.startsWith("L")
    }
    val tab = classOf(landing.definingClass).method("tab of the bar") { method ->
        method.isStatic && method.implementation != null && method.parameters1.firstOrNull() == "Z" &&
            badges in method.parameters1 && pill.tab in method.parameters1 &&
            method.code.mapNotNull { it.call }.filter(iconType).distinctBy { it.toString() }.size == 2
    }
    val code = tab.code
    val label = code.mapNotNull { it.call }
        .filter { it.returnType == "I" && it.parameterTypes.map(CharSequence::toString) == listOf(pill.tab) }
        .distinctBy { it.toString() }.theOnly("name of a tab")

    // if (selected) selectedIcon(tab) else icon(tab): the one right after the test is the selected one's.
    val icons = code.withIndex().filter { iconType(it.value.call) }
    val (afterTest, others) = icons.partition { it.index > 0 && code[it.index - 1].opcode == Opcode.IF_EQZ }
    val selected = afterTest.theOnly("picture of a selected tab").value.call!!
    val unselected = others.theOnly("picture of a tab").value.call!!
    val icon = selected.returnType
    val grok = code.filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.field }.filter { it.type == icon }
        .theOnly("picture of Grok's tab")

    return TabLook(label, selected, unselected, grok, classOf(icon).fieldOfType("I"), findPalette(tab))
}

context(_: BytecodePatchContext)
private fun findPalette(tab: Method): Palette {
    val colors = classWithString("XColors(isLight=")
    val code = tab.code
    val reads = code.withIndex().filter { it.value.opcode == Opcode.IGET_WIDE && it.value.field?.definingClass == colors.type }
    val first = reads.firstOrNull().orChanged("a tab in X's colors").index
    // key; read(key); its result; the cast to the colors; the color
    val key = code.getOrNull(first - 4)?.takeIf { it.opcode == Opcode.SGET_OBJECT }?.field
    val read = code.getOrNull(first - 3)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.call
    if (key == null || read == null || read.returnType != OBJECT || read.parameterTypes.size != 1) {
        null.orChanged("the way a tab reads X's colors")
    }

    // What the colors print names each: the names in order go with the fields in order.
    val print = colors.toStringCode()
    val names = print.mapNotNull { it.string }.filter { it.startsWith(", ") && it.endsWith("=") }
        .map { it.removePrefix(", ").removeSuffix("=") }
    val fields = print.filter { it.opcode == Opcode.IGET_WIDE }.mapNotNull { it.field }
    if (names.size != fields.size) null.orChanged("one color for each name X's colors print")
    val color = { name: String -> fields.getOrNull(names.indexOf(name)).orChanged("the color $name") }
    val ink = color("foregroundPrimary")
    val inkUnselected = color("foregroundSecondary")
    // The tab itself uses these two, which proves the order above.
    if (reads.map { it.value.field!!.name }.distinct() != listOf(ink.name, inkUnselected.name)) {
        null.orChanged("a tab in the colors foregroundPrimary and foregroundSecondary")
    }
    return Palette(
        key!!,
        read!!,
        colors.type,
        colors.fieldOfType("Z"),
        ink,
        color("backgroundPrimary"),
        color("backgroundInfo"),
        color("foregroundBrand"),
        color("foregroundOnColor"),
    )
}

/** What X records of the page for its own glass: the areas, and each one's picture and place. */
internal class Haze(
    val areas: FieldReference,
    /** Who wants anything recorded at all. */
    val demand: FieldReference,
    val area: String,
    val layer: MethodReference,
    /** Who shows an area; X only records it while there's someone. */
    val watchers: FieldReference,
    val position: FieldReference,
    val inPage: FieldReference,
    /** How often an area was recorded. */
    val recordings: FieldReference,
    val offset: FieldReference,
    val drawing: FieldReference,
    val drawingWithNode: String,
    val node: FieldReference,
)

context(patchContext: BytecodePatchContext)
internal fun findHaze(pill: Pill): Haze {
    val areas = classOf(pill.haze).instanceFields.filter { isA(it.type, LIST) }.theOnly("list of recorded areas")
    val demand = classOf(pill.haze).instanceFields.filter { isA(it.type, SET) }.theOnly("list of who wants the page recorded")
    val area = classWithString("HazeArea(")

    val drawings = mutableListOf<ClassDef>()
    patchContext.classDefForEach { classDef ->
        if (classDef.type.startsWith("Landroidx/compose/ui/graphics/layer/") &&
            classDef.instanceFields.any { it.type == RENDER_NODE }
        ) {
            drawings += classDef
        }
    }
    val drawing = drawings.theOnly("Compose layer with a render node")

    // Two methods return the layer: one as it is, and one that calls it and leaves out a layer that's
    // gone or empty.
    val layers = area.virtualMethods.filter { it.parameterTypes.isEmpty() && it.returnType.startsWith("Landroidx/compose/ui/graphics/layer/") }
    val layer = layers.filter { method -> method.code.any { it.call?.returnType == method.returnType } }
        .theOnly("recording of an area")
    val inner = classOf(layer.returnType).instanceFields.filter { it.type in drawing.interfaces }.theOnly("inside of a layer")

    val print = area.toStringCode()
    val places = print.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.field }
    val position = places.firstOrNull()?.takeIf { it.definingClass == area.type }.orChanged("the place of an area")
    val both = places.filter { it.definingClass == position.type }.distinctBy { it.name }
    val order = print.mapNotNull { it.string }.filter { it == "localPosition=" || it == "screenPosition=" }
    if (both.size != 2 || order != listOf("localPosition=", "screenPosition=")) {
        null.orChanged("an area's place in the page and on the screen")
    }
    val offset = print.firstOrNull { it.opcode == Opcode.IGET_WIDE }?.field.orChanged("the numbers of an area's place")

    // The recording starts with asking whether anyone watches, and notes the answer.
    val record = "HazeSource.record"
    val recording = classWithString(record).method("recording of the page") { it.hasString(record) }.code
    val noted = recording.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN && it.field?.definingClass == area.type }
    val watchers = recording.take(maxOf(noted, 0)).mapNotNull { it.field }
        .lastOrNull { it.definingClass == area.type && isA(it.type, SET) }.orChanged("the watchers of an area")

    // The recording counts itself: it writes the area's only plain number.
    val count = area.fieldOfType("J")
    if (recording.none { it.opcode == Opcode.IPUT_WIDE && it.field?.toString() == count.toString() }) {
        null.orChanged("the count of an area's recordings")
    }

    return Haze(
        areas, demand, area.type, layer, watchers, position, both[0], count, offset,
        inner, drawing.type, drawing.fieldOfType(RENDER_NODE),
    )
}
