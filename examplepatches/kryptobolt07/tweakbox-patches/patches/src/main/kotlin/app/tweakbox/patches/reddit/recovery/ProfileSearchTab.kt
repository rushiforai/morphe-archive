package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.util.findFreeRegister
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val TAB = "Lapp/tweakbox/extension/reddit/ProfileSearchTab;"
private const val PROFILE_SCREEN = "Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;"
private const val PROFILE_VM = "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel;"
private const val PROFILE_STATE = "Lcom/reddit/profile/state/a;"
private const val TYPEAHEAD_ARGS = "Lcom/reddit/search/combined/ui/TypeaheadResultsScreenArgs;"
private const val REFINEMENT_ORIGIN = "Lcom/reddit/search/domain/model/RefinementOrigin;"
private const val SEARCH_QUERY = "Lcom/reddit/domain/model/search/Query;"
private const val QUERY_MODE = "Lcom/reddit/search/domain/model/TypeaheadQueryMode;"

private object ProfileDetailsScreenInitFingerprint : Fingerprint(
    definingClass = PROFILE_SCREEN,
    name = "<init>",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

private object OnProfileSearchClickFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/profile/model/detailspage/handler/OnSearchClickEventHandler\$handleEvent\$2\$1;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, name = "this\$0"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, name = "\$model", location = MatchAfterWithin(4)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;", location = MatchAfterImmediately()),
    ),
)

private object OnTabSwitchedFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("OnTabSwitched(tab="),
)

private object PreservedTabInitFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(TYPEAHEAD_ARGS, "L", "L"),
    strings = listOf("unknown", "ai_search"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = TYPEAHEAD_ARGS, type = REFINEMENT_ORIGIN),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = REFINEMENT_ORIGIN,
            type = "Ljava/lang/String;",
            location = MatchAfterWithin(4),
        ),
    ),
)

/**
 * Preserves the active supported profile tab when launching profile Search and preserves the active
 * Search tab when the words of any search change.
 */
internal fun installProfileSearchTab() {
    wireProfileLaunchTab()
    wirePreservedTabResolver()
}

