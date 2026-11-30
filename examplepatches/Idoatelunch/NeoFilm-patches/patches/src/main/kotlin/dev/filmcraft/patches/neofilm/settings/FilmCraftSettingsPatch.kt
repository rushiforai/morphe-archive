package dev.filmcraft.patches.neofilm.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.filmcraft.patches.neofilm.shared.FILMCRAFT_CONFIG_CLASS
import dev.filmcraft.patches.neofilm.shared.SENTINEL_FILMCRAFT_SETTINGS
import dev.filmcraft.patches.neofilm.shared.SettingsAboutCardFingerprint
import dev.filmcraft.patches.neofilm.shared.resolveSettingsActionHandles
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.settingsActionDispatcherPatch
import dev.filmcraft.patches.neofilm.shared.pairIpCompatibilityPatch
import dev.filmcraft.patches.shared.Constants

@Suppress("unused")
val filmcraftSettingsPatch = patch(
    name = "FilmCraft settings",
    description = "Adds the FilmCraft card in NeoFilm Settings, with controls for installed customization features, persistent preferences, version information and a FilmCraft-only reset. The eight customization patches are designed to work together. Optional effects and preference switches can be disabled here, and other features can be adjusted without repatching. The settings panel and diagnostics are not themselves on/off effects.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(pairIpCompatibilityPatch, settingsActionDispatcherPatch)

    execute {
        setFilmCraftConfigBoolean("isSettingsPatchInstalled", true)

        val handles = resolveSettingsActionHandles()
        val unitDesc = "${handles.unitField.definingClass}->${handles.unitField.name}:${handles.unitField.type}"
        val clickableDesc =
            "${handles.clickableMethod.definingClass}->${handles.clickableMethod.name}(${handles.clickableMethod.parameterTypes.joinToString("")})${handles.clickableMethod.returnType}"

        // 1. Resolve SettingsGroupCard wrapper, rememberComposableLambda, and Composer register
        //    from SettingsModalContentFingerprint (y9/i0.invoke).
        val modalMatch = SettingsModalContentFingerprint
        val modalMethod = modalMatch.method
        val modalInsns = modalMethod.implementation!!.instructions.toList()
        val captureTitleIdx = modalMatch.instructionMatches[1].index

        var rememberLambdaRef: MethodReference? = null
        var groupCardRef: MethodReference? = null
        var composerReg = -1
        for (i in (captureTitleIdx + 1)..minOf(captureTitleIdx + 35, modalInsns.lastIndex)) {
            val insn = modalInsns[i]
            if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference ?: continue
                if (rememberLambdaRef == null &&
                    ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0] == "I" &&
                    ref.returnType.startsWith("L")
                ) {
                    rememberLambdaRef = ref
                } else if (rememberLambdaRef != null &&
                    ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0] == "Ljava/lang/String;" &&
                    ref.parameterTypes[1] == rememberLambdaRef.returnType &&
                    ref.returnType == "V"
                ) {
                    groupCardRef = ref
                    composerReg = insn.registersUsed[2]
                    break
                }
            }
        }
        val resolvedRememberLambda = rememberLambdaRef
            ?: throw PatchException("Could not resolve rememberComposableLambda in Settings modal")
        val resolvedGroupCard = groupCardRef
            ?: throw PatchException("Could not resolve SettingsGroupCard helper in Settings modal")
        val composerType = resolvedGroupCard.parameterTypes[2].toString()
        val composableLambdaType = resolvedRememberLambda.returnType

        // 2. Resolve SettingsRow (y7.E) and Modifier.Companion field from SettingsAboutCardFingerprint.
        val aboutMatch = SettingsAboutCardFingerprint
        val aboutInsns = aboutMatch.originalMethod.implementation!!.instructions.toList()
        val versionTemplateIdx = aboutMatch.instructionMatches[3].index

        var settingsRowRef: MethodReference? = null
        for (i in (versionTemplateIdx + 1)..aboutInsns.lastIndex) {
            val insn = aboutInsns[i]
            if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                insn is ReferenceInstruction
            ) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.parameterTypes.size == 7 &&
                    ref.parameterTypes[0] == "Ljava/lang/String;" &&
                    ref.parameterTypes[1] == "Ljava/lang/String;" &&
                    ref.parameterTypes[5] == "I" &&
                    ref.parameterTypes[6] == "I"
                ) {
                    settingsRowRef = ref
                    break
                }
            }
        }
        val resolvedSettingsRow = settingsRowRef
            ?: throw PatchException("Could not resolve SettingsRow composable from Settings About card")

        var modifierCompanionField: FieldReference? = null
        val modifierParamType = resolvedSettingsRow.parameterTypes[2].toString()
        for (insn in aboutInsns) {
            if (insn.opcode == Opcode.SGET_OBJECT && insn is ReferenceInstruction) {
                val ref = insn.reference as? FieldReference ?: continue
                if (ref.definingClass.startsWith("Lv1/") && ref.type == ref.definingClass) {
                    modifierCompanionField = ref
                    break
                }
            }
        }
        val resolvedModifierField = modifierCompanionField
            ?: throw PatchException("Could not resolve Modifier.Companion field from Settings About card")

        // 3. Resolve LocalContext CompositionLocal getter & Composer.consume(CompositionLocal)
        //    from SettingsScreenLocalContextFingerprint (y9/l0.h).
        val screenInsns = SettingsScreenLocalContextFingerprint.originalMethod.implementation!!.instructions.toList()
        var localContextGetterRef: MethodReference? = null
        var composerConsumeRef: MethodReference? = null
        for (i in screenInsns.indices) {
            val insn = screenInsns[i]
            if (insn.opcode == Opcode.CHECK_CAST && insn is ReferenceInstruction &&
                (insn.reference as? TypeReference)?.type == "Landroid/content/Context;"
            ) {
                for (j in i - 1 downTo maxOf(0, i - 6)) {
                    val prev = screenInsns[j]
                    if (prev.opcode == Opcode.INVOKE_VIRTUAL && prev is ReferenceInstruction) {
                        val mRef = prev.reference as? MethodReference ?: continue
                        if (mRef.definingClass == composerType && mRef.returnType == "Ljava/lang/Object;" && mRef.parameterTypes.size == 1) {
                            composerConsumeRef = mRef
                        }
                    } else if (prev.opcode == Opcode.INVOKE_STATIC && prev is ReferenceInstruction) {
                        val mRef = prev.reference as? MethodReference ?: continue
                        if (mRef.definingClass == "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;" &&
                            mRef.parameterTypes.isEmpty()
                        ) {
                            localContextGetterRef = mRef
                            break
                        }
                    }
                }
                if (localContextGetterRef != null && composerConsumeRef != null) break
            }
        }
        val resolvedLocalContextGetter = localContextGetterRef
            ?: throw PatchException("Could not resolve AndroidCompositionLocals_androidKt LocalContext getter")
        val resolvedComposerConsume = composerConsumeRef
            ?: throw PatchException("Could not resolve Composer.consume method")

        // 4. Patch SettingsActionBadgeLambdaFingerprint (y9/a.invoke) to handle sentinel 98 ->
        //    NeoFilm amber frosted pill badge "✦ OPEN".
        val badgeMatch = SettingsActionBadgeLambdaFingerprint
        val badgeClass = badgeMatch.classDef
        val badgeMethod = badgeMatch.method
        val badgeInsns = badgeMethod.implementation!!.instructions.toList()
        val badgeCaseField = badgeClass.instanceFields.firstOrNull { it.type == "I" }
            ?: throw PatchException("Could not resolve switch field on ${badgeClass.type}")

        val selectIdx = badgeMatch.instructionMatches[2].index
        var colorFromLongRef: MethodReference? = null
        var pillComposableRef: MethodReference? = null
        var composerSkipCheckRef: MethodReference? = null
        var composerSkipGroupRef: MethodReference? = null

        for (i in 0 until minOf(30, badgeInsns.size)) {
            val insn = badgeInsns[i]
            if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.definingClass == composerType && ref.parameterTypes.isEmpty()) {
                    if (ref.returnType == "Z" && composerSkipCheckRef == null) {
                        composerSkipCheckRef = ref
                    } else if (ref.returnType == "V" && composerSkipGroupRef == null) {
                        composerSkipGroupRef = ref
                    }
                }
            }
        }
        for (i in (selectIdx + 1)..minOf(selectIdx + 25, badgeInsns.lastIndex)) {
            val insn = badgeInsns[i]
            if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                insn is ReferenceInstruction
            ) {
                val ref = insn.reference as? MethodReference ?: continue
                if (colorFromLongRef == null &&
                    ref.parameterTypes == listOf("J") &&
                    ref.returnType == "J"
                ) {
                    colorFromLongRef = ref
                } else if (ref.parameterTypes.size == 9 &&
                    ref.parameterTypes[0] == "Ljava/lang/String;" &&
                    ref.parameterTypes[6] == composerType &&
                    ref.returnType == "V"
                ) {
                    pillComposableRef = ref
                    break
                }
            }
        }
        val resolvedColorFromLong = colorFromLongRef
            ?: throw PatchException("Could not resolve Color(Long) helper in badge lambda")
        val resolvedPillComposable = pillComposableRef
            ?: throw PatchException("Could not resolve Settings pill composable in badge lambda")
        val resolvedSkipCheck = composerSkipCheckRef
            ?: throw PatchException("Could not resolve Composer.getSkipping() in badge lambda")
        val resolvedSkipGroup = composerSkipGroupRef
            ?: throw PatchException("Could not resolve Composer.skipToGroupEnd() in badge lambda")

        val pillDesc =
            "${resolvedPillComposable.definingClass}->${resolvedPillComposable.name}(${resolvedPillComposable.parameterTypes.joinToString("")})${resolvedPillComposable.returnType}"
        val colorDesc =
            "${resolvedColorFromLong.definingClass}->${resolvedColorFromLong.name}(J)J"

        // y9/a.invoke has .locals 12 (v0..v11 available) and params p0, p1 (Composer), p2 (Number)
        badgeMethod.addInstructionsWithLabels(
            0,
            """
                iget v0, p0, ${badgeClass.type}->${badgeCaseField.name}:I
                const/16 v1, $SENTINEL_FILMCRAFT_SETTINGS
                if-ne v0, v1, :original_badge
                move-object v9, p1
                check-cast v9, $composerType
                check-cast p2, Ljava/lang/Number;
                invoke-virtual { p2 }, Ljava/lang/Number;->intValue()I
                move-result v0
                and-int/lit8 v0, v0, 0x3
                const/4 v1, 0x2
                if-ne v0, v1, :draw_filmcraft_badge
                invoke-virtual { v9 }, $composerType->${resolvedSkipCheck.name}()Z
                move-result v0
                if-nez v0, :skip_filmcraft_badge
                goto :draw_filmcraft_badge
                :skip_filmcraft_badge
                invoke-virtual { v9 }, $composerType->${resolvedSkipGroup.name}()V
                goto :done_filmcraft_badge
                :draw_filmcraft_badge
                const-string v0, "✦ OPEN"
                const/4 v1, 0x0
                const-wide v2, 0xffff6d00L
                invoke-static { v2, v3 }, $colorDesc
                move-result-wide v2
                const-wide/16 v4, 0x0
                const-wide/16 v6, 0x0
                const/4 v8, 0x0
                const/16 v10, 0x180
                const/16 v11, 0x3a
                invoke-static/range { v0 .. v11 }, $pillDesc
                :done_filmcraft_badge
                sget-object v0, $unitDesc
                return-object v0
                :original_badge
                nop
            """
        )

        // 5. Patch SettingsPlanCardLambdaFingerprint (y9/c.invoke) to handle sentinel 98 ->
        //    clickable "◈ FilmCraft" SettingsRow with live patch subtitle & amber "✦ OPEN" pill.
        val cardMatch = SettingsPlanCardLambdaFingerprint
        val cardClass = cardMatch.classDef
        val cardMethod = cardMatch.method
        val cardCaseField = cardClass.instanceFields.firstOrNull { it.type == "I" }
            ?: throw PatchException("Could not resolve switch field on ${cardClass.type}")

        val rememberDesc =
            "${resolvedRememberLambda.definingClass}->${resolvedRememberLambda.name}(${resolvedRememberLambda.parameterTypes.joinToString("")})${resolvedRememberLambda.returnType}"
        val rowDesc =
            "${resolvedSettingsRow.definingClass}->${resolvedSettingsRow.name}(${resolvedSettingsRow.parameterTypes.joinToString("")})${resolvedSettingsRow.returnType}"
        val localCtxDesc =
            "${resolvedLocalContextGetter.definingClass}->${resolvedLocalContextGetter.name}()${resolvedLocalContextGetter.returnType}"
        val consumeDesc =
            "$composerType->${resolvedComposerConsume.name}(${resolvedComposerConsume.parameterTypes.joinToString("")})Ljava/lang/Object;"
        val modFieldDesc =
            "${resolvedModifierField.definingClass}->${resolvedModifierField.name}:${resolvedModifierField.type}"

        // y9/c.invoke has .locals 26 (v0..v25 available) so p0..p3 are >= 16; use move-object/from16
        cardMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget v0, v0, ${cardClass.type}->${cardCaseField.name}:I
                const/16 v1, $SENTINEL_FILMCRAFT_SETTINGS
                if-ne v0, v1, :original_card
                move-object/from16 v4, p2
                check-cast v4, $composerType
                move-object/from16 v0, p3
                check-cast v0, Ljava/lang/Number;
                invoke-virtual { v0 }, Ljava/lang/Number;->intValue()I
                move-result v0
                and-int/lit8 v0, v0, 0x11
                const/16 v1, 0x10
                if-ne v0, v1, :draw_filmcraft_row
                invoke-virtual { v4 }, $composerType->${resolvedSkipCheck.name}()Z
                move-result v0
                if-nez v0, :skip_filmcraft_row
                goto :draw_filmcraft_row
                :skip_filmcraft_row
                invoke-virtual { v4 }, $composerType->${resolvedSkipGroup.name}()V
                goto :done_filmcraft_row
                :draw_filmcraft_row
                invoke-static {}, $localCtxDesc
                move-result-object v7
                invoke-virtual { v4, v7 }, $consumeDesc
                move-result-object v7
                check-cast v7, Landroid/content/Context;
                new-instance v8, ${handles.lambdaCtor.definingClass}
                const/16 v9, $SENTINEL_FILMCRAFT_SETTINGS
                invoke-direct { v8, v7, v9 }, ${handles.lambdaCtor.definingClass}-><init>(Landroid/content/Context;I)V
                sget-object v7, $modFieldDesc
                const/4 v9, 0x0
                const/4 v10, 0x0
                const/4 v11, 0x7
                invoke-static { v7, v9, v10, v8, v11 }, $clickableDesc
                move-result-object v2
                new-instance v7, ${badgeClass.type}
                const/16 v8, $SENTINEL_FILMCRAFT_SETTINGS
                invoke-direct { v7, v8 }, ${badgeClass.type}-><init>(I)V
                const v8, 0x46434247
                invoke-static { v8, v7, v4 }, $rememberDesc
                move-result-object v3
                const-string v0, "◈ FilmCraft"
                invoke-static {}, $FILMCRAFT_CONFIG_CLASS->getSettingsEntrySubtitle()Ljava/lang/String;
                move-result-object v1
                const/16 v5, 0xc00
                const/4 v6, 0x0
                invoke-static/range { v0 .. v6 }, $rowDesc
                :done_filmcraft_row
                sget-object v0, $unitDesc
                return-object v0
                :original_card
                nop
            """
        )

        // 6. Emit the FILMCRAFT SettingsGroupCard right at the top of Settings (at the
        //    control-flow merge label immediately before CAPTURE ENGINE).
        val regProvider = modalMethod.getFreeRegisterProvider(captureTitleIdx, 3, composerReg)
        val titleReg = regProvider.getFreeRegister4Bit()
        val fnReg = regProvider.getFreeRegister4Bit()
        val keyReg = regProvider.getFreeRegister4Bit()

        val groupCardDesc =
            "${resolvedGroupCard.definingClass}->${resolvedGroupCard.name}(${resolvedGroupCard.parameterTypes.joinToString("")})${resolvedGroupCard.returnType}"

        modalMethod.addInstructionsAtControlFlowLabel(
            captureTitleIdx,
            """
                const-string v$titleReg, "FILMCRAFT"
                new-instance v$fnReg, ${cardClass.type}
                const/16 v$keyReg, $SENTINEL_FILMCRAFT_SETTINGS
                invoke-direct { v$fnReg, v$keyReg }, ${cardClass.type}-><init>(I)V
                const v$keyReg, 0x46435354
                invoke-static { v$keyReg, v$fnReg, v$composerReg }, $rememberDesc
                move-result-object v$fnReg
                invoke-static { v$titleReg, v$fnReg, v$composerReg }, $groupCardDesc
            """
        )
    }
}
