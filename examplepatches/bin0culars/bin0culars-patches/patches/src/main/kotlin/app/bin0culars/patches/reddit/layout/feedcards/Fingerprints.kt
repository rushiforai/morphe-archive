package app.bin0culars.patches.reddit.layout.feedcards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/FeedCardsPatch;"

internal fun unitModifierType(): String =
    FeedPostUnitFingerprint.instructionMatches[1].methodReference.parameterTypes[0].toString()

internal fun layerScopeType(): String =
    (
        (ShadowLayerBlockFingerprint.instructionMatches[0].instruction as ReferenceInstruction)
            .reference as TypeReference
        ).type

// Matches every post-unit composable (Reddit has several), backwards from "_unit".
object FeedPostUnitFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("_unit"),
        anyInstruction(
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                parameters = listOf("L", "J", "L"),
                returnType = "L",
            ),
            methodCall(
                opcode = Opcode.INVOKE_STATIC_RANGE,
                parameters = listOf("L", "J", "L"),
                returnType = "L",
            ),
            location = MatchBeforeAnywhere(),
        ),
        anyInstruction(
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE,
                parameters = listOf("L", "L"),
                returnType = "L",
            ),
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE_RANGE,
                parameters = listOf("L", "L"),
                returnType = "L",
            ),
            location = MatchBeforeAnywhere(),
        ),
    ),
)

object FeedDividerFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "L",
        "Lcom/reddit/feeds/ui/composables/PostDividerStyle;",
        "L",
        "I",
        "I",
    ),
)

object FeedItemLambdaFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
    filters = listOf(
        anyInstruction(
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                parameters = listOf("F", "F", "F", "F", "I"),
                returnType = "L",
            ),
            methodCall(
                opcode = Opcode.INVOKE_STATIC_RANGE,
                parameters = listOf("F", "F", "F", "F", "I"),
                returnType = "L",
            ),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "L"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        anyInstruction(
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE,
                parameters = listOf("L", "L", "I"),
                returnType = "V",
            ),
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE_RANGE,
                parameters = listOf("L", "L", "I"),
                returnType = "V",
            ),
        ),
    ),
)

object PaddingHelperFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf("L", "F", "F"),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf("F", "F", "F", "F", "Lkotlin/jvm/functions/Function1;"),
        ),
    ),
    custom = { method, _ ->
        val modifierType = unitModifierType()
        method.parameterTypes.firstOrNull()?.toString() == modifierType &&
            method.returnType == modifierType
    },
)

object GraphicsLayerBlockFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/graphics/",
    isStatic = true,
    returnType = "L",
    parameters = listOf("L", "Lkotlin/jvm/functions/Function1;"),
    custom = { method, classDef ->
        val modifierType = unitModifierType()
        classDef.type.startsWith("Landroidx/compose/ui/graphics/") &&
            method.parameterTypes[0].toString() == modifierType &&
            method.returnType == modifierType
    },
)

object OnPositionedUserFingerprint : Fingerprint(
    filters = listOf(
        newInstance(
            "Lcom/reddit/mediacomponent/composables/extensions/" +
                "PausableUpdatesKt\$onGloballyPositionedUnlessPaused\$1\$1;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "Lkotlin/jvm/functions/Function1;"),
            returnType = "L",
        ),
    ),
)

private val POSITION_IN_PARENT_OPCODES = listOf(
    Opcode.INVOKE_INTERFACE,
    Opcode.MOVE_RESULT_OBJECT,
    Opcode.CONST_WIDE_16,
    Opcode.IF_EQZ,
    Opcode.INVOKE_INTERFACE,
    Opcode.MOVE_RESULT_WIDE,
    Opcode.RETURN_WIDE,
    Opcode.RETURN_WIDE,
)

private fun isPositionInParentMethod(method: Method): Boolean {
    val paramType = method.parameterTypes.firstOrNull()?.toString()
    val insts = method.implementation?.instructions?.toList().orEmpty()
    val parentRef = (insts.getOrNull(0) as? ReferenceInstruction)?.reference as? MethodReference
    val localPosRef = (insts.getOrNull(4) as? ReferenceInstruction)?.reference as? MethodReference
    return paramType != null &&
        insts.size == POSITION_IN_PARENT_OPCODES.size &&
        parentRef != null &&
        localPosRef != null &&
        parentRef.definingClass == paramType &&
        parentRef.parameterTypes.isEmpty() &&
        parentRef.returnType == paramType &&
        localPosRef.definingClass == paramType &&
        localPosRef.parameterTypes.map { it.toString() } == listOf(paramType, "J") &&
        localPosRef.returnType == "J"
}

