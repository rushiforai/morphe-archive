/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/CustomHoldSpeedPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Customizable press-and-hold playback speed (1.5x–3.0x)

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
import app.zaxor.patches.netflix.shared.getPlaybackSpeedClampOwnerMethod
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ONE_POINT_FIVE_BITS = 0x3fc00000L // 1.5f
private const val TWO_POINT_ZERO_BITS = 0x40000000L // 2.0f
private const val ZERO_POINT_FIVE_BITS = 0x3f000000L // 0.5f

private val holdSpeedOption = intOption(
    key = "defaultHoldSpeedX10",
    default = 20,
    values = mapOf(
        "1.5x (Stock)" to 15,
        "2.0x" to 20,
        "2.5x" to 25,
        "3.0x" to 30,
    ),
    title = "Default press-and-hold speed",
    description = "Initial playback speed when pressing and holding the player screen (changeable live in Settings).",
    required = true,
) { it in 10..30 }

@Suppress("unused")
val customHoldSpeedPatch = bytecodePatch(
    name = "Custom hold-to-speedup rate",
    description = "Lets you customize Netflix's press-and-hold fast-forward speed (1.5x, 2.0x, 2.5x, or 3.0x) live in Settings. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    holdSpeedOption()

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_HOLD_SPEED)
        applyNetflixDefault("nf_hold_speed_x10", (holdSpeedOption.value ?: 20).toString())

        // 1. Idempotently raise upper speed clamp & get the exact (PlayerFragmentClass, setSpeedMethod) pair.
        ensurePlaybackSpeedClampRaised()
        val (speedOwnerType, speedMethodName) = getPlaybackSpeedClampOwnerMethod()

        // 2. Surgically trace every call to PlayerFragment's resolved setSpeed(float) (e.g. Lo/ovI;->a(F)V):
        //    walk backwards from each call to find the defining instruction of its float arg register;
        //    if it is literal 1.5f (CONST_HIGH16 or CONST, even when R8 hoists it), wrap ONLY that call!
        var holdHooked = 0
        val owners = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                val insns = m.implementation?.instructions ?: return@any false
                insns.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                            ref.definingClass == speedOwnerType &&
                                ref.name == speedMethodName &&
                                ref.returnType == "V" &&
                                ref.parameterTypes.map { it.toString() } == listOf("F")
                        } == true
                }
            }
            if (hits) owners += cls.type
        }

        fun isOnePointFiveLiteral(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean =
            (ins.opcode == Opcode.CONST_HIGH16 || ins.opcode == Opcode.CONST) &&
                (ins as? com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction)?.wideLiteral == ONE_POINT_FIVE_BITS

        for (owner in owners) {
            for (m in mutableClassDefBy(owner).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val call = insns[i]
                    if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = (call as ReferenceInstruction).reference as? MethodReference ?: continue
                    if (ref.definingClass != speedOwnerType || ref.name != speedMethodName ||
                        ref.returnType != "V" || ref.parameterTypes.map { it.toString() } != listOf("F")
                    ) continue

                    val argReg = when (call) {
                        is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> call.registerD
                        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> call.startRegister + 1
                        else -> continue
                    }

                    // Walk backwards for the defining instruction of argReg (handles R8 constant hoisting!)
                    var definedAs15 = false
                    for (j in (i - 1) downTo 0) {
                        val prev = insns[j]
                        if (prev is OneRegisterInstruction && prev.registerA == argReg) {
                            if (isOnePointFiveLiteral(prev)) {
                                definedAs15 = true
                                break
                            }
                            // Ignore pure reads (IF_*, RETURN, THROW, SPUT*, APUT*, IPUT*, MONITOR_*)
                            val writesA = prev.opcode.setsRegister()
                            if (writesA) break
                        }
                    }
                    if (!definedAs15) continue

                    m.addInstructions(
                        i,
                        """
                            const/high16 v$argReg, 0x3fc00000
                            invoke-static/range {v$argReg .. v$argReg}, $RUNTIME_CLASS->getHoldPlaybackSpeed(F)F
                            move-result v$argReg
                        """.trimIndent(),
                    )
                    holdHooked++
                }
            }
        }
        if (holdHooked == 0) throw PatchException("Netflix hold-to-fast-forward 1.5f call sites targeting $speedOwnerType->$speedMethodName not found")
    }
}
