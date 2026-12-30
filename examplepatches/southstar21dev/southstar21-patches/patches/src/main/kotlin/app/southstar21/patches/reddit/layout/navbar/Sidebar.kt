package app.southstar21.patches.reddit.layout.navbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.reddit.shared.OBJECT
import app.southstar21.patches.reddit.shared.call
import app.southstar21.patches.reddit.shared.classOf
import app.southstar21.patches.reddit.shared.classWithString
import app.southstar21.patches.reddit.shared.code
import app.southstar21.patches.reddit.shared.field
import app.southstar21.patches.reddit.shared.fieldOfType
import app.southstar21.patches.reddit.shared.fillStub
import app.southstar21.patches.reddit.shared.made
import app.southstar21.patches.reddit.shared.method
import app.southstar21.patches.reddit.shared.mutable
import app.southstar21.patches.reddit.shared.orChanged
import app.southstar21.patches.reddit.shared.parameters1
import app.southstar21.patches.reddit.shared.string
import app.southstar21.patches.reddit.shared.takes
import app.southstar21.patches.reddit.shared.theOnly
import app.southstar21.patches.reddit.shared.toStringCode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val ROW = "Lapp/southstar21/extension/reddit/SidebarRow;"
private const val BRIDGE = "Lapp/southstar21/extension/reddit/Bridge;"
private const val SIDEBAR = "Lcom/reddit/screens/drawer/community/CommunityDrawerScreen;"
private const val SHOWS_LIST = "Lcom/reddit/screens/drawer/community/CommunityDrawerPresenter\$bindListOnView$2;"
private const val DRAWER_LAYOUT = "Landroidx/drawerlayout/widget/DrawerLayout;"
private const val ROW_TEXT = "Lcom/reddit/ui/DrawableSizeTextView;"
private const val COMPOSED = "Lcom/reddit/screen/RedditComposeView;"
private const val VIEW = "Landroid/view/View;"
private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"
private const val BITMAP = "Landroid/graphics/Bitmap;"

/** Gravity.START, the side Reddit's sidebar is on. */
private const val START = 0x800003

/** Our row's id in the list. Reddit counts its own up from 0. */
private const val ID = "-0x2121212121212121L"

/** Reddit's sidebar with the communities, a list of rows, and how it closes. */
internal class Sidebar(
    /** A row with an icon and a line of text: it's made of whether it has a badge, its text, its icon and its id. */
    val row: String,
    /** Where the list is put together, and what keeps it. */
    val lists: Method,
    val list: FieldReference,
    /** Where taps on rows arrive, and what tells their place in the list. */
    val taps: Method,
    val place: MethodReference,
    /** Fills an ordinary view of a [row], and one that composes it. */
    val fills: Method,
    val composes: Method,
    /** The composables of a [row] that look its text up, and the one that looks its icon up. */
    val says: List<Method>,
    val pictures: Method,
    val textOf: FieldReference,
    val iconOf: FieldReference,
    val text: MethodReference,
    val painter: MethodReference,
    /** Makes a Compose picture of a bitmap, and a painter of that. */
    val image: MethodReference,
    val imagePainter: MethodReference,
    val close: MethodReference,
)

/** The sidebar, or null if this Reddit's is another one: it stays as it is then, and the settings have the card. */
context(_: BytecodePatchContext)
internal fun findSidebar(): Sidebar? = try {
    find()
} catch (missing: PatchException) {
    Logger.getLogger("Sidebar").warning("No row in the sidebar: ${missing.message}")
    null
}

