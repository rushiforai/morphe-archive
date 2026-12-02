package app.morphe.patches.googlephotos.misc.backup

import app.morphe.patcher.Fingerprint
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun Method.referencesString(value: String) =
    implementation?.instructions?.any {
        it.getReference<StringReference>()?.string == value
    } == true

private fun Method.referencesStringContaining(value: String) =
    implementation?.instructions?.any {
        it.getReference<StringReference>()?.string?.contains(value) == true
    } == true

internal object InCameraFolderSetterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Missing required properties:"),
    custom = { method, classDef ->
        classDef.methods.any { it.referencesStringContaining(" inCameraFolder") } &&
        method.implementation?.instructions?.any {
            it is NarrowLiteralInstruction && it.narrowLiteral == 32
        } == true
    }
)

internal object LegacyDCIMCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("/dcim"),
    custom = { method, _ ->
        method.referencesStringContaining("/dcim")
    }
)

internal object BackupNotificationManagerFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("BackupNotificationMgr"),
)

internal object BackupEligibilityQueryFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf(" OR backup_folders.bucket_id IS NOT NULL "),
)

internal object UploadStatusModelViewModelFingerprint : Fingerprint(
    strings = listOf("UploadStatusModelViewModel"),
)

internal object CreateItemUpdateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0] == "Ljava/lang/Object;" &&
            method.implementation?.instructions?.let { raw ->
                val insns = raw.toList()
                val hasMapGet = insns.any { ins ->
                    ins is ReferenceInstruction &&
                        ins.reference.toString() == "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;"
                }
                if (!hasMapGet) return@let false
                // Structural match: CHECK_CAST <Iface> -> INSTANCE_OF <Saved> AND CHECK_CAST <Iface> -> IGET_OBJECT <Tile>->?:<Iface>
                val castInstanceOfIfaces = mutableSetOf<String>()
                for (i in 0 until insns.size - 1) {
                    if (insns[i].opcode == com.android.tools.smali.dexlib2.Opcode.CHECK_CAST &&
                        insns[i + 1].opcode == com.android.tools.smali.dexlib2.Opcode.INSTANCE_OF
                    ) {
                        val castType = ((insns[i] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
                        val instType = ((insns[i + 1] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
                        if (castType != null && instType != null && castType != instType &&
                            !castType.startsWith("Ljava/") && !castType.startsWith("Landroid/")
                        ) {
                            castInstanceOfIfaces.add(castType)
                        }
                    }
                }
                if (castInstanceOfIfaces.isEmpty()) return@let false
                (0 until insns.size - 1).any { i ->
                    if (insns[i].opcode == com.android.tools.smali.dexlib2.Opcode.CHECK_CAST &&
                        insns[i + 1].opcode == com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT
                    ) {
                        val castType = ((insns[i] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
                        val fieldRef = (insns[i + 1] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
                        castType != null && fieldRef != null &&
                            castType == fieldRef.type &&
                            castType in castInstanceOfIfaces
                    } else false
                }
            } == true
    },
)

internal object DeviceFoldersSettingsQueryFingerprint : Fingerprint(
    returnType = "Landroid/database/Cursor;",
    parameters = listOf("I"),
    custom = { _, classDef ->
        classDef.methods.any { it.referencesStringContaining("getNonCameraBuckets") }
    },
)


internal object InCameraFolderFeatureFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    custom = { method, classDef ->
        if (method.name == "describeContents") {
            false
        } else {
            val instanceFields = classDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            instanceFields.size == 2 &&
                instanceFields.any { it.type == "Z" } &&
                instanceFields.any { it.type == "Ljava/lang/Integer;" } &&
                classDef.methods.any {
                    it.name == "<init>" && it.parameterTypes.toList() == listOf("Ljava/lang/Integer;", "Z")
                } &&
                classDef.methods.any {
                    it.name == "<init>" && it.parameterTypes.toList() == listOf("Landroid/os/Parcel;")
                } &&
                method.implementation?.instructions?.any { ins ->
                    val mr = ins.getReference<MethodReference>()
                    mr != null && mr.definingClass == "Ljava/lang/Integer;" && mr.name == "intValue"
                } == true
        }
    },
)

internal fun createItemButtonTextFingerprint(statusInterfaceType: String) = Fingerprint(
    returnType = "Ljava/lang/String;",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == statusInterfaceType &&
            method.parameterTypes[1].toString().startsWith("L")
    },
)

internal object TimelineQueryBuilderFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf(" OR (has_local = 1 AND in_camera_folder = 0)"),
    // Exclude the Morphe extension class itself — it also contains this SQL string after injection,
    // which causes --validate (single-match enforcement) to find 2 matches instead of 1.
    custom = { _, classDef ->
        !classDef.type.startsWith("Lapp/morphe/extension/")
    },
)


