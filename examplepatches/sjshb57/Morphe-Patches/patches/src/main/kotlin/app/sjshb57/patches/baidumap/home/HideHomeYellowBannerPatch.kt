package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideHomeYellowBannerPatch = patch(
    name = "Hide Home Yellow Banner",
    description = "Hides the horizontal banner on the home map, including rotating banners and notices.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Home")

    execute {
        val owner = "Lcom/baidu/baidumaps/aihome/map/presenter/YellowBannerPresenter;"
        val methods = mutableClassDefBy(owner).methods

        val single = methods.single {
            it.name == "showYellowBanner" && it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.references("$owner->initBannerView(I)V") &&
                it.references("$owner->showYbBannerAnim()V")
        }
        val rotating = methods.single {
            it.name == "showSwitcherBanner" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                it.references("$owner->showViewSwitcher(Ljava/util/List;Z)V") &&
                it.references("$owner->showYbBannerAnim()V")
        }

        single.returnEarly()
        rotating.returnEarly()
    }
}
