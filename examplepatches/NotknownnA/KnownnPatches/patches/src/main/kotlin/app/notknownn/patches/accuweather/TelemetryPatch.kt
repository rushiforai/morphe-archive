package app.notknownn.patches.accuweather

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.notknownn.patches.accuweather.Constants.COMPATIBILITY_ACCUWEATHER

@Suppress("unused")
val accuTelemetryPatch = patch(
    name = "Reduce telemetry",
    description = "Reduces analytics and crash reporting.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ACCUWEATHER)

    execute {
        // Analytics facade .b(Object, Context)V - event-send facade. .locals 2; no register.
        val analyticsEvent = AnalyticsEventFingerprint.methodOrNull
            ?: throw PatchException("Could not find the AccuWeather analytics event facade (facade.b).")
        analyticsEvent.addInstructions(0, "return-void")

        // Analytics facade .i(Object, String)Z - user-property writer. Returns boolean, NOT void.
        // .locals 9, so v0 is valid. `false` matches the app's own "no analytics" path.
        val userProperty = UserPropertyFingerprint.methodOrNull
            ?: throw PatchException("Could not find the AccuWeather user-property writer (facade.i).")
        userProperty.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Crashlytics .c(Throwable)V - non-fatal sink. .locals 2; no register.
        // Never target the Crashlytics a() log path: its callers do not null-check.
        val nonFatalSink = NonFatalSinkFingerprint.methodOrNull
            ?: throw PatchException("Could not find the AccuWeather Crashlytics non-fatal sink (crashlytics.c).")
        nonFatalSink.addInstructions(0, "return-void")

        // Intentionally NOT touching DataTransport (no safe hook in this build) and NOT touching
        // the Crashlytics a() log path (it may return null and its callers dereference it
        // without a guard).

        // ------------------------------------------------------------------
        // Ketch consent (privacy surface bundled with the telemetry cleanup)
        // ------------------------------------------------------------------

        // Ketch manager .b() - the only factory that builds the Ketch v3 consent WebView.
        // Returning null suppresses the native "Privacy Promise" form; both callers null-check.
        val ketchFactory = KetchExperienceFactoryFingerprint.methodOrNull
            ?: throw PatchException("Could not find the Ketch consent factory (ketch manager .b).")
        ketchFactory.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )

        // The web app also loads its own Ketch tag inside the main WebView. The WebViewClient
        // (a9 on 21.2.1, z9 on 21.2.2) has no shouldInterceptRequest, so one is added that
        // answers ketchcdn.com requests with an empty response and defers everything else
        // to the superclass. Best effort: if the API cannot add the method, the native
        // suppression above still stands and this is skipped.
        val webViewClientClass = WebViewClientClassFingerprint.classDefOrNull
            ?: throw PatchException("Could not find the AccuWeather WebViewClient.")
        try {
            webViewClientClass.addMethod(
                name = "shouldInterceptRequest",
                accessFlags = listOf(com.android.tools.smali.dexlib2.AccessFlags.PUBLIC),
                returnType = "Landroid/webkit/WebResourceResponse;",
                parameters = listOf(
                    "Landroid/webkit/WebView;",
                    "Landroid/webkit/WebResourceRequest;"
                ),
                smali = """
                    invoke-interface {p2}, Landroid/webkit/WebResourceRequest;->getUrl()Landroid/net/Uri;
                    move-result-object v0
                    invoke-virtual {v0}, Landroid/net/Uri;->toString()Ljava/lang/String;
                    move-result-object v0
                    const-string v1, "ketchcdn.com"
                    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v0
                    if-eqz v0, :kp_not_ketch

                    new-instance v0, Landroid/webkit/WebResourceResponse;
                    const-string v1, "text/plain"
                    const-string v2, "utf-8"
                    const/4 v3, 0x0
                    invoke-direct {v0, v1, v2, v3}, Landroid/webkit/WebResourceResponse;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/io/InputStream;)V
                    return-object v0

                    :kp_not_ketch
                    invoke-super {p0, p1, p2}, Landroid/webkit/WebViewClient;->shouldInterceptRequest(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;
                    move-result-object v0
                    return-object v0
                """
            )
        } catch (e: Exception) {
            // Do not fail the whole telemetry patch because of the optional web-side hook.
        }
    }
}
