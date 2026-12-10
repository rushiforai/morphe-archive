package app.morphe.patches.zarchiver

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 1.0.10 (versionCode 101035), NÃO TESTADO em aparelho.
//
// O manifest declara android:allowBackup="true" (e restoreAnyVersion="true"). Com isso `adb backup` e o
// backup do Google levam as preferências do app (pasta inicial, favoritos, caminhos e estado dos
// plugins de nuvem/USB) para fora do aparelho. O ZArchiver não pede a permissão INTERNET e não traz
// SDK de anúncios, telemetria nem cobrança (conferido no APK), então este é o único caminho de saída
// de dados do app; desligar o backup fecha ele.
// Padrão desligado: quem usa Seedvault/Google Backup para guardar os ajustes perde isso ao ativar.
// ============================================================================

@Suppress("unused")
val zarchiverDisableBackupPatch = resourcePatch(
    name = "Disable app backup",
    description = "Stops Android backups (to a computer or the cloud) from copying the app's settings off the device.",
    default = false,
) {
    compatibleWith(ZArchiverCompatibility.ZARCHIVER)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("ZArchiver: <application> não encontrado no manifest")
            application.setAttribute("android:allowBackup", "false")
            application.removeAttribute("android:restoreAnyVersion")
        }
    }
}
