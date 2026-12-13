package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * #207: Select all chats. Messenger's Select chats puts the chat list in a picking mode, where a tap on a chat adds its
 * thread key to the inbox's selection and the top bar swaps its buttons for Delete, Archive and Hide. This control adds
 * a Select all button to that bar. Three hooks:
 *
 * - The selection broadcast, which Messenger runs each time the list is drawn while you pick, hands the extension the
 *   selection state and the chats loaded in the list.
 * - The top bar's button list gets one more button, built the way the bar builds its own Archive button, while you pick.
 * - The top bar's tap handler hands the extension a tap on that button. The extension adds every loaded chat's thread
 *   key to the selection and asks Messenger to redraw, the same two steps a tap on one chat takes. With every chat
 *   picked already, it clears the selection instead.
 */
internal const val SELECT_ALL_CHATS = "select_all_chats"
/** The inbox's selection broadcast, where the extension learns the selection and the chats in the list. */
internal const val SELECT_ALL_STATE = "select_all_state"
/** The inbox top bar's button list, where the Select all button goes while you pick chats. */
internal const val SELECT_ALL_BAR = "select_all_bar"
/** The inbox top bar's tap handler, which hands the extension a tap on the button. */
internal const val SELECT_ALL_CLICK = "select_all_click"
internal const val SELECT_ALL = "Lapp/hushmessenger/extension/SelectAllChats;"
internal const val SELECT_ALL_SEEN = "$SELECT_ALL->seen(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V"
internal const val SELECT_ALL_LABEL = "$SELECT_ALL->label(Ljava/lang/Object;)Ljava/lang/String;"
internal const val SELECT_ALL_ICON = "$SELECT_ALL->icon(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val SELECT_ALL_TAPPED = "$SELECT_ALL->tapped(Ljava/lang/String;)Z"
/** SelectAllChats.BUTTON_ID, the button's id in the bar, which its tap comes back with. */
internal const val SELECT_ALL_BUTTON_ID = "HushSelectAllButton"
/** Messenger's own icons for the button, named in its icon enum's initializer: an empty circle until every chat is picked. */
internal const val SELECT_ALL_ICON_SOME = "CHECKMARK_CIRCLE_OUTLINE"
internal const val SELECT_ALL_ICON_ALL = "CHECKMARK_CIRCLE"
/** What the bar is handed while you pick: how many chats are picked and which bulk actions they allow. */
internal const val SELECT_ALL_CONFIG = "Lcom/facebook/messaging/threadlist/multiselect/broadcast/MultiSelectBroadcastReceiver\$BulkActionsConfig;"
private const val SELECT_ALL_BROADCAST = "INBOX_MULTI_SELECT_THREAD_SELECTED"
private const val SELECT_ALL_EXTRA = "multi_select_bulk_actions_config"
/** Messenger's own Archive button in the same bar, whose recipe the Select all button copies. */
private const val SELECT_ALL_ARCHIVE = "BulkArchiveThreadsButton"
private const val SELECT_ALL_SET = "Lcom/google/common/collect/ImmutableSet;"
/** The picked chats as 590's state field holds them, before the copy. */
private const val SELECT_ALL_PICKED = "Ljava/util/Collection;"
private const val SELECT_ALL_COLLECTION = "Ljava/util/AbstractCollection;"
private const val SELECT_ALL_CONTEXT = "Landroid/content/Context;"
private const val SELECT_ALL_STRING = "Ljava/lang/String;"
private const val SELECT_ALL_OBJECT = "Ljava/lang/Object;"
private const val SELECT_ALL_ARRAY_LIST = "Ljava/util/ArrayList;"
private const val SELECT_ALL_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
private val SELECT_ALL_TAP = listOf("Landroid/view/View;", SELECT_ALL_STRING, SELECT_ALL_STRING, "I")
private val SELECT_ALL_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * Where the selection hook goes in the broadcast. [at] is the stock `const/4` that writes [scratch] right after the
 * picked set is read, two steps before v0 is written, so the hook may use both. [owner] and [threads] are p0 and the
 * chat list, neither written before [at]. [state] is the selection state field read off p0, [mode] the picking flag
 * read off that state, and [key] the static call the broadcast takes a chat's thread key from.
 */
