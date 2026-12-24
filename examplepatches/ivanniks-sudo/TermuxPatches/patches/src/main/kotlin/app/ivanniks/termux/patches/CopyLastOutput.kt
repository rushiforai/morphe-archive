package app.ivanniks.termux.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val E = "Lcom/termux/terminal/TerminalEmulator;"
private const val B = "Lcom/termux/terminal/TerminalBuffer;"
private const val S = "Lcom/termux/terminal/TerminalSession;"
private const val A = "Lcom/termux/app/TermuxActivity;"
private const val K = "Lcom/termux/app/extrakeys/TermuxTerminalExtraKeys;"
private const val SC = "Lcom/termux/app/TermuxTerminalSessionActivityClient;"
private const val STR = "Ljava/lang/String;"

internal fun addLastOutputTracking() {
    val clazz = mutableClassDefBy(E)
    fun field(name: String, type: String) {
        require(clazz.fields.none { it.name == name })
        clazz.fields.add(ImmutableField(E, name, type, AccessFlags.PUBLIC.value, null, emptySet(), emptySet()).toMutable())
    }
    field("mCopyPending", "I") // 0 idle; 1 collecting; 2 invalidated
    field("mCopyStartRow", "I")
    field("mCopyStartCol", "I")
    field("mCopyLastResult", STR)
    clazz.addMethod(
        name = "invalidateCopyPending",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = "V",
        parameters = emptyList(),
        smali = """
            iget v0, p0, $E->mCopyPending:I
            if-eqz v0, :done
            const/4 v0, 0x2
            iput v0, p0, $E->mCopyPending:I
            :done
            return-void
        """.trimIndent()
    )
    clazz.addMethod(
        name = "advanceCopyPendingScroll",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = "V",
        parameters = emptyList(),
        smali = """
            iget v0, p0, $E->mCopyPending:I
            const/4 v1, 0x1
            if-ne v0, v1, :done
            iget-object v0, p0, $E->mScreen:$B
            iget-object v1, p0, $E->mMainBuffer:$B
            if-ne v0, v1, :invalid
            iget v0, p0, $E->mTopMargin:I
            if-nez v0, :invalid
            iget v0, p0, $E->mLeftMargin:I
            if-nez v0, :invalid
            iget v0, p0, $E->mBottomMargin:I
            iget v1, p0, $E->mRows:I
            if-ne v0, v1, :invalid
            iget v0, p0, $E->mRightMargin:I
            iget v1, p0, $E->mColumns:I
            if-ne v0, v1, :invalid
            iget v0, p0, $E->mCopyStartRow:I
            add-int/lit8 v0, v0, -0x1
            iput v0, p0, $E->mCopyStartRow:I
            goto :done
            :invalid
            invoke-virtual {p0}, $E->invalidateCopyPending()V
            :done
            return-void
        """.trimIndent()
    )
    clazz.addMethod(
        name = "handleCopyCommandMark",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = "V",
        parameters = listOf(STR),
        smali = """
            const-string v0, "C"
            invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :start
            const-string v0, "C;"
            invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-nez v0, :start
            const-string v0, "D"
            invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :finish
            const-string v0, "D;"
            invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-nez v0, :finish
            # A is also a prompt boundary for shells that omit D.
            const-string v0, "A"
            invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :finish
            goto :done
            :start
            iget-object v0, p0, $E->mScreen:$B
            iget-object v1, p0, $E->mMainBuffer:$B
            if-ne v0, v1, :bad_start
            iget v0, p0, $E->mCursorRow:I
            iput v0, p0, $E->mCopyStartRow:I
            iget v0, p0, $E->mCursorCol:I
            iput v0, p0, $E->mCopyStartCol:I
            const/4 v0, 0x1
            iput v0, p0, $E->mCopyPending:I
            goto :done
            :bad_start
            const/4 v0, 0x2
            iput v0, p0, $E->mCopyPending:I
            goto :done
            :finish
            invoke-virtual {p0}, $E->finishCopyCommand()V
            :done
            return-void
        """.trimIndent()
    )
    clazz.addMethod(
        name = "finishCopyCommand",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = "V",
        parameters = emptyList(),
        smali = """
            iget v0, p0, $E->mCopyPending:I
            if-eqz v0, :done
            const/4 v1, 0x0
            iput v1, p0, $E->mCopyPending:I
            const/4 v1, 0x1
            if-ne v0, v1, :unavailable
            iget-object v2, p0, $E->mScreen:$B
            iget-object v0, p0, $E->mMainBuffer:$B
            if-ne v2, v0, :unavailable

            iget v3, p0, $E->mCopyStartCol:I
            iget v4, p0, $E->mCopyStartRow:I
            iget v0, v2, $B->mActiveTranscriptRows:I
            neg-int v0, v0
            if-lt v4, v0, :unavailable

            iget v5, p0, $E->mCursorCol:I
            iget v6, p0, $E->mCursorRow:I
            if-lt v6, v4, :unavailable
            iget-boolean v0, p0, $E->mAboutToAutoWrap:Z
            if-eqz v0, :check_empty
            add-int/lit8 v5, v5, 0x1
            :check_empty
            if-ne v6, v4, :end_column
            if-lt v5, v3, :unavailable
            if-ne v5, v3, :end_column
            const-string v0, ""
            iput-object v0, p0, $E->mCopyLastResult:$STR
            goto :done

            :end_column
            # getSelectedText uses inclusive end column/row, while mark is exclusive.
            const/4 v9, 0x0
            if-nez v5, :inclusive
            add-int/lit8 v6, v6, -0x1
            iget v5, v2, $B->mColumns:I
            const/4 v9, 0x1
            :inclusive
            add-int/lit8 v5, v5, -0x1
            const/4 v7, 0x1
            const/4 v8, 0x0
            invoke-virtual/range {v2 .. v8}, $B->getSelectedText(IIIIZZ)$STR
            move-result-object v0
            if-eqz v0, :unavailable
            if-eqz v9, :limit
            const-string v1, "\n"
            invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            :limit
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v1
            const v2, 350000
            if-gt v1, v2, :unavailable
            iput-object v0, p0, $E->mCopyLastResult:$STR
            goto :done
            :unavailable
            const/4 v0, 0x0
            iput-object v0, p0, $E->mCopyLastResult:$STR
            :done
            return-void
        """.trimIndent()
    )

    fun method(n: String) = clazz.methods.single { it.name == n }
    val osc = method("doOscSetTextParameters")
    val oscIns = osc.implementation!!.instructions.toList()
    require(osc.implementation!!.registerCount == 21 && oscIns.size == 312 &&
        (oscIns[36] as? ReferenceInstruction)?.reference.toString() == "$E->mSession:$S") {
        "Unrecognized OSC parser"
    }
    osc.addInstructions(37, """
        const/16 v8, 133
        if-ne v6, v8, :original
        invoke-virtual {v0, v5}, $E->handleCopyCommandMark($STR)V
        iput-byte v4, v0, $E->mEscapeState:B
        return-void
        :original
        nop
    """.trimIndent())
    method("scrollDownOneLine").addInstructions(0, """
        invoke-virtual/range {p0 .. p0}, $E->advanceCopyPendingScroll()V
    """.trimIndent())
    for (name in listOf("resizeScreen", "reset")) {
        method(name).addInstructions(0, """
            invoke-virtual/range {p0 .. p0}, $E->invalidateCopyPending()V
        """.trimIndent())
    }
    // Alternate screen changes invalidate pending output; snapshots already completed survive.
    val dec = method("doDecSetOrReset")
    val decIns = dec.implementation!!.instructions.toList()
    val changeScreen = decIns.indexOfFirst { (it as? ReferenceInstruction)?.reference.toString() == "$E->mScreen:$B" && it.opcode == com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT }
    require(changeScreen == 55)
    dec.addInstructions(changeScreen, """
        invoke-virtual/range {p0 .. p0}, $E->invalidateCopyPending()V
    """.trimIndent())
    for (name in listOf("doCsi", "processCodePoint")) {
        val m = method(name)
        val ix = m.implementation!!.instructions.toList().indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == "$B->clearTranscript()V"
        }
        require(ix >= 0)
        val receiver = if (name == "doCsi") "v0" else "v1"
        m.addInstructions(ix, """
            invoke-virtual {$receiver}, $E->invalidateCopyPending()V
        """.trimIndent())
    }
}

