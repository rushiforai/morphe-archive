package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

/**
 * Decides if Waze's own dropdown is visible.
 */
private object PillVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/waze/main_screen/t/al;",
    returnType = "Z",
    strings = listOf(
        "com.waze.main_screen.pre_drive.rememberVehicleTypePillVisibility (PreDriveScreen.kt:1299)"
    ),
)

@Suppress("unused")
val vehiclePillPatch = patch(
    name = "Vehicle icon dropdown",
    description = "Shows the vehicle dropdown under the compass, also during a drive, with an icon of " +
        "the selected vehicle.",
    default = true
) {
    category("Map controls")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(mapControlsPatch)

    execute {
        HasVehicleDropdownFingerprint.method.addInstructions(0, RETURN_TRUE)

        // Waze's own dropdown would be a second one, at the bottom of the map.
        PillVisibilityFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, Lapp/template/extension/waze/MapControls;->replacesVehicleDropdown()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """
        )
    }
}