internal data class SelectAllStateSite(
    val at: Int, val scratch: Int, val owner: Int, val threads: Int, val state: String, val stateType: String, val mode: String, val key: String,
)

/**
 * Where the button goes in the bar's list: [at] is the list's one return, outside every try block and with nothing
 * jumping onto it, so only [list] is read after it. The rest is the Archive button's recipe: the bar's [context] and
 * [session] fields, the bar's [factory] for an empty button [model], its [labelSetter], [iconSetter] (taking an
 * [iconType]) and the [adder] that names the button and puts it in the list. [scratch] holds five locals below p0.
 */
internal data class SelectAllBarSite(
    val at: Int, val list: Int, val owner: Int, val scratch: List<Int>, val context: String, val session: String, val factory: String,
    val labelSetter: String, val iconSetter: String, val adder: String, val model: String, val iconType: String,
)

/** The three hooks and what they need from the rest of the build, resolved at discovery. */
internal class SelectAllRecipe(
    val state: Method,
    val bar: Method,
    val click: Method,
    val stateSite: SelectAllStateSite,
    val barSite: SelectAllBarSite,
    /** The bar's field holding what it's handed while you pick. */
    val config: String,
    /** The button's label field, the one its label setter writes. */
    val label: String,
    /** The icon enum's two constants for the button. */
    val iconSome: String,
    val iconAll: String,
    /** What the extension reads by name: the selection, its redraw call, the picking flag and a chat's thread key field. */
    val names: String,
)

internal var selectAllRecipe: SelectAllRecipe? = null

private fun Instruction.selectAllRef() = (this as? ReferenceInstruction)?.reference
private fun Instruction.selectAllString() = (selectAllRef() as? StringReference)?.string
private fun Instruction.selectAllField() = selectAllRef() as? FieldReference
private fun Instruction.selectAllCall() = selectAllRef() as? MethodReference
private fun Instruction.selectAllArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun Instruction.selectAllWrites(register: Int) = opcode.setsRegister() && this is OneRegisterInstruction &&
    (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))
