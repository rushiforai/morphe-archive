package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val GUARD_CLASS = "Lapp/template/extension/xswipe/DrawerGuard;"
private const val DRAWER_STATE = "Lcom/x/ui/common/drawer/p;"

/** State of X's side drawer (X 12.53.0-prod.01): a(F) settles with a fling velocity. */
private object DrawerSettleFingerprint : Fingerprint(
    definingClass = DRAWER_STATE,
    name = "a",
    returnType = "V",
    parameters = listOf("F"),
)

/** b(F) applies a drag delta. Every swipe path (drag, nested scroll) ends here. */
private object DrawerDragFingerprint : Fingerprint(
    definingClass = DRAWER_STATE,
    name = "b",
    returnType = "V",
    parameters = listOf("F"),
)

/**
 * q(F, source, continuation) animates the drawer after a release and picks open or closed from the
 * velocity it is given. The gesture handlers call it with their own unfiltered velocity.
 */
private object DrawerFlingFingerprint : Fingerprint(
    definingClass = DRAWER_STATE,
    name = "q",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("F", "Lcom/x/ui/common/drawer/j;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

private object DrawerGuardAppFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/XApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val drawerSwipeGuardPatch = bytecodePatch(
    name = "Drawer swipe guard",
    description = "The side menu opens by swipe only when the swipe starts in the left 40% of the screen and is nearly horizontal, so diagonal scrolling no longer opens it. The profile picture still opens it.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        DrawerGuardAppFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $GUARD_CLASS->install(Landroid/app/Application;)V"
        )

        // k is the open progress, 0 when closed.
        listOf(DrawerSettleFingerprint, DrawerDragFingerprint, DrawerFlingFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    iget-object v0, p0, $DRAWER_STATE->k:Landroidx/compose/runtime/w1;
                    invoke-virtual {v0}, Landroidx/compose/runtime/w1;->j()F
                    move-result v0
                    invoke-static {v0, p1}, $GUARD_CLASS->filter(FF)F
                    move-result p1
                """
            )
        }
    }
}
