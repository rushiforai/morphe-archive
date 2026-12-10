/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PlayerABLoopPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Precision A-B Loop & In-Player Quick Toolbox

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.escapeSmali
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val playerABLoopPatch = bytecodePatch(
    name = "Player A-B Loop & Quick Toolbox",
    description = "Adds a compact draggable \"X0R\" Quick Toolbox pill in the player for precision A-B dialogue looping (language learning), local watch-time tracking, and 1-tap access to Audio Boost, Night Filter, OLED Blackout, and Sleep Timer. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val showToolboxPill by booleanOption(
        key = "showPlayerToolboxPill",
        default = true,
        title = "Show draggable X0R pill inside player",
        description = "Displays a subtle translucent floating pill inside PlayerActivity for 1-tap A-B Loop and quick settings.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_AB_LOOP)
        applyNetflixDefault("nf_show_toolbox_pill", (showToolboxPill == true).toString())

        var seekMethodName: String? = null
        var fragmentHooked = 0
        var positionHooked = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 1. Locate PlayerFragmentV2 directly via its seekTo(long) log string
            val isPlayerFragment = cls.methods.any {
                "_seekToTimestampOfCurrentPlayable: Playback session is null. Cannot seek to timestamp." in it.stringConstants()
            }
            if (isPlayerFragment) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    val impl = m.implementation ?: continue
                    if (seekMethodName == null &&
                        m.returnType == "V" &&
                        m.paramTypeStrings() == listOf("J") &&
                        "_seekToTimestampOfCurrentPlayable: Playback session is null. Cannot seek to timestamp." in m.stringConstants()
                    ) {
                        seekMethodName = m.name
                    }
                    if (fragmentHooked == 0 && m.parameterTypes.isEmpty() && m.returnType == "Z") {
                        val callsElapsed = impl.instructions.any { ins ->
                            (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                    ref.definingClass == "Landroid/os/SystemClock;" && ref.name == "elapsedRealtime"
                                } == true
                        }
                        if (callsElapsed) {
                            m.addInstructions(
                                0,
                                "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->registerActivePlayerFragment(Ljava/lang/Object;)V",
                            )
                            fragmentHooked++
                        }
                    }
                }
            }

            // 2. Locate PlaylistVideoView ("PlaylistVideoView"): hook its 0-arg current-position getter ()J
            if (positionHooked == 0 && cls.methods.any { "PlaylistVideoView" in it.stringConstants() }) {
                val posMethod = cls.methods.firstOrNull { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes.isEmpty() &&
                        m.returnType == "J" &&
                        m.implementation != null &&
                        m.implementation!!.instructions.any { ins ->
                            (ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                    ref.parameterTypes.isEmpty() && ref.returnType == "J"
                                } == true
                        }
                }
                if (posMethod != null) {
                    val mutPos = mutableClassDefBy(cls.type).methods.first {
                        it.name == posMethod.name && it.parameterTypes.isEmpty() && it.returnType == "J"
                    }
                    val insns = mutPos.implementation!!.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode != Opcode.RETURN_WIDE) continue
                        val reg = (insns[i] as OneRegisterInstruction).registerA
                        mutPos.addInstructions(
                            i,
                            "invoke-static/range { v$reg .. v${reg + 1} }, $RUNTIME_CLASS->onPlaybackPositionMs(J)V",
                        )
                        positionHooked++
                    }
                }
            }
        }

        val resolvedSeek = seekMethodName
            ?: throw PatchException("Netflix PlayerFragment seekTo(long) method not found")
        if (fragmentHooked == 0) {
            throw PatchException("Netflix PlayerFragment heartbeat registration method not found")
        }
        if (positionHooked == 0) {
            throw PatchException("Netflix PlaylistVideoView currentPosition()J method not found")
        }

        val onCreate = ensureApplicationOnCreateHooked()
        val insertAt = onCreate.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
        }.let { if (it >= 0) it + 1 else 0 }
        onCreate.addInstructions(
            insertAt,
            """
                const-string v0, "${escapeSmali(resolvedSeek)}"
                invoke-static { v0 }, $RUNTIME_CLASS->configurePlayerSeekMethod(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
