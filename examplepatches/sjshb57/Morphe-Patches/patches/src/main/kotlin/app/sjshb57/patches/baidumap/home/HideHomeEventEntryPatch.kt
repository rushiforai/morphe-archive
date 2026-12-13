package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideHomeEventEntryPatch = patch(
    name = "Hide Home Event Entry",
    description = "Hides the floating promotional event entry on the home map.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Home")

    execute {
        val owner = "Lcom/baidu/baidumaps/aihome/map/presenter/HomeMapOperatePresenter;"
        val methods = mutableClassDefBy(owner).methods
        val entry = "$owner->mEventEntryView:Landroid/widget/RelativeLayout;"

        val normal = methods.single {
            it.name == "showEventEntry" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.references(entry)
        }
        val splash = methods.single {
            it.name == "onEventMainThread" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.references(entry) &&
                it.references("$owner->doEventEntryShowAnim()V")
        }

        normal.returnEarly()
        splash.returnEarly()
    }
}
