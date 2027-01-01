package app.template.patches.wifianalyzer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.addPanelLayout
import app.template.patches.shared.child
import org.w3c.dom.Element

private val COMPATIBILITY_WIFIANALYZER = Compatibility(
    name = "WiFiAnalyzer",
    packageName = "com.vrem.wifianalyzer",
    description = "Open source Wi-Fi analyzer by VREM.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x308234,
    targets = listOf(AppTarget(version = "3.3.1"))
)

private object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/vrem/wifianalyzer/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

private val hookPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/Morphe;->init(Landroid/app/Activity;)V"
        )
    }
}

private val menuPatch = resourcePatch {
    dependsOn(hookPatch)

    execute {
        addPanelLayout(get("res/layout/morphe_panel.xml"))
        document("res/xml/settings.xml").use { document ->
            document.documentElement.child(
                "Preference",
                "app:layout" to "@layout/morphe_panel",
                "app:selectable" to "false"
            )
        }
    }
}

@Suppress("unused")
val wifiAnalyzerAmoledPatch = resourcePatch(
    name = "AMOLED Black Theme",
    description = "Makes the grey parts black, with a switch in the KH Patches section of the settings (Android 11+).",
    default = true
) {
    compatibleWith(COMPATIBILITY_WIFIANALYZER)
    dependsOn(menuPatch)

    execute {
        document("res/values/strings.xml").use { document ->
            document.documentElement.child("string", "name" to "morphe_amoled_colors")
                .textContent = "background,nav_bottom_background"
        }
        document("res/values/styles.xml").use { document ->
            // The start screen is drawn before the app runs, so it is always black.
            val styles = document.getElementsByTagName("style")
            for (i in 0 until styles.length) {
                val style = styles.item(i) as Element
                if (style.getAttribute("name") != "ThemeSplash") continue
                val items = style.getElementsByTagName("item")
                for (j in 0 until items.length) {
                    val item = items.item(j) as Element
                    if (item.getAttribute("name") == "windowSplashScreenBackground") {
                        item.textContent = "@android:color/black"
                    }
                }
            }

            val theme = document.documentElement.child("style", "name" to "MorpheAmoled", "parent" to "")
            listOf(
                "android:colorBackground" to "#ff000000",
                "android:windowBackground" to "@android:color/black",
                "android:statusBarColor" to "#ff000000",
                "android:navigationBarColor" to "#ff000000",
                "colorBackgroundFloating" to "#ff000000",
                "colorPrimary" to "#ff000000",
                "colorPrimaryDark" to "#ff000000"
            ).forEach { (name, value) -> theme.child("item", "name" to name).textContent = value }
        }
    }
}

@Suppress("unused")
val wifiAnalyzerAccentPatch = resourcePatch(
    name = "Accent Color",
    description = "Adds an accent color picker to the KH Patches section of the settings (Android 11+).",
    default = true
) {
    compatibleWith(COMPATIBILITY_WIFIANALYZER)
    dependsOn(menuPatch)

    execute {
        document("res/values/strings.xml").use { document ->
            document.documentElement.child("string", "name" to "morphe_accent")
                .textContent = "selected,selected_background,accent_material_dark"
        }
    }
}
