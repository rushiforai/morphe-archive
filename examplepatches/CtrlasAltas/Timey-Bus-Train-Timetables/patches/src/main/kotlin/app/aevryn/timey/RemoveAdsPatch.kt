package app.aevryn.timey

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val ADS = "Lio/invertase/googlemobileads/"
private const val BANNER = "${ADS}ReactNativeGoogleMobileAdsBannerAdViewManager;"
private const val VIEW = "${ADS}common/ReactNativeAdView;"
private const val COMMON = "${ADS}ReactNativeGoogleMobileAdsCommon;"
private const val FULL = "${ADS}ReactNativeGoogleMobileAdsFullScreenAdModule;"
private const val NATIVE = "${ADS}ReactNativeGoogleMobileAdsNativeModule;"
private const val POOL = "${ADS}ReactNativeGoogleMobileAdsPoolModule;"
private const val INTERSTITIAL = "${ADS}ReactNativeGoogleMobileAdsInterstitialModule;"
private const val OPEN = "${ADS}ReactNativeGoogleMobileAdsAppOpenModule;"
private const val SLOTS = "${ADS}FullscreenRequestSlotTracker;"
private const val STRING = "Ljava/lang/String;"
private const val READABLE = "Lcom/facebook/react/bridge/ReadableMap;"
private const val WRITABLE = "Lcom/facebook/react/bridge/WritableMap;"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
private const val ARGUMENTS = "Lcom/facebook/react/bridge/Arguments;"
private const val RESPONSE = "Lcom/google/android/gms/ads/ResponseInfo;"

// Timey 4.4.3 v357 includes Hermes bytecode v98. Use an exact asset hash,
// not just a version number, because function offsets change between builds.
// Function #26225 (AdBanner) renders either AdMob or a first-party referral/ticket
// banner on ad load failure. Returning null suppresses both and their layout.
private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SHA256 = "49f2214c12c3544526d1ea885390dc42dc548c4c1f02f857f65a07ac2841e2c3"
private const val BUNDLE_SIZE = 12795208
private const val AD_BANNER_OFFSET = 0x88f45e

private fun ByteArray.hex(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }

private fun patchBannerComponent(original: ByteArray): ByteArray {
    check(original.size == BUNDLE_SIZE &&
        MessageDigest.getInstance("SHA-256").digest(original).hex() == BUNDLE_SHA256) {
        "Unexpected Hermes bundle. Use the original Timey 4.4.3 v357 ARM64 XAPK."
    }
    val start = AD_BANNER_OFFSET
    val originalPrefix = byteArrayOf(0x34, 0x19, 0x00, 0x40, 0x09, 0x05)
    check(original.copyOfRange(start, start + originalPrefix.size).contentEquals(originalPrefix)) {
        "Unexpected AdBanner function prefix."
    }
    val footer = original.size - 20
    check(MessageDigest.getInstance("SHA-1").digest(original.copyOfRange(0, footer))
        .contentEquals(original.copyOfRange(footer, original.size))) {
        "Invalid original Hermes footer."
    }
    // Same-size replacement for the first two instructions:
    // LoadConstNull r0; Ret r0; LoadConstNull r0 (unreachable alignment).
    // No offsets, function headers, translation strings or other code are altered.
    val patched = original.copyOf()
    byteArrayOf(0x94.toByte(), 0, 0x76, 0, 0x94.toByte(), 0).copyInto(patched, start)
    MessageDigest.getInstance("SHA-1")
        .digest(patched.copyOfRange(0, footer)).copyInto(patched, footer)
    return patched
}

