package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Remove photo metadata (issue 117). Every photo Zalo sends as a photo is first copied or compressed into Zalo's
// own cache. That copy is cleaned right before the upload starts, whatever way it was made.
private const val PHOTO_PRIVACY = "Lapp/template/extension/zalo/photo/PhotoPrivacy;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val START_UPLOAD = "[doNativeUpload] Start native upload"

/** `x3s.c(n4s)`: prepares the file of one upload item, then hands it to the native uploader. */
private object StartUploadFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string(START_UPLOAD), string("[uploadNative] Error %s")),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

@Suppress("unused")
val removePhotoMetadataPatch = patch(
    name = "Remove photo metadata",
    description = "Removes location, device, time and motion photo video from photos before Zalo sends them. The " +
        "image itself is not changed. Photos sent as files are left alone.",
    default = true,
) {
    category("Privacy & security")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.REMOVE_PHOTO_METADATA)

        check(StartUploadFingerprint.matchAll(1..1).size == 1)
        val startUpload = StartUploadFingerprint.method
        val item = startUpload.parameterTypes.single().toString()
        val instructions = startUpload.implementation!!.instructions.toList()
        val start = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == START_UPLOAD
        }

        // const-string vA; invoke-static {vA}; iget-object vB, vB; const-string vC; iget-object vD, item, type.
        // vA is done after the call, and vC and vD are only written later, so all three are free in between.
        check(listOf(Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.IGET_OBJECT, Opcode.CONST_STRING, Opcode.IGET_OBJECT)
            == instructions.subList(start, start + 5).map { it.opcode }) { "Remove photo metadata: upload start changed" }
        val typeRead = instructions[start + 4]
        val type = (typeRead as ReferenceInstruction).reference as FieldReference
        check(type.definingClass == item) { "Remove photo metadata: upload type not found" }
        val itemRegister = (typeRead as TwoRegisterInstruction).registerB
        val free = listOf(start, start + 3, start + 4).map { (instructions[it] as OneRegisterInstruction).registerA }
        check(free.distinct().size == 3 && itemRegister !in free && (free + itemRegister).all { it < 16 }) {
            "Remove photo metadata: no free registers"
        }
        val (typeRegister, source, copy) = free
        val arguments = "{v$typeRegister, v$source, v$copy}"
        // d: the user's file. g: Zalo's copy. n: the smaller second copy of an HD photo, if any.
        startUpload.addInstructions(start + 2, """
            iget-object v$typeRegister, v$itemRegister, $item->${type.name}:${type.type}
            iget-object v$source, v$itemRegister, $item->d:$STRING_TYPE
            iget-object v$copy, v$itemRegister, $item->g:$STRING_TYPE
            invoke-static $arguments, $PHOTO_PRIVACY->clean(Ljava/lang/Object;$STRING_TYPE$STRING_TYPE)V
            iget-object v$copy, v$itemRegister, $item->n:$STRING_TYPE
            invoke-static $arguments, $PHOTO_PRIVACY->clean(Ljava/lang/Object;$STRING_TYPE$STRING_TYPE)V
        """.trimIndent())

        // r(): whether the server may answer with an earlier upload of the same photo. e: address of a forwarded one.
        val mayReuse = mutableClassDefBy(item).methods.single {
            it.name == "r" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
        check(mayReuse.implementation!!.registerCount >= 3) { "Remove photo metadata: reuse check has no free register" }
        mayReuse.addInstructionsWithLabels(0, """
            iget-object v0, p0, $item->${type.name}:${type.type}
            iget-object v1, p0, $item->e:$STRING_TYPE
            invoke-static {v0, v1}, $PHOTO_PRIVACY->mustUpload(Ljava/lang/Object;$STRING_TYPE)Z
            move-result v0
            if-eqz v0, :nezumi_may_reuse
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("nezumi_may_reuse", mayReuse.getInstruction(0)))

        registerHooks(PatchId.REMOVE_PHOTO_METADATA, startUpload, mayReuse)
        attachNezumiSettings("attachRemovePhotoMetadata")
    }
}
