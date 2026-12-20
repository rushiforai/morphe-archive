package app.bin0culars.patches.reddit.layout.tabletgrid

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val MASONRY_PARAMETERS_V45 =
    listOf(
        "L",
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "L",
        "F",
        "L",
        "Landroidx/compose/runtime/internal/a;",
        "Z",
        "L",
        "Lkotlin/jvm/functions/Function2;",
        "L",
        "I",
        "I",
    )

private val MASONRY_PARAMETERS_V49 =
    listOf(
        "L",
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "L",
        "F",
        "L",
        "Landroidx/compose/runtime/internal/a;",
        "L",
        "Lkotlin/jvm/functions/Function2;",
        "L",
        "I",
    )

private val MASONRY_SHAPES = listOf(MASONRY_PARAMETERS_V45, MASONRY_PARAMETERS_V49)

private fun isMasonryShape(types: List<String>) =
    MASONRY_SHAPES.any { shape ->
        shape.size == types.size && shape.zip(types).all { (expected, actual) -> actual.startsWith(expected) }
    }

internal fun firstParameterIndex(parameters: List<String>, type: String): Int {
    val index = parameters.indexOfFirst { it == type }
    if (index == -1) {
        throw PatchException("List feed has no $type parameter")
    }
    return index
}

object ListFeedFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/ui/composables/feed/",
    isStatic = true,
    returnType = "V",
    filters =
    listOf(
        anyInstruction(
            methodCall(
                parameters =
                listOf(
                    "L",
                    "L",
                    "L",
                    "Lcom/reddit/feeds/data/FeedType;",
                    "Z",
                    "L",
                    "L",
                    "Landroidx/compose/runtime/internal/a;",
                    "L",
                    "I",
                    "I",
                ),
                returnType = "V",
            ),
            methodCall(
                parameters =
                listOf(
                    "L",
                    "L",
                    "L",
                    "Lcom/reddit/feeds/data/FeedType;",
                    "Z",
                    "L",
                    "L",
                    "L",
                    "Landroidx/compose/runtime/internal/a;",
                    "L",
                    "I",
                    "I",
                ),
                returnType = "V",
            ),
        ),
    ),
    custom = { method, _ ->
        val params = method.parameterTypes.map { it.toString() }
        "Landroidx/compose/foundation/lazy/b;" in params && "Lcom/reddit/feeds/data/FeedType;" in params
    },
)

object MasonryFeedFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/ui/composables/feed/",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ -> isMasonryShape(method.parameterTypes.map { it.toString() }) },
)

object SearchMasonryCallFingerprint : Fingerprint(
    filters =
    listOf(
        string("search_screen_surface"),
        anyInstruction(
            methodCall(
                parameters = MASONRY_PARAMETERS_V45,
                returnType = "V",
            ),
            methodCall(
                parameters = MASONRY_PARAMETERS_V49,
                returnType = "V",
            ),
        ),
    ),
)

object StaggeredCellsFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("I"),
    filters = listOf(string("grid with no rows/columns")),
)

object NestedScrollInteropFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Landroid/view/View;", "L", "I"),
    filters =
    listOf(
        fieldAccess(definingClass = "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;"),
    ),
)

internal const val STAGGERED_GRID_STATE_TYPE = "Landroidx/compose/foundation/lazy/staggeredgrid/b;"

object GridScrollConnectionFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, classDef ->
        val hasStaggeredGridState =
            classDef.fields.any { it.type == STAGGERED_GRID_STATE_TYPE } ||
                classDef.methods.any { ctor ->
                    ctor.name == "<init>" &&
                        ctor.parameterTypes.any { it.toString() == STAGGERED_GRID_STATE_TYPE }
                }
        hasStaggeredGridState &&
            method.implementation?.instructions?.any { inst ->
                val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass.startsWith("Lcom/reddit/feeds/ui/composables/feed/") &&
                    ref.parameterTypes.getOrNull(2)?.toString() == "Landroidx/compose/foundation/lazy/b;"
            } == true
    },
)