private fun exact(owner: String, methodName: String, vararg args: String) = Fingerprint(
    definingClass = owner,
    name = methodName,
    returnType = "V",
    parameters = args.toList()
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks banner, house/referral promotions, native, interstitial and app-open advertising in Timey. Leaves rewarded ads and purchase checks unchanged.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Timey",
            packageName = "com.ntacticsoftware.rigapublictransport",
            apkFileType = ApkFileType.XAPK,
            targets = listOf(AppTarget(version = "4.4.3", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 357)))
        )
    )
    execute {
        // Resolve every fingerprint before modifying any method. Fail closed on a different APK.
        val banner = exact(BANNER, "requestAd", VIEW).method
        val fullLoad = exact(FULL, "load", "I", STRING, READABLE).method
        val fullShow = exact(FULL, "show", "I", STRING, READABLE, PROMISE).method
        val nativeLoad = exact(NATIVE, "load", STRING, READABLE, PROMISE).method
        val customLoad = exact(NATIVE, "loadCustomNative", STRING, READABLE, PROMISE).method
        val multiLoad = exact(NATIVE, "loadMultiFormat", STRING, READABLE, PROMISE).method
        val poolStart = exact(POOL, "poolStart", STRING, STRING, "D", STRING, "D", READABLE, PROMISE).method
        // Confirm expected register frame for the supplied Timey 4.4.3 binary.
        val expected = listOf(banner to 9, fullLoad to 12, fullShow to 13, nativeLoad to 5,
            customLoad to 12, multiLoad to 15, poolStart to 22)
        expected.forEach { (m, count) ->
            check(m.implementation?.registerCount == count) { "Unexpected register frame: ${m.definingClass}->${m.name}" }
        }

        // Validate the exact HBC asset before applying any modifications.
        val bundleFile = resourceFile(BUNDLE_PATH)
        val newBundle = patchBannerComponent(bundleFile.readBytes())

        // Hide the native banner view, and report normal no-fill only when the view has
        // received enough props to make a request. No SDK view or ad is created.
        banner.addInstructions(0, """
            const/16 v0, 0x8
            invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V
            invoke-virtual {p1}, $VIEW->isAdTornDown()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p1}, $VIEW->getUnitId()$STRING
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {p1}, $VIEW->getSizes()Ljava/util/List;
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {p1}, $VIEW->getRequest()Lcom/google/android/gms/ads/AdRequest;
            move-result-object v0
            if-eqz v0, :done
            const/4 v0, 0x3
            invoke-static {v0}, $COMMON->errorCodeToMap(I)$WRITABLE
            move-result-object v1
            const-string v0, "onAdFailedToLoad"
            invoke-virtual {p0, p1, v0, v1}, $BANNER->sendEvent($VIEW$STRING$WRITABLE)V
            :done
            return-void
        """)

        // The shared full-screen loader also serves rewarded formats. Only ordinary
        // interstitial and app-open instances take the no-fill branch.
        fullLoad.addInstructions(0, """
            instance-of v0, p0, $INTERSTITIAL
            if-nez v0, :block
            instance-of v0, p0, $OPEN
            if-eqz v0, :original
            :block
            iget-object v0, p0, $FULL->slots:$SLOTS
            invoke-virtual {v0, p1}, $SLOTS->beginLoad(I)I
            const/4 v4, 0x3
            invoke-static {v4}, $COMMON->errorCodeToMap(I)$WRITABLE
            move-result-object v4
            move-object v0, p0
            const-string v1, "error"
            move v2, p1
            move-object v3, p2
            const/4 v5, 0x0
            invoke-virtual/range {v0 .. v5}, $FULL->sendAdEvent(${STRING}I$STRING$WRITABLE$WRITABLE)V
            return-void
            :original
            nop
        """)
        // Defensive show guard, including an unexpected cached or adopted ad.
        // Settle the JS promise explicitly without granting rewards or faking impressions.
        fullShow.addInstructions(0, """
            instance-of v0, p0, $INTERSTITIAL
            if-nez v0, :block
            instance-of v0, p0, $OPEN
            if-eqz v0, :original
            :block
            const-string v0, "error-code-no-fill"
            const-string v1, "No ad available."
            invoke-interface {p4, v0, v1}, $PROMISE->reject($STRING$STRING)V
            return-void
            :original
            nop
        """)

        // Preserve the module's normal map-shaped promise rejection for native requests.
        listOf(nativeLoad, customLoad).forEach { m ->
            m.addInstructions(0, """
                const-string v0, "error-code-no-fill"
                const-string p1, "No ad available."
                const-string p2, "load"
                invoke-direct {p0, p3, v0, p1, p2}, $NATIVE->rejectCustomNative($PROMISE$STRING$STRING$STRING)V
                return-void
            """)
        }
        // Multi-format JS expects a resolved {format:"none",error:...}, not a rejection.
        multiLoad.addInstructions(0, """
            const/4 v0, 0x3
            invoke-static {v0}, $COMMON->errorCodeToMap(I)$WRITABLE
            move-result-object v0
            const/4 v1, 0x0
            invoke-direct {p0, v0, v1}, $NATIVE->multiFormatNoneResult($WRITABLE$RESPONSE)$WRITABLE
            move-result-object v0
            invoke-interface {p3, v0}, $PROMISE->resolve(Ljava/lang/Object;)V
            return-void
        """)

        // No preloaded ordinary full-screen ads. The pool's existing empty-generation
        // availability and poll behavior remains intact, including its rewarded branch.
        poolStart.addInstructions(0, """
            const-string v0, "interstitial"
            invoke-virtual {v0, p2}, $STRING->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :block
            const-string v0, "appOpen"
            invoke-virtual {v0, p2}, $STRING->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :original
            :block
            invoke-static {}, $ARGUMENTS->createMap()$WRITABLE
            move-result-object v0
            const-string v1, "started"
            const/4 v2, 0x0
            invoke-interface {v0, v1, v2}, $WRITABLE->putBoolean(${STRING}Z)V
            const-string v1, "effectiveBufferSize"
            invoke-interface {v0, v1, v2}, $WRITABLE->putInt(${STRING}I)V
            move-object/from16 v3, p9
            invoke-interface {v3, v0}, $PROMISE->resolve(Ljava/lang/Object;)V
            return-void
            :original
            nop
        """)
        // Write the narrowly targeted Hermes patch only after the DEX edits succeeded.
        bundleFile.writeBytes(newBundle)
    }
}
