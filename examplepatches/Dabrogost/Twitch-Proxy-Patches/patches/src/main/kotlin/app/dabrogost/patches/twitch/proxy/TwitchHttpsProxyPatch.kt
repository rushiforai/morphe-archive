package app.dabrogost.patches.twitch.proxy

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import java.io.File
import java.security.MessageDigest
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_PKG = "Lapp/dabrogost/extension/twitch/proxy/"

private val SUPPORTED_PROXY_SCHEMES = setOf("https", "http", "socks5", "socks5h", "socks4a", "socks4")

private val twitchProxyRnResourcesPatch = resourcePatch {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        patchRnTokenBelongsToViewer(get("assets/index.android.bundle", copy = true))
    }
}

/**
 * Patches Hermes function `tokenBelongsToViewer(tokenViewer, reader)` in Twitch's React Native
 * bundle so anonymous playback tokens fetched through the split-tunnel proxy (`user_id: null` ->
 * `{ kind: "anonymous" }`) are accepted for logged-in viewers instead of being rejected by
 * `useSeedTheatreFromPreload` / `toVideoAccessToken` / `dropTokensNotFor`.
 *
 * Original `anonymous` branch at +0x49..+0x53:
 *   GetByIdShort r2, r2, 0, "kind"   (44 02 02 00 <kind>)
 *   StrictEq     r0, r2, r3          (17 00 02 03)
 *   Ret          r0                  (76 00)
 *
 * Flipping +0x50 from `0x02` (`r2`) to `0x03` (`r3`) turns `StrictEq r0, r2, r3` into
 * `StrictEq r0, r3, r3` (`"anonymous" === "anonymous"` -> `true`) with zero offset shifts,
 * while preserving `"unknown"` rejection and logged-in viewer ID matching for non-anonymous tokens.
 */
private fun patchRnTokenBelongsToViewer(bundle: File) {
    if (!bundle.isFile) {
        throw PatchException("Could not find Twitch's React Native bundle")
    }
    val data = bundle.readBytes()
    if (data.size < 128) {
        throw PatchException("React Native bundle is unexpectedly small (${data.size} bytes)")
    }

    val funcLen = 88
    val matches = mutableListOf<Int>()
    val limit = data.size - 20 - funcLen
    var i = 0
    while (i <= limit) {
        if (matchesTokenBelongsToViewer(data, i)) {
            matches += i
            i += funcLen
        } else {
            i++
        }
    }

    if (matches.size != 1) {
        throw PatchException(
            "Expected exactly 1 Hermes tokenBelongsToViewer match in assets/index.android.bundle, found ${matches.size}",
        )
    }

    val targetOffset = matches[0] + 0x50
    data[targetOffset] = 0x03

    val hashOffset = data.size - 20
    MessageDigest.getInstance("SHA-1").digest(data.copyOfRange(0, hashOffset))
        .copyInto(data, hashOffset)
    bundle.writeBytes(data)
}

private fun matchesTokenBelongsToViewer(d: ByteArray, o: Int): Boolean {
    // 00: LoadParam r4, 1
    if (d[o] != 0x89.toByte() || d[o + 1] != 0x04.toByte() || d[o + 2] != 0x01.toByte()) return false
    // 03: GetByIdShort r2, r4, 0, <kind>
    if (d[o + 3] != 0x44.toByte() || d[o + 4] != 0x02.toByte() || d[o + 5] != 0x04.toByte() || d[o + 6] != 0x00.toByte()) return false
    val kindId = d[o + 7]
    // 08: LoadConstString r5, <unknown>
    if (d[o + 8] != 0x90.toByte() || d[o + 9] != 0x05.toByte()) return false
    // 0c: JStrictEqual +0x48, r2, r5 (0xd3 in HBC 98, 0xd4 in HBC 99)
    val jStrictEqualOp = d[o + 0x0c]
    val jmpFalseOp = when (jStrictEqualOp) {
        0xd3.toByte() -> 0xb2.toByte()
        0xd4.toByte() -> 0xb3.toByte()
        else -> return false
    }
    if (d[o + 0x0d] != 0x48.toByte() || d[o + 0x0e] != 0x02.toByte() || d[o + 0x0f] != 0x05.toByte()) return false
    // 10: LoadParam r2, 2
    if (d[o + 0x10] != 0x89.toByte() || d[o + 0x11] != 0x02.toByte() || d[o + 0x12] != 0x02.toByte()) return false
    // 13: GetByIdShort r3, r2, 0, <kind>
    if (d[o + 0x13] != 0x44.toByte() || d[o + 0x14] != 0x03.toByte() || d[o + 0x15] != 0x02.toByte() || d[o + 0x16] != 0x00.toByte() || d[o + 0x17] != kindId) return false
    // 18: JStrictEqual +0x3c, r3, r5
    if (d[o + 0x18] != jStrictEqualOp || d[o + 0x19] != 0x3c.toByte() || d[o + 0x1a] != 0x03.toByte() || d[o + 0x1b] != 0x05.toByte()) return false
    // 1c: GetByIdShort r5, r4, 0, <kind>
    if (d[o + 0x1c] != 0x44.toByte() || d[o + 0x1d] != 0x05.toByte() || d[o + 0x1e] != 0x04.toByte() || d[o + 0x1f] != 0x00.toByte() || d[o + 0x20] != kindId) return false
    // 21: LoadConstString r3, <anonymous>
    if (d[o + 0x21] != 0x90.toByte() || d[o + 0x22] != 0x03.toByte()) return false
    // 25: JStrictEqual +0x24, r5, r3
    if (d[o + 0x25] != jStrictEqualOp || d[o + 0x26] != 0x24.toByte() || d[o + 0x27] != 0x05.toByte() || d[o + 0x28] != 0x03.toByte()) return false
    // 29: GetByIdShort r6, r2, 0, <kind>
    if (d[o + 0x29] != 0x44.toByte() || d[o + 0x2a] != 0x06.toByte() || d[o + 0x2b] != 0x02.toByte() || d[o + 0x2c] != 0x00.toByte() || d[o + 0x2d] != kindId) return false
    // 2e: LoadConstString r5, <viewer>
    if (d[o + 0x2e] != 0x90.toByte() || d[o + 0x2f] != 0x05.toByte()) return false
    // 32: StrictEq r0, r6, r5
    if (d[o + 0x32] != 0x17.toByte() || d[o + 0x33] != 0x00.toByte() || d[o + 0x34] != 0x06.toByte() || d[o + 0x35] != 0x05.toByte()) return false
    // 36: JmpFalse +0x11, r0 (0xb2 in HBC 98, 0xb3 in HBC 99)
    if (d[o + 0x36] != jmpFalseOp || d[o + 0x37] != 0x11.toByte() || d[o + 0x38] != 0x00.toByte()) return false
    // 39: GetByIdShort r5, r4, 1, <id>
    if (d[o + 0x39] != 0x44.toByte() || d[o + 0x3a] != 0x05.toByte() || d[o + 0x3b] != 0x04.toByte() || d[o + 0x3c] != 0x01.toByte()) return false
    val idField = d[o + 0x3d]
    // 3e: GetByIdShort r4, r2, 1, <id>
    if (d[o + 0x3e] != 0x44.toByte() || d[o + 0x3f] != 0x04.toByte() || d[o + 0x40] != 0x02.toByte() || d[o + 0x41] != 0x01.toByte() || d[o + 0x42] != idField) return false
    // 43: StrictEq r0, r5, r4; 47: Ret r0
    if (d[o + 0x43] != 0x17.toByte() || d[o + 0x44] != 0x00.toByte() || d[o + 0x45] != 0x05.toByte() || d[o + 0x46] != 0x04.toByte()) return false
    if (d[o + 0x47] != 0x76.toByte() || d[o + 0x48] != 0x00.toByte()) return false
    // 49: GetByIdShort r2, r2, 0, <kind>
    if (d[o + 0x49] != 0x44.toByte() || d[o + 0x4a] != 0x02.toByte() || d[o + 0x4b] != 0x02.toByte() || d[o + 0x4c] != 0x00.toByte() || d[o + 0x4d] != kindId) return false
    // 4e: StrictEq r0, r2, r3; 52: Ret r0
    if (d[o + 0x4e] != 0x17.toByte() || d[o + 0x4f] != 0x00.toByte() || d[o + 0x50] != 0x02.toByte() || d[o + 0x51] != 0x03.toByte()) return false
    if (d[o + 0x52] != 0x76.toByte() || d[o + 0x53] != 0x00.toByte()) return false
    // 54: LoadConstFalse r0; 56: Ret r0
    return d[o + 0x54] == 0x96.toByte() && d[o + 0x55] == 0x00.toByte() && d[o + 0x56] == 0x76.toByte() && d[o + 0x57] == 0x00.toByte()
}

@Suppress("unused")
val twitchHttpsProxyPatch = bytecodePatch(
    name = "Twitch Proxy",
    description = "Provides TTV LOL-style split-tunnel routing with a user-provided proxy (HTTPS, HTTP, SOCKS5, SOCKS5h, SOCKS4a, or SOCKS4): routes Twitch playback-token and HLS playlist requests through the proxy, keeps video CDN segments direct, and strips OAuth authorization from playback-token requests.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchProxyRnResourcesPatch)
    extendWith("extensions/twitch.mpe")

    val proxyUrlOption = stringOption(
        key = "proxy-url",
        default = "",
        title = "Default proxy URL",
        description = "Optional default proxy URL (https://, http://, socks5://, socks5h://, socks4a://, or socks4://) pre-populated in Twitch Settings -> Proxy.",
    )

    val enabledByDefaultOption = booleanOption(
        key = "enabled-by-default",
        default = false,
        title = "Enable proxy by default",
        description = "Enable the split-tunnel proxy automatically on first launch (requires a valid default proxy URL).",
    )

    execute {
        val defaultUrl = proxyUrlOption.value?.trim().orEmpty()
        val defaultEnabled = enabledByDefaultOption.value == true

        if (defaultUrl.isNotEmpty()) {
            validateProxyUrlOption(defaultUrl)
        }
        if (defaultEnabled && defaultUrl.isEmpty()) {
            throw PatchException("enabled-by-default=true requires a non-empty proxy-url option")
        }

        val s = OkHttpResolver.resolve(this)

        configureDefaults(defaultUrl, defaultEnabled)
        patchOkHttpBridge(s)
        patchInterceptor("${EXTENSION_PKG}MorpheGqlAppInterceptor;", s)
        patchInterceptor("${EXTENSION_PKG}MorpheAuthStripNetworkInterceptor;", s)
        installTargetHooks(s)
    }
}

private fun validateProxyUrlOption(url: String) {
    val sep = url.indexOf("://")
    if (sep <= 0) {
        throw PatchException(
            "Invalid proxy-url '$url': must start with https://, http://, socks5://, socks5h://, socks4a://, or socks4://",
        )
    }
    val scheme = url.substring(0, sep).lowercase()
    if (scheme !in SUPPORTED_PROXY_SCHEMES) {
        throw PatchException(
            "Unsupported proxy-url scheme '$scheme://': supported schemes are ${SUPPORTED_PROXY_SCHEMES.joinToString(", ")}",
        )
    }
    val rest = url.substring(sep + 3)
    val authorityEnd = rest.indexOfFirst { it == '/' || it == '?' || it == '#' }.let {
        if (it < 0) rest.length else it
    }
    val authority = rest.substring(0, authorityEnd)
    val trailing = rest.substring(authorityEnd)
    if (trailing.isNotEmpty() && trailing != "/") {
        throw PatchException("Invalid proxy-url '$url': must not contain a path, query, or fragment")
    }
    val hostPort = authority.substringAfterLast('@')
    if (hostPort.isEmpty()) {
        throw PatchException("Invalid proxy-url '$url': host is missing")
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.configureDefaults(
    defaultUrl: String,
    defaultEnabled: Boolean,
) {
    if (defaultUrl.isEmpty() && !defaultEnabled) {
        return
    }
    val configClass = mutableClassDefBy("${EXTENSION_PKG}ProxyConfig;")
    if (defaultUrl.isNotEmpty()) {
        replaceMethodBody(
            targetClass = configClass,
            methodName = "getDefaultProxyUrl",
            localsCount = 1,
            smaliBody = """
                const-string v0, "${escapeSmaliString(defaultUrl)}"
                return-object v0
            """.trimIndent(),
        )
    }
    if (defaultEnabled) {
        replaceMethodBody(
            targetClass = configClass,
            methodName = "getDefaultEnabled",
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.patchOkHttpBridge(s: OkHttpSymbols) {
    val bridge = mutableClassDefBy("${EXTENSION_PKG}OkHttpBridge;")

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestUrl",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestUrlField.ref()}
            invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestMethod",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestMethodField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestHeader",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestHeadersField.ref()}
            invoke-virtual {v0, p1}, ${s.headersGetMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestBody",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestBodyField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestBodyContentType",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBodyType}
            invoke-virtual {p0}, ${s.requestBodyContentTypeMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawReadRequestBodyBytes",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBodyType}
            new-instance v0, ${s.okioBufferType}
            invoke-direct {v0}, ${s.okioBufferInitOwner}-><init>()V
            invoke-virtual {p0, v0}, ${s.requestBodyWriteToMethod.ref()}
            invoke-virtual {v0}, ${s.okioBufferReadByteArrayMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    val needsZeroOffset = ByteArrayBodyArg.ZERO_OFFSET in s.byteArrayRequestBodyArgOrder
    val byteArrayArgRegs = mapOf(
        ByteArrayBodyArg.MEDIA_TYPE to "p0",
        ByteArrayBodyArg.BYTES to "p1",
        ByteArrayBodyArg.BYTE_COUNT to "v0",
        ByteArrayBodyArg.ZERO_OFFSET to "v1",
    )
    val byteArrayInstanceReg = if (needsZeroOffset) "v2" else "v1"
    val byteArrayInvokeArgs = (listOf(byteArrayInstanceReg) + s.byteArrayRequestBodyArgOrder.map { byteArrayArgRegs.getValue(it) }).joinToString(", ")
    val byteArrayZeroLine = if (needsZeroOffset) "\n            const/4 v1, 0x0" else ""
    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawCreateByteArrayRequestBody",
        localsCount = if (needsZeroOffset) 3 else 2,
        smaliBody = """
            check-cast p0, ${s.mediaTypeType}
            array-length v0, p1$byteArrayZeroLine
            new-instance $byteArrayInstanceReg, ${s.byteArrayRequestBodyType}
            invoke-direct {$byteArrayInvokeArgs}, ${s.byteArrayRequestBodyCtor.ref()}
            return-object $byteArrayInstanceReg
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawNewRequestBuilder",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            invoke-virtual {p0}, ${s.requestNewBuilderMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestBuilderHeaders",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBuilderType}
            iget-object v0, p0, ${s.requestBuilderHeadersField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawRemoveHeader",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.headersBuilderType}
            invoke-virtual {p0, p1}, ${s.headersBuilderRemoveAllMethod.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawSetRequestBuilderHeader",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.requestBuilderType}
            invoke-virtual {p0, p1, p2}, ${s.requestBuilderHeaderMethod.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawSetRequestBuilderMethodAndBody",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.requestBuilderType}
            check-cast p2, ${s.requestBodyType}
            invoke-virtual {p0, p1, p2}, ${s.requestBuilderMethodBodyMethod.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawBuildRequest",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBuilderType}
            invoke-virtual {p0}, ${s.requestBuilderBuildMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawChainRequest",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            iget-object v0, p0, ${s.chainRequestField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawChainProceed",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            check-cast p1, ${s.requestType}
            invoke-virtual {p0, p1}, ${s.chainProceedMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawIsChainCallCanceled",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            iget-object v0, p0, ${s.chainCallField.ref()}
            iget-boolean v0, v0, ${s.realCallCanceledField.ref()}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetChainConnectTimeout",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            iget v0, p0, ${s.chainConnectTimeoutField.ref()}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetChainReadTimeout",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            iget v0, p0, ${s.chainReadTimeoutField.ref()}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetChainWriteTimeout",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            iget v0, p0, ${s.chainWriteTimeoutField.ref()}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawChainWithTimeouts",
        localsCount = 9,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            new-instance v0, ${s.chainImplType}
            iget-object v1, p0, ${s.chainCallField.ref()}
            iget-object v2, p0, ${s.chainInterceptorsField.ref()}
            iget v3, p0, ${s.chainIndexField.ref()}
            iget-object v4, p0, ${s.chainExchangeField.ref()}
            iget-object v5, p0, ${s.chainRequestField.ref()}
            move v6, p1
            move v7, p2
            move v8, p3
            invoke-direct/range {v0 .. v8}, ${s.chainCtor.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseCode",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            iget v0, p0, ${s.responseCodeField.ref()}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseHeader",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            iget-object v0, p0, ${s.responseHeadersField.ref()}
            invoke-virtual {v0, p1}, ${s.headersGetMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseBody",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            iget-object v0, p0, ${s.responseBodyField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawReadResponseBodyBytes",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBodyType}
            invoke-virtual {p0}, ${s.responseBodyBytesMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseBodyContentType",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBodyType}
            invoke-virtual {p0}, ${s.responseBodyContentTypeMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawCreateResponseBody",
        localsCount = 1,
        smaliBody = """
            check-cast p1, ${s.mediaTypeType}
            invoke-static {p0, p1}, ${s.responseBodyCreateBytesMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawNewResponseBuilder",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            invoke-virtual {p0}, ${s.responseNewBuilderMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseBuilderHeaders",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBuilderType}
            iget-object v0, p0, ${s.responseBuilderHeadersField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawSetResponseBuilderBody",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.responseBuilderType}
            check-cast p1, ${s.responseBodyType}
            iput-object p1, p0, ${s.responseBuilderBodyField.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawBuildResponse",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBuilderType}
            invoke-virtual {p0}, ${s.responseBuilderBuildMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawCloseResponse",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.responseType}
            invoke-virtual {p0}, ${s.responseCloseMethod.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawIsRealConnectionPool",
        localsCount = 1,
        smaliBody = """
            instance-of v0, p0, ${s.realConnectionPoolType}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetConnectionPoolDelegate",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.connectionPoolWrapperType}
            iget-object v0, p0, ${s.connectionPoolDelegateField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetPoolConnections",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.realConnectionPoolType}
            iget-object v0, p0, ${s.realConnectionPoolConnectionsField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawMarkNoNewExchanges",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.realConnectionType}
            invoke-virtual {p0}, ${s.realConnectionNoNewExchangesMethod.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetConnectionCalls",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.realConnectionType}
            iget-object v0, p0, ${s.realConnectionCallsField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetConnectionSocket",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.realConnectionType}
            iget-object v0, p0, ${s.realConnectionSocketField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetConnectionRawSocket",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.realConnectionType}
            iget-object v0, p0, ${s.realConnectionRawSocketField.ref()}
            return-object v0
        """.trimIndent(),
    )
}

private fun app.morphe.patcher.patch.BytecodePatchContext.patchInterceptor(
    interceptorClassType: String,
    s: OkHttpSymbols,
) {
    val cls = mutableClassDefBy(interceptorClassType)
    if (s.interceptorInterfaceType !in cls.interfaces) {
        cls.interfaces.add(s.interceptorInterfaceType)
    }
    addHelperMethod(
        targetClass = cls,
        name = s.interceptorInterceptMethodName,
        paramTypes = listOf(s.chainInterfaceType),
        returnType = s.responseType,
        accessFlags = AccessFlags.PUBLIC.value,
        localsCount = 1,
        smaliBody = """
            invoke-virtual {p0, p1}, ${cls.type}->interceptImpl(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, ${s.responseType}
            return-object v0
        """.trimIndent(),
    )
}

private fun app.morphe.patcher.patch.BytecodePatchContext.installTargetHooks(s: OkHttpSymbols) {
    // 1. Initialize ProxyConfig at app startup
    s.twitchAppOnCreate.addInstructions(
        0,
        """
        invoke-static/range {p0 .. p0}, ${EXTENSION_PKG}ProxyConfig;->init(Landroid/content/Context;)V
        """.trimIndent(),
    )

    // 2. Wrap every OkHttpClient.Builder via OkHttpClient.<init>(Builder)
    addHelperMethod(
        targetClass = s.okHttpClientClass,
        name = "morphePrepareBuilder",
        paramTypes = listOf(s.okHttpBuilderType),
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 4,
        smaliBody = """
            iget-object v0, p0, ${s.builderProxySelectorField.ref()}
            iget-object v1, p0, ${s.builderInterceptorsField.ref()}
            iget-object v2, p0, ${s.builderNetworkInterceptorsField.ref()}
            iget-object v3, p0, ${s.builderConnectionPoolField.ref()}
            invoke-static {v0, v1, v2, v3}, ${EXTENSION_PKG}OkHttpHooks;->installOnBuilder(Ljava/net/ProxySelector;Ljava/util/List;Ljava/util/List;Ljava/lang/Object;)Ljava/net/ProxySelector;
            move-result-object v0
            iput-object v0, p0, ${s.builderProxySelectorField.ref()}
            return-void
        """.trimIndent(),
    )
    val ctorImpl = s.okHttpClientCtor.implementation
        ?: throw PatchException("No implementation for OkHttpClient.<init>(Builder)")
    val ctorFirstInsn = s.okHttpClientCtor.instructions.firstOrNull()
        ?: throw PatchException("Empty OkHttpClient.<init>(Builder)")
    if (ctorFirstInsn.opcode != Opcode.INVOKE_DIRECT) {
        throw PatchException("Unexpected first instruction in OkHttpClient.<init>: ${ctorFirstInsn.opcode}")
    }
    if (ctorImpl.registerCount > 16) {
        // Still safe via invoke-static/range {p1 .. p1}
    }
    s.okHttpClientCtor.addInstructions(
        1,
        """
        invoke-static/range {p1 .. p1}, ${s.okHttpClientType}->morphePrepareBuilder(${s.okHttpBuilderType})V
        """.trimIndent(),
    )

    // 3. Hook RealConnection.connectSocket for BOTH:
    //    (a) post-connect: unwrap SocksProxySocket to native OS socket or wrap HTTPS proxy in outer TLS,
    //    (b) pre-connect: replace `new Socket(proxy)` for SOCKS routes with our RFC 1928/1929 SocksProxySocket.
    //    Apply in descending instruction index order so earlier indices stay exact.
    addHelperMethod(
        targetClass = s.realConnectionClass,
        name = "morpheUpgradeSocket",
        paramTypes = listOf(s.realConnectionType, "Ljava/net/Socket;"),
        returnType = "Ljava/net/Socket;",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 1,
        smaliBody = """
            iget-object v0, p0, ${s.realConnectionRouteField.ref()}
            iget-object v0, v0, ${s.routeProxyField.ref()}
            invoke-static {p1, v0}, ${EXTENSION_PKG}HttpsProxyTlsHelper;->upgradeSocketIfHttpsProxy(Ljava/net/Socket;Ljava/net/Proxy;)Ljava/net/Socket;
            move-result-object v0
            iput-object v0, p0, ${s.realConnectionRawSocketField.ref()}
            return-object v0
        """.trimIndent(),
    )
    val connectSocketImpl = s.realConnectionConnectSocket.implementation
        ?: throw PatchException("No implementation for RealConnection.connectSocket")
    val connectSocketP0 = connectSocketImpl.registerCount -
        (1 + s.realConnectionConnectSocket.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 })
    if (connectSocketP0 >= 16 || s.connectSocketRegister >= 16) {
        throw PatchException(
            "Register >= 16 unsupported for connectSocket hook (p0=$connectSocketP0, sock=${s.connectSocketRegister})",
        )
    }
    s.realConnectionConnectSocket.addInstructions(
        s.connectSocketCallIndex + 1,
        """
        invoke-static {p0, v${s.connectSocketRegister}}, ${s.realConnectionType}->morpheUpgradeSocket(${s.realConnectionType}Ljava/net/Socket;)Ljava/net/Socket;
        move-result-object v${s.connectSocketRegister}
        """.trimIndent(),
    )

    val createSocksInvoke = if (s.socksProxyRegister < 16) {
        "invoke-static {v${s.socksProxyRegister}}, ${EXTENSION_PKG}HttpsProxyTlsHelper;->createSocksSocket(Ljava/net/Proxy;)Ljava/net/Socket;"
    } else {
        "invoke-static/range {v${s.socksProxyRegister} .. v${s.socksProxyRegister}}, ${EXTENSION_PKG}HttpsProxyTlsHelper;->createSocksSocket(Ljava/net/Proxy;)Ljava/net/Socket;"
    }
    s.realConnectionConnectSocket.replaceInstruction(s.socksSocketNewIndex, createSocksInvoke)
    s.realConnectionConnectSocket.replaceInstruction(
        s.socksSocketInitIndex,
        "move-result-object v${s.socksSocketRegister}",
    )

    // 4. Add preemptive Basic Proxy-Authorization to OkHttp's CONNECT tunnel request
    addHelperMethod(
        targetClass = s.realConnectionClass,
        name = "morpheAddProxyAuth",
        paramTypes = listOf(s.realConnectionType, "Ljava/lang/Object;"),
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 1,
        smaliBody = """
            iget-object v0, p0, ${s.realConnectionRouteField.ref()}
            iget-object v0, v0, ${s.routeProxyField.ref()}
            invoke-static {v0, p1}, ${EXTENSION_PKG}HttpsProxyTlsHelper;->applyProxyAuthToBuilder(Ljava/net/Proxy;Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
    val createTunnelImpl = s.realConnectionCreateTunnel.implementation
        ?: throw PatchException("No implementation for RealConnection.createTunnel")
    val createTunnelP0 = createTunnelImpl.registerCount -
        (1 + s.realConnectionCreateTunnel.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 })
    if (createTunnelP0 >= 16 || s.tunnelBuilderRegister >= 16) {
        throw PatchException(
            "Register >= 16 unsupported for createTunnel hook (p0=$createTunnelP0, builder=${s.tunnelBuilderRegister})",
        )
    }
    s.realConnectionCreateTunnel.addInstructions(
        s.tunnelBuildRequestCallIndex,
        """
        invoke-static {p0, v${s.tunnelBuilderRegister}}, ${s.realConnectionType}->morpheAddProxyAuth(${s.realConnectionType}Ljava/lang/Object;)V
        """.trimIndent(),
    )

    // 4b. Isolate direct vs proxied gql.twitch.tv connections in OkHttp's RealConnectionPool.
    addHelperMethod(
        targetClass = s.realConnectionClass,
        name = "morpheIsProxyEligible",
        paramTypes = listOf(s.realConnectionType, s.addressType),
        returnType = "Z",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 2,
        smaliBody = """
            iget-object v0, p0, ${s.realConnectionRouteField.ref()}
            iget-object v0, v0, ${s.routeProxyField.ref()}
            iget-object v1, p1, ${s.addressUrlField.ref()}
            iget-object v1, v1, ${s.httpUrlHostField.ref()}
            invoke-static {v0, v1}, ${EXTENSION_PKG}SplitTunnelProxySelector;->isConnectionEligible(Ljava/net/Proxy;Ljava/lang/String;)Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    s.realConnectionIsEligibleMethod.addInstructions(
        0,
        """
        invoke-static/range {p0 .. p1}, ${s.realConnectionType}->morpheIsProxyEligible(${s.realConnectionType}${s.addressType})Z
        move-result v0
        if-nez v0, :morphe_eligible
        const/4 v0, 0x0
        return v0
        :morphe_eligible
        """.trimIndent(),
    )

    // 4c. Enable periodic HTTP/2 PING keepalive on proxied connections so dead tunnels tear down promptly.
    addHelperMethod(
        targetClass = s.realConnectionClass,
        name = "morpheAdjustHttp2PingInterval",
        paramTypes = listOf(s.realConnectionType, "I"),
        returnType = "I",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 1,
        smaliBody = """
            iget-object v0, p0, ${s.realConnectionRouteField.ref()}
            iget-object v0, v0, ${s.routeProxyField.ref()}
            invoke-static {v0, p1}, ${EXTENSION_PKG}HttpsProxyTlsHelper;->adjustHttp2PingIntervalMs(Ljava/net/Proxy;I)I
            move-result v0
            return v0
        """.trimIndent(),
    )
    s.realConnectionStartHttp2Method.addInstructions(
        0,
        """
        invoke-static/range {p0 .. p1}, ${s.realConnectionType}->morpheAdjustHttp2PingInterval(${s.realConnectionType}I)I
        move-result p1
        """.trimIndent(),
    )

    // 5. Add Proxy with Twitch's own Compose row renderer to the account section.
    installProxySettingsRow(s)

    val proxyPageFragment = mutableClassDefBy("${EXTENSION_PKG}ProxySettingsPageFragment;")
    proxyPageFragment.setSuperClass(s.androidxFragmentType)
    replaceMethodBody(
        targetClass = proxyPageFragment,
        methodName = "<init>",
        localsCount = 0,
        smaliBody = """
            invoke-direct {p0}, ${s.androidxFragmentType}-><init>()V
            return-void
        """.trimIndent(),
    )
}

private fun installProxySettingsRow(s: OkHttpSymbols) {
    val composeType = s.settingsListSectionMethod.parameters[8].type
    val callbackType = s.settingsListSectionMethod.parameters[1].type
    val helperParams = List(7) { callbackType } + composeType

    addHelperMethod(
        targetClass = s.settingsListClass,
        name = "morpheAddProxySettingsRow",
        paramTypes = helperParams,
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 8,
        smaliBody = """
            const-string v0, "Proxy"
            const/4 v1, 0x0
              invoke-static {p0}, ${EXTENSION_PKG}ProxySettingsPage;->createComposeClickCallback(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $callbackType
              invoke-static {p0}, ${EXTENSION_PKG}ProxySettingsPage;->composeRowIcon(Ljava/lang/Object;)I
            move-result v3
            const/4 v4, 0x0
            move-object v5, p7
            const/4 v6, 0x0
            const/16 v7, 0x12
            invoke-static/range {v0 .. v7}, ${s.settingsListRowMethod.ref()}
            return-void
        """.trimIndent(),
    )

    val rowCallIndices = s.settingsListSectionMethod.instructions.withIndex()
        .filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                reference.definingClass == s.settingsListClass.type &&
                reference.name == s.settingsListRowMethod.name &&
                reference.parameterTypes.size == s.settingsListRowMethod.parameters.size
        }
        .map { it.index }
    if (rowCallIndices.size < 2) {
        throw PatchException("Could not locate the Settings account section rows")
    }

    // The final row (Connections) is gated by an Eppo flag (Android-Prime-Gaming-Activation)
    // that defaults to true on first launch and flips false after remote config syncs on
    // restart. Insert after the preceding unconditional row (Security & Privacy) so Proxy
    // stays visible across restarts.
    val insertIndex = rowCallIndices[rowCallIndices.size - 2] + 1

    s.settingsListSectionMethod.addInstructions(
        insertIndex,
        "invoke-static/range {p1 .. p8}, ${s.settingsListClass.type}->morpheAddProxySettingsRow(${helperParams.joinToString("")})V",
    )
}

private fun replaceMethodBody(
    targetClass: MutableClass,
    methodName: String,
    localsCount: Int,
    smaliBody: String,
) {
    val existing = targetClass.methods.firstOrNull { it.name == methodName }
        ?: throw PatchException("Method $methodName not found on ${targetClass.type}")
    val isStatic = AccessFlags.STATIC.isSet(existing.accessFlags)
    val paramTypes = existing.parameterTypes.map { it.toString() }
    val paramRegs = (if (isStatic) 0 else 1) + paramTypes.sumOf {
        if (it == "J" || it == "D") 2 else 1
    }
    val totalRegs = localsCount + paramRegs
    val compiled = InlineSmaliCompiler.compile(
        instructions = smaliBody,
        parameters = paramTypes.joinToString(""),
        registers = totalRegs,
        forStaticMethod = isStatic,
    )
    val impl = ImmutableMethodImplementation(
        totalRegs,
        compiled as Iterable<Instruction>,
        null,
        null,
    )
    val immutableParams = existing.parameters.map {
        ImmutableMethodParameter(it.type, it.annotations, it.name)
    }
    val replacement = ImmutableMethod(
        existing.definingClass,
        existing.name,
        immutableParams,
        existing.returnType,
        existing.accessFlags,
        existing.annotations,
        existing.hiddenApiRestrictions,
        impl,
    )
    targetClass.methods.remove(existing)
    targetClass.methods.add(MutableMethod(replacement))
}

private fun addHelperMethod(
    targetClass: MutableClass,
    name: String,
    paramTypes: List<String>,
    returnType: String,
    accessFlags: Int,
    localsCount: Int,
    smaliBody: String,
) {
    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    val paramRegs = (if (isStatic) 0 else 1) + paramTypes.sumOf {
        if (it == "J" || it == "D") 2 else 1
    }
    val totalRegs = localsCount + paramRegs
    val compiled = InlineSmaliCompiler.compile(
        instructions = smaliBody,
        parameters = paramTypes.joinToString(""),
        registers = totalRegs,
        forStaticMethod = isStatic,
    )
    val impl = ImmutableMethodImplementation(
        totalRegs,
        compiled as Iterable<Instruction>,
        null,
        null,
    )
    val immutableParams = paramTypes.map { ImmutableMethodParameter(it, null, null) }
    val method = ImmutableMethod(
        targetClass.type,
        name,
        immutableParams,
        returnType,
        accessFlags,
        null,
        null,
        impl,
    )
    targetClass.methods.add(MutableMethod(method))
}

private fun Field.ref(): String = "$definingClass->$name:$type"

private fun Method.ref(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun escapeSmaliString(value: String): String = buildString(value.length + 8) {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}
