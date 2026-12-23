package app.template.patches.weathermaster

import app.morphe.patcher.Fingerprint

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
 * DIAGNOSTICS: the call that shows the "Background update failed" notification, with the error
 * text and a context.
 */
internal object UpdateFailedNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/pranshulgg/weather_master_app/data/worker/notification/" +
        "BackgroundWeatherUpdateNotification;",
    name = "showErrorNotification",
)
