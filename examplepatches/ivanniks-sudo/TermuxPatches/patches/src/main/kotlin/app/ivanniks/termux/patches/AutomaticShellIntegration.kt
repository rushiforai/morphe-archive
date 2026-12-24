package app.ivanniks.termux.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SESSION = "Lcom/termux/terminal/TerminalSession;"
private const val F = "Ljava/io/File;"
private const val PATH = "Ljava/nio/file/Path;"
private const val FILES = "Ljava/nio/file/Files;"
private const val STR = "Ljava/lang/String;"
private const val CS = "Ljava/nio/charset/Charset;"
private const val OPT = "[Ljava/nio/file/OpenOption;"
private const val STANDARD = "Ljava/nio/file/StandardOpenOption;"
private const val SCRIPT = "# Termux Patches — shell integration for COPY_LAST. Source from Bash only.\n# ivanniks-sudo / ChatGPT. Uses OSC 133 (C=start, D=end).\n[[ \$- == *i* ]] || return 0\n[[ -z \${__termux_copy_last_loaded-} ]] || return 0\n__termux_copy_last_loaded=1\n\n# PS0 is emitted after the entire command is parsed, just before execution.\nPS0=\"\${PS0-}\"\$'\\e]133;C\\a'\n\n# Preserve the exit status for pre-existing prompt hooks. Emit the end marker\n# before those hooks draw anything; no changes to PS1 or command execution.\n__termux_copy_last_prompt() {\n    local rc=\$?\n    printf '\\033]133;D;%d\\007' \"\$rc\"\n    return \"\$rc\"\n}\nif [[ \$(declare -p PROMPT_COMMAND 2>/dev/null) == \"declare -a\"* ]]; then\n    PROMPT_COMMAND=(__termux_copy_last_prompt \"\${PROMPT_COMMAND[@]}\")\nelif [[ -n \${PROMPT_COMMAND-} ]]; then\n    PROMPT_COMMAND=(__termux_copy_last_prompt \"\$PROMPT_COMMAND\")\nelse\n    PROMPT_COMMAND=(__termux_copy_last_prompt)\nfi\n"

