package app.polishapps.patches.yanosik.shelf

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.targetsFor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private data class ShelfTargets(
    /** Composable of the idle map shelf: search box, shortcut tiles and the rows below them. */
    val searchMenu: MethodTarget,
    /** Shortcut tiles composable, as `Lclass;->name`. */
    val shortcutTiles: String,
    /** "Main page" and "Road assistance" rows composable. */
    val footerRows: String,
    /** Lambda that draws the bottom sheet around whichever content is shown. */
    val sheet: MethodTarget,
    /** Sheet wrapper composable, whose first parameter is the shown content. */
    val sheetHost: MethodTarget,
    /** The sheet lambda's field holding the shown content. */
    val sheetContent: String,
    /** Content type of the idle map shelf. */
    val searchState: String,
    val sheetShadow: String,
    val sheetBackground: String,
    val sheetDraggable: String,
    val dragHandle: String,
)

private val targetsByVersion = mapOf(
    YANOSIK_26_11_0 to ShelfTargets(
        searchMenu = MethodTarget(
            "Ll78;", "e", listOf("Liv4;", "Lqwi;", "Lmv4;", "Lwvc;", "Lop3;", "I"), "V",
        ),
        shortcutTiles = "Lw7d;->i",
        footerRows = "Ltjp;->a",
        sheet = MethodTarget(
            "Lzu4;", "invoke", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;",
        ),
        sheetHost = MethodTarget(
            "Lq14;",
            "e",
            listOf(
                "Ljava/lang/Object;", "Lof8;", "Luu4;", "Lmv4;", "Lwvc;", "Lx2o;", "Lof8;", "Lof8;", "Lmf8;",
                "Lof8;", "Leg8;", "Lgg8;", "Lgn3;", "Lop3;", "I", "I", "I",
            ),
            "V",
        ),
        sheetContent = "Lzu4;->H:Ljava/lang/Object;",
        searchState = "Lb68;",
        sheetShadow = "Lhkj;->e",
        sheetBackground = "Lk8c;->o",
        sheetDraggable = "Lmv4;->e",
        dragHandle = "Lh4c;->g",
    ),
)

/** `0.6f`, the opacity of the scrim behind a fully expanded sheet. */
private val SCRIM_OPACITY = 0.6f.toRawBits()

/** Raw bits of `0.0001f` dp. */
private val NEGLIGIBLE_ELEVATION = 0.0001f.toRawBits()

/** Indices of the calls to [target], given as `Lclass;->name`. */
private fun MutableMethod.callsTo(target: String) = instructions.toList().mapIndexedNotNull { index, instruction ->
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
    index.takeIf { reference != null && "${reference.definingClass}->${reference.name}" == target }
}

private fun MutableMethod.singleCallTo(target: String): Int {
    val calls = callsTo(target)
    return calls.singleOrNull()
        ?: throw PatchException("Expected one call to $target in $definingClass->$name, found ${calls.size}")
}

private fun MutableMethod.resultRegister(callIndex: Int) =
    getInstruction<OneRegisterInstruction>(callIndex + 1).registerA

/**
 * Shrinks the idle map shelf to its search box, floating directly over the map.
 *
 * The shortcut tiles and the "Main page" / "Road assistance" rows are not composed, and the bottom
 * sheet around the search box hides its shadow, background, drag handle and the scrim over the map
 * (with a single height left, the sheet would otherwise count as fully expanded). The other contents of
 * the same sheet (reports, settings, notifications, ...) keep their normal look.
 */
