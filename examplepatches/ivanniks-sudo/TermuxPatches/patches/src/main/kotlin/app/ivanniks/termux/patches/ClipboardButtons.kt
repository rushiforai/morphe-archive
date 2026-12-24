package app.ivanniks.termux.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags

private const val KEYS = "Lcom/termux/app/extrakeys/TermuxTerminalExtraKeys;"
private const val VIEW = "Lcom/termux/app/extrakeys/ExtraKeysView;"
private const val BUTTON = "Lcom/termux/app/extrakeys/ExtraKeyButton;"
private const val BUTTON_ARRAY = "[Lcom/termux/app/extrakeys/ExtraKeyButton;"
private const val MATRIX = "[[Lcom/termux/app/extrakeys/ExtraKeyButton;"
private const val INFO = "Lcom/termux/app/TermuxService\$1;"
private const val MAP = "Lcom/termux/app/extrakeys/ExtraKeysView\$1;"
private const val MAP_IMPL = "Lcom/termux/app/extrakeys/ExtraKeysConstants\$2;"
private const val MAPS = "Lcom/termux/app/extrakeys/ExtraKeysConstants\$EXTRA_KEY_DISPLAY_MAPS;"
private const val CONSTANTS = "Lcom/termux/app/extrakeys/ExtraKeysConstants;"

private object LoadKeysFingerprint : Fingerprint(
    definingClass = KEYS, name = "loadExtraKeysFromProperties",
    returnType = "V", parameters = emptyList(),
    filters = listOf(string("extra-keys"), string("extra-keys-style"))
)

private object ReloadKeysFingerprint : Fingerprint(
    definingClass = VIEW, name = "reload", returnType = "V",
    parameters = listOf(INFO)
)

