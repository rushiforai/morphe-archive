package app.yologurt.patches.vivaldi.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// The button is 52 dp wide, with a 24 dp icon drawn 14 dp from its start edge.
private const val DEFAULT_WIDTH_DP = 52
private const val ICON_SIZE_DP = 24
private const val DEFAULT_ICON_START_DP = 14

private const val SCALE_PADDING_METHOD = "patch_scaleIconPadding"

@Suppress("unused")
val compactNewTabButtonPatch = patch(
    name = "Compact new tab button",
    description = "Narrows the new tab (+) button padding in the address bar from 52 dp to 40 dp. The width can be adjusted at the time of patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    val widthOption = intOption(
        key = "buttonWidth",
        default = 40,
        values = mapOf(
            "40 dp (same as the other buttons)" to 40,
            "44 dp" to 44,
            "48 dp" to 48,
        ),
        title = "Button width",
        description = "Width of the button in dp. Vivaldi uses $DEFAULT_WIDTH_DP dp.",
        required = true,
    ) { it != null && it in ICON_SIZE_DP..DEFAULT_WIDTH_DP }

    execute {
        val width = widthOption.value!!
        // Space on each side of the icon, as a fraction of the original start padding.
        val iconInset = width - ICON_SIZE_DP
        val originalInset = DEFAULT_ICON_START_DP * 2

        // Width: scale the 52 dp dimension the button reads in its constructor.
        OptionalButtonViewConstructorFingerprint.let {
            val putIndex = it.instructionMatches.last().index
            val register = it.method.getInstruction<TwoRegisterInstruction>(putIndex).registerA
            if (register > 15) throw PatchException("Unexpected register v$register")

            it.method.addInstructions(
                putIndex,
                """
                    mul-int/lit16 v$register, v$register, $width
                    div-int/lit16 v$register, v$register, $DEFAULT_WIDTH_DP
                """
            )
        }

        // Icon: move it so it is centered in the narrower button.
        OptionalButtonViewOnFinishInflateFingerprint.let {
            it.classDef.methods.add(
                ImmutableMethod(
                    OPTIONAL_BUTTON_VIEW_CLASS,
                    SCALE_PADDING_METHOD,
                    listOf(ImmutableMethodParameter("Landroid/view/View;", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(5),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            if-eqz p0, :done
                            invoke-virtual { p0 }, Landroid/view/View;->getPaddingStart()I
                            move-result v0
                            mul-int/lit16 v0, v0, $iconInset
                            div-int/lit16 v0, v0, $originalInset
                            invoke-virtual { p0 }, Landroid/view/View;->getPaddingTop()I
                            move-result v1
                            invoke-virtual { p0 }, Landroid/view/View;->getPaddingEnd()I
                            move-result v2
                            invoke-virtual { p0 }, Landroid/view/View;->getPaddingBottom()I
                            move-result v3
                            invoke-virtual { p0, v0, v1, v2, v3 }, Landroid/view/View;->setPaddingRelative(IIII)V
                            :done
                            return-void
                        """
                    )
                }
            )

            // Right after super.onFinishInflate(), while p0 still holds the button
            // (later in the method the register is reused).
            val method = it.method
            val superCallIndex = method.implementation!!.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_SUPER &&
                    (instruction as? ReferenceInstruction)?.reference
                        ?.let { ref -> (ref as? MethodReference)?.name == "onFinishInflate" } == true
            }
            if (superCallIndex < 0) throw PatchException("onFinishInflate does not call super")

            // The icon button and the view used to animate icon changes.
            val views = listOf("optional_toolbar_button", "swappable_icon_animation_image")
                .map { name -> resourceId(ResourceType.ID, name) }

            method.addInstructions(
                superCallIndex + 1,
                views.joinToString("\n") { id ->
                    """
                        const v0, 0x${id.toString(16)}
                        invoke-virtual { p0, v0 }, Landroid/view/View;->findViewById(I)Landroid/view/View;
                        move-result-object v0
                        invoke-static { v0 }, $OPTIONAL_BUTTON_VIEW_CLASS->$SCALE_PADDING_METHOD(Landroid/view/View;)V
                    """
                }
            )
        }
    }
}
