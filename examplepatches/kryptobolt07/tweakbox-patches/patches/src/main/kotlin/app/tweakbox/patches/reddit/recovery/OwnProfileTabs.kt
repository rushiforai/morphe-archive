package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val OWN_LISTS = "Lapp/tweakbox/extension/reddit/OwnProfileLists;"
private const val PANE_NAME = "Lcom/reddit/profile/analytics/ProfileAnalyticsConstants\$PaneName;"
private const val PROFILE_VM = "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel;"
private const val PROFILE_PAGER_FLOW =
    "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel\$subscribeGenerateLoadedState\$profilePagerFlow\$1;"
private const val PROFILE_PAGER_SCREEN_FACTORY =
    "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel\$generateProfilePagerUiModel\$1;"
/**
 * Reddit's pager composable (its class and name are renamed per build): pager state, a layout, the page key lambda,
 * three flags, the beyond-bounds page count, three more flags, the page content, a callback, the composer and the
 * Compose changed flags.
 */
private val COMPOSE_PAGER_PARAMETERS = listOf(
    "L", "L", "Lkotlin/jvm/functions/Function1;", "Z", "Z", "I", "Z", "Z", "Z",
    "Lkotlin/jvm/functions/Function2;", "Lkotlin/jvm/functions/Function1;", "L", "I", "I",
)
internal const val BASE_SCREEN = "Lcom/reddit/screen/BaseScreen;"
internal const val HISTORY_STRING = "Ljava/lang/String;"
internal const val PAGER_OBJECT = "Ljava/lang/Object;"

private data class ProfileTabClasses(
    val tabBaseType: String,
    val paneNameField: FieldReference,
    val aboutTabType: String,
)

private object EntitiesTabInitFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(HISTORY_STRING),
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = PANE_NAME, name = "PROFILE_ENTITIES_TAB"),
    ),
)

private object AboutTabClinitFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = PANE_NAME, name = "PROFILE_ABOUT_TAB"),
    ),
)

private object HistoryTabClinitFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = PANE_NAME, name = "PROFILE_HISTORY_TAB"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, definingClass = "this"),
    ),
)

private object PagerUiModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = HISTORY_STRING,
    filters = listOf(
        string("ProfileScreenPagerUiModel(username="),
        string(", tabTypes="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(4)),
    ),
)

/**
 * Adds native own-profile tabs for Hidden, Upvoted, and Downvoted backed by isolated
 * {@code HistoryFeedScreen} instances pinned to their respective {@code SortType}.
 */
internal fun installOwnProfileTabs() {
    val tabs = wireTabConstructorAndEquality()
    wirePagerKeyAndBeyondBounds(tabs)
    wireProfilePagerFlow(tabs)
    wirePagerScreenFactory(tabs)
    installAboutTab()
}