private fun FieldReference.selectAllId() = "$definingClass->$name:$type"
private fun MethodReference.selectAllParams() = parameterTypes.map { it.toString() }
private fun MethodReference.selectAllId() = "$definingClass->$name(${selectAllParams().joinToString("")})$returnType"
private fun Method.selectAllCode(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Method.selectAllInstance() = !AccessFlags.STATIC.isSet(accessFlags)

/** Whether the instruction at [index] sits inside a try block, where a throw would land in a handler. */
private fun Method.selectAllInTry(index: Int): Boolean {
    val address = selectAllCode().take(index).sumOf { it.codeUnits }
    return implementation!!.tryBlocks.any { address >= it.startCodeAddress && address < it.startCodeAddress + it.codeUnitCount }
}

/**
 * The inbox's selection broadcast as 589 wrote it, an instance void method handed the chat list:
 *
 *     iget-object vS, p0, Broadcast->state:State
 *     iget-boolean v0, vS, State->picking:Z
 *     ...
 *     invoke-virtual {vS}, State->picked()ImmutableSet
 *     move-result-object vP
 *     const/4 vA, 0x1                        (the site)
 *     invoke-virtual {vP}, ...->isEmpty()Z
 *     move-result v0
 *
 * 590 reads the state's picked field itself, copies it with a static ImmutableSet call and null-checks the copy before
 * the site:
 *
 *     iget-object vX, vS, State->picked:Collection
 *     invoke-static {vX}, ImmutableSet->copyOf(Collection)ImmutableSet
 *     move-result-object vP
 *     invoke-static {vP}, ...->checkNotNull(Object)V
 *     const/4 vA, 0x1                        (the site)
 *
 * It loads the broadcast's action and its extra's name, and takes each chat's thread key through one static call.
 */
internal fun Method.selectAllStateSite(): SelectAllStateSite? {
    if (!selectAllInstance() || returnType != "V" || implementation == null) return null
    if (parameterTypes.map { it.toString() } != listOf(IMMUTABLE_LIST)) return null
    val code = selectAllCode()
    val strings = code.mapNotNull { it.selectAllString() }
    if (SELECT_ALL_BROADCAST !in strings || SELECT_ALL_EXTRA !in strings) return null
    val owner = parameterRegister(0)
    val threads = parameterRegister(1)
    // v0 is the hook's own, and the call takes four-bit registers.
    if (owner == 0 || owner > 15 || threads > 15) return null
    val reads = code.indices.filter { i ->
        val field = code[i].selectAllField()
        val flag = code.getOrNull(i + 1)
        code[i].opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == definingClass && field.type.startsWith("L") &&
            (code[i] as TwoRegisterInstruction).registerB == owner && flag?.opcode == Opcode.IGET_BOOLEAN &&
            (flag as TwoRegisterInstruction).registerB == (code[i] as TwoRegisterInstruction).registerA &&
            flag.selectAllField()?.definingClass == field.type
    }
    val read = reads.singleOrNull() ?: return null
    val state = code[read].selectAllField()!!
    val mode = code[read + 1].selectAllField()!!
    val picked = code.indices.filter { i ->
        val call = code[i].selectAllCall() ?: return@filter false
        (code[i].opcode == Opcode.INVOKE_VIRTUAL && call.definingClass == state.type && call.parameterTypes.isEmpty() &&
            call.returnType == SELECT_ALL_SET) ||
            (code[i].opcode == Opcode.INVOKE_STATIC && call.definingClass == SELECT_ALL_SET && call.returnType == SELECT_ALL_SET &&
                call.selectAllParams() == listOf(SELECT_ALL_PICKED) && code.getOrNull(i - 1)?.let { read ->
                    read.opcode == Opcode.IGET_OBJECT && read.selectAllField()?.definingClass == state.type
                } == true)
    }.singleOrNull() ?: return null
    if (picked + 4 > code.lastIndex || code[picked + 1].opcode != Opcode.MOVE_RESULT_OBJECT) return null
    val set = (code[picked + 1] as OneRegisterInstruction).registerA
    // 590's null check of its copy comes before the site.
    val checked = code[picked + 2].let { check ->
        check.opcode == Opcode.INVOKE_STATIC && check.selectAllArgs() == listOf(set) && check.selectAllCall()?.returnType == "V"
    }
    val at = picked + if (checked) 3 else 2
    if (at + 2 > code.lastIndex) return null
    if (code[at].opcode != Opcode.CONST_4) return null
    val scratch = (code[at] as OneRegisterInstruction).registerA
    if (scratch == 0 || scratch > 15 || scratch == owner || scratch == threads || scratch == set) return null
    // v0 is written two steps on, with nothing between that reads it or branches.
    val next = code[at + 1]
    if (next.opcode != Opcode.INVOKE_VIRTUAL && next.opcode != Opcode.INVOKE_INTERFACE) return null
    if (0 in next.selectAllArgs() || code[at + 2].opcode != Opcode.MOVE_RESULT || (code[at + 2] as OneRegisterInstruction).registerA != 0) return null
    if (at in jumpTargets()) return null
    if ((0 until at).any { code[it].selectAllWrites(owner) || code[it].selectAllWrites(threads) }) return null
    val key = code.mapNotNull { insn ->
        insn.selectAllCall()?.takeIf { insn.opcode == Opcode.INVOKE_STATIC && it.selectAllParams() == listOf(THREAD_SUMMARY) && it.returnType == THREAD_KEY_TYPE }
    }.map { it.selectAllId() }.distinct().singleOrNull() ?: return null
    return SelectAllStateSite(at, scratch, owner, threads, state.selectAllId(), state.type, mode.name, key)
}

/**
 * The bar's button list as every 588 build writes it, an instance method answering a List, which it makes as one
 * ArrayList and hands back once, after its last try block. The Archive button is made like this:
 *
 *     iget-object vC, p0, Bar->context:Context
 *     iget-object vS, p0, Bar->session:FbUserSession
 *     invoke-static {vC, vS}, Bar->factory(Object, Object)Button
 *     move-result-object vB
 *     const vR, <label id>
 *     invoke-static {vC, vB, vR}, Button->label(Context, Button, I)V
 *     sget-object vI, Icon->archive:Icon
 *     invoke-static {vC, vS, vI, vB}, Button->icon(Context, FbUserSession, Icon, Button)V
 *     const-string vN, "BulkArchiveThreadsButton"
 *     invoke-static {vB, vN, vL}, Button->add(Button, String, AbstractCollection)V
 */
internal fun Method.selectAllBarSite(): SelectAllBarSite? {
    if (!selectAllInstance() || returnType != "Ljava/util/List;" || parameterTypes.isNotEmpty() || implementation == null) return null
    val code = selectAllCode()
    val owner = parameterRegister(0)
    if (owner > 15) return null
    val at = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.singleOrNull() ?: return null
    val list = (code[at] as OneRegisterInstruction).registerA
    val made = code.filter { it.opcode == Opcode.NEW_INSTANCE && (it.selectAllRef() as? TypeReference)?.type == SELECT_ALL_ARRAY_LIST }
    if (made.size != 1 || (made[0] as OneRegisterInstruction).registerA != list) return null
    if (at in jumpTargets() || selectAllInTry(at)) return null
    val k = code.indices.filter { code[it].opcode == Opcode.CONST_STRING && code[it].selectAllString() == SELECT_ALL_ARCHIVE }.singleOrNull() ?: return null
    if (k < 8 || k + 1 > code.lastIndex) return null
    val name = (code[k] as OneRegisterInstruction).registerA
    val adder = code[k + 1].selectAllCall()
    if (code[k + 1].opcode != Opcode.INVOKE_STATIC || adder == null || adder.returnType != "V") return null
    val adderParams = adder.selectAllParams()
    if (adderParams.size != 3 || adderParams[1] != SELECT_ALL_STRING || adderParams[2] != SELECT_ALL_COLLECTION) return null
    val model = adderParams[0]
    val adderArgs = code[k + 1].selectAllArgs()
    if (adderArgs.size != 3 || adderArgs[1] != name || adderArgs[2] != list) return null
    val button = adderArgs[0]
    val icon = code[k - 1].selectAllCall()
    if (code[k - 1].opcode != Opcode.INVOKE_STATIC || icon == null || icon.returnType != "V") return null
    val iconParams = icon.selectAllParams()
    if (iconParams.size != 4 || iconParams[0] != SELECT_ALL_CONTEXT || iconParams[1] != FB_USER_SESSION || iconParams[3] != model) return null
    val iconType = iconParams[2]
    val iconArgs = code[k - 1].selectAllArgs()
    if (iconArgs.size != 4 || iconArgs[3] != button) return null
    val context = iconArgs[0]
    val session = iconArgs[1]
    val iconRead = code[k - 2]
    if (iconRead.opcode != Opcode.SGET_OBJECT || iconRead.selectAllField()?.type != iconType || (iconRead as OneRegisterInstruction).registerA != iconArgs[2]) return null
    val label = code[k - 3].selectAllCall()
    if (code[k - 3].opcode != Opcode.INVOKE_STATIC || label == null || label.selectAllParams() != listOf(SELECT_ALL_CONTEXT, model, "I") || label.returnType != "V") return null
    val labelArgs = code[k - 3].selectAllArgs()
    if (labelArgs.size != 3 || labelArgs[0] != context || labelArgs[1] != button) return null
    val id = code[k - 4]
    if (id !is NarrowLiteralInstruction || (id as OneRegisterInstruction).registerA != labelArgs[2]) return null
    if (code[k - 5].opcode != Opcode.MOVE_RESULT_OBJECT || (code[k - 5] as OneRegisterInstruction).registerA != button) return null
    val factory = code[k - 6].selectAllCall()
    if (code[k - 6].opcode != Opcode.INVOKE_STATIC || factory == null || factory.definingClass != definingClass || factory.returnType != model ||
        code[k - 6].selectAllArgs() != listOf(context, session)) return null
    val sessionRead = code[k - 7]
    val sessionField = sessionRead.selectAllField()
    if (sessionRead.opcode != Opcode.IGET_OBJECT || sessionField == null || sessionField.definingClass != definingClass || sessionField.type != FB_USER_SESSION ||
        (sessionRead as TwoRegisterInstruction).registerA != session || sessionRead.registerB != owner) return null
    val contextRead = code[k - 8]
    val contextField = contextRead.selectAllField()
    if (contextRead.opcode != Opcode.IGET_OBJECT || contextField == null || contextField.definingClass != definingClass || contextField.type != SELECT_ALL_CONTEXT ||
        (contextRead as TwoRegisterInstruction).registerA != context || contextRead.registerB != owner) return null
    // Five locals below p0 besides the list: the label, the context, the session, the button and the second icon.
    val scratch = (0 until owner).filter { it != list }.take(5)
    if (scratch.size < 5) return null
    return SelectAllBarSite(at, list, owner, scratch, contextField.selectAllId(), sessionField.selectAllId(), factory.selectAllId(),
        label.selectAllId(), icon.selectAllId(), adder.selectAllId(), model, iconType)
}

/**
 * The bar's tap handler: an instance void (View, String, String, int) that tells its buttons apart by the first
 * string, which it copies out and compares with each button's id, the Archive button's among them. Its first
 * instruction is no jump target, and it has a local below p0 for the hook.
 */
internal fun Method.selectAllClickSite(): Int? {
    if (!selectAllInstance() || returnType != "V" || implementation == null) return null
    if (parameterTypes.map { it.toString() } != SELECT_ALL_TAP) return null
    val code = selectAllCode()
    val id = parameterRegister(2)
    if (parameterRegister(0) < 1 || 0 in jumpTargets()) return null
    if (code.none { it.selectAllString() == SELECT_ALL_ARCHIVE }) return null
    if (code.none { it.opcode == Opcode.INVOKE_VIRTUAL && it.selectAllCall()?.selectAllId() == SELECT_ALL_EQUALS }) return null
    if (code.none { it.opcode in SELECT_ALL_MOVES && (it as TwoRegisterInstruction).registerB == id }) return null
    return id
}

/**
 * The selection state's add, an instance void (ThreadKey):
 *
 *     iget-object vC, p0, State->picked:Picked
 *     invoke-virtual {vC, p1}, Picked->add(Object)Z
 *     invoke-static {p0}, State->redraw(State)V
 *
 * The names of the picked field and of the redraw call, or null unless exactly one method of the state does that.
 */
private fun ClassDef.selectAllPick(): Pair<String, String>? = methods.filter { method ->
    method.selectAllInstance() && method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(THREAD_KEY_TYPE) &&
        method.implementation != null
}.mapNotNull { method ->
    val code = method.selectAllCode()
    val self = method.parameterRegister(0)
    val key = method.parameterRegister(1)
    code.indices.firstNotNullOfOrNull { i ->
        val read = code[i].selectAllField()
        val add = code.getOrNull(i + 1)?.selectAllCall()
        val redraw = code.getOrNull(i + 2)?.selectAllCall()
        val held = (code[i] as? TwoRegisterInstruction)?.registerA
        when {
            code[i].opcode != Opcode.IGET_OBJECT || read == null || read.definingClass != type || (code[i] as TwoRegisterInstruction).registerB != self -> null
            code[i + 1].opcode != Opcode.INVOKE_VIRTUAL || add == null || add.name != "add" || add.definingClass != read.type ||
                add.selectAllParams() != listOf(SELECT_ALL_OBJECT) || add.returnType != "Z" || code[i + 1].selectAllArgs() != listOf(held, key) -> null
            code.getOrNull(i + 2)?.opcode != Opcode.INVOKE_STATIC || redraw == null || redraw.definingClass != type ||
                redraw.selectAllParams() != listOf(type) || redraw.returnType != "V" || code[i + 2].selectAllArgs() != listOf(self) -> null
            else -> read.name to redraw.name
        }
    }
}.distinct().singleOrNull()

/** The ThreadSummary field the key call reads: its first instruction, an `iget-object` of a ThreadKey off its parameter. */
private fun selectAllKeyField(byType: Map<String, ClassDef>, call: String): String? {
    val method = byType[call.substringBefore("->")]?.methods?.firstOrNull { it.hookId() == call } ?: return null
    if (method.selectAllInstance()) return null
    val first = method.selectAllCode().firstOrNull() ?: return null
    val field = first.selectAllField() ?: return null
    if (first.opcode != Opcode.IGET_OBJECT || field.definingClass != THREAD_SUMMARY || field.type != THREAD_KEY_TYPE ||
        (first as TwoRegisterInstruction).registerB != method.parameterRegister(0)) return null
    return field.name
}

/** The String field of the button the label setter writes, off its second parameter. */
private fun selectAllLabelField(byType: Map<String, ClassDef>, site: SelectAllBarSite): String? {
    val method = byType[site.labelSetter.substringBefore("->")]?.methods?.firstOrNull { it.hookId() == site.labelSetter } ?: return null
    if (method.selectAllInstance()) return null
    val button = method.parameterRegister(1)
    return method.selectAllCode().mapNotNull { insn ->
        insn.selectAllField()?.takeIf {
            insn.opcode == Opcode.IPUT_OBJECT && it.definingClass == site.model && it.type == SELECT_ALL_STRING && (insn as TwoRegisterInstruction).registerB == button
        }?.selectAllId()
    }.distinct().singleOrNull()
}

/** The three hooks with everything they need, or null when any part of the build reads differently. */
internal fun resolveSelectAllRecipe(classes: Iterable<ClassDef>): SelectAllRecipe? {
    val all = classes.toList()
    val (state, stateSite) = all.flatMap { it.methods }.mapNotNull { m -> m.selectAllStateSite()?.let { m to it } }.singleOrNull() ?: return null
    val byType = all.associateBy { it.type }
    val (picked, redraw) = byType[stateSite.stateType]?.selectAllPick() ?: return null
    val keyField = selectAllKeyField(byType, stateSite.key) ?: return null
    val bars = all.filter { cls -> cls.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == SELECT_ALL_CONFIG } == 1 }
    val (bar, barSite) = bars.flatMap { cls -> cls.methods.mapNotNull { m -> m.selectAllBarSite()?.let { m to it } } }.singleOrNull() ?: return null
    val toolbar = byType.getValue(bar.definingClass)
    val click = toolbar.methods.filter { it.selectAllClickSite() != null }.singleOrNull() ?: return null
    val config = toolbar.fields.single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == SELECT_ALL_CONFIG }
    val label = selectAllLabelField(byType, barSite) ?: return null
    val icons = byType[barSite.iconType]?.enumConstantFields() ?: return null
    val some = icons[SELECT_ALL_ICON_SOME] ?: return null
    val every = icons[SELECT_ALL_ICON_ALL] ?: return null
    return SelectAllRecipe(state, bar, click, stateSite, barSite, "${config.definingClass}->${config.name}:${config.type}", label,
        "${barSite.iconType}->$some:${barSite.iconType}", "${barSite.iconType}->$every:${barSite.iconType}", "$picked,$redraw,${stateSite.mode},$keyField")
}

