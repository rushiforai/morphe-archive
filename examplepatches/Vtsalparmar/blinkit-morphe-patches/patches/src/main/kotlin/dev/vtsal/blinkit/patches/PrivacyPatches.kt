package dev.vtsal.blinkit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document

private val blinkit = Compatibility(
    name = "Blinkit",
    packageName = "com.grofers.customerapp",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xF8CB46,
    targets = listOf(AppTarget(version = "18.44.0",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180440),
        isExperimental = false))
)
private const val SDK = "Lcom/appsflyer/internal/AFb1tSDK;"
private object OptOut : Fingerprint(definingClass = SDK, name = "setDisableAdvertisingIdentifiers",
    parameters = listOf("Z"), returnType = "V")
private object Initialize : Fingerprint(definingClass = SDK, name = "init",
    parameters = listOf("Ljava/lang/String;", "Lcom/appsflyer/AppsFlyerConversionListener;", "Landroid/content/Context;"),
    returnType = "Lcom/appsflyer/AppsFlyerLib;")

@Suppress("unused")
val advertisingPrivacyPatch = patch(
    name = "AppsFlyer advertising identifier opt-out",
    description = "Requests advertising identifier opt-out from AppsFlyer. Does not block all tracking.",
    default = false
) {
    compatibleWith(blinkit)
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "advertising_id") }
        val setter = OptOut.method
        val init = Initialize.method
        // Exact supplied APK has 4 and 13 registers, respectively.
        check(setter.parameterTypes.map { it.toString() } == listOf("Z") && setter.implementation?.registerCount == 4)
        check(init.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Lcom/appsflyer/AppsFlyerConversionListener;", "Landroid/content/Context;") && init.implementation?.registerCount == 13)
        setter.addInstructions(0, "const/4 p1, 0x1")
        init.addInstructions(0, """
            const/4 v0, 0x1
            invoke-virtual {p0, v0}, ${SDK}->setDisableAdvertisingIdentifiers(Z)V
        """.trimIndent())
    }
}


private const val PAYLOAD = "Lcom/blinkit/analytics/consumer/client/models/ClientEventPayload;"
private const val CLIENT = "Lcom/blinkit/analytics/consumer/client/a;"
private object AttributionNoMap : Fingerprint(definingClass = CLIENT, name = "c", parameters = listOf(PAYLOAD), returnType = "V")
private object AttributionWithMap : Fingerprint(definingClass = CLIENT, name = "d", parameters = listOf(PAYLOAD), returnType = "V")

@Suppress("unused")
val reduceNonessentialAnalytics = patch(
    name = "Reduce nonessential analytics",
    description = "Filters five nonessential AppsFlyer analytics events.",
    default = false
) {
    compatibleWith(blinkit)
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "analytics") }
        val methods = listOf(AttributionNoMap.method, AttributionWithMap.method)
        methods.forEach { m ->
            check(m.accessFlags == 1 && m.implementation?.registerCount == 5)
            check(m.parameterTypes.map { it.toString() } == listOf(PAYLOAD))
        }
        val checks = listOf("af_ad_view", "af_ad_click", "af_content_view", "af_list_view", "af_search").joinToString("\n") { event ->
            """
                const-string v1, "$event"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :skip_marketing
            """.trimIndent()
        }
        methods.forEach { m ->
            m.addInstructions(0, """
                if-eqz p1, :keep_event
                invoke-virtual {p1}, $PAYLOAD->d()Ljava/lang/String;
                move-result-object v0
                $checks
                goto :keep_event
                :skip_marketing
                return-void
                :keep_event
                nop
            """.trimIndent())
        }
    }
}
