package app.template.patches.hyperion.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_HYPERION
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

/** first..last with step, as passed to IntProgression(first, last, step). */
internal data class SliderRange(val first: Int, val last: Int, val step: Int)

/**
 * The Grid page's six sliders in builder order (2.2.22): desktop columns, desktop rows,
 * drawer columns, drawer row height (percent), dock icons, dock pages.
 */
internal val HYPERION_GRID_STOCK_RANGES = listOf(
    SliderRange(4, 12, 1),
    SliderRange(4, 12, 1),
    SliderRange(4, 12, 1),
    SliderRange(70, 130, 1),
    SliderRange(4, 8, 1),
    SliderRange(1, 5, 1),
)

/** The new range per Grid slider index; row height and dock pages keep theirs. */
internal val HYPERION_GRID_WIDENED_RANGES = mapOf(
    0 to SliderRange(3, 16, 1),
    1 to SliderRange(3, 16, 1),
    2 to SliderRange(3, 16, 1),
    4 to SliderRange(2, 10, 1),
)

/** The "Icon size" slider (percent) on the desktop, dock, drawer and folder pages. */
internal val HYPERION_ICON_SIZE_STOCK_RANGE = SliderRange(60, 140, 1)
internal val HYPERION_ICON_SIZE_WIDENED_RANGE = SliderRange(40, 200, 1)

/**
 * The "Label size" slider (percent) on the same four pages. The launcher clamps text sizes to the integers below too.
 * Not more than 160: from about 190 a folder's label on the home screen loses its bottom edge.
 */
internal val HYPERION_LABEL_SIZE_STOCK_RANGE = SliderRange(60, 140, 1)
internal val HYPERION_LABEL_SIZE_WIDENED_RANGE = SliderRange(60, 160, 1)

private const val INTEGERS = "res/values/integers.xml"
internal const val HYPERION_ICON_SIZE_MIN = "iconography_size_min"
internal const val HYPERION_ICON_SIZE_MAX = "iconography_size_max"
internal const val HYPERION_ICON_SIZE_TITLE = "iconography_drawer_icon_size_title"
internal const val HYPERION_LABEL_SIZE_TITLE = "iconography_drawer_text_size"

/**
 * The runtime half of the icon size range. Every reader of a stored icon size (desktop, dock,
 * drawer, folder) coerces it into integer/iconography_size_min..iconography_size_max (60..140),
 * so a wider slider alone would still draw 60..140. Both bounds are widened to the new slider range.
 */
private val iconSizeBoundsResourcePatch = resourcePatch(
    description = "Widens the icon size bounds the launcher clamps stored sizes to.",
) {
    compatibleWith(COMPATIBILITY_HYPERION)

    execute {
        decode(INTEGERS)
        val wanted = mapOf(
            HYPERION_ICON_SIZE_MIN to HYPERION_ICON_SIZE_WIDENED_RANGE.first,
            HYPERION_ICON_SIZE_MAX to HYPERION_ICON_SIZE_WIDENED_RANGE.last,
        )
        val done = mutableSetOf<String>()
        document(INTEGERS).use { doc ->
            val integers = doc.getElementsByTagName("integer")
            for (index in 0 until integers.length) {
                val element = integers.item(index) as? Element ?: continue
                val name = element.getAttribute("name")
                val value = wanted[name] ?: continue
                element.textContent.trim().toIntOrNull()
                    ?: throw PatchException("$INTEGERS: integer/$name is not a number: ${element.textContent}")
                element.textContent = value.toString()
                done += name
            }
        }
        if (done != wanted.keys) {
            throw PatchException("$INTEGERS: missing ${wanted.keys - done}")
        }
    }
}

/**
 * Hyperion's settings sliders take a Kotlin IntRange that the page builders create with literal
 * bounds. R8 reuses one register for equal literals across several sliders (the three 4..12
 * grid sliders share theirs), so the bounds are not rewritten at their const. Instead the patch
 * loads the new bounds into the same registers right before the range constructor and loads the
 * stock values back right after it; every later reader sees exactly the stock register values.
 *
 * Grid: desktop columns and rows and drawer columns 4..12 -> 3..16, dock icons 4..8 -> 2..10.
 * Drawer row height and dock pages are unchanged. The launcher reads the stored grid values
 * as they are (no clamp; the device profile scales icons to fit), so a wider value takes effect.
 * Icon size: the four 60..140 "Icon size" sliders become 40..200 and the resource bounds above
 * follow. The "Label size" sliders on the same pages go from 60..140 to 60..160.
 */
