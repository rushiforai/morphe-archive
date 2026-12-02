package app.yologurt.patches.vivaldi.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Tap handler of the Panels button. On phones it opens Panels with a static call taking the activity. */
internal object PanelButtonClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "vivaldi_search_engine_suggestion_view"),
        methodCall(definingClass = "Lorg/chromium/ui/base/DeviceFormFactor;"),
    )
)

/** Handles taps on main menu items in the browser window. */
internal object MenuActionFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
    returnType = "Z",
    parameters = listOf("I", "Z", "Landroid/os/Bundle;", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "vivaldi_vpn_menu_id"),
    )
)

private const val PANEL_BUTTON_CLASS = "Lorg/vivaldi/browser/toolbar/PanelButton;"
private const val PANELS_TEXT_ID = 0x7f141692L
private const val PROPERTY_MODEL_CLASS = "Lorg/chromium/ui/modelutil/PropertyModel;"

// The toolbar icon is 56 dp with a 25.5 x 23.5 dp symbol. The menu fits icons into 24 dp, which made it
// tiny, and drawing it at full size made it bigger than the other menu icons (about 17.5 to 19.5 dp).
// This inset draws it at 73%, so the symbol is about 18.6 x 17.2 dp: (1 - 56 * 0.73 / 24) / 2 = -0.35167.
private const val ICON_INSET_FRACTION_BITS = "-0x414bf259"

private fun Instruction.literalOrNull() = (this as? WideLiteralInstruction)?.wideLiteral

@Suppress("unused")
val panelsToMenuPatch = patch(
    name = "Move Panels button to menu",
    description = "Removes the Panels button from the address bar and adds it to the main menu instead (where it can also be hidden).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)

    execute {
        // 1. Hide the Panels button.
        val panelButton = mutableClassDefBy(PANEL_BUTTON_CLASS)
        val superclass = panelButton.superclass
            ?: throw PatchException("Panels button has no superclass")

        if (panelButton.methods.any { it.name == "setVisibility" }) {
            throw PatchException("Panels button already overrides setVisibility")
        }

        // Whatever visibility the app asks for, the button stays gone.
        panelButton.methods.add(
            ImmutableMethod(
                PANEL_BUTTON_CLASS,
                "setVisibility",
                listOf(ImmutableMethodParameter("I", null, null)),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        const/16 p1, 0x8
                        invoke-super { p0, p1 }, $superclass->setVisibility(I)V
                        return-void
                    """
                )
            }
        )

        // The Panels button's own id is used as the menu item id. It is not used by any menu item.
        val panelId = resourceId(ResourceType.ID, "panel_button")

        // The call that opens Panels: the first static call after the tablet check that takes one argument.
        val openPanels = PanelButtonClickFingerprint.let {
            val instructions = it.originalMethod.implementation!!.instructions.toList()
            val start = it.instructionMatches.last().index
            instructions.drop(start + 1).mapNotNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC) return@mapNotNull null
                (instruction as ReferenceInstruction).reference as? MethodReference
            }.firstOrNull { ref -> ref.parameterTypes.size == 1 && ref.returnType == "V" }
                ?: throw PatchException("Could not find how the Panels button opens Panels")
        }

        // 2. Open Panels when the menu item is tapped. Goes first, before the method moves its arguments.
        MenuActionFingerprint.method.addInstructions(
            0,
            """
                move/from16 v0, p1
                const v1, 0x${panelId.toString(16)}
                if-ne v0, v1, :not_panel
                move-object/from16 v0, p0
                invoke-static { v0 }, $openPanels
                const/4 v0, 0x1
                return v0
                :not_panel
                nop
            """
        )

        // 3. Add the item to the menu, built the same way as the Notes item, right before it.
        val menuMethod = AppMenuItemsFingerprint.method
        val original = AppMenuItemsFingerprint.originalMethod.implementation!!.instructions.toList()
        val notesId = resourceId(ResourceType.ID, "vivaldi_notes_menu_id")

        val notesIdIndex = original.indexOfFirst { it.literalOrNull() == notesId }
        if (notesIdIndex < 0) throw PatchException("Could not find the Notes menu item")
        val blockStart = (notesIdIndex downTo maxOf(0, notesIdIndex - 6)).firstOrNull {
            original[it].opcode == Opcode.NEW_INSTANCE
        } ?: throw PatchException("Could not find where the Notes menu item starts")
        val factoryIndex = (notesIdIndex until notesIdIndex + 6).first {
            original[it].opcode == Opcode.INVOKE_STATIC_RANGE
        }
        // The block ends with wrapping the item as a menu row. The call that then adds it to the menu
        // is taken from any menu item, because "Hide menu items" may already have removed Notes' one.
        val wrapIndex = (factoryIndex until factoryIndex + 6).firstOrNull {
            original[it].opcode == Opcode.INVOKE_DIRECT
        } ?: throw PatchException("Could not find how the Notes menu item is wrapped")
        val itemRegister = (original[blockStart] as OneRegisterInstruction).registerA
        val listTypes = generateSequence(menuMethod.returnType) { classDefByOrNull(it)?.superclass }.toSet()
        val addCall = (menuMethod.implementation!!.instructions.toList() + original).firstOrNull {
            if (it.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val ref = (it as ReferenceInstruction).reference as MethodReference
            val call = it as FiveRegisterInstruction
            call.registerCount == 2 && call.registerD == itemRegister && ref.definingClass in listTypes &&
                ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
        } ?: throw PatchException("Could not find how menu items are added")

        // The factory takes (context, helper, id, text, icon, flag) in consecutive registers.
        val factory = original[factoryIndex] as RegisterRangeInstruction
        val textRegister = factory.startRegister + 3
        val iconRegister = factory.startRegister + 4

        // Icon: the drawable the Panels button loads in its constructor.
        val panelIcon = classDefBy(PANEL_BUTTON_CLASS).methods.first { it.name == "<init>" }
            .implementation!!.instructions
            .firstNotNullOfOrNull { it.literalOrNull()?.takeIf { value -> value > 0x7f000000 } }
            ?: throw PatchException("Could not find the Panels icon")

        // Text: Vivaldi's "Panels" string, the label of the Panels button in the toolbar layouts.
        // String names are hidden in this app and it is only used in layouts, so it is fixed
        // to this version's id.
        val panelText = PANELS_TEXT_ID

        fun render(instruction: Instruction): String {
            val ref = (instruction as? ReferenceInstruction)?.reference
            return when (instruction.opcode) {
                Opcode.NEW_INSTANCE -> "new-instance v${(instruction as OneRegisterInstruction).registerA}, $ref"
                Opcode.IGET_OBJECT -> (instruction as TwoRegisterInstruction).let {
                    "iget-object v${it.registerA}, v${it.registerB}, $ref"
                }
                Opcode.CONST, Opcode.CONST_16, Opcode.CONST_4, Opcode.CONST_HIGH16 -> {
                    val register = (instruction as OneRegisterInstruction).registerA
                    val value = when {
                        instruction.literalOrNull() == notesId -> panelId.toLong()
                        register == textRegister && instruction.literalOrNull()!! > 0xffff -> panelText
                        register == iconRegister && instruction.literalOrNull()!! > 0xffff -> panelIcon
                        else -> instruction.literalOrNull()!!
                    }
                    "const v$register, 0x${value.toString(16)}"
                }
                Opcode.INVOKE_STATIC_RANGE -> (instruction as RegisterRangeInstruction).let {
                    "invoke-static/range { v${it.startRegister} .. v${it.startRegister + it.registerCount - 1} }, $ref"
                }
                Opcode.MOVE_RESULT_OBJECT -> "move-result-object v${(instruction as OneRegisterInstruction).registerA}"
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL -> (instruction as FiveRegisterInstruction).let {
                    val registers = listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG)
                        .take(it.registerCount).joinToString(", ") { r -> "v$r" }
                    val op = if (instruction.opcode == Opcode.INVOKE_DIRECT) "invoke-direct" else "invoke-virtual"
                    "$op { $registers }, $ref"
                }
                else -> throw PatchException("Unexpected instruction in the Notes menu item: ${instruction.opcode}")
            }
        }

        // The Panels icon is drawn on a 56 dp canvas for the toolbar, with the icon itself in the middle
        // 24 dp. Menu icons are shown at 24 dp, so the canvas would be shrunk to less than half size.
        // Wrap it so the outer 16 dp on each side falls outside the menu's icon space, like the other icons.
        val contextRead = original.subList(blockStart, factoryIndex).firstOrNull {
            it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == factory.startRegister
        } as TwoRegisterInstruction? ?: throw PatchException("Could not find the menu's context")
        val factoryMethod = (original[factoryIndex] as ReferenceInstruction).reference as MethodReference
        val factoryCode = classDefBy(factoryMethod.definingClass).methods.first {
            it.name == factoryMethod.name &&
                it.parameterTypes.map(CharSequence::toString) == factoryMethod.parameterTypes.map(CharSequence::toString)
        }.implementation!!.instructions.toList()
        val setIconIndex = factoryCode.indexOfLast {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == PROPERTY_MODEL_CLASS && ref.returnType == "V" &&
                ref.parameterTypes.size == 2
        }
        if (setIconIndex < 0) throw PatchException("Could not find how menu icons are set")
        val setIcon = (factoryCode[setIconIndex] as ReferenceInstruction).reference as MethodReference
        val keyRegister = (factoryCode[setIconIndex] as FiveRegisterInstruction).registerD
        val iconKey = (setIconIndex downTo 0).map { factoryCode[it] }.firstOrNull {
            it.opcode == Opcode.SGET_OBJECT && (it as OneRegisterInstruction).registerA == keyRegister
        }?.let { (it as ReferenceInstruction).reference }
            ?: throw PatchException("Could not find the menu icon property")

        val model = factory.startRegister
        val temp1 = factory.startRegister + 1
        val temp2 = factory.startRegister + 2
        val temp3 = factory.startRegister + 3
        val iconFix = """
            iget-object v$temp1, v${contextRead.registerB}, ${(contextRead as ReferenceInstruction).reference}
            invoke-virtual { v$temp1, v$iconRegister }, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;
            move-result-object v$temp1
            new-instance v$temp2, Landroid/graphics/drawable/InsetDrawable;
            const v$temp3, $ICON_INSET_FRACTION_BITS
            invoke-direct { v$temp2, v$temp1, v$temp3 }, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;F)V
            sget-object v$temp1, $iconKey
            invoke-virtual { v$model, v$temp1, v$temp2 }, $setIcon
        """

        val blockLines = (original.subList(blockStart, wrapIndex + 1) + addCall).map { render(it) }.toMutableList()
        val modelLine = blockLines.indexOfFirst { it.startsWith("move-result-object v$model") }
        if (modelLine < 0) throw PatchException("Could not find the Panels menu item model")
        blockLines.add(modelLine + 1, iconFix)
        val panelBlock = blockLines.joinToString("\n")

        // Insert at the same place in the current method (earlier patches may have added instructions).
        val insertIndex = menuMethod.implementation!!.instructions.indexOfFirst { it.literalOrNull() == notesId }
            .let { index ->
                (index downTo maxOf(0, index - 6)).firstOrNull {
                    menuMethod.implementation!!.instructions[it].opcode == Opcode.NEW_INSTANCE
                } ?: throw PatchException("Could not find where to add Panels to the menu")
            }
        menuMethod.addInstructions(insertIndex, panelBlock)
    }
}
