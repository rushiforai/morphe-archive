package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Decides if Waze's own dropdown is visible.
 */
internal object PillVisibilityFingerprint : Fingerprint(
    returnType = "Z",
    strings = composable("com.waze.main_screen.pre_drive.rememberVehicleTypePillVisibility"),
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
