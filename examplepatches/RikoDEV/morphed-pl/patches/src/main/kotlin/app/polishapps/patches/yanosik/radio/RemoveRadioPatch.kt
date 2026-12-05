package app.polishapps.patches.yanosik.radio

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK
import app.polishapps.patches.shared.Constants.YANOSIK_26_10_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_9_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.forceInstanceOf
import app.polishapps.patches.shared.replaceBody
import app.polishapps.patches.shared.targetsFor

/** A method of the dashboard radio feature and the body that makes the feature unavailable. */
private data class FeatureSwitch(val method: MethodTarget, val disabledBody: String)

/** `DashboardRadioConfiguration.a()`, the feature's availability flag up to 26.10.0. */
private val configurationSwitch = FeatureSwitch(
    MethodTarget("Lpl/neptis/libraries/actions/dashboardpack/DashboardRadioConfiguration;", "a", returnType = "Z"),
    """
        const/4 p0, 0x0
        return p0
    """,
)

private data class RadioTargets(
    val featureSwitch: FeatureSwitch,
    /** The result forced onto the navigation state check. */
    val radioNavigationStateResult: Boolean,
    /** Coroutine that builds the map navigation models, including the "Radio" one. */
    val navigationModels: MethodTarget,
    /** Navigation state subclass the "Radio" model is gated on. */
    val radioNavigationState: String,
    /** Map "Radio" button composable. */
    val radioButton: MethodTarget,
)

private fun navigationModels(definingClass: String) =
    MethodTarget(definingClass, "invokeSuspend", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")

private val targetsByVersion = mapOf(
    YANOSIK_26_9_0 to RadioTargets(
        featureSwitch = configurationSwitch,
        radioNavigationStateResult = true,
        navigationModels = navigationModels("Luy1;"),
        radioNavigationState = "Lhng;",
        radioButton = MethodTarget("Luvg;", "c", listOf("Lwof;", "Lu1c;", "Ly93;", "I"), "V"),
    ),
    YANOSIK_26_10_0 to RadioTargets(
        featureSwitch = configurationSwitch,
        radioNavigationStateResult = true,
        navigationModels = navigationModels("Lfz1;"),
        radioNavigationState = "Lztg;",
        radioButton = MethodTarget("Law;", "f", listOf("Lstf;", "Lo5c;", "Lpb3;", "I"), "V"),
    ),
    // 26.11.0 dropped the configuration class. The feature (`Lkd5;`) now counts as available only if one
    // of the fragment classes it lists exists, so it lists none.
    YANOSIK_26_11_0 to RadioTargets(
        featureSwitch = FeatureSwitch(
            MethodTarget("Lkd5;", "a", returnType = "Ljava/util/List;"),
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p0
                return-object p0
            """,
        ),
        radioNavigationStateResult = false,
        navigationModels = navigationModels("Lm54;"),
        radioNavigationState = "Ldxh;",
        radioButton = MethodTarget("Ln52;", "o", listOf("Lfrg;", "Lwvc;", "Lop3;", "I"), "V"),
    ),
)

/**
 * Removes the built-in "Radio Yanosik" from the main screen and the map.
 *
 * Three independent code paths are removed:
 *
 * 1. The dashboard pack feature. Every entry point resolves it through the feature registry, which
 *    skips unavailable features, so making it unavailable (see [FeatureSwitch]) removes the
 *    dashboard/drawer tile and the dashboard radio entry point.
 *
 * 2. The map navigation button model. The navigation models coroutine (`uy1` in 26.9.0) gates the
 *    "Radio" navigation model on an `instance-of` of the navigation state (`Lhng` in 26.9.0). Up to
 *    26.10.0 the check is forced to true; in 26.11.0 it is forced to false, so no model is built.
 *
 * 3. The map RADIO button composable (`uvg.c` in 26.9.0). It draws a `Surface` button labelled with the
 *    "Radio" string and is the observed on-screen button above the settings cog. Replacing its body
 *    with `return-void` renders nothing, which is what actually hides the button.
 */
@Suppress("unused")
val removeRadioPatch = bytecodePatch(
    name = "Remove Yanosik radio",
    description = "Removes the built-in Radio Yanosik from the main screen and the map button.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANOSIK)

    execute {
        val targets = targetsFor(targetsByVersion)

        // 1. Disable the dashboard pack radio feature.
        targets.featureSwitch.method.fingerprint().method.replaceBody(targets.featureSwitch.disabledBody)

        // 2. Fix the navigation state check that decides whether the "Radio" map model is built.
        targets.navigationModels.fingerprint().method
            .forceInstanceOf(targets.radioNavigationState, targets.radioNavigationStateResult)

        // 3. Render nothing for the map "Radio" button composable.
        targets.radioButton.fingerprint().method.replaceBody("return-void")
    }
}
