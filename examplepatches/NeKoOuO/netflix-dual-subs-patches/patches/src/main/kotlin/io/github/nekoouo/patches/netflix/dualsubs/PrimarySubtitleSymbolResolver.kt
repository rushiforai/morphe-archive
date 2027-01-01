/*
 * [INPUT]: Netflix DEX 欄位與繪製指令
 * [OUTPUT]: Canvas 繪製入口、Cue 複製與字幕畫筆符號
 * [POS]: DualSubsPatch 的繪製前驗證
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.patches.netflix.dualsubs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal class PrimarySubtitleSymbolResolver(private val context: BytecodePatchContext) {
    private fun owner(desc: String?) = desc?.let { context.classDefByOrNull(it) }
        ?: throw PatchException("Missing subtitle type $desc")

    private fun ClassDef.field(desc: String, name: String? = null) =
        instanceFields.singleOrNull { it.type == desc && (name == null || it.name == name) }
            ?: throw PatchException("Missing or ambiguous $type.$name:$desc")

    private fun ClassDef.method(name: String, signature: String) =
        methods.singleOrNull { it.name == name && it.descriptorSignature() == signature }
            ?: throw PatchException("Missing $type.$name$signature")

    private val canvas = owner("Lo/kGf;")
    val draw = canvas.method("dispatchDraw", "(Landroid/graphics/Canvas;)V")

    fun resolve(): Map<String, String> {
        val output = owner(canvas.superclass)
        val list = output.field("Ljava/util/List;")
        val size = output.field("F", "a")
        val style = output.field("Lo/bMi;")
        val cue = owner("Lo/bBq;")
        val bitmap = cue.field("Landroid/graphics/Bitmap;")
        val vertical = cue.field("I", "F")
        val copy = cue.method("a", "()Lo/bBq\$c;")
        val builder = owner(copy.returnType)
        val width = builder.field("F", "d")
        val preview = owner("Lo/kGJ;")
        preview.method("setFractionalTextSize", "(F)V")
        val painter = owner(owner("Lo/kGu;").superclass)
        val caption = owner(style.type)
        caption.method("<init>", "(IIIIILandroid/graphics/Typeface;)V")
        val cueWidth = cue.field("F", "u")
        val copiesWidth = copy.instructionsOrThrow().zipWithNext().any { (read, write) ->
            read.opcode == Opcode.IGET && write.opcode == Opcode.IPUT &&
                (read as ReferenceInstruction).reference == cueWidth && (write as ReferenceInstruction).reference == width
        }
        if (!copiesWidth || output.superclass != "Landroid/view/View;" || preview.superclass != "Lo/kGB;" ||
            !draw.readsFieldName(list.name) || !draw.readsFieldName(size.name) ||
            !draw.readsField(cue.type, bitmap.name) || !draw.readsFieldName(vertical.name) ||
            !draw.callsMethod { it.name == "getPaddingRight" && it.descriptorSignature() == "()I" }
        ) throw PatchException("Unexpected Netflix CanvasSubtitleOutput or Cue builder")

        return mapOf(
            "primaryCues" to list.name,
            "primarySize" to size.name,
            "primaryStyle" to style.name,
            "styleTypeface" to owner(style.type).field("Landroid/graphics/Typeface;").name,
            "cueText" to cue.field("Ljava/lang/CharSequence;").name,
            "cueBitmap" to bitmap.name,
            "cueVertical" to vertical.name,
            "cueBuilder" to copy.name,
            "builderText" to builder.field("Ljava/lang/CharSequence;").name,
            "builderWidth" to width.name,
            "builderBuild" to builder.method("e", "()Lo/bBq;").name,
            "previewClass" to descriptorToJavaName(preview.type),
            "primaryPainters" to output.field("Ljava/util/ArrayList;", "b").name,
            "painterTop" to painter.field("I", "i").name,
            "painterLayout" to painter.field("Landroid/text/StaticLayout;", "K").name,
            "painterInset" to painter.field("F", "l").name,
            "edgeType" to caption.field("I", "d").name,
            "edgeColor" to caption.field("I", "b").name,
            "captionBackground" to caption.field("I", "a").name,
            "captionWindow" to caption.field("I", "i").name,
            "foregroundColor" to caption.field("I", "c").name,
        )
    }
}
