package app.ivanniks.termux.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private const val KEYS = "Lcom/termux/app/extrakeys/TermuxTerminalExtraKeys;"
private const val ACTIVITY = "Lcom/termux/app/TermuxActivity;"
private const val SESSION = "Lcom/termux/terminal/TerminalSession;"
private const val EMULATOR = "Lcom/termux/terminal/TerminalEmulator;"
private const val BUFFER = "Lcom/termux/terminal/TerminalBuffer;"
private const val SESSION_CLIENT = "Lcom/termux/app/TermuxTerminalSessionActivityClient;"

// The actual Play APK is R8-optimized; trivial getters and the View
// parameter from the source dispatcher are removed. Match the shipped
// signature rather than the unoptimized Java source.
private object ExtraKeysDispatcherFingerprint : Fingerprint(
    definingClass = KEYS,
    name = "onTerminalExtraKeyButtonClick",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "Z", "Z", "Z"),
    filters = listOf(string("KEYBOARD"), string("DRAWER"), string("PASTE"), string("SCROLL"))
)

@Suppress("unused")
val copyTranscriptPatch = patch(
    name = "Copy terminal transcript",
    description = "Copies terminal transcript or the last completed shell command output via OSC 133. Retains CLEAR/COPY layout behavior.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Termux (Google Play)",
            packageName = "com.termux",
            targets = listOf(AppTarget(version = "googleplay.2026.10.09"))
        )
    )
    execute {
        fun checkMethod(owner: String, name: String, result: String, vararg params: String) {
            require(classDefBy(owner).methods.any {
                it.name == name && it.returnType == result &&
                    it.parameterTypes.map { type -> type.toString() } == params.toList()
            }) { "Unsupported Termux build: missing $owner->$name" }
        }
        fun checkField(owner: String, name: String, type: String) {
            require(classDefBy(owner).fields.any {
                it.name == name && it.type == type && (it.accessFlags and 1) != 0
            }) { "Unsupported Termux build: missing public $owner->$name:$type" }
        }

        checkField(KEYS, "mActivity", ACTIVITY)
        checkField(KEYS, "mTermuxTerminalSessionActivityClient", SESSION_CLIENT)
        checkField(SESSION, "mEmulator", EMULATOR)
        checkField(EMULATOR, "mScreen", BUFFER)
        checkField(BUFFER, "mActiveTranscriptRows", "I")
        checkField(BUFFER, "mColumns", "I")
        checkField(BUFFER, "mScreenRows", "I")
        checkMethod(ACTIVITY, "getCurrentSession", SESSION)
        checkMethod(ACTIVITY, "showTransientMessage", "V", "Ljava/lang/String;", "Z")
        checkMethod(BUFFER, "getSelectedText", "Ljava/lang/String;", "I", "I", "I", "I", "Z", "Z")
        checkMethod(SESSION_CLIENT, "onCopyTextToClipboard", "V", SESSION, "Ljava/lang/String;")

        addClipboardButtons()
        addLastOutputTracking()
        addAutomaticShellIntegration()

        val method = ExtraKeysDispatcherFingerprint.method
        // At entry the local registers are undefined. The shipped
        // dispatcher has 16 locals and 6 parameter registers. Use ten
        // locals, without expanding the register file or altering p0-p5.
        require((method.implementation?.registerCount ?: 0) - 6 >= 10) {
            "Unsupported Termux build: insufficient local registers"
        }

        method.addInstructions(
            0,
            """
                const-string v0, "COPY_TRANSCRIPT"
                move-object/from16 v1, p1
                invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original_key

                move-object/from16 v0, p0
                iget-object v9, v0, $KEYS->mActivity:$ACTIVITY
                if-eqz v9, :copy_done
                invoke-virtual {v9}, $ACTIVITY->getCurrentSession()$SESSION
                move-result-object v1
                if-eqz v1, :copy_done
                iget-object v2, v1, $SESSION->mEmulator:$EMULATOR
                if-eqz v2, :copy_done
                iget-object v2, v2, $EMULATOR->mScreen:$BUFFER
                if-eqz v2, :copy_done

                const/4 v3, 0x0
                iget v4, v2, $BUFFER->mActiveTranscriptRows:I
                neg-int v4, v4
                iget v5, v2, $BUFFER->mColumns:I
                iget v6, v2, $BUFFER->mScreenRows:I
                const/4 v7, 0x1
                const/4 v8, 0x0
                invoke-virtual/range {v2 .. v8}, $BUFFER->getSelectedText(IIIIZZ)Ljava/lang/String;
                move-result-object v2
                if-eqz v2, :copy_done
                invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;
                move-result-object v2
                invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z
                move-result v3
                if-nez v3, :copy_done

                # Avoid oversized clipboard Binder transactions.
                # Never silently truncate; leave existing clipboard intact.
                invoke-virtual {v2}, Ljava/lang/String;->length()I
                move-result v3
                const v4, 350000
                if-gt v3, v4, :too_large
                iget-object v0, v0, $KEYS->mTermuxTerminalSessionActivityClient:$SESSION_CLIENT
                if-eqz v0, :copy_done
                invoke-virtual {v0, v1, v2}, $SESSION_CLIENT->onCopyTextToClipboard(${SESSION}Ljava/lang/String;)V
                goto :copy_done

                :too_large
                const-string v3, "Transcript too large for clipboard; use Share transcript."
                const/4 v4, 0x1
                invoke-virtual {v9, v3, v4}, $ACTIVITY->showTransientMessage(Ljava/lang/String;Z)V

                :copy_done
                return-void
                :original_key
                nop
            """.trimIndent()
        )
        addLastOutputButton(method)
    }
}
