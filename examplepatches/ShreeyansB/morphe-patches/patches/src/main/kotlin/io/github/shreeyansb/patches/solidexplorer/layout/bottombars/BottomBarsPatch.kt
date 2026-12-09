package io.github.shreeyansb.patches.solidexplorer.layout.bottombars

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.COMPATIBILITY_SOLID_EXPLORER
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.EXTENSION_PACKAGE
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.EXTENSION_PATH
import io.github.shreeyansb.patches.solidexplorer.shared.SettingList
import io.github.shreeyansb.patches.solidexplorer.shared.addSettings

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/BottomBarsPatch;"

@Suppress("unused")
val bottomBarsPatch = patch(
    name = "Bottom toolbar",
    description = "Adds a setting to move the toolbar, or the toolbar and the path bar, to the bottom of the screen. " +
        "The floating action button is moved above them."
) {
    compatibleWith(COMPATIBILITY_SOLID_EXPLORER)

    extendWith(EXTENSION_PATH)

    execute {
        addSettings(
            SettingList(
                key = "morphe_bottom_bars_mode",
                title = "Bars at the bottom",
                entries = listOf(
                    "off" to "Default",
                    "toolbar" to "Toolbar at the bottom",
                    "toolbar_and_path_bar" to "Toolbar and path bar at the bottom",
                ),
                defaultValue = "off",
                category = "file_lists"
            )
        )

        // Move the bars, and the views at the bottom above them.
        PanelLayoutOnViewAddedFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onPanelChildAdded(Landroid/view/ViewGroup;Landroid/view/View;)V"
        )

        // Hide the views moved above the bars completely when scrolling.
        SmartListOverlayConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p3 }, $EXTENSION_CLASS->adjustOverlayDistance(Landroid/view/View;I)I
                move-result p3
            """
        )

        // The path bar keeps a header in the file list at the top, but a footer at the bottom.
        // Without a header the list asks the adapter for the id of a position that is no longer in it
        // when the folder changes, which the adapter does not check. Return no id for these, as with a header.
        SectionedAdapterGetItemIdFingerprint.method.apply {
            val parameterRegisters = 2 // this, position
            if (implementation!!.registerCount - parameterRegisters < 2) {
                throw PatchException("Not enough registers in $name to check the position")
            }
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->isValidPosition(Landroid/widget/Adapter;I)Z
                    move-result v0
                    if-nez v0, :valid_position
                    const-wide/16 v0, -0x1
                    return-wide v0
                    :valid_position
                    nop
                """
            )
        }

        // Recreate the main screen when the setting is changed, to apply it.
        MainScreenPreferenceListenerFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->remapPreferenceKey(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """
        )
    }
}
