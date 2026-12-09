package semicoloncolonel.mobilestream.patches.straitstimes.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.straitstimes.shared.Constants
import semicoloncolonel.mobilestream.patches.straitstimes.shared.HTML_LOADS
import semicoloncolonel.mobilestream.patches.straitstimes.shared.filterWebViewLoads

// The Straits Times 11.12.0 is a Flutter app. Two sections at the end of an article
// are removed:
//
//   "From around the web"  Taboola's widget. Flutter writes a small HTML page that
//                          loads Taboola's script and hands it to a WebView. The page
//                          is replaced with an empty one before the WebView loads it,
//                          and the WebView stays a few pixels tall.
//
//   "Recommended buys"     SPH's shopping widget. It is not a WebView: it is a native
//                          Jetpack Compose view (com.sph.shopping_widget.ShoppingWidgetPlatformView)
//                          drawn as a Flutter platform view. The Compose view measures
//                          its own content and tells Dart how tall to make the slot
//                          through the "onHeightChanged" platform-channel message; Dart
//                          collapses the slot to nothing when the reported height is 0.
//                          That reported height is forced to 0 here, so the widget takes
//                          no space, which is the app's own empty state.
//
//                          The switch for the widget, enable_shopping_widget inside the
//                          retail_link_converter_config Remote Config value, is also
//                          turned off in the bundled defaults. That alone is not enough,
//                          because a re-signed app can still fetch live Remote Config,
//                          which returns the value as on. The default edit only helps in
//                          the case where the live fetch does fail, so it is kept as a
//                          second layer and does not fail the build when it finds nothing.

private const val SHOPPING_WIDGET_CLASS =
    "Lcom/sph/shopping_widget/ShoppingWidgetPlatformView;"
private const val HEIGHT_CHANNEL_MESSAGE = "onHeightChanged"

private val REMOTE_CONFIG_DEFAULTS = listOf(
    "assets/flutter_assets/assets/remote-config/prod/remote_config_defaults.xml",
    "assets/flutter_assets/assets/remote-config/uat/remote_config_defaults.xml",
)
private const val SHOPPING_WIDGET_ON = "\"enable_shopping_widget\":true"
private const val SHOPPING_WIDGET_OFF = "\"enable_shopping_widget\":false"

// Second layer: turn the switch off in the bundled Remote Config defaults, used only when
// the live fetch fails. Tolerant on purpose, so a future build that drops or renames the
// asset does not break the patch; the bytecode hook below is the real lever.
private val hideShoppingWidgetDefaultPatch = resourcePatch {
    execute {
        REMOTE_CONFIG_DEFAULTS.forEach { path ->
            val file = get(path)
            if (!file.exists()) return@forEach
            val text = file.readText()
            if (SHOPPING_WIDGET_ON !in text) return@forEach
            file.writeText(text.replace(SHOPPING_WIDGET_ON, SHOPPING_WIDGET_OFF))
        }
    }
}

@Suppress("unused")
val hideArticleSectionsPatch = bytecodePatch(
    name = "Hide article sections",
    description = "Hides the Taboola \"From around the web\" section and the \"Recommended buys\" section at the end of articles.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(hideShoppingWidgetDefaultPatch)
    extendWith("extensions/extension.mpe")

    execute {
        if (filterWebViewLoads(HTML_LOADS, "filterHtml") == 0) {
            throw PatchException("The Straits Times: Flutter WebView HTML loads not found")
        }

        // Force the shopping widget's reported height to 0 so Dart collapses its slot.
        // The reporter is the single method in ShoppingWidgetPlatformView that sends the
        // "onHeightChanged" channel message; its double argument is the measured height.
        val reporters = forEachMatchingMethod(
            { classDef -> classDef.type == SHOPPING_WIDGET_CLASS },
            { method ->
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        HEIGHT_CHANNEL_MESSAGE
                } == true
            },
        ) { method ->
            val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
            val parameterRegisters = method.parameterTypes.sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            } + if (isStatic) 0 else 1
            var register = method.implementation!!.registerCount - parameterRegisters
            if (!isStatic) register += 1 // Skip the implicit "this" register.
            // Walk to the double parameter and overwrite it with 0.0 before it is read.
            val heightRegister = method.parameterTypes.firstNotNullOfOrNull { type ->
                val here = register
                register += if (type.toString() == "J" || type.toString() == "D") 2 else 1
                if (type.toString() == "D") here else null
            } ?: throw PatchException(
                "The Straits Times: the shopping widget height reporter has no height argument",
            )
            method.addInstructions(0, "const-wide/16 v$heightRegister, 0x0")
        }

        if (reporters == 0) {
            throw PatchException("The Straits Times: the shopping widget height reporter was not found")
        }
    }
}
