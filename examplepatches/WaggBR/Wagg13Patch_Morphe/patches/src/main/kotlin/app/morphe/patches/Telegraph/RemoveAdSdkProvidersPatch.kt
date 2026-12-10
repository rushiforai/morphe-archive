/*
 * Copyright (C) 2026 hxreborn
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de hxreborn/morphe-patches (patches/src/main/kotlin/app/morphe/patches/
 * shared/misc/ads/RemoveMobileAdsInitProviderPatch.kt e
 * graphmessenger/misc/ads/RemoveAdNetworkProvidersPatch.kt) e de
 * graff-patches-main (patches/src/main/kotlin/app/finni/patches/telegraph/ads/
 * RemoveAdsPatch.kt — parte de manifest):
 * https://github.com/hxreborn/morphe-patches
 *
 * Vários SDKs de anúncio se auto-inicializam através de um ContentProvider
 * declarado no próprio AndroidManifest.xml do SDK (mesclado no manifest do
 * app): o Android chama o onCreate() desse provider automaticamente na
 * abertura do app, ANTES de qualquer código do app rodar — inclusive antes
 * do método que o AdSdkInitFingerprint neutraliza. Remover os <provider> do
 * manifest impede esse bootstrap automático.
 *
 * Também remove as permissões de anúncio (AD_ID / ADSERVICES_*), usadas pelo
 * Advertising ID e pelas APIs de Ad Services do Google.
 *
 * Reescrito sem depender de app.morphe.util.asSequence/removeFromParent
 * (privados ao build do hxreborn, não resolvem no build): mesma lógica, com
 * DOM puro. A remoção de providers é tolerante (remove os que existirem), mas
 * exige que ao menos um tenha sido encontrado, para falhar cedo se o manifest
 * mudar de forma inesperada.
 */
package app.morphe.patches.telegraph.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.telegraph.TelegraphCompatibility
import org.w3c.dom.Element

private val AD_SDK_INIT_PROVIDERS = listOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.applovin.sdk.AppLovinInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
)

internal val removeAdSdkProvidersPatch = resourcePatch {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    execute {
        document("AndroidManifest.xml").use { document ->
            // 1. Remove ad SDK auto-init providers.
            val providers = document.getElementsByTagName("provider")
            val providerElements = (0 until providers.length).mapNotNull { providers.item(it) as? Element }

            var removedProviders = 0
            providerElements.forEach { provider ->
                if (provider.getAttribute("android:name") in AD_SDK_INIT_PROVIDERS) {
                    provider.parentNode?.removeChild(provider)
                    removedProviders++
                }
            }
            if (removedProviders == 0) {
                throw PatchException("No ad SDK init providers found in the manifest")
            }

            // 2. Remove ad-related permissions (Advertising ID and Ad Services).
            val permissions = document.getElementsByTagName("uses-permission")
            val permissionElements = (0 until permissions.length).mapNotNull { permissions.item(it) as? Element }
            permissionElements.forEach { permission ->
                val name = permission.getAttribute("android:name")
                if (name.endsWith("permission.AD_ID") || name.contains("ADSERVICES_")) {
                    permission.parentNode?.removeChild(permission)
                }
            }
        }
    }
}
