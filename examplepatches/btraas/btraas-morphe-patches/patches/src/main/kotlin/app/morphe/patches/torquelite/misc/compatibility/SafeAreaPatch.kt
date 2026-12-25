package app.morphe.patches.torquelite.misc.compatibility

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.torque.shared.methodReference
import app.morphe.patches.torquelite.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torquelite.misc.extension.MAIN_ACTIVITY
import app.morphe.patches.torquelite.misc.extension.torqueLiteExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SAFE_AREA = "$EXTENSION_PACKAGE/SafeArea;"
private const val DASHBOARD_FIT = "$EXTENSION_PACKAGE/DashboardFit;"

private const val SETTINGS = "Lorg/prowl/torquefree/TorqueSettings;"

/** Draws the main screen's dashboard on its surface. */
private const val DASHBOARD = "Lorg/prowl/torquefree/views/MainLayout;"
private const val DASHBOARD_SURFACE = "Lorg/prowl/torquefree/views/MainLayout\$MySurfaceView;"

/** The base class of the dashboard's displays. */
private const val DISPLAY = "Lo/bvu;"

/** Holds the dashboard's paints. */
private const val PAINTS = "Lo/bvg;"
private const val TOP_BAR_PAINT = "ﹳ"

// The dashboard's fields.
private const val WIDTH = "ˌ"
private const val HEIGHT = "ˍ"
private const val SCROLL = "ᴶ"
/** The size the pages lay out in, set from the width and height as the dashboard draws. */
private const val PAGE_WIDTH = "ᒢ"
private const val PAGE_HEIGHT = "ᖮ"
private const val DISPLAYS = "ᵕ"
private const val SURFACE = "ˮ"
private const val MENU_BUTTON = "ᵌ"
/** Whether the page dots are highlighted, read first after the top bar. */
private const val DOTS_HIGHLIGHTED = "ٴ"

private fun Instruction.fieldReference() = ((this as? ReferenceInstruction)?.reference as? FieldReference)

private fun Instruction.isField(opcode: Opcode, definingClass: String, name: String) =
    this.opcode == opcode && fieldReference()?.let { it.definingClass == definingClass && it.name == name } == true

private fun Instruction.isCanvasCall(name: String) =
    methodReference()?.let { it.definingClass == "Landroid/graphics/Canvas;" && it.name == name } == true

/**
 * At target SDK 35 and above, Android draws the app edge to edge. The main screen's dashboard keeps
 * its background and dials on the whole screen, its top bar reaches the screen edges with its text and
 * icons clear of the cutout and the rounded corners, and its page dots and menu button stay clear of
 * the system bars. The other screens are moved clear of the system bars.
 */
internal val liteSafeAreaPatch = bytecodePatch {
    dependsOn(torqueLiteExtensionPatch)

    execute {
        // Registers for the other screens. The settings can be opened again after the app is restored.
        listOf(MAIN_ACTIVITY, SETTINGS).forEach { activity ->
            mutableClassDefBy(activity).methods.single {
                it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
            }.apply {
                val superCall = implementation!!.instructions.indexOfFirst {
                    it.opcode == Opcode.INVOKE_SUPER && it.methodReference()?.name == "onCreate"
                }
                check(superCall >= 0) { "No super.onCreate() in $activity" }
                addInstruction(
                    superCall + 1,
                    "invoke-static/range { p0 .. p0 }, $SAFE_AREA->onCreated(Landroid/app/Activity;)V"
                )
            }
        }

        applyDashboardSafeArea()
    }
}

