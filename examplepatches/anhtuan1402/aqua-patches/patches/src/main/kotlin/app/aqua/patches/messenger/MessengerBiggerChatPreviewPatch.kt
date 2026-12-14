package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val INBOX_PREVIEW_DIALOG_CLASS =
    "Lcom/facebook/messaging/threadlist/threaditemmenu/preview/InboxThreadPreviewDialogFragment;"

private const val PREVIEW_TAP_TAG = "InboxThreadPreviewDialogFragment.preview_tap"
private const val STACK_INIT = "Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V"
private const val MATH_MIN = "Ljava/lang/Math;->min(II)I"
private const val SET_TAG = "Landroid/view/View;->setTag(Ljava/lang/Object;)V"
private const val VIEW_TYPE = "Landroid/view/View;"
private const val TAP_LAYER_CALL = "$MESSENGER_CHAT_PREVIEW->tapLayer(Landroid/view/View;)V"

private class ChatPreviewSizeSite(
    val stack: Int,
    val most: Int,
    val height: Int,
    val least: Int,
    val tapLayer: Int,
    val layer: Int,
)

private fun Instruction.asMethodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.asFieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.asStringLit() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.overwritesReg(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

private fun Instruction.invokedRegs(): List<Int>? = (this as? FiveRegisterInstruction)?.let { call ->
    listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount)
}

/**
 * Matches the preview stack's LinearLayout instantiation, its two int fields (cap `most` and chat
 * preferred `height`), then `Math.min(height, least)` stored into a third int field.
 */
private fun List<Instruction>.previewStackAt(at: Int): Triple<Int, Int, Int>? {
    val made = this[at]
    if (made.opcode != Opcode.NEW_INSTANCE) return null
    val stack = (made as OneRegisterInstruction).registerA
    val type = ((made as ReferenceInstruction).reference as TypeReference).type
    val init = getOrNull(at + 1) ?: return null
    if (init.opcode != Opcode.INVOKE_DIRECT ||
        init.asMethodRef()?.toString() != STACK_INIT ||
        init.invokedRegs()?.firstOrNull() != stack
    ) {
        return null
    }

    fun sized(i: Int): Pair<Int, String>? {
        val write = getOrNull(i) ?: return null
        val field = write.asFieldRef() ?: return null
        if (write.opcode != Opcode.IPUT ||
            (write as TwoRegisterInstruction).registerB != stack ||
            field.definingClass != type ||
            field.type != "I"
        ) {
            return null
        }
        return (write as OneRegisterInstruction).registerA to field.name
    }

    val (most, mostField) = sized(at + 2) ?: return null
    val (height, heightField) = sized(at + 3) ?: return null
    val min = getOrNull(at + 4) ?: return null
    val operands = min.invokedRegs() ?: return null
    if (min.opcode != Opcode.INVOKE_STATIC ||
        min.asMethodRef()?.toString() != MATH_MIN ||
        operands.count { it == height } != 1
    ) {
        return null
    }
    val least = operands.single { it != height }
    val result = getOrNull(at + 5) ?: return null
    if (result.opcode != Opcode.MOVE_RESULT) return null
    val (written, leastField) = sized(at + 6) ?: return null
    if (written != (result as OneRegisterInstruction).registerA ||
        setOf(mostField, heightField, leastField).size != 3
    ) {
        return null
    }
    if (setOf(most, height, least).size != 3 || listOf(most, height, least).any { it > 15 }) return null
    return Triple(most, height, least)
}

/**
 * Matches the `preview_tap` tag assignment (`View.setTag`) and the subsequent field store of that
 * tap-overlay view on `InboxThreadPreviewDialogFragment`.
 */
private fun List<Instruction>.tapLayerAt(at: Int): Pair<Int, Int>? {
    val tag = this[at]
    if ((tag.opcode != Opcode.CONST_STRING && tag.opcode != Opcode.CONST_STRING_JUMBO) ||
        tag.asStringLit() != PREVIEW_TAP_TAG
    ) {
        return null
    }
    val tagged = getOrNull(at + 1) ?: return null
    val operands = tagged.invokedRegs() ?: return null
    if (tagged.opcode != Opcode.INVOKE_VIRTUAL ||
        tagged.asMethodRef()?.toString() != SET_TAG ||
        operands.size != 2 ||
        operands[1] != (tag as OneRegisterInstruction).registerA
    ) {
        return null
    }
    val layer = operands[0]
    for (i in at + 2..minOf(at + 16, size - 1)) {
        val step = this[i]
        val field = step.asFieldRef()
        if (step.opcode == Opcode.IPUT_OBJECT &&
            (step as OneRegisterInstruction).registerA == layer &&
            field?.definingClass == INBOX_PREVIEW_DIALOG_CLASS &&
            field.type == VIEW_TYPE
        ) {
            return i to layer
        }
        if (step.overwritesReg(layer)) return null
    }
    return null
}

private fun Method.chatPreviewSizeSite(): ChatPreviewSizeSite? {
    val code = implementation?.instructions?.toList() ?: return null
    val stacks = code.indices.mapNotNull { at -> code.previewStackAt(at)?.let { at to it } }
    val layers = code.indices.mapNotNull { at -> code.tapLayerAt(at) }
    val (stack, sizes) = stacks.singleOrNull() ?: return null
    val (tapLayer, layer) = layers.singleOrNull() ?: return null
    val targets = jumpTargets()
    if (tapLayer <= stack || tapLayer + 1 >= code.size || stack in targets || tapLayer + 1 in targets) {
        return null
    }
    return ChatPreviewSizeSite(stack, sizes.first, sizes.second, sizes.third, tapLayer, layer)
}

internal object InboxPreviewOnCreateViewFingerprint : Fingerprint(
    definingClass = INBOX_PREVIEW_DIALOG_CLASS,
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
)

/**
 * Idempotently injects HushMessenger-style preview sizing (65% share of cap, never shrinks for a
 * long menu) and drag-to-scroll on the preview tap overlay into
 * `InboxThreadPreviewDialogFragment.onCreateView`.
 */
internal fun MutableMethod.injectChatPreviewSizeAndScroll() {
    val alreadyHooked = implementation?.instructions?.any {
        it.asMethodRef()?.toString() == TAP_LAYER_CALL
    } == true
    if (alreadyHooked) return

    val site = chatPreviewSizeSite()
        ?: throw PatchException(
            "Chat preview layout in $definingClass->$name no longer matches expected structure"
        )

    // Inject the later site (tapLayer) first so the earlier stack index stays valid.
    addInstructions(
        site.tapLayer + 1,
        "invoke-static/range {v${site.layer} .. v${site.layer}}, $TAP_LAYER_CALL",
    )
    addInstructions(
        site.stack,
        """
            invoke-static {v${site.height}, v${site.most}}, $MESSENGER_CHAT_PREVIEW->height(II)I
            move-result v${site.height}
            invoke-static {v${site.least}, v${site.height}}, $MESSENGER_CHAT_PREVIEW->least(II)I
            move-result v${site.least}
        """.trimIndent(),
    )
}

@Suppress("unused")
val messengerBiggerChatPreviewPatch = patch(
    name = "Bigger chat preview",
    description = "Gives the long-press chat preview 65% of the preview height without shrinking for long menus, and lets you scroll messages directly inside the preview. Supports live toggling in Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachBiggerPreview")

        check(InboxPreviewOnCreateViewFingerprint.matchAll(1..1).size == 1)
        InboxPreviewOnCreateViewFingerprint.method.injectChatPreviewSizeAndScroll()
    }
}
