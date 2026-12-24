package app.template.patches.amazon.darkmode

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.AMAZON_IN_COMPATIBILITY
import app.template.patches.shared.Constants.AMAZON_SHOPPING_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val DARK_MODE = "Lxyz/urro/amazon/DarkMode;"

private lateinit var modeOption: Option<String>

private val amazonDarkModeResourcePatch = resourcePatch {
    execute {
        if (modeOption.value == "off") return@execute

        // v32.12 and below keep forceDarkAllowed in values-v29, v32.13 and above in values.
        var patched = 0
        for (path in listOf("res/values-v29/styles.xml", "res/values/styles.xml")) {
            if (!get(path).exists()) continue
            document(path).use { styles ->
                val items = styles.getElementsByTagName("item")
                for (i in 0 until items.length) {
                    val item = items.item(i) as Element
                    if (item.getAttribute("name") == "android:forceDarkAllowed") {
                        item.textContent = "true"
                        patched++
                    }
                }
            }
        }
        check(patched > 0) { "This version of the app has no force-dark setting in its styles, so dark mode can't be applied." }
    }
}

@Suppress("unused")
val amazonDarkModePatch = bytecodePatch(
    name = "Dark mode",
    description = "Force dark mode for Amazon Shopping.",
    default = true,
) {
    compatibleWith(AMAZON_SHOPPING_COMPATIBILITY, AMAZON_IN_COMPATIBILITY)
    dependsOn(amazonDarkModeResourcePatch)
    extendWith("extensions/amazon.mpe")

    modeOption = stringOption(
        key = "amazonDarkMode",
        default = "follow_system",
        values = mapOf(
            "Off" to "off",
            "Follow system" to "follow_system",
            "Always on" to "on",
        ),
        title = "Dark mode",
        description = "Off / Follow system / Always on.",
    )

    execute {
        val suffix = when (modeOption.value) {
            "off" -> return@execute
            "on" -> "Always"
            else -> ""
        }

        // v0 is free here: the method starts by loading the same field into it. The page address in p1 is still needed.
        MShopWebViewContainerOnPageFinishedFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/amazon/mShop/web/MShopWebViewContainer;->mWebView:Lcom/amazon/mShop/web/MShopWebView;
                invoke-static { v0 }, $DARK_MODE->stylePage$suffix(Landroid/webkit/WebView;)V
            """,
        )

        // Last return first, so the earlier positions stay valid.
        val tabIcon = BaseTabControllerGetTabIconFingerprint.method
        tabIcon.implementation!!.instructions.toList().withIndex().reversed()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .forEach { (index, _) ->
                val icon = tabIcon.getInstruction<OneRegisterInstruction>(index).registerA
                tabIcon.addInstructions(index, "invoke-static { v$icon }, $DARK_MODE->tintTabIcon$suffix(Landroid/widget/ImageView;)V")
            }
    }
}
