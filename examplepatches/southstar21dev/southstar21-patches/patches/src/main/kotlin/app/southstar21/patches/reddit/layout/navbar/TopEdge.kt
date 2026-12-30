package app.southstar21.patches.reddit.layout.navbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.southstar21.patches.reddit.shared.FUNCTION0
import app.southstar21.patches.reddit.shared.OBJECT
import app.southstar21.patches.reddit.shared.call
import app.southstar21.patches.reddit.shared.classOf
import app.southstar21.patches.reddit.shared.code
import app.southstar21.patches.reddit.shared.fillStub
import app.southstar21.patches.reddit.shared.isStatic
import app.southstar21.patches.reddit.shared.method
import app.southstar21.patches.reddit.shared.mutable
import app.southstar21.patches.reddit.shared.orChanged
import app.southstar21.patches.reddit.shared.parameters1
import app.southstar21.patches.reddit.shared.theOnly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val TOP_EDGE = "Lapp/southstar21/extension/reddit/bar/TopEdge;"
private const val BRIDGE = "Lapp/southstar21/extension/reddit/Bridge;"
private const val HOME_INSET = "$TOP_EDGE->homeInset(Ljava/lang/Object;)Ljava/lang/Object;"
private const val TITLED_INSET = "$TOP_EDGE->titledInset(Ljava/lang/Object;)Ljava/lang/Object;"
private const val HOME_COLOR = "$TOP_EDGE->homeColor(J)J"
private const val TITLE_COLOR = "$TOP_EDGE->titleColor(J)J"
private const val HOME = "Lcom/reddit/feedslegacy/switcher/impl/homepager/compose/HomePagerScreen;"
private const val FEEDS = "Lcom/reddit/feeds/"
private const val MORPHE = "Lapp/morphe/"
private const val STRING = "Ljava/lang/String;"

/** The pages whose top bar slides away, and what keeps them below the status bar. */
internal class TopPages(
    /** Lays Home out: its feeds, and its top bar over them. */
    val home: Method,
    /** The parameter of that with the state of the top bar. */
    val homeState: Int,
    /** How much room the feeds keep for the top bar, in dp. */
    val room: Method,
    /** The feeds on their own, which have a title and lay it out themselves. */
    val titled: List<TitledPage>,
    val title: Method,
    /** The state of a top bar, how much of it shows. */
    val state: String,
)

/** Where such a page is kept below the status bar, where its title is composed, and the registers with the state and the title's height. */
internal class TitledPage(val method: Method, val inset: Int, val title: Int, val state: Int, val height: Int)

/** The top pages, or null if this Reddit's are others: they stay as they are then. */
context(_: BytecodePatchContext)
internal fun findTopPages(modifier: String): TopPages? = try {
    find(modifier)
} catch (missing: PatchException) {
    Logger.getLogger("TopEdge").warning("The pages stay below the status bar: ${missing.message}")
    null
}

context(patchContext: BytecodePatchContext)
private fun find(modifier: String): TopPages {
    val homeScreen = classOf(HOME)
    val home = homeScreen.methods.filter { it.implementation != null }.flatMap { it.code }.mapNotNull { it.call }
        .filter { it.returnType == "V" && it.parameterTypes.any { type -> type.toString() == modifier } }
        .distinct().mapNotNull { call ->
            patchContext.classDefByOrNull(call.definingClass)?.methods
                ?.firstOrNull { it.isStatic && it.name == call.name && it.parameters1 == call.parameterTypes.map(Any::toString) }
        }
        .filter { method ->
            method.implementation != null && method.insets(modifier).size > 1 && method.code.any { it.isBackground(modifier) }
        }
        .theOnly("layout of Home")

    val found = mutableListOf<Pair<Method, MethodReference>>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith(FEEDS)) return@classDefForEach
        for (method in classDef.methods) {
            if (method.implementation == null || method.isStatic) continue
            val title = method.code.mapNotNull { it.call }.filter(::isTitle).singleOrNull() ?: continue
            if (method.insets(modifier).size == 1) found += method to title
        }
    }
    val called = found.map { it.second }.distinct().theOnly("title of a feed")
    val state = called.parameterTypes[1].toString()
    val title = classOf(called.definingClass).let { functions ->
        functions.method("title") { method ->
            method.isStatic && method.implementation != null && method.parameters1.firstOrNull() == STRING &&
                method.parameters1.drop(1).take(4) == called.parameterTypes.map(Any::toString).drop(1).take(4) &&
                method.code.any { it.isBackground(modifier) }
        }
    }
    title.code.filter { it.isBackground(modifier) }.theOnly("background of a title")
    home.code.filter { it.isBackground(modifier) }.theOnly("background of Home's top bar")

    return TopPages(
        home = home,
        homeState = home.parameters1.withIndex().filter { it.value == state }.map { it.index }.theOnly("state of Home's top bar"),
        room = homeScreen.method("room for the top bar") { it.returnType == "F" && it.parameterTypes.isEmpty() && !it.isStatic },
        titled = found.map { (method, _) -> titledPage(method, modifier) },
        title = title,
        state = state,
    )
}

/** A title from a resource: its text, how much of it shows, its height in dp and the way back. */
private fun isTitle(call: MethodReference): Boolean {
    val types = call.parameterTypes.map(Any::toString)
    return call.returnType == "V" && types.size == 7 && types[0] == "I" && types[1].startsWith("L") &&
        types[2] == "F" && types[3] == FUNCTION0 && types[6] == "I"
}

/**
 * Where this keeps insets free that it asked Compose for right before. Morphe Patches' See-through status
 * bar has its own call in such a place, which makes Reddit's.
 */
