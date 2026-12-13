/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-19.
 * Written by lavinhoque33, 2026-11-07.
 */
package app.morphe.patches.music.interaction.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patches.music.layout.theme.ElementsContainerFingerprint
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import app.morphe.util.fingerprint.matchSingle
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MARKERS = "Lapp/morphe/extension/music/patches/downloads/DownloadedMarkers;"
private const val ROW_BOUND = "$MARKERS->onRowBound(Landroid/view/View;Ljava/lang/Object;)V"
private const val HEADER_BOUND = "$MARKERS->onHeaderBound(Landroid/view/ViewGroup;Ljava/lang/Object;)V"
private const val CARD_BOUND = "$MARKERS->onCardBound(Landroid/view/View;Ljava/lang/Object;)V"
private const val OBJECT = "Ljava/lang/Object;"
private const val VIEW = "Landroid/view/View;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"

private fun List<CharSequence>.names() = map { it.toString() }

/**
 * The base of the list-row presenters, in 9.50.51 / 9.40.51 / 9.15.51 / 8.30.54 order: `Ladzr.is` / `Ladic.ho` /
 * `Lbdmw.fT` / `Lazwn.fu`, bridging to the abstract bind `d` / `d` / `fU` / `fv`, interface `Ladza` / `Ladhl` /
 * `Lbdlz` / `Lazvs` whose only `()View` method
 * is the presenter's root view. Matched by shape: the one final `(L, Object)V` of an abstract class with one
 * interface that asks its own abstract `(Object)[B` method first and ends by calling its own abstract `(L, Object)V`.
 */
internal val rowPresenterBindFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", OBJECT),
    custom = { method, owner ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        val bytes = owner.methods.singleOrNull {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "[B" &&
                it.parameterTypes.names() == listOf(OBJECT)
        }
        val last = instructions.getOrNull(instructions.size - 2)?.getReference<MethodReference>()
        AccessFlags.ABSTRACT.isSet(owner.accessFlags) && owner.interfaces.size == 1 && bytes != null &&
            instructions.lastOrNull()?.opcode == Opcode.RETURN_VOID &&
            instructions.first().getReference<MethodReference>()?.let { it.name == bytes.name } == true &&
            last != null && last.definingClass == owner.type && last.parameterTypes == method.parameterTypes &&
            owner.methods.any {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.name == last.name &&
                    it.parameterTypes == method.parameterTypes
            }
    },
)

/**
 * The bind of the grid card presenter, in 9.50.51 / 9.45.51 / 9.40.51 / 9.15.51 / 8.30.54 / 8.28.54 / 8.12.54 order:
 * `Ljgs.is` / `Ljdx.hW` / `Ljeb.ho` / `Lqry.fT` / `Lqcn.fu` / `Lqbf.fp` / `Lpsg.eQ`. It is a different class from the
 * list-row presenters: it implements the same interface directly and does not extend their base, so the row hook never
 * sees it. Matched by its class, the only one whose constructor inflates `music_two_row_item`: the one public final
 * `(L, Object)V` of a final class with one interface.
 */
internal val gridCardBindFingerprint = Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
        returnType = "V",
        filters = listOf(resourceLiteral(ResourceType.LAYOUT, "music_two_row_item")),
    ),
    returnType = "V",
    parameters = listOf("L", OBJECT),
    // The access flags are not listed: the bind is public final and also synthetic, and a list needs them all.
    custom = { method, owner ->
        AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.FINAL.isSet(method.accessFlags) &&
            AccessFlags.FINAL.isSet(owner.accessFlags) && owner.interfaces.size == 1 && method.implementation != null
    },
)

/**
 * Shows the green downloaded checks. Rows: every list-row presenter bind reports its root view and model.
 * Cards: the grid card presenter bind of the Library's grid view reports the same.
 * Header: the playlist/album header presenter (the class of [ElementsContainerFingerprint], `Ljeb` / `Ljbl` /
 * `Lqmm` / `Lpxa`) reports its elements container after adding the Elements view in `i` / `i` / `j` / `j`
 * (`Ljls.f` in 9.50.51, `Lmbf.K` / `Lqhj.c` / `Lprn.c` before).
 * The track rows of an album page need no hook of their own: they are found in the page's view tree from the header
 * (see `DownloadedAlbumRows`), because they never pass through a bind that reports a model.
 * Each hook is resolved before it is applied and an unfamiliar app only warns: no check, never a failed patch.
 */
