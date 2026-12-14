package app.template.patches.shared.misc.ads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// The public load entry points of the Google Mobile Ads SDK. R8 keeps these library names, so
// they are the anchors when an app's own ad code (for example a Flutter plugin whose load bodies
// R8 inlined into its method-channel handler) has no stable shape. Every hook is mandatory.

private const val GMA = "Lcom/google/android/gms/ads/"
private const val STRING = "Ljava/lang/String;"

const val GMA_LOAD_AD_ERROR = "${GMA}LoadAdError;"
const val GMA_AD_LOAD_CALLBACK = "${GMA}AdLoadCallback;"
const val GMA_AD_LISTENER = "${GMA}AdListener;"
const val GMA_BASE_AD_VIEW = "${GMA}BaseAdView;"

/** The static helper added to AdLoadCallback and BaseAdView: reports a NO_FILL load failure. */
const val GMA_FAIL_LOAD_HELPER = "morpheFailLoad"

// LoadAdError(int code, String message, String domain, AdError cause, ResponseInfo info).
private val LOAD_AD_ERROR_INIT = listOf("I", STRING, STRING, "${GMA}AdError;", "${GMA}ResponseInfo;")

/** Full-screen formats: every static void load(..., XxxLoadCallback) on these classes. */
val GMA_FULL_SCREEN_LOADERS = listOf(
    "${GMA}interstitial/InterstitialAd;",
    "${GMA}admanager/AdManagerInterstitialAd;",
    "${GMA}rewarded/RewardedAd;",
    "${GMA}rewardedinterstitial/RewardedInterstitialAd;",
    "${GMA}appopen/AppOpenAd;",
)

/**
 * Banners: BaseAdView.loadAd(AdRequest), and AdManagerAdView's own loadAd(AdManagerAdRequest),
 * which does not call super. AdView has no loadAd of its own.
 */
val GMA_BANNER_VIEWS = listOf(GMA_BASE_AD_VIEW, "${GMA}admanager/AdManagerAdView;")

/** AdLoader (native ads): loadAd(AdRequest), loadAd(AdManagerAdRequest), loadAds(AdRequest, int). */
const val GMA_AD_LOADER = "${GMA}AdLoader;"

// The error every hook reports: code 3 (ERROR_CODE_NO_FILL) in the SDK's own error domain, what
// the SDK reports for an empty slot. v[first] .. v[first + 5] carry the constructor's range.
private fun noFillError(first: Int) = """
    new-instance v$first, $GMA_LOAD_AD_ERROR
    const/4 v${first + 1}, 0x3
    const-string v${first + 2}, "No fill"
    const-string v${first + 3}, "com.google.android.gms.ads"
    const/4 v${first + 4}, 0x0
    const/4 v${first + 5}, 0x0
    invoke-direct/range {v$first .. v${first + 5}}, $GMA_LOAD_AD_ERROR-><init>(${LOAD_AD_ERROR_INIT.joinToString("")})V
""".trimIndent()

