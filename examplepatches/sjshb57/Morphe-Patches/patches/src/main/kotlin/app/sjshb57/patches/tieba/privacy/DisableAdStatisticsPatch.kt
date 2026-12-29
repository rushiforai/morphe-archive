package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val disableAdStatisticsPatch = patch(
    name = "Disable Ad Statistics",
    description = "Disables ad request, impression, click and bidding statistics.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        for (key in listOf("pref_key_fun_ad_server_record_enable", "unified_pool_bidding_log_switch")) {
            classDefByStrings(key).flatMap { it.methods }.single {
                it.name == "isOpen" && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.hasString(key)
            }.getMutableMethod().returnEarly(false)
        }

        val sender = classDefByStrings("https://als.baidu.com/clog/clog").single()
        mutableClassDefBy(sender).methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.size == 1
        }.addInstructions(0, """
            instance-of t0, p0, Lcom/baidu/nadcore/stats/request/ClogBuilder;
            if-eqz t0, :keep
            return-void
            :keep
        """)
    }
}
