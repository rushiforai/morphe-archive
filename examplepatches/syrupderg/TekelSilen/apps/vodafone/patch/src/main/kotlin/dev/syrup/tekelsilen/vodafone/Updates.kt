package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

private const val ORIGINAL = "com.vodafone.selfservis"

// The app switches to test servers if its name contains ".beta" or ".dev".
private const val RENAMED = "$ORIGINAL.tekelsilen"

/** Elements whose name has to be unique on the device. All other names are those of classes, which stay the same. */
private val namedElements = setOf("permission", "uses-permission", "activity-alias")

private fun XmlElement.rename(attribute: String) {
    val value = this[attribute] ?: return
    if (value == ORIGINAL || value.startsWith("$ORIGINAL.")) this[attribute] = RENAMED + value.removePrefix(ORIGINAL)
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

        // Vodafone's own library treats every other name as a test version of the app.
        val changed = methodOf("ql.b", "invokeSuspend").method.replaceAllStrings(ORIGINAL, RENAMED)
        check(changed == 1) { "Package name check not found" }
    }
}

/** The parts of Vodafone's remote configuration that tell which app version is required or recommended. */
private val updateRules = listOf("getAndroidUpdate", "getVersionInfo2", "getFixForceUpdate")

val disableUpdatePrompts = patch(PatchStrings.disableUpdatePrompts) {
    description(PatchStrings.disableUpdatePromptsDescription)
    compatibleWith(VODAFONE)

    execute {
        // Without rules the app continues as if it is up to date, and does not start a Play Store update.
        val config = klass("com.vodafone.selfservis.core.model.general.config.Config")
        updateRules.forEach { getter ->
            var count = 0
            config.methods { custom { name == getter } }.forEach {
                alwaysReturnNull()
                count++
            }
            check(count > 0) { "No $getter in the configuration" }
        }
        // The server can also recommend an update when logging in. This does what "remind me later" does.
        // If it refuses the login altogether, the message is kept because the app can not continue anyway.
        methodOf("ey.r", "o").replace {
            param(3).callInterface("kotlin.jvm.functions.Function0", "invoke", "()Ljava/lang/Object;")
            returnVoid()
        }
    }
}
