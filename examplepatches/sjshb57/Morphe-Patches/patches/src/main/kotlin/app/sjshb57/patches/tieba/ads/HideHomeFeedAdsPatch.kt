package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.skipHomeThreadsWhen
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideHomeFeedAdsPatch = patch(
    name = "Hide Home Feed Ads",
    description = "Prevents ad insertion in the current and legacy home feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        skipHomeThreadsWhen("getShowAdSubscript")
        val banner = "recommend_banner_ad_video"
        mutableClassDefBy(classDefByStrings(banner).single()).methods.single {
            it.returnType == "Z" && it.parameterTypes == listOf("I") && it.hasString(banner)
        }.returnEarly(false)

        val service = "Lcom/baidu/tieba/ad/under/service/IHomeAdxInsertService;"
        val implementation = classDefByStrings("adCacheWrapperMap").single { service in it.interfaces }
        val inserts = mutableClassDefBy(implementation).methods.filter {
            it.returnType == "V" && it.hasString("tempDataList") && it.hasString("commonLogParams")
        }
        check(inserts.size == 3) { "Expected 3 home ad insertions, found ${inserts.size}" }
        inserts.forEach { it.returnEarly() }

        val data = "Ltbclient/Personalized/DataRes\$Builder;"
        val marker = "解析page_data"
        val legacy = mutableClassDefBy(classDefByStrings(marker).single())
        legacy.methods.single {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(data, "Z", "I") &&
                it.calls("Lcom/baidu/tieba/ad/under/utils/SplashForbidAdHelperKt;")
        }.returnEarly(false)

        val parse = legacy.methods.single { it.hasString(marker) }
        val cards = checkNotNull(parse.implementation).instructions.mapNotNull {
            it.getReference<MethodReference>()
        }.single {
            it.returnType == "Ljava/util/List;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(data, "Ljava/util/Map;")
        }
        cards.getMutableMethod().clearFieldRead("$data->banner_list:Ltbclient/BannerList;")
    }
}