// Encode a Kotlin string as one Smali string literal.
private fun smaliString(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\""

internal fun addAutomaticShellIntegration() {
    val clazz = mutableClassDefBy(SESSION)
    val ctor = clazz.methods.single { it.name == "<init>" }
    require(ctor.implementation!!.registerCount == 9 && ctor.implementation!!.instructions.size == 30 &&
        ctor.implementation!!.instructions.last().opcode == Opcode.RETURN_VOID) {
        "Unrecognized Termux session constructor"
    }
    val hook = "if [ -n \"\u0024{BASH_VERSION:-}\" ]; then . \"\u0024HOME/.termux/copy-last.bash\"; fi"
        .replace("\\u0024", "\$")
    // The string is a shell source command, not executed by Android.
    val hookLine = "\n" + hook + "\n"

    clazz.addMethod(
        name = "appendCopyLastHook",
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = "V",
        parameters = listOf(F),
        smali = """
            invoke-virtual {p0}, $F->toPath()$PATH
            move-result-object v0
            invoke-static {v0}, $FILES->isSymbolicLink($PATH)Z
            move-result v1
            if-nez v1, :done
            invoke-virtual {p0}, $F->exists()Z
            move-result v1
            if-eqz v1, :append
            invoke-virtual {p0}, $F->isFile()Z
            move-result v1
            if-eqz v1, :done
            invoke-virtual {p0}, $F->length()J
            move-result-wide v1
            const-wide/32 v3, 1048576
            cmp-long v1, v1, v3
            if-gtz v1, :done
            invoke-static {v0}, $FILES->readAllBytes($PATH)[B
            move-result-object v1
            new-instance v2, Ljava/lang/String;
            sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:$CS
            invoke-direct {v2, v1, v3}, Ljava/lang/String;-><init>([B$CS)V
            const-string v1, "copy-last.bash"
            invoke-virtual {v2, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v1
            if-nez v1, :done
            invoke-virtual {p0}, $F->getAbsolutePath()$STR
            move-result-object v1
            const-string v2, ".bak-before-copy-last"
            invoke-virtual {v1, v2}, Ljava/lang/String;->concat($STR)$STR
            move-result-object v1
            new-instance v2, $F
            invoke-direct {v2, v1}, $F-><init>($STR)V
            invoke-virtual {v2}, $F->exists()Z
            move-result v1
            if-nez v1, :append
            invoke-virtual {v2}, $F->toPath()$PATH
            move-result-object v1
            const/4 v2, 0x0
            new-array v2, v2, [Ljava/nio/file/CopyOption;
            invoke-static {v0, v1, v2}, $FILES->copy($PATH$PATH[Ljava/nio/file/CopyOption;)$PATH
            :append
            const-string v1, ${smaliString(hookLine)}
            sget-object v2, Ljava/nio/charset/StandardCharsets;->UTF_8:$CS
            invoke-virtual {v1, v2}, Ljava/lang/String;->getBytes($CS)[B
            move-result-object v1
            const/4 v2, 0x2
            new-array v2, v2, $OPT
            const/4 v3, 0x0
            sget-object v4, $STANDARD->CREATE:$STANDARD
            aput-object v4, v2, v3
            const/4 v3, 0x1
            sget-object v4, $STANDARD->APPEND:$STANDARD
            aput-object v4, v2, v3
            invoke-static {v0, v1, v2}, $FILES->write($PATH[B$OPT)$PATH
            :done
            return-void
        """.trimIndent()
    )
    val install = clazz.addMethod(
        name = "installCopyLastIntegration",
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = "V",
        parameters = emptyList(),
        smali = """
            new-instance v0, $F
            const-string v1, "/data/data/com.termux/files/home"
            invoke-direct {v0, v1}, $F-><init>($STR)V
            invoke-virtual {v0}, $F->isDirectory()Z
            move-result v1
            if-eqz v1, :done
            new-instance v1, $F
            const-string v2, ".termux"
            invoke-direct {v1, v0, v2}, $F-><init>($F$STR)V
            invoke-virtual {v1}, $F->toPath()$PATH
            move-result-object v2
            invoke-static {v2}, $FILES->isSymbolicLink($PATH)Z
            move-result v2
            if-nez v2, :done
            invoke-virtual {v1}, $F->mkdirs()Z
            invoke-virtual {v1}, $F->isDirectory()Z
            move-result v2
            if-eqz v2, :done
            new-instance v2, $F
            const-string v3, "copy-last.bash"
            invoke-direct {v2, v1, v3}, $F-><init>($F$STR)V
            invoke-virtual {v2}, $F->toPath()$PATH
            move-result-object v3
            invoke-static {v3}, $FILES->isSymbolicLink($PATH)Z
            move-result v4
            if-nez v4, :done
            invoke-virtual {v2}, $F->exists()Z
            move-result v4
            if-nez v4, :existing
            const-string v4, ${smaliString(SCRIPT)}
            sget-object v5, Ljava/nio/charset/StandardCharsets;->UTF_8:$CS
            invoke-virtual {v4, v5}, Ljava/lang/String;->getBytes($CS)[B
            move-result-object v4
            const/4 v5, 0x2
            new-array v5, v5, $OPT
            const/4 v6, 0x0
            sget-object v7, $STANDARD->CREATE_NEW:$STANDARD
            aput-object v7, v5, v6
            const/4 v6, 0x1
            sget-object v7, $STANDARD->WRITE:$STANDARD
            aput-object v7, v5, v6
            invoke-static {v3, v4, v5}, $FILES->write($PATH[B$OPT)$PATH
            goto :hooks
            :existing
            # Reuse a previous installation, but never overwrite an unknown file.
            invoke-virtual {v2}, $F->isFile()Z
            move-result v4
            if-eqz v4, :done
            invoke-virtual {v2}, $F->length()J
            move-result-wide v4
            const-wide/32 v6, 1048576
            cmp-long v4, v4, v6
            if-gtz v4, :done
            invoke-static {v3}, $FILES->readAllBytes($PATH)[B
            move-result-object v4
            new-instance v5, Ljava/lang/String;
            sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:$CS
            invoke-direct {v5, v4, v6}, Ljava/lang/String;-><init>([B$CS)V
            const-string v4, "__termux_copy_last_loaded"
            invoke-virtual {v5, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v4
            if-eqz v4, :done
            :hooks
            new-instance v1, $F
            const-string v2, ".bashrc"
            invoke-direct {v1, v0, v2}, $F-><init>($F$STR)V
            invoke-static {v1}, $SESSION->appendCopyLastHook($F)V

            # Bash first existing login startup file in documented order.
            new-instance v1, $F
            const-string v2, ".bash_profile"
            invoke-direct {v1, v0, v2}, $F-><init>($F$STR)V
            invoke-virtual {v1}, $F->exists()Z
            move-result v2
            if-nez v2, :login
            new-instance v1, $F
            const-string v2, ".bash_login"
            invoke-direct {v1, v0, v2}, $F-><init>($F$STR)V
            invoke-virtual {v1}, $F->exists()Z
            move-result v2
            if-nez v2, :login
            new-instance v1, $F
            const-string v2, ".profile"
            invoke-direct {v1, v0, v2}, $F-><init>($F$STR)V
            invoke-virtual {v1}, $F->exists()Z
            move-result v2
            if-nez v2, :login
            new-instance v1, $F
            const-string v2, ".bash_profile"
            invoke-direct {v1, v0, v2}, $F-><init>($F$STR)V
            :login
            invoke-static {v1}, $SESSION->appendCopyLastHook($F)V
            :done
            return-void
            :catch_handler
            move-exception v0
            const-string v1, "TermuxPatches"
            const-string v2, "Could not install copy-last shell integration"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
        """.trimIndent()
    )
    // Add real DEX exception handling. On storage failure never crash a session.
    val impl = install.implementation!!
    val handlerIndex = impl.instructions.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
    require(handlerIndex > 0)
    impl.addCatch(
        "Ljava/lang/Exception;",
        impl.newLabelForIndex(0),
        impl.newLabelForIndex(handlerIndex),
        impl.newLabelForIndex(handlerIndex)
    )
    ctor.addInstructions(29, """
        invoke-static {}, $SESSION->installCopyLastIntegration()V
    """.trimIndent())
}
