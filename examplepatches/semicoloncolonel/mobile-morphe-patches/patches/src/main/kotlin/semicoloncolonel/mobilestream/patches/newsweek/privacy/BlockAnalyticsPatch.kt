package semicoloncolonel.mobilestream.patches.newsweek.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.newsweek.shared.BOLT
import semicoloncolonel.mobilestream.patches.newsweek.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// Newsweek 9.3 (Pugpig Bolt) sends every screen, article, and event, with
// your subscription details, through its AnalyticsDispatcher to Mixpanel and
// Firebase Analytics, and sends the events to OneSignal as well. The
// articles' own scripts report through the same dispatcher.
//
//   Mixpanel and Firebase: their providers drop every event, screen, and
//     user detail, and setEnabled always opts them out, so the SDKs stop
//     collecting too.
//   OneSignal: its event tracking is dropped. Push notifications, the
//     notification tags, and the in-app message triggers are left alone.
//   Shared layers: the SDKs' manifest kill switches and the host blocklist
//     on OkHttp and URL.openConnection().
//
// The dispatcher itself stays on: Viafoura's comment sign-in goes through it.
// The app's own Allow analytics setting is not changed.
//
// Not touched: sign-in, subscriptions, the article meter, comments, push
// notifications, and crash reporting (Crashlytics).
// ─────────────────────────────────────────────────────────────────────────────

private const val MIXPANEL = "${BOLT}modules/AnalyticsMixPanel;"
private const val FIREBASE = "${BOLT}modules/AnalyticsFirebase;"
private const val ONESIGNAL = "${BOLT}modules/AnalyticsOneSignal;"

private val DROPPED = setOf("sendEvent", "setScreen", "setUserInfo")

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block Newsweek analytics & tracking",
    description = "Stops Mixpanel, Firebase Analytics, and the OneSignal event tracking.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()

        // Mixpanel and Firebase: drop the calls that send data.
        val dropped = forEachMatchingMethod(
            { it.type == MIXPANEL || it.type == FIREBASE },
            { it.name in DROPPED && it.returnType == "V" && it.implementation != null },
        ) { it.returnEarly("return-void") }
        if (dropped != 6) throw PatchException("Newsweek analytics providers not found ($dropped of 6)")

        // setEnabled(z): always pass false, so Mixpanel opts out and Firebase
        // turns its collection off when the dispatcher adds them.
        val optOut = forEachMatchingMethod(
            { it.type == MIXPANEL || it.type == FIREBASE },
            { it.name == "setEnabled" && it.parameterTypes.map { p -> p.toString() } == listOf("Z") },
        ) { it.addInstructions(0, "const/4 p1, 0x0") }
        if (optOut != 2) throw PatchException("Newsweek analytics opt-out not found ($optOut of 2)")

        // OneSignal: drop the custom events (OneSignal.User.trackEvent).
        val events = forEachMatchingMethod(
            { it.type == ONESIGNAL },
            { it.name == "sendEvent" && it.returnType == "V" && it.implementation != null },
        ) { it.returnEarly("return-void") }
        if (events != 1) throw PatchException("Newsweek OneSignal events not found")
    }
}