internal fun addClipboardButtons() {
    val reload = ReloadKeysFingerprint.method
    val instructions = reload.implementation!!.instructions.toList()
    val castIndex = instructions.indexOfFirst { i ->
        i.opcode == Opcode.CHECK_CAST && (i as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference.toString() == MATRIX
    }
    val paddingIndex = instructions.indexOfFirst { i ->
        (i as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference.toString() ==
            "Landroid/view/View;->setPadding(IIII)V"
    }
    require(castIndex == 19 && paddingIndex == 68 && reload.implementation!!.registerCount == 10) {
        "Unsupported extra-key layout: refusing to patch unknown registers"
    }
    val defaults = LoadKeysFingerprint.method
    require(defaults.implementation!!.instructions.first().opcode == Opcode.CONST_STRING)
    defaults.replaceInstruction(0, """
        const-string v0, "[[{macro: 'clear ENTER', display: 'CLEAR'}, {key: 'COPY_TRANSCRIPT', display: 'COPY'}, {key: 'COPY_LAST', display: 'LAST'}, '/','HOME','UP','END'], ['TAB','CTRL','ALT','LEFT','DOWN','RIGHT','PASTE']]"
    """.trimIndent())

    val clazz = mutableClassDefBy(VIEW)
    clazz.addMethod(
        name = "makeClipboardButton",
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = BUTTON,
        parameters = listOf("Z"),
        smali = """
            if-eqz p0, :copy
            const-string v0, "{macro: 'clear ENTER', display: 'CLEAR'}"
            goto :create
            :copy
            const-string v0, "{key: 'COPY_TRANSCRIPT', display: 'COPY'}"
            :create
            new-instance v1, Lorg/json/JSONObject;
            invoke-direct {v1, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
            new-instance v0, $BUTTON
            const/4 v2, 0x0
            sget-object v3, $MAPS->DEFAULT_CHAR_DISPLAY:$MAP_IMPL
            sget-object v4, $CONSTANTS->CONTROL_CHARS_ALIASES:$MAP_IMPL
            invoke-direct {v0, v1, v2, v3, v4}, $BUTTON-><init>(Lorg/json/JSONObject;$BUTTON$MAP$MAP)V
            return-object v0
        """.trimIndent()
    )
    clazz.addMethod(
        name = "completeClipboardKeys",
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = MATRIX,
        parameters = listOf(MATRIX),
        smali = """
            # v6/v7: CLEAR row/column, v8/v9: COPY row/column
            const/4 v6, -0x1
            const/4 v8, -0x1
            const/4 v7, 0x0
            const/4 v9, 0x0
            array-length v10, p0
            if-eqz v10, :done
            const/4 v0, 0x0
            :rows
            if-ge v0, v10, :select
            aget-object v2, p0, v0
            const/4 v1, 0x0
            array-length v5, v2
            :cols
            if-ge v1, v5, :next_row
            aget-object v3, v2, v1
            iget-object v4, v3, $BUTTON->key:Ljava/lang/Object;
            const-string v11, "clear ENTER"
            invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v11
            if-eqz v11, :check_copy
            iget-boolean v11, v3, $BUTTON->macro:Z
            if-eqz v11, :next_col
            move v6, v0
            move v7, v1
            goto :next_col
            :check_copy
            const-string v11, "COPY_TRANSCRIPT"
            invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v11
            if-eqz v11, :next_col
            move v8, v0
            move v9, v1
            :next_col
            add-int/lit8 v1, v1, 0x1
            goto :cols
            :next_row
            add-int/lit8 v0, v0, 0x1
            goto :rows

            :select
            # Existing CLEAR and COPY: leave layout untouched.
            if-ltz v6, :missing_clear
            if-gez v8, :done
            move v0, v6
            add-int/lit8 v1, v7, 0x1
            const/4 v3, 0x1
            const/4 v4, 0x0
            goto :insert
            :missing_clear
            if-ltz v8, :missing_both
            move v0, v8
            move v1, v9
            const/4 v3, 0x1
            const/4 v4, 0x1
            goto :insert
            :missing_both
            const/4 v0, 0x0
            const/4 v1, 0x0
            const/4 v3, 0x2
            const/4 v4, 0x1

            :insert
            # Insert one or two new buttons without discarding existing keys.
            aget-object v2, p0, v0
            array-length v5, v2
            add-int v6, v5, v3
            new-array v6, v6, $BUTTON_ARRAY
            const/4 v7, 0x0
            invoke-static {v2, v7, v6, v7, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
            invoke-static {v4}, $VIEW->makeClipboardButton(Z)$BUTTON
            move-result-object v8
            aput-object v8, v6, v1
            const/4 v7, 0x2
            if-ne v3, v7, :tail
            const/4 v4, 0x0
            invoke-static {v4}, $VIEW->makeClipboardButton(Z)$BUTTON
            move-result-object v8
            add-int/lit8 v7, v1, 0x1
            aput-object v8, v6, v7
            :tail
            add-int v7, v1, v3
            sub-int v5, v5, v1
            invoke-static {v2, v1, v6, v7, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
            aput-object v6, p0, v0
            :done
            return-object p0
        """.trimIndent()
    )
    clazz.addMethod(
        name = "completeLastKey",
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = MATRIX,
        parameters = listOf(MATRIX),
        smali = """
            array-length v0, p0
            if-eqz v0, :done
            const/4 v1, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            :rows
            if-ge v1, v0, :insert
            aget-object v2, p0, v1
            array-length v3, v2
            const/4 v4, 0x0
            :cols
            if-ge v4, v3, :next_row
            aget-object v5, v2, v4
            iget-object v5, v5, $BUTTON->key:Ljava/lang/Object;
            const-string v8, "COPY_LAST"
            invoke-virtual {v8, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v8
            if-nez v8, :done
            const-string v8, "COPY_TRANSCRIPT"
            invoke-virtual {v8, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v8
            if-eqz v8, :next_col
            move v6, v1
            add-int/lit8 v7, v4, 0x1
            :next_col
            add-int/lit8 v4, v4, 0x1
            goto :cols
            :next_row
            add-int/lit8 v1, v1, 0x1
            goto :rows

            :insert
            aget-object v2, p0, v6
            array-length v3, v2
            add-int/lit8 v4, v3, 0x1
            new-array v4, v4, $BUTTON_ARRAY
            const/4 v5, 0x0
            invoke-static {v2, v5, v4, v5, v7}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
            const-string v0, "{key: 'COPY_LAST', display: 'LAST'}"
            new-instance v1, Lorg/json/JSONObject;
            invoke-direct {v1, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
            new-instance v0, $BUTTON
            const/4 v5, 0x0
            sget-object v8, $MAPS->DEFAULT_CHAR_DISPLAY:$MAP_IMPL
            sget-object v9, $CONSTANTS->CONTROL_CHARS_ALIASES:$MAP_IMPL
            invoke-direct {v0, v1, v5, v8, v9}, $BUTTON-><init>(Lorg/json/JSONObject;$BUTTON$MAP$MAP)V
            aput-object v0, v4, v7
            add-int/lit8 v5, v7, 0x1
            sub-int v3, v3, v7
            invoke-static {v2, v7, v4, v5, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
            aput-object v4, p0, v6
            :done
            return-object p0
        """.trimIndent()
    )
    // Insert at the later index first, preserving the earlier index.
    reload.addInstructions(paddingIndex + 1, """
        iget-object v5, v3, $BUTTON->key:Ljava/lang/Object;
        const-string v6, "clear ENTER"
        invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v6
        if-nez v6, :clipboard_label
        const-string v6, "COPY_TRANSCRIPT"
        invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v6
        if-eqz v6, :normal_label
        const-string v5, "COPY"
        goto :set_label
        :clipboard_label
        const-string v5, "CLEAR"
        :set_label
        invoke-virtual {v4, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
        const v5, 0x3f59999a
        invoke-virtual {v4, v5}, Landroid/widget/TextView;->setTextScaleX(F)V
        :normal_label
        nop
    """.trimIndent())
    reload.addInstructions(castIndex + 1, """
        invoke-static {v9}, $VIEW->completeClipboardKeys($MATRIX)$MATRIX
        move-result-object v9
        invoke-static {v9}, $VIEW->completeLastKey($MATRIX)$MATRIX
        move-result-object v9
    """.trimIndent())
}
