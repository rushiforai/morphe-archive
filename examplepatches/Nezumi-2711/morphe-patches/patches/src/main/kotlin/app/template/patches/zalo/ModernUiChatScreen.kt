package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val VIEW = "Landroid/view/View;"
private const val STRING = "Ljava/lang/String;"

// ==================== phase 4: header, composer, background ====================

/** Phase 4 hooks, then the span colours and the group call card. */
internal fun hookChatScreen(): List<MutableMethod> {
    val edited = mutableListOf<MutableMethod>()

    edited += hookChatHeader()
    edited += addExtraListSpace()
    edited += hookComposer()
    edited += hookFloatingComposer()
    edited += hookChatBackground()

    // Group call card: accent "Join" button on a neutral card.
    edited += hookGroupCallCard()
    return edited
}

private const val CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val CHAT_FRAME_LAYOUT = "Lcom/zing/zalo/ui/chat/ChatFrameLayout;"
private const val CHAT_INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
private const val ACTION_BAR_VIEW = "Lcom/zing/zalo/ui/zviews/ZaloViewNewActionBar;"
private const val ZDS_ACTION_BAR_TYPE = "Lcom/zing/zalo/zdesign/component/header/ZdsActionBar;"
private const val ZALO_VIEW = "Ltfw;"
private const val CONVERSATION = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
private const val CHAT_STATE = "Lpo4;"
private const val PRESENTER = "Lrd4;"
private const val SYSTEM_UI = "Llcq;"
private const val SYSTEM_UI_COMPANION = "Lgcq;"

/**
 * `ChatView.Ub()` styles the header: the post-feed path and the grey path return early, the normal path (a chat
 * theme gradient when `z3 && A3 != null`, else the accent `stencil_bg_action_bar`) ends in `iget-object p0, p0,
 * H1; invoke-virtual {p0}, rd4.ja()V; return-void`. The extension's header is applied right before that
 * `iget` (after Zalo's styling and every `Custom accent color` insert, which sit earlier), with `this` still in
 * p0. That `iget` is the target of a `goto` (the "no subtitle view" branch), so it is replaced by the first
 * instruction of the hook (a branch keeps pointing at the replaced instruction) and re-added behind the hook.
 *
 * Scratch registers v0..v4: after that `iget`, the method only calls `ja()` on its result and returns, so none of
 * them is read afterwards, and every one is written here before it is read. The status bar request is Zalo's own
 * `lcq.f(true)` (what the post-feed path asks for: dark icons), through the same `x` view, only when the
 * extension says a Light modern header is shown. `f` only takes effect while the chat is resumed and is undone by
 * the next system-UI recompute (`ocq.c` merges every screen's `mcq` state), so the chat's own state also gets
 * `mcq.g = TRUE` (light status bar) through `lcq.m(Boolean)`; it leaves with the chat's state when the chat closes.
 */
private fun hookChatHeader(): MutableMethod {
    val method = mutableClassDefBy(CHAT_VIEW).methods.toList().one("Ub", emptyList(), "V")
    val code = method.instructionList()
    check(code.any { methodOf(it)?.let { call -> call.definingClass == SYSTEM_UI && call.name == "f" } == true } &&
        code.any { (it as? WideLiteralInstruction)?.wideLiteral == -0x8d8279L } &&
        code.any { methodOf(it)?.let { call -> call.definingClass == PRESENTER && call.name == "ja" } == true }) {
        "ChatView.Ub: unexpected body"
    }
    val finish = code.withIndex().filter { (_, instruction) ->
        methodOf(instruction)?.let { it.definingClass == PRESENTER && it.name == "ja" } == true
    }
    check(finish.size == 2) { "ChatView.Ub: expected two ja() calls, found ${finish.size}" }
    val last = finish.last().index
    check(code[last + 1].opcode == Opcode.RETURN_VOID) { "ChatView.Ub: ja() is not followed by return-void" }
    val read = code[last - 1]
    val readField = fieldOf(read)
    check(read.opcode == Opcode.IGET_OBJECT && readField?.definingClass == CHAT_VIEW && readField.name == "H1" &&
        (read as TwoRegisterInstruction).let {
            it.registerA == it.registerB && (code[last] as FiveRegisterInstruction).registerC == it.registerA
        }) { "ChatView.Ub: the presenter is not read right before ja()" }
    val original = read as TwoRegisterInstruction
    check(original.registerA == method.implementation!!.registerCount - 1) { "ChatView.Ub: this is not in p0 at the end" }
    check(method.implementation!!.registerCount == 10) { "ChatView.Ub: unexpected register count" }

    val index = last - 1
    method.replaceInstruction(index, "iget-object v0, p0, $ACTION_BAR_VIEW->p1:$ZDS_ACTION_BAR_TYPE")
    method.addInstructionsWithLabels(index + 1, """
        iget-boolean v1, p0, $CHAT_VIEW->z3:Z
        iget-object v2, p0, $CHAT_VIEW->A3:$CHAT_STATE
        iget-object v3, p0, $CHAT_VIEW->H1:$PRESENTER
        iget-object v3, v3, $PRESENTER->U1:Ldy3;
        const/4 v4, 0x0
        if-eqz v3, :noid
        iget-object v3, v3, Ldy3;->i:$CONVERSATION
        iget-object v4, v3, $CONVERSATION->b:$STRING
        :noid
        invoke-static {v0, v1, v2, v4, p0}, $MODERN_CHAT_HEADER->apply(${VIEW}ZLjava/lang/Object;${STRING}Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :done
        iget-object v0, p0, $ZALO_VIEW->x:$VIEW
        if-eqz v0, :done
        invoke-static {v0}, $SYSTEM_UI_COMPANION->a($VIEW)$SYSTEM_UI
        move-result-object v0
        const/4 v1, 0x1
        invoke-virtual {v0, v1}, $SYSTEM_UI->f(Z)V
        sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-virtual {v0, v1}, $SYSTEM_UI->m(Ljava/lang/Boolean;)V
        :done
        iget-object p0, p0, $CHAT_VIEW->H1:$PRESENTER
    """.trimIndent())
    return method
}