@Suppress("unused")
val extendGridRangesPatch = bytecodePatch(
    name = "Extend grid and icon size ranges",
    description = "Allows smaller and larger grids, docks and icons, and larger labels.",
) {
    compatibleWith(COMPATIBILITY_HYPERION)
    dependsOn(iconSizeBoundsResourcePatch)

    execute {
        val progressionInit = IntProgressionInitFingerprint.method
        val progressionType = progressionInit.definingClass

        // 1. Grid page: the six slider ranges must be exactly the stock ones, in order.
        val grid = GridSettingsPageFingerprint.method
        val gridSites = grid.rangeSites(progressionType)
        val gridStock = gridSites.map { it.range }
        if (gridStock != HYPERION_GRID_STOCK_RANGES) {
            throw PatchException("Grid page ${grid.definingClass}->${grid.name}: slider ranges $gridStock, expected $HYPERION_GRID_STOCK_RANGES")
        }
        val gridChanges = HYPERION_GRID_WIDENED_RANGES.map { (index, widened) -> gridSites[index] to widened }
        grid.widen(gridChanges)

        // 2. Icon size pages (desktop, dock, drawer, folder): every static page factory of the
        // Grid page's shape that loads the "Icon size" slider title. On each, the icon size range is
        // the one built after that title and the label size range the one after the "Label size" title;
        // both sliders are built from the same registers.
        val iconTitle = resourceId(ResourceType.STRING, HYPERION_ICON_SIZE_TITLE).toInt()
        val labelTitle = resourceId(ResourceType.STRING, HYPERION_LABEL_SIZE_TITLE).toInt()
        val pageReturn = grid.returnType
        val pageParameters = grid.parameterTypes.map(CharSequence::toString)
        val candidates = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.filter { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == pageReturn &&
                    method.parameterTypes.map(CharSequence::toString) == pageParameters &&
                    method.loadsLiteralAndBuildsRange(iconTitle, progressionType)
            }.forEach { candidates += classDef.type to it.name }
        }
        if (candidates.isEmpty()) {
            throw PatchException("no settings page loads string/$HYPERION_ICON_SIZE_TITLE and builds a slider range")
        }
        candidates.forEach { (type, name) ->
            val page = mutableClassDefBy(type).methods.single { method ->
                method.name == name && method.returnType == pageReturn &&
                    method.parameterTypes.map(CharSequence::toString) == pageParameters
            }
            val site = page.rangeSiteAfterLiteral(iconTitle, progressionType)
            if (site.range != HYPERION_ICON_SIZE_STOCK_RANGE) {
                throw PatchException("$type->$name: icon size range is ${site.range}, expected $HYPERION_ICON_SIZE_STOCK_RANGE")
            }
            val label = page.rangeSiteAfterLiteral(labelTitle, progressionType)
            if (label.range != HYPERION_LABEL_SIZE_STOCK_RANGE) {
                throw PatchException("$type->$name: label size range is ${label.range}, expected $HYPERION_LABEL_SIZE_STOCK_RANGE")
            }
            page.widen(listOf(site to HYPERION_ICON_SIZE_WIDENED_RANGE, label to HYPERION_LABEL_SIZE_WIDENED_RANGE))
        }
    }
}

/** One IntProgression(first, last, step) constructor call with the registers it reads. */
private data class RangeSite(
    val invoke: BuilderInstruction,
    val firstRegister: Int,
    val lastRegister: Int,
    val range: SliderRange?,
)

private val LITERAL_CONSTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
private val INT_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isProgressionInit(progressionType: String): Boolean {
    val ref = methodRef() ?: return false
    return opcode == Opcode.INVOKE_DIRECT && ref.definingClass == progressionType && ref.name == "<init>" &&
        ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "I")
}

