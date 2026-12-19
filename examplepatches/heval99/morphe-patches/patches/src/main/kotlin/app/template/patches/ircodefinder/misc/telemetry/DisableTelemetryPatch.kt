package app.template.patches.ircodefinder.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_IR_CODE_FINDER
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags

// AppMetrica's public entry points keep their names (they are the SDK's published API).
private const val APPMETRICA = "Lio/appmetrica/analytics/AppMetrica;"
private const val APPMETRICA_LIBRARY_ADAPTER = "Lio/appmetrica/analytics/AppMetricaLibraryAdapter;"

/**
 * IrCode Finder sends Firebase Analytics, Crashlytics and Sessions data, and the Yandex ads SDK
 * activates AppMetrica (anonymous session tracking and its own events) through AppMetrica's
 * library adapter. The Firebase manifest switches are applied where the SDKs read them, and the
 * AppMetrica activations return at once. Firebase Messaging, the Yandex ads SDK itself, billing and
 * Play Integrity are not touched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_IR_CODE_FINDER)

    execute {
        // 1. Firebase Analytics, Crashlytics, Sessions and ad-ID collection off, as the manifest
        // switches would set them (no Performance Monitoring in the build). R8 stripped the
        // Crashlytics arbiter's log line; its key holder has the only synchronized ()Z getter.
        forceFirebaseManifestSwitches(
            app = "IrCode Finder",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. AppMetrica: both AppMetricaLibraryAdapter.activate overloads (the Yandex ads SDK's
        // anonymous activation with session auto-tracking), the adapter's reportEvent and
        // AppMetrica.activate return at once. All are public static void, so callers see no
        // difference; the adapter's own failure path also just returns.
        val targets = listOf(
            APPMETRICA_LIBRARY_ADAPTER to "activate",
            APPMETRICA_LIBRARY_ADAPTER to "reportEvent",
            APPMETRICA to "activate",
        )
        for ((type, name) in targets) {
            val methods = mutableClassDefBy(type).methods.filter {
                it.name == name && it.returnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
            }
            if (methods.isEmpty()) throw PatchException("Disable telemetry: no static void $type.$name")
            methods.forEach { it.returnEarly() }
        }
    }
}
