/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/DoubleBackExitPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Double-Back to exit root Netflix Activity

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAYER_ACTIVITY_DESC = "Lcom/netflix/mediaclient/ui/player/PlayerActivity;"

@Suppress("unused")
val doubleBackExitPatch = patch(
    name = "Double-Back to exit",
    description = "Prevents accidental app exits from Netflix's root screen by requiring a second Back press within 2 seconds, without interfering with fragment/player Back or Android 13+ Predictive Back. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DOUBLE_BACK_EXIT)

        // Walk up the Activity superclass hierarchy from PlayerActivity (zero hardcoded obfuscated Lo/* names).
        val chain = mutableListOf<String>()
        var cursor: String? = PLAYER_ACTIVITY_DESC
        while (cursor != null && !cursor.startsWith("Landroid/") && !cursor.startsWith("Ljava/")) {
            val def = classDefByOrNull(cursor) ?: break
            chain += cursor
            cursor = def.superclass
        }

        // Strategy A (Preferred): hook ComponentActivity's static Activity.super.onBackPressed() fallback
        // (invoked by OnBackPressedDispatcher ONLY after all AndroidX fragments, sheets, and callbacks decline).
        for (clsType in chain) {
            val def = classDefByOrNull(clsType) ?: continue
            val fallback = def.methods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == clsType &&
                    m.implementation != null &&
                    m.implementation!!.registerCount >= 2 &&
                    m.implementation!!.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                (ref.definingClass == "Landroid/app/Activity;" || ref.definingClass == def.superclass) &&
                                    ref.name == "onBackPressed" &&
                                    ref.parameterTypes.isEmpty() &&
                                    ref.returnType == "V"
                            } == true
                    }
            }
            if (fallback != null) {
                val mut = mutableClassDefBy(def).methods.first {
                    it.name == fallback.name && it.parameterTypes == fallback.parameterTypes && it.returnType == fallback.returnType
                }
                mut.addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockBackExit(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_back_exit
                        return-void
                        :zaxor_allow_back_exit
                        nop
                    """.trimIndent(),
                )
                return@execute
            }
        }

        // Strategy B (Fallback): walk TOP-DOWN from ComponentActivity downward (skipping PlayerActivity)
        // so we always hook the shared Activity base class rather than a player-only subclass.
        for (clsType in chain.asReversed()) {
            if (clsType == PLAYER_ACTIVITY_DESC) continue
            val def = classDefByOrNull(clsType) ?: continue
            val backMethod = def.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onBackPressed" &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "V" &&
                    m.implementation != null &&
                    m.implementation!!.registerCount >= 2
            }
            if (backMethod != null) {
                val mut = mutableClassDefBy(def).methods.first {
                    it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
                mut.addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockBackExit(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_back_exit
                        return-void
                        :zaxor_allow_back_exit
                        nop
                    """.trimIndent(),
                )
                return@execute
            }
        }

        throw PatchException("Netflix Activity onBackPressed exit hook target not found in hierarchy $chain")
    }
}
