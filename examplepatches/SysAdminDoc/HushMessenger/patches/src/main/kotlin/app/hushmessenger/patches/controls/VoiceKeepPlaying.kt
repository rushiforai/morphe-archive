package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * #308: Keep voice messages playing. Messenger pauses the voice message that's playing from two places as you leave it:
 *
 *     LX/79v;->A04()V     the voice player manager's pause of its current player, which the chat screen's onPause and
 *                         the main activity's onStop call (and a few other things, like starting a recording)
 *     LX/96D;->A04()V     a bubble's pause of its own clip as the bubble leaves the screen
 *
 * Both end in the player's pause, the one method that logs "The player finished playing before pause() was called".
 * The manager is the class holding the player and an audio focus listener, the bubble's controller the class holding
 * the player and the clip's Uri. A chat opened as its own screen goes one step further (#308, 0.35.0): right after
 * its fragments' onPause, ThreadViewActivity's onPause calls the manager's stop, LX/79v;->A05()V on 591, which stops
 * and releases the player, so the kept clip died half a second after its notification showed. The hook asks the
 * extension first at the start of all three:
 *
 *     invoke-static/range {p0 .. p0}, VoiceKeep;->keep(Ljava/lang/Object;)Z
 *     move-result v0
 *     if-eqz v0, :stock
 *     return-void
 *
 * With the switch on, the extension keeps a clip that's playing when the pause comes from leaving the chat or
 * Messenger, hands it to a media playback service with Pause and Stop in a notification, and then also skips the
 * bubble's pause as the chat's bubbles go. Anything else pauses as before.
 */
internal const val VOICE_KEEP_PLAYING = "voice_keep_playing"

internal const val VOICE_KEEP_HELPER = "Lapp/hushmessenger/extension/VoiceKeep;->keep(Ljava/lang/Object;)Z"
internal const val VOICE_PAUSE_MARK = "The player finished playing before pause() was called"
private const val FOCUS_LISTENER = "Landroid/media/AudioManager\$OnAudioFocusChangeListener;"
private const val CLIP_URI = "Landroid/net/Uri;"
private const val THREAD_VIEW_ACTIVITY = "Lcom/facebook/orca/threadview/ThreadViewActivity;"
private const val PAUSE_CALLER_LIMIT = 20

/** The player's own pause, before its class is known. */
internal val voicePauses = MethodCheck(loadsString(VOICE_PAUSE_MARK))

/** The instance ()V methods of [cls] that read a field of the player's type off this and pause it. */
private fun ClassDef.pausesItsPlayer(pause: MethodReference): List<Method> = methods.filter { method ->
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.isNotEmpty() || method.returnType != "V") return@filter false
    val code = method.implementation?.instructions?.toList() ?: return@filter false
    code.size <= PAUSE_CALLER_LIMIT && code.any {
        it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f -> f.definingClass == type && f.type == pause.definingClass }
    } && code.any {
        it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference).let { m ->
            m.definingClass == pause.definingClass && m.name == pause.name && m.parameterTypes.isEmpty() && m.returnType == "V"
        }
    }
}

private fun ClassDef.holds(fieldType: String) = fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == fieldType }

/**
 * The manager's stop that ThreadViewActivity's onPause makes: a ()V method of [manager] that onPause calls on it,
 * reading the player off this and calling one of the player's ()V methods other than its pause.
 */
private fun managerStop(classes: Iterable<ClassDef>, manager: ClassDef, pause: MethodReference): List<Method> {
    val onPause = classes.firstOrNull { it.type == THREAD_VIEW_ACTIVITY }?.methods
        ?.singleOrNull { it.name == "onPause" && it.parameterTypes.isEmpty() && it.returnType == "V" } ?: return emptyList()
    val called = (onPause.implementation?.instructions ?: return emptyList()).mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.definingClass == manager.type && it.parameterTypes.isEmpty() && it.returnType == "V" }.map { it.name }.toSet()
    return manager.methods.filter { method ->
        if (method.name !in called || AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.isNotEmpty() || method.returnType != "V") return@filter false
        val code = method.implementation?.instructions?.toList() ?: return@filter false
        code.any {
            it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f -> f.definingClass == manager.type && f.type == pause.definingClass }
        } && code.any {
            it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference).let { m ->
                m.definingClass == pause.definingClass && m.name != pause.name && m.parameterTypes.isEmpty() && m.returnType == "V"
            }
        }
    }
}

