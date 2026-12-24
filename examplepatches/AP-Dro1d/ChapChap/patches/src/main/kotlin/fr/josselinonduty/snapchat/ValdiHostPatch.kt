package fr.josselinonduty.snapchat

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import fr.josselinonduty.snapchat.core.spoofSignaturePatch
import java.io.File
import java.util.Base64

/**
 * Adds the compiled ChapChap Valdi host module asset (valdi/chapchap_host) to the patched APK
 * under assets/chapchap_nav_probe.valdimodule so Snapchat's own Valdi runtime resolves
 * SnapHostRoot@chapchap_nav_probe/src/HostRoot for in-host subscreen routing.
 */
val chapchapValdiHostPatch = resourcePatch(
    "ChapChap Valdi host routing",
    "Safe: Adds the compiled ChapChap Valdi module asset for in-host Valdi subscreen navigation",
    true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch)

    execute {
        // Ensure the resource workspace is decoded/bookkept before adding a new root asset.
        app.morphe.patcher.patch.resourceXml("AndroidManifest.xml").use { }
        val coderField = ResourcePatchContext::class.java.getDeclaredField("resourceCoder")
        coderField.isAccessible = true
        val coder = coderField.get(this)
        val rootField = coder.javaClass.getDeclaredField("otherResourcesRootDirectory")
        rootField.isAccessible = true
        val otherRoot = rootField.get(coder) as File
        val dest = File(otherRoot, ValdiHostAssets.HOST_MODULE_ASSET)
        dest.parentFile?.mkdirs()
        val bytes = Base64.getDecoder().decode(ValdiHostAssets.HOST_MODULE_B64)
        dest.writeBytes(bytes)
        println("ChapChapValdiHost: injected ${ValdiHostAssets.HOST_MODULE_ASSET} (${bytes.size} bytes) -> $dest exists=${dest.exists()}")
    }
}
