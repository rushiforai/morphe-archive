/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val SAPI_CONFIG =
    "Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;"

internal object VideoKitAdsConfigFingerprint : Fingerprint(
    definingClass = "Lcom/vzmedia/android/videokit/config/VideoKitAdsConfig;",
    name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z"),
    returnType = "V",
)

internal object AdsOptOutFingerprint : Fingerprint(
    definingClass = SAPI_CONFIG,
    name = "isAdsOptOut",
    parameters = emptyList(),
    returnType = "Z",
)

internal object AdBreaksEndpointFingerprint : Fingerprint(
    definingClass = SAPI_CONFIG,
    name = "getThunderballAdbreaksEndpoint",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
)

internal object AdsEndpointFingerprint : Fingerprint(
    definingClass = SAPI_CONFIG,
    name = "getThunderballAdsEndpoint",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
)

internal const val FINANCE = "Lcom/yahoo/mobile/client/android/finance/"
internal const val NEWS_COMPOSE = "${FINANCE}home/news/compose/"
internal const val NEWS_MODEL = "${FINANCE}home/news/model/"
internal const val INCEPTION_COMPOSE = "${FINANCE}inception/ads/compose/"
internal const val INCEPTION = "${FINANCE}inception/ads/"
internal const val PENCIL_AD = "${FINANCE}home/ad/compose/"
internal const val HOME_AD = "${FINANCE}home/ad/"
internal const val COMPOSABLE_LAMBDA = "Landroidx/compose/runtime/internal/"
internal const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"
internal const val SM_UI = "Lcom/oath/mobile/ads/sponsoredmoments/ui/"
internal const val STREAM_AD_MODELS = "${FINANCE}ads/model/"
internal const val QUOTE_MODEL = "${FINANCE}quote/model/"
internal const val QUOTE_TAB_ELEMENT = "${QUOTE_MODEL}QuoteTabElement;"

/** 45.0f and 12.0f as float bits. */
internal const val HEADER_SPACER = 0x42340000
internal const val TIGHT_SPACER = 0x41400000

// The header's class is j in 26.24.0 and n in 26.24.1, so any class directly in
// home/news/compose fits.
internal object MostActivesHeaderFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        NEWS_COMPOSE.let { classDef.type.startsWith(it) && classDef.type.indexOf('/', it.length) < 0 } &&
            method.implementation?.instructions?.any {
                it.opcode == Opcode.CONST_HIGH16 && (it as NarrowLiteralInstruction).narrowLiteral == HEADER_SPACER
            } == true
    },
)
