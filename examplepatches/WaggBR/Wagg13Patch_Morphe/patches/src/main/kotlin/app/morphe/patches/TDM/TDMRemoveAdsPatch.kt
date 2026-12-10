/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tdm

import app.morphe.patches.tdm.tdmStrictTlsPatch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

// O app usa AdMob (banner no navegador, nativo em Download/Áudio/Vídeo, app-open, interstitial
// e rewarded do "AdFreeReward") + formulário de consentimento UMP na Splash.
// O MobileAdsInitProvider inicia o SDK sozinho no boot, antes de qualquer código do app,
// então o provider (e as permissões de ID de publicidade) saem do manifest.
internal val removeAdSdkProvidersPatch = resourcePatch {
    compatibleWith(TDM_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.elements("provider")
                .filter { it.getAttribute("android:name") == "com.google.android.gms.ads.MobileAdsInitProvider" }
                .forEach { it.parentNode?.removeChild(it) }

            document.elements("uses-permission")
                .filter {
                    val name = it.getAttribute("android:name")
                    name.endsWith("permission.AD_ID") || name.contains("ADSERVICES_")
                }
                .forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// Lrf/l;->a()Z (.registers 5, sem parâmetros: v0 livre) devolve TRUE quando os anúncios devem
// aparecer. Com false: nenhum anúncio é carregado e a Splash (que só roda o UMP se a() for
// true) segue direto para a MainActivity.
@Suppress("unused")
val tdmRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes all ad types and the consent form, and stops the ad service from starting.",
    default = true,
) {
    compatibleWith(TDM_COMPATIBILITY)
    dependsOn(tdmStrictTlsPatch)

    dependsOn(removeAdSdkProvidersPatch)

    execute {
        ShouldShowAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
