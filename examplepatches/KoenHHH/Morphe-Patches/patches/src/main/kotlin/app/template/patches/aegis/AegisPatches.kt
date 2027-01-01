package app.template.patches.aegis

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.addPanelLayout
import app.template.patches.shared.child

private val COMPATIBILITY_AEGIS = Compatibility(
    name = "Aegis Authenticator",
    packageName = "com.beemdevelopment.aegis",
    description = "Open source 2FA authenticator.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2B5BB5,
    targets = listOf(AppTarget(version = "3.4.3"))
)

private object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/beemdevelopment/aegis/ui/MainActivity;",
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
        document("res/xml/preferences.xml").use { document ->
            document.documentElement.child(
                "Preference",
                "app:layout" to "@layout/morphe_panel",
                "app:selectable" to "false"
            )
        }
    }
}

// Aegis has its own AMOLED theme, so there is only an accent patch.
@Suppress("unused")
val aegisAccentPatch = resourcePatch(
    name = "Accent Color",
    description = "Adds an accent color picker to the KH Patches section of the settings (Android 11+).",
    default = true
) {
    compatibleWith(COMPATIBILITY_AEGIS)
    dependsOn(menuPatch)

    execute {
        document("res/values/strings.xml").use { document ->
            document.documentElement.child("string", "name" to "morphe_accent").textContent = "md3"
        }
    }
}
