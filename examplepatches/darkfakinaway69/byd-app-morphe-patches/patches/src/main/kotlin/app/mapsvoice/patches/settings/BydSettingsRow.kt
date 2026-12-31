package app.mapsvoice.patches.settings

import app.mapsvoice.patches.maps.arguments
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.fillIn
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.parameterNames
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// "BYD Settings": one row in Maps' Settings (before About & help) for all of this bundle's Maps patches, instead
// of a row each. Each patch with settings calls addToBydSettings with its settings class: that turns the class's
// patched() on, so the page lists it, and the first one adds the row.
//
// Maps' Settings is a list: Maps makes an item for each row and adds it. When it is about to add About & help,
// BydSettings gets that item first, and answers with an item for our row, which Maps then adds the same way. Our item
// is made like About's (the same kind of item around the same kind of row) by BydSettings.newItem, whose code is written
// here, because only the patch knows what this Maps calls those classes.

private const val HUB = "Lapp/mapsvoice/extension/settings/BydSettings;"
private const val OBJECT = "Ljava/lang/Object;"
private const val CONTEXT = "Landroid/content/Context;"
private const val VIEW = "Landroid/view/View;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val CLICK = "Ljava/lang/Runnable;"
private val logger = Logger.getLogger("app.mapsvoice.patches.settings.BydSettingsRow")

internal fun addToBydSettings(settingsClass: String) {
    turnOn(settingsClass)
    if (turnOn(HUB)) addRow()
}

/** Makes [type]'s patched() return true; false if it already did. */
private fun turnOn(type: String): Boolean {
    val method = mutableClassDefBy(type).methods.firstOrNull {
        it.name == "patched" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("$type has no patched()")
    val first = method.implementation!!.instructions.first()
    if (first.opcode == Opcode.CONST_4 && (first as NarrowLiteralInstruction).narrowLiteral == 1) return false
    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    return true
}

private fun Instruction.loads(number: Long) = (this as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == number

private fun MethodReference.takes(vararg types: String?) =
    parameterTypes.size == types.size && types.withIndex().all { (i, type) -> type == null || type == parameterTypes[i].toString() }

private fun MethodReference.isConstructor() = name == "<init>"

private fun addRow() {
    val about = resourceId(ResourceType.STRING, "CAR_ABOUT_AND_HELP")
    val title = resourceId(ResourceType.STRING, "CAR_SETTINGS_TITLE")
    // The screen itself, not the others that show the same words: it has both, and is given the view it goes in.
    val (owner, screen) = mapsMethodsWhere { it.loads(about) }.singleOrNull { (_, method) ->
        method.parameterTypes.any { it.toString() == VIEW_GROUP } && method.implementation!!.instructions.any { it.loads(title) }
    } ?: throw PatchException("Maps' Settings screen not found")
    val code = screen.implementation!!.instructions.toList()
    fun missing(what: String): Nothing = throw PatchException("About & help in Maps' Settings ($screen): $what not found")

    val words = code.indexOfFirst { it.loads(about) }
    // About's item goes on the list with the first call after its title that takes just an object. Right before it, the
    // item is made: a number for the kind, and the row.
    val add = (words until code.size).firstOrNull { code[it].methodRef()?.run { takes(OBJECT) && returnType == "V" } == true }
        ?: missing("the list")
    val item = code[add].arguments.last()
    val newItem = code[add - 1].methodRef()?.takeIf { it.isConstructor() && it.takes("I", null) && code[add - 1].arguments.first() == item }
        ?: missing("the item")
    val itemClass = newItem.definingClass
    val kind = classDefByOrNull(itemClass)?.instanceFields?.singleOrNull { it.type == "I" } ?: missing("the item's kind")
    val newRow = code.subList(words, add).firstNotNullOfOrNull { i -> i.methodRef()?.takeIf { it.isConstructor() && it.takes(TEXT, CLICK, null, TEXT) } }
        ?: missing("the row")
    // What Maps notes in its own statistics when the row is used: About's, as ours has no name there.
    val statistics = code.subList(words, add).lastOrNull {
        it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.type == newRow.parameterTypes[2].toString()
    }?.fieldRef() ?: missing("the row's name in the statistics")

    fillIn(
        HUB, "newItem", locals = 6,
        """
            check-cast p0, $itemClass
            iget v0, p0, $itemClass->${kind.name}:I
            sget-object v4, $statistics
            new-instance v1, ${newRow.definingClass}
            move-object v2, p1
            move-object v3, p2
            move-object v5, p3
            invoke-direct { v1, v2, v3, v4, v5 }, $newRow
            new-instance v2, $itemClass
            invoke-direct { v2, v0, v1 }, $newItem
            return-object v2
        """,
    )

    val method = mutable(owner, screen)
    val said = "invoke-static/range { v$item .. v$item }, $HUB"
    method.addInstructionsWithLabels(
        add,
        """
            $said->beforeAbout($OBJECT)$OBJECT
            move-result-object v$item
            if-eqz v$item, :without
            ${same(code[add])}
            :without
            invoke-static { }, $HUB->about()$OBJECT
            move-result-object v$item
            check-cast v$item, $itemClass
        """,
    )
    // Where the page opens: the screen's own context, which reads About's title, and the view it goes in.
    val reads = code.withIndex().first { it.index > words && it.value.methodRef()?.name == "getString" }.value.arguments.first()
    method.addInstructionsAtControlFlowLabel(words, "invoke-static/range { v$reads .. v$reads }, $HUB->screen($CONTEXT)V")
    val view = parameterNames(screen)[screen.parameterTypes.indexOfFirst { it.toString() == VIEW_GROUP }]
    method.addInstructions(0, "invoke-static/range { $view .. $view }, $HUB->screen($VIEW)V")
    logger.info("BYD Settings: before About & help in $screen")
}

/** [call] once more, as smali. */
private fun same(call: Instruction): String {
    val how = when (call.opcode) {
        Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
        Opcode.INVOKE_INTERFACE -> "invoke-interface"
        else -> throw PatchException("Maps' Settings adds its rows with ${call.opcode}")
    }
    return "$how { ${call.arguments.joinToString { "v$it" }} }, ${call.methodRef()}"
}