/** Cheap pre-filter on the immutable method: it loads [literal] and calls the progression constructor. */
private fun Method.loadsLiteralAndBuildsRange(literal: Int, progressionType: String): Boolean {
    val instructions = implementation?.instructions ?: return false
    return instructions.any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == literal } &&
        instructions.any { it.isProgressionInit(progressionType) }
}

/**
 * The literal a register holds at [index]: its last writer must be a const in the same straight
 * run (no branch target between the writer and [index]), else null.
 */
private fun List<BuilderInstruction>.literalAt(index: Int, register: Int): Int? {
    for (writer in index - 1 downTo 0) {
        if (this[writer + 1].location.labels.isNotEmpty()) return null
        val instruction = this[writer]
        if (!instruction.opcode.setsRegister() || instruction !is OneRegisterInstruction) continue
        if (instruction.opcode.setsWideRegister() && instruction.registerA + 1 == register) return null
        if (instruction.registerA != register) continue
        return when (instruction.opcode) {
            in LITERAL_CONSTS -> (instruction as NarrowLiteralInstruction).narrowLiteral
            // R8 parks literals in high registers and copies them back for the next call.
            in INT_MOVES -> literalAt(writer, (instruction as TwoRegisterInstruction).registerB)
            else -> null
        }
    }
    return null
}

private fun MutableMethod.rangeSites(progressionType: String): List<RangeSite> {
    val instructions = implementation!!.instructions
    return instructions.withIndex().filter { (_, instruction) -> instruction.isProgressionInit(progressionType) }
        .map { (index, instruction) ->
            val invoke = instruction as FiveRegisterInstruction
            val first = instructions.literalAt(index, invoke.registerD)
            val last = instructions.literalAt(index, invoke.registerE)
            val step = instructions.literalAt(index, invoke.registerF)
            val range = if (first != null && last != null && step != null) SliderRange(first, last, step) else null
            RangeSite(instruction, invoke.registerD, invoke.registerE, range)
        }
}

/**
 * The single range site whose constructor follows `const [literal]` with no other range
 * constructor in between (the slider whose title id is [literal]).
 */
private fun MutableMethod.rangeSiteAfterLiteral(literal: Int, progressionType: String): RangeSite {
    val instructions = implementation!!.instructions
    val sites = rangeSites(progressionType)
    val matching = sites.filter { site ->
        val index = instructions.indexOf(site.invoke)
        val previous = sites.map { instructions.indexOf(it.invoke) }.filter { it < index }.maxOrNull() ?: -1
        (previous + 1 until index).any { i ->
            instructions[i].opcode == Opcode.CONST && (instructions[i] as NarrowLiteralInstruction).narrowLiteral == literal
        }
    }
    return matching.singleOrNull()
        ?: throw PatchException("$definingClass->$name: expected one slider range after literal $literal, found ${matching.size}")
}

/**
 * Loads each new range into its constructor's first/last registers just before the call and the
 * stock values back just after it. Sites are rewritten from the last one up, so inserts never
 * shift a site still to be visited.
 */
private fun MutableMethod.widen(changes: List<Pair<RangeSite, SliderRange>>) {
    val where = "$definingClass->$name"
    val instructions = implementation!!.instructions
    changes.sortedByDescending { (site, _) -> instructions.indexOf(site.invoke) }.forEach { (site, widened) ->
        val stock = site.range ?: throw PatchException("$where: a slider range is not built from literals")
        if (site.firstRegister == site.lastRegister || widened.step != stock.step) {
            throw PatchException("$where: range $stock cannot be widened to $widened in place")
        }
        val index = implementation!!.instructions.indexOf(site.invoke)
        if (index < 0) throw PatchException("$where: range constructor for $stock is gone")
        requireNoBranchTargetAt(index, "widen $stock")
        addInstructionsChecked(
            index + 1,
            """
                const/16 v${site.firstRegister}, ${stock.first}
                const/16 v${site.lastRegister}, ${stock.last}
            """,
        )
        addInstructionsChecked(
            index,
            """
                const/16 v${site.firstRegister}, ${widened.first}
                const/16 v${site.lastRegister}, ${widened.last}
            """,
        )
    }
}