@Suppress("unused")
val tinyMapShelfPatch = bytecodePatch(
    name = "Tiny map shelf",
    description = "Leaves only a floating search box at the bottom of the map.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANOSIK_26_11_0)

    execute {
        val targets = targetsFor(targetsByVersion)

        // 1. Compose nothing below the search box.
        targets.searchMenu.fingerprint().method.apply {
            listOf(targets.shortcutTiles, targets.footerRows).forEach {
                replaceInstruction(singleCallTo(it), "nop")
            }
        }

        // 2. Keep the map undimmed behind it: zero the scrim opacity right after it is scaled.
        targets.sheetHost.fingerprint().method.apply {
            val scale = instructions.toList().indices.singleOrNull {
                (getInstruction(it) as? NarrowLiteralInstruction)?.narrowLiteral == SCRIM_OPACITY
            } ?: throw PatchException("No scrim opacity found in $definingClass->$name")
            val product = getInstruction<TwoRegisterInstruction>(scale + 1)
            if (getInstruction(scale + 1).opcode != Opcode.MUL_FLOAT_2ADDR) {
                throw PatchException("Unexpected scrim opacity code in $definingClass->$name")
            }
            // The factor's register is overwritten by both paths that follow.
            val scratch = product.registerB

            addInstructionsWithLabels(
                scale + 2,
                """
                    move-object/from16 v$scratch, p0
                    instance-of v$scratch, v$scratch, ${targets.searchState}
                    if-eqz v$scratch, :dimmed
                    const/4 v${product.registerA}, 0x0
                """,
                ExternalLabel("dimmed", getInstruction(scale + 2)),
            )
        }

        // 3. Drop the sheet around it. The later edit is made first so the earlier indices stay valid.
        targets.sheet.fingerprint().method.apply {
            // The drag handle is drawn if the last draggability check before it passes.
            val handle = singleCallTo(targets.dragHandle)
            val check = callsTo(targets.sheetDraggable).lastOrNull { it < handle }
                ?: throw PatchException("No drag handle check found in $definingClass->$name")
            val visible = resultRegister(check)
            val shadow = singleCallTo(targets.sheetShadow)
            val background = singleCallTo(targets.sheetBackground)

            // v1 is overwritten before its next read.
            if (visible != 0) throw PatchException("Unexpected drag handle register v$visible")
            addInstructions(
                check + 2,
                """
                    move-object/from16 v1, p0
                    iget-object v1, v1, ${targets.sheetContent}
                    instance-of v1, v1, ${targets.searchState}
                    xor-int/lit8 v1, v1, 0x1
                    and-int/2addr v0, v1
                """,
            )

            // The shadow and background modifiers stay in place and only get invisible values. Adding and
            // removing them as the content changes leaves pointer input with detached layout coordinates,
            // which crashes on the next tap after the sheet has shown something else.

            // Color is transparent when zero. The register of the background shape, loaded next, is free.
            val shape = background - 1
            val color = getInstruction<FiveRegisterInstruction>(background).registerD
            val shapeRegister = getInstruction<OneRegisterInstruction>(shape).registerA
            if (getInstruction(shape).opcode != Opcode.SGET_OBJECT) {
                throw PatchException("Unexpected sheet background code in $definingClass->$name")
            }
            addInstructionsWithLabels(
                shape,
                """
                    move-object/from16 v$shapeRegister, p0
                    iget-object v$shapeRegister, v$shapeRegister, ${targets.sheetContent}
                    instance-of v$shapeRegister, v$shapeRegister, ${targets.searchState}
                    if-eqz v$shapeRegister, :opaque
                    const-wide/16 v$color, 0x0
                """,
                ExternalLabel("opaque", getInstruction(shape)),
            )

            // A zero elevation would drop the shadow's layer altogether, so it is only made negligible.
            val shadowCall = getInstruction<FiveRegisterInstruction>(shadow)
            val elevation = shadowCall.registerD
            val defaults = shadowCall.registerF
            val load = (shadow downTo 0).first {
                (getInstruction(it) as? OneRegisterInstruction)?.registerA == defaults &&
                    getInstruction(it) is NarrowLiteralInstruction
            }
            addInstructionsWithLabels(
                load,
                """
                    move-object/from16 v$defaults, p0
                    iget-object v$defaults, v$defaults, ${targets.sheetContent}
                    instance-of v$defaults, v$defaults, ${targets.searchState}
                    if-eqz v$defaults, :raised
                    const v$elevation, $NEGLIGIBLE_ELEVATION
                """,
                ExternalLabel("raised", getInstruction(load)),
            )
        }
    }
}
