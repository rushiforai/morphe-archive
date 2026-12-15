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
import dev.jason.gboardpatches.patches.gboard.shared.mutableField
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Element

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
 * 18.8.1 targets:
 *   Voice handler: Lrlr.g(Ladan;)Z - reads key code from event metadata array
 *   Dictating runnable: Lrrs.run()V - reads dictating flag via IGET_BOOLEAN
 *
 * 18.8.3 targets (UniversalDictationHandler):
 *   Voice handler: Lknk.g(Lojj;)Z - reads key code from Lojj.b[0].c (Lqey.c:I)
 *     Packed-switch key codes: -0x27c2 (start), -0x27c3 (listening stop), -0x27c4 (pause), -0x27c5 (stop)
 *   Dictating state: Field Lknk.a:Z (true = dictating)
 *     Write sites to hook (not the getter h()Z):
 *       1. In g(): iput-boolean v4, p0, Lknk;->a:Z (v4=1, voice start)
 *       2. In k(): const/4 v0, 0x0 then iput-boolean v0, p0, Lknk;->a:Z (voice stop)
 *   The helper onVoiceKey(I) expects 18.8.1 key codes; we pass the raw 18.8.3 code and let the helper map.
 */
private const val VOICE_HANDLER_18_8_1 = "Lrlr;"
private const val EVENT_TYPE_18_8_1 = "Ladan;"
private const val DICTATING_RUNNABLE_18_8_1 = "Lrrs;"

private const val VOICE_HANDLER_18_8_3 = "Lknk;"
private const val EVENT_TYPE_18_8_3 = "Lojj;"
private const val QEY_CLASS = "Lqey;"
private const val QEY_KEY_CODE_FIELD = "c"
private const val KNK_DICTATING_FIELD = "a"
private const val KNK_K_METHOD = "k"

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
 * Hooks the two points where Gboard knows dictation starts and stops.
 *
 * 18.8.1: Lrlr.g(Ladan;)Z reads int key code from event metadata; Lrrs.run()V reads dictating flag via IGET_BOOLEAN
 * 18.8.3: Lknk.g(Lojj;)Z reads key code from Lqey.c in Lojj.b[0]; Lknk.a:Z is the dictating flag
 *   Voice key codes (packed-switch): -0x27c2=start, -0x27c3=listening_stop, -0x27c4=pause, -0x27c5=stop
 *   Dictating state writes (field a:Z):
 *     - g(): iput-boolean v4, p0, Lknk;->a:Z  (v4=1, voice start)
 *     - k(): const/4 v0, 0x0; iput-boolean v0, p0, Lknk;->a:Z  (voice stop)
 *
 * We try 18.8.1 targets first, fall back to 18.8.3 targets. The helper class handles both event types.
 */
