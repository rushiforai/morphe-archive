package app.morphe.patches.googlephotos.misc.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.features.MfyCreationMixinFingerprint
import app.morphe.patches.googlephotos.misc.features.MfySectionDelegateFingerprint
import app.morphe.patches.googlephotos.misc.features.SaveCreationMixinFingerprint
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

@Suppress("unused")
val creationDownloaderPatch = bytecodePatch(
    name = "Restore Made for You & creation downloads",
    description = "Restores the Made for You carousel in the Create tab and enables local saving " +
        "of Creations and Stories without cloud upload.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    execute {
        var patchedSaveMixin = false
        var patchedMfyMixin = false

        val saveMixinClassDef = SaveCreationMixinFingerprint.methodOrNull?.let { mutableClassDefBy(it.definingClass) }
        if (saveMixinClassDef != null) {
            val saveMethod = saveMixinClassDef.methods.find { m ->
                m.returnType == "Z" &&
                    m.parameterTypes.size == 2 &&
                    m.implementation?.instructions?.any { instruction ->
                        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "SavePendingItemsOptimisticTask"
                    } == true
            }

            if (saveMethod != null) {
                val mutableMethod = saveMixinClassDef.findMutableMethodOf(saveMethod)
                mutableMethod.addInstructions(
                    0,
                    """
                    invoke-static { p0, p1 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->onSaveRequested(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_morphe_fallback
                    const/4 v0, 0x1
                    return v0
                    :cond_morphe_fallback
                    nop
                    """.trimIndent(),
                )

                val isSavedMethod = saveMixinClassDef.methods.find { m ->
                    m.returnType == "Z" && m.parameterTypes.size == 1
                }
                if (isSavedMethod != null) {
                    val mutableIsSavedMethod = saveMixinClassDef.findMutableMethodOf(isSavedMethod)
                    mutableIsSavedMethod.addInstructions(
                        0,
                        """
                        invoke-static { p1 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->isCreationSaved(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :cond_orig_is_saved
                        const/4 v0, 0x1
                        return v0
                        :cond_orig_is_saved
                        nop
                        """.trimIndent(),
                    )
                }

                patchedSaveMixin = true
            }
        }

        val mfyMixinClassDef = MfyCreationMixinFingerprint.methodOrNull?.let { mutableClassDefBy(it.definingClass) }
        if (mfyMixinClassDef != null) {
            val mfySaveMethod = mfyMixinClassDef.methods.find { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[1] == "Ljava/lang/String;" &&
                    m.parameterTypes[2] == "Z"
            }
            if (mfySaveMethod != null) {
                val mutableMethod = mfyMixinClassDef.findMutableMethodOf(mfySaveMethod)
                mutableMethod.addInstructions(
                    0,
                    """
                    invoke-static/range { p0 .. p2 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->onMfySaveRequested(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :cond_orig_mfy
                    return-void
                    :cond_orig_mfy
                    nop
                    """.trimIndent(),
                )
                patchedMfyMixin = true
            }

            val bindMethod = mfyMixinClassDef.methods.find { m ->
                m.parameterTypes.size == 3 &&
                    m.parameterTypes[0] == "Landroid/content/Context;" &&
                    m.parameterTypes[2] == "Landroid/os/Bundle;"
            }
            if (bindMethod != null) {
                val mutableBindMethod = mfyMixinClassDef.findMutableMethodOf(bindMethod)
                mutableBindMethod.addInstructions(
                    0,
                    """
                    invoke-static { p0 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->onMfyMixinBound(Ljava/lang/Object;)V
                    """.trimIndent(),
                )
            }
        }

        val delegateClassDef = MfySectionDelegateFingerprint.methodOrNull?.let { mutableClassDefBy(it.definingClass) }
        if (delegateClassDef != null) {
            val cardMethod = delegateClassDef.methods.find { m ->
                m.parameterTypes.size == 2 &&
                    m.parameterTypes[0] == "Ljava/lang/String;" &&
                    m.returnType != "V" &&
                    m.returnType != "Z"
            }
            if (cardMethod != null) {
                val mutableCardMethod = delegateClassDef.findMutableMethodOf(cardMethod)
                mutableCardMethod.addInstructions(
                    0,
                    """
                    invoke-static/range { p0 .. p2 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->shouldFilterMfyCard(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_proceed_q
                    const/4 v0, 0x0
                    return-object v0
                    :cond_proceed_q
                    nop
                    """.trimIndent(),
                )
            }
        }

        // Fix Create tab save ClassCastException & dynamically bind MFY status classes
        var resolvedStatusIfaceType: String? = null
        val createItemMethod = CreateItemUpdateFingerprint.methodOrNull
        if (createItemMethod != null) {
            val createItemClassDef = mutableClassDefBy(createItemMethod.definingClass)
            val mutableMethod = createItemClassDef.findMutableMethodOf(createItemMethod)
            val instructions = createItemMethod.implementation?.instructions?.toList() ?: emptyList()

            val castToInstPairs = mutableMapOf<String, Pair<Int, String>>()
            for (idx in 0 until instructions.size - 1) {
                val curr = instructions[idx]
                val next = instructions[idx + 1]
                if (curr.opcode == Opcode.CHECK_CAST && next.opcode == Opcode.INSTANCE_OF) {
                    val castType = ((curr as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    val instType = ((next as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    if (castType != null && instType != null && castType != instType &&
                        !castType.startsWith("Ljava/") && !castType.startsWith("Landroid/")
                    ) {
                        castToInstPairs.putIfAbsent(castType, idx to instType)
                    }
                }
            }

            var resolvedSavedType: String? = null
            var resolvedTileType: String? = null
            var resolvedTileStatusField: String? = null
            var checkCast1Idx = -1
            var checkCast2Idx = -1
            for (idx in 0 until instructions.size - 1) {
                val curr = instructions[idx]
                val next = instructions[idx + 1]
                if (curr.opcode == Opcode.CHECK_CAST && next.opcode == Opcode.IGET_OBJECT) {
                    val castType = ((curr as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    val fieldRef = (next as? ReferenceInstruction)?.reference as? FieldReference
                    if (castType != null && fieldRef != null && castType == fieldRef.type && castType in castToInstPairs) {
                        resolvedStatusIfaceType = castType
                        val (idx1, savedType) = castToInstPairs[castType]!!
                        checkCast1Idx = idx1
                        resolvedSavedType = savedType
                        resolvedTileType = fieldRef.definingClass
                        resolvedTileStatusField = fieldRef.name
                        checkCast2Idx = idx
                        break
                    }
                }
            }

            if (checkCast1Idx != -1) {
                mutableMethod.replaceInstruction(checkCast1Idx, "nop")
            }

            if (checkCast2Idx != -1) {
                val updatedInstructions = mutableMethod.implementation!!.instructions.toList()
                val curr = updatedInstructions[checkCast2Idx]
                val next = updatedInstructions[checkCast2Idx + 1]
                if (curr.opcode == Opcode.CHECK_CAST && next.opcode == Opcode.IGET_OBJECT) {
                    val castInstr = curr as OneRegisterInstruction
                    val targetReg = castInstr.registerA
                    val nextInstr = next as TwoRegisterInstruction
                    val itemReg = nextInstr.registerB
                    mutableMethod.removeInstruction(checkCast2Idx)
                    mutableMethod.addInstructions(
                        checkCast2Idx,
                        """
                        invoke-static { v$targetReg, v$itemReg }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->safeSlm(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$targetReg
                        """.trimIndent(),
                    )
                }
            }

            val toJavaName: (String) -> String = { desc ->
                desc.removePrefix("L").removeSuffix(";").replace('/', '.')
            }
            val downloaderClass = mutableClassDefBy("Lapp/morphe/extension/shared/patches/LocalCreationDownloader;")
            fun bindCreation(getter: String, value: String?) {
                if (!value.isNullOrEmpty()) {
                    downloaderClass.methods.firstOrNull { it.name == getter }?.returnEarly(value)
                }
            }

            fun extractCtorFieldOrder(classType: String, expectedParamCount: Int? = null): String? {
                val cd = classDefByOrNull(classType) ?: return null
                val ctor = cd.methods.filter { it.name == "<init>" }
                    .firstOrNull { m -> expectedParamCount == null || m.parameterTypes.size == expectedParamCount }
                    ?: cd.methods.filter { it.name == "<init>" }.maxByOrNull { it.parameterTypes.size }
                    ?: return null
                val impl = ctor.implementation ?: return null
                val n = ctor.parameterTypes.size
                if (n == 0) return null
                val firstParamReg = impl.registerCount - n
                val thisReg = firstParamReg - 1
                val fields = arrayOfNulls<String>(n)
                for (ins in impl.instructions) {
                    if (ins.opcode.name.startsWith("iput") && ins is TwoRegisterInstruction && ins is ReferenceInstruction) {
                        val pIdx = ins.registerA - firstParamReg
                        if (ins.registerB == thisReg && pIdx in 0 until n) {
                            fields[pIdx] = (ins.reference as? FieldReference)?.name
                        }
                    }
                }
                return if (fields.all { !it.isNullOrEmpty() }) fields.joinToString(",") else null
            }

            if (resolvedStatusIfaceType != null && resolvedSavedType != null) {
                val savedFieldName = classDefByOrNull(resolvedSavedType)?.fields?.firstOrNull { f ->
                    AccessFlags.STATIC.isSet(f.accessFlags) && f.type == resolvedSavedType
                }?.name

                var resolvedSavingType: String? = null
                var savingFieldName: String? = null
                classDefForEach { cd ->
                    if (resolvedSavingType != null) return@classDefForEach
                    if (cd.type != resolvedSavedType && resolvedStatusIfaceType in cd.interfaces) {
                        val singletonField = cd.fields.firstOrNull { f ->
                            AccessFlags.STATIC.isSet(f.accessFlags) && f.type == cd.type
                        }
                        if (singletonField != null) {
                            resolvedSavingType = cd.type
                            savingFieldName = singletonField.name
                        }
                    }
                }

                bindCreation("getBoundStatusInterfaceClass", toJavaName(resolvedStatusIfaceType))
                bindCreation("getBoundSavedStatusClass", toJavaName(resolvedSavedType))
                bindCreation("getBoundSavedStatusField", savedFieldName)
                bindCreation("getBoundSavingStatusClass", resolvedSavingType?.let(toJavaName))
                bindCreation("getBoundSavingStatusField", savingFieldName)

                val tileCtorFields = resolvedTileType?.let { extractCtorFieldOrder(it) }
                bindCreation("getBoundTileStatusField", resolvedTileStatusField)
                bindCreation("getBoundTileCtorFields", tileCtorFields)

                Logger.getLogger("CreationDownloaderPatch").info(
                    "Bound LocalCreationDownloader status symbols (iface=$resolvedStatusIfaceType, saved=$resolvedSavedType#$savedFieldName, saving=$resolvedSavingType#$savingFieldName, tile=$resolvedTileType#$resolvedTileStatusField[$tileCtorFields])",
                )
            }

            var mutableStateFlowType: String? = null
            var stateFlowGetMethod: String? = null
            var stateFlowSetMethod: String? = null
            var mixinFlowField: String? = null
            var mixinPendingMapField: String? = null
            if (mfyMixinClassDef != null) {
                for (f in mfyMixinClassDef.fields) {
                    if (AccessFlags.STATIC.isSet(f.accessFlags)) continue
                    if (f.type == "Ljava/util/Map;" && mixinPendingMapField == null) {
                        mixinPendingMapField = f.name
                    }
                    if (mutableStateFlowType == null && f.type.startsWith("L") && !f.type.startsWith("Ljava/")) {
                        val ft = classDefByOrNull(f.type)
                        if (ft != null && AccessFlags.INTERFACE.isSet(ft.accessFlags)) {
                            val getM = ft.methods.firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }
                            val setM = ft.methods.firstOrNull { it.parameterTypes.toList() == listOf("Ljava/lang/Object;") && it.returnType == "V" }
                            val casM = ft.methods.firstOrNull { it.parameterTypes.toList() == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") && it.returnType == "Z" }
                            if (getM != null && setM != null && casM != null) {
                                mutableStateFlowType = f.type
                                stateFlowGetMethod = getM.name
                                stateFlowSetMethod = setM.name
                                mixinFlowField = f.name
                            }
                        }
                    }
                }
            }

            var presenterFlowField: String? = null
            var presenterRefreshMethod: String? = null
            var presenterPendingSetField: String? = null
            var presenterSavedSetField: String? = null
            var presenterMediaMapField: String? = null
            var stateWrapperCtorFields: String? = null
            if (delegateClassDef != null) {
                for (f in delegateClassDef.fields) {
                    if (AccessFlags.STATIC.isSet(f.accessFlags)) continue
                    if (mutableStateFlowType != null && f.type == mutableStateFlowType && presenterFlowField == null) {
                        presenterFlowField = f.name
                    } else if (f.type.contains("ConcurrentHashMap\$KeySetView")) {
                        if (AccessFlags.PUBLIC.isSet(f.accessFlags)) {
                            if (presenterSavedSetField == null) presenterSavedSetField = f.name
                        } else {
                            if (presenterPendingSetField == null) presenterPendingSetField = f.name
                        }
                    } else if (f.type.endsWith("ConcurrentHashMap;") && presenterMediaMapField == null) {
                        presenterMediaMapField = f.name
                    }
                }
                presenterRefreshMethod = delegateClassDef.methods.firstOrNull {
                    it.parameterTypes.size == 1 && it.parameterTypes[0] == "Z" && it.returnType == "V"
                }?.name

                val instantiatedTypes = delegateClassDef.methods.asSequence()
                    .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
                    .filter { it.opcode == Opcode.NEW_INSTANCE }
                    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
                    .distinct()
                for (t in instantiatedTypes) {
                    val cd = classDefByOrNull(t) ?: continue
                    val hasWrapperCtor = cd.methods.any { m ->
                        m.name == "<init>" &&
                            m.parameterTypes.size == 4 &&
                            m.parameterTypes[0] == "I" &&
                            m.parameterTypes[1] == "Ljava/util/List;"
                    }
                    if (hasWrapperCtor) {
                        stateWrapperCtorFields = extractCtorFieldOrder(t, 4)
                        break
                    }
                }
            }

            var mediaUriProviderType: String? = null
            var qualityEnumType: String? = null
            var qualityOriginalField: String? = null
            classDefForEach { cd ->
                if (mediaUriProviderType != null) return@classDefForEach
                if (!AccessFlags.INTERFACE.isSet(cd.accessFlags)) return@classDefForEach
                val oneArgUriMethods = cd.methods.filter {
                    it.parameterTypes.size == 1 &&
                        it.parameterTypes[0].startsWith("L") &&
                        it.returnType == "Landroid/net/Uri;"
                }
                if (oneArgUriMethods.isEmpty()) return@classDefForEach
                val mediaTypes = oneArgUriMethods.map { it.parameterTypes[0].toString() }.toSet()
                val threeArgMethod = cd.methods.firstOrNull { m ->
                    m.parameterTypes.size == 3 &&
                        m.parameterTypes[0].toString() in mediaTypes &&
                        m.parameterTypes[1].startsWith("L") &&
                        m.parameterTypes[2] == "I" &&
                        m.returnType == "Landroid/net/Uri;"
                } ?: return@classDefForEach
                val qType = threeArgMethod.parameterTypes[1].toString()
                val qClass = classDefByOrNull(qType) ?: return@classDefForEach
                if (qClass.superclass != "Ljava/lang/Enum;") return@classDefForEach
                val qClinit = qClass.methods.firstOrNull { it.name == "<clinit>" }
                    ?.implementation?.instructions?.toList() ?: return@classDefForEach
                val origIdx = qClinit.indexOfFirst { it.getReference<StringReference>()?.string == "ORIGINAL" }
                if (origIdx != -1) {
                    for (i in origIdx + 1 until minOf(origIdx + 8, qClinit.size)) {
                        if (qClinit[i].opcode == Opcode.SPUT_OBJECT) {
                            val fr = qClinit[i].getReference<FieldReference>()
                            if (fr != null && fr.definingClass == qType && fr.type == qType) {
                                mediaUriProviderType = cd.type
                                qualityEnumType = qType
                                qualityOriginalField = fr.name
                                break
                            }
                        }
                    }
                }
            }

            bindCreation("getBoundMfyMixinStateFlowField", mixinFlowField)
            bindCreation("getBoundMfyMixinPendingMapField", mixinPendingMapField)
            bindCreation("getBoundStateFlowGetMethod", stateFlowGetMethod)
            bindCreation("getBoundStateFlowSetMethod", stateFlowSetMethod)
            bindCreation("getBoundPresenterStateFlowField", presenterFlowField)
            bindCreation("getBoundPresenterRefreshMethod", presenterRefreshMethod)
            bindCreation("getBoundPresenterPendingSetField", presenterPendingSetField)
            bindCreation("getBoundPresenterSavedSetField", presenterSavedSetField)
            bindCreation("getBoundPresenterMediaMapField", presenterMediaMapField)
            bindCreation("getBoundStateWrapperCtorFields", stateWrapperCtorFields)
            bindCreation("getBoundMediaUriProviderClass", mediaUriProviderType?.let(toJavaName))
            bindCreation("getBoundQualityEnumClass", qualityEnumType?.let(toJavaName))
            bindCreation("getBoundQualityOriginalField", qualityOriginalField)

            Logger.getLogger("CreationDownloaderPatch").info(
                "Bound LocalCreationDownloader MFY & URI symbols (flow=$mutableStateFlowType#$stateFlowGetMethod/$stateFlowSetMethod, mixin=$mixinFlowField/$mixinPendingMapField, pres=$presenterFlowField/$presenterRefreshMethod/$presenterPendingSetField/$presenterSavedSetField/$presenterMediaMapField, wrap=[$stateWrapperCtorFields], uriProv=$mediaUriProviderType, qual=$qualityEnumType#$qualityOriginalField)",
            )
        }

        // Prevent NoWhenBranchMatchedException in Create tab button renderer
        val buttonTextMethod = resolvedStatusIfaceType?.let { createItemButtonTextFingerprint(it).methodOrNull }
        if (buttonTextMethod != null) {
            val classDef = mutableClassDefBy(buttonTextMethod.definingClass)
            val mutableMethod = classDef.findMutableMethodOf(buttonTextMethod)
            val instructions = buttonTextMethod.implementation?.instructions?.toList() ?: emptyList()
            for (idx in 0 until instructions.size - 2) {
                val ins = instructions[idx]
                val next1 = instructions[idx + 1]
                val next2 = instructions[idx + 2]
                if (ins.opcode == Opcode.NEW_INSTANCE &&
                    next1.opcode == Opcode.INVOKE_DIRECT &&
                    next2.opcode == Opcode.THROW
                ) {
                    val typeRef = (ins as? ReferenceInstruction)?.reference as? TypeReference
                    val initRef = (next1 as? ReferenceInstruction)?.reference as? MethodReference
                    val exClass = typeRef?.type?.let { classDefByOrNull(it) }
                    if (typeRef != null &&
                        initRef?.definingClass == typeRef.type &&
                        initRef.name == "<init>" &&
                        initRef.parameterTypes.isEmpty() &&
                        exClass?.superclass == "Ljava/lang/RuntimeException;"
                    ) {
                        mutableMethod.replaceInstruction(idx, "nop")
                        mutableMethod.replaceInstruction(idx + 1, "nop")
                        mutableMethod.replaceInstruction(idx + 2, "nop")
                        Logger.getLogger("CreationDownloaderPatch").info(
                            "Guarded CreateItemButtonText (${buttonTextMethod.definingClass}->${buttonTextMethod.name}, ex=${typeRef.type})",
                        )
                        break
                    }
                }
            }
        }

        // Made For You (MFY) Feature Flags & Carousel Enablement
        if (delegateClassDef != null) {
            val lMethod = delegateClassDef.methods.find {
                it.parameterTypes.size == 1 && it.parameterTypes[0] == "Z" && it.returnType == "V"
            }
            if (lMethod != null) {
                val mfyMethodRef = lMethod.implementation?.instructions
                    ?.filterIsInstance<ReferenceInstruction>()
                    ?.mapNotNull { it.reference as? MethodReference }
                    ?.find { it.parameterTypes.isEmpty() && it.returnType == "Z" }

                if (mfyMethodRef != null) {
                    val featuresClassDef = mutableClassDefBy(mfyMethodRef.definingClass)
                    val mfyMethodNames = setOf(mfyMethodRef.name)
                    featuresClassDef.methods
                        .filter { m -> m.name in mfyMethodNames && m.parameterTypes.isEmpty() && m.returnType == "Z" }
                        .forEach { m ->
                            val mutableMethod = featuresClassDef.findMutableMethodOf(m)
                            val instrCount = mutableMethod.implementation?.instructions?.toList()?.size ?: 0
                            for (i in (instrCount - 1) downTo 0) {
                                mutableMethod.removeInstruction(i)
                            }
                            mutableMethod.addInstructions(
                                0,
                                """
                                const/4 v0, 0x1
                                return v0
                                """.trimIndent(),
                            )
                        }
                }
            }
        }

        if (!patchedSaveMixin) {
            throw PatchException("Could not find SaveCreationMixin or its save execution method.")
        }
        if (!patchedMfyMixin) {
            throw PatchException("Could not find MFYCreationMixin or its save method.")
        }

        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/LocalCreationDownloader;")
    }
}
