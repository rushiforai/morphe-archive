/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.fakh.patches.shared.disableProviders
import app.fakh.patches.shared.web.wrapWebClients
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The check every banner slot (page footer, in-page section and book list row) runs before it shows. It answers false
 * once the user has dismissed the ads, and each slot then collapses itself.
 */
private object BannerAllowedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/goodreads/kindle/application/MyApplication;",
            name = "getBannerAdImpressionCount",
        ),
    ),
)

/** The home feed's ad fetcher. The ads it stores are the only ones the feed inserts between updates. */
private object NewsfeedAdFetchFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/concurrent/CountDownLatch;", "I", "L"),
    filters = listOf(methodCall(definingClass = "Landroid/os/Looper;", name = "getMainLooper")),
    custom = { _, classDef -> classDef.type.startsWith("Lcom/goodreads/kindle/utils/ad/") },
)

/** The one request for Amazon DSP ads, used by every feed, shelf, search, book and review slot. */
private object AmazonDspFetchFingerprint : Fingerprint(
    strings = listOf("AdspBags_punt_safety_slots_empty"),
)

/** The start of the Amazon Publisher Services bidding SDK. */
private object AmazonBiddingInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "Landroid/content/Context;"),
    filters = listOf(methodCall(definingClass = "Lcom/amazon/device/ads/AdRegistration;")),
)

/** MobileAds.initialize, under its shortened name. Nothing waits for its callback. */
private object MobileAdsInitFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L"),
)

/** The Google Mobile Ads SDK starts itself from this provider, before Application.onCreate. */
private val adsProviderPatch = patch {
    execute {
        document("AndroidManifest.xml").use { it.disableProviders("com.google.android.gms.ads.MobileAdsInitProvider") }
    }
}

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes banner, feed, search, book page and web page ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Ads")
    dependsOn(adsProviderPatch)
    extendWith("extensions/extension.mpe")

    execute {
        BannerAllowedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        NewsfeedAdFetchFingerprint.method.addInstruction(0, "return-void")
        AmazonBiddingInitFingerprint.method.addInstruction(0, "return-void")
        MobileAdsInitFingerprint.method.addInstruction(0, "return-void")
        // The goodreads.com pages the app opens in a WebView carry the site's own ads.
        wrapWebClients(
            listOf("Lcom/goodreads/kindle/ui/fragments/WebViewFragment;"),
            "Lapp/fakh/extension/goodreads/WebAds;",
        )

        // Answers every request with the app's own error result, which leaves the slot empty.
        val fetch = AmazonDspFetchFingerprint.method
        val errorResult = fetch.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { it.name == "<init>" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Exception;") }
            ?.definingClass
            ?: throw PatchException("Goodreads: the error result of the Amazon DSP ad request was not found.")
        fetch.addInstructions(
            0,
            """
                new-instance v0, $errorResult
                new-instance v1, Ljava/lang/Exception;
                invoke-direct { v1 }, Ljava/lang/Exception;-><init>()V
                invoke-direct { v0, v1 }, $errorResult-><init>(Ljava/lang/Exception;)V
                return-object v0
            """,
        )
    }
}
