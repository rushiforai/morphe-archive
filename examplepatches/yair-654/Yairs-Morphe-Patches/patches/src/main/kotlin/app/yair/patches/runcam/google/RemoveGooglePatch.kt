package app.yair.patches.runcam.google

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getReference
import app.yair.patches.runcam.shared.Constants.COMPATIBILITY_RUNCAM
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** Code packages that are deleted from the app completely. */
private val REMOVED_PACKAGES = listOf(
    "Lcom/google/android/gms/", // Google Play Services
    "Lcom/google/firebase/", // Only used by Google Play Services
    "Lcom/pairip/", // Google Play license check
    "Lcom/lyokone/location/", // Unused location plugin, built on Google Play Services
    "Lcom/baseflow/geolocator/location/FusedLocationClient", // geolocator's Google location client
)

private val REMOVED_MANIFEST_ENTRIES = setOf(
    "com.google.android.gms.common.api.GoogleApiActivity",
    "com.google.android.gms.version",
    "com.pairip.licensecheck.LicenseActivity",
    "com.pairip.licensecheck.LicenseContentProvider",
    "com.lyokone.location.FlutterLocationService",
    "com.android.vending.CHECK_LICENSE",
    // Play Store delivery details: the app is no longer delivered by the Play Store.
    "com.android.vending.splits.required",
    "com.android.vending.splits",
    "com.android.vending.derived.apk.id",
    "com.android.stamp.source",
    "com.android.stamp.type",
    // Lets the app check whether Chrome is installed, for opening links in it. Links open in the user's own apps instead.
    "com.android.chrome",
    "com.google.android.apps.chrome",
)

@Suppress("unused")
val removeGooglePatch = patch(
    name = "Remove Google",
    description = "The original app checks its license through the Play Store every time it opens. Removes that check " +
        "and the built-in Google code. Required for a patched app to open.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUNCAM)

    execute {
        // 1. Don't start the unused "location" plugin, so its code can be deleted.
        RegisterPluginsFingerprint.method.apply {
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.NEW_INSTANCE &&
                    it.getReference<TypeReference>()?.type == "Lcom/lyokone/location/LocationPlugin;"
            }
            if (index < 0) throw PatchException("Location plugin registration not found")
            // new-instance LocationPlugin, invoke-direct <init>, invoke-interface PluginRegistry.add
            val next = instructions.subList(index + 1, index + 3).map { it.opcode }
            if (next != listOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_INTERFACE)) {
                throw PatchException("Unexpected plugin registration code: $next")
            }
            removeInstructions(index, 3)
        }

        // 2. geolocator: always use Android's own location code, never Google's.
        //    (The app only asks geolocator whether location is on, and the location patch answers that.)
        CreateLocationClientFingerprint.classDef.apply {
            methods.removeIf { it.name == "createLocationClient" || it.name == "isGooglePlayServicesAvailable" }
            addMethod(
                name = "createLocationClient",
                accessFlags = listOf(AccessFlags.PUBLIC),
                returnType = "Lcom/baseflow/geolocator/location/LocationClient;",
                parameters = listOf(
                    "Landroid/content/Context;",
                    "Z",
                    "Lcom/baseflow/geolocator/location/LocationOptions;",
                ),
                smali = """
                    new-instance v0, Lcom/baseflow/geolocator/location/LocationManagerClient;
                    invoke-direct { v0, p1, p3 }, Lcom/baseflow/geolocator/location/LocationManagerClient;-><init>(Landroid/content/Context;Lcom/baseflow/geolocator/location/LocationOptions;)V
                    return-object v0
                """,
            )
        }

        // 3. Delete the Google code itself.
        removeClasses { classDef -> REMOVED_PACKAGES.any { classDef.type.startsWith(it) } }

        // 4. Remove every Google and Play Store entry from the manifest.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements()
                .filter { it.attribute("android:name") in REMOVED_MANIFEST_ENTRIES }
                .toList()
                .forEach { it.remove() }
        }
    }
}
