package dev.jason.gboardpatches.patches.gboard.features.micunblock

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
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_1

private const val SHIZUKU_PERMISSION = "moe.shizuku.manager.permission.API_V23"
private const val SHIZUKU_PROVIDER = "rikka.shizuku.ShizukuProvider"
private const val AUTHORITY_RESOURCE = "gboard_mic_shizuku_authority"
private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/micunblock/MicUnblockRuntime;"

// Shizuku looks for a provider at "<package>.shizuku". Both names are declared because this patch
// can't tell whether Package Rename will apply. They live in a string so Package Rename does not
// see a literal package name it would have to rewrite.
private const val AUTHORITIES =
    "dev.jason.com.google.android.inputmethod.latin.shizuku;" +
        "com.google.android.inputmethod.latin.shizuku"

internal const val MIC_UNBLOCK_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.mic_unblock"

/**
 * The voice handler in Gboard 18.8.1. Its `g` method reads the key code from the first item of
 * the event's metadata array and branches on -10042 (start) and -10066 (stop). The hook is placed
 * after the `IGET` that loads that int, so it sees the same code without hardcoding the field name.
 */
private const val VOICE_HANDLER = "Lrlr;"
private const val EVENT_TYPE = "Ladan;"

/**
 * The runnable that turns the "dictating state changed" result into the NGA callback. Its first
 * `IGET_BOOLEAN` loads the dictating flag; the bool is still live for the log call, so calling the
 * runtime there does not disturb the stock path.
 */
private const val DICTATING_RUNNABLE = "Lrrs;"

/**
 * Declares the Shizuku permission and the provider Shizuku hands its binder to. If Key Mapper
 * Watchdog is installed too, its provider already owns "<package>.shizuku"; a second provider with
 * the same authority would be a duplicate, so this patch reuses that one instead.
 */
internal val gboardMicUnblockManifestPatch = resourcePatch(
    description = "Declare Shizuku access and mark the microphone unblock feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    // finalize runs after every other patch's execute, so a Key Mapper Watchdog provider added by
    // its patch is already in the manifest and can be reused instead of declaring a duplicate
    // "<package>.shizuku" authority.
    finalize {
        val stringValues = mutableMapOf<String, String>()
        document("res/values/strings.xml").use { document ->
            document.documentElement.childElements("string").forEach { element ->
                stringValues[element.getAttribute("name")] = element.textContent
            }
        }

        var addAuthorityResource = false
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.childElements("application").firstOrNull()
                ?: error("Could not find application element in AndroidManifest.xml")

            val hasPermission = manifest.childElements("uses-permission").any { element ->
                element.getAttributeNS(ANDROID_NS, "name") == SHIZUKU_PERMISSION
            }
            if (!hasPermission) {
                val permission = document.createElement("uses-permission")
                permission.setAttributeNS(ANDROID_NS, "android:name", SHIZUKU_PERMISSION)
                manifest.insertBefore(permission, application)
            }

            val hasShizukuProvider = application.childElements("provider").any { provider ->
                provider.getAttributeNS(ANDROID_NS, "name") == SHIZUKU_PROVIDER ||
                    provider.resolvedAuthorities(stringValues).any { authority ->
                        authority.endsWith(".shizuku")
                    }
            } || stringValues["immersive_keyboard_shizuku_authority"]
                ?.split(';')?.any { it.endsWith(".shizuku") } == true

            if (!hasShizukuProvider) {
                addAuthorityResource = true
                val provider = document.createElement("provider")
                provider.setAttributeNS(ANDROID_NS, "android:name", SHIZUKU_PROVIDER)
                provider.setAttributeNS(
                    ANDROID_NS,
                    "android:authorities",
                    "@string/$AUTHORITY_RESOURCE",
                )
                provider.setAttributeNS(ANDROID_NS, "android:enabled", "true")
                provider.setAttributeNS(ANDROID_NS, "android:exported", "true")
                provider.setAttributeNS(ANDROID_NS, "android:multiprocess", "false")
                provider.setAttributeNS(
                    ANDROID_NS,
                    "android:permission",
                    "android.permission.INTERACT_ACROSS_USERS_FULL",
                )
                application.appendChild(provider)
            }
        }

        if (addAuthorityResource) {
            document("res/values/strings.xml").use { document ->
                val entry = document.createElement("string")
                entry.setAttribute("name", AUTHORITY_RESOURCE)
                entry.setAttribute("translatable", "false")
                entry.textContent = AUTHORITIES
                document.documentElement.appendChild(entry)
            }
        }

        applyFeatureMarker(MIC_UNBLOCK_FEATURE_MARKER)
    }
}

