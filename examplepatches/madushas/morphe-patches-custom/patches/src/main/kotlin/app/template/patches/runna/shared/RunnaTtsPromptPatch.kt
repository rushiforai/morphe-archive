package app.template.patches.runna.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/**
 * Runna ships its own text-to-speech module (`net.no_mad.tts.TextToSpeechModule`).
 * When no TTS engine is installed the module answers "no_engine", and the app
 * then shows a modal that asks the user to install Google Text-to-Speech — even
 * though the app works fine without voice coaching.
 *
 * This patch makes the module report "success" straight away, so the prompt
 * never appears. It is a patch-time change (no runtime switch): the module
 * keeps working, the voice coaching just stays silent when no engine exists.
 */
private const val TTS_MODULE = "Lnet/no_mad/tts/TextToSpeechModule;"

@Suppress("unused")
val runnaTtsPromptPatch = app.morphe.patcher.patch.patch(
    name = "Suppress the TTS engine prompt",
    description = "Runna asks the user to install a text-to-speech engine when none is " +
        "available. This patch makes the module report itself ready, so the modal never " +
        "appears. Voice coaching stays silent on devices without a TTS engine.",
    default = false,
) {
    category("Experience")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        val module = mutableClassDefBy(TTS_MODULE)
        val original = module.methods.singleOrNull {
            it.name == "getInitStatus" &&
                it.parameterTypes == listOf("Lcom/facebook/react/bridge/Promise;")
        } ?: throw PatchException("TextToSpeechModule.getInitStatus not found — re-audit the TTS module.")

        if (module.methods.any { it.name == "getInitStatus\$morphe" }) return@execute

        original.name = "getInitStatus\$morphe"

        val wrapper = ImmutableMethod(
            TTS_MODULE,
            "getInitStatus",
            original.parameters,
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            // p0 = the module instance, p1 = the promise, v0 = the scratch string.
            ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
            const-string v0, "success"
            invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        module.methods.add(wrapper)
    }
}
