package app.xfilter.patches.postfilter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.xfilter.patches.shared.Constants.COMPATIBILITY_X

private const val EXTENSION_PACKAGE = "app.xfilter.extension"
private const val POST_FILTER = "Lapp/xfilter/extension/PostFilter;"
private const val RESPONSE_FILTER = "Lapp/xfilter/extension/ResponseFilter;"

/**
 * Jackson's JsonFactory.createParser(InputStream), obfuscated to
 * com.fasterxml.jackson.core.e.e(InputStream) in 12.19.1. Every API response
 * (LoganSquare and X's API readers) is parsed through it.
 */
internal object JsonParserFromStreamFingerprint : Fingerprint(
    definingClass = "Lcom/fasterxml/jackson/core/",
    returnType = "Lcom/fasterxml/jackson/core/",
    parameters = listOf("Ljava/io/InputStream;"),
)

/**
 * OkHttpClient(Builder), in NewX (12.48.1), which has no Jackson. OkHttp keeps its names there, and
 * every client is built through this constructor, including the one Apollo sends GraphQL with.
 */
internal object OkHttpClientFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient;",
    name = "<init>",
    parameters = listOf("Lokhttp3/OkHttpClient\$Builder;"),
)

@Suppress("unused")
val postFilterPatch = patch(
    name = "Post filters",
    description = "Filters timeline posts by type, author, media and text. Settings are under a separate \"X Filters\" launcher icon.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_X)

    extendWith("extensions/extension.mpe")

    execute {
        val jacksonParser = JsonParserFromStreamFingerprint.methodOrNull
        if (jacksonParser != null) {
            jacksonParser.addInstructions(
                0,
                """
                    invoke-static { p1 }, $POST_FILTER->filter(Ljava/io/InputStream;)Ljava/io/InputStream;
                    move-result-object p1
                """,
            )
        } else {
            OkHttpClientFingerprint.method.addInstructions(
                0,
                "invoke-static { p1 }, $RESPONSE_FILTER->install(Lokhttp3/OkHttpClient\$Builder;)V",
            )
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").single().appendChild("activity") {
                setAttribute("android:name", "$EXTENSION_PACKAGE.FilterSettingsActivity")
                setAttribute("android:label", "X Filters")
                setAttribute("android:exported", "true")
                // Own task, so the launcher icon doesn't just bring X's task to the front.
                setAttribute("android:taskAffinity", "app.xfilter")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                }
            }
        }
    }
}
