package app.sjshb57.patches.tieba.home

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
val hideHomeGameEntryPatch = patch(
    name = "Hide Home Game Entry",
    description = "Hides the top bar game icon and its promotional tips on the home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Home")

    execute {
        val icon = classDefByStrings("HomeTopBarIconInfo(scheme=").single()
        val parser = classDefByStrings("bar_icon_info").single().methods.single {
            it.parameterTypes == listOf("Lorg/json/JSONObject;") && it.hasString("bar_icon_info")
        }
        val getter = checkNotNull(parser.instructionsOrNull).mapNotNull {
            it.getReference<MethodReference>()
        }.distinct().single { it.parameterTypes.isEmpty() && it.returnType == icon.type }

        getter.getMutableMethod().returnEarly(null)
    }
}
