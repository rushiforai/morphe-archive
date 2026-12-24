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
import org.w3c.dom.Element

private val diagnosticSharingPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val application = doc.getElementsByTagName("application").item(0) as Element

            fun ensurePermission(permissionName: String) {
                val existing = manifest.getElementsByTagName("uses-permission")
                for (i in 0 until existing.length) {
                    val el = existing.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") == permissionName) return
                }
                manifest.appendChild(doc.createElement("uses-permission").apply {
                    setAttribute("android:name", permissionName)
                })
            }

            ensurePermission("android.permission.FOREGROUND_SERVICE")
            ensurePermission("android.permission.FOREGROUND_SERVICE_DATA_SYNC")

            val provider = doc.createElement("provider")
            provider.setAttribute("android:name", "app.morphe.extension.shared.diagnostics.DiagnosticProvider")
            provider.setAttribute("android:authorities", manifest.getAttribute("package") + ".morphe.diagnostics")
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            application.appendChild(provider)

            fun ensureService(serviceClass: String, block: Element.() -> Unit) {
                val existingServices = application.getElementsByTagName("service")
                for (i in 0 until existingServices.length) {
                    val el = existingServices.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") == serviceClass) return
                }
                val service = doc.createElement("service")
                service.setAttribute("android:name", serviceClass)
                service.setAttribute("android:exported", "false")
                service.block()
                application.appendChild(service)
            }

            ensureService("app.morphe.extension.shared.patches.toolkit.ExportForegroundService") {
                setAttribute("android:foregroundServiceType", "dataSync")
            }
            ensureService("app.morphe.extension.shared.patches.toolkit.SafeOffloadJobService") {
                setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            }

            // Switch InternalActivity from Theme.Photos.Deprecated.ActionBar to Theme.Photos
            // (matching SettingsActivityV2) so it never inflates an empty 56dp ActionBar above
            // MorpheSettingsScreen's top bar.
            val activities = application.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "com.google.android.apps.photos.settings.InternalActivity") {
                    el.setAttribute("android:theme", "@style/Theme.Photos")
                    break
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
