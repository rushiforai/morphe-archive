/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats

import app.fakh.patches.shared.disableComponents
import app.fakh.patches.shared.disableFacebookAppEvents
import app.fakh.patches.shared.disableProviders
import app.fakh.patches.shared.facebookAppEventsPatch
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.spotistats.shared.Constants.COMPATIBILITY_SPOTISTATS
import app.fakh.patches.spotistats.shared.DartAot
import app.fakh.patches.spotistats.shared.exact
import app.fakh.patches.spotistats.shared.free
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** `ldr x2, [x27, #0x2d0]`: the empty string from the object pool (x27 is the pool pointer). */
private const val LOAD_EMPTY_STRING = 0xF9416B62.toInt()

private const val NOP = 0xD503201F.toInt()

/**
 * `SentryService._configure` sets `options.dsn` to the stats.fm Sentry URL. Dart's Sentry transport sends from
 * Dart, so no Java hook reaches it. An empty DSN is Sentry's own way to switch the SDK off while `init` still
 * completes, so the load of the URL becomes a load of `""`.
 */
private val SENTRY_DSN = listOf(
    free("9400015a", 0xFC000000), // SentrySampling.fromRemoteConfig
    exact("f85f83a1"),
    exact("91403362"), // add x2, PP, #0xc, lsl #12
    exact("f9426c42"), // ldr x2, [x2, #0x4d8]: the DSN string
    exact("f81e83a0"),
    free("97ffc5ca", 0xFC000000), // SentryOptions.dsn=
)

private const val DSN_ADD = 2
private const val DSN_LOAD = 3

private const val REVENEW_PLUGIN = "Lcom/revenew/flutter/sdk/RevenewFlutterSdkPlugin;"
private const val REVENEW_COMPANION = "Lcom/library/revenew/RevenewSDK\$Companion;"

private const val REVENEW_REMOTE_CONFIG = "Lcom/library/revenew/remoteconfig/RemoteConfig;"
private const val REMOTE_CONFIG_DEFAULTS = "Lapp/fakh/extension/spotistats/RemoteConfigDefaults;"

/** The two config downloads the Facebook SDK starts whenever its content provider initializes it. */
private val FACEBOOK_CONFIG_DOWNLOADS = mapOf(
    "Lcom/facebook/internal/FetchedAppSettingsManager;" to "getAppSettingsQueryResponse",
    "Lcom/facebook/internal/FetchedAppGateKeepersManager;" to "getAppGateKeepersQueryResponse",
)

private val analyticsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableFacebookAppEvents()
            manifest.disableProviders(
                "io.sentry.android.core.SentryPerformanceProvider",
                "io.sentry.ndk.SentryNdkPreloadProvider",
            )
            manifest.disableComponents(
                "receiver",
                "com.adjust.sdk.AdjustReferrerReceiver",
                "com.appsflyer.MultipleInstallBroadcastReceiver",
            )
        }
    }
}

@Suppress("unused")
val spotistatsDisableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off analytics and tracking (Firebase, Sentry, Revenew with AppsFlyer, Mixpanel, Rudderstack and its ad SDKs, and Facebook).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), analyticsManifestPatch, facebookAppEventsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Revenew starts AppsFlyer, Mixpanel, Rudderstack, Meta, Purchasely, AppLovin, IronSource and its own gateway
        // from this one call. Dart gets a success and the SDK never starts. Dart also waits for the event that says the
        // SDK's config is loaded; the plugin replays `lastConfigFinishedResult` to it when it starts listening.
        mutableClassDefBy(REVENEW_PLUGIN).methods.singleOrNull {
            it.name == "initializeSDK" && it.returnType == "V"
        }?.addInstructions(
            0,
            """
                move-object/from16 v1, p0
                const-string v0, "COMPLETED"
                iput-object v0, v1, $REVENEW_PLUGIN->lastConfigFinishedResult:Ljava/lang/String;
                iget-object v1, v1, $REVENEW_PLUGIN->configFinishedEventSink:Lio/flutter/plugin/common/EventChannel${'$'}EventSink;
                if-eqz v1, :reply
                invoke-interface { v1, v0 }, Lio/flutter/plugin/common/EventChannel${'$'}EventSink;->success(Ljava/lang/Object;)V
                :reply
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                move-object/from16 v1, p2
                invoke-interface { v1, v0 }, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void
            """,
        ) ?: throw PatchException("Revenew: initializeSDK not found.")

        // Without a started SDK these calls throw on every event, user property and logout. As no-ops they let the plugin
        // reply with its normal success. Calls with a callback keep throwing: nothing would ever answer them. So does
        // showPaywall, which must not report a paywall it did not show.
        val companion = mutableClassDefBy(REVENEW_COMPANION)
        val silenced = companion.methods.filter { method ->
            method.returnType == "V" && method.name != "showPaywall" &&
                method.parameterTypes.none { it.toString().startsWith("Lkotlin/jvm/functions/") } &&
                method.implementation?.instructions.orEmpty().any {
                    val called = (it as? ReferenceInstruction)?.reference as? MethodReference
                    called?.definingClass == REVENEW_COMPANION && called.name == "getInstance"
                }
        }
        silenced.forEach { it.addInstructions(0, "return-void") }
        val missing = setOf("setUserId", "trackEvent", "setAnalyticsUserProperty") - silenced.map { it.name }.toSet()
        if (missing.isNotEmpty()) throw PatchException("Revenew: $missing not found.")

        companion.methods.singleOrNull { it.name == "logoutUser" && it.returnType == "Z" }?.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        ) ?: throw PatchException("Revenew: logoutUser not found.")

        // The SDK only serves the remote config defaults once it has started, and an empty config leaves the app on the
        // login screen after a successful login.
        mutableClassDefBy(REVENEW_REMOTE_CONFIG).methods.singleOrNull {
            it.name == "setDefaults" && it.parameterTypes.singleOrNull()?.toString() == "Ljava/util/Map;"
        }?.addInstructions(0, "invoke-static/range { p1 .. p1 }, $REMOTE_CONFIG_DEFAULTS->save(Ljava/util/Map;)V")
            ?: throw PatchException("Revenew: setDefaults not found.")
        mutableClassDefBy(REVENEW_PLUGIN).methods.singleOrNull { it.name == "remoteConfigValues" }?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $REMOTE_CONFIG_DEFAULTS->values(Ljava/util/List;)Ljava/util/Map;
                move-result-object v0
                return-object v0
            """,
        ) ?: throw PatchException("Revenew: remoteConfigValues not found.")

        // An empty answer is what the SDK itself uses when a download fails. The SDK stays initialized, since sharing to
        // Facebook needs it.
        FACEBOOK_CONFIG_DOWNLOADS.forEach { (type, name) ->
            mutableClassDefBy(type).methods.singleOrNull { it.name == name }?.addInstructions(
                0,
                """
                    new-instance v0, Lorg/json/JSONObject;
                    invoke-direct { v0 }, Lorg/json/JSONObject;-><init>()V
                    return-object v0
                """,
            ) ?: throw PatchException("Facebook: $name not found.")
        }

        DartAot.edit { library ->
            val sites = library.find(SENTRY_DSN)
            if (sites.size != 1) throw PatchException("Expected 1 Sentry DSN load in libapp.so, found ${sites.size}")
            library.write(sites.single() + DSN_ADD * 4, NOP)
            library.write(sites.single() + DSN_LOAD * 4, LOAD_EMPTY_STRING)
        }
    }
}
