package app.bin0culars.patches.gboard.clipboard.longerhistory

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private val EXTRA_RETENTION_HOURS = listOf("48", "72", "168")

@Suppress("unused")
val longerClipboardHistoryPatch =
    patch(
        name = "Longer clipboard history",
        description = "Lets Gboard keep clipboard history for up to a week.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            val arrayName = findRetentionArrayName()

            resourceXml("res/values/arrays.xml").use { arrays ->
                val retentionArray = arrays.root.children.firstOrNull { element ->
                    element.tag.endsWith("array") && element.attribute("name") == arrayName
                } ?: throw PatchException("Clipboard retention array not found")

                for (hours in EXTRA_RETENTION_HOURS) {
                    retentionArray.appendChild("item") {
                        text = "@string/bin0culars_gboard_clipboard_hours_$hours"
                    }
                }
            }

            resourceXml("res/values/strings.xml").use { xml ->
                for (hours in EXTRA_RETENTION_HOURS) {
                    xml.root.appendChild("string") {
                        setAttribute("name", "bin0culars_gboard_clipboard_hours_$hours")
                        text = hours
                    }
                }
            }

            addGboardModsSetting(
                GboardModsSetting(
                    key = "longer_clipboard_history",
                    section = GboardModsSection.CLIPBOARD,
                    title = "Longer clipboard history",
                    summary = "Adds 2 days, 3 days and a week to Gboard's own \"Keep clipboard history for\" setting",
                    aiHint = "copy, paste, clips, keep longer, retention, expire, history",
                    default = false,
                    order = 10,
                    flags = listOf(
                        GboardFlagOverride("enable_extended_clipboard_history", true),
                    ),
                ),
            )
        }
    }

private fun findRetentionArrayName(): String {
    resourceXml("res/xml/setting_clipboard.xml").use { xml ->
        val queue = ArrayDeque(listOf(xml.root))
        while (queue.isNotEmpty()) {
            val element = queue.removeFirst()
            val entryValues = element.attribute("android:entryValues")
            if (entryValues != null && entryValues.startsWith("@array/")) {
                return entryValues.removePrefix("@array/")
            }
            queue.addAll(element.children)
        }
    }
    throw PatchException("Clipboard retention setting not found")
}
