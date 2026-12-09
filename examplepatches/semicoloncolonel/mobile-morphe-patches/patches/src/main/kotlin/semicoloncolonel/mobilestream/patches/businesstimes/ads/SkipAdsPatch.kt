package semicoloncolonel.mobilestream.patches.businesstimes.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.businesstimes.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// The Business Times (8.27.0, 8.29.0) is a Flutter app. Its ads come from
// the publisher's plugin, com.sph.flutter_sph_ads, which is Java and can be
// patched:
//
//   1. In-article banners. Each banner slot is a platform view
//      ("com.sph/ads/banner"; class g in 8.27.0, moved by R8 to the default
//      package as kc in 8.29.0) holding a Google Ad Manager AdManagerAdView.
//      Its setup method builds the view, posts a load timeout, and then loads the
//      ad. When the timeout fires before an ad arrives, the plugin destroys the
//      view, collapses it when the slot asks for that, and tells Flutter
//      "onAdLoadFailed", which removes the slot from the article. The patch
//      drops the load call and fires that timeout at once, so every slot takes
//      the app's own no-fill path and no ad is requested.
//   2. The launch interstitial. When it loads, the plugin shows it and answers
//      Flutter TRUE; when it fails, it answers FALSE. The patch removes
//      InterstitialAd.show and answers FALSE, so the launch continues as if no
//      ad filled.
//   3. In-article promotions. The box between paragraphs in the issue's
//      screenshot ("The Business Times Insights", or the BT 50th anniversary
//      banner) is not a Google ad: the app loads a page from
//      graphics.businesstimes.com.sg/bt_files/mobile_banner/ into a Flutter
//      WebView and sizes the box to the height the page reports. A banner
//      arrives either as the page URL or inside a block of article HTML that
//      frames it. R8 renamed the webview_flutter plugin's classes in this
//      build, so its loadUrl and loadDataWithBaseURL proxy methods are found
//      by shape. ArticleBanners swaps a banner URL for about:blank and banner
//      HTML for an empty page that reports a height of zero.
//   4. The Taboola "Recommendations" grid at the end of an article. It is a
//      block of HTML that loads Taboola's script from cdn.taboola.com/libtrc/,
//      shown in the same WebView, so ArticleBanners swaps it for the same
//      empty page.

private const val ARTICLE_BANNERS = "Lsemicoloncolonel/mobilestream/extension/businesstimes/ArticleBanners;"
private const val EXTENSION_PACKAGE = "Lsemicoloncolonel/mobilestream/extension/"
private const val WEBVIEW = "Landroid/webkit/WebView;"
private const val STRING = "Ljava/lang/String;"
private const val MAP = "Ljava/util/Map;"
private const val SPH_ADS = "Lcom/sph/flutter_sph_ads/"
private const val SPH_ADS_PLUGIN = "Lcom/sph/flutter_sph_ads/FlutterSphAdsPlugin;"
private const val AD_VIEW = "Lcom/google/android/gms/ads/admanager/AdManagerAdView;"
private const val AD_REQUEST = "Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;"
private const val INTERSTITIAL = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;"

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference

// The banner's private load helper: (AdManagerAdView, AdManagerAdRequest, String) -> void.
// It lives in the banner class itself, which the class filter already limits
// to the plugin, so only the shape is checked here.
private fun Instruction.isBannerLoad(): Boolean {
    val reference = methodReference ?: return false
    return reference.returnType == "V" &&
        reference.parameterTypes.map { it.toString() } == listOf(AD_VIEW, AD_REQUEST, "Ljava/lang/String;")
}

// The plugin's classes: those still under its package (8.27.0 keeps the
// banner there as class g), and those R8 moved to the default package but
// that still hold the plugin instance (8.29.0 moves the banner to class kc).
private fun ClassDef.isSphAdsClass() =
    type.startsWith(SPH_ADS) || fields.any { it.type == SPH_ADS_PLUGIN }

private fun Instruction.isPostDelayed(): Boolean {
    val reference = methodReference ?: return false
    return reference.definingClass == "Landroid/os/Handler;" && reference.name == "postDelayed"
}

