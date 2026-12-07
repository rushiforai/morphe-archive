package app.zaxor.patches.maps.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.screenHostPatch
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val BRIDGE = "Lapp/waze/elevenlabs/extension/MapsBridge;"
private const val ACTIVITY = "app.waze.elevenlabs.extension.ElevenLabsActivity"
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val STRING = "Ljava/lang/String;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val PREFERENCE_GROUP = "Landroidx/preference/PreferenceGroup;"

private object SpeechCacheFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("tts-cache"),
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Landroid/app/Application;" },
)

private object SoundVoiceSettingsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", STRING),
    strings = listOf("sound_voice_settings"),
)

private object PreferenceSetSummaryFingerprint : Fingerprint(
    definingClass = PREFERENCE,
    returnType = "V",
    parameters = listOf(CHAR_SEQUENCE),
    strings = listOf("Preference already has a SummaryProvider set."),
)

private object PreferenceSetKeyFingerprint : Fingerprint(
    definingClass = PREFERENCE,
    returnType = "V",
    parameters = listOf(STRING),
    strings = listOf("Preference does not have a key assigned."),
)

private object PreferenceGroupAddFingerprint : Fingerprint(
    definingClass = PREFERENCE_GROUP,
    returnType = "V",
    parameters = listOf(PREFERENCE),
    filters = listOf(methodCall(definingClass = "Ljava/util/Collections;", name = "binarySearch")),
)

private val elevenLabsSettingsActivityPatch = resourcePatch(
    description = "Declares the ElevenLabs voice settings activity.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            val existing = (0 until doc.getElementsByTagName("activity").length).any {
                (doc.getElementsByTagName("activity").item(it) as Element).getAttributeNS(ANDROID, "name") == ACTIVITY ||
                    (doc.getElementsByTagName("activity").item(it) as Element).getAttribute("android:name") == ACTIVITY
            }
            if (!existing) {
                application.appendChild(doc.createElement("activity").apply {
                    setAttributeNS(ANDROID, "android:name", ACTIVITY)
                    setAttributeNS(ANDROID, "android:exported", "false")
                    setAttributeNS(ANDROID, "android:excludeFromRecents", "true")
                    setAttributeNS(ANDROID, "android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                    setAttributeNS(ANDROID, "android:configChanges", "orientation|screenSize|screenLayout|keyboardHidden|uiMode")
                })
            }
        }
    }
}

private fun Instruction.elMethodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MutableMethod.elResultAfter(index: Int, what: String): Int {
    val next = instructions.getOrNull(index + 1)
    if (next?.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$what result is not kept")
    return index + 1
}

/**
 * Adds ElevenLabs AI voice synthesis for Google Maps navigation, routed cleanly through
 * [voiceSynthesisRouterPatch] so it coexists with "Use the system voice for navigation".
 * Based on Johnnycyan/waze-morphe-patches (GPL-3.0).
 */
@Suppress("unused")
val mapsElevenLabsVoicePatch = bytecodePatch(
    name = "ElevenLabs voice for navigation",
    description = "Speaks navigation instructions with an ElevenLabs AI voice. Adds an \"ElevenLabs voice\" entry " +
        "in Maps' Navigation Settings (Sound & voice) and Customization Hub for API key, voice, and model. " +
        "Falls back seamlessly to System TTS or Google's voice when disabled, unconfigured, or offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(
        sharedExtensionPatch,
        activityContextHookPatch,
        applicationStartHookPatch,
        screenHostPatch,
        voiceSynthesisRouterPatch,
        elevenLabsSettingsActivityPatch,
    )

    execute {
        markZaxorPatched("elevenLabsPatched")

        // The cache lookup: the queue's only one-argument call that returns a File.
        val queue = SpeechQueueFingerprint.method
        val lookups = queue.instructions.withIndex().filter { (_, insn) ->
            val ref = insn.elMethodRef() ?: return@filter false
            ref.returnType == "Ljava/io/File;" && ref.parameterTypes.size == 1
        }
        val lookup = lookups.singleOrNull()?.index
            ?: throw PatchException("Expected one cache lookup in the speech queue, found ${lookups.size}")
        val cached = queue.elResultAfter(lookup, "Cache lookup")
        val cachedReg = (queue.instructions[cached] as OneRegisterInstruction).registerA
        queue.addInstructions(
            cached + 1,
            """
                invoke-static/range {v$cachedReg .. v$cachedReg}, $BRIDGE->cachedVoice(Ljava/io/File;)Ljava/io/File;
                move-result-object v$cachedReg
            """,
        )

        // Runs before the cache reads its directory, so a cache filled with another voice is dropped.
        SpeechCacheFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $BRIDGE->initialize(Landroid/content/Context;)V",
        )

        // Settings entry: hand the "Sound & voice" category to the extension right after lookup.
        val settings = SoundVoiceSettingsFingerprint.method
        val categoryKey = settings.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "sound_voice_settings"
        }
        val find = (categoryKey + 1 until settings.instructions.size).firstOrNull {
            settings.instructions[it].elMethodRef() != null
        } ?: throw PatchException("Sound & voice category lookup not found")
        val category = settings.elResultAfter(find, "Sound & voice category lookup")
        val categoryReg = (settings.instructions[category] as OneRegisterInstruction).registerA
        settings.addInstructions(
            category + 1,
            "invoke-static/range {v$categoryReg .. v$categoryReg}, $BRIDGE->addSettingsEntry(Ljava/lang/Object;)V",
        )

        // androidx.preference method names for this build. Locals are unused at method entry.
        val summary = PreferenceSetSummaryFingerprint.method
        val title = PreferenceSetSummaryFingerprint.classDef.methods.filter { method ->
            method.returnType == "V" && method.name != summary.name &&
                method.parameterTypes.map { it.toString() } == listOf(CHAR_SEQUENCE)
        }.singleOrNull() ?: throw PatchException("Cannot identify Preference.setTitle")
        val key = PreferenceSetKeyFingerprint.method
        val add = PreferenceGroupAddFingerprint.method
        val locals = settings.implementation!!.registerCount - settings.parameterTypes.size - 1
        if (locals < 4) throw PatchException("Navigation settings have too few registers ($locals)")
        settings.addInstructions(
            0,
            """
                const-string v0, "${title.name}"
                const-string v1, "${summary.name}"
                const-string v2, "${key.name}"
                const-string v3, "${add.name}"
                invoke-static {v0, v1, v2, v3}, $BRIDGE->bindPreferences(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            """,
        )
    }
}
