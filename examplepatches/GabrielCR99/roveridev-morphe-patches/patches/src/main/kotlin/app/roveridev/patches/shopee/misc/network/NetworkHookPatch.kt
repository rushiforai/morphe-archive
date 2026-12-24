/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR

internal const val SHOPEE_INTERCEPTOR_CLASS = "Lapp/roveridev/extension/shopee/network/ShopeeInterceptor;"

/** OkHttp's client builder. Shopee ships OkHttp 3.12 unobfuscated, and every client goes through build(). */
internal object OkHttpClientBuildFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient\$Builder;",
    name = "build",
    returnType = "Lokhttp3/OkHttpClient;",
    parameters = listOf(),
)

/**
 * Puts the extension's interceptor first in every OkHttp client, for the patches that edit
 * or block Shopee's network traffic. It does nothing until one of them registers a rule.
 */
internal val networkHookPatch = patch {
    compatibleWith(SHOPEE_BR)

    extendWith("extensions/shopee.mpe")

    execute {
        OkHttpClientBuildFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $SHOPEE_INTERCEPTOR_CLASS->install(Lokhttp3/OkHttpClient\$Builder;)V",
        )
    }
}
