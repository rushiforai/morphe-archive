package app.template.patches.sofascore.layout

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.sofascore.controls.SOFASCORE_CONTROLS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val FAVORITES_ROOT = "Lcom/sofascore/results/main/favorites/FavoritesRootFragment;"
private val FAVORITE_TAB_NAMES = listOf("EVENTS", "TICKET_TRACKER", "TEAMS", "COMPETITIONS", "ATHLETES")

/**
 * The favourites screen's tab enum (R8-renamed): its <clinit> names every tab constant, and a
 * dedicated switch would be pointless if the enum itself changed. The class is not obfuscated
 * today (FavoritesRootFragment is kept), but the enum and the adapter call are located by shape.
 */
internal fun ClassDef.isFavoritesTabEnum() = superclass == "Ljava/lang/Enum;" && methods.any { method ->
    method.name == "<clinit>" && method.implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }?.toSet()?.containsAll(FAVORITE_TAB_NAMES) == true
}

internal val HIDE_TICKET_TRACKER = HevalFeature(
    id = "sofascore.hide_ticket_tracker",
    name = "Hide Ticket Tracker",
    description = "Hides the Ticket Tracker page from Favorites.",
    category = SofascoreControlsCategory.MAIN_TABS,
    default = false,
    restartRequired = true,
)

// A Heval Controls feature: selected in Manager, and off in Patch settings until the user turns it on.
@Suppress("unused")
val hideTicketTrackerPatch = sofascoreControls.featurePatch(
    HIDE_TICKET_TRACKER,
    default = true,
) {
    // Validate both anchors before the first edit.
    val enums = classDefByStrings("TICKET_TRACKER").filter { it.isFavoritesTabEnum() }
    val tabEnum = enums.singleOrNull()?.type
        ?: throw PatchException("Expected one Favorites tab enum, found ${enums.map { it.type }}")

    // The tab-list builder: the only empty-argument void method that reads the enum's values()
    // holder and hands one List to the pager adapter.
    val builder = mutableClassDefBy(FAVORITES_ROOT).methods.singleOrNull { method ->
        if (method.returnType != "V" || method.parameterTypes.isNotEmpty()) return@singleOrNull false
        val insns = method.implementation?.instructions?.toList() ?: return@singleOrNull false
        // The enum's values() holder is the sget-object whose register is passed straight to
        // Iterable.iterator() (the TICKET_TRACKER constant is also loaded, for the skip check).
        val startsFromEnum = insns.withIndex().any { (index, insn) ->
            insn.opcode == Opcode.SGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as? FieldReference)?.definingClass == tabEnum &&
                insns.drop(index + 1).take(5).any { next ->
                    next.opcode == Opcode.INVOKE_INTERFACE &&
                        ((next as ReferenceInstruction).reference as? MethodReference)?.name == "iterator"
                }
        }
        val handsToPager = insns.count { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.let { call ->
                    call.returnType == "V" &&
                        call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
                } == true
        }
        startsFromEnum && handsToPager == 1
    } ?: throw PatchException("$FAVORITES_ROOT tab builder not found")

    val call = builder.implementation!!.instructions.withIndex().single { (_, insn) ->
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ((insn as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                ref.returnType == "V" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
            } == true
    }
    // invoke-virtual {receiver, list}: the list is registerD and the first argument.
    val listRegister = (call.value as FiveRegisterInstruction).registerD
    if (listRegister > 255) throw PatchException("$FAVORITES_ROOT tab list is v$listRegister, above v255")

    builder.addInstructionsAtControlFlowLabelChecked(
        call.index,
        """
            invoke-static/range { v$listRegister .. v$listRegister }, $SOFASCORE_CONTROLS->filterFavoriteTabs(Ljava/util/ArrayList;)Ljava/util/ArrayList;
            move-result-object v$listRegister
        """.trimIndent(),
    )
}
