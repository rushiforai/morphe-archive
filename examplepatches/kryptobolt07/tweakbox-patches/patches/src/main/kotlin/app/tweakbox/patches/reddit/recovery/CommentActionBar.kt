package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.opcode
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val VOTE_DIR = "Lcom/reddit/ui/compose/ds/VoteButtonDirection;"
private const val VOTE_SIZE = "Lcom/reddit/ui/compose/ds/VoteButtonGroupSize;"
private const val VOTE_APPEARANCE = "Lcom/reddit/ui/compose/ds/VoteButtonGroupAppearance;"
private const val ACTION_SIZE = "Lcom/reddit/ui/compose/ds/ContentActionButtonSize;"
private const val ACTION_APPEARANCE = "Lcom/reddit/ui/compose/ds/ContentActionButtonAppearance;"

private object VoteButtonGroupFingerprint : Fingerprint(
    parameters = listOf(
        VOTE_DIR, FUNCTION_1, "L", FUNCTION_2, FUNCTION_2, FUNCTION_2, "Z",
        VOTE_SIZE, VOTE_APPEARANCE, "Z", "Z", "L", "L", "L", "I", "I",
    ),
    returnType = "V",
)

private object ContentActionButtonFingerprint : Fingerprint(
    parameters = listOf(
        FUNCTION_0, "L", FUNCTION_2, FUNCTION_2, "Z", "L",
        ACTION_SIZE, ACTION_APPEARANCE, CARD_STRING, "L", "I", "I",
    ),
    returnType = "V",
)

private object ComposeTextFingerprint : Fingerprint(
    parameters = listOf(
        CARD_STRING, "L", "J", "J", "L", "L", "L", "J", "L", "I", "J", "I", "Z",
        "I", "I", FUNCTION_1, "L", "L", "I", "I", "I",
    ),
    returnType = "V",
)

/**
 * Wires Reddit's own Compose Post ActionBar primitives:
 * - Row, Spacer, padding, width, fillMaxWidth, Icon + IconResource (resolved from SavedCommentMetadataRowFingerprint)
 * - VoteButtonGroup (Small / Bordered) and ContentActionButton (Small / Bordered or PlainWeak)
 * - Compose Text (defaulting to LocalTextStyle & LocalContentColor)
 * - Compose MutableState for immediate optimistic vote recomposition
 */
