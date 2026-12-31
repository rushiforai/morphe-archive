package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

private const val SMOOTH_CLASS = "Lapp/template/extension/xswipe/SmoothScroll;"
private const val SPEED_CLASS = "Lapp/template/extension/xswipe/PagerSpeed;"

private object SmoothScrollAppFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/XApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

// LazyListState's primary constructor. The class moved between versions
// (12.53: lazy/o0 with lazy/a0, 12.54.3: lazy/q0 with lazy/b0) but its field
// letters are identical, so the extension reads every registered state
// reflectively. The no-arg constructor delegates here, so this covers all.
private val lazyListStateCtor1253 = Fingerprint(
    definingClass = "Landroidx/compose/foundation/lazy/o0;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroidx/compose/foundation/lazy/a0;", "I", "I"),
)

private val lazyListStateCtor1254 = Fingerprint(
    definingClass = "Landroidx/compose/foundation/lazy/q0;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroidx/compose/foundation/lazy/b0;", "I", "I"),
)

/**
 * Compose's SnapFlingBehavior constructor: (snapLayoutInfoProvider, decayAnimationSpec,
 * snapAnimationSpec). A short home-tab swipe settles through this snap spec, which
 * PagerDefaults.flingBehavior defaults to a spring with stiffness 400.
 * Identical class/method names in X 12.53.0-prod.01 and 12.54.3-prod.01 (verified in dex).
 */
private object SnapFlingBehaviorFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/gestures/snapping/j;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/foundation/gestures/snapping/n;",
        "Landroidx/compose/animation/core/z;",
        "Landroidx/compose/animation/core/o;",
    ),
)

/**
 * PagerState.animateScrollToPage(page, animationSpec, continuation): the tab-tap
 * transition, default spring stiffness 1500. Same signature in both X versions.
 */
private object AnimateScrollToPageFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/pager/j0;",
    name = "f",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "I",
        "Landroidx/compose/animation/core/t1;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

/**
 * SnapFlingBehavior.performFling(scope, velocity, onScroll, continuation): last-chance
 * retroactive apply if the home gate only registered after construction.
 */
// Name moved between versions (verified by dexdump): 12.54.3 = b, 12.53 = c,
// same signature. Pick whichever resolves.
private fun snapPerformFling(name: String) = Fingerprint(
    definingClass = "Landroidx/compose/foundation/gestures/snapping/j;",
    name = name,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroidx/compose/foundation/gestures/k4;",
        "F",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
)

/**
 * Adopted from the diag scroll investigation (2026-12-30/31), without its logging:
 * a whole timeline drag was intermittently eaten when the finger went down while the
 * list / tab transition was still settling from the previous fling. Two halves:
 *  - SmoothScroll freezes any large visible list still settling, pre-dispatch on
 *    ACTION_DOWN, so the drag that follows starts from a stopped list.
 *  - PagerSpeed multiplies the home pager's snap/animate spring stiffness by 2
 *    (spring settling time scales with 1/sqrt(stiffness)), so the For You /
 *    Following transition settles about 30% faster. 4x felt abrupt on device. Gated to the home pager
 *    via the home tabs composable hook below; the hard-fling spline decay path is
 *    untouched.
 * Self-contained: it installs its own window callback and home-pager registry, so it
 * keeps working if "Modern side menu" is deselected.
 */
@Suppress("unused")
val smoothScrollingPatch = bytecodePatch(
    name = "Smooth scrolling",
    description = "Stops timeline scrolls from being swallowed while the list is still settling from the previous fling, and makes For You / Following tab transitions settle faster.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        SmoothScrollAppFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $SMOOTH_CLASS->install(Landroid/app/Application;)V"
        )

        val ctor = when {
            lazyListStateCtor1253.methodOrNull != null -> lazyListStateCtor1253
            lazyListStateCtor1254.methodOrNull != null -> lazyListStateCtor1254
            else -> error("Smooth scrolling: LazyListState constructor not found in this X version")
        }
        ctor.method.apply {
            // Register just before the final return-void: p0 is fully constructed by then.
            val index = implementation!!.instructions.toList()
                .indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                index,
                "invoke-static/range {p0 .. p0}, $SMOOTH_CLASS->registerList(Ljava/lang/Object;)V"
            )
        }

        // Home tabs composable, second parameter is its PagerState: register it for
        // PagerSpeed's gate. Same fingerprint "Modern side menu" uses for
        // DrawerGuard.watchPager; both hooks can coexist on the same method.
        val variant = when {
            drawerVariant1253.present -> drawerVariant1253
            drawerVariant1254.present -> drawerVariant1254
            else -> error("Smooth scrolling: home tabs not found in this X version")
        }
        variant.homeTabs.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $SMOOTH_CLASS->registerHomePager(Ljava/lang/Object;)V"
        )

        // p1 = snap layout info provider, p3 = snap animation spec.
        // Only params are touched, so inserting before the super constructor call is safe.
        // The check-cast is load-bearing: snapSpec returns Object, and the constructor
        // stores p3 into a field typed animation/core/o. Without restoring p3's declared
        // type, ART verification rejects the whole snapping/j class (Object is not
        // assignable to o), same failure as pager/j0 below.
        // registerSnap must NOT run in this block: p0 is still Uninitialized This
        // before the super call, and passing it to a static method makes ART reject
        // the class (VerifyError at 0x6, seen on device 2026-12-31). It runs before
        // the final return-void instead, reading the provider back from field a:
        // the constructor body reuses p1 (sget-object at offset 9 in both X
        // versions), so the provider argument itself is gone by then, but field a
        // was stored from it at offset 3 and is intact.
        SnapFlingBehaviorFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p1, p3}, $SPEED_CLASS->snapSpec(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p3
                    check-cast p3, Landroidx/compose/animation/core/o;
                """
            )
            val index = implementation!!.instructions.toList()
                .indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                index,
                "invoke-static/range {p0 .. p0}, $SPEED_CLASS->registerSnap(Ljava/lang/Object;)V"
            )
        }

        // Fling entry retry, void call, no move-result.
        (snapPerformFling("b").methodOrNull ?: snapPerformFling("c").methodOrNull
            ?: error("Smooth scrolling: snap performFling not found"))
            .addInstructions(
            0,
            "invoke-static {p0}, $SPEED_CLASS->beforeFling(Ljava/lang/Object;)V"
        )

        // p0 = PagerState, p2 = animation spec.
        // Same check-cast requirement: animateSpec returns Object, and this suspend
        // function later stores p2 into the continuation field typed animation/core/t1
        // (iput-object v14, g0.u). Without the cast, verification rejects pager/j0 as
        // an erroneous class and its subclass pager/c crashes on load (seen on device
        // 2026-12-30). The cast cannot fail at runtime: animateSpec returns either the
        // original t1 or a fresh t1 copy.
        AnimateScrollToPageFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p2}, $SPEED_CLASS->animateSpec(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, Landroidx/compose/animation/core/t1;
            """
        )
    }
}
