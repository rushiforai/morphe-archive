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
import app.morphe.patcher.util.smali.ExternalLabel
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction

private const val OWN_LISTS = "Lapp/tweakbox/extension/reddit/OwnProfileLists;"
private const val PANE_NAME = "Lcom/reddit/profile/analytics/ProfileAnalyticsConstants\$PaneName;"
private const val PROFILE_VM = "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel;"
private const val PROFILE_PAGER_FLOW =
    "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel\$subscribeGenerateLoadedState\$profilePagerFlow\$1;"
private const val PROFILE_PAGER_SCREEN_FACTORY =
    "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel\$generateProfilePagerUiModel\$1;"
private const val COMPOSE_PAGER = "Lcom/reddit/ui/compose/pager/a;"
private const val BASE_SCREEN = "Lcom/reddit/screen/BaseScreen;"
private const val HISTORY_SCREEN = "Lcom/reddit/feeds/history/impl/screen/HistoryFeedScreen;"
private const val LISTING_TYPE = "Lcom/reddit/listing/common/ListingType;"
private const val HISTORY_SORT_TYPE = "Lcom/reddit/listing/model/sort/SortType;"
private const val SORT_TIME_FRAME = "Lcom/reddit/listing/model/sort/SortTimeFrame;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

private data class ProfileTabClasses(
    val tabBaseType: String,
    val paneNameField: FieldReference,
    val aboutTabType: String,
)

private object EntitiesTabInitFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(STRING),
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

private object PagerUiModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    filters = listOf(
        string("ProfileScreenPagerUiModel(username="),
        string(", tabTypes="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(4)),
    ),
)

private object HistorySortHeaderFingerprint : Fingerprint(
    strings = listOf("history_sort_header"),
)

private object HistoryScreenComposeFingerprint : Fingerprint(
    strings = listOf("history_screen_surface"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = HISTORY_SCREEN),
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
    wireHistoryPinnedScreen()
}

