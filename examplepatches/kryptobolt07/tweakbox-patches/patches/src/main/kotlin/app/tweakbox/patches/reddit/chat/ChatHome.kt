package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SEARCH = "Lapp/tweakbox/extension/reddit/ChatSearch;"
private const val PEOPLE = "Lapp/tweakbox/extension/reddit/ChatPeople;"

/** Installs Chats home (V1 & V2) search launcher hooks, session reader, and cross-room navigator. */
internal fun installHomeSearch(
    androidView: MethodReference,
    composerType: CharSequence,
    navigatorType: String,
    route: MethodReference,
) {
    val fillMaxWidth = FillMaxWidthFingerprint.match().instructionMatches[1].fieldReference
    replaceBridge(SEARCH, "renderFullWidthAndroidView", locals = 6) {
        """
            move-object v0, p0
            sget-object v1, $fillMaxWidth
            move-object v2, p1
            move-object v3, p2
            check-cast v3, $composerType
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, $androidView
            return-void
        """
    }

    // Bind (viewState, viewModel, screen) on both V1 and V2 Chats home screens.
    val v1StateType = ChatHomeViewStateFingerprint.classDef.type
    val v2StateType = ChatV2HomeViewStateFingerprint.classDef.type
    bindHomeScreen(ChatHomeScreenRenderFingerprint.match(), v1StateType, CHAT_HOME_VIEW_MODEL)
    bindHomeScreen(ChatV2HomeScreenRenderFingerprint.match(), v2StateType, CHAT_V2_HOME_VIEW_MODEL)

    // Render the full-width search launcher as the first child of the top Column on V1 & V2.
    val v1Header = ChatHomeHeaderColumnFingerprint.match()
    val v1Composer = v1Header.instructionMatches[1].instruction.registersUsed.first()
    val v1FirstRead = v1Header.instructionMatches[3]
    val v1State = (v1FirstRead.instruction as TwoRegisterInstruction).registerB
    v1Header.method.addInstruction(
        v1FirstRead.index,
        "invoke-static {v$v1State, v$v1Composer}, $SEARCH->renderHome(Ljava/lang/Object;Ljava/lang/Object;)V",
    )

    val v2Header = ChatV2HomeHeaderColumnFingerprint.match()
    val v2Composer = v2Header.instructionMatches[1].instruction.registersUsed.first()
    val v2TabsTag = v2Header.instructionMatches[2]
    val v2State = (v2Header.instructionMatches[3].instruction as TwoRegisterInstruction).registerB
    v2Header.method.addInstruction(
        v2TabsTag.index,
        "invoke-static {v$v2State, v$v2Composer}, $SEARCH->renderHome(Ljava/lang/Object;Ljava/lang/Object;)V",
    )

    // Read the active Matrix Session from ChatHomeViewModel or ChatV2HomeViewModel without an open room.
    val chain = HomeSessionChainFingerprint.match().instructionMatches
    val v2Badging = chain[0].fieldReference
    val sessionsRepo = chain[1].fieldReference
    val sessionFlow = chain[2].fieldReference
    val v1Vm = Fingerprint(definingClass = CHAT_HOME_VIEW_MODEL, name = "<init>").classDef
    val v1Badging = v1Vm.fields.single { it.type == v2Badging.type }
    replaceBridge(SEARCH, "homeSession", locals = 1) {
        """
            instance-of v0, p0, $CHAT_HOME_VIEW_MODEL
            if-eqz v0, :check_v2
            check-cast p0, $CHAT_HOME_VIEW_MODEL
            iget-object v0, p0, $v1Badging
            goto :read_flow
            :check_v2
            instance-of v0, p0, $CHAT_V2_HOME_VIEW_MODEL
            if-eqz v0, :missing
            check-cast p0, $CHAT_V2_HOME_VIEW_MODEL
            iget-object v0, p0, $v2Badging
            :read_flow
            if-eqz v0, :missing
            iget-object v0, v0, $sessionsRepo
            if-eqz v0, :missing
            iget-object v0, v0, $sessionFlow
            if-eqz v0, :missing
            invoke-virtual {v0}, ${sessionFlow.type}->getValue()Ljava/lang/Object;
            move-result-object v0
            return-object v0
            :missing
            const/4 v0, 0x0
            return-object v0
        """
    }

    // Open a conversation at (roomId, eventId) from either V1 or V2 Chats home navigator.
    val v1Navigator = ChatHomeScreenRenderFingerprint.classDef.fields.single { it.type == navigatorType }
    val v2Navigator = ChatV2HomeScreenRenderFingerprint.classDef.fields.single { it.type == navigatorType }
    val source = route.parameterTypes.last()
    replaceBridge(PEOPLE, "homeConversation", locals = 7) {
        """
            instance-of v0, p0, $CHAT_HOME_SCREEN
            if-eqz v0, :check_v2
            check-cast p0, $CHAT_HOME_SCREEN
            iget-object v0, p0, $v1Navigator
            goto :navigate
            :check_v2
            instance-of v0, p0, $CHAT_V2_HOME_SCREEN
            if-eqz v0, :missing
            check-cast p0, $CHAT_V2_HOME_SCREEN
            iget-object v0, p0, $v2Navigator
            :navigate
            if-eqz v0, :missing
            move-object v1, p1
            const/4 v2, 0x0
            move-object v3, p2
            const/4 v4, 0x0
            const/4 v5, 0x0
            sget-object v6, $source->AllChats:$source
            invoke-virtual/range {v0 .. v6}, $route
            :missing
            return-void
        """
    }
}

private fun bindHomeScreen(
    match: app.morphe.patcher.Match,
    viewStateType: String,
    viewModelType: String,
) {
    val instructions = match.method.body.instructions
    val castIndex = instructions.indexOfFirst {
        it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == viewStateType
    }
    check(castIndex >= 0) { "Missing check-cast to $viewStateType in ${match.method}" }
    val stateReg = (instructions[castIndex] as OneRegisterInstruction).registerA

    // Next invoke-virtual returning viewModelType is followed immediately by move-result-object.
    var vmInvokeIndex = -1
    for (i in castIndex + 1 until instructions.size) {
        val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        if (ref != null && ref.returnType == viewModelType) {
            vmInvokeIndex = i
            break
        }
    }
    check(vmInvokeIndex >= 0 && vmInvokeIndex + 1 < instructions.size) {
        "Missing ViewModel getter after $viewStateType cast in ${match.method}"
    }
    val moveResult = instructions[vmInvokeIndex + 1]
    check(moveResult.opcode == Opcode.MOVE_RESULT_OBJECT)
    val vmReg = (moveResult as OneRegisterInstruction).registerA
    val screenReg = match.method.body.registerCount - match.method.parameterTypes.size - 1

    check(stateReg < 16 && vmReg < 16 && screenReg < 16) {
        "Unexpected high registers in ${match.method}: state=$stateReg vm=$vmReg screen=$screenReg"
    }
    match.method.addInstruction(
        vmInvokeIndex + 2,
        "invoke-static {v$stateReg, v$vmReg, v$screenReg}, $SEARCH->bindHome(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}
