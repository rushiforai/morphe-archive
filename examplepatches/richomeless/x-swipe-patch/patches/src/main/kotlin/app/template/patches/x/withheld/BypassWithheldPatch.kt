package app.template.patches.x.withheld

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.x.COMPATIBILITY_X
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/*
 * "Bypass country withheld restrictions" is taken from the "X Withheld Bypass Patches" bundle
 * (version 1.0.0) by MrTheenD, licensed GPLv3. The patch logic, its options and their default values
 * are kept exactly as in that bundle. The extension code (app.xpatches.extension.WithheldBypass)
 * is the original compiled extension, bundled unmodified as extensions/withheld.mpe.
 * Only the supported X version / file type were changed to this repository's X target.
 */

private const val WITHHELD_EXTENSION = "Lapp/xpatches/extension/WithheldBypass;"
private const val DEFAULT_API_RELAY_URL = "https://6bxpcgnmpqgtwnixgtj2rynzj40emqjq.lambda-url.us-east-1.on.aws"

private object OkHttpBuilderBuildFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient\$Builder;",
    name = "build",
    returnType = "Lokhttp3/OkHttpClient;",
    parameters = emptyList(),
)

private object Media3HttpOpenConnectionFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/datasource/",
    returnType = "Ljava/net/HttpURLConnection;",
    filters = listOf(
        methodCall(
            definingClass = "Ljava/net/URL;",
            name = "openConnection",
            parameters = emptyList(),
            returnType = "Ljava/net/URLConnection;",
        )
    ),
)

private object TwitterUserWithheldCountriesFingerprint : Fingerprint(
    definingClass = "Lcom/x/thrift/onboarding/task/service/flows/subtasks/thriftjava/TwitterUser;",
    name = "getWithheldInCountries",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

private object WithheldFragmentAdapterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "Ljava/lang/Object;"),
    filters = listOf(
        string("withheld_scope"),
        string("withheld_in_countries"),
    ),
)

private fun extensionMethod(name: String) =
    Fingerprint(definingClass = WITHHELD_EXTENSION, name = name).method

/** Merges the original (unmodified) withheld-bypass extension into the app. Not selectable on its own. */
private val withheldExtensionPatch = bytecodePatch {
    extendWith("extensions/withheld.mpe")
}

