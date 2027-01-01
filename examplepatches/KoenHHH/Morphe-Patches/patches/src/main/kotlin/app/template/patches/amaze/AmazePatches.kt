package app.template.patches.amaze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.addPanelLayout
import app.template.patches.shared.child

private val COMPATIBILITY_AMAZE = Compatibility(
    name = "Amaze File Manager",
    packageName = "com.amaze.filemanager",
    description = "Open source file manager.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x3F51B5,
    targets = listOf(AppTarget(version = "3.11.5"))
)

private object AppConfigOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/amaze/filemanager/application/AppConfig;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf()
)

private val hookPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        AppConfigOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/Morphe;->init(Landroid/app/Application;)V"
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

// Amaze has its own accent color setting, so there is no accent patch.
@Suppress("unused")
val amazeAmoledPatch = resourcePatch(
    name = "AMOLED Black Theme",
    description = "Blackens the header, status bar and grey bars, with a switch in the KH Patches section of the settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AMAZE)
    dependsOn(menuPatch)

    execute {
        document("res/values/strings.xml").use { document ->
            document.documentElement.child("string", "name" to "morphe_amoled_prefs").textContent = "true"
            document.documentElement.child("string", "name" to "morphe_amoled_colors")
                .textContent = "holo_dark_background,holo_dark_action_mode"
        }
    }
}
