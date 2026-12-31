package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * #224: the send, sent and in-app message sounds, picked in settings instead of at patch time.
 *
 * Messenger plays all three through one static method of its sound player, `(Player, F, I, I, Z)Z`, whose third
 * parameter is the sound's raw resource id. Unless the resource is a zip, it opens it as a file descriptor, hands the
 * descriptor's file, offset and length to a MediaPlayer and closes it:
 *
 *     invoke-virtual {vR, vId}, Resources;->openRawResourceFd(I)AssetFileDescriptor      <- the hook replaces this
 *     move-result-object vD
 *     ...
 *     invoke-virtual {vD}, AssetFileDescriptor;->getFileDescriptor()FileDescriptor
 *     invoke-virtual {vD}, AssetFileDescriptor;->getStartOffset()J
 *     invoke-virtual {vD}, AssetFileDescriptor;->getLength()J
 *     invoke-virtual/range {...}, MediaPlayer;->setDataSource(FileDescriptor, J, J)V
 *     ...
 *     invoke-virtual {vD}, AssetFileDescriptor;->close()V
 *
 * The open becomes an extension call on the same two registers. It answers with a descriptor of the file picked for that
 * sound, or with Messenger's own openRawResourceFd when there's none, so everything after it runs as it did. A thread's
 * new-message sound goes out through a Uri on another path, which this leaves alone.
 *
 * The fourth parameter is the stream the sound plays on, which every caller passes as the system stream. A second call at
 * the method's start hands the id and that stream to the extension and plays on the stream it answers, so the settings
 * page's volume choice reaches every sound it lists. A third, right after it, hands over the second parameter, the volume
 * the player is set to, with the id, and the player takes the volume it answers, so the page's level (Full down to a
 * quarter) reaches them too.
 */
internal const val OWN_CHAT_SOUNDS = "own_chat_sounds"
internal const val SOUND_PROVIDER = "app.hushmessenger.extension.SoundProvider"
/** The sound provider's authority is the package name plus this, the way the extension builds the sound's address. */
internal const val SOUND_AUTHORITY_SUFFIX = ".hush.sound"

/**
 * #393: declares the provider that hands Android the new-message sound picked in settings, since a notification
 * channel plays its sound from an address the system opens itself. The new-message notification reaches the extension
 * through Quiet mode's call in the messaging notification poster, which this control shares. The authority follows the
 * manifest's package name, and the clone patch moves it like Messenger's own when it runs later.
 */
internal fun Document.addMessageSound() {
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Messenger controls: expected one application")
    val packageName = documentElement.getAttribute("package").ifEmpty { throw PatchException("Messenger controls: the manifest has no package") }
    application.appendChild(createElement("provider").also { node ->
        listOf("name" to SOUND_PROVIDER, "authorities" to packageName + SOUND_AUTHORITY_SUFFIX, "exported" to "false",
            "grantUriPermissions" to "true").forEach { (name, value) -> node.setAttribute("android:$name", value) }
    })
}
internal const val OWN_CHAT_SOUNDS_CALL =
    "Lapp/hushmessenger/extension/OwnChatSounds;->rawSound(Landroid/content/res/Resources;I)Landroid/content/res/AssetFileDescriptor;"
internal const val OWN_CHAT_SOUNDS_STREAM_CALL = "Lapp/hushmessenger/extension/OwnChatSounds;->stream(II)I"
internal const val OWN_CHAT_SOUNDS_LEVEL_CALL = "Lapp/hushmessenger/extension/OwnChatSounds;->level(FI)F"
private const val PLAYER_VOLUME = "Landroid/media/MediaPlayer;->setVolume(FF)V"
private const val RAW_SOUND_OPEN = "Landroid/content/res/Resources;->openRawResourceFd(I)Landroid/content/res/AssetFileDescriptor;"
private const val RAW_SOUND_SOURCE = "Landroid/media/MediaPlayer;->setDataSource(Ljava/io/FileDescriptor;JJ)V"
private val RAW_SOUND_READS = listOf("getFileDescriptor()Ljava/io/FileDescriptor;", "getStartOffset()J", "getLength()J", "close()V")
    .map { "Landroid/content/res/AssetFileDescriptor;->$it" }

/** The open call's index, its resources, id and stream registers, and whether the hook is in. */
internal class RawSoundSite(val call: Int, val resources: Int, val id: Int, val stream: Int, val hooked: Boolean)

