package app.dimen.patches.shinoneku.misc

import app.dimen.patches.shinoneku.shared.Constants.COMPATIBILITY_SHINONEKU
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

private const val DEFAULT_APP_NAME = "シノネク+"
private const val DEFAULT_APP_NAME_RESOURCE = "app_name"
private const val DEFAULT_STRINGS_PATH = "res/values/strings.xml"

private val logger = Logger.getLogger("ChangeAppNamePatch")

/**
 * Changes the app's launcher and system settings name in `strings.xml`.
 *
 * Updates the `@string/...` resource(s) referenced by `AndroidManifest.xml` (such as
 * `app_name_launcher`, plus `app_name`) in `res/values/strings.xml`, and removes localized
 * overrides from other `values-*` string files so the configured name is displayed regardless of
 * the device language.
 */
@Suppress("unused")
val changeAppNamePatch = patch(
    name = "Change app name",
    description = "Changes the app name shown on the home screen and in system settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SHINONEKU)

    val appName by stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        title = "App name",
        description = "Custom name displayed for the app on the home screen and in Android settings.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        val newAppName = appName?.trim().orEmpty()
        if (newAppName.isEmpty()) {
            throw PatchException("App name must not be blank.")
        }

        val resourceNames = appNameResourceNames()
        val escapedAppName = escapeAndroidStringResource(newAppName)

        // Remove localized overrides so the custom name is used regardless of device language.
        listDecodableFiles("res/values*/strings.xml").forEach { path ->
            if (path != DEFAULT_STRINGS_PATH) {
                resourceXml(path).use { strings ->
                    resourceNames.forEach { name ->
                        strings.resourceOrNull(name)?.remove()
                    }
                }
            }
        }

        resourceXml(DEFAULT_STRINGS_PATH).use { strings ->
            resourceNames.forEach { name ->
                val element = strings.resourceOrNull(name)
                    ?: strings.root.appendChild("string") { setAttribute("name", name) }
                element.text = escapedAppName
            }
        }

        logger.info("Set app name to \"$newAppName\" (${resourceNames.joinToString()})")
    }
}

/**
 * Collects `@string/...` resource names used for the application and launcher activity labels,
 * always including `app_name`.
 */
private fun appNameResourceNames(): List<String> {
    val names = mutableListOf(DEFAULT_APP_NAME_RESOURCE)

    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.elements("application").firstOrNull()
            ?.attribute("android:label")
            ?.let(::stringResourceNameOrNull)
            ?.let(names::add)

        listOf("activity", "activity-alias").forEach { tag ->
            manifest.elements(tag).forEach { element ->
                val isLauncher = element.elements("category").any {
                    it.attribute("android:name") == "android.intent.category.LAUNCHER"
                }
                if (!isLauncher) return@forEach

                element.attribute("android:label")
                    ?.let(::stringResourceNameOrNull)
                    ?.let(names::add)
            }
        }
    }

    return names.distinct()
}

private fun stringResourceNameOrNull(reference: String): String? =
    if (reference.startsWith("@string/")) reference.removePrefix("@string/") else null

/**
 * Escapes characters with special meaning in Android string resources so `IncrementalResourceEncoder`
 * / `XmlSanitizer.unEscapeUnQuote` preserves the user-entered text verbatim.
 */
internal fun escapeAndroidStringResource(text: String): String {
    val sb = StringBuilder(text.length + 8)
    for (i in text.indices) {
        val ch = text[i]
        if (i == 0 && (ch == '@' || ch == '?')) {
            sb.append('\\').append(ch)
            continue
        }
        when (ch) {
            '\\' -> sb.append("\\\\")
            '\'' -> sb.append("\\'")
            '"' -> sb.append("\\\"")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}
