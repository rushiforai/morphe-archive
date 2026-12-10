package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val LINKS = "Lapp/morphe/extension/syncforreddit/ui/search/SearchLinks;"

private const val IS_LINK = "isLink(Ljava/lang/String;Ljava/lang/String;)Z"
private const val OPEN_ROW = "openRowFor(Ljava/lang/String;)Ljava/lang/String;"
private const val ROW_SAYS = "rowSays(Ljava/lang/String;)Ljava/lang/String;"
private const val BUTTON_SAYS = "buttonSays()Ljava/lang/String;"
private const val OPENED_FROM_SHEET = "opened(Landroid/content/Context;Ljava/lang/String;)Z"
private const val OPENED_FROM_FIELD = "opened(Landroid/view/View;Ljava/lang/String;)Z"

@Suppress("unused")
val openLinksFromSearchPatch = bytecodePatch(
    name = "Open links from search",
    description = "Opens a link pasted into the search panel, or the end of a Reddit address " +
            "such as r/pics/comments/abc123, as if it had been tapped in a comment.",
    default = true,
) {
    category("5. Interface")

    compatibleWith(*SyncForRedditCompatible)

    dependsOn(sharedExtensionPatch, openLinksFromSearchSettingsPatch)

    execute {
        requireExtensionMethods(
            "$LINKS->$IS_LINK",
            "$LINKS->$OPEN_ROW",
            "$LINKS->$ROW_SAYS",
            "$LINKS->$BUTTON_SAYS",
            "$LINKS->$OPENED_FROM_SHEET",
            "$LINKS->$OPENED_FROM_FIELD",
        )

        // Which rows the panel offers. Sync's own test is `query.startsWith("https://")`, which
        // is answered with ours in place, same registers, so no branch moves; the row it then
        // builds is keyed by the whole address rather than by what was typed, because that key
        // is what the row hands to Sync's link handler when it is tapped.
        searchResultsFingerprint.method.apply {
            val https = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == "https://"
            }
            val test = indexOfFirstInstructionOrThrow(https) {
                opcode == Opcode.INVOKE_VIRTUAL &&
                        getReference<MethodReference>()?.name == "startsWith"
            }
            val asks = getInstruction<FiveRegisterInstruction>(test)
            replaceInstruction(
                test,
                "invoke-static { v${asks.registerC}, v${asks.registerD} }, $LINKS->$IS_LINK",
            )

            val row = indexOfFirstInstructionOrThrow(test) {
                opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>()?.let {
                    it.definingClass == "Ld7/d;" && it.returnType == "Ljava/lang/String;" &&
                            it.parameterTypes.map(CharSequence::toString) ==
                            listOf("Ljava/lang/String;")
                } == true
            }
            val built = getInstruction<FiveRegisterInstruction>(row).registerC
            replaceInstruction(row, "invoke-static { v$built }, $LINKS->$OPEN_ROW")
        }

        // What the row says: the address it will open, so a partial one can be checked first.
        searchRowFingerprint.let { found ->
            val index = found.stringMatches.first().index
            val says = found.method.getInstruction<OneRegisterInstruction>(index).registerA
            // The row's key is what the test just above asked whether it was an address.
            val asked = found.method.instructions.take(index).indexOfLast {
                it.opcode == Opcode.INVOKE_STATIC &&
                        it.getReference<MethodReference>()?.returnType == "Z"
            }
            if (asked < 0) throw PatchException("The search row asks nothing before Open link")
            val item = found.method.getInstruction<FiveRegisterInstruction>(asked).registerC
            found.method.replaceInstruction(index, "invoke-static { v$item }, $LINKS->$ROW_SAYS")
            found.method.addInstruction(index + 1, "move-result-object v$says")
        }

        // The button: *Open URL* while the query is an address. Its taps still go where they did
        // — Sync's event bus, to one of the four below — which is where the address is opened.
        searchButtonFingerprint.method.apply {
            // The holder's own field, not `itemView`, which is read first.
            val buttons = instructions.mapNotNull {
                if (it.opcode == Opcode.IGET_OBJECT) it.getReference<FieldReference>() else null
            }.firstOrNull { it.definingClass == definingClass }
                ?: throw PatchException("The search button's holder reads none of its own fields")
            val single = instructions.mapNotNull {
                it.getReference<MethodReference>()
            }.firstOrNull {
                it.definingClass == buttons.type && it.returnType == "V" &&
                        it.parameterTypes.size == 3 &&
                        it.parameterTypes.all { type -> type.toString() == "Ljava/lang/String;" }
            } ?: throw PatchException("The search button has no single-button setter")
            val returns = indexOfFirstInstructionOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructionsWithLabels(
                returns,
                """
                    invoke-static { }, $LINKS->$BUTTON_SAYS
                    move-result-object v0
                    if-eqz v0, :sync_up_leave_it
                    iget-object v1, p0, $buttons
                    const/4 v2, 0x0
                    invoke-virtual { v1, v0, v2, v2 }, $single
                    :sync_up_leave_it
                    nop
                """,
            )
        }

        // Carrying the search out. Each reads the field, trims it, and asks whether it is empty;
        // the call is put in front of that question, whose answer register is free until then.
        listOf(sheetSearchFingerprint, sheetSearchAllFingerprint).forEach { found ->
            found.method.openFirst(fromSheet = true)
        }
        listOf(drawerSearchFingerprint, drawerSearchAllFingerprint).forEach { found ->
            found.method.openFirst(fromSheet = false)
        }
    }
}

/**
 * Opens the query where it is an address, before the search runs. The sheet is closed afterwards
 * the way Sync closes it after a search; the drawer's field has already closed its drawer.
 */
private fun MutableMethod.openFirst(fromSheet: Boolean) {
    val trim = indexOfFirstInstructionOrThrow {
        opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.name == "trim"
    }
    val text = getInstruction<OneRegisterInstruction>(trim + 1).registerA
    if (getInstruction(trim + 2).opcode != Opcode.INVOKE_STATIC ||
        getInstruction(trim + 3).opcode != Opcode.MOVE_RESULT
    ) {
        throw PatchException("$name no longer asks whether the query is empty after trimming it")
    }
    val spare = getInstruction<OneRegisterInstruction>(trim + 3).registerA

    val smali = if (fromSheet) {
        val context = selfCall { it.parameterTypes.isEmpty() &&
                it.returnType == "Landroid/content/Context;" }
        val close = selfCall { it.parameterTypes.isEmpty() && it.returnType == "V" &&
                it.definingClass.contains("BottomSheetDialogFragment") }
        """
            invoke-virtual { p0 }, $context
            move-result-object v$spare
            invoke-static { v$spare, v$text }, $LINKS->$OPENED_FROM_SHEET
            move-result v$spare
            if-eqz v$spare, :sync_up_search_it
            invoke-virtual { p0 }, $close
            return-void
            :sync_up_search_it
            nop
        """
    } else {
        """
            invoke-static { p0, v$text }, $LINKS->$OPENED_FROM_FIELD
            move-result v$spare
            if-eqz v$spare, :sync_up_search_it
            return-void
            :sync_up_search_it
            nop
        """
    }
    addInstructionsWithLabels(trim + 2, smali)
}

/** A call the method already makes on itself, so its minified name is never written down. */
private fun MutableMethod.selfCall(wanted: (MethodReference) -> Boolean): MethodReference =
    instructions.mapNotNull {
        if (it.opcode == Opcode.INVOKE_VIRTUAL) it.getReference<MethodReference>() else null
    }.firstOrNull(wanted) ?: throw PatchException("$name makes no call it was expected to")
