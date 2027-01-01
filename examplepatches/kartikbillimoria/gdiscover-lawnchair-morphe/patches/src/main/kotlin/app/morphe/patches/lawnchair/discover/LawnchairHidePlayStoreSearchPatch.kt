package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BROWSER_PREFIX = "browser:"
private const val STARTPAGE_STR = "startpage"
private const val SPACE_STR = "space"
private const val ARRAYLIST_ADD_SIG = "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"

/**
 * Removes the "Search for more apps" (Play Store) action row from Lawnchair 16's App Search
 * results while keeping the "Search on Google" web search row intact.
 *
 * Safe to combine with "Put web search before Play Store search" (which guards `size >= 2`).
 */
@Suppress("unused")
val lawnchairHidePlayStoreSearchPatch = patch(
    name = "Hide Play Store search row",
    description = "Removes the 'Search for more apps' (Play Store) row from Lawnchair 16 App Search results while keeping web search.",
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
                    method.hasStringLiteral(BROWSER_PREFIX) &&
                    method.hasStringLiteral(STARTPAGE_STR) &&
                    method.hasStringLiteral(SPACE_STR)
            }
        } ?: throw PatchException("Could not find Lawnchair ActionsSectionBuilder.build()")

        val mutableClass = mutableClassDefBy(targetClassDef)
        val buildMethod = mutableClass.methods.firstOrNull { m ->
            m.returnType == "Ljava/util/List;" &&
                m.hasStringLiteral(BROWSER_PREFIX) &&
                m.hasStringLiteral(STARTPAGE_STR) &&
                m.hasStringLiteral(SPACE_STR)
        } ?: throw PatchException("Could not locate build() in ${targetClassDef.type}")

        val insns = buildMethod.instructions
        val browserIdx = insns.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == BROWSER_PREFIX
        }
        if (browserIdx <= 0) {
            throw PatchException("Missing '$BROWSER_PREFIX' in ${targetClassDef.type}.${buildMethod.name}")
        }

        // The last ArrayList.add(Object) before "browser:" appends the MarketSearch (Play Store) target.
        val marketAddIdx = (0 until browserIdx).lastOrNull { idx ->
            insns[idx].invokeRefOrNull() == ARRAYLIST_ADD_SIG
        } ?: throw PatchException("Missing MarketSearch ArrayList.add() in ${targetClassDef.type}.${buildMethod.name}")

        buildMethod.replaceInstruction(marketAddIdx, "nop")
    }
}
