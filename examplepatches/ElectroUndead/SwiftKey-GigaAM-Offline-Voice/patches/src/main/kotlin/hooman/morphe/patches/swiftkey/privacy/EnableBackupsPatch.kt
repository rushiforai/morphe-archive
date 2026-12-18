package hooman.morphe.patches.swiftkey.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import org.w3c.dom.Element

// Adapted from gusruben/swiftkey-mods (GPL-3.0); see THIRD_PARTY_NOTICES.md.
// SwiftKey ships an EmptyBackupAgent that backs up nothing. Without an agent, Android falls back
// to Auto Backup of the whole data dir, minus the rules below.
private const val BACKUP_RULES = "mods_backup_rules"
private const val EXTRACTION_RULES = "mods_data_extraction_rules"

// Downloaded language packs and the GigaAM models are large and re-downloadable; Auto Backup
// skips an app entirely once its data passes 25 MB. Learned words
// (files/language_models/user/dynamic.lm, files/nintype_learned) and shared prefs stay in.
// Temp is scratch space for model merges.
private val backupExcludes = listOf(
    "file" to "static_language_models",
    "file" to "language_models/temp",
    "external" to "gigaam_v4",
    "external" to "gigaam",
    "external" to "gguf",
)

private fun excludeTags() = backupExcludes.joinToString("\n") {
    "    <exclude domain=\"${it.first}\" path=\"${it.second}\"/>"
}

@Suppress("unused")
val enableBackupsPatch = resourcePatch(
    name = "Включить резервное копирование",
    description = "Разрешает Android делать резервные копии настроек и выученных слов (бэкап Google, перенос на другое устройство). Языковые пакеты и модели GigaAM исключены и скачиваются снова после восстановления.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        // API 23 to 30.
        get("res/xml/$BACKUP_RULES.xml").apply { parentFile.mkdirs() }.writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<full-backup-content>\n${excludeTags()}\n</full-backup-content>\n",
        )
        // API 31+, which ignores fullBackupContent.
        get("res/xml/$EXTRACTION_RULES.xml").apply { parentFile.mkdirs() }.writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<data-extraction-rules>\n" +
                "  <cloud-backup>\n${excludeTags()}\n  </cloud-backup>\n" +
                "  <device-transfer>\n${excludeTags()}\n  </device-transfer>\n" +
                "</data-extraction-rules>\n",
        )

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application")
                .let { nodes ->
                    if (nodes.length == 1) nodes.item(0) as? Element else null
                }
                ?: throw PatchException("SwiftKey: expected exactly one application element.")

            val backupAgent = application.getAttribute("android:backupAgent")
            if (!backupAgent.contains("EmptyBackupAgent")) {
                throw PatchException(
                    "SwiftKey: expected the EmptyBackupAgent backup agent, found " +
                        "'$backupAgent'. The backup layout changed for this version.",
                )
            }
            application.removeAttribute("android:backupAgent")
            application.setAttribute("android:allowBackup", "true")
            application.setAttribute("android:fullBackupContent", "@xml/$BACKUP_RULES")
            application.setAttribute("android:dataExtractionRules", "@xml/$EXTRACTION_RULES")
        }
    }
}
