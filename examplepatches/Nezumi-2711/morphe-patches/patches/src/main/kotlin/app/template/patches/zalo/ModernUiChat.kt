package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Modern UI, chat screen, phases 1 (bubbles), 2 (runs: avatar, sender name, reply card, stickers), 3 (time, status, date
// separator) and 4 (header, composer, background). Obfuscated names are pinned to Zalo 26.12.01:
// h04 = message, sy3 = row grouping state, hj4 = ChatRow delegate (Y0() = chat mode, 1 = normal).
private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
internal const val CHAT_ROW_HAS_CAPTION = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowHasCaption;"
internal const val MESSAGE = "Lh04;"
internal const val GROUPING = "Lsy3;"
internal const val DELEGATE = "Lhj4;"
internal const val CANVAS = "Landroid/graphics/Canvas;"
internal const val TEXT_PAINT = "Landroid/text/TextPaint;"
internal const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
internal const val CONTEXT = "Landroid/content/Context;"

/** Smali that leaves the chat mode (`getDelegate().Y0()`) in [register]; `p0` is the row. */
internal fun chatMode(register: String) = """
    invoke-virtual {p0}, $CHAT_ROW->getDelegate()$DELEGATE
    move-result-object $register
    invoke-interface {$register}, $DELEGATE->Y0()I
    move-result $register
""".trimIndent()

internal fun List<MutableMethod>.one(name: String, parameters: List<String>, returns: String): MutableMethod =
    single { it.name == name && it.parameterTypes == parameters && it.returnType == returns }

/**
 * Hooks of the chat screen's bubbles: shape and colours (`ChatRow.R`), sent text colour (the text
 * layout in `ChatRowHasCaption.y2`), and ChatRow's size getters. Every hook is a prologue branch that
 * falls through to Zalo's code when the extension answers "stock" (-1 / false), so a failure or the
 * pref being off leaves the original rendering.
 */
internal fun hookModernChat(patchId: String) {
    val row = mutableClassDefBy(CHAT_ROW).methods.toList()
    val edited = mutableListOf<MutableMethod>()

    // Phases 1 and 2: bubbles and runs.
    edited += hookBubbles(row)

    // Phase 3: time and status.
    edited += hookFooter(row)
    edited += hookMarkers(row)
    edited += hookBubbleTap()

    // Phase 4: header, composer, background, span colours, group call card.
    edited += hookChatScreen()

    registerHooks(patchId, *edited.distinct().toTypedArray())
}

/** Runs [body] smali ahead of the method's first instruction, with `:stock` pointing at the original code. */
internal fun MutableMethod.prologue(body: String) {
    val original = getInstruction(0)
    addInstructionsWithLabels(0, body.trimIndent(), ExternalLabel("stock", original))
}

internal fun MutableMethod.instructionList() = implementation!!.instructions.toList()

internal fun fieldOf(instruction: Any): FieldReference? =
    ((instruction as? ReferenceInstruction)?.reference as? FieldReference)

internal fun methodOf(instruction: Any): MethodReference? =
    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
