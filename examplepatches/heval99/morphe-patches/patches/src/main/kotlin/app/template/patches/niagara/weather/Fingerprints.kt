package app.template.patches.niagara.weather

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Niagara's weather fetch: a case of an R8-merged coroutine class (invokeSuspend, renamed) that
 * builds the "weather2" request with the place's "lat" and "long" (String.valueOf of two float
 * fields of the location object) and "lang", sends it, then hands the body to the weather
 * repository's (String, long) store method (kotlinx WeatherResponse parse) and writes it to the
 * "weather2" cache file. Class and method names rotate; the request keys are stable strings.
 */
internal object WeatherFetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("weather2"), string("lat"), string("long"), string("lang")),
)

/**
 * The long press on the hourly weather strip: opens OpenWeather's launcher activity with an
 * explicit `new Intent(MAIN).setClassName("uk.co.openweather", "uk.co.openweather.MainActivity")
 * .addCategory(LAUNCHER)`.
 */
internal object OpenWeatherLaunchFingerprint : Fingerprint(
    filters = listOf(
        string("uk.co.openweather"),
        string("uk.co.openweather.MainActivity"),
        string("android.intent.action.MAIN"),
        methodCall(
            definingClass = "Landroid/content/Intent;",
            name = "setClassName",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "Landroid/content/Intent;",
        ),
        string("android.intent.category.LAUNCHER"),
    ),
)
