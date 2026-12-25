package app.morphe.patches.torque.misc.arm64

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.misc.extension.torqueExtensionPatch
import app.morphe.patches.torque.shared.Constants.COMPATIBILITY_TORQUE_PRO
import app.morphe.patches.torque.shared.invokeRegisters
import app.morphe.patches.torque.shared.methodReference
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/Arm64Patch;"
private const val SURFACE_CHART_CLASS = "Lorg/prowl/torque/graphing/charts/TSurfaceChart;"

/** The serial port library, rebuilt for 64-bit. Source in extensions/torque/native. */
private const val SERIAL_PORT_LIBRARY = "lib/arm64-v8a/liba.so"

private val arm64ResourcePatch = resourcePatch {
    execute {
        val library = inputStreamFromBundledResource("torque", SERIAL_PORT_LIBRARY)
            ?: throw PatchException("Serial port library is missing")
        library.use { input ->
            resourceFile(SERIAL_PORT_LIBRARY, copy = false).apply {
                parentFile.mkdirs()
                outputStream().use { input.copyTo(it) }
            }
        }
    }
}

@Suppress("unused")
val arm64SupportPatch = bytecodePatch(
    name = "Arm64 support",
    description = "Adds 64-bit support, so phones without Arm32 emulation (such as Pixel 7 and later) can run it. " +
            "Surface plot chart currently unsupported.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_PRO)

    dependsOn(arm64ResourcePatch, torqueExtensionPatch)

    execute {
        mutableClassDefBy("Lorg/prowl/torque/graphing/GraphActivity;").methods.single {
            it.name == "onCreate"
        }.apply {
            val instructions = implementation!!.instructions
            val chart = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_CLASS &&
                        ((it as ReferenceInstruction).reference as TypeReference).type == SURFACE_CHART_CLASS
            }
            val put = instructions.getOrNull(chart + 1)
            check(chart >= 0 && put?.methodReference()?.name == "put") { "Surface plot is not in the chart list" }

            replaceInstruction(
                chart + 1,
                "invoke-static { ${put!!.invokeRegisters()} }, $EXTENSION_CLASS->putChart(" +
                        "Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
            )
        }
    }
}