private fun wireTabConstructorAndEquality(): ProfileTabClasses {
    val entitiesMatch = EntitiesTabInitFingerprint.match()
    val entitiesClass = entitiesMatch.classDef
    val entitiesInsns = entitiesMatch.method.body.instructions

    val textWrapperType = entitiesInsns
        .first { it.opcode == Opcode.NEW_INSTANCE }
        .let { ((it as ReferenceInstruction).reference as TypeReference).type }
    val textWrapperInit = entitiesInsns
        .first {
            it.opcode == Opcode.INVOKE_DIRECT &&
                ((it as ReferenceInstruction).reference as MethodReference).definingClass == textWrapperType
        }
        .let { (it as ReferenceInstruction).reference as MethodReference }
    val baseInit = entitiesInsns
        .first {
            it.opcode == Opcode.INVOKE_DIRECT &&
                ((it as ReferenceInstruction).reference as MethodReference).parameterTypes.size == 2
        }
        .let { (it as ReferenceInstruction).reference as MethodReference }
    val tabBaseType = baseInit.definingClass
    val labelField = entitiesInsns
        .first { it.opcode == Opcode.IPUT_OBJECT }
        .let { (it as ReferenceInstruction).reference as FieldReference }

    val baseInitMatch = Fingerprint(
        definingClass = tabBaseType,
        name = "<init>",
        parameters = baseInit.parameterTypes.map { it.toString() },
        returnType = "V",
    ).match()
    val paneNameField = baseInitMatch.method.body.instructions
        .first {
            it.opcode == Opcode.IPUT_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == HISTORY_STRING
        }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    val paneNameDef = baseInitMatch.classDef.fields.single {
        it.name == paneNameField.name && it.type == paneNameField.type
    }
    check(AccessFlags.PUBLIC.isSet(paneNameDef.accessFlags)) { "$paneNameDef is not public" }

    // Add 2-arg constructor <init>(String label, String paneName) on the Entities tab class.
    val twoArgParams = listOf(
        ImmutableMethodParameter(HISTORY_STRING, null, null),
        ImmutableMethodParameter(HISTORY_STRING, null, null),
    )
    if (entitiesClass.methods.none { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf(HISTORY_STRING, HISTORY_STRING) }) {
        val ctor = MutableMethod(
            ImmutableMethod(
                entitiesClass.type,
                "<init>",
                twoArgParams,
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                MutableMethodImplementation(4), // v0, p0, p1, p2
            ),
        )
        ctor.addInstructions(
            0,
            """
                new-instance v0, $textWrapperType
                invoke-direct {v0, p1}, $textWrapperInit
                invoke-direct {p0, v0, p2}, $baseInit
                iput-object p1, p0, $labelField
                return-void
            """.trimIndent(),
        )
        entitiesClass.methods.add(ctor)
    }

    // Compare paneName in equals so custom tabs never collide with the Entities tab.
    val equalsMatch = Fingerprint(
        definingClass = entitiesClass.type,
        name = "equals",
        parameters = listOf(PAGER_OBJECT),
        returnType = "Z",
    ).match()
    val equalsMethod = equalsMatch.method
    val equalsInsns = equalsMethod.body.instructions
    val checkCastIndex = equalsInsns.indexOfFirst {
        it.opcode == Opcode.CHECK_CAST &&
            ((it as ReferenceInstruction).reference as TypeReference).type == entitiesClass.type
    }
    check(checkCastIndex >= 0) { "Missing check-cast in ${entitiesClass.type}->equals" }
    val otherReg = (equalsInsns[checkCastIndex] as OneRegisterInstruction).registerA
    val selfReg = equalsMethod.body.registerCount - 2
    check(selfReg < 16 && otherReg < 16)
    equalsMethod.addInstructions(
        checkCastIndex + 1,
        """
            iget-object v1, v$selfReg, $paneNameField
            iget-object v2, v$otherReg, $paneNameField
            invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :tweakbox_same_pane
            const/4 v2, 0x0
            return v2
            :tweakbox_same_pane
            const/4 v2, 0x0
        """.trimIndent(),
    )

    // Keep hashCode consistent with equals.
    val hashMatch = Fingerprint(
        definingClass = entitiesClass.type,
        name = "hashCode",
        parameters = emptyList(),
        returnType = "I",
    ).match()
    val originalHash = hashMatch.method
    val newHash = MutableMethod(
        ImmutableMethod(
            entitiesClass.type,
            "hashCode",
            emptyList(),
            "I",
            originalHash.accessFlags,
            originalHash.annotations,
            originalHash.hiddenApiRestrictions,
            MutableMethodImplementation(3), // v0, v1, p0
        ),
    )
    newHash.addInstructions(
        0,
        """
            iget-object v0, p0, $labelField
            invoke-virtual {v0}, Ljava/lang/String;->hashCode()I
            move-result v0
            mul-int/lit8 v0, v0, 0x1f
            iget-object v1, p0, $paneNameField
            if-eqz v1, :tweakbox_null_pane
            invoke-virtual {v1}, Ljava/lang/String;->hashCode()I
            move-result v1
            goto :tweakbox_add_pane
            :tweakbox_null_pane
            const/4 v1, 0x0
            :tweakbox_add_pane
            add-int/2addr v0, v1
            return v0
        """.trimIndent(),
    )
    entitiesClass.methods.remove(originalHash)
    entitiesClass.methods.add(newHash)

    replaceSignedOutBridge(OWN_LISTS, "newTab", locals = 1) {
        """
            new-instance v0, ${entitiesClass.type}
            invoke-direct {v0, p0, p1}, ${entitiesClass.type}-><init>($HISTORY_STRING$HISTORY_STRING)V
            return-object v0
        """
    }

    replaceSignedOutBridge(OWN_LISTS, "paneName", locals = 1) {
        """
            check-cast p0, $tabBaseType
            iget-object v0, p0, $paneNameField
            return-object v0
        """
    }

    // Reddit's pager opens the History screen for this tab. Only the server flag keeps it out of the tab list.
    val historyTab = HistoryTabClinitFingerprint.match()
        .instructionMatches[1].getInstruction<ReferenceInstruction>().reference as FieldReference
    replaceSignedOutBridge(OWN_LISTS, "historyTab", locals = 1) {
        """
            sget-object v0, $historyTab
            return-object v0
        """
    }

    val aboutTabType = AboutTabClinitFingerprint.match().classDef.type
    return ProfileTabClasses(tabBaseType, paneNameField, aboutTabType)
}