@Suppress("unused")
val bypassWithheldPatch = patch(
    name = "Bypass country withheld restrictions",
    description = "Routes X API traffic through an optional in-app SOCKS5/HTTP proxy without a system VPN, " +
        "falls back to a relay API for withheld TweetTombstone notices, and clears client-side " +
        "withheld_in_countries metadata.",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(withheldExtensionPatch)

    val apiRelayUrl by stringOption(
        key = "apiRelayUrl",
        default = DEFAULT_API_RELAY_URL,
        title = "Serverless API relay URL (no VPN)",
        description = "HTTPS relay URL (e.g. AWS Lambda Function URL / Deno Deploy) to route api.x.com " +
            "without any VPN or proxy. Set to NONE to disable.",
    )

    val proxyType by stringOption(
        key = "proxyType",
        default = "NONE",
        values = mapOf(
            "Disabled (use fallback relay only)" to "NONE",
            "SOCKS5 proxy" to "SOCKS",
            "HTTP CONNECT proxy" to "HTTP",
        ),
        title = "In-app proxy type",
        description = "Routes X API requests through an in-app proxy without toggling a system VPN.",
    )

    val proxyHost by stringOption(
        key = "proxyHost",
        default = "",
        title = "Proxy host",
        description = "Hostname or IP of your SOCKS5/HTTP proxy (e.g. 127.0.0.1 or proxy.example.com).",
    )

    val proxyPort by intOption(
        key = "proxyPort",
        default = 1080,
        title = "Proxy port",
        description = "Port of your SOCKS5/HTTP proxy.",
    )

    val proxyUsername by stringOption(
        key = "proxyUsername",
        default = "",
        title = "Proxy username (optional)",
        description = "Username if your proxy requires authentication.",
    )

    val proxyPassword by stringOption(
        key = "proxyPassword",
        default = "",
        title = "Proxy password (optional)",
        description = "Password if your proxy requires authentication.",
    )

    val proxyApiOnly by booleanOption(
        key = "proxyApiOnly",
        default = true,
        title = "Proxy X API domains only",
        description = "When enabled, only api.x.com / x.com traffic uses the proxy; media (twimg.com) loads directly.",
    )

    val tombstoneFallback by booleanOption(
        key = "tombstoneFallback",
        default = true,
        title = "Fallback relay for withheld tweets",
        description = "When X returns a withheld TweetTombstone without a proxy, fetch the post text via a fallback API.",
    )

    val fallbackApiBaseUrl by stringOption(
        key = "fallbackApiBaseUrl",
        default = "https://api.fxtwitter.com",
        title = "Fallback API base URL",
        description = "FxTwitter-compatible endpoint used when a tweet is withheld in your region.",
    )

    execute {
        val resolvedRelayUrl = apiRelayUrl?.trim().orEmpty().let { raw ->
            when {
                raw.equals("NONE", ignoreCase = true) || raw.equals("OFF", ignoreCase = true) -> ""
                raw.isEmpty() -> DEFAULT_API_RELAY_URL
                else -> raw
            }
        }

        extensionMethod("getApiRelayUrl").returnEarly(resolvedRelayUrl)
        extensionMethod("getProxyType").returnEarly(proxyType ?: "NONE")
        extensionMethod("getProxyHost").returnEarly(proxyHost ?: "")
        extensionMethod("getProxyPort").returnEarly(proxyPort ?: 1080)
        extensionMethod("getProxyUsername").returnEarly(proxyUsername ?: "")
        extensionMethod("getProxyPassword").returnEarly(proxyPassword ?: "")
        extensionMethod("isProxyApiOnly").returnEarly(proxyApiOnly ?: true)
        extensionMethod("isTombstoneFallbackEnabled").returnEarly(tombstoneFallback ?: true)
        extensionMethod("getFallbackApiBaseUrl").returnEarly(fallbackApiBaseUrl ?: "https://api.fxtwitter.com")

        // OkHttp: let the extension configure the client builder (proxy / relay interceptors).
        OkHttpBuilderBuildFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $WITHHELD_EXTENSION->configureBuilder(Lokhttp3/OkHttpClient\$Builder;)V"
        )

        // Media3: route media connections through the extension.
        Media3HttpOpenConnectionFingerprint.instructionMatchesOrNull?.firstOrNull()?.let { match ->
            val urlRegister = (match.instruction as? FiveRegisterInstruction)?.registerC
                ?: (match.instruction as? RegisterRangeInstruction)?.startRegister

            if (urlRegister != null) {
                val replacement = if (urlRegister <= 15) {
                    "invoke-static { v$urlRegister }, $WITHHELD_EXTENSION->openMediaConnection(Ljava/net/URL;)Ljava/net/URLConnection;"
                } else {
                    "invoke-static/range { v$urlRegister .. v$urlRegister }, $WITHHELD_EXTENSION->openMediaConnection(Ljava/net/URL;)Ljava/net/URLConnection;"
                }
                Media3HttpOpenConnectionFingerprint.method.replaceInstruction(match.index, replacement)
            }
        }

        // Withheld fragment adapter: build the withheld model with no countries.
        WithheldFragmentAdapterFingerprint.originalClassDefOrNull?.let { adapterClass ->
            val withheldModelType = Fingerprint(
                definingClass = adapterClass.type,
                returnType = "Ljava/lang/Object;",
                parameters = listOf("L", "L"),
                filters = listOf(newInstance("Lcom/x/android/core/fragment/")),
            ).instructionMatchesOrNull?.firstOrNull()?.let { match ->
                ((match.instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type
            }

            if (withheldModelType != null) {
                Fingerprint(
                    definingClass = withheldModelType,
                    name = "<init>",
                    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
                ).methodOrNull?.addInstructions(
                    0,
                    "const/4 p1, 0x0\n" +
                        "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n" +
                        "move-result-object p2"
                )
            }
        }

        // Clear withheld_in_countries on the user object.
        TwitterUserWithheldCountriesFingerprint.methodOrNull?.addInstructions(
            0,
            "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n" +
                "move-result-object p0\n" +
                "return-object p0"
        )
    }
}
