// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/BatteryOptimizationPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Battery efficiency (inbox polling cadence & idle Wi-Fi lock release)
// Portions derived from Allvoid/arsound PowerSavingPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val batteryOptimizationPatch = patch(
    name = "Battery optimization (polling & Wi-Fi lock)",
    description = "Extends background inbox polling from 30s to configurable 60s–300s (default 180s) and releases idle ExoPlayer Wi-Fi wake locks while preserving all permissions and security protections.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        var patched = 0

        // 1. Slow 30s unread-messages background polling to user-selected cadence (default 180s).
        exactMethodOrNull(
            "${SC_ROOT}messages/inbox/titlebar/TitleBarInboxController\$attach\$1;",
            name = "onStateChanged",
        )?.let { method ->
            runCatching {
                val periodIdx = method.indexOfFirstOrThrow(what = "CONST_WIDE_16 poll interval") {
                    it.opcode == Opcode.CONST_WIDE_16
                }
                val reg = (method.getInstruction(periodIdx) as OneRegisterInstruction).registerA
                method.addInstructions(
                    periodIdx + 1,
                    """
                        invoke-static/range { v$reg .. v${reg + 1} }, $RUNTIME_CLASS->inboxPollSeconds(J)J
                        move-result-wide v$reg
                    """.trimIndent(),
                )
                patched++
            }
        }

        // 2. Release unnecessary ExoPlayer Wi-Fi wake lock when Battery Optimization is active.
        // Prefer setStayAwake(Z)V or the boolean method that directly drives WifiLock acquire/release;
        // compare parameterTypes via CharSequence::toString for reliable DEX type matching.
        mutableClassDefByOrNull("Landroidx/media3/common/util/WifiLockManager;")?.let { cls ->
            val boolMethods = cls.methods.filter { m ->
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Z")
            }
            val target = boolMethods.firstOrNull { it.name == "setStayAwake" }
                ?: boolMethods.singleOrNull()
                ?: boolMethods.lastOrNull { m ->
                    m.implementation?.instructions?.any { insn ->
                        insn.methodRefOrNull()?.definingClass == "Landroid/net/wifi/WifiManager\$WifiLock;"
                    } == true
                }
            target?.let { method ->
                method.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->keepWifiAwake(Z)Z
                        move-result p1
                    """.trimIndent(),
                )
                patched++
            }
        }

        if (patched == 0) {
            throw PatchException("Battery optimization patch matched 0 hooks (neither inbox polling nor WifiLockManager found).")
        }
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BATTERY_OPTIMIZATION)
    }
}
