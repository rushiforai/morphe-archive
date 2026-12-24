package semicoloncolonel.mobilestream.patches.walmart.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// ─────────────────────────────────────────────────────────────────────────────
// Walmart shopping-list hook points, shared by Shopping list tools, In-store
// tools, and Price history.
//
// Adapted from Mlkem's Walmart Canada patches (GPL-3.0):
// https://github.com/Mlkem/Morphe/blob/f12eeb8/patches/src/main/kotlin/app/canada/patches/CanadaPatches.kt
// and R2bEEaton's walmart-morphe (GPL-3.0):
// https://github.com/R2bEEaton/walmart-morphe/tree/25ea2dd/patches/src/main/kotlin/app/template/patches/walmart
// Changed for Walmart US: the hook points are matched by class name and
// signature instead of obfuscated names, so one match covers 26.38 to 26.42.3.
//
// The list row binder takes (ListDetailItem, the list-mode enum) and returns
// void. Its class and name change per build (P in 26.38, C2.Q in 26.42.3), but
// its signature does not. The checklist row binder, (ChecklistItem) -> void, is
// in the same view holder (F in both builds).
// ─────────────────────────────────────────────────────────────────────────────

private const val LISTS_VIEW = "Lcom/walmart/glass/lists/view/lists/"
private const val LISTS_DOMAIN = "Lcom/walmart/glass/lists/domain/"
private const val LIST_DETAIL_ITEM = "${LISTS_DOMAIN}ListItem\$ListDetailItem;"
private const val CHECKLIST_ITEM = "${LISTS_DOMAIN}ListItem\$ChecklistItem;"
private const val TILE = "${LISTS_VIEW}ListDetailTileView;"
private const val VIEW_CREATED = "Landroid/view/View;"

internal object ListRowBindFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.startsWith(LISTS_VIEW) &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0] == LIST_DETAIL_ITEM &&
            method.parameterTypes[1].toString().startsWith(LISTS_DOMAIN) &&
            method.parameterTypes[1].toString().count { it == '/' } == 5
    },
)

internal object ChecklistViewCreatedFingerprint : Fingerprint(
    definingClass = "${LISTS_VIEW}ChecklistFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf(VIEW_CREATED, "Landroid/os/Bundle;"),
)

internal object MyItemsViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/myitems/view/MyItemsFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf(VIEW_CREATED, "Landroid/os/Bundle;"),
)

// setActionButton takes the list action enum, which is obfuscated but always
// in lists/utils/.
internal object TileSetActionButtonFingerprint : Fingerprint(
    definingClass = TILE,
    name = "setActionButton",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith("Lcom/walmart/glass/lists/utils/")
    },
)

internal object TileSetActionClickedFingerprint : Fingerprint(
    definingClass = TILE,
    name = "setOnActionButtonClicked",
    returnType = "V",
    parameters = listOf("Lkotlin/jvm/functions/Function1;"),
)

internal object TileSetUnitPriceFingerprint : Fingerprint(
    definingClass = TILE,
    name = "setListDetailPerEachPrice",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object TileSetSelectedFingerprint : Fingerprint(
    definingClass = TILE,
    name = "setIsItemSelected",
    returnType = "V",
    parameters = listOf("Z"),
)

/** The checklist row binder, (ChecklistItem) -> void, in the list row binder's class. */
internal fun BytecodePatchContext.checklistRowBind(): MutableMethod {
    val type = ListRowBindFingerprint.classDef.type
    return mutableClassDefBy(type).methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf(CHECKLIST_ITEM)
    } ?: throw PatchException("Walmart checklist row binder not found in $type")
}

/**
 * Inserts [smali] before every return-void of the method. A branch that jumped
 * to the return is moved to the inserted code, so no path skips the hook.
 * Adapted from Mlkem's insertAtTarget (GPL-3.0), linked above.
 */
internal fun MutableMethod.insertBeforeEachReturn(smali: String) {
    val returns = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
    if (returns.isEmpty()) throw PatchException("$definingClass->$name has no return-void")
    returns.reversed().forEach { index ->
        val oldLocation = instructions[index].location
        val incoming = oldLocation.labels.toList()
        addInstructions(index, smali)
        val first = instructions[index].location
        incoming.forEach {
            oldLocation.labels.remove(it)
            first.labels.add(it)
        }
    }
}
