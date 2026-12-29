package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableAdPreloadingPatch = patch(
    name = "Disable Ad Preloading",
    description = "Skips automatic DSP initialization, ad preloading and FunAd cache refill requests.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val marker = "[gate拦截] prepare 不发起广告请求"
        val prepare = classDefByStrings(marker).single().methods.single {
            it.returnType == "V" && it.hasString(marker)
        }
        val gate = prepare.instructionsOrNull!!.mapNotNull {
            it.getReference<MethodReference>()
        }.single { it.returnType == "Z" && it.parameterTypes.isEmpty() }
        mutableClassDefBy(gate.definingClass).methods.single {
            it == gate && it.calls("Lcom/baidu/tbadk/TbSingleton;")
        }.returnEarly(false)

        val cacheMarker = "] adload屏蔽期命中，跳过 "
        val cache = classDefByStrings(cacheMarker).single()
        val refill = cache.methods.single { it.returnType == "V" && it.hasString(cacheMarker) }
        val blocked = refill.instructionsOrNull!!.mapNotNull {
            it.getReference<MethodReference>()
        }.single {
            it.definingClass == cache.type && it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "Z"
        }
        blocked.getMutableMethod().returnEarly(true)

        val tests = mutableClassDefBy("Lcom/baidu/tbadk/abtest/UbsABTestHelper;").methods
        val switches = listOf(
            "isPersonalizeFunAdABTest", "isFrsFunAdSdkTest",
            "isPbPageBannerFunAdSdkTest", "isPbCommentFunAdABTest"
        )
        for (name in switches) {
            tests.single { it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z" }.returnEarly(false)
        }
    }
}
