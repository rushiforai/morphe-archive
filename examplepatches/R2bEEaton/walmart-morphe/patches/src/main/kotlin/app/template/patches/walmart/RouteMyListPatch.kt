package app.template.patches.walmart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/template/extension/extension/WalmartRouteMyList;"
private const val INSTOREMAPS = "Lcom/walmart/glass/instoremaps"
private const val ITEM_DETAILS = "$INSTOREMAPS/api/model/InstoreMapsItemDetails;"

// Route My List's shop-to-light capability check: a (InstoreMapsItemDetails)Z method on the
// route view model itself (Ee in 26.38, ef in 26.49.1).
private fun MethodReference.isShelfLabelCheck(viewModel: String) =
    definingClass == viewModel && returnType == "Z" &&
        parameterTypes.size == 1 && parameterTypes[0].toString() == ITEM_DETAILS

private fun Method.findShelfLabelCheckCall(): Int =
    implementation?.instructions?.indexOfFirst { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.isShelfLabelCheck(definingClass) == true
    } ?: -1

private fun ClassDef.isCarouselClickListener() =
    type.startsWith("$INSTOREMAPS/view/") && interfaces.contains("$INSTOREMAPS/adapter/c\$a;")

val walmartCompatibility = Compatibility(
    name = "Walmart",
    packageName = "com.walmart.android",
    appIconColor = 0x0071CE,
    // Preferred download type for Morphe Manager's APKMirror link.
    apkFileType = ApkFileType.APK,
    targets = listOf(
        AppTarget(version = "26.49.1"),
    ),
)

// Hook ChecklistFragment.onViewCreated to inject the map icon next to "Reset checklist"
object ChecklistFragmentViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/lists/view/lists/ChecklistFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

// Route My List's native fragment owns both the real shelf-label capability check and its
// timer/cooldown state. Hook it after its layout is created so the extension can ask that
// state machine to render, then present the native action as a compact affordance.
// In Route My List's ViewModel (viewmodel/t in 26.49.1, j in 26.38), Walmart hardcoded ESL
// flashing so that only the very first item on the route (loop index == 0, isFirstItem) has
// showFlash set to true. For all subsequent items (index > 0), showFlash is forced to false.
// Nop-ing the if-nez check right before the shop-to-light capability call (ef, was Ee) makes
// isFirstItem evaluate to true for every item in the route so any stop with an ESL tag can flash.
// Matched structurally, since R8 renames the class and method every release.
object RouteMyListViewModelPinsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type.startsWith("$INSTOREMAPS/viewmodel/") && method.findShelfLabelCheckCall() >= 0
    },
)

object NativeRouteMyListViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/instoremaps/view/InStoreMapsMultiItemLocatorFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

object InStoreMapsBaseFragmentDestroyViewFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/instoremaps/view/InStoreMapsBaseFragment;",
    name = "onDestroyView",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
)

// The native carousel callback (view/C0 in 26.49.1, d0 in 26.38) implements the item carousel
// adapter's listener interface. Its checkbox handler (d) mutates the view model synchronously;
// adding our callback immediately after it lets the extension advance only after that mutation.
object NativeRouteMyListCheckboxFingerprint : Fingerprint(
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("$INSTOREMAPS/model/c;", "Landroid/view/View;"),
    custom = { _, classDef -> classDef.isCarouselClickListener() },
)

// g is the "Add back to list" callback when an item is uncompleted in the map carousel.
object NativeRouteMyListAddBackFingerprint : Fingerprint(
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("$INSTOREMAPS/model/c;", "Landroid/view/View;"),
    custom = { _, classDef -> classDef.isCarouselClickListener() },
)

// Route My List installs its focus-change Function2 via itemCarouselView.setOnItemFocused(...).
// Since 26.49 R8 merges that lambda into a class shared with unrelated screens, so the extension
// wraps the callback here instead of hooking the lambda.
object ItemCarouselSetOnItemFocusedFingerprint : Fingerprint(
    definingClass = "$INSTOREMAPS/view/ItemCarouselView;",
    name = "setOnItemFocused",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lkotlin/jvm/functions/Function2;"),
)

