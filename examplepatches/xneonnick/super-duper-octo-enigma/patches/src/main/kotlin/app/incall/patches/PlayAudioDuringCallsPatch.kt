package app.incall.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_PACKAGE = "Lapp/incall/extension/"
private const val EXTENSION_CLASS = "${EXTENSION_PACKAGE}InCallAudio;"
private const val AUDIO_MANAGER = "Landroid/media/AudioManager;"

/** Parameters of the two requestAudioFocus() overloads that the extension replaces. */
private val REPLACED_OVERLOADS = setOf(
    "Landroid/media/AudioFocusRequest;",
    "Landroid/media/AudioManager\$OnAudioFocusChangeListener;II",
)

private val SAMSUNG_INTERNET = Compatibility(
    name = "Samsung Internet",
    packageName = "com.sec.android.app.sbrowser",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4049EA,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

private val FIREFOX = Compatibility(
    name = "Firefox",
    packageName = "org.mozilla.firefox",
    appIconColor = 0xFF7139,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

/** The parameters of the requestAudioFocus() call this instruction makes, or null if it is something else. */
private fun Instruction.audioFocusParameters(): String? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val method = (this as ReferenceInstruction).reference as? MethodReference ?: return null
    if (method.definingClass != AUDIO_MANAGER || method.name != "requestAudioFocus") return null
    return method.parameterTypes.joinToString("").takeIf { it in REPLACED_OVERLOADS }
}

@Suppress("unused")
val playAudioDuringCallsPatch = patch(
    name = "Play audio during calls",
    description = "Lets videos play with sound while a phone or VoIP call is active.",
) {
    compatibleWith(SAMSUNG_INTERNET, FIREFOX)

    extendWith("extensions/extension.mpe")

    execute {
        // Framework method names are never obfuscated, so this needs no per-version fingerprints.
        val classTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
            val callsIt = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.audioFocusParameters() != null } == true
            }
            if (callsIt) classTypes += classDef.type
        }

        if (classTypes.isEmpty()) throw PatchException("No audio focus requests found in this app")

        classTypes.forEach { type ->
            mutableClassDefBy(type).methods.forEach methods@{ method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@methods

                instructions.forEachIndexed { index, instruction ->
                    val parameters = instruction.audioFocusParameters() ?: return@forEachIndexed
                    val target = "$EXTENSION_CLASS->requestAudioFocus($AUDIO_MANAGER$parameters)I"

                    // Same registers: the AudioManager becomes the first argument of the static method.
                    val call = when (instruction) {
                        is FiveRegisterInstruction -> {
                            val registers = with(instruction) {
                                listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
                            }.joinToString(", ") { "v$it" }
                            "invoke-static { $registers }, $target"
                        }

                        is RegisterRangeInstruction -> {
                            val first = instruction.startRegister
                            val last = first + instruction.registerCount - 1
                            "invoke-static/range { v$first .. v$last }, $target"
                        }

                        else -> throw PatchException("Unexpected ${instruction.opcode} in $type")
                    }

                    method.replaceInstruction(index, call)
                }
            }
        }
    }
}
