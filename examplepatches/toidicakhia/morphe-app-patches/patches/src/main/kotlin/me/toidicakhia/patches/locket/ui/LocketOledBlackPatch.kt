package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val OLED_THEME = "Lme/toidicakhia/extension/locket/ui/LocketOledTheme;"

@Suppress("unused")
val locketOledBlackPatch = bytecodePatch(
    name = "Pure black for OLED screens",
    description = "Applies pure #000000 black backgrounds to dark surfaces and system bars for OLED displays. Toggleable in Locket Extra.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markOledBlackPatchApplied()V")
        }
        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            "invoke-static/range {p0 .. p0}, $OLED_THEME->apply(Landroid/app/Activity;)V"
        )

        // Locket builds its Compose UI with hard-coded near-black Color literals
        // (0xFF242424, 0xFF060505, ...). Inline View backgrounds cannot reach them,
        // so feed every dark opaque color literal through the runtime OLED hook.
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lme/toidicakhia/") ||
                classDef.type.startsWith("Landroidx/") ||
                classDef.type.startsWith("Lkotlin/") ||
                classDef.type.startsWith("Lkotlinx/") ||
                classDef.type.startsWith("Landroid/")
            ) {
                return@classDefForEach
            }
            val darkMethods = classDef.methods.mapNotNull { method ->
                val implementation = method.implementation ?: return@mapNotNull null
                val indices = implementation.instructions.withIndex().mapNotNull { (index, instruction) ->
                    if (instruction.opcode != Opcode.CONST_WIDE) return@mapNotNull null
                    val literal = (instruction as? WideLiteralInstruction)?.wideLiteral ?: 0L
                    if (isDarkSurfaceLiteral(literal)) index else null
                }
                if (indices.isEmpty()) null else method to indices
            }
            if (darkMethods.isEmpty()) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef)
            for ((originalMethod, indices) in darkMethods) {
                val method = mutableClass.methods.first { it.name == originalMethod.name && it.parameterTypes == originalMethod.parameterTypes && it.returnType == originalMethod.returnType }
                val originalInstructions = originalMethod.implementation!!.instructions.toList()
                for (index in indices.sortedDescending()) {
                    val instruction = originalInstructions[index]
                    val register = (instruction as OneRegisterInstruction).registerA
                    val nextRegister = register + 1
                    method.addInstructions(
                        index + 1,
                        "invoke-static/range {v" + register + " .. v" + nextRegister + "}, $OLED_THEME->darken(J)J\n" +
                            "move-result-wide v" + register
                    )
                }
            }
        }
    }
}

private fun isDarkSurfaceLiteral(color: Long): Boolean {
    if ((color ushr 32) != 0L) return false
    if (((color ushr 24) and 0xFFL) != 0xFFL) return false
    val r = ((color ushr 16) and 0xFFL).toInt()
    val g = ((color ushr 8) and 0xFFL).toInt()
    val b = (color and 0xFFL).toInt()
    val hi = maxOf(r, g, b)
    val lo = minOf(r, g, b)
    return hi > 0 && hi <= 0x40 && hi - lo <= 0x10
}
