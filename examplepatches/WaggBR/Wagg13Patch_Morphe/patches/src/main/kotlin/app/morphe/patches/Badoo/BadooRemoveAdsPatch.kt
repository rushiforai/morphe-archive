/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

// Anúncios do Badoo (módulo com.magiclab.ads): o servidor manda a configuração por tipo de
// anúncio; b.ou.apply(x6) converte para SettingsUpdate(HashMap<tipo, com.magiclab.ads.a>) e
// b.vw.a(estado, SettingsUpdate) funde no estado do recurso. Sem entradas no mapa nenhum tipo
// fica habilitado e nenhuma view de anúncio é montada. O vídeo recompensado (ganhar créditos,
// OFFERWALL_GOOGLE_VIDEO, b.gu.b) vem do fluxo de pagamentos e NÃO passa por aqui: continua.
// SettingsUpdate.<init>(HashMap) foi confirmado no dex (parâmetro é HashMap, não Map).
// ou.apply tem .registers 30, v0/v1 são locais livres no início.
@Suppress("unused")
val badooRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Drops the ad configuration the server sends, so no ad placements are loaded. Rewarded videos for credits are not affected.",
    default = true,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        AdsSettingsMapperFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct { v0 }, Ljava/util/HashMap;-><init>()V
                new-instance v1, Lcom/magiclab/ads/SettingsUpdate;
                invoke-direct { v1, v0 }, Lcom/magiclab/ads/SettingsUpdate;-><init>(Ljava/util/HashMap;)V
                return-object v1
            """,
        )
    }
}

// Os SDKs de mediação sobem sozinhos na abertura do app, antes de qualquer anúncio: AppLovin,
// Vungle, Mintegral (MBComponentLifecycleProvider), Audience Network e o Unity Ads (entrada no
// androidx.startup). O app só tem um adaptador de plataforma (b.gu.c aceita um tipo; os demais
// caem em "Unsupported ExternalAdPlatformType"), então esses SDKs só entram via mediação do
// Google. Fica desligado por padrão: o vídeo recompensado usa a mediação do Google e não foi
// testado sem esses providers. MobileAdsInitProvider (Google) e o Facebook login ficam.
@Suppress("unused")
val badooDisableAdSdkInitPatch = resourcePatch(
    name = "Disable ad network SDKs",
    description = "Stops several advertising companies from starting when the app opens. May break rewarded videos.",
    default = false,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        val providers = setOf(
            "com.applovin.sdk.AppLovinInitProvider",
            "com.vungle.ads.VungleProvider",
            "com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider",
            "com.facebook.ads.AudienceNetworkContentProvider",
        )
        document("AndroidManifest.xml").use { document ->
            document.elements("provider")
                .filter { it.getAttribute("android:name") in providers }
                .forEach { it.parentNode?.removeChild(it) }

            document.elements("meta-data")
                .filter { it.getAttribute("android:name") == "com.unity3d.services.core.configuration.AdsSdkInitializer" }
                .forEach { it.parentNode?.removeChild(it) }
        }
    }
}
