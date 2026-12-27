package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideTaxiHotPickupLabelPatch = patch(
    name = "Hide Taxi Hot Pickup Label",
    description = "Hides the popular pickup location label while preserving the address and other status hints.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/newhome/newselectnode/SelectNodeView3;"
        val schedule = "Lcom/baidu/mapframework/nirvana/schedule/ScheduleConfig;"
        mutableClassDefBy(owner).methods.single {
            it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I", "I") &&
                it.references("$schedule->forData()$schedule")
        }.addInstructions(
            0,
            """
                if-eqz p1, :keep_status_label
                const-string t0, "附近最热"
                invoke-virtual {p1, t0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :keep_status_label
                const-string p1, ""
                :keep_status_label
            """.trimIndent()
        )

        val label = "附近最热上车位置"
        val callback = classDefByStrings(label).single {
            it.type.startsWith("Lmap/android/baidu/rentcaraar/reservation/page/ReservationHomePage\$")
        }
        val (method, index) = mutableClassDefBy(callback).methods.flatMap { method ->
            method.instructionsOrNull.orEmpty().mapIndexedNotNull { index, instruction ->
                if (instruction.getReference<StringReference>()?.string == label) method to index else null
            }
        }.single()
        val instructions = checkNotNull(method.implementation).instructions
        val register = instructions[index].registersUsed.single()
        val call = instructions[index + 1]
        val setter = call.getReference<MethodReference>()
        check(call.opcode == Opcode.INVOKE_VIRTUAL &&
            setter?.definingClass == "Lmap/android/baidu/rentcaraar/searchbox/RentcarSearchBoxCard;" &&
            setter.returnType == "V" &&
            setter.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
            call.registersUsed.last() == register) { "Unexpected reservation pickup label flow" }

        method.replaceInstruction(index, "const-string v$register, \"\"")
    }
}
