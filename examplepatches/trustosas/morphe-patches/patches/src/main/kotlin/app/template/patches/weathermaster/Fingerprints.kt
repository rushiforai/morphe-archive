package app.template.patches.weathermaster

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * WeatherMaster's single sink for fresh weather: the widget updater is called with the default
 * location's weather after every refresh, both by the background worker and by the app
 * (ExternalManager.refreshWidgets). Parameters are (Context, Weather, WeatherUnits, Continuation).
 */
internal object WidgetUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/pranshulgg/weather_master_app/data/worker/WeatherWorker\$Companion;",
    name = "updateAllWidgets",
    parameters = listOf("Landroid/content/Context;", "L", "L", "Lkotlin/coroutines/Continuation;"),
)

/**
 * Used by the debug log patch: the call that shows the "Background update failed" notification, with the error
 * text and a context.
 */
internal object UpdateFailedNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/pranshulgg/weather_master_app/data/worker/notification/" +
        "BackgroundWeatherUpdateNotification;",
    name = "showErrorNotification",
)

/**
 * Where WeatherMaster creates its notification channels. Found by the channel id of the
 * "background update failed" channel together with a NotificationChannel constructor call,
 * which excludes the method that posts the notification (it uses the same id).
 */
internal object NotificationChannelsFingerprint : Fingerprint(
    strings = listOf("@pranshulgg_weather_master_updates_error_notification"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/NotificationChannel;", name = "<init>"),
    ),
)