/** The broadcast, the bar's list and its tap handler on the stock builds. scripts/compat/Chats.java's selectAllChats mirrors it. */
internal fun findSelectAllChats(classes: Iterable<ClassDef>): Triple<List<Method>, List<Method>, List<Method>> {
    selectAllRecipe = resolveSelectAllRecipe(classes)
    return selectAllRecipe?.let { Triple(listOf(it.state), listOf(it.bar), listOf(it.click)) } ?: Triple(emptyList(), emptyList(), emptyList())
}

private fun selectAllRequire(condition: Boolean, detail: String) {
    if (!condition) throw PatchException("Messenger controls: the chat list's Select chats changed ($detail)")
}

private fun Method.selectAllCalls(call: String) = selectAllCode().count { it.opcode == Opcode.INVOKE_STATIC && it.selectAllCall()?.selectAllId() == call }

/** Checks the broadcast's stock shape against the recipe, or finds the hook this control put in. */
internal fun MutableMethod.validateSelectAllState(): SelectAllRecipe {
    val recipe = selectAllRecipe
    selectAllRequire(recipe != null && recipe.state.hookId() == hookId(), "no selection recipe for ${hookId()}")
    if (selectAllCalls(SELECT_ALL_SEEN) == 0) selectAllRequire(selectAllStateSite() == recipe!!.stateSite, "selection broadcast")
    return recipe!!
}

