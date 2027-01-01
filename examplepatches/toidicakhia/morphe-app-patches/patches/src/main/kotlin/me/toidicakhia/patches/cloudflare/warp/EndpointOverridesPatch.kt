package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.textOption
import java.net.URI

private const val PATCH = "Endpoint overrides"
private const val WARP_ENDPOINT_KEY = "warpEndpoint"
private const val DOH_ENDPOINT_KEY = "dohEndpoint"
private const val API_ENDPOINT_KEY = "apiEndpoint"
private const val DEFAULT_API_URL = "https://api.cloudflareclient.com"
private const val DEFAULT_ZERO_TRUST_URL = "https://zero-trust-client.cloudflareclient.com"

internal fun validateUrl(value: String?): Boolean {
    val url = value?.trim() ?: return false
    return url.startsWith("https://") &&
        url.length > "https://".length &&
        url.none { it.isWhitespace() || it == '"' || it == '\\' }
}

private fun httpsEndpoint(value: String?): URI? {
    if (!validateUrl(value)) return null
    val uri = runCatching { URI(value!!.trim()).parseServerAuthority() }.getOrNull() ?: return null
    return uri.takeIf {
        it.host != null && it.rawUserInfo == null && it.rawQuery == null && it.rawFragment == null &&
            !it.rawAuthority.endsWith(':') && (it.port == -1 || it.port in 1..65535)
    }
}

/** The app's request paths are absolute, so a path in the base URL would be dropped. */
internal fun validateApiUrl(value: String?): Boolean =
    httpsEndpoint(value)?.rawPath in listOf("", "/")

/** `host:port`, the form the tunnel reads; an https:// prefix is accepted. */
internal fun warpHostPort(value: String?): String? {
    val endpoint = value?.trim()?.removePrefix("https://")?.trimEnd('/') ?: return null
    val port = Regex("[A-Za-z0-9.-]+:([0-9]{1,5})").matchEntire(endpoint)?.groupValues?.get(1)?.toInt()
    return endpoint.takeIf { port in 1..65535 }
}

/** Host without the scheme and "/dns-query", both of which the app adds itself. */
internal fun dohHost(url: String): String? =
    httpsEndpoint(url)?.takeIf { it.rawPath in listOf("", "/", "/dns-query") }?.rawAuthority

@Suppress("unused")
val endpointOverridesPatch = patch(
    name = PATCH,
    description = "Overrides the WARP, DoH and API endpoints via AppConfiguration and rewrites the hardcoded API base URLs.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    val warpEndpoint by textOption(
        key = WARP_ENDPOINT_KEY,
        default = "",
        title = "WARP endpoint override",
        description = "Optional host:port written to AppConfiguration.override_warp_endpoint. Blank leaves the server value.",
        fallback = "",
        validator = { it == null || it.isBlank() || warpHostPort(it) != null },
    )
    val dohEndpoint by textOption(
        key = DOH_ENDPOINT_KEY,
        default = "",
        title = "DoH endpoint override",
        description = "Optional HTTPS resolver host and port, with optional /dns-query. A configured Custom DNS resolver host takes precedence. Blank leaves the server value.",
        fallback = "",
        validator = { it == null || it.isBlank() || dohHost(it) != null },
    )
    val apiEndpoint by textOption(
        key = API_ENDPOINT_KEY,
        default = DEFAULT_API_URL,
        title = "API base URL",
        description = "Base URL without a path, used by the Retrofit API client and base URL interceptor.",
        fallback = DEFAULT_API_URL,
        validator = { it == null || it.isBlank() || validateApiUrl(it) },
    )

    execute {
        val warpUrl = if (warpEndpoint.isBlank()) "" else warpHostPort(warpEndpoint)
            ?: throw PatchException("$PATCH: the WARP endpoint must be host:port")
        val dohUrl = if (dohEndpoint.isBlank()) "" else dohHost(dohEndpoint)
            ?: throw PatchException("$PATCH: the DoH endpoint must use HTTPS and no path other than /dns-query")
        val apiUrl = apiEndpoint.trim().trimEnd('/')
        if (!validateApiUrl(apiUrl)) {
            throw PatchException("$PATCH: the API base URL must be https:// without a path")
        }

        if (warpUrl.isNotEmpty() || dohUrl.isNotEmpty()) {
            val smali = buildString {
                if (warpUrl.isNotEmpty()) {
                    // p19=override_warp_endpoint
                    appendLine("const-string p19, \"$warpUrl\"")
                }
                if (dohUrl.isNotEmpty()) {
                    // p18=override_doh_endpoint
                    appendLine("const-string p18, \"$dohUrl\"")
                }
            }
            AppConfigurationConstructorFingerprint.method.addInstructions(0, smali.trim())
        }

        if (dohUrl.isNotEmpty()) {
            // The app only logs the override (DnsCallData.j); build the request from it too.
            val dnsCall = mutableClassDefBy(
                "Lcom/cloudflare/app/vpnservice/resolvers/overhttps/HttpsCallHandler\$dnsCall\$1;",
            ).methods.first { it.name == "invoke" }
            val addressCall = dnsCall.implementation!!.instructions.indexOfLast { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lcom/cloudflare/app/vpnservice/address/ResolverAddressProvider;" &&
                    reference.name == "a"
            }
            if (addressCall < 0) {
                throw PatchException("$PATCH: DoH request address not found")
            }
            val address = dnsCall.implementation!!.instructions[addressCall + 1] as OneRegisterInstruction
            dnsCall.addInstructions(
                addressCall + 2,
                "iget-object v${address.registerA}, p1, Lcom/cloudflare/common/packets/DnsCallData;->j:Ljava/lang/String;",
            )
        }

        // p20=override_api_endpoint has no runtime consumer; rewrite the base literals instead.
        val moduleClass = mutableClassDefBy("Lcom/cloudflare/app/di/WarpModule;")
        var rewroteModule = false
        for (method in moduleClass.methods) {
            val instructions = method.implementation?.instructions ?: continue
            instructions.forEachIndexed { index, instruction ->
                if (instruction is ReferenceInstruction) {
                    val reference = instruction.reference
                    if (reference is StringReference && reference.string == DEFAULT_API_URL) {
                        method.replaceInstruction(index, "const-string v${(instruction as OneRegisterInstruction).registerA}, \"$apiUrl\"")
                        rewroteModule = true
                    }
                }
            }
        }
        if (!rewroteModule) {
            throw PatchException("$PATCH: API base URL literal not found in WarpModule")
        }

        val interceptorClass = mutableClassDefBy("Lcom/cloudflare/app/data/warpapi/BaseURLInterceptor;")
        var rewroteInterceptor = false
        for (method in interceptorClass.methods) {
            val instructions = method.implementation?.instructions ?: continue
            instructions.forEachIndexed { index, instruction ->
                if (instruction is ReferenceInstruction) {
                    val reference = instruction.reference
                    if (reference is StringReference && reference.string == DEFAULT_ZERO_TRUST_URL) {
                        val replacement = if (apiUrl == DEFAULT_API_URL) DEFAULT_ZERO_TRUST_URL else apiUrl
                        method.replaceInstruction(index, "const-string v${(instruction as OneRegisterInstruction).registerA}, \"$replacement\"")
                        rewroteInterceptor = true
                    }
                }
            }
        }
        if (!rewroteInterceptor) {
            throw PatchException("$PATCH: zero-trust base URL literal not found in BaseURLInterceptor")
        }
    }
}