/** Adds a public static void [GMA_FAIL_LOAD_HELPER]([owner]) with its own [registers]-register frame. */
private fun BytecodePatchContext.addFailHelper(owner: String, registers: Int, smali: String) {
    val ownerClass = mutableClassDefBy(owner)
    if (ownerClass.methods.any { it.name == GMA_FAIL_LOAD_HELPER }) {
        throw PatchException("Disable ads: $owner already has a $GMA_FAIL_LOAD_HELPER method")
    }
    ownerClass.methods.add(
        ImmutableMethod(
            owner,
            GMA_FAIL_LOAD_HELPER,
            listOf(ImmutableMethodParameter(owner, null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(registers),
        ).toMutable().apply { addInstructionsChecked(0, smali) },
    )
}

/** Whether [type] is [ancestor] or extends it. */
private fun BytecodePatchContext.extends(type: String, ancestor: String): Boolean =
    generateSequence(type) { classDefByOrNull(it)?.superclass }.any { it == ancestor }

/** The p-register number of parameter [index] (p0 is `this` on instance methods). */
private fun MutableMethod.pRegister(index: Int): Int =
    (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.take(index).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

/**
 * Every Google Mobile Ads load reports a NO_FILL failure through the load's own callback and
 * returns before any request is made, so the app's "ad failed" path runs as for an empty slot:
 * 1. Full-screen loads (InterstitialAd, AdManagerInterstitialAd, RewardedAd,
 *    RewardedInterstitialAd, AppOpenAd; every static load overload) call onAdFailedToLoad on
 *    their XxxLoadCallback, the last parameter, when it is not null.
 * 2. Banner loads (BaseAdView.loadAd, AdManagerAdView.loadAd) call onAdFailedToLoad on the view's
 *    AdListener when one is set.
 * 3. AdLoader (native ads) returns silently: it holds its listener in an obfuscated internal
 *    field, so there is no stable callback to fail. Only use this helper in apps whose code does
 *    not wait on a native-ad result.
 * The hooks pass the callback or view to a static helper with its own frame, so they use no local
 * register and overwrite nothing of the method they enter. MobileAds.initialize is left alone.
 */
fun BytecodePatchContext.failGmaSdkLoads() {
    // The error's constructor and both failure callbacks must exist as written, or the helpers
    // would throw NoSuchMethodError on the first load.
    fun requireMethod(owner: String, name: String, parameters: List<String>) {
        if (classDefBy(owner).methods.none {
                it.name == name && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == parameters
            }
        ) {
            throw PatchException("Disable ads: no $owner->$name(${parameters.joinToString("")})V")
        }
    }
    requireMethod(GMA_LOAD_AD_ERROR, "<init>", LOAD_AD_ERROR_INIT)
    requireMethod(GMA_AD_LOAD_CALLBACK, "onAdFailedToLoad", listOf(GMA_LOAD_AD_ERROR))
    requireMethod(GMA_AD_LISTENER, "onAdFailedToLoad", listOf(GMA_LOAD_AD_ERROR))
    if (classDefBy(GMA_BASE_AD_VIEW).methods.none {
            it.name == "getAdListener" && it.parameterTypes.isEmpty() && it.returnType == GMA_AD_LISTENER
        }
    ) {
        throw PatchException("Disable ads: no $GMA_BASE_AD_VIEW->getAdListener()$GMA_AD_LISTENER")
    }

    // 1. AdLoadCallback.morpheFailLoad(callback): v0 .. v5 = the error's constructor range,
    // p0 (v6) = callback.
    addFailHelper(
        GMA_AD_LOAD_CALLBACK,
        7,
        """
            if-eqz p0, :done
            ${noFillError(0)}
            invoke-virtual {p0, v0}, $GMA_AD_LOAD_CALLBACK->onAdFailedToLoad($GMA_LOAD_AD_ERROR)V
            :done
            return-void
        """.trimIndent(),
    )

    // Every concrete static void load on each full-screen class takes its XxxLoadCallback last.
    for (owner in GMA_FULL_SCREEN_LOADERS) {
        val loads = mutableClassDefBy(owner).methods.filter {
            it.name == "load" && it.implementation != null && AccessFlags.STATIC.isSet(it.accessFlags)
        }
        if (loads.isEmpty()) throw PatchException("Disable ads: no concrete static $owner->load")
        loads.forEach { load ->
            val callback = load.parameterTypes.lastOrNull()?.toString()
            if (load.returnType != "V" || callback == null || !extends(callback, GMA_AD_LOAD_CALLBACK)) {
                throw PatchException(
                    "Disable ads: $owner->load(${load.parameterTypes.joinToString("")})${load.returnType} " +
                        "does not take an AdLoadCallback last",
                )
            }
            val p = load.pRegister(load.parameterTypes.size - 1)
            load.addInstructionsChecked(
                0,
                """
                    invoke-static/range {p$p .. p$p}, $GMA_AD_LOAD_CALLBACK->$GMA_FAIL_LOAD_HELPER($GMA_AD_LOAD_CALLBACK)V
                    return-void
                """.trimIndent(),
            )
        }
    }

    // 2. BaseAdView.morpheFailLoad(view): v0 = listener, v1 .. v6 = the error's constructor range,
    // p0 (v7) = view.
    addFailHelper(
        GMA_BASE_AD_VIEW,
        8,
        """
            invoke-virtual {p0}, $GMA_BASE_AD_VIEW->getAdListener()$GMA_AD_LISTENER
            move-result-object v0
            if-eqz v0, :done
            ${noFillError(1)}
            invoke-virtual {v0, v1}, $GMA_AD_LISTENER->onAdFailedToLoad($GMA_LOAD_AD_ERROR)V
            :done
            return-void
        """.trimIndent(),
    )

    for (owner in GMA_BANNER_VIEWS) {
        if (!extends(owner, GMA_BASE_AD_VIEW)) throw PatchException("Disable ads: $owner is not a $GMA_BASE_AD_VIEW")
        val loads = mutableClassDefBy(owner).methods.filter {
            it.name == "loadAd" && it.returnType == "V" && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        if (loads.isEmpty()) throw PatchException("Disable ads: no concrete void $owner->loadAd")
        loads.forEach { load ->
            load.addInstructionsChecked(
                0,
                """
                    invoke-static/range {p0 .. p0}, $GMA_BASE_AD_VIEW->$GMA_FAIL_LOAD_HELPER($GMA_BASE_AD_VIEW)V
                    return-void
                """.trimIndent(),
            )
        }
    }

    // 3. AdLoader returns silently (its listener is an obfuscated internal field).
    val adLoader = mutableClassDefBy(GMA_AD_LOADER).methods
    for (name in listOf("loadAd", "loadAds")) {
        val targets = adLoader.filter { it.name == name && it.returnType == "V" && it.implementation != null }
        if (targets.isEmpty()) throw PatchException("Disable ads: no concrete void $GMA_AD_LOADER->$name")
        targets.forEach { it.returnEarly() }
    }
}