internal fun addLastOutputButton(dispatcher: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    // Prepend to the existing transcript handler. All other keys fall through.
    dispatcher.addInstructions(0, """
        const-string v0, "COPY_LAST"
        move-object/from16 v1, p1
        invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :other
        move-object/from16 v0, p0
        iget-object v9, v0, $K->mActivity:$A
        if-eqz v9, :done
        invoke-virtual {v9}, $A->getCurrentSession()$S
        move-result-object v1
        if-eqz v1, :unavailable
        iget-object v2, v1, $S->mEmulator:$E
        if-eqz v2, :unavailable
        iget-object v2, v2, $E->mCopyLastResult:$STR
        if-eqz v2, :unavailable
        invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z
        move-result v3
        if-nez v3, :empty
        iget-object v0, v0, $K->mTermuxTerminalSessionActivityClient:$SC
        if-eqz v0, :done
        invoke-virtual {v0, v1, v2}, $SC->onCopyTextToClipboard($S$STR)V
        goto :done
        :unavailable
        const-string v3, "No completed command output. Check shell integration."
        goto :message
        :empty
        const-string v3, "Last command produced no output."
        :message
        const/4 v4, 0x1
        invoke-virtual {v9, v3, v4}, $A->showTransientMessage(${STR}Z)V
        :done
        return-void
        :other
        nop
    """.trimIndent())
}
