package app.morphe.patches.miuinotes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val CLOUD_ACTIVITY = "app.morphe.extension.miuinotes.account.XiaomiCloudActivity"
private const val SYNC_SERVICE = "com.miui.notes.cloudservice.NotesSyncService"

// O motor de sync (sg/q, um AbstractThreadedSyncAdapter com onPerformSync) já vem dentro do APK e fala
// direto com noteapi/fileapi.micloud.xiaomi.net. O que faltava do firmware eram só os shims
// com.xiaomi.micloudsdk.* da extensão e uma tela para ligar/disparar o sync (a original abria o app
// Mi Cloud do sistema). O patch de login deixa o NotesSyncService desabilitado; aqui ele é reabilitado.
private val miuiNotesCloudSyncManifestPatch = resourcePatch(
    description = "Re-enables the in-app notes sync adapter and declares the Xiaomi Cloud screen.",
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element")

            val services = doc.getElementsByTagName("service")
            var enabled = false
            for (i in 0 until services.length) {
                val service = services.item(i) as? Element ?: continue
                if (service.getAttribute("android:name") == SYNC_SERVICE) {
                    service.removeAttribute("android:enabled")
                    enabled = true
                }
            }
            if (!enabled) {
                throw PatchException("<service $SYNC_SERVICE> not found (app version other than 3.3.2.3?)")
            }

            application.child("activity") {
                setAttribute("android:name", CLOUD_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
            }
        }
    }
}

@Suppress("unused")
val miuiNotesXiaomiCloudSyncPatch = bytecodePatch(
    name = "Xiaomi cloud sync",
    description = "Experimental. Turns on Xiaomi Cloud notes sync outside MIUI: adds a Xiaomi Cloud screen (sign in, auto sync, sync now) behind the app's cloud entry. Requires \"Xiaomi account login\". It syncs against your real account, so try a secondary account first.",
    default = false,
) {
    compatibleWith(MIUI_NOTES_COMPATIBILITY)

    dependsOn(miuiNotesXiaomiAccountPatch, miuiNotesCloudSyncManifestPatch)

    // Sem bytecode a alterar: shims com.xiaomi.micloudsdk.* e miui.cloud.stat na extensão, mais o manifest acima.
    execute {}
}
