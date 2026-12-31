package dev.materialtidal.patches.tidal.layout.sheets

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXPRESSIVE_SHEETS_BRIDGE_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS
import dev.materialtidal.patches.tidal.theme.materialyou.materialYouThemePatch

private val SHEET_CORNER_CHOICES = mapOf(
    "Expressive (28dp Sheets / 22dp Menus, recommended)" to "expressive",
    "Extra Rounded (32dp Sheets / 24dp Menus)" to "extra",
    "Subtle (20dp Sheets / 16dp Menus)" to "rounded",
)

private fun sheetCornerChoiceToCode(value: String?): Int = when (value) {
    "expressive" -> 0
    "extra" -> 1
    "rounded" -> 2
    else -> throw PatchException("Invalid sheetCornerStyle option value: $value")
}

private fun hookAfterInstanceVoid(
    method: MutableMethod,
    bridgeMethodSig: String,
) {
    val (cloned, added) = method.addFreeRegisters(1)
    val saveReg = cloned.implementation!!.registerCount - 1
    val origP0 = cloned.p0Register - 1
    cloned.addInstructions(
        added,
        "move-object/from16 v$saveReg, v$origP0",
    )

    val retIndices = cloned.instructions.withIndex()
        .filter { it.index > added && it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    if (retIndices.isEmpty()) {
        throw PatchException("No return-void found in ${cloned.definingClass}.${cloned.name}")
    }
    for (retIdx in retIndices) {
        // Replace return-void in place so any branch labels targeting return-void land on the hook first.
        cloned.replaceInstruction(
            retIdx,
            "invoke-static/range { v$saveReg .. v$saveReg }, $bridgeMethodSig",
        )
        cloned.addInstructions(retIdx + 1, "return-void")
    }
}

private fun findSingleSurfaceCallIndex(method: MutableMethod): Int {
    val indices = method.instructions.withIndex()
        .filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Landroidx/compose/material3/SurfaceKt;" &&
                        it.name == "Surface-T9BRK9s" &&
                        it.returnType == "V"
                } == true
        }
        .map { it.index }
    if (indices.size != 1) {
        throw PatchException(
            "Expected 1 Surface-T9BRK9s call in ${method.definingClass}.${method.name}, found ${indices.size}"
        )
    }
    return indices.single()
}

