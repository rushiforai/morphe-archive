/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import app.morphe.patches.reddit.shared.usesString
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val HOME_PAGER_PRESENTER = "Lcom/reddit/feedslegacy/switcher/impl/homepager/b;"
internal const val BACK_EXIT_VARIANT = "Lcom/reddit/widget/bottomnav/BottomNavBackExitVariant;"

internal data class DisableAutoRefreshTargets(
    val homePagerAutoRefresh: Method,
    val backExitValueOf: Method,
)

internal fun resolveDisableAutoRefreshTargets(classes: Collection<ClassDef>): DisableAutoRefreshTargets {
    val byType = classes.associateBy { it.type }

    val presenter = byType[HOME_PAGER_PRESENTER]
        ?: throw PatchException("Missing HomePager presenter: $HOME_PAGER_PRESENTER")
    // i(Z)V in build 2649050, j(Z)V in 2649001: the only (Z)V method of the presenter that uses "home".
    val homePagerAutoRefresh = presenter.methods.singleOrNull {
        it.params == listOf("Z") && it.returnType == "V" && it.usesString("home")
    } ?: throw PatchException("Expected unique (Z)V auto-refresh method using \"home\" in $HOME_PAGER_PRESENTER")

    val backExit = byType[BACK_EXIT_VARIANT]
        ?: throw PatchException("Missing BottomNavBackExitVariant: $BACK_EXIT_VARIANT")
    val backExitValueOf = backExit.methods.singleOrNull {
        it.name == "valueOf" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
    } ?: throw PatchException("Expected unique valueOf(String) in $BACK_EXIT_VARIANT")

    return DisableAutoRefreshTargets(homePagerAutoRefresh, backExitValueOf)
}

@Suppress("unused")
val disableAutoRefreshPatch = patch(
    name = "Disable auto-refresh and back-to-exit refresh",
    description = "Stops the Home feed refreshing by itself when you return to the app, and makes Back exit normally " +
        "instead of scrolling to the top and refreshing first. Off by default because " +
        "MorpheApp/morphe-patches has its own version.",
    default = false,
) {
    category("Feed")
    compatibleWith(AppCompatibility.Reddit)

    execute {
        val targets = resolveDisableAutoRefreshTargets(allClasses())
        mutable(targets.homePagerAutoRefresh).addInstructions(0, "return-void")
        mutable(targets.backExitValueOf).addInstructions(
            0,
            """
                sget-object v0, $BACK_EXIT_VARIANT->CONTROL:$BACK_EXIT_VARIANT
                return-object v0
            """.trimIndent(),
        )
    }
}
