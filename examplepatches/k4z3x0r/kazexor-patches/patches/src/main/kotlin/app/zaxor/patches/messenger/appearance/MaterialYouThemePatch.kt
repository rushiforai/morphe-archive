/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/MaterialYouThemePatch.kt
// Kotlin / Morphe Patcher 2.7 / Material You dynamic Monet dark theme (API 31+ Monet, API 26-30 CIE L*a*b* fallback)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_W3_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DARK_COLOR_SCHEME = "Lcom/facebook/mig/scheme/schemes/DarkColorScheme;"

private val DARK_SURFACE_FIELDS = mapOf(
    0xFF080809.toInt() to "DARK_080809",
    0xFF1C1C1D.toInt() to "DARK_1C1C1D",
    0xFF252728.toInt() to "DARK_252728",
    0xFF333334.toInt() to "DARK_333334",
    0xFF323339.toInt() to "DARK_323339",
)

@Suppress("unused")
val materialYouThemePatch = bytecodePatch(
    name = "Material You dynamic theme",
    description = "Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MATERIAL_YOU_THEME)
        var hooked = 0

        // 1) Mig DarkColorScheme token color resolver
        classDefByOrNull(DARK_COLOR_SCHEME)?.let { cls ->
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "I" && m.parameterTypes.size == 1 && m.implementation != null &&
                    m.implementation!!.instructions.any { ins ->
                        ins.opcode == Opcode.INVOKE_INTERFACE &&
                            ((ins as ReferenceInstruction).reference as? MethodReference)?.let {
                                it.returnType == "I" && it.parameterTypes.isEmpty()
                            } == true
                    }
            }
            if (target != null) {
                val m = mutableClassDefBy(cls).methods.first { it.hookId() == target.hookId() }
                val code = m.implementation!!.instructions.toList()
                for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                    val r = (code[retIdx] as OneRegisterInstruction).registerA
                    m.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$r .. v$r}, $APPEARANCE_W3_CLASS->remapMaterialYouDarkColor(I)I",
                    )
                    m.addInstructions(
                        retIdx + 1,
                        """
                            move-result v$r
                            return v$r
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        // 2) Replace the 5 hardcoded dark-surface ARGB constants with volatile Monet-synced static fields
        val constClasses = LinkedHashSet<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.CONST && (ins as NarrowLiteralInstruction).narrowLiteral in DARK_SURFACE_FIELDS
                } == true
            }
            if (hits) constClasses.add(cls.type)
        }
        for (clsType in constClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (idx in code.indices) {
                    val ins = code[idx]
                    if (ins.opcode != Opcode.CONST) continue
                    val field = DARK_SURFACE_FIELDS[(ins as NarrowLiteralInstruction).narrowLiteral] ?: continue
                    val r = (ins as OneRegisterInstruction).registerA
                    if (r < 256) {
                        m.replaceInstruction(idx, "sget v$r, $APPEARANCE_W3_CLASS->$field:I")
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger materialYouTheme: Could not hook DarkColorScheme or dark surface constants")
        }
    }
}
