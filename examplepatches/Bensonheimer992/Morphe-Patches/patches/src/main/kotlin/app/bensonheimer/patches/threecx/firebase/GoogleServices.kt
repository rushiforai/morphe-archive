package app.bensonheimer.patches.threecx.firebase

import app.morphe.patcher.patch.PatchException

/**
 * The string resources the google-services Gradle plugin makes of a google-services.json for [packageName],
 * named and read as the plugin does (GoogleServicesTask in google/play-services-plugins). Values the file
 * does not have are empty, so nothing of the project the app was built with is left.
 *
 * @throws PatchException If the file is not JSON, lacks what the plugin requires or has no client for [packageName].
 */
fun googleServicesResources(json: String, packageName: String): Map<String, String> {
    val root = Json(json).read() as? Map<*, *> ?: fail("is not a JSON object")
    val project = root.child("project_info") ?: fail("has no project_info")
    val projectNumber = project.text("project_number") ?: fail("has no project_info/project_number")
    if (!projectNumber.all(Char::isDigit)) fail("has the project number $projectNumber, which is not a number")
    val projectId = project.text("project_id") ?: fail("has no project_info/project_id")

    val clients = root.items("client").filterIsInstance<Map<*, *>>()
    val packages = clients.map { it.child("client_info").child("android_client_info").text("package_name") }
    val client = clients.getOrNull(packages.indexOf(packageName))
        ?: fail("has no client for the package $packageName, only for ${packages.filterNotNull().ifEmpty { listOf("none") }}")

    val appId = client.child("client_info").text("mobilesdk_app_id") ?: fail("has no mobilesdk_app_id for $packageName")
    // An app ID contains the number of its project, which catches a client copied from the file of another project.
    if (!Regex("1:$projectNumber:android:[0-9a-f]+").matches(appId)) {
        fail("has the app ID $appId, which does not belong to the project number $projectNumber")
    }
    val apiKey = client.items("api_key").firstNotNullOfOrNull { (it as? Map<*, *>).text("current_key") }
        ?: fail("has no api_key/current_key for $packageName")
    val webClientId = client.items("oauth_client")
        .filterIsInstance<Map<*, *>>()
        .firstOrNull { it.text("client_type") == "3" }
        .text("client_id")

    return mapOf(
        "google_app_id" to appId,
        "gcm_defaultSenderId" to projectNumber,
        "google_api_key" to apiKey,
        "google_crash_reporting_api_key" to apiKey,
        "project_id" to projectId,
        "google_storage_bucket" to project.text("storage_bucket").orEmpty(),
        "firebase_database_url" to project.text("firebase_url").orEmpty(),
        "default_web_client_id" to webClientId.orEmpty(),
    )
}

private fun fail(problem: String): Nothing = throw PatchException("The google-services.json $problem")

private fun Map<*, *>?.child(key: String) = this?.get(key) as? Map<*, *>
private fun Map<*, *>?.items(key: String) = (this?.get(key) as? List<*>).orEmpty()
private fun Map<*, *>?.text(key: String) = (this?.get(key) as? String)?.takeIf { it.isNotEmpty() }

/**
 * Reads JSON into maps, lists, strings and null. Numbers and booleans stay text, as the plugin reads every
 * value as a string. Patches run on Android and the desktop, which share no JSON library.
 */
private class Json(private val text: String) {
    private var pos = 0

    fun read(): Any? = value().also { if (skipSpace() < text.length) error("Unexpected '${text[pos]}'") }

    private fun value(): Any? = when (text.getOrNull(skipSpace())) {
        '{' -> {
            val map = LinkedHashMap<String, Any?>()
            pos++
            if (!next('}')) {
                do {
                    if (text.getOrNull(skipSpace()) != '"') error("Expected a name")
                    val name = string()
                    if (!next(':')) error("Expected ':'")
                    map[name] = value()
                } while (next(','))
                if (!next('}')) error("Expected ',' or '}'")
            }
            map
        }
        '[' -> {
            val list = ArrayList<Any?>()
            pos++
            if (!next(']')) {
                do list += value() while (next(','))
                if (!next(']')) error("Expected ',' or ']'")
            }
            list
        }
        '"' -> string()
        null -> error("Unexpected end")
        else -> {
            var end = pos
            while (text.getOrNull(end)?.let { it.isLetterOrDigit() || it in "+-." } == true) end++
            val word = text.substring(pos, end)
            if (word != "null" && word != "true" && word != "false" && !NUMBER.matches(word)) {
                error("Unexpected '${word.ifEmpty { text[pos].toString() }}'")
            }
            pos = end
            word.takeIf { it != "null" }
        }
    }

    private fun string(): String {
        val result = StringBuilder()
        pos++
        while (true) {
            val char = text.getOrNull(pos++) ?: error("Unterminated string")
            when {
                char == '"' -> return result.toString()
                char < ' ' -> error("Control character in a string")
                char != '\\' -> result.append(char)
                text.getOrNull(pos) == 'u' -> {
                    val code = text.substring(pos + 1, minOf(pos + 5, text.length))
                        .takeIf { it.length == 4 && it.all { c -> c in '0'..'9' || c.lowercaseChar() in 'a'..'f' } }
                    result.append(code?.toInt(16)?.toChar() ?: error("Bad \\u escape"))
                    pos += 5
                }
                else -> result.append(ESCAPES[text.getOrNull(pos++)] ?: error("Bad escape"))
            }
        }
    }

    private fun next(char: Char) = (text.getOrNull(skipSpace()) == char).also { if (it) pos++ }

    private fun skipSpace(): Int {
        while (text.getOrNull(pos).let { it == ' ' || it == '\n' || it == '\r' || it == '\t' }) pos++
        return pos
    }

    private fun error(problem: String): Nothing = fail("is not valid JSON: $problem at character ${pos + 1}")

    private companion object {
        val NUMBER = Regex("-?(0|[1-9]\\d*)(\\.\\d+)?([eE][+-]?\\d+)?")
        val ESCAPES = mapOf('"' to '"', '\\' to '\\', '/' to '/', 'b' to '\b', 'f' to '\u000C', 'n' to '\n', 'r' to '\r', 't' to '\t')
    }
}
