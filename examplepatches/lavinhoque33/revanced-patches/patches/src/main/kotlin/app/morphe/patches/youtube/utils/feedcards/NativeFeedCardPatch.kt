/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6375
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.utils.feedcards

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.findMethodOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CARD = "$UTILS_PATH/NativeFeedCard"
private const val QUEUE_CLASS = "Lapp/morphe/extension/youtube/patches/queue/ThumbnailQueuePatch;"
private const val GROUP = "Landroid/view/ViewGroup;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val PROCESSOR = "$CARD\$Processor;"

private data class CommitSite(
    val method: MutableMethod,
    val index: Int,
    val native: MethodReference,
    val pointer: FieldReference,
    val load: Int,
    val receiver: Int,
    val alias: Int?,
    val message: Int?,
    val start: Int,
    val end: Int
) {
    private val parameters = native.parameterTypes.drop(1).map { it.toString() }

    fun bridge(processor: MutableClass) {
        // A single local plus the receiver occupy the two original handle words. Load the final handle
        // from the same processor and forward the complete argument range, including both arena pointers.
        val words = end - start + 1
        processor.addBridge("rvxSetElement", parameters, "V", words, """
            iget-wide v0, p0, $pointer
            invoke-static/range { v0 .. v${words - 1} }, $native
            return-void
        """)
    }

    fun install() {
        // Carry the processor instead of the final long handle. The parsed route also needs the Java
        // message while it is still live: the detached worker reuses its register for the arena address.
        val hook = if (message == null) "setElement($PROCESSOR" else "setParsed(${PROCESSOR}Ljava/lang/Object;"
        val descriptor = hook + parameters.joinToString("") + ")V"
        val first = if (message == null) start + 1 else start
        method.replaceInstruction(index, "invoke-static/range { v$first .. v$end }, $CARD;->$descriptor")
        if (alias != null) method.removeInstruction(alias)
        method.replaceInstruction(load, "move-object/from16 v$first, v$receiver")
        if (message != null) method.addInstruction(load + 1, "move-object/from16 v${start + 1}, v$message")
    }
}

private fun MutableMethod.commitSite(index: Int): CommitSite? {
    val code = implementation!!.instructions
    val call = code[index] as? RegisterRangeInstruction ?: return null
    val native = code[index].getReference<MethodReference>() ?: return null
    val start = call.startRegister
    val load = (index - 1 downTo 0).firstOrNull {
        code[it].opcode == Opcode.IGET_WIDE &&
                code[it].getReference<FieldReference>()?.definingClass == NODE_TREE_PROCESSOR_CLASS
    } ?: return null
    val pointer = code[load].getReference<FieldReference>() ?: return null
    val handle = code[load] as TwoRegisterInstruction
    // Two compiler variants first load the handle into a temporary pair, then copy it to the call range.
    val alias = if (handle.registerA == start) null else (load + 1 until index).singleOrNull {
        val move = code[it] as? TwoRegisterInstruction
        code[it].opcode == Opcode.MOVE_WIDE_FROM16 && move != null &&
                move.registerA == start && move.registerB == handle.registerA
    } ?: return null
    val message = when (native.parameterTypes[1].toString()) {
        "[B" -> null
        "J" -> {
            val read = code[load + 1]
            if (read.opcode != Opcode.IGET_OBJECT || read.getReference<FieldReference>()?.type !=
                "Lcom/google/android/libraries/elements/adl/UpbMessage;") return null
            (read as TwoRegisterInstruction).registerB
        }
        else -> return null
    }
    return CommitSite(this, index, native, pointer, load, handle.registerB, alias, message,
        start, start + call.registerCount - 1)
}

// Never partially install the serializer: the same processor can receive both raw and parsed elements.
private fun BytecodePatchContext.hookNativeCommits() {
    fun unsupported() = printWarn("Feed cards: native element commit paths unavailable; skipping model hooks.")
    val methods = NodeTreeProcessorCommitFingerprint.matchAllOrNull()?.map { it.method } ?: return unsupported()
    val sites = mutableListOf<CommitSite>()
    for (method in methods) {
        val indices = method.findInstructionIndicesReversedOrThrow {
            val ref = getReference<MethodReference>()
            ref?.definingClass == NODE_TREE_PROCESSOR_CLASS &&
                    (ref.name == "jniSetElement" || ref.name == "jniSetElementAndDimensions")
        }
        for (index in indices) sites.add(method.commitSite(index) ?: return unsupported())
    }
    val routes = sites.groupBy { site -> site.native.parameterTypes.joinToString("") }
    if (routes.mapValues { it.value.size } != mapOf("J[BJZ" to 2, "J[BJZIIZ" to 1, "JJJJZ" to 2, "JJJJZIIZ" to 1)
        || sites.any { it.pointer != sites.first().pointer }) return unsupported()
    val processor = mutableClassDefBy(NODE_TREE_PROCESSOR_CLASS)
    processor.interfaces.add(PROCESSOR)
    routes.values.forEach { it.first().bridge(processor) }
    sites.forEach { it.install() }
}