internal fun MutableMethod.validateSelectAllBar(): SelectAllRecipe {
    val recipe = selectAllRecipe
    selectAllRequire(recipe != null && recipe.bar.hookId() == hookId(), "no button recipe for ${hookId()}")
    // The message log button goes in right before the same return, so the return may sit a few lines further down.
    val stock = recipe!!.barSite
    if (selectAllCalls(SELECT_ALL_LABEL) == 0) selectAllRequire(selectAllBarSite()?.copy(at = stock.at) == stock, "button list")
    return recipe
}

internal fun MutableMethod.validateSelectAllClick(): SelectAllRecipe {
    val recipe = selectAllRecipe
    selectAllRequire(recipe != null && recipe.click.hookId() == hookId(), "no tap recipe for ${hookId()}")
    if (selectAllCalls(SELECT_ALL_TAPPED) == 0) selectAllRequire(selectAllClickSite() != null, "tap handler")
    return recipe!!
}

/**
 * Hands the extension the selection state, the chat list and the names it reads them by, each time the list is drawn
 * while you pick. A second pass finds the call and leaves it alone.
 */
internal fun MutableMethod.injectSelectAllState() {
    val recipe = validateSelectAllState()
    if (selectAllCalls(SELECT_ALL_SEEN) > 0) return
    val site = recipe.stateSite
    addInstructions(site.at, """
        iget-object v0, v${site.owner}, ${site.state}
        const-string v${site.scratch}, "${recipe.names}"
        invoke-static {v0, v${site.threads}, v${site.scratch}}, $SELECT_ALL_SEEN
    """.trimIndent())
}

