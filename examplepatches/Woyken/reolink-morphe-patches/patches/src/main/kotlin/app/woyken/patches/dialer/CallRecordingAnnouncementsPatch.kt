package app.woyken.patches.dialer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Phone by Google (Google Phone / Google Dialer).
 *
 * The announcements are plain string resources, so no specific version is targeted.
 * They are worth checking after a major redesign of the in-call UI.
 */
internal val GOOGLE_PHONE = Compatibility(
    name = "Phone by Google",
    packageName = "com.google.android.dialer",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(version = null, isExperimental = true),
    ),
)

private val ANNOUNCEMENT_STRINGS = setOf(
    "call_recording_starting_voice",
    "call_recording_ending_voice",
)

/**
 * Silences the spoken "recording started" and "recording stopped" notices.
 *
 * Adapted from the ReVanced patch "Call recording announcements remover" by Taknok
 * (https://github.com/Taknok/revanced-patches, GPL-3.0). The original also appends
 * a dot to the search bar hint as a marker; that is intentionally left out here.
 */
@Suppress("unused")
val removeCallRecordingAnnouncements = resourcePatch(
    name = "Remove call recording announcements",
    description = "Replaces the spoken start and stop call-recording announcements with silence. " +
        "Recording availability and the Record button are unchanged. Recording calls is regulated " +
        "in many places, so check what is allowed where you live before using it.",
    default = true,
) {
    compatibleWith(GOOGLE_PHONE)

    execute {
        val found = mutableSetOf<String>()
        var patched = 0

        decode("res/values*/strings.xml").forEach { path ->
            document(path).use { document ->
                val nodes = document.getElementsByTagName("string")
                for (index in 0 until nodes.length) {
                    val node = nodes.item(index) as? Element ?: continue
                    val name = node.getAttribute("name")
                    if (name in ANNOUNCEMENT_STRINGS) {
                        node.textContent = " "
                        found += name
                        patched++
                    }
                }
            }
        }

        val missing = ANNOUNCEMENT_STRINGS - found
        if (missing.isNotEmpty()) {
            throw PatchException(
                "Google Phone: announcement string(s) not found: ${missing.joinToString()}. " +
                    "The resource names may have changed in this version.",
            )
        }

        println("Silenced $patched call recording announcement string(s) across ${found.size} resource names.")
    }
}