/**
 * The manager's pause, the bubble controller's, then the manager's stop as the chat's screen pauses, LX/79v;->A04()V,
 * LX/96D;->A04()V and LX/79v;->A05()V on 591, only while the player has exactly one pause and each of the three is
 * the only method of its kind.
 */
internal fun findVoiceKeepPlaying(classes: Iterable<ClassDef>): List<Method> {
    val pause = voicePauses.methods(classes).singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: return emptyList()
    val holders = classes.filter { it.type != pause.definingClass && it.holds(pause.definingClass) }
    val manager = holders.filter { it.holds(FOCUS_LISTENER) && !it.holds(CLIP_URI) }.flatMap { it.pausesItsPlayer(pause) }
    val controller = holders.filter { it.holds(CLIP_URI) && !it.holds(FOCUS_LISTENER) }.flatMap { cls ->
        cls.pausesItsPlayer(pause).filter { method ->
            val first = method.implementation!!.instructions.first()
            first.opcode == Opcode.IGET_OBJECT && ((first as ReferenceInstruction).reference as FieldReference).type == CLIP_URI
        }
    }
    if (manager.size != 1 || controller.size != 1) return emptyList()
    val stop = managerStop(classes, holders.first { it.type == manager.single().definingClass }, pause)
    return if (stop.size == 1) manager + controller + stop else emptyList()
}

/** A pause with a local for the answer and nothing branching back to its start. */
internal fun MutableMethod.validateVoiceKeepPlaying() {
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.isNotEmpty() || returnType != "V") {
        throw PatchException("Messenger controls: the voice message pause ${hookId()} changed its shape")
    }
    validateScratch()
    if (0 in jumpTargets()) throw PatchException("Messenger controls: a branch lands on the start of the voice message pause ${hookId()}")
}

internal const val VOICE_KEEP_SERVICE = "app.hushmessenger.extension.VoiceKeepService"
private const val MEDIA_PLAYBACK_PERMISSION = "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"

/**
 * Declares the media playback service a kept voice message plays under, and the permission Android 14 asks of one.
 * It isn't exported: only the extension's own notification and code start it. 591 already asks for FOREGROUND_SERVICE.
 */
internal fun Document.addVoiceKeep() {
    val root = documentElement ?: throw PatchException("Messenger controls: the manifest has no root")
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Messenger controls: expected one application")
    val asked = (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>()
        .any { it.tagName == "uses-permission" && it.getAttribute("android:name") == MEDIA_PLAYBACK_PERMISSION }
    if (!asked) root.insertBefore(createElement("uses-permission").also { it.setAttribute("android:name", MEDIA_PLAYBACK_PERMISSION) }, application)
    application.appendChild(createElement("service").also {
        it.setAttribute("android:name", VOICE_KEEP_SERVICE)
        it.setAttribute("android:exported", "false")
        it.setAttribute("android:foregroundServiceType", "mediaPlayback")
    })
}

/** Asks the extension before the pause; a yes returns, keeping the clip playing. */
internal fun MutableMethod.injectVoiceKeepPlaying() {
    validateVoiceKeepPlaying()
    val self = implementation!!.registerCount - 1
    addInstructionsWithLabels(0, """
        invoke-static/range {v$self .. v$self}, $VOICE_KEEP_HELPER
        move-result v0
        if-eqz v0, :stock
        return-void
    """.trimIndent(), ExternalLabel("stock", getInstruction(0)))
}