private fun wirePagerKeyAndBeyondBounds(tabs: ProfileTabClasses) {
    val uiModelMatch = PagerUiModelToStringFingerprint.match()
    val uiModelType = uiModelMatch.classDef.type
    val tabListField = (uiModelMatch.instructionMatches[2].instruction as ReferenceInstruction).reference as FieldReference

    // Replace HorizontalPager key computation (class simpleName) with the tab base paneName field.
    val keyMatch = Fingerprint(
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = uiModelType, type = tabListField.type),
            methodCall(definingClass = "Ljava/util/List;", name = "get"),
            methodCall(definingClass = "Lkotlin/jvm/internal/Reflection;", name = "getOrCreateKotlinClass"),
        ),
    ).match()
    val keyMethod = keyMatch.method
    val keyInsns = keyMethod.body.instructions
    val kotlinClassIndex = keyMatch.instructionMatches[2].index
    val getClassIndex = (kotlinClassIndex - 1 downTo 0).first {
        keyInsns[it].opcode == Opcode.INVOKE_VIRTUAL &&
            ((keyInsns[it] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == PAGER_OBJECT && ref.name == "getClass"
            }
    }
    val tabReg = (keyInsns[getClassIndex] as FiveRegisterInstruction).registerC
    check(tabReg < 16)
    val returnIndex = (kotlinClassIndex + 1 until keyInsns.size).first {
        keyInsns[it].opcode == Opcode.RETURN_OBJECT
    }
    // Remove instructions from getClassIndex + 1 through returnIndex (leaving getClassIndex as anchor).
    for (idx in returnIndex downTo getClassIndex + 1) {
        keyMethod.removeInstruction(idx)
    }
    keyMethod.replaceInstruction(getClassIndex, "check-cast v$tabReg, ${tabs.tabBaseType}")
    keyMethod.addInstructions(
        getClassIndex + 1,
        """
            iget-object v$tabReg, v$tabReg, ${tabs.paneNameField}
            return-object v$tabReg
        """.trimIndent(),
    )

    // Reddit keeps every tab alive (beyondBoundsPageCount = size - 1), and its pages rely on that. Keep it so up to
    // the five tabs Reddit makes itself. With our extra tabs keep one neighbour, or every list would load at once.
    val pagerMatch = Fingerprint(
        filters = listOf(
            methodCall(definingClass = keyMatch.classDef.type, name = "<init>"),
            methodCall(parameters = COMPOSE_PAGER_PARAMETERS, returnType = "V"),
        ),
    ).match()
    val pagerMethod = pagerMatch.method
    val pagerInsns = pagerMethod.body.instructions
    val keyInitIndex = pagerMatch.instructionMatches[0].index
    val addIndex = (keyInitIndex - 1 downTo 0).first { index ->
        val insn = pagerInsns[index]
        insn.opcode == Opcode.ADD_INT_LIT8 && (insn as NarrowLiteralInstruction).narrowLiteral == -1
    }
    val addInsn = pagerInsns[addIndex] as TwoRegisterInstruction
    val destReg = addInsn.registerA
    val srcReg = addInsn.registerB
    check(srcReg < 16) { "Expected low register for tab count at index $addIndex" }

    // Find a low register overwritten before being read right after addIndex (e.g. v2 before move-result).
    val scratchReg = findDeadLowRegister(pagerInsns, addIndex + 1, limit = 8)
    pagerMethod.replaceInstruction(addIndex, "const/4 v$scratchReg, 0x5")
    pagerMethod.addInstructions(
        addIndex + 1,
        """
            if-le v$srcReg, v$scratchReg, :tweakbox_keep_beyond
            const/4 v$scratchReg, 0x2
            move v$srcReg, v$scratchReg
            :tweakbox_keep_beyond
            add-int/lit8 v$destReg, v$srcReg, -0x1
        """.trimIndent(),
    )
}

private fun findDeadLowRegister(
    insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    startIndex: Int,
    limit: Int,
): Int {
    val end = minOf(insns.size, startIndex + limit)
    for (candidate in 0 until 16) {
        var readBeforeWrite = false
        var written = false
        for (i in startIndex until end) {
            val insn = insns[i]
            if (insn.opcode == Opcode.MOVE_RESULT && (insn as OneRegisterInstruction).registerA == candidate) {
                written = true
                break
            }
            if (readsRegister(insn, candidate)) {
                readBeforeWrite = true
                break
            }
        }
        if (written && !readBeforeWrite) return candidate
    }
    error("No dead low register found after index $startIndex")
}

