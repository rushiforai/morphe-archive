package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

// The app switches to test servers if its name contains ".beta" or ".dev".
private const val RENAMED = "$VODAFONE.tekelsilen"

/** Elements whose name has to be unique on the device. All other names are those of classes, which stay the same. */
private val namedElements = setOf("permission", "uses-permission", "activity-alias")

private fun XmlElement.rename(attribute: String) {
    val value = this[attribute] ?: return
    if (value == VODAFONE || value.startsWith("$VODAFONE.")) this[attribute] = RENAMED + value.removePrefix(VODAFONE)
}

private fun XmlElement.renameAll() {
    listOf("android:authorities", "android:permission", "android:host").forEach { rename(it) }
    if (tag in namedElements) rename("android:name")
    children.forEach { it.renameAll() }
}

val changePackageName = patch(PatchStrings.changePackageName) {
    description(PatchStrings.changePackageNameDescription)
    compatibleWith(VODAFONE)

    execute {
        // All parts of the app need the same name, or Android does not install them.
        manifest.components().forEach { name ->
            manifest.component(name).edit {
                root["package"] = RENAMED
                root.renameAll()
            }
        }
        // The app looks up some of its resources by its package name.
        resources.components().forEach { resources.component(it).setPackageName(RENAMED) }

        val changed = setUpLibrary.method.replaceAllStrings(VODAFONE, RENAMED)
        check(changed == 1) { "Expected one package name check in ${setUpLibrary.descriptor}, found $changed" }
        log.info("Package name: $RENAMED, also in ${setUpLibrary.descriptor}.")
    }
}

/** The parts of the remote configuration that tell which app version is required or recommended. */
private val updateRules = listOf("getAndroidUpdate", "getVersionInfo2", "getFixForceUpdate")

val disableUpdatePrompts = patch(PatchStrings.disableUpdatePrompts) {
    description(PatchStrings.disableUpdatePromptsDescription)
    compatibleWith(VODAFONE)

    execute {
        // Without rules the app continues as if it is up to date, and does not start a Play Store update.
        updateRules.forEach { getter ->
            val getters = config.methods { name(getter) }
            check(getters.all.isNotEmpty()) { "No $getter in ${config.descriptor}" }
            getters.forEach {
                alwaysReturnNull()
                log.info("Updates: $descriptor returns no update rule.")
            }
        }
        // The server can also recommend an update when logging in. This does what "remind me later" does.
        // If it refuses the login altogether, the message is kept because the app can not continue anyway.
        askToUpdate.replace {
            paramOfType(FUNCTION).callInterface(FUNCTION, "invoke", "()Ljava/lang/Object;")
            returnVoid()
        }
        log.info("Updates: ${askToUpdate.descriptor} reminds later instead of asking.")
    }
}
