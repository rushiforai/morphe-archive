package app.template.patches.sofascore.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_PAGE_TABS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val VIEW_PAGER = "Landroidx/viewpager2/widget/ViewPager2;"

/**
 * The Favorites tabs offered (PageTabs.FAVORITES_TABS), titled like the app's tabs. Events is the first
 * tab already, and the Ticket Tracker is a pro page.
 */
internal val DEFAULT_FAVORITES_TAB_TITLES = listOf(
    "TEAMS" to "Teams", "COMPETITIONS" to "Competitions", "ATHLETES" to "Athletes",
)

/** One option per tab of the "Default Favorites tab" choice (stock is "Normal"). */
internal val DEFAULT_FAVORITES_TAB_FEATURES = DEFAULT_FAVORITES_TAB_TITLES.map { (tab, title) ->
    tab to HevalFeature(
        id = "sofascore.favorites_tab_" + tab.lowercase(),
        name = title,
        description = "Favorites opens on $title.",
        category = SofascoreControlsCategory.MAIN_TABS,
        default = false,
        icon = "tabs",
        choice = "Default Favorites tab",
    )
}

/** The Favorites fragment's view setup (26.12.07: T(View, Bundle)V, called by the base onViewCreated). */
internal object FavoritesViewSetupFingerprint : Fingerprint(
    definingClass = FAVORITES_ROOT,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)

/** The (Enum)I tab lookup of the pager adapter [adapter] (declared by one of its superclasses). */
private fun BytecodePatchContext.tabLookup(adapter: String): String {
    var type: String? = adapter
    while (type != null) {
        val classDef = classDefByOrNull(type) ?: break
        val lookups = classDef.methods.filter { it.returnType == "I" && it.params() == listOf("Ljava/lang/Enum;") }
        if (lookups.size > 1) throw PatchException("$type has ${lookups.size} (Enum)I methods, expected one")
        lookups.singleOrNull()?.let { return "$type->${it.name}(Ljava/lang/Enum;)I" }
        type = classDef.superclass
    }
    throw PatchException("The Favorites pager adapter $adapter has no (Enum)I tab lookup")
}

// The Favorites fragment sets its pager adapter, fills the tab list, registers its page callback (which
// also tells the toolbar which tab is shown) and only then listens for a tab the app asks for (Ticket
// Tracker). The hook sits right after the callback, with the same two calls the app's own request uses: the
// adapter's tab lookup, then a jump without scrolling. A view with saved state keeps its tab, a tab
// that is not in the list changes nothing, and a tab the app asks for is applied afterwards and wins.
@Suppress("unused")
val defaultFavoritesTabPatch = bytecodePatch(
    name = "Default Favorites tab",
    description = "Adds a setting to open Favorites on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val setup = FavoritesViewSetupFingerprint.method
        val label = "${setup.definingClass}->${setup.name}"
        val insns = setup.instructions.toList()

        val enums = classDefByStrings("TICKET_TRACKER").filter { it.isFavoritesTabEnum() }
        val tabEnum = enums.singleOrNull() ?: throw PatchException("Expected one Favorites tab enum, found ${enums.map { it.type }}")

        // The adapter: a field of the fragment holding a Lazy, its getValue(), the cast, then setAdapter.
        val setAdapter = insns.indices.singleOrNull {
            insns[it].opcode == Opcode.INVOKE_VIRTUAL && insns[it].call()?.let { c -> c.definingClass == VIEW_PAGER && c.name == "setAdapter" } == true
        } ?: throw PatchException("$label does not set one pager adapter")
        val lazyRead = insns.getOrNull(setAdapter - 4)
        val lazyValue = insns.getOrNull(setAdapter - 3)
        val cast = insns.getOrNull(setAdapter - 1)
        val lazyField = (lazyRead as? ReferenceInstruction)?.reference as? FieldReference
        val getValue = lazyValue?.call()
        if (lazyRead?.opcode != Opcode.IGET_OBJECT || lazyField == null || lazyField.definingClass != FAVORITES_ROOT ||
            lazyValue?.opcode != Opcode.INVOKE_INTERFACE || getValue == null || getValue.name != "getValue" || getValue.params().isNotEmpty() ||
            insns[setAdapter - 2].opcode != Opcode.MOVE_RESULT_OBJECT || cast?.opcode != Opcode.CHECK_CAST
        ) {
            throw PatchException("$label no longer reads its pager adapter from a lazy field")
        }
        val adapter = ((cast as ReferenceInstruction).reference as TypeReference).type
        val lookup = tabLookup(adapter)
        val fragment = (lazyRead as TwoRegisterInstruction).registerB
        val thisRegister = setup.implementation!!.registerCount - 3 // p0: (this, View, Bundle)
        if (fragment != thisRegister) throw PatchException("$label reads the pager adapter from v$fragment, not p0")

        // setCurrentItem(int) keeps its name and calls the (int, boolean) version, which R8 renames.
        val jumps = classDefBy(VIEW_PAGER).methods.single { it.name == "setCurrentItem" && it.params() == listOf("I") }
            .implementation!!.instructions.mapNotNull { it.call() }.filter { it.definingClass == VIEW_PAGER && it.returnType == "V" && it.params() == listOf("I", "Z") }
        val jump = jumps.singleOrNull() ?: throw PatchException("$VIEW_PAGER->setCurrentItem calls ${jumps.size} (int, boolean) methods, expected one")

        // The page callback registration: the last pager call, on the pager register.
        val callback = insns.indices.last { insns[it].call()?.definingClass == VIEW_PAGER }
        val register = insns[callback]
        if (callback <= setAdapter || register.opcode != Opcode.INVOKE_VIRTUAL || register.call()!!.let { it.returnType != "V" || it.params().size != 1 }) {
            throw PatchException("$label no longer registers a page callback after setting the adapter")
        }
        val pager = (register as FiveRegisterInstruction).registerC

        val at = callback + 1
        setup.requireNoBranchTargetAt(at, "default Favorites tab")
        setup.requireNoBranchTargetAt(0, "Favorites view note")
        val tab = setup.findFreeRegister(at, pager, fragment)
        val scratch = setup.findFreeRegister(at, pager, fragment, tab)
        setup.addInstructionsWithLabelsChecked(
            at,
            """
                const-class v$tab, ${tabEnum.type}
                invoke-static { v$fragment, v$tab }, $SOFASCORE_PAGE_TABS->favoritesTab(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Enum;
                move-result-object v$tab
                if-eqz v$tab, :heval_stock
                iget-object v$scratch, v$fragment, $lazyField
                invoke-interface { v$scratch }, $getValue
                move-result-object v$scratch
                check-cast v$scratch, $adapter
                invoke-virtual { v$scratch, v$tab }, $lookup
                move-result v$scratch
                if-ltz v$scratch, :heval_stock
                const/4 v$tab, 0x0
                invoke-virtual { v$pager, v$scratch, v$tab }, $jump
            """.trimIndent(),
            ExternalLabel("heval_stock", setup.getInstruction(at)),
        )
        // p0 and p2 (the saved state) at the start; the stock code reuses both parameters.
        setup.addInstructionsChecked(
            0,
            "invoke-static { p0, p2 }, $SOFASCORE_PAGE_TABS->onFavoritesView(Ljava/lang/Object;Landroid/os/Bundle;)V",
        )

        DEFAULT_FAVORITES_TAB_FEATURES.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
