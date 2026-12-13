package slick.android

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CONTROLLER = "Lcom/amazonaws/services/chime/sdk/meetings/internal/audio/DefaultAudioClientController;"
private const val AUDIO_CLIENT = "Lcom/xodee/client/audio/audioclient/AudioClient;"
private const val STARTED = "Started audio session."

val noiseSuppression =
    slackPatch("Huddle noise suppression", "Enable Amazon Voice Focus noise suppression in huddles.", "noise_suppression") {
        execute {
            // Slack asks for Voice Focus right after creating the meeting session, before the audio
            // client has started, and the Chime SDK ignores requests made then. Ask again once the
            // audio session has started. R8 moves this coroutine between builds, so find it by its log.
            findMethod("invokeSuspend") { m ->
                m.parameterTypes == listOf("Ljava/lang/Object;") && m.returnType == "Ljava/lang/Object;" &&
                    m.implementation?.instructions?.any { (it.ref as? StringReference)?.string == STARTED } == true
            }.run {
                val i = indexed { (it.ref as? StringReference)?.string == STARTED }.one().index
                val log = code[i + 1].ref as? MethodReference
                check(code[i + 1].opcode == Opcode.INVOKE_INTERFACE && log?.name == "info") { "Audio start logging changed" }
                check(code[i + 2].opcode == Opcode.SGET_OBJECT && code[i + 2].field?.name == "STARTED") {
                    "Audio start state changed, or noise suppression is already applied. Use an unpatched APK."
                }
                // The hook reaches the audio client through these by reflection.
                check(classDefBy(definingClass).fields.any { it.name == "this\$0" && it.type == CONTROLLER }) {
                    "Audio start coroutine no longer holds its controller"
                }
                check(classDefBy(CONTROLLER).fields.any { it.name == "audioClient" && it.type == AUDIO_CLIENT }) {
                    "Audio controller no longer holds its audio client"
                }
                check(
                    classDefBy(AUDIO_CLIENT).methods.any {
                        it.name == "setVoiceFocusNoiseSuppression" && it.parameterTypes == listOf("Z") && it.returnType == "I" &&
                            AccessFlags.PUBLIC.isSet(it.accessFlags)
                    },
                ) { "Voice Focus setter changed" }

                // A range call addresses p0 however many registers the method has, and needs no scratch
                // registers or labels.
                addInstructions(i + 2, call("p0", "Huddles;->started(Ljava/lang/Object;)V"))
            }
        }
    }
