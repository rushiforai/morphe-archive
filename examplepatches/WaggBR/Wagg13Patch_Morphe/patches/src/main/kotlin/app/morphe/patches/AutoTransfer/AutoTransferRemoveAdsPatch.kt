package app.morphe.patches.autotransfer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import org.w3c.dom.Element

// O app só tem anúncio de banner (Audience Network, com AdMob de reserva), desenhado pela
// AdsBannerView. MainActivity e ExplorerActivity chamam AdsBannerView.f(), que decide a
// rede e carrega o banner. Com f() só escondendo a view, nenhum pedido de anúncio é feito.
private object ShowBannerFingerprint : Fingerprint(
    definingClass = "Lcom/noople/autotransfer/main/common/view/AdsBannerView;",
    name = "f",
    returnType = "V",
    parameters = listOf(),
)

// Remover os providers do manifest não basta: o app também inicializa os SDKs de anúncio
// explicitamente em código (MyApplication.onCreate -> AudienceNetworkAds.initialize;
// MainActivity.onCreate -> MobileAds.a). Sem neutralizar isso, Audience Network e GMS Ads
// carregam em segundo plano mesmo com o banner escondido. returnEarly nos inicializadores zera os
// dois. Os dois são métodos public static void únicos nesses SDKs (VERIFIED no smali 4.11.1).
private object AudienceNetworkInitFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/AudienceNetworkAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object MobileAdsInitFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val AD_SDK_INIT_PROVIDERS = listOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
)

// Os SDKs de anúncio se iniciam sozinhos por ContentProvider no manifest, antes de qualquer
// código do app. Remover os providers (e as permissões de ID de publicidade) evita esse
// start e o rastreio que vem com ele.
private val removeAdSdkProvidersPatch = resourcePatch {
    compatibleWith(AUTO_TRANSFER_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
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

// f() tem .locals 1, então v0 está livre. View.GONE = 8.
private const val HIDE_BANNER = """
    const/16 v0, 0x8
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
    return-void
"""

@Suppress("unused")
val autoTransferRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner ads and stops the ad services from starting.",
    default = true,
) {
    compatibleWith(AUTO_TRANSFER_COMPATIBILITY)

    dependsOn(removeAdSdkProvidersPatch)

    execute {
        ShowBannerFingerprint.method.addInstructions(0, HIDE_BANNER)
        AudienceNetworkInitFingerprint.method.returnEarly()
        MobileAdsInitFingerprint.method.returnEarly()
    }
}
