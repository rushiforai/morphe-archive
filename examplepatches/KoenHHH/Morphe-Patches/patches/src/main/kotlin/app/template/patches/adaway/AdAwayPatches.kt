package app.template.patches.adaway

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.addPanelLayout
import app.template.patches.shared.child

private val COMPATIBILITY_ADAWAY = Compatibility(
    name = "AdAway",
    packageName = "org.adaway",
    description = "Ad blocker using the hosts file or a local VPN.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xB71C1C,
    targets = listOf(AppTarget(version = null), AppTarget(version = "6.1.4"))
)

private object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lorg/adaway/AdAwayApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf()
)

private val hookPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, Lapp/template/extension/Morphe;->init(Landroid/app/Application;)V"
        )
    }
}

// Adds the "Morphe" section at the bottom of the app's settings, drawn by MorphePanel.
private val menuPatch = resourcePatch {
    dependsOn(hookPatch)

    execute {
        addPanelLayout(get("res/layout/morphe_panel.xml"))
        document("res/xml/preferences_main.xml").use { document ->
            document.documentElement.child(
                "Preference",
                "app:layout" to "@layout/morphe_panel",
                "app:selectable" to "false"
            )
        }
    }
}

@Suppress("unused")
val adAwayAmoledPatch = resourcePatch(
    name = "AMOLED Black Theme",
    description = "Adds an AMOLED black switch to the KH Patches section of the settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ADAWAY)
    dependsOn(menuPatch)

    execute {
        document("res/values/styles.xml").use { document ->
            val resources = document.documentElement
            val card = resources.child("style", "name" to "MorpheCard", "parent" to "")
            card.child("item", "name" to "cardBackgroundColor").textContent = "#ff0d0d0d"
            card.child("item", "name" to "cardCornerRadius").textContent = "2dp"
            card.child("item", "name" to "cardElevation").textContent = "2dp"

            val theme = resources.child("style", "name" to "MorpheAmoled", "parent" to "")
            listOf(
                "android:colorBackground" to "#ff000000",
                "android:windowBackground" to "@android:color/black",
                "android:statusBarColor" to "#ff000000",
                "android:navigationBarColor" to "#ff000000",
                "colorSurface" to "#ff000000",
                "elevationOverlayEnabled" to "false",
                "cardViewStyle" to "@style/MorpheCard"
            ).forEach { (name, value) -> theme.child("item", "name" to name).textContent = value }
        }
    }
}

@Suppress("unused")
val adAwayAccentPatch = resourcePatch(
    name = "Accent Color",
    description = "Adds an accent color picker to the KH Patches section of the settings (Android 11+).",
    default = true
) {
    compatibleWith(COMPATIBILITY_ADAWAY)
    dependsOn(menuPatch)

    execute {
        // The extension shows the color picker only when this string exists.
        document("res/values/strings.xml").use { document ->
            document.documentElement.child("string", "name" to "morphe_accent").textContent = "primary,primaryVariant"
        }
    }
}