private fun Instruction.isInterstitialShow(): Boolean {
    val reference = methodReference ?: return false
    return reference.definingClass == INTERSTITIAL && reference.name == "show"
}

/** A webview_flutter proxy method: the WebView call it wraps, and which argument to filter. */
private class WebViewProxy(val name: String, val parameters: List<String>, val register: String, val filter: String)

private fun Instruction.isWebViewCall(proxy: WebViewProxy): Boolean {
    val reference = methodReference ?: return false
    return reference.definingClass == WEBVIEW && reference.name == proxy.name &&
        reference.parameterTypes.map { it.toString() } == proxy.parameters
}

private fun Instruction.isBooleanTrue(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return reference.definingClass == "Ljava/lang/Boolean;" && reference.name == "TRUE"
}

private fun Method.instructionList() = implementation?.instructions?.toList().orEmpty()

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ad and promotional banners in articles, the Taboola recommendations, and the full-screen ad shown on launch.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Banner setup: has both the timeout post and the load call.
        val banners = forEachMatchingMethod(
            { it.isSphAdsClass() },
            { method ->
                val instructions = method.instructionList()
                instructions.any { it.isBannerLoad() } && instructions.any { it.isPostDelayed() }
            },
        ) { method ->
            val instructions = method.instructionList()
            // Remove the load calls first, back to front, so the earlier post keeps its index.
            instructions.withIndex().filter { it.value.isBannerLoad() }.map { it.index }
                .sortedDescending().forEach { method.removeInstruction(it) }

            val postIndex = method.instructionList().indexOfFirst { it.isPostDelayed() }
            // postDelayed(Runnable, long): the delay is the wide pair in registers E and F.
            val delayRegister = (method.instructionList()[postIndex] as FiveRegisterInstruction).registerE
            method.addInstruction(postIndex, "const-wide/16 v$delayRegister, 0x0")
        }
        if (banners == 0) throw PatchException("The Business Times banner setup not found")

        // 2. Launch interstitial: drop show() and report FALSE, the same
        // answer the load-failure callback gives, so Flutter does not wait
        // for a dismissal that never comes.
        var removed = 0
        forEachMatchingMethod(
            { it.type.startsWith(SPH_ADS) },
            { method -> method.instructionList().any { it.isInterstitialShow() } },
        ) { method ->
            val showIndex = method.instructionList().indexOfFirst { it.isInterstitialShow() }
            val resultIndex = method.instructionList().withIndex().indexOfFirst { (index, instruction) ->
                index > showIndex && instruction.isBooleanTrue()
            }
            if (resultIndex >= 0) {
                val register = (method.instructionList()[resultIndex] as OneRegisterInstruction).registerA
                method.replaceInstruction(resultIndex, "sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
            }
            method.removeInstruction(showIndex)
            removed++
        }
        if (removed == 0) throw PatchException("The Business Times interstitial show() call not found")

        // 3. In-article promotional banners: the plugin's proxy methods for
        // WebView.loadUrl(url, headers) and WebView.loadDataWithBaseURL(base,
        // data, mime, encoding, history). Each is an instance method whose p1
        // is the WebView, so the URL is p2 and the HTML is p3.
        val proxies = listOf(
            WebViewProxy("loadUrl", listOf(STRING, MAP), "p2", "filterUrl"),
            WebViewProxy("loadDataWithBaseURL", List(5) { STRING }, "p3", "filterHtml"),
        )
        var loads = 0
        proxies.forEach { proxy ->
            loads += forEachMatchingMethod(
                { !it.type.startsWith(EXTENSION_PACKAGE) },
                { method ->
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.returnType == "V" &&
                        method.parameterTypes.map { it.toString() } == listOf(WEBVIEW) + proxy.parameters &&
                        method.instructionList().any { it.isWebViewCall(proxy) }
                },
            ) { method ->
                method.addInstructions(
                    0,
                    """
                        invoke-static { ${proxy.register} }, $ARTICLE_BANNERS->${proxy.filter}(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object ${proxy.register}
                    """,
                )
            }
        }
        if (loads < proxies.size) throw PatchException("The Business Times WebView proxy methods not found")
    }
}