/**
 * Hooks the two points where Gboard 18.8.1 knows dictation starts and stops. The runtime checks
 * the setting, the Shizuku permission and the current privacy state, so a hook firing on every
 * key or state change is harmless.
 */
internal val gboardMicUnblockBytecodePatch = bytecodePatch(
    description = "Observe Gboard voice start/stop for the microphone unblock.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        val voiceHandler = mutableClass(VOICE_HANDLER).methods.firstOrNull { method ->
            method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == EVENT_TYPE &&
                method.implementation != null
        } ?: error("Expected the Gboard 18.8.1 voice key handler in $VOICE_HANDLER.")

        if (!voiceHandler.callsRuntime("onVoiceKey")) {
            val index = voiceHandler.instructions.indexOfFirst { it.isIntFieldRead() }
            check(index >= 0) {
                "The Gboard voice handler does not read an int key code from the event."
            }
            val register = (voiceHandler.instructions[index] as OneRegisterInstruction).registerA
            voiceHandler.addInstructions(
                index + 1,
                "invoke-static/range {v$register .. v$register}, " +
                    "$HELPER_CLASS->onVoiceKey(I)V",
            )
        }
        check(voiceHandler.callsRuntime("onVoiceKey")) {
            "Gboard microphone voice hook was not installed."
        }

        val dictatingRunnable =
            mutableClass(DICTATING_RUNNABLE).methods.firstOrNull { method ->
                method.name == "run" &&
                    method.returnType == "V" &&
                    method.parameterTypes.isEmpty() &&
                    method.implementation != null
            } ?: error("Expected the Gboard 18.8.1 dictating runnable in $DICTATING_RUNNABLE.")

        if (!dictatingRunnable.callsRuntime("onDictating")) {
            val index = dictatingRunnable.instructions.indexOfFirst {
                it.opcode == Opcode.IGET_BOOLEAN
            }
            check(index >= 0) {
                "The Gboard dictating runnable does not read a boolean dictating flag."
            }
            val register =
                (dictatingRunnable.instructions[index] as OneRegisterInstruction).registerA
            dictatingRunnable.addInstructions(
                index + 1,
                "invoke-static/range {v$register .. v$register}, " +
                    "$HELPER_CLASS->onDictating(Z)V",
            )
        }
        check(dictatingRunnable.callsRuntime("onDictating")) {
            "Gboard microphone dictating hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardMicUnblockPatch = bytecodePatch(
    name = "Auto unblock microphone",
    description = "Turns the system microphone privacy toggle off while Gboard is dictating and " +
        "restores it afterwards, but only if this patch was the one that unblocked it. Needs " +
        "Shizuku and Android 12+.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_1())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardMicUnblockManifestPatch,
        gboardMicUnblockBytecodePatch,
    )
}

private fun Instruction.isIntFieldRead(): Boolean =
    opcode == Opcode.IGET &&
        ((this as? ReferenceInstruction)?.reference as? FieldReference)?.type == "I"

private fun Element.resolvedAuthorities(stringValues: Map<String, String>): List<String> {
    val raw = getAttributeNS(ANDROID_NS, "authorities").orEmpty()
    val resolved = if (raw.startsWith("@string/")) {
        stringValues[raw.removePrefix("@string/")] ?: return emptyList()
    } else {
        raw
    }
    return resolved.split(';').filter { it.isNotBlank() }
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }

