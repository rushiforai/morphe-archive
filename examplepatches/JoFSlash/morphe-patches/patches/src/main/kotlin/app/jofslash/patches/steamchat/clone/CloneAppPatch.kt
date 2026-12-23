package app.jofslash.patches.steamchat.clone

import app.jofslash.patches.steamchat.shared.Constants.COMPATIBILITY_STEAM_CHAT
import app.jofslash.patches.steamchat.shared.Constants.PACKAGE_NAME
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

internal const val DEFAULT_CLONE_PACKAGE = "com.valvesoftware.android.steam.friendsui.clone"
private const val DEFAULT_CLONE_NAME = "Steam Chat Clone"

private lateinit var packageNameOption: Option<String>
private lateinit var appNameOption: Option<String>

/** The package name the clone is installed under. */
internal fun clonePackageName(): String = packageNameOption.value ?: DEFAULT_CLONE_PACKAGE

/**
 * Renames the package, the app's own permissions and its content provider authorities,
 * so the patched app installs next to the official one.
 */
private val cloneAppResourcePatch = resourcePatch {
    execute {
        val newPackage = clonePackageName()

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            manifest.setAttribute("package", newPackage)

            // Name the launcher icon, so the two apps can be told apart. Only the manifest labels
            // change; the app still calls itself Steam Chat inside.
            val appName = appNameOption.value?.takeIf { it.isNotBlank() } ?: DEFAULT_CLONE_NAME
            val labelled = document.getElementsByTagName("*")
            for (i in 0 until labelled.length) {
                val element = labelled.item(i) as Element
                if (element.getAttribute("android:label") == "@string/app_name") {
                    element.setAttribute("android:label", appName)
                }
            }

            fun renamed(value: String) =
                if (value.startsWith("$PACKAGE_NAME.")) newPackage + value.removePrefix(PACKAGE_NAME) else value

            // The app's own permissions (C2D_MESSAGE, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION).
            // AndroidX builds the receiver permission from getPackageName() at runtime, so it
            // has to follow the new package name.
            for (tag in listOf("permission", "uses-permission")) {
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as Element
                    val name = element.getAttribute("android:name")
                    if (name.startsWith("$PACKAGE_NAME.")) element.setAttribute("android:name", renamed(name))
                }
            }

            // Two installs can't declare the same authority.
            val providers = document.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val provider = providers.item(i) as Element
                val authorities = provider.getAttribute("android:authorities")
                if (authorities.isEmpty()) continue
                provider.setAttribute(
                    "android:authorities",
                    authorities.split(';').joinToString(";") {
                        if (it.startsWith("$PACKAGE_NAME.")) renamed(it) else "${newPackage}_$it"
                    }
                )
            }
        }
    }
}

@Suppress("unused")
val cloneAppPatch = resourcePatch(
    name = "Clone app",
    description = "Changes the package name, so the patched app installs next to the official Steam Chat app " +
            "instead of replacing it. Push notifications and chat links may not work in the clone.",
    default = false
) {
    category("App")
    compatibleWith(COMPATIBILITY_STEAM_CHAT)

    packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_CLONE_PACKAGE,
        values = mapOf("Default" to DEFAULT_CLONE_PACKAGE),
        title = "Package name",
        description = "Package name of the cloned app. Each install needs its own package name.",
        required = true,
    ) {
        it != null && it != PACKAGE_NAME && it.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$"))
    }

    appNameOption = stringOption(
        key = "appName",
        default = DEFAULT_CLONE_NAME,
        values = mapOf("Default" to DEFAULT_CLONE_NAME, "Steam Chat" to "Steam Chat"),
        title = "App name",
        description = "Name shown under the clone's launcher icon.",
        required = true,
    ) { !it.isNullOrBlank() }

    dependsOn(cloneAppResourcePatch)
}
