package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Names are obfuscated and belong to X 12.53.0-prod.01.
private const val CHROME_CLASS = "Lcom/x/ui/immersive/chrome/b;"
private const val SLIDER_CALL = "Lcom/google/android/gms/internal/mlkit_vision_text_common/te;->c("
private const val DRAG_LAMBDA = "Lcom/x/compose/decompose/z1;-><init>("
private const val STATE_GET = "Landroidx/compose/runtime/o3;->getValue("
private const val MUTABLE_STATE = "Landroidx/compose/runtime/p1;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val SEEK = "xsSeek"

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

@Suppress("unused")
val smoothSeekBarPatch = patch(
    name = "Smooth video seek bar",
    description = "Experimental: the seek bar of the video viewer glides like on iOS instead of jumping, both while playing and when you tap or skip. Dragging still follows your finger.",
    default = false
) {
    category("Video & audio")
    compatibleWith(COMPATIBILITY_X)

    execute {
        val chrome = mutableClassDefBy(CHROME_CLASS)
        val scrubber = chrome.methods.single { method ->
            method.name == "o" &&
                method.parameterTypes.getOrNull(2)?.toString() == "Lkotlinx/coroutines/flow/e3;"
        }
        val code = scrubber.implementation!!.instructions.toList()

        // The slider call: its first argument is the progress.
        val slider = code.indexOfFirst { it.ref().startsWith(SLIDER_CALL) }
        require(slider >= 0) { "Smooth video seek bar: slider not found" }
        val argument = (code[slider] as RegisterRangeInstruction).startRegister
        val progress = (code.subList(0, slider).last {
            it is TwoRegisterInstruction && it.opcode.toString().uppercase().startsWith("MOVE") && it.registerA == argument
        } as TwoRegisterInstruction).registerB

        // The drag callback holds the "is dragging" state.
        val drag = code.indexOfFirst { it.ref().startsWith(DRAG_LAMBDA) }
        require(drag >= 0) { "Smooth video seek bar: drag callback not found" }
        val temp = (code[drag] as FiveRegisterInstruction).registerC
        val dragging = (code[drag] as FiveRegisterInstruction).registerE
        val composer = (code[drag + 1] as FiveRegisterInstruction).registerC
        val insertAt = (drag until slider).first { code[it].ref().startsWith(STATE_GET) }

        require(maxOf(temp, dragging, composer) < 16) { "Smooth video seek bar: unexpected registers" }

        scrubber.addInstructions(
            insertAt,
            """
                move/from16 v$temp, v$progress
                invoke-static { v$temp, v$dragging, v$composer }, $CHROME_CLASS->$SEEK(F$MUTABLE_STATE$COMPOSER)F
                move-result v$temp
                move/from16 v$progress, v$temp
            """
        )

        val seek = ImmutableMethod(
            CHROME_CLASS,
            SEEK,
            listOf("F", MUTABLE_STATE, COMPOSER).map { ImmutableMethodParameter(it, null, null) },
            "F",
            0x9, // public static
            null,
            null,
            ImmutableMethodImplementation(16, emptyList(), emptyList(), emptyList())
        ).toMutable()

        // Dragging: snap(). Otherwise: a 300 ms tween to the new position.
        seek.addInstructions(
            0,
            """
                invoke-interface { p1 }, $STATE_GET)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Ljava/lang/Boolean;
                invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                if-eqz v0, :glide
                invoke-static {}, Landroidx/compose/animation/core/g;->r()Landroidx/compose/animation/core/r1;
                move-result-object v1
                goto :animate

                :glide
                const/16 v7, 0x12c
                const/4 v8, 0x0
                sget-object v9, Landroidx/compose/animation/core/f0;->b:Landroidx/compose/animation/core/x;
                const/4 v10, 0x2
                invoke-static { v7, v8, v9, v10 }, Landroidx/compose/animation/core/g;->t(IILandroidx/compose/animation/core/d0;I)Landroidx/compose/animation/core/r2;
                move-result-object v1

                :animate
                move v0, p0
                const-string v2, "xsSeek"
                const/4 v3, 0x0
                move-object v4, p2
                const/4 v5, 0x0
                const/16 v6, 0x14
                invoke-static/range { v0 .. v6 }, Landroidx/compose/animation/core/j;->b(FLandroidx/compose/animation/core/o;Ljava/lang/String;Lkotlin/jvm/functions/Function1;${COMPOSER}II)Landroidx/compose/animation/core/h;
                move-result-object v0
                invoke-virtual { v0 }, Landroidx/compose/animation/core/h;->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Ljava/lang/Float;
                invoke-virtual { v0 }, Ljava/lang/Float;->floatValue()F
                move-result v0
                return v0
            """
        )
        chrome.methods.add(seek)
    }
}
