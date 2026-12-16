package dev.betteronenote.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val IMAGE_PASTE_CLASS = "Ldev/betteronenote/extension/BetterImagePaste;"

private val createInputConnectionFingerprint = fingerprint {
    returns("Landroid/view/inputmethod/InputConnection;")
    parameters("Landroid/view/inputmethod/EditorInfo;")
    strings("onCreateInputConnection called")
}

private val clipboardImageMimeFingerprint = fingerprint {
    returns("Ljava/lang/String;")
    parameters("Landroid/content/ClipData;")
    strings("image/png", "image/jpeg", "image/bmp")
}

@Suppress("unused")
val enableImagePastePatch = bytecodePatch(
    name = "Enable image pasting",
    description = "Fixes Android OneNote rejecting pasted images ('This app doesn't support image insertion here') from Gboard, Samsung Keyboard, SwiftKey, system clipboard (Ctrl+V / Paste), and drag-and-drop.",
) {
    compatibleWith(ONENOTE_COMPATIBILITY)
    dependsOn(nonRootSignaturePatch, pageViewModelBridgePatch)
    extendWith("extensions/extension.mpe")

    execute {
        hookCreateInputConnection()
        hookClipboardImageMimeType()
        hookContextMenuPaste()
    }
}

private fun BytecodePatchContext.hookCreateInputConnection() {
    val method = createInputConnectionFingerprint.method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("ONMAirspacePageHostWindow.onMAMCreateInputConnection has no implementation")

    // Apply edits from highest index to lowest so earlier indices stay valid.
    val returnSites = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
        .reversed()

    if (returnSites.isEmpty()) {
        throw PatchException("Could not find return-object in onMAMCreateInputConnection")
    }

    for ((idx, reg) in returnSites) {
        method.addInstructions(
            idx,
            """
                invoke-static/range {v$reg .. v$reg}, $IMAGE_PASTE_CLASS->wrapInputConnection(Landroid/view/inputmethod/InputConnection;)Landroid/view/inputmethod/InputConnection;
                move-result-object v$reg
            """.trimIndent(),
        )
    }

    // Configure EditorInfo right after OneNote sets privateImeOptions = "inputType=DisableClipboard",
    // using the exact EditorInfo register from that instruction before R8 reuses p1 as a scratch reg.
    val privateImeIdx = instructions.indexOfFirst { insn ->
        if (insn.opcode != Opcode.IPUT_OBJECT) return@indexOfFirst false
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@indexOfFirst false
        ref.definingClass == "Landroid/view/inputmethod/EditorInfo;" && ref.name == "privateImeOptions"
    }
    if (privateImeIdx >= 0) {
        val editorInfoReg = (instructions[privateImeIdx] as TwoRegisterInstruction).registerB
        method.addInstructions(
            privateImeIdx + 1,
            "invoke-static/range {v$editorInfoReg .. v$editorInfoReg}, $IMAGE_PASTE_CLASS->configureEditorInfo(Landroid/view/inputmethod/EditorInfo;)V",
        )
    } else {
        method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $IMAGE_PASTE_CLASS->configureEditorInfo(Landroid/view/inputmethod/EditorInfo;)V",
        )
    }

    method.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $IMAGE_PASTE_CLASS->onCanvasViewActive(Landroid/view/View;)V",
    )
}

private fun BytecodePatchContext.hookClipboardImageMimeType() {
    clipboardImageMimeFingerprint.methodOrNull?.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p1}, $IMAGE_PASTE_CLASS->resolveClipboardImageFormat(Landroid/content/ClipData;)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :orig_clip_img
            return-object v0
            :orig_clip_img
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookContextMenuPaste() {
    val cmClass = runCatching {
        mutableClassDefBy("Lcom/microsoft/office/onenote/ui/canvas/views/contextmenu/ContextMenuManager;")
    }.getOrNull() ?: return

    cmClass.methods.firstOrNull {
        it.name == "isClipBoardEmpty" && it.parameterTypes.isEmpty()
    }?.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $IMAGE_PASTE_CLASS->hasImageMimeOnClipboard(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :orig_clip_empty
            const/4 v0, 0x0
            return v0
            :orig_clip_empty
            nop
        """.trimIndent(),
    )

    cmClass.methods.firstOrNull {
        it.name == "pasteFromClipboard" &&
            it.parameterTypes.map { p -> p.toString() } ==
            listOf("Lcom/microsoft/office/onenote/ui/canvas/views/contextmenu/ContextMenuManager\$InputInfoType;")
    }?.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $IMAGE_PASTE_CLASS->tryPasteExternalClipboardImage(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :orig_paste_clip
            return-void
            :orig_paste_clip
            nop
        """.trimIndent(),
    )

    cmClass.methods.firstOrNull {
        it.name == "performMenuAction" &&
            it.parameterTypes.map { p -> p.toString() } == listOf(
                "Lcom/microsoft/office/onenote/ui/canvas/views/contextmenu/ContextMenuManager\$ContextMenuOperations;",
                "Lcom/microsoft/office/onenote/ui/canvas/views/contextmenu/ContextMenuManager\$InputInfoType;",
            )
    }?.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $IMAGE_PASTE_CLASS->tryHandlePasteMenuAction(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :orig_menu_action
            return-void
            :orig_menu_action
            nop
        """.trimIndent(),
    )
}
