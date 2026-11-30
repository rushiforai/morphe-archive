package app.nelsonator.patches.twitter.misc.download

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.nelsonator.patches.shared.Constants.COMPATIBILITY_X
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/nelsonator/extension/twitter/DownloadFileNameTokens;"

// piko extension classes (not obfuscated). They only exist after piko's download patches run.
private const val PIKO_MISC = "Lapp/morphe/extension/newx/misc"
private const val FILE_NAME_CLASS = "$PIKO_MISC/DownloadFileName;"
private const val POST_CONTEXT_CLASS = "$PIKO_MISC/DownloadFileName\$PostContext;"
private const val INLINE_BUTTON_CLASS = "$PIKO_MISC/InlineDownloadButton;"
private const val DOWNLOAD_ITEM_CLASS = "$PIKO_MISC/InlineDownloadButton\$DownloadItem;"
private const val NATIVE_ROUTER_CLASS = "$PIKO_MISC/NativeDownloadRouter;"
private const val MEDIA_MERGER_CLASS = "$PIKO_MISC/MediaMerger;"

@Suppress("unused")
val extendedDownloadFilenameTokensPatch = bytecodePatch(
    name = "Extended download filename tokens",
    description = "Requires piko's download patches. Adds {mediaName} (media file name) and {uploadDate} " +
        "(yyyy.MM.dd UTC) tokens to the download filename template, keeps literal text such as " +
        "brackets and spaces, and skips the _N suffix when {mediaName} is used.",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    extendWith("extensions/extension.mpe")

    // finalize runs after every patch's execute block, so piko's extension classes are merged by then.
    finalize {
        hookTokenValues()
        hookRender()
        hookMediaUrlCapture()
    }
}

private fun BytecodePatchContext.pikoClass(type: String): MutableClass =
    mutableClassDefByOrNull(type) ?: throw PatchException(
        "piko class $type not found. Apply piko's download patches in the same patching run."
    )

private fun MutableClass.method(name: String, vararg parameters: String): MutableMethod =
    methods.firstOrNull { method ->
        method.name == name && method.parameterTypes.map { it.toString() } == parameters.toList()
    } ?: throw PatchException("Method $type->$name(${parameters.joinToString("")}) not found in piko")

private fun BytecodePatchContext.hookTokenValues() {
    // PostContext.value(String): answer our tokens before piko's switch.
    pikoClass(POST_CONTEXT_CLASS).method("value", "Ljava/lang/String;").apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->tokenValue(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :piko
                return-object v0
            """,
            ExternalLabel("piko", getInstruction(0))
        )
    }

    // PostContext.isKnownToken(String): accept our tokens in template validation.
    pikoClass(POST_CONTEXT_CLASS).method("isKnownToken", "Ljava/lang/String;").apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->isExtraToken(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :piko
                return v0
            """,
            ExternalLabel("piko", getInstruction(0))
        )
    }

    // DownloadFileName.editorTokens(): show our tokens in the template editor.
    pikoClass(FILE_NAME_CLASS).method("editorTokens").apply {
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIndex < 0) throw PatchException("editorTokens return not found")
        val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
        addInstructions(
            returnIndex,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->appendEditorTokens(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """
        )
    }
}

private fun BytecodePatchContext.hookRender() {
    pikoClass(FILE_NAME_CLASS).method(
        "render",
        "Ljava/lang/String;",
        POST_CONTEXT_CLASS,
        "I",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;"
    ).apply {
        fun methodCallIndex(from: Int, name: String) = instructions.withIndex().indexOfFirst { (index, instruction) ->
            index >= from && (instruction as? ReferenceInstruction)?.reference
                .let { it is MethodReference && it.definingClass == FILE_NAME_CLASS && it.name == name }
        }

        // The whole rendered name is passed through sanitizeSegment(name, null), which replaces
        // everything outside [A-Za-z0-9._-]. Swap that one call for a filename-legal sanitizer.
        val renderTokensIndex = methodCallIndex(0, "renderTokens")
        if (renderTokensIndex < 0) throw PatchException("renderTokens call not found in render")
        val sanitizeIndex = methodCallIndex(renderTokensIndex, "sanitizeSegment")
        if (sanitizeIndex < 0) throw PatchException("Final sanitizeSegment call not found in render")
        getInstruction<FiveRegisterInstruction>(sanitizeIndex).let { call ->
            replaceInstruction(
                sanitizeIndex,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS->sanitizeFilename(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
            )
        }

        // template.contains("{mediaIndex}") decides whether "_N" is appended for multi-media posts.
        val mediaIndexStringIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                ((instruction as ReferenceInstruction).reference as StringReference).string == "{mediaIndex}"
        }
        if (mediaIndexStringIndex < 0) throw PatchException("{mediaIndex} check not found in render")
        val containsIndex = instructions.withIndex().indexOfFirst { (index, instruction) ->
            index > mediaIndexStringIndex && (instruction as? ReferenceInstruction)?.reference
                .let { it is MethodReference && it.definingClass == "Ljava/lang/String;" && it.name == "contains" }
        }
        if (containsIndex < 0) throw PatchException("{mediaIndex} contains call not found in render")
        getInstruction<FiveRegisterInstruction>(containsIndex).let { call ->
            replaceInstruction(
                containsIndex,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS->templateHasIndex(Ljava/lang/String;Ljava/lang/CharSequence;)Z"
            )
        }
    }
}

private fun BytecodePatchContext.hookMediaUrlCapture() {
    // Inline download button: DownloadItem.url is the selected media variant.
    pikoClass(INLINE_BUTTON_CLASS).methods.firstOrNull { method ->
        method.name == "enqueueDownload" && method.parameterTypes.getOrNull(1)?.toString() == DOWNLOAD_ITEM_CLASS
    }?.addInstructions(
        0,
        """
            iget-object v0, p1, $DOWNLOAD_ITEM_CLASS->url:Ljava/lang/String;
            invoke-static { v0 }, $EXTENSION_CLASS->setMediaUrl(Ljava/lang/String;)V
        """
    ) ?: throw PatchException("InlineDownloadButton.enqueueDownload(Context, DownloadItem, ...) not found")

    // Redirected native downloads: routeOrFallback(post, url, mimeType).
    pikoClass(NATIVE_ROUTER_CLASS)
        .method("routeOrFallback", "Ljava/lang/Object;", "Ljava/lang/String;", "Ljava/lang/String;")
        .addInstructions(0, "invoke-static { p1 }, $EXTENSION_CLASS->setMediaUrl(Ljava/lang/String;)V")

    // Merged images and the settings preview have no single media URL; clear any stale one.
    val clearUrl = """
        const/4 v0, 0x0
        invoke-static { v0 }, $EXTENSION_CLASS->setMediaUrl(Ljava/lang/String;)V
    """
    pikoClass(MEDIA_MERGER_CLASS).methods.firstOrNull { it.name == "performMerge" }
        ?.addInstructions(0, clearUrl)
    pikoClass(FILE_NAME_CLASS).method("preview", "Ljava/lang/String;").addInstructions(0, clearUrl)
}
