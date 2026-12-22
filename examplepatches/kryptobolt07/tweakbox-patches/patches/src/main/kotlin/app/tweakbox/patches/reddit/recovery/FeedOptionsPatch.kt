package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.packageMetadata
import app.tweakbox.patches.reddit.settings.kotlinUnitField
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FILTERS = "Lapp/tweakbox/extension/reddit/ActivityFilters;"
private val CONST_OPCODES = setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16)

/**
 * Integrates Activity, Date, Post type, and Oldest (Archive) filter options directly into Reddit's native
 * {@code Feed Options} bottom sheet ({@code SubredditFeedOptionsBottomSheetViewModel}) for both Profile Posts and
 * Subreddit feeds.
 */
internal fun installFeedOptionsFilters() {
    val vmInitMatch = FeedOptionsViewModelInitFingerprint.match()
    val vmInit = vmInitMatch.method
    val vmInsns = vmInit.instructions.toList()

    val subredditField = vmInsns.first { insn ->
        insn.opcode == Opcode.IPUT_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).type == SUBREDDIT_MODEL
    }.let { (it as ReferenceInstruction).reference as FieldReference }

    val menusField = vmInsns.first { insn ->
        insn.opcode == Opcode.IPUT_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).type == "Ljava/util/List;"
    }.let { (it as ReferenceInstruction).reference as FieldReference }

    // hideBottomSheet MutableState<Boolean> is written immediately after sget-object Boolean.FALSE.
    val falseIdx = vmInsns.indexOfFirst { insn ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).let {
                it.definingClass == "Ljava/lang/Boolean;" && it.name == "FALSE"
            }
    }
    require(falseIdx >= 0) { "Boolean.FALSE not found in SubredditFeedOptionsBottomSheetViewModel.<init>" }
    val hideSheetField = (falseIdx + 1 until vmInsns.size).first { i ->
        vmInsns[i].opcode == Opcode.IPUT_OBJECT
    }.let { (vmInsns[it] as ReferenceInstruction).reference as FieldReference }

    // Resolve menu / group / item types and sort callback from the native tap handler.
    // 2026.50 extracts the sort branch into a helper with the continuation first.
    val tapMatch = if (packageMetadata.versionName == "2026.49.0") {
        FeedOptionsTapHandlerLegacyFingerprint.match()
    } else FeedOptionsTapHandlerFingerprint.match()
    val tapMethod = tapMatch.method
    val tapInsns = tapMethod.instructions.toList()

    // Some builds merge this handler with other sort code, so the method can read SortType.BEST more than once.
    // The Feed Options branch is the one guarded by `const vC, <bestId>; if-ne vItem, vC` and followed by a
    // (SortType, SortTimeFrame) sort change that goes to the view model's callback.
    fun isSortCtor(i: Int): Boolean {
        val ref = (tapInsns.getOrNull(i) as? ReferenceInstruction)?.reference as? MethodReference
        return tapInsns[i].opcode == Opcode.INVOKE_DIRECT && ref != null && ref.name == "<init>" &&
            ref.parameterTypes == listOf(SORT_TYPE, SORT_TIMEFRAME)
    }
    val (bestIdx, ifNeIdx) = tapInsns.indices.firstNotNullOfOrNull { i ->
        val ref = (tapInsns[i] as? ReferenceInstruction)?.reference as? FieldReference
        if (tapInsns[i].opcode != Opcode.SGET_OBJECT || ref?.definingClass != SORT_TYPE || ref.name != "BEST") {
            return@firstNotNullOfOrNull null
        }
        val ifNe = (i - 1 downTo maxOf(1, i - 4)).firstOrNull { tapInsns[it].opcode == Opcode.IF_NE }
            ?: return@firstNotNullOfOrNull null
        val const = tapInsns[ifNe - 1]
        val constReg = (const as? OneRegisterInstruction)?.registerA
        val comparesConst = const.opcode in CONST_OPCODES &&
            constReg == (tapInsns[ifNe] as TwoRegisterInstruction).registerB
        val sendsSort = isSortCtor(i + 1) && tapInsns.getOrNull(i + 2)?.opcode == Opcode.INVOKE_INTERFACE
        if (comparesConst && sendsSort) i to ifNe else null
    } ?: error("Feed Options tap handler: no SortType.BEST branch with an item-id check and sort callback")
    val bestConstIdx = ifNeIdx - 1
    val itemIdReg = (tapInsns[ifNeIdx] as TwoRegisterInstruction).registerA
    // The constant's register is overwritten right after the hook, so it's the one register the hook may change
    // on the path that falls through to Reddit's own items.
    val freeReg = (tapInsns[bestConstIdx] as OneRegisterInstruction).registerA

    val sortCtorIdx = bestIdx + 1
    val sortCtor = (tapInsns[sortCtorIdx] as ReferenceInstruction).reference as MethodReference
    val sortWrapperType = sortCtor.definingClass
    val onSortIdx = sortCtorIdx + 1
    val onSortMethod = (tapInsns[onSortIdx] as ReferenceInstruction).reference as MethodReference
    val callbackReg = (tapInsns[onSortIdx] as FiveRegisterInstruction).registerC

    // Locate the view model that owns the sort callback.
    val callbackFieldLoadIdx = (bestConstIdx downTo maxOf(0, bestConstIdx - 60)).first { i ->
        val insn = tapInsns[i]
        insn.opcode == Opcode.IGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).let {
                it.definingClass == FEED_OPTIONS_VM && it.type == onSortMethod.definingClass
            }
    }
    val vmReg = (tapInsns[callbackFieldLoadIdx] as TwoRegisterInstruction).registerB
    val callbackField = (tapInsns[callbackFieldLoadIdx] as ReferenceInstruction).reference as FieldReference

    // Resolve menu, group and item types from the flattened item-lookup loop right before bestConstIdx.
    val menuGroupsField = (callbackFieldLoadIdx until bestConstIdx).first { i ->
        val insn = tapInsns[i]
        insn.opcode == Opcode.IGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).type == "Ljava/util/List;"
    }.let { (tapInsns[it] as ReferenceInstruction).reference as FieldReference }
    val menuType = menuGroupsField.definingClass

    val groupItemsField = (callbackFieldLoadIdx until bestConstIdx).first { i ->
        val insn = tapInsns[i]
        insn.opcode == Opcode.IGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).type == "Ljava/util/ArrayList;"
    }.let { (tapInsns[it] as ReferenceInstruction).reference as FieldReference }
    val groupType = groupItemsField.definingClass

    val itemIdField = (callbackFieldLoadIdx until bestConstIdx).first { i ->
        val insn = tapInsns[i]
        insn.opcode == Opcode.IGET &&
            ((insn as ReferenceInstruction).reference as FieldReference).type == "I"
    }.let { (tapInsns[it] as ReferenceInstruction).reference as FieldReference }
    val itemType = itemIdField.definingClass

    // Resolve hideBottomSheet MutableState setValue call after bestIdx (at :goto_a).
    val hideLoadIdx = (bestIdx until tapInsns.size).first { i ->
        val insn = tapInsns[i]
        insn.opcode == Opcode.IGET_OBJECT && (insn as ReferenceInstruction).reference == hideSheetField
    }
    val stateCastType = (hideLoadIdx + 1 until minOf(hideLoadIdx + 6, tapInsns.size)).first { i ->
        tapInsns[i].opcode == Opcode.CHECK_CAST
    }.let { ((tapInsns[it] as ReferenceInstruction).reference as TypeReference).type }
    val setValueMethod = (hideLoadIdx + 1 until minOf(hideLoadIdx + 8, tapInsns.size)).first { i ->
        val ref = (tapInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        tapInsns[i].opcode == Opcode.INVOKE_VIRTUAL && ref != null && ref.name == "setValue"
    }.let { (tapInsns[it] as ReferenceInstruction).reference as MethodReference }

    // Resolve exact fields & constructors of menu, group and item types.
    val menuCtorMatch = Fingerprint(
        definingClass = menuType,
        name = "<init>",
        parameters = listOf("I", "I", "Ljava/lang/Integer;", "Ljava/util/List;"),
    ).match()
    val menuCtor = menuCtorMatch.originalMethod
    val menuIdField = menuCtor.implementation!!.instructions
        .first { it.opcode == Opcode.IPUT && (it as TwoRegisterInstruction).registerA == 1 }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    val menuTitleResField = menuCtor.implementation!!.instructions
        .first { it.opcode == Opcode.IPUT && (it as TwoRegisterInstruction).registerA == 2 }
        .let { (it as ReferenceInstruction).reference as FieldReference }

    val groupCtorMatch = Fingerprint(
        definingClass = groupType,
        name = "<init>",
        parameters = listOf("I", "Ljava/lang/String;", "L", "Ljava/util/ArrayList;"),
    ).match()
    val groupCtor = groupCtorMatch.originalMethod
    val groupClass = groupCtorMatch.classDef
    val groupStyleType = groupCtor.parameterTypes[2].toString()
    val groupIdField = groupClass.instanceFields.first { it.type == "I" }
    val groupTitleField = groupClass.instanceFields.first { it.type == "Ljava/lang/String;" }
    val groupStyleField = groupClass.instanceFields.first { it.type == groupStyleType }

    val itemCtorMatch = Fingerprint(
        definingClass = itemType,
        name = "<init>",
        parameters = listOf(
            "I", "Ljava/lang/String;", "Ljava/lang/Integer;", "Ljava/lang/String;",
            "L", "L", "Lkotlin/jvm/functions/Function2;", "Ljava/lang/Integer;",
            "Z", "Z", "Z", "Ljava/lang/String;",
        ),
    ).match()
    val itemCtor = itemCtorMatch.originalMethod
    val itemFields = itemCtor.implementation!!.instructions
        .filter { it.opcode == Opcode.IPUT || it.opcode == Opcode.IPUT_BOOLEAN || it.opcode == Opcode.IPUT_OBJECT }
        .associateBy(
            { (it as TwoRegisterInstruction).registerA },
            { (it as ReferenceInstruction).reference as FieldReference },
        )
    // Parameter indices 1..12 correspond to the 12 ctor args (registerA in <init> with locals = 0).
    val fId = itemFields.getValue(1)
    val fSubId = itemFields.getValue(2)
    val fParentId = itemFields.getValue(3)
    val fTitle = itemFields.getValue(4)
    val fRichText = itemFields.getValue(5)
    val fRichUtil = itemFields.getValue(6)
    val fIcon = itemFields.getValue(7)
    val fSubmenuId = itemFields.getValue(8)
    val fSelected = itemFields.getValue(9)
    val fDisabled = itemFields.getValue(10)
    val fCheckMarked = itemFields.getValue(11)
    val fSubtitle = itemFields.getValue(12)

    wireFilterBridges(
        menuType = menuType,
        menuCtor = menuCtor,
        menuIdField = menuIdField,
        menuTitleResField = menuTitleResField,
        menuGroupsField = menuGroupsField,
        groupType = groupType,
        groupCtor = groupCtor,
        groupIdField = groupIdField,
        groupTitleField = groupTitleField,
        groupStyleField = groupStyleField,
        groupStyleType = groupStyleType,
        groupItemsField = groupItemsField,
        itemType = itemType,
        itemCtor = itemCtor,
        fId = fId,
        fSubId = fSubId,
        fParentId = fParentId,
        fTitle = fTitle,
        fRichText = fRichText,
        fRichUtil = fRichUtil,
        fIcon = fIcon,
        fSubmenuId = fSubmenuId,
        fSelected = fSelected,
        fDisabled = fDisabled,
        fCheckMarked = fCheckMarked,
        fSubtitle = fSubtitle,
    )

    // 1. Augment `menus` (p6) in SubredditFeedOptionsBottomSheetViewModel.<init> right before it is stored in `this.r`.
    val storeMenusIdx = vmInsns.indexOfFirst { insn ->
        insn.opcode == Opcode.IPUT_OBJECT && (insn as ReferenceInstruction).reference == menusField
    }
    vmInit.addInstructions(
        storeMenusIdx,
        """
            invoke-static {p5, p6}, $FILTERS->augmentMenus(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object p6
        """.trimIndent(),
    )

    // 2. Intercept custom filter item taps between the Best id constant and its comparison. Reddit jumps straight
    // to the constant, so code placed before it would never run. The hook reuses the constant's register and loads
    // the constant again before Reddit's own comparison. A handled tap returns from the method, so that path may
    // use any register besides the ones it reads.
    val bestId = (tapInsns[bestConstIdx] as NarrowLiteralInstruction).narrowLiteral
    check(listOf(vmReg, callbackReg, itemIdReg, freeReg).all { it < 16 }) {
        "Feed Options tap handler needs wide forms"
    }
    // Calendar Apply is asynchronous. Keep the native callback and dismissal in one bridge for both paths.
    replaceSignedOutBridge(FILTERS, "resort", locals = 4) {
        """
            check-cast p0, ${callbackField.type}
            new-instance v1, $sortWrapperType
            sget-object v2, $SORT_TYPE->NEW:$SORT_TYPE
            invoke-static {v2}, $FILTERS->refreshSort(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $SORT_TYPE
            invoke-static {p1}, $FILTERS->refreshTimeFrame(Z)Ljava/lang/Object;
            move-result-object v3
            check-cast v3, $SORT_TIMEFRAME
            invoke-direct {v1, v2, v3}, $sortCtor
            invoke-interface {p0, v1}, $onSortMethod
            return-void
        """
    }
    replaceSignedOutBridge(FILTERS, "refresh", locals = 4) {
        """
            check-cast p0, $FEED_OPTIONS_VM
            iget-object v0, p0, $callbackField
            if-eqz v0, :dismiss
            new-instance v1, $sortWrapperType
            sget-object v2, $SORT_TYPE->NEW:$SORT_TYPE
            invoke-static {v2}, $FILTERS->refreshSort(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $SORT_TYPE
            invoke-static {p1}, $FILTERS->refreshTimeFrame(Z)Ljava/lang/Object;
            move-result-object v3
            check-cast v3, $SORT_TIMEFRAME
            invoke-direct {v1, v2, v3}, $sortCtor
            invoke-interface {v0, v1}, $onSortMethod
            :dismiss
            iget-object v0, p0, $hideSheetField
            sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            check-cast v0, $stateCastType
            invoke-virtual {v0, v1}, $setValueMethod
            return-void
        """
    }
    tapMethod.addInstructions(
        bestConstIdx + 1,
        """
            iget-object v$freeReg, v$vmReg, $subredditField
            invoke-static {v$itemIdReg, v$freeReg, v$vmReg}, $FILTERS->handleTap(ILjava/lang/Object;Ljava/lang/Object;)Z
            move-result v$freeReg
            if-eqz v$freeReg, :tweakbox_native_item
            sget-object v$freeReg, ${kotlinUnitField()}
            return-object v$freeReg
            :tweakbox_native_item
            iget-object v$freeReg, v$vmReg, $subredditField
            invoke-static {v$freeReg}, $FILTERS->onNativeSortTap(Ljava/lang/Object;)V
            const v$freeReg, $bestId
        """.trimIndent(),
    )

    // 3. Rows that open one of our pickers name a menu that does not exist, so Reddit draws their arrow. Their tap
    // must then go on to the hook above instead of to that menu.
    val menuRead = (bestConstIdx downTo 1).first {
        tapInsns[it].opcode == Opcode.IGET_OBJECT && (tapInsns[it] as ReferenceInstruction).reference == fSubmenuId &&
            tapInsns[it + 1].opcode == Opcode.IF_EQZ
    }
    val menuReg = (tapInsns[menuRead] as TwoRegisterInstruction).registerA
    check(menuReg < 16) { "Feed Options submenu register moved" }
    tapMethod.addInstructions(
        menuRead + 1,
        """
            invoke-static {v$menuReg}, $FILTERS->realMenu(Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object v$menuReg
        """.trimIndent(),
    )
}

