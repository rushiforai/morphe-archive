// Ported from xob0t/morphe-patches (GPLv3), app/privacy/patches/emulator/SpoofEmulatorStatusPatch.kt.
package app.privacy.patches.emulator

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val EMULATOR_INDICATOR_STRINGS = setOf(
    "/dev/qemu_pipe",
    "/dev/qemu_trace",
    "/proc/tty/drivers",
    "/proc/cpuinfo",
    "/sys/qemu_trace",
    "/system/bin/qemu-props",
    "/system/lib/libc_malloc_debug_qemu.so",
    "/system/lib64/libc_malloc_debug_qemu.so",
    "Android SDK built for x86",
    "Build.",
    "Genymotion",
    "HARDWARE is goldfish",
    "HARDWARE is ranchu",
    "HARDWARE is vbox86",
    "MANUFACTURER contains Genymotion",
    "google_sdk",
    "ro.boot.qemu",
    "ro.hardware",
    "ro.kernel.qemu",
    "ro.product.board",
    "ro.product.brand",
    "ro.product.device",
    "ro.product.manufacturer",
    "ro.product.model",
    "ro.product.name",
)

private val EMULATOR_INDICATOR_SUBSTRINGS = setOf(
    "android sdk built for x86",
    "bluestacks",
    "droid4x",
    "emulator",
    "genymotion",
    "goldfish",
    "google_sdk",
    "nox",
    "qemu",
    "ranchu",
    "sdk_gphone",
    "sdk_x86",
    "vbox86",
)

private val BUILD_FIELD_SPOOFS = mapOf(
    "BOARD" to "oriole",
    "BOOTLOADER" to "slider-1.2-8893284",
    "BRAND" to "google",
    "DEVICE" to "oriole",
    "FINGERPRINT" to "google/oriole/oriole:13/TQ3A.230805.001/10316531:user/release-keys",
    "HARDWARE" to "oriole",
    "MANUFACTURER" to "Google",
    "MODEL" to "Pixel 6",
    "PRODUCT" to "oriole",
    "TAGS" to "release-keys",
    "TYPE" to "user",
)

private val SYSTEM_PROPERTY_SPOOFS = mapOf(
    "init.svc.qemu-props" to "stopped",
    "qemu.hw.mainkeys" to "0",
    "ro.boot.qemu" to "0",
    "ro.hardware" to "oriole",
    "ro.kernel.qemu" to "0",
    "ro.product.board" to "oriole",
    "ro.product.brand" to "google",
    "ro.product.device" to "oriole",
    "ro.product.manufacturer" to "Google",
    "ro.product.model" to "Pixel 6",
    "ro.product.name" to "oriole",
)

private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)
        .take(registerCount)

    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()

    else -> emptyList()
}

private fun String.hasEmulatorMarker(): Boolean = this in EMULATOR_INDICATOR_STRINGS ||
    EMULATOR_INDICATOR_SUBSTRINGS.any { marker -> contains(marker, ignoreCase = true) }

private fun Iterable<Instruction>.hasEmulatorDetectionContext(): Boolean {
    if (any { instruction ->
            instruction.stringReferenceOrNull()?.hasEmulatorMarker() == true
        }
    ) {
        return true
    }

    val buildFieldReads = count { instruction ->
        if (instruction.opcode != Opcode.SGET_OBJECT) return@count false
        val field = instruction.fieldReferenceOrNull() ?: return@count false
        field.isBuildFieldToSpoof()
    }
    return buildFieldReads >= 3
}

private fun Method.hasEmulatorDetectionContext(): Boolean = instructionsOrNull?.hasEmulatorDetectionContext() == true

private fun FieldReference.isBuildFieldToSpoof() = definingClass == "Landroid/os/Build;" &&
    type == "Ljava/lang/String;" &&
    name in BUILD_FIELD_SPOOFS

private fun MethodReference.isFileExists() = definingClass == "Ljava/io/File;" &&
    name == "exists" &&
    parameterTypes.isEmpty() &&
    returnType == "Z"

private fun MethodReference.isFileCanRead() = definingClass == "Ljava/io/File;" &&
    name == "canRead" &&
    parameterTypes.isEmpty() &&
    returnType == "Z"

private fun MethodReference.isRuntimeExec() = definingClass == "Ljava/lang/Runtime;" &&
    name == "exec" &&
    returnType == "Ljava/lang/Process;"

private fun MethodReference.isProcessBuilderStart() = definingClass == "Ljava/lang/ProcessBuilder;" &&
    name == "start" &&
    parameterTypes.isEmpty() &&
    returnType == "Ljava/lang/Process;"

private fun MethodReference.isSystemGetProperty() = (definingClass == "Ljava/lang/System;" && name == "getProperty") ||
    (definingClass == "Landroid/os/SystemProperties;" && name == "get")

private fun MethodReference.isPackageManagerGetPackageInfo() = definingClass == "Landroid/content/pm/PackageManager;" &&
    name == "getPackageInfo" &&
    returnType == "Landroid/content/pm/PackageInfo;"

private fun MethodReference.isPackageManagerGetApplicationInfo() = definingClass == "Landroid/content/pm/PackageManager;" &&
    name == "getApplicationInfo" &&
    returnType == "Landroid/content/pm/ApplicationInfo;"

