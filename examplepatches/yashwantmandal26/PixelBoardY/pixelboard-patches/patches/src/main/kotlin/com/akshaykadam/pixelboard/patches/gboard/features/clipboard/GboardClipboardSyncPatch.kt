package com.akshaykadam.pixelboard.patches.gboard.features.clipboard

import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Constants.GBOARD_18610_RELEASE
import com.akshaykadam.pixelboard.patches.shared.Constants.GBOARD_1883_RELEASE
import com.akshaykadam.pixelboard.patches.shared.BytecodePatchContext
import com.akshaykadam.pixelboard.patches.shared.ExternalLabel
import com.akshaykadam.pixelboard.patches.shared.MutableMethod
import com.akshaykadam.pixelboard.patches.shared.addInstructions
import com.akshaykadam.pixelboard.patches.shared.addInstructionsWithLabels
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import com.akshaykadam.pixelboard.patches.gboard.shared.GboardMethodTarget
import com.akshaykadam.pixelboard.patches.gboard.shared.findMutableMethodOrNull
import com.akshaykadam.pixelboard.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import com.akshaykadam.pixelboard.patches.gboard.shared.isFieldReference
import com.akshaykadam.pixelboard.patches.gboard.shared.isMethodReference
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val clipboardOnStartInputViewTargets = listOf(
    GboardMethodTarget(
        "Lfsp;", "fH", listOf("Lpho;", "Landroid/view/inputmethod/EditorInfo;", "Z", "Ljava/util/Map;", "Lojw;"), "Z",
    ),
    GboardMethodTarget(
        classType = "Lfrc;",
        name = "ft",
        parameterTypes = listOf(
            "Lpev;",
            "Landroid/view/inputmethod/EditorInfo;",
            "Z",
            "Ljava/util/Map;",
            "Lohr;",
        ),
        returnType = "Z",
    ),
    GboardMethodTarget(
        classType = "Lfml;",
        name = "ft",
        parameterTypes = listOf(
            "Loyg;",
            "Landroid/view/inputmethod/EditorInfo;",
            "Z",
            "Ljava/util/Map;",
            "Lobf;",
        ),
        returnType = "Z",
    ),
)

internal val gboardClipboardSyncPatch = bytecodePatch(
    description = "Synchronize clipboard history on input view start and import newly published screenshots promptly.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        installScreenshotClipboardObserver()
        if (packageMetadata.versionName == GBOARD_1883_RELEASE) {
            findMutableMethodOrNull(
                GboardMethodTarget("Lfqx;", "f", listOf("Landroid/view/View;", "Lfqz;", "Lrbh;"), "V"),
            )?.let(::keepImageSuggestionUntilPasteSucceeds)
            findMutableMethodOrNull(
                GboardMethodTarget("Lfdy;", "b", listOf("Ljava/lang/Object;"), "V"),
            )?.let(::keepFreshScreenshotsInRecent)
        }
        val method = clipboardOnStartInputViewTargets.firstNotNullOfOrNull { findMutableMethodOrNull(it) } ?: return@execute
        val implementation = method.implementation ?: return@execute
        val instructions = implementation.instructions
        val call = RuntimeCallId.CLIPBOARD_SYNC_RUNTIME_SYNC_ON_START_INPUT_VIEW
        if (instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
            return@execute
        }

        val igetFIndex = instructions.indexOfFirst { instruction ->
            instruction.isFieldReference("Lfsp;->f:Lfsl;") ||
                instruction.isFieldReference("Lfrc;->f:Lfqx;") ||
                instruction.isFieldReference("Lfml;->f:Lfmg;") ||
                (instruction.opcode == Opcode.IGET_OBJECT &&
                    ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name == "f")
        }
        if (igetFIndex == -1) return@execute

        val igetInstruction = instructions[igetFIndex]
        val handlerReg = if (igetInstruction is TwoRegisterInstruction) {
            "v${igetInstruction.registerA}"
        } else {
            "p4"
        }

        val syncIndex = if (packageMetadata.versionName == GBOARD_1883_RELEASE) {
            // Let ClipboardExtension bind the current editor and its suggestion helper first.
            instructions.indices.singleOrNull { instructions[it].opcode == Opcode.RETURN } ?: return@execute
        } else {
            igetFIndex + 1
        }
        method.addInstructions(syncIndex, RuntimeCallEmitter.invoke(call, handlerReg))
    }
}

