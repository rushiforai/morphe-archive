package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.choiceFeatures
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.Constants.COMPATIBILITY_SAMSUNG_KEYBOARD
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings ids of the emoji history sizes; `controls/Choices.java` lists the same ones. */
internal const val EMOJI_HISTORY_PREFIX = "samsungkeyboard.emoji_history_"
internal val EMOJI_HISTORY_SIZES = listOf(80, 120, 200)

/** How many emojis the Recent tab keeps in stock. */
internal const val STOCK_EMOJI_HISTORY = 40

/** The SharedPreferences key the recent emoji list is saved under, kept in the store's class. */
internal const val RECENT_EMOJI_KEY = "LatestEmoticonList"

private const val CHOICES = "${SAMSUNG_CONTROLS_PACKAGE}Choices;"

/**
 * The recent emoji store's "used an emoji" method: it moves a known emoji to the front, or puts a new one first and
 * drops the 41st (`if (list.size() > 40) list.remove(40)`). Its class saves the list as "LatestEmoticonList".
 */
internal object RecentEmojiAddFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "indexOf"),
        methodCall(definingClass = "Ljava/util/List;", name = "size"),
        literal(STOCK_EMOJI_HISTORY.toLong()),
    ),
    custom = { _, classDef ->
        classDef.methods.any { m ->
            m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == RECENT_EMOJI_KEY
            } == true
        }
    },
)

/** A `(I)I` helper on [this] class that calls `Choices.emojiHistory(stock, extra)`. */
private fun MutableClass.addEmojiHistoryHelper(name: String, extra: Int): ImmutableMethodReference {
    val reference = ImmutableMethodReference(this.type, name, listOf("I"), "I")
    if (methods.any { it.name == name }) return reference
    val helper = ImmutableMethod(
        this.type, name, listOf(ImmutableMethodParameter("I", null, null)), "I",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(2),
    ).toMutable()
    helper.addInstructionsChecked(
        0,
        """
            const v0, $extra
            invoke-static {p0, v0}, $CHOICES->emojiHistory(II)I
            move-result v0
            return v0
        """,
    )
    methods.add(helper)
    return reference
}

@Suppress("unused")
val biggerEmojiHistoryPatch = bytecodePatch(
    name = "Bigger emoji history",
    description = "Keeps more emojis in the Recent tab.",
) {
    compatibleWith(COMPATIBILITY_SAMSUNG_KEYBOARD)
    dependsOn(samsungKeyboardControls.patch)

    val size = intOption(
        key = "emojiHistorySize",
        default = 120,
        values = mapOf("80" to 80, "120" to 120, "200" to 200),
        title = "Recent emojis",
        description = "How many emojis the Recent tab keeps (stock: 40).",
        required = true,
    ) { it != null && it > STOCK_EMOJI_HISTORY && it <= 1000 }

    execute {
        val what = "Bigger emoji history"
        val limit = size.value ?: throw PatchException("$what: no size")
        if (limit <= STOCK_EMOJI_HISTORY || limit > 1000) throw PatchException("$what: the size must be between 41 and 1000")
        // A size the Manager option chose outside the presets still gets its own switch.
        val extra = if (limit in EMOJI_HISTORY_SIZES) 0 else limit
        val sizes = (EMOJI_HISTORY_SIZES + extra).filter { it > 0 }.sorted()

        // The cap is one constant, used for both the size check and the index removed: it goes through
        // Choices.emojiHistory (stock 40 while no size is chosen in Patch settings) right after it is loaded.
        val method = RecentEmojiAddFingerprint.method
        val code = method.instructions.toList()
        val caps = code.indices.filter { index ->
            code[index].opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                (code[index] as NarrowLiteralInstruction).narrowLiteral == STOCK_EMOJI_HISTORY
        }
        if (caps.size != 1) throw PatchException("$what: expected one constant $STOCK_EMOJI_HISTORY in ${method.definingClass}->${method.name}, found ${caps.size}")
        val cap = caps.single()
        val register = (code[cap] as OneRegisterInstruction).registerA
        val helper = mutableClassDefBy(method.definingClass).addEmojiHistoryHelper("morpheHevalEmojiHistory", extra)
        method.filterThroughHevalHelper(cap + 1, register, helper)
        log.info("$what: ${method.definingClass}->${method.name} cap goes through Choices.emojiHistory (default $limit)")

        choiceFeatures(
            idPrefix = EMOJI_HISTORY_PREFIX, choice = "Recent emojis", category = SamsungKeyboardControlsCategory.TYPING,
            values = sizes, selected = limit, restartRequired = false, icon = "list",
            name = { "$it emojis" }, description = { "Keeps up to $it emojis in the Recent tab." },
        ).forEach(samsungKeyboardControls::register)
    }
}
