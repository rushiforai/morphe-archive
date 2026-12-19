// Adapted under GPLv3 from https://github.com/sjshb57/Morphe-Patches
package app.trespssr.patches.batteryguru.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.trespssr.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NATIVE_GUARD = "Lcrashguard/android/library/NativeCrashGuard;"

@Suppress("unused")
val disableCrashGuardPatch = patch(
    name = "Disable CrashGuard",
    description = "Disables CrashGuard native library loading, native calls and startup, and removes its native library.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Privacy")
    execute {
        Fingerprint(
            returnType = "V",
            parameters = emptyList(),
            custom = { method, _ ->
                method.instructionsOrNull?.any {
                    it.getReference<MethodReference>()?.toString() ==
                        "Lcrashguard/android/library/CrashGuard;->initialize(Landroid/content/Context;Lcrashguard/android/library/CrashGuard${'$'}Project;)Lcrashguard/android/library/CrashGuard;"
                } == true
            },
        ).matchAll().single().method.returnEarly()
        Fingerprint(
            isStatic = true,
            returnType = "V",
            strings = listOf("CrashGuard "),
            custom = { method, _ ->
                method.instructionsOrNull?.any {
                    it.getReference<MethodReference>()?.toString() ==
                        "Lcrashguard/android/library/CrashGuard;->start()V"
                } == true
            },
        ).matchAll().single().method.returnEarly()

        val guard = mutableClassDefBy(NATIVE_GUARD)
        val constructor = guard.methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }
        val first = constructor.implementation!!.instructions.first()
        check(
            first.opcode == Opcode.INVOKE_DIRECT &&
                first.getReference<MethodReference>()?.toString() == "Ljava/lang/Object;-><init>()V",
        )
        constructor.addInstructions(1, "return-void")
        guard.methods.single {
            it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } ==
                listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;")
        }.returnEarly()
        val read = guard.methods.single {
            it.returnType == "Ljava/io/ByteArrayInputStream;" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("I")
        }
        check(read.implementation!!.registerCount >= 2)
        read.addInstructions(
            0,
            """
                const/4 v1, 0x0
                new-array v1, v1, [B
                new-instance v0, Ljava/io/ByteArrayInputStream;
                invoke-direct {v0, v1}, Ljava/io/ByteArrayInputStream;-><init>([B)V
                return-object v0
            """,
        )
        mutableClassDefBy("Lcrashguard/android/library/CrashGuard;")
            .methods.single { it.name == "start" && it.returnType == "V" && it.parameterTypes.isEmpty() }
            .returnEarly()
    }

    finalize {
        listApkEntries().filter { it.startsWith("lib/") && it.endsWith("/libCrashGuard.so") }
            .forEach { deleteResource(it) }
    }
}