internal val gboardMicUnblockBytecodePatch = bytecodePatch(
    description = "Observe Gboard voice start/stop for the microphone unblock.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        // --- Voice key handler (start/stop key codes) ---
        var voiceHandlerMethod: MutableMethod? = null
        var voiceEventType = EVENT_TYPE_18_8_1
        var voiceHandlerClass = VOICE_HANDLER_18_8_1
        var is1883 = false

        // Try 18.8.1 target first
        val candidate1881 = mutableClass(VOICE_HANDLER_18_8_1).methods.firstOrNull { method ->
            method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == EVENT_TYPE_18_8_1 &&
                method.implementation != null
        }

        if (candidate1881 != null) {
            voiceHandlerMethod = candidate1881
            voiceEventType = EVENT_TYPE_18_8_1
            voiceHandlerClass = VOICE_HANDLER_18_8_1
        } else {
            // Try 18.8.3 target
            val candidate1883 = mutableClass(VOICE_HANDLER_18_8_3).methods.firstOrNull { method ->
                method.returnType == "Z" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == EVENT_TYPE_18_8_3 &&
                    method.implementation != null
            }
            if (candidate1883 != null) {
                voiceHandlerMethod = candidate1883
                voiceEventType = EVENT_TYPE_18_8_3
                voiceHandlerClass = VOICE_HANDLER_18_8_3
                is1883 = true
            }
        }

        val vh = voiceHandlerMethod ?: error("Expected Gboard voice handler in $VOICE_HANDLER_18_8_1 or $VOICE_HANDLER_18_8_3 (event type $voiceEventType).")

        if (!vh.callsRuntime("onVoiceKey")) {
            val index = vh.instructions.indexOfFirst { it.isIntFieldRead() }
            check(index >= 0) {
                "The Gboard voice handler ($voiceHandlerClass) does not read an int key code from the event ($voiceEventType)."
            }
            val register = (vh.instructions[index] as OneRegisterInstruction).registerA
            vh.addInstructions(
                index + 1,
                "invoke-static/range {v$register .. v$register}, " +
                    "$HELPER_CLASS->onVoiceKey(I)V",
            )
        }
        check(vh.callsRuntime("onVoiceKey")) {
            "Gboard microphone voice hook was not installed in $voiceHandlerClass."
        }

        // --- Dictating state hook ---
        // 18.8.1: hook IGET_BOOLEAN in Lrrs.run()V
        // 18.8.3: hook IPUT_BOOLEAN writes to Lknk.a:Z (field a:Z)
        //   Two write sites: in g() (voice start, v4=1) and in k() (voice stop, v0=0)
        var dictatingHooksInstalled = 0

        if (!is1883) {
            // 18.8.1 path: Lrrs.run()V with IGET_BOOLEAN
            val runnable = mutableClass(DICTATING_RUNNABLE_18_8_1).methods.firstOrNull { method ->
                method.name == "run" &&
                    method.returnType == "V" &&
                    method.parameterTypes.isEmpty() &&
                    method.implementation != null
            }

            if (runnable != null) {
                val index = runnable.instructions.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
                if (index >= 0) {
                    val register = (runnable.instructions[index] as OneRegisterInstruction).registerA
                    if (!runnable.callsRuntime("onDictating")) {
                        runnable.addInstructions(
                            index + 1,
                            "invoke-static/range {v$register .. v$register}, " +
                                "$HELPER_CLASS->onDictating(Z)V",
                        )
                    }
                    check(runnable.callsRuntime("onDictating")) {
                        "Gboard microphone dictating hook was not installed in $DICTATING_RUNNABLE_18_8_1."
                    }
                    dictatingHooksInstalled++
                }
            }
        } else {
            // 18.8.3 path: hook IPUT_BOOLEAN to Lknk.a:Z in g() and k()
            val knkClass = mutableClass(VOICE_HANDLER_18_8_3)

            // Site 1: in g() - iput-boolean v4, p0, Lknk;->a:Z (voice start, v4=1)
            val gMethod = knkClass.methods.firstOrNull { it.name == "g" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == EVENT_TYPE_18_8_3 && it.implementation != null }
            if (gMethod != null) {
                // Find iput-boolean to Lknk.a:Z
                val putIndices = gMethod.instructions.indices.filter { i ->
                    val ins = gMethod.instructions[i]
                    ins.opcode == Opcode.IPUT_BOOLEAN &&
                        (ins as ReferenceInstruction).reference is FieldReference &&
                        ((ins as ReferenceInstruction).reference as FieldReference).name == KNK_DICTATING_FIELD &&
                        ((ins as ReferenceInstruction).reference as FieldReference).definingClass == VOICE_HANDLER_18_8_3
                }
                for (putIndex in putIndices) {
                    val putIns = gMethod.instructions[putIndex] as ReferenceInstruction
                    val fieldRef = putIns.reference as FieldReference
                    val valueReg = (gMethod.instructions[putIndex] as OneRegisterInstruction).registerA
                    // The value register holds 1 (v4=const/4 0x1) for voice start
                    if (!gMethod.callsRuntime("onDictating")) {
                        gMethod.addInstructions(
                            putIndex + 1,
                            "const/4 v$valueReg, 0x1\n" +
                                "invoke-static/range {v$valueReg .. v$valueReg}, $HELPER_CLASS->onDictating(Z)V",
                        )
                    }
                    check(gMethod.callsRuntime("onDictating")) {
                        "Gboard microphone dictating hook (start) was not installed in Lknk.g."
                    }
                    dictatingHooksInstalled++
                }
            }

            // Site 2: in k() - const/4 v0, 0x0; iput-boolean v0, p0, Lknk;->a:Z (voice stop)
            val kMethod = knkClass.methods.firstOrNull { it.name == KNK_K_METHOD && it.parameterTypes.isEmpty() && it.implementation != null }
            if (kMethod != null) {
                val putIndices = kMethod.instructions.indices.filter { i ->
                    val ins = kMethod.instructions[i]
                    ins.opcode == Opcode.IPUT_BOOLEAN &&
                        (ins as ReferenceInstruction).reference is FieldReference &&
                        ((ins as ReferenceInstruction).reference as FieldReference).name == KNK_DICTATING_FIELD &&
                        ((ins as ReferenceInstruction).reference as FieldReference).definingClass == VOICE_HANDLER_18_8_3
                }
                for (putIndex in putIndices) {
                    val putIns = kMethod.instructions[putIndex] as ReferenceInstruction
                    val fieldRef = putIns.reference as FieldReference
                    val valueReg = (kMethod.instructions[putIndex] as OneRegisterInstruction).registerA
                    // The value register holds 0 (const/4 v0, 0x0) for voice stop
                    if (!kMethod.callsRuntime("onDictating")) {
                        kMethod.addInstructions(
                            putIndex + 1,
                            "const/4 v$valueReg, 0x0\n" +
                                "invoke-static/range {v$valueReg .. v$valueReg}, $HELPER_CLASS->onDictating(Z)V",
                        )
                    }
                    check(kMethod.callsRuntime("onDictating")) {
                        "Gboard microphone dictating hook (stop) was not installed in Lknk.k."
                    }
                    dictatingHooksInstalled++
                }
            }
        }

        check(dictatingHooksInstalled > 0) {
            "No Gboard dictating state hooks were installed (tried 18.8.1 runnable and 18.8.3 Lknk field writes)."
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
    compatibleWith(gboardCompatibility18_8Release())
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

