package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GUARD_CLASS = "Lapp/template/extension/xswipe/DrawerGuard;"

/**
 * The obfuscated names of X's side drawer moved between 12.53.0-prod.01 and 12.54.3-prod.01.
 * The drawer state class kept its field layout (a..s, k = open progress) and its method bodies
 * instruction for instruction, under new names:
 *
 *   12.53: state drawer/p, settle a(F), drag b(F), fling q(F, drawer/j, ContinuationImpl),
 *          progress field k:androidx/compose/runtime/w1 (MutableFloatState)
 *   12.54: state drawer/s, settle d(F), drag b(F), fling r(F, drawer/k, ContinuationImpl),
 *          progress field k:androidx/compose/runtime/x1 (w1 is MutableDoubleState there)
 *
 * drawer/j (12.53) and drawer/k (12.54) are the same enum (Drag/Pager/Programmatic).
 * 12.54 also has a drawer/p class, but it is only the anchored-draggable wrapper whose a(F)
 * delegates to drawer/s.b(F), so the settle fingerprint alone must never pick the variant:
 * the drag, fling and home-tabs fingerprints decide, all-or-nothing per version.
 */
// Internal, not private: SmoothScrollPatch reuses the homeTabs fingerprint to register
// the home PagerState for its own gate, without depending on this patch being selected.
internal class DrawerVariant(
    val stateClass: String,
    val floatStateClass: String,
    val settle: Fingerprint,
    val drag: Fingerprint,
    val fling: Fingerprint,
    val homeTabs: Fingerprint,
) {
    val present: Boolean
        get() = drag.methodOrNull != null && fling.methodOrNull != null &&
            homeTabs.methodOrNull != null && settle.methodOrNull != null
}

private const val PAGER = "Landroidx/compose/foundation/pager"
private const val PAGER_STATE = "$PAGER/j0;"

