package app.template.patches.smartwod.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTWOD
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

// SmartWOD Timer is React Native + Hermes. Ads are Google Mobile Ads only, driven from JS through
// the react-native-google-mobile-ads native modules. R8 renames the Google Mobile Ads SDK classes
// (1.48.x), but React Native finds the @ReactMethod classes and methods reflectively, so their
// names are kept. The patch therefore works on that module surface and the SDK is never reached:
// initialize() resolves without starting it, every load reports a failed load the way the library
// itself reports one, and every show / inspector call settles its promise (a bare return would
// leave the JS awaiting forever). The UMP consent module is left untouched.
private fun Method.locals(): Int =
    implementation!!.registerCount - parameterTypes.size -
        (if ((accessFlags and AccessFlags.STATIC.value) != 0) 0 else 1)

private const val ERROR_CODE = "ads-disabled"
private const val ERROR_MESSAGE = "Ads are disabled."

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads."
) {
    compatibleWith(COMPATIBILITY_SMARTWOD)

    execute {
        // 1. JS mobileAds().initialize() resolves with an empty adapter list instead of starting
        //    the SDK, so any JS awaiting it carries on.
        RnMobileAdsInitializeFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;
                move-result-object v0
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        // 2. The module's other methods forward to MobileAds statics, which throw when the SDK
        //    never initialized: the three fire-and-forget ones return, the two with a promise
        //    settle it.
        RnSetAppMutedFingerprint.method.returnEarly()
        RnSetAppVolumeFingerprint.method.returnEarly()
        RnOpenDebugMenuFingerprint.method.returnEarly()
        RnSetRequestConfigurationFingerprint.method.addInstructionsChecked(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )
        val inspectorLocals = RnOpenAdInspectorFingerprint.method.locals()
        if (inspectorLocals < 2) {
            throw PatchException("openAdInspector has $inspectorLocals locals, the reject hook needs 2")
        }
        RnOpenAdInspectorFingerprint.method.addInstructionsChecked(
            0,
            """
                const-string v0, "$ERROR_CODE"
                const-string v1, "$ERROR_MESSAGE"
                invoke-interface {p1, v0, v1}, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )

        // 3. Interstitial, app open, rewarded and rewarded interstitial: every xxxLoad / xxxShow
        //    @ReactMethod forwards to the shared base class load / show.
        //    load() sends the library's own "error" ad event (what it sends when there is no
        //    current activity), so the JS side sees a failed load and never tries to show.
        val fullScreen = RnFullScreenLoadFingerprint.classDef
        val sendAdEvent = fullScreen.methods.singleOrNull {
            it.implementation != null && it.returnType == "V" &&
                (it.accessFlags and AccessFlags.PRIVATE.value) != 0 &&
                it.parameterTypes.map(CharSequence::toString) == listOf(
                "Ljava/lang/String;", "I", "Ljava/lang/String;",
                "Lcom/facebook/react/bridge/WritableMap;", "Lcom/facebook/react/bridge/WritableMap;",
            )
        } ?: throw PatchException("FullScreen module: private sendAdEvent(String, int, String, WritableMap, WritableMap) not found")
        // The injected code writes v0..v6 and v1 is the invoke-direct/range base: those must all be
        // locals, never the parameter registers.
        val loadMethod = RnFullScreenLoadFingerprint.method
        val loadLocals = loadMethod.locals()
        if (loadLocals < 7) {
            throw PatchException("FullScreen load has $loadLocals locals, the error-event hook needs 7")
        }
        loadMethod.addInstructionsChecked(
            0,
            """
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()Lcom/facebook/react/bridge/WritableMap;
                move-result-object v5
                const-string v0, "code"
                const-string v1, "$ERROR_CODE"
                invoke-interface {v5, v0, v1}, Lcom/facebook/react/bridge/WritableMap;->putString(Ljava/lang/String;Ljava/lang/String;)V
                const-string v0, "message"
                const-string v1, "$ERROR_MESSAGE"
                invoke-interface {v5, v0, v1}, Lcom/facebook/react/bridge/WritableMap;->putString(Ljava/lang/String;Ljava/lang/String;)V
                const-string v2, "error"
                const/4 v6, 0x0
                move-object v1, p0
                move v3, p1
                move-object v4, p2
                invoke-direct/range {v1 .. v6}, ${fullScreen.type}->${sendAdEvent.name}(Ljava/lang/String;ILjava/lang/String;Lcom/facebook/react/bridge/WritableMap;Lcom/facebook/react/bridge/WritableMap;)V
                return-void
            """,
        )
        RnFullScreenShowFingerprint.method.addInstructionsChecked(
            0,
            """
                const-string v0, "$ERROR_CODE"
                const-string v1, "$ERROR_MESSAGE"
                invoke-interface {p4, v0, v1}, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )

        // 4. Native ads: reject the load promise (this method has a single free register, so the
        //    two dead parameter registers carry the strings; nothing reads them afterwards).
        RnNativeAdLoadFingerprint.method.addInstructionsChecked(
            0,
            """
                const-string p1, "$ERROR_CODE"
                const-string p2, "$ERROR_MESSAGE"
                invoke-interface {p3, p1, p2}, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )

        // 5. Banner ads: no request is ever sent, so no onAdLoaded reaches JS and the banner
        //    stays empty.
        RnBannerRequestAdFingerprint.method.returnEarly()
    }
}
