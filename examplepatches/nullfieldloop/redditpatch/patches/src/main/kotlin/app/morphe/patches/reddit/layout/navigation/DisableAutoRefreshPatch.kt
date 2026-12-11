/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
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
    val homePagerAutoRefresh = presenter.methods.singleOrNull {
        it.name == "i" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
    } ?: throw PatchException("Expected unique i(Z)V in $HOME_PAGER_PRESENTER")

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
    compatibleWith(AppCompatibility.Reddit)

    execute {
        val presenter = mutableClassDefBy(HOME_PAGER_PRESENTER)
        val refreshMethod = presenter.methods.firstOrNull {
            it.name == "i" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
        } ?: throw PatchException("Could not find i(Z)V in $HOME_PAGER_PRESENTER")
        refreshMethod.addInstructions(0, "return-void")

        val backExit = mutableClassDefBy(BACK_EXIT_VARIANT)
        val backExitMethod = backExit.methods.firstOrNull {
            it.name == "valueOf" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        } ?: throw PatchException("Could not find valueOf(String) in $BACK_EXIT_VARIANT")
        backExitMethod.addInstructions(
            0,
            """
                sget-object v0, $BACK_EXIT_VARIANT->CONTROL:$BACK_EXIT_VARIANT
                return-object v0
            """.trimIndent(),
        )
    }
}
