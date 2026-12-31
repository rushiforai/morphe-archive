package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY

private const val T2S_TTS_INIT_HELPER = "Lme/toidicakhia/extension/t2s/T2sTtsInit;"
private const val TTS_CALLBACK_FIELD = "t2sTtsCallback"

private fun MutableClass.addPublicInstanceField(name: String, type: String) {
    if (fields.any { it.name == name }) return
    val field = MutableField(
        ImmutableField(
            this.type,
            name,
            type,
            AccessFlags.PUBLIC.value,
            null,
            emptySet(),
            emptySet(),
        ),
    )
    fields.add(field)
    if (instanceFields.none { it.name == name }) {
        instanceFields.add(field)
    }
}

/**
 * Stops T2S from staying in its initializing state forever.
 *
 * T2S's TtsCore (Ll/gh5) waits for TextToSpeech.getVoices() in a coroutine
 * retry loop with no upper bound (Ll/gh5;->b): once the elapsed retry delay
 * reaches 6 seconds it keeps retrying every 6 seconds forever. The 5-second
 * initialization watchdog in Ll/gj5 only opens the "Speech engine is not
 * responding" dialog (Ll/gj5$a;->M -> Ll/gj5;->o), leaving the engine state at
 * INITIALIZING. When TextToSpeech's connection setup itself never completes,
 * the voice loop is never even started and the same state is stuck. In both
 * cases the "Speech engine initializing…" notification never clears and T2S
 * does not recover.
 *
 * The patch stores the init callback on Ll/gh5 and reroutes the watchdog
 * callback through T2sTtsInit. The stock timeout dialog still appears, and a
 * 10-second grace timer then reports the normal initialization-failure
 * callback (state -> FAILED, error UI, watchdog cancelled) and destroys the
 * stuck engine so the voice-loading coroutine and TextToSpeech are released.
 */
@Suppress("unused")
val t2sFixSpeechEngineInitLoopPatch = patch(
    name = "Fix speech engine initialization loop",
    description = "Prevents T2S from staying stuck on \"Speech engine initializing…\" forever. " +
        "If the speech engine does not finish initializing within T2S's 5-second watchdog plus a " +
        "10-second grace period, the stuck engine is torn down and T2S is moved to its normal " +
        "initialization-failed state instead of hanging.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Expose the init callback on the engine wrapper so the watchdog can
        // complete the failure path (Ll/gh5$a.<init> is called with the
        // existing callback as its second parameter).
        mutableClassDefBy("Ll/gh5;").addPublicInstanceField(TTS_CALLBACK_FIELD, "Ll/dh5\$a;")
        val listenerCtor = T2sTtsInitListenerFingerprint.matchSingle().method
        val listenerInstructions = listenerCtor.implementation?.instructions?.toList()
            ?: throw PatchException("Ll/gh5\$a;-><init> has no implementation.")
        val returnVoidIndex = listenerInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnVoidIndex == -1) {
            throw PatchException("Ll/gh5\$a;-><init> has no return-void.")
        }
        listenerCtor.addInstructions(
            returnVoidIndex,
            "iput-object p2, p1, Ll/gh5;->$TTS_CALLBACK_FIELD:Ll/dh5\$a;",
        )

        // Replace the watchdog callback body: T2sTtsInit preserves the stock
        // timeout notification and arms the grace timer that fails/destroys
        // an engine which is still initializing.
        val timeoutCallback = T2sTtsInitTimeoutFingerprint.matchSingle().method
        val implementation = timeoutCallback.implementation
            ?: throw PatchException("Ll/gj5\$a;->M has no implementation.")
        val count = implementation.instructions.count()
        repeat(count) { timeoutCallback.removeInstruction(0) }
        timeoutCallback.addInstructions(
            0,
            """
                iget-object p1, p0, Ll/gj5${'$'}a;->E:Ll/gj5;
                invoke-static {p1}, $T2S_TTS_INIT_HELPER->onEngineInitTimeout(Ljava/lang/Object;)V
                sget-object p1, Ll/he6;->a:Ll/he6;
                return-object p1
            """.trimIndent(),
        )
    }
}
