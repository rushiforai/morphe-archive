package app.morphe.patches.googlephotos.misc.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.cloneMutable
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

@Suppress("unused")
val dcimAndBackupControlPatch = bytecodePatch(
    name = "DCIM & backup folder control",
    description = "Prevents Camera/DCIM folders from auto-backing up unless enabled, restores independent " +
        "Camera folder backup controls & upload status badges, and optionally adds the 'Upload photos only' " +
        "toggle inside Morphe Settings.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch)

    val decoupleDcimOption = booleanOption(
        key = "decouple-dcim",
        default = true,
        title = "Decouple DCIM folders by default",
        description = "Treats DCIM subdirectories separately from Camera backup by default. " +
            "Disable for stock Camera inheritance (e.g. burst camera subfolders); can also be toggled in Morphe Settings.",
        required = false,
    )

    val photosOnlyBackupOption = stringOption(
        key = "photos-only-backup",
        default = "toggle-off",
        values = mapOf(
            "In Morphe Settings (OFF by default)" to "toggle-off",
            "In Morphe Settings (ON by default)" to "toggle-on",
            "Disabled (Stock)" to "disabled",
        ),
        title = "Upload photos only control",
        description = "Controls whether automatic backup skips videos. Default keeps stock backup " +
            "(photos + videos) while exposing the 'Upload photos only' toggle inside Morphe Settings.",
        required = false,
    )

    execute {
        val decoupleDcimDefault = decoupleDcimOption.value ?: true
        val photosOnlyMode = photosOnlyBackupOption.value
            ?.trim()
            ?.takeIf { it in setOf("toggle-off", "toggle-on", "disabled") }
            ?: "toggle-off"
        // =========================================================================
        // 1. DCIM Folders Backup Control
        // =========================================================================
        val method = InCameraFolderSetterFingerprint.methodOrNull
        if (method != null) {
            val classDef = mutableClassDefBy(method.definingClass)

            // Find the filepath field name and descriptor type
            var filepathFieldName: String? = null
            var filepathFieldType: String? = null

            classDef.methods.forEach { m ->
                if (m.implementation?.instructions?.any {
                        it.getReference<StringReference>()?.string == "Null filepath"
                    } == true) {
                    m.implementation!!.instructions.forEach { instr ->
                        if (instr.opcode == Opcode.IPUT_OBJECT) {
                            val fieldRef = instr.getReference<FieldReference>()!!
                            filepathFieldName = fieldRef.name
                            filepathFieldType = fieldRef.type
                        }
                    }
                }
            }

            if (filepathFieldName != null && filepathFieldType != null) {
                val N = method.implementation!!.registerCount
                val isOptional = filepathFieldType.contains("Optional")

                val patchInstructions = buildList {
                    add("invoke-static {}, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->isDcimDecouplingEnabled()Z")
                    add("move-result v$N")
                    add("if-eqz v$N, :cond_skip")
                    add("iget-object v$N, p0, ${classDef.type}->$filepathFieldName:$filepathFieldType")
                    add("if-eqz v$N, :cond_skip")
                    if (isOptional) {
                        add("invoke-virtual {v$N}, $filepathFieldType->isPresent()Z")
                        add("move-result v${N+1}")
                        add("if-eqz v${N+1}, :cond_skip")
                        add("invoke-virtual {v$N}, $filepathFieldType->get()Ljava/lang/Object;")
                        add("move-result-object v$N")
                    }
                    add("check-cast v$N, Ljava/lang/String;")
                    add("sget-object v${N+1}, Ljava/util/Locale;->US:Ljava/util/Locale;")
                    add("invoke-virtual {v$N, v${N+1}}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;")
                    add("move-result-object v$N")
                    add("const-string v${N+1}, \"/dcim/\"")
                    add("invoke-virtual {v$N, v${N+1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                    add("move-result v${N+1}")
                    add("if-eqz v${N+1}, :cond_skip")
                    add("const-string v${N+1}, \"/camera\"")
                    add("invoke-virtual {v$N, v${N+1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                    add("move-result v${N+1}")
                    add("if-nez v${N+1}, :cond_skip")
                    add("const-string v${N+1}, \"/100\"")
                    add("invoke-virtual {v$N, v${N+1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                    add("move-result v${N+1}")
                    add("if-nez v${N+1}, :cond_skip")
                    add("const-string v${N+1}, \"/dcim\"")
                    add("invoke-virtual {v$N, v${N+1}}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z")
                    add("move-result v$N")
                    add("if-nez v$N, :cond_skip")
                    add("const/4 p1, 0")
                    add(":cond_skip")
                    add("nop")
                }

                val clonedMethod = method.cloneMutable(
                    additionalRegisters = 5
                )

                clonedMethod.addInstructions(0, patchInstructions.joinToString("\n"))

                classDef.methods.apply {
                    remove(method)
                    add(clonedMethod)
                }
            } else {
                throw PatchException("Could not find filepath field in Modern InCameraFolder class.")
            }
        }

        // 2. Patch the legacy DCIM check method
        val legacyMethod = LegacyDCIMCheckFingerprint.methodOrNull
        if (legacyMethod != null) {
            val legacyClassDef = mutableClassDefBy(legacyMethod.definingClass)

            val isStatic = AccessFlags.STATIC.isSet(legacyMethod.accessFlags)
            val pathRegister = if (isStatic) "p0" else "p1"

            val legacyN = legacyMethod.implementation!!.registerCount
            val legacyPatchInstructions = buildList {
                add("invoke-static {}, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->isDcimDecouplingEnabled()Z")
                add("move-result v$legacyN")
                add("if-eqz v$legacyN, :cond_skip")
                add("if-eqz $pathRegister, :cond_skip")
                add("move-object v$legacyN, $pathRegister")
                add("sget-object v${legacyN+1}, Ljava/util/Locale;->US:Ljava/util/Locale;")
                add("invoke-virtual {v$legacyN, v${legacyN+1}}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;")
                add("move-result-object v$legacyN")
                add("const-string v${legacyN+1}, \"/dcim/\"")
                add("invoke-virtual {v$legacyN, v${legacyN+1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                add("move-result v${legacyN+1}")
                add("if-eqz v${legacyN+1}, :cond_skip")
                add("const-string v${legacyN+1}, \"/camera\"")
                add("invoke-virtual {v$legacyN, v${legacyN+1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                add("move-result v${legacyN+1}")
                add("if-nez v${legacyN+1}, :cond_skip")
                add("const-string v${legacyN+1}, \"/100\"")
                add("invoke-virtual {v$legacyN, v${legacyN+1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                add("move-result v${legacyN+1}")
                add("if-nez v${legacyN+1}, :cond_skip")
                add("const-string v${legacyN+1}, \"/dcim\"")
                add("invoke-virtual {v$legacyN, v${legacyN+1}}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z")
                add("move-result v$legacyN")
                add("if-nez v$legacyN, :cond_skip")
                add("const/4 v$legacyN, 0")
                add("return v$legacyN")
                add(":cond_skip")
                add("nop")
            }

            val clonedLegacyMethod = legacyMethod.cloneMutable(
                additionalRegisters = 4
            )

            clonedLegacyMethod.addInstructions(0, legacyPatchInstructions.joinToString("\n"))

            legacyClassDef.methods.apply {
                remove(legacyMethod)
                add(clonedLegacyMethod)
            }
        }

        // 3. Make BackupNotificationManager safe from null-pointer crashes during sync scheduling
        // while keeping backup notifications functional (guarded delegation instead of return-void).
        val backupNotificationClinit = BackupNotificationManagerFingerprint.methodOrNull
        if (backupNotificationClinit != null) {
            val classDef = mutableClassDefBy(backupNotificationClinit.definingClass)
            val scheduleMethod = classDef.methods.firstOrNull { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.implementation?.instructions?.any {
                        it.getReference<StringReference>()?.string == "Account no longer available"
                    } == true
            }
            if (scheduleMethod != null && scheduleMethod.implementation != null) {
                val helperName = "morpheBackupNotifyUnchecked"
                val paramType = scheduleMethod.parameterTypes.first()
                val clonedHelper = scheduleMethod.cloneMutable(
                    name = helperName,
                    accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                )
                val helperRef = ImmutableMethodReference(
                    classDef.type,
                    helperName,
                    listOf(paramType),
                    "V",
                )
                val logWRef = ImmutableMethodReference(
                    "Landroid/util/Log;",
                    "w",
                    listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Throwable;"),
                    "I",
                )
                val guardedImpl = ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction21t(Opcode.IF_EQZ, 3, 5),
                        ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 2, 2, helperRef),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                        ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("BackupNotificationMgr")),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("Guarded notification scheduling failure")),
                        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 1, 2, 0, 0, 0, logWRef),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    listOf(
                        ImmutableTryBlock(
                            2,
                            3,
                            listOf(ImmutableExceptionHandler("Ljava/lang/Throwable;", 6)),
                        ),
                    ),
                    emptyList(),
                )
                val guardedMethod = ImmutableMethod(
                    scheduleMethod.definingClass,
                    scheduleMethod.name,
                    scheduleMethod.parameters,
                    scheduleMethod.returnType,
                    scheduleMethod.accessFlags,
                    scheduleMethod.annotations,
                    scheduleMethod.hiddenApiRestrictions,
                    guardedImpl,
                )
                classDef.methods.apply {
                    remove(scheduleMethod)
                    add(clonedHelper)
                    add(guardedMethod.toMutable())
                }
                Logger.getLogger("DCIMAndBackupControl").info(
                    "Bound BackupNotificationManager (${classDef.type}->${scheduleMethod.name})",
                )
            }
        }

        // 4. Decouple backup query from in_camera_folder so Camera photos do not auto-upload by default
        val backupQueryMethod = BackupEligibilityQueryFingerprint.methodOrNull
        if (backupQueryMethod != null) {
            val queryClassDef = mutableClassDefBy(backupQueryMethod.definingClass)
            val mutableQueryMethod = queryClassDef.findMutableMethodOf(backupQueryMethod)

            val stringIndex = mutableQueryMethod.indexOfFirstStringInstructionOrThrow(" OR backup_folders.bucket_id IS NOT NULL ")
            val moveResultInstr = mutableQueryMethod.getInstruction(stringIndex - 1) as OneRegisterInstruction
            val folderCondRegister = moveResultInstr.registerA

            mutableQueryMethod.addInstruction(
                stringIndex,
                "const-string v$folderCondRegister, \"\""
            )

            if (photosOnlyMode != "disabled") {
                val implementation = mutableQueryMethod.implementation
                if (implementation != null) {
                    // Exit hook: wrap finished WHERE clause through PhotosOnlyBackupFilter
                    val instructions = implementation.instructions.toList()
                    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                    if (returnIndex != -1) {
                        val returnRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
                        mutableQueryMethod.addInstructions(
                            returnIndex,
                            """
                            invoke-static { v$returnRegister }, Lapp/morphe/extension/shared/patches/PhotosOnlyBackupFilter;->applyPhotosOnlyFilter(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$returnRegister
                            """.trimIndent(),
                        )
                    }

                    // Entry hook: pass table mapping (first parameter) to PhotosOnlyBackupFilter.
                    val isStatic = AccessFlags.STATIC.isSet(mutableQueryMethod.accessFlags)
                    var parameterRegisterCount = if (isStatic) 0 else 1
                    for (type in mutableQueryMethod.parameterTypes) {
                        parameterRegisterCount += if (type == "J" || type == "D") 2 else 1
                    }
                    val firstParameterRegister = implementation.registerCount - parameterRegisterCount +
                        if (isStatic) 0 else 1
                    mutableQueryMethod.addInstructions(
                        0,
                        """
                        move-object/from16 v0, v$firstParameterRegister
                        invoke-static { v0 }, Lapp/morphe/extension/shared/patches/PhotosOnlyBackupFilter;->onBackupQueryStart(Ljava/lang/Object;)V
                        """.trimIndent(),
                    )
                }
            }
        }

        if (photosOnlyMode != "disabled") {
            mutableClassDefBy("Lapp/morphe/extension/shared/patches/PhotosOnlyBackupFilter;").apply {
                methods.firstOrNull { it.name == "getDefaultEnabled" }
                    ?.returnEarly(photosOnlyMode == "toggle-on")
            }
            setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/PhotosOnlyBackupFilter;")
        }

        // 5. Fix overlay badge so un-backed camera photos display the cloud-off (not uploaded) badge
        val uploadStatusClassDef = UploadStatusModelViewModelFingerprint.methodOrNull?.let { mutableClassDefBy(it.definingClass) }
        if (uploadStatusClassDef != null) {
            val badgeMethod = uploadStatusClassDef.methods.firstOrNull {
                it.parameterTypes.size == 3 && it.parameterTypes[1] == "Z"
            }
            if (badgeMethod != null) {
                val mutableBadgeMethod = uploadStatusClassDef.findMutableMethodOf(badgeMethod)
                val instructions = badgeMethod.implementation?.instructions?.toList() ?: emptyList()

                // Resolve status enum type from return type constructor: <init>(StatusEnum, D)
                val statusEnumType = instructions.filterIsInstance<ReferenceInstruction>()
                    .mapNotNull { it.reference as? MethodReference }
                    .firstOrNull {
                        it.name == "<init>" &&
                        it.definingClass == badgeMethod.returnType &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[1] == "D"
                    }?.parameterTypes?.firstOrNull()

                // Resolve NOT_UPLOADED and QUEUED enum fields structurally from statusEnumType.<clinit>
                var statusNotUploadedRef: FieldReference? = null
                var statusQueuedRef: FieldReference? = null
                if (statusEnumType != null) {
                    val enumTypeName = statusEnumType.toString()
                    val clinitInsns = classDefByOrNull(enumTypeName)?.methods?.firstOrNull { it.name == "<clinit>" }
                        ?.implementation?.instructions?.toList()
                    if (clinitInsns != null) {
                        fun findEnumField(enumName: String): FieldReference? {
                            val strIdx = clinitInsns.indexOfFirst {
                                it.getReference<StringReference>()?.string == enumName
                            }
                            if (strIdx == -1) return null
                            for (i in strIdx + 1 until minOf(strIdx + 8, clinitInsns.size)) {
                                if (clinitInsns[i].opcode == Opcode.SPUT_OBJECT) {
                                    val fr = clinitInsns[i].getReference<FieldReference>()
                                    if (fr != null && fr.definingClass == enumTypeName && fr.type == enumTypeName) {
                                        return fr
                                    }
                                }
                            }
                            return null
                        }
                        statusNotUploadedRef = findEnumField("NOT_UPLOADED")
                        statusQueuedRef = findEnumField("QUEUED")
                    }
                }

                if (statusNotUploadedRef != null) {
                    val statusSgetIndices = mutableListOf<Int>()
                    for (idx in instructions.indices) {
                        val instr = instructions[idx]
                        if (instr.opcode == Opcode.SGET_OBJECT) {
                            val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.type == statusNotUploadedRef.type) {
                                statusSgetIndices.add(idx)
                            }
                        }
                    }

                    // Prefer exact match on resolved QUEUED field (usually second-to-last SGET),
                    // falling back to size - 2 only if QUEUED could not be resolved from <clinit>.
                    val candidateIdx = if (statusSgetIndices.size >= 2) {
                        val positionalIdx = statusSgetIndices[statusSgetIndices.size - 2]
                        val positionalRef = (instructions[positionalIdx] as? ReferenceInstruction)?.reference as? FieldReference
                        when {
                            statusQueuedRef == null || positionalRef == statusQueuedRef -> positionalIdx
                            else -> statusSgetIndices.lastOrNull { idx ->
                                (instructions[idx] as? ReferenceInstruction)?.reference == statusQueuedRef
                            }
                        }
                    } else null

                    if (candidateIdx != null) {
                        val targetInstr = instructions[candidateIdx] as OneRegisterInstruction
                        val reg = targetInstr.registerA
                        mutableBadgeMethod.replaceInstruction(
                            candidateIdx,
                            "sget-object v$reg, ${statusNotUploadedRef.definingClass}->${statusNotUploadedRef.name}:${statusNotUploadedRef.type}"
                        )
                        Logger.getLogger("DCIMAndBackupControl").info(
                            "Bound UploadStatusModelViewModel (${badgeMethod.definingClass}->${badgeMethod.name}, notUploaded=${statusNotUploadedRef.definingClass}->${statusNotUploadedRef.name})",
                        )
                    } else if (statusQueuedRef != null) {
                        Logger.getLogger("DCIMAndBackupControl").warning(
                            "UploadStatusModelViewModel: QUEUED enum SGET not found in ${badgeMethod.definingClass}->${badgeMethod.name}",
                        )
                    }
                }
            }
        }

        // =========================================================================
        // 2. Device Folders Camera Listing & Independent Toggle Control
        // =========================================================================

        // 6. Include Camera folder in "Back up device folders" screen by NOP'ing ztw.k(false) in amty.a
        val deviceFoldersSettingsQueryMethod = DeviceFoldersSettingsQueryFingerprint.methodOrNull
        if (deviceFoldersSettingsQueryMethod != null) {
            val amtyClassDef = mutableClassDefBy(deviceFoldersSettingsQueryMethod.definingClass)
            val mutableAmtyMethod = amtyClassDef.findMutableMethodOf(deviceFoldersSettingsQueryMethod)
            val instructions = deviceFoldersSettingsQueryMethod.implementation?.instructions?.toList() ?: emptyList()
            for (idx in instructions.indices) {
                val ins = instructions[idx]
                if (ins is ReferenceInstruction) {
                    val mr = ins.reference as? MethodReference
                    if (mr != null && mr.parameterTypes.size == 1 && mr.parameterTypes[0] == "Z") {
                        mutableAmtyMethod.replaceInstruction(idx, "nop")
                        break
                    }
                }
            }
        }

        // 7. Make Camera folder feature independent and assignable to backup_folders
        val featureMethod = InCameraFolderFeatureFingerprint.methodOrNull
        if (featureMethod != null) {
            val featureClassDef = mutableClassDefBy(featureMethod.definingClass)

            // Patch <init>(Integer, Z)
            val ctorMethod = featureClassDef.methods.find {
                it.name == "<init>" && it.parameterTypes.size == 2 &&
                it.parameterTypes[0] == "Ljava/lang/Integer;" && it.parameterTypes[1] == "Z"
            }
            if (ctorMethod != null) {
                val mutableCtor = featureClassDef.findMutableMethodOf(ctorMethod)
                mutableCtor.addInstructions(
                    1,
                    """
                    invoke-static { p1 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->resolveBucketId(Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object p1
                    invoke-static { p2 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->resolveDecoupledCameraFlag(Z)Z
                    move-result p2
                    """.trimIndent()
                )
            }

            // Patch <init>(Parcel)
            val boolFieldName = featureClassDef.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z"
            }?.name
            val bucketFieldName = featureClassDef.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/Integer;"
            }?.name

            val parcelCtorMethod = featureClassDef.methods.find {
                it.name == "<init>" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Landroid/os/Parcel;"
            }
            if (parcelCtorMethod != null && boolFieldName != null) {
                val mutableParcelCtor = featureClassDef.findMutableMethodOf(parcelCtorMethod)
                val instructions = parcelCtorMethod.implementation?.instructions?.toList() ?: emptyList()
                for (idx in instructions.indices) {
                    val ins = instructions[idx]
                    if (ins.opcode == Opcode.IPUT_BOOLEAN) {
                        val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                        if (ref != null && ref.name == boolFieldName) {
                            val reg = (ins as OneRegisterInstruction).registerA
                            mutableParcelCtor.addInstructions(
                                idx,
                                """
                                invoke-static/range { v$reg .. v$reg }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->resolveDecoupledCameraFlag(Z)Z
                                move-result v$reg
                                """.trimIndent(),
                            )
                            break
                        }
                    }
                }
            }

            // Patch bucketId()I to return resolveBucketIdInt(bucketField) cleanly without branches
            if (bucketFieldName != null) {
                val mutableMethodA = featureClassDef.findMutableMethodOf(featureMethod)
                val instrCount = mutableMethodA.implementation!!.instructions.toList().size
                for (i in (instrCount - 1) downTo 0) {
                    mutableMethodA.removeInstruction(i)
                }
                mutableMethodA.addInstructions(
                    0,
                    """
                    iget-object v0, p0, ${featureClassDef.type}->$bucketFieldName:Ljava/lang/Integer;
                    invoke-static { v0 }, Lapp/morphe/extension/shared/patches/LocalCreationDownloader;->resolveBucketIdInt(Ljava/lang/Integer;)I
                    move-result v0
                    return v0
                    """.trimIndent()
                )
                Logger.getLogger("DCIMAndBackupControl").info(
                    "Bound InCameraFolderFeature (${featureClassDef.type}->${featureMethod.name}, bool=$boolFieldName, bucket=$bucketFieldName)",
                )
            }
        }

        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/LocalCreationDownloader;",
            "isDcimControlIncluded",
        )
        if (!decoupleDcimDefault) {
            mutableClassDefBy("Lapp/morphe/extension/shared/patches/LocalCreationDownloader;")
                .methods.firstOrNull { it.name == "getDefaultDcimDecoupling" }
                ?.returnEarly(false)
        }
    }
}
