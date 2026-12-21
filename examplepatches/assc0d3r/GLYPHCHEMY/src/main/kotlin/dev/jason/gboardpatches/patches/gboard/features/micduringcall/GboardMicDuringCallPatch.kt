package dev.jason.gboardpatches.patches.gboard.features.micduringcall

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Element

private const val MIC_DURING_CALL_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.mic_during_call"

/**
 * Gboard's VoiceInteractionSessionService handles microphone access during calls.
 * The hook is placed in the method that checks if microphone can be used during a call.
 */
private const val VOICE_INTERACTION_SESSION_SERVICE = "Lcom/google/android/apps/inputmethod/libs/voiceinteraction/VoiceInteractionSessionService;"

/**
 * VoiceKeyDelegate handles voice key events. The hook is placed to allow microphone
 * access during active calls.
 */
private const val VOICE_KEY_DELEGATE = "Lcom/google/android/apps/inputmethod/libs/voiceinteraction/VoiceKeyDelegate;"

private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/micduringcall/MicDuringCallRuntime;"

/**
 * Declares the feature marker for the Mic During Call patch.
 */
internal val gboardMicDuringCallManifestPatch = resourcePatch(
    description = "Mark the microphone during call feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(MIC_DURING_CALL_FEATURE_MARKER)
    }
}

/**
 * Hooks the VoiceInteractionSessionService and VoiceKeyDelegate to allow
 * microphone access during active phone calls.
 */
internal val gboardMicDuringCallBytecodePatch = bytecodePatch(
    description = "Allow microphone access during phone calls for voice typing.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        if (listOf(VOICE_INTERACTION_SESSION_SERVICE, VOICE_KEY_DELEGATE)
                .any { mutableClassDefByOrNull(it) == null }) return@execute
        // Hook VoiceInteractionSessionService.onCreate to initialize microphone access during calls
        val voiceInteractionService =
            mutableClass(VOICE_INTERACTION_SESSION_SERVICE).methods.firstOrNull { method ->
                method.name == "onCreate" &&
                    method.returnType == "V" &&
                    method.parameterTypes.isEmpty() &&
                    method.implementation != null
            } ?: error("Expected VoiceInteractionSessionService.onCreate in $VOICE_INTERACTION_SESSION_SERVICE.")

        if (!voiceInteractionService.callsRuntime("onVoiceInteractionServiceCreate")) {
            val index = voiceInteractionService.instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
            check(index >= 0) {
                "VoiceInteractionSessionService.onCreate does not have a RETURN_VOID instruction."
            }
            voiceInteractionService.addInstructions(
                index,
                "invoke-static {}, $HELPER_CLASS->onVoiceInteractionServiceCreate()V",
            )
        }
        check(voiceInteractionService.callsRuntime("onVoiceInteractionServiceCreate")) {
            "VoiceInteractionService create hook was not installed."
        }

        // Hook VoiceKeyDelegate to allow voice key during calls
        val voiceKeyDelegate =
            mutableClass(VOICE_KEY_DELEGATE).methods.firstOrNull { method ->
                method.name == "onVoiceKey" &&
                    method.returnType == "Z" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == "Landroid/view/KeyEvent;" &&
                    method.implementation != null
            } ?: error("Expected VoiceKeyDelegate.onVoiceKey in $VOICE_KEY_DELEGATE.")

        if (!voiceKeyDelegate.callsRuntime("onVoiceKeyDuringCall")) {
            val index = voiceKeyDelegate.instructions.indexOfFirst { it.opcode == Opcode.RETURN }
            check(index >= 0) {
                "VoiceKeyDelegate.onVoiceKey does not have a RETURN instruction."
            }
            val register = 0 // first parameter register for KeyEvent
            voiceKeyDelegate.addInstructions(
                index,
                "invoke-static/range {v$register .. v$register}, " +
                    "$HELPER_CLASS->onVoiceKeyDuringCall(Landroid/view/KeyEvent;)Z",
            )
        }
        check(voiceKeyDelegate.callsRuntime("onVoiceKeyDuringCall")) {
            "VoiceKeyDelegate voice key hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardMicDuringCallPatch = bytecodePatch(
    name = "Mic During Call",
    description = "Allows voice typing to work during active phone calls by keeping the microphone " +
        "accessible. Requires Android 11+.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardMicDuringCallManifestPatch,
        gboardMicDuringCallBytecodePatch,
    )
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }