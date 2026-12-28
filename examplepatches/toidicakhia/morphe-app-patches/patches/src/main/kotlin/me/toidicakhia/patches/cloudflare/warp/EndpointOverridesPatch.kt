package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.textOption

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

@Suppress("unused")
val endpointOverridesPatch = patch(
    name = PATCH,
    description = "Overrides the WARP, DoH and API endpoints via AppConfiguration and rewrites the hardcoded API base URLs.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)

    val warpEndpoint by textOption(
        key = WARP_ENDPOINT_KEY,
        default = "",
        title = "WARP endpoint override",
        description = "Optional https:// endpoint written to AppConfiguration.override_warp_endpoint. Blank leaves the server value.",
        fallback = "",
        validator = { it == null || it.isBlank() || validateUrl(it) },
    )
    val dohEndpoint by textOption(
        key = DOH_ENDPOINT_KEY,
        default = "",
        title = "DoH endpoint override",
        description = "Optional https:// endpoint written to AppConfiguration.override_doh_endpoint. Blank leaves the server value.",
        fallback = "",
        validator = { it == null || it.isBlank() || validateUrl(it) },
    )
    val apiEndpoint by textOption(
        key = API_ENDPOINT_KEY,
        default = DEFAULT_API_URL,
        title = "API base URL",
        description = "Base URL used by the Retrofit API client and base URL interceptor.",
        fallback = DEFAULT_API_URL,
        validator = { it == null || it.isBlank() || validateUrl(it) },
    )

    execute {
        val warpUrl = warpEndpoint.trim()
        val dohUrl = dohEndpoint.trim()
        val apiUrl = apiEndpoint.trim().trimEnd('/')
        if (!validateUrl(apiUrl)) {
            throw PatchException("$PATCH: invalid API base URL")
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
