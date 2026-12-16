package app.morphe.patches.googlephotos.misc.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.googlephotos.misc.*
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.*
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.*
import java.util.logging.Logger

private const val DOWNLOADER_CLASS = "Lapp/morphe/extension/shared/patches/LocalCreationDownloader;"
private const val PHOTOS_ONLY_CLASS = "Lapp/morphe/extension/shared/patches/PhotosOnlyBackupFilter;"

private fun buildDcimFolderGuardSmali(n: Int, preamble: String, onNonCameraSmali: String): String = """
    invoke-static {}, $DOWNLOADER_CLASS->isDcimDecouplingEnabled()Z
    move-result v$n
    if-eqz v$n, :cond_skip
    $preamble
    sget-object v${n + 1}, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {v$n, v${n + 1}}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object v$n
    const-string v${n + 1}, "/dcim/"
    invoke-virtual {v$n, v${n + 1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v${n + 1}
    if-eqz v${n + 1}, :cond_skip
    const-string v${n + 1}, "/camera"
    invoke-virtual {v$n, v${n + 1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v${n + 1}
    if-nez v${n + 1}, :cond_skip
    const-string v${n + 1}, "/100"
    invoke-virtual {v$n, v${n + 1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v${n + 1}
    if-nez v${n + 1}, :cond_skip
    const-string v${n + 1}, "/dcim"
    invoke-virtual {v$n, v${n + 1}}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
    move-result v$n
    if-nez v$n, :cond_skip
    $onNonCameraSmali
    :cond_skip
    nop
""".trimIndent()

