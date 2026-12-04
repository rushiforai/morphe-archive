// Originally ported from xob0t/morphe-patches (GPLv3), app/privacy/patches/analytics/DisableAppsFlyerPatch.kt
// (manifest-only install-referrer disable). Extended with a bytecode patch after a capability-based
// dexdump sweep of the already-shipped ru.ozon.app.android / ru.ozon.fintech.finance APKs found
// AppsFlyer's obfuscated internal implementation (`com.appsflyer.internal.AFxxxSDK`, confirmed live:
// Ozon's own first-party `AppsFlyerConversionStorageImpl` calls `AppsFlyerLib.start()`/`.init()`
// directly in code, with no manifest dependency) still making live calls to `ConnectivityManager`
// (network-transport fingerprinting) and the advertising-ID API. The manifest-only version of this
// patch disables AppsFlyer's install-referrer `BroadcastReceiver`/`ContentProvider` entries only — a
// vestigial signal in the modern (v6+) AppsFlyer SDK, which initializes and starts its full
// attribution/tracking/device-fingerprinting pipeline via a direct code call that has nothing to do
// with the manifest. That left the actual tracker running by default in every app using it.
package app.privacy.patches.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.analytics.jl4ctuk.DISABLE_ANALYTICS_COMPATIBILITY
import app.shared.*
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import java.util.logging.Logger

private const val APPS_FLYER_LIB_CLASS = "Lcom/appsflyer/AppsFlyerLib;"
private const val CONTEXT_CLASS = "Landroid/content/Context;"
private const val STRING_CLASS = "Ljava/lang/String;"
private const val REQUEST_LISTENER_CLASS = "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"

private val logger = Logger.getLogger("DisableAppsFlyer")

private val disableAppsFlyerManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.childrenNamed("application").single()

            manifest.removeChildren(
                manifest.childrenNamed("uses-permission")
                    .filter { it.getAttribute("android:name") == "com.appsflyer.referrer.INSTALL_PROVIDER" },
            )

            val disabledComponents = application.disableComponentsByPrefix(
                "com.appsflyer.",
            )

            println("Disable AppsFlyer: disabled $disabledComponents manifest components.")
        }
    }
}

@Suppress("unused")
val disableAppsFlyerPatch = bytecodePatch(
    name = "Disable AppsFlyer",
    description = "Disables legacy AppsFlyer SDK start() and install-referrer entry points. " +
        "For the fingerprinted AppsFlyer 7 build in Yandex Maps 31.1.5, forces the SDK stopped state " +
        "while preserving initialization, session state and the original request error callbacks. Experimental.",
    default = false,
) {
    compatibleWith(*DISABLE_ANALYTICS_COMPATIBILITY)

    dependsOn(disableAppsFlyerManifestPatch)

    execute {
        if (packageMetadata.packageName == "ru.yandex.yandexmaps" &&
            packageMetadata.versionName == "31.1.5" && packageMetadata.versionCode == "739740290") {
            // Both v7 start overloads perform session/listener work. Do not stub
            // them or init(). The SDK already implements a stopped request path
            // which calls listener.onError(11, ...) before rejecting tracking.
            val originals = mapsAppsFlyer7Profile.map { spec ->
                val classDef = classDefByOrNull(spec.descriptor.substringBefore("->"))
                    ?: throw PatchException("AppsFlyer 7 profile class is missing")
                val method = classDef.methods.singleOrNull { ReferenceUtil.getMethodDescriptor(it) == spec.descriptor }
                    ?: throw PatchException("AppsFlyer 7 profile method is missing or ambiguous")
                method.verifyAppsFlyer7Fingerprint(spec)
                classDef to method
            }
            val (stateClass, stateGetter) = originals.first()
            val edit = stateGetter.prepareStoppedStateReturn(mapsAppsFlyer7Profile.first())
            mutableClassDefBy(stateClass).methods.single {
                ReferenceUtil.getMethodDescriptor(it) == mapsAppsFlyer7Profile.first().descriptor
            }.applyStoppedStateReturn(edit)
            logger.info("AppsFlyer 7: forced exact Maps stopped-state return; init/start/listener paths preserved")
            return@execute
        }
        // AppsFlyerLib itself is the SDK's public abstract facade (every method has
        // `code: (none)`); the real implementation is a single obfuscated subclass
        // whose short name is unstable across SDK versions/builds (confirmed
        // `AFb1tSDK` in ru.ozon.app.android — matched here by inheritance instead).
        // Confirmed by dexdump: both start(Context) and start(Context, String)
        // delegate to start(Context, String, AppsFlyerRequestListener) — the single
        // choke point every activation path funnels through.
        val startMethods = mutableListOf<MutableMethod>()
        var sdkFacadeFound = false
        classDefForEach { classDef ->
            if (classDef.type == APPS_FLYER_LIB_CLASS) sdkFacadeFound = true
            if (classDef.superclass != APPS_FLYER_LIB_CLASS) return@classDefForEach

            val candidates = classDef.methods.filter { method ->
                method.name == "start" &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 3 &&
                    method.parameterTypes[0].toString() == CONTEXT_CLASS &&
                    method.parameterTypes[1].toString() == STRING_CLASS &&
                    method.parameterTypes[2].toString() == REQUEST_LISTENER_CLASS &&
                    method.implementation != null
            }
            val mutableMethods = mutableClassDefBy(classDef).methods
            candidates.forEach { target ->
                startMethods += mutableMethods.first { method ->
                    method.name == target.name && method.parameterTypes == target.parameterTypes
                }
            }
        }

        when (startMethods.size) {
            0 -> {
                if (sdkFacadeFound) throw PatchException(
                    "AppsFlyer facade is present but its expected start implementation is missing; unsupported SDK shape",
                )
                logger.info("AppsFlyer: SDK not present — nothing to disable")
            }
            1 -> {
                startMethods.single().addInstructions(0, "return-void")
                logger.info("AppsFlyer: disabled SDK start() choke point")
            }
            else -> throw PatchException(
                "Disable AppsFlyer: expected one start(Context, String, " +
                    "AppsFlyerRequestListener) implementation, found ${startMethods.size}",
            )
        }
    }
}
