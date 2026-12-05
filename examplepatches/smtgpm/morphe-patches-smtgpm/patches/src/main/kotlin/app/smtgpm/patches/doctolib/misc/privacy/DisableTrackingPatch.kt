/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.smtgpm.patches.doctolib.shared.Constants.COMPATIBILITY_DOCTOLIB
import app.smtgpm.patches.doctolib.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.doctolib.shared.enableNetworkHook
import app.smtgpm.patches.doctolib.shared.networkHooksPatch
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
private const val STUBS = "Lapp/smtgpm/extension/doctolib/ReactNativeStubs;"

/** Components that start an SDK by themselves when the app process starts. */
private val TRACKER_COMPONENTS = setOf(
    "com.adjust.sdk.AdjustReferrerReceiver",
    "com.adjust.sdk.SystemLifecycleContentProvider",
    "com.datadog.android.rum.DdRumContentProvider",
    "app.screeb.sdk.ScreebInitProvider",
    "io.sentry.android.core.SentryInitProvider",
    "io.sentry.android.core.SentryPerformanceProvider",
    "io.sentry.ndk.SentryNdkPreloadProvider",
)

/** Without these the advertising ID reads as zeros. */
private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

private val disableTrackingManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            if (manifest.getAttribute("package") != PACKAGE_NAME) {
                throw PatchException("Unexpected package ${manifest.getAttribute("package")}")
            }

            listOf("provider", "receiver").forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                (0 until nodes.length).map { nodes.item(it) as Element }
                    .filter { it.getAttribute("android:name") in TRACKER_COMPONENTS }
                    .forEach { it.parentNode.removeChild(it) }
            }

            val permissions = document.getElementsByTagName("uses-permission")
            (0 until permissions.length).map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

/** Register of the last parameter, a Promise (p0 is `this`; long and double take two). */
private fun MutableMethod.promiseRegister(): String {
    val before = parameterTypes.dropLast(1).map { it.toString() }
        .sumOf { type: String -> if (type == "J" || type == "D") 2 else 1 }
    return "p${before + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1}"
}

/** The method resolves its promise with null and returns, so the JS side never waits on it. */
private fun MutableMethod.resolveAndReturn() {
    val register = promiseRegister()
    addInstructions(
        0,
        """
            invoke-static/range { $register .. $register }, $STUBS->resolveNull(Ljava/lang/Object;)V
            return-void
        """,
    )
}

private fun MutableMethod.isPromiseMethod() =
    returnType == "V" && parameterTypes.lastOrNull()?.toString() == PROMISE &&
        AccessFlags.PUBLIC.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags) &&
        implementation != null

private fun BytecodePatchContext.stubPromiseMethods(type: String, names: Set<String>? = null) {
    val methods = mutableClassDefBy(type).methods
        .filter { it.isPromiseMethod() && (names == null || it.name in names) }
    if (names != null && methods.map { it.name }.toSet() != names) {
        throw PatchException("$type: expected $names, found ${methods.map { it.name }}")
    }
    if (methods.isEmpty()) throw PatchException("$type: no promise method found")
    methods.forEach { it.resolveAndReturn() }
}

/**
 * Turns off the analytics, monitoring and marketing SDKs. Doctolib starts all of them from its
 * JavaScript code, through their React Native modules:
 *
 * - Adjust (install and marketing attribution): `Adjust.initSdk` returns at once.
 * - Datadog RUM (sessions, screens, taps, network calls, user info): `DdSdk.initialize` resolves
 *   without starting the SDK; the other Datadog modules then talk to its no-op monitors.
 * - Sentry (crashes, performance traces, session replay): every promise method of
 *   `RNSentryModule` resolves with null, `initNativeSdk` and `captureEnvelope` (which sends the
 *   JS side's events) included.
 * - Screeb (in-app surveys, event tracking and session replay): every promise method of its
 *   module resolves with null.
 *
 * - Doctolib's own analytics: the JavaScript code posts its events (screens, search and booking
 *   funnel steps...) to events-logs.doctolib.* and metrics to metrics.doctolib.*. These requests,
 *   and any request of the JavaScript code to the SDKs above, get an empty 204 answer.
 *
 * The providers and receivers these SDKs use to start with the process are removed, and so are
 * the advertising ID permissions. Firebase Cloud Messaging (appointment notifications) and Didomi
 * (the consent screen, see "Refuse cookies and consent") are left alone; the app has no Firebase Analytics.
 */
@Suppress("unused")
val disableTrackingPatch = bytecodePatch(
    name = "Disable analytics and tracking",
    description = "Turns off Adjust, Datadog, Sentry, Screeb and Doctolib's own analytics, " +
        "and hides the advertising ID.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOCTOLIB)

    dependsOn(disableTrackingManifestPatch, networkHooksPatch)

    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefBy("Lcom/adjust/sdk/Adjust;").methods
            .firstOrNull { it.name == "initSdk" && it.parameterTypes.size == 1 }
            ?.addInstructions(0, "return-void")
            ?: throw PatchException("Adjust.initSdk not found")

        stubPromiseMethods("Lcom/datadog/reactnative/DdSdk;", setOf("initialize"))
        stubPromiseMethods("Lio/sentry/react/RNSentryModule;")
        stubPromiseMethods("Lapp/screeb/reactnative/ScreebReactNativeModule;")

        enableNetworkHook("blockTracking")
    }
}
