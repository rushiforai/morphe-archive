/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val APP_COLORS = "Lcom/weather/resources/AppColors;"

private val darkColorsInitializerFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, owner ->
        owner.type == "Lcom/weather/resources/DarkColors;" && method.name == "<clinit>"
    },
)

private val forecastSubtabsFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/sdui/rendernodes/tabs/ChicletSubTabsKt;" &&
            method.name == "ChicletSubTabs"
    },
)

@Suppress("unused")
val pitchBlackPatch = patch(
    name = "Pitch black",
    description = "Turns dark mode page, navigation bar and forecast tab backgrounds black.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Theme")

    execute {
        val initializer = darkColorsInitializerFingerprint.method
        val instructions = initializer.implementation!!.instructions
        initializer.addInstructions(
            instructions.indices.single { instructions[it].opcode == Opcode.RETURN_VOID },
            """
                const-wide v0, -0x100000000000000L
                sput-wide v0, Lcom/weather/resources/DarkColors;->dove:J
                sput-wide v0, Lcom/weather/resources/DarkColors;->pageBackground:J
            """,
        )

        val subtabs = forecastSubtabsFingerprint.method
        val calls = subtabs.implementation!!.instructions.withIndex().mapNotNull { (index, instruction) ->
            val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (instruction.opcode == Opcode.INVOKE_INTERFACE && method?.definingClass == APP_COLORS) {
                Triple(index, (instruction as FiveRegisterInstruction).registerC, method.name)
            } else {
                null
            }
        }
        val pureWhiteCalls = calls.filter { it.third == "getPureWhite-0d7_KjU" }
        if (pureWhiteCalls.size != 2) throw PatchException("Expected the selected label and forecast tab strip colors")
        // The first PureWhite read colors the selected label. Koala70 is used only for unselected pills in dark mode.
        for ((index, receiver) in listOf(pureWhiteCalls.last(), calls.single { it.third == "getKoala70-0d7_KjU" })) {
            subtabs.replaceInstruction(index, "invoke-interface {v$receiver}, $APP_COLORS->getPageBackground-0d7_KjU()J")
        }
    }
}
