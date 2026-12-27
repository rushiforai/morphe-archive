package app.morphe.patches.mapsautomotive

import app.morphe.patcher.patch.PatchException
import java.util.logging.Logger

// The one build of Google Maps for Android Automotive that these patches change. It is made for Android 12L
// (minSdk 32): R8 dropped the SDK checks up to API 32, so Maps' own code calls API 30 to 32 directly.
internal const val MAPS_VERSION = "26.11.300005.E"
private const val INPUT_VERSION_CODE = "1068917791"
private const val INPUT_MIN_SDK = "32"

// The patched app's package name, not Google's, so it installs next to phone Maps. The manifest patch renames Maps' own
// permissions, provider authorities and processes with it.
internal const val APP_PACKAGE_NAME = "app.morphe.android.apps.maps.automotive"

private val mapsBuildLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.MapsBuild")

// Only this APK is accepted, so a hook that finds nothing to change is an error.
internal fun requireMapsBuild(minSdk: String, versionCode: String) {
    if (minSdk != INPUT_MIN_SDK || versionCode != INPUT_VERSION_CODE) {
        throw PatchException(
            "Expected Google Maps for Android Automotive $MAPS_VERSION (version code $INPUT_VERSION_CODE, minSdk " +
                "$INPUT_MIN_SDK), found version code '$versionCode', minSdk '$minSdk'",
        )
    }
    mapsBuildLogger.info("Google Maps $MAPS_VERSION: the app's package name is $APP_PACKAGE_NAME")
}
