package dev.betteronenote.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WORKSPACE_CLASS = "Ldev/betteronenote/extension/BetterWorkspace;"
private const val BRIDGE_CLASS = "Ldev/betteronenote/extension/BetterPageBridge;"
private const val CANVAS_CLASS = "Ldev/betteronenote/extension/BetterCanvas;"
private const val RIBBON_CLASS = "Ldev/betteronenote/extension/BetterRibbon;"
private const val CHROME_CLASS = "Ldev/betteronenote/extension/BetterChrome;"

private val activeDigitizerFingerprint = fingerprint {
    returns("Z")
    parameters()
    custom { method, classDef ->
        classDef.type.startsWith("Lcom/microsoft/office/onenote/ui/canvas/") &&
            classDef.interfaces.contains("Lcom/microsoft/office/onenote/ui/canvas/IONMInkToolbarCallbacks;") &&
            method.implementation?.instructions?.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "ActiveDigitizerInking"
            } == true &&
            method.implementation?.instructions?.none { insn ->
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "FingerInking"
            } == true
    }
}

private val tabSelectFingerprint = fingerprint {
    returns("V")
    parameters()
    strings("Tab not attached to a TabLayout")
}

private val canvasTextFormatFingerprint = fingerprint {
    returns("V")
    parameters("Lcom/microsoft/office/onenote/objectmodel/ONMTextFormatProperties;")
    custom { _, classDef ->
        classDef.type.startsWith("Lcom/microsoft/office/onenote/ui/canvas/") &&
            classDef.interfaces.contains("Lcom/microsoft/office/onenote/ui/canvas/IONMEditModeMonitor;")
    }
}

private val keyShortcutFingerprint = fingerprint {
    returns("Z")
    parameters("Landroid/view/KeyEvent;")
    custom { method, classDef ->
        classDef.type == "Lcom/microsoft/office/onenote/ui/canvas/views/ONMAirspacePageHostWindow;" &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.name == "editHyperlink" || ref?.name == "onUndoRedoRequest"
            } == true
    }
}

private val pageCreateTelemetryFingerprint = fingerprint {
    returns("V")
    parameters()
    strings("onPageCreateCompleted onPageCreated() callback has come, waiting for onSnapshotPublish() to arrive")
}

internal val pageViewModelBridgePatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val vmClass = mutableClassDefBy("Lcom/microsoft/office/onenote/ui/canvas/views/ONMPageViewModel;")
        val setAppModel = vmClass.methods.firstOrNull {
            it.name == "setAppModel" && it.parameterTypes.map { p -> p.toString() } == listOf("J", "J")
        } ?: throw PatchException("ONMPageViewModel.setAppModel not found")

        setAppModel.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $BRIDGE_CLASS->onPageViewModelReady(Ljava/lang/Object;)V",
        )
    }
}

@Suppress("unused")
val tabletStudioPatch = bytecodePatch(
    name = "BetterOneNote Tablet Studio",
    description = "iPadOS-style Liquid Glass top tab pill & floating tool pill, full table editing, customizable/reorderable pens & highlighters, hardware Ctrl+B/I/U shortcuts, live sync status indicator, non-blocking floating progress pill, sharper PDF printouts, and cohesive chrome.",
) {
    compatibleWith(ONENOTE_COMPATIBILITY)
    dependsOn(nonRootSignaturePatch, fixCursorJumpPatch, pageViewModelBridgePatch)
    extendWith("extensions/extension.mpe")

    execute {
        hookApplicationInit()
        hookFormattingCallbacks()
        hookKeyboardShortcuts()
        hookSyncCallbacks()
        hookProgressPill()
        hookPdfPrintoutResolution()
        hookStylusOnlyDrawing()
        hookRibbonPopups()
        hookDialogs()
        guardNewPageTelemetryCrash()
        bakeTabSelectMethodName()
    }
}

