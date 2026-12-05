package app.hagiahaya.patches.pepper.icon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Launcher icon an app icon switches to. Its name is kept, because it is parcelable.
 */
internal const val MANIFEST_ALIAS_ID_CLASS = "Lcom/pepper/presentation/customappicon/ManifestAliasId;"

/**
 * Builds the list of the app icons the "App icon" screen offers. Each icon has the contributor
 * level of the loyalty program it needs, and the seasonal icons are only listed while
 * their sales event is running, such as Black Friday:
 *
 * ```
 * val icons = listOf(CustomAppIcon(resIcon, nameRes, ManifestAliasId.Silver, minTierLevel = LEVEL_1,
 *     analyticsName = "custom_app_icon_tier1_default", isEventThemingAppIcon = false), ...)
 * for (icon in icons) {
 *     if (loyaltyProgram == null && icon.minTierLevel != DEFAULT && !isSelected) continue
 *     if (icon.isEventThemingAppIcon && icon.manifestAliasId != runningEvent?.appIcon) continue
 *     val isUnlocked = icon.minTierLevel <= (loyaltyProgram?.currentTierLevel ?: DEFAULT)
 *     ...
 * }
 * ```
 */
internal object CustomAppIconListFingerprint : Fingerprint(
    filters = listOf(
        // CustomAppIcon(resIcon, nameRes, manifestAliasId, minTierLevel, analyticsName, isEventThemingAppIcon)
        methodCall(
            name = "<init>",
            parameters = listOf("I", "I", MANIFEST_ALIAS_ID_CLASS, "L", "Ljava/lang/String;", "Z"),
        ),
        // The analytics name of one of the icons of the list.
        string("custom_app_icon_tier3_tight"),
    ),
)

/**
 * Checks on start if the app icon in use is a seasonal one whose sales event is over, and then
 * asks to restore the default icon and restarts the app:
 *
 * ```
 * val isEventIcon = EventTheming.entries.map { it.appIcon }.any { it == currentAppIcon(context) }
 * if (shouldRestoreAppIcon(isEventIcon)) showRestoreAppIconDialog(ManifestAliasId.entries.first())
 * ```
 */
internal object RestoreEventAppIconFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // The app icon in use.
        methodCall(parameters = listOf("Landroid/content/Context;"), returnType = MANIFEST_ALIAS_ID_CLASS),
        // The app icon of each sales event.
        methodCall(parameters = listOf("L"), returnType = MANIFEST_ALIAS_ID_CLASS),
        // shouldRestoreAppIcon(isEventIcon, continuation): true if the icon in use is a seasonal
        // one and its sales event is over.
        methodCall(parameters = listOf("Z", "L"), returnType = "Ljava/lang/Object;"),
    ),
)
