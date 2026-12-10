package app.saketh.patches.webnovel.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.saketh.patches.shared.Constants.COMPATIBILITY_WEBNOVEL
import app.saketh.patches.webnovel.controls.hookAt
import app.saketh.patches.webnovel.controls.registerFeature
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HOOKS = "Lapp/saketh/extension/theme/ThemeHooks;"

private val navigationAppearanceHooksPatch = patch {
    dependsOn(themeHooksPatch)

    execute {
        val navigation = "Lcom/qidian/Int/reader/view/MainPageTabItemView;"
        val tabs = mutableClassDefBy(navigation)
        // setActive(Boolean) stores the tab's selected flag first.
        val selected = tabs.methods.single { method ->
            method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any { it.isImageResourceCall() }
        }.implementation!!.instructions.first { it.opcode == Opcode.IPUT_BOOLEAN }
            .let { ((it as ReferenceInstruction).reference as FieldReference).name }
        // Tabs with a custom navigation skin take the classic path: skin-resolved icons, no indicator.
        val classic = tabs.methods.filter { method ->
            val instructions = method.implementation?.instructions.orEmpty()
            instructions.any { it.isImageResourceCall() } && instructions.any { it.isSkinIconCall() }
        }
        check(classic.size == 2) { "Expected selection and recolor tab icon updates, found ${classic.map { it.name }}" }
        classic.forEach { method ->
            method.apply {
                check(implementation!!.registerCount < 16)
                val call = implementation!!.instructions.withIndex().single { it.value.isImageResourceCall() }
                val registers = call.value as FiveRegisterInstruction
                // The stock resource ID is dead here. Keep the Glide branch's labels after this hook.
                addInstructions(call.index + 1, """
                    iget-boolean v${registers.registerD}, p0, $navigation->$selected:Z
                    invoke-static { v${registers.registerC}, v${registers.registerD} }, $HOOKS->navigationIcon(Landroid/widget/ImageView;Z)V
                """)
            }
        }
        // Stock tabs use the indicator style, whose fixed accent colors bypass the skin resolver.
        // It is the only void, parameterless tab method that colors both the label and the icon tint.
        tabs.methods.single { method ->
            val calls = method.implementation?.instructions.orEmpty()
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name }
            method.parameterTypes.isEmpty() && method.returnType == "V" && "setTextColor" in calls &&
                "setImageTintList" in calls && "setBackground" in calls && "setImageResource" in calls
        }.apply {
            val instructions = implementation!!.instructions
            val imageResource = instructions.single { it.isImageResourceCall() }
            val resource = instructions[instructions.indexOf(imageResource) - 2]
                .let { (it as ReferenceInstruction).reference as MethodReference }
            check(resource.definingClass == navigation && resource.parameterTypes.isEmpty() && resource.returnType == "I")
            val binding = instructions.firstNotNullOf {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { call ->
                    call.definingClass == navigation && call.parameterTypes.isEmpty() && call.returnType.startsWith("L")
                }
            }
            val icon = instructions.firstNotNullOf {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field ->
                    field.definingClass == binding.returnType && field.type == "Landroidx/appcompat/widget/AppCompatImageView;"
                }
            }
            val label = instructions.firstNotNullOf {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field ->
                    field.definingClass == binding.returnType && field.type == "Landroid/widget/TextView;"
                }
            }
            check(implementation!!.registerCount in 4..16)
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed().forEach { index ->
                hookAt(index, """
                    invoke-direct { p0 }, $binding
                    move-result-object v0
                    iget-object v0, v0, $icon
                    invoke-direct { p0 }, $resource
                    move-result v1
                    invoke-direct { p0 }, $binding
                    move-result-object v2
                    iget-object v2, v2, $label
                    invoke-static { p0, v0, v2, v1 }, $HOOKS->indicatorNavigation(Landroid/view/View;Landroid/widget/ImageView;Landroid/widget/TextView;I)V
                """)
            }
        }
    }
}

@Suppress("unused")
val materialYouPatch = patch(
    name = "Material You colors",
    description = "Adds wallpaper-based native app colors and a separate reader page/text palette on Android 12+. Preserves saved reader presets and layouts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)
    dependsOn(themeHooksPatch, navigationAppearanceHooksPatch)

    execute {
        registerFeature("material_you")
        registerFeature("reader_material_you")
    }
}

@Suppress("unused")
val communityThemesPatch = patch(
    name = "Community themes",
    description = "Adds an offline gallery with light and dark reader and app palettes, plus icon packs for the bottom bar and native actions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)
    dependsOn(communityPalettePatch, communityIconsPatch, navigationAppearanceHooksPatch)

    execute {
        registerFeature("community_themes")
        patchCommunityReaderViewport()
        val main = mutableClassDefBy("Lcom/qidian/Int/reader/MainActivity;")
        main.methods.single { method ->
            method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "llBottomNav"
                }
        }.apply {
            // Change only the stock content height. The app adds the system inset afterward.
            val stockHeight = implementation!!.instructions.withIndex().single {
                it.value.opcode == Opcode.CONST_16 && (it.value as NarrowLiteralInstruction).narrowLiteral == 64
            }
            val register = (stockHeight.value as OneRegisterInstruction).registerA
            check(implementation!!.instructions[stockHeight.index + 1].opcode == Opcode.INT_TO_FLOAT)
            hookAt(stockHeight.index + 1, """
                invoke-static/range { v$register .. v$register }, $HOOKS->bottomTabHeightDp(I)I
                move-result v$register
            """)
        }
        // App content and the stock bottom bar get separate surfaces. The rail uses the third write.
        val homeSurfaces = main.methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "bottom_bar_bg"
                }
        }
        homeSurfaces.apply {
            val surfaces = implementation!!.instructions.withIndex().filter {
                val call = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/view/View;" && call.name == "setBackgroundColor"
            }
            check(surfaces.size == 3) { "Expected content, bottom bar and rail background writes" }
            listOf("mainPageSurface", "navigationSurface").zip(surfaces.take(2)).forEach { (hook, write) ->
                val registers = write.value as FiveRegisterInstruction
                replaceInstruction(write.index,
                    "invoke-static { v${registers.registerC}, v${registers.registerD} }, $HOOKS->$hook(Landroid/view/View;I)V")
            }
        }
        val savedSkin = homeSurfaces.implementation!!.instructions.single { it.opcode == Opcode.IPUT_BOOLEAN }
            .let { (it as ReferenceInstruction).reference as FieldReference }
        main.methods.single { it.name == "applySkin" && it.parameterTypes.isEmpty() }.apply {
            // The native skin observer repaints the tabs but does not publish Flutter's updated colors.
            val repaint = implementation!!.instructions.withIndex().single {
                val call = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == main.type && call.name == homeSurfaces.name
            }
            addInstructionsWithLabels(repaint.index + 1, """
                iget-boolean v0, p0, $savedSkin
                if-nez v0, :done
                invoke-virtual { p0 }, Lcom/qidian/Int/reader/BaseActivity;->resetFlutterThemeColor()V
                :done
                nop
            """)
        }
    }
}

private fun Instruction.isSkinIconCall(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference
    return reference?.definingClass == "Lcom/qidian/QDReader/utils/i;" && reference.parameterTypes.map(CharSequence::toString) == listOf("I") &&
        reference.returnType == "I"
}

private fun Instruction.isImageResourceCall(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference
    return reference?.definingClass == "Landroidx/appcompat/widget/AppCompatImageView;" &&
        reference.name == "setImageResource"
}