private fun Instruction.rawSoundCall(): String? = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString()

private fun Instruction.soundRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Instruction.soundWrites(register: Int) = opcode.setsRegister() && this is OneRegisterInstruction &&
    (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

/** Whether [this] is a call to the extension's stream answer on [id] and [stream], followed by its move-result into [stream]. */
private fun List<Instruction>.streamCallAt(at: Int, id: Int, stream: Int): Boolean {
    val call = getOrNull(at) ?: return false
    val result = getOrNull(at + 1) ?: return false
    return (call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE) &&
        call.rawSoundCall() == OWN_CHAT_SOUNDS_STREAM_CALL && call.soundRegisters() == listOf(id, stream) &&
        result.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == stream
}

/** Whether [this] is a call to the extension's level answer on [volume] and [id], followed by its move-result into [volume]. */
private fun List<Instruction>.levelCallAt(at: Int, volume: Int, id: Int): Boolean {
    val call = getOrNull(at) ?: return false
    val result = getOrNull(at + 1) ?: return false
    return (call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE) &&
        call.rawSoundCall() == OWN_CHAT_SOUNDS_LEVEL_CALL && call.soundRegisters() == listOf(volume, id) &&
        result.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == volume
}

/** The player's sound method by its outline alone: static `(Player, F, I, I, Z)Z` on the player's own class. */
internal fun Method.isRawSoundPlayer(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "Z" && implementation != null &&
        parameterTypes.map { it.toString() } == listOf(definingClass, "F", "I", "I", "Z")

/** A call to a method with the sound method's outline. */
private fun Instruction.callsRawSoundPlayer(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val called = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return called.returnType == "Z" && called.parameterTypes.map { it.toString() } == listOf(called.definingClass, "F", "I", "I", "Z")
}

/** Where the hook goes in [this], or null when it isn't the sound method's stock or hooked shape. */
internal fun Method.rawSoundSite(): RawSoundSite? {
    if (!isRawSoundPlayer()) return null
    val code = implementation!!.instructions.toList()
    val id = implementation!!.registerCount - 3
    val stream = id + 1
    val volume = id - 1
    val stock = code.indices.filter { code[it].opcode == Opcode.INVOKE_VIRTUAL && code[it].rawSoundCall() == RAW_SOUND_OPEN }
    val hooked = code.indices.filter { code[it].opcode == Opcode.INVOKE_STATIC && code[it].rawSoundCall() == OWN_CHAT_SOUNDS_CALL }
    val streams = code.count { it.rawSoundCall() == OWN_CHAT_SOUNDS_STREAM_CALL }
    val levels = code.count { it.rawSoundCall() == OWN_CHAT_SOUNDS_LEVEL_CALL }
    val call = when {
        stock.size == 1 && hooked.isEmpty() && streams == 0 && levels == 0 -> stock.single()
        stock.isEmpty() && hooked.size == 1 && streams == 1 && levels == 1 && code.streamCallAt(0, id, stream) &&
            code.levelCallAt(2, volume, id) -> hooked.single()
        else -> return null
    }
    val open = code[call] as FiveRegisterInstruction
    if (open.registerCount != 2 || open.registerD != id) return null
    val result = code.getOrNull(call + 1)
    if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) return null
    // The descriptor goes to the player as its file, offset and length, and is closed after.
    val descriptor = (result as OneRegisterInstruction).registerA
    val reads = code.filter { it.opcode == Opcode.INVOKE_VIRTUAL && (it as FiveRegisterInstruction).registerCount == 1 && it.registerC == descriptor }
        .mapNotNull { it.rawSoundCall() }.toSet()
    if (!reads.containsAll(RAW_SOUND_READS) || code.count { it.rawSoundCall() == RAW_SOUND_SOURCE } != 1) return null
    return RawSoundSite(call, open.registerC, id, stream, hooked.isNotEmpty())
}

/** The methods with the sound method's outline, held to its whole shape by the finder. */
internal val rawSoundPlayers = methodCheck { _, method -> method.isRawSoundPlayer() }

internal fun findOwnChatSounds(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(rawSoundPlayers.methods(classes).filter { it.rawSoundSite() != null }.singleOrNull())

internal fun MutableMethod.validateOwnChatSounds(): RawSoundSite = rawSoundSite()
    ?: throw PatchException("Messenger controls: the chat sound player ${hookId()} no longer matches the tested build")

/**
 * Messenger's open of the raw sound goes through the extension, which reads the same resources and id, and the stream
 * and volume go through it first. The volume, id and stream are the second to fourth parameters, so they sit side by side.
 */
internal fun MutableMethod.injectOwnChatSounds() {
    val site = validateOwnChatSounds()
    if (site.hooked) return
    replaceInstruction(site.call, "invoke-static {v${site.resources}, v${site.id}}, $OWN_CHAT_SOUNDS_CALL")
    addInstructions(0, """
        invoke-static/range {v${site.id} .. v${site.stream}}, $OWN_CHAT_SOUNDS_STREAM_CALL
        move-result v${site.stream}
        invoke-static/range {v${site.id - 1} .. v${site.id}}, $OWN_CHAT_SOUNDS_LEVEL_CALL
        move-result v${site.id - 1}
    """.trimIndent())
}

/**
 * #224: the volume choice for a sound Messenger gets ready before it plays. One Runnable of the sound player calls the
 * sound method with play off, so the method opens the sound and leaves the stream alone, then sets the player's audio
 * attributes itself, on the stream it passed in:
 *
 *     invoke-static {vP, vVolume, vId, vS, vPlay}, Player;->sound(Player, F, I, I, Z)Z     <- the hook goes before this
 *     ...
 *     invoke-virtual {vB, vS}, AudioAttributes$Builder;->setLegacyStreamType(I)AudioAttributes$Builder;
 *
 * The id and stream go to the extension's stream answer right before the call, and vS holds its answer from there on, so
 * the attributes get the picked stream too. Nothing between the call and the attributes writes vS. The volume works the
 * same way: the Runnable sets the player to the volume it passed the sound method, after the call,
 *
 *     invoke-virtual {vM, vVolume, vVolume}, MediaPlayer;->setVolume(F, F)V
 *
 * so the volume and id go to the extension's level answer before the stream's, and vVolume holds its answer from there
 * on. Nothing between the call and the volume writes vVolume.
 */
internal const val OWN_CHAT_SOUNDS_PREPARED = "own_chat_sounds_prepared"
private const val LEGACY_STREAM = "Landroid/media/AudioAttributes\$Builder;->setLegacyStreamType(I)Landroid/media/AudioAttributes\$Builder;"

/** The sound call's index, its volume, id and stream registers, and whether the hook is in. */
internal class PreparedSoundSite(val call: Int, val volume: Int, val id: Int, val stream: Int, val hooked: Boolean)

/** The one call after [call] that sets [register] as the value its second argument (and, with [twice], third) takes, unwritten before it. */
private fun List<Instruction>.setAfter(call: Int, method: String, register: Int, twice: Boolean): Boolean {
    val set = indices.filter { this[it].opcode == Opcode.INVOKE_VIRTUAL && this[it].rawSoundCall() == method }.singleOrNull() ?: return false
    val arguments = this[set].soundRegisters()
    if (set < call || arguments.getOrNull(1) != register || (twice && arguments.getOrNull(2) != register)) return false
    return (call + 1 until set).none { this[it].soundWrites(register) }
}

internal fun Method.preparedSoundSite(): PreparedSoundSite? {
    if (name != "run" || returnType != "V" || parameterTypes.isNotEmpty() || AccessFlags.STATIC.isSet(accessFlags)) return null
    val code = implementation?.instructions?.toList() ?: return null
    val call = code.indices.filter { code[it].callsRawSoundPlayer() }.singleOrNull() ?: return null
    val arguments = code[call].soundRegisters()
    if (arguments.size != 5) return null
    val volume = arguments[1]
    val id = arguments[2]
    val stream = arguments[3]
    // The extension calls name their registers in four bits.
    if (id > 15 || stream > 15 || volume > 15 || setOf(volume, id, stream).size != 3) return null
    if (!code.setAfter(call, LEGACY_STREAM, stream, twice = false) || !code.setAfter(call, PLAYER_VOLUME, volume, twice = true)) return null
    val streams = code.count { it.rawSoundCall() == OWN_CHAT_SOUNDS_STREAM_CALL }
    val levels = code.count { it.rawSoundCall() == OWN_CHAT_SOUNDS_LEVEL_CALL }
    val hooked = call >= 4 && code.levelCallAt(call - 4, volume, id) && code.streamCallAt(call - 2, id, stream)
    if (streams != (if (hooked) 1 else 0) || levels != streams) return null
    return PreparedSoundSite(call, volume, id, stream, hooked)
}

internal val preparedSoundRunners = methodCheck { _, method -> method.preparedSoundSite() != null }

internal fun findPreparedChatSounds(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(preparedSoundRunners.methods(classes).singleOrNull())

internal fun MutableMethod.validatePreparedChatSounds(): PreparedSoundSite = preparedSoundSite()
    ?: throw PatchException("Messenger controls: ${hookId()} isn't the chat sound player's prepared sound")

internal fun MutableMethod.injectPreparedChatSounds() {
    val site = validatePreparedChatSounds()
    if (site.hooked) return
    addInstructionsAtControlFlowLabel(site.call, """
        invoke-static {v${site.volume}, v${site.id}}, $OWN_CHAT_SOUNDS_LEVEL_CALL
        move-result v${site.volume}
        invoke-static {v${site.id}, v${site.stream}}, $OWN_CHAT_SOUNDS_STREAM_CALL
        move-result v${site.stream}
    """.trimIndent())
}

/**
 * #224: a Delivered sound, which Messenger doesn't have. The open chat's thread update receiver, told that a delivery
 * receipt came for that chat, starts an FbTrace entry for it:
 *
 *     const-string vA, "op"                                <- the hook goes before this
 *     const-string vB, "delivery_receipt_rendered"
 *     invoke-interface {vM, vA, vB}, Map;->put(Object, Object)Object
 *
 * The extension plays the sound picked for Delivered there, and nothing when none is.
 */
internal const val OWN_CHAT_SOUNDS_DELIVERED = "own_chat_sounds_delivered"
internal const val OWN_CHAT_SOUNDS_DELIVERED_CALL = "Lapp/hushmessenger/extension/OwnChatSounds;->delivered()V"
private const val DELIVERED_TRACE = "delivery_receipt_rendered"
private const val MAP_PUT = "Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

private fun Instruction.soundString(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** The "op" load's index and whether the hook is in, or null when the method doesn't trace exactly one delivery receipt. */
internal class DeliveredSoundSite(val at: Int, val hooked: Boolean)

internal fun Method.deliveredSoundSite(): DeliveredSoundSite? {
    val code = implementation?.instructions?.toList() ?: return null
    val traces = (0 until code.size - 2).filter { at ->
        val op = code[at]
        val value = code[at + 1]
        val put = code[at + 2]
        (op.opcode == Opcode.CONST_STRING || op.opcode == Opcode.CONST_STRING_JUMBO) && op.soundString() == "op" &&
            (value.opcode == Opcode.CONST_STRING || value.opcode == Opcode.CONST_STRING_JUMBO) && value.soundString() == DELIVERED_TRACE &&
            put.opcode == Opcode.INVOKE_INTERFACE && put.rawSoundCall() == MAP_PUT &&
            put.soundRegisters().drop(1) == listOf((op as OneRegisterInstruction).registerA, (value as OneRegisterInstruction).registerA)
    }
    val at = traces.singleOrNull() ?: return null
    val calls = code.indices.filter { code[it].rawSoundCall() == OWN_CHAT_SOUNDS_DELIVERED_CALL }
    val hooked = calls == listOf(at - 1) && code[at - 1].opcode == Opcode.INVOKE_STATIC
    if (calls.isNotEmpty() && !hooked) return null
    return DeliveredSoundSite(at, hooked)
}

/** A site always loads DELIVERED_TRACE, so the walk's string index goes first. */
internal val deliveredSoundReceivers = MethodCheck {
    val trace = StringMatch(DELIVERED_TRACE)
    val test: MethodTest = { _, method -> trace.inCode(method) && method.deliveredSoundSite() != null }
    test
}

internal fun findDeliveredChatSound(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(deliveredSoundReceivers.methods(classes).singleOrNull())

internal fun MutableMethod.validateDeliveredChatSound(): DeliveredSoundSite = deliveredSoundSite()
    ?: throw PatchException("Messenger controls: ${hookId()} isn't the open chat's delivery receipt")

internal fun MutableMethod.injectDeliveredChatSound() {
    val site = validateDeliveredChatSound()
    if (site.hooked) return
    addInstructionsAtControlFlowLabel(site.at, "invoke-static {}, $OWN_CHAT_SOUNDS_DELIVERED_CALL")
}
