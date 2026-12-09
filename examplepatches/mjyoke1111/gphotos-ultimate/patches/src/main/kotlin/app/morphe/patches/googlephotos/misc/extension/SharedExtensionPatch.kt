/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/googlephotos/misc/extension/SharedExtensionPatch.kt
 */
package app.morphe.patches.googlephotos.misc.extension

import app.morphe.patches.googlephotos.misc.gms.HomeActivityOnCreateFingerprint
import app.morphe.patches.googlephotos.misc.gms.PhotosApplicationOnCreateFingerprint
import app.morphe.patches.shared.misc.extension.ExtensionHook
import app.morphe.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.asSequence
import org.w3c.dom.Element

private val diagnosticSharingPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val application = doc.getElementsByTagName("application").item(0) as Element

            val provider = doc.createElement("provider")
            provider.setAttribute("android:name", "app.morphe.extension.shared.diagnostics.DiagnosticProvider")
            provider.setAttribute("android:authorities", manifest.getAttribute("package") + ".morphe.diagnostics")
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            application.appendChild(provider)

            // GPHU: Register non-exported Full-Speed Background Network DataSync service & schedule boundary receiver.
            val service = doc.createElement("service")
            service.setAttribute("android:name", "app.morphe.extension.shared.patches.network.FullSpeedNetworkService")
            service.setAttribute("android:exported", "false")
            service.setAttribute("android:foregroundServiceType", "dataSync")
            application.appendChild(service)

            val receiver = doc.createElement("receiver")
            receiver.setAttribute("android:name", "app.morphe.extension.shared.patches.network.FullSpeedScheduleReceiver")
            receiver.setAttribute("android:exported", "false")
            application.appendChild(receiver)

            // Ensure standard non-dangerous network/foreground permissions exist without creating duplicates.
            val existingPerms = manifest.getElementsByTagName("uses-permission").asSequence()
                .map { (it as Element).getAttribute("android:name") }
                .toSet()
            for (perm in listOf(
                "android.permission.WAKE_LOCK",
                "android.permission.ACCESS_WIFI_STATE",
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_DATA_SYNC",
            )) {
                if (perm !in existingPerms) {
                    val usesPerm = doc.createElement("uses-permission")
                    usesPerm.setAttribute("android:name", perm)
                    manifest.appendChild(usesPerm)
                }
            }
        }
    }
}

private class PhotosApplicationInitHook : ExtensionHook(
    fingerprint = PhotosApplicationOnCreateFingerprint,
    insertIndexResolver = { 0 },
    contextRegisterResolver = { "p0" },
)

private class HomeActivityInitHook : ExtensionHook(
    fingerprint = HomeActivityOnCreateFingerprint,
    insertIndexResolver = { 0 },
    contextRegisterResolver = { "p0" },
)

internal val photosApplicationInitHook: ExtensionHook = PhotosApplicationInitHook()
internal val homeActivityInitHook: ExtensionHook = HomeActivityInitHook()

private val baseSharedExtensionPatch = sharedExtensionPatch(
    isYouTubeOrYouTubeMusic = false,
    photosApplicationInitHook,
    homeActivityInitHook,
)


val sharedExtensionPatch = bytecodePatch {
    dependsOn(baseSharedExtensionPatch, diagnosticSharingPatch)
}
