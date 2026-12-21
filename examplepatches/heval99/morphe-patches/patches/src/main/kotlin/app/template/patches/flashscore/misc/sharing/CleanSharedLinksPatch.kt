package app.template.patches.flashscore.misc.sharing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

internal const val FLASHSCORE_SHARE_LINKS = "Lapp/template/extension/flashscore/ShareLinks;"

private const val EXTRA_TEXT = "android.intent.extra.TEXT"

internal val CLEAN_SHARE_LINKS = HevalFeature(
    id = "flashscore.clean_share_links",
    name = "Clean shared links",
    description = "Removes tracking from shared article links.",
    category = FlashscoreControlsCategory.PRIVACY,
    icon = "shield",
)

/**
 * The news article share (one case of an R8-merged lambda's invoke in 26.12.1, zhf). The share text
 * is the article address ("https://<host>/r/?t=<n>&id=<articleId>&utm_source=...&utm_medium=share_news")
 * alone, or, for share-experiment variants "A"/"B", "<intro>\n<url>\n\n<line>\n" + an AppsFlyer
 * OneLink ("https://flashscore.onelink.me/<template>/<id>?deep_link_value=" + articleId +
 * "&deep_link_sub1=fsnews_article&af_sub1=" + variant), where <line> is a "get the Flashscore app"
 * resource string; the text goes into EXTRA_TEXT. It is the only method that builds a OneLink (the
 * template and campaign id are left out of the anchor, they are server-side names). Only the one
 * EXTRA_TEXT call is replaced; the lambda is never returned from early.
 */
internal object NewsShareFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        string("https://flashscore.onelink.me/", StringComparisonType.STARTS_WITH),
        string("deep_link_sub1=", StringComparisonType.CONTAINS),
        string(EXTRA_TEXT, StringComparisonType.EQUALS),
    ),
)

private val PUT_EXTRA_STRING = ImmutableMethodReference(
    "Landroid/content/Intent;",
    "putExtra",
    listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    "Landroid/content/Intent;",
)

private val EXTENSION_PUT_EXTRA = ImmutableMethodReference(
    FLASHSCORE_SHARE_LINKS,
    "putExtra",
    listOf("Landroid/content/Intent;", "Ljava/lang/String;", "Ljava/lang/String;"),
    "Landroid/content/Intent;",
)

private fun Instruction.isPutExtraString(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return ref.definingClass == PUT_EXTRA_STRING.definingClass && ref.name == PUT_EXTRA_STRING.name &&
        ref.returnType == PUT_EXTRA_STRING.returnType &&
        ref.parameterTypes.map(CharSequence::toString) == PUT_EXTRA_STRING.parameterTypes
}

private fun Instruction.isExtraTextString(): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        ((this as ReferenceInstruction).reference as StringReference).string == EXTRA_TEXT

/**
 * Index of each `putExtra(String, String)` whose key register was last written by
 * `const-string "android.intent.extra.TEXT"` (straight-line scan back to the last write).
 */
internal fun List<Instruction>.extraTextPutExtraCalls(): List<Int> = indices.filter { index ->
    val call = this[index]
    if (!call.isPutExtraString()) return@filter false
    val keyRegister = (call as FiveRegisterInstruction).registerD
    val lastWrite = (index - 1 downTo 0).firstOrNull { i ->
        val insn = this[i]
        insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == keyRegister
    } ?: return@filter false
    this[lastWrite].isExtraTextString()
}

// A Patch settings feature (registered on, Manager default off). The news share's EXTRA_TEXT
// putExtra(Intent, key, text) becomes the extension's static with the same registers (the receiver is
// the first argument); while the switch is on, the OneLink is removed with the line that introduces it
// and the utm_* parameters (only those) are dropped from the Flashscore article address; unexpected
// text is left alone. Off: the stock call.
@Suppress("unused")
val cleanSharedLinksPatch = flashscoreControls.featurePatch(CLEAN_SHARE_LINKS, default = false) {
    classDefBy(FLASHSCORE_SHARE_LINKS)

    // Validate before the first edit: exactly one EXTRA_TEXT putExtra in the share.
    val share = NewsShareFingerprint.method
    val implementation = share.implementation ?: throw PatchException("Clean shared links: the news share has no code")
    val calls = implementation.instructions.toList().extraTextPutExtraCalls()
    val index = calls.singleOrNull()
        ?: throw PatchException("Clean shared links: expected one EXTRA_TEXT putExtra in the news share, found ${calls.size}")

    val call = implementation.instructions[index] as FiveRegisterInstruction
    implementation.replaceInstruction(
        index,
        BuilderInstruction35c(
            Opcode.INVOKE_STATIC, call.registerCount,
            call.registerC, call.registerD, call.registerE, call.registerF, call.registerG,
            EXTENSION_PUT_EXTRA,
        ),
    )
}