@Suppress("unused")
val dcimAndBackupControlPatch = bytecodePatch(
    name = "DCIM & backup folder control",
    description = "Prevents Camera/DCIM folders from auto-backing up unless enabled, restores independent " +
        "Camera folder backup controls & upload status badges, and optionally adds the 'Upload photos only' toggle inside Morphe Settings.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch)

    val decoupleDcimOption = booleanOption(
        key = "decouple-dcim",
        default = true,
        title = "Decouple DCIM folders by default",
        description = "Treats DCIM subdirectories separately from Camera backup by default. Disable for stock Camera inheritance (e.g. burst camera subfolders); can also be toggled in Morphe Settings.",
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
        description = "Controls whether automatic backup skips videos. Default keeps stock backup (photos + videos) while exposing the 'Upload photos only' toggle inside Morphe Settings.",
        required = false,
    )

    execute {
        val decoupleDcimDefault = decoupleDcimOption.value ?: true
        val photosOnlyMode = photosOnlyBackupOption.value?.trim()?.takeIf { it in setOf("toggle-off", "toggle-on", "disabled") } ?: "toggle-off"
        val logger = Logger.getLogger("DCIMAndBackupControl")

        // 1. Modern InCameraFolderSetter hook
        InCameraFolderSetterFingerprint.methodOrNull?.let { method ->
            val classDef = mutableClassDefBy(method.definingClass)
            var filepathFieldRef: FieldReference? = null
            classDef.methods.forEach { m ->
                if (m.referencesString("Null filepath")) {
                    m.implementation!!.instructions.forEach { if (it.opcode == Opcode.IPUT_OBJECT) filepathFieldRef = it.getReference<FieldReference>() }
                }
            }
            val ref = filepathFieldRef ?: throw PatchException("Could not find filepath field in Modern InCameraFolder class.")
            val n = method.implementation!!.registerCount
            val optUnwrap = if (ref.type.contains("Optional")) {
                "invoke-virtual {v$n}, ${ref.type}->isPresent()Z\nmove-result v${n + 1}\nif-eqz v${n + 1}, :cond_skip\ninvoke-virtual {v$n}, ${ref.type}->get()Ljava/lang/Object;\nmove-result-object v$n\n"
            } else ""
            val preamble = "iget-object v$n, p0, ${classDef.type}->${ref.name}:${ref.type}\nif-eqz v$n, :cond_skip\n${optUnwrap}check-cast v$n, Ljava/lang/String;"
            val cloned = method.cloneMutable(additionalRegisters = 5).apply {
                addInstructions(0, buildDcimFolderGuardSmali(n, preamble, "const/4 p1, 0"))
            }
            classDef.methods.remove(method)
            classDef.methods.add(cloned)
        }

        // 2. Legacy DCIM check hook
        LegacyDCIMCheckFingerprint.methodOrNull?.let { legacyMethod ->
            val legacyClass = mutableClassDefBy(legacyMethod.definingClass)
            val pathReg = if (AccessFlags.STATIC.isSet(legacyMethod.accessFlags)) "p0" else "p1"
            val n = legacyMethod.implementation!!.registerCount
            val cloned = legacyMethod.cloneMutable(additionalRegisters = 4).apply {
                addInstructions(0, buildDcimFolderGuardSmali(n, "if-eqz $pathReg, :cond_skip\nmove-object v$n, $pathReg", "const/4 v$n, 0\nreturn v$n"))
            }
            legacyClass.methods.remove(legacyMethod)
            legacyClass.methods.add(cloned)
        }

        // 3. Guard BackupNotificationManager against null-pointer sync crashes
        BackupNotificationManagerFingerprint.methodOrNull?.let { clinit ->
            val classDef = mutableClassDefBy(clinit.definingClass)
            val sched = classDef.methods.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes.size == 1 && m.referencesString("Account no longer available")
            }
            if (sched != null && sched.implementation != null) {
                val helperName = "morpheBackupNotifyUnchecked"
                val clonedHelper = sched.cloneMutable(name = helperName, accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value)
                val helperRef = ImmutableMethodReference(classDef.type, helperName, listOf(sched.parameterTypes.first()), "V")
                val logWRef = ImmutableMethodReference("Landroid/util/Log;", "w", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Throwable;"), "I")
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
                    listOf(ImmutableTryBlock(2, 3, listOf(ImmutableExceptionHandler("Ljava/lang/Throwable;", 6)))),
                    emptyList(),
                )
                val guardedMethod = ImmutableMethod(sched.definingClass, sched.name, sched.parameters, sched.returnType, sched.accessFlags, sched.annotations, sched.hiddenApiRestrictions, guardedImpl)
                classDef.methods.remove(sched)
                classDef.methods.add(clonedHelper)
                classDef.methods.add(guardedMethod.toMutable())
                logger.info("Bound BackupNotificationManager (${classDef.type}->${sched.name})")
            }
        }

        // 4. Decouple backup query & Photos-only filter
        BackupEligibilityQueryFingerprint.methodOrNull?.let { backupQuery ->
            val mQuery = mutableClassDefBy(backupQuery.definingClass).findMutableMethodOf(backupQuery)
            val strIdx = mQuery.indexOfFirstStringInstructionOrThrow(" OR backup_folders.bucket_id IS NOT NULL ")
            val condReg = (mQuery.getInstruction(strIdx - 1) as OneRegisterInstruction).registerA
            mQuery.addInstruction(strIdx, "const-string v$condReg, \"\"")

            if (photosOnlyMode != "disabled") {
                val impl = mQuery.implementation
                if (impl != null) {
                    val insns = impl.instructions.toList()
                    val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                    if (retIdx != -1) {
                        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                        mQuery.addInstructions(retIdx, "invoke-static { v$retReg }, $PHOTOS_ONLY_CLASS->applyPhotosOnlyFilter(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$retReg")
                    }
                    val firstParamReg = impl.registerCount - mQuery.paramRegisterWords() + if (AccessFlags.STATIC.isSet(mQuery.accessFlags)) 0 else 1
                    mQuery.addInstructions(0, "move-object/from16 v0, v$firstParamReg\ninvoke-static { v0 }, $PHOTOS_ONLY_CLASS->onBackupQueryStart(Ljava/lang/Object;)V")
                }
            }
        }
        if (photosOnlyMode != "disabled") {
            mutableClassDefBy(PHOTOS_ONLY_CLASS).methods.firstOrNull { it.name == "getDefaultEnabled" }?.returnEarly(photosOnlyMode == "toggle-on")
            setExtensionIsPatchIncluded(PHOTOS_ONLY_CLASS)
        }

        // 5. Fix un-backed camera photo overlay badge
        UploadStatusModelViewModelFingerprint.methodOrNull?.let { vmMethod ->
            val cls = mutableClassDefBy(vmMethod.definingClass)
            val badgeMethod = cls.methods.firstOrNull { it.parameterTypes.size == 3 && it.parameterTypes[1] == "Z" } ?: return@let
            val mBadge = cls.findMutableMethodOf(badgeMethod)
            val insns = badgeMethod.implementation?.instructions?.toList() ?: emptyList()
            val statusEnumType = badgeMethod.methodRefs().firstOrNull {
                it.name == "<init>" && it.definingClass == badgeMethod.returnType && it.parameterTypes.size == 2 && it.parameterTypes[1] == "D"
            }?.parameterTypes?.firstOrNull()?.toString() ?: return@let
            val notUploadedRef = findEnumField(statusEnumType, "NOT_UPLOADED") ?: return@let
            val queuedRef = findEnumField(statusEnumType, "QUEUED")
            val sgetIndices = insns.indices.filter { idx ->
                insns[idx].opcode == Opcode.SGET_OBJECT && ((insns[idx] as? ReferenceInstruction)?.reference as? FieldReference)?.type == notUploadedRef.type
            }
            val candidateIdx = if (sgetIndices.size >= 2) {
                val posIdx = sgetIndices[sgetIndices.size - 2]
                val posRef = (insns[posIdx] as? ReferenceInstruction)?.reference as? FieldReference
                if (queuedRef == null || posRef == queuedRef) posIdx
                else sgetIndices.lastOrNull { (insns[it] as? ReferenceInstruction)?.reference == queuedRef }
            } else null
            if (candidateIdx != null) {
                val reg = (insns[candidateIdx] as OneRegisterInstruction).registerA
                mBadge.replaceInstruction(candidateIdx, "sget-object v$reg, ${notUploadedRef.definingClass}->${notUploadedRef.name}:${notUploadedRef.type}")
                logger.info("Bound UploadStatusModelViewModel (${badgeMethod.definingClass}->${badgeMethod.name}, notUploaded=${notUploadedRef.definingClass}->${notUploadedRef.name})")
            } else if (queuedRef != null) {
                logger.warning("UploadStatusModelViewModel: QUEUED enum SGET not found in ${badgeMethod.definingClass}->${badgeMethod.name}")
            }
        }

        // 6. Include Camera folder in "Back up device folders"
        DeviceFoldersSettingsQueryFingerprint.methodOrNull?.let { m ->
            val mm = mutableClassDefBy(m.definingClass).findMutableMethodOf(m)
            val insns = m.implementation?.instructions?.toList() ?: emptyList()
            val idx = insns.indexOfFirst { ins ->
                val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
                mr != null && mr.parameterTypes.size == 1 && mr.parameterTypes[0] == "Z"
            }
            if (idx != -1) mm.replaceInstruction(idx, "nop")
        }

        // 7. Independent Camera folder feature & bucketId()
        InCameraFolderFeatureFingerprint.methodOrNull?.let { featureMethod ->
            val featureClass = mutableClassDefBy(featureMethod.definingClass)
            featureClass.methods.find {
                it.name == "<init>" && it.parameterTypes.toList() == listOf("Ljava/lang/Integer;", "Z")
            }?.let { ctor ->
                featureClass.findMutableMethodOf(ctor).addInstructions(
                    1,
                    "invoke-static { p1 }, $DOWNLOADER_CLASS->resolveBucketId(Ljava/lang/Integer;)Ljava/lang/Integer;\nmove-result-object p1\n" +
                        "invoke-static { p2 }, $DOWNLOADER_CLASS->resolveDecoupledCameraFlag(Z)Z\nmove-result p2",
                )
            }
            val boolField = featureClass.fields.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z" }?.name
            val bucketField = featureClass.fields.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/Integer;" }?.name
            val parcelCtor = featureClass.methods.find { it.name == "<init>" && it.parameterTypes.toList() == listOf("Landroid/os/Parcel;") }
            if (parcelCtor != null && boolField != null) {
                val mParcel = featureClass.findMutableMethodOf(parcelCtor)
                val insns = parcelCtor.implementation?.instructions?.toList() ?: emptyList()
                val idx = insns.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN && (it.getReference<FieldReference>())?.name == boolField }
                if (idx != -1) {
                    val reg = (insns[idx] as OneRegisterInstruction).registerA
                    mParcel.addInstructions(idx, "invoke-static/range { v$reg .. v$reg }, $DOWNLOADER_CLASS->resolveDecoupledCameraFlag(Z)Z\nmove-result v$reg")
                }
            }
            if (bucketField != null) {
                featureClass.findMutableMethodOf(featureMethod).replaceBody(
                    "iget-object v0, p0, ${featureClass.type}->$bucketField:Ljava/lang/Integer;\n" +
                        "invoke-static { v0 }, $DOWNLOADER_CLASS->resolveBucketIdInt(Ljava/lang/Integer;)I\nmove-result v0\nreturn v0",
                )
                logger.info("Bound InCameraFolderFeature (${featureClass.type}->${featureMethod.name}, bool=$boolField, bucket=$bucketField)")
            }
        }

        setExtensionIsPatchIncluded(DOWNLOADER_CLASS, "isDcimControlIncluded")
        if (!decoupleDcimDefault) {
            mutableClassDefBy(DOWNLOADER_CLASS).methods.firstOrNull { it.name == "getDefaultDcimDecoupling" }?.returnEarly(false)
        }
    }
}
