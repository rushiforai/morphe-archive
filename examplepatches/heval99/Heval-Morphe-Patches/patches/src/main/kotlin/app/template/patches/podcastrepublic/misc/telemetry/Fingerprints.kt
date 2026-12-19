package app.template.patches.podcastrepublic.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// The app's event logger (R8-renamed singleton). Its event sinks each build a Firebase Analytics
// bundle ("item_category") and a Facebook app-events bundle ("fb_content_type"); shapes and their
// own strings tell them apart. The same class also computes the days since first launch that feed
// the ad-free time window: those methods are never touched.

// event(name, category, item, params, flag): every plain event ("user_action" is the default type).
internal object PodcastRepublicEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/HashMap;", "Z"),
    strings = listOf("item_category", "user_action", "fb_content_type"),
)

// event(value, name, category, item): events with a numeric value.
internal object PodcastRepublicValueEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("item_category", "value", "fb_content_type"),
)

// screen(activity, name): setCurrentScreen plus a "screen" event; the screen name and start time it
// stores are only read by the event sinks and the screen-time event below.
internal object PodcastRepublicScreenFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroidx/fragment/app/FragmentActivity;", "Ljava/lang/String;"),
    strings = listOf("screen", "item_category", "fb_content_type"),
)

// screenLife(duration, name): the time spent on a screen.
internal object PodcastRepublicScreenLifeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("J", "Ljava/lang/String;"),
    strings = listOf("screen_life", "fb_content_type"),
)

// setUserProperty(name, value): the app's only FirebaseAnalytics.setUserProperty call.
internal object PodcastRepublicUserPropertyFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;", name = "setUserProperty"),
    ),
)
