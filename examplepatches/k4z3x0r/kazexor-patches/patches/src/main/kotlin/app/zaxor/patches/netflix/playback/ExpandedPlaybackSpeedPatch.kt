/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/ExpandedPlaybackSpeedPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Expanded 3.0x speed slider & persistent playback speed

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensurePlaybackSpeedClampRaised
import app.zaxor.patches.netflix.shared.escapeSmali
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SLIDER_MIN_HALF_BITS = 0x3f000000L // 0.5f
private const val SLIDER_MAX_ONE_HALF_BITS = 0x3fc00000L // 1.5f
private const val EXO_TIME_UNSET = -9223372036854775807L

@Suppress("unused")
val expandedPlaybackSpeedPatch = bytecodePatch(
    name = "Expanded & persistent playback speed",
    description = "Raises Netflix's speed slider limit above 1.5x (up to 3.0x) and automatically remembers & reapplies your chosen playback speed across episodes and movies. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultSpeedX100 by intOption(
        key = "defaultPersistentSpeedX100",
        default = 125,
        values = mapOf(
            "1.0x" to 100,
            "1.25x" to 125,
            "1.5x" to 150,
            "1.75x" to 175,
            "2.0x" to 200,
            "2.5x" to 250,
            "3.0x" to 300,
        ),
        title = "Default persistent playback speed",
        description = "Initial saved playback speed when enabled (automatically updated when you change speed in player).",
        required = true,
    ) { it in 50..300 }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PERSISTENT_PLAYBACK_SPEED)
        applyNetflixDefault("nf_persistent_speed_x100", (defaultSpeedX100 ?: 125).toString())

        // 1. Raise upper speed clamp in PlayerFragment.a(float) and discover session interface + setSpeed(F)V
        val (sessionIface, setSpeedMethod) = ensurePlaybackSpeedClampRaised()
        if (sessionIface.isEmpty() || setSpeedMethod.isEmpty()) {
            throw PatchException("Netflix playback session speed interface not resolved")
        }

        var sliderHooked = 0
        var selectorCaptureHooked = 0
        var sessionApplyHooked = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 2. Widen Compose speed slider ceiling (0.5f..1.5f -> 0.5f..getSpeedSliderMax(1.5f))
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" && it.implementation != null }
            if (clinit != null) {
                val cInsns = clinit.implementation!!.instructions
                val hasHalf = cInsns.any { it.opcode == Opcode.CONST_HIGH16 && (it as WideLiteralInstruction).wideLiteral == SLIDER_MIN_HALF_BITS }
                val hasOneHalf = cInsns.any { it.opcode == Opcode.CONST_HIGH16 && (it as WideLiteralInstruction).wideLiteral == SLIDER_MAX_ONE_HALF_BITS }
                if (hasHalf && hasOneHalf) {
                    val mutCls = mutableClassDefBy(cls.type)
                    for (m in mutCls.methods) {
                        val impl = m.implementation ?: continue
                        val insns = impl.instructions.toList()
                        for (i in insns.indices.reversed()) {
                            val ins = insns[i]
                            if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                            val pTypes = ref.parameterTypes.map { it.toString() }
                            if (pTypes == listOf("F", "F") && ref.returnType.startsWith("L")) {
                                val maxReg = when (ins) {
                                    is FiveRegisterInstruction -> ins.registerD
                                    is RegisterRangeInstruction -> ins.startRegister + 1
                                    else -> -1
                                }
                                if (maxReg >= 0) {
                                    m.addInstructions(
                                        i,
                                        """
                                            invoke-static/range { v$maxReg .. v$maxReg }, $RUNTIME_CLASS->getSpeedSliderMax(F)F
                                            move-result v$maxReg
                                        """.trimIndent(),
                                    )
                                    sliderHooked++
                                }
                            } else if (ins.opcode == Opcode.INVOKE_STATIC_RANGE &&
                                pTypes.size >= 10 &&
                                pTypes[0] == "F" &&
                                pTypes[3] == "Z" &&
                                pTypes[5] == "I"
                            ) {
                                // Scale Compose Slider `steps` (stock=3 for 0.5..1.5) so ticks stay on clean 0.25x steps!
                                val stepsReg = (ins as RegisterRangeInstruction).startRegister + 5
                                m.addInstructions(
                                    i,
                                    """
                                        invoke-static/range { v$stepsReg .. v$stepsReg }, $RUNTIME_CLASS->getSpeedSliderSteps(I)I
                                        move-result v$stepsReg
                                    """.trimIndent(),
                                )
                                sliderHooked++
                            }
                        }
                    }
                }
            }

            // 3. Save user's chosen speed whenever playbackSpeedSelector fires
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if ("playbackSpeedSelector" !in m.stringConstants()) continue
                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val insns = mutMethod.implementation!!.instructions.toList()
                val tagIdx = insns.indexOfFirst { it.stringConstantOrNull() == "playbackSpeedSelector" }
                if (tagIdx <= 0) continue
                for (i in (tagIdx - 1) downTo maxOf(0, tagIdx - 18)) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Ljava/lang/Float;" && ref.name == "valueOf" && ref.parameterTypes.map { it.toString() } == listOf("F")) {
                        val fReg = when (ins) {
                            is FiveRegisterInstruction -> ins.registerC
                            is RegisterRangeInstruction -> ins.startRegister
                            else -> -1
                        }
                        if (fReg >= 0) {
                            mutMethod.addInstructions(
                                i,
                                "invoke-static/range { v$fReg .. v$fReg }, $RUNTIME_CLASS->onUserSelectedPlaybackSpeed(F)V",
                            )
                            selectorCaptureHooked++
                            break
                        }
                    }
                }
            }

            // 4. Auto-apply persisted playback speed when ExoPlayer session begins playback (setPlayWhenReady(Z)V)
            if (cls.interfaces.contains(sessionIface)) {
                val hasSetSpeed = cls.methods.any {
                    it.name == setSpeedMethod && it.paramTypeStrings() == listOf("F") && it.returnType == "V"
                }
                val getSpeedMethod = cls.methods.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "F"
                }?.name ?: ""
                if (hasSetSpeed) {
                    val playReady = cls.methods.firstOrNull { m ->
                        !AccessFlags.STATIC.isSet(m.accessFlags) &&
                            m.paramTypeStrings() == listOf("Z") &&
                            m.returnType == "V" &&
                            m.implementation != null &&
                            m.implementation!!.registerCount >= 6 &&
                            m.implementation!!.instructions.any { ins ->
                                ins.opcode == Opcode.CONST_WIDE && (ins as WideLiteralInstruction).wideLiteral == EXO_TIME_UNSET
                            }
                    }
                    if (playReady != null) {
                        val mutMethod = mutableClassDefBy(cls.type).methods.first {
                            it.name == playReady.name && it.parameterTypes == playReady.parameterTypes && it.returnType == playReady.returnType
                        }
                        mutMethod.addInstructions(
                            0,
                            """
                                move-object/from16 v0, p0
                                move/from16 v1, p1
                                const-string v2, "${escapeSmali(setSpeedMethod)}"
                                const-string v3, "${escapeSmali(getSpeedMethod)}"
                                invoke-static {v0, v1, v2, v3}, $RUNTIME_CLASS->applyPersistentSpeedIfNeeded(Ljava/lang/Object;ZLjava/lang/String;Ljava/lang/String;)V
                            """.trimIndent(),
                        )
                        sessionApplyHooked++
                    }
                }
            }
        }

        if (sessionApplyHooked == 0) {
            throw PatchException("Netflix playback session setPlayWhenReady hook not found for $sessionIface")
        }
        if (sliderHooked == 0) {
            throw PatchException("Netflix Compose speed slider ceiling hook not found (selectorCaptureHooked=$selectorCaptureHooked)")
        }
    }
}
