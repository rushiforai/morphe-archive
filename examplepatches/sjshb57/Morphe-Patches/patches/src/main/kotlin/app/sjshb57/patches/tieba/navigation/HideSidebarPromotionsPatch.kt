package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val SIDEBAR_DATA = "mainSidebar.getSidebarData"
private const val FILTER = "Lapp/sjshb57/extension/tieba/SidebarFilter;"

@Suppress("unused")
val hideSidebarPromotionsPatch = patch(
    name = "Hide Sidebar Promotions",
    description = "Hides sign-in rewards, campaign tasks, mini apps, games, store and wallet entries in the sidebar.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    dependsOn(tiebaExtensionPatch)

    execute {
        val bridge = classDefByStrings(SIDEBAR_DATA).single()
        val send = mutableClassDefBy(bridge).methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.firstOrNull() == "Lorg/json/JSONObject;" && it.hasString(SIDEBAR_DATA)
        }
        send.addInstruction(0, "invoke-static/range {p0 .. p0}, $FILTER->filter(Lorg/json/JSONObject;)V")
    }
}
