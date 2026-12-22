package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction

private const val AUTO_REFRESH = "Lapp/tweakbox/extension/reddit/HistoryAutoRefresh;"

private const val HISTORY_SCREEN = "Lcom/reddit/feeds/history/impl/screen/HistoryFeedScreen;"
private const val HISTORY_LISTING_TYPE = "Lcom/reddit/listing/common/ListingType;"
private const val HISTORY_SORT_TYPE = "Lcom/reddit/listing/model/sort/SortType;"
private const val SORT_TIME_FRAME = "Lcom/reddit/listing/model/sort/SortTimeFrame;"
private const val BUNDLE = "Landroid/os/Bundle;"

private object HistorySortHeaderFingerprint : Fingerprint(
    strings = listOf("history_sort_header"),
    returnType = "Ljava/lang/Object;",
)

private object HistoryScreenComposeFingerprint : Fingerprint(
    strings = listOf("history_screen_surface"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = HISTORY_SCREEN),
    ),
)

internal fun wireHistoryPinnedScreen() {
    val historyCtorMatch = Fingerprint(
        definingClass = HISTORY_SCREEN,
        name = "<init>",
        parameters = emptyList(),
        returnType = "V",
    ).match()
    val historyClass = historyCtorMatch.classDef
    val origImpl = historyCtorMatch.method.implementation!!

    // Add <init>(Bundle) cloning native field initializers with p1 passed to super(Bundle).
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

    // Discover HistoryFeedPagingDataSource and the history sort state class via "history_sort_header".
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
    val sortFieldInsn = dataInsns[sortFieldAccessIndex]
    val sortStateField = (sortFieldInsn as ReferenceInstruction).reference as FieldReference
    val sortStateReg = (sortFieldInsn as TwoRegisterInstruction).registerB
    val sortStateType = sortStateField.definingClass
    val flagFieldAccess = ((headerNewIndex + 1) until sortFieldAccessIndex).first {
        dataInsns[it].opcode == Opcode.IGET_OBJECT &&
            ((dataInsns[it] as ReferenceInstruction).reference as FieldReference).definingClass == dataSourceType
    }.let { dataInsns[it] as TwoRegisterInstruction }
    val dataBoolReg = flagFieldAccess.registerA
    val dataSelfReg = flagFieldAccess.registerB
    check(dataSelfReg < 16 && dataBoolReg < 16 && headerReg < 16)

    // Discover the History sort provider and wire overrideSortState / makeSortState.
    val sortProviderMatch = Fingerprint(
        parameters = emptyList(),
        returnType = sortStateType,
        filters = listOf(
            fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = HISTORY_LISTING_TYPE, name = "HISTORY"),
        ),
    ).match()
    val sortProviderType = sortProviderMatch.classDef.type
    val sortProviderMethod = sortProviderMatch.method

    replaceSignedOutBridge(OWN_LISTS, "makeSortState", locals = 3) {
        """
            invoke-static {p0}, $HISTORY_SORT_TYPE->valueOf($HISTORY_STRING)$HISTORY_SORT_TYPE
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
            invoke-static {p0}, $OWN_LISTS->overrideSortState($PAGER_OBJECT)$PAGER_OBJECT
            move-result-object v0
            if-eqz v0, :tweakbox_native_sort
            check-cast v0, $sortStateType
            return-object v0
            :tweakbox_native_sort
            nop
        """.trimIndent(),
    )

    // Bind per-instance sort provider and data source inside the Dagger switching provider.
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
                ((it as ReferenceInstruction).reference as FieldReference).type == PAGER_OBJECT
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
            invoke-static {v$dsScratch, v$dsReg}, $OWN_LISTS->bindDataSource($PAGER_OBJECT$PAGER_OBJECT)V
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
            invoke-static {v$spScratch, v$spReg}, $OWN_LISTS->bindSortProvider($PAGER_OBJECT$PAGER_OBJECT)V
        """.trimIndent(),
    )

    // Reddit asks its server flag twice: for the menu in the header and for the banner. Our tab counts as on.
    val flagField = (flagFieldAccess as ReferenceInstruction).reference as FieldReference
    val flagCalls = (headerNewIndex until sortFieldAccessIndex).filter {
        dataInsns[it].opcode == Opcode.INVOKE_VIRTUAL &&
            ((dataInsns[it] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == flagField.type && ref.returnType == "Z" && ref.parameterTypes.isEmpty()
            }
    }
    check(flagCalls.size == 2) { "Expected 2 flag checks in the History data source, found ${flagCalls.size}" }
    val flagCall = (dataInsns[flagCalls[0]] as ReferenceInstruction).reference as MethodReference
    replaceSignedOutBridge(OWN_LISTS, "tabFlag", locals = 1) {
        """
            check-cast p0, $dataSourceType
            iget-object v0, p0, $flagField
            invoke-virtual {v0}, $flagCall
            move-result v0
            return v0
        """
    }
    for (index in flagCalls) {
        dataMethod.replaceInstruction(index, "invoke-static {v$dataSelfReg}, $OWN_LISTS->startsAsTab($PAGER_OBJECT)Z")
    }

    // Pinned lists that keep the header for the Feed Options pill drop Reddit's "History is only visible to you"
    // banner, which only describes History. Insert first: it sits after the header hook below.
    val bannerNew = (sortHeaderIndex + 1 until dataInsns.size).first {
        dataInsns[it].opcode == Opcode.NEW_INSTANCE &&
            ((dataInsns[it] as ReferenceInstruction).reference as TypeReference).type != headerType
    }
    val bannerTest = (bannerNew - 1 downTo sortHeaderIndex).first {
        dataInsns[it].opcode == Opcode.IF_EQZ || dataInsns[it].opcode == Opcode.IF_NEZ
    }
    check(dataInsns[bannerTest].opcode == Opcode.IF_EQZ && dataInsns[bannerTest - 1].opcode == Opcode.MOVE_RESULT) {
        "History banner check changed shape"
    }
    val bannerFlag = (dataInsns[bannerTest] as OneRegisterInstruction).registerA
    check(bannerFlag < 16)
    dataMethod.addInstructions(
        bannerTest,
        """
            if-eqz v$bannerFlag, :tweakbox_banner_checked
            invoke-static {v$dataSelfReg}, $OWN_LISTS->isPinnedDataSource($PAGER_OBJECT)Z
            move-result v$bannerFlag
            xor-int/lit8 v$bannerFlag, v$bannerFlag, 0x1
        """.trimIndent(),
        ExternalLabel("tweakbox_banner_checked", dataInsns[bannerTest]),
    )

    // Record a page-1 History load (RECENT and unpinned only) so offscreen pre-composition refreshes
    // when the user visits a post elsewhere before first switching to History.
    // Skip prepending history_sort_header and history_profile_visibility for pinned data sources.
    // Replace new-instance so the branch target stays attached to our hook entry.
    check(sortStateReg < 16)
    dataMethod.replaceInstruction(headerNewIndex, "iget-object v$dataBoolReg, v$sortStateReg, $sortStateField")
    dataMethod.addInstructions(
        headerNewIndex + 1,
        """
            invoke-static {v$dataSelfReg, v$dataBoolReg}, $AUTO_REFRESH->markLoaded($PAGER_OBJECT$PAGER_OBJECT)V
            invoke-static {v$dataSelfReg}, $OWN_LISTS->skipsHeaders($PAGER_OBJECT)Z
            move-result v$dataBoolReg
            if-nez v$dataBoolReg, :tweakbox_skip_headers
            new-instance v$headerReg, $headerType
        """.trimIndent(),
        ExternalLabel("tweakbox_skip_headers", sortFieldInsn),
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

    wirePinnedTitle((insns[toolbarCallIndex] as ReferenceInstruction).reference as MethodReference)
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

    // 1. Toolbar hook (higher index first): treat our tabs like flag == true so the History toolbar is skipped.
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
            invoke-static {v$toolbarScreenReg, v$toolbarFlagReg}, $OWN_LISTS->skipToolbar(${PAGER_OBJECT}Z)Z
            move-result v$toolbarFlagReg
        """.trimIndent(),
    )

    // Apply empty-state hook: pinned screens skip the History visibility banner, so empty means
    // list.size() <= expectedHeaderCount (0 when headers are skipped, 1 when only the pill header is present).
    method.addInstructions(
        emptyFlagIndex + 2,
        """
            invoke-static {v$emptyScreenReg}, $OWN_LISTS->expectedHeaderCount($PAGER_OBJECT)I
            move-result v$emptyFlagObjReg
            if-ltz v$emptyFlagObjReg, :tweakbox_not_pinned_empty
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
            if-gt v$emptyScreenReg, v$emptyFlagObjReg, :tweakbox_pinned_not_empty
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

/** Keep the native Back slot. Only fixed lists replace the title and omit Clear history. */
private fun wirePinnedTitle(call: MethodReference) {
    val toolbar = Fingerprint(
        definingClass = HISTORY_SCREEN,
        parameters = call.parameterTypes.map { it.toString() },
        returnType = "V",
    ).match().method
    val instructions = toolbar.implementation!!.instructions
    val index = instructions.indices.single { i ->
        instructions[i].opcode == Opcode.INVOKE_STATIC_RANGE &&
            ((instructions[i] as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.parameterTypes.size >= 15 &&
                    ref.parameterTypes.slice(1..6).all { it.toString() == "Lkotlin/jvm/functions/Function2;" }
            }
    }
    val start = (instructions[index] as RegisterRangeInstruction).startRegister
    // The trailing actions slot is live, so use the empty slot before it as scratch.
    val scratch = start + 4
    check(scratch + 1 < 16 && instructions.take(index).last {
        it is OneRegisterInstruction && it.registerA == scratch
    }.opcode == Opcode.CONST_4)
    toolbar.addInstructions(
        index,
        """
            invoke-static/range {p0 .. p0}, $OWN_LISTS->pinnedTitle($PAGER_OBJECT)Lkotlin/jvm/functions/Function2;
            move-result-object v$scratch
            if-eqz v$scratch, :keep_history
            move-object v${start + 3}, v$scratch
            const/4 v${start + 5}, 0x0
            const/4 v$scratch, 0x0
            :keep_history
            nop
        """.trimIndent(),
    )
    val title = Fingerprint(filters = listOf(string("history_feed_title"))).match()
    val text = title.method.implementation!!.instructions.drop(title.instructionMatches.first().index)
        .first { it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .let { (it as ReferenceInstruction).reference as MethodReference }
    check(text.parameterTypes.size == 21 && text.parameterTypes.first().toString() == "Ljava/lang/String;")
    val composer = text.parameterTypes[17]
    replaceSignedOutBridge(OWN_LISTS, "drawTitle", locals = 25) {
        """
            move-object/from16 v0, p0
            const/4 v1, 0
            const-wide/16 v2, 0
            const-wide/16 v4, 0
            const/4 v6, 0
            const/4 v7, 0
            const/4 v8, 0
            const-wide/16 v9, 0
            const/4 v11, 0
            const/4 v12, 0
            const-wide/16 v13, 0
            const/4 v15, 0
            const/16 v16, 0
            const/16 v17, 0
            const/16 v18, 0
            const/16 v19, 0
            const/16 v20, 0
            move-object/from16 v21, p1
            check-cast v21, $composer
            const/16 v22, 0
            const/16 v23, 0
            const v24, 0x3fffe
            invoke-static/range {v0 .. v24}, $text
            return-void
        """
    }
}
