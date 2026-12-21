package dev.filmcraft.patches.neofilm.camerainfo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.filmcraft.patches.neofilm.settings.SettingsScreenLocalContextFingerprint
import dev.filmcraft.patches.neofilm.shared.SENTINEL_CAMERA_HARDWARE_INFO
import dev.filmcraft.patches.neofilm.shared.SettingsActionHandles
import dev.filmcraft.patches.neofilm.shared.resolveSettingsActionHandles
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.settingsActionDispatcherPatch
import dev.filmcraft.patches.neofilm.shared.featureCompatibility
import dev.filmcraft.patches.neofilm.shared.featureDependencies

private const val CAMERA_INFO_CLASS = "Ldev/filmcraft/extension/neofilm/CameraInfoDialog;"

private object SettingsAboutCardLegacyVersionFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "settings_permissions_title"),
        resourceLiteral(ResourceType.STRING, "settings_version_title"),
        resourceLiteral(ResourceType.STRING, "settings_version_template")
    )
)

private object SettingsVersionFooterFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "settings_version_template"),
        string("NEOFILM  ")
    )
)

@Suppress("unused")
val cameraHardwareInfoPatch = patch(
    name = "Camera hardware info",
    description = "Adds read-only Camera2 diagnostics showing real sensors, lenses, focal lengths, RAW/manual support, ISO and shutter ranges, resolutions and Camera2 Extensions. Open or copy the hardware report in NeoFilm Settings → FilmCraft → Camera hardware, or tap VERSION in About & Support. This tool changes no hardware capabilities.",
    default = true
) {
    compatibleWith(featureCompatibility)
    dependsOn(*featureDependencies(settingsActionDispatcherPatch))

    execute {
        setFilmCraftConfigBoolean("isCameraInfoPatchInstalled", true)

        val handles = resolveSettingsActionHandles()
        val legacyAbout = SettingsAboutCardLegacyVersionFingerprint.matchOrNull()
        if (legacyAbout != null) {
            patchLegacyVersionRow(legacyAbout, handles)
        } else {
            patchVersionFooter(handles)
        }
    }
}

private fun patchLegacyVersionRow(
    aboutMatch: app.morphe.patcher.Match,
    handles: SettingsActionHandles
) {
    val aboutMethod = aboutMatch.method
    val insns = aboutMethod.implementation!!.instructions.toList()

    val permIdx = aboutMatch.instructionMatches[1].index
    val versionTitleIdx = aboutMatch.instructionMatches[2].index
    val versionTemplateIdx = aboutMatch.instructionMatches[3].index

    val contextField = aboutMatch.originalClassDef.instanceFields.firstOrNull {
        it.type == "Landroid/content/Context;"
    } ?: throw PatchException("Could not locate Context field on Settings About card")

    var modifierCompanionReg = -1
    for (i in versionTitleIdx - 1 downTo permIdx) {
        val insn = insns[i]
        if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            insn is ReferenceInstruction
        ) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref == handles.clickableMethod) {
                modifierCompanionReg = insn.registersUsed[0]
                break
            }
        }
    }
    if (modifierCompanionReg < 0) {
        throw PatchException("Could not locate Modifier.Companion register in Settings About card")
    }

    var versionRowIndex = -1
    for (i in (versionTemplateIdx + 1)..insns.lastIndex) {
        val insn = insns[i]
        if ((insn.opcode == Opcode.INVOKE_STATIC_RANGE || insn.opcode == Opcode.INVOKE_STATIC) &&
            insn is ReferenceInstruction
        ) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.parameterTypes.size == 7 &&
                ref.parameterTypes[0] == "Ljava/lang/String;" &&
                ref.parameterTypes[1] == "Ljava/lang/String;" &&
                ref.parameterTypes[5] == "I" &&
                ref.parameterTypes[6] == "I"
            ) {
                versionRowIndex = i
                break
            }
        }
    }
    if (versionRowIndex < 0) {
        throw PatchException("Could not locate VERSION SettingsRow invocation")
    }

    val rowRegs = insns[versionRowIndex].registersUsed
    val subtitleReg = rowRegs[1]
    val modifierReg = rowRegs[2]
    val defaultMaskReg = rowRegs[6]

    val p0Reg = aboutMethod.implementation!!.registerCount - (1 + aboutMethod.parameterTypes.size)
    val excluded = (rowRegs + modifierCompanionReg + p0Reg).distinct().toIntArray()
    val regProvider = aboutMethod.getFreeRegisterProvider(versionRowIndex, 4, *excluded)
    val ctxReg = regProvider.getFreeRegister4Bit()
    val handlerReg = regProvider.getFreeRegister4Bit()
    val caseReg = regProvider.getFreeRegister4Bit()
    val nullReg = regProvider.getFreeRegister4Bit()

    val clickableDesc =
        "${handles.clickableMethod.definingClass}->${handles.clickableMethod.name}(${handles.clickableMethod.parameterTypes.joinToString("")})${handles.clickableMethod.returnType}"

    aboutMethod.addInstructions(
        versionRowIndex,
        """
            invoke-static/range { v$subtitleReg .. v$subtitleReg }, $CAMERA_INFO_CLASS->formatVersionSubtitle(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$subtitleReg
            move-object/from16 v$ctxReg, p0
            iget-object v$ctxReg, v$ctxReg, ${aboutMatch.originalClassDef.type}->${contextField.name}:Landroid/content/Context;
            new-instance v$handlerReg, ${handles.lambdaCtor.definingClass}
            const/16 v$caseReg, $SENTINEL_CAMERA_HARDWARE_INFO
            invoke-direct { v$handlerReg, v$ctxReg, v$caseReg }, ${handles.lambdaCtor.definingClass}-><init>(Landroid/content/Context;I)V
            const/4 v$ctxReg, 0x0
            const/4 v$nullReg, 0x0
            const/4 v$caseReg, 0x7
            invoke-static { v$modifierCompanionReg, v$ctxReg, v$nullReg, v$handlerReg, v$caseReg }, $clickableDesc
            move-result-object v$modifierReg
            const/4 v$defaultMaskReg, 0x0
        """
    )
}

