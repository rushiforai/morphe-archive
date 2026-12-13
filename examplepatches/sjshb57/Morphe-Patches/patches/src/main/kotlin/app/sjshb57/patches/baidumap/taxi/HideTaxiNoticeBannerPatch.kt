package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideTaxiNoticeBannerPatch = patch(
    name = "Hide Taxi Notice Banner",
    description = "Hides the promotional notice banner on the taxi home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/dunotice/view/DuNoticeWidget;"
        val home = "Lmap/android/baidu/rentcaraar/newhome/home/BottomHeadCardComponent;"
        val widget = mutableClassDefBy(owner)
        val interfaces = classDefBy(home).interfaces
        val callback = widget.fields.single { it.type in interfaces }
        val reference = "$owner->${callback.name}:${callback.type}"

        widget.methods.single {
            it.name == "setVisibility" &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                it.references(reference)
        }.addInstructions(
            0,
            """
                iget-object t0, p0, $reference
                instance-of t0, t0, $home
                if-eqz t0, :keep_visibility
                const/16 p1, 0x8
                :keep_visibility
            """.trimIndent()
        )
    }
}
