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
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.findMethodOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CARD = "$UTILS_PATH/NativeFeedCard"
private const val QUEUE_CLASS = "Lapp/morphe/extension/youtube/patches/queue/ThumbnailQueuePatch;"
private const val GROUP = "Landroid/view/ViewGroup;"
private const val CANVAS = "Landroid/graphics/Canvas;"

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
            mutableClassDefBy(it.method.definingClass).interfaces.add("$CARD\$Image;")
        }
        ParsedMessageEncodeFingerprint.method.let {
            mutableClassDefBy(it.definingClass).readMethod("Parsed", "rvxEncode", it)
        }
        val setters = NodeTreeProcessorSetMeasuredElementFingerprint.matchAll().map { it.method } +
                NodeTreeProcessorSetElementFingerprint.method
        setters.forEach {
            it.addInstruction(0, "invoke-static/range { p0 .. p1 }, $CARD;->setElement(Ljava/lang/Object;[B)V")
        }
        NodeTreeProcessorSetParsedElementFingerprint.matchAll().forEach {
            it.method.addInstruction(0, "invoke-static/range { p0 .. p1 }, " +
                    "$CARD;->setParsed(Ljava/lang/Object;Ljava/lang/Object;)V")
        }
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
