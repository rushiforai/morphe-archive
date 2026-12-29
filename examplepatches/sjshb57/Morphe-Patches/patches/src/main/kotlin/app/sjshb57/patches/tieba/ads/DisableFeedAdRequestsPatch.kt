package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableFeedAdRequestsPatch = patch(
    name = "Disable Feed Ad Requests",
    description = "Uses the built-in ad request blocks for home, forum and post feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val config = classDefByStrings("ad_feed_ad_home_blocked").single()
        val dispatch = classDefByStrings("PB_BANNER").flatMap { it.methods }.single {
            it.returnType == "Z" && it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.hasString("PB_COMMENT") && it.hasString("RECOM") && it.hasString("FRS")
        }
        val checks = dispatch.instructionsOrNull!!.mapNotNull {
            it.getReference<MethodReference>()
        }.filter { it.definingClass == config.type && it.parameterTypes.isEmpty() && it.returnType == "Z" }.toSet()
        check(checks.size == 3) { "Expected 3 feed ad switches, found ${checks.size}" }
        checks.forEach { it.getMutableMethod().returnEarly(true) }
    }
}
