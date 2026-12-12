package app.morphe.extension.shared.patches.avatar

import java.security.MessageDigest
import java.util.Locale
import kotlin.math.abs

private data class Rgb(val red: Int, val green: Int, val blue: Int)

private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val CHANNEL_MASK = 0xFF
private const val COLOUR_TOLERANCE = 10

private val excludedEntryNameParts =
    listOf(
        "close",
        "chevron",
        "arrow",
        "toggle",
        "settings_icon",
        "help_icon",
        "backup_status",
        "feedback",
        "check_mark",
        "radio",
        "switch",
    )
private val excludedDescriptionParts =
    listOf("close", "dismiss", "collapse", "expand", "backup complete", "settings")

// Google's generic blue person on a light blue background.
private val silhouetteFill = Rgb(67, 116, 224)
private val silhouetteBackground = Rgb(160, 195, 255)

internal fun isExcludedEntryName(entryName: String): Boolean {
    val lower = entryName.lowercase()
    return excludedEntryNameParts.any { it in lower }
}

internal fun isExcludedDescription(description: CharSequence): Boolean {
    val lower = description.toString().lowercase()
    return excludedDescriptionParts.any { it in lower }
}

internal fun isNoAvatarTag(tag: Any?): Boolean =
    tag is CharSequence && "no_avatar" in tag.toString().lowercase()

internal fun isDefaultAvatarUrl(url: String?): Boolean {
    if (url.isNullOrEmpty()) return true
    val lower = url.lowercase()
    return "default-user" in lower || "default_avatar" in lower
}

/** Whether the centre and top pixels (ARGB) look like Google's default blue silhouette. */
internal fun isBlueSilhouette(centerPixel: Int, topPixel: Int): Boolean =
    centerPixel.isNear(silhouetteFill) && topPixel.isNear(silhouetteBackground)

/** The avatar cache file key: SHA-256 of the lowercased email, in hex. */
internal fun emailHash(email: String): String {
    val lower = email.lowercase()
    return runCatching {
            MessageDigest.getInstance("SHA-256").digest(lower.toByteArray()).joinToString("") {
                "%02x".format(Locale.ROOT, it.toInt() and CHANNEL_MASK)
            }
        }
        .getOrElse { Integer.toHexString(lower.hashCode()) }
}

private fun Int.isNear(colour: Rgb): Boolean =
    abs((this shr RED_SHIFT and CHANNEL_MASK) - colour.red) <= COLOUR_TOLERANCE &&
        abs((this shr GREEN_SHIFT and CHANNEL_MASK) - colour.green) <= COLOUR_TOLERANCE &&
        abs((this and CHANNEL_MASK) - colour.blue) <= COLOUR_TOLERANCE
