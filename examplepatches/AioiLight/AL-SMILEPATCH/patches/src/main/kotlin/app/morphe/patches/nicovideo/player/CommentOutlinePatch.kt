package app.morphe.patches.nicovideo.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The single method that draws every comment line of the comment canvas.
 *
 * Rendering model (verified in the DEX of 9.20.0 (485) and 9.21.0 (486),
 * classes5.dex in both): comments are NOT drawn as Compose Text. A custom
 * renderer draws each laid-out comment line through one static helper,
 *     drawLine(Canvas, String, float x, float y, Paint fill, Paint back): float
 * The fill paint carries the comment's own color, typeface and text size
 * (set by the caller per comment). The back paint is drawn first and has a
 * BlurMaskFilter(OUTER, 2.0) — that blurred halo is the only "shadow" the
 * comments have; its color is chosen by the caller for contrast (black,
 * or white when the comment color itself is black).
 *
 * The helper has two paths with the same two-pass structure:
 * - plain path: Canvas.drawText with the back paint, then with the fill paint;
 * - EmojiCompat path (the common one once the emoji font has loaded; the
 *   app initialises EmojiCompat in Application.onCreate): two StaticLayouts
 *   built from copies of the two paints, drawn back-then-fill after a
 *   canvas translate.
 *
 * Fingerprint design: no obfuscated names anywhere. The parameter list is
 * made only of framework types (Canvas/String/float/Paint), the return
 * type is F and the method is static — that signature ALONE matches
 * exactly one method in all dexes of both 9.20.0 and 9.21.0 (verified by
 * scanning ~282k methods per version). The ordered framework/EmojiCompat
 * call filters below are kept as margin for future versions.
 */
object CommentTextDrawFingerprint : Fingerprint(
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
 * Add outline to comments.
 *
 * Inserts a black stroke pass UNDER the existing passes of the comment
 * draw helper (before the blurred back pass, so the order on screen is:
 * stroke, blurred halo, fill):
 *
 * - Plain path: one extra Canvas.drawText with a short-lived Paint copied
 *   from the fill paint (so typeface, text size and per-comment alpha are
 *   inherited), recolored black with the paint alpha scaled by the
 *   "Outline opacity (%)" patch option p (default 50): the inserted code
 *   computes alpha = (fillAlpha * p + 50) / 100 with integer arithmetic
 *   (the +50 rounds to nearest), so at the default a fully opaque comment
 *   gets exactly alpha 128, p = 100 keeps the fill alpha unchanged and
 *   p = 0 makes the outline invisible; the stroke color itself stays
 *   opaque black so the alpha is applied exactly once), style
 *   STROKE with round stroke joins, stroke width = textSize/8.
 *   The stroke is centred on the glyph outline, so the visible outline
 *   grows the glyph by textSize/16 on each side — proportional at any
 *   comment size setting.
 * - EmojiCompat path: a third StaticLayout built from a stroke copy of
 *   the fill layout's paint (same option-scaled-alpha black / STROKE /
 *   round-join / textSize-scaled settings), drawn at the same translated
 *   position before the two original layouts.
 *
 * All registers and insertion points are re-derived from the matched
 * method's own instructions (drawText / obtain / build / save / translate
 * references and their register operands); the scratch registers used
 * (v0-v2 on the plain path, v1-v4 on the emoji path) are asserted to be
 * disjoint from every live register at the insertion points — they are
 * dead there in both verified versions. The patch throws instead of
 * guessing if the method's shape differs.
 *
 * Scope note: this helper draws ALL comments of the comment canvas, so
 * fixed (top/bottom) comments get the outline too — they cannot be
 * separated at this single central draw site.
 */
@Suppress("unused")
val commentOutlinePatch = patch(
    name = "Add outline to comments",
    description = "Adds a black outline with comments. The outline opacity can be adjusted with the \"Outline opacity (%)\" option.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    val outlineOpacityOption = intOption(
        key = "outlineOpacity",
        default = 50,
        title = "Outline opacity (%)",
        description = "Opacity of the comment outline. 0 makes the outline invisible, 100 makes it fully opaque.",
        required = false,
    ) {
        it != null && it in 0..100
    }

    execute {
        val opacityPercent = outlineOpacityOption.value ?: 50
        if (opacityPercent !in 0..100) {
            throw PatchException(
                "Outline opacity must be between 0 and 100 percent, but was $opacityPercent",
            )
        }
        val method = CommentTextDrawFingerprint.method
        val instructions = method.implementation!!.instructions

        fun methodRefAt(i: Int): MethodReference? =
            (instructions[i] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? MethodReference

        fun indicesOf(className: String, name: String): List<Int> =
            instructions.indices.filter { i ->
                val ref = methodRefAt(i)
                ref?.definingClass == className && ref.name == name
            }

        // ---- plain path anchors: the two Canvas.drawText calls ----
        val drawTextIdx = indicesOf("Landroid/graphics/Canvas;", "drawText")
        if (drawTextIdx.size != 2) {
            throw PatchException("expected exactly 2 Canvas.drawText calls in comment draw method, found ${drawTextIdx.size}")
        }
        val blurDraw = instructions[drawTextIdx[0]] as FiveRegisterInstruction
        val fillDraw = instructions[drawTextIdx[1]] as FiveRegisterInstruction
        val canvasR = fillDraw.registerC
        val textR = fillDraw.registerD
        val xR = fillDraw.registerE
        val yR = fillDraw.registerF
        val fillR = fillDraw.registerG
        val blurR = blurDraw.registerG
        if (listOf(blurDraw.registerC, blurDraw.registerD, blurDraw.registerE, blurDraw.registerF) !=
            listOf(canvasR, textR, xR, yR) || fillR == blurR
        ) {
            throw PatchException("drawText register layout differs from the verified comment draw method")
        }
        val plainLive = setOf(canvasR, textR, xR, yR, fillR, blurR)
        if (plainLive.any { it in 0..2 }) {
            throw PatchException("scratch registers v0-v2 are not free on the plain draw path")
        }

        // ---- emoji path anchors: Builder.obtain/build, Canvas.save/translate, Layout.draw ----
        val obtainIdx = indicesOf("Landroid/text/StaticLayout\$Builder;", "obtain")
        val buildIdx = indicesOf("Landroid/text/StaticLayout\$Builder;", "build")
        if (obtainIdx.size != 2 || buildIdx.size != 2) {
            throw PatchException("expected exactly 2 StaticLayout builds in comment draw method")
        }
        val fillObtain = instructions[obtainIdx[1]] as FiveRegisterInstruction
        val emojiTextR = fillObtain.registerC
        val startR = fillObtain.registerD
        fun moveResultRegAfter(i: Int): Int {
            val next = instructions[i + 1]
            if (next !is OneRegisterInstruction) throw PatchException("expected move-result after build at $i")
            return next.registerA
        }
        val blurLayoutR = moveResultRegAfter(buildIdx[0])
        val fillLayoutR = moveResultRegAfter(buildIdx[1])
        val saveIdx = indicesOf("Landroid/graphics/Canvas;", "save")
            .firstOrNull { it > buildIdx[1] }
            ?: throw PatchException("Canvas.save not found after StaticLayout builds")
        val saveInstr = instructions[saveIdx] as FiveRegisterInstruction
        if (saveInstr.registerC != canvasR) {
            throw PatchException("Canvas.save register differs from drawText canvas register")
        }
        val translateIdx = indicesOf("Landroid/graphics/Canvas;", "translate")
            .firstOrNull { it > saveIdx }
            ?: throw PatchException("Canvas.translate not found after Canvas.save")
        val translateInstr = instructions[translateIdx] as FiveRegisterInstruction
        val layoutDrawIdx = indicesOf("Landroid/text/Layout;", "draw")
            .firstOrNull { it > translateIdx }
            ?: throw PatchException("Layout.draw not found after Canvas.translate")
        val emojiLive = setOf(
            canvasR, emojiTextR, startR, blurLayoutR, fillLayoutR,
            translateInstr.registerD, translateInstr.registerE,
        )
        if (emojiLive.any { it in 1..4 }) {
            throw PatchException("scratch registers v1-v4 are not free on the emoji draw path")
        }

        // ---- insertions, highest index first so original indices stay valid ----

        // (1) plain path: stroke pass before the blurred back drawText.
        method.addInstructions(
            drawTextIdx[0],
            """
                new-instance v0, Landroid/graphics/Paint;
                invoke-direct {v0, v$fillR}, Landroid/graphics/Paint;-><init>(Landroid/graphics/Paint;)V
                invoke-virtual {v$fillR}, Landroid/graphics/Paint;->getAlpha()I
                move-result v1
                mul-int/lit8 v1, v1, $opacityPercent
                add-int/lit8 v1, v1, 0x32
                div-int/lit8 v1, v1, 0x64
                const v2, -0x1000000
                invoke-virtual {v0, v2}, Landroid/graphics/Paint;->setColor(I)V
                invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setAlpha(I)V
                sget-object v1, Landroid/graphics/Paint${'$'}Style;->STROKE:Landroid/graphics/Paint${'$'}Style;
                invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint${'$'}Style;)V
                sget-object v1, Landroid/graphics/Paint${'$'}Join;->ROUND:Landroid/graphics/Paint${'$'}Join;
                invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint${'$'}Join;)V
                invoke-virtual {v0}, Landroid/graphics/Paint;->getTextSize()F
                move-result v1
                const/high16 v2, 0x3e000000
                mul-float v1, v1, v2
                invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V
                invoke-virtual {v$canvasR, v$textR, v$xR, v$yR, v0}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String; F F Landroid/graphics/Paint;)V
            """,
        )

        // (2) emoji path: draw the stroke layout before the two original layouts.
        method.addInstructions(
            layoutDrawIdx,
            """
                invoke-virtual {v4, v$canvasR}, Landroid/text/Layout;->draw(Landroid/graphics/Canvas;)V
            """,
        )

        // (3) emoji path: build the stroke layout (into v4) just before Canvas.save.
        method.addInstructions(
            saveIdx,
            """
                invoke-virtual {v$fillLayoutR}, Landroid/text/Layout;->getPaint()Landroid/text/TextPaint;
                move-result-object v3
                invoke-virtual {v3}, Landroid/graphics/Paint;->getAlpha()I
                move-result v2
                mul-int/lit8 v2, v2, $opacityPercent
                add-int/lit8 v2, v2, 0x32
                div-int/lit8 v2, v2, 0x64
                new-instance v1, Landroid/text/TextPaint;
                invoke-direct {v1, v3}, Landroid/text/TextPaint;-><init>(Landroid/graphics/Paint;)V
                sget-object v3, Landroid/graphics/Paint${'$'}Style;->STROKE:Landroid/graphics/Paint${'$'}Style;
                invoke-virtual {v1, v3}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint${'$'}Style;)V
                sget-object v3, Landroid/graphics/Paint${'$'}Join;->ROUND:Landroid/graphics/Paint${'$'}Join;
                invoke-virtual {v1, v3}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint${'$'}Join;)V
                const v3, -0x1000000
                invoke-virtual {v1, v3}, Landroid/graphics/Paint;->setColor(I)V
                invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setAlpha(I)V
                invoke-virtual {v1}, Landroid/graphics/Paint;->getTextSize()F
                move-result v3
                const/high16 v4, 0x3e000000
                mul-float v3, v3, v4
                invoke-virtual {v1, v3}, Landroid/graphics/Paint;->setStrokeWidth(F)V
                invoke-interface {v$emojiTextR}, Ljava/lang/CharSequence;->length()I
                move-result v2
                const v3, 0x7fffffff
                invoke-static {v$emojiTextR, v$startR, v2, v1, v3}, Landroid/text/StaticLayout${'$'}Builder;->obtain(Ljava/lang/CharSequence; I I Landroid/text/TextPaint; I)Landroid/text/StaticLayout${'$'}Builder;
                move-result-object v4
                sget-object v2, Landroid/text/Layout${'$'}Alignment;->ALIGN_NORMAL:Landroid/text/Layout${'$'}Alignment;
                invoke-virtual {v4, v2}, Landroid/text/StaticLayout${'$'}Builder;->setAlignment(Landroid/text/Layout${'$'}Alignment;)Landroid/text/StaticLayout${'$'}Builder;
                move-result-object v4
                invoke-virtual {v4}, Landroid/text/StaticLayout${'$'}Builder;->build()Landroid/text/StaticLayout;
                move-result-object v4
            """,
        )
    }
}
