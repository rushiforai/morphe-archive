package app.morphe.patches.nicovideo.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BITMAP_CACHE_CLASS =
    "Lapp/morphe/extension/nicovideo/CommentBitmapCache;"

/**
 * Self-contained anchor fingerprint for Niconico's central comment line draw
 * helper (`he0.c(Canvas, String, float, float, Paint, Paint): float` in 9.22.1).
 *
 * Kept separate from [CommentTextDrawFingerprint] so this patch remains fully
 * independent of `CommentOutlinePatch` while staying composable with it.
 */
private object CommentBitmapCacheDrawFingerprint : Fingerprint(
    isStatic = true,
    returnType = "F",
    parameters = listOf(
        "Landroid/graphics/Canvas;",
        "Ljava/lang/String;",
        "F",
        "F",
        "Landroid/graphics/Paint;",
        "Landroid/graphics/Paint;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/emoji2/text/EmojiCompat;",
            name = "isConfigured",
        ),
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "obtain",
        ),
        methodCall(
            definingClass = "Landroid/graphics/Canvas;",
            name = "drawText",
        ),
        methodCall(
            definingClass = "Landroid/graphics/Paint;",
            name = "measureText",
        ),
    ),
)

/**
 * Optimize comment rendering
 *
 * Wraps the central comment line draw helper (`he0.c`) with a 192-entry
 * `StaticLayout` LRU cache + off-screen clip culling:
 * - On the first visible frame of a comment line, the original method body
 *   runs directly on the target `Canvas` while capturing each drawn
 *   `StaticLayout` (blur + fill, plus the stroke layout when
 *   `Add outline to comments` is enabled).
 * - On every subsequent frame while the comment scrolls across the screen,
 *   the cached `StaticLayout`s are replayed directly onto the target `Canvas`
 *   at the subpixel `float` `(x, y)` coordinates without rebuilding
 *   `StaticLayout`s, running `EmojiCompat.process()`, allocating `TextPaint`s,
 *   creating offscreen bitmaps, or attaching child `RenderNode`s.
 */
@Suppress("unused")
val commentBitmapCachePatch = patch(
    name = "Optimize comment rendering",
    description = "[EXPERIMENTAL FEATURE] To cache comment layouts, optimizes comment rendering.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)
    extendWith("extensions/extension.mpe")

    execute {
        val method = CommentBitmapCacheDrawFingerprint.method
        val impl = method.implementation!!
        val instructions = impl.instructions

        val paramRegs = 6 // static method with 6 single-word parameters (p0..p5)
        if (impl.registerCount - paramRegs < 1) {
            throw PatchException(
                "expected at least 1 local register in comment draw method, found ${impl.registerCount - paramRegs}",
            )
        }

        // Collect all hook points before mutating so indices remain exact.
        // We sort all insertions from highest index to lowest index.
        data class Insertion(val index: Int, val smali: String)
        val insertions = mutableListOf<Insertion>()

        // 1. Capture every Layout.draw(Canvas) call in draw order (2 without
        //    outline, 3 with Add outline to comments).
        var layoutDrawCount = 0
        for (idx in instructions.indices) {
            val instr = instructions[idx]
            val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != "Landroid/text/Layout;" ||
                ref.name != "draw" ||
                ref.parameterTypes != listOf("Landroid/graphics/Canvas;")
            ) {
                continue
            }
            val layoutReg = when (instr) {
                is FiveRegisterInstruction -> instr.registerC
                is RegisterRangeInstruction -> instr.startRegister
                else -> throw PatchException("unexpected Layout.draw instruction format at $idx")
            }
            layoutDrawCount++
            insertions += Insertion(
                idx + 1,
                "invoke-static/range { v$layoutReg .. v$layoutReg }, $BITMAP_CACHE_CLASS->recordLayout(Landroid/text/Layout;)V",
            )
        }
        if (layoutDrawCount < 2) {
            throw PatchException("expected at least 2 Layout.draw calls in comment draw method, found $layoutDrawCount")
        }

        // 2. Finalize capture before every original `return vX`.
        var returnCount = 0
        for (idx in instructions.indices) {
            val instr = instructions[idx]
            if (instr.opcode != Opcode.RETURN) continue
            val retReg = (instr as OneRegisterInstruction).registerA
            returnCount++
            insertions += Insertion(
                idx,
                """
                    invoke-static/range { v$retReg .. v$retReg }, $BITMAP_CACHE_CLASS->finishCapture(F)F
                    move-result v$retReg
                """,
            )
        }
        if (returnCount == 0) {
            throw PatchException("no return instructions found in comment draw method")
        }

        // Apply all body insertions from highest index to lowest index.
        for (ins in insertions.sortedByDescending { it.index }) {
            method.addInstructions(ins.index, ins.smali)
        }

        // 3. Insert cache-lookup / off-screen-cull prelude at index 0.
        //    Leaves p0..p5 untouched and uses only v0 (dead at entry).
        method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p5 }, $BITMAP_CACHE_CLASS->tryDrawCached(Landroid/graphics/Canvas;Ljava/lang/String;FFLandroid/graphics/Paint;Landroid/graphics/Paint;)Z
                move-result v0
                if-eqz v0, :cache_miss
                sget v0, $BITMAP_CACHE_CLASS->sLastAdvance:F
                return v0
                :cache_miss
            """,
        )
    }
}
