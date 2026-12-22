package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.util.smali.ExternalLabel
import app.tweakbox.patches.reddit.settings.kotlinUnitField
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HISTORY = "Lapp/tweakbox/extension/reddit/HistoryFilters;"
private const val PILLS_CLASS = "Lapp/tweakbox/extension/reddit/FilterPills;"
private const val HEADER = "history_sort_header"
private const val LINK = "Lcom/reddit/domain/model/Link;"
private const val LISTING = "Lcom/reddit/domain/model/listing/Listing;"
private const val FEED_TYPE = "Lcom/reddit/feeds/data/FeedType;"
private const val BUFFER_OVERFLOW = "Lkotlinx/coroutines/channels/BufferOverflow;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val SORT_EVENT = "Lcom/reddit/feeds/impl/ui/events/sort/OnSortDropdownClicked;"
private const val HANDLER_EVENT_2 =
    "Lcom/reddit/feeds/impl/ui/actions/sort/OnSortDropdownClickedHandler\$handleEvent\$2;"

private object HistoryGetPagedDataFingerprint : Fingerprint(
    strings = listOf("history_sort_header"),
    returnType = "Ljava/lang/Object;",
)

private object HistorySortClickedFingerprint : Fingerprint(
    definingClass = HANDLER_EVENT_2,
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = FEED_TYPE,
            name = "HISTORY",
        ),
    ),
)

/**
 * Filters History tab links directly in {@code HistoryFeedPagingDataSource} without mutating global
 * {@code PostsByIds}, and answers History's sort header with the sheet of the button that was tapped.
 */
internal fun installHistoryFilters() {
    installReadLinkBridge()
    installHistoryFeedFilter()
    installHistorySortSheet()
}

private fun installReadLinkBridge() {
    replaceSignedOutBridge(HISTORY, "readLink", locals = 4) {
        """
            const/16 v0, 0xe
            new-array v0, v0, [Ljava/lang/Object;
            instance-of v1, p0, $LINK
            if-nez v1, :tweakbox_link_ok
            return-object v0
            :tweakbox_link_ok
            check-cast p0, $LINK
            const/4 v1, 0x0
            invoke-virtual {p0}, $LINK->getSubreddit()Ljava/lang/String;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x1
            invoke-virtual {p0}, $LINK->getAuthor()Ljava/lang/String;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x2
            invoke-virtual {p0}, $LINK->getDomain()Ljava/lang/String;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x3
            invoke-virtual {p0}, $LINK->isSelf()Z
            move-result v2
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x4
            invoke-virtual {p0}, $LINK->getOver18()Z
            move-result v2
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x5
            invoke-virtual {p0}, $LINK->getSpoiler()Z
            move-result v2
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x6
            invoke-virtual {p0}, $LINK->getScore()I
            move-result v2
            invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v2
            aput-object v2, v0, v1
            const/4 v1, 0x7
            invoke-virtual {p0}, $LINK->getNumComments()J
            move-result-wide v2
            invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v2
            aput-object v2, v0, v1
            const/16 v1, 0x8
            invoke-virtual {p0}, $LINK->getCreatedUtc()J
            move-result-wide v2
            invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v2
            aput-object v2, v0, v1
            const/16 v1, 0x9
            invoke-virtual {p0}, $LINK->isVideo()Z
            move-result v2
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/16 v1, 0xa
            invoke-virtual {p0}, $LINK->getGallery()Lcom/reddit/domain/model/PostGallery;
            move-result-object v2
            if-eqz v2, :tweakbox_no_gallery
            const/4 v2, 0x1
            goto :tweakbox_gallery_done
            :tweakbox_no_gallery
            const/4 v2, 0x0
            :tweakbox_gallery_done
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/16 v1, 0xb
            invoke-virtual {p0}, $LINK->getCrossPostParentList()Ljava/util/List;
            move-result-object v2
            if-eqz v2, :tweakbox_no_xpost
            invoke-interface {v2}, Ljava/util/List;->isEmpty()Z
            move-result v2
            if-nez v2, :tweakbox_no_xpost
            const/4 v2, 0x1
            goto :tweakbox_xpost_done
            :tweakbox_no_xpost
            const/4 v2, 0x0
            :tweakbox_xpost_done
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            aput-object v2, v0, v1
            const/16 v1, 0xc
            invoke-virtual {p0}, $LINK->getPostHint()Ljava/lang/String;
            move-result-object v2
            aput-object v2, v0, v1
            const/16 v1, 0xd
            invoke-virtual {p0}, $LINK->getSubredditId()Ljava/lang/String;
            move-result-object v2
            aput-object v2, v0, v1
            return-object v0
        """.trimIndent()
    }
}

