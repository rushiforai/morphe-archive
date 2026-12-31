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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #447: chat folders as chips in Messenger's All, Unread and Groups row above the chat list, Chat folders' choice
 * Folders in the inbox tabs. The row is a Litho component that takes its chips as data, so three hooks on Messenger's
 * own row code carry it, all on every 591 build (500's names here):
 *
 * The chip list. The row's builder (LX/5Uh;->A06 on 500) adds a chip per filter to a list builder, takes the list, then
 * makes InboxSubTabsColorScheme and hands both to the chip component. The list goes through the extension, which adds
 * one chip per folder after Messenger's own:
 *
 *     invoke-virtual {vB}, Builder->A00()ImmutableList                  (LX/6h0;->A00 on 500)
 *     move-result-object vL
 *     invoke-static/range {vL .. vL}, FolderChips.chips(Object)Object    <- added
 *     move-result-object vL                                             <- added
 *     check-cast vL, ImmutableList                                      <- added
 *     ...
 *     new-instance vS, InboxSubTabsColorScheme
 *
 * The tap. The row's listener (LX/5Ug;->Fjp(I)V on 500, the binder in its field) reads the filter behind the tapped
 * chip from the binder's filter list, and a chip past them throws IndexOutOfBoundsException, which it catches as All.
 * The tapped chip's index goes to the extension first, so a folder's chip shows the folder over All:
 *
 *     invoke-static {vX}, Binder->A01(Binder)List
 *     move-result-object vT
 *     invoke-static {vT, p1}, FolderChips.picked(List, I)V              <- added
 *     invoke-interface {vT, p1}, List->get(I)Object
 *
 * The lit chip. The binder's static A00(Binder, filter)I is how every redraw and resync asks which chip to light for a
 * filter, by its index in the filter list. The extension answers the shown folder's chip for All, else Messenger asks
 * as before:
 *
 *     invoke-static {p0}, Binder->A01(Binder)List
 *     move-result-object vT
 *     invoke-static {vT, p1}, FolderChips.selected(List, Object)I       <- added
 *     move-result vS                                                    <- added
 *     if-ltz vS, :stock                                                 <- added
 *     return vS                                                         <- added
 *     :stock
 *     invoke-interface {vT, p1}, List->indexOf(Object)I
 *     move-result vS
 *
 * With Hide inbox tabs on, Messenger never makes the row, so none of the three runs.
 */
internal const val FOLDER_CHIPS = "folder_chips"
internal const val FOLDER_CHIP_TAP = "folder_chip_tap"
internal const val FOLDER_CHIP_SHOWN = "folder_chip_shown"

internal const val FOLDER_CHIP_SCHEME = "Lcom/facebook/messaging/inboxsubtabs/plugins/subtabs/colorscheme/InboxSubTabsColorScheme;"
internal const val FOLDER_CHIP_BINDER =
    "Lcom/facebook/messaging/inboxsubtabs/plugins/subtabs/itemviewbinder/InboxSubtabsItemViewBinderImplementation;"
private const val FOLDER_CHIPS_CLASS = "Lapp/hushmessenger/extension/FolderChips;"
internal const val FOLDER_CHIPS_HELPER = "$FOLDER_CHIPS_CLASS->chips(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val FOLDER_CHIP_TAP_HELPER = "$FOLDER_CHIPS_CLASS->picked(Ljava/util/List;I)V"
internal const val FOLDER_CHIP_SHOWN_HELPER = "$FOLDER_CHIPS_CLASS->selected(Ljava/util/List;Ljava/lang/Object;)I"
private const val LIST_GET = "Ljava/util/List;->get(I)Ljava/lang/Object;"
private const val LIST_INDEX_OF = "Ljava/util/List;->indexOf(Ljava/lang/Object;)I"

/** Where the row's chip list is taken from its builder, and the register it moves into. */
internal data class FolderChipListSite(val call: Int, val list: Int)

/** Where the listener reads the tapped chip's filter: the get's index, the filter list's register and the chip index's. */
internal data class FolderChipTapSite(val get: Int, val filters: Int, val index: Int)

/** The binder's filter list getter, the list's register, the filter's, and the register the index moves into. */
internal data class FolderChipShownSite(val getter: String, val filters: Int, val filter: Int, val result: Int)

private fun Method.code() = implementation?.instructions?.toList()

private fun Method.calls(helper: String) = code()?.any { (it as? ReferenceInstruction)?.reference?.toString() == helper } == true

/** The binder's own static getter of its filter list: Binder->X(Binder)List. */
private fun MethodReference.isFilterGetter() = definingClass == FOLDER_CHIP_BINDER && returnType == "Ljava/util/List;" &&
    parameterTypes.map { it.toString() } == listOf(FOLDER_CHIP_BINDER)

/** The one no-argument call that answers an ImmutableList, moved right after, before the row makes its color scheme. */
internal fun Method.folderChipListSite(): FolderChipListSite? {
    val code = code() ?: return null
    val scheme = code.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == FOLDER_CHIP_SCHEME }
    if (scheme < 0) return null
    val call = (0 until scheme).filter { i ->
        val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        code[i].opcode == Opcode.INVOKE_VIRTUAL && ref != null && ref.returnType == IMMUTABLE_LIST && ref.parameterTypes.isEmpty() &&
            code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }.singleOrNull() ?: return null
    return FolderChipListSite(call, (code[call + 1] as OneRegisterInstruction).registerA)
}

