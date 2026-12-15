package app.brokenn.patches.netwall.integrity

import app.brokenn.patches.netwall.shared.COMPATIBILITY_NETWALL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val licenseCheckFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

private val exitActionFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient\$1;",
    name = "run",
    parameters = emptyList(),
    returnType = "V",
)

private val exitAppFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "exitApp",
    parameters = emptyList(),
    returnType = "V",
)

private val KILL_PROCESS = "Landroid/os/Process;->killProcess(I)V"

private val signatureGateFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("SHA256")),
    custom = { method, _ ->
        method.implementation?.instructions
            ?.filterIsInstance<ReferenceInstruction>()
            ?.any { it.reference.toString() == KILL_PROCESS } == true
    },
)

private val KNOWN_GUARD_BRIDGES = mapOf(
    "Lp186q4/C2827Kt;" to setOf(
        "mo100ng", "mo101ng", "mo102ng", "mo103ng", "mo104ng", "mo105ng", "mo107ng",
    ),
    "Lp195s4/C2958k;" to setOf("mo301td"),
)

private val MOVE_RESULTS =
    setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE)

@Suppress("unused")
val bypassIntegrityChecksPatch = bytecodePatch(
    name = "Bypass integrity checks",
    description = "Bypasses the app's integrity checks so it runs on a re-signed build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETWALL)

    execute {

        licenseCheckFingerprint.method.returnEarly()
        exitActionFingerprint.method.returnEarly()
        exitAppFingerprint.method.returnEarly()

        run {
            val method = signatureGateFingerprint.method
            val instructions = method.implementation!!.instructions.toList()

            val killIndex = instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() == KILL_PROCESS
            }
            check(killIndex >= 0) { "Bypass integrity checks: killProcess call not found" }

            val compare = instructions.indices.firstNotNullOfOrNull { index ->
                val branch = instructions[index]
                val moveResult = instructions.getOrNull(index - 1)
                val invoke = instructions.getOrNull(index - 2) as? ReferenceInstruction

                val isBranch = branch.opcode == Opcode.IF_NEZ || branch.opcode == Opcode.IF_EQZ
                val returnsBoolean = (invoke?.reference as? MethodReference)?.returnType == "Z"

                index.takeIf {
                    isBranch && moveResult?.opcode == Opcode.MOVE_RESULT && returnsBoolean &&
                        index < killIndex
                }
            }

            check(compare != null) {
                "Bypass integrity checks: certificate comparison not found"
            }

            val resultIndex = compare - 1
            val destination = method.getInstruction<OneRegisterInstruction>(resultIndex).registerA

            val value = when (instructions[compare].opcode) {
                Opcode.IF_NEZ -> 0
                else -> 1
            }

            method.replaceInstruction(
                resultIndex,
                BuilderInstruction11n(Opcode.CONST_4, destination, value),
            )
        }

        val bridges = discoverGuardBridges().toMutableMap()
        KNOWN_GUARD_BRIDGES.forEach { (type, names) ->
            bridges[type] = bridges[type].orEmpty() + names
        }

        var patched = 0

        classDefForEach { classDef ->
            val mutable = mutableClassDefBy(classDef)

            mutable.methods.forEach { method ->
                val implementation = method.implementation ?: return@forEach

                implementation.instructions.forEachIndexed { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                        as? MethodReference ?: return@forEachIndexed
                    val blocked = bridges[reference.definingClass] ?: return@forEachIndexed
                    if (reference.name !in blocked) return@forEachIndexed

                    val next = method.getInstruction<Instruction>(index + 1)
                    if (reference.returnType == "V" || next.opcode !in MOVE_RESULTS) {

                        method.replaceInstruction(index, BuilderInstruction10x(Opcode.NOP))
                        patched++
                        return@forEachIndexed
                    }

                    val destination = (next as OneRegisterInstruction).registerA
                    val replacement = when (reference.returnType) {
                        "Z", "I", "B", "S", "C" ->
                            BuilderInstruction11n(Opcode.CONST_4, destination, 0)

                        "J", "D" ->
                            BuilderInstruction21s(Opcode.CONST_WIDE_16, destination, 0)

                        else -> BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            destination,
                            com.android.tools.smali.dexlib2.immutable.reference
                                .ImmutableStringReference(""),
                        )
                    }

                    method.replaceInstruction(index, replacement)
                    method.replaceInstruction(index + 1, BuilderInstruction10x(Opcode.NOP))
                    patched++
                }
            }
        }

        check(patched > 0) { "Bypass integrity checks: no native guard call sites found" }
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.discoverGuardBridges():
    Map<String, Set<String>> {
    val bridges = mutableMapOf<String, Set<String>>()

    val libraryPrefixes = listOf(
        "Landroid/", "Landroidx/", "Ljava/", "Ljavax/", "Lkotlin/", "Lkotlinx/",
        "Lcom/google/", "Lorg/", "Ldalvik/", "Lcom/android/",
    )

    classDefForEach { classDef ->
        if (libraryPrefixes.any { classDef.type.startsWith(it) }) return@classDefForEach

        val methodCount = classDef.methods.count()
        val natives = classDef.methods.filter {
            it.implementation == null &&
                it.accessFlags and AccessFlags.NATIVE.value != 0 &&
                it.name != "<init>" &&
                it.name != "<clinit>"
        }

        if (natives.isEmpty()) return@classDefForEach

        val mostlyNative = natives.size >= 2 && natives.size * 3 >= methodCount
        val tinyStub = methodCount <= 2 && natives.size == 1

        if (mostlyNative || tinyStub) {
            bridges[classDef.type] = natives.map { it.name }.toSet()
            println("Bypass integrity checks: JNI bridge ${classDef.type} (${natives.size} natives)")
        }
    }

    return bridges
}