internal val drawerVariant1253 = DrawerVariant(
    stateClass = "Lcom/x/ui/common/drawer/p;",
    floatStateClass = "Landroidx/compose/runtime/w1;",
    // a(F) settles with a fling velocity.
    settle = Fingerprint(
        definingClass = "Lcom/x/ui/common/drawer/p;",
        name = "a",
        returnType = "V",
        parameters = listOf("F"),
    ),
    // b(F) applies a drag delta. Every swipe path (drag, nested scroll) ends here.
    drag = Fingerprint(
        definingClass = "Lcom/x/ui/common/drawer/p;",
        name = "b",
        returnType = "V",
        parameters = listOf("F"),
    ),
    // q(F, source, continuation) animates the drawer after a release and picks open or closed
    // from the velocity it is given. The gesture handlers call it with their own unfiltered velocity.
    fling = Fingerprint(
        definingClass = "Lcom/x/ui/common/drawer/p;",
        name = "q",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("F", "Lcom/x/ui/common/drawer/j;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    ),
    // Draws the home timeline tabs and their pager; the second parameter is its PagerState.
    homeTabs = Fingerprint(
        definingClass = "Lcom/x/home/tabbed/a;",
        name = "p",
        returnType = "V",
        parameters = listOf(
            "Lcom/arkivanov/decompose/router/pages/a;", PAGER_STATE,
            "Lkotlin/jvm/functions/Function1;", "Lkotlin/jvm/functions/Function1;",
            "Z", "Z", "Z", "Z", "Z", "Lcom/x/ui/common/tabs/d0;", "Lkotlin/jvm/functions/Function0;",
            "Landroidx/compose/ui/Modifier;", "Landroidx/compose/runtime/Composer;", "I", "I",
        ),
    ),
)

internal val drawerVariant1254 = DrawerVariant(
    stateClass = "Lcom/x/ui/common/drawer/s;",
    floatStateClass = "Landroidx/compose/runtime/x1;",
    // d(F) is 12.53's a(F): same body, settles with a fling velocity.
    settle = Fingerprint(
        definingClass = "Lcom/x/ui/common/drawer/s;",
        name = "d",
        returnType = "V",
        parameters = listOf("F"),
    ),
    // b(F) applies a drag delta, same name and body as 12.53.
    drag = Fingerprint(
        definingClass = "Lcom/x/ui/common/drawer/s;",
        name = "b",
        returnType = "V",
        parameters = listOf("F"),
    ),
    // r(F, source, continuation) is 12.53's q(F, drawer/j, continuation).
    fling = Fingerprint(
        definingClass = "Lcom/x/ui/common/drawer/s;",
        name = "r",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("F", "Lcom/x/ui/common/drawer/k;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    ),
    // The home tabs composable moved into a merged holder class; only the tabs type renamed
    // (tabs/d0 -> tabs/b0), the parameter shape and the PagerState position are unchanged.
    homeTabs = Fingerprint(
        definingClass = "Lcom/x/subscriptions/l;",
        name = "w",
        returnType = "V",
        parameters = listOf(
            "Lcom/arkivanov/decompose/router/pages/a;", PAGER_STATE,
            "Lkotlin/jvm/functions/Function1;", "Lkotlin/jvm/functions/Function1;",
            "Z", "Z", "Z", "Z", "Z", "Lcom/x/ui/common/tabs/b0;", "Lkotlin/jvm/functions/Function0;",
            "Landroidx/compose/ui/Modifier;", "Landroidx/compose/runtime/Composer;", "I", "I",
        ),
    ),
)

/** Every pager drag and fling delta goes through this lambda (v13 = PagerState, v14 = delta). */
private object PagerScrollFingerprint : Fingerprint(
    definingClass = "$PAGER/f0;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

private const val UNDERLAY_SWITCH = "x_android_navigation_drawer_underlay_enabled"

/** The lambda that decides which of X's two side drawers to build. */
private object DrawerUnderlaySwitchFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        val references = method.implementation?.instructions
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference }.orEmpty()
        references.any { (it as? StringReference)?.string == UNDERLAY_SWITCH } &&
            references.any { (it as? MethodReference)?.name == "peekBoolean" }
    },
)

private object DrawerGuardAppFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/XApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val drawerSwipeGuardPatch = bytecodePatch(
    name = "Modern side menu",
    description = "Turns on X's newer side menu, where the page slides aside to reveal it. Diagonal swipes no longer open it: only a nearly horizontal swipe or the profile picture does. The same rule applies to swiping between the home timelines.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        val variant = when {
            drawerVariant1253.present -> drawerVariant1253
            drawerVariant1254.present -> drawerVariant1254
            else -> error("Modern side menu: drawer state not found in this X version")
        }

        DrawerGuardAppFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $GUARD_CLASS->install(Landroid/app/Application;)V"
        )

        // Always build the newer drawer: the swipe guard below only covers that one.
        DrawerUnderlaySwitchFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val name = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == UNDERLAY_SWITCH
            }
            // const-string, invoke peekBoolean, move-result
            val result = name + 2
            val register = (instructions[result] as OneRegisterInstruction).registerA
            addInstructions(result + 1, "const/16 v$register, 0x1")
        }

        variant.homeTabs.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $GUARD_CLASS->watchPager(Ljava/lang/Object;)V"
        )

        PagerScrollFingerprint.method.apply {
            val index = implementation!!.instructions.toList().indexOfFirst {
                val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Ljava/lang/Float;" && reference.name == "floatValue"
            }
            // Returning the delta as consumed leaves nothing over for an overscroll stretch.
            addInstructionsWithLabels(
                index,
                """
                    iget-object v0, v13, $PAGER_STATE->e:$PAGER/c0;
                    iget-object v0, v0, $PAGER/c0;->d:Ljava/lang/Object;
                    check-cast v0, ${variant.floatStateClass}
                    invoke-virtual {v0}, ${variant.floatStateClass}->j()F
                    move-result v0
                    invoke-static {v13, v0}, $GUARD_CLASS->blocksPager(Ljava/lang/Object;F)Z
                    move-result v0
                    if-eqz v0, :scroll
                    return-object v14
                """,
                ExternalLabel("scroll", getInstruction(index))
            )
        }

        // k is the open progress, 0 when closed.
        listOf(variant.settle, variant.drag, variant.fling).forEach {
            it.method.addInstructions(
                0,
                """
                    iget-object v0, p0, ${variant.stateClass}->k:${variant.floatStateClass}
                    invoke-virtual {v0}, ${variant.floatStateClass}->j()F
                    move-result v0
                    invoke-static {v0, p1}, $GUARD_CLASS->filter(FF)F
                    move-result p1
                """
            )
        }
    }
}