internal fun BytecodePatchContext.installDownloadedMarkers() {
    try {
        installRowMarkers()
    } catch (ex: Exception) {
        printWarn("Downloaded checkmarks on song rows are unavailable on this Music version: ${ex.message}")
    }
    try {
        installCardMarkers()
    } catch (ex: Exception) {
        printWarn("Downloaded checkmarks on Library grid cards are unavailable on this Music version: ${ex.message}")
    }
    try {
        installHeaderMarker()
        mutableClassDefBy(PLAYLIST_SYNC).methods.single { it.name == "autoResumeSupported" }.returnEarly(true)
    } catch (ex: Exception) {
        printWarn("Downloaded checkmark on the playlist header is unavailable on this Music version: ${ex.message}")
    }
}

private fun BytecodePatchContext.installRowMarkers() {
    val match = rowPresenterBindFingerprint.matchSingle()
    val bind = match.method
    val owner = match.classDef
    val rootView = mutableClassDefBy(owner.interfaces.single()).methods.single {
        it.parameterTypes.isEmpty() && it.returnType == VIEW
    }
    val instructions = bind.implementation!!.instructions.toList()
    val returnIndex = instructions.lastIndex
    check(instructions[returnIndex].opcode == Opcode.RETURN_VOID)
    check(bind.implementation!!.registerCount >= 4) { "Row bind has no scratch register" }

    // p0 = this, p1 = the bind context, p2 = the row model: the last registers of the method.
    val model = bind.implementation!!.registerCount - 1
    check(model <= 15) { "Row model register exceeds 4 bits" }

    mutableClassDefBy(owner.type).findMutableMethodOf(bind).addInstructions(returnIndex, """
        invoke-interface {p0}, ${rootView.definingClass}->${rootView.name}()$VIEW
        move-result-object v0
        invoke-static {v0, v$model}, $ROW_BOUND
    """)
    printInfo("Downloaded checkmarks: rows via ${owner.type}->${bind.name}")
}

private fun BytecodePatchContext.installCardMarkers() {
    val match = gridCardBindFingerprint.matchSingle()
    val bind = match.method
    val owner = match.classDef
    val rootView = owner.methods.single {
        AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty() && it.returnType == VIEW
    }
    // v0 and v1 are free before the first instruction; p0 = this and p2 = the card model sit in the last registers,
    // above the 4-bit range, so they are reached through range and /from16 forms.
    check(bind.implementation!!.registerCount >= 5) { "Card bind has no scratch registers" }

    // The bind reuses its parameter registers later, so the card is reported first, before any of them is changed.
    mutableClassDefBy(owner.type).findMutableMethodOf(bind).addInstructions(0, """
        invoke-virtual/range {p0 .. p0}, ${owner.type}->${rootView.name}()$VIEW
        move-result-object v0
        move-object/from16 v1, p2
        invoke-static {v0, v1}, $CARD_BOUND
    """)
    printInfo("Downloaded checkmarks: grid cards via ${owner.type}->${bind.name}")
}

private fun isViewAddCall(instruction: Instruction): Boolean {
    val call = instruction.getReference<MethodReference>() ?: return false
    return instruction.opcode == Opcode.INVOKE_STATIC && call.returnType == VIEW &&
        call.parameterTypes.names().let {
            it.size == 4 && it[0] == OBJECT && it[1] == VIEW_GROUP && it[2].startsWith("L") && it[3].startsWith("L")
        }
}

private fun BytecodePatchContext.installHeaderMarker() {
    val owner: ClassDef = ElementsContainerFingerprint.matchSingle().classDef
    val bind = owner.methods.single { method ->
        AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.FINAL.isSet(method.accessFlags) &&
            !AccessFlags.SYNTHETIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.size == 2 && method.parameterTypes[1] != OBJECT &&
            method.implementation?.instructions?.any(::isViewAddCall) == true
    }
    val instructions = bind.implementation!!.instructions.toList()
    val callIndex = instructions.indexOfFirst(::isViewAddCall)
    val call = instructions[callIndex] as FiveRegisterInstruction
    val container = call.registerD
    check(instructions[callIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT) { "Elements view result is used" }

    // p0 = this, p1 = the bind context, p2 = the header model: the last registers of the method.
    val model = bind.implementation!!.registerCount - 1
    check(model <= 15) { "Header model register exceeds 4 bits" }

    mutableClassDefBy(owner.type).findMutableMethodOf(bind).addInstructions(callIndex + 1, """
        invoke-static {v$container, v$model}, $HEADER_BOUND
    """)
    printInfo("Downloaded checkmarks: header via ${owner.type}->${bind.name}")
}