private fun BytecodePatchContext.hookKeyboardShortcuts() {
    keyShortcutFingerprint.methodOrNull?.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p1}, $BRIDGE_CLASS->handleKeyboardShortcut(Landroid/view/KeyEvent;)Z
            move-result v0
            if-eqz v0, :orig_key_shortcut
            return v0
            :orig_key_shortcut
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookSyncCallbacks() {
    val hostCls = runCatching {
        mutableClassDefBy("Lcom/microsoft/office/onenote/ui/ONMUIAppModelHost;")
    }.getOrNull() ?: return

    hostCls.methods.firstOrNull {
        it.name == "onNotebookSyncStarted" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
    }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onSyncStarted()V")

    hostCls.methods.firstOrNull {
        it.name == "onNotebookSyncCompleted" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
    }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onSyncCompleted()V")

    hostCls.methods.firstOrNull {
        it.name == "onSyncErrorDataAvailable" && it.parameterTypes.size == 2
    }?.addInstructions(
        0,
        "invoke-static/range {p1 .. p2}, $BRIDGE_CLASS->onSyncErrorDataAvailable([Ljava/lang/Object;Ljava/lang/String;)V",
    )

    hostCls.methods.firstOrNull {
        it.name == "onDirtySave" && it.parameterTypes.isEmpty()
    }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onDirtySave()V")

    hostCls.methods.firstOrNull {
        it.name == "refreshFontsListUI" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/List;")
    }?.addInstructions(0, "invoke-static/range {p1 .. p1}, $BRIDGE_CLASS->onFontsListRefreshed(Ljava/util/List;)V")

    val icCls = runCatching {
        mutableClassDefBy("Lcom/microsoft/office/onenote/ui/canvas/views/canvashost/OMInputConnection;")
    }.getOrNull()
    if (icCls != null) {
        icCls.methods.firstOrNull {
            it.name == "commitText" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/CharSequence;", "I")
        }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onLocalEdit()V")

        icCls.methods.firstOrNull {
            it.name == "setComposingText" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/CharSequence;", "I")
        }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onLocalEdit()V")

        icCls.methods.firstOrNull {
            it.name == "deleteSurroundingText" && it.parameterTypes.map { p -> p.toString() } == listOf("I", "I")
        }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onLocalEdit()V")

        icCls.methods.firstOrNull {
            it.name == "sendKeyEvent" && it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/KeyEvent;")
        }?.addInstructions(0, "invoke-static/range {p1 .. p1}, $BRIDGE_CLASS->onKeyEdit(Landroid/view/KeyEvent;)V")
    }
}

private fun BytecodePatchContext.hookProgressPill() {
    val dmCls = runCatching {
        mutableClassDefBy("Lcom/microsoft/office/onenote/ui/ONMDialogManager;")
    }.getOrNull() ?: return

    dmCls.methods.firstOrNull {
        it.name == "ShowProgressDialogUI" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Z", "Z", "Z")
    }?.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p4}, $CHROME_CLASS->showProgressPill(Ljava/lang/Object;Ljava/lang/String;ZZZ)Z
            move-result v0
            if-eqz v0, :orig_show_progress
            return-void
            :orig_show_progress
            nop
        """.trimIndent(),
    )

    dmCls.methods.firstOrNull {
        it.name == "SetProgressDialogTitleUI" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
    }?.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p1}, $CHROME_CLASS->updateProgressPill(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :orig_update_progress
            return-void
            :orig_update_progress
            nop
        """.trimIndent(),
    )

    dmCls.methods.firstOrNull {
        it.name == "HideProgressDialogUI" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Z")
    }?.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $CHROME_CLASS->hideProgressPill(Ljava/lang/Object;Z)Z
            move-result v0
            if-eqz v0, :orig_hide_progress
            return-void
            :orig_hide_progress
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookDialogs() {
    val targetPrefixes = listOf(
        "Lcom/microsoft/office/onenote/ui/navigation/",
        "Lcom/microsoft/office/onenote/ui/canvas/",
    )
    val dialogTypes = setOf(
        "Landroid/app/Dialog;",
        "Landroid/app/AlertDialog;",
        "Landroidx/appcompat/app/AlertDialog;",
    )
    val classes = mutableListOf<String>()
    classDefForEach { cls ->
        if (targetPrefixes.any { cls.type.startsWith(it) }) {
            classes.add(cls.type)
        }
    }
    for (type in classes) {
        val mClass = mutableClassDefBy(type)
        for (method in mClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val insertPoints = mutableListOf<Pair<Int, Int>>()
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.name != "show" || ref.parameterTypes.isNotEmpty() || ref.definingClass !in dialogTypes) continue
                val reg = when (insn) {
                    is FiveRegisterInstruction -> insn.registerC
                    is RegisterRangeInstruction -> insn.startRegister
                    else -> continue
                }
                insertPoints.add(i to reg)
            }
            for ((idx, reg) in insertPoints.asReversed()) {
                method.addInstructions(
                    idx,
                    "invoke-static/range {v$reg .. v$reg}, $CHROME_CLASS->styleDialogBeforeShow(Landroid/app/Dialog;)V",
                )
            }
        }
    }
}

