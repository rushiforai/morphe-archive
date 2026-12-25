package app.purepatches.pure.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE

private const val ENTRY_CLASS = "Lapp/purepatches/extension/SettingsEntry;"
private const val PREFS_CLASS = "Lapp/purepatches/extension/Prefs;"

internal object PureAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/soulplatform/pure/app/PureApp;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf()
)

internal object SettingsScreenFingerprint : Fingerprint(
    definingClass = "Lcom/soulplatform/pure/screen/profileFlow/settings/SettingsFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

@Suppress("unused")
val patchesSettingsPatch = patch(
    name = "Settings screen",
    description = "Adds a Victorshx Patches button in settings to turn individual patches on or off.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    extendWith("extensions/pure.mpe")

    execute {
        PureAppOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, $PREFS_CLASS->setContext(Landroid/content/Context;)V"
        )

        SettingsScreenFingerprint.method.addInstructions(
            0,
            "invoke-static {p1}, $ENTRY_CLASS->install(Landroid/view/View;)V"
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            application.appendChild("activity") {
                setAttribute("android:name", "app.purepatches.extension.SettingsActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:label", "Victorshx Patches")
            }
        }
    }
}
