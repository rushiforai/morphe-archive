package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The obfuscated class and method names the patches matched, collected while patching and written into
 * the patched APK as `assets/lurk/locators.json` by each app's settings patch. Test probes read that file
 * instead of pinning R8 output by hand, so a new app version doesn't mean rewriting every probe.
 *
 * Keys are `<app>.<patch>.<what>`, for example `twitch.refresh_stream.player_view_attach`. Values are
 * smali type descriptors (`Lcom/example/A;`) or full method references
 * (`Lcom/example/A;->b(Ljava/lang/String;)V`).
 */
internal object Locators {
    private val entries = sortedMapOf<String, String>()

    fun record(key: String, value: String) {
        require(key.matches(Regex("[a-z0-9_]+(\\.[a-z0-9_]+)+"))) { "locator key $key: use <app>.<patch>.<what>" }
        val previous = entries.put(key, value)
        require(previous == null || previous == value) { "locator $key recorded twice with different values" }
    }

    fun record(key: String, method: MethodReference) =
        record(key, "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}")

    /** Everything recorded for [app] (keys starting with `<app>.`), as a JSON object. */
    fun json(app: String): String = entries.filterKeys { it.startsWith("$app.") }
        .entries.joinToString(",", "{", "}") { (key, value) -> "${key.jsonString()}:${value.jsonString()}" }

    fun clear() = entries.clear()
}

/**
 * A fingerprint class with more than one instance, such as one composable's, says here which code this
 * instance finds, for its locator key ([matchKey]).
 */
internal interface LocatorName {
    val locatorName: String
}

/**
 * The locator key of a fingerprint's match, `<app>.match.<name>`. Each app's match helper (twitchMatch,
 * kickMatch, Rumble's single) records what it matched under it, so a probe can find the obfuscated method in
 * the patched APK without the patch recording it by hand. The name is a named fingerprint object's name
 * without "Fingerprint" (ChatLineItemFingerprint gives `chat_line_item`), a [LocatorName]'s own, or for a
 * fingerprint made in place, its [what].
 */
internal fun Fingerprint.matchKey(app: String, what: String): String {
    val name = ((this as? LocatorName)?.locatorName
        ?: javaClass.simpleName.takeIf { javaClass != Fingerprint::class.java && it.isNotEmpty() }?.removeSuffix("Fingerprint"))
        ?.replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), " ")
    return "$app.match." + (name ?: what).lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
}

private fun String.jsonString() = buildString {
    append('"')
    for (char in this@jsonString) {
        when {
            char == '"' -> append("\\\"")
            char == '\\' -> append("\\\\")
            char < ' ' -> append("\\u%04x".format(char.code))
            else -> append(char)
        }
    }
    append('"')
}
