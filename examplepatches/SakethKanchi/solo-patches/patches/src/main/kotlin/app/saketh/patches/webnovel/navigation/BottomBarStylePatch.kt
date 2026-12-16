package app.saketh.patches.webnovel.navigation

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.saketh.patches.shared.Constants.COMPATIBILITY_WEBNOVEL
import app.saketh.patches.webnovel.controls.hookAt
import app.saketh.patches.webnovel.controls.patchControlsRuntime
import app.saketh.patches.webnovel.controls.registerFeature
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STYLE = "Lapp/saketh/extension/navigation/BottomBarStyle;"
private const val FLOATING = "Lapp/saketh/extension/navigation/FloatingBar;"
private const val TAB = "Lcom/qidian/Int/reader/view/MainPageTabItemView;"
private const val MAIN = "Lcom/qidian/Int/reader/MainActivity;"
private const val FUNCTION = "Lkotlin/jvm/functions/Function0;"
private const val VIEW = "Landroid/view/View;"

private fun Instruction.stringValue() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** Hooks WebNovel's phone bar height and applies the optional floating style. */
internal val bottomBarHeightPatch = patch {
    dependsOn(patchControlsRuntime)

    execute {
        val geometries = mutableClassDefBy(MAIN).methods.filter { method ->
            method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any { it.stringValue() == "llBottomNav" }
        }
        check(geometries.size == 1) { "Expected one bottom bar geometry method" }
        geometries.single().apply {
            val instructions = implementation!!.instructions
            val stockHeights = instructions.withIndex().filter {
                it.value.opcode == Opcode.CONST_16 && (it.value as NarrowLiteralInstruction).narrowLiteral == 64
            }
            check(stockHeights.size == 1) { "Expected one stock bottom bar height" }
            val stockHeight = stockHeights.single()
            check(instructions[stockHeight.index + 1].opcode == Opcode.INT_TO_FLOAT)

            val artwork = instructions.indices.filter { instructions[it].stringValue() == "bottomActivityImage" }
            val content = instructions.indices.filter { instructions[it].stringValue() == "mainContainer" }
            check(artwork.size == 1 && content.size == 1) { "Expected one layout block for each home view" }
            val artworkWrites = (artwork.single() + 1 until content.single()).filter { index ->
                val instruction = instructions[index]
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    call?.definingClass == "Landroid/view/View;" && call.name == "setLayoutParams" &&
                    call.parameterTypes == listOf("Landroid/view/ViewGroup\$LayoutParams;") && call.returnType == "V"
            }
            check(artworkWrites.size == 1) { "Expected one bottom operation layout write" }
            val write = artworkWrites.single()
            val operation = (instructions[write] as FiveRegisterInstruction).registerC
            check(instructions[write + 1].location.labels.isEmpty()) { "Expected the layout write to fall through" }
            hookAt(write + 1, "invoke-static/range { v$operation .. v$operation }, $FLOATING->apply(Landroid/view/View;)V")

            // Change only the stock content height. The app adds the system inset afterward.
            val register = (stockHeight.value as OneRegisterInstruction).registerA
            hookAt(stockHeight.index + 1, """
                invoke-static/range { v$register .. v$register }, $STYLE->heightDp(I)I
                move-result v$register
            """)
        }
    }
}

@Suppress("unused")
val bottomBarStylePatch = patch(
    name = "Bottom bar style",
    description = "Adds Patch controls for bottom bar labels, height, and a floating bar that can shrink while scrolling.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)
    dependsOn(bottomBarHeightPatch, floatingContentPatch)

    execute {
        registerFeature("bottom_bar_style")
        val tabs = mutableClassDefBy(TAB)
        // The stock method updates View.isSelected() before it reloads the icon.
        val selection = tabs.methods.filter { method ->
            method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == "Landroidx/appcompat/widget/AppCompatImageView;" && call.name == "setImageResource"
                }
        }
        check(selection.size == 1) { "Expected one bottom tab selection method" }
        val select = selection.single()
        val returns = select.implementation!!.instructions.indices.filter {
            select.implementation!!.instructions[it].opcode == Opcode.RETURN_VOID
        }
        check(returns.isNotEmpty()) { "Expected bottom tab selection to return" }
        returns.reversed().forEach { index ->
            select.hookAt(index, "invoke-static/range { p0 .. p0 }, $STYLE->tab($VIEW)V")
        }

        val clicks = mutableClassDefBy(MAIN).methods.filter { method ->
            method.parameterTypes == listOf(FUNCTION, VIEW) && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any {
                    it.opcode == Opcode.INVOKE_INTERFACE &&
                        (it as? ReferenceInstruction)?.reference?.toString() == "$FUNCTION->invoke()Ljava/lang/Object;"
                }
        }
        check(clicks.size == 1) { "Expected one native tab click handler" }
        clicks.single().hookAt(0, "invoke-static/range { p1 .. p1 }, $FLOATING->tabClicked($VIEW)V")
    }
}
