/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.upsell

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The one helper every dialog direction goes through:
 * static void show(Router router, NavigationDialogDirections direction, FragmentManager manager).
 */
internal object ShowDialogDirectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "L",
        "Lcom/chess/navigationinterface/NavigationDialogDirections;",
        "Landroidx/fragment/app/FragmentManager;",
    ),
    strings = listOf("fragmentManager"),
)

/**
 * The router's navigate(activity, directions), which opens every full screen. 4.10.33 widened
 * the second parameter to the marker interface both kinds of directions share
 * (`navigationinterface/d`), so the dialog and the screen go through the one call.
 */
internal object NavigateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroidx/fragment/app/FragmentActivity;",
        "Lcom/chess/navigationinterface/d;",
    ),
    strings = listOf("activity", "directions"),
)
