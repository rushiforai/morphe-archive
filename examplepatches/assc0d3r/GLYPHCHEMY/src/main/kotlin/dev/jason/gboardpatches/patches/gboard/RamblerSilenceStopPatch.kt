package dev.jason.gboardpatches.patches.gboard

import dev.jason.gboardpatches.patches.shared.isPatchOwned
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

// Gboard's VoiceInputManager stops listening (keeping the text) when its timeout runs out; for
// Rambler that timer is a fixed five-minute session limit. This patch lets the user pick a silence
// time: the timer gets that length and restarts when microphone audio detects speech, with Gboard's
// speech level retained as a fallback. Rambler sends no transcript text until it stops.

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val RAMBLER_SETTINGS_SCREEN = "res/xml/setting_rambler_voice_typing.xml"
private const val RECOGNIZER_CALLBACK = "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager\$RecognizerCallback"
private const val SILENCE_RUNTIME = "Ldev/jason/gboardpatches/extension/rambler/GboardRamblerSilenceRuntime;"
private const val AUDIO_RUNTIME = "Ldev/jason/gboardpatches/extension/rambler/GboardRamblerAudioRuntime;"
private const val AUDIO_RECORD = "Landroid/media/AudioRecord;"
private val supportedAudioReadDescriptors = setOf(
    "([BII)I",
    "([SII)I",
    "(Ljava/nio/ByteBuffer;II)I",
    "(Ljava/nio/ByteBuffer;I)I",
)
private const val DURATION = "Lj\$/time/Duration;"
private const val STRING = "Ljava/lang/String;"

internal const val SILENCE_KEY = "morphe_rambler_silence_stop"
private const val START_HELPER = "morpheRamblerSilenceStart"
private const val LEVEL_HELPER = "morpheRamblerSilenceLevel"
private const val STOP_LISTENING_HELPER = "morpheRamblerStockStopListening"

private val silenceTexts = mapOf(
    "values" to listOf(
        "Stop after silence",
        "Stops Rambler and keeps the text after this long without new speech: %s",
        "Off", "3 seconds", "5 seconds", "8 seconds", "10 seconds",
    ),
    "values-nl" to listOf(
        "Stoppen na stilte",
        "Stopt Rambler en houdt de tekst na zo lang zonder nieuwe spraak: %s",
        "Uit", "3 seconden", "5 seconden", "8 seconden", "10 seconden",
    ),
)
private val silenceStringNames = listOf(
    "morphe_rambler_silence_title", "morphe_rambler_silence_summary",
    "morphe_rambler_silence_off", "morphe_rambler_silence_3", "morphe_rambler_silence_5",
    "morphe_rambler_silence_8", "morphe_rambler_silence_10",
)
private val silenceValues = listOf("0", "3", "5", "8", "10")
/** Seconds of silence after which Rambler stops when the user never picked a time. */
internal const val SILENCE_DEFAULT = "3"

/** Adds the Stop after silence choice in its own card, just above Help & feedback. */
internal fun addSilenceStopPreference(screen: Document) {
    val root = screen.documentElement
    val nodes = screen.getElementsByTagName("*")
    if ((0 until nodes.length).any { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "key") == SILENCE_KEY }) {
        throw PatchException("Stop after silence is already in the Rambler settings")
    }
    val categories = (0 until root.childNodes.length).map(root.childNodes::item).filterIsInstance<Element>()
        .filter { it.tagName.endsWith("PreferenceCategory") }
    val help = categories.lastOrNull() ?: throw PatchException("Rambler voice typing settings have no preference category")
    val category = screen.createElement(help.tagName)
    category.appendChild(screen.createElement("ListPreference").apply {
        setAttributeNS(ANDROID_NS, "android:key", SILENCE_KEY)
        setAttributeNS(ANDROID_NS, "android:persistent", "true")
        setAttributeNS(ANDROID_NS, "android:defaultValue", SILENCE_DEFAULT)
        setAttributeNS(ANDROID_NS, "android:title", "@string/${silenceStringNames[0]}")
        setAttributeNS(ANDROID_NS, "android:dialogTitle", "@string/${silenceStringNames[0]}")
        setAttributeNS(ANDROID_NS, "android:summary", "@string/${silenceStringNames[1]}")
        setAttributeNS(ANDROID_NS, "android:entries", "@array/morphe_rambler_silence_entries")
        setAttributeNS(ANDROID_NS, "android:entryValues", "@array/morphe_rambler_silence_values")
    })
    root.insertBefore(category, help)
}