private fun readsRegister(
    insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
    reg: Int,
): Boolean = when (insn) {
    is FiveRegisterInstruction -> {
        val count = insn.registerCount
        (count >= 1 && insn.registerC == reg) ||
            (count >= 2 && insn.registerD == reg) ||
            (count >= 3 && insn.registerE == reg) ||
            (count >= 4 && insn.registerF == reg) ||
            (count >= 5 && insn.registerG == reg)
    }
    is TwoRegisterInstruction -> insn.registerB == reg
    is OneRegisterInstruction -> insn.opcode != Opcode.MOVE_RESULT &&
        insn.opcode != Opcode.MOVE_RESULT_OBJECT &&
        insn.opcode != Opcode.MOVE_RESULT_WIDE &&
        insn.registerA == reg
    else -> false
}

private fun wireProfilePagerFlow(tabs: ProfileTabClasses) {
    val match = Fingerprint(
        definingClass = PROFILE_PAGER_FLOW,
        name = "invokeSuspend",
        parameters = listOf(PAGER_OBJECT),
        returnType = PAGER_OBJECT,
        filters = listOf(
            methodCall(definingClass = PROFILE_VM, returnType = "Z", parameters = emptyList()),
            fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = tabs.aboutTabType, type = tabs.aboutTabType),
        ),
    ).match()
    val method = match.method
    val insns = method.body.instructions
    val isOwnRef = match.instructionMatches[0].getMethodCalled()
    val aboutSgetIndex = match.instructionMatches[1].index

    val listBuildIndex = insns.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == "Lkotlin/collections/builders/ListBuilder;" && ref.name == "build"
            }
    }
    check(listBuildIndex >= 0) { "Missing ListBuilder.build() in $PROFILE_PAGER_FLOW" }
    val listReg = (insns[listBuildIndex] as FiveRegisterInstruction).registerC
    check(listReg < 16)

    // The immutable-list conversion immediately after build() writes into a register unused before that point.
    val toImmutableIndex = ((listBuildIndex + 1) until insns.size).first {
        insns[it].opcode == Opcode.INVOKE_STATIC
    }
    val saveRegIndex = toImmutableIndex + 1
    val saveReg = (insns[saveRegIndex] as OneRegisterInstruction).registerA
    check(saveReg < 16 && insns[saveRegIndex].opcode == Opcode.MOVE_RESULT_OBJECT) {
        "Unexpected register slot for immutable list conversion in $PROFILE_PAGER_FLOW"
    }

    // Second own-profile check (before History) guards every path into About.
    val ownCalls = insns.indices.filter {
        insns[it].opcode == Opcode.INVOKE_VIRTUAL &&
            ((insns[it] as ReferenceInstruction).reference as MethodReference) == isOwnRef
    }
    check(ownCalls.size >= 2) { "Expected two own-profile checks in $PROFILE_PAGER_FLOW" }
    val secondOwnMoveIndex = ownCalls.last() + 1
    val ownFlagReg = (insns[secondOwnMoveIndex] as OneRegisterInstruction).registerA
    check(ownFlagReg < 16 && insns[secondOwnMoveIndex].opcode == Opcode.MOVE_RESULT)

    // After the final About append, the complete mutable pager still has its own-profile flag.
    check(aboutSgetIndex < listBuildIndex && saveReg != listReg)
    method.addInstruction(
        listBuildIndex,
        "invoke-static {v$listReg, v$saveReg}, $OWN_LISTS->arrangeTabs(Ljava/util/List;Z)V",
    )
    method.addInstruction(secondOwnMoveIndex + 1, "move v$saveReg, v$ownFlagReg")
}

private fun wirePagerScreenFactory(tabs: ProfileTabClasses) {
    val match = Fingerprint(
        definingClass = PROFILE_PAGER_SCREEN_FACTORY,
        parameters = listOf(HISTORY_STRING, HISTORY_STRING, tabs.tabBaseType),
        returnType = BASE_SCREEN,
    ).match()
    val method = match.method
    val tabReg = method.body.registerCount - 1 // p3 (tab)
    val scratch = 1 // v1 is unused at entry before instance-of check
    check(tabReg < 16)
    method.addInstructions(
        0,
        """
            iget-object v$scratch, v$tabReg, ${tabs.paneNameField}
            invoke-static {v$scratch}, $OWN_LISTS->createPinnedScreen($HISTORY_STRING)$PAGER_OBJECT
            move-result-object v$scratch
            if-eqz v$scratch, :tweakbox_not_custom_tab
            check-cast v$scratch, $BASE_SCREEN
            return-object v$scratch
            :tweakbox_not_custom_tab
            nop
        """.trimIndent(),
    )
}
