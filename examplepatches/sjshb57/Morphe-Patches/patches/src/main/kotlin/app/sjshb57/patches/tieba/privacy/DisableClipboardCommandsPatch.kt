package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableClipboardCommandsPatch = patch(
    name = "Disable Clipboard Commands",
    description = "Skips automatic clipboard checks for share commands on startup and resume.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        val command = mutableClassDefBy("Lcom/baidu/searchbox/wordscommand/WordCommandManager;")
        for (name in listOf("handleClipboardData", "registerClipChangedListener")) {
            command.methods.single { it.name == name && it.parameterTypes.isEmpty() }.returnEarly()
        }
        command.methods.single { it.name == "isHaveWordCommand" && it.parameterTypes.isEmpty() }.returnEarly(false)

        fun Method.readsClipboard() = instructionsOrNull?.any {
            it.getReference<MethodReference>()?.toString() ==
                "Lcom/baidu/tbadk/core/util/UtilHelper;->getClipBoardContent()Ljava/lang/String;"
        } == true

        val token = mutableClassDefBy("Lcom/baidu/tbadk/BdToken/BdTokenController;")
        token.methods.single {
            it.parameterTypes == listOf("J") && it.hasString("BdTokenController | safeCheckClipBoard：方法调用")
        }.returnEarly()
        token.methods.single { it.returnType == "Ljava/lang/String;" && it.readsClipboard() }.returnEarly(null)
        token.methods.single { it.returnType == "Z" && it.readsClipboard() }.returnEarly(false)

        val interstitial = classDefByStrings("key_home_insert_ad_show_time").single()
        mutableClassDefBy(interstitial).methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.readsClipboard()
        }.returnEarly(false)
    }
}
