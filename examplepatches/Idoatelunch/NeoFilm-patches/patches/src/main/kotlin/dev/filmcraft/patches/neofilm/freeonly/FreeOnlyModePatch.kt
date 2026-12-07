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
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.featureCompatibility
import dev.filmcraft.patches.neofilm.shared.featureDependencies

private const val FREE_ONLY_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/FreeOnlyModeHook;"

@Suppress("unused")
val freeOnlyModePatch = patch(
    name = "Free-only mode",
    description = "Declutters unavailable Pro/VIP interface elements for free users: promotional popups, upgrade banners, locked film stocks, unavailable Recipe Lab and Darkroom controls, upgrade buttons, premium badges and empty spaces. Eight options and a master switch are available in NeoFilm Settings → FilmCraft → Free-only mode; reopen or restart as needed. Does not grant paid features and retains Restore Purchases.",
    default = true
) {
    compatibleWith(featureCompatibility)
    dependsOn(*featureDependencies(neofilmExtensionPatch))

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

        // Resolve Compose Composer's startReplaceGroup(I)V and endReplaceGroup()V once from the
        // Pro-badge if(!isPro) block inside CameraFilmSelectorDrawer so every conditional UI skip
        // stays 100% slot-table balanced on both Compose 1.6 (1.6.5/1.6.6) and Compose 1.7 (1.7.1).
        val (composeType, startReplaceGroupName, endReplaceGroupName) = run {
            val drawerMatch = CameraFilmSelectorDrawerFingerprint
            val drawerInsns = drawerMatch.originalMethod.implementation!!.instructions.toList()
            val proIdx = drawerMatch.instructionMatches[3].index
            var foundComposerType = ""
            var startName = ""
            var endName = ""
            for (i in maxOf(0, proIdx - 8) until proIdx) {
                val insn = drawerInsns[i]
                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.parameterTypes == listOf("I") && ref.returnType == "V") {
                        foundComposerType = ref.definingClass
                        startName = ref.name
                        break
                    }
                }
            }
            if (foundComposerType.isEmpty() || startName.isEmpty()) {
                throw PatchException("Could not resolve Compose startReplaceGroup(I)V in CameraFilmSelectorDrawer")
            }
            for (i in (proIdx + 1)..minOf(proIdx + 30, drawerInsns.lastIndex)) {
                val insn = drawerInsns[i]
                if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == foundComposerType &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "V"
                    ) {
                        endName = ref.name
                        break
                    }
                }
            }
            if (endName.isEmpty()) {
                throw PatchException("Could not resolve Compose endReplaceGroup()V in CameraFilmSelectorDrawer")
            }
            Triple(foundComposerType, startName, endName)
        }

        // Exact Dalvik instruction read/write register sets for CFG liveness & register-transfer analysis.
        fun instructionReadWrite(insn: BuilderInstruction): Pair<Set<Int>, Set<Int>> {
            val op = insn.opcode
            val name = op.name.uppercase().replace('-', '_').replace('/', '_')
            val reads = mutableSetOf<Int>()
            val writes = mutableSetOf<Int>()
            when {
                name.startsWith("INVOKE_") -> reads.addAll(insn.registersUsed)
                op == Opcode.MOVE_RESULT_WIDE -> {
                    val r = (insn as OneRegisterInstruction).registerA
                    writes += r; writes += r + 1
                }
                op == Opcode.MOVE_RESULT || op == Opcode.MOVE_RESULT_OBJECT || op == Opcode.MOVE_EXCEPTION -> {
                    writes += (insn as OneRegisterInstruction).registerA
                }
                op == Opcode.RETURN_VOID || op == Opcode.NOP ||
                    op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 ||
                    op == Opcode.PACKED_SWITCH_PAYLOAD || op == Opcode.SPARSE_SWITCH_PAYLOAD ||
                    op == Opcode.ARRAY_PAYLOAD -> Unit
                op == Opcode.RETURN_WIDE -> {
                    val r = (insn as OneRegisterInstruction).registerA
                    reads += r; reads += r + 1
                }
                op == Opcode.RETURN || op == Opcode.RETURN_OBJECT || op == Opcode.THROW ||
                    op == Opcode.MONITOR_ENTER || op == Opcode.MONITOR_EXIT ||
                    op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH ||
                    op == Opcode.FILL_ARRAY_DATA ||
                    op == Opcode.IF_EQZ || op == Opcode.IF_NEZ || op == Opcode.IF_LTZ ||
                    op == Opcode.IF_GEZ || op == Opcode.IF_GTZ || op == Opcode.IF_LEZ -> {
                    reads += (insn as OneRegisterInstruction).registerA
                }
                op == Opcode.IF_EQ || op == Opcode.IF_NE || op == Opcode.IF_LT ||
                    op == Opcode.IF_GE || op == Opcode.IF_GT || op == Opcode.IF_LE -> {
                    val t = insn as TwoRegisterInstruction
                    reads += t.registerA; reads += t.registerB
                }
                op == Opcode.MOVE_WIDE || op == Opcode.MOVE_WIDE_FROM16 || op == Opcode.MOVE_WIDE_16 -> {
                    val t = insn as TwoRegisterInstruction
                    writes += t.registerA; writes += t.registerA + 1
                    reads += t.registerB; reads += t.registerB + 1
                }
                op == Opcode.MOVE || op == Opcode.MOVE_FROM16 || op == Opcode.MOVE_16 ||
                    op == Opcode.MOVE_OBJECT || op == Opcode.MOVE_OBJECT_FROM16 || op == Opcode.MOVE_OBJECT_16 -> {
                    val t = insn as TwoRegisterInstruction
                    writes += t.registerA
                    reads += t.registerB
                }
                name.startsWith("CONST_WIDE") -> {
                    val r = (insn as OneRegisterInstruction).registerA
                    writes += r; writes += r + 1
                }
                name.startsWith("CONST") || op == Opcode.NEW_INSTANCE -> {
                    writes += (insn as OneRegisterInstruction).registerA
                }
                op == Opcode.CHECK_CAST -> {
                    val r = (insn as OneRegisterInstruction).registerA
                    reads += r; writes += r
                }
                op == Opcode.INSTANCE_OF || op == Opcode.ARRAY_LENGTH || op == Opcode.NEW_ARRAY -> {
                    val t = insn as TwoRegisterInstruction
                    writes += t.registerA; reads += t.registerB
                }
                op == Opcode.FILLED_NEW_ARRAY || op == Opcode.FILLED_NEW_ARRAY_RANGE -> {
                    reads.addAll(insn.registersUsed)
                }
                op == Opcode.CMP_LONG || op == Opcode.CMPL_DOUBLE || op == Opcode.CMPG_DOUBLE -> {
                    val t = insn as ThreeRegisterInstruction
                    writes += t.registerA
                    reads += t.registerB; reads += t.registerB + 1
                    reads += t.registerC; reads += t.registerC + 1
                }
                op == Opcode.CMPL_FLOAT || op == Opcode.CMPG_FLOAT -> {
                    val t = insn as ThreeRegisterInstruction
                    writes += t.registerA; reads += t.registerB; reads += t.registerC
                }
                op == Opcode.AGET_WIDE -> {
                    val t = insn as ThreeRegisterInstruction
                    writes += t.registerA; writes += t.registerA + 1
                    reads += t.registerB; reads += t.registerC
                }
                name.startsWith("AGET") -> {
                    val t = insn as ThreeRegisterInstruction
                    writes += t.registerA; reads += t.registerB; reads += t.registerC
                }
                op == Opcode.APUT_WIDE -> {
                    val t = insn as ThreeRegisterInstruction
                    reads += t.registerA; reads += t.registerA + 1
                    reads += t.registerB; reads += t.registerC
                }
                name.startsWith("APUT") -> {
                    val t = insn as ThreeRegisterInstruction
                    reads += t.registerA; reads += t.registerB; reads += t.registerC
                }
                op == Opcode.IGET_WIDE -> {
                    val t = insn as TwoRegisterInstruction
                    writes += t.registerA; writes += t.registerA + 1; reads += t.registerB
                }
                name.startsWith("IGET") -> {
                    val t = insn as TwoRegisterInstruction
                    writes += t.registerA; reads += t.registerB
                }
                op == Opcode.IPUT_WIDE -> {
                    val t = insn as TwoRegisterInstruction
                    reads += t.registerA; reads += t.registerA + 1; reads += t.registerB
                }
                name.startsWith("IPUT") -> {
                    val t = insn as TwoRegisterInstruction
                    reads += t.registerA; reads += t.registerB
                }
                op == Opcode.SGET_WIDE -> {
                    val r = (insn as OneRegisterInstruction).registerA
                    writes += r; writes += r + 1
                }
                name.startsWith("SGET") -> {
                    writes += (insn as OneRegisterInstruction).registerA
                }
                op == Opcode.SPUT_WIDE -> {
                    val r = (insn as OneRegisterInstruction).registerA
                    reads += r; reads += r + 1
                }
                name.startsWith("SPUT") -> {
                    reads += (insn as OneRegisterInstruction).registerA
                }
                name.endsWith("_2ADDR") -> {
                    val t = insn as TwoRegisterInstruction
                    val isWide = name.contains("_LONG_") || name.contains("_DOUBLE_")
                    val isLongShift = op == Opcode.SHL_LONG_2ADDR || op == Opcode.SHR_LONG_2ADDR || op == Opcode.USHR_LONG_2ADDR
                    writes += t.registerA; reads += t.registerA; reads += t.registerB
                    if (isWide) {
                        writes += t.registerA + 1; reads += t.registerA + 1
                        if (!isLongShift) reads += t.registerB + 1
                    }
                }
                insn is ThreeRegisterInstruction -> {
                    val isWide = name.endsWith("_LONG") || name.endsWith("_DOUBLE")
                    val isLongShift = op == Opcode.SHL_LONG || op == Opcode.SHR_LONG || op == Opcode.USHR_LONG
                    writes += insn.registerA; reads += insn.registerB; reads += insn.registerC
                    if (isWide) {
                        writes += insn.registerA + 1; reads += insn.registerB + 1
                        if (!isLongShift) reads += insn.registerC + 1
                    }
                }
                insn is TwoRegisterInstruction -> {
                    val srcWide = name.startsWith("NEG_LONG") || name.startsWith("NOT_LONG") ||
                        name.startsWith("NEG_DOUBLE") || name.startsWith("LONG_TO_") || name.startsWith("DOUBLE_TO_")
                    val dstWide = name.endsWith("_LONG") || name.endsWith("_DOUBLE") ||
                        name.endsWith("_TO_LONG") || name.endsWith("_TO_DOUBLE")
                    writes += insn.registerA; reads += insn.registerB
                    if (dstWide) writes += insn.registerA + 1
                    if (srcWide) reads += insn.registerB + 1
                }
                else -> throw PatchException("Unhandled Dalvik opcode $op in liveness analysis")
            }
            return Pair(reads, writes)
        }

        fun buildSuccessors(insns: List<BuilderInstruction>): Array<IntArray> {
            val n = insns.size
            val succs = Array(n) { IntArray(0) }
            for (i in 0 until n) {
                val insn = insns[i]
                val op = insn.opcode
                val list = mutableListOf<Int>()
                when {
                    op == Opcode.RETURN_VOID || op == Opcode.RETURN || op == Opcode.RETURN_WIDE ||
                        op == Opcode.RETURN_OBJECT || op == Opcode.THROW ||
                        op == Opcode.PACKED_SWITCH_PAYLOAD || op == Opcode.SPARSE_SWITCH_PAYLOAD ||
                        op == Opcode.ARRAY_PAYLOAD -> Unit
                    op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 -> {
                        list += (insn as BuilderOffsetInstruction).target.location.index
                    }
                    op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH -> {
                        if (i + 1 < n) list += i + 1
                        val payloadIdx = (insn as BuilderOffsetInstruction).target.location.index
                        val payload = insns.getOrNull(payloadIdx) as? BuilderSwitchPayload
                        if (payload != null) {
                            for (elem in payload.switchElements) {
                                list += elem.target.location.index
                            }
                        }
                    }
                    insn is BuilderOffsetInstruction && op.name.startsWith("if-") -> {
                        if (i + 1 < n) list += i + 1
                        list += insn.target.location.index
                    }
                    else -> {
                        if (i + 1 < n) list += i + 1
                    }
                }
                succs[i] = list.distinct().toIntArray()
            }
            return succs
        }

        fun computeLiveInAtIndex(insns: List<BuilderInstruction>, targetIdx: Int): Set<Int> {
            val n = insns.size
            val succs = buildSuccessors(insns)
            val rws = Array(n) { instructionReadWrite(insns[it]) }
            val liveIn = Array(n) { mutableSetOf<Int>() }
            var changed = true
            while (changed) {
                changed = false
                for (i in n - 1 downTo 0) {
                    val out = mutableSetOf<Int>()
                    for (s in succs[i]) {
                        if (s in 0 until n) out.addAll(liveIn[s])
                    }
                    val (reads, writes) = rws[i]
                    out.removeAll(writes)
                    out.addAll(reads)
                    if (out != liveIn[i]) {
                        liveIn[i] = out
                        changed = true
                    }
                }
            }
            return liveIn[targetIdx]
        }

        // Helper to collapse a leading Compose Spacer call right before R.drawable.pro
        // using balanced startReplaceGroup(I)V / endReplaceGroup()V groups on both branches.
        fun collapseLeadingSpacersBeforeProDrawable(method: MutableMethod) {
            val insns = method.implementation!!.instructions.toList()
            val spacerCallIndices = mutableListOf<Int>()
            for (i in insns.indices) {
                val insn = insns[i]
                if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass.startsWith("Lr0/") &&
                        ref.parameterTypes.size == 2 &&
                        ref.parameterTypes[0] == composeType &&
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
                val spacerInsn = method.getInstruction(idx)
                val spacerRegs = spacerInsn.registersUsed
                val spacerComposerReg = spacerRegs[0]
                val afterSpacer = method.getInstruction(idx + 1)

                // Insert endReplaceGroup() on the shown path right after Spacer (before afterSpacer)
                method.addInstructions(
                    idx + 1,
                    "invoke-virtual/range { v$spacerComposerReg .. v$spacerComposerReg }, $composeType->$endReplaceGroupName()V"
                )

                val regProvider = method.getFreeRegisterProvider(idx, 2, *spacerRegs.toIntArray())
                val tmpReg = regProvider.getFreeRegister4Bit()
                val compReg = regProvider.getFreeRegister4Bit()
                val skipKey = 0x46435300 + (idx and 0xFF)
                val keepKey = 0x46435400 + (idx and 0xFF)
                method.addInstructionsWithLabels(
                    idx,
                    """
                        invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldRemovePremiumBadges()Z
                        move-result v$tmpReg
                        if-eqz v$tmpReg, :keep_badge_spacer_$idx
                        invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldCollapseEmptySpaces()Z
                        move-result v$tmpReg
                        if-eqz v$tmpReg, :keep_badge_spacer_$idx
                        move-object/from16 v$compReg, v$spacerComposerReg
                        const v$tmpReg, $skipKey
                        invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V
                        invoke-virtual { v$compReg }, $composeType->$endReplaceGroupName()V
                        goto :skip_badge_spacer_$idx
                        :keep_badge_spacer_$idx
                        move-object/from16 v$compReg, v$spacerComposerReg
                        const v$tmpReg, $keepKey
                        invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V
                    """,
                    ExternalLabel("skip_badge_spacer_$idx", afterSpacer)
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
        //    6a. Hide Save button in Recipe Lab (x9/n.a or x9/k.a) once the free 1-recipe limit is reached
        RecipeLabPanelFingerprint.method.apply {
            // Parameter (size - 6) is the optional onSaveRecipeClick (nb.a) callback (22 on 1.6.x, 24 on 1.7.1)
            val saveParamIdx = parameterTypes.size - 6
            if (saveParamIdx < 0 || !parameterTypes[saveParamIdx].startsWith("L")) {
                throw PatchException("Unexpected parameter layout in RecipeLabPanel (${parameterTypes.size} params)")
            }
            val tmpReg = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $FREE_ONLY_HOOK_CLASS->shouldHideRecipeSaveWhenLimitReached()Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :keep_recipe_save
                    const/4 v$tmpReg, 0x0
                    move-object/from16 p$saveParamIdx, v$tmpReg
                    :keep_recipe_save
                    nop
                """
            )
        }

        //    6b. Hide Pro-only "Import LUT" button in Camera Film Selector header (u9/u, u9/t, u9/q)
        CameraFilmSelectorDrawerFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val importLutStrIdx = match.instructionMatches[1].index
            val proBadgeIdx = match.instructionMatches[3].index

            // Find the button start: const/16 vX, 0x1a; int-to-float vX, vX followed by height(26.dp)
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
            // invoke-static { vMod, vHeight }, Landroidx/compose/foundation/layout/c;->l/m(L<mod>;F)L<mod>;
            var buttonEndIdx = -1
            for (i in (proBadgeIdx + 1)..minOf(proBadgeIdx + 40, insns.lastIndex)) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Landroidx/compose/foundation/layout/c;" &&
                        ref.parameterTypes.size == 2 &&
                        ref.parameterTypes[1] == "F" &&
                        ref.returnType == ref.parameterTypes[0] &&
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

            // Compute exact live-in registers at buttonEndIdx and forward symbolic register state
            // across [buttonStartIdx, buttonEndIdx) so every register read after the skipped button
            // receives its exact expected type and value on all NeoFilm versions.
            val liveInAtEnd = computeLiveInAtIndex(insns, buttonEndIdx)
            val succs = buildSuccessors(insns)
            val writtenInBlock = mutableSetOf<Int>()
            for (i in buttonStartIdx until buttonEndIdx) {
                writtenInBlock.addAll(instructionReadWrite(insns[i]).second)
            }

            // Symbolic lattice values:
            // "E:<reg>:<kind>" (kind: 0=entry, 1=prim32, 2=obj), "S:<desc>", "C:<lit>", "U" (unknown/computed)
            val regCount = method.implementation!!.registerCount
            val entryState = Array(regCount) { r -> "E:$r:0" }
            val inStates = arrayOfNulls<Array<String>>(buttonEndIdx - buttonStartIdx + 1)
            inStates[0] = entryState.copyOf()

            fun mergeValue(a: String, b: String): String {
                if (a == b) return a
                if (a.startsWith("E:") && b.startsWith("E:")) {
                    val pa = a.split(":")
                    val pb = b.split(":")
                    if (pa[1] == pb[1]) {
                        val ka = pa[2].toInt()
                        val kb = pb[2].toInt()
                        return if (ka == kb) a else if (ka == 0) b else if (kb == 0) a else "U"
                    }
                }
                return "U"
            }

            fun mergeInto(targetSlot: Int, incoming: Array<String>): Boolean {
                val cur = inStates[targetSlot]
                if (cur == null) {
                    inStates[targetSlot] = incoming.copyOf()
                    return true
                }
                var changed = false
                for (r in 0 until regCount) {
                    val m = mergeValue(cur[r], incoming[r])
                    if (m != cur[r]) {
                        cur[r] = m
                        changed = true
                    }
                }
                return changed
            }

            var dataflowChanged = true
            while (dataflowChanged) {
                dataflowChanged = false
                for (i in buttonStartIdx until buttonEndIdx) {
                    val st = inStates[i - buttonStartIdx] ?: continue
                    val out = st.copyOf()
                    val insn = insns[i]
                    val op = insn.opcode
                    when (op) {
                        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> {
                            val t = insn as TwoRegisterInstruction
                            val srcVal = st[t.registerB]
                            out[t.registerA] = if (srcVal.startsWith("E:")) {
                                "E:${srcVal.split(":")[1]}:1"
                            } else {
                                srcVal
                            }
                        }
                        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                            val t = insn as TwoRegisterInstruction
                            val srcVal = st[t.registerB]
                            out[t.registerA] = if (srcVal.startsWith("E:")) {
                                "E:${srcVal.split(":")[1]}:2"
                            } else {
                                srcVal
                            }
                        }
                        Opcode.SGET_OBJECT -> {
                            val r = (insn as OneRegisterInstruction).registerA
                            val fRef = (insn as ReferenceInstruction).reference as FieldReference
                            out[r] = "S:${fRef.definingClass}->${fRef.name}:${fRef.type}"
                        }
                        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> {
                            val r = (insn as OneRegisterInstruction).registerA
                            val lit = (insn as NarrowLiteralInstruction).narrowLiteral
                            out[r] = "C:$lit"
                        }
                        else -> {
                            for (w in instructionReadWrite(insn).second) {
                                out[w] = "U"
                            }
                        }
                    }
                    for (s in succs[i]) {
                        if (s in buttonStartIdx..buttonEndIdx) {
                            if (mergeInto(s - buttonStartIdx, out)) {
                                dataflowChanged = true
                            }
                        }
                    }
                }
            }

            val endState = inStates[buttonEndIdx - buttonStartIdx]
                ?: throw PatchException("Unreachable Import LUT button end in CameraFilmSelectorDrawer")

            val regCopies = mutableListOf<Triple<Int, Int, Int>>() // (dst, src, kind: 1=prim, 2=obj)
            val fieldLoads = mutableListOf<Pair<Int, String>>()    // (dst, fieldDesc)
            val constLoads = mutableListOf<Pair<Int, Int>>()       // (dst, literal)
            for (r in (liveInAtEnd intersect writtenInBlock).sorted()) {
                val v = endState[r]
                when {
                    v.startsWith("E:") -> {
                        val parts = v.split(":")
                        val src = parts[1].toInt()
                        val kind = parts[2].toInt()
                        if (src != r) {
                            if (kind != 1 && kind != 2) {
                                throw PatchException("Ambiguous register transfer kind for v$r <- v$src in CameraFilmSelectorDrawer")
                            }
                            regCopies += Triple(r, src, kind)
                        }
                    }
                    v.startsWith("S:") -> fieldLoads += Pair(r, v.removePrefix("S:"))
                    v.startsWith("C:") -> constLoads += Pair(r, v.removePrefix("C:").toInt())
                    else -> throw PatchException(
                        "Cannot safely skip Import LUT button in CameraFilmSelectorDrawer: live register v$r depends on computed value"
                    )
                }
            }

            // Order register copies so any destination that is also another copy's source is read first.
            val orderedCopies = mutableListOf<Triple<Int, Int, Int>>()
            val remaining = regCopies.toMutableList()
            while (remaining.isNotEmpty()) {
                val activeSources = remaining.map { it.second }.toSet()
                val readyIdx = remaining.indexOfFirst { it.first !in activeSources }
                if (readyIdx < 0) {
                    throw PatchException("Cyclic register transfer in CameraFilmSelectorDrawer skip block: $remaining")
                }
                orderedCopies += remaining.removeAt(readyIdx)
            }

            val preserveSources = orderedCopies.map { it.second }.toSet()
            val composerParamIdx = method.parameterTypes.indexOfFirst { it == composeType }
            if (composerParamIdx < 0) {
                throw PatchException("Could not find Composer parameter ($composeType) on CameraFilmSelectorDrawer")
            }
            val isProParamIdx = method.parameterTypes.indexOf("Z")
            if (isProParamIdx < 0) {
                throw PatchException("Could not find isPro boolean parameter on CameraFilmSelectorDrawer")
            }

            val regProvider = method.getFreeRegisterProvider(
                buttonStartIdx,
                2,
                *(preserveSources + buttonHeightReg).toIntArray()
            )
            val tmpReg = regProvider.getFreeRegister4Bit()
            val compReg = regProvider.getFreeRegister4Bit()

            val preserveInsns = mutableListOf<String>()
            for ((dst, src, kind) in orderedCopies) {
                val moveOp = if (kind == 2) "move-object/from16" else "move/from16"
                preserveInsns += "$moveOp v$dst, v$src"
            }
            for ((dst, fieldDesc) in fieldLoads) {
                if (dst < 16) {
                    preserveInsns += "sget-object v$dst, $fieldDesc"
                } else {
                    preserveInsns += "sget-object v$tmpReg, $fieldDesc"
                    preserveInsns += "move-object/from16 v$dst, v$tmpReg"
                }
            }
            for ((dst, lit) in constLoads) {
                if (dst < 16) {
                    preserveInsns += "const v$dst, $lit"
                } else {
                    preserveInsns += "const v$tmpReg, $lit"
                    preserveInsns += "move/from16 v$dst, v$tmpReg"
                }
            }

            // Edit bottom-to-top:
            // 1) Close the shown-path replace group right before the Close button (buttonEndIdx)
            val skipTarget = method.getInstruction(buttonEndIdx)
            method.addInstructions(
                buttonEndIdx,
                "invoke-virtual/range { p$composerParamIdx .. p$composerParamIdx }, $composeType->$endReplaceGroupName()V"
            )

            // 2) Guard Import LUT button at buttonStartIdx with balanced start/end replace groups on both paths
            val skipBlock = buildString {
                appendLine("invoke-static/range { p$isProParamIdx .. p$isProParamIdx }, $FREE_ONLY_HOOK_CLASS->shouldHideRecipeImportButton(Z)Z")
                appendLine("move-result v$tmpReg")
                appendLine("if-eqz v$tmpReg, :show_import_lut_btn")
                appendLine("move-object/from16 v$compReg, p$composerParamIdx")
                appendLine("const v$tmpReg, 0x46434c54")
                appendLine("invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V")
                appendLine("invoke-virtual { v$compReg }, $composeType->$endReplaceGroupName()V")
                for (line in preserveInsns) {
                    appendLine(line)
                }
                appendLine("goto :skip_import_lut_btn")
                appendLine(":show_import_lut_btn")
                appendLine("move-object/from16 v$compReg, p$composerParamIdx")
                appendLine("const v$tmpReg, 0x46434c55")
                appendLine("invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V")
            }
            method.addInstructionsWithLabels(
                buttonStartIdx,
                skipBlock,
                ExternalLabel("skip_import_lut_btn", skipTarget)
            )
        }

        // 7. Option 5: Hide unavailable Darkroom features (Import .CUBE LUT DropdownMenuItem in ca/h0 or ca/a0)
        DarkroomOverflowMenuFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val lutKeyIdx = match.instructionMatches[1].index // const ..., 0x4f416d05 (1329687813)

            // Walk backward up to 8 instructions to find `new-instance ..., Lca/g0;` (or Lca/z;)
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

            // Resolve Composer register from rememberComposableLambda(0x4f416d05, lambda, composer) right after lutKeyIdx
            val rememberCall = insns.getOrNull(lutKeyIdx + 1)
            val menuComposerReg = if (rememberCall != null &&
                rememberCall.opcode == Opcode.INVOKE_STATIC &&
                rememberCall.registersUsed.size == 3
            ) {
                rememberCall.registersUsed[2]
            } else {
                throw PatchException("Could not locate Composer register in DarkroomOverflowMenu")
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

            // Edit bottom-to-top: close shown-path replace group right before afterItem
            val afterItem = method.getInstruction(itemEndIdx)
            method.addInstructions(
                itemEndIdx,
                "invoke-virtual/range { v$menuComposerReg .. v$menuComposerReg }, $composeType->$endReplaceGroupName()V"
            )

            val regProvider = method.getFreeRegisterProvider(itemStartIdx, 2, menuComposerReg)
            val tmpReg = regProvider.getFreeRegister4Bit()
            val compReg = regProvider.getFreeRegister4Bit()
            method.addInstructionsWithLabels(
                itemStartIdx,
                """
                    move-object/from16 v$tmpReg, p0
                    iget-boolean v$tmpReg, v$tmpReg, ${resolvedProField.definingClass}->${resolvedProField.name}:Z
                    invoke-static { v$tmpReg }, $FREE_ONLY_HOOK_CLASS->shouldHideDarkroomMenuFeature(Z)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :show_darkroom_lut_item
                    move-object/from16 v$compReg, v$menuComposerReg
                    const v$tmpReg, 0x46434448
                    invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V
                    invoke-virtual { v$compReg }, $composeType->$endReplaceGroupName()V
                    goto :skip_darkroom_lut_item
                    :show_darkroom_lut_item
                    move-object/from16 v$compReg, v$menuComposerReg
                    const v$tmpReg, 0x46434449
                    invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V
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
                    move-object/from16 v$tmpReg, p0
                    iget-boolean v$tmpReg, v$tmpReg, ${resolvedProField.definingClass}->${resolvedProField.name}:Z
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
                    move-object/from16 v$divTmpReg, p0
                    iget-boolean v$divTmpReg, v$divTmpReg, ${resolvedProField.definingClass}->${resolvedProField.name}:Z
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

        //    8c. Filter Pro style enum lists in Hardware & Finish / Sound & Haptics (split cards on 1.6.5/1.6.6
        //        or unified style carousel on 1.7.1) so hidden Pro tiles leave zero empty boxes or trailing spacing.
        val styleCarouselMethods = linkedMapOf<String, MutableMethod>()
        for (cardFp in listOf(SettingsHardwareCardFingerprint, SettingsSoundCardFingerprint)) {
            val m = cardFp.method
            val key = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"
            styleCarouselMethods.putIfAbsent(key, m)
        }
        for (carouselMethod in styleCarouselMethods.values) {
            carouselMethod.apply {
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

        //    9c. Hide gold "PRO" text pill badge (ca/g0 or ca/z) & collapse leading badge spacer in import LUT item
        ProBadgeAndPillLambdaFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val commonProIdx = match.instructionMatches[0].index

            // Walk backward from R.string.common_pro to locate the if-nez isPro branch starting the PRO pill group:
            // if-nez vIsPro, :else; const vX, <groupKey>; invoke-virtual {vComposer, vX}, Composer->startReplaceGroup(I)V; int-to-float ...
            var pillStartIdx = -1
            var isProReg = -1
            for (i in commonProIdx downTo maxOf(1, commonProIdx - 140)) {
                val prev = insns[i - 1]
                val cur = insns[i]
                val next = insns.getOrNull(i + 1)
                val next2 = insns.getOrNull(i + 2)
                if (prev.opcode == Opcode.IF_NEZ && prev is OneRegisterInstruction &&
                    cur.opcode == Opcode.CONST &&
                    next != null && next.opcode == Opcode.INVOKE_VIRTUAL && next is ReferenceInstruction &&
                    (next.reference as? MethodReference)?.let { it.parameterTypes == listOf("I") && it.returnType == "V" } == true &&
                    next2 != null && next2.opcode == Opcode.INT_TO_FLOAT
                ) {
                    pillStartIdx = i
                    isProReg = prev.registerA
                    break
                }
            }
            if (pillStartIdx < 0 || isProReg < 0) {
                throw PatchException("Expected if-nez isPro branch right before PRO pill group in ProBadgeAndPillLambda")
            }

            // Find the first RETURN_OBJECT right after the PRO pill case (this branch's own return-object).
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
            // first collapse leading Spacer before R.drawable.pro (higher index), then guard PRO pill
            val pillComposerReg = insns[pillStartIdx + 1].registersUsed[0]
            val returnTarget = method.getInstruction(caseReturnIdx)
            collapseLeadingSpacersBeforeProDrawable(method)

            val regProvider = method.getFreeRegisterProvider(pillStartIdx, 2, isProReg, pillComposerReg)
            val tmpReg = regProvider.getFreeRegister4Bit()
            val compReg = regProvider.getFreeRegister4Bit()
            method.addInstructionsWithLabels(
                pillStartIdx,
                """
                    invoke-static/range { v$isProReg .. v$isProReg }, $FREE_ONLY_HOOK_CLASS->shouldHideProPillBadge(Z)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :show_pro_pill_badge
                    move-object/from16 v$compReg, v$pillComposerReg
                    const v$tmpReg, 0x46435042
                    invoke-virtual { v$compReg, v$tmpReg }, $composeType->$startReplaceGroupName(I)V
                    invoke-virtual { v$compReg }, $composeType->$endReplaceGroupName()V
                    goto :skip_pro_pill_badge
                    :show_pro_pill_badge
                    nop
                """,
                ExternalLabel("skip_pro_pill_badge", returnTarget)
            )
        }

        // 10. Option 8: Collapse leading Spacers before hidden R.drawable.pro badges in Studio buttons
        collapseLeadingSpacersBeforeProDrawable(StudioExportButtonContentFingerprint.method)
        collapseLeadingSpacersBeforeProDrawable(StudioContactSheetModalFingerprint.method)

        // 11. Option 6 + Option 8: Collapse the Camera top-bar Pro upgrade slot and its vertical divider
        //     beside the Settings gear icon (b7/s6.c or c7/b.c) so no empty square remains for free users.
        CameraTopBarProSettingsPillFingerprint.let { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val guidesTintIdx = match.instructionMatches[1].index
            val proSlotIdx = match.instructionMatches[2].index

            // 11a. Locate the Pro slot Modifier.width(40.dp) call between guidesIconTint and proSlotAnimation
            var proWidthCallIdx = -1
            var proWidthModReg = -1
            var proWidthFloatReg = -1
            var proWidthCallRef: MethodReference? = null
            var modifierType = ""
            for (i in (guidesTintIdx + 1) until proSlotIdx) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Landroidx/compose/foundation/layout/c;" &&
                        ref.parameterTypes.size == 2 &&
                        ref.parameterTypes[1] == "F" &&
                        ref.returnType == ref.parameterTypes[0]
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
                            modifierType = ref.returnType
                            break
                        }
                    }
                }
            }
            val resolvedWidthRef = proWidthCallRef
                ?: throw PatchException("Could not locate top-bar Pro slot width(40.dp) call in CameraTopBarProSettingsPill")

            // 11b. Locate the vertical divider Box/helper (e.g. Lr0/o;->a or Lzc/l;->a) right after proSlotAnimation
            var dividerCallIdx = -1
            for (i in (proSlotIdx + 1)..minOf(proSlotIdx + 120, insns.lastIndex)) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.parameterTypes.size == 3 &&
                        ref.parameterTypes[0] == modifierType &&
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