@Suppress("unused")
val expressiveSheetsAndMenusPatch = patch(
    name = "M3 sheets & menus",
    description = "Redesigns bottom sheets, context menus, overflow menus, and dialogs with Material 3 styling.",
    default = true,
) {
    category("Layout")
    dependsOn(materialYouThemePatch)

    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val sheetCornerStyleOption by stringOption(
        key = "sheetCornerStyle",
        default = "expressive",
        values = SHEET_CORNER_CHOICES,
        title = "Sheet & menu corner style",
        description = "Corner roundness for bottom sheets, popup menus, and dialogs.",
        required = true,
    )

    val groupedContextMenuCardsOption by booleanOption(
        key = "groupedContextMenuCards",
        default = true,
        title = "Grouped context menu cards",
        description = "Group track, album, playlist, and settings sheet rows as tonal cards.",
        required = true,
    )

    val expressivePopupMenusOption by booleanOption(
        key = "expressivePopupMenus",
        default = true,
        title = "Expressive overflow & dropdown menus",
        description = "Rounded Monet containers, clean spacing, and pill ripples for menus.",
        required = true,
    )

    val expressiveDialogsOption by booleanOption(
        key = "expressiveDialogs",
        default = true,
        title = "M3 dialogs",
        description = "Rounded Monet surfaces and pill buttons for confirmation and selection dialogs.",
        required = true,
    )

    execute {
        // 1. Wire MaterialYouConfig options.
        val configClass = mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
        configClass.methods.single { it.name == "isExpressiveSheetsPatchInstalled" }.returnEarly(true)
        configClass.methods.single { it.name == "isExpressiveSheetsEnabled" }.returnEarly(true)
        configClass.methods.single { it.name == "defaultSheetCornerStyle" }
            .returnEarly(sheetCornerChoiceToCode(sheetCornerStyleOption))
        configClass.methods.single { it.name == "defaultGroupedContextMenuCardsEnabled" }
            .returnEarly(groupedContextMenuCardsOption ?: true)
        configClass.methods.single { it.name == "defaultExpressivePopupMenusEnabled" }
            .returnEarly(expressivePopupMenusOption ?: true)
        configClass.methods.single { it.name == "defaultExpressiveDialogsEnabled" }
            .returnEarly(expressiveDialogsOption ?: true)

        // Hook 1: Universal Material BottomSheetDialog.onStart -> rounded Monet sheet surface,
        // drag handle pill, edge-to-edge nav bar, and specialized header/broadcast styling.
        hookAfterInstanceVoid(
            BottomSheetDialogOnStartFingerprint.matchSingle().method,
            "$EXPRESSIVE_SHEETS_BRIDGE_CLASS->onBottomSheetDialogStart(Landroid/app/Dialog;)V",
        )

        // Hook 2: TIDAL ContextMenu ListAdapter.onBindViewHolder (jr3) -> segmented grouped rows,
        // tonal icon badges, selected/destructive/disabled Monet states.
        ContextMenuAdapterOnBindFingerprint.matchSingle().method.let { m ->
            val (cloned, added) = m.addFreeRegisters(3)
            val regCount = cloned.implementation!!.registerCount
            val sAdapter = regCount - 3
            val sViewHolder = regCount - 2
            val sPosition = regCount - 1
            val origP0 = cloned.p0Register - 3
            val origP1 = cloned.p0Register - 2
            val origP2 = cloned.p0Register - 1

            cloned.addInstructions(
                added,
                """
                    move-object/from16 v$sAdapter, v$origP0
                    move-object/from16 v$sViewHolder, v$origP1
                    move/from16 v$sPosition, v$origP2
                """.trimIndent(),
            )

            // Hook specifically before the normal return following setOnClickListener
            // (never before Kotlin non-null guard throw/return branches at the very end).
            val clickIdx = cloned.instructions.indexOfLast { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroid/view/View;" &&
                            it.name == "setOnClickListener"
                    } == true
            }
            if (clickIdx < 0) {
                throw PatchException("Missing View.setOnClickListener in ${cloned.definingClass}.${cloned.name}")
            }
            val retIdx = clickIdx + 1
            if (retIdx >= cloned.instructions.size || cloned.getInstruction(retIdx).opcode != Opcode.RETURN_VOID) {
                throw PatchException(
                    "Expected return-void right after setOnClickListener in ${cloned.definingClass}.${cloned.name}"
                )
            }
            cloned.addInstructions(
                retIdx,
                "invoke-static/range { v$sAdapter .. v$sPosition }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->onContextMenuItemBound(Ljava/lang/Object;Ljava/lang/Object;I)V",
            )
        }

        // Hook 3: AppCompat ListPopupWindow.show() -> rounded floating Monet PopupWindow background & padding
        // before buildDropDown(), and dividerless clipped DropDownListView right after buildDropDown().
        ListPopupWindowShowFingerprint.matchSingle().method.let { m ->
            val buildIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_DIRECT &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/appcompat/widget/ListPopupWindow;" &&
                            it.name == "buildDropDown" &&
                            it.returnType == "I"
                    } == true
            }
            if (buildIdx < 0) {
                throw PatchException("Missing buildDropDown() in ListPopupWindow.show")
            }
            val p0 = m.p0Register
            if (m.getInstruction(buildIdx + 1).opcode != Opcode.MOVE_RESULT) {
                throw PatchException("Expected move-result after buildDropDown() in ListPopupWindow.show")
            }
            m.addInstructions(
                buildIdx + 2,
                "invoke-static/range { v$p0 .. v$p0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->onListPopupWindowAfterBuild(Ljava/lang/Object;)V",
            )
            m.addInstructions(
                buildIdx,
                "invoke-static/range { v$p0 .. v$p0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->onListPopupWindowBeforeBuild(Ljava/lang/Object;)V",
            )
        }

        // Hook 4: AppCompat MenuAdapter.getView -> expressive 14dp pill rows, Monet checked/icon states.
        MenuAdapterGetViewFingerprint.matchSingle().method.let { m ->
            val (cloned, added) = m.addFreeRegisters(3)
            val regCount = cloned.implementation!!.registerCount
            val sAdapter = regCount - 3
            val sView = regCount - 2
            val sPosition = regCount - 1
            val origP0 = cloned.p0Register - 3
            val origP1 = cloned.p0Register - 2

            cloned.addInstructions(
                added,
                """
                    move-object/from16 v$sAdapter, v$origP0
                    move/from16 v$sPosition, v$origP1
                """.trimIndent(),
            )

            val retIndices = cloned.instructions.withIndex()
                .filter { it.index > added && it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            if (retIndices.isEmpty()) {
                throw PatchException("No return-object found in MenuAdapter.getView")
            }
            for (retIdx in retIndices) {
                val retReg = (cloned.getInstruction(retIdx) as OneRegisterInstruction).registerA
                cloned.addInstructions(
                    retIdx,
                    """
                        move-object/from16 v$sView, v$retReg
                        invoke-static/range { v$sAdapter .. v$sPosition }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->onPopupMenuItemView(Ljava/lang/Object;Landroid/view/View;I)V
                    """.trimIndent(),
                )
            }
        }

        // Hook 5: AppCompat AlertController.installContent -> 28dp Monet AlertDialog container,
        // clean list dividers, and pill action buttons.
        hookAfterInstanceVoid(
            AlertControllerInstallContentFingerprint.matchSingle().method,
            "$EXPRESSIVE_SHEETS_BRIDGE_CLASS->onAlertControllerInstalled(Ljava/lang/Object;)V",
        )

        // Hook 6: Compose M3 SheetBottomTokens drag handle dimensions (40dp x 4.5dp).
        ComposeSheetBottomTokensClinitFingerprint.matchSingle().method.let { m ->
            val dpCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/ui/unit/Dp;" &&
                                it.name == "constructor-impl" &&
                                it.parameterTypes == listOf("F")
                        } == true
                }
                .map { it.index }
            if (dpCalls.size != 2) {
                throw PatchException("Expected 2 Dp.constructor-impl calls in SheetBottomTokens.<clinit>, found ${dpCalls.size}")
            }
            val heightReg = (m.getInstruction(dpCalls[0]) as FiveRegisterInstruction).registerC
            val widthReg = (m.getInstruction(dpCalls[1]) as FiveRegisterInstruction).registerC
            m.addInstructions(
                dpCalls[1],
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getDragHandleWidthDp()F
                    move-result v$widthReg
                """.trimIndent(),
            )
            m.addInstructions(
                dpCalls[0],
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getDragHandleHeightDp()F
                    move-result v$heightReg
                """.trimIndent(),
            )
        }

        // Hook 7: Compose M3 ModalBottomSheetContent-IQkwcL4 -> expressive top corners, Monet surfaceContainer
        // + onSurface contentColor, and 1dp outlineVariant border.
        ComposeModalBottomSheetContentFingerprint.matchSingle().method.let { m ->
            val (cloned, _) = m.addFreeRegisters(4)
            val regCount = cloned.implementation!!.registerCount
            val s0 = regCount - 4
            val s1 = regCount - 3
            val s2 = regCount - 2
            val s3 = regCount - 1
            if (s3 > 255) {
                throw PatchException("Register index overflow in ModalBottomSheetContent: s3=$s3")
            }

            val surfaceIdx = findSingleSurfaceCallIndex(cloned)
            val rangeInsn = cloned.getInstruction(surfaceIdx) as RegisterRangeInstruction
            if (rangeInsn.registerCount != 13) {
                throw PatchException("Unexpected Surface-T9BRK9s registerCount=${rangeInsn.registerCount}")
            }
            val r0 = rangeInsn.startRegister
            val shapeReg = r0 + 1
            val containerReg = r0 + 2
            val containerRegHi = containerReg + 1
            val contentReg = r0 + 4
            val contentRegHi = contentReg + 1
            val borderReg = r0 + 8
            val defaultReg = r0 + 12

            cloned.addInstructionsWithLabels(
                surfaceIdx,
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isExpressiveSheetsEnabled()Z
                    move-result v$s0
                    if-eqz v$s0, :mt_skip_compose_sheet
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSheetCornerRadiusDp()F
                    move-result v$s0
                    move/from16 v$s1, v$s0
                    const/16 v$s2, 0x0
                    const/16 v$s3, 0x0
                    invoke-static/range { v$s0 .. v$s3 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-a9UjIt4(FFFF)Landroidx/compose/foundation/shape/RoundedCornerShape;
                    move-result-object v$shapeReg
                    invoke-static/range { v$containerReg .. v$containerRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveSheetContainerColorCompose(J)J
                    move-result-wide v$containerReg
                    invoke-static/range { v$contentReg .. v$contentRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveSheetContentColorCompose(J)J
                    move-result-wide v$contentReg
                    :mt_skip_compose_sheet
                    nop
                """.trimIndent(),
            )
        }

        // Hook 8: Compose M3 MenuTokens default container shape -> CornerLarge (expressive rounded menus).
        ComposeMenuTokensClinitFingerprint.matchSingle().method.let { m ->
            val shapeIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == "Landroidx/compose/material3/tokens/ShapeKeyTokens;" &&
                            it.name == "CornerExtraSmall"
                    } == true
            }
            if (shapeIdx < 0) {
                throw PatchException("Missing ShapeKeyTokens.CornerExtraSmall in MenuTokens.<clinit>")
            }
            val reg = (m.getInstruction(shapeIdx) as OneRegisterInstruction).registerA
            m.replaceInstruction(
                shapeIdx,
                "sget-object v$reg, Landroidx/compose/material3/tokens/ShapeKeyTokens;->CornerLarge:Landroidx/compose/material3/tokens/ShapeKeyTokens;",
            )
        }

        // Hook 9: Compose M3 MenuKt.DropdownMenuItemHorizontalPadding -> 16dp.
        ComposeMenuKtClinitFingerprint.matchSingle().method.let { m ->
            val sputIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SPUT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == "Landroidx/compose/material3/MenuKt;" &&
                            it.name == "DropdownMenuItemHorizontalPadding" &&
                            it.type == "F"
                    } == true
            }
            if (sputIdx < 0) {
                throw PatchException("Missing DropdownMenuItemHorizontalPadding sput in MenuKt.<clinit>")
            }
            val dpIdx = ((sputIdx - 4).coerceAtLeast(0) until sputIdx).lastOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/unit/Dp;" &&
                            it.name == "constructor-impl" &&
                            it.parameterTypes == listOf("F")
                    } == true
            } ?: throw PatchException("Missing Dp.constructor-impl before DropdownMenuItemHorizontalPadding")
            val reg = (m.getInstruction(dpIdx) as FiveRegisterInstruction).registerC
            m.addInstructions(
                dpIdx,
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getMenuItemHorizontalPaddingDp()F
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // Hook 10: Compose M3 DropdownMenuContent-Qj0Zi0g -> 22dp rounded container, Monet surfaceContainerHigh,
        // elevated shadow, and zero outline border.
        ComposeDropdownMenuContentFingerprint.matchSingle().method.let { m ->
            val (cloned, _) = m.addFreeRegisters(1)
            val regCount = cloned.implementation!!.registerCount
            val s0 = regCount - 1
            if (s0 > 255) {
                throw PatchException("Register index overflow in DropdownMenuContent: s0=$s0")
            }

            val surfaceIdx = findSingleSurfaceCallIndex(cloned)
            val rangeInsn = cloned.getInstruction(surfaceIdx) as RegisterRangeInstruction
            if (rangeInsn.registerCount != 13) {
                throw PatchException("Unexpected Surface-T9BRK9s registerCount=${rangeInsn.registerCount}")
            }
            val r0 = rangeInsn.startRegister
            val shapeReg = r0 + 1
            val containerReg = r0 + 2
            val containerRegHi = containerReg + 1
            val shadowReg = r0 + 7
            val borderReg = r0 + 8

            cloned.addInstructionsWithLabels(
                surfaceIdx,
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isExpressivePopupMenusEnabled()Z
                    move-result v$s0
                    if-eqz v$s0, :mt_skip_compose_menu
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getMenuCornerRadiusDp()F
                    move-result v$s0
                    invoke-static/range { v$s0 .. v$s0 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-0680j_4(F)Landroidx/compose/foundation/shape/RoundedCornerShape;
                    move-result-object v$shapeReg
                    invoke-static/range { v$containerReg .. v$containerRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveMenuContainerColorCompose(J)J
                    move-result-wide v$containerReg
                    const v$shadowReg, 0x41200000
                    const/16 v$borderReg, 0x0
                    :mt_skip_compose_menu
                    nop
                """.trimIndent(),
            )
        }

        // Hook 11: Compose M3 AlertDialogContent-4hvqGtA -> 28dp rounded container, Monet surfaceContainerHigh,
        // zero outline border.
        ComposeAlertDialogContentFingerprint.matchSingle().method.let { m ->
            val (cloned, _) = m.addFreeRegisters(1)
            val regCount = cloned.implementation!!.registerCount
            val s0 = regCount - 1
            if (s0 > 255) {
                throw PatchException("Register index overflow in AlertDialogContent: s0=$s0")
            }

            val surfaceIdx = findSingleSurfaceCallIndex(cloned)
            val rangeInsn = cloned.getInstruction(surfaceIdx) as RegisterRangeInstruction
            if (rangeInsn.registerCount != 13) {
                throw PatchException("Unexpected Surface-T9BRK9s registerCount=${rangeInsn.registerCount}")
            }
            val r0 = rangeInsn.startRegister
            val shapeReg = r0 + 1
            val containerReg = r0 + 2
            val containerRegHi = containerReg + 1

            cloned.addInstructionsWithLabels(
                surfaceIdx,
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isExpressiveDialogsEnabled()Z
                    move-result v$s0
                    if-eqz v$s0, :mt_skip_compose_dialog
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getDialogCornerRadiusDp()F
                    move-result v$s0
                    invoke-static/range { v$s0 .. v$s0 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-0680j_4(F)Landroidx/compose/foundation/shape/RoundedCornerShape;
                    move-result-object v$shapeReg
                    invoke-static/range { v$containerReg .. v$containerRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveDialogContainerColorCompose(J)J
                    move-result-wide v$containerReg
                    :mt_skip_compose_dialog
                    nop
                """.trimIndent(),
            )
        }

        // Hook 12: Compose M3 ModalBottomSheetDialogWrapper.<init> -> 22dp native backdrop blur behind sheet.
        ComposeModalBottomSheetDialogWrapperInitFingerprint.matchSingle().method.let { m ->
            hookAfterInstanceVoid(
                m,
                "$EXPRESSIVE_SHEETS_BRIDGE_CLASS->onComposeBottomSheetWindowCreated(Landroid/app/Dialog;)V",
            )
        }

        // Hook 13: Compose UI DialogWrapper.<init> -> 18dp native backdrop blur behind Compose AlertDialog.
        ComposeDialogWrapperInitFingerprint.matchSingle().method.let { m ->
            hookAfterInstanceVoid(
                m,
                "$EXPRESSIVE_SHEETS_BRIDGE_CLASS->onComposeDialogWindowCreated(Landroid/app/Dialog;)V",
            )
        }

        // Hook 14: Replace TIDAL's legacy Material 2 Swipeable WaveSwitch with real Compose M3 Switch
        // using live Monet SwitchColors and an M3 checkmark icon inside the checked thumb.
        val switchKtClass = mutableClassDefBy("Landroidx/compose/material3/SwitchKt;")
        val m3SwitchMethod = switchKtClass.methods.single {
            it.name == "Switch" && it.parameterTypes.size == 10
        }
        val m3SwitchFn1Type = m3SwitchMethod.parameterTypes[1].toString()
        val m3SwitchFn2Type = m3SwitchMethod.parameterTypes[3].toString()

        val settingsContentMatch = SettingsScreenContentLambdaFingerprint.matchSingle()
        val unitFieldRef = settingsContentMatch.method.instructions.lastOrNull { insn ->
            insn.opcode == Opcode.SGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.name == "a" && it.definingClass == it.type
                } == true
        }?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("Could not resolve Kotlin Unit.INSTANCE field from ${settingsContentMatch.classDef.type}")

        val thumbAdapterClass = mutableClassDefBy(M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS)
        if (!thumbAdapterClass.interfaces.contains(m3SwitchFn2Type)) {
            thumbAdapterClass.interfaces.add(m3SwitchFn2Type)
        }
        thumbAdapterClass.methods.single { it.name == "invoke" }.let { oldInvoke ->
            val newInvoke = ImmutableMethod(
                thumbAdapterClass.type,
                oldInvoke.name,
                oldInvoke.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
                oldInvoke.returnType,
                oldInvoke.accessFlags,
                oldInvoke.annotations,
                oldInvoke.hiddenApiRestrictions,
                MutableMethodImplementation(14),
            ).toMutable()
            newInvoke.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v8, p1
                    check-cast v8, Landroidx/compose/runtime/Composer;
                    move-object/from16 v1, p2
                    check-cast v1, Ljava/lang/Number;
                    invoke-virtual { v1 }, Ljava/lang/Number;->intValue()I
                    move-result v1
                    and-int/lit8 v1, v1, 0x3
                    const/4 v2, 0x2
                    if-ne v1, v2, :mt_draw_check
                    invoke-interface { v8 }, Landroidx/compose/runtime/Composer;->getSkipping()Z
                    move-result v1
                    if-eqz v1, :mt_draw_check
                    invoke-interface { v8 }, Landroidx/compose/runtime/Composer;->skipToGroupEnd()V
                    goto :mt_ret_unit
                    :mt_draw_check
                    sget v0, Lcom/tidal/android/core/compose/R${'$'}drawable;->ic_check:I
                    const/4 v1, 0x0
                    invoke-static { v0, v8, v1 }, Landroidx/compose/ui/res/PainterResources_androidKt;->painterResource(ILandroidx/compose/runtime/Composer;I)Landroidx/compose/ui/graphics/painter/Painter;
                    move-result-object v3
                    const/4 v4, 0x0
                    sget-object v0, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;
                    sget-object v1, Landroidx/compose/material3/SwitchDefaults;->INSTANCE:Landroidx/compose/material3/SwitchDefaults;
                    invoke-virtual { v1 }, Landroidx/compose/material3/SwitchDefaults;->getIconSize-D9Ej5fM()F
                    move-result v1
                    invoke-static { v0, v1 }, Landroidx/compose/foundation/layout/SizeKt;->size-3ABfNKs(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;
                    move-result-object v5
                    iget-boolean v0, p0, $M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS->enabled:Z
                    if-eqz v0, :mt_disabled_icon
                    const/4 v0, 0x3
                    goto :mt_fetch_icon_tint
                    :mt_disabled_icon
                    const/16 v0, 0xb
                    :mt_fetch_icon_tint
                    invoke-static { v0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getM3SwitchColorCompose(I)J
                    move-result-wide v6
                    const/16 v9, 0x30
                    const/4 v10, 0x0
                    invoke-static/range { v3 .. v10 }, Landroidx/compose/material3/IconKt;->Icon-ww6aTOc(Landroidx/compose/ui/graphics/painter/Painter;Ljava/lang/String;Landroidx/compose/ui/Modifier;JLandroidx/compose/runtime/Composer;II)V
                    :mt_ret_unit
                    sget-object v0, $unitFieldRef
                    return-object v0
                """.trimIndent(),
            )
            thumbAdapterClass.methods.remove(oldInvoke)
            thumbAdapterClass.methods.add(newInvoke)
        }

        WaveSwitchImplFingerprint.matchSingle().let { wsMatch ->
            val waveSwitchClass = mutableClassDefBy(wsMatch.classDef.type)
            val wsMethod = wsMatch.method
            val renderM3Switch = ImmutableMethod(
                waveSwitchClass.type,
                "mtRenderM3Switch",
                wsMethod.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(46),
            ).toMutable()
            val slotLoads = (0..15).joinToString("\n") { slot ->
                val targetReg = 1 + slot * 2
                """
                    const/16 v0, $slot
                    invoke-static { v0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getM3SwitchColorCompose(I)J
                    move-result-wide v$targetReg
                """.trimIndent()
            }
            renderM3Switch.addInstructionsWithLabels(
                0,
                """
                    $slotLoads
                    new-instance v0, Landroidx/compose/material3/SwitchColors;
                    const/16 v33, 0x0
                    invoke-direct/range { v0 .. v33 }, Landroidx/compose/material3/SwitchColors;-><init>(JJJJJJJJJJJJJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V
                    move-object/from16 v5, v0
                    move/from16 v0, p6
                    move-object/from16 v1, p2
                    move-object/from16 v2, p5
                    if-nez v2, :mt_has_sw_mod
                    sget-object v2, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;
                    :mt_has_sw_mod
                    and-int/lit8 v4, p1, 0x8
                    if-eqz v4, :mt_keep_enabled
                    const/4 v4, 0x1
                    goto :mt_enabled_done
                    :mt_keep_enabled
                    move/from16 v4, p7
                    :mt_enabled_done
                    if-eqz v0, :mt_no_thumb_icon
                    if-eqz v4, :mt_thumb_disabled
                    sget-object v3, $M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS->INSTANCE_ENABLED:$M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS
                    goto :mt_thumb_done
                    :mt_thumb_disabled
                    sget-object v3, $M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS->INSTANCE_DISABLED:$M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS
                    goto :mt_thumb_done
                    :mt_no_thumb_icon
                    const/4 v3, 0x0
                    :mt_thumb_done
                    move-object/from16 v6, p3
                    move-object/from16 v7, p4
                    const/4 v8, 0x0
                    const/4 v9, 0x0
                    invoke-static/range { v0 .. v9 }, Landroidx/compose/material3/SwitchKt;->Switch(Z${m3SwitchFn1Type}Landroidx/compose/ui/Modifier;${m3SwitchFn2Type}ZLandroidx/compose/material3/SwitchColors;Landroidx/compose/foundation/interaction/MutableInteractionSource;Landroidx/compose/runtime/Composer;II)V
                    return-void
                """.trimIndent(),
            )
            waveSwitchClass.methods.add(renderM3Switch)

            val p0 = wsMethod.p0Register
            if (p0 < 1) {
                throw PatchException("Need >= 1 local register in ${waveSwitchClass.type}.${wsMethod.name}, got p0=$p0")
            }
            val p7 = p0 + 7
            val paramSig = wsMethod.parameterTypes.joinToString("")
            wsMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isExpressiveSheetsEnabled()Z
                    move-result v0
                    if-eqz v0, :mt_orig_wave_switch
                    invoke-static/range { v$p0 .. v$p7 }, ${waveSwitchClass.type}->mtRenderM3Switch($paramSig)V
                    return-void
                    :mt_orig_wave_switch
                    nop
                """.trimIndent(),
            )
        }

        // Hook 15: Audio Settings / Compose Settings Bottom Sheet styling (darker sheet surface,
        // zero TopAppBar elevation, no dead statusBarsPadding inside modal bottom sheet).
        val contentClass = mutableClassDefBy(settingsContentMatch.classDef.type)
        val parentTypeField = contentClass.instanceFields.single {
            it.type == "Lcom/aspiro/wamp/settings/compose/SettingsScreen\$ParentType;"
        }
        val contentEventConsumerField = contentClass.instanceFields.single {
            it.type == m3SwitchFn1Type
        }
        settingsContentMatch.method.let { orig ->
            val (m, added) = orig.addFreeRegisters(3)
            val rc = m.implementation!!.registerCount
            val sParent = rc - 3
            val sConsumer = rc - 2
            val sFlag = rc - 1
            val thisReg = m.p0Register - 3

            m.addInstructionsWithLabels(
                added,
                """
                    move-object/from16 v0, v$thisReg
                    iget-object v0, v0, ${parentTypeField.definingClass}->${parentTypeField.name}:${parentTypeField.type}
                    move-object/from16 v$sParent, v0
                    move-object/from16 v0, v$thisReg
                    iget-object v0, v0, ${contentEventConsumerField.definingClass}->${contentEventConsumerField.name}:${contentEventConsumerField.type}
                    move-object/from16 v$sConsumer, v0
                    invoke-static/range { v$sParent .. v$sConsumer }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->registerSettingsScreenConsumer(Ljava/lang/Object;Ljava/lang/Object;)V
                    invoke-static/range { v$sConsumer .. v$sConsumer }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isSettingsSheetConsumer(Ljava/lang/Object;)Z
                    move-result v$sFlag
                    if-eqz v$sFlag, :mt_skip_content_push
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->pushSettingsSheetComposition()V
                    :mt_skip_content_push
                    nop
                """.trimIndent(),
            )
            val retIndices = m.instructions.withIndex()
                .filter { it.index > added && it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            for (retIdx in retIndices) {
                m.addInstructionsWithLabels(
                    retIdx,
                    """
                        if-eqz v$sFlag, :mt_skip_content_pop
                        invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->popSettingsSheetComposition()V
                        :mt_skip_content_pop
                        nop
                    """.trimIndent(),
                )
            }
        }

        WaveScaffoldFingerprint.matchSingle().method.let { m ->
            val scaffoldIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/material/ScaffoldKt;" &&
                            it.name == "Scaffold-27mzLpw"
                    } == true
            }
            if (scaffoldIdx < 0) {
                throw PatchException("Missing Scaffold-27mzLpw call in ${m.definingClass}.${m.name}")
            }
            val moveWideIdx = (scaffoldIdx - 1 downTo 0).firstOrNull { idx ->
                m.getInstruction(idx).opcode == Opcode.MOVE_RESULT_WIDE
            } ?: throw PatchException("Missing move-result-wide before Scaffold-27mzLpw in ${m.definingClass}.${m.name}")
            val bgReg = (m.getInstruction(moveWideIdx) as OneRegisterInstruction).registerA
            val bgRegHi = bgReg + 1
            m.addInstructions(
                moveWideIdx + 1,
                """
                    invoke-static/range { v$bgReg .. v$bgRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveSettingsSheetSurfaceCompose(J)J
                    move-result-wide v$bgReg
                """.trimIndent(),
            )
        }

        WaveTopAppBarAppBarFingerprint.matchSingle().method.let { m ->
            val surfIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/tidal/wave/components/WaveSurfaceKt;" &&
                            it.name == "b" &&
                            it.returnType == "V"
                    } == true
            }
            if (surfIdx < 0) {
                throw PatchException("Missing WaveSurfaceKt.b in ${m.definingClass}.${m.name}")
            }
            val rangeInsn = m.getInstruction(surfIdx) as RegisterRangeInstruction
            if (rangeInsn.registerCount != 10) {
                throw PatchException("Unexpected WaveSurfaceKt.b registerCount=${rangeInsn.registerCount} in AppBar")
            }
            val r0 = rangeInsn.startRegister
            val colorReg = r0 + 2
            val colorRegHi = colorReg + 1
            val elevReg = r0 + 5
            m.addInstructions(
                surfIdx,
                """
                    invoke-static/range { v$colorReg .. v$colorRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveSettingsSheetSurfaceCompose(J)J
                    move-result-wide v$colorReg
                    invoke-static/range { v$elevReg .. v$elevReg }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveSettingsSheetElevationDp(F)F
                    move-result v$elevReg
                """.trimIndent(),
            )
        }

        SettingsScreenBodyLambdaFingerprint.matchSingle().let { bodyMatch ->
            val bodyClass = mutableClassDefBy(bodyMatch.classDef.type)
            val bodyConsumerField = bodyClass.instanceFields.single {
                it.type == m3SwitchFn1Type
            }
            val (m, added) = bodyMatch.method.addFreeRegisters(2)
            val rc = m.implementation!!.registerCount
            val sConsumer = rc - 2
            val sFlag = rc - 1
            val thisReg = m.p0Register - 2

            // Apply bottom-to-top edits: return pop -> WaveSurfaceKt.b -> statusBarsPadding -> push.
            val retIndices = m.instructions.withIndex()
                .filter { it.index > added && it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            for (retIdx in retIndices) {
                m.addInstructionsWithLabels(
                    retIdx,
                    """
                        if-eqz v$sFlag, :mt_skip_body_pop
                        invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->popSettingsSheetComposition()V
                        :mt_skip_body_pop
                        nop
                    """.trimIndent(),
                )
            }

            val surfIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/tidal/wave/components/WaveSurfaceKt;" &&
                            it.name == "b" &&
                            it.returnType == "V"
                    } == true
            }
            if (surfIdx < 0) {
                throw PatchException("Missing WaveSurfaceKt.b in ${m.definingClass}.${m.name}")
            }
            val surfRange = m.getInstruction(surfIdx) as RegisterRangeInstruction
            val r0 = surfRange.startRegister
            val colorReg = r0 + 2
            val colorRegHi = colorReg + 1
            val elevReg = r0 + 5
            val defaultReg = r0 + 9
            m.addInstructionsWithLabels(
                surfIdx,
                """
                    if-eqz v$sFlag, :mt_skip_body_surf
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsSheetBgCompose()J
                    move-result-wide v$colorReg
                    const/16 v$elevReg, 0x0
                    const/16 v$defaultReg, 0xa
                    :mt_skip_body_surf
                    nop
                """.trimIndent(),
            )

            val statusPadIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/WindowInsetsPadding_androidKt;" &&
                            it.name == "statusBarsPadding"
                    } == true
            }
            if (statusPadIdx < 0) {
                throw PatchException("Missing statusBarsPadding in ${m.definingClass}.${m.name}")
            }
            val statusInsn = m.getInstruction(statusPadIdx) as FiveRegisterInstruction
            val statusModArg = statusInsn.registerC
            val moveResIdx = statusPadIdx + 1
            if (m.getInstruction(moveResIdx).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after statusBarsPadding in ${m.definingClass}.${m.name}")
            }
            val statusModOut = (m.getInstruction(moveResIdx) as OneRegisterInstruction).registerA
            m.replaceInstruction(statusPadIdx, "nop")
            m.replaceInstruction(moveResIdx, "nop")
            m.addInstructionsWithLabels(
                statusPadIdx,
                """
                    if-eqz v$sFlag, :mt_do_status_pad
                    move-object/from16 v$statusModOut, v$statusModArg
                    goto :mt_after_status_pad
                    :mt_do_status_pad
                    invoke-static/range { v$statusModArg .. v$statusModArg }, Landroidx/compose/foundation/layout/WindowInsetsPadding_androidKt;->statusBarsPadding(Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;
                    move-result-object v$statusModOut
                    :mt_after_status_pad
                    nop
                """.trimIndent(),
            )

            m.addInstructionsWithLabels(
                added,
                """
                    iget-object v$sConsumer, v$thisReg, ${bodyConsumerField.definingClass}->${bodyConsumerField.name}:${bodyConsumerField.type}
                    invoke-static/range { v$sConsumer .. v$sConsumer }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isSettingsSheetConsumer(Ljava/lang/Object;)Z
                    move-result v$sFlag
                    if-eqz v$sFlag, :mt_skip_body_push
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->pushSettingsSheetComposition()V
                    :mt_skip_body_push
                    nop
                """.trimIndent(),
            )
        }

        // Hook 16: Lighter grouped segmented M3 Expressive cards on Audio Settings rows
        // (TextRow, ToggleRow, SliderRow) + section header/spacer tuning.
        val textRowMatch = SettingsItemTextRowFingerprint.matchSingle()
        val toggleRowInnerMatch = SettingsItemToggleRowInnerFingerprint.matchSingle()
        val sliderRowMatch = SettingsItemSliderRowFingerprint.matchSingle()
        val sectionRowMatch = SettingsItemSectionRowFingerprint.matchSingle()
        val spaceRowMatch = SettingsItemSpaceEntryFingerprint.matchSingle()

        // Inject shared Modifier helper on SettingsItemTextRow's class.
        val textRowClass = mutableClassDefBy(textRowMatch.classDef.type)
        val applyCardModHelper = ImmutableMethod(
            textRowClass.type,
            "mtApplySettingsCardModifier",
            listOf(
                ImmutableMethodParameter("Landroidx/compose/ui/Modifier;", null, null),
                ImmutableMethodParameter("Ljava/lang/Object;", null, null),
            ),
            "Landroidx/compose/ui/Modifier;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(10),
        ).toMutable()
        applyCardModHelper.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveSettingsCardRole(Ljava/lang/Object;)I
                move-result v0
                if-ltz v0, :mt_no_card
                invoke-static { v0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsCardTopRadiusDp(I)F
                move-result v1
                invoke-static { v0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsCardBottomRadiusDp(I)F
                move-result v2
                invoke-static { v0 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsCardBottomGapDp(I)F
                move-result v7
                const/4 v4, 0x0
                const/4 v5, 0x0
                move v6, v4
                move-object v3, p0
                invoke-static/range { v3 .. v7 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-qDBjuR0(Landroidx/compose/ui/Modifier;FFFF)Landroidx/compose/ui/Modifier;
                move-result-object v3
                move v4, v1
                move v5, v1
                move v6, v2
                move v7, v2
                invoke-static/range { v4 .. v7 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-a9UjIt4(FFFF)Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v4
                invoke-static { v3, v4 }, Landroidx/compose/ui/draw/ClipKt;->clip(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v3
                invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsOptionCardColorCompose()J
                move-result-wide v5
                move-object v7, v4
                move-object v4, v3
                invoke-static/range { v4 .. v7 }, Landroidx/compose/foundation/BackgroundKt;->background-bw27NRU(Landroidx/compose/ui/Modifier;JLandroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_no_card
                return-object p0
            """.trimIndent(),
        )
        textRowClass.methods.add(applyCardModHelper)
        val applyCardModSig = "${textRowClass.type}->mtApplySettingsCardModifier(Landroidx/compose/ui/Modifier;Ljava/lang/Object;)Landroidx/compose/ui/Modifier;"

        // Hook SettingsItemsList...$4 to record non-card class names, push/pop sheet depth,
        // and set/clear pending card role around each row call.
        SettingsItemsListItemLambdaFingerprint.matchSingle().let { itemMatch ->
            val itemClass = mutableClassDefBy(itemMatch.classDef.type)
            val itemsField = itemClass.instanceFields.single { it.type == "Ljava/util/List;" }
            val eventConsumerField = itemClass.instanceFields.single { it.type == m3SwitchFn1Type }
            val (m, added) = itemMatch.method.addFreeRegisters(4)
            val rc = m.implementation!!.registerCount
            val sConsumer = rc - 4
            val sList = rc - 3
            val sIdx = rc - 2
            val sIsSheet = rc - 1
            val thisReg = m.p0Register - 4
            val idxParamReg = thisReg + 2

            fun resolveInstanceOfTypeBefore(targetClassType: String): String {
                val callIdx = m.instructions.indexOfFirst { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == targetClassType
                }
                if (callIdx < 0) {
                    throw PatchException("Missing call to $targetClassType in ${itemClass.type}")
                }
                val instOfIdx = (callIdx - 1 downTo maxOf(0, callIdx - 12)).firstOrNull { idx ->
                    m.getInstruction(idx).opcode == Opcode.INSTANCE_OF
                } ?: throw PatchException("Missing instance-of before $targetClassType in ${itemClass.type}")
                val ref = (m.getInstruction(instOfIdx) as ReferenceInstruction).reference as TypeReference
                return ref.type.removePrefix("L").removeSuffix(";").replace('/', '.')
            }

            val sectionClsDotted = resolveInstanceOfTypeBefore(sectionRowMatch.classDef.type)
            val spaceClsDotted = resolveInstanceOfTypeBefore(spaceRowMatch.classDef.type)

            // Collect row call sites (TextRow, ToggleRow, SliderRow) in descending order.
            val rowTargetClasses = setOf(
                textRowMatch.classDef.type,
                toggleRowInnerMatch.classDef.type,
                sliderRowMatch.classDef.type,
            )
            val rowCallIndices = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass in rowTargetClasses
                }
                .map { it.index }
                .sortedDescending()

            // Return pops first (highest indices), then row set/clear pairs in descending order.
            val retIndices = m.instructions.withIndex()
                .filter { it.index > added && it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .sortedDescending()
            val edits = (
                retIndices.map { it to "ret" } +
                    rowCallIndices.map { it to "row" }
                ).sortedByDescending { it.first }
            for ((idx, kind) in edits) {
                if (kind == "ret") {
                    m.addInstructionsWithLabels(
                        idx,
                        """
                            if-eqz v$sIsSheet, :mt_skip_item_pop
                            invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->popSettingsSheetComposition()V
                            :mt_skip_item_pop
                            nop
                        """.trimIndent(),
                    )
                } else {
                    m.addInstructions(
                        idx + 1,
                        "invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->clearPendingSettingsCardRole()V",
                    )
                    m.addInstructions(
                        idx,
                        "invoke-static/range { v$sConsumer .. v$sIdx }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->setPendingSettingsCardRole(Ljava/lang/Object;Ljava/util/List;I)V",
                    )
                }
            }

            m.addInstructionsWithLabels(
                added,
                """
                    const-string v$sConsumer, "$sectionClsDotted"
                    const-string v$sList, "$spaceClsDotted"
                    invoke-static/range { v$sConsumer .. v$sList }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->setSettingsNonCardClasses(Ljava/lang/String;Ljava/lang/String;)V
                    iget-object v$sConsumer, v$thisReg, ${eventConsumerField.definingClass}->${eventConsumerField.name}:${eventConsumerField.type}
                    iget-object v$sList, v$thisReg, ${itemsField.definingClass}->${itemsField.name}:${itemsField.type}
                    move/from16 v$sIdx, v$idxParamReg
                    invoke-static/range { v$sConsumer .. v$sConsumer }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isSettingsSheetConsumer(Ljava/lang/Object;)Z
                    move-result v$sIsSheet
                    if-eqz v$sIsSheet, :mt_skip_item_push
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->pushSettingsSheetComposition()V
                    :mt_skip_item_push
                    nop
                """.trimIndent(),
            )
        }

        // Resolve WaveTextStyle class + subtitle style field ("h", 14sp) so SectionRow can
        // step down from gigantic 24sp ("c") inside compact bottom sheets.
        val sectionStyleField = sectionRowMatch.method.instructions
            .filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.name == "c" && it.type.startsWith("L") }
            ?: throw PatchException("Missing section WaveTextStyle field (c) in SettingsItemSectionRow")
        val subtitleStyleField = textRowMatch.method.instructions
            .filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == sectionStyleField.definingClass && it.name == "h" }
            ?: throw PatchException("Missing subtitle WaveTextStyle field (h) in SettingsItemTextRow")

        // Apply rounded card wrapper & compact inner padding inside SettingsItemTextRow.
        textRowMatch.method.let { orig ->
            val (m, _) = orig.addFreeRegisters(3)
            val rc = m.implementation!!.registerCount
            val t0 = rc - 3
            val t1 = rc - 2
            val t2 = rc - 1
            val itemParamReg = m.p0Register - 3
            val modIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/Modifier;" && it.name == "Companion"
                    } == true
            }
            if (modIdx < 0) {
                throw PatchException("Missing Modifier.Companion in SettingsItemTextRow")
            }
            val modReg = (m.getInstruction(modIdx) as OneRegisterInstruction).registerA
            // Original bytecode ends the optional clickable branch with a devirtualized
            // Modifier$Companion.then(v7) call on a copy of modReg. Because modReg is now
            // typed as Modifier (interface) instead of Modifier$Companion, leaving that
            // call in place causes an ART VerifyError AND would apply the card modifier
            // twice. Nopping both instructions leaves v7 directly as cardMod.clickable(...)
            // (when clickable) or cardMod (when non-clickable).
            val thenIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/Modifier\$Companion;" &&
                            it.name == "then"
                    } == true
            }
            if (thenIdx < 0) {
                throw PatchException("Missing Modifier\$Companion.then in SettingsItemTextRow")
            }
            if (m.getInstruction(thenIdx + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after Modifier\$Companion.then in SettingsItemTextRow")
            }
            val thenReceiverReg = (m.getInstruction(thenIdx) as FiveRegisterInstruction).registerC
            val padIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/tidal/wave/theme/WavePaddingKt;" &&
                            it.name == "c"
                    } == true
            }
            if (padIdx < 0) {
                throw PatchException("Missing WavePaddingKt.c in SettingsItemTextRow")
            }
            if (m.getInstruction(padIdx + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after WavePaddingKt.c in SettingsItemTextRow")
            }
            val padModReg = (m.getInstruction(padIdx) as FiveRegisterInstruction).registerC
            val padOutReg = (m.getInstruction(padIdx + 1) as OneRegisterInstruction).registerA

            // Bottom-to-top edits: padIdx > thenIdx > modIdx.
            m.replaceInstruction(padIdx, "nop")
            m.replaceInstruction(padIdx + 1, "nop")
            m.addInstructions(
                padIdx,
                """
                    move-object/from16 v$t0, v$padModReg
                    const v$t1, 0x41800000
                    invoke-static/range { v$t1 .. v$t1 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsRowHorizontalPaddingDp(F)F
                    move-result v$t1
                    const v$t2, 0x41800000
                    invoke-static/range { v$t2 .. v$t2 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsTextRowVerticalPaddingDp(F)F
                    move-result v$t2
                    invoke-static/range { v$t0 .. v$t2 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;
                    move-result-object v$padOutReg
                """.trimIndent(),
            )
            // Restore Modifier.Companion into both modReg and thenReceiverReg so inner
            // Column/Row/Text nodes never inherit the outer card's padding/clip/background.
            m.replaceInstruction(
                thenIdx,
                "sget-object v$modReg, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;",
            )
            m.replaceInstruction(
                thenIdx + 1,
                "sget-object v$thenReceiverReg, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;",
            )
            m.addInstructions(
                modIdx + 1,
                """
                    move-object/from16 v$t0, v$modReg
                    move-object/from16 v$t1, v$itemParamReg
                    invoke-static/range { v$t0 .. v$t1 }, $applyCardModSig
                    move-result-object v$modReg
                """.trimIndent(),
            )
        }

        // Apply rounded card wrapper, compact padding, 2-line title, tighter switch gap,
        // and fix hardcoded Color.White icon tint inside SettingsItemToggleRow.
        toggleRowInnerMatch.method.let { orig ->
            val (m, _) = orig.addFreeRegisters(2)
            val rc = m.implementation!!.registerCount
            val t0 = rc - 2
            val t1 = rc - 1

            val whiteIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/graphics/Color\$Companion;" &&
                            it.name == "getWhite-0d7_KjU"
                    } == true
            }
            val modIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/Modifier;" && it.name == "Companion"
                    } == true
            }
            if (modIdx < 0) {
                throw PatchException("Missing Modifier.Companion in SettingsItemToggleRow")
            }
            val interIdx = (modIdx - 1 downTo maxOf(0, modIdx - 8)).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.CHECK_CAST &&
                    ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                    "Landroidx/compose/foundation/interaction/MutableInteractionSource;"
            } ?: throw PatchException("Missing MutableInteractionSource check-cast before Modifier.Companion in SettingsItemToggleRow")
            val interReg = (m.getInstruction(interIdx) as OneRegisterInstruction).registerA
            val modReg = (m.getInstruction(modIdx) as OneRegisterInstruction).registerA

            val padIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/PaddingKt;" &&
                            it.name == "padding-VpY3zN4"
                    } == true
            }
            val toggleIdx = ((modIdx + 1) until (if (padIdx >= 0) padIdx else m.instructions.size)).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/selection/ToggleableKt;" &&
                            it.name == "toggleable-O2vRcR0\$default"
                    } == true
            } ?: throw PatchException("Missing ToggleableKt.toggleable-O2vRcR0\$default in SettingsItemToggleRow")
            if (m.getInstruction(toggleIdx + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after ToggleableKt.toggleable-O2vRcR0\$default in SettingsItemToggleRow")
            }
            val titleTextIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/tidal/wave/components/WaveTextKt;" &&
                            it.name == "b"
                    } == true
            }
            val medGapIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == "Lcom/tidal/wave/designtokens/WaveSpacing;" &&
                            it.name == "Medium"
                    } == true
            }

            // Bottom-to-top edits: medGapIdx -> titleTextIdx -> whiteIdx -> padIdx -> toggleIdx -> modIdx.
            if (medGapIdx >= 0) {
                val gapReg = (m.getInstruction(medGapIdx) as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    medGapIdx,
                    "sget-object v$gapReg, Lcom/tidal/wave/designtokens/WaveSpacing;->Small:Lcom/tidal/wave/designtokens/WaveSpacing;",
                )
            }
            if (titleTextIdx >= 0) {
                val maxLinesReg = (m.getInstruction(titleTextIdx) as RegisterRangeInstruction).startRegister + 15
                m.addInstructions(
                    titleTextIdx,
                    "const/16 v$maxLinesReg, 0x2",
                )
            }
            if (whiteIdx >= 0 && m.getInstruction(whiteIdx + 1).opcode == Opcode.MOVE_RESULT_WIDE) {
                val resReg = (m.getInstruction(whiteIdx + 1) as OneRegisterInstruction).registerA
                m.addInstructions(
                    whiteIdx + 2,
                    """
                        invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getOnSurfaceCompose()J
                        move-result-wide v$resReg
                    """.trimIndent(),
                )
            }
            if (padIdx >= 0) {
                val five = m.getInstruction(padIdx) as FiveRegisterInstruction
                val horizReg = five.registerD
                val vertReg = five.registerE
                m.addInstructions(
                    padIdx,
                    """
                        invoke-static/range { v$horizReg .. v$horizReg }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsRowHorizontalPaddingDp(F)F
                        move-result v$horizReg
                        invoke-static/range { v$vertReg .. v$vertReg }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsToggleRowVerticalPaddingDp(F)F
                        move-result v$vertReg
                    """.trimIndent(),
                )
            }
            // Apply the card modifier ONLY to the toggleable(...) receiver argument (a temp range
            // register) and restore Modifier.Companion right after the call. The shared modReg is never
            // mutated, so padding/clip/background can never leak into the title/description Text nodes
            // (which caused clipped glyph corners and a shifted title).
            val toggleRange = m.getInstruction(toggleIdx) as RegisterRangeInstruction
            val recvReg = toggleRange.startRegister
            val keyReg = recvReg + 2
            m.addInstructions(
                toggleIdx + 2,
                "sget-object v$recvReg, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;",
            )
            m.addInstructions(
                toggleIdx,
                """
                    move-object/from16 v$t0, v$recvReg
                    move-object/from16 v$t1, v$keyReg
                    invoke-static/range { v$t0 .. v$t1 }, $applyCardModSig
                    move-result-object v$t0
                    move-object/from16 v$recvReg, v$t0
                """.trimIndent(),
            )
        }

        // Apply rounded card wrapper & compact inner padding inside outer SliderRow
        // (so the whole row, not just the track, is inside the rounded card).
        SliderRowOuterFingerprint.matchSingle().method.let { orig ->
            val (m, _) = orig.addFreeRegisters(3)
            val rc = m.implementation!!.registerCount
            val t0 = rc - 3
            val t1 = rc - 2
            val t2 = rc - 1
            val fillIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/SizeKt;" &&
                            it.name == "fillMaxWidth\$default"
                    } == true
            }
            if (fillIdx < 0) {
                throw PatchException("Missing SizeKt.fillMaxWidth\$default in SliderRow")
            }
            val stateIdx = (fillIdx - 1 downTo maxOf(0, fillIdx - 12)).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.CHECK_CAST &&
                    ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                    "Landroidx/compose/runtime/MutableFloatState;"
            } ?: throw PatchException("Missing MutableFloatState check-cast before fillMaxWidth\$default in SliderRow")
            val padIdx = (fillIdx + 1 until m.instructions.size).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/tidal/wave/theme/WavePaddingKt;" &&
                            it.name == "c"
                    } == true
            } ?: throw PatchException("Missing WavePaddingKt.c after fillMaxWidth\$default in SliderRow")
            if (m.getInstruction(padIdx + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after WavePaddingKt.c in SliderRow")
            }
            if (m.getInstruction(fillIdx + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after SizeKt.fillMaxWidth\$default in SliderRow")
            }
            val padModReg = (m.getInstruction(padIdx) as FiveRegisterInstruction).registerC
            val padOutReg = (m.getInstruction(padIdx + 1) as OneRegisterInstruction).registerA
            val modReg = (m.getInstruction(fillIdx) as FiveRegisterInstruction).registerC
            val stateReg = (m.getInstruction(stateIdx) as OneRegisterInstruction).registerA

            // Bottom-to-top edits: padIdx > fillIdx + 2 > fillIdx.
            m.replaceInstruction(padIdx, "nop")
            m.replaceInstruction(padIdx + 1, "nop")
            m.addInstructions(
                padIdx,
                """
                    move-object/from16 v$t0, v$padModReg
                    const v$t1, 0x41800000
                    invoke-static/range { v$t1 .. v$t1 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsRowHorizontalPaddingDp(F)F
                    move-result v$t1
                    const v$t2, 0x41800000
                    invoke-static/range { v$t2 .. v$t2 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsTextRowVerticalPaddingDp(F)F
                    move-result v$t2
                    invoke-static/range { v$t0 .. v$t2 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;
                    move-result-object v$padOutReg
                """.trimIndent(),
            )
            // Restore Modifier.Companion immediately after fillMaxWidth$default consumes cardMod.
            m.addInstructions(
                fillIdx + 2,
                "sget-object v$modReg, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;",
            )
            m.addInstructions(
                fillIdx,
                """
                    move-object/from16 v$t0, v$modReg
                    move-object/from16 v$t1, v$stateReg
                    invoke-static/range { v$t0 .. v$t1 }, $applyCardModSig
                    move-result-object v$modReg
                """.trimIndent(),
            )
        }

        // Tighten section header padding & shrink 24sp header to crisp 14sp inside Bottom Sheet.
        sectionRowMatch.method.let { m ->
            val padIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/PaddingKt;" &&
                            it.name == "padding-3ABfNKs"
                    } == true
            }
            if (padIdx >= 0) {
                val (cloned, _) = m.addFreeRegisters(5)
                val rc = cloned.implementation!!.registerCount
                val t0 = rc - 5
                val t1 = rc - 4
                val t2 = rc - 3
                val t3 = rc - 2
                val t4 = rc - 1
                val newPadIdx = cloned.instructions.indexOfFirst { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/foundation/layout/PaddingKt;" &&
                                it.name == "padding-3ABfNKs"
                        } == true
                }
                val styleIdx = cloned.instructions.indexOfFirst { insn ->
                    insn.opcode == Opcode.SGET_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                            it.definingClass == sectionStyleField.definingClass && it.name == "c"
                        } == true
                }
                val five = cloned.getInstruction(newPadIdx) as FiveRegisterInstruction
                val modReg = five.registerC
                val allPadReg = five.registerD
                val moveOut = (cloned.getInstruction(newPadIdx + 1) as OneRegisterInstruction).registerA

                // Apply higher index (newPadIdx) first.
                cloned.replaceInstruction(newPadIdx, "move-object/from16 v$t0, v$modReg")
                cloned.replaceInstruction(
                    newPadIdx + 1,
                    "move/from16 v$t1, v$allPadReg",
                )
                cloned.addInstructions(
                    newPadIdx + 2,
                    """
                        invoke-static/range { v$t1 .. v$t1 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsSectionTopPaddingDp(F)F
                        move-result v$t2
                        invoke-static/range { v$t1 .. v$t1 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsSectionBottomPaddingDp(F)F
                        move-result v$t4
                        invoke-static/range { v$t1 .. v$t1 }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsSectionHorizontalPaddingDp(F)F
                        move-result v$t1
                        move/from16 v$t3, v$t1
                        invoke-static/range { v$t0 .. v$t4 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-qDBjuR0(Landroidx/compose/ui/Modifier;FFFF)Landroidx/compose/ui/Modifier;
                        move-result-object v$moveOut
                    """.trimIndent(),
                )
                if (styleIdx in 0 until newPadIdx) {
                    val styleReg = (cloned.getInstruction(styleIdx) as OneRegisterInstruction).registerA
                    cloned.addInstructionsWithLabels(
                        styleIdx + 1,
                        """
                            invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isSettingsSheetActive()Z
                            move-result v$t0
                            if-eqz v$t0, :mt_keep_sec_style
                            sget-object v$styleReg, ${subtitleStyleField.definingClass}->${subtitleStyleField.name}:${subtitleStyleField.type}
                            :mt_keep_sec_style
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        // Slightly compact section spacer height inside Bottom Sheet.
        spaceRowMatch.method.let { m ->
            val dpIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/unit/Dp;" &&
                            it.name == "constructor-impl"
                    } == true
            }
            if (dpIdx >= 0) {
                val reg = (m.getInstruction(dpIdx) as FiveRegisterInstruction).registerC
                m.addInstructions(
                    dpIdx,
                    """
                        invoke-static { v$reg }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getSettingsSpacerHeightDp(F)F
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }

        // Hook 17: Full M3 Expressive styling & contrast fixes for QualitySelectorBottomSheet
        // (WiFi / Mobile Data streaming quality submenus).
        QualitySelectorBottomSheetFingerprint.matchSingle().method.let { m ->
            val retIndices = m.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .sortedDescending()
            for (retIdx in retIndices) {
                m.addInstructions(
                    retIdx,
                    "invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->popSettingsSheetComposition()V",
                )
            }
            val colorResIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/res/ColorResources_androidKt;" &&
                            it.name == "colorResource"
                    } == true
            }
            if (colorResIdx >= 0 && m.getInstruction(colorResIdx + 1).opcode == Opcode.MOVE_RESULT_WIDE) {
                val resReg = (m.getInstruction(colorResIdx + 1) as OneRegisterInstruction).registerA
                val resRegHi = resReg + 1
                m.addInstructions(
                    colorResIdx + 2,
                    """
                        invoke-static/range { v$resReg .. v$resRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveQualityDragHandleColorCompose(J)J
                        move-result-wide v$resReg
                    """.trimIndent(),
                )
            }
            m.addInstructions(
                0,
                "invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->pushSettingsSheetComposition()V",
            )
        }

        QualitySelectorScreenLambdaFingerprint.matchSingle().let { qScreenMatch ->
            val qScreenClass = mutableClassDefBy(qScreenMatch.classDef.type)
            val showBackField = qScreenClass.instanceFields.single { it.type == "Z" }
            val (m, added) = qScreenMatch.method.addFreeRegisters(2)
            val rc = m.implementation!!.registerCount
            val sTmp = rc - 2
            val sFlag = rc - 1
            val thisReg = m.p0Register - 2
            val retIndices = m.instructions.withIndex()
                .filter { it.index > added && it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            for (retIdx in retIndices) {
                m.addInstructionsWithLabels(
                    retIdx,
                    """
                        if-eqz v$sFlag, :mt_q_skip_pop
                        invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->popSettingsSheetComposition()V
                        :mt_q_skip_pop
                        nop
                    """.trimIndent(),
                )
            }
            m.addInstructionsWithLabels(
                added,
                """
                    move-object/from16 v0, v$thisReg
                    iget-boolean v0, v0, ${showBackField.definingClass}->${showBackField.name}:${showBackField.type}
                    move/from16 v$sTmp, v0
                    if-nez v$sTmp, :mt_q_not_sheet
                    const/4 v$sFlag, 0x1
                    invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->pushSettingsSheetComposition()V
                    goto :mt_q_after_push
                    :mt_q_not_sheet
                    const/4 v$sFlag, 0x0
                    :mt_q_after_push
                    nop
                """.trimIndent(),
            )
        }

        QualitySelectorTopBarLambdaFingerprint.matchSingle().method.let { orig ->
            val (m, _) = orig.addFreeRegisters(1)
            val sTmp = m.implementation!!.registerCount - 1
            val statusPadIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/WindowInsetsPadding_androidKt;" &&
                            it.name == "statusBarsPadding"
                    } == true
            }
            if (statusPadIdx >= 0 && m.getInstruction(statusPadIdx + 1).opcode == Opcode.MOVE_RESULT_OBJECT) {
                val statusModArg = (m.getInstruction(statusPadIdx) as FiveRegisterInstruction).registerC
                val statusModOut = (m.getInstruction(statusPadIdx + 1) as OneRegisterInstruction).registerA
                m.replaceInstruction(statusPadIdx, "nop")
                m.replaceInstruction(statusPadIdx + 1, "nop")
                m.addInstructionsWithLabels(
                    statusPadIdx,
                    """
                        invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->isSettingsSheetActive()Z
                        move-result v$sTmp
                        if-eqz v$sTmp, :mt_q_do_status_pad
                        move-object/from16 v$statusModOut, v$statusModArg
                        goto :mt_q_after_status_pad
                        :mt_q_do_status_pad
                        invoke-static/range { v$statusModArg .. v$statusModArg }, Landroidx/compose/foundation/layout/WindowInsetsPadding_androidKt;->statusBarsPadding(Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;
                        move-result-object v$statusModOut
                        :mt_q_after_status_pad
                        nop
                    """.trimIndent(),
                )
            }
        }

        QualitySelectorBodyLambdaFingerprint.matchSingle().method.let { m ->
            val padIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/PaddingKt;" &&
                            it.name == "padding-VpY3zN4\$default"
                    } == true
            }
            if (padIdx >= 0) {
                val horizReg = (m.getInstruction(padIdx) as FiveRegisterInstruction).registerD
                m.addInstructions(
                    padIdx,
                    """
                        invoke-static/range { v$horizReg .. v$horizReg }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getQualityHorizontalPaddingDp(F)F
                        move-result v$horizReg
                    """.trimIndent(),
                )
            }
        }

        QualitySelectorContentFingerprint.matchSingle().method.let { m ->
            val edits = mutableListOf<Pair<Int, String>>()
            val bgIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BackgroundKt;" &&
                            it.name == "background-bw27NRU\$default"
                    } == true
            }
            if (bgIdx >= 0) {
                val rangeInsn = m.getInstruction(bgIdx) as RegisterRangeInstruction
                val bgReg = rangeInsn.startRegister + 1
                val bgRegHi = bgReg + 1
                edits.add(bgIdx to "bg:$bgReg:$bgRegHi")
                val clipIdx = (bgIdx - 1 downTo maxOf(0, bgIdx - 10)).firstOrNull { idx ->
                    val insn = m.getInstruction(idx)
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.returnType == "Landroidx/compose/ui/Modifier;" &&
                                it.parameterTypes.size == 2 &&
                                it.parameterTypes[0].toString() == "Landroidx/compose/ui/Modifier;" &&
                                it.parameterTypes[1].toString() == "F"
                        } == true
                }
                if (clipIdx != null) {
                    val radReg = (m.getInstruction(clipIdx) as FiveRegisterInstruction).registerD
                    edits.add(clipIdx to "rad:$radReg")
                }
            }
            m.instructions.withIndex().forEach { (idx, insn) ->
                if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == "Landroidx/compose/ui/graphics/Color\$Companion;" &&
                        (ref.name == "getWhite-0d7_KjU" || ref.name == "getCyan-0d7_KjU") &&
                        m.getInstruction(idx + 1).opcode == Opcode.MOVE_RESULT_WIDE
                    ) {
                        val resReg = (m.getInstruction(idx + 1) as OneRegisterInstruction).registerA
                        val helper = if (ref.name == "getWhite-0d7_KjU") "getOnSurfaceCompose" else "getPrimaryAccentCompose"
                        edits.add(idx to "color:$resReg:$helper")
                    }
                }
            }
            for ((idx, spec) in edits.sortedByDescending { it.first }) {
                val parts = spec.split(":")
                when (parts[0]) {
                    "bg" -> m.addInstructions(
                        idx,
                        """
                            invoke-static/range { v${parts[1]} .. v${parts[2]} }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveQualityCardColorCompose(J)J
                            move-result-wide v${parts[1]}
                        """.trimIndent(),
                    )
                    "rad" -> m.addInstructions(
                        idx,
                        """
                            invoke-static/range { v${parts[1]} .. v${parts[1]} }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getQualityCardCornerRadiusDp(F)F
                            move-result v${parts[1]}
                        """.trimIndent(),
                    )
                    "color" -> m.addInstructions(
                        idx + 2,
                        """
                            invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->${parts[2]}()J
                            move-result-wide v${parts[1]}
                        """.trimIndent(),
                    )
                }
            }
        }

        QualityRowFingerprint.matchSingle().method.let { m ->
            val colorGets = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.SGET_WIDE &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name in setOf("g", "f", "e")
                }
                .sortedByDescending { it.index }
            for ((idx, insn) in colorGets) {
                val fname = ((insn as ReferenceInstruction).reference as FieldReference).name
                val reg = (insn as OneRegisterInstruction).registerA
                val regHi = reg + 1
                val helper = if (fname == "f") "resolveQualitySubtitleColorCompose" else "resolveQualityTitleColorCompose"
                m.addInstructions(
                    idx + 1,
                    """
                        invoke-static/range { v$reg .. v$regHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->$helper(J)J
                        move-result-wide v$reg
                    """.trimIndent(),
                )
            }
        }

        LowQualityDropdownFingerprint.matchSingle().method.let { m ->
            val edits = mutableListOf<Pair<Int, String>>()
            m.instructions.withIndex().forEach { (idx, insn) ->
                if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == "Landroidx/compose/ui/graphics/Color\$Companion;" &&
                        ref.name == "getWhite-0d7_KjU" &&
                        m.getInstruction(idx + 1).opcode == Opcode.MOVE_RESULT_WIDE
                    ) {
                        val resReg = (m.getInstruction(idx + 1) as OneRegisterInstruction).registerA
                        edits.add(idx to "white:$resReg")
                    }
                } else if (insn.opcode == Opcode.INVOKE_STATIC_RANGE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == "Landroidx/compose/foundation/BackgroundKt;" &&
                        ref.name == "background-bw27NRU\$default"
                    ) {
                        val rangeInsn = insn as RegisterRangeInstruction
                        val bgReg = rangeInsn.startRegister + 1
                        val bgRegHi = bgReg + 1
                        edits.add(idx to "bg:$bgReg:$bgRegHi")
                    }
                }
            }
            for ((idx, spec) in edits.sortedByDescending { it.first }) {
                val parts = spec.split(":")
                if (parts[0] == "white") {
                    m.addInstructions(
                        idx + 2,
                        """
                            invoke-static {}, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->getOnSurfaceCompose()J
                            move-result-wide v${parts[1]}
                        """.trimIndent(),
                    )
                } else {
                    m.addInstructions(
                        idx,
                        """
                            invoke-static/range { v${parts[1]} .. v${parts[2]} }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveQualityDropdownBgCompose(J)J
                            move-result-wide v${parts[1]}
                        """.trimIndent(),
                    )
                }
            }
        }

        QualitySelectorDividerFingerprint.matchSingle().method.let { m ->
            val colorResIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/res/ColorResources_androidKt;" &&
                            it.name == "colorResource"
                    } == true
            }
            if (colorResIdx >= 0 && m.getInstruction(colorResIdx + 1).opcode == Opcode.MOVE_RESULT_WIDE) {
                val resReg = (m.getInstruction(colorResIdx + 1) as OneRegisterInstruction).registerA
                val resRegHi = resReg + 1
                m.addInstructions(
                    colorResIdx + 2,
                    """
                        invoke-static/range { v$resReg .. v$resRegHi }, $EXPRESSIVE_SHEETS_BRIDGE_CLASS->resolveQualityDividerColorCompose(J)J
                        move-result-wide v$resReg
                    """.trimIndent(),
                )
            }
        }
    }
}
