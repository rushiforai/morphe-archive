package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.isLegacyRedditBuild
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BADGES = "Lapp/tweakbox/extension/reddit/ActivityBadges;"

/**
 * Wires consistent right-aligned native Reddit Compose status icons ({@code icon_hide}, {@code icon_archive},
 * {@code icon_remove}, {@code icon_delete}) into both SDUI post card {@code CreditBar} headers (profile + subreddit
 * feeds) and profile comment metadata rows.
 */
internal fun installRecoveryBadges() {
    val rowMatch = SavedCommentMetadataRowFingerprint.match()
    val rowInsns = rowMatch.method.instructions.toList()
    val iconIdx = rowInsns.indexOfLast { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes.size == 8 && ref.returnType == "V" &&
            ref.parameterTypes[1] == "Ljava/lang/String;" && ref.parameterTypes[3] == "J"
    }
    require(iconIdx >= 0) { "Icon draw call not found in saved_comment_metadata_row" }
    val iconMethod = (rowInsns[iconIdx] as ReferenceInstruction).reference as MethodReference
    val iconSpecType = iconMethod.parameterTypes[0].toString()
    val modifierType = iconMethod.parameterTypes[2].toString()
    val composerType = iconMethod.parameterTypes[5].toString()

    // Right after the upvote Icon call, saved_comment_metadata_row calls Modifier.width(modifier, dp) + Spacer(composer, mod).
    val widthIdx = (iconIdx + 1 until rowInsns.size).first { i ->
        val ref = (rowInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes == listOf(modifierType, "F") && ref.returnType == modifierType
    }
    val widthMethod = (rowInsns[widthIdx] as ReferenceInstruction).reference as MethodReference
    val spacerIdx = (widthIdx + 1 until rowInsns.size).first { i ->
        val ref = (rowInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes == listOf(composerType, modifierType) && ref.returnType == "V"
    }
    val spacerMethod = (rowInsns[spacerIdx] as ReferenceInstruction).reference as MethodReference
    val tintReg = (rowInsns[iconIdx - 1] as TwoRegisterInstruction).registerB
    val modReg = (rowInsns[widthIdx] as FiveRegisterInstruction).registerC
    val modifierCompanionField = rowInsns.subList(0, iconIdx).last { insn ->
        insn.opcode == Opcode.SGET_OBJECT && (insn as OneRegisterInstruction).registerA == modReg
    }.let { (it as ReferenceInstruction).reference as FieldReference }

    val barMatch = if (isLegacyRedditBuild) {
        CreditBarComposableLegacyFingerprint.match()
    } else CreditBarComposableFingerprint.match()
    val tintMethod = CreditBarModerationTintFingerprint.match().originalMethod

    wireBadgeBridges(
        iconMethod = iconMethod,
        iconSpecType = iconSpecType,
        modifierType = modifierType,
        modifierCompanionField = modifierCompanionField,
        composerType = composerType,
        widthMethod = widthMethod,
        spacerMethod = spacerMethod,
        tintMethod = tintMethod,
    )
    hookCommentRowBadges(rowMatch.method, rowMatch.originalMethod, iconIdx, tintReg, modReg)
    hookPostCreditBarBadges(barMatch)
}

private fun wireBadgeBridges(
    iconMethod: MethodReference,
    iconSpecType: String,
    modifierType: String,
    modifierCompanionField: FieldReference,
    composerType: String,
    widthMethod: MethodReference,
    spacerMethod: MethodReference,
    tintMethod: MethodReference,
) {
    replaceSignedOutBridge(BADGES, "newIconSpec", locals = 2) {
        """
            new-instance v0, $iconSpecType
            const/4 v1, 0x0
            invoke-direct {v0, p0, p1, p2, v1}, $iconSpecType-><init>(JIZ)V
            return-object v0
        """
    }
    // renderRightAlignedCommentIcon(long packedSizeDp [p0,p1], int resId [p2], String desc [p3], long tint [p4,p5], Object modifier [p6], Object composer [p7])
    // Emits an 8dp spacer followed by a crisp 14dp Icon right after the comment score (avoids colliding with the subreddit name's weight(1f, fill=false)).
    replaceSignedOutBridge(BADGES, "renderRightAlignedCommentIcon", locals = 9) {
        """
            move-object/from16 v6, p7
            check-cast v6, $composerType
            move-object/from16 v2, p6
            check-cast v2, $modifierType
            const/high16 v0, 0x41000000
            invoke-static {v2, v0}, $widthMethod
            move-result-object v0
            invoke-static {v6, v0}, $spacerMethod
            new-instance v0, $iconSpecType
            const/4 v1, 0x0
            invoke-direct {v0, p0, p1, p2, v1}, $iconSpecType-><init>(JIZ)V
            move-object/from16 v1, p3
            const/high16 v3, 0x41600000
            invoke-static {v2, v3}, $widthMethod
            move-result-object v2
            move-wide/from16 v3, p4
            const/4 v5, 0x0
            const/4 v7, 0x0
            const/16 v8, 0x10
            invoke-static/range {v0 .. v8}, $iconMethod
            return-void
        """
    }
    // renderTrailingPostIcon(long packedSizeDp [p0,p1], int resId [p2], String desc [p3], Object composer [p4])
    // Emits a crisp 14dp Icon in Reddit's light/dark secondary tint followed by an 8dp spacer inside CreditBar Row.
    replaceSignedOutBridge(BADGES, "renderTrailingPostIcon", locals = 9) {
        """
            move-object/from16 v6, p4
            check-cast v6, $composerType
            sget-object v0, $MOD_STATUS->Archived:$MOD_STATUS
            sget-object v1, $CREDIT_BAR_APPEARANCE->Standard:$CREDIT_BAR_APPEARANCE
            invoke-static {v0, v1, v6}, $tintMethod
            move-result-wide v3
            sget-object v2, $modifierCompanionField
            const/high16 v0, 0x41600000
            invoke-static {v2, v0}, $widthMethod
            move-result-object v2
            new-instance v0, $iconSpecType
            const/4 v1, 0x0
            invoke-direct {v0, p0, p1, p2, v1}, $iconSpecType-><init>(JIZ)V
            move-object/from16 v1, p3
            const/4 v5, 0x0
            const/4 v7, 0x0
            const/16 v8, 0x10
            invoke-static/range {v0 .. v8}, $iconMethod
            sget-object v2, $modifierCompanionField
            const/high16 v0, 0x41000000
            invoke-static {v2, v0}, $widthMethod
            move-result-object v0
            invoke-static {v6, v0}, $spacerMethod
            return-void
        """
    }
}

private fun hookCommentRowBadges(
    rowMethod: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    rowOriginal: MethodReference,
    iconIdx: Int,
    tintReg: Int,
    modReg: Int,
) {
    // 1. Inside saved_comment_metadata_row, draw the right-aligned badge right before the Row scope closes.
    val instructions = rowMethod.instructions.toList()
    val endRowIdx = (iconIdx + 1 until instructions.size).first { i ->
        val insn = instructions[i]
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ((insn as ReferenceInstruction).reference as MethodReference).parameterTypes == listOf("Z")
    }
    rowMethod.addInstructions(
        endRowIdx - 1,
        """
            move-object/from16 v2, p2
            move-wide/from16 v3, v$tintReg
            move-object/from16 v5, v$modReg
            invoke-static {v2, v3, v4, v5}, $BADGES->renderCommentBadge(Ljava/lang/Object;JLjava/lang/Object;)V
        """.trimIndent(),
    )

    // 2. Inside saved_comment_section_layout, wrap the metadata row call with enterComment(this) / exitComment().
    val sectionMatch = SavedCommentSectionFingerprint.match()
    val sectionMethod = sectionMatch.method
    val sectionInsns = sectionMethod.instructions.toList()
    val callIdx = sectionInsns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == rowOriginal.definingClass && ref.name == rowOriginal.name &&
            ref.parameterTypes == rowOriginal.parameterTypes
    }
    require(callIdx >= 0) { "saved_comment_metadata_row call not found in saved_comment_section_layout" }
    val ctor = sectionMatch.classDef.methods.single {
        it.name == "<init>" && it.parameterTypes.size == 3 &&
            it.parameterTypes[1] == "Ljava/lang/String;" && it.parameterTypes[2] == "Ljava/lang/String;"
    }
    val commentIdField = ctor.body.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .last()
        .let { (it as ReferenceInstruction).reference as FieldReference }
    replaceSignedOutBridge(BADGES, "enterComment", locals = 1) {
        """
            check-cast p0, ${commentIdField.definingClass}
            iget-object v0, p0, $commentIdField
            invoke-static {v0}, $BADGES->setCommentId(Ljava/lang/Object;)V
            return-void
        """
    }
    sectionMethod.addInstruction(callIdx + 1, "invoke-static {}, $BADGES->exitComment()V")
    sectionMethod.addInstruction(callIdx, "invoke-static/range {p0 .. p0}, $BADGES->enterComment(Ljava/lang/Object;)V")
}

private fun hookPostCreditBarBadges(barMatch: app.morphe.patcher.Match) {
    // 1. In SDUI feed CreditBar wrapper (shared by Profile Posts & Subreddit Feeds), wrap the CreditBar call with enterPost(this) / exitPost().
    val wrapperMatch = FeedCreditBarWrapperFingerprint.match()
    val wrapperMethod = wrapperMatch.method
    val wrapperInsns = wrapperMethod.instructions.toList()
    val wrapperClass = wrapperMatch.classDef
    // First constructor parameter is the MetadataCell domain model exposing getLinkId().
    val wrapperCtor = wrapperClass.methods.first { it.name == "<init>" && it.parameterTypes.size >= 4 }
    val modelType = wrapperCtor.parameterTypes[0].toString()
    val modelField = wrapperCtor.body.instructions
        .first { it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == modelType }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    val getLinkId = Fingerprint(
        definingClass = modelType,
        name = "getLinkId",
        parameters = emptyList(),
        returnType = "Ljava/lang/String;",
    ).originalMethod
    val feed = wrapperClass.instanceFields.single { it.type == "Lcom/reddit/feeds/data/FeedType;" }
    replaceSignedOutBridge(BADGES, "enterPost", locals = 2) {
        """
            check-cast p0, ${modelField.definingClass}
            iget-object v0, p0, $modelField
            if-eqz v0, :null_post
            invoke-virtual {v0}, $getLinkId
            move-result-object v0
            iget-object v1, p0, $feed
            invoke-static {v0, v1}, $BADGES->setPostId(Ljava/lang/Object;Ljava/lang/Enum;)V
            :null_post
            return-void
        """
    }
    val renderCallIdx = wrapperInsns.indexOfLast { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.returnType == "V" && ref.parameterTypes.contains(CREDIT_BAR_ACTION_PLACEMENT)
    }
    require(renderCallIdx >= 0) { "CreditBar draw call not found in FeedCreditBarWrapper" }
    wrapperMethod.addInstruction(renderCallIdx + 1, "invoke-static {}, $BADGES->exitPost()V")
    wrapperMethod.addInstruction(renderCallIdx, "invoke-static/range {p0 .. p0}, $BADGES->enterPost(Ljava/lang/Object;)V")

    // 2. Inside "Credit Bar" Row (CreditBarComposableFingerprint), draw the trailing-right post icon right after the weighted center column call.
    val barMethod = barMatch.method
    // The composer precedes the two trailing Compose change masks in both signatures.
    val center = barMatch.instructionMatches.first()
    val call = center.instruction as RegisterRangeInstruction
    val composer = call.startRegister + call.registerCount - 3
    barMethod.addInstruction(
        center.index + 1,
        "invoke-static/range {v$composer .. v$composer}, $BADGES->renderPostBadge(Ljava/lang/Object;)V",
    )
}
