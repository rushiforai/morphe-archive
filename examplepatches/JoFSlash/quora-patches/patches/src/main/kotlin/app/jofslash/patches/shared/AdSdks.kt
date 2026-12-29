package app.jofslash.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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
 * In the method where the "next generation" SDK applies the rules Google's servers send it, a rule can set
 * another address for ad requests. This message is next to that.
 */
private const val BASE_URL_RULE = " attempted to modify the base URL after it has been set."

/**
 * Stops the ads of Google's "next generation" SDK (ads_mobile_sdk), whose public classes are renamed in most
 * apps. It asks for ads itself, not through Google Play services, so its requests are pointed at the phone
 * instead: they fail as they do without a connection, which the app has to handle anyway. That includes
 * rewarded ads. A rule from Google's servers can't point them back at a real address. Throws when the address
 * is gone.
 */
internal fun BytecodePatchContext.blockNextGenGoogleAds() {
    fun string(instruction: Instruction) = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
    fun field(instruction: Instruction) =
        if (instruction.opcode == Opcode.IPUT_OBJECT) (instruction as ReferenceInstruction).reference as FieldReference else null
    val classes = mutableListOf<ClassDef>()
    val ruleClasses = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        val strings = classDef.methods.flatMap { method -> method.implementation?.instructions?.mapNotNull(::string).orEmpty() }
        if (strings.any { it in NEXT_GEN_SERVERS }) classes += classDef
        if (BASE_URL_RULE in strings) ruleClasses += classDef
    }
    var replaced = 0
    // The fields the address is kept in, as "Lclass;->name".
    val addressFields = mutableSetOf<String>()
    classes.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                val address = string(instruction) ?: return@forEachIndexed
                if (address !in NEXT_GEN_SERVERS) return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                val path = address.substringAfter("://").substringAfter('/', "")
                method.replaceInstruction(index, "const-string v$register, \"https://127.0.0.1/$path\"")
                replaced++
                instructions.drop(index + 1).take(2).firstOrNull { field(it) != null }
                    ?.takeIf { (it as TwoRegisterInstruction).registerA == register }
                    ?.let { put -> field(put)!!.let { addressFields += "${it.definingClass}->${it.name}" } }
            }
        }
    }
    if (replaced == 0) throw PatchException("Couldn't find where Google's next generation ads SDK asks for ads")

    // Older versions of the SDK have no such rules.
    ruleClasses.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            if (instructions.none { string(it) == BASE_URL_RULE }) return@forEach
            val puts = instructions.indices.filter { index ->
                field(instructions[index])?.let { "${it.definingClass}->${it.name}" in addressFields } == true
            }
            if (puts.isEmpty()) throw PatchException("Couldn't find where a rule sets the address for Google's ads")
            puts.forEach { method.replaceInstruction(it, "nop") }
        }
    }
}
