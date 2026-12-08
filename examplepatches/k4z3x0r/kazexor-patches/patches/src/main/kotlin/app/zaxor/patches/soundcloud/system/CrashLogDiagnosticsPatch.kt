// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/CrashLogDiagnosticsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Persistent fsync crash log & Android 11+ exit diagnostics (arsound parity)

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val crashLogDiagnosticsPatch = patch(
    name = "Crash log & exit diagnostics",
    description = "Records PII-safe uncaught crash traces to a rolling 256 KB fsync file and includes Android 11+ historical process exit reasons (ANR, native crash, OOM) in X0R Diagnostic Logs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CRASH_LOG_DIAGNOSTICS)
        ensureSoundCloudLifecycleHooked()
    }
}
