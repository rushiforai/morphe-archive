package app.morphe.patches.googlephotos.misc.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.*
import app.morphe.patches.googlephotos.misc.features.*
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import java.util.logging.Logger

private const val DOWNLOADER_CLASS = "Lapp/morphe/extension/shared/patches/LocalCreationDownloader;"

@Suppress("unused")
val creationDownloaderPatch = bytecodePatch(
    name = "Restore Made for You & creation downloads",
    description = "Restores the Made for You carousel in the Create tab and enables local saving of Creations and Stories without cloud upload.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    execute {
        val logger = Logger.getLogger("CreationDownloaderPatch")
        var patchedSaveMixin = false
        var patchedMfyMixin = false

        SaveCreationMixinFingerprint.methodOrNull?.let { saveMixin ->
            val saveCls = mutableClassDefBy(saveMixin.definingClass)
            val saveM = saveCls.methods.find { it.returnType == "Z" && it.parameterTypes.size == 2 && it.referencesString("SavePendingItemsOptimisticTask") }
            if (saveM != null) {
                saveCls.findMutableMethodOf(saveM).addInstructions(
                    0,
                    """
                        invoke-static { p0, p1 }, $DOWNLOADER_CLASS->onSaveRequested(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :cond_morphe_fallback
                        const/4 v0, 0x1
                        return v0
                        :cond_morphe_fallback
                        nop
                    """.trimIndent(),
                )
                saveCls.methods.find { it.returnType == "Z" && it.parameterTypes.size == 1 }?.let { isSavedM ->
                    saveCls.findMutableMethodOf(isSavedM).addInstructions(
                        0,
                        """
                            invoke-static { p1 }, $DOWNLOADER_CLASS->isCreationSaved(Ljava/lang/Object;)Z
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

        val mfyMixinCls = MfyCreationMixinFingerprint.methodOrNull?.let { mutableClassDefBy(it.definingClass) }
        if (mfyMixinCls != null) {
            mfyMixinCls.methods.find {
                it.returnType == "V" && it.parameterTypes.toList().let { p -> p.size == 3 && p[1] == "Ljava/lang/String;" && p[2] == "Z" }
            }?.let { mfySave ->
                mfyMixinCls.findMutableMethodOf(mfySave).addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p2 }, $DOWNLOADER_CLASS->onMfySaveRequested(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :cond_orig_mfy
                        return-void
                        :cond_orig_mfy
                        nop
                    """.trimIndent(),
                )
                patchedMfyMixin = true
            }
            mfyMixinCls.methods.find {
                it.parameterTypes.size == 3 && it.parameterTypes[0] == "Landroid/content/Context;" && it.parameterTypes[2] == "Landroid/os/Bundle;"
            }?.let { mfyMixinCls.findMutableMethodOf(it).addInstructions(0, "invoke-static { p0 }, $DOWNLOADER_CLASS->onMfyMixinBound(Ljava/lang/Object;)V") }
        }

        val delegateCls = MfySectionDelegateFingerprint.methodOrNull?.let { mutableClassDefBy(it.definingClass) }
        delegateCls?.methods?.find {
            it.parameterTypes.size == 2 && it.parameterTypes[0] == "Ljava/lang/String;" && it.returnType != "V" && it.returnType != "Z"
        }?.let { cardM ->
            delegateCls.findMutableMethodOf(cardM).addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $DOWNLOADER_CLASS->shouldFilterMfyCard(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_proceed_q
                    const/4 v0, 0x0
                    return-object v0
                    :cond_proceed_q
                    nop
                """.trimIndent(),
            )
        }

        // Fix Create tab save ClassCastException & dynamically bind MFY status classes
        var resolvedStatusIfaceType: String? = null
        val createItemMethod = CreateItemUpdateFingerprint.methodOrNull
        if (createItemMethod != null) {
            val mMethod = mutableClassDefBy(createItemMethod.definingClass).findMutableMethodOf(createItemMethod)
            val insns = createItemMethod.implementation?.instructions?.toList() ?: emptyList()
            val castToInstPairs = LinkedHashMap<String, Pair<Int, String>>()
            for (i in 0 until insns.size - 1) {
                if (insns[i].opcode == Opcode.CHECK_CAST && insns[i + 1].opcode == Opcode.INSTANCE_OF) {
                    val castT = insns[i].getReference<TypeReference>()?.type
                    val instT = insns[i + 1].getReference<TypeReference>()?.type
                    if (castT != null && instT != null && castT != instT && !castT.startsWith("Ljava/") && !castT.startsWith("Landroid/")) {
                        castToInstPairs.putIfAbsent(castT, i to instT)
                    }
                }
            }

            var resolvedSavedType: String? = null
            var resolvedTileType: String? = null
            var resolvedTileStatusField: String? = null
            var checkCast1Idx = -1
            var checkCast2Idx = -1
            for (i in 0 until insns.size - 1) {
                if (insns[i].opcode == Opcode.CHECK_CAST && insns[i + 1].opcode == Opcode.IGET_OBJECT) {
                    val castT = insns[i].getReference<TypeReference>()?.type
                    val fr = insns[i + 1].getReference<FieldReference>()
                    if (castT != null && fr != null && castT == fr.type && castT in castToInstPairs) {
                        resolvedStatusIfaceType = castT
                        val (idx1, savedT) = castToInstPairs[castT]!!
                        checkCast1Idx = idx1
                        resolvedSavedType = savedT
                        resolvedTileType = fr.definingClass
                        resolvedTileStatusField = fr.name
                        checkCast2Idx = i
                        break
                    }
                }
            }

            if (checkCast1Idx != -1) mMethod.replaceInstruction(checkCast1Idx, "nop")
            if (checkCast2Idx != -1) {
                val updated = mMethod.implementation!!.instructions.toList()
                val curr = updated[checkCast2Idx]
                val next = updated[checkCast2Idx + 1]
                if (curr.opcode == Opcode.CHECK_CAST && next.opcode == Opcode.IGET_OBJECT) {
                    val targetReg = (curr as OneRegisterInstruction).registerA
                    val itemReg = (next as TwoRegisterInstruction).registerB
                    mMethod.removeInstruction(checkCast2Idx)
                    mMethod.addInstructions(checkCast2Idx, "invoke-static { v$targetReg, v$itemReg }, $DOWNLOADER_CLASS->safeSlm(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\nmove-result-object v$targetReg")
                }
            }

            val downloaderClass = mutableClassDefBy(DOWNLOADER_CLASS)
            if (resolvedStatusIfaceType != null && resolvedSavedType != null) {
                val savedFieldName = classDefByOrNull(resolvedSavedType)?.fields?.firstOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == resolvedSavedType }?.name
                var resolvedSavingType: String? = null
                var savingFieldName: String? = null
                classDefForEach { cd ->
                    if (resolvedSavingType == null && cd.type != resolvedSavedType && resolvedStatusIfaceType in cd.interfaces) {
                        cd.fields.firstOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == cd.type }?.let {
                            resolvedSavingType = cd.type
                            savingFieldName = it.name
                        }
                    }
                }
                val tileCtorFields = resolvedTileType?.let { extractCtorFieldOrder(it) }
                downloaderClass.bindGetters(
                    "getBoundStatusInterfaceClass" to descriptorToClassName(resolvedStatusIfaceType),
                    "getBoundSavedStatusClass" to descriptorToClassName(resolvedSavedType),
                    "getBoundSavedStatusField" to savedFieldName,
                    "getBoundSavingStatusClass" to resolvedSavingType?.let(::descriptorToClassName),
                    "getBoundSavingStatusField" to savingFieldName,
                    "getBoundTileStatusField" to resolvedTileStatusField,
                    "getBoundTileCtorFields" to tileCtorFields,
                )
                logger.info("Bound LocalCreationDownloader status symbols (iface=$resolvedStatusIfaceType, saved=$resolvedSavedType#$savedFieldName, saving=$resolvedSavingType#$savingFieldName, tile=$resolvedTileType#$resolvedTileStatusField[$tileCtorFields])")
            }

            var flowType: String? = null
            var flowGet: String? = null
            var flowSet: String? = null
            var mixinFlowField: String? = null
            var mixinPendingMap: String? = null
            mfyMixinCls?.fields?.forEach { f ->
                if (AccessFlags.STATIC.isSet(f.accessFlags)) return@forEach
                if (f.type == "Ljava/util/Map;" && mixinPendingMap == null) mixinPendingMap = f.name
                if (flowType == null && f.type.startsWith("L") && !f.type.startsWith("Ljava/")) {
                    val ft = classDefByOrNull(f.type)?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) } ?: return@forEach
                    val getM = ft.methods.firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }
                    val setM = ft.methods.firstOrNull { it.parameterTypes.toList() == listOf("Ljava/lang/Object;") && it.returnType == "V" }
                    val casM = ft.methods.firstOrNull { it.parameterTypes.toList() == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") && it.returnType == "Z" }
                    if (getM != null && setM != null && casM != null) {
                        flowType = f.type
                        flowGet = getM.name
                        flowSet = setM.name
                        mixinFlowField = f.name
                    }
                }
            }

            var presFlowField: String? = null
            var presRefresh: String? = null
            var presPendingSet: String? = null
            var presSavedSet: String? = null
            var presMediaMap: String? = null
            var wrapperCtorFields: String? = null
            if (delegateCls != null) {
                for (f in delegateCls.fields) {
                    if (AccessFlags.STATIC.isSet(f.accessFlags)) continue
                    when {
                        flowType != null && f.type == flowType && presFlowField == null -> presFlowField = f.name
                        f.type.contains("ConcurrentHashMap\$KeySetView") -> if (AccessFlags.PUBLIC.isSet(f.accessFlags)) {
                            if (presSavedSet == null) presSavedSet = f.name
                        } else if (presPendingSet == null) presPendingSet = f.name
                        f.type.endsWith("ConcurrentHashMap;") && presMediaMap == null -> presMediaMap = f.name
                    }
                }
                presRefresh = delegateCls.methods.firstOrNull { it.parameterTypes.toList() == listOf("Z") && it.returnType == "V" }?.name
                wrapperCtorFields = delegateCls.methods.asSequence()
                    .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
                    .filter { it.opcode == Opcode.NEW_INSTANCE }
                    .mapNotNull { it.getReference<TypeReference>()?.type }
                    .distinct()
                    .firstNotNullOfOrNull { t ->
                        val hasCtor = classDefByOrNull(t)?.methods?.any {
                            it.name == "<init>" && it.parameterTypes.size == 4 && it.parameterTypes[0] == "I" && it.parameterTypes[1] == "Ljava/util/List;"
                        } == true
                        if (hasCtor) extractCtorFieldOrder(t, 4) else null
                    }
            }

            var uriProvType: String? = null
            var qualityType: String? = null
            var qualityOrigField: String? = null
            classDefForEach { cd ->
                if (uriProvType != null || !AccessFlags.INTERFACE.isSet(cd.accessFlags)) return@classDefForEach
                val mediaTypes = cd.methods.filter {
                    it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("L") && it.returnType == "Landroid/net/Uri;"
                }.map { it.parameterTypes[0].toString() }.toSet()
                if (mediaTypes.isEmpty()) return@classDefForEach
                val threeArg = cd.methods.firstOrNull {
                    it.parameterTypes.size == 3 && it.parameterTypes[0].toString() in mediaTypes &&
                        it.parameterTypes[1].startsWith("L") && it.parameterTypes[2] == "I" && it.returnType == "Landroid/net/Uri;"
                } ?: return@classDefForEach
                val qType = threeArg.parameterTypes[1].toString()
                if (classDefByOrNull(qType)?.superclass != "Ljava/lang/Enum;") return@classDefForEach
                findEnumField(qType, "ORIGINAL")?.let { fr ->
                    uriProvType = cd.type
                    qualityType = qType
                    qualityOrigField = fr.name
                }
            }

            downloaderClass.bindGetters(
                "getBoundMfyMixinStateFlowField" to mixinFlowField,
                "getBoundMfyMixinPendingMapField" to mixinPendingMap,
                "getBoundStateFlowGetMethod" to flowGet,
                "getBoundStateFlowSetMethod" to flowSet,
                "getBoundPresenterStateFlowField" to presFlowField,
                "getBoundPresenterRefreshMethod" to presRefresh,
                "getBoundPresenterPendingSetField" to presPendingSet,
                "getBoundPresenterSavedSetField" to presSavedSet,
                "getBoundPresenterMediaMapField" to presMediaMap,
                "getBoundStateWrapperCtorFields" to wrapperCtorFields,
                "getBoundMediaUriProviderClass" to uriProvType?.let(::descriptorToClassName),
                "getBoundQualityEnumClass" to qualityType?.let(::descriptorToClassName),
                "getBoundQualityOriginalField" to qualityOrigField,
            )
            logger.info("Bound LocalCreationDownloader MFY & URI symbols (flow=$flowType#$flowGet/$flowSet, mixin=$mixinFlowField/$mixinPendingMap, pres=$presFlowField/$presRefresh/$presPendingSet/$presSavedSet/$presMediaMap, wrap=[$wrapperCtorFields], uriProv=$uriProvType, qual=$qualityType#$qualityOrigField)")
        }

        // Prevent NoWhenBranchMatchedException in Create tab button renderer
        resolvedStatusIfaceType?.let { createItemButtonTextFingerprint(it).methodOrNull }?.let { btnM ->
            val mBtn = mutableClassDefBy(btnM.definingClass).findMutableMethodOf(btnM)
            val insns = btnM.implementation?.instructions?.toList() ?: emptyList()
            for (i in 0 until insns.size - 2) {
                if (insns[i].opcode == Opcode.NEW_INSTANCE && insns[i + 1].opcode == Opcode.INVOKE_DIRECT && insns[i + 2].opcode == Opcode.THROW) {
                    val tRef = insns[i].getReference<TypeReference>()
                    val iRef = insns[i + 1].getReference<MethodReference>()
                    if (tRef != null && iRef?.definingClass == tRef.type && iRef.name == "<init>" && iRef.parameterTypes.isEmpty() &&
                        classDefByOrNull(tRef.type)?.superclass == "Ljava/lang/RuntimeException;"
                    ) {
                        for (k in i..i + 2) mBtn.replaceInstruction(k, "nop")
                        logger.info("Guarded CreateItemButtonText (${btnM.definingClass}->${btnM.name}, ex=${tRef.type})")
                        break
                    }
                }
            }
        }

        // Made For You Feature Flags & Carousel Enablement
        delegateCls?.methods?.find { it.parameterTypes.toList() == listOf("Z") && it.returnType == "V" }
            ?.methodRefs()?.find { it.parameterTypes.isEmpty() && it.returnType == "Z" }
            ?.let { mfyRef ->
                val fCls = mutableClassDefBy(mfyRef.definingClass)
                fCls.methods.filter { it.name == mfyRef.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
                    .forEach { fCls.findMutableMethodOf(it).replaceBody("const/4 v0, 0x1\nreturn v0") }
            }

        if (!patchedSaveMixin) throw PatchException("Could not find SaveCreationMixin or its save execution method.")
        if (!patchedMfyMixin) throw PatchException("Could not find MFYCreationMixin or its save method.")
        setExtensionIsPatchIncluded(DOWNLOADER_CLASS)
    }
}
