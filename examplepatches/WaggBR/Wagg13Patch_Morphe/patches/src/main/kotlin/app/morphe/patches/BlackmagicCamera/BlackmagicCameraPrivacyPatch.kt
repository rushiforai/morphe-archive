package app.morphe.patches.blackmagiccamera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 3.6.1.0001 (versionCode 26121004),
// NÃO TESTADO em aparelho. Na 3.6.1 o manifest segue sem READ_PHONE_STATE/
// BLUETOOTH_PRIVILEGED e com io.fabric.ApiKey (conferido no AndroidManifest binário).
//
// Auditoria de privacidade (dex + manifest), nas duas versões:
//   - NÃO há SDK de telemetria: sem Firebase/Crashlytics/Analytics/Sentry/AppsFlyer etc. em
//     nenhuma das duas. O "BmdExceptionHandler" só anexa informação à exceção e repassa ao
//     handler padrão.
//   - Único tráfego de rede do app: Blackmagic Cloud (auth/apps/access .cloud.blackmagicdesign.com
//     e STUN), que só roda se o usuário entrar na conta, e o fluxo de avaliação do Play Core
//     (removido pelo patch "Remove review prompt"). A 3.5.2 soma o PairIP (checagem de licença
//     da distribuição; não é telemetria -- ver o patch "Disable license check").
//   - O que sobra é superfície desnecessária no manifest, que este patch limpa:
//       * READ_PHONE_STATE (só na 3.3.2): nenhuma classe do app usa TelephonyManager (só uma
//         classe de biblioteca, v1/AbstractC2035V, lê o tipo de rede; sem a permissão o Android
//         só nega esse dado). Dá acesso a estado/identificadores do telefone sem uso real. A
//         3.5.2 já não pede essa permissão.
//       * BLUETOOTH_PRIVILEGED (só na 3.3.2): permissão de assinatura do sistema, nunca
//         concedida a apps de terceiros; só polui a lista. Também ausente na 3.5.2.
//       * io.fabric.ApiKey: chave do Crashlytics antigo sem o SDK, presente nas duas versões.
//         Resto morto do build.
//       * allowBackup="false": o banco de configurações (tabela Settings, que guarda inclusive
//         `remoteCamPassword`) e as preferências iam para o backup do Google / `adb backup`.
//   - Mantidos de propósito: CAMERA, RECORD_AUDIO, INTERNET, Bluetooth/MIDI/USB (acessórios), os
//     de localização (geotag opcional nos clipes, controlado por uma opção do próprio app) e, na
//     3.5.2, CHECK_LICENSE (parte do PairIP, tratada pelo patch de licença, não por este).
// ============================================================================

private val UNNEEDED_PERMISSIONS = setOf(
    "android.permission.READ_PHONE_STATE",
    "android.permission.BLUETOOTH_PRIVILEGED",
)
private const val DEAD_CRASH_KEY = "io.fabric.ApiKey"

@Suppress("unused")
val blackmagicCameraPrivacyPatch = resourcePatch(
    name = "Harden privacy",
    description = "Removes phone/Bluetooth permissions the app doesn't need and stops copies of app data being backed up to the cloud or a computer.",
    default = true,
) {
    compatibleWith(BlackmagicCameraCompatibility.BLACKMAGIC_CAMERA)

    dependsOn(blackmagicCameraDisableLicenseCheckPatch)

    execute {
        var removedCrashKey = false

        document("AndroidManifest.xml").use { doc ->
            // Coleta antes de remover: getElementsByTagName é uma lista "viva".
            val toRemove = mutableListOf<Element>()

            val permissions = doc.getElementsByTagName("uses-permission")
            for (i in 0 until permissions.length) {
                val node = permissions.item(i) as? Element ?: continue
                // Na 3.5.2 essas duas permissões já não existem no manifest: nada a remover ali,
                // e não é erro (ver UNNEEDED_PERMISSIONS acima).
                if (node.getAttribute("android:name") in UNNEEDED_PERMISSIONS) toRemove += node
            }

            val metaData = doc.getElementsByTagName("meta-data")
            for (i in 0 until metaData.length) {
                val node = metaData.item(i) as? Element ?: continue
                if (node.getAttribute("android:name") == DEAD_CRASH_KEY) {
                    toRemove += node
                    removedCrashKey = true
                }
            }

            toRemove.forEach { it.parentNode.removeChild(it) }

            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Blackmagic Camera: <application> not found in the manifest")
            application.setAttribute("android:allowBackup", "false")
        }

        // A chave morta do Crashlytics está presente nas duas versões conferidas; se sumir,
        // é sinal de app diferente do esperado -- melhor falhar do que ficar quieto.
        if (!removedCrashKey) {
            throw PatchException(
                "Blackmagic Camera: meta-data \"$DEAD_CRASH_KEY\" not found in the manifest. " +
                    "Different app version?",
            )
        }
    }
}