private fun BytecodePatchContext.guardNewPageTelemetryCrash() {
    // ONMCanvasPageOpenTracker.e() only logs a debug line and calls telemetry.a.k(),
    // which throws NPE when newPage() is invoked from our ribbon without a navigation bundle.
    pageCreateTelemetryFingerprint.methodOrNull?.addInstructions(0, "return-void")
}

private fun BytecodePatchContext.bakeTabSelectMethodName() {
    val selectName = tabSelectFingerprint.methodOrNull?.name ?: return
    val ribbonCls = mutableClassDefBy(RIBBON_CLASS)
    val getter = ribbonCls.methods.firstOrNull { it.name == "tabSelectMethodName" } ?: return
    getter.addInstructions(
        0,
        """
            const-string v0, "$selectName"
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookApplicationInit() {
    val appClass = mutableClassDefBy("Lcom/microsoft/office/onenote/ui/ONMApplication;")
    val attach = appClass.methods.firstOrNull {
        it.name == "attachBaseContext" && it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;")
    } ?: throw PatchException("ONMApplication.attachBaseContext not found")

    val superIdx = attach.instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "attachBaseContext"
    }
    if (superIdx < 0) {
        throw PatchException("Could not find super.attachBaseContext call in ONMApplication")
    }
    attach.addInstructions(
        superIdx + 1,
        "invoke-static/range {p0 .. p0}, $WORKSPACE_CLASS->init(Landroid/app/Application;)V",
    )
}

private fun BytecodePatchContext.hookFormattingCallbacks() {
    val cbClass = mutableClassDefBy("Lcom/microsoft/office/onenote/ui/canvas/views/ONMPageViewCallbacks;")
    val onFmt = cbClass.methods.firstOrNull {
        it.name == "onFormattingChanged" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/microsoft/office/onenote/objectmodel/ONMFormatProperties;")
    }
    onFmt?.addInstructions(
        0,
        "invoke-static/range {p1 .. p1}, $BRIDGE_CLASS->onFormattingChanged(Ljava/lang/Object;)V",
    )

    val onTextFmt = cbClass.methods.firstOrNull {
        it.name == "onTextFormattingChanged" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;", "I", "I", "I", "I")
    }
    onTextFmt?.addInstructions(
        0,
        "invoke-static/range {p1 .. p6}, $BRIDGE_CLASS->onTextFormattingFlags(Ljava/lang/String;Ljava/lang/String;IIII)V",
    )

    canvasTextFormatFingerprint.methodOrNull?.addInstructions(
        0,
        "invoke-static/range {p1 .. p1}, $BRIDGE_CLASS->onTextFormattingChanged(Ljava/lang/Object;)V",
    )

    cbClass.methods.firstOrNull {
        it.name == "onUndoRedoActionAvailabilityChanged" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Z", "Z")
    }?.addInstructions(
        0,
        "invoke-static/range {p1 .. p2}, $BRIDGE_CLASS->onUndoRedoChanged(ZZ)V",
    )

    cbClass.methods.firstOrNull {
        it.name == "onBeforePageChange" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
    }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onPageTransition()V")

    cbClass.methods.firstOrNull {
        it.name == "onAfterPageChange" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Z")
    }?.addInstructions(0, "invoke-static {}, $BRIDGE_CLASS->onPageTransition()V")
}

private fun BytecodePatchContext.hookPdfPrintoutResolution() {
    val pdfClass = runCatching {
        mutableClassDefBy("Lcom/microsoft/office/onenote/ui/canvas/ONMPdfToBitmapRenderer;")
    }.getOrNull() ?: return

    val renderMethod = pdfClass.methods.firstOrNull {
        it.name == "renderPdfPageAsBitmap" && it.parameterTypes.map { p -> p.toString() } == listOf("I", "F")
    } ?: return

    renderMethod.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p2}, $CANVAS_CLASS->adjustPdfScale(Ljava/lang/Object;IF)F
            move-result p2
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookStylusOnlyDrawing() {
    val hostClass = runCatching {
        mutableClassDefBy("Lcom/microsoft/office/onenote/ui/canvas/views/ONMAirspacePageHostWindow;")
    }.getOrNull() ?: return

    val intercept = hostClass.methods.firstOrNull {
        it.name == "onInterceptTouchEvent" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/MotionEvent;")
    } ?: return

    val returnIndices = intercept.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN }
        .map { it.index }
        .reversed()
    for (idx in returnIndices) {
        intercept.addInstructions(
            idx,
            "invoke-static {}, $CANVAS_CLASS->afterInterceptTouch()V",
        )
    }
    intercept.addInstructions(
        0,
        "invoke-static/range {p1 .. p1}, $CANVAS_CLASS->beforeInterceptTouch(Landroid/view/MotionEvent;)V",
    )

    activeDigitizerFingerprint.methodOrNull?.addInstructions(
        0,
        """
            invoke-static {}, $CANVAS_CLASS->forceStylusOnlyPan()Z
            move-result v0
            if-eqz v0, :orig_active_digitizer
            return v0
            :orig_active_digitizer
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookRibbonPopups() {
    val widgetPrefix = "Lcom/microsoft/office/onenote/ui/canvas/widgets/"
    val targetParamSets = setOf(
        listOf("Landroid/view/View;"),
        listOf("Landroid/view/View;", "I", "I"),
        listOf("Landroid/view/View;", "I", "I", "I"),
    )

    val widgetClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(widgetPrefix)) {
            widgetClasses.add(cls.type)
        }
    }

    for (type in widgetClasses) {
        val mClass = mutableClassDefBy(type)
        for (method in mClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/widget/PopupWindow;" || ref.name != "showAsDropDown") continue
                val params = ref.parameterTypes.map { it.toString() }
                if (params !in targetParamSets) continue

                val staticParams = "Landroid/widget/PopupWindow;" + params.joinToString("")
                val smali = if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction) {
                    val start = insn.startRegister
                    val end = start + insn.registerCount - 1
                    "invoke-static/range {v$start .. v$end}, $RIBBON_CLASS->showAsDropDown($staticParams)V"
                } else if (insn is FiveRegisterInstruction) {
                    val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                        .take(insn.registerCount)
                        .joinToString(", ") { "v$it" }
                    "invoke-static {$regs}, $RIBBON_CLASS->showAsDropDown($staticParams)V"
                } else {
                    continue
                }
                method.replaceInstruction(i, smali)
            }
        }
    }
}
