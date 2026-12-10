/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisableAutoplayPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Disable autoplay previews & next-episode (R8-resilient)
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableAutoplayPatch = bytecodePatch(
    name = "Disable autoplay",
    description = "Stops Netflix from auto-playing preview trailers while browsing and/or auto-advancing to the next episode. Each option is toggleable live in Settings. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val disablePreviews by booleanOption(
        key = "disablePreviews",
        default = true,
        title = "Stop preview autoplay",
        description = "Stops preview trailers from auto-playing while browsing.",
        required = true,
    )
    val disableNextEpisode by booleanOption(
        key = "disableNextEpisode",
        default = true,
        title = "Stop next-episode autoplay",
        description = "Stops the next episode from starting automatically when one ends.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_AUTOPLAY)
        applyNetflixDefault("nf_disable_previews", (disablePreviews == true).toString())
        applyNetflixDefault("nf_disable_next_episode", (disableNextEpisode == true).toString())

        // Resolve UserProfile implementations structurally via JSON serialization keys
        // ("disableVideoMerchAutoPlay" & "autoPlayOn") so R8-renamed getters (e.g. e()Z & p()Z) are caught.
        val profileMethodsToHook = mutableMapOf<String, MutableSet<Pair<String, String>>>() // class -> (method, runtimeWrapper)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val str = insns[i].stringConstantOrNull() ?: continue
                    if (str != "disableVideoMerchAutoPlay" && str != "autoPlayOn") continue
                    // Look back a few instructions for INVOKE_VIRTUAL/INTERFACE on `this` returning Z
                    for (j in (i - 1) downTo maxOf(0, i - 6)) {
                        val prev = insns[j]
                        if (prev.opcode == Opcode.INVOKE_VIRTUAL || prev.opcode == Opcode.INVOKE_INTERFACE) {
                            val ref = (prev as ReferenceInstruction).reference as? MethodReference ?: continue
                            if (ref.returnType == "Z" && ref.parameterTypes.isEmpty()) {
                                val wrapper = if (str == "disableVideoMerchAutoPlay") "shouldDisablePreviews" else "shouldAllowNextEpisode"
                                profileMethodsToHook.getOrPut(cls.type) { mutableSetOf() }.add(ref.name to wrapper)
                                break
                            }
                        }
                    }
                }
            }
            // Also catch un-obfuscated getters if present on older builds
            for (m in cls.methods) {
                if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null) {
                    if (m.name == "disableVideoMerchAutoPlay") {
                        profileMethodsToHook.getOrPut(cls.type) { mutableSetOf() }.add(m.name to "shouldDisablePreviews")
                    } else if (m.name == "isAutoPlayEnabled") {
                        profileMethodsToHook.getOrPut(cls.type) { mutableSetOf() }.add(m.name to "shouldAllowNextEpisode")
                    }
                }
            }
        }

        if (profileMethodsToHook.isEmpty()) {
            throw PatchException("Netflix autoplay profile getters not found")
        }

        var hookedCount = 0
        for ((ownerType, pairs) in profileMethodsToHook) {
            val mutCls = mutableClassDefBy(ownerType)
            for ((methodName, wrapper) in pairs) {
                mutCls.methods.firstOrNull {
                    it.name == methodName && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
                }?.let {
                    it.wrapBooleanReturn(wrapper)
                    hookedCount++
                }
            }
        }
        if (hookedCount == 0) {
            throw PatchException("Failed to hook any Netflix autoplay getters")
        }
    }
}
