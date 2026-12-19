package io.github.showfor.morphe.telegram.coexistence

import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import io.github.showfor.morphe.telegram.shared.Constants.COMPATIBILITY_TELEGRAM
import io.github.showfor.morphe.telegram.shared.Constants.COMPATIBILITY_TELEGRAM_WEB
import java.util.logging.Logger

@Suppress("unused")
val coexistencePackagePatch = patch(
    name = "Telegram Coexistence (Change Package Name)",
    description = "Optional: renames Telegram's package name, provider authorities, custom permissions, and launcher label so the patched build can coexist safely side-by-side with official Telegram without root.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM)
    compatibleWith(COMPATIBILITY_TELEGRAM_WEB)

    val customPackageOption = stringOption(
        key = "packageName",
        default = "org.telegram.messenger.bw",
        title = "Custom package name",
        description = "Package name for side-by-side installation with official Telegram.",
        required = true,
    )

    val customAppNameOption = stringOption(
        key = "appName",
        default = "Telegram BW",
        title = "Custom launcher label",
        description = "App display name on the home screen (leave blank to keep original).",
        required = false,
    )

    finalize {
        val log = Logger.getLogger("CoexistencePackagePatch")
        val oldPkg = packageMetadata.packageName
        val newPkg = customPackageOption.value!!.trim()
        if (newPkg.isEmpty() || newPkg == oldPkg) {
            log.warning("Target package name equals original ($oldPkg); skipping coexistence rename.")
            return@finalize
        }

        val providerStringRefs = mutableSetOf<String>()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", newPkg)

            val usesPermissions = manifest.elements("uses-permission").toList()
            manifest.elements("permission").forEach { perm ->
                val oldName = perm.attribute("android:name").orEmpty()
                if (oldName.isNotEmpty() && !oldName.startsWith(".")) {
                    val newName = if (oldName.startsWith("$oldPkg.")) {
                        oldName.replaceFirst(oldPkg, newPkg)
                    } else {
                        "${newPkg}_$oldName"
                    }
                    perm.setAttribute("android:name", newName)
                    usesPermissions
                        .firstOrNull { it.attribute("android:name") == oldName }
                        ?.setAttribute("android:name", newName)
                }
            }

            manifest.elements("provider").forEach { provider ->
                val raw = provider.attribute("android:authorities").orEmpty()
                if (raw.isNotEmpty()) {
                    val updated = raw.split(";").joinToString(";") { auth ->
                        when {
                            auth.startsWith("$oldPkg.") -> auth.replaceFirst(oldPkg, newPkg)
                            auth.startsWith("@string/") -> {
                                providerStringRefs.add(auth.removePrefix("@string/"))
                                auth
                            }
                            else -> "${newPkg}_$auth"
                        }
                    }
                    provider.setAttribute("android:authorities", updated)
                }
            }

            val label = customAppNameOption.value?.trim().orEmpty()
            if (label.isNotEmpty()) {
                manifest.elements("application").firstOrNull()?.setAttribute("android:label", label)
            }
        }

        if (providerStringRefs.isNotEmpty()) {
            resourceXml("res/values/strings.xml").use { strings ->
                providerStringRefs.forEach { resName ->
                    val res = strings.resourceOrNull(resName) ?: return@forEach
                    val text = res.text
                    if (text.isNotEmpty()) {
                        res.text = if (text.startsWith("$oldPkg.")) {
                            text.replaceFirst(oldPkg, newPkg)
                        } else {
                            "${newPkg}_$text"
                        }
                    }
                }
            }
        }

        log.info("Renamed Telegram package $oldPkg -> $newPkg")
    }
}
