package app.zaxor.patches.maps.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.maps.navigation.voiceSynthesisRouterPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val PROVIDER_SPEECH = "Lnl/johninnl/navigation/startup/ProviderSpeech;"
private const val TTS_CONSTRUCTOR =
    "Landroid/speech/tts/TextToSpeech;-><init>(Landroid/content/Context;Landroid/speech/tts/TextToSpeech\$OnInitListener;Ljava/lang/String;)V"
private const val STRING_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"

/**
 * Maps only declares Google TTS in <queries>. Android 11+ package visibility then hides
 * the user's default engine, so `new TextToSpeech(context, listener)` silently falls back
 * to Google. Declare the standard TTS service intent so the selected engine is visible.
 */
private val mapsSystemVoiceResources = resourcePatch {
    execute {
        val android = "http://schemas.android.com/apk/res/android"
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val queries = (0 until doc.getElementsByTagName("queries").length)
                .map { doc.getElementsByTagName("queries").item(it) as Element }
                .firstOrNull() ?: doc.createElement("queries").also(root::appendChild)
            val hasTts = (0 until queries.getElementsByTagName("intent").length).any { i ->
                val intent = queries.getElementsByTagName("intent").item(i) as Element
                (0 until intent.getElementsByTagName("action").length).any { j ->
                    (intent.getElementsByTagName("action").item(j) as Element)
                        .getAttributeNS(android, "name") == "android.intent.action.TTS_SERVICE"
                }
            }
            if (!hasTts) {
                queries.appendChild(doc.createElement("intent").apply {
                    appendChild(doc.createElement("action").apply {
                        setAttributeNS(android, "android:name", "android.intent.action.TTS_SERVICE")
                    })
                })
            }
        }
    }
}

@Suppress("unused")
val mapsSystemVoicePatch = bytecodePatch(
    name = "Use the system voice for navigation",
    description = "Uses the phone's selected text-to-speech engine (e.g. DriveDeck, Sherpa-ONNX, Samsung TTS) for " +
        "Maps navigation instead of requiring Google TTS. Toggleable at runtime in Customization (off by default); " +
        "coexists cleanly with ElevenLabs voice.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(
        sharedExtensionPatch,
        activityContextHookPatch,
        applicationStartHookPatch,
        voiceSynthesisRouterPatch,
        mapsSystemVoiceResources,
    )

    execute {
        markZaxorPatched("systemVoicePatched")
        replaceMapsTtsConstructors()
        acceptMapsSystemEngine()
    }
}

/** Find every explicit Google-engine TextToSpeech construction by its call shape, not a class name. */
context(context: app.morphe.patcher.patch.BytecodePatchContext)
internal fun replaceMapsTtsConstructors() {
    var replaced = 0
    context.classDefForEach { cls ->
        if (ownExtensionClass(cls.type)) return@classDefForEach
        cls.methods.forEach { method ->
            val implementation = method.implementation ?: return@forEach
            val instructions = implementation.instructions.toList()
            val calls = instructions.withIndex().filter { (index, insn) ->
                (insn as? ReferenceInstruction)?.reference?.toString() == TTS_CONSTRUCTOR &&
                    (maxOf(0, index - 6) until index).any { at ->
                        ((instructions[at] as? ReferenceInstruction)?.reference as? StringReference)?.string == "com.google.android.tts"
                    }
            }
            if (calls.isNotEmpty()) {
                val mutable = context.mutableClassDefBy(cls.type).methods.single {
                    it.name == method.name && it.returnType == method.returnType &&
                        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
                }
                replaceMapsTtsConstructor(mutable)
                replaced += calls.size
            }
        }
    }
    if (replaced != 2 && replaced != 0) throw PatchException("Maps TTS constructors changed: expected 0 or 2, found $replaced")
    if (replaced == 0 && !alreadyHasProviderSpeechCall("create(Landroid/content/Context;Landroid/speech/tts/TextToSpeech\$OnInitListener;)Landroid/speech/tts/TextToSpeech;")) {
        throw PatchException("Maps TTS constructors changed: none found and no existing ProviderSpeech.create call")
    }
}

