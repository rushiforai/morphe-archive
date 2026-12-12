package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Export chat history (issue 85, part C). Everything runs in the extension: a "Export chat" row in the ChatInfo
// list (shared rows hook) starts the system "save as" picker and streams the chat's locally stored messages,
// read with reflection from Zalo's message DAO (`s17.b()` -> `u17.S(fromIndex, loadSize, fromLast, threadId)`),
// to a .zip with index.html and the photos found on the device. Own hooks: the foreground activity tracker the
// picker needs, and `ExportBridge.photoPath`, which calls the message's local media path `h04.S0(TRUE)` (types
// 3, 4 and 31), resolved from the download dispatch fingerprint shared with Chat File Keeper.
// Evidence: analysis/zalo-26.11.01/notes/issue-85-spec.md, u17.S / h04.p / h04.S0 (Zalo 26.11.01 names yv6.T / vv3.p / vv3.S0; 26.12.01 ported).
@Suppress("unused")
val exportChatHistoryPatch = patch(
    name = "Export chat history",
    description = "Adds an Export chat row to chat info that saves the messages and photos stored on this " +
        "device as a ZIP file with a chat-style HTML page.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(chatInfoRowsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.EXPORT_CHAT_HISTORY)

        // Foreground activity tracking, after everything else in attachBaseContext (runs in every process).
        val attach = mainApplicationAttachBaseContext()
        val attachReturn = attach.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(attachReturn > attachBaseContextSuperIndex(attach))
        attach.addInstructions(attachReturn, "invoke-static {p0}, $EXPORT_CHAT_HOOKS->install(Landroid/content/Context;)V")
        registerTouched(PatchId.EXPORT_CHAT_HISTORY, attach)

        // Local path of a photo message: h04.S0(Boolean.TRUE), the path Zalo's download dispatch checks and writes.
        val pathMethod = (MediaDownloadDispatchFingerprint.instructionMatches[2].instruction as ReferenceInstruction)
            .reference as MethodReference
        check(pathMethod.definingClass == MediaDownloadDispatchFingerprint.method.definingClass) { "S0 is not on the message class" }
        val pathRef = "${pathMethod.definingClass}->${pathMethod.name}(${pathMethod.parameterTypes.joinToString("")})${pathMethod.returnType}"
        rewriteBridge("photoPath", 1, """
            check-cast p0, ${pathMethod.definingClass}
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual {p0, v0}, $pathRef
            move-result-object v0
            return-object v0
        """, EXPORT_BRIDGE)

        // "Export chat" row in the conversation's ChatInfo list (shared rows hook).
        registerChatInfoRowFeature(PatchId.EXPORT_CHAT_HISTORY, EXPORT_CHAT_ROW)
    }
}
