package me.toidicakhia.patches.htnct

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY
import me.toidicakhia.patches.util.addPermission

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val FILES_DIR_METHOD = "getFilesDir"
private const val EXTERNAL_STORAGE_DIR_METHOD = "getExternalStorageDirectory"
private const val ENVIRONMENT_TYPE = "Landroid/os/Environment;"
private const val PERMISSION_CHECK_HELPER = "Lw3k;"
private const val PERMISSION_CHECK_METHOD = "k"
private const val READ_MEDIA_AUDIO = "android.permission.READ_MEDIA_AUDIO"
private const val MANAGE_EXTERNAL_STORAGE = "android.permission.MANAGE_EXTERNAL_STORAGE"
private const val WRITE_EXTERNAL_STORAGE = "android.permission.WRITE_EXTERNAL_STORAGE"
private const val ANDROID_11_SDK_HEX = "1e"

internal val htNctDownloadInternalPermissionPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            manifest.addPermission(MANAGE_EXTERNAL_STORAGE)
        }
    }
}

@Suppress("unused")
val htNctDownloadInternalPatch = bytecodePatch(
    name = "Save downloads to internal storage",
    description = "Saves downloaded songs, videos and lyrics to shared internal storage (/storage/emulated/0/NhacCuaTui) instead of app-private storage and requests the storage permission needed to write there.",
    default = true,
) {
    compatibleWith(HTNCT_COMPATIBILITY)
    dependsOn(htNctDownloadInternalPermissionPatch)

    execute {
        val externalStorageDirCall =
            "invoke-static {}, $ENVIRONMENT_TYPE->$EXTERNAL_STORAGE_DIR_METHOD()Ljava/io/File;"

        // Shared path builder: getFilesDir() -> getExternalStorageDirectory().
        val pathMethod = HtNctStoragePathFingerprint.matchSingle().method
        val pathFilesDirIndex = pathMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                (this as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is MethodReference &&
                        ref.definingClass == CONTEXT_TYPE &&
                        ref.name == FILES_DIR_METHOD &&
                        ref.returnType == "Ljava/io/File;"
                } == true
        }
        pathMethod.replaceInstruction(pathFilesDirIndex, externalStorageDirCall)

        // Legacy download recovery: also look in shared storage.
        val recoveryMethod = HtNctSongRecoveryFingerprint.matchSingle().method
        val recoveryFilesDirIndex = recoveryMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                (this as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is MethodReference &&
                        ref.definingClass == CONTEXT_TYPE &&
                        ref.name == FILES_DIR_METHOD &&
                        ref.returnType == "Ljava/io/File;"
                } == true
        }
        recoveryMethod.replaceInstruction(recoveryFilesDirIndex, externalStorageDirCall)

        // Request the permission that allows writing shared storage. Android
        // 11+ needs MANAGE_EXTERNAL_STORAGE; Android 10 uses the legacy
        // WRITE_EXTERNAL_STORAGE runtime grant with requestLegacyStorage.
        val requestMethod = HtNctStoragePermissionRequestFingerprint.matchSingle().method
        val permissionStringIndex = requestMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.CONST_STRING &&
                (this as? ReferenceInstruction)?.let { ins ->
                    (ins.reference as? StringReference)?.string == READ_MEDIA_AUDIO
                } == true
        }
        val permissionRegister =
            (requestMethod.implementation?.instructions?.get(permissionStringIndex) as? OneRegisterInstruction)
                ?.registerA ?: throw PatchException("Permission request string has no register.")
        requestMethod.replaceInstruction(permissionStringIndex, "sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I")
        requestMethod.addInstructions(
            permissionStringIndex + 1,
            """
                const/16 v3, 0x$ANDROID_11_SDK_HEX
                if-lt v2, v3, :nct_legacy_storage
                const-string v$permissionRegister, "$MANAGE_EXTERNAL_STORAGE"
                goto :nct_storage_permission_ready
                :nct_legacy_storage
                const-string v$permissionRegister, "$WRITE_EXTERNAL_STORAGE"
                :nct_storage_permission_ready
                nop
            """.trimIndent(),
        )

        // Skip the Android 11+ storage-note dialog: force the first note
        // preference check result true so the callback starts scanning.
        val grantedMethod = HtNctStorageGrantedFingerprint.matchSingle().method
        val noteCheckIndex = grantedMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_STATIC &&
                (this as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is MethodReference &&
                        ref.definingClass == PERMISSION_CHECK_HELPER &&
                        ref.name == PERMISSION_CHECK_METHOD &&
                        ref.returnType == "Z"
                } == true
        }
        val noteResultIndex = noteCheckIndex + 1
        val noteResultInstruction = grantedMethod.implementation?.instructions?.getOrNull(noteResultIndex)
            ?: throw PatchException("Storage note permission check has no result instruction.")
        if (noteResultInstruction.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Expected move-result after storage note permission check.")
        }
        val noteResultRegister = (noteResultInstruction as OneRegisterInstruction).registerA
        grantedMethod.replaceInstruction(noteResultIndex, BuilderInstruction11n(Opcode.CONST_4, noteResultRegister, 1))
    }
}