private fun MutableClass.readField(kind: String, name: String, field: FieldReference, result: String) {
    interfaces.add("$CARD\$$kind;")
    addBridge(name, emptyList(), result, 2, "iget-object v0, p0, $field\nreturn-object v0")
}

private fun MutableClass.readMethod(kind: String, name: String, method: MethodReference) {
    interfaces.add("$CARD\$$kind;")
    addBridge(name, emptyList(), method.returnType, 2, """
        invoke-virtual { p0 }, $method
        move-result-object v0
        return-object v0
    """)
}

// Keep the server's renderer. The native card has a single touch surface and draws its own icons.
internal val nativeFeedCardPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch, versionCheckPatch)
    execute {
        if (!is_21_49_or_greater) return@execute
        // The cards converted to the Classic layout keep their video in the label, where the native card finds it.
        findMethodOrThrow(QUEUE_CLASS) { name == "drawsNativeCards" }.returnEarly(true)
        PaintUnitOwnerOnDrawFingerprint.matchAll().forEach {
            mutableClassDefBy(it.method.definingClass).readField(
                "Owner", "rvxUnits", it.instructionMatches.first().fieldReference, "Ljava/util/List;"
            )
        }
        SinglePaintUnitOwnerOnDrawFingerprint.matchAll().forEach {
            mutableClassDefBy(it.method.definingClass).readField(
                "Single", "rvxSingle", it.instructionMatches[1].fieldReference, "Ljava/lang/Object;"
            )
        }
        PaintUnitLayerGetPaintUnitsFingerprint.method.let {
            mutableClassDefBy(it.definingClass).readMethod("Owner", "rvxUnits", it)
        }
        mutableClassDefBy(PAINT_UNIT_CLASS).apply {
            val bounds = methods.single { it.returnType == "Landroid/graphics/Rect;" && it.parameters.isEmpty() }
            val draw = PaintUnitDrawFingerprint.method
            val owner = methods.single { it.returnType == PAINT_UNIT_OWNER_CLASS && it.parameters.isEmpty() }
            interfaces.add("$CARD\$Unit;")
            addBridge("rvxOwner", emptyList(), "Ljava/lang/Object;", 2, """
                invoke-interface { p0 }, $owner
                move-result-object v0
                return-object v0
            """, AccessFlags.PUBLIC.value)
            addBridge("rvxBounds", emptyList(), bounds.returnType, 2, """
                invoke-interface { p0 }, $bounds
                move-result-object v0
                return-object v0
            """, AccessFlags.PUBLIC.value)
            addBridge("rvxDraw", listOf(CANVAS), "V", 2, """
                invoke-interface { p0, p1 }, $draw
                return-void
            """, AccessFlags.PUBLIC.value)
        }
        TextPaintUnitGetTextFingerprint.method.let {
            mutableClassDefBy(it.definingClass).readMethod("Text", "rvxText", it)
        }
        ImagePaintUnitDrawFingerprint.matchAll().forEach {
            // A recycled paint unit can keep its owner and bounds while the thumbnail drawable changes.
            mutableClassDefBy(it.method.definingClass).readField(
                "Image", "rvxDrawable", it.instructionMatches.first().fieldReference,
                "Landroid/graphics/drawable/Drawable;"
            )
        }
        ParsedMessageEncodeFingerprint.method.let {
            mutableClassDefBy(it.definingClass).readMethod("Parsed", "rvxEncode", it)
        }
        hookNativeCommits()
        NodeTreeProcessorAttachFingerprint.method.addInstruction(
            0, "invoke-static/range { p0 .. p1 }, $CARD;->attach(Ljava/lang/Object;Landroid/view/View;)V"
        )
        PaintUnitOwnerLayoutFingerprint.matchAll().forEach {
            val method = it.method
            method.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                method.addInstruction(index, "invoke-static/range { p0 .. p0 }, $CARD;->layout($GROUP)V")
            }
        }
        PaintUnitOwnerTouchFingerprint.matchAll().forEach {
            require(it.method.implementation!!.registerCount >= 3)
            it.method.addInstructionsWithLabels(0, """
                invoke-static/range { p0 .. p1 }, $CARD;->touch(${GROUP}Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :native_card
                return v0
                :native_card
                nop
            """)
        }
    }
}
