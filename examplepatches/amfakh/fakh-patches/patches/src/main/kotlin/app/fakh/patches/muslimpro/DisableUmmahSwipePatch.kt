/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro

import app.fakh.patches.muslimpro.shared.Constants.COMPATIBILITY_MUSLIMPRO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

/** The "Swipe up to Ummah" hint at the bottom of the Today feed (`PullUpIndicator`); Compose's trace string names it, the class around it is R8-renamed. */
private object PullUpIndicatorFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.bitsmedia.android.today.presentation.ui.today.PullUpIndicator (TodayScreen.kt:577)"),
)

/** The nested scroll connection of the Today feed that turns an overscroll at the bottom into the jump to the Ummah tab (R8-renamed class, found by its constructor). */
private object UmmahSwipeConnectionFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(
        "Landroidx/compose/foundation/lazy/LazyListState;",
        "F",
        "Landroidx/compose/runtime/MutableFloatState;",
        "F",
        "Lkotlin/jvm/functions/Function1;",
        "Landroidx/compose/runtime/MutableState;",
    ),
)

@Suppress("unused")
val disableUmmahSwipePatch = patch(
    name = "Disable Ummah swipe",
    description = "Removes the \"Swipe up to Ummah\" hint and stops the swipe from jumping to the Ummah tab.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MUSLIMPRO)
    category("Feature")

    execute {
        PullUpIndicatorFingerprint.method.addInstructions(0, "return-void")

        // With both callbacks returning "nothing consumed", the feed scrolls on its own and the pull progress stays at zero.
        val connection = mutableClassDefBy(UmmahSwipeConnectionFingerprint.method.definingClass)
        connection.methods.single { it.name == "onPreScroll-OzD1aCk" }.addInstructions(
            0,
            """
                const-wide/16 v0, 0x0
                return-wide v0
            """,
        )
        connection.methods.single { it.name == "onPreFling-QWom1Mo" }.addInstructions(
            0,
            """
                const-wide/16 v0, 0x0
                invoke-static { v0, v1 }, Landroidx/compose/ui/unit/Velocity;->box-impl(J)Landroidx/compose/ui/unit/Velocity;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
