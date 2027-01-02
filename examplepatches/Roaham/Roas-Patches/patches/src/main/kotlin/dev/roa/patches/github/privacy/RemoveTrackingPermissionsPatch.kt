package dev.roa.patches.github.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

private const val SETTINGS_CLASS = "Ldev/roa/extension/github/RoaSettings;"

private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

internal object AnalyticsEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("settings_preferences", "key_analytics_enabled"),
)

internal object CrashLoggingEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("settings_preferences", "key_crash_logging_enabled"),
)

@Suppress("unused")
val removeTrackingPermissionsPatch = patch(
    name = "Remove tracking permissions",
    description = "Removes advertising ID, AdServices attribution, and Play install referrer permissions from AndroidManifest.xml and lets you disable GitHub's internal analytics and crash reporting from Settings -> Roa's Patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        addSetting("roa_disable_analytics")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val targets = manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in TRACKING_PERMISSIONS }
                .toList()
            targets.forEach { it.remove() }
        }

        listOf(AnalyticsEnabledFingerprint, CrashLoggingEnabledFingerprint).forEach { fp ->
            fp.matchOrNull()?.method?.let { method ->
                val firstOriginal = method.instructions.first()
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p0 }, $SETTINGS_CLASS->shouldBlockAnalytics(Landroid/content/Context;)Z
                        move-result v0
                        if-eqz v0, :allow_default
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("allow_default", firstOriginal),
                )
            }
        }
    }
}
