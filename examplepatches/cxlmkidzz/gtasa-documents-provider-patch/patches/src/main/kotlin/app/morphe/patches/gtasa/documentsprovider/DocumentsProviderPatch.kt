package app.morphe.patches.gtasa.documentsprovider

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val PROVIDER_CLASS =
    "app.morphe.extension.gtasa.documentsprovider.AppDataDocumentsProvider"

private val documentsProviderManifestPatch = resourcePatch {
    execute {
        val packageName = packageMetadata.packageName
        val authority = "$packageName.documents"

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("<application> not found in AndroidManifest.xml")

            // Prevent duplicate provider entries when re-patching an already-patched APK.
            val existingProviders = application.getElementsByTagName("provider")
            for (i in 0 until existingProviders.length) {
                val existing = existingProviders.item(i) as? Element ?: continue
                if (existing.getAttribute("android:name") == PROVIDER_CLASS ||
                    existing.getAttribute("android:authorities") == authority
                ) {
                    return@use
                }
            }

            val action = document.createElement("action").apply {
                setAttribute("android:name", "android.content.action.DOCUMENTS_PROVIDER")
            }

            val intentFilter = document.createElement("intent-filter").apply {
                appendChild(action)
            }

            val provider = document.createElement("provider").apply {
                setAttribute("android:name", PROVIDER_CLASS)
                setAttribute("android:authorities", authority)
                setAttribute("android:exported", "true")
                setAttribute("android:grantUriPermissions", "true")
                setAttribute("android:permission", "android.permission.MANAGE_DOCUMENTS")
                appendChild(intentFilter)
            }

            application.appendChild(provider)
        }
    }
}

@Suppress("unused")
val documentsProviderPatch = bytecodePatch(
    name = "Add documents provider",
    description = "Adds a documents provider so GTA: San Andreas data, OBB, and private app folders can be accessed from the system file manager.",
    default = true,
) {
    // Classic GTA: San Andreas package name.
    // For Definitive Edition, swap packageName to "com.rockstargames.gtasa.de" and name to "GTA: SA – Definitive".
    // Or remove compatibleWith(...) entirely to use this patch on any APK package.
    compatibleWith(
        Compatibility(
            packageName = "com.rockstargames.gtasa",
            name = "GTA: San Andreas",
        )
    )

    dependsOn(documentsProviderManifestPatch)

    extendWith("extensions/gtasa/documentsprovider.mpe")
}