context(patchContext: BytecodePatchContext)
private fun Method.insets(modifier: String): List<Int> {
    val code = code
    return code.indices.filter { at ->
        if (at < 2 || code[at].opcode != Opcode.INVOKE_STATIC || code[at - 1].opcode != Opcode.MOVE_RESULT_OBJECT ||
            code[at + 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            return@filter false
        }
        val call = code[at].call ?: return@filter false
        val asked = code[at - 2].call ?: return@filter false
        if (call.parameterTypes.size != 2 || asked.parameterTypes.size != 1) return@filter false
        if (call.definingClass.startsWith(MORPHE)) return@filter call.returnType == OBJECT
        val insets = call.parameterTypes[1].toString()
        call.returnType == modifier && call.parameterTypes[0].toString() == modifier && asked.returnType != insets &&
            patchContext.classDefByOrNull(asked.returnType)?.interfaces?.any { it.toString() == insets } == true
    }
}

context(_: BytecodePatchContext)
private fun titledPage(method: Method, modifier: String): TitledPage {
    val code = method.code
    val inset = method.insets(modifier).single()
    val title = code.indices.single { at -> code[at].call?.let(::isTitle) == true }
    val first = (code[title] as? RegisterRangeInstruction).orChanged("registers of a title").startRegister
    // The state is moved there after the page; before it, it is where that came from.
    val moved = (title downTo inset).firstOrNull { code[it].writes(first + 1) }.orChanged("state of a title")
    val state = (code[moved] as? TwoRegisterInstruction)?.takeIf { code[moved].opcode == Opcode.MOVE_OBJECT }
        .orChanged("state of a title").registerB
    val height = first + 2
    if ((inset..moved).any { code[it].writes(state) } || (inset..title).any { code[it].writes(height) }) {
        null.orChanged("order a page with a title is composed in")
    }
    return TitledPage(method, inset, title, state, height)
}

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val first = (this as? OneRegisterInstruction)?.registerA ?: return false
    return first == register || (opcode.setsWideRegister() && first + 1 == register)
}

/** Starts the pages at the screen's top and lets the color of their top bars go with them. */
context(_: BytecodePatchContext)
internal fun raiseTopPages(pages: TopPages, modifier: String) {
    fillStub(
        BRIDGE,
        "value",
        1,
        """
            check-cast p0, ${pages.state}
            invoke-interface { p0 }, ${pages.state}->getValue()Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """,
    )

    // From the end of each method to its start, so the places found stay right.
    val inHome = pages.home.insets(modifier).first()
    mutable(pages.home).apply {
        fadeBackground(modifier, HOME_COLOR)
        keepInset(inHome, modifier, HOME_INSET)
        addInstructions(0, "invoke-static/range { p${pages.homeState} .. p${pages.homeState} }, $TOP_EDGE->home(Ljava/lang/Object;)V")
    }
    mutable(pages.title).apply {
        fadeBackground(modifier, TITLE_COLOR)
        addInstructions(0, "invoke-static/range { p1 .. p1 }, $TOP_EDGE->title(Ljava/lang/Object;)V")
    }
    for (page in pages.titled) {
        val height = page.height
        mutable(page.method).apply {
            addInstructions(
                page.title,
                """
                    invoke-static/range { v$height .. v$height }, $TOP_EDGE->titleHeight(F)F
                    move-result v$height
                """,
            )
            addInstructions(
                page.inset + 2,
                """
                    invoke-static/range { v$height .. v$height }, $TOP_EDGE->under(F)F
                    move-result v$height
                """,
            )
            keepInset(page.inset, modifier, TITLED_INSET)
            addInstructions(
                page.inset,
                "invoke-static/range { v${page.state} .. v${page.state} }, $TOP_EDGE->titled(Ljava/lang/Object;)V",
            )
            addInstructions(0, "invoke-static/range { p0 .. p0 }, $TOP_EDGE->feed(Ljava/lang/Object;)V")
        }
    }
    mutable(pages.room).apply {
        instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }.reversed().forEach { (at, end) ->
            val dp = (end as OneRegisterInstruction).registerA
            // In the return's place, which jumps may lead to.
            replaceInstruction(at, "invoke-static/range { v$dp .. v$dp }, $TOP_EDGE->underHome(F)F")
            addInstructions(
                at + 1,
                """
                    move-result v$dp
                    return v$dp
                """,
            )
        }
    }
}

/**
 * Asks [hook] for the modifier once the call at [at] has kept the insets free, and shows it the one from
 * before. The call stays: Morphe Patches look for it.
 */
private fun MutableMethod.keepInset(at: Int, modifier: String, hook: String) {
    val before = (instructions[at] as FiveRegisterInstruction).registerC
    val result = (instructions[at + 1] as OneRegisterInstruction).registerA
    addInstructions(
        at + 2,
        """
            invoke-static/range { v$result .. v$result }, $hook
            move-result-object v$result
            check-cast v$result, $modifier
        """,
    )
    addInstructions(at, "invoke-static/range { v$before .. v$before }, $TOP_EDGE->before(Ljava/lang/Object;)V")
}

private fun MutableMethod.fadeBackground(modifier: String, hook: String) {
    val at = instructions.indexOfFirst { it.isBackground(modifier) }
    val draw = instructions[at] as FiveRegisterInstruction
    val color = "v${draw.registerD}, v${draw.registerE}"
    // In the call's place: one of the two colors jumps to it.
    replaceInstruction(at, "invoke-static { $color }, $hook")
    addInstructions(
        at + 1,
        """
            move-result-wide v${draw.registerD}
            invoke-static { v${draw.registerC}, $color, v${draw.registerF} }, ${(draw as Instruction).call}
        """,
    )
}