/** The two string arrays behind the choice; entries point at the translated strings. */
internal fun addSilenceStopArrays(arrays: Document) {
    fun array(name: String, items: List<String>) = arrays.createElement("string-array").apply {
        setAttribute("name", name)
        items.forEach { item -> appendChild(arrays.createElement("item").apply { textContent = item }) }
    }
    arrays.documentElement.appendChild(array("morphe_rambler_silence_entries", silenceStringNames.drop(2).map { "@string/$it" }))
    arrays.documentElement.appendChild(array("morphe_rambler_silence_values", silenceValues))
}

private val silenceStopSettings = resourcePatch(
    description = "Add Stop after silence to Gboard settings → Voice typing → Rambler.",
) {
    compatibleWith(gboard)

    execute {
        for ((folder, texts) in silenceTexts) {
            val path = "res/$folder/strings.xml"
            if (folder != "values" && !get(path).isFile) continue
            document(path).use { strings ->
                for ((name, value) in silenceStringNames.zip(texts)) {
                    strings.documentElement.appendChild(strings.createElement("string").apply {
                        setAttribute("name", name)
                        // %s is filled in by the list with the chosen entry.
                        if (value.contains("%s")) setAttribute("formatted", "false")
                        textContent = value
                    })
                }
            }
        }
        if (!get("res/values/arrays.xml").isFile) throw PatchException("res/values/arrays.xml not found")
        document("res/values/arrays.xml").use(::addSilenceStopArrays)
        if (!get(RAMBLER_SETTINGS_SCREEN).isFile) throw PatchException("$RAMBLER_SETTINGS_SCREEN not found")
        document(RAMBLER_SETTINGS_SCREEN).use(::addSilenceStopPreference)
    }
}

private fun Method.strings() = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}.orEmpty()

private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun FieldReference.smali() = "$definingClass->$name:$type"

private fun MethodReference.isAudioRecordRead() =
    definingClass == AUDIO_RECORD && name == "read" && returnType == "I"
private fun MethodReference.audioReadDescriptor() =
    "(${parameterTypes.joinToString("")})$returnType"

/** What the helpers need from Gboard's voice input manager, read from onTranscriptionUpdate. */
private class SilenceTimerWiring(
    val manager: FieldReference,
    val ramblerSession: FieldReference,
    val timer: FieldReference,
    val restart: MethodReference,
    val setLength: MethodReference,
    val preferences: FieldReference,
    val readString: MethodReference,
)