/**
 * `LinearLayoutManager.R0(State, int[])` is `calculateExtraLayoutSpace`. The chat list's `LinearLayoutManagerFixed`
 * gets an override that adds the floating header's height at the start, so messages behind the header stay laid out.
 * The base method overwrites p0 and p1, so it is not hooked itself.
 */
private fun addExtraListSpace(): MutableMethod {
    val base = "Landroidx/recyclerview/widget/LinearLayoutManager;"
    val original = mutableClassDefBy(base).methods.toList().one("R0", listOf("Lofl;", "[I"), "V")
    check(!AccessFlags.FINAL.isSet(original.accessFlags)) { "LinearLayoutManager.R0 is final" }
    val classDef = mutableClassDefBy("Lcom/zing/zalo/ui/widget/layoutmanager/LinearLayoutManagerFixed;")
    check(classDef.superclass == base && classDef.methods.none { it.name == "R0" }) { "LinearLayoutManagerFixed: unexpected class" }
    val method = ImmutableMethod(
        classDef.type, original.name, original.parameters, "V", AccessFlags.PUBLIC.value, null, null,
        MutableMethodImplementation(3),
    ).toMutable()
    method.addInstructions(0, """
        invoke-super {p0, p1, p2}, $base->R0(Lofl;[I)V
        invoke-static {p0, p2}, $MODERN_CHAT_HEADER->extraSpace(Ljava/lang/Object;[I)V
        return-void
    """.trimIndent())
    classDef.methods.add(method)
    return method
}

/**
 * `ChatInputBar.<init>(Context, String, n84, gb4, vo7)`: the message field gets its pill after the last statement
 * of the constructor. Rich text formatting hooks this constructor too (its first instruction, register count and an
 * index before the first `setMotionEventSplittingEnabled` are asserted), so this goes before the single
 * `return-void` only and adds no register. `p0` is v16 of 22: it is only written at entry (its copy is v0), so it is
 * `this` at the end. It is copied into v0 and the view after the top separator (field `w`) read into v1: stock code
 * ends in `return-void`, so no register is read after the hook and both are written first.
 */
private fun hookComposer(): MutableMethod {
    val constructor = mutableClassDefBy(CHAT_INPUT_BAR).methods.toList().single {
        it.name == "<init>" && it.parameterTypes.size == 5 && it.parameterTypes[0] == CONTEXT && it.parameterTypes[1] == STRING
    }
    val code = constructor.instructionList()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    check(returns.size == 1) { "ChatInputBar.<init>: expected one return-void, found ${returns.size}" }
    val registers = constructor.implementation!!.registerCount
    val thisRegister = registers - 6 // p0, then five parameters (none wide)
    check(registers == 22) { "ChatInputBar.<init>: unexpected register count $registers" }
    val overwritten = code.drop(1).any {
        val name = it.opcode.name
        it is OneRegisterInstruction && it.registerA == thisRegister &&
            (name.startsWith("MOVE") || name.startsWith("CONST") || name.startsWith("NEW_") || name.startsWith("IGET") ||
                name.startsWith("SGET") || name.startsWith("CHECK_CAST"))
    }
    check(!overwritten) { "ChatInputBar.<init>: p0 is overwritten" }
    check(code.mapNotNull { fieldOf(it) }.any { it.definingClass == CHAT_INPUT_BAR && it.name == "w" && it.type == VIEW }) {
        "ChatInputBar.<init>: field w not found"
    }
    constructor.addInstructions(returns.single(), """
        move-object/from16 v0, p0
        iget-object v1, v0, $CHAT_INPUT_BAR->w:$VIEW
        invoke-static {v0, v1}, $MODERN_COMPOSER->style(Landroid/view/ViewGroup;$VIEW)V
    """.trimIndent())
    return constructor
}

