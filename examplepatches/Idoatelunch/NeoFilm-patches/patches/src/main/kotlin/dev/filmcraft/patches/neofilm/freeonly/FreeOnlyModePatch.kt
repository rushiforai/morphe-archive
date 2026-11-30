package dev.filmcraft.patches.neofilm.freeonly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.pairIpCompatibilityPatch
import dev.filmcraft.patches.shared.Constants

private const val FREE_ONLY_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/FreeOnlyModeHook;"

@Suppress("unused")
val freeOnlyModePatch = patch(
    name = "Free-only mode",
    description = "Declutters unavailable Pro/VIP interface elements for free users: promotional popups, upgrade banners, locked film stocks, unavailable Recipe Lab and Darkroom controls, upgrade buttons, premium badges and empty spaces. Eight options and a master switch are available in NeoFilm Settings → FilmCraft → Free-only mode; reopen or restart as needed. Does not grant paid features and retains Restore Purchases.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(pairIpCompatibilityPatch, neofilmExtensionPatch)

    val hideProPopups by booleanOption(
        key = "hideProPopups",
        default = true,
        title = "Hide Pro promotional popups",
        description = "Suppresses automatic onboarding and unsolicited Pro paywall popups while keeping Restore Purchases available in Settings."
    )

    val hideUpgradeBanners by booleanOption(
        key = "hideUpgradeBanners",
        default = true,
        title = "Hide upgrade banners",
        description = "Hides the NEOFILM PRO upgrade banner card at the top of Settings."
    )

    val hideLockedPresets by booleanOption(
        key = "hideLockedPresets",
        default = true,
        title = "Hide locked film presets",
        description = "Filters Pro-locked film stocks and empty mood tabs out of both the Camera Film Selector and Darkroom Film Picker."
    )

    val hideUnavailableRecipeControls by booleanOption(
        key = "hideUnavailableRecipeControls",
        default = true,
        title = "Hide unavailable Recipe Lab controls",
        description = "Hides the Pro-only Import LUT button in the film drawer and hides the Recipe Lab Save button once the free recipe slot is already used."
    )

    val hideUnavailableDarkroomFeatures by booleanOption(
        key = "hideUnavailableDarkroomFeatures",
        default = true,
        title = "Hide unavailable Darkroom features",
        description = "Hides Pro-only Darkroom menu items such as Import .CUBE LUT."
    )

    val hideUpgradeButtons by booleanOption(
        key = "hideUpgradeButtons",
        default = true,
        title = "Hide prominent upgrade buttons",
        description = "Hides Pro-only Custom Stamp and locked Hardware & Sound style cards in Settings."
    )

    val removePremiumBadges by booleanOption(
        key = "removePremiumBadges",
        default = true,
        title = "Remove redundant premium badges",
        description = "Removes Pro badge icons and PRO pill tags across Camera, Film Selector, Darkroom, Studio, and Settings."
    )

    val collapseEmptySpaces by booleanOption(
        key = "collapseEmptySpaces",
        default = true,
        title = "Remove empty spaces",
        description = "Collapses spacers, dividers, and empty slots left behind by hidden Pro UI elements."
    )

    execute {
        // 1. Register patch installation & patch-time initial defaults in FilmCraftConfig
        setFilmCraftConfigBoolean("isFreeOnlyPatchInstalled", true)
        setFilmCraftConfigBoolean("defaultFreeOnlyMasterEnabled", true)
        setFilmCraftConfigBoolean("defaultHideProPopups", hideProPopups != false)
        setFilmCraftConfigBoolean("defaultHideUpgradeBanners", hideUpgradeBanners != false)
        setFilmCraftConfigBoolean("defaultHideLockedPresets", hideLockedPresets != false)
        setFilmCraftConfigBoolean("defaultHideUnavailableRecipeControls", hideUnavailableRecipeControls != false)
        setFilmCraftConfigBoolean("defaultHideUnavailableDarkroomFeatures", hideUnavailableDarkroomFeatures != false)
        setFilmCraftConfigBoolean("defaultHideUpgradeButtons", hideUpgradeButtons != false)
        setFilmCraftConfigBoolean("defaultRemovePremiumBadges", removePremiumBadges != false)
        setFilmCraftConfigBoolean("defaultCollapseEmptySpaces", collapseEmptySpaces != false)

        // Helper to locate balanced startRestartGroup (X(I)Composer) & endRestartGroup (u()Scope)
        fun findRestartGroupMethods(method: MutableMethod): Triple<Int, Int, MethodReference> {
            val insns = method.implementation!!.instructions.toList()
            var startIdx = -1
            var composerReg = -1
            var composerType = ""
            for (i in 0 until minOf(25, insns.size)) {
                val insn = insns[i]
                if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.parameterTypes == listOf("I") && ref.returnType == ref.definingClass) {
                        startIdx = i
                        composerReg = insn.registersUsed[0]
                        composerType = ref.definingClass
                        break
                    }
                }
            }
            if (startIdx < 0) {
                throw PatchException("Could not find startRestartGroup in ${method.definingClass}->${method.name}")
            }
            var endRef: MethodReference? = null
            for (i in insns.lastIndex downTo startIdx + 1) {
                val insn = insns[i]
                if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == composerType &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType.startsWith("L") &&
                        ref.returnType != "Ljava/lang/Object;"
                    ) {
                        endRef = ref
                        break
                    }
                }
            }
            val resolvedEnd = endRef
                ?: throw PatchException("Could not find endRestartGroup in ${method.definingClass}->${method.name}")
            return Triple(startIdx, composerReg, resolvedEnd)
        }

        // Helper to collapse a leading Compose Spacer call right before R.drawable.pro
        fun collapseLeadingSpacersBeforeProDrawable(method: MutableMethod) {
            val insns = method.implementation!!.instructions.toList()
            val spacerCallIndices = mutableListOf<Int>()
            for (i in insns.indices) {
                val insn = insns[i]
                if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Lr0/b;" &&
                        ref.parameterTypes.size == 2 &&
                        ref.returnType == "V"
                    ) {
                        // Confirm a painterResource(R.drawable.pro) / 0x7f07008a load occurs right after
                        for (j in (i + 1)..minOf(i + 8, insns.lastIndex)) {
                            val next = insns[j]
                            if (next is ReferenceInstruction && next.reference is MethodReference) {
                                val nextRef = next.reference as MethodReference
                                if (nextRef.definingClass == PainterResourceFingerprint.originalClassDef.type &&
                                    nextRef.name == PainterResourceFingerprint.originalMethod.name
                                ) {
                                    spacerCallIndices += i
                                    break
                                }
                            }
                        }
                    }
                }
            }
            for (idx in spacerCallIndices.asReversed()) {
                val nextInsn = method.getInstruction(idx + 1)
                val regProvider = method.getFreeRegisterProvider(idx, 1)
                val tmpReg = regProvider.getFreeRegister4Bit()
                method.addInstructionsWithLabels(
                    idx,
                    """
                        invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldRemovePremiumBadges()Z
                        move-result v$tmpReg
                        if-eqz v$tmpReg, :keep_badge_spacer_$idx
                        invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldCollapseEmptySpaces()Z
                        move-result v$tmpReg
                        if-nez v$tmpReg, :skip_badge_spacer_$idx
                        :keep_badge_spacer_$idx
                        nop
                    """,
                    ExternalLabel("skip_badge_spacer_$idx", nextInsn)
                )
            }
        }

        // 2. Passive read-only observation of real isProUser entitlement state (never modifies value).
        //    Use addInstructionsAtControlFlowLabel so BOTH branches (bool != null AND bool == null) merge into observer.
        SubscriptionIsProFlowEmitFingerprint.let { match ->
            val valueOfIdx = match.instructionMatches.first().index
            val boolReg = match.instructionMatches.first().instruction.registersUsed[0]
            match.method.addInstructionsAtControlFlowLabel(
                valueOfIdx,
                "invoke-static/range { v$boolReg .. v$boolReg }, $FREE_ONLY_HOOK_CLASS->observeRealProStatus(Z)V"
            )
        }

        // 3. Option 1: Hide Pro promotional popups (q4/l.invoke)
        //    Skips ONLY the paywall navigation calls (preserving onboarding -> camera navigation).
        PaywallNavigationLambdaFingerprint.method.apply {
            val insns = implementation!!.instructions.toList()
            val paywallCallIndices = mutableListOf<Int>()
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode == Opcode.CONST_STRING && insn is ReferenceInstruction && insn is OneRegisterInstruction) {
                    val str = (insn.reference as? StringReference)?.string ?: continue
                    if (str.startsWith("paywall?isFromOnboarding=")) {
                        val strReg = insn.registerA
                        for (j in (i + 1)..minOf(i + 6, insns.lastIndex)) {
                            val call = insns[j]
                            if ((call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_VIRTUAL) &&
                                call is ReferenceInstruction &&
                                call.registersUsed.contains(strReg)
                            ) {
                                paywallCallIndices += j
                                break
                            }
                        }
                    }
                }
            }
            if (paywallCallIndices.isEmpty()) {
                throw PatchException("Could not find any paywall navigation invocations in PaywallNavigationLambda")
            }
            for (callIdx in paywallCallIndices.asReversed()) {
                val afterCall = getInstruction(callIdx + 1)
                val regProvider = getFreeRegisterProvider(callIdx, 1)
                val tmpReg = regProvider.getFreeRegister4Bit()
                addInstructionsWithLabels(
                    callIdx,
                    """
                        invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldHideProPopups()Z
                        move-result v$tmpReg
                        if-nez v$tmpReg, :skip_paywall_$callIdx
                    """,
                    ExternalLabel("skip_paywall_$callIdx", afterCall)
                )
            }
        }

        // 4. Option 2: Hide upgrade banners (b7/w7.a ProBanner card in Settings)
        ProBannerComposableFingerprint.method.apply {
            val (startIdx, composerReg, endRef) = findRestartGroupMethods(this)
            val regProvider = getFreeRegisterProvider(startIdx + 1, 1, composerReg)
            val tmpReg = regProvider.getFreeRegister4Bit()
            addInstructionsWithLabels(
                startIdx + 1,
                """
                    invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldHideUpgradeBanners()Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :show_pro_banner
                    invoke-virtual/range { v$composerReg .. v$composerReg }, ${endRef.definingClass}->${endRef.name}()${endRef.returnType}
                    return-void
                    :show_pro_banner
                    nop
                """
            )
        }

        // 5. Option 3: Hide locked film presets (Camera Film Selector + Darkroom Film Picker)
        //    and drop any FilmMood tabs that have zero free stocks left after filtering.
        FilmMoodFilterStocksFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $FREE_ONLY_HOOK_CLASS->filterFilmStocks(Ljava/util/List;)Ljava/util/List;
                move-result-object v0
                move-object/from16 p1, v0
            """
        )
        FilmMoodAvailableMoodsFingerprint.method.apply {
            val insns = implementation!!.instructions.toList()
            val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
            for (retIdx in returnIndices.asReversed()) {
                val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                addInstructions(
                    retIdx,
                    """
                        invoke-static { p0, v$retReg }, $FREE_ONLY_HOOK_CLASS->filterAvailableMoods(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                        move-result-object v$retReg
                    """
                )
            }
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $FREE_ONLY_HOOK_CLASS->filterFilmStocks(Ljava/util/List;)Ljava/util/List;
                    move-result-object v0
                    move-object/from16 p1, v0
                """
            )
        }

        // 6. Option 4: Hide unavailable Recipe Lab controls
        //    6a. Hide Save button in Recipe Lab (x9/n.a) once the free 1-recipe limit is reached
        RecipeLabPanelFingerprint.method.apply {
            // Parameter 22 (0-based) is the optional onSaveRecipeClick (nb.a) callback
            val saveParamIdx = parameterTypes.size - 6
            if (saveParamIdx < 0 || !parameterTypes[saveParamIdx].startsWith("L")) {
                throw PatchException("Unexpected parameter layout in RecipeLabPanel (${parameterTypes.size} params)")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldHideRecipeSaveWhenLimitReached()Z
                    move-result v0
                    if-eqz v0, :keep_recipe_save
                    const/4 v0, 0x0
                    move-object/from16 p$saveParamIdx, v0
                    :keep_recipe_save
                    nop
                """
            )
        }

        //    6b. Hide Pro-only "Import LUT" button in Camera Film Selector header (u9/u)
        CameraFilmSelectorDrawerFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val importLutStrIdx = match.instructionMatches[1].index
            val proBadgeIdx = match.instructionMatches[3].index

            // Find the button start: const/16 v0, 0x1a; int-to-float v0, v0 followed by height(26.dp)
            var buttonStartIdx = -1
            var buttonHeightReg = -1
            for (i in importLutStrIdx downTo maxOf(0, importLutStrIdx - 140)) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INT_TO_FLOAT && insn is TwoRegisterInstruction) {
                    val prev = insns.getOrNull(i - 1)
                    if (prev != null && prev.opcode == Opcode.CONST_16 && prev is OneRegisterInstruction &&
                        prev.registerA == insn.registerA
                    ) {
                        val next = insns.getOrNull(i + 1)
                        if (next is ReferenceInstruction && next.opcode == Opcode.INVOKE_STATIC &&
                            (next.reference as? MethodReference)?.definingClass == "Landroidx/compose/foundation/layout/c;"
                        ) {
                            buttonStartIdx = i + 1
                            buttonHeightReg = insn.registerA
                            break
                        }
                    }
                }
            }
            if (buttonStartIdx < 0) {
                throw PatchException("Could not locate Import LUT button start in CameraFilmSelectorDrawer")
            }

            // Find the Close button start right after the Import LUT Box/Row ends:
            // invoke-static { v12, v0 }, Landroidx/compose/foundation/layout/c;->l(Lv1/q;F)Lv1/q;
            var buttonEndIdx = -1
            for (i in (proBadgeIdx + 1)..minOf(proBadgeIdx + 40, insns.lastIndex)) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Landroidx/compose/foundation/layout/c;" &&
                        ref.parameterTypes == listOf("Lv1/q;", "F") &&
                        insn.registersUsed.getOrNull(1) == buttonHeightReg
                    ) {
                        buttonEndIdx = i
                        break
                    }
                }
            }
            if (buttonEndIdx < 0) {
                throw PatchException("Could not locate Import LUT button end in CameraFilmSelectorDrawer")
            }

            // Preserve only high registers (>= 40) that are FIRST written (not already read) inside the Import LUT block,
            // plus Alignment.Center (Lv1/b;->L) reused by the Close button below.
            // (Skip registers like v41 that already held their value before the block and were only spilled & restored.)
            val preserveInsns = mutableListOf<String>()
            val readBeforeWrite = mutableSetOf<Int>()
            var savedCenterAlign = false
            for (i in buttonStartIdx until buttonEndIdx) {
                val insn = insns[i]
                if (insn.opcode == Opcode.MOVE_OBJECT_FROM16 && insn is TwoRegisterInstruction) {
                    if (insn.registerA >= 40 && insn.registerA !in readBeforeWrite) {
                        preserveInsns += "move-object/from16 v${insn.registerA}, v${insn.registerB}"
                    }
                    readBeforeWrite += insn.registerB
                } else if (insn.opcode == Opcode.MOVE_FROM16 && insn is TwoRegisterInstruction) {
                    if (insn.registerA >= 40 && insn.registerA !in readBeforeWrite) {
                        preserveInsns += "move/from16 v${insn.registerA}, v${insn.registerB}"
                    }
                    readBeforeWrite += insn.registerB
                } else if (!savedCenterAlign && insn.opcode == Opcode.SGET_OBJECT && insn is OneRegisterInstruction && insn is ReferenceInstruction) {
                    val fRef = insn.reference as? FieldReference
                    if (fRef != null && fRef.definingClass == "Lv1/b;" && fRef.type == "Lv1/i;") {
                        preserveInsns += "sget-object v${insn.registerA}, ${fRef.definingClass}->${fRef.name}:${fRef.type}"
                        savedCenterAlign = true
                    }
                }
            }

            // Determine the isPro boolean parameter register (p3 in u9/u.a)
            val isProParamIdx = method.parameterTypes.indexOf("Z")
            if (isProParamIdx < 0) {
                throw PatchException("Could not find isPro boolean parameter on CameraFilmSelectorDrawer")
            }
            val skipTarget = method.getInstruction(buttonEndIdx)
            val regProvider = method.getFreeRegisterProvider(buttonStartIdx, 1, buttonHeightReg)
            val tmpReg = regProvider.getFreeRegister4Bit()

            val skipBlock = buildString {
                appendLine("invoke-static/range { p$isProParamIdx .. p$isProParamIdx }, $FREE_ONLY_HOOK_CLASS->shouldHideRecipeImportButton(Z)Z")
                appendLine("move-result v$tmpReg")
                appendLine("if-eqz v$tmpReg, :show_import_lut_btn")
                for (line in preserveInsns) {
                    appendLine(line)
                }
                appendLine("goto :skip_import_lut_btn")
                appendLine(":show_import_lut_btn")
                appendLine("nop")
            }
            method.addInstructionsWithLabels(
                buttonStartIdx,
                skipBlock,
                ExternalLabel("skip_import_lut_btn", skipTarget)
            )
        }

        // 7. Option 5: Hide unavailable Darkroom features (Import .CUBE LUT DropdownMenuItem in ca/h0.invoke)
        DarkroomOverflowMenuFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val lutKeyIdx = match.instructionMatches[2].index // const v0, 0x4f416d05 (1329687813)

            // Walk backward up to 6 instructions to find `new-instance ..., Lca/g0;`
            var itemStartIdx = -1
            var isProField: FieldReference? = null
            for (i in lutKeyIdx downTo maxOf(0, lutKeyIdx - 8)) {
                val insn = insns[i]
                if (insn.opcode == Opcode.IGET_BOOLEAN && insn is ReferenceInstruction) {
                    isProField = insn.reference as? FieldReference
                }
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    itemStartIdx = i
                    break
                }
            }
            val resolvedProField = isProField
                ?: throw PatchException("Could not locate isPro field for Darkroom Import LUT menu item")
            if (itemStartIdx < 0) {
                throw PatchException("Could not locate Darkroom Import LUT menu item start")
            }

            // Walk forward to the DropdownMenuItem invoke-static/range call
            var itemEndIdx = -1
            for (i in (lutKeyIdx + 1)..minOf(lutKeyIdx + 35, insns.lastIndex)) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC_RANGE && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass.startsWith("Landroidx/compose/material3/") &&
                        ref.parameterTypes.size == 9 &&
                        ref.returnType == "V"
                    ) {
                        itemEndIdx = i + 1
                        break
                    }
                }
            }
            if (itemEndIdx < 0) {
                throw PatchException("Could not locate Darkroom Import LUT DropdownMenuItem end")
            }

            val afterItem = method.getInstruction(itemEndIdx)
            val regProvider = method.getFreeRegisterProvider(itemStartIdx, 1)
            val tmpReg = regProvider.getFreeRegister4Bit()
            method.addInstructionsWithLabels(
                itemStartIdx,
                """
                    iget-boolean v$tmpReg, p0, ${resolvedProField.definingClass}->${resolvedProField.name}:Z
                    invoke-static { v$tmpReg }, $FREE_ONLY_HOOK_CLASS->shouldHideDarkroomMenuFeature(Z)Z
                    move-result v$tmpReg
                    if-nez v$tmpReg, :skip_darkroom_lut_item
                """,
                ExternalLabel("skip_darkroom_lut_item", afterItem)
            )
        }

        // 8. Option 6: Hide prominent upgrade buttons in Settings
        //    8a. Storage & Export -> Custom Stamp Pro row (and its divider when collapseEmptySpaces = true)
        SettingsStorageCardFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val customStampIdx = match.instructionMatches[2].index

            // Find HorizontalDivider invoke-static right before settings_custom_stamp_title
            var dividerStartIdx = -1
            for (i in customStampIdx downTo maxOf(0, customStampIdx - 15)) {
                val insn = insns[i]
                if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass.startsWith("Landroidx/compose/material3/") &&
                        ref.parameterTypes.size == 6 &&
                        ref.returnType == "V"
                    ) {
                        // Start right after Auto-Save row (before divider args or at divider invoke)
                        dividerStartIdx = i
                        break
                    }
                }
            }
            if (dividerStartIdx < 0) {
                throw PatchException("Could not locate divider before Custom Stamp row in Settings Storage card")
            }

            // Find the return-object at the end of invoke() (right before sget-object Unit.INSTANCE)
            var returnUnitIdx = -1
            for (i in insns.lastIndex - 1 downTo customStampIdx) {
                if (insns[i].opcode == Opcode.SGET_OBJECT && insns[i + 1].opcode == Opcode.RETURN_OBJECT) {
                    returnUnitIdx = i
                    break
                }
            }
            if (returnUnitIdx < 0) {
                throw PatchException("Could not locate Unit return in Settings Storage card")
            }

            // Find the isPro boolean field read after customStampIdx (the one passed to ca/g0(2, isPro))
            var isProField: FieldReference? = null
            for (i in customStampIdx until returnUnitIdx) {
                val insn = insns[i]
                if (insn.opcode == Opcode.IGET_BOOLEAN && insn is ReferenceInstruction) {
                    isProField = insn.reference as? FieldReference
                    break
                }
            }
            val resolvedProField = isProField
                ?: throw PatchException("Could not locate isPro field in Settings Storage card")

            val returnTarget = method.getInstruction(returnUnitIdx)
            val tmpReg = method.getFreeRegisterProvider(customStampIdx, 1).getFreeRegister4Bit()

            // Apply bottom-to-top: first guard Custom Stamp row, then guard Divider with collapseEmptySpaces
            method.addInstructionsWithLabels(
                customStampIdx,
                """
                    iget-boolean v$tmpReg, p0, ${resolvedProField.definingClass}->${resolvedProField.name}:Z
                    invoke-static { v$tmpReg }, $FREE_ONLY_HOOK_CLASS->shouldHideSettingsUpgradeRow(Z)Z
                    move-result v$tmpReg
                    if-nez v$tmpReg, :skip_custom_stamp_row
                """,
                ExternalLabel("skip_custom_stamp_row", returnTarget)
            )

            val divTmpReg = method.getFreeRegisterProvider(dividerStartIdx, 1).getFreeRegister4Bit()
            method.addInstructionsWithLabels(
                dividerStartIdx,
                """
                    iget-boolean v$divTmpReg, p0, ${resolvedProField.definingClass}->${resolvedProField.name}:Z
                    invoke-static { v$divTmpReg }, $FREE_ONLY_HOOK_CLASS->shouldCollapseUpgradeRowDivider(Z)Z
                    move-result v$divTmpReg
                    if-nez v$divTmpReg, :skip_custom_stamp_divider
                """,
                ExternalLabel("skip_custom_stamp_divider", returnTarget)
            )
        }

        //    8b. Locked Pro style tiles in Settings (y9/l0.g)
        SettingsStyleTileCardFingerprint.method.apply {
            val (startIdx, composerReg, endRef) = findRestartGroupMethods(this)
            val regProvider = getFreeRegisterProvider(startIdx + 1, 1, composerReg)
            val tmpReg = regProvider.getFreeRegister4Bit()
            // p2 is isLockedPro (boolean)
            addInstructionsWithLabels(
                startIdx + 1,
                """
                    invoke-static/range { p2 .. p2 }, $FREE_ONLY_HOOK_CLASS->shouldHideStyleTile(Z)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :show_style_tile
                    invoke-virtual/range { v$composerReg .. v$composerReg }, ${endRef.definingClass}->${endRef.name}()${endRef.returnType}
                    return-void
                    :show_style_tile
                    nop
                """
            )
        }

        //    8c. Filter Pro style enum lists in Hardware & Finish (y9/c0) and Sound & Haptics (y9/g0)
        //        so hidden Pro tiles leave zero empty boxes or trailing spacing when collapseEmptySpaces = true
        for (cardFp in listOf(SettingsHardwareCardFingerprint, SettingsSoundCardFingerprint)) {
            cardFp.method.apply {
                val insns = implementation!!.instructions.toList()
                val getEntriesIndices = mutableListOf<Pair<Int, Int>>()
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                        val ref = insn.reference as? MethodReference ?: continue
                        if (ref.definingClass.startsWith("Lcom/zerodev/neofilm/data/camera/") &&
                            ref.name == "getEntries" &&
                            ref.parameterTypes.isEmpty()
                        ) {
                            val moveRes = insns.getOrNull(i + 1)
                            if (moveRes != null && moveRes.opcode == Opcode.MOVE_RESULT_OBJECT && moveRes is OneRegisterInstruction) {
                                getEntriesIndices += Pair(i + 2, moveRes.registerA)
                            }
                        }
                    }
                }
                for ((insertIdx, listReg) in getEntriesIndices.asReversed()) {
                    addInstructions(
                        insertIdx,
                        """
                            invoke-static/range { v$listReg .. v$listReg }, $FREE_ONLY_HOOK_CLASS->filterProStyleEntries(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$listReg
                        """
                    )
                }
            }
        }

        // 9. Option 7: Remove redundant premium badges globally (all 12 R.drawable.pro icons + PRO pill)
        //    9a. Track Painters created for R.drawable.pro dynamically in painterResource (b7/b7.c)
        PainterResourceFingerprint.method.apply {
            val insns = implementation!!.instructions.toList()
            val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
            if (returnIndices.isEmpty()) {
                throw PatchException("Could not find return-object in PainterResource")
            }
            for (retIdx in returnIndices.asReversed()) {
                val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                val regProvider = getFreeRegisterProvider(retIdx, 2, retReg)
                val idReg = regProvider.getFreeRegister4Bit()
                val pReg = regProvider.getFreeRegister4Bit()
                addInstructions(
                    retIdx,
                    """
                        move/from16 v$idReg, p0
                        move-object/from16 v$pReg, v$retReg
                        invoke-static { v$idReg, v$pReg }, $FREE_ONLY_HOOK_CLASS->onPainterLoaded(ILjava/lang/Object;)V
                    """
                )
            }
        }

        //    9b. Skip drawing Image composable (b7/g7.a) when Painter is R.drawable.pro & removePremiumBadges is active
        ComposeImageComposableFingerprint.method.apply {
            val (startIdx, composerReg, endRef) = findRestartGroupMethods(this)
            val regProvider = getFreeRegisterProvider(startIdx + 1, 1, composerReg)
            val tmpReg = regProvider.getFreeRegister4Bit()
            addInstructionsWithLabels(
                startIdx + 1,
                """
                    invoke-static/range { p0 .. p0 }, $FREE_ONLY_HOOK_CLASS->shouldSkipProBadgeImage(Ljava/lang/Object;)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :draw_compose_image
                    invoke-virtual/range { v$composerReg .. v$composerReg }, ${endRef.definingClass}->${endRef.name}()${endRef.returnType}
                    return-void
                    :draw_compose_image
                    nop
                """
            )
        }

        //    9c. Hide gold "PRO" text pill badge (ca/g0.invoke case 2) & collapse leading badge spacer in case 1
        ProBadgeAndPillLambdaFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val pillStartIdx = match.instructionMatches[0].index // const v2, -0x5da07405 (right after if-nez isProReg)
            val branchInsn = insns.getOrNull(pillStartIdx - 1)
            if (branchInsn == null || branchInsn.opcode != Opcode.IF_NEZ || branchInsn !is OneRegisterInstruction) {
                throw PatchException("Expected if-nez isPro branch right before PRO pill group in ProBadgeAndPillLambda")
            }
            val isProReg = branchInsn.registerA

            // Find the first RETURN_OBJECT right after the PRO pill case (case 2's own :goto_c return-object v14).
            // Never jump into another packed-switch branch (which causes ART VerifyError on class load).
            var caseReturnIdx = -1
            for (i in (pillStartIdx + 1)..insns.lastIndex) {
                if (insns[i].opcode == Opcode.RETURN_OBJECT) {
                    caseReturnIdx = i
                    break
                }
            }
            if (caseReturnIdx < 0) {
                throw PatchException("Could not locate case return-object in ProBadgeAndPillLambda")
            }

            // Capture returnTarget before edits, then edit bottom-to-top:
            // first collapse leading Spacer before R.drawable.pro in case 1 (higher index), then guard case 2 pill
            val returnTarget = method.getInstruction(caseReturnIdx)
            collapseLeadingSpacersBeforeProDrawable(method)

            val tmpReg = method.getFreeRegisterProvider(pillStartIdx, 1, isProReg).getFreeRegister4Bit()
            method.addInstructionsWithLabels(
                pillStartIdx,
                """
                    invoke-static/range { v$isProReg .. v$isProReg }, $FREE_ONLY_HOOK_CLASS->shouldHideProPillBadge(Z)Z
                    move-result v$tmpReg
                    if-nez v$tmpReg, :skip_pro_pill_badge
                """,
                ExternalLabel("skip_pro_pill_badge", returnTarget)
            )
        }

        // 10. Option 8: Collapse leading Spacers before hidden R.drawable.pro badges in Studio buttons
        collapseLeadingSpacersBeforeProDrawable(StudioExportButtonContentFingerprint.method)
        collapseLeadingSpacersBeforeProDrawable(StudioContactSheetModalFingerprint.method)

        // 11. Option 6 + Option 8: Collapse the Camera top-bar Pro upgrade slot and its vertical divider
        //     beside the Settings gear icon (b7/s6.c) so no empty square remains for free users.
        CameraTopBarProSettingsPillFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val guidesTintIdx = match.instructionMatches[1].index
            val proSlotIdx = match.instructionMatches[2].index
            val settingsIconIdx = match.instructionMatches[3].index

            // 11a. Locate the Pro slot Modifier.width(40.dp) call between guidesIconTint and proSlotAnimation
            var proWidthCallIdx = -1
            var proWidthModReg = -1
            var proWidthFloatReg = -1
            var proWidthCallRef: MethodReference? = null
            for (i in (guidesTintIdx + 1) until proSlotIdx) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Landroidx/compose/foundation/layout/c;" &&
                        ref.parameterTypes == listOf("Lv1/q;", "F") &&
                        ref.returnType == "Lv1/q;"
                    ) {
                        val prev = insns.getOrNull(i - 1)
                        val prev2 = insns.getOrNull(i - 2)
                        if (prev != null && prev.opcode == Opcode.INT_TO_FLOAT &&
                            prev2 != null && prev2.opcode == Opcode.CONST_16
                        ) {
                            proWidthCallIdx = i
                            proWidthModReg = insn.registersUsed[0]
                            proWidthFloatReg = insn.registersUsed[1]
                            proWidthCallRef = ref
                            break
                        }
                    }
                }
            }
            val resolvedWidthRef = proWidthCallRef
                ?: throw PatchException("Could not locate top-bar Pro slot width(40.dp) call in CameraTopBarProSettingsPill")

            // 11b. Locate the 1.dp vertical divider Box (Lr0/o;->a(Lv1/q;Lj1/o;I)V) between proSlotAnimation and Filled.Settings
            var dividerCallIdx = -1
            for (i in (proSlotIdx + 1) until settingsIconIdx) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Lr0/o;" &&
                        ref.parameterTypes.size == 3 &&
                        ref.parameterTypes[0] == "Lv1/q;" &&
                        ref.parameterTypes[2] == "I" &&
                        ref.returnType == "V"
                    ) {
                        dividerCallIdx = i
                        break
                    }
                }
            }
            if (dividerCallIdx < 0) {
                throw PatchException("Could not locate top-bar vertical divider call in CameraTopBarProSettingsPill")
            }

            // Apply bottom-to-top: first skip the 1.dp divider, then collapse the Pro slot width to 0.dp
            val dividerUsedRegs = insns[dividerCallIdx].registersUsed
            val afterDivider = method.getInstruction(dividerCallIdx + 1)
            val divTmpReg = method.getFreeRegisterProvider(dividerCallIdx, 1, *dividerUsedRegs.toIntArray())
                .getFreeRegister4Bit()
            method.addInstructionsWithLabels(
                dividerCallIdx,
                """
                    invoke-static/range { p1 .. p1 }, $FREE_ONLY_HOOK_CLASS->shouldHideTopBarProSlot(Z)Z
                    move-result v$divTmpReg
                    if-nez v$divTmpReg, :skip_topbar_pro_divider
                """,
                ExternalLabel("skip_topbar_pro_divider", afterDivider)
            )

            // Replace width(40.dp) with width(resolveTopBarProSlotWidth(isPro, 40.dp)) using a free temp reg
            // so v$proWidthFloatReg (40.dp) remains intact for the Settings gear button below.
            val widthTmpReg = method.getFreeRegisterProvider(proWidthCallIdx, 1, proWidthModReg, proWidthFloatReg)
                .getFreeRegister4Bit()
            val widthCallDesc =
                "${resolvedWidthRef.definingClass}->${resolvedWidthRef.name}(${resolvedWidthRef.parameterTypes.joinToString("")})${resolvedWidthRef.returnType}"
            method.replaceInstruction(
                proWidthCallIdx,
                "invoke-static { v$proWidthModReg, v$widthTmpReg }, $widthCallDesc"
            )
            method.addInstructions(
                proWidthCallIdx,
                """
                    move/from16 v$widthTmpReg, p1
                    invoke-static { v$widthTmpReg, v$proWidthFloatReg }, $FREE_ONLY_HOOK_CLASS->resolveTopBarProSlotWidth(ZF)F
                    move-result v$widthTmpReg
                """
            )
        }
    }
}