context(_: BytecodePatchContext)
private fun find(): Sidebar {
    val row = classWithString("CTAItemUiModel(uniqueId=")
    row.method("constructor") { it.name == "<init>" && it.takes("Z", "I", "I", "J") }
    val textOf = row.printed(", titleResId=")
    val iconOf = row.printed(", iconResId=")

    val shows = classOf(SHOWS_LIST).method("way to show the sidebar's list") { it.name == "invokeSuspend" }.code
    val list = shows.mapNotNull { it.field }.filter { it.type == LIST }.distinct().theOnly("list of the sidebar")
    val presenter = classOf(list.definingClass)
    val lists = presenter.method("maker of the sidebar's list") { method ->
        method.name != "<init>" && method.implementation != null && method.code.any { it.keeps(list) }
    }
    val taps = presenter.method("way for taps in the sidebar") { method ->
        method.returnType == "V" && method.parameterTypes.size == 1 && method.implementation != null &&
            method.code.any { it.field == list } && method.code.any { it.call?.definingClass == LIST && it.call?.name == "get" }
    }
    val place = taps.code.mapNotNull { it.call }
        .filter { it.definingClass == taps.parameters1[0] && it.returnType == "I" && it.parameterTypes.isEmpty() }
        .distinct().theOnly("place of a tapped row")

    val adapter = classOf(
        shows.filter { it.opcode == Opcode.CHECK_CAST }.map { (it as ReferenceInstruction).reference.toString() }
            .theOnly("adapter of the sidebar"),
    )
    val holders = adapter.methods.filter { it.implementation != null }.flatMap { it.code }.mapNotNull { it.call }
        .filter { it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(row.type) }
        .map { classOf(it.definingClass) }.distinctBy { it.type }
    val fills = holders.filler(row, ROW_TEXT)
    val composes = holders.filler(row, COMPOSED)
    // What the hooks write to before Reddit's code runs.
    if (fills.locals < 2 || composes.locals < 1 || taps.locals < 2) throw PatchException("Reddit changed: the sidebar's methods have no registers to spare.")

    val composed = composes.code.mapNotNull { it.made }.map { classOf(it) }.flatMap { it.methods }
        .filter { it.name == "invoke" && it.implementation != null }.flatMap { it.code }.mapNotNull { it.call }
        .filter { it.parameterTypes.firstOrNull()?.toString() == row.type && it.name != "<init>" }.distinct()
        .theOnly("composable of a sidebar row")
    val whole = classOf(composed.definingClass).method("composable of a sidebar row") {
        it.name == composed.name && it.parameters1 == composed.parameterTypes.map(Any::toString)
    }
    val parts = whole.code.filter { it.call?.name == "<init>" && it.call?.parameterTypes?.map(Any::toString) == listOf(row.type, "I") }
        .mapNotNull { it.call?.definingClass }.distinct().theOnly("parts of a sidebar row")
    val part = classOf(parts).method("composable of a part of it") { it.name == "invoke" && it.implementation != null }
    val says = listOf(whole, part)
    val text = says.map { it.code.lookup(textOf, "I", STRING).value.call!! }.distinct().theOnly("way to look up a text")
    val painter = part.code.lookup(iconOf, "II", null).value.call!!
    val raster = classOf(painter.definingClass).method("way to load a picture") {
        it.name == painter.name && it.parameters1 == painter.parameterTypes.map(Any::toString)
    }.code.mapNotNull { it.call }.filter { it.name == "<init>" }
    val image = raster.filter { it.parameterTypes.map(Any::toString) == listOf(BITMAP) }.distinct().theOnly("picture of a bitmap")
    val imagePainter = raster.filter { it.parameterTypes.map(Any::toString) == listOf(image.definingClass) }.distinct()
        .theOnly("painter of a picture")

    // The screen closes itself by the side it's on, after a tap on a community.
    val close = classOf(SIDEBAR).methods.filter { method ->
        method.implementation != null && method.returnType == "V" && method.parameterTypes.isEmpty() &&
            method.code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == START }
    }.flatMap { method -> method.code.mapNotNull { it.call } }
        .filter { it.definingClass == DRAWER_LAYOUT && it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("I") }
        .distinctBy { it.name }.theOnly("way to close the sidebar")

    return Sidebar(row.type, lists, list, taps, place, fills, composes, says, part, textOf, iconOf, text, painter, image, imagePainter, close)
}

/** The field that toString prints after [label]. */
private fun ClassDef.printed(label: String): FieldReference = toStringCode().dropWhile { it.string != label }
    .firstNotNullOfOrNull { it.field }.orChanged("$label in $type")

private fun List<ClassDef>.filler(row: ClassDef, view: String): Method = filter { holder -> holder.instanceFields.any { it.type == view } }
    .theOnly("sidebar row in $view").method("way to fill a sidebar row") { it.takes(row.type) && it.returnType == "V" }

/** The registers besides those of the object and the parameters, none of which takes two here. */
private val Method.locals get() = implementation!!.registerCount - parameterTypes.size - 1

private fun Instruction.keeps(list: FieldReference) = opcode == Opcode.IPUT_OBJECT && field == list

/** Where [id] of a row has just been read, and the static call that looks it up, with these numbers and Compose's composer. */
private fun List<Instruction>.lookup(id: FieldReference, numbers: String, returns: String?): IndexedValue<Instruction> = withIndex().filter { (at, it) ->
    val call = it.call
    val types = call?.parameterTypes?.map(Any::toString).orEmpty()
    it.opcode == Opcode.INVOKE_STATIC && at > 0 && this[at - 1].field == id && types.size == numbers.length + 1 &&
        types.count { type -> type == "I" } == numbers.length && (returns == null || call?.returnType == returns) &&
        getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
}.theOnly("look up of a sidebar row")