object PositionInParentFingerprint : Fingerprint(
    isStatic = true,
    returnType = "J",
    parameters = listOf("L"),
    filters = POSITION_IN_PARENT_OPCODES.mapIndexed { index, op ->
        if (index == 0) opcode(op) else opcode(op, MatchAfterImmediately())
    },
    custom = { method, _ -> isPositionInParentMethod(method) },
)

object MutableFloatStateFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf("F"),
    filters = listOf(
        newInstance("Landroidx/compose/runtime/ParcelableSnapshotMutableFloatState;"),
    ),
)

object ShadowLayerBlockFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/draw/ShadowGraphicsLayerElement\$createBlock\$1;",
    name = "invoke",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        opcode(Opcode.CHECK_CAST),
    ),
)

object LayerScopeResetFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(0x7fc000007fc00000L),
    ),
    custom = { method, classDef ->
        classDef.type == layerScopeType() &&
            method.name != "<init>" &&
            method.name != "<clinit>"
    },
)

object FeedLazyColumnFingerprint : Fingerprint(
    filters = listOf(
        string("feed_lazy_column"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf(
                "L",
                "Landroidx/compose/foundation/lazy/b;",
                "L",
                "Z",
                "L",
                "L",
                "L",
                "Z",
                "L",
                "Lkotlin/jvm/functions/Function1;",
                "L",
                "I",
                "I",
            ),
            returnType = "V",
        ),
    ),
)

object SpacedAlignedToStringFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("Arrangement#spacedAligned(", StringComparisonType.STARTS_WITH),
    ),
)

object SpacedByFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf("F"),
    custom = { method, _ ->
        method.returnType == SpacedAlignedToStringFingerprint.originalClassDef.type
    },
)

// Finds any inlined Arrangement.spacedBy call so we can reuse its alignment lambda type.
object SpacedByLambdaFingerprint : Fingerprint(
    filters = listOf(
        newInstance({ SpacedAlignedToStringFingerprint.originalClassDef.type }),
        methodCall(
            name = "<init>",
            parameters = listOf("Z"),
            returnType = "V",
            location = MatchAfterWithin(10),
        ),
        methodCall(
            definingClass = { SpacedAlignedToStringFingerprint.originalClassDef.type },
            name = "<init>",
            parameters = listOf("F", "Z", "L"),
            returnType = "V",
            location = MatchAfterWithin(10),
        ),
    ),
)

object WrapContentHeightFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf("L", "L", "Z"),
    filters = listOf(
        fieldAccess(
            definingClass = "Landroidx/compose/foundation/layout/Direction;",
            name = "Vertical",
        ),
        methodCall(
            name = "<init>",
            parameters = listOf(
                "Landroidx/compose/foundation/layout/Direction;",
                "Z",
                "Lkotlin/jvm/functions/Function2;",
                "Ljava/lang/Object;",
            ),
        ),
    ),
    custom = { method, _ ->
        method.parameterTypes[0].toString() == unitModifierType()
    },
)

object BiasVerticalToStringFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("Vertical(bias=", StringComparisonType.STARTS_WITH),
    ),
)

object RequiredHeightFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf("L", "F"),
    filters = listOf(
        literal(5),
        literal(0),
        literal(0),
        literal(0),
        methodCall(
            name = "<init>",
            parameters = listOf("F", "F", "F", "F", "Z", "Lkotlin/jvm/functions/Function1;", "I"),
        ),
    ),
    custom = { _, classDef ->
        classDef.type == WrapContentHeightFingerprint.originalClassDef.type
    },
)

object PointerInteropFilterFingerprint : Fingerprint(
    returnType = "L",
    filters = listOf(
        newInstance("Landroidx/compose/ui/input/pointer/PointerInteropFilter_androidKt\$pointerInteropFilter\$3;"),
    ),
)

object BlurEffectToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("BlurEffect(renderEffect=", StringComparisonType.STARTS_WITH),
    ),
)
