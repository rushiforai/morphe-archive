package app.aapam.patches.hotstarmobile.ads

import app.aapam.patches.hotstarmobile.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val AUTO_MUTE_HELPER = "Lapp/aapam/extension/hotstarmobile/AdAutoMuteHelper;"
private const val MAIN_ACTIVITY = "Lcom/hotstar/MainActivity;"
private val REQUIRED_STRINGS = setOf("parseTagInfo ", "#EXT-X-CUE-OUT", "#EXT-X-CUE-IN", "#EXT-OATCLS-SCTE35")
private val SUPPORTED_PLAYER_TYPES = setOf(
    "Landroidx/media3/exoplayer/d;",
    "Lcom/google/android/exoplayer2/ExoPlayer;",
    "Lcom/google/android/exoplayer2/g;",
)

@Suppress("unused")
val autoMuteLiveAdsPatch = patch(
    name = "Auto-mute live ads",
    description = "Automatically mutes and dims the screen during live ad breaks. Tap to unmute anytime.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_MOBILE)
    category("Mobile")
    extendWith("extensions/extension.mpe")

    execute {
        val mainActivity = mutableClassDefBy(MAIN_ACTIVITY)
        mainActivity.methods.firstOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty()
        }?.let { method ->
            method.addInstruction(
                0,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    1,
                    method.p0Register,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(AUTO_MUTE_HELPER, "setActivity", listOf("Landroid/app/Activity;"), "V"),
                ),
            )
        }
        mainActivity.methods.firstOrNull {
            it.name == "onStop" && it.parameterTypes.isEmpty()
        }?.let { method ->
            method.addInstruction(
                0,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    1,
                    method.p0Register,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(AUTO_MUTE_HELPER, "clearActivity", listOf("Landroid/app/Activity;"), "V"),
                ),
            )
        }

        var hookedCount = 0
        classDefForEach { classDef ->
            val candidate = classDef.methods.firstOrNull { m ->
                if (m.returnType != "V") return@firstOrNull false
                val strs = m.implementation?.instructions?.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }?.toSet() ?: return@firstOrNull false
                REQUIRED_STRINGS.all { it in strs }
            } ?: return@classDefForEach

            val mutable = mutableClassDefBy(classDef)
            val method = mutable.methods.first {
                it.name == candidate.name && it.parameterTypes == candidate.parameterTypes
            }
            val insns = method.implementation?.instructions?.toList() ?: return@classDefForEach

            val exoFieldRef = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (ref.type in SUPPORTED_PLAYER_TYPES || ref.type.contains("exoplayer", ignoreCase = true)) {
                    ref
                } else {
                    null
                }
            } ?: return@classDefForEach

            val parseStrIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "parseTagInfo "
            }
            if (parseStrIdx <= 0) return@classDefForEach

            val appendIdx = (parseStrIdx + 1..minOf(parseStrIdx + 8, insns.lastIndex)).firstOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Ljava/lang/StringBuilder;" &&
                    ref.name == "append" &&
                    ref.parameterTypes == listOf("Ljava/lang/String;")
            } ?: return@classDefForEach
            val tagReg = (insns[appendIdx] as FiveRegisterInstruction).registerD

            val wrapperReg = (parseStrIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (ref?.type == exoFieldRef.definingClass) {
                        (insn as? TwoRegisterInstruction)?.registerA
                    } else {
                        null
                    }
                } else {
                    null
                }
            } ?: return@classDefForEach

            val longValIdx = (parseStrIdx - 1 downTo 0).firstOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Ljava/lang/Number;" && ref.name == "longValue"
            }
            val moveLongIdx = if (longValIdx != null) {
                (longValIdx + 1..minOf(longValIdx + 2, insns.lastIndex))
                    .firstOrNull { insns[it].opcode == Opcode.MOVE_RESULT_WIDE }
            } else {
                null
            }

            if (moveLongIdx != null) {
                val posLoReg = (insns[moveLongIdx] as OneRegisterInstruction).registerA
                val posHiReg = posLoReg + 1
                // Use the dead Number register right before `new-instance StringBuilder` as scratch.
                val deadNumReg = (insns[longValIdx!!] as FiveRegisterInstruction).registerC
                if (deadNumReg <= 15 && wrapperReg <= 15 && tagReg <= 15 && posHiReg <= 15) {
                    method.addInstructions(
                        moveLongIdx + 1,
                        listOf(
                            BuilderInstruction22c(
                                Opcode.IGET_OBJECT,
                                deadNumReg,
                                wrapperReg,
                                ImmutableFieldReference(exoFieldRef.definingClass, exoFieldRef.name, exoFieldRef.type),
                            ),
                            BuilderInstruction35c(
                                Opcode.INVOKE_STATIC,
                                4,
                                deadNumReg,
                                tagReg,
                                posLoReg,
                                posHiReg,
                                0,
                                ImmutableMethodReference(
                                    AUTO_MUTE_HELPER,
                                    "onHlsTagAt",
                                    listOf("Ljava/lang/Object;", "Ljava/lang/String;", "J"),
                                    "V",
                                ),
                            ),
                        ),
                    )
                    hookedCount++
                }
            }
        }
        check(hookedCount > 0) { "No HLS tag parser method found for Auto-mute live ads" }
    }
}
