package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BROWSER_PREFIX = "browser:"
private const val STARTPAGE_STR = "startpage"
private const val SPACE_STR = "space"

/**
 * In Lawnchair's ActionsSectionBuilder.build(), the action rows are added as:
 *   0: "Search for more apps" (MarketSearch)
 *   1: "Search on Google" (WebSearch)
 *   2: SPACE divider
 *
 * When both action rows are present, swap indices 0 and 1 right before the SPACE divider is
 * added so "Search on Google" appears first and "Search for more apps" appears second.
 */
@Suppress("unused")
val lawnchairSearchActionsOrderPatch = patch(
    name = "Put web search before Play Store search",
    description = "Swaps Lawnchair's App Search action rows so 'Search on Google' (web search) appears above 'Search for more apps'.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    execute {
        val targetClassDef = classDefByStrings(BROWSER_PREFIX).firstOrNull { classDef ->
            classDef.methods.any { method ->
                method.returnType == "Ljava/util/List;" &&
                    method.hasString(BROWSER_PREFIX) &&
                    method.hasString(STARTPAGE_STR) &&
                    method.hasString(SPACE_STR)
            }
        } ?: throw PatchException("Could not find Lawnchair ActionsSectionBuilder.build()")

        val mutableClass = mutableClassDefBy(targetClassDef)
        val buildMethod = mutableClass.methods.firstOrNull { m ->
            m.returnType == "Ljava/util/List;" &&
                m.instructions.any { it.stringOrNull() == BROWSER_PREFIX } &&
                m.instructions.any { it.stringOrNull() == STARTPAGE_STR } &&
                m.instructions.any { it.stringOrNull() == SPACE_STR }
        } ?: throw PatchException("Could not locate build() in ${targetClassDef.type}")

        val insns = buildMethod.instructions
        val spaceIdx = insns.indexOfLast { it.stringOrNull() == SPACE_STR }
        if (spaceIdx <= 0) {
            throw PatchException("Missing '$SPACE_STR' divider in ${targetClassDef.type}.${buildMethod.name}")
        }

        val retIdx = (spaceIdx until insns.size).firstOrNull { insns[it].opcode == Opcode.RETURN_OBJECT }
            ?: throw PatchException("Missing return-object after '$SPACE_STR' in ${targetClassDef.type}.${buildMethod.name}")
        val listReg = (insns[retIdx] as OneRegisterInstruction).registerA

        buildMethod.addInstructions(
            spaceIdx,
            """
                invoke-virtual {v$listReg}, Ljava/util/ArrayList;->size()I
                move-result t0
                const/4 t1, 0x2
                if-lt t0, t1, :skip_swap_actions
                const/4 t0, 0x0
                const/4 t1, 0x1
                invoke-static {v$listReg, t0, t1}, Ljava/util/Collections;->swap(Ljava/util/List;II)V
                :skip_swap_actions
                nop
            """.trimIndent(),
        )
    }
}

private fun com.android.tools.smali.dexlib2.iface.Method.hasString(value: String): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { it.stringOrNull() == value }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringOrNull(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}