@Suppress("LongParameterList")
private fun wireFilterBridges(
    menuType: String,
    menuCtor: MethodReference,
    menuIdField: FieldReference,
    menuTitleResField: FieldReference,
    menuGroupsField: FieldReference,
    groupType: String,
    groupCtor: MethodReference,
    groupIdField: FieldReference,
    groupTitleField: FieldReference,
    groupStyleField: FieldReference,
    groupStyleType: String,
    groupItemsField: FieldReference,
    itemType: String,
    itemCtor: MethodReference,
    fId: FieldReference,
    fSubId: FieldReference,
    fParentId: FieldReference,
    fTitle: FieldReference,
    fRichText: FieldReference,
    fRichUtil: FieldReference,
    fIcon: FieldReference,
    fSubmenuId: FieldReference,
    fSelected: FieldReference,
    fDisabled: FieldReference,
    fCheckMarked: FieldReference,
    fSubtitle: FieldReference,
) {
    replaceSignedOutBridge(FILTERS, "subredditName", locals = 1) {
        """
            check-cast p0, $SUBREDDIT_MODEL
            invoke-virtual {p0}, $SUBREDDIT_MODEL->getDisplayName()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "menuId", locals = 1) {
        """
            check-cast p0, $menuType
            iget v0, p0, $menuIdField
            return v0
        """
    }
    replaceSignedOutBridge(FILTERS, "menuTitleRes", locals = 1) {
        """
            check-cast p0, $menuType
            iget v0, p0, $menuTitleResField
            return v0
        """
    }
    replaceSignedOutBridge(FILTERS, "menuGroups", locals = 1) {
        """
            check-cast p0, $menuType
            iget-object v0, p0, $menuGroupsField
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "newMenu", locals = 1) {
        """
            new-instance v0, $menuType
            invoke-direct {v0, p0, p1, p2, p3}, $menuCtor
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "groupId", locals = 1) {
        """
            check-cast p0, $groupType
            iget v0, p0, $groupIdField
            return v0
        """
    }
    replaceSignedOutBridge(FILTERS, "groupTitle", locals = 1) {
        """
            check-cast p0, $groupType
            iget-object v0, p0, $groupTitleField
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "groupStyle", locals = 1) {
        """
            check-cast p0, $groupType
            iget-object v0, p0, $groupStyleField
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "groupItems", locals = 1) {
        """
            check-cast p0, $groupType
            iget-object v0, p0, $groupItemsField
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "newGroup", locals = 2) {
        """
            new-instance v0, $groupType
            move-object v1, p2
            check-cast v1, $groupStyleType
            invoke-direct {v0, p0, p1, v1, p3}, $groupCtor
            return-object v0
        """
    }
    replaceSignedOutBridge(FILTERS, "itemId", locals = 1) {
        """
            check-cast p0, $itemType
            iget v0, p0, $fId
            return v0
        """
    }
    replaceSignedOutBridge(FILTERS, "itemSelected", locals = 1) {
        """
            check-cast p0, $itemType
            iget-boolean v0, p0, $fSelected
            return v0
        """
    }
    replaceSignedOutBridge(FILTERS, "itemCheckMarked", locals = 1) {
        """
            check-cast p0, $itemType
            iget-boolean v0, p0, $fCheckMarked
            return v0
        """
    }
    replaceSignedOutBridge(FILTERS, "withSelected", locals = 14) {
        """
            move-object/from16 v13, p0
            check-cast v13, $itemType
            new-instance v0, $itemType
            iget v1, v13, $fId
            iget-object v2, v13, $fSubId
            iget-object v3, v13, $fParentId
            iget-object v4, v13, $fTitle
            iget-object v5, v13, $fRichText
            iget-object v6, v13, $fRichUtil
            iget-object v7, v13, $fIcon
            iget-object v8, v13, $fSubmenuId
            move/from16 v9, p1
            iget-boolean v10, v13, $fDisabled
            move/from16 v11, p1
            iget-object v12, v13, $fSubtitle
            invoke-direct/range {v0 .. v12}, $itemCtor
            return-object v0
        """
    }
    // newItem(int id [p0], Integer parentId [p1], String title [p2], Object iconFn2 [p3], Integer submenuId [p4],
    //         boolean selected [p5], boolean checkMarked [p6], String subtitle [p7])
    replaceSignedOutBridge(FILTERS, "newItem", locals = 13) {
        """
            new-instance v0, $itemType
            move/from16 v1, p0
            const/4 v2, 0x0
            move-object/from16 v3, p1
            move-object/from16 v4, p2
            const/4 v5, 0x0
            const/4 v6, 0x0
            move-object/from16 v7, p3
            check-cast v7, Lkotlin/jvm/functions/Function2;
            move-object/from16 v8, p4
            move/from16 v9, p5
            const/4 v10, 0x0
            move/from16 v11, p6
            move-object/from16 v12, p7
            invoke-direct/range {v0 .. v12}, $itemCtor
            return-object v0
        """
    }
}
