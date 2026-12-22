package app.polishapps.patches.biedronka.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.inpost.shared.strings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val BIEDRONKA_EXTENSION = "extensions/extension.mpe"
internal const val HOME_SECTIONS = "Lapp/polishapps/extension/biedronka/HomeSections;"

private val SECTION_TYPE_NAMES = setOf("LOYALTY", "STORIES", "WHATS_NEW", "BH_BANNER", "WRAPPED")

/**
 * The home screen is a server-driven list of sections. Each section is a model whose accessor returns the
 * `DashboardSection` enum (LOYALTY, STORE, STORIES, ...). The use case that builds the list calls the
 * static section mapper for every server entry and returns the `ArrayList` of results as a `Serializable`.
 *
 * Found by structure: the enum by its constants, the section interface by its enum accessor, the use case by
 * the call to a static method that returns the section interface. The repository that loads other dashboards by
 * id has the same shape but takes the dashboard id as well, so only the single-parameter home use case matches.
 */
internal fun BytecodePatchContext.filterHomeSections(filter: String) {
    val sectionEnum = singleClass("home section type enum") { classDef ->
        classDef.methods.firstOrNull { it.name == "<clinit>" }?.strings()?.toSet()?.containsAll(SECTION_TYPE_NAMES) == true
    }
    val sectionInterface = singleClass("home section interface") { classDef ->
        AccessFlags.INTERFACE.isSet(classDef.accessFlags) && classDef.methods.any { method ->
            method.parameterTypes.isEmpty() && method.returnType == sectionEnum.type
        }
    }
    val builder = singleMethod("home section list builder") { _, method ->
        method.returnType == "Ljava/io/Serializable;" && method.parameterTypes.size == 1 && method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == sectionInterface.type
        } == true
    }

    val instructions = builder.instructions
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (returnIndex < 0) throw PatchException("${builder.definingClass}->${builder.name} has no return")
    val register = (instructions[returnIndex] as OneRegisterInstruction).registerA

    // Replace the return itself: branches that leave the loop target the return's label, so code inserted in
    // front of it would be skipped. The label stays on the first replacement instruction.
    builder.replaceInstruction(
        returnIndex,
        "invoke-static {v$register}, $HOME_SECTIONS->$filter(Ljava/util/ArrayList;)Ljava/util/ArrayList;",
    )
    builder.addInstructions(
        returnIndex + 1,
        """
            move-result-object v$register
            return-object v$register
        """,
    )
}
