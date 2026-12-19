package dev.senatorhaa.patches.clock.packagename

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.StringFilter
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import dev.senatorhaa.patches.shared.Constants.CLONE_PACKAGE_NAME
import dev.senatorhaa.patches.shared.Constants.COMPATIBILITY_CLOCK_PHONE
import dev.senatorhaa.patches.shared.Constants.COMPATIBILITY_CLOCK_WATCH
import dev.senatorhaa.patches.shared.Constants.ORIGINAL_PACKAGE_NAME
import java.util.logging.Logger

/** Launcher name of the patched phone app. */
private const val PHONE_APP_LABEL = "unClock"

/** Launcher name of the patched Wear OS app. */
private const val WATCH_APP_LABEL = "Clock Sync"

/** Prefix of the permissions the Wear OS app declares. */
private const val ORIGINAL_WEAR_PREFIX = "com.google.android.wearable.deskclock"

/** Tags whose android:name uses a permission. */
private val USES_PERMISSION_TAGS = listOf("uses-permission", "uses-permission-sdk-23")

/** Attributes that name a permission a component or provider path requires. */
private val PERMISSION_ATTRIBUTES = listOf("android:permission", "android:readPermission", "android:writePermission")

/**
 * The new name of a permission or provider authority of the app, or null if [value] is not one of its names.
 * The mapping is fixed so the phone and the watch app always get the same names.
 */
private fun renamedValue(value: String): String? = when {
    value.startsWith("$ORIGINAL_PACKAGE_NAME.") ->
        CLONE_PACKAGE_NAME + value.removePrefix(ORIGINAL_PACKAGE_NAME)
    value.startsWith("$ORIGINAL_WEAR_PREFIX.") ->
        "$CLONE_PACKAGE_NAME.wear" + value.removePrefix(ORIGINAL_WEAR_PREFIX)
    else -> null
}

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Changes the package name to $CLONE_PACKAGE_NAME and the app name to $PHONE_APP_LABEL (phone) or $WATCH_APP_LABEL (watch), so the app installs next to the stock Clock. " +
        "Patch the phone and the watch app with the same signing key, or they do not sync alarms.",
) {
    compatibleWith(COMPATIBILITY_CLOCK_PHONE, COMPATIBILITY_CLOCK_WATCH)

    execute {
        val permissions = mutableMapOf<String, String>()
        val authorities = mutableMapOf<String, String>()

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val packageName = root.attribute("package")
            if (packageName != ORIGINAL_PACKAGE_NAME) {
                throw PatchException("Expected package $ORIGINAL_PACKAGE_NAME, found $packageName")
            }
            root.setAttribute("package", CLONE_PACKAGE_NAME)

            // Android refuses to install an app that declares a permission or a provider authority
            // the stock Clock already declares, so rename the app's own ones.
            manifest.elements("permission").forEach { permission ->
                val name = permission.attribute("android:name") ?: return@forEach
                val newName = renamedValue(name) ?: return@forEach
                permission.setAttribute("android:name", newName)
                permissions[name] = newName
            }
            USES_PERMISSION_TAGS.forEach { tag ->
                manifest.elements(tag).forEach { usesPermission ->
                    val newName = usesPermission.attribute("android:name")?.let { permissions[it] }
                    if (newName != null) usesPermission.setAttribute("android:name", newName)
                }
            }
            manifest.elements().forEach { element ->
                PERMISSION_ATTRIBUTES.forEach { attribute ->
                    val newName = element.attribute(attribute)?.let { permissions[it] }
                    if (newName != null) element.setAttribute(attribute, newName)
                }
            }
            manifest.elements("provider").forEach { provider ->
                val value = provider.attribute("android:authorities") ?: return@forEach
                val newValue = value.split(';').joinToString(";") { authority ->
                    renamedValue(authority)?.also { authorities[authority] = it } ?: authority
                }
                provider.setAttribute("android:authorities", newValue)
            }

            // Give the app its own launcher name, so it is easy to tell from the stock Clock.
            // Every element that used the application's label gets the new one.
            val isWatch = manifest.elements("uses-feature").any {
                it.attribute("android:name") == "android.hardware.type.watch"
            }
            val newLabel = if (isWatch) WATCH_APP_LABEL else PHONE_APP_LABEL
            val appLabel = manifest.elements("application").firstOrNull()?.attribute("android:label")
            if (appLabel != null) {
                manifest.elements().forEach { element ->
                    if (element.attribute("android:label") == appLabel) {
                        element.setAttribute("android:label", newLabel)
                    }
                }
            }

            // The phone app lists the package names of the old AOSP Clock. Only system apps may use them.
            manifest.elements("original-package").toList().forEach { it.remove() }
        }

        // The app also uses its permission names and provider URIs as strings in code,
        // such as the phone's RECEIVE_ALERT_BROADCASTS and the watch's content://...provider/ URIs.
        val replacements = buildList<Pair<StringFilter, String>> {
            permissions.forEach { (old, new) -> add(string(old) to new) }
            authorities.forEach { (old, new) ->
                add(string(old) to new)
                add(string("content://$old/", StringComparisonType.STARTS_WITH) to "content://$new/")
                add(string("content://$old") to "content://$new")
            }
        }
        val replacedStrings = replaceStrings(replacements)

        Logger.getLogger("ChangePackageNamePatch").info(
            "Renamed ${permissions.size} permissions, ${authorities.size} provider authorities " +
                "and $replacedStrings strings in code",
        )
    }
}
