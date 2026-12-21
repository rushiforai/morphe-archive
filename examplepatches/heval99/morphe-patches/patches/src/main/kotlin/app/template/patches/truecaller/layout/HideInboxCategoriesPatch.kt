package app.template.patches.truecaller.layout

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.toStringFields
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val FEATURE = "truecaller.hide_inbox_categories"
internal const val INBOX_CATEGORIES_EXTENSION = "Lapp/template/extension/truecaller/InboxCategories;"
internal const val INBOX_CATEGORIES_HELPER = "morpheHideInboxCategories"

// A Heval Controls feature: the Messages tab's list builder skips the Categories tiles only while it
// is on and Recents is non-empty. The builder runs whenever the list updates, so no restart is needed.
@Suppress("unused")
val hideInboxCategoriesPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Hide inbox categories",
        description = "Hides the Categories section on the Messages tab.",
        category = TruecallerControlsCategory.MESSAGES,
        default = false,
    ),
    default = true,
) {
    // 1. The screen state's filters and recents fields, mapped through its toString.
    val state = BusinessHomeScreenStateToStringFingerprint
    val fields = toStringFields(state.method, state.classDef.type)
    fun field(name: String) = fields.singleOrNull { it.first == name }?.second
        ?: throw PatchException("${state.classDef.type}.toString does not print $name")
    val filters = field("filters")
    val recents = field("recents")

    // 2. Business Home's list builder adds the Categories tiles as the LazyColumn item
    // "available-filters" behind `if (filters != null && !filters.isEmpty())`: the guard is the if-nez
    // on the isEmpty() result. The stock test still runs first; when it would add the item, the helper
    // (step 3) answers into the same register and the stock if-nez decides. That register holds the
    // same value on both paths as in the stock app (1 at the skip target, 0 when the item is added),
    // and the state register is only read. Business Home's other items and the classic inbox are
    // untouched.
    var stateRegister = -1
    var resultRegister = -1
    InboxCategoriesListFingerprint.method.skipLazyListItem(
        "available-filters",
        skip = { guard, target ->
            // 3. A static (State)Z helper on the state class, added once the guard is validated: true
            // while the feature is on and the recents list is non-empty (InboxCategories in the
            // extension). Recents then has its "View all" link, which opens every category; with no
            // recents the tiles are the only way in, so they stay.
            val helper = mutableClassDefBy(state.classDef.type).addHideCategoriesHelper(recents)
            addInstructionsWithLabelsChecked(
                guard,
                """
                    if-nez v$resultRegister, :skip_categories
                    invoke-static/range { v$stateRegister .. v$stateRegister }, $helper
                    move-result v$resultRegister
                """.trimIndent(),
                ExternalLabel("skip_categories", getInstruction(target)),
            )
        },
    ) { instructions, guard ->
        val label = "The Categories item guard"
        val branch = instructions[guard]
        if (branch.opcode != Opcode.IF_NEZ) throw PatchException("$label is ${branch.opcode}, expected if-nez on filters.isEmpty()")
        resultRegister = (branch as OneRegisterInstruction).registerA
        val result = instructions.getOrNull(guard - 1)
        val call = instructions.getOrNull(guard - 2)
        val method = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (result?.opcode != Opcode.MOVE_RESULT || (result as OneRegisterInstruction).registerA != resultRegister ||
            call?.opcode != Opcode.INVOKE_INTERFACE || method?.name != "isEmpty" || method.returnType != "Z" ||
            method.definingClass !in setOf("Ljava/util/Collection;", "Ljava/util/List;")
        ) {
            throw PatchException("$label does not test a Collection.isEmpty() result right before it; got ${call?.opcode} $method")
        }
        // The list is read from the state's filters field, and that state register is still the
        // state at the guard (nothing between the read and the guard writes it).
        val listRegister = (call as FiveRegisterInstruction).registerC
        val read = instructions.lastWriter(guard - 2, listRegister)
        val readField = (instructions.getOrNull(read) as? ReferenceInstruction)?.reference as? FieldReference
        if (instructions.getOrNull(read)?.opcode != Opcode.IGET_OBJECT || readField != filters) {
            throw PatchException("$label: the tested list is not read from $filters")
        }
        stateRegister = (instructions[read] as TwoRegisterInstruction).registerB
        if (instructions.lastWriter(guard, stateRegister) > read) {
            throw PatchException("$label: v$stateRegister no longer holds the screen state at the guard")
        }
    }
}

/**
 * Adds `public static (State)Z` to the screen state class: InboxCategories.hide(state.recents). Public:
 * the list builder in another class calls it.
 */
private fun MutableClass.addHideCategoriesHelper(recents: FieldReference): MethodReference {
    val reference = ImmutableMethodReference(type, INBOX_CATEGORIES_HELPER, listOf(type), "Z")
    if (methods.any { it.name == INBOX_CATEGORIES_HELPER }) throw PatchException("$type already has $INBOX_CATEGORIES_HELPER")
    val helper = ImmutableMethod(
        type, INBOX_CATEGORIES_HELPER, listOf(ImmutableMethodParameter(type, null, null)), "Z",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(2),
    ).toMutable()
    // v0 is a local, p0 (v1) the state.
    helper.addInstructionsChecked(
        0,
        """
            iget-object v0, p0, ${recents.definingClass}->${recents.name}:${recents.type}
            invoke-static { v0 }, $INBOX_CATEGORIES_EXTENSION->hide(Ljava/lang/Object;)Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    methods.add(helper)
    return reference
}
