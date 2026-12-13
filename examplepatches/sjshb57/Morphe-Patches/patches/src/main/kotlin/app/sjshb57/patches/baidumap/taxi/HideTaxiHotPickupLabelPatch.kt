package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities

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
    }
}
