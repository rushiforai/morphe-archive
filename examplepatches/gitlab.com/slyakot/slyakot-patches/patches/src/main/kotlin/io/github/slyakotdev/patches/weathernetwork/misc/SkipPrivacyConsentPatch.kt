package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK
import io.github.slyakotdev.patches.weathernetwork.shared.WEATHER_EXTENSION
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.methodIn
import io.github.slyakotdev.patches.weathernetwork.shared.prepend
import io.github.slyakotdev.patches.weathernetwork.shared.returnBoolean

private const val DIDOMI = "Lio/didomi/sdk/Didomi;"

@Suppress("unused")
val skipPrivacyConsentPatch = patch(
    name = "Skip privacy consent prompt",
    description = "Skips the Didomi privacy consent notice and, when no choice is stored yet, records " +
        "\"disagree to all\" for optional purposes so no tracking vendors are enabled. Existing choices " +
        "(including changes made in the app's privacy settings) are kept.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(pairIpStripPatch)

    execute {
        // Safety net: never attach Didomi's notice/preferences UI, and decline first.
        declareAndSkipDidomiSetup()
        // Report that no consent collection is required, so app logic treats the prompt as resolved.
        methodIn(DIDOMI, "shouldUserStatusBeCollected", emptyList(), "Z").returnBoolean(false)
        methodIn(DIDOMI, "shouldConsentBeCollected", emptyList(), "Z").returnBoolean(false)

        if (isWeatherNetwork8()) {
            // The React Native module schedules Didomi.setupUI on the UI thread and resolves
            // its Promise when the notice is dismissed. Resolve immediately instead.
            methodIn(
                "Lio/didomi/reactnative/DidomiModule;",
                "setupUI",
                listOf("Lcom/facebook/react/bridge/Promise;"),
                "V",
            ).prepend(
                """
                    invoke-static {}, ${WEATHER_EXTENSION}PatchUi;->declineConsent()V
                    invoke-static {p1}, ${WEATHER_EXTENSION}PatchUi;->resolveZero(Ljava/lang/Object;)V
                    return-void
                """.trimIndent(),
            )
        } else {
            // 7.18 calls jt.h.N once Didomi is ready. With collecting enabled it attaches a
            // hideNotice listener and waits for the user to dismiss the notice; call the
            // completion callback directly after declining instead.
            methodIn(
                "Ljt/h;",
                "N",
                listOf("Landroidx/fragment/app/FragmentActivity;", "Ln90/a;"),
                "V",
            ).prepend(
                """
                    invoke-static {}, ${WEATHER_EXTENSION}PatchUi;->declineConsent()V
                    invoke-interface {p2}, Ln90/a;->invoke()Ljava/lang/Object;
                    return-void
                """.trimIndent(),
            )
        }
    }
}

private fun declareAndSkipDidomiSetup() {
    val fragmentActivity = if (isWeatherNetwork8()) {
        "Landroidx/fragment/app/v;"
    } else {
        "Landroidx/fragment/app/FragmentActivity;"
    }
    methodIn(DIDOMI, "setupUI", listOf(fragmentActivity), "V").prepend(
        """
            invoke-static {}, ${WEATHER_EXTENSION}PatchUi;->declineConsent()V
            return-void
        """.trimIndent(),
    )
}
