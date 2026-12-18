package app.morphe.patches.happymod

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

// Hosts de anúncio / ad-tech que aparecem como texto no código do app (strings do dex
// escondido) — ou seja, o app realmente conversa com eles.
private val AD_HOSTS_SEEN_IN_APP = listOf(
    "googlesyndication.com",        // pagead2.googlesyndication.com (AdMob)
    "doubleclick.net",              // securepubads.g.doubleclick.net
    "googleadservices.com",
    "adservice.google.com",
    "unityads.unity3d.com",         // gateway.* e scar.unityads.unity3d.com (Unity Ads)
    "openmediation.com",            // s.openmediation.com (mediação do SDK crosspromotion)
    "btc42.com",                    // om-server.btc42.com (servidor OpenMediation)
    "adnxs.com",                    // acdn.adnxs.com
    "pubmatic.com",                 // ads.pubmatic.com
    "crwdcntrl.net",                // bcp.crwdcntrl.net (DMP de anúncios)
    "ads.appbundledownload.com",
    "ads.bullfrogapp.com",
)

// Hosts dos SDKs de anúncio cujas classes estão no manifest (Mintegral/mbridge, Unity,
// crosspromotion) mas cujos endereços não aparecem em texto claro no APK.
// Conhecidos pela documentação pública dos SDKs; podem variar por região.
private val AD_HOSTS_KNOWN_SDKS = listOf(
    "mintegral.com",
    "mintegral.net",
    "rayjump.com",
    "adtiming.com",
    "imasdk.googleapis.com",
    "2mdn.net",
    "googletagservices.com",
)

@Suppress("unused")
val happyModRemoveAdsPatch = resourcePatch(
    name = "HappyMod Remove Ads",
    description = "Blocks the ad networks the app talks to (AdMob, Unity Ads, Mintegral, OpenMediation " +
        "and others), so interstitial, rewarded and banner ads can't load.",
) {
    compatibleWith(HAPPYMOD_COMPATIBILITY)
    dependsOn(happyModUnpackDexPatch, happyModUnpackResourcesPatch, happyModResidualSdkPatch)

    execute {
        // Só o network_security_config é alterado: o classes.dex continua byte a byte igual,
        // o que é obrigatório num app empacotado (ver Constants.kt).
        document("res/xml/network_security_config.xml").use { doc ->
            val added = doc.blockDomainsInNetworkConfig(AD_HOSTS_SEEN_IN_APP + AD_HOSTS_KNOWN_SDKS)
            if (added == 0) {
                throw PatchException("HappyMod: nenhum domínio de anúncio foi adicionado ao network_security_config.")
            }
        }
    }
}