// Walmart's shop-to-light flash state, Running(itemId, storeId, startElapsedRealtimeMs,
// flashDurationMs, cooldownDurationMs) (repository/D$a$b in 26.49.1). Every consumer (the flash
// button, its countdown, the route view model) waits flash + cooldown before allowing another
// flash. Zeroing the cooldown in the constructor makes the button come back as soon as the light
// stops flashing.
object FlashRunningStateConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J", "J", "J"),
    custom = { _, classDef ->
        classDef.type.startsWith("$INSTOREMAPS/repository/") && classDef.methods.any { m ->
            m.name == "toString" && m.implementation?.instructions?.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "Running(itemId="
            } == true
        }
    },
)

// The map screen's "Item was marked as found" + Undo snackbar after every check. It is the only
// flow collector on the map fragment that both reads the route's item details array and shows a
// snackbar (D0$a$d$a.emit in 26.49.1); the other snackbars there are error messages and stay.
object MarkedAsFoundSnackbarFingerprint : Fingerprint(
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
    custom = { method, classDef ->
        classDef.type.startsWith("$INSTOREMAPS/view/") && method.implementation?.instructions?.let { insns ->
            val refs = insns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
            refs.any { it.name == "show" && it.definingClass.endsWith("/BaseTransientBottomBar;") } &&
                refs.any {
                    it.definingClass == "$INSTOREMAPS/view/InStoreMapsMultiItemLocatorFragment;" &&
                        it.returnType == "[$ITEM_DETAILS"
                }
        } == true
    },
)

val routeMyListPatch = bytecodePatch(
    name = "Route My List",
    description = "Adds a 'Plan my route' map icon to the Walmart 'Shop in-store' checklist screen that opens " +
        "Walmart's own in-store map with every list item's aisle pinned at once.",
    default = true,
) {
    compatibleWith(walmartCompatibility)

    extendWith("extensions/extension.mpe")

    execute {
        val checklistMethod = ChecklistFragmentViewCreatedFingerprint.method
        checklistMethod.addInstructions(
            1,
            "invoke-static/range {p0 .. p1}, $EXTENSION_CLASS->onChecklistFragmentViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )

        val nativeRouteMethod = NativeRouteMyListViewCreatedFingerprint.method
        nativeRouteMethod.addInstructions(
            nativeRouteMethod.instructions.size - 1,
            "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onNativeRouteMyListViewCreated(Ljava/lang/Object;)V",
        )

        val destroyViewMethod = InStoreMapsBaseFragmentDestroyViewFingerprint.method
        destroyViewMethod.addInstructions(
            0,
            "invoke-static {}, $EXTENSION_CLASS->onNativeRouteMyListViewDestroyed()V",
        )

        val pinsMethod = RouteMyListViewModelPinsFingerprint.method
        val shelfCheckIndex = pinsMethod.findShelfLabelCheckCall()
        check(shelfCheckIndex >= 0) { "Could not find the shelf-label check in the route view model" }
        val ifNezIndex = (shelfCheckIndex - 1 downTo 0).first { i ->
            pinsMethod.instructions[i].opcode == Opcode.IF_NEZ
        }
        pinsMethod.replaceInstruction(ifNezIndex, "nop")

        MarkedAsFoundSnackbarFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
        )

        // p7..p8 is cooldownDurationMs (p0 this, p1/p2 strings, p3-p4 start, p5-p6 flash duration).
        FlashRunningStateConstructorFingerprint.method.addInstructions(0, "const-wide/16 p7, 0x0")

        val checkboxMethod = NativeRouteMyListCheckboxFingerprint.method
        checkboxMethod.addInstructions(
            checkboxMethod.instructions.size - 1,
            "invoke-static/range {p0 .. p1}, $EXTENSION_CLASS->onNativeRouteCheckboxChecked(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        val addBackMethod = NativeRouteMyListAddBackFingerprint.method
        addBackMethod.addInstructions(
            addBackMethod.instructions.size - 1,
            "invoke-static/range {p0 .. p1}, $EXTENSION_CLASS->onNativeRouteAddBack(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        ItemCarouselSetOnItemFocusedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $EXTENSION_CLASS->wrapOnItemFocused(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, Lkotlin/jvm/functions/Function2;
            """.trimIndent(),
        )
    }
}
