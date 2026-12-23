package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object DevicePostureInfoFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("DevicePostureInfo(isDesktopMode="),
        string(", isFoldable="),
    ),
)

@Suppress("unused")
val foldableTwoColumnPatch = patch(
    name = "Tin nhắn hai cột cho máy gập",
    description = "Hiển thị danh sách bên trái và nội dung chat bên phải trên máy gập/màn hình lớn. Hỗ trợ bật hai cột khi xoay ngang điện thoại và chỉnh tỉ lệ cột trong Cài đặt Aqua.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val postureMatch = DevicePostureInfoFingerprint.matchOrNull()
        if (postureMatch != null) {
            val postureClass = mutableClassDefBy(postureMatch.method.definingClass)
            val toStringInsns = postureMatch.method.implementation?.instructions?.toList().orEmpty()
            val foldableStrIdx = toStringInsns.indexOfFirst { insn ->
                insn is ReferenceInstruction && insn.reference.toString().contains(", isFoldable=")
            }
            val foldableFieldName = if (foldableStrIdx >= 0) {
                toStringInsns.drop(foldableStrIdx).firstNotNullOfOrNull { insn ->
                    if (insn.opcode == Opcode.IGET_BOOLEAN) {
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name
                    } else {
                        null
                    }
                }
            } else {
                null
            }

            // Hook DevicePostureInfo constructor so isFoldable reflects Aqua preference.
            val ctor = postureClass.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.size >= 5 &&
                    it.parameterTypes.take(5).all { t -> t == "Z" }
            }
            if (ctor != null && foldableFieldName != null) {
                val ctorInsns = ctor.implementation?.instructions?.toList().orEmpty()
                val writeIdx = ctorInsns.indexOfFirst { insn ->
                    insn.opcode == Opcode.IPUT_BOOLEAN &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == foldableFieldName
                }
                if (writeIdx >= 0) {
                    val reg = (ctorInsns[writeIdx] as OneRegisterInstruction).registerA
                    ctor.addInstructions(
                        writeIdx,
                        """
                            invoke-static {v$reg}, $FOLDABLE_LAYOUT->overrideFoldable(Z)Z
                            move-result v$reg
                        """.trimIndent(),
                    )
                }
            }
        }

        attachAquaSettings("attachFoldableTwoColumn")
    }
}
