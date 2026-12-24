package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// Hide the Shop tab.
//
// Adapted from R2bEEaton's walmart-morphe, RemoveShopPatch (GPL-3.0):
// https://github.com/R2bEEaton/walmart-morphe/blob/25ea2dd/patches/src/main/kotlin/app/template/patches/walmart/RemoveShopPatch.kt
// Two hooks: the end of the bottom bar setup (H1 in 26.38, X7 in 26.42.3),
// which hides the Shop button, and the RootActivity method that picks the
// first tab (G in 26.38, Q in 26.42.3), which opens My Items instead of Shop.
// Changed: Shop stays in Walmart's tab map, so links into Shop still open.
// Both are matched by signature, since their names change per build.
// ─────────────────────────────────────────────────────────────────────────────

private const val ROOT_ACTIVITY = "Lcom/walmart/glass/integration/root/RootActivity;"
private const val NAV_API = "Lglass/platform/navigation/api/"
private const val SHOP_TAB = "Lsemicoloncolonel/mobilestream/extension/walmart/ShopTab;"

internal object BottomBarSetupFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/walmart/glass/integration/navigation/") &&
            method.implementation != null &&
            method.parameterTypes.size == 4 &&
            method.parameterTypes[0] == ROOT_ACTIVITY &&
            method.parameterTypes[1] == "Ljava/lang/String;" &&
            method.parameterTypes[2].toString().startsWith(NAV_API)
    },
)

internal object FirstTabFingerprint : Fingerprint(
    definingClass = ROOT_ACTIVITY,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    custom = { method, _ -> method.returnType.startsWith(NAV_API) },
)

// Part of shoppingListToolsPatch: runs only when its "hideShop" option is on.
internal val hideShopTabPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(shoppingListToolsPatch, "hideShop")) return@execute

        BottomBarSetupFingerprint.method.insertBeforeEachReturn(
            "invoke-static/range { p1 .. p1 }, $SHOP_TAB->hideButton(Landroid/app/Activity;)V",
        )

        FirstTabFingerprint.method.apply {
            val tabType = returnType
            instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
                .reversed()
                .forEach { (index, register) ->
                    val oldLocation = instructions[index].location
                    val incoming = oldLocation.labels.toList()
                    addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $SHOP_TAB->startTab(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$register
                            check-cast v$register, $tabType
                        """,
                    )
                    val first = instructions[index].location
                    incoming.forEach {
                        oldLocation.labels.remove(it)
                        first.labels.add(it)
                    }
                }
            // Added last, so the return indexes above were not shifted by it.
            addInstructions(0, "invoke-static { p1 }, $SHOP_TAB->noteRequest(Ljava/lang/String;)V")
        }
    }
}
