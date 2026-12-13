package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideTaxiFeedPatch = patch(
    name = "Hide Taxi Feed",
    description = "Hides promotional banners and the recommendation feed on the taxi home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        mutableClassDefBy(
            "Lmap/android/baidu/rentcaraar/homepage/homelist/HomeListManager;"
        ).methods.single {
            it.name == "updateListData" &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/util/ArrayList;", "Z")
        }.addInstructions(
            0,
            """
                const/4 p1, 0x0
                const/4 p2, 0x0
            """.trimIndent()
        )
    }
}