/**
 * Adds the Select all button to the bar's finished list when the extension gives it a label, which it does only
 * while you pick chats with the switch on. Otherwise the list goes back as Messenger made it. The skip lands on a nop
 * of its own rather than on the return, since the message log button's hook needs a return nothing jumps onto.
 */
internal fun MutableMethod.injectSelectAllBar() {
    val recipe = validateSelectAllBar()
    if (selectAllCalls(SELECT_ALL_LABEL) > 0) return
    val site = recipe.barSite.copy(at = selectAllBarSite()!!.at)
    val (label, context, session, button, icon) = site.scratch
    addInstructionsWithLabels(site.at, """
        iget-object v$label, v${site.owner}, ${recipe.config}
        invoke-static {v$label}, $SELECT_ALL_LABEL
        move-result-object v$label
        if-eqz v$label, :hush_select_all_done
        iget-object v$context, v${site.owner}, ${site.context}
        iget-object v$session, v${site.owner}, ${site.session}
        invoke-static {v$context, v$session}, ${site.factory}
        move-result-object v$button
        iput-object v$label, v$button, ${recipe.label}
        sget-object v$label, ${recipe.iconSome}
        sget-object v$icon, ${recipe.iconAll}
        invoke-static {v$label, v$icon}, $SELECT_ALL_ICON
        move-result-object v$label
        check-cast v$label, ${site.iconType}
        invoke-static {v$context, v$session, v$label, v$button}, ${site.iconSetter}
        const-string v$label, "$SELECT_ALL_BUTTON_ID"
        invoke-static {v$button, v$label, v${site.list}}, ${site.adder}
        :hush_select_all_done
        nop
    """.trimIndent())
}

/** A tap on the Select all button goes to the extension. Any other button's tap goes on as Messenger wrote it. */
internal fun MutableMethod.injectSelectAllClick() {
    validateSelectAllClick()
    if (selectAllCalls(SELECT_ALL_TAPPED) > 0) return
    addInstructionsWithLabels(0, """
        move-object/from16 v0, v${parameterRegister(2)}
        invoke-static {v0}, $SELECT_ALL_TAPPED
        move-result v0
        if-eqz v0, :stock_tap
        return-void
    """.trimIndent(), ExternalLabel("stock_tap", getInstruction(0)))
}
