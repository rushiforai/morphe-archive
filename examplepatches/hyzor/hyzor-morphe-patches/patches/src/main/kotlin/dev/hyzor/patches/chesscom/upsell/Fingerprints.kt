package dev.hyzor.patches.chesscom.upsell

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
 * (`navigationinterface/e` in 4.10.40), so the dialog and the screen go through the one call.
 * The marker is the only obfuscated type of that package the router takes here: its siblings
 * take `NavigationDirections` itself.
 */
internal object NavigateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroidx/fragment/app/FragmentActivity;",
        "Lcom/chess/navigationinterface/",
    ),
    strings = listOf("activity", "directions"),
    custom = { method, _ ->
        !method.parameterTypes[1].startsWith("Lcom/chess/navigationinterface/Navigation")
    },
)
