/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.privacy

import app.czyeru.util.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.MainActivityOnCreateFingerprint
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.patches.tiktok.misc.settings.settingsPatch

private const val EXTENSION = "Lapp/czyeru/extension/tiktok/privacy/ResourceBatteryGovernor;"
private const val BENCHMARK = "Lapp/czyeru/extension/tiktok/privacy/BenchmarkRuns;"
private const val MANAGER = "Landroid/hardware/SensorManager;"
private const val LISTENER_AND_SENSOR = "Landroid/hardware/SensorEventListener;Landroid/hardware/Sensor;"

@Suppress("unused")
val resourceBatteryGovernorPatch = bytecodePatch(
    name = "Resource and battery governor",
    description = "Stops TikTok reading your phone's motion sensors, which it can use to " +
        "identify your phone, and stops a background speed test that can use a lot of memory. " +
        "Starts off. Turn it on in Erudite settings > Privacy.",
) {
    category("Privacy")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableResourceGovernor()V",
        )

        // The plain form and the Handler form are both reached on 46.2.3; the batching form
        // is the other one a build may use.
        val replacements = mapOf(
            "$MANAGER->registerListener(${LISTENER_AND_SENSOR}I)Z" to
                "$EXTENSION->interceptSensorRegistration($MANAGER${LISTENER_AND_SENSOR}I)Z",
            "$MANAGER->registerListener(${LISTENER_AND_SENSOR}ILandroid/os/Handler;)Z" to
                "$EXTENSION->interceptSensorRegistration($MANAGER${LISTENER_AND_SENSOR}ILandroid/os/Handler;)Z",
            "$MANAGER->registerListener(${LISTENER_AND_SENSOR}II)Z" to
                "$EXTENSION->interceptSensorRegistration($MANAGER${LISTENER_AND_SENSOR}II)Z",
        )
        val sites = invokeSitesOf(replacements.keys)
        if (sites.isEmpty()) {
            throw PatchException("Resource and battery governor: no SensorManager.registerListener call site was found.")
        }
        replaceSites(sites, replacements)
        println("[Resource and battery governor] Intercepted ${sites.size} sensor registration sites.")

        // #64: ByteBench's collection service runs in a process of its own (":bm") when TikTok's
        // servers ask for a benchmark. Its switch disables the component, and every start of the
        // main activity puts the saved choice into effect, both ways.
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BENCHMARK->onAppOpened(Landroid/app/Activity;)V",
        )
    }
}
