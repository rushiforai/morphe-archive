package io.github.shreeyansb.patches.solidexplorer.layout.bottombars

import app.morphe.patcher.Fingerprint

/**
 * Called when a view is added to the layout of a file panel.
 */
internal object PanelLayoutOnViewAddedFingerprint : Fingerprint(
    definingClass = "Lpl/solidexplorer/panel/ui/PanelLayout;",
    name = "onViewAdded",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

/**
 * Constructor of the class that hides a view when scrolling the file list,
 * with the distance the view is moved to hide it.
 */
internal object SmartListOverlayConstructorFingerprint : Fingerprint(
    definingClass = "Lpl/solidexplorer/common/gui/SmartListOverlay;",
    name = "<init>",
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        parameters.size == 5 && parameters[1] == "Landroid/view/View;" && parameters[2] == "I"
    }
)

/**
 * Preference listener of the main screen, which recreates the screen for some settings.
 */
internal object MainScreenPreferenceListenerFingerprint : Fingerprint(
    name = "onSharedPreferenceChanged",
    returnType = "V",
    parameters = listOf("Landroid/content/SharedPreferences;", "Ljava/lang/String;"),
    strings = listOf("bottom_context_toolbar", "force_single_column"),
    custom = { _, classDef -> classDef.type.startsWith("Lpl/solidexplorer/SolidExplorer") }
)

/**
 * Item id of the adapter of the file lists, by the position in the list.
 */
internal object SectionedAdapterGetItemIdFingerprint : Fingerprint(
    definingClass = "Lpl/solidexplorer/common/ordering/sections/SectionedAdapter;",
    name = "getItemId",
    returnType = "J",
    parameters = listOf("I")
)