internal fun keepFreshScreenshotsInRecent(method: MutableMethod) {
    val implementation = method.implementation ?: return
    if (implementation.registerCount != 15) return
    val instructions = implementation.instructions
    val screenshotHandler = instructions.indices.singleOrNull {
        instructions[it].isFieldReference("Lfsk;->a:Lfsl;") &&
            (instructions[it] as? TwoRegisterInstruction)?.registerA == 13
    } ?: return
    val listenerIndex = instructions.indices.firstOrNull { index ->
        index > screenshotHandler && instructions[index].isMethodReference("Lfte;->c(Lfqz;)V")
    } ?: return
    val persistIndex = instructions.indices.singleOrNull {
        instructions[it].isMethodReference("Lfsl;->j(Lfqz;)V")
    } ?: return
    val observerCheck = instructions.getOrNull(screenshotHandler + 2) as? BuilderOffsetInstruction ?: return
    if (observerCheck.opcode != Opcode.IF_EQZ ||
        !instructions[screenshotHandler + 1].isFieldReference("Lfsl;->p:Landroid/database/ContentObserver;") ||
        screenshotHandler + 2 >= listenerIndex || listenerIndex >= persistIndex
    ) return
    val clearPinned = "Lfqz;->k(Z)V"
    if (instructions.subList(screenshotHandler + 3, listenerIndex).any { it.isMethodReference(clearPinned) }) return

    // This branch receives a fresh screenshot from the native observer. Clear the pin bit
    // before sharing it with either clipboard UI listeners or the normal history writer.
    method.addInstructions(screenshotHandler + 3, """
        const/4 v0, 0x0
        invoke-virtual {v14, v0}, $clearPinned
    """.trimIndent())
}

internal fun keepImageSuggestionUntilPasteSucceeds(method: MutableMethod) {
    val implementation = method.implementation ?: return
    val instructions = implementation.instructions
    if (implementation.registerCount != 11) return
    val dismissals = instructions.indices.filter {
        instructions[it].isMethodReference("Lfqx;->d(I)V")
    }
    val commit = instructions.indices.singleOrNull {
        instructions[it].isMethodReference(
            "Lftd;->i(Ljava/util/function/Function;Landroid/content/Context;" +
                "Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lj\$/time/Instant;Lqhw;)Z",
        )
    } ?: return
    val returnIndex = instructions.indices.singleOrNull { instructions[it].opcode == Opcode.RETURN_VOID } ?: return
    if (dismissals.size != 2 || dismissals.any { it >= commit } ||
        instructions.getOrNull(commit + 1)?.isMethodReference("Lj\$/time/Instant;->toEpochMilli()J") != true
    ) return

    // Keep the chip and timestamp on rejection. A subsequent tap can use the ready editor.
    method.addInstructionsWithLabels(
        commit + 1,
        """
            move-result v2
            if-eqz v2, :paste_rejected
            const/4 v2, 0x1
            invoke-virtual {p0, v2}, Lfqx;->d(I)V
        """.trimIndent(),
        ExternalLabel("paste_rejected", instructions[returnIndex]),
    )
    dismissals.asReversed().forEach(implementation::removeInstruction)
}

private data class ScreenshotObserverTargets(
    val handler: String,
    val importer: String,
    val start: String,
    val stop: String,
)