private val EMULATOR_ONLY_FILES = setOf(
    "/dev/qemu_pipe", "/dev/qemu_trace", "/sys/qemu_trace", "/system/bin/qemu-props",
    "/system/lib/libc_malloc_debug_qemu.so", "/system/lib64/libc_malloc_debug_qemu.so",
)

internal fun List<Instruction>.isProvenEmulatorFileProbe(index: Int): Boolean {
    // This small recognizer deliberately declines control-flow joins. Merely
    // seeing "emulator" somewhere in a method is not proof about a File object.
    if (any { it is OffsetInstruction || it.opcode == Opcode.MOVE_EXCEPTION }) return false
    val receiver = this[index].registers().firstOrNull() ?: return false
    for (at in index - 1 downTo maxOf(0, index - 12)) {
        val instruction = this[at]
        val method = instruction.methodReferenceOrNull()
        val args = instruction.registers()
        if (method?.definingClass == "Ljava/io/File;" && method.name == "<init>" &&
            method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
            args.size == 2 && args[0] == receiver
        ) return constantStringBefore(at, args[1]) in EMULATOR_ONLY_FILES
        if (instruction.writesToRegister(receiver)) return false
    }
    return false
}

@Suppress("unused")
val spoofEmulatorStatusPatch = bytecodePatch(
    name = "Spoof emulator status",
    description = "Spoofs Build and system-property emulator signals and proven QEMU file probes. Leaves process and package-query contracts intact.",
    default = false,
) {
    execute {
        var patchedBuildFieldReads = 0
        var patchedFileChecks = 0
        var preservedCommandExecutions = 0
        var patchedSystemProperties = 0
        var preservedPackageQueries = 0

        classDefForEach { classDef ->
            if (classDef.methods.none { it.hasEmulatorDetectionContext() }) return@classDefForEach

            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val instructionList = instructions.toList()
                if (!instructionList.hasEmulatorDetectionContext()) return@forEach

                instructionList.forEachIndexed { index, instruction ->
                    when {
                        instruction.opcode == Opcode.SGET_OBJECT -> {
                            val field = instruction.fieldReferenceOrNull() ?: return@forEachIndexed
                            if (!field.isBuildFieldToSpoof()) return@forEachIndexed

                            val destinationRegister = (instruction as OneRegisterInstruction).registerA
                            val safeValue = BUILD_FIELD_SPOOFS[field.name] ?: return@forEachIndexed
                            method.replaceInstruction(index, "const-string v$destinationRegister, \"$safeValue\"")
                            patchedBuildFieldReads++
                        }

                        instruction.opcode in setOf(
                            Opcode.INVOKE_STATIC,
                            Opcode.INVOKE_STATIC_RANGE,
                            Opcode.INVOKE_VIRTUAL,
                            Opcode.INVOKE_VIRTUAL_RANGE,
                        ) -> {
                            val reference = instruction.methodReferenceOrNull() ?: return@forEachIndexed

                            when {
                                reference.isFileExists() || reference.isFileCanRead() -> {
                                    if (!instructionList.isProvenEmulatorFileProbe(index)) return@forEachIndexed
                                    val moveResult = instructionList.getOrNull(index + 1) as? OneRegisterInstruction
                                        ?: return@forEachIndexed
                                    if (moveResult.opcode != Opcode.MOVE_RESULT) return@forEachIndexed

                                    method.replaceInstruction(index + 1, intConstant(moveResult.registerA))
                                    patchedFileChecks++
                                }

                                // Returning null after a real process launch (or a successful
                                // package lookup) violates those APIs and crashes callers.
                                reference.isRuntimeExec() || reference.isProcessBuilderStart() -> {
                                    preservedCommandExecutions++
                                }

                                reference.isPackageManagerGetPackageInfo() ||
                                    reference.isPackageManagerGetApplicationInfo() -> {
                                    preservedPackageQueries++
                                }

                                reference.isSystemGetProperty() -> {
                                    val propertyRegister = instruction.registers().firstOrNull()
                                        ?: return@forEachIndexed
                                    val propertyName =
                                        instructionList.constantStringBefore(index, propertyRegister)
                                            ?: return@forEachIndexed
                                    val safeValue = SYSTEM_PROPERTY_SPOOFS[propertyName] ?: return@forEachIndexed

                                    val moveResult = instructionList.getOrNull(index + 1) as? OneRegisterInstruction
                                        ?: return@forEachIndexed
                                    if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEachIndexed

                                    method.replaceInstruction(
                                        index + 1,
                                        "const-string v${moveResult.registerA}, \"$safeValue\"",
                                    )
                                    patchedSystemProperties++
                                }
                            }
                        }
                    }
                }
            }
        }

        if (
            patchedBuildFieldReads == 0 &&
            patchedFileChecks == 0 &&
            patchedSystemProperties == 0
        ) {
            println("Spoof emulator status: no proven safe targets; left $preservedCommandExecutions process calls and $preservedPackageQueries package queries unchanged.")
            return@execute
        }

        println(
            "Spoof emulator status: patched $patchedBuildFieldReads Build field reads, " +
                "$patchedFileChecks file checks, " +
                "$preservedCommandExecutions process calls left unchanged, " +
                "$patchedSystemProperties system property reads, and " +
                "$preservedPackageQueries package queries left unchanged.",
        )
    }
}
