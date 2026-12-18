package app.morphe.patches.happymod

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

// Componentes declarados com android:exported="true" sem precisar: qualquer outro app do
// aparelho podia iniciá-los ou mandar intents para eles.
//  - WorkService: serviço de "statistics" da lib de torrent.
//  - SharedMainProcessService: serviço do FileDownloader, usado só pelo próprio app.
//  - EngineBroadcastReceiver: só precisa do BOOT_COMPLETED, que o sistema entrega mesmo
//    com exported="false".
private val OVER_EXPORTED = listOf(
    "service" to "btdownload.services.statistics.WorkService",
    "service" to "com.liulishuo.filedownloader.services.FileDownloadService\$SharedMainProcessService",
    "receiver" to "btdownload.services.EngineBroadcastReceiver",
)

// Permissão legada do launcher que dá leitura das configurações da tela inicial.
private val UNNEEDED_PERMISSIONS = setOf(
    "com.android.launcher.permission.READ_SETTINGS",
)

@Suppress("unused")
val happyModPrivacyHardeningPatch = resourcePatch(
    name = "HappyMod Privacy Hardening",
    description = "Disables adb backup of app data, un-exports the services and receiver that other apps " +
        "could start, and drops a legacy launcher-settings permission.",
) {
    compatibleWith(HAPPYMOD_COMPATIBILITY)
    dependsOn(happyModUnpackDexPatch, happyModUnpackResourcesPatch)

    execute {
        document("AndroidManifest.xml").use { doc ->
            if (!doc.setApplicationAttribute("android:allowBackup", "false")) {
                throw PatchException("HappyMod: <application> não encontrado no AndroidManifest.xml.")
            }

            val missing = OVER_EXPORTED.filterNot { (tag, name) ->
                doc.setComponentAttribute(tag, name, "android:exported", "false")
            }
            if (missing.isNotEmpty()) {
                throw PatchException("HappyMod: componentes não encontrados no manifest: ${missing.map { it.second }}")
            }

            doc.removeUsesPermissions(UNNEEDED_PERMISSIONS)
        }
    }
}