private fun wireTabConstructorAndEquality(): ProfileTabClasses {
    val entitiesMatch = EntitiesTabInitFingerprint.match()
    val entitiesClass = entitiesMatch.classDef
    val entitiesInsns = entitiesMatch.method.implementation!!.instructions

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
    val paneNameField = baseInitMatch.method.implementation!!.instructions
        .first {
            it.opcode == Opcode.IPUT_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == STRING
        }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    val paneNameDef = baseInitMatch.classDef.fields.single {
        it.name == paneNameField.name && it.type == paneNameField.type
    }
    check(AccessFlags.PUBLIC.isSet(paneNameDef.accessFlags)) { "$paneNameDef is not public" }

    // Add 2-arg constructor <init>(String label, String paneName) on j080.
    val twoArgParams = listOf(
        ImmutableMethodParameter(STRING, null, null),
        ImmutableMethodParameter(STRING, null, null),
    )
    if (entitiesClass.methods.none { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf(STRING, STRING) }) {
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

    // Compare paneName (n080.b) in j080.equals so custom tabs never collide with Entities tab.
    val equalsMatch = Fingerprint(
        definingClass = entitiesClass.type,
        name = "equals",
        parameters = listOf(OBJECT),
        returnType = "Z",
    ).match()
    val equalsMethod = equalsMatch.method
    val equalsInsns = equalsMethod.implementation!!.instructions
    val checkCastIndex = equalsInsns.indexOfFirst {
        it.opcode == Opcode.CHECK_CAST &&
            ((it as ReferenceInstruction).reference as TypeReference).type == entitiesClass.type
    }
    check(checkCastIndex >= 0) { "Missing check-cast in ${entitiesClass.type}->equals" }
    val otherReg = (equalsInsns[checkCastIndex] as OneRegisterInstruction).registerA
    val selfReg = equalsMethod.implementation!!.registerCount - 2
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

    // Keep j080.hashCode consistent with equals.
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
            invoke-direct {v0, p0, p1}, ${entitiesClass.type}-><init>($STRING$STRING)V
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

    val aboutTabType = AboutTabClinitFingerprint.match().classDef.type
    return ProfileTabClasses(tabBaseType, paneNameField, aboutTabType)
}

private fun wirePagerKeyAndBeyondBounds(tabs: ProfileTabClasses) {
    val uiModelMatch = PagerUiModelToStringFingerprint.match()
    val uiModelType = uiModelMatch.classDef.type
    val tabListField = (uiModelMatch.instructionMatches[2].instruction as ReferenceInstruction).reference as FieldReference

    // Replace HorizontalPager key computation (class simpleName) with n080.b (paneName).
    val keyMatch = Fingerprint(
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = uiModelType, type = tabListField.type),
            methodCall(definingClass = "Ljava/util/List;", name = "get"),
            methodCall(definingClass = "Lkotlin/jvm/internal/Reflection;", name = "getOrCreateKotlinClass"),
        ),
    ).match()
    val keyMethod = keyMatch.method
    val keyInsns = keyMethod.implementation!!.instructions
    val kotlinClassIndex = keyMatch.instructionMatches[2].index
    val getClassIndex = (kotlinClassIndex - 1 downTo 0).first {
        keyInsns[it].opcode == Opcode.INVOKE_VIRTUAL &&
            ((keyInsns[it] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == OBJECT && ref.name == "getClass"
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

    // Cap HorizontalPager beyondBoundsPageCount = min(size - 1, 1) to avoid eager fetching.
    val pagerMatch = Fingerprint(
        filters = listOf(
            methodCall(definingClass = keyMatch.classDef.type, name = "<init>"),
            methodCall(definingClass = COMPOSE_PAGER, name = "a"),
        ),
    ).match()
    val pagerMethod = pagerMatch.method
    val pagerInsns = pagerMethod.implementation!!.instructions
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
    pagerMethod.replaceInstruction(addIndex, "const/4 v$scratchReg, 0x2")
    pagerMethod.addInstructions(
        addIndex + 1,
        """
            if-le v$srcReg, v$scratchReg, :tweakbox_keep_beyond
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
        parameters = listOf(OBJECT),
        returnType = OBJECT,
        filters = listOf(
            methodCall(definingClass = PROFILE_VM, returnType = "Z", parameters = emptyList()),
            fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = tabs.aboutTabType, type = tabs.aboutTabType),
        ),
    ).match()
    val method = match.method
    val insns = method.implementation!!.instructions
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

    // Second vm.Z() call (before History) guards every path into About (:cond_2).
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
        parameters = listOf(STRING, STRING, tabs.tabBaseType),
        returnType = BASE_SCREEN,
    ).match()
    val method = match.method
    val tabReg = method.implementation!!.registerCount - 1 // p3 (tab)
    val scratch = 1 // v1 is unused at entry before instance-of check
    check(tabReg < 16)
    method.addInstructions(
        0,
        """
            iget-object v$scratch, v$tabReg, ${tabs.paneNameField}
            invoke-static {v$scratch}, $OWN_LISTS->createPinnedScreen($STRING)$OBJECT
            move-result-object v$scratch
            if-eqz v$scratch, :tweakbox_not_custom_tab
            check-cast v$scratch, $BASE_SCREEN
            return-object v$scratch
            :tweakbox_not_custom_tab
            nop
        """.trimIndent(),
    )
}

private fun wireHistoryPinnedScreen() {
    val historyCtorMatch = Fingerprint(
        definingClass = HISTORY_SCREEN,
        name = "<init>",
        parameters = emptyList(),
        returnType = "V",
    ).match()
    val historyClass = historyCtorMatch.classDef
    val origImpl = historyCtorMatch.method.implementation!!

    // Add <init>(Bundle) cloning native field initializers (b1, d1, k1) with p1 passed to super(Bundle).
    if (historyClass.methods.none { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf(BUNDLE) }) {
        val origCount = origImpl.registerCount // locals + p0
        val newImpl = MutableMethodImplementation(
            ImmutableMethodImplementation(
                origCount + 1, // locals + p0 + p1
                origImpl.instructions.map { ImmutableInstruction.of(it) },
                emptyList(),
                emptyList(),
            ),
        )
        val ctor = MutableMethod(
            ImmutableMethod(
                HISTORY_SCREEN,
                "<init>",
                listOf(ImmutableMethodParameter(BUNDLE, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                newImpl,
            ),
        )
        val p1Reg = origCount
        val v0Reg = (origImpl.instructions[0] as OneRegisterInstruction).registerA
        ctor.replaceInstruction(0, "move-object/from16 v$v0Reg, v$p1Reg")
        historyClass.methods.add(ctor)
    }

    val argsField = findBundleFieldInHierarchy(historyClass.type)
    check(AccessFlags.PUBLIC.isSet(argsField.accessFlags)) { "$argsField is not public" }

    replaceSignedOutBridge(OWN_LISTS, "newHistoryScreen", locals = 1) {
        """
            new-instance v0, $HISTORY_SCREEN
            invoke-direct {v0, p0}, $HISTORY_SCREEN-><init>($BUNDLE)V
            return-object v0
        """
    }
    replaceSignedOutBridge(OWN_LISTS, "screenArgs", locals = 1) {
        """
            instance-of v0, p0, $HISTORY_SCREEN
            if-eqz v0, :tweakbox_not_history
            check-cast p0, $HISTORY_SCREEN
            iget-object v0, p0, $argsField
            return-object v0
            :tweakbox_not_history
            const/4 v0, 0x0
            return-object v0
        """
    }

    // Discover HistoryFeedPagingDataSource and SortState (x1j0) via "history_sort_header".
    val dataMatch = HistorySortHeaderFingerprint.match()
    val dataMethod = dataMatch.method
    val dataInsns = dataMethod.implementation!!.instructions
    val dataSourceType = dataMatch.classDef.type
    val sortHeaderIndex = dataInsns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.StringReference)
                .string == "history_sort_header"
    }
    check(sortHeaderIndex > 0)
    val headerNewIndex = (sortHeaderIndex - 1 downTo 0).first { dataInsns[it].opcode == Opcode.NEW_INSTANCE }
    val headerNewInsn = dataInsns[headerNewIndex]
    val headerReg = (headerNewInsn as OneRegisterInstruction).registerA
    val headerType = ((headerNewInsn as ReferenceInstruction).reference as TypeReference).type
    val sortFieldAccessIndex = (sortHeaderIndex + 1 until dataInsns.size).first {
        dataInsns[it].opcode == Opcode.IGET_OBJECT &&
            ((dataInsns[it] as ReferenceInstruction).reference as FieldReference).type == HISTORY_SORT_TYPE
    }
    val sortStateField = (dataInsns[sortFieldAccessIndex] as ReferenceInstruction).reference as FieldReference
    val sortStateType = sortStateField.definingClass
    val flagFieldAccess = ((headerNewIndex + 1) until sortFieldAccessIndex).first {
        dataInsns[it].opcode == Opcode.IGET_OBJECT &&
            ((dataInsns[it] as ReferenceInstruction).reference as FieldReference).definingClass == dataSourceType
    }.let { dataInsns[it] as TwoRegisterInstruction }
    val dataBoolReg = flagFieldAccess.registerA
    val dataSelfReg = flagFieldAccess.registerB
    check(dataSelfReg < 16 && dataBoolReg < 16 && headerReg < 16)

    // Discover History sort provider (b2f) and wire overrideSortState / makeSortState.
    val sortProviderMatch = Fingerprint(
        parameters = emptyList(),
        returnType = sortStateType,
        filters = listOf(
            fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = LISTING_TYPE, name = "HISTORY"),
        ),
    ).match()
    val sortProviderType = sortProviderMatch.classDef.type
    val sortProviderMethod = sortProviderMatch.method

    replaceSignedOutBridge(OWN_LISTS, "makeSortState", locals = 3) {
        """
            invoke-static {p0}, $HISTORY_SORT_TYPE->valueOf($STRING)$HISTORY_SORT_TYPE
            move-result-object v0
            new-instance v1, $sortStateType
            const/4 v2, 0x0
            invoke-direct {v1, v0, v2}, $sortStateType-><init>($HISTORY_SORT_TYPE$SORT_TIME_FRAME)V
            return-object v1
        """
    }
    sortProviderMethod.addInstructions(
        0,
        """
            invoke-static {p0}, $OWN_LISTS->overrideSortState($OBJECT)$OBJECT
            move-result-object v0
            if-eqz v0, :tweakbox_native_sort
            check-cast v0, $sortStateType
            return-object v0
            :tweakbox_native_sort
            nop
        """.trimIndent(),
    )

    // Bind per-instance sort provider and data source inside the Dagger switching provider (hs5.h).
    val factoryMatch = Fingerprint(
        filters = listOf(
            methodCall(definingClass = dataSourceType, name = "<init>"),
        ),
    ).match()
    val factoryMethod = factoryMatch.method
    val factoryInsns = factoryMethod.implementation!!.instructions
    val factoryThisReg = factoryMethod.implementation!!.registerCount - 1
    val factoryField = factoryInsns
        .first {
            it.opcode == Opcode.IGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).definingClass == factoryMatch.classDef.type &&
                ((it as ReferenceInstruction).reference as FieldReference).type == OBJECT
        }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    val componentType = factoryInsns
        .first { it.opcode == Opcode.CHECK_CAST }
        .let { ((it as ReferenceInstruction).reference as TypeReference).type }
    val componentClass = Fingerprint(
        definingClass = componentType,
        name = "<init>",
        parameters = listOf("L", BASE_SCREEN, "L", "Lcom/reddit/feeds/data/FeedType;", "L", "I"),
    ).match().classDef
    val componentScreenField = componentClass.fields.single { it.type == BASE_SCREEN }
    check(AccessFlags.PUBLIC.isSet(componentScreenField.accessFlags)) { "$componentScreenField is not public" }

    val dsInitIndex = factoryMatch.instructionMatches[0].index
    val dsNewIndex = (dsInitIndex - 1 downTo 0).first {
        factoryInsns[it].opcode == Opcode.NEW_INSTANCE &&
            ((factoryInsns[it] as ReferenceInstruction).reference as TypeReference).type == dataSourceType
    }
    val dsReg = (factoryInsns[dsNewIndex] as OneRegisterInstruction).registerA
    val spInitIndex = (dsNewIndex - 1 downTo 0).first {
        factoryInsns[it].opcode == Opcode.INVOKE_DIRECT &&
            ((factoryInsns[it] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == sortProviderType && ref.name == "<init>"
            }
    }
    check(dsNewIndex - spInitIndex <= 20) { "Unexpected distance between History sort provider and data source factories" }
    val spReg = (factoryInsns[spInitIndex] as FiveRegisterInstruction).registerC
    check(dsReg < 16 && spReg < 16)

    // Hook higher index first so spInitIndex stays valid.
    val dsScratch = 0 // dead right before return-object v12
    factoryMethod.addInstructions(
        dsInitIndex + 1,
        """
            move-object/from16 v$dsScratch, v$factoryThisReg
            iget-object v$dsScratch, v$dsScratch, $factoryField
            check-cast v$dsScratch, $componentType
            iget-object v$dsScratch, v$dsScratch, $componentScreenField
            invoke-static {v$dsScratch, v$dsReg}, $OWN_LISTS->bindDataSource($OBJECT$OBJECT)V
        """.trimIndent(),
    )
    val spScratch = 2 // dead right before return-object v0
    factoryMethod.addInstructions(
        spInitIndex + 1,
        """
            move-object/from16 v$spScratch, v$factoryThisReg
            iget-object v$spScratch, v$spScratch, $factoryField
            check-cast v$spScratch, $componentType
            iget-object v$spScratch, v$spScratch, $componentScreenField
            invoke-static {v$spScratch, v$spReg}, $OWN_LISTS->bindSortProvider($OBJECT$OBJECT)V
        """.trimIndent(),
    )

    // Skip prepending history_sort_header and history_profile_visibility for pinned data sources.
    // Replace new-instance so :cond_4 branch target stays attached to our isPinnedDataSource check.
    dataMethod.replaceInstruction(headerNewIndex, "invoke-static {v$dataSelfReg}, $OWN_LISTS->isPinnedDataSource($OBJECT)Z")
    dataMethod.addInstructions(
        headerNewIndex + 1,
        """
            move-result v$dataBoolReg
            if-nez v$dataBoolReg, :tweakbox_skip_headers
            new-instance v$headerReg, $headerType
        """.trimIndent(),
        ExternalLabel("tweakbox_skip_headers", dataInsns[sortFieldAccessIndex]),
    )

    wireHistoryScreenChrome()
}

private fun wireHistoryScreenChrome() {
    val screenMatch = HistoryScreenComposeFingerprint.match()
    val method = screenMatch.method
    val insns = method.implementation!!.instructions

    val toolbarCallIndex = insns.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
            ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == HISTORY_SCREEN && ref.returnType == "V" && ref.parameterTypes.size >= 4
            }
    }
    check(toolbarCallIndex > 0) { "Missing HistoryFeedScreen toolbar call" }

    val flagFieldType = ((toolbarCallIndex - 1) downTo 0).first { idx ->
        insns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
            ((insns[idx] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.returnType == "Z" && ref.parameterTypes.isEmpty() && ref.definingClass != "Ljava/util/List;"
            }
    }.let { ((insns[it] as ReferenceInstruction).reference as MethodReference).definingClass }
    val flagCheckIndices = insns.indices.filter {
        insns[it].opcode == Opcode.INVOKE_VIRTUAL &&
            ((insns[it] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == flagFieldType && ref.returnType == "Z" && ref.parameterTypes.isEmpty()
            }
    }
    check(flagCheckIndices.size == 2) { "Expected 2 flag checks in HistoryFeedScreen compose lambda, found ${flagCheckIndices.size}" }
    val emptyFlagIndex = flagCheckIndices[0]
    val toolbarFlagIndex = flagCheckIndices[1]

    // 1. Toolbar hook (higher index first): treat pinned screens like flag == true so B5 toolbar is skipped.
    val toolbarFlagReg = (insns[toolbarFlagIndex + 1] as OneRegisterInstruction).registerA
    val toolbarScreenReg = ((toolbarFlagIndex - 1) downTo 0).first {
        insns[it].opcode == Opcode.IGET_OBJECT &&
            ((insns[it] as ReferenceInstruction).reference as FieldReference).definingClass == HISTORY_SCREEN
    }.let { (insns[it] as TwoRegisterInstruction).registerB }
    check(toolbarFlagReg < 16 && toolbarScreenReg < 16)

    // 2. Empty-state hook: pinned screens skip both header rows, so empty means list.size() == 0.
    val emptyFlagObjReg = (insns[emptyFlagIndex] as FiveRegisterInstruction).registerC
    val emptyScreenReg = ((emptyFlagIndex - 1) downTo 0).first {
        insns[it].opcode == Opcode.IGET_OBJECT &&
            ((insns[it] as ReferenceInstruction).reference as FieldReference).definingClass == HISTORY_SCREEN
    }.let { (insns[it] as TwoRegisterInstruction).registerB }
    val emptyFlagBoolReg = (insns[emptyFlagIndex + 1] as OneRegisterInstruction).registerA
    val h1Idx = ((emptyFlagIndex + 1) until toolbarFlagIndex).first {
        insns[it].opcode == Opcode.INVOKE_VIRTUAL &&
            ((insns[it] as ReferenceInstruction).reference as MethodReference).definingClass == HISTORY_SCREEN
    }
    val h1Call = (insns[h1Idx] as ReferenceInstruction).reference as MethodReference
    val compVmIdx = ((h1Idx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.CHECK_CAST }
    val compVmType = ((insns[compVmIdx] as ReferenceInstruction).reference as TypeReference).type
    val mIdx = ((compVmIdx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.INVOKE_VIRTUAL }
    val mCall = (insns[mIdx] as ReferenceInstruction).reference as MethodReference
    val stateFlowIdx = ((mIdx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.CHECK_CAST }
    val stateFlowType = ((insns[stateFlowIdx] as ReferenceInstruction).reference as TypeReference).type
    val getValueIdx = ((stateFlowIdx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.INVOKE_VIRTUAL }
    val getValueCall = (insns[getValueIdx] as ReferenceInstruction).reference as MethodReference
    val feedStateIdx = ((getValueIdx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.INSTANCE_OF }
    val feedStateType = ((insns[feedStateIdx] as ReferenceInstruction).reference as TypeReference).type
    val itemsFieldIdx = ((feedStateIdx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.IGET_OBJECT }
    val itemsField = (insns[itemsFieldIdx] as ReferenceInstruction).reference as FieldReference
    val moveTrueInsn = ((itemsFieldIdx + 1) until toolbarFlagIndex).first { insns[it].opcode == Opcode.MOVE_FROM16 }
        .let { insns[it] as TwoRegisterInstruction }
    val moveFalseIndex = ((itemsFieldIdx + 1) until toolbarFlagIndex).first {
        insns[it].opcode == Opcode.MOVE_FROM16 &&
            (insns[it] as TwoRegisterInstruction).registerA == moveTrueInsn.registerA &&
            (insns[it] as TwoRegisterInstruction).registerB != moveTrueInsn.registerB
    }
    val moveFalseInsn = insns[moveFalseIndex] as TwoRegisterInstruction
    val outReg = moveTrueInsn.registerA
    val trueReg = moveTrueInsn.registerB
    val falseReg = moveFalseInsn.registerB
    val afterEmptyIndex = ((moveFalseIndex + 1) until toolbarFlagIndex).first {
        insns[it].opcode == Opcode.MOVE_OBJECT_FROM16
    }
    check(emptyScreenReg < 16 && emptyFlagObjReg < 16 && emptyFlagBoolReg < 16 && trueReg < 16 && falseReg < 16)

    // Apply toolbar hook first (higher index).
    method.addInstructions(
        toolbarFlagIndex + 2,
        """
            if-nez v$toolbarFlagReg, :tweakbox_keep_toolbar_flag
            invoke-static {v$toolbarScreenReg}, $OWN_LISTS->isPinnedScreen($OBJECT)Z
            move-result v$toolbarFlagReg
            :tweakbox_keep_toolbar_flag
            nop
        """.trimIndent(),
    )

    // Apply empty-state hook (empty means size == 0 for pinned screens).
    method.addInstructions(
        emptyFlagIndex + 2,
        """
            invoke-static {v$emptyScreenReg}, $OWN_LISTS->isPinnedScreen($OBJECT)Z
            move-result v$emptyFlagObjReg
            if-eqz v$emptyFlagObjReg, :tweakbox_not_pinned_empty
            invoke-virtual {v$emptyScreenReg}, $h1Call
            move-result-object v$emptyScreenReg
            check-cast v$emptyScreenReg, $compVmType
            invoke-virtual {v$emptyScreenReg}, $mCall
            move-result-object v$emptyScreenReg
            check-cast v$emptyScreenReg, $stateFlowType
            invoke-virtual {v$emptyScreenReg}, $getValueCall
            move-result-object v$emptyScreenReg
            instance-of v$emptyFlagBoolReg, v$emptyScreenReg, $feedStateType
            if-eqz v$emptyFlagBoolReg, :tweakbox_pinned_not_empty
            check-cast v$emptyScreenReg, $feedStateType
            iget-object v$emptyScreenReg, v$emptyScreenReg, $itemsField
            if-eqz v$emptyScreenReg, :tweakbox_pinned_not_empty
            invoke-interface {v$emptyScreenReg}, Ljava/util/List;->size()I
            move-result v$emptyScreenReg
            if-nez v$emptyScreenReg, :tweakbox_pinned_not_empty
            move/from16 v$outReg, v$trueReg
            goto :tweakbox_after_empty
            :tweakbox_pinned_not_empty
            move/from16 v$outReg, v$falseReg
            goto :tweakbox_after_empty
            :tweakbox_not_pinned_empty
            nop
        """.trimIndent(),
        ExternalLabel("tweakbox_after_empty", insns[afterEmptyIndex]),
    )
}

private fun findBundleFieldInHierarchy(startType: String): Field {
    var current: String? = startType
    repeat(6) {
        val type = current ?: error("Bundle field not found in hierarchy of $startType")
        val classDef = Fingerprint(definingClass = type, name = "<init>", parameters = listOf(BUNDLE)).match().classDef
        val field = classDef.fields.firstOrNull { it.type == BUNDLE }
        if (field != null) return field
        current = classDef.superclass
    }
    error("Bundle field not found in hierarchy of $startType")
}
