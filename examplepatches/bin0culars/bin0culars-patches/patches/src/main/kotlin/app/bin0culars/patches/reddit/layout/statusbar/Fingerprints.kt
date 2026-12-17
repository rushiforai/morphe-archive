package app.bin0culars.patches.reddit.layout.statusbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SeeThroughStatusBarPatch;"

private val HOME_SCAFFOLD_PARAMETERS_V49 =
    listOf(
        "L",
        "L",
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "Z",
        "Z",
        "Lcom/reddit/listing/model/sort/SortType;",
        "Lkotlin/jvm/functions/Function2;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "L",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/internal/a;",
        "Landroidx/compose/runtime/internal/a;",
        "L",
        "Landroidx/compose/runtime/internal/a;",
        "L",
        "I",
    )

private val HOME_SCAFFOLD_PARAMETERS_V50 =
    listOf(
        "L",
        "L",
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "Z",
        "Z",
        "Z",
        "Lcom/reddit/listing/model/sort/SortType;",
        "Lkotlin/jvm/functions/Function2;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "L",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/internal/a;",
        "Landroidx/compose/runtime/internal/a;",
        "L",
        "Landroidx/compose/runtime/internal/a;",
        "L",
        "I",
    )

private val HOME_SCAFFOLD_SHAPES = listOf(HOME_SCAFFOLD_PARAMETERS_V49, HOME_SCAFFOLD_PARAMETERS_V50)

private fun isHomeScaffoldShape(types: List<String>) =
    HOME_SCAFFOLD_SHAPES.any { shape ->
        shape.size == types.size && shape.zip(types).all { (expected, actual) -> actual.startsWith(expected) }
    }

object HomeScaffoldFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ -> isHomeScaffoldShape(method.parameterTypes.map { it.toString() }) },
)

object HomeTopBarHeightFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    definingClass = "Lcom/reddit/feedslegacy/switcher/impl/homepager/compose/HomePagerScreen;",
    returnType = "F",
    parameters = listOf(),
    filters = listOf(
        anyInstruction(
            literal(0x42500000),
            methodCall(parameters = listOf("F", "Z", "F", "F"), returnType = "F"),
        ),
    ),
)
