/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6375
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.utils.feedcards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PAINT_UNIT_PACKAGE =
    "Lcom/google/android/libraries/multiplatform/elements/paintunit"

internal const val PAINT_UNIT_CLASS = "$PAINT_UNIT_PACKAGE/PaintUnit;"
internal const val PAINT_UNIT_OWNER_CLASS = "$PAINT_UNIT_PACKAGE/PaintUnitOwner;"
internal const val PAINT_UNIT_LAYER_CLASS = "$PAINT_UNIT_PACKAGE/PaintUnitLayer;"

/**
 * Draws the paint units of a RenderNext view, such as its texts, in order.
 * Matches the root view and the node view groups and views.
 */
internal object PaintUnitOwnerOnDrawFingerprint : Fingerprint(
    interfaces = listOf(PAINT_UNIT_OWNER_CLASS),
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Ljava/util/ArrayList;"
        ),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "size"
        ),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "get"
        ),
        checkCast(PAINT_UNIT_CLASS),
        methodCall(
            definingClass = PAINT_UNIT_CLASS,
            parameters = listOf("Landroid/graphics/Canvas;")
        )
    )
)

/**
 * Draws the single paint unit of a RenderNext node view, after the paint units it draws as a node view,
 * such as a text with links or a "Read more" button.
 */
internal object SinglePaintUnitOwnerOnDrawFingerprint : Fingerprint(
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_SUPER,
            name = "onDraw"
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = PAINT_UNIT_CLASS
        ),
        methodCall(
            definingClass = PAINT_UNIT_CLASS,
            parameters = listOf("Landroid/graphics/Canvas;")
        )
    )
)

/**
 * Sets the text layout of the RenderNext text paint unit, and the callback of the images in the text.
 */
internal object TextPaintUnitSetLayoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/text/style/ImageSpan;",
            name = "getDrawable"
        ),
        methodCall(
            definingClass = "Landroid/graphics/drawable/Drawable;",
            name = "setCallback"
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = "Landroid/text/Layout;"
        ),
        methodCall(
            definingClass = "Landroid/text/Layout;",
            name = "getText"
        ),
        methodCall(
            definingClass = "Landroid/text/Spanned;",
            name = "getSpans"
        )
    ),
    // The layout is the last parameter, the only one in most versions.
    custom = { method, _ -> method.parameterTypes.lastOrNull() == "Landroid/text/Layout;" }
)

/**
 * The text of the RenderNext text paint unit. 21.49+ also gets the text of a paint unit
 * that draws its text as a paragraph instead of a text layout.
 */
internal object TextPaintUnitGetTextFingerprint : Fingerprint(
    classFingerprint = TextPaintUnitSetLayoutFingerprint,
    returnType = "Ljava/lang/CharSequence;",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Landroid/text/Layout;"
        ),
        methodCall(
            definingClass = "Landroid/text/Layout;",
            name = "getText"
        )
    )
)

/**
 * The paint units drawn by a RenderNext layer.
 */
internal object PaintUnitLayerGetPaintUnitsFingerprint : Fingerprint(
    interfaces = listOf(PAINT_UNIT_LAYER_CLASS),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Ljava/util/ArrayList;",
            location = MatchFirst()
        )
    )
)

/**
 * Draws a RenderNext paint unit, where its bounds are, on the canvas of the view that draws it.
 */
internal object PaintUnitDrawFingerprint : Fingerprint(
    definingClass = PAINT_UNIT_CLASS,
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;")
)


/**
 * Draws the image of a RenderNext image paint unit, such as a thumbnail, an avatar or an icon.
 * 21.38+ has two of them, one for the images that are loaded and one for the animated images.
 */
internal object ImagePaintUnitDrawFingerprint : Fingerprint(
    interfaces = listOf("Landroid/graphics/drawable/Drawable\$Callback;"),
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Landroid/graphics/drawable/Drawable;"
        ),
        methodCall(
            definingClass = "Landroid/graphics/drawable/Drawable;",
            name = "draw"
        )
    ),
    custom = { _, classDef ->
        classDef.fields.any { it.type == $$"Landroid/widget/ImageView$ScaleType;" }
    }
)

/**
 * Lays out a RenderNext view group: the root view of an element, or a node view group in it.
 */
internal object PaintUnitOwnerLayoutFingerprint : Fingerprint(
    superclass = "Landroid/view/ViewGroup;",
    interfaces = listOf(PAINT_UNIT_OWNER_CLASS),
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I")
)

/**
 * Dispatches the touches of a RenderNext view group: the root view of an element, or a node view group in it.
 */
internal object PaintUnitOwnerTouchFingerprint : Fingerprint(
    superclass = "Landroid/view/ViewGroup;",
    interfaces = listOf(PAINT_UNIT_OWNER_CLASS),
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;")
)

internal const val NODE_TREE_PROCESSOR_CLASS =
    "Lcom/google/android/libraries/multiplatform/elements/runtime/NodeTreeProcessorImpl;"

private const val ELEMENTS_RETAINED_STATE_CLASS =
    "Lcom/google/android/libraries/multiplatform/elements/ElementsRetainedState;"

/**
 * Passes an element to a RenderNext node tree processor, which draws it in its root view.
 */
internal object NodeTreeProcessorSetElementFingerprint : Fingerprint(
    definingClass = NODE_TREE_PROCESSOR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("[B", ELEMENTS_RETAINED_STATE_CLASS)
)

/**
 * Passes an element and the width of the list to a RenderNext node tree processor.
 */
internal object NodeTreeProcessorSetMeasuredElementFingerprint : Fingerprint(
    definingClass = NODE_TREE_PROCESSOR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("[B", "I", "I", ELEMENTS_RETAINED_STATE_CLASS)
)

/**
 * Passes an element that is already parsed to the native code of a RenderNext node tree processor,
 * such as the items of a horizontal shelf. Matches the methods with and without the size of the list.
 */
internal object NodeTreeProcessorSetParsedElementFingerprint : Fingerprint(
    definingClass = NODE_TREE_PROCESSOR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ ->
        // The parsed element is passed as the pointers of the message and of its arena, and not as bytes.
        method.indexOfFirstInstruction {
            val reference = getReference<MethodReference>()
            reference?.definingClass == NODE_TREE_PROCESSOR_CLASS
                    && reference.name.startsWith("jniSetElement")
                    && reference.parameterTypes.size >= 4
                    && reference.parameterTypes.take(4).all { it == "J" }
        } >= 0
    }
)

/**
 * Attaches a RenderNext node tree processor to the root view that draws its element.
 */
internal object NodeTreeProcessorAttachFingerprint : Fingerprint(
    definingClass = NODE_TREE_PROCESSOR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/libraries/multiplatform/elements/runtime/ElementsRuntimeImpl;",
            name = "jniAttachNodeTreeProcessor"
        )
    )
)

internal object ParsedMessageEncodeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "[B",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Lcom/google/android/libraries/elements/adl/UpbMessage;->jniEncode(JJ)[B"
        )
    )
)
