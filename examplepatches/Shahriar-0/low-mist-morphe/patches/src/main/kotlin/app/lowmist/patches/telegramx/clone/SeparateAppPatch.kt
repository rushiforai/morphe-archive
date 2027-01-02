package app.lowmist.patches.telegramx.clone

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode

private val PACKAGE_NAME_REGEX = Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+")

/**
 * Names that must be unique on the device. The app has them in its code, its manifest and its strings.
 */
private val UNIQUE_NAMES = listOf(".provider", ".sync.provider", ".sync.account")

@Suppress("unused")
val separateAppPatch = patch(
    name = "Install as a separate app",
    description = "Gives Telegram X another package name, so it can be installed next to the official one. " +
            "It has its own login and data. Notifications may not arrive while it is closed. " +
            "Do not use this together with \"Clone app\".",
    default = false
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    val newPackageName by stringOption(
        key = "packageName",
        default = "org.thunderdog.challegram.lowmist",
        title = "Package name",
        description = "Must be different for each copy. With another name it is a new app, without the data of the old one.",
        required = true
    ) { it != null && it.matches(PACKAGE_NAME_REGEX) }

    val appName by stringOption(
        key = "appName",
        default = "Telegram X 2",
        title = "App name",
        description = "The name on the home screen.",
        required = true
    ) { !it.isNullOrBlank() }

    execute {
        val packageName = packageMetadata.packageName

        addStrings("lowmist_app_name" to appName!!)

        // The app starts its own screens and receives the buttons of notifications with this name.
        string(packageName).matchAllMethodIndicesForEach { index ->
            // Opens the page of the app in the Play Store, which only exists for the original name.
            if (getInstruction(index + 1).opcode == Opcode.INVOKE_STATIC) return@matchAllMethodIndicesForEach

            val register = getInstruction(index).registersUsed.first()
            replaceInstruction(index, "const-string v$register, \"$newPackageName\"")
        }

        UNIQUE_NAMES.forEach { name ->
            string(packageName + name).matchAllMethodIndicesForEach { index ->
                val register = getInstruction(index).registersUsed.first()
                replaceInstruction(index, "const-string v$register, \"$newPackageName$name\"")
            }
        }
    }

    // Other patches may need the original name until they are done.
    finalize {
        val packageName = packageMetadata.packageName

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", newPackageName!!)

            // Class names and the actions of intents also start with the package name, but do not need to be unique.
            listOf(
                "permission" to "android:name",
                "uses-permission" to "android:name",
                "provider" to "android:authorities",
                "activity" to "android:taskAffinity"
            ).forEach { (tag, attribute) ->
                manifest.elements(tag).forEach { element ->
                    val value = element.attribute(attribute)
                    if (value != null && value.startsWith("$packageName.")) {
                        element.setAttribute(attribute, newPackageName + value.removePrefix(packageName))
                    }
                }
            }

            val application = manifest.elements("application").single()
            val originalLabel = application.attribute("android:label")
            (manifest.elements("activity") + manifest.elements("intent-filter") + application)
                .filter { it.attribute("android:label") == originalLabel }
                .forEach { it.setAttribute("android:label", "@string/lowmist_app_name") }
        }

        resourceXml("res/values/strings.xml").use { strings ->
            listOf("account_type", "content_authority").forEach { name ->
                val string = strings.resourceOrNull(name)!!
                string.text = string.text.replace(packageName, newPackageName!!)
            }
        }
    }
}