/** Our row above Reddit's: one of its own kind. */
context(_: BytecodePatchContext)
internal fun addSidebarRow(sidebar: Sidebar) {
    fillSidebarStubs(sidebar)
    // Reddit finds a tapped row by its place in this list, so ours has to be in it. Once more after it's kept:
    // rows that other patches put on top before that stay below ours, whichever patch comes first.
    mutable(sidebar.lists).apply {
        val at = instructions.withIndex().filter { it.value.keeps(sidebar.list) }.map { it.index }.last()
        val keep = getInstruction<TwoRegisterInstruction>(at)
        addInstructions(
            at + 1,
            """
                invoke-static/range { v${keep.registerA} .. v${keep.registerA} }, $ROW->add($LIST)$LIST
                move-result-object v${keep.registerA}
                iput-object v${keep.registerA}, v${keep.registerB}, ${sidebar.list}
            """,
        )
    }
    mutable(sidebar.taps).apply {
        addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${sidebar.list}
                move-object/from16 v1, p1
                invoke-virtual { v1 }, ${sidebar.place}
                move-result v1
                invoke-static { v0, v1 }, $ROW->open(${LIST}I)Z
                move-result v0
                if-eqz v0, :reddit
                return-void
            """,
            ExternalLabel("reddit", getInstruction(0)),
        )
    }
    val holder = classOf(sidebar.fills.definingClass)
    mutable(sidebar.fills).apply {
        addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${holder.fieldOfType(ROW_TEXT)}
                iget-object v1, p0, ${holder.fieldOfType(VIEW)}
                invoke-static { p1, v0, v1 }, $ROW->fill(${OBJECT}Landroid/widget/TextView;$VIEW)Z
                move-result v0
                if-eqz v0, :reddit
                return-void
            """,
            ExternalLabel("reddit", getInstruction(0)),
        )
    }
    mutable(sidebar.composes).addInstructions(
        0,
        """
            iget-object v0, p0, ${classOf(sidebar.composes.definingClass).fieldOfType(COMPOSED)}
            invoke-static { p1, v0 }, $ROW->shows($OBJECT$VIEW)Z
        """,
    )
    sidebar.says.forEach { says ->
        mutable(says).apply {
            val (at, call) = instructions.toList().lookup(sidebar.textOf, "I", STRING)
            val with = call as FiveRegisterInstruction
            replaceInstruction(at, "invoke-static { v${with.registerC}, v${with.registerD} }, $BRIDGE->sidebarText(${OBJECT}I)$STRING")
        }
    }
    mutable(sidebar.pictures).apply {
        val (at, call) = instructions.toList().lookup(sidebar.iconOf, "II", null)
        val with = call as FiveRegisterInstruction
        replaceInstruction(
            at,
            "invoke-static { v${with.registerC}, v${with.registerD}, v${with.registerE} }, $BRIDGE->sidebarIcon(II$OBJECT)$OBJECT",
        )
        addInstructions(at + 2, "check-cast v${getInstruction<OneRegisterInstruction>(at + 1).registerA}, ${sidebar.painter.returnType}")
    }
}

context(_: BytecodePatchContext)
private fun fillSidebarStubs(sidebar: Sidebar) {
    fillStub(
        BRIDGE,
        "newSidebarRow",
        6,
        """
            new-instance v0, ${sidebar.row}
            const/4 v1, 0x0
            move v2, p0
            move v3, p1
            const-wide v4, $ID
            invoke-direct/range { v0 .. v5 }, ${sidebar.row}-><init>(ZIIJ)V
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "sidebarText",
        1,
        """
            invoke-static { p1 }, $ROW->text(I)$STRING
            move-result-object v0
            if-nez v0, :ours
            check-cast p0, ${sidebar.text.parameterTypes[0]}
            invoke-static { p0, p1 }, ${sidebar.text}
            move-result-object v0
            :ours
            return-object v0
        """,
    )
    // Reddit's is always looked up: Compose counts on the same calls each time.
    fillStub(
        BRIDGE,
        "sidebarIcon",
        3,
        """
            check-cast p2, ${sidebar.painter.parameterTypes[2]}
            invoke-static { p0, p1, p2 }, ${sidebar.painter}
            move-result-object v0
            invoke-static { p0 }, $ROW->icon(I)$BITMAP
            move-result-object v1
            if-eqz v1, :reddit
            new-instance v2, ${sidebar.image.definingClass}
            invoke-direct { v2, v1 }, ${sidebar.image}
            new-instance v0, ${sidebar.imagePainter.definingClass}
            invoke-direct { v0, v2 }, ${sidebar.imagePainter}
            :reddit
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "closeDrawer",
        1,
        """
            instance-of v0, p0, $DRAWER_LAYOUT
            if-eqz v0, :other
            check-cast p0, $DRAWER_LAYOUT
            const v0, 0x800003
            invoke-virtual { p0, v0 }, ${sidebar.close}
            const/4 v0, 0x1
            :other
            return v0
        """,
    )
}