/**
 * The floating composer arranges the bar before every measure. `ChatInputBar.Q` is the input mode in 26.12.01
 * (0 buttons, 1 Send, 2 close, 3 dictation). v0 and v1 are the locals of the method [inputBarOnMeasure] adds.
 */
private fun hookFloatingComposer(): MutableMethod {
    check(mutableClassDefBy(CHAT_INPUT_BAR).fields.any { it.name == "Q" && it.type == "I" }) { "ChatInputBar.Q not found" }
    val method = inputBarOnMeasure()
    // Last before super, after the other patches' calls: it sums the widths of the buttons they show.
    val beforeSuper = method.instructionList().indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
    check(beforeSuper >= 0) { "ChatInputBar.onMeasure does not call super" }
    method.addInstructions(beforeSuper, """
        iget v0, p0, $CHAT_INPUT_BAR->Q:I
        invoke-static {p0, v0}, $FLOATING_COMPOSER->beforeMeasure(Landroid/view/ViewGroup;I)V
    """.trimIndent())
    return method
}

/**
 * Light chat background (Q30): `ChatFrameLayout` draws `s1`, set to `ColorDrawable(CSCPrimaryBackground)` in the
 * constructor and replaced by `setImageBackground(Drawable)` (the default colour, or a wallpaper/theme bitmap, or
 * a transition). Both places pass the drawable through the extension, which swaps only the stock plain colour in
 * Light. Constructor: `p0` is overwritten near its end, so the hook goes right after the store of `s1` (the one
 * `iput-object` of that field), where `this` is still in its register and the colour drawable's register is dead
 * (the next instructions only read `this`, then overwrite every other register before reading it). Setter: `p1`
 * is reassigned at index 0 (nothing before it).
 */
private fun hookChatBackground(): List<MutableMethod> {
    val frame = mutableClassDefBy(CHAT_FRAME_LAYOUT).methods.toList()
    val setter = frame.one("setImageBackground", listOf(DRAWABLE), "V")
    check(setter.implementation!!.registerCount == 3) { "ChatFrameLayout.setImageBackground: unexpected register count" }
    setter.addInstructions(0, """
        invoke-static {p0, p1}, $MODERN_COMPOSER->background($VIEW$DRAWABLE)$DRAWABLE
        move-result-object p1
    """.trimIndent())

    val constructor = frame.single { it.name == "<init>" && it.parameterTypes == listOf(CONTEXT) }
    val code = constructor.instructionList()
    val stores = code.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT_OBJECT && fieldOf(instruction)?.let {
            it.definingClass == CHAT_FRAME_LAYOUT && it.name == "s1" && it.type == DRAWABLE
        } == true
    }
    check(stores.size == 1) { "ChatFrameLayout.<init>: expected one store of s1, found ${stores.size}" }
    val store = stores.single()
    val store2 = store.value as TwoRegisterInstruction
    val drawableRegister = store2.registerA
    val thisRegister = store2.registerB
    check(drawableRegister < 16 && thisRegister < 16) { "ChatFrameLayout.<init>: s1 store registers are too high" }
    // After the store: setWillNotDraw(this, v0), then `new-instance`/static reads overwrite the other registers.
    val next = code[store.index + 1]
    check(methodOf(next)?.name == "setWillNotDraw") { "ChatFrameLayout.<init>: unexpected code after the s1 store" }
    constructor.addInstructions(store.index + 1, """
        invoke-static {v$thisRegister, v$drawableRegister}, $MODERN_COMPOSER->background($VIEW$DRAWABLE)$DRAWABLE
        move-result-object v$drawableRegister
        iput-object v$drawableRegister, v$thisRegister, $CHAT_FRAME_LAYOUT->s1:$DRAWABLE
    """.trimIndent())
    return listOf(setter, constructor)
}

/**
 * `ChatRowGroupCall.W(Canvas)` draws the card's icon, text, the shared gradient "Join" button (`C7`) and its label
 * (`x7`). The extension recolours the button and label first; the hook only reads `p0`, so it needs no register.
 */
private fun hookGroupCallCard(): MutableMethod {
    val type = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowGroupCall;"
    val classDef = mutableClassDefBy(type)
    check(classDef.fields.any { it.name == "C7" && it.type == "Landroid/graphics/drawable/Drawable;" } &&
        classDef.fields.any { it.name == "x7" }) { "ChatRowGroupCall: button fields not found" }
    val method = classDef.methods.toList().one("W", listOf(CANVAS), "V")
    method.addInstructions(0, "invoke-static {p0}, $MODERN_CHAT->groupCall($VIEW)V")
    return method
}
