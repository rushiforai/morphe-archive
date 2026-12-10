package app.morphe.patches.miuinotes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val MICLOUD_SDK = "micloud-sdk"

// Dois bloqueios de manifest em aparelho que não é MIUI/HyperOS:
//  - <uses-library micloud-sdk/> sem required="false": o PackageManager recusa a instalação
//    (INSTALL_FAILED_MISSING_SHARED_LIBRARY), pois essa lib só existe no firmware Xiaomi.
//  - android:backupAgent = NoteBackupAgent, que estende miui.app.backup.FullBackupAgent (ausente).
//    Sem o atributo o agente nunca é carregado e o app não cai durante um backup do sistema.
private val miuiNotesManifestPatch = resourcePatch(
    description = "Makes micloud-sdk optional and drops the MIUI-only backup agent from the manifest.",
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val libraries = doc.getElementsByTagName("uses-library")
            var found = false
            for (i in 0 until libraries.length) {
                val library = libraries.item(i) as? Element ?: continue
                if (library.getAttribute("android:name") == MICLOUD_SDK) {
                    library.setAttribute("android:required", "false")
                    found = true
                }
            }
            if (!found) {
                throw PatchException("<uses-library $MICLOUD_SDK> not found (app version other than 3.3.2.3?)")
            }

            val application = doc.getElementsByTagName("application").item(0) as Element
            application.removeAttribute("android:backupAgent")
        }
    }
}

@Suppress("unused")
val miuiNotesNonMiuiSupportPatch = bytecodePatch(
    name = "Non-MIUI support",
    description = "Lets Xiaomi Notes install and run on non-Xiaomi phones by including the missing Xiaomi system pieces it expects.",
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    dependsOn(miuiNotesManifestPatch)
    extendWith("extensions/extension.mpe")

    // Sem bytecode a alterar: o trabalho está nas classes miui.* da extensão (ver
    // extensions/extension/src/main/java/miui) e no manifest acima.
    execute {}
}
