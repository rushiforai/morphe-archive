package app.jofslash.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GOOGLE_ADS = "Lcom/google/android/gms/ads"
private const val AD_REQUEST = "$GOOGLE_ADS/AdRequest;"
private const val AD_MANAGER_REQUEST = "$GOOGLE_ADS/admanager/AdManagerAdRequest;"
private const val MAX = "Lcom/applovin/mediation"

/** The ad SDKs whose ads [blockAds] can stop from loading. Their public classes keep their names. */
internal enum class AdSdk(internal val classes: List<String>, internal val loads: (MutableMethod) -> Boolean) {
    /** Banners, native ads, interstitials and app open ads of AdMob and Google Ad Manager. */
    GOOGLE(
        listOf(
            "$GOOGLE_ADS/BaseAdView;",
            "$GOOGLE_ADS/admanager/AdManagerAdView;",
            "$GOOGLE_ADS/AdLoader;",
            "$GOOGLE_ADS/interstitial/InterstitialAd;",
            "$GOOGLE_ADS/admanager/AdManagerInterstitialAd;",
            "$GOOGLE_ADS/appopen/AppOpenAd;",
        ),
        // The names may be shortened, so a load is a method that takes the request for an ad.
        { method -> method.parameterTypes.any { it.toString() == AD_REQUEST || it.toString() == AD_MANAGER_REQUEST } },
    ),

    /** The same formats of AppLovin MAX, which also shows the ads of the networks it mediates. */
    APPLOVIN(
        listOf(
            "$MAX/ads/MaxAdView;",
            "$MAX/ads/MaxInterstitialAd;",
            "$MAX/ads/MaxAppOpenAd;",
            "$MAX/nativeAds/MaxNativeAdLoader;",
        ),
        { method -> method.name == "loadAd" || method.name == "startAutoRefresh" },
    ),

    IRONSOURCE(
        listOf("Lcom/ironsource/mediationsdk/IronSource;"),
        { method -> method.name in setOf("loadBanner", "loadInterstitial") },
    ),
}

/**
 * Stops the ads of each of [sdks] from loading: the methods that ask for an ad return at once. Rewarded
 * ads, which people start themselves to get something, aren't touched. Throws when an SDK has none of
 * these methods, so a changed app fails loudly.
 */
internal fun BytecodePatchContext.blockAds(vararg sdks: AdSdk) {
    sdks.forEach { sdk ->
        val loads = sdk.classes.flatMap { type ->
            mutableClassDefByOrNull(type)?.methods.orEmpty()
                .filter { it.returnType == "V" && it.implementation != null && it.name != "<init>" && sdk.loads(it) }
        }
        if (loads.isEmpty()) throw PatchException("Couldn't find how ${sdk.name} loads ads")
        loads.forEach { it.returnEarly() }
    }
}

/** Where the "next generation" Google ads SDK asks for ads. */
private val NEXT_GEN_SERVERS = setOf("https://googleads.g.doubleclick.net/mads/gma", "https://pubads.g.doubleclick.net")

/**
 * Stops the ads of Google's "next generation" SDK (ads_mobile_sdk), whose public classes are renamed in most
 * apps. It asks for ads itself, not through Google Play services, so its requests are pointed at the phone
 * instead: they fail as they do without a connection, which the app has to handle anyway. That includes
 * rewarded ads. Throws when the address is gone.
 */
internal fun BytecodePatchContext.blockNextGenGoogleAds() {
    fun string(instruction: Any) = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
    val classes = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any { method ->
                method.implementation?.instructions?.any { string(it) in NEXT_GEN_SERVERS } == true
            }) classes += classDef
    }
    var replaced = 0
    classes.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            method.implementation?.instructions?.toList()?.forEachIndexed { index, instruction ->
                val address = string(instruction) ?: return@forEachIndexed
                if (address !in NEXT_GEN_SERVERS) return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                val path = address.substringAfter("://").substringAfter('/', "")
                method.replaceInstruction(index, "const-string v$register, \"https://127.0.0.1/$path\"")
                replaced++
            }
        }
    }
    if (replaced == 0) throw PatchException("Couldn't find where Google's next generation ads SDK asks for ads")
}