/** A listener's (I)V reading the tapped chip's filter off the binder's list with the chip index it was handed. */
internal fun Method.folderChipTapSite(): FolderChipTapSite? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes.map { it.toString() } != listOf("I")) return null
    val impl = implementation ?: return null
    val code = impl.instructions.toList()
    val index = impl.registerCount - 1
    val get = code.indices.filter { i ->
        val getter = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        val move = code.getOrNull(i + 1)
        val read = code.getOrNull(i + 2)
        code[i].opcode == Opcode.INVOKE_STATIC && getter?.isFilterGetter() == true && move?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            read?.opcode == Opcode.INVOKE_INTERFACE && (read as ReferenceInstruction).reference.toString() == LIST_GET &&
            read.invokeArgs() == listOf((move as OneRegisterInstruction).registerA, index)
    }.singleOrNull()?.let { it + 2 } ?: return null
    // The chip index has to be the one the listener was handed, not a register reused on the way.
    if ((0 until get).any { code[it].writesRegister(index) }) return null
    return FolderChipTapSite(get, code[get].invokeArgs()[0], index)
}

/** The binder's static (Binder, filter)I that starts by looking the filter up in the binder's filter list. */
internal fun Method.folderChipShownSite(): FolderChipShownSite? {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "I") return null
    val params = parameterTypes.map { it.toString() }
    if (params.size != 2 || params[0] != FOLDER_CHIP_BINDER || !params[1].startsWith("L")) return null
    val impl = implementation ?: return null
    val code = impl.instructions.toList()
    val binder = impl.registerCount - 2
    val getter = (code.getOrNull(0) as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (code[0].opcode != Opcode.INVOKE_STATIC || !getter.isFilterGetter() || code[0].invokeArgs() != listOf(binder)) return null
    val move = code.getOrNull(1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction ?: return null
    val lookup = code.getOrNull(2) ?: return null
    if (lookup.opcode != Opcode.INVOKE_INTERFACE || (lookup as ReferenceInstruction).reference.toString() != LIST_INDEX_OF ||
        lookup.invokeArgs() != listOf(move.registerA, binder + 1)) return null
    val result = code.getOrNull(3)?.takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction ?: return null
    return FolderChipShownSite(getter.toString(), move.registerA, binder + 1, result.registerA)
}

/** The row's chip list builder: the one method making InboxSubTabsColorScheme after taking its chips from a builder. */
internal fun findFolderChips(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(codeReferrers(classes, types = listOf(FOLDER_CHIP_SCHEME)).map { it.second }
        .filter { it.folderChipListSite() != null }.singleOrNull())

/** The binder's lookup of the chip to light for a filter, when it has exactly one. */
internal fun findFolderChipShown(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(classes.classesByType()[FOLDER_CHIP_BINDER]?.methods?.filter { it.folderChipShownSite() != null }?.singleOrNull())

/** The row's tap listener, found among the callers of the filter list getter [shown] starts with. */
internal fun findFolderChipTap(classes: Iterable<ClassDef>, shown: List<Method>): List<Method> {
    val getter = shown.singleOrNull()?.folderChipShownSite()?.getter ?: return emptyList()
    return listOfNotNull(codeReferrers(classes, methods = listOf(getter)).map { it.second }
        .filter { it.folderChipTapSite() != null }.singleOrNull())
}

private fun folderChipsChanged(what: String): Nothing = throw PatchException("Messenger controls: the inbox tabs' $what")

/** The chip list's site, null once the hook is in; refused where a branch lands on the hook's place. */
internal fun MutableMethod.validateFolderChips(): FolderChipListSite? {
    val site = folderChipListSite() ?: folderChipsChanged("chip list in ${hookId()} changed its shape")
    if ((getInstruction(site.call + 2) as? ReferenceInstruction)?.reference?.toString() == FOLDER_CHIPS_HELPER) return null
    if (site.call + 2 in jumpTargets() || site.list > 255) folderChipsChanged("chip list in ${hookId()} has no room for the folders")
    return site
}

/** Hands the row's chip list to the extension right after the builder answers it. */
internal fun MutableMethod.injectFolderChips() {
    val site = validateFolderChips() ?: return
    addInstructions(site.call + 2, """
        invoke-static/range {v${site.list} .. v${site.list}}, $FOLDER_CHIPS_HELPER
        move-result-object v${site.list}
        check-cast v${site.list}, $IMMUTABLE_LIST
    """.trimIndent())
}

/** The tap's site, null once the hook is in; refused where a branch lands there or a plain invoke can't name the registers. */
internal fun MutableMethod.validateFolderChipTap(): FolderChipTapSite? {
    if (calls(FOLDER_CHIP_TAP_HELPER)) return null
    val site = folderChipTapSite() ?: folderChipsChanged("tap listener ${hookId()} changed its shape")
    if (site.get in jumpTargets() || site.filters > 15 || site.index > 15) folderChipsChanged("tap listener ${hookId()} has no room for the folders")
    return site
}

/** Hands the tapped chip's index to the extension before Messenger reads its filter. */
internal fun MutableMethod.injectFolderChipTap() {
    val site = validateFolderChipTap() ?: return
    addInstructions(site.get, "invoke-static {v${site.filters}, v${site.index}}, $FOLDER_CHIP_TAP_HELPER")
}

/**
 * The lookup's site, null once the hook is in; refused where a branch lands on the lookup, a plain invoke can't name the
 * registers, or the answer's register would overwrite what Messenger's own lookup reads.
 */
internal fun MutableMethod.validateFolderChipShown(): FolderChipShownSite? {
    if (calls(FOLDER_CHIP_SHOWN_HELPER)) return null
    val site = folderChipShownSite() ?: folderChipsChanged("chip lookup ${hookId()} changed its shape")
    if (2 in jumpTargets() || site.filters > 15 || site.filter > 15 || site.result > 255 || site.result == site.filters ||
        site.result == site.filter) folderChipsChanged("chip lookup ${hookId()} has no room for the folders")
    return site
}

/** Answers the shown folder's chip for All before Messenger looks the filter up, and leaves every other answer to it. */
internal fun MutableMethod.injectFolderChipShown() {
    val site = validateFolderChipShown() ?: return
    addInstructionsWithLabels(2, """
        invoke-static {v${site.filters}, v${site.filter}}, $FOLDER_CHIP_SHOWN_HELPER
        move-result v${site.result}
        if-ltz v${site.result}, :stock
        return v${site.result}
    """.trimIndent(), ExternalLabel("stock", getInstruction(2)))
}