/** Accept the engine that completed initialization instead of requiring Google's package. */
context(context: app.morphe.patcher.patch.BytecodePatchContext)
internal fun acceptMapsSystemEngine() {
    var replaced = 0
    context.classDefForEach { cls ->
        if (ownExtensionClass(cls.type)) return@classDefForEach
        cls.methods.forEach { method ->
            val implementation = method.implementation ?: return@forEach
            val instructions = implementation.instructions.toList()
            val calls = instructions.withIndex().filter { (index, insn) ->
                (insn as? ReferenceInstruction)?.reference?.toString() == STRING_EQUALS &&
                    (maxOf(0, index - 8) until index).any { at ->
                        ((instructions[at] as? ReferenceInstruction)?.reference as? StringReference)?.string == "com.google.android.tts"
                    } &&
                    (maxOf(0, index - 8) until index).any { at ->
                        val mRef = (instructions[at] as? ReferenceInstruction)?.reference as? MethodReference
                        mRef != null && mRef.name == "a" && mRef.returnType == "Ljava/lang/String;" &&
                            mRef.parameterTypes.isEmpty() &&
                            context.classDefByOrNull(mRef.definingClass)?.fields?.any { f ->
                                f.type == "Landroid/speech/tts/TextToSpeech;"
                            } == true
                    }
            }
            if (calls.isNotEmpty()) {
                val mutable = context.mutableClassDefBy(cls.type).methods.single {
                    it.name == method.name && it.returnType == method.returnType &&
                        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
                }
                acceptMapsSystemEngine(mutable)
                replaced += calls.size
            }
        }
    }
    // 26.43 and 26.44 both validate the engine returned by the TTS getter.
    if (replaced != 1 && replaced != 0) throw PatchException("Maps TTS engine check changed: patched $replaced, expected 0 or 1")
    if (replaced == 0 && !alreadyHasProviderSpeechCall("acceptedEngine(Ljava/lang/String;)Z")) {
        throw PatchException("Maps TTS engine check changed: none found and no existing acceptedEngine call")
    }
}

/** Replace `new TextToSpeech(context, listener, "com.google.android.tts")` by the default-engine constructor. */
internal fun replaceMapsTtsConstructor(method: MutableMethod) {
    val matches = method.instructions.withIndex().filter {
        (it.value as? ReferenceInstruction)?.reference?.toString() == TTS_CONSTRUCTOR
    }
    if (matches.size != 1) throw PatchException("Maps TTS constructor changed: expected one, found ${matches.size}")
    val (index, instruction) = matches.single()
    val call = instruction as? FiveRegisterInstruction
        ?: throw PatchException("Maps TTS constructor is not a five-register call")
    if (call.registerCount != 4) throw PatchException("Maps TTS constructor takes ${call.registerCount} registers")
    val instance = call.registerC
    val context = call.registerD
    val listener = call.registerE
    method.replaceInstruction(index,
        "invoke-static {v$context, v$listener}, $PROVIDER_SPEECH->create(Landroid/content/Context;Landroid/speech/tts/TextToSpeech\$OnInitListener;)Landroid/speech/tts/TextToSpeech;")
    method.addInstruction(index + 1, "move-result-object v$instance")
}

/** Accept whichever engine completed initialization, not only Google's package. */
internal fun acceptMapsSystemEngine(method: MutableMethod) {
    val matches = method.instructions.withIndex().filter { (index, instruction) ->
        (instruction as? ReferenceInstruction)?.reference?.toString() == STRING_EQUALS &&
            index > 0 && ((method.getInstruction(index - 1) as? ReferenceInstruction)
                ?.reference as? StringReference)?.string == "com.google.android.tts"
    }
    if (matches.size != 1) throw PatchException("Maps TTS engine check changed: expected one, found ${matches.size}")
    val (index, instruction) = matches.single()
    val call = instruction as? FiveRegisterInstruction
        ?: throw PatchException("Maps TTS engine check is not a five-register call")
    if (call.registerCount != 2) throw PatchException("Maps TTS engine check takes ${call.registerCount} registers")
    val constReg = (method.getInstruction(index - 1) as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA
        ?: throw PatchException("Maps TTS engine check const-string has no registerA")
    val engineReg = when (constReg) {
        call.registerC -> call.registerD
        call.registerD -> call.registerC
        else -> throw PatchException("Maps TTS engine check const-string v$constReg not used in equals(v${call.registerC}, v${call.registerD})")
    }
    method.replaceInstruction(index,
        "invoke-static {v$engineReg}, $PROVIDER_SPEECH->acceptedEngine(Ljava/lang/String;)Z")
}


context(context: BytecodePatchContext)
private fun alreadyHasProviderSpeechCall(signature: String): Boolean {
    var found = false
    context.classDefForEach { cls ->
        if (ownExtensionClass(cls.type)) return@classDefForEach
        cls.methods.forEach { method ->
            val instructions = method.implementation?.instructions ?: return@forEach
            if (instructions.any { (it as? ReferenceInstruction)?.reference?.toString() == "$PROVIDER_SPEECH->$signature" }) {
                found = true
            }
        }
    }
    return found
}
