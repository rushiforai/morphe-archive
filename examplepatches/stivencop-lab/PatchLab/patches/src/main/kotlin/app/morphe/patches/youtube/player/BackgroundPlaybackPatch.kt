package app.morphe.patches.youtube.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Playability background playback eligibility check (`BackgroundabilityRenderer`, field tag `0x3da974e`).
 */
internal object PlayabilityBackgroundableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    filters = listOf(
        literal(0x3da974eL),
        opcode(Opcode.IGET_BOOLEAN),
    ),
)

/**
 * Playability Picture-in-Picture eligibility check (PiP renderer tag `0x909c56e`, boolean field).
 */
internal object PlayabilityPipEligibleFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    filters = listOf(
        literal(0x909c56eL),
        opcode(Opcode.IGET_BOOLEAN),
    ),
)

/**
 * Playability Picture-in-Picture audio/playback mode check (PiP renderer tag `0x909c56e`, enum int field).
 */
internal object PlayabilityPipAudioModeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    filters = listOf(
        literal(0x909c56eL),
        opcode(Opcode.IGET),
        opcode(Opcode.INVOKE_STATIC),
    ),
)

/**
 * Device & server PiP availability check (`hasSystemFeature("android.software.picture_in_picture")`).
 * Returns `1` (unsupported), `2` (disabled by server), or `3` (enabled).
 */
internal object PipFeatureAvailabilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = emptyList(),
    strings = listOf("android.software.picture_in_picture"),
)

/**
 * Default PiP preference initializer (`background_pip_policy_v2`).
 */
internal object PipDefaultPolicyFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    custom = { method, classDef ->
        method.parameterTypes.size == 1 &&
            classDef.methods.any { m ->
                m.name == "<clinit>" &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.CONST_STRING &&
                            (insn as? ReferenceInstruction)?.reference?.toString() == "background_pip_policy_v2"
                    } == true
            }
    },
    filters = listOf(
        opcode(Opcode.IGET_BOOLEAN),
        opcode(Opcode.IF_EQZ),
    ),
)

/**
 * Settings fragment method that gates the `"background_audio_policy"` preference behind a
 * `()Z` capability helper.
 */
internal object OfflineBackgroundPrefsFingerprint : Fingerprint(
    strings = listOf("offline_category_background", "background_audio_policy"),
)

private const val RETURN_TRUE_IF_NON_NULL = """
    if-eqz p0, :null_ret
    const/4 v0, 0x1
    return v0
    :null_ret
    const/4 v0, 0x0
    return v0
"""

@Suppress("unused")
val backgroundPlaybackPatch = patch(
    name = "Background playback and PiP",
    description = "Enables background audio playback when the screen is turned off or switching apps, " +
        "enables floating Picture-in-Picture (PiP) mini-window playback over other apps by default, " +
        "and unlocks YouTube's built-in Background play settings.",
    default = true,
) {
    category("Player")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // 1. Mark all non-null playability responses as eligible for background audio and PiP.
        PlayabilityBackgroundableFingerprint.method.addInstructionsWithLabels(0, RETURN_TRUE_IF_NON_NULL.trimIndent())
        PlayabilityPipEligibleFingerprint.method.addInstructionsWithLabels(0, RETURN_TRUE_IF_NON_NULL.trimIndent())
        PlayabilityPipAudioModeFingerprint.method.addInstructionsWithLabels(0, RETURN_TRUE_IF_NON_NULL.trimIndent())

        // 2. Report PiP as enabled (3) on any device that supports `android.software.picture_in_picture`.
        PipFeatureAvailabilityFingerprint.let { match ->
            val m = match.method
            val insns = m.instructions.toList()
            val featIdx = m.indexOfFirstStringInstructionOrThrow("android.software.picture_in_picture")
            val ifEqzIdx = (featIdx + 1 until insns.size).firstOrNull {
                insns[it].opcode == Opcode.IF_EQZ
            } ?: throw PatchException("Could not find PiP feature branch in ${m.definingClass}->${m.name}")
            m.addInstructions(
                ifEqzIdx + 1,
                """
                    const/4 v0, 0x3
                    return v0
                """.trimIndent(),
            )
        }

        // 3. Default `background_pip_policy_v2` to enabled (true) while preserving the user toggle.
        PipDefaultPolicyFingerprint.let { match ->
            val m = match.method
            val insns = m.instructions.toList()
            val ifEqzIdx = match.instructionMatches.last().index
            val condReg = (insns[ifEqzIdx] as OneRegisterInstruction).registerA
            m.addInstruction(ifEqzIdx, "const/4 v$condReg, 0x0")
        }

        // 4. Unlock YouTube's built-in Background play preferences in Settings.
        OfflineBackgroundPrefsFingerprint.let { match ->
            val m = match.method
            val insns = m.instructions.toList()
            val catIdx = m.indexOfFirstStringInstructionOrThrow("offline_category_background")
            val policyIdx = m.indexOfFirstStringInstructionOrThrow("background_audio_policy")
            val gateRef = (catIdx + 1 until policyIdx).firstNotNullOfOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = insn.getReference<MethodReference>()
                    if (ref != null && ref.parameterTypes.isEmpty() && ref.returnType == "Z") ref else null
                } else {
                    null
                }
            } ?: throw PatchException("Could not find background settings gate call in ${m.definingClass}->${m.name}")

            val gateClass = mutableClassDefBy(gateRef.definingClass)
            val gateMethod = gateClass.methods.firstOrNull {
                it.name == gateRef.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
            } ?: throw PatchException("Could not find ${gateRef.definingClass}->${gateRef.name}()Z")
            gateMethod.returnEarly(true)
        }
    }
}
