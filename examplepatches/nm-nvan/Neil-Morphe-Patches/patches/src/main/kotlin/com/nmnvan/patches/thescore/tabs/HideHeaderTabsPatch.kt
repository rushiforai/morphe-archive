package com.nmnvan.patches.thescore.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.nmnvan.patches.thescore.settings.settingsPatch
import com.nmnvan.patches.thescore.shared.Constants.COMPATIBILITY_THESCORE
import com.nmnvan.patches.thescore.shared.Constants.EXTENSION_PACKAGE
import com.nmnvan.patches.thescore.shared.addInstructionsAtControlFlowLabel
import com.nmnvan.patches.thescore.shared.filterReturnedObjects
import com.nmnvan.patches.thescore.shared.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/patches/HeaderTabsPatch;"

// theScore serves one of two game screens, chosen by remote flag "com.thescore.new_matchup_page":
// the redesigned (Compose) one, or the classic one. Both are covered.

// region Redesigned game screen.

/**
 * Coroutine that builds the redesigned game screen's tab list for every sport.
 * It first builds a list of tab type enum entries, then wraps each in MatchupTab(type=…).
 */
internal object NewGameTabsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("com.thescore.public_chat", "location_country"),
)

/** MatchupTab(type=…): one tab of the redesigned game screen. */
internal object MatchupTabToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("MatchupTab(type="),
)

// endregion

/**
 * Classic game screen, MatchupTabsViewModelDelegate: builds the tabs (team sports, MMA, auto
 * racing, tennis).
 */
internal object GameTabsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("L", "I", "Z"),
    strings = listOf("driver_records"),
)

/**
 * Classic game screen, MatchupTabsViewModelDelegate: builds the golf tournament tabs (suspend function).
 * Its parameters differ between app versions, so they are not part of the fingerprint.
 */
internal object GolfTabsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("/golf/leagues/1"),
)

/**
 * LeaguePageViewModelDelegate: coroutine that builds the league screen tabs from the league's
 * server-provided sections and emits them.
 */
internal object LeagueTabsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("com.thescore.bracket_tab")),
)

/**
 * emit(value, continuation) on the flow/LiveData scope. Since 26.17.0 it is obfuscated and R8
 * calls it on a final class (invoke-virtual), so it is matched by shape.
 */
private fun Instruction.isEmitCall(): Boolean {
    if (opcode != Opcode.INVOKE_INTERFACE && opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = (this as ReferenceInstruction).reference as MethodReference
    return reference.returnType == "Ljava/lang/Object;" &&
        reference.parameterTypes.size == 2 &&
        reference.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
        // The continuation, never a plain Object (rules out e.g. Map.put and Function2.invoke).
        reference.parameterTypes[1].toString() != "Ljava/lang/Object;"
}

@Suppress("unused")
val hideHeaderTabsPatch = bytecodePatch(
    name = "Hide game and league tabs",
    description = "Adds options in Morphe Settings to hide individual top tabs on game and league screens.",
    default = true
) {
    compatibleWith(COMPATIBILITY_THESCORE)

    dependsOn(settingsPatch)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        val filterGameTabs = "$EXTENSION_CLASS->filterGameTabs(Ljava/lang/Object;)Ljava/lang/Object;"

        // Filter the finished tab lists, so the pager adapter and tab strip only ever see visible tabs.
        GameTabsFingerprint.method.filterReturnedObjects(filterGameTabs, castTo = "Ljava/util/List;")
        GolfTabsFingerprint.method.filterReturnedObjects(filterGameTabs)

        // Redesigned game screen: filter the list of tab types before each is wrapped in a MatchupTab.
        // If the default tab is gone, the app opens Matchup/Scorecast, or else the first tab.
        val matchupTabType = MatchupTabToStringFingerprint.originalClassDef.type
        NewGameTabsFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val wrapIndex = instructions.indexOfFirst {
                it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == matchupTabType
            }
            // tabTypes.map { MatchupTab(it) } starts with: new ArrayList(sizeOf(tabTypes, 10)).
            val mapStartIndex = (wrapIndex downTo 0).firstOrNull {
                instructions[it].opcode == Opcode.NEW_INSTANCE &&
                    (instructions[it] as ReferenceInstruction).reference.toString() == "Ljava/util/ArrayList;"
            } ?: throw PatchException("Game tab list not found")
            val sizeCall = (mapStartIndex..wrapIndex).map { instructions[it] }.firstOrNull { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).parameterTypes
                        .map { it.toString() } == listOf("Ljava/lang/Iterable;", "I")
            } ?: throw PatchException("Game tab list register not found")
            val tabTypes = (sizeCall as FiveRegisterInstruction).registerC

            addInstructionsAtControlFlowLabel(
                mapStartIndex,
                """
                    invoke-static/range { v$tabTypes .. v$tabTypes }, $EXTENSION_CLASS->filterGameTabTypes(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$tabTypes
                    check-cast v$tabTypes, Ljava/util/List;
                """
            )
        }

        LeagueTabsFingerprint.let {
            it.method.apply {
                // The final emit of the tab list is the last emit-shaped call.
                val emitIndex = implementation!!.instructions.indexOfLast { instruction -> instruction.isEmitCall() }
                if (emitIndex < it.instructionMatches.last().index) {
                    throw PatchException("League tabs emit call not found")
                }
                // emit(value, continuation): register D is the tab list.
                val listRegister = getInstruction<FiveRegisterInstruction>(emitIndex).registerD

                addInstructionsAtControlFlowLabel(
                    emitIndex,
                    """
                        invoke-static/range { v$listRegister .. v$listRegister }, $EXTENSION_CLASS->filterLeagueTabs(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$listRegister
                    """
                )
            }
        }
    }
}
