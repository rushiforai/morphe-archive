package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object ZmInCallOnCreateFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/ZmInCallActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object ZmInCallOnDestroyFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/ZmInCallActivity;",
    name = "onDestroy",
    returnType = "V",
    parameters = emptyList(),
)

private object GroupCallOnCreateFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/GroupCallActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object GroupCallOnDestroyFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/GroupCallActivity;",
    name = "onDestroy",
    returnType = "V",
    parameters = emptyList(),
)

private fun hookCallLifecycle(
    onCreate: Fingerprint,
    onDestroy: Fingerprint,
    isGroup: Boolean,
) {
    val createMatch = onCreate.matchOrNull()
    if (createMatch != null) {
        val method = createMatch.method
        val insns = method.implementation?.instructions?.toList().orEmpty()
        val lastReturn = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        val groupConst = if (isGroup) "0x1" else "0x0"
        if (lastReturn >= 0) {
            method.addInstructions(
                lastReturn,
                """
                    const/4 v0, $groupConst
                    invoke-static {p0, v0}, $CALL_RECORDER->onCallActivityCreated(Landroid/app/Activity;Z)V
                """.trimIndent(),
            )
        }
    }

    val destroyMatch = onDestroy.matchOrNull()
    if (destroyMatch != null) {
        destroyMatch.method.addInstructions(
            0,
            "invoke-static {p0}, $CALL_RECORDER->onCallActivityDestroyed(Landroid/app/Activity;)V",
        )
    }
}

@Suppress("unused")
val callRecordingPatch = patch(
    name = "Ghi âm cuộc gọi",
    description = "Ghi âm cuộc gọi thoại và nhóm (thủ công hoặc tự động), chọn AAC/Opus và mức bitrate. Tìm kiếm, nghe lại, tải về máy và xóa bản ghi trong Cài đặt Aqua.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        hookCallLifecycle(ZmInCallOnCreateFingerprint, ZmInCallOnDestroyFingerprint, isGroup = false)
        hookCallLifecycle(GroupCallOnCreateFingerprint, GroupCallOnDestroyFingerprint, isGroup = true)

        attachAquaSettings("attachCallRecording")
    }
}