private fun wireProfileLaunchTab() {
    ProfileDetailsScreenInitFingerprint.match().method.addInstruction(
        1,
        "invoke-static {}, $TAB->onProfileScreenCreated()V",
    )

    val click = OnProfileSearchClickFingerprint.match()
    val this0Match = click.instructionMatches[0]
    val modelMatch = click.instructionMatches[1]
    val authorMatch = click.instructionMatches[2]
    val this0Field = (this0Match.instruction as ReferenceInstruction).reference as FieldReference
    val modelField = (modelMatch.instruction as ReferenceInstruction).reference as FieldReference
    val authorField = (authorMatch.instruction as ReferenceInstruction).reference as FieldReference

    val handlerClass = Fingerprint(definingClass = this0Field.type, name = "<init>").match().classDef
    val stateField = handlerClass.fields.single { it.type == PROFILE_STATE }
    check(AccessFlags.PUBLIC.isSet(stateField.accessFlags)) { "$stateField is not public" }

    val onTabSwitched = OnTabSwitchedFingerprint.match().classDef
    val tabField = onTabSwitched.fields.single()
    val tabClass = Fingerprint(definingClass = tabField.type, name = "<init>").match().classDef
    val tabNameField = tabClass.fields.single { it.type == "Ljava/lang/String;" }
    check(AccessFlags.PUBLIC.isSet(tabNameField.accessFlags)) { "$tabNameField is not public" }

    val flowMatch = Fingerprint(
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = onTabSwitched.type, type = tabField.type),
            fieldAccess(
                opcode = Opcode.IGET_OBJECT,
                definingClass = PROFILE_VM,
                location = MatchAfterImmediately(),
            ),
        ),
    ).match()
    val vmFlowField = (flowMatch.instructionMatches[1].instruction as ReferenceInstruction).reference as FieldReference
    val vmFlowDef = Fingerprint(definingClass = PROFILE_VM, name = "<init>").match().classDef.fields
        .single { it.name == vmFlowField.name && it.type == vmFlowField.type }
    check(AccessFlags.PUBLIC.isSet(vmFlowDef.accessFlags)) { "$vmFlowDef is not public" }

    replaceSignedOutBridge(TAB, "activeTabName", locals = 2) {
        """
            check-cast p0, ${handlerClass.type}
            iget-object v0, p0, $stateField
            instance-of v1, v0, $PROFILE_VM
            if-nez v1, :is_vm
            const/4 v0, 0x0
            return-object v0
            :is_vm
            check-cast v0, $PROFILE_VM
            iget-object v0, v0, $vmFlowField
            if-nez v0, :has_flow
            const/4 v0, 0x0
            return-object v0
            :has_flow
            invoke-virtual {v0}, ${vmFlowField.type}->getValue()Ljava/lang/Object;
            move-result-object v0
            instance-of v1, v0, ${tabClass.type}
            if-nez v1, :is_tab
            const/4 v0, 0x0
            return-object v0
            :is_tab
            check-cast v0, ${tabClass.type}
            iget-object v0, v0, $tabNameField
            return-object v0
        """
    }

    val handlerReg = (this0Match.instruction as TwoRegisterInstruction).registerA
    val selfReg = (this0Match.instruction as TwoRegisterInstruction).registerB
    val scratch = click.method.findFreeRegister(this0Match.index + 1)
    check(handlerReg < 16 && selfReg < 16 && scratch < 16)
    click.method.addInstructions(
        this0Match.index + 1,
        """
            iget-object v$scratch, v$selfReg, $modelField
            iget-object v$scratch, v$scratch, $authorField
            invoke-static {v$handlerReg, v$scratch}, $TAB->onProfileSearchClick(Ljava/lang/Object;Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private fun wirePreservedTabResolver() {
    val initMatch = PreservedTabInitFingerprint.match()
    val resolverClass = initMatch.classDef
    val argsRefinementField = (initMatch.instructionMatches[0].instruction as ReferenceInstruction).reference as FieldReference
    val refinementPaneField = (initMatch.instructionMatches[1].instruction as ReferenceInstruction).reference as FieldReference

    val stateType = initMatch.method.parameterTypes[1].toString()
    val resolverStateField = resolverClass.fields.single { it.type == stateType }
    val stateArgsField = Fingerprint(definingClass = stateType, name = "<init>").match().classDef.fields
        .single { it.type == TYPEAHEAD_ARGS }
    val argsClass = Fingerprint(definingClass = TYPEAHEAD_ARGS, name = "<init>").match().classDef
    val argsQueryField = argsClass.fields.single { it.type == SEARCH_QUERY }
    val argsRefinementDef = argsClass.fields.single {
        it.name == argsRefinementField.name && it.type == argsRefinementField.type
    }
    val refinementPaneDef = Fingerprint(definingClass = REFINEMENT_ORIGIN, name = "<init>").match().classDef.fields
        .single { it.name == refinementPaneField.name && it.type == refinementPaneField.type }

    listOf(resolverStateField, stateArgsField, argsQueryField, argsRefinementDef, refinementPaneDef).forEach {
        check(AccessFlags.PUBLIC.isSet(it.accessFlags)) { "$it is not public" }
    }

    replaceSignedOutBridge(TAB, "resolverUserSubreddit", locals = 1) {
        """
            check-cast p0, ${resolverClass.type}
            iget-object v0, p0, $resolverStateField
            iget-object v0, v0, $stateArgsField
            iget-object v0, v0, $argsQueryField
            invoke-virtual {v0}, $SEARCH_QUERY->getUserSubreddit()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(TAB, "resolverRefinementOrigin", locals = 1) {
        """
            check-cast p0, ${resolverClass.type}
            iget-object v0, p0, $resolverStateField
            iget-object v0, v0, $stateArgsField
            iget-object v0, v0, $argsRefinementField
            return-object v0
        """
    }
    replaceSignedOutBridge(TAB, "refinementPane", locals = 1) {
        """
            check-cast p0, $REFINEMENT_ORIGIN
            iget-object v0, p0, $refinementPaneField
            return-object v0
        """
    }

    val resolveMatch = Fingerprint(
        definingClass = resolverClass.type,
        parameters = emptyList(),
        returnType = "Ljava/lang/String;",
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = resolverClass.type, type = "Ljava/lang/String;"),
            fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = QUERY_MODE, name = "SEARCH"),
            opcode(Opcode.IF_EQ, location = MatchAfterImmediately()),
        ),
    ).match()
    val method = resolveMatch.method
    val insns = method.instructions.toList()
    val cachedPaneReg = (resolveMatch.instructionMatches[0].instruction as TwoRegisterInstruction).registerA
    val searchConstMatch = resolveMatch.instructionMatches[1]
    val searchModeReg = (searchConstMatch.instruction as OneRegisterInstruction).registerA
    val compareInsn = resolveMatch.instructionMatches[2].instruction as TwoRegisterInstruction
    val currentModeReg = if (compareInsn.registerA == searchModeReg) compareInsn.registerB else compareInsn.registerA
    check(cachedPaneReg < 16 && searchModeReg < 16 && currentModeReg < 16)

    // Allow null cachedPane (initial launch from profile) to reach the TypeaheadQueryMode.SEARCH check.
    val firstBranchIndex = resolveMatch.instructionMatches[0].index + 1
    when {
        insns[firstBranchIndex].opcode == Opcode.IF_NEZ && insns[firstBranchIndex + 1].opcode == Opcode.GOTO ->
            method.replaceInstruction(firstBranchIndex + 1, "nop")
        insns[firstBranchIndex].opcode == Opcode.IF_EQZ ->
            method.replaceInstruction(firstBranchIndex, "nop")
        else -> error("Unexpected null-guard shape in ${resolverClass.type}->${method.name}")
    }

    method.addInstructionsWithLabels(
        searchConstMatch.index + 1,
        """
            if-ne v$currentModeReg, v$searchModeReg, :tweakbox_not_search_mode
            invoke-static {p0}, $TAB->isProfileSearch(Ljava/lang/Object;)Z
            move-result v$currentModeReg
            if-eqz v$currentModeReg, :tweakbox_not_profile
            invoke-static {p0}, $TAB->resolveForProfile(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v$cachedPaneReg
            return-object v$cachedPaneReg
            :tweakbox_not_profile
            invoke-static {p0}, $TAB->resolveElsewhere(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v$currentModeReg
            if-eqz v$currentModeReg, :tweakbox_reddit_tab
            return-object v$currentModeReg
            :tweakbox_reddit_tab
            if-nez v$cachedPaneReg, :tweakbox_restore_mode
            const/4 v$cachedPaneReg, 0x0
            return-object v$cachedPaneReg
            :tweakbox_restore_mode
            move-object v$currentModeReg, v$searchModeReg
            :tweakbox_not_search_mode
            nop
        """.trimIndent(),
    )
}
