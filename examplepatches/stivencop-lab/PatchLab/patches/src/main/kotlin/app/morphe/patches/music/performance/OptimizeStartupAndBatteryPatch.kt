package app.morphe.patches.music.performance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.requireLocalRegisters

private val TELEMETRY_BACKGROUND_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.libraries.phenotype.client.stable.PhenotypeUpdateBackgroundBroadcastReceiver",
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
)

internal object PrimesNativeCrashSidecarFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;",
    returnType = "V",
    strings = listOf("Primes-nativecrash-sidecar"),
)

@Suppress("unused")
val optimizeStartupAndBatteryPatch = patch(
    name = "Optimize startup, CPU, and battery",
    description = "Skips launching the high-priority Primes native-crash sidecar thread at startup and " +
        "disables non-essential AppMeasurement, Phenotype background broadcast, and Primes Lifeboat " +
        "background components in AndroidManifest.xml to reduce wakeups, scheduled jobs, and CPU overhead.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        PrimesNativeCrashSidecarFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isOptStartupBattery()Z
                    move-result v0
                    if-eqz v0, :patchlab_primes_continue
                    return-void
                    :patchlab_primes_continue
                    nop
                """.trimIndent(),
            )
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            for (tag in listOf("service", "receiver")) {
                manifest.elements(tag).forEach { elem ->
                    if (elem.attribute("android:name") in TELEMETRY_BACKGROUND_COMPONENTS) {
                        elem.setAttribute("android:enabled", "false")
                    }
                }
            }
            manifest.elements("meta-data").forEach { meta ->
                if (meta.attribute("android:name") == "android.net.http.EnableTelemetry") {
                    meta.setAttribute("android:value", "false")
                }
            }
        }
    }
}
