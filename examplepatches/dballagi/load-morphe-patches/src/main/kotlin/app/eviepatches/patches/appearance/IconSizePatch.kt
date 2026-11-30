package app.eviepatches.patches.appearance

import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.eviepatches.shared.evieFolderRenderingPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

private const val SIZING = "Lapp/eviepatches/extension/IconSizing;"

@Suppress("unused")
val iconSizePatch = bytecodePatch(
    name = "Per-app icon size",
    description = "Adds an icon-size slider with preview and reset to App options, without resizing labels or touch targets.",
    default = false,
) {
    category("Appearance")
    compatibleWith(evieCompatibility)
    dependsOn(evieExtensionPatch, evieFolderRenderingPatch)
    execute {
        val adapter = mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/appoptions/AppOptionsFragment\$AppOptionsAdapter;",
        )
        val constructor = adapter.methods.single { it.name == "<init>" }
        constructor.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.reversed().forEach {
                constructor.addInstructions(it, "invoke-static {p0}, $SIZING->addOption(Ljava/lang/Object;)V")
            }
        val bindOption = adapter.methods.single { it.name == "onBindViewHolder" }
        bindOption.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2}, $SIZING->option(Ljava/lang/Object;Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :original_option
            return-void
        """, ExternalLabel("original_option", bindOption.implementation!!.instructions.first()))
        mutableClassDefBy("Lcom/voxel/launcher3/BubbleTextView;").methods.single {
            it.name == "applyCellParams"
        }.addInstructions(0, "invoke-static {p0}, $SIZING->shortcut(Landroid/widget/TextView;)V")
        val draw = mutableClassDefBy("Lcom/voxel/launcher3/FastBitmapDrawable;").methods.single { it.name == "draw" }
        draw.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.reversed().forEach {
                draw.addInstructions(it, "invoke-static {p1}, $SIZING->end(Landroid/graphics/Canvas;)V")
            }
        draw.addInstructions(0, "invoke-static {p0, p1}, $SIZING->begin(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)V")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/view/BadgeableAppIcon;").methods.single {
            it.name == "loadImage"
        }.addInstructions(0, "invoke-static {p0, p1}, $SIZING->drawer(Landroid/view/ViewGroup;Landroid/net/Uri;)V")
    }
}