context(context: BytecodePatchContext)
private fun silenceTimerWiring(callbackType: String, update: Method): SilenceTimerWiring {
    val instructions = update.implementation!!.instructions.toList()
    val fields = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
    val manager = fields.firstOrNull { it.getDefiningClass() == callbackType && !it.getType().startsWith("[") && it.getType().startsWith("L") }
        ?: throw PatchException("Voice input manager field not found in onTranscriptionUpdate")
    val ramblerSession = instructions.filter { it.opcode == Opcode.IGET_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }.filter { it.getDefiningClass() == manager.getType() }
        .distinct().singleOrNull() ?: throw PatchException("Rambler session flag not found in onTranscriptionUpdate")
    // The timer is the manager field whose no-argument void method is called right after it is read.
    val timerRead = instructions.indices.singleOrNull { index ->
        val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
        val next = instructions.getOrNull(index + 1)
        val call = (next as? ReferenceInstruction)?.reference as? MethodReference
        instructions[index].opcode == Opcode.IGET_OBJECT && field?.getDefiningClass() == manager.getType() &&
            next?.opcode == Opcode.INVOKE_VIRTUAL && call?.getDefiningClass() == field.getType() &&
            call.getParameterTypes().isEmpty() && call.getReturnType() == "V"
    } ?: throw PatchException("Timeout timer restart not found in onTranscriptionUpdate")
    val timer = (instructions[timerRead] as ReferenceInstruction).reference as FieldReference
    val restart = (instructions[timerRead + 1] as ReferenceInstruction).reference as MethodReference
    val timerClass = context.classDefBy(timer.type)
    val setLength = timerClass.getMethods().singleOrNull {
        it.getReturnType() == "V" && it.getParameterTypes().map(CharSequence::toString) == listOf(DURATION)
    } ?: throw PatchException("Timeout timer has no length setter")
    val preferences = fields.distinct().filter { it.getDefiningClass() == manager.getType() && it.getType().startsWith("L") }
        .singleOrNull { field ->
            context.classDefByOrNull(field.getType())?.methods?.any {
                it.getName() == "d" && it.getReturnType() == STRING && it.getParameterTypes().map(CharSequence::toString) == listOf(STRING, STRING)
            } == true
        } ?: throw PatchException("Gboard preferences not reachable from onTranscriptionUpdate")
    val read = context.classDefBy(preferences.getType()).methods.single {
        it.getName() == "d" && it.getReturnType() == STRING && it.getParameterTypes().map(CharSequence::toString) == listOf(STRING, STRING)
    }
    return SilenceTimerWiring(
        manager, ramblerSession, timer, restart,
        ImmutableMethodReference(timerClass.getType(), setLength.getName(), setLength.getParameterTypes(), "V"),
        preferences,
        ImmutableMethodReference(preferences.getType(), read.getName(), read.getParameterTypes(), STRING),
    )
}

