/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.lemonde.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

/*
 * Everything the Le Monde patches rely on in the app, in one place. Most of the app is
 * obfuscated, so the patches only use classes that keep their name in every build: the JSON
 * model classes (Moshi needs them) and the app's own parsing library. After an app update, check
 * these names first (see docs/lemonde.md).
 */

private const val MODEL = "Lcom/lemonde/androidapp/application/conf/domain/model"

/**
 * Model classes of the app's configuration (apps.lemonde.fr, refreshed every few minutes, with a
 * copy in the APK). Each has a constructor parameter for the JSON key "active".
 */
internal object Configuration {
    const val GOOGLE_ADS = "$MODEL/thirdparties/GoogleAdsConfiguration;"

    /** The "outbrain" key of third_parties (the class is named after Teads, Outbrain's owner). */
    const val OUTBRAIN = "$MODEL/thirdparties/TeadsConfiguration;"
    const val AMPLITUDE = "$MODEL/thirdparties/AmplitudeConfiguration;"
    const val APPSFLYER = "$MODEL/thirdparties/AppsFlyerConfiguration;"
    const val FIREBASE = "$MODEL/thirdparties/FirebaseConfiguration;"
    const val FORECAST = "$MODEL/thirdparties/ForecastConfiguration;"
    const val PIANO = "$MODEL/thirdparties/PianoConfiguration;"
    const val GENERIC_ANALYTICS = "$MODEL/thirdparties/GenericAnalyticsConfiguration;"
    const val CMP = "$MODEL/configuration/CmpConfiguration;"
}

/**
 * Parses the elements of the home page and the sections, whose JSON "type" picks the model class.
 * fromJson reads the element as a Map and returns null for a type the app does not know.
 */
internal const val POLYMORPHIC_ADAPTER = "Lfr/lemonde/foundation/parsing/PolymorphicWithTypeJsonAdapter;"

/**
 * An HTML template of the configuration's "templates" section ("content" and "hash"). The app
 * fills it in with an article's JSON to build the article page shown in a WebView.
 */
internal const val WEBVIEW_TEMPLATE = "Lfr/lemonde/foundation/webview/model/WebviewTemplate;"

/** JSON key of the flag that turns a configuration section on. */
private const val ACTIVE_KEY = "active"

/** A constructor of a JSON model class and the register of one of its parameters. */
internal class JsonParameter(val constructor: MutableMethod, val type: String, val register: String)

/**
 * The constructor parameter of [type] annotated with the JSON name [key] (Moshi's
 * `@Json(name = ...)`; the annotation class is obfuscated, its "name" element is not). The
 * parameter is found by that name, so a new parameter order does not matter.
 */
internal fun BytecodePatchContext.jsonParameter(type: String, key: String): JsonParameter {
    val (constructor, index) = mutableClassDefBy(type).methods
        .filter { it.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) }
        .firstNotNullOfOrNull { method ->
            val index = method.parameters.indexOfFirst { parameter ->
                parameter.annotations.any { annotation ->
                    annotation.elements.any {
                        it.name == "name" && (it.value as? StringEncodedValue)?.value == key
                    }
                }
            }
            if (index >= 0) method to index else null
        } ?: throw PatchException("$type: no constructor parameter for \"$key\"")

    val parameterTypes = constructor.parameterTypes.map { it.toString() }
    // p0 is `this`; long and double parameters take two registers.
    val register = 1 + parameterTypes.take(index).sumOf { if (it == "J" || it == "D") 2L else 1L }
    return JsonParameter(constructor, parameterTypes[index], "p$register")
}

/** Makes every configuration of [type] read as inactive, whatever the server sends. */
internal fun BytecodePatchContext.forceInactive(type: String) {
    val active = jsonParameter(type, ACTIVE_KEY)
    if (active.type != "Z") throw PatchException("$type: \"$ACTIVE_KEY\" is a ${active.type}, not a boolean")
    active.constructor.addInstruction(0, "const/4 ${active.register}, 0x0")
}
