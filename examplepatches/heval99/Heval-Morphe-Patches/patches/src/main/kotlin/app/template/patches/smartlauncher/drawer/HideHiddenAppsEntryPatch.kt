package app.template.patches.smartlauncher.drawer

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTLAUNCHER
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.smartlauncher.misc.signature.spoofSignaturePatch
import app.template.patches.smartlauncher.widgets.smartLauncherExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HIDDEN_APPS = "Lapp/template/extension/smartlauncher/HiddenApps;"
private const val LINKED_LIST = "Ljava/util/LinkedList;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val NAME = "Hide hidden apps entry"

private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.type() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
private fun Instruction.register() = (this as OneRegisterInstruction).registerA
private fun Instruction.isGoto() = opcode.name.startsWith("goto")

/** Index of the single instruction in [this] matching [predicate]; throws naming [what] otherwise. */
private inline fun List<Instruction>.indexOfOnly(what: String, predicate: (Instruction) -> Boolean): Int {
    val hits = indices.filter { predicate(this[it]) }
    if (hits.size != 1) throw PatchException("$NAME: expected one $what, found ${hits.size}")
    return hits.single()
}

/**
 * The static field set right after the enum constant named [constant] in [clinit] (const-string
 * name, ordinal, Enum.<init>, sput-object).
 */
private fun enumField(clinit: MutableMethod, enumType: String, constant: String): FieldReference {
    val instructions = clinit.instructions.toList()
    val at = instructions.indexOfOnly("enum constant $constant") { it.string() == constant }
    return (at + 1..at + 5).mapNotNull { instructions.getOrNull(it) }
        .firstOrNull { it.opcode == Opcode.SPUT_OBJECT && it.field()?.definingClass == enumType }
        ?.field() ?: throw PatchException("$NAME: no static field is set after the enum constant $constant")
}

private fun MutableMethod.requireRegisters(what: String, vararg registers: Int) {
    registers.forEach {
        if (it > 15) throw PatchException("$NAME: $what uses v$it, which does not fit a 4-bit operand")
    }
}

/**
 * Adds an opt-in "Hide hidden apps entry" to Smart Launcher. The drawer menu has two builders and
 * both list "Hidden apps": the view-based one adds a row by its action string
 * ("ginlemon.flower.action_show_hidden_apps") with LinkedList.add, whose result is dropped; the
 * Compose one builds one button that is the "AccessHiddenApps" action, or the "ExitHiddenApps"
 * toggle while the list is open. The old row is removed; the Compose button is nulled out of its
 * group (listOfNotNull drops it) unless the list is open, so the way out stays; a group left with
 * no entry is nulled as well. The list is still reachable by holding the drawer title for two
 * seconds: a touch listener on the title view (id/action_title, stored by the Drawer constructor)
 * calls DrawerPanel's own opener, so the PIN or biometric gate still applies.
 */
@Suppress("unused")
val hideHiddenAppsEntryPatch = bytecodePatch(
    name = NAME,
    description = "Moves Hidden apps from the drawer menu to a long press on the drawer title.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SMARTLAUNCHER)

    // The app exits at start when its signature is not the original one.
    dependsOn(smartLauncherExtensionPatch, spoofSignaturePatch)

    execute {
        // 1. View-based menu: the LinkedList.add that follows the "action_show_hidden_apps" row.
        val legacy = LegacyDrawerMenuFingerprint.method
        val legacyInstructions = legacy.instructions.toList()
        val action = legacyInstructions.indexOfOnly("action_show_hidden_apps string") {
            it.string() == "ginlemon.flower.action_show_hidden_apps"
        }
        val add = (action + 1..action + 3).firstOrNull {
            val ref = legacyInstructions.getOrNull(it)?.method()
            legacyInstructions[it].opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == LINKED_LIST &&
                ref.name == "add" && ref.parameterTypes.size == 1
        } ?: throw PatchException("$NAME: the hidden apps row is no longer added with LinkedList.add")
        if (legacyInstructions[add + 1].opcode == Opcode.MOVE_RESULT) {
            throw PatchException("$NAME: the result of the hidden apps LinkedList.add is read")
        }
        legacy.requireNoBranchTargetAt(add, "hidden apps row add")
        legacy.removeInstruction(add)

        // 2. Compose menu. The two action constants come from the enum's static initializer; the
        //    only other method that reads the Access constant builds the button.
        val enumInit = MenuActionEnumFingerprint.method
        val enumType = MenuActionEnumFingerprint.classDef.type
        val access = enumField(enumInit, enumType, "AccessHiddenApps")
        val exit = enumField(enumInit, enumType, "ExitHiddenApps")

        val builders = mutableListOf<Pair<String, MethodReference>>()
        classDefForEach { classDef ->
            if (classDef.type == enumType) return@classDefForEach
            classDef.methods.forEach { method ->
                val reads = method.implementation?.instructions?.any {
                    it.opcode == Opcode.SGET_OBJECT && it.field()?.let { f ->
                        f.definingClass == access.definingClass && f.name == access.name
                    } == true
                } == true
                if (reads) builders += classDef.type to method
            }
        }
        val (builderType, builderRef) = builders.singleOrNull()
            ?: throw PatchException("$NAME: expected one Compose menu builder, found ${builders.size}")
        val builder = mutableClassDefBy(builderType).methods.single {
            it.name == builderRef.name && it.parameterTypes.map(CharSequence::toString) == builderRef.parameterTypes.map(CharSequence::toString) &&
                it.returnType == builderRef.returnType
        }
        val code = builder.instructions.toList()

        // "hiddenMode ? Exit : Access": iget-boolean vE; if-eqz vE; sget Exit; goto; sget Access.
        val accessAt = code.indexOfOnly("sget of the Access constant") {
            it.opcode == Opcode.SGET_OBJECT && it.field()?.name == access.name &&
                it.field()?.definingClass == access.definingClass
        }
        val exitAt = code.indexOfOnly("sget of the Exit constant") {
            it.opcode == Opcode.SGET_OBJECT && it.field()?.name == exit.name &&
                it.field()?.definingClass == exit.definingClass
        }
        val modeRead = code.getOrNull(exitAt - 2)
        if (accessAt != exitAt + 2 || !code[exitAt + 1].isGoto() ||
            modeRead?.opcode != Opcode.IGET_BOOLEAN || code[exitAt - 1].opcode != Opcode.IF_EQZ ||
            code[exitAt - 1].register() != modeRead.register()
        ) {
            throw PatchException("$NAME: the hidden-mode choice between Exit and Access moved")
        }
        val mode = modeRead.register()

        // The button is the Lvo8-like constructor call (invoke-direct/range) after the choice; the
        // array of group entries is built straight after it.
        val buttonCall = (accessAt + 1 until code.size).first { code[it].opcode == Opcode.INVOKE_DIRECT_RANGE }
        val button = code[buttonCall] as Instruction3rc
        val buttonType = button.method()?.takeIf { it.name == "<init>" }?.definingClass
            ?: throw PatchException("$NAME: the button call is not a constructor")
        val entryArray = code.getOrNull(buttonCall + 1)
        val entryRegisters = (entryArray as? Instruction35c)?.let {
            listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
        }
        if (entryArray?.opcode != Opcode.FILLED_NEW_ARRAY || button.startRegister !in entryRegisters.orEmpty()) {
            throw PatchException("$NAME: the button is not put into the group's entry array right away")
        }
        if (code.subList(0, accessAt).none {
                it.opcode == Opcode.NEW_INSTANCE && it.register() == button.startRegister && it.type() == buttonType
            }
        ) {
            throw PatchException("$NAME: v${button.startRegister} does not hold a new $buttonType")
        }
        // vE must still hold the mode at the array.
        for (i in exitAt + 1 until buttonCall + 1) {
            val instruction = code[i]
            val writes = instruction.opcode.setsRegister() && instruction is OneRegisterInstruction &&
                (instruction.registerA == mode ||
                    (instruction.opcode.setsWideRegister() && instruction.registerA + 1 == mode))
            if (writes) throw PatchException("$NAME: the hidden mode register v$mode is reused before the button is stored")
        }

        // The group built from that array: new Group(listOfNotNull(entries), uj9, int).
        val groupCall = buttonCall + 5
        val group = code.getOrNull(groupCall) as? Instruction35c
        val groupRef = group?.method()
        if (code[buttonCall + 2].opcode != Opcode.MOVE_RESULT_OBJECT || code[buttonCall + 3].opcode != Opcode.INVOKE_STATIC ||
            code[buttonCall + 4].opcode != Opcode.MOVE_RESULT_OBJECT || group == null ||
            group.opcode != Opcode.INVOKE_DIRECT || groupRef?.name != "<init>" ||
            groupRef.parameterTypes.firstOrNull() != "Ljava/util/List;" ||
            code[buttonCall + 4].register() != group.registerD
        ) {
            throw PatchException("$NAME: the group built from the entries is not where it was")
        }
        val groupRegister = group.registerC
        val listRegister = group.registerD
        val scratch = code.getOrNull(groupCall + 1)
        if (scratch?.opcode != Opcode.CONST_16 || scratch.register() == groupRegister || scratch.register() == listRegister) {
            throw PatchException("$NAME: no register is overwritten right after the group is built")
        }
        if (code.subList(0, groupCall).none {
                it.opcode == Opcode.NEW_INSTANCE && it.register() == groupRegister && it.type() == groupRef.definingClass
            }
        ) {
            throw PatchException("$NAME: v$groupRegister does not hold a new ${groupRef.definingClass}")
        }
        builder.requireRegisters("the group edit", groupRegister, listRegister)
        builder.requireNoBranchTargetAt(groupCall + 1, "group edit")
        builder.requireNoBranchTargetAt(buttonCall + 1, "button edit")

        // Edit the later spot first so the earlier index stays valid. A group with no entry left
        // (no Private Space button either) is dropped, like a null entry.
        builder.addInstructionsWithLabelsChecked(
            groupCall + 1,
            """
                invoke-interface {v$listRegister}, Ljava/util/List;->isEmpty()Z
                move-result v${scratch.register()}
                if-eqz v${scratch.register()}, :keep_group
                const/4 v$groupRegister, 0x0
            """.trimIndent(),
            ExternalLabel("keep_group", builder.instructions[groupCall + 1]),
        )
        builder.requireRegisters("the button edit", mode, button.startRegister)
        builder.addInstructionsWithLabelsChecked(
            buttonCall + 1,
            """
                if-nez v$mode, :keep_button
                const/4 v${button.startRegister}, 0x0
            """.trimIndent(),
            ExternalLabel("keep_button", builder.instructions[buttonCall + 1]),
        )

        // 3. The opener: the placeholder in the extension calls Drawer.<panel>().<opener>().
        val opener = HiddenAppsOpenerFingerprint.method
        val panelGetters = DrawerConstructorFingerprint.classDef.methods.filter {
            it.returnType == DRAWER_PANEL && it.parameterTypes.isEmpty() && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val panelGetter = panelGetters.singleOrNull()
            ?: throw PatchException("$NAME: expected one Drawer method returning the DrawerPanel, found ${panelGetters.size}")
        val placeholder = mutableClassDefBy(HIDDEN_APPS).methods.singleOrNull {
            it.name == "openHiddenApps" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
        } ?: throw PatchException("$NAME: the extension has no openHiddenApps(View)")
        if ((placeholder.implementation?.registerCount ?: 0) < 2) {
            throw PatchException("$NAME: openHiddenApps has no free local register")
        }
        placeholder.addInstructionsWithLabelsChecked(
            0,
            """
                check-cast p0, $DRAWER_VIEW
                invoke-virtual {p0}, $DRAWER_VIEW->${panelGetter.name}()$DRAWER_PANEL
                move-result-object v0
                if-eqz v0, :done
                invoke-virtual {v0}, $DRAWER_PANEL->${opener.name}()V
                :done
                return-void
            """.trimIndent(),
        )

        // 4. Attach the listener at the end of the Drawer constructor, on the field that stores
        //    findViewById(id/action_title).
        val titleId = resourceId(ResourceType.ID, "action_title").toInt()
        val constructor = DrawerConstructorFingerprint.method
        val body = constructor.instructions.toList()
        val idAt = body.indexOfOnly("load of id/action_title") {
            it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == titleId
        }
        val titleField = (idAt + 1..idAt + 6).mapNotNull { body.getOrNull(it) }
            .firstOrNull { it.opcode == Opcode.IPUT_OBJECT }?.field()
            ?.takeIf { it.definingClass == DRAWER_VIEW && it.type == TEXT_VIEW }
            ?: throw PatchException("$NAME: id/action_title is not stored in a TextView field of the drawer")
        val find = body.getOrNull(idAt + 1)?.method()
        if (find?.name != "findViewById") throw PatchException("$NAME: id/action_title is not read with findViewById")
        val returnAt = body.indexOfOnly("return-void of the Drawer constructor") { it.opcode == Opcode.RETURN_VOID }
        constructor.addInstructionsAtControlFlowLabelChecked(
            returnAt,
            """
                move-object/from16 v1, p0
                iget-object v0, v1, $DRAWER_VIEW->${titleField.name}:$TEXT_VIEW
                invoke-static {v0, v1}, $HIDDEN_APPS->attach(${TEXT_VIEW}Landroid/view/View;)V
            """.trimIndent(),
        )
    }
}
