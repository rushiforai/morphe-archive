package app.morphe.patches.torque.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** 320.0f and 480.0f: the default layouts are written for a 320 by 480 screen. */
private const val DESIGN_WIDTH = 0x43a00000
private const val DESIGN_HEIGHT = 0x43f00000

/**
 * Hands the position of each dial, readout and graph the default layout adds to [extensionClass],
 * which places it on the screen.
 *
 * Each method takes x and y in a 320 by 480 design (after an index into the sensors, for most), turns them into
 * pixels, and stores them with float-to-int. The extension's place(II)V gets the design position before that, and
 * its x(I)I and y(I)I get the pixels afterwards and return the ones to use.
 *
 * @return how many methods were hooked.
 */
fun BytecodePatchContext.hookDefaultPlacements(layoutClass: String, extensionClass: String): Int {
    var hooked = 0
    mutableClassDefBy(layoutClass).methods.forEach { method ->
        val implementation = method.implementation ?: return@forEach
        val instructions = implementation.instructions.toList()
        val literals = instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
        if (DESIGN_WIDTH !in literals || DESIGN_HEIGHT !in literals) return@forEach

        val parameters = method.parameterTypes.map { it.toString() }
        val leadingInts = parameters.takeWhile { it == "I" }.size
        if (leadingInts !in 2..3) return@forEach
        // p0 is this; x and y are the last two of the leading ints.
        val firstParameter = implementation.registerCount - parameters.sumOf { if (it == "J" || it == "D") 2 else 1 } - 1
        val xRegister = firstParameter + leadingInts - 1
        val yRegister = xRegister + 1

        val conversions = instructions.withIndex().filter { it.value.opcode == Opcode.FLOAT_TO_INT }.take(2)
        if (conversions.size < 2) return@forEach
        val pixelX = (conversions[0].value as OneRegisterInstruction).registerA
        val pixelY = (conversions[1].value as OneRegisterInstruction).registerA

        method.addInstructions(
            conversions[1].index + 1,
            """
                invoke-static { v$pixelX }, $extensionClass->x(I)I
                move-result v$pixelX
                invoke-static { v$pixelY }, $extensionClass->y(I)I
                move-result v$pixelY
            """,
        )
        method.addInstructions(0, "invoke-static/range { v$xRegister .. v$yRegister }, $extensionClass->place(II)V")
        hooked++
    }
    return hooked
}
