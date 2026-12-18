package app.morphe.patches.lightroom

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

internal val lightroomPairipManifestPatch = resourcePatch(
    description = "Restaura a classe de aplicação do stock e declara o suporte a assinatura falsa do GmsCore.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as? Element
            val application = doc.getElementsByTagName("application").item(0) as? Element
            if (application != null) {
                val currentName = application.getAttribute("android:name")
                if (currentName == "com.pairip.application.Application") {
                    application.setAttribute("android:name", "com.adobe.lrmobile.LrMobileApplication")
                }

                // Suporte a login Google via GmsCore/microG (patch "MicroG integration"
                // app.revanced e grava SPOOFED_PACKAGE_SIGNATURE (SHA-1 Adobe) e
                // MICROG_PACKAGE_NAME, mas nao declara a permissao que autoriza o
                // GmsCore a aceitar a assinatura falsa nem o SPOOFED_PACKAGE_NAME.
                // Ambos sao inertes sem o GmsCore instalado (padrao do patch do
                // Claude neste repo, ClaudeGmsCoreSupportPatch).
                if (manifest != null) {
                    val spoofPermission = "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE"
                    val permissions = doc.getElementsByTagName("uses-permission")
                    val hasSpoofPermission = (0 until permissions.length).any { index ->
                        (permissions.item(index) as? Element)
                            ?.getAttribute("android:name") == spoofPermission
                    }
                    if (!hasSpoofPermission) {
                        val permission = doc.createElement("uses-permission") as Element
                        permission.setAttribute("android:name", spoofPermission)
                        manifest.appendChild(permission)
                    }
                }

                val spoofedName = "app.revanced.android.gms.SPOOFED_PACKAGE_NAME"
                val hasSpoofedName = (0 until application.childNodes.length).any { index ->
                    val node = application.childNodes.item(index)
                    node is Element && node.tagName == "meta-data" &&
                        node.getAttribute("android:name") == spoofedName
                }
                if (!hasSpoofedName) {
                    val metaData = doc.createElement("meta-data") as Element
                    metaData.setAttribute("android:name", spoofedName)
                    metaData.setAttribute("android:value", "com.adobe.lrmobile")
                    application.appendChild(metaData)
                }
            }
        }
    }
}