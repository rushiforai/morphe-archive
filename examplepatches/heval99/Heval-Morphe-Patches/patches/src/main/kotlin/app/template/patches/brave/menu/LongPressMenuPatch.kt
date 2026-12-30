package app.template.patches.brave.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.brave.userscripts.PROPERTY_MODEL_TYPE
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

internal const val LONG_PRESS_MENU = "Lapp/template/extension/brave/LongPressMenu;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val LIST = "Ljava/util/List;"

// The page-menu row id (see addPageMenuRow), next to Userscripts' 0x0b3a1001 and Fullscreen mode's 0x0b3a1002.
private const val MENU_ID = 0x0b3a1003
private const val STRINGS = "res/values/strings.xml"

// Called from native code (JNI), so the names stay.
internal object ShowContextMenuFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/contextmenu/ContextMenuHelper;",
    name = "showContextMenu",
    returnType = "V",
)

// ChromeContextMenuPopulator's maker of a normal entry's model: (menu id, title, enabled).
internal object ContextMenuEntryModelFingerprint : Fingerprint(
    returnType = PROPERTY_MODEL_TYPE,
    parameters = listOf("I", "Ljava/lang/CharSequence;", "Z"),
)

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference
private fun Instruction.called() = reference() as? MethodReference
private fun MethodReference.takes() = parameterTypes.map(CharSequence::toString)

private val longPressMenuResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        decode(STRINGS)
        document(STRINGS).use { strings ->
            val resources = strings.getElementsByTagName("resources").item(0) as Element
            resources.appendChild(strings.createElement("string").also {
                it.setAttribute("name", "heval_long_press_menu")
                it.textContent = "Long-press menu"
            })
        }
    }
}

@Suppress("unused")
val longPressMenuPatch = bytecodePatch(
    name = "Choose long-press menu entries",
    description = "Adds a page menu entry where you choose what the menu for links, pictures and videos shows.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    dependsOn(longPressMenuResourcePatch)
    extendWith("extensions/brave.mpe")

    execute {
        // ── 1. The menu's groups go through the extension before Brave looks at them ────────────
        //  showContextMenu asks the populator for them with an interface call without arguments that returns a List, and
        //  first checks whether the list is empty. Both populators (page and custom tab, and the one around it) end there.
        val show = ShowContextMenuFingerprint.method
        val insns = show.instructions.toList()
        val asked = insns.indices.filter { index ->
            val ref = insns[index].called()
            insns[index].opcode == Opcode.INVOKE_INTERFACE && ref?.returnType == LIST && ref.parameterTypes.isEmpty() &&
                insns.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                insns.getOrNull(index + 2)?.called()?.let { it.definingClass == LIST && it.name == "isEmpty" } == true
        }.singleOrNull() ?: throw PatchException("${show.name}: the menu's groups are not asked for once")
        val groups = (insns[asked + 1] as OneRegisterInstruction).registerA
        val cast = (0 until asked).lastOrNull {
            insns[it].opcode == Opcode.CHECK_CAST && (insns[it].reference() as TypeReference).type == ACTIVITY
        } ?: throw PatchException("${show.name}: no activity before the menu's groups")
        val activity = (insns[cast] as OneRegisterInstruction).registerA
        if (insns.subList(cast + 1, asked + 2).any { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == activity }) {
            throw PatchException("${show.name}: the activity's register is used again before the menu's groups")
        }
        if (groups > 15 || activity > 15) throw PatchException("${show.name}: v$groups and v$activity do not fit the call")
        show.requireNoBranchTargetAt(asked + 2, "menu groups")

        // ── 2. How an entry keeps its menu id ───────────────────────────────────────────────────
        //  The populator puts (menu id, title, enabled) in a PropertyModel under fixed keys; the entry around it is
        //  what its other methods return. Names are R8's, so all three are read from there.
        val model = ContextMenuEntryModelFingerprint.method
        val populator = ContextMenuEntryModelFingerprint.classDef
        val menuInterface = insns[asked].called()!!.definingClass
        if (menuInterface !in populator.interfaces) throw PatchException("${populator.type} does not make the menu's groups")
        val made = model.instructions.toList()
        val idParameter = model.implementation!!.registerCount - 3
        val boxed = made.indices.singleOrNull {
            made[it].called()?.let { ref -> ref.definingClass == "Ljava/lang/Integer;" && ref.name == "valueOf" } == true &&
                (made[it] as? FiveRegisterInstruction)?.registerC == idParameter
        } ?: throw PatchException("${model.name}: the menu id is not kept once")
        val value = (made[boxed + 1] as OneRegisterInstruction).registerA
        val put = made.drop(boxed + 2).firstOrNull { it.called()?.name == "put" } as? FiveRegisterInstruction
        if (put == null || put.registerE != value) throw PatchException("${model.name}: the menu id is not put in the model")
        val key = made.take(boxed).lastOrNull {
            it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == put.registerD
        }?.takeIf { it.opcode == Opcode.SGET_OBJECT }?.reference() as? FieldReference
            ?: throw PatchException("${model.name}: no key for the menu id")

        val entry = populator.methods.mapNotNull { method ->
            method.returnType.takeIf { type ->
                val code = method.implementation?.instructions?.toList().orEmpty()
                code.any { it.called()?.let { ref -> ref.definingClass == populator.type && ref.name == model.name && ref.takes() == model.parameterTypes.map(CharSequence::toString) } == true } &&
                    code.any { it.opcode == Opcode.NEW_INSTANCE && (it.reference() as TypeReference).type == type }
            }
        }.distinct().singleOrNull() ?: throw PatchException("${populator.type}: no single entry type")
        val entryModel = classDefBy(entry).fields.singleOrNull { it.type == PROPERTY_MODEL_TYPE }
            ?: throw PatchException("$entry: no single model")

        // The model's int getter takes the key's own type or one it extends.
        val keyTypes = generateSequence(key.type) { classDefByOrNull(it)?.superclass }.toSet()
        val getter = classDefBy(PROPERTY_MODEL_TYPE).methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.returnType == "I" &&
                it.parameterTypes.singleOrNull()?.toString() in keyTypes
        } ?: throw PatchException("$PROPERTY_MODEL_TYPE: no single int getter for ${key.type}")

        val menuId = mutableClassDefBy(LONG_PRESS_MENU).methods.single { it.name == "menuId" }
        menuId.addInstructionsChecked(
            0,
            """
                check-cast p0, $entry
                iget-object p0, p0, $entry->${entryModel.name}:$PROPERTY_MODEL_TYPE
                sget-object p1, ${key.definingClass}->${key.name}:${key.type}
                invoke-virtual {p0, p1}, $PROPERTY_MODEL_TYPE->${getter.name}(${getter.parameterTypes.single()})I
                move-result p0
                return p0
            """,
        )

        show.addInstructionsChecked(
            asked + 2,
            """
                invoke-static {v$groups, v$activity}, $LONG_PRESS_MENU->filter(${LIST}$ACTIVITY)$LIST
                move-result-object v$groups
            """,
        )

        // ── 3. The page menu row that opens the list of choices ─────────────────────────────────
        addPageMenuRow(MENU_ID, "$LONG_PRESS_MENU->titleId(Landroid/content/Context;)I")
        addPageMenuAction(MENU_ID, "invoke-static {p0}, $LONG_PRESS_MENU->choose($ACTIVITY)V")
    }
}
