/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/SkipStartupSplashPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Skip Netflix startup splash video & Tudum sound

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val LAUNCH_ACTIVITY_DESC = "Lcom/netflix/mediaclient/ui/launch/LaunchActivity;"

@Suppress("unused")
val skipStartupSplashPatch = bytecodePatch(
    name = "Skip startup splash & Tudum sound",
    description = "Skips the full-screen animated Netflix startup logo video and Tudum audio cue for ~1.5s faster cold launch and quiet late-night opening. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.SKIP_STARTUP_SPLASH)

        var splashHooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val strings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("AppSplash" !in strings || "splashVideoLoad" !in strings) return@classDefForEach

            val playedFlagField = cls.fields.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z"
            } ?: return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)

            // 1. Mark the built-in static played flag true at entry of d(LaunchActivity) so Netflix takes
            //    its own instant fast-path (hides VideoView, emits BehaviorSubject=true, returns immediately).
            val showMethod = mutCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.paramTypeStrings() == listOf(LAUNCH_ACTIVITY_DESC) &&
                    it.implementation != null &&
                    it.implementation!!.registerCount > 2
            }
            if (showMethod != null) {
                showMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldSkipStartupSplash()Z
                        move-result v0
                        if-eqz v0, :zaxor_keep_splash
                        const/4 v0, 0x1
                        sput-boolean v0, ${cls.type}->${playedFlagField.name}:Z
                    """.trimIndent(),
                    ExternalLabel("zaxor_keep_splash", showMethod.getInstruction(0)),
                )
                splashHooked++
            }

            // 2. Also short-circuit the splash completion wait helper e(Observable, Runnable) to run immediately.
            val waitMethod = mutCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes.size == 2 &&
                    it.parameterTypes[1].toString() == "Ljava/lang/Runnable;" &&
                    it.implementation != null &&
                    it.implementation!!.registerCount > 3
            }
            if (waitMethod != null) {
                waitMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldSkipStartupSplash()Z
                        move-result v0
                        if-eqz v0, :zaxor_wait_splash
                        invoke-interface/range { p2 .. p2 }, Ljava/lang/Runnable;->run()V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_wait_splash", waitMethod.getInstruction(0)),
                )
            }
        }

        if (splashHooked == 0) {
            throw PatchException("Netflix AppSplash controller (splashVideoLoad) not found")
        }
    }
}
