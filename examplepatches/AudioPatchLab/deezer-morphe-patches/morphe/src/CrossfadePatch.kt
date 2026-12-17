package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

@Suppress("unused")
val crossfadePatch = patch(
    name = "Fix crossfade",
    description = "Prevents invalid CPU frequency reports from incorrectly disabling native crossfade.",
) {
    compatibleWith(deezerCompatibility)
    execute {
        val cpu = mutableClassDefBy("LIIIIIlIlIlllllll;")
        val frequency = cpu.methods.single {
            it.name == "llIlllIlIIIIIII" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }
        check(checkNotNull(frequency.implementation).instructions.any {
            (it as? ReferenceInstruction)?.reference.toString() == "/cpufreq/cpuinfo_max_freq"
        })
        val sane = MutableMethod(ImmutableMethod(
            cpu.type, "morpheSaneCpuFrequency",
            listOf(ImmutableMethodParameter("I", emptySet(), null)), "I",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
        ))
        sane.addInstructionsWithLabels(0, """
            const/16 v0, 0x3e8
            if-ge p0, v0, :valid_frequency
            const/4 p0, -0x1
            :valid_frequency
            return p0
        """.trimIndent())
        check(cpu.methods.add(sane))
        val returns = checkNotNull(frequency.implementation).instructions.withIndex().filter {
            it.value.opcode == Opcode.RETURN
        }
        check(returns.size == 1)
        val result = returns.single()
        val register = (result.value as OneRegisterInstruction).registerA
        // Values below 1 MHz cannot describe the maximum clock of a supported
        // Android device. Use the native unknown (-1) path instead of treating
        // a bogus sysfs report as evidence of a very slow processor.
        frequency.replaceInstruction(result.index,
            "invoke-static {v$register}, ${cpu.type}->morpheSaneCpuFrequency(I)I")
        frequency.addInstructionsWithLabels(result.index + 1, """
            move-result v$register
            return v$register
        """.trimIndent())
    }
}