private fun patchVersionFooter(handles: SettingsActionHandles) {
    val footerMatch = SettingsVersionFooterFingerprint
    val footerMethod = footerMatch.method
    val insns = footerMethod.implementation!!.instructions.toList()
    val prefixIdx = footerMatch.instructionMatches[1].index

    // Find the concatenated "NEOFILM  vX.Y.Z" register right after the "NEOFILM  " literal.
    var versionTextReg = -1
    for (i in (prefixIdx + 1)..minOf(prefixIdx + 6, insns.lastIndex)) {
        val insn = insns[i]
        if (insn.opcode == Opcode.MOVE_RESULT_OBJECT && insn is OneRegisterInstruction) {
            versionTextReg = insn.registerA
            break
        }
    }
    if (versionTextReg < 0) {
        throw PatchException("Could not locate concatenated version text register in Settings footer")
    }

    // Locate the Text(...) invocation consuming versionTextReg.
    var textCallIdx = -1
    var composerType = ""
    for (i in (prefixIdx + 2)..insns.lastIndex) {
        val insn = insns[i]
        if (insn.opcode == Opcode.INVOKE_STATIC_RANGE && insn is ReferenceInstruction) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.definingClass.startsWith("Landroidx/compose/material3/") &&
                ref.parameterTypes.size >= 15 &&
                ref.parameterTypes[0] == "Ljava/lang/String;" &&
                ref.returnType == "V"
            ) {
                val prev = insns.getOrNull(i - 1)
                val movedVersionText = prev is TwoRegisterInstruction &&
                    prev.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16) &&
                    prev.registerB == versionTextReg &&
                    prev.registerA == insn.registersUsed[0]
                if (movedVersionText || insn.registersUsed[0] == versionTextReg) {
                    textCallIdx = i
                    composerType = ref.parameterTypes[ref.parameterTypes.size - 4].toString()
                    break
                }
            }
        }
    }
    if (textCallIdx < 0) {
        throw PatchException("Could not locate NEOFILM version Text call in Settings footer")
    }

    // Resolve LocalContext getter and Composer.consume(CompositionLocal).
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
        ?: throw PatchException("Could not resolve LocalContext getter for Settings version footer")
    val resolvedComposerConsume = composerConsumeRef
        ?: throw PatchException("Could not resolve Composer.consume for Settings version footer")

    val textRegs = insns[textCallIdx].registersUsed
    val textReg = textRegs[0]
    val modifierReg = textRegs[1]
    val composerReg = textRegs[textRegs.size - 4]
    val defaultMaskReg = textRegs.last()
    if (modifierReg >= 16) {
        throw PatchException("Expected 4-bit modifier register in Settings version footer, found v$modifierReg")
    }

    val p0Reg = footerMethod.implementation!!.registerCount - footerMethod.parameterTypes.size
    val liveAtOrAfterText = insns.subList(textCallIdx, insns.size).flatMap { it.registersUsed }.toSet()
    val clickableArgCount = handles.clickableMethod.parameterTypes.size
    val base = (0..(p0Reg - clickableArgCount)).firstOrNull { candidate ->
        (candidate until candidate + clickableArgCount).none { it in liveAtOrAfterText }
    } ?: throw PatchException("Could not allocate $clickableArgCount contiguous registers in Settings version footer")

    val excluded = (textRegs + (base until base + clickableArgCount).toList()).distinct().toIntArray()
    val regProvider = footerMethod.getFreeRegisterProvider(textCallIdx, 2, *excluded)
    val s0 = regProvider.getFreeRegister4Bit()
    val s1 = regProvider.getFreeRegister4Bit()

    val localCtxDesc =
        "${resolvedLocalContextGetter.definingClass}->${resolvedLocalContextGetter.name}()${resolvedLocalContextGetter.returnType}"
    val consumeDesc =
        "$composerType->${resolvedComposerConsume.name}(${resolvedComposerConsume.parameterTypes.joinToString("")})Ljava/lang/Object;"
    val modFieldDesc =
        "${handles.modifierCompanionField.definingClass}->${handles.modifierCompanionField.name}:${handles.modifierCompanionField.type}"
    val clickableDesc =
        "${handles.clickableMethod.definingClass}->${handles.clickableMethod.name}(${handles.clickableMethod.parameterTypes.joinToString("")})${handles.clickableMethod.returnType}"

    val clickableCallSmali = if (clickableArgCount == 6) {
        """
            move-object/from16 v${base + 4}, v$s1
            sget-object v$s0, $modFieldDesc
            move-object/from16 v$base, v$s0
            const/4 v$s0, 0x0
            move/from16 v${base + 1}, v$s0
            const/4 v$s0, 0x0
            move-object/from16 v${base + 2}, v$s0
            move-object/from16 v${base + 3}, v$s0
            const/4 v$s0, 0x7
            move/from16 v${base + 5}, v$s0
            invoke-static/range { v$base .. v${base + 5} }, $clickableDesc
        """
    } else {
        """
            move-object/from16 v${base + 3}, v$s1
            sget-object v$s0, $modFieldDesc
            move-object/from16 v$base, v$s0
            const/4 v$s0, 0x0
            move/from16 v${base + 1}, v$s0
            const/4 v$s0, 0x0
            move-object/from16 v${base + 2}, v$s0
            const/4 v$s0, 0x7
            move/from16 v${base + 4}, v$s0
            invoke-static/range { v$base .. v${base + 4} }, $clickableDesc
        """
    }

    footerMethod.addInstructions(
        textCallIdx,
        """
            invoke-static/range { v$textReg .. v$textReg }, $CAMERA_INFO_CLASS->formatFooterVersionText(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$s0
            move-object/from16 v$textReg, v$s0
            move/from16 v$s0, v$defaultMaskReg
            const/4 v$s1, -0x3
            and-int/2addr v$s0, v$s1
            move/from16 v$defaultMaskReg, v$s0
            invoke-static {}, $localCtxDesc
            move-result-object v$s0
            move-object/from16 v$s1, v$composerReg
            invoke-virtual { v$s1, v$s0 }, $consumeDesc
            move-result-object v$s0
            check-cast v$s0, Landroid/content/Context;
            new-instance v$s1, ${handles.lambdaCtor.definingClass}
            const/16 v$modifierReg, $SENTINEL_CAMERA_HARDWARE_INFO
            invoke-direct { v$s1, v$s0, v$modifierReg }, ${handles.lambdaCtor.definingClass}-><init>(Landroid/content/Context;I)V
            $clickableCallSmali
            move-result-object v$s0
            move-object/from16 v$modifierReg, v$s0
        """
    )
}
