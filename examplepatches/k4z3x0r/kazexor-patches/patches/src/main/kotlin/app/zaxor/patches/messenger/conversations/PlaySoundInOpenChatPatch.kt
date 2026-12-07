// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/PlaySoundInOpenChatPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Play incoming message sound even while chat is open

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.MESSAGE_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val SOUND_PICKER_PARAMS = listOf(FB_USER_SESSION, MESSAGE_TYPE, "Z", "Z")
private const val SOUND_TRACE = "notif_processing"
private const val SOUND_STEP = "Play sound"

private data class OpenChatSoundSite(
    val checkIdx: Int,
    val playStartIdx: Int,
    val soundsReg: Int,
    val playerReg: Int,
)

private fun Instruction.callRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun isSubtypeOf(subType: String, targetType: String): Boolean {
    var cur: String? = subType
    var depth = 0
    while (cur != null && depth++ < 16) {
        if (cur == targetType) return true
        cur = classDefByOrNull(cur)?.superclass
    }
    return false
}

private fun Method.findOpenChatSoundSite(): OpenChatSoundSite? {
    val impl = implementation ?: return null
    val code = impl.instructions.toList()
    val sessionReg = impl.registerCount - 4

    val playCalls = code.indices.filter { i ->
        val ref = code[i].callRef()
        code[i].opcode == Opcode.INVOKE_VIRTUAL &&
            ref != null &&
            ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION, "Ljava/lang/String;")
    }
    val playIdx = playCalls.singleOrNull() ?: return null
    if (playIdx < 3) return null
    val playCall = code[playIdx] as? FiveRegisterInstruction ?: return null
    if (playCall.registerCount != 3 || playCall.registerD != sessionReg) return null

    val nameReg = playCall.registerE
    val start = code[playIdx - 3]
    val lookup = code[playIdx - 2]
    val result = code[playIdx - 1]
    if (start.opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) ||
        (start as? OneRegisterInstruction)?.registerA != nameReg
    ) return null
    val lookupRef = lookup.callRef()
    if (lookup.opcode != Opcode.INVOKE_STATIC ||
        lookupRef?.returnType != "Ljava/lang/String;" ||
        lookupRef.parameterTypes.map { it.toString() } != listOf("I") ||
        (lookup as? FiveRegisterInstruction)?.registerC != nameReg
    ) return null
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT ||
        (result as? OneRegisterInstruction)?.registerA != nameReg
    ) return null

    val droppedChecks = code.indices.filter { i ->
        val ref = code[i].callRef()
        code[i].opcode == Opcode.INVOKE_VIRTUAL &&
            ref != null &&
            ref.returnType == "Z" &&
            ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION) &&
            (code[i] as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerD == sessionReg } == true &&
            code.getOrNull(i + 1)?.opcode == Opcode.RETURN
    }
    val checkIdx = droppedChecks.singleOrNull() ?: return null
    val soundsCall = code[checkIdx].callRef() ?: return null
    val playCallRef = code[playIdx].callRef() ?: return null
    if (!isSubtypeOf(soundsCall.definingClass, playCallRef.definingClass)) return null
    val soundsReg = (code[checkIdx] as FiveRegisterInstruction).registerC
    val returnReg = (code[checkIdx + 1] as OneRegisterInstruction).registerA
    val playerReg = playCall.registerC
    if (soundsReg == playerReg || returnReg == playerReg) return null
    return OpenChatSoundSite(checkIdx, playIdx - 3, soundsReg, playerReg)
}

@Suppress("unused")
val playSoundInOpenChatPatch = bytecodePatch(
    name = "Play sound in open chat",
    description = "Plays Messenger's in-app incoming message sound even when the conversation is already open on screen (respects ringer & app sound settings). [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.OPEN_CHAT_SOUND)

        var match: Triple<String, String, OpenChatSoundSite>? = null
        classDefForEach { cls ->
            if (match != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (AccessFlags.STATIC.isSet(method.accessFlags) ||
                    method.returnType != "Z" ||
                    method.parameterTypes.map { it.toString() } != SOUND_PICKER_PARAMS ||
                    method.implementation == null
                ) continue
                val strings = method.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.toSet()
                if (SOUND_TRACE !in strings || SOUND_STEP !in strings) continue
                val site = method.findOpenChatSoundSite() ?: continue
                match = Triple(cls.type, method.hookId(), site)
                break
            }
        }

        val (clsType, methodId, site) = match
            ?: throw PatchException("Messenger playSoundInOpenChat: Could not locate message sound picker seam")

        val mutable = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val after = site.checkIdx + 1
        val player = site.playerReg
        mutable.addInstructionsWithLabels(
            after,
            """
                move-result v$player
                invoke-static/range {v$player .. v$player}, $RUNTIME_CLASS->shouldPlayOpenChatSound(Z)Z
                move-result v$player
                if-eqz v$player, :stock_return
                move-object/from16 v$player, v${site.soundsReg}
                goto/16 :in_app_sound
            """.trimIndent(),
            ExternalLabel("stock_return", mutable.getInstruction(after)),
            ExternalLabel("in_app_sound", mutable.getInstruction(site.playStartIdx)),
        )
    }
}
