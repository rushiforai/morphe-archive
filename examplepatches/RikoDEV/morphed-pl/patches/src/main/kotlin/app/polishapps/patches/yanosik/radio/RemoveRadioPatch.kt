package app.polishapps.patches.yanosik.radio

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK
import app.polishapps.patches.shared.Constants.YANOSIK_26_10_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_8_1
import app.polishapps.patches.shared.Constants.YANOSIK_26_9_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.forceInstanceOf
import app.polishapps.patches.shared.methodFingerprint
import app.polishapps.patches.shared.prependReturn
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

/** The background service that owns the player, its `RadioSession` media session and audio focus. */
private sealed interface PlayerService

/** 26.10.0: `RadioService`, a subclass of [serviceBase] that sets everything up in `onCreate`. */
private data class LifecycleService(val serviceBase: String) : PlayerService

/** From 26.11.0: a coroutine service, started by its suspending `b(Continuation)`. */
private data class CoroutineService(val definingClass: String, val unit: String) : PlayerService

private const val RADIO_SERVICE = "Lpl/neptis/libraries/radio/domain/RadioService;"

private data class RadioTargets(
    /** Null where the service has not been checked against the APK, which leaves it running. */
    val playerService: PlayerService?,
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
    YANOSIK_26_8_1 to RadioTargets(
        playerService = null,
        featureSwitch = configurationSwitch,
        radioNavigationStateResult = true,
        navigationModels = navigationModels("Lfr1;"),
        radioNavigationState = "Lvpf;",
        radioButton = MethodTarget("Ley7;", "l", listOf("Lrse;", "Lecb;", "Lj03;", "I"), "V"),
    ),
    YANOSIK_26_9_0 to RadioTargets(
        playerService = null,
        featureSwitch = configurationSwitch,
        radioNavigationStateResult = true,
        navigationModels = navigationModels("Luy1;"),
        radioNavigationState = "Lhng;",
        radioButton = MethodTarget("Luvg;", "c", listOf("Lwof;", "Lu1c;", "Ly93;", "I"), "V"),
    ),
    YANOSIK_26_10_0 to RadioTargets(
        playerService = LifecycleService("La6;"),
        featureSwitch = configurationSwitch,
        radioNavigationStateResult = true,
        navigationModels = navigationModels("Lfz1;"),
        radioNavigationState = "Lztg;",
        radioButton = MethodTarget("Law;", "f", listOf("Lstf;", "Lo5c;", "Lpb3;", "I"), "V"),
    ),
    // 26.11.0 dropped the configuration class. The feature (`Lkd5;`) now counts as available only if one
    // of the fragment classes it lists exists, so it lists none.
    YANOSIK_26_11_0 to RadioTargets(
        playerService = CoroutineService("Lw0h;", unit = "Ljjm;"),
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
 * Four independent code paths are removed:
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
 *
 * 4. The player service (see [PlayerService]). It starts with the app even if the radio is never
 *    opened, and creates the player, the `RadioSession` media session and its media button receiver,
 *    so Android lists Yanosik as a music player that can take over the media controls. It now starts
 *    nothing. Radio commands posted by other code then have no subscriber. Not done for 26.8.1 and 26.9.0.
 */
@Suppress("unused")
val removeRadioPatch = bytecodePatch(
    name = "Remove Yanosik radio",
    description = "Removes the built-in Radio Yanosik from the main screen and the map button, and stops " +
        "its player, so the app no longer takes over the media controls (the player stays on 26.8.1 and 26.9.0).",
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

        // 4. Never create the player and its media session.
        when (val service = targets.playerService) {
            is LifecycleService -> listOf("onCreate", "onDestroy").forEach { lifecycle ->
                methodFingerprint(RADIO_SERVICE, lifecycle, returnType = "V").method.prependReturn(
                    """
                        invoke-super {p0}, ${service.serviceBase}->$lifecycle()V
                        return-void
                    """,
                )
            }

            is CoroutineService ->
                methodFingerprint(service.definingClass, "b", listOf("L"), "Ljava/lang/Object;").method.prependReturn(
                    """
                        sget-object v0, ${service.unit}->a:${service.unit}
                        return-object v0
                    """,
                )

            null -> Unit
        }
    }
}