private fun installHistoryFeedFilter() {
    val method = HistoryGetPagedDataFingerprint.match().method
    val insns = method.instructions.toList()
    val getChildrenCalls = insns.indices.filter { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        insns[i].opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == LISTING &&
            ref.name == "getChildren" &&
            ref.returnType == "Ljava/util/List;"
    }
    check(getChildrenCalls.size == 2) {
        "Expected 2 Listing.getChildren() calls in History data source, found ${getChildrenCalls.size}"
    }
    val moveIdx = getChildrenCalls[1] + 1
    check(insns[moveIdx].opcode == Opcode.MOVE_RESULT_OBJECT) {
        "Expected move-result-object after Listing.getChildren() in History data source"
    }
    val listReg = (insns[moveIdx] as OneRegisterInstruction).registerA
    val label = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == HEADER }
    val header = (label until insns.size).first { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        insns[i].opcode == Opcode.INVOKE_DIRECT_RANGE && ref?.name == "<init>" &&
            ref.parameterTypes.map(CharSequence::toString) ==
            listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z", "Ljava/lang/String;", "Z", "Z", "Z")
    }
    val headerStart = (insns[header] as RegisterRangeInstruction).startRegister
    val mapperIgetIdx = (moveIdx + 1 until minOf(moveIdx + 20, insns.size)).first { i ->
        insns[i].opcode == Opcode.IGET_OBJECT &&
            ((insns[i] as ReferenceInstruction).reference as FieldReference).definingClass == method.definingClass
    }
    val thisReg = (insns[mapperIgetIdx] as TwoRegisterInstruction).registerB
    check(thisReg <= 15 && listReg <= 15) {
        "History data source registers out of range: this=$thisReg list=$listReg"
    }
    // Highest index first, so the header hook goes in at whichever side of the list it sits.
    val headerId = """
        invoke-static/range {p0 .. p0}, $PILLS_CLASS->headerId(Ljava/lang/Object;)Ljava/lang/String;
        move-result-object v${headerStart + 1}
        move-object/from16 v${headerStart + 2}, v${headerStart + 1}
        move-object/from16 v${headerStart + 4}, v${headerStart + 1}
    """.trimIndent()
    if (header > moveIdx) method.addInstructions(header, headerId)
    method.addInstructions(
        moveIdx + 1,
        """
            invoke-static {v$thisReg, v$listReg}, $HISTORY->filterLinks(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object v$listReg
        """.trimIndent(),
    )
    if (header < moveIdx) method.addInstructions(header, headerId)
}

private fun installHistorySortSheet() {
    val match = HistorySortClickedFingerprint.match()
    val method = match.method
    val insns = method.instructions.toList()
    val historyIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as? FieldReference)?.let {
                it.definingClass == FEED_TYPE && it.name == "HISTORY"
            } == true
    }
    check(historyIdx >= 0) { "FeedType.HISTORY not found in sort click handler" }

    val flowFactoryIdx = (historyIdx + 1 until insns.size).first { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        insns[i].opcode == Opcode.INVOKE_STATIC &&
            ref != null &&
            ref.parameterTypes.any { it.toString() == BUFFER_OVERFLOW }
    }
    val flowType = ((insns[flowFactoryIdx] as ReferenceInstruction).reference as MethodReference).returnType
    check(insns[flowFactoryIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
        "Expected move-result-object after History sort flow creation"
    }
    val flowReg = (insns[flowFactoryIdx + 1] as OneRegisterInstruction).registerA

    val newSheetIdx = (flowFactoryIdx + 1 until insns.size).first { i ->
        if (insns[i].opcode != Opcode.NEW_INSTANCE) return@first false
        val type = ((insns[i] as ReferenceInstruction).reference as TypeReference).type
        runCatching {
            Fingerprint(
                definingClass = type,
                name = "<init>",
                returnType = "V",
            ).match().method.let { ctor ->
                ctor.parameterTypes.size == 14 &&
                    ctor.parameterTypes[0].toString() == flowType &&
                    ctor.parameterTypes[1].toString() == "Landroid/content/Context;"
            }
        }.getOrDefault(false)
    }
    val dialogBuilderType = ((insns[newSheetIdx] as ReferenceInstruction).reference as TypeReference).type

    val eventCtxField = match.classDef.instanceFields.single { field ->
        field.type.startsWith("L") &&
            field.type != "Landroid/content/Context;" &&
            field.type != SORT_EVENT &&
            !field.type.startsWith("Lcom/reddit/feeds/impl/ui/actions/sort/")
    }
    val eventCtxClass = Fingerprint(definingClass = eventCtxField.type, name = "<init>").match().classDef
    val sinkField = eventCtxClass.instanceFields.single { it.type == FUNCTION1 }

    val sortTypeLoadIdx = (flowFactoryIdx + 1 until newSheetIdx).last { i ->
        insns[i].opcode == Opcode.IGET_OBJECT &&
            ((insns[i] as ReferenceInstruction).reference as FieldReference).type == SORT_TYPE
    }
    val sortReg = (insns[sortTypeLoadIdx] as TwoRegisterInstruction).registerA
    val hookIdx = sortTypeLoadIdx + 1

    wireEmitHistorySort(dialogBuilderType, flowType)

    val branchEnd = (newSheetIdx + 1 until insns.size).firstOrNull { i ->
        insns[i].opcode == Opcode.GOTO ||
            insns[i].opcode == Opcode.GOTO_16 ||
            insns[i].opcode == Opcode.RETURN_OBJECT
    } ?: insns.size
    val usedAfterHook = collectReadRegisters(insns, hookIdx, branchEnd)
    val scratch = (2..14).filter { it !in usedAfterHook && it != flowReg && it != sortReg }
    check(scratch.size >= 3) {
        "Not enough free low registers in History sort click handler (used=$usedAfterHook)"
    }
    val rFlow = scratch[0]
    val rName = scratch[1]
    val rSink = scratch[2]
    val unit = kotlinUnitField()

    method.addInstructions(
        hookIdx,
        """
            move-object/from16 v$rFlow, v$flowReg
            move-object/from16 v$rName, v$sortReg
            move-object/from16 v$rSink, p0
            iget-object v$rSink, v$rSink, $eventCtxField
            iget-object v$rSink, v$rSink, $sinkField
            invoke-virtual {v$rName}, Ljava/lang/Enum;->name()Ljava/lang/String;
            move-result-object v$rName
            invoke-static {v$rFlow, v$rName, v$rSink}, $HISTORY->openSheet(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Z
            move-result v$rName
            if-eqz v$rName, :tweakbox_native_history_sheet
            sget-object v$rName, $unit
            return-object v$rName
        """.trimIndent(),
        ExternalLabel("tweakbox_native_history_sheet", insns[hookIdx]),
    )
}

