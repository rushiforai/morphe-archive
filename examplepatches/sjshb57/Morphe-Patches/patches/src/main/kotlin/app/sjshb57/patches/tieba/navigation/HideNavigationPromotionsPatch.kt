package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideNavigationPromotionsPatch = patch(
    name = "Hide Navigation Promotions",
    description = "Hides live tab prompts, forum entry guides and timed profile tab animations.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    execute {
        val views = "Lcom/baidu/tieba/homepage/personalize/view/"
        val tabs = mutableClassDefBy("${views}HomeTabBarView;")
        for (view in listOf("LiveAnimTabView", "LiveTipLabelView")) {
            tabs.methods.single { method ->
                method.returnType == "V" && method.parameterTypes == listOf("Z") && method.instructionsOrNull?.any {
                    it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == "$views$view;"
                } == true
            }.returnEarly()
        }

        val bottom = "Lcom/baidu/tbadk/mainTab/"
        mutableClassDefBy("${bottom}enterForum/EnterForumGuideData;").methods.single {
            it.name == "isAvailable" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.returnEarly(false)
        mutableClassDefBy("${bottom}MaintabBottomIndicator;").methods.single {
            it.name == "setLottieView" && it.hasString("sync_send_maintab_my_tab_lottie_url")
        }.returnEarly()
    }
}