private fun BytecodePatchContext.applyDashboardSafeArea() {
    mutableClassDefBy(DASHBOARD).methods.single {
        it.name == "ˊ" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
    }.apply {
        // Changed from the end of the method to its start. The list follows the changes.
        val instructions = implementation!!.instructions

        // The menu button, drawn in the bottom corner: the bitmap was read from its field just before.
        val buttonDraws = instructions.withIndex().filter { (index, instruction) ->
            instruction.isCanvasCall("drawBitmap") && instruction.methodReference()!!.parameterTypes.size == 4 &&
                    (instruction as FiveRegisterInstruction).registerD.let { bitmap ->
                        (index - 20 until index).reversed().map { instructions[it] }.firstOrNull { before ->
                            before is OneRegisterInstruction && before.registerA == bitmap &&
                                    before.opcode != Opcode.INVOKE_VIRTUAL
                        }?.isField(Opcode.IGET_OBJECT, DASHBOARD, MENU_BUTTON) == true
                    }
        }.map { it.index }
        check(buttonDraws.size == 2) { "Dashboard menu button drawing changed" }
        buttonDraws.forEach { index ->
            val call = instructions[index] as FiveRegisterInstruction
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, " +
                        "v${call.registerG} }, " +
                        "$SAFE_AREA->drawMenuButton(Landroid/graphics/Canvas;Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V"
            )
        }

        // After the page dots are highlighted or not is read, after the top bar: leave the bar and
        // keep the page dots and the menu button in the safe area.
        val afterBar = instructions.indexOfFirst { it.isField(Opcode.IGET_BOOLEAN, DASHBOARD, DOTS_HIGHLIGHTED) }
        check(afterBar >= 0) { "Dashboard page dots changed" }
        val dotsRegister = (instructions[afterBar] as TwoRegisterInstruction).registerA
        val scratch = (0..5).filter { it != dotsRegister }.take(2)
        addInstructions(
            afterBar + 1,
            """
                invoke-static { p1 }, $SAFE_AREA->leaveTopBar(Landroid/graphics/Canvas;)V
                iget v${scratch[0]}, p0, $DASHBOARD->$WIDTH:I
                const/4 v${scratch[1]}, 0
                invoke-static { v${scratch[0]}, v${scratch[1]} }, $SAFE_AREA->restoreBarWidth(II)I
                move-result v${scratch[0]}
                iput v${scratch[0]}, p0, $DASHBOARD->$WIDTH:I
                iget v${scratch[0]}, p0, $DASHBOARD->$HEIGHT:I
                const/4 v${scratch[1]}, 1
                invoke-static { v${scratch[0]}, v${scratch[1]} }, $SAFE_AREA->restoreBarWidth(II)I
                move-result v${scratch[0]}
                iput v${scratch[0]}, p0, $DASHBOARD->$HEIGHT:I
                invoke-static { p1 }, $SAFE_AREA->enterOverlay(Landroid/graphics/Canvas;)V
            """
        )

        // The top bar's status text, which stops before a camera in the middle of the bar.
        instructions.withIndex().filter { (_, instruction) -> instruction.isCanvasCall("drawText") }
            .also { check(it.size == 2) { "Dashboard top bar text changed" } }
            .forEach { (index, instruction) ->
                val call = instruction as FiveRegisterInstruction
                replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, " +
                            "v${call.registerG} }, " +
                            "$SAFE_AREA->drawBarText(Landroid/graphics/Canvas;Ljava/lang/String;FFLandroid/graphics/Paint;)V"
                )
            }

        // The top bar, upright or turned with the layout: each starts by reading the width it lays out
        // in for its first part, which ends 95 or 75 pixels before the end.
        val bars = instructions.withIndex().filter { (index, instruction) ->
            (instruction.isField(Opcode.IGET, DASHBOARD, WIDTH) || instruction.isField(Opcode.IGET, DASHBOARD, HEIGHT)) &&
                    instructions.getOrNull(index + 1)?.let {
                        it.opcode == Opcode.ADD_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral in listOf(-0x5f, -0x4b)
                    } == true
        }.groupBy({ it.value.fieldReference()!!.name }, { it.index })
            .map { (field, reads) -> reads.first() to field }
        check(bars.size == 2) { "Dashboard top bar changed" }
        bars.sortedByDescending { it.first }.forEach { (index, field) ->
            val id = if (field == WIDTH) 0 else 1
            // The registers are set right after.
            addInstructions(
                index,
                """
                    sget-object v1, $PAINTS->$TOP_BAR_PAINT:Landroid/graphics/Paint;
                    iget v2, p0, $DASHBOARD->$field:I
                    const/4 v3, $id
                    invoke-static { p1, v1, v2, v3 }, $SAFE_AREA->enterTopBar(Landroid/graphics/Canvas;Landroid/graphics/Paint;II)I
                    move-result v2
                    iput v2, p0, $DASHBOARD->$field:I
                """
            )
        }

        // The pages: scaled down to fit when laid out for a smaller screen.
        val displayDraws = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.methodReference()?.let {
                it.definingClass == DISPLAY && it.name == "ˊ" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
            } == true
        }.map { it.index }
        check(displayDraws.size == 1) { "Dashboard display drawing changed" }
        displayDraws.forEach { index ->
            val call = instructions[index] as FiveRegisterInstruction
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                        "$DASHBOARD_FIT->drawDisplay(Ljava/lang/Object;Landroid/graphics/Canvas;)V"
            )
        }
        // The pages start with a save() and a translate() by the scroll position.
        val pagesStart = instructions.withIndex().first { (index, instruction) ->
            instruction.isField(Opcode.IGET, DASHBOARD, SCROLL) && index > 0 &&
                    instructions[index - 1].isCanvasCall("save") &&
                    (index + 1..index + 2).any { instructions[it].isCanvasCall("translate") }
        }.index
        // v0 and v1 are set right after.
        addInstructions(
            pagesStart,
            """
                iget v0, p0, $DASHBOARD->$WIDTH:I
                iget v1, p0, $DASHBOARD->$HEIGHT:I
                invoke-static { v0, v1 }, $DASHBOARD_FIT->pageSize(II)V
                iget-object v0, p0, $DASHBOARD->$DISPLAYS:[$DISPLAY
                iget v1, p0, $DASHBOARD->$SCROLL:F
                invoke-static { p1, v0, v1 }, $DASHBOARD_FIT->fitPages(Landroid/graphics/Canvas;[Ljava/lang/Object;F)V
            """
        )

        // Reads the safe area once the surface is cleared, before the background.
        val clear = instructions.indexOfFirst { it.isCanvasCall("drawColor") }
        check(clear >= 0) { "Dashboard background changed" }
        // v0 is set right after.
        addInstructions(
            clear + 1,
            """
                iget-object v0, p0, $DASHBOARD->$SURFACE:$DASHBOARD_SURFACE
                invoke-static { p1, v0 }, $SAFE_AREA->enterDashboard(Landroid/graphics/Canvas;Landroid/view/View;)V
            """
        )
    }

    // The background is sized once, from the size the dashboard first lays out in, and not again as
    // the screen turns. It covers the whole screen in either orientation.
    mutableClassDefBy(DASHBOARD).methods.single { it.name == "ʿ" && it.parameterTypes.isEmpty() }.apply {
        val sizeReads = implementation!!.instructions.withIndex().filter { (_, instruction) ->
            instruction.isField(Opcode.IGET, DASHBOARD, PAGE_WIDTH) || instruction.isField(Opcode.IGET, DASHBOARD, PAGE_HEIGHT)
        }
        check(sizeReads.size >= 2) { "Dashboard background sizing changed" }
        sizeReads.reversed().forEach { (index, instruction) ->
            val register = (instruction as TwoRegisterInstruction).registerA
            val method = if (instruction.fieldReference()!!.name == PAGE_WIDTH) "backgroundWidth" else "backgroundHeight"
            addInstructions(
                index + 1,
                """
                    invoke-static { v$register }, $SAFE_AREA->$method(I)I
                    move-result v$register
                """
            )
        }
    }

    // The surface fills the window, so its touches are in window coordinates.
    mutableClassDefBy(DASHBOARD_SURFACE).methods.single {
        it.name == "onTouchEvent" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
    }.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p1 }, $SAFE_AREA->toDashboard(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
            move-result-object p1
        """
    )
}
