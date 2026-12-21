package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.Fingerprint
import app.southstar21.patches.instagram.shared.isOwnCode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Instagram's stock indigo, 0xff4a5df9, as an int and as the low half of a long. */
internal const val INDIGO_INT = -0xb5a207
internal const val INDIGO_LONG = 0xff4a5df9L

/**
 * Meta's blues in its design system's themes: 0xff0064e0 (primary buttons) and 0xff0082fb (its
 * dark mode partner, also selected checks).
 */
internal val META_BLUES = setOf(-0xff9b20, -0xff7d05)

private const val DSP_COLOR_DATA = "Lcom/facebook/dsp/core/ColorData;"

internal val NARROW_CONSTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)
internal val WIDE_CONSTS = setOf(Opcode.CONST_WIDE, Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE_HIGH16)

/** The static initializer of a Compose palette class. Instagram keeps these names. */
private fun palette(type: String) = Fingerprint(
    definingClass = type,
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

internal val BasePrismColorsInitFingerprint = palette("Lcom/instagram/compose/core/theme/BasePrismColors;")
internal val BasePrismColorsV2InitFingerprint = palette("Lcom/instagram/compose/core/theme/BasePrismColorsV2;")
internal val BaseColorsInitFingerprint = palette("Lcom/instagram/compose/core/theme/BaseColors;")

private fun Method.hasLiteral(ops: Set<Opcode>, test: (Any) -> Boolean): Boolean = implementation?.instructions?.any { it.opcode in ops && test(it) } == true

/**
 * The method that builds a button's style and picks the stock indigo as an int for one of its
 * variants (the Follow button of the DM suggestions). The class is obfuscated, the literal is not,
 * so the patch looks for it by value and only uses it when exactly one method matches.
 */
internal fun isIndigoStyle(method: Method): Boolean = !isOwnCode(method.definingClass) &&
    method.hasLiteral(NARROW_CONSTS) { (it as? NarrowLiteralInstruction)?.narrowLiteral == INDIGO_INT }

/**
 * A Compose function that builds a Color from the stock indigo as a long literal (the text link
 * in the DM inbox). The palette initializers hold the same literal and are left to their own
 * fingerprints.
 */
internal fun isIndigoLink(method: Method): Boolean = !isOwnCode(method.definingClass) && method.name != "<clinit>" &&
    method.hasLiteral(WIDE_CONSTS) { (it as? WideLiteralInstruction)?.wideLiteral == INDIGO_LONG }

/**
 * A design system theme's color lookup: returns a ColorData (a light and a dark value) for a
 * token, and holds Meta's blues for some of them.
 */
internal fun isDspMetaBlue(method: Method): Boolean = !isOwnCode(method.definingClass) &&
    method.returnType == DSP_COLOR_DATA &&
    method.hasLiteral(NARROW_CONSTS) { (it as? NarrowLiteralInstruction)?.narrowLiteral in META_BLUES }

internal const val IG_IMAGE_VIEW = "Lcom/instagram/common/ui/widget/imageview/IgImageView;"

/**
 * Instagram's image view's own setImageBitmap, where its older loading path puts a decoded bitmap.
 * 459 folded the private setter in front of it (setBitmapInternal) into a static helper.
 */
internal val IgImageViewSetBitmapFingerprint = Fingerprint(
    definingClass = IG_IMAGE_VIEW,
    name = "setImageBitmap",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Bitmap;"),
)

/**
 * The image pipeline listener's onFinalImageSet for Instagram's image views: the final picture is
 * on the view. Feed pictures load this way, the bitmap never reaches setImageBitmap.
 */
internal val VitoFinalImageSetFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("IgVitoHelper.onFinalImageSet"),
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Landroid/graphics/drawable/Drawable;" },
)

/** Instagram's own lookup of the bitmap an image view shows, from a plain drawable or the image pipeline's. */
internal val IgImageViewBitmapFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf(IG_IMAGE_VIEW),
    custom = { method, classDef ->
        classDef.type != IG_IMAGE_VIEW && method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.definingClass == "Landroid/graphics/drawable/BitmapDrawable;" && ref.name == "getBitmap"
            } == true
        } == true
    },
)

internal const val REBOUND_VIEW_PAGER = "Lcom/instagram/common/ui/widget/reboundviewpager/ReboundViewPager;"

/**
 * The carousel's scroll state setter: the one method that takes the type getScrollState returns
 * (dragging, settling or idle) and a boolean.
 */
internal val ReboundViewPagerScrollStateFingerprint = Fingerprint(
    definingClass = REBOUND_VIEW_PAGER,
    returnType = "V",
    custom = { method, classDef ->
        val state = classDef.methods.firstOrNull { it.name == "getScrollState" && it.parameterTypes.isEmpty() }?.returnType
        state != null && method.parameterTypes.map { it.toString() } == listOf(state, "Z")
    },
)
