package com.stsmorphe.patches.storage

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import com.stsmorphe.patches.shared.Constants

private const val NATIVE_ACTIVITY_NAME = "android.app.NativeActivity"
private const val STS_NATIVE_ACTIVITY_NAME = "com.stsmorphe.extension.StsNativeActivity"
private const val SAVE_LAUNCHER_ACTIVITY_NAME = "com.stsmorphe.extension.SaveLauncherActivity"

private val REQUIRED_STORAGE_PERMISSIONS = listOf(
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.MANAGE_EXTERNAL_STORAGE",
)

private val META_KEYS = setOf(
    "com.stsmorphe.save_path",
    "com.stsmorphe.migrate_existing",
    "com.stsmorphe.prompt_on_launch",
    "com.stsmorphe.decode_pc_saves",
)

@Suppress("unused")
val customSaveLocationPatch = patch(
    name = "Custom save file location",
    description = "Redirects saves, preferences, and run history to a user-accessible folder (default: Documents/SlayTheSpire) instead of restricted Android/data storage.",
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Storage & Saves")
    extendWith("extensions/extension.mpe")

    val savePath by stringOption(
        key = "save-path",
        default = "Documents/SlayTheSpire",
        title = "Save folder path",
        description = "Relative path under shared storage (e.g. Documents/SlayTheSpire), absolute path starting with '/', 'media' for Android/media/<pkg> (zero extra permissions), or 'internal'.",
    ) { value ->
        val trimmed = value?.trim()
        !trimmed.isNullOrEmpty() && '\u0000' !in trimmed
    }

    val migrateExisting by booleanOption(
        key = "migrate-existing",
        default = true,
        title = "Migrate existing saves automatically",
        description = "Copies existing saves from Android/data/com.humble.SlayTheSpire/files if the custom folder has no saves yet.",
    )

    val promptOnLaunch by booleanOption(
        key = "prompt-on-launch",
        default = false,
        title = "Always show folder dialog on launch",
        description = "Shows the system save folder dialog every launch instead of only when storage permission is missing.",
    )

    val decodePcSaves by booleanOption(
        key = "decode-pc-saves",
        default = true,
        title = "Auto-decode PC saves",
        description = "Automatically converts PC Base64/XOR .autosave files to plain JSON on launch so mid-run PC saves resume cleanly.",
    )

    execute {
        val configuredPath = savePath?.trim()
            ?.takeIf { it.isNotEmpty() && '\u0000' !in it }
            ?: throw PatchException("Invalid save-path option: '$savePath'.")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = root.children("application").firstOrNull()
                ?: throw PatchException("Missing <application> element in AndroidManifest.xml.")

            REQUIRED_STORAGE_PERMISSIONS.forEach { permission ->
                val exists = root.children("uses-permission").any { element ->
                    element.attribute("android:name") == permission
                }
                if (!exists) {
                    val appIndex = root.children.indexOf(application).coerceAtLeast(0)
                    root.insertChild(appIndex, "uses-permission") {
                        setAttribute("android:name", permission)
                    }
                }
            }

            application.setAttribute("android:requestLegacyExternalStorage", "true")

            application.children("meta-data")
                .filter { it.attribute("android:name") in META_KEYS }
                .forEach { it.remove() }

            application.appendChild("meta-data") {
                setAttribute("android:name", "com.stsmorphe.save_path")
                setAttribute("android:value", configuredPath)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "com.stsmorphe.migrate_existing")
                setAttribute("android:value", (migrateExisting != false).toString())
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "com.stsmorphe.prompt_on_launch")
                setAttribute("android:value", (promptOnLaunch == true).toString())
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "com.stsmorphe.decode_pc_saves")
                setAttribute("android:value", (decodePcSaves != false).toString())
            }

            val gameActivity = application.children("activity").firstOrNull { element ->
                val name = element.attribute("android:name")
                name == NATIVE_ACTIVITY_NAME || name == STS_NATIVE_ACTIVITY_NAME
            } ?: throw PatchException("Missing $NATIVE_ACTIVITY_NAME element in AndroidManifest.xml.")

            gameActivity.setAttribute("android:name", STS_NATIVE_ACTIVITY_NAME)

            val launcherFilter = gameActivity.children("intent-filter").firstOrNull { filter ->
                val hasMain = filter.children("action").any {
                    it.attribute("android:name") == "android.intent.action.MAIN"
                }
                val hasLauncher = filter.children("category").any {
                    it.attribute("android:name") == "android.intent.category.LAUNCHER"
                }
                hasMain && hasLauncher
            }

            application.children("activity")
                .filter { it.attribute("android:name") == SAVE_LAUNCHER_ACTIVITY_NAME }
                .forEach { it.remove() }

            val appLabel = gameActivity.attribute("android:label")
            val gameActivityIndex = application.children.indexOf(gameActivity).coerceAtLeast(0)

            application.insertChild(gameActivityIndex + 1, "activity") {
                setAttribute("android:name", SAVE_LAUNCHER_ACTIVITY_NAME)
                if (!appLabel.isNullOrEmpty()) {
                    setAttribute("android:label", appLabel)
                }
                setAttribute("android:theme", "@0x01030010")
                setAttribute("android:exported", "true")

                if (launcherFilter != null) {
                    appendCopy(launcherFilter)
                    launcherFilter.remove()
                } else {
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", "android.intent.action.MAIN")
                        }
                        appendChild("category") {
                            setAttribute("android:name", "android.intent.category.LAUNCHER")
                        }
                    }
                }
            }
        }
    }
}
