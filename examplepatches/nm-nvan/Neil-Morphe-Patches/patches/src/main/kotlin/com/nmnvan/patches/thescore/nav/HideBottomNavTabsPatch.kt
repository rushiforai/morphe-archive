package com.nmnvan.patches.thescore.nav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.bytecodePatch
import com.nmnvan.patches.thescore.settings.settingsPatch
import com.nmnvan.patches.thescore.shared.Constants.COMPATIBILITY_THESCORE
import com.nmnvan.patches.thescore.shared.Constants.EXTENSION_PACKAGE
import com.nmnvan.patches.thescore.shared.addInstructionsAtControlFlowLabel
import com.nmnvan.patches.thescore.shared.callBeforeReturnVoid
import com.nmnvan.patches.thescore.shared.filterReturnedInts
import com.nmnvan.patches.thescore.shared.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/patches/BottomNavPatch;"

/**
 * BottomNavController(navGraphIds, fragmentManager, containerId, …, deepLink, tabs[, …]).
 * After checking that navGraphIds and tabs line up, it creates a SparseArray of fragment tags.
 * The tab list is the last List parameter (26.17.0 added a parameter after it).
 */
internal object BottomNavControllerConstructorFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("bottomNavigation#"),
    filters = listOf(newInstance("Landroid/util/SparseArray;")),
    custom = { method, _ ->
        method.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;" &&
            method.parameterTypes.count { it.toString() == "Ljava/util/List;" } == 2
    }
)

/**
 * SettingsStorageGateway: the saved "last active" bottom tab, or Scores if none.
 */
internal object SavedBottomTabFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf(),
    strings = listOf("navigator.last_active_tab_v2"),
)

@Suppress("unused")
val hideBottomNavTabsPatch = bytecodePatch(
    name = "Hide bottom navigation tabs",
    description = "Adds options in Morphe Settings to hide the News, Scores, Favorites and Bet tabs. Leagues is always shown.",
    default = true
) {
    compatibleWith(COMPATIBILITY_THESCORE)

    dependsOn(settingsPatch)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        BottomNavControllerConstructorFingerprint.let {
            it.method.apply {
                // The tab list is the last List parameter (p0 is "this"; no wide parameters).
                val tabsRegister = "p${parameterTypes.indexOfLast { it.toString() == "Ljava/util/List;" } + 1}"

                // Filter only the visible tabs, after the app checked they match the nav graphs.
                addInstructionsAtControlFlowLabel(
                    it.instructionMatches.first().index,
                    """
                        invoke-static/range { $tabsRegister .. $tabsRegister }, $EXTENSION_CLASS->filterTabs(Ljava/util/List;)Ljava/util/List;
                        move-result-object $tabsRegister
                    """
                )

                // Back returns to the "home" tab (News); use Leagues if News is hidden.
                callBeforeReturnVoid("$EXTENSION_CLASS->fixHomeTab(Ljava/lang/Object;)V")
            }
        }

        // Start on Leagues if the tab the app would open on is hidden.
        SavedBottomTabFingerprint.method.filterReturnedInts("$EXTENSION_CLASS->getStartTab(I)I")
    }
}