internal fun wireNativeActionBarBridges(
    sectionMethod: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    composerType: String,
) {
    val voteGroup = VoteButtonGroupFingerprint.originalMethod
    val actionButton = ContentActionButtonFingerprint.originalMethod
    val composeText = ComposeTextFingerprint.originalMethod

    val metaRowMethod = SavedCommentMetadataRowFingerprint.originalMethod
    val metaInsns = metaRowMethod.body.instructions.toList()
    val tagIdx = metaInsns.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "saved_comment_metadata_row"
    }
    require(tagIdx > 0) { "saved_comment_metadata_row tag not found" }

    val modifierType = metaRowMethod.parameterTypes[1].toString()

    val fillMaxWidthCall = (0 until tagIdx).reversed().asSequence()
        .mapNotNull { (metaInsns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .first { it.parameterTypes == listOf(modifierType, "F") && it.returnType == modifierType }

    val paddingCall = (0 until tagIdx).reversed().asSequence()
        .mapNotNull { (metaInsns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .first { it.parameterTypes == listOf(modifierType, "F", "F", "F", "F", "I") && it.returnType == modifierType }

    val paddingIdx = (0 until tagIdx).last {
        (metaInsns[it] as? ReferenceInstruction)?.reference == paddingCall
    }
    val modifierCompanionField = (0 until paddingIdx).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.SGET_OBJECT }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first { field ->
            // Modifier.Companion (e.g. m7z.a) is a concrete singleton implementing Modifier.
            field.definingClass == field.type
        }

    val rowPolicyIdx = (tagIdx until metaInsns.size).first { i ->
        val ref = (metaInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && metaInsns[i].opcode == Opcode.INVOKE_STATIC &&
            ref.parameterTypes.size == 4 &&
            ref.parameterTypes[2] == composerType &&
            ref.parameterTypes[3] == "I"
    }
    val rowPolicyCall = (metaInsns[rowPolicyIdx] as ReferenceInstruction).reference as MethodReference
    val rowRegs = metaInsns[rowPolicyIdx].registersUsed
    require(rowRegs.size >= 2) { "Unexpected registers for Row measure policy call" }
    val arrangementReg = rowRegs[0]
    val alignmentReg = rowRegs[1]
    val arrangementStartField = (0 until rowPolicyIdx).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.SGET_OBJECT && (metaInsns[it] as OneRegisterInstruction).registerA == arrangementReg }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first()
    val alignCenterField = (0 until rowPolicyIdx).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.SGET_OBJECT && (metaInsns[it] as OneRegisterInstruction).registerA == alignmentReg }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first()

    val hashIdx = (rowPolicyIdx until metaInsns.size).first { i ->
        val ref = (metaInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == "Ljava/lang/Long;" && ref.name == "hashCode"
    }
    val composerHashField = (rowPolicyIdx until hashIdx).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.IGET_WIDE }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first()
    val composerImplType = composerHashField.definingClass

    val getLocalsCall = (hashIdx until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.definingClass == composerImplType && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") }

    val materializeCall = (hashIdx until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_STATIC }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.parameterTypes == listOf(composerType, modifierType) && it.returnType == modifierType }

    val nodeCtorField = (hashIdx until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.SGET_OBJECT }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first { it.type == FUNCTION_0 }

    val applierField = (hashIdx until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.IGET_OBJECT }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first { it.definingClass == composerImplType }

    val invalidApplierCall = (hashIdx until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_STATIC }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.parameterTypes.isEmpty() && it.returnType == "V" }

    val insertingIdx = (hashIdx until metaInsns.size).first { i ->
        metaInsns[i].opcode == Opcode.IGET_BOOLEAN &&
            ((metaInsns[i] as ReferenceInstruction).reference as FieldReference).definingClass == composerImplType
    }
    val insertingField = (metaInsns[insertingIdx] as ReferenceInstruction).reference as FieldReference

    val startReusableNodeCall = (hashIdx until insertingIdx).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.definingClass == composerImplType && it.parameterTypes.isEmpty() && it.returnType == "V" }

    val createNodeCall = (insertingIdx until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.definingClass == composerImplType && it.parameterTypes == listOf(FUNCTION_0) && it.returnType == "V" }

    val createNodeIdx = (insertingIdx until metaInsns.size).first {
        (metaInsns[it] as? ReferenceInstruction)?.reference == createNodeCall
    }
    val useNodeCall = (createNodeIdx + 1 until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.definingClass == composerImplType && it.parameterTypes.isEmpty() && it.returnType == "V" }

    val updaterCallIndices = (createNodeIdx until metaInsns.size).filter { i ->
        val ref = (metaInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        metaInsns[i].opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.parameterTypes == listOf(composerType, "Ljava/lang/Object;", FUNCTION_2) &&
            ref.returnType == "V"
    }
    require(updaterCallIndices.size >= 4) { "Expected 4 ComposeUiNode updater calls in metadata row" }
    val setUpdaterCall = (metaInsns[updaterCallIndices[0]] as ReferenceInstruction).reference as MethodReference
    val updaterFields = updaterCallIndices.take(4).map { callIdx ->
        (createNodeIdx until callIdx).reversed().asSequence()
            .filter { metaInsns[it].opcode == Opcode.SGET_OBJECT }
            .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
            .first { it.type == FUNCTION_2 }
    }
    val setMeasurePolicyField = updaterFields[0]
    val setResolvedLocalsField = updaterFields[1]
    val setCompositeKeyHashField = updaterFields[2]
    val setModifierField = updaterFields[3]

    val reconcileIdx = (updaterCallIndices[2] until updaterCallIndices[3]).first { i ->
        val ref = (metaInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        metaInsns[i].opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.parameterTypes == listOf(composerType, FUNCTION_1) && ref.returnType == "V"
    }
    val reconcileCall = (metaInsns[reconcileIdx] as ReferenceInstruction).reference as MethodReference
    val reconcileField = (updaterCallIndices[2] until reconcileIdx).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.SGET_OBJECT }
        .map { (metaInsns[it] as ReferenceInstruction).reference as FieldReference }
        .first { it.type == FUNCTION_1 }

    val afterSetModifier = updaterCallIndices[3] + 1
    val widthCall = (afterSetModifier until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_STATIC }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.parameterTypes == listOf(modifierType, "F") && it.returnType == modifierType && it != fillMaxWidthCall }

    val spacerCall = (afterSetModifier until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_STATIC }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.parameterTypes == listOf(composerType, modifierType) && it.returnType == "V" }

    val weightModifierCtor = (afterSetModifier until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_DIRECT }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.name == "<init>" && it.parameterTypes == listOf("F", "Z") }
    val weightModifierType = weightModifierCtor.definingClass

    val iconCall = (afterSetModifier until metaInsns.size).asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_STATIC || metaInsns[it].opcode == Opcode.INVOKE_STATIC_RANGE }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first {
            it.parameterTypes.size == 8 &&
                it.parameterTypes[1] == CARD_STRING &&
                it.parameterTypes[2] == modifierType &&
                it.parameterTypes[3] == "J" &&
                it.parameterTypes[4] == "Z" &&
                it.parameterTypes[5] == composerType &&
                it.returnType == "V"
        }
    val iconType = iconCall.parameterTypes[0].toString()

    val endNodeCall = (afterSetModifier until metaInsns.size).reversed().asSequence()
        .filter { metaInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
        .map { (metaInsns[it] as ReferenceInstruction).reference as MethodReference }
        .first { it.definingClass == composerImplType && it.parameterTypes == listOf("Z") && it.returnType == "V" }

    // Locate Compose mutableStateOf(Object) from t7a's own default branch.
    val sectionInsns = sectionMethod.instructions.toList()
    val mutableStateOfCall = sectionInsns.asSequence()
        .filter { it.opcode == Opcode.INVOKE_STATIC }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .first {
            it.definingClass.startsWith("Landroidx/compose/runtime/") &&
                it.parameterTypes == listOf("Ljava/lang/Object;") &&
                it.returnType.startsWith("L")
        }
    val clickable = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        parameters = listOf(modifierType, "Z", CARD_STRING, "L", FUNCTION_0, "I"),
        returnType = modifierType,
    ).originalMethod
    require(clickable.parameterTypes[0] == modifierType && clickable.returnType == modifierType) {
        "Clickable modifier changed shape"
    }

    // 1. renderActionRow(contentSlot, onClick, composer): full-width Compose Row, tappable between its buttons.
    // It runs from the community icon to the card's end, 12 dp in on both sides, level with the views row below it.
    replaceSignedOutBridge(DETAILED, "clickable", locals = 6) {
        """
            move-object v0, p0
            check-cast v0, $modifierType
            const/4 v1, 0x1
            const/4 v2, 0x0
            const/4 v3, 0x0
            move-object v4, p1
            check-cast v4, $FUNCTION_0
            const/4 v5, 0x7
            invoke-static/range {v0 .. v5}, $clickable
            move-result-object v0
            return-object v0
        """
    }

    replaceSignedOutBridge(DETAILED, "renderActionRow", locals = 11) {
        """
            move-object v0, p2
            check-cast v0, $composerImplType

            sget-object v1, $modifierCompanionField
            invoke-static {v1, p1}, $DETAILED->clickable(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, $modifierType
            const/high16 v2, 0x3f800000
            invoke-static {v1, v2}, $fillMaxWidthCall
            move-result-object v1

            const/high16 v2, 0x41400000
            const/high16 v3, 0x41000000
            const/high16 v4, 0x41400000
            const/high16 v5, 0x41000000
            const/4 v6, 0x0
            invoke-static/range {v1 .. v6}, $paddingCall
            move-result-object v7

            sget-object v1, $arrangementStartField
            sget-object v2, $alignCenterField
            const/16 v3, 0x30
            invoke-static {v1, v2, v0, v3}, $rowPolicyCall
            move-result-object v8

            iget-wide v1, v0, $composerHashField
            invoke-static {v1, v2}, Ljava/lang/Long;->hashCode(J)I
            move-result v9

            invoke-virtual {v0}, $getLocalsCall
            move-result-object v10

            invoke-static {v0, v7}, $materializeCall
            move-result-object v7

            sget-object v1, $nodeCtorField
            iget-object v2, v0, $applierField
            if-nez v2, :applier_ok
            invoke-static {}, $invalidApplierCall
            const/4 v2, 0x0
            throw v2

            :applier_ok
            invoke-virtual {v0}, $startReusableNodeCall
            iget-boolean v2, v0, $insertingField
            if-eqz v2, :use_existing
            invoke-virtual {v0, v1}, $createNodeCall
            goto :node_ready
            :use_existing
            invoke-virtual {v0}, $useNodeCall

            :node_ready
            sget-object v1, $setMeasurePolicyField
            invoke-static {v0, v8, v1}, $setUpdaterCall

            sget-object v1, $setResolvedLocalsField
            invoke-static {v0, v10, v1}, $setUpdaterCall

            invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v2
            sget-object v1, $setCompositeKeyHashField
            invoke-static {v0, v2, v1}, $setUpdaterCall

            sget-object v1, $reconcileField
            invoke-static {v0, v1}, $reconcileCall

            sget-object v1, $setModifierField
            invoke-static {v0, v7, v1}, $setUpdaterCall

            check-cast p0, $FUNCTION_2
            const/4 v1, 0x0
            invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v1
            invoke-interface {p0, v0, v1}, $FUNCTION_2->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const/4 v1, 0x1
            invoke-virtual {v0, v1}, $endNodeCall
            return-void
        """
    }

    // 2. renderVoteGroup(direction, onVote, scoreSlot, enabled, composer): Reddit's native VoteButtonGroup (Small/Bordered).
    replaceSignedOutBridge(DETAILED, "renderVoteGroup", locals = 16) {
        """
            const/4 v0, 0x0
            if-lez p0, :not_up
            sget-object v0, $VOTE_DIR->Up:$VOTE_DIR
            goto :dir_ready
            :not_up
            if-gez p0, :dir_ready
            sget-object v0, $VOTE_DIR->Down:$VOTE_DIR

            :dir_ready
            move-object/from16 v1, p1
            check-cast v1, $FUNCTION_1
            const/4 v2, 0x0
            move-object/from16 v3, p2
            check-cast v3, $FUNCTION_2
            const/4 v4, 0x0
            const/4 v5, 0x0
            move/from16 v6, p3
            sget-object v7, $VOTE_SIZE->Small:$VOTE_SIZE
            sget-object v8, $VOTE_APPEARANCE->Bordered:$VOTE_APPEARANCE
            const/4 v9, 0x0
            const/4 v10, 0x0
            const/4 v11, 0x0
            const/4 v12, 0x0
            move-object/from16 v13, p4
            check-cast v13, $composerType
            const/4 v14, 0x0
            const/16 v15, 0x1e34
            invoke-static/range {v0 .. v15}, $voteGroup
            return-void
        """
    }

    // 3. renderActionButton(onClick, labelSlot, iconSlot, bordered, composer): Reddit's native ContentActionButton (Small).
    replaceSignedOutBridge(DETAILED, "renderActionButton", locals = 12) {
        """
            move-object/from16 v0, p0
            check-cast v0, $FUNCTION_0
            const/4 v1, 0x0
            move-object/from16 v2, p1
            check-cast v2, $FUNCTION_2
            move-object/from16 v3, p2
            check-cast v3, $FUNCTION_2
            const/4 v4, 0x0
            const/4 v5, 0x0
            sget-object v6, $ACTION_SIZE->Small:$ACTION_SIZE
            sget-object v7, $ACTION_APPEARANCE->Bordered:$ACTION_APPEARANCE
            if-nez p3, :appearance_ready
            sget-object v7, $ACTION_APPEARANCE->PlainWeak:$ACTION_APPEARANCE

            :appearance_ready
            const/4 v8, 0x0
            move-object/from16 v9, p4
            check-cast v9, $composerType
            const/4 v10, 0x0
            const/16 v11, 0x132
            if-nez v2, :has_label
            or-int/lit8 v11, v11, 0x4
            :has_label
            if-nez v3, :has_icon
            or-int/lit8 v11, v11, 0x8
            :has_icon
            invoke-static/range {v0 .. v11}, $actionButton
            return-void
        """
    }

    // 4. renderWidthSpacer(widthDp, composer) & renderWeightSpacer(composer)
    replaceSignedOutBridge(DETAILED, "renderWidthSpacer", locals = 2) {
        """
            sget-object v0, $modifierCompanionField
            invoke-static {v0, p0}, $widthCall
            move-result-object v0
            move-object v1, p1
            check-cast v1, $composerType
            invoke-static {v1, v0}, $spacerCall
            return-void
        """
    }

    replaceSignedOutBridge(DETAILED, "renderWeightSpacer", locals = 3) {
        """
            new-instance v0, $weightModifierType
            const/high16 v1, 0x3f800000
            const/4 v2, 0x1
            invoke-direct {v0, v1, v2}, $weightModifierCtor
            move-object v1, p0
            check-cast v1, $composerType
            invoke-static {v1, v0}, $spacerCall
            return-void
        """
    }

    // 5. renderComposeText(text, composer): Reddit's native Compose Text with 4 dp horizontal padding (matches Post Vote pill).
    replaceSignedOutBridge(DETAILED, "renderComposeText", locals = 25) {
        """
            sget-object v1, $modifierCompanionField
            const/high16 v2, 0x40800000
            const/4 v3, 0x0
            const/high16 v4, 0x40800000
            const/4 v5, 0x0
            const/16 v6, 0xa
            invoke-static/range {v1 .. v6}, $paddingCall
            move-result-object v1

            move-object/from16 v0, p0
            const-wide/16 v2, 0x0
            const-wide/16 v4, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            const-wide/16 v9, 0x0
            const/4 v11, 0x0
            const/4 v12, 0x0
            const-wide/16 v13, 0x0
            const/4 v15, 0x0
            const/16 v16, 0x0
            const/16 v17, 0x0
            const/16 v18, 0x0
            const/16 v19, 0x0
            const/16 v20, 0x0
            move-object/from16 v21, p1
            check-cast v21, $composerType
            const/16 v22, 0x0
            const/16 v23, 0x0
            const v24, 0x3fffc
            invoke-static/range {v0 .. v24}, $composeText
            return-void
        """
    }

    // 6. renderComposeIcon(resId, contentDesc, composer): Reddit's native Compose Icon inheriting LocalIconSize & LocalContentColor.
    replaceSignedOutBridge(DETAILED, "renderComposeIcon", locals = 9) {
        """
            new-instance v0, $iconType
            const-wide v1, 0x1400000014L
            const/4 v3, 0x0
            invoke-direct {v0, v1, v2, p0, v3}, $iconType-><init>(JIZ)V

            move-object v1, p1
            const/4 v2, 0x0
            const-wide/16 v3, 0x0
            const/4 v5, 0x0
            move-object v6, p2
            check-cast v6, $composerType
            const/4 v7, 0x0
            const/16 v8, 0x1c
            invoke-static/range {v0 .. v8}, $iconCall
            return-void
        """
    }

    // 7. Compose MutableState bridges for optimistic vote updates.
    installStateBridges(DETAILED, mutableStateOfCall)

    // 8. Reddit's own comment share sheet, plus the Save button it otherwise keeps for posts.
    val shareSheetFactory = ShareActionSheetFactoryFingerprint.originalMethod
    val openSheetCall = ShareCommentHandlerFingerprint.originalMethod.body.instructions.asSequence()
        .filter { it.opcode == Opcode.INVOKE_STATIC }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .first {
            it.parameterTypes.size == 3 &&
                it.parameterTypes[0] == "Landroid/content/Context;" &&
                it.parameterTypes[1] == "Lcom/reddit/screen/BaseScreen;" &&
                it.returnType == "V"
        }

    val sharedCommentCtor = Fingerprint(
        definingClass = SHAREABLE_COMMENT, name = "<init>", parameters = listOf(CARD_STRING, CARD_STRING, CARD_STRING),
    ).originalMethod
    val sharedCommentId = sharedCommentCtor.body.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .map { it as TwoRegisterInstruction }
        // The second argument sits two registers above the receiver.
        .single { it.registerA == it.registerB + 2 }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    replaceSignedOutBridge(DETAILED, "sharedCommentId", locals = 1) {
        """
            const/4 v0, 0x0
            instance-of v0, p0, $SHAREABLE_COMMENT
            if-eqz v0, :other
            check-cast p0, $SHAREABLE_COMMENT
            iget-object v0, p0, $sharedCommentId
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """
    }

    replaceSignedOutBridge(DETAILED, "openNativeShareSheet", locals = 11) {
        """
            new-instance v0, $SHAREABLE_COMMENT
            invoke-direct {v0, p1, p2, p3}, $SHAREABLE_COMMENT-><init>($CARD_STRING$CARD_STRING$CARD_STRING)V
            sget-object v1, $SHARE_ENTRY_POINT->PostDetail:$SHARE_ENTRY_POINT
            const/4 v2, 0x0
            const/4 v3, 0x0
            const/4 v4, 0x0
            sget-object v5, $SHARE_TRIGGER->ShareButton:$SHARE_TRIGGER
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            const/4 v9, 0x0
            const/16 v10, 0x71c
            invoke-static/range {v0 .. v10}, $shareSheetFactory
            move-result-object v0
            move-object v1, p0
            check-cast v1, Landroid/content/Context;
            const/4 v2, 0x0
            invoke-static {v1, v0, v2}, $openSheetCall
            const/4 v0, 0x1
            return v0
        """
    }
    hookShareSave()
}