private fun wireEmitHistorySort(dialogBuilderType: String, flowType: String) {
    val builderClass = Fingerprint(definingClass = dialogBuilderType, name = "<init>").match().classDef
    val optionsMapField = builderClass.staticFields.single { it.type == "Ljava/util/Map;" }
    val sortOptionType = builderClass.staticFields.first { it.type != "Ljava/util/Map;" }.type
    val sheetHolderType = builderClass.instanceFields.single().type
    val sheetHolderInit = Fingerprint(definingClass = sheetHolderType, name = "<init>").match().method
    val clickLambdaType = sheetHolderInit.instructions.firstNotNullOf { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf {
            insn.opcode == Opcode.INVOKE_DIRECT &&
                it.name == "<init>" &&
                it.parameterTypes.size == 4 &&
                it.parameterTypes[0].toString() == "Z" &&
                it.parameterTypes[3].toString() == "I"
        }?.definingClass
    }
    val clickInvoke = Fingerprint(
        definingClass = clickLambdaType,
        name = "invoke",
        returnType = "Ljava/lang/Object;",
    ).match().method
    val clickInsns = clickInvoke.instructions.toList()
    val selectionCtorIdx = clickInsns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_DIRECT &&
            ref != null &&
            ref.name == "<init>" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(sortOptionType, SORT_TIMEFRAME)
    }
    check(selectionCtorIdx >= 0) { "History sort selection constructor not found" }
    val selectionCtor = (clickInsns[selectionCtorIdx] as ReferenceInstruction).reference as MethodReference
    val selectionType = selectionCtor.definingClass
    val tryEmitMethod = (selectionCtorIdx + 1 until minOf(selectionCtorIdx + 6, clickInsns.size))
        .firstNotNullOf { i ->
            val ref = (clickInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf {
                clickInsns[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    it.definingClass == flowType &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                    it.returnType == "Z"
            }
        }

    replaceSignedOutBridge(HISTORY, "emitHistorySort", locals = 3) {
        """
            invoke-static {p1}, $SORT_TYPE->valueOf(Ljava/lang/String;)$SORT_TYPE
            move-result-object v0
            sget-object v1, $optionsMapField
            invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :tweakbox_no_history_sort
            check-cast v0, $sortOptionType
            new-instance v1, $selectionType
            const/4 v2, 0x0
            invoke-direct {v1, v0, v2}, $selectionCtor
            check-cast p0, $flowType
            invoke-virtual {p0, v1}, $tryEmitMethod
            :tweakbox_no_history_sort
            return-void
        """.trimIndent()
    }
}

private fun collectReadRegisters(insns: List<Instruction>, start: Int, end: Int): Set<Int> {
    val reads = mutableSetOf<Int>()
    for (i in start until end) {
        val insn = insns[i]
        when (insn) {
            is TwoRegisterInstruction -> {
                reads.add(insn.registerB)
                if (insn.opcode == Opcode.IF_EQ || insn.opcode == Opcode.IF_NE) reads.add(insn.registerA)
                else if (insn.opcode.name.startsWith("IPUT")) reads.add(insn.registerA)
            }
            is OneRegisterInstruction -> {
                if (insn.opcode.name.startsWith("CHECK_CAST") || insn.opcode.name.startsWith("RETURN") ||
                    insn.opcode.name.startsWith("IF_")
                ) {
                    reads.add(insn.registerA)
                }
            }
            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> {
                if (insn.registerCount > 0) reads.add(insn.registerC)
                if (insn.registerCount > 1) reads.add(insn.registerD)
                if (insn.registerCount > 2) reads.add(insn.registerE)
                if (insn.registerCount > 3) reads.add(insn.registerF)
                if (insn.registerCount > 4) reads.add(insn.registerG)
            }
            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> {
                for (r in insn.startRegister until insn.startRegister + insn.registerCount) reads.add(r)
            }
        }
    }
    return reads
}
