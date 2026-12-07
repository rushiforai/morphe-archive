package app.zaxor.patches.maps.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

private const val UNCERTIFIED_DEVICE_ACTIVITY =
    "Lcom/google/android/gms/gmscompliance/ui/UncertifiedDeviceActivity;"
private val VERDICT_NAMES = setOf("ENFORCE", "DO_NOT_ENFORCE", "NOT_SET", "UNKNOWN")
private val LISTENER_STRINGS = setOf(
    "DO_NOT_ENFORCE", "ENFORCE", "NOT_SET", "UNKNOWN",
    "https://www.google.com/maps", "com.android.chrome",
)

private fun List<Instruction>.branchTarget(index: Int): Int {
    val offset = take(index).sumOf { it.codeUnits } + (this[index] as OffsetInstruction).codeOffset
    var position = 0
    forEachIndexed { i, insn ->
        if (position == offset) return i
        position += insn.codeUnits
    }
    throw PatchException("Invalid compliance branch target: index=$index; codeOffset=$offset")
}

private fun Instruction.strRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.fieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.typeRef(): TypeReference? =
    (this as? ReferenceInstruction)?.reference as? TypeReference

/**
 * Prevents Google Maps from launching UncertifiedDeviceActivity and closing itself on
 * devices Google does not Play-Protect certify (e.g. BYD DiLink head units, Chinese ROMs,
 * LineageOS/GrapheneOS/microG setups). Ported from fangkampanat/gmaps-patches (GPL-3.0).
 */
@Suppress("unused")
val deviceCertificationPatch = bytecodePatch(
    name = "Device certification fix",
    description = "Skips Google's uncertified-device lockout screen (UncertifiedDeviceActivity) so Maps " +
        "stays usable on custom ROMs, Chinese firmware, and uncertified Android head units.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch)

    execute {
        val log = Logger.getLogger("app.zaxor.patches.maps.gms.DeviceCertificationPatch")
        if (classDefByOrNull(UNCERTIFIED_DEVICE_ACTIVITY) == null) {
            log.info("Device certification: $UNCERTIFIED_DEVICE_ACTIVITY absent; nothing to suppress")
            markZaxorPatched("deviceCertPatched")
            return@execute
        }

        val listeners = mutableListOf<Method>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
                if (m.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Object;")) continue
                val code = m.implementation?.instructions ?: continue
                val strs = code.mapNotNullTo(HashSet()) { it.strRef() }
                if (strs.containsAll(LISTENER_STRINGS)) listeners += m
            }
        }
        val listener = listeners.singleOrNull()
            ?: throw PatchException("Expected one GMS compliance verdict listener, found ${listeners.size}")
        val code = listener.implementation!!.instructions.toList()

        val predicateAt = code.indices.filter { idx ->
            code[idx].opcode == Opcode.INVOKE_VIRTUAL && code[idx].methodRef()?.let { call ->
                call.returnType == "Z" && call.parameterTypes.isEmpty() &&
                    classDefByOrNull(call.definingClass)?.methods?.singleOrNull {
                        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
                    }?.implementation?.instructions?.mapNotNullTo(HashSet()) { it.strRef() }
                        ?.containsAll(VERDICT_NAMES) == true
            } == true
        }.singleOrNull() ?: throw PatchException("Missing unique compliance verdict predicate call in $listener")

        val predicate = code[predicateAt].methodRef()!!
        val verdict = classDefBy(predicate.definingClass)
        val stateField = verdict.fields.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I"
        }.singleOrNull() ?: throw PatchException("Compliance verdict ${verdict.type} lacks single int field")

        val predicateMethod = verdict.methods.single {
            it.name == predicate.name && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
        val body = predicateMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Abstract compliance verdict predicate: $predicateMethod")

        val singleReturn = body.map { it.opcode } == listOf(
            Opcode.IGET, Opcode.CONST_4, Opcode.IF_EQ, Opcode.CONST_4, Opcode.RETURN,
        )
        val dualReturn = body.map { it.opcode } == listOf(
            Opcode.IGET, Opcode.CONST_4, Opcode.IF_NE, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN,
        )
        if (!AccessFlags.PUBLIC.isSet(predicateMethod.accessFlags) ||
            AccessFlags.STATIC.isSet(predicateMethod.accessFlags) ||
            (!singleReturn && !dualReturn) ||
            body[0].fieldRef()?.let { it.definingClass == verdict.type && it.name == stateField.name } != true ||
            (body[1] as NarrowLiteralInstruction).narrowLiteral != 1 ||
            (body[if (singleReturn) 3 else 4] as NarrowLiteralInstruction).narrowLiteral != 0 ||
            (body[2] as TwoRegisterInstruction).let {
                it.registerA != (body[0] as TwoRegisterInstruction).registerA ||
                    it.registerB != (body[1] as OneRegisterInstruction).registerA
            } ||
            body.branchTarget(2) != 4 ||
            (body[3] as OneRegisterInstruction).registerA != (body[1] as OneRegisterInstruction).registerA ||
            (singleReturn && (body[4] as OneRegisterInstruction).registerA != (body[1] as OneRegisterInstruction).registerA)
        ) {
            throw PatchException("Unexpected compliance verdict predicate shape: ${body.map { it.opcode }}")
        }

        val receiver = (code[predicateAt] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("Unexpected compliance predicate invoke shape")
        val result = code.getOrNull(predicateAt + 1)
        val gate = code.getOrNull(predicateAt + 2)
        if (result?.opcode != Opcode.MOVE_RESULT ||
            gate?.opcode != Opcode.IF_EQZ ||
            (gate as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA ||
            code[code.branchTarget(predicateAt + 2)].opcode != Opcode.RETURN_VOID ||
            code.take(predicateAt).none {
                it.opcode == Opcode.CHECK_CAST &&
                    (it as OneRegisterInstruction).registerA == receiver &&
                    it.typeRef()?.type == verdict.type
            }
        ) {
            throw PatchException("Compliance verdict predicate does not gate UncertifiedDeviceActivity launch")
        }

        val launches = code.indices.filter { idx ->
            code[idx].opcode == Opcode.INVOKE_STATIC && code[idx].methodRef()?.let { call ->
                call.returnType == "Landroid/content/Intent;" &&
                    call.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/content/Context;", "Ljava/lang/String;", "Landroid/content/Intent;") &&
                    classDefByOrNull(call.definingClass)?.methods?.singleOrNull {
                        it.name == call.name && it.returnType == call.returnType && it.parameterTypes == call.parameterTypes
                    }?.implementation?.instructions?.any {
                        it.opcode == Opcode.CONST_CLASS && it.typeRef()?.type == UNCERTIFIED_DEVICE_ACTIVITY
                    } == true
            } == true
        }
        if (launches.isEmpty() || launches.any { it <= predicateAt + 2 }) {
            throw PatchException("UncertifiedDeviceActivity launch is not gated behind predicate: $launches")
        }

        val falseReg = (body[1] as OneRegisterInstruction).registerA
        mutableClassDefBy(verdict.type).methods.single {
            it.name == predicateMethod.name && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }.addInstructions(
            0,
            """
                const/4 v$falseReg, 0x0
                return v$falseReg
            """.trimIndent(),
        )
        markZaxorPatched("deviceCertPatched")
        log.info("Device certification: patched ${verdict.type}->${predicate.name}()Z to return false")
    }
}