private val silenceStopTimer = bytecodePatch(
    description = "Let Gboard's voice timeout stop Rambler after the chosen silence.",
) {
    compatibleWith(gboard)

    execute {
        val owners = classDefByStrings(RECOGNIZER_CALLBACK, StringComparisonType.EQUALS)
            .filterNot { isPatchOwned(it.getType()) }
        val owner = owners.singleOrNull { owner -> owner.getMethods().any { "onTranscriptionUpdate" in it.strings() } }
            ?: throw PatchException("VoiceInputManager recognizer callback not found")
        val callback = mutableClassDefBy(owner.type)
        fun named(log: String) = callback.getMethods().singleOrNull { !AccessFlags.STATIC.isSet(it.getAccessFlags()) && log in it.strings() }
            ?: throw PatchException("Recognizer callback $log not found")
        val start = named("onStartSuccess")
        val update = named("onTranscriptionUpdate")
        val wiring = silenceTimerWiring(callback.getType(), update)
        val ofSeconds = classDefByOrNull(DURATION)?.methods?.singleOrNull {
            it.getName() == "ofSeconds" && it.getParameterTypes().map(CharSequence::toString) == listOf("J")
        } ?: throw PatchException("Duration.ofSeconds is not in this Gboard build")

        val manager = mutableClassDefBy(wiring.manager.getType())
        val stopListening = manager.getMethods().singleOrNull { method ->
            !AccessFlags.STATIC.isSet(method.getAccessFlags()) && method.getReturnType() == "V" && method.getParameterTypes().size == 1 &&
                "stopListeningVoice" in method.strings()
        } ?: throw PatchException("VoiceInputManager stopListeningVoice not found")
        val stopParameter = stopListening.getParameterTypes().single().toString()
        if (!stopParameter.startsWith("L") && !stopParameter.startsWith("[")) {
            throw PatchException("VoiceInputManager stopListeningVoice parameter is not an object")
        }

        fun addHelper(name: String, parameters: List<String>, registers: Int, body: List<String>) {
            if (callback.getMethods().any { it.getName() == name }) throw PatchException("$name already exists")
            callback.getMethods().add(ImmutableMethod(
                callback.getType(), name, parameters.map { ImmutableMethodParameter(it, null, null) }, "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(registers),
            ).toMutable().apply { addInstructions(0, body.joinToString("\n")) })
        }
        // The settings screen writes Gboard's default preferences; the manager's own preferences
        // object is the separate private file, so read the choice through the default instance.
        val contextField = manager.getFields().singleOrNull { it.getType() == "Landroid/content/Context;" }
            ?: throw PatchException("VoiceInputManager has no single Context field")
        val defaultPreferences = classDefBy(wiring.preferences.getType()).methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.getAccessFlags()) && it.getReturnType() == wiring.preferences.getType() &&
                it.getParameterTypes().map(CharSequence::toString) == listOf("Landroid/content/Context;")
        } ?: throw PatchException("Gboard default preferences accessor not found")
        val levelUpdate = named("onSpeechLevelUpdate")
        if (levelUpdate.parameterTypes.map(CharSequence::toString) != listOf("I")) throw PatchException("onSpeechLevelUpdate changed shape")

        // Start: arm the timer with the chosen seconds for a Rambler session (and log the session).
        addHelper(START_HELPER, listOf(callback.getType()), 7, listOf(
            "iget-object v0, p0, ${wiring.manager.smali()}",
            "iget-boolean v1, v0, ${wiring.ramblerSession.smali()}",
            // Android stores a list's default only once its screen is shown: unset means the default.
            "const-string v3, \"$SILENCE_DEFAULT\"",
            "iget-object v2, v0, ${wiring.manager.getType()}->${contextField.getName()}:Landroid/content/Context;",
            "if-eqz v2, :read",
            "invoke-static {v2}, ${wiring.preferences.getType()}->${defaultPreferences.name}(Landroid/content/Context;)${wiring.preferences.getType()}",
            "move-result-object v2",
            "if-eqz v2, :read",
            "const-string v4, \"$SILENCE_KEY\"",
            "invoke-virtual {v2, v4, v3}, ${wiring.readString.smali()}",
            "move-result-object v3",
            ":read",
            "invoke-static {v1, v3}, $SILENCE_RUNTIME->onSessionStart(Z$STRING)J",
            "move-result-wide v1",
            "const-wide/16 v3, 0x0",
            "cmp-long v5, v1, v3",
            "if-lez v5, :done",
            "invoke-static {v1, v2}, $DURATION->${ofSeconds.name}(J)$DURATION",
            "move-result-object v1",
            "iget-object v2, v0, ${wiring.timer.smali()}",
            "invoke-virtual {v2, v1}, ${wiring.setLength.smali()}",
            ":done",
            "return-void",
        ))
        // Speech level: restart the countdown while the level shows speech.
        addHelper(LEVEL_HELPER, listOf(callback.getType(), "I"), 6, listOf(
            "iget-object v0, p0, ${wiring.manager.smali()}",
            "iget-boolean v1, v0, ${wiring.ramblerSession.smali()}",
            "invoke-static {v1, p1}, $SILENCE_RUNTIME->onSpeechLevel(ZI)Z",
            "move-result v1",
            "if-eqz v1, :done",
            "iget-object v2, v0, ${wiring.timer.smali()}",
            "invoke-virtual {v2}, ${wiring.restart.smali()}",
            ":done",
            "return-void",
        ))
        start.addInstructions(0, "invoke-static {p0}, ${callback.getType()}->$START_HELPER(${callback.getType()})V")
        levelUpdate.addInstructions(0, "invoke-static {p0, p1}, ${callback.getType()}->$LEVEL_HELPER(${callback.getType()}I)V")

        val readers = mutableListOf<Pair<String, String>>()
        classDefForEach { definition ->
            if (isPatchOwned(definition.type)) return@classDefForEach
            definition.getMethods().forEach { method ->
                if (method.implementation?.instructions?.any { instruction ->
                        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        reference?.isAudioRecordRead() == true
                    } == true) {
                    readers += definition.type to
                        "${method.getName()}${method.getParameterTypes().joinToString("")}${method.getReturnType()}"
                }
            }
        }
        if (readers.isEmpty()) throw PatchException("AudioRecord microphone reads not found")
        var microphoneReadsRouted = 0
        readers.distinct().forEach { (type, signature) ->
            val method = mutableClassDefBy(type).methods.first {
                "${it.getName()}${it.getParameterTypes().joinToString("")}${it.getReturnType()}" == signature
            }
            method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEachIndexed
                if (!reference.isAudioRecordRead()) return@forEachIndexed
                val descriptor = reference.audioReadDescriptor()
                if (descriptor !in supportedAudioReadDescriptors) {
                    throw PatchException("Unsupported AudioRecord.read signature: $descriptor")
                }
                val target = "$AUDIO_RUNTIME->read($AUDIO_RECORD" +
                    reference.getParameterTypes().joinToString("") + ")${reference.getReturnType()}"
                val replacement = when (instruction) {
                    is Instruction35c -> {
                        val registers = listOf(
                            instruction.registerC,
                            instruction.registerD,
                            instruction.registerE,
                            instruction.registerF,
                            instruction.registerG,
                        ).take(instruction.registerCount).joinToString(", ") { "v$it" }
                        "invoke-static {$registers}, $target"
                    }
                    is Instruction3rc -> {
                        val last = instruction.startRegister + instruction.registerCount - 1
                        "invoke-static/range {v${instruction.startRegister} .. v$last}, $target"
                    }
                    else -> throw PatchException("Unexpected AudioRecord.read instruction in $type")
                }
                method.replaceInstruction(index, replacement)
                microphoneReadsRouted++
            }
        }
        if (microphoneReadsRouted == 0) throw PatchException("AudioRecord microphone reads were not routed")

        // Guard the original method so a late timeout cannot stop an already-ended Rambler session twice.
        if (manager.getMethods().any { it.getName() == STOP_LISTENING_HELPER }) {
            throw PatchException("$STOP_LISTENING_HELPER already exists")
        }
        val stockStop = ImmutableMethod(
            stopListening.getDefiningClass(),
            STOP_LISTENING_HELPER,
            stopListening.parameters,
            stopListening.getReturnType(),
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            stopListening.annotations,
            stopListening.hiddenApiRestrictions,
            stopListening.implementation,
        ).toMutable()
        manager.getMethods().remove(stopListening)
        manager.getMethods().add(stockStop)
        manager.getMethods().add(ImmutableMethod(
            stopListening.getDefiningClass(),
            stopListening.name,
            stopListening.parameters,
            stopListening.getReturnType(),
            stopListening.getAccessFlags(),
            stopListening.annotations,
            stopListening.hiddenApiRestrictions,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(0, """
                invoke-static {p0}, $SILENCE_RUNTIME->shouldAllowStop(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :done
                invoke-direct {p0, p1}, ${stopListening.getDefiningClass()}->$STOP_LISTENING_HELPER($stopParameter)V
                :done
                return-void
            """.trimIndent())
        })
    }
}

@Suppress("unused")
val ramblerSilenceStop = bytecodePatch(
    name = "Rambler stop after silence",
    description = "Stops Rambler after silence and keeps the text, using microphone speech detection with Gboard's " +
        "speech-level fallback. Change the time (3, 5, 8 or 10 seconds) or switch it off under Gboard settings → " +
        "Voice typing → Rambler → Stop after silence. Requires Rambler voice typing.",
) {
    compatibleWith(gboard)
    dependsOn(originalInput, ramblerVoiceTyping, silenceStopSettings, silenceStopTimer)
}