private fun BytecodePatchContext.installScreenshotClipboardObserver() {
    val version = packageMetadata.versionName
    val (handler, importerOwner, startName, stopName) = when (version) {
        GBOARD_1883_RELEASE -> ScreenshotObserverTargets("Lfsl;", "Lffi;", "v", "s")
        GBOARD_18610_RELEASE -> ScreenshotObserverTargets("Ljbn;", "Lipj;", "q", "n")
        else -> ScreenshotObserverTargets("Lfok;", "Lfch;", "q", "n")
    }
    val stopReceiver = if (version == GBOARD_1883_RELEASE || version == GBOARD_18610_RELEASE) 5 else 4
    val observerField = "$handler->p:Landroid/database/ContentObserver;"
    val is1883 = version == GBOARD_1883_RELEASE
    val importScratch = when (version) {
        // v2 holds the native clipboard entity type in 18.8.3. The stock guard's
        // v4 is dead on both paths and is overwritten when the timestamp is loaded.
        GBOARD_1883_RELEASE -> "v4"
        GBOARD_18610_RELEASE -> "v2"
        else -> "v1"
    }
    val contextField = "$handler->${if (is1883) "b" else "c"}:Landroid/content/Context;"
    val importUri = if (is1883) "v9" else "v4"
    val importName = if (is1883) "v1" else "p0"
    val importNameRegister = if (is1883) 1 else 13
    val importRegisterCount = if (is1883) 10 else 14
    val startMethod = findMutableMethodOrNull(GboardMethodTarget(handler, startName, listOf("Z"), "V")) ?: return
    val stopMethod = findMutableMethodOrNull(GboardMethodTarget(handler, stopName, emptyList(), "V")) ?: return
    val importMethod = findMutableMethodOrNull(
        GboardMethodTarget(importerOwner, "call", emptyList(), "Ljava/lang/Object;"),
    ) ?: return

    val start = startMethod.implementation ?: return
    val stop = stopMethod.implementation ?: return
    val importer = importMethod.implementation ?: return
    if (start.registerCount != 8 || stop.registerCount != stopReceiver + 1 || importer.registerCount != importRegisterCount) return

    val startIndex = start.instructions.indexOfFirst {
        it.isFieldReference(observerField) && it.opcode == Opcode.IPUT_OBJECT &&
            (it as? TwoRegisterInstruction)?.registerA == 7 && it.registerB == 6
    }
    val stopIndex = stop.instructions.indexOfFirst {
        it.isFieldReference(observerField) && it.opcode == Opcode.IPUT_OBJECT &&
            (it as? TwoRegisterInstruction)?.registerA == 1 && it.registerB == stopReceiver
    }
    val importIndex = importer.instructions.indexOfFirst {
        it.isFieldReference("$handler->q:Ljava/lang/String;") && it.opcode == Opcode.IPUT_OBJECT &&
            (it as? TwoRegisterInstruction)?.registerA == importNameRegister && it.registerB == 0
    }
    if (startIndex < 0 || stopIndex < 0 || importIndex < 1) return
    val existingGuard = importer.instructions[importIndex - 1] as? BuilderOffsetInstruction ?: return
    if (existingGuard.opcode != Opcode.IF_NEZ) return
    val skipImport = importer.instructions.getOrNull(existingGuard.target.location.index) ?: return
    if (skipImport.opcode != Opcode.RETURN_OBJECT) return

    val startCall = RuntimeCallId.SCREENSHOT_CLIPBOARD_START_WATCHING
    if (start.instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(startCall).reference) }) return
    startMethod.addInstructions(
        startIndex + 1,
        """
            iget-object v2, p0, $contextField
            ${RuntimeCallEmitter.invoke(startCall, "v2, p1")}
        """.trimIndent(),
    )
    stopMethod.addInstructions(
        stopIndex + 1,
        RuntimeCallEmitter.invoke(RuntimeCallId.SCREENSHOT_CLIPBOARD_STOP_WATCHING, "v0"),
    )
    importMethod.addInstructionsWithLabels(
        importIndex,
        """
            iget-object $importScratch, v0, $contextField
            ${RuntimeCallEmitter.invoke(RuntimeCallId.SCREENSHOT_CLIPBOARD_SHOULD_IMPORT, "$importScratch, $importUri, $importName")}
            move-result $importScratch
            if-eqz $importScratch, :pixelboard_skip_screenshot
        """.trimIndent(),
        ExternalLabel("pixelboard_skip_screenshot", skipImport),
    )
    if (is1883) {
        useOwnedScreenshotUri(importMethod)
    }
}

internal fun useOwnedScreenshotUri(method: MutableMethod) {
    val implementation = method.implementation ?: return
    if (implementation.registerCount != 10) return
    val instructions = implementation.instructions
    val copyImage = "Lfsr;->b(Landroid/content/Context;Landroid/net/Uri;JLjava/lang/String;)Landroid/net/Uri;"
    if (instructions.any { it.isMethodReference(copyImage) }) return
    val mimeIndex = instructions.indices.singleOrNull {
        instructions[it].isMethodReference("Lfsr;->g(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;")
    } ?: return
    val mimeResult = instructions.getOrNull(mimeIndex + 1) as? OneRegisterInstruction ?: return
    val resume = instructions.getOrNull(mimeIndex + 2) ?: return
    val setUri = instructions.singleOrNull {
        it.isMethodReference("Lfqy;->g(Landroid/net/Uri;)V")
    } as? FiveRegisterInstruction ?: return
    if (mimeResult.opcode != Opcode.MOVE_RESULT_OBJECT || mimeResult.registerA != 6 ||
        !resume.isFieldReference("Lfqz;->a:Lfqz;") || setUri.registerD != 9
    ) return

    // Use the same bounded, lossless FileProvider copy used by regular clipboard images.
    // This importer runs on Gboard's worker. If the copy fails, keep the original MediaStore URI.
    method.addInstructionsWithLabels(
        mimeIndex + 2,
        """
            invoke-static {v6}, Lsld;->b(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v7
            invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v8
            if-nez v8, :use_original_uri
            iget-object v8, v0, Lfsl;->b:Landroid/content/Context;
            invoke-static {v8, v9, v4, v5, v7}, $copyImage
            move-result-object v7
            if-eqz v7, :use_original_uri
            move-object v9, v7
        """.trimIndent(),
        ExternalLabel("use_original_uri", resume),
    )
}
