package app.quetta.patches.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

private val logger = Logger.getLogger("QuettaPatches")

// Fullscreen HTML5-video player overlay (Chromium):
//   cka.onScroll() stores the recognized gesture type into FullscreenGestureLayout.e0:
//     1 = left vertical  -> window brightness
//     2 = right vertical -> media volume
//     3 = horizontal     -> seek by dragging
//     0 = none
// The vertical branches store 1 and 2 via iput-byte. Rewriting those two stores so they write 0
// (the same register that already stores the "no gesture" value) leaves vertical swipes inert
// while horizontal seeking keeps working.
private val FullscreenPlayerScrollFingerprint = Fingerprint(
    definingClass = "Lcka;",
    name = "onScroll",
    parameters = listOf("Landroid/view/MotionEvent;", "Landroid/view/MotionEvent;", "F", "F"),
    returnType = "Z",
)

// QuettaVideoPlayActivity / LocalVideoPlayActivity (ExoPlayer based) gesture detector:
//   wee.onScroll() sets xee.H to vee.BRIGHTNESS (left vertical), vee.VOLUME (right vertical),
//   vee.PROGRESS (horizontal) or keeps vee.NONE. Replacing the BRIGHTNESS and VOLUME enum stores
//   with vee.NONE disables brightness / volume swipes.
private val NativePlayerScrollFingerprint = Fingerprint(
    definingClass = "Lwee;",
    name = "onScroll",
    parameters = listOf("Landroid/view/MotionEvent;", "Landroid/view/MotionEvent;", "F", "F"),
    returnType = "Z",
)

private const val FULLSCREEN_LAYOUT_CLASS = "Lcom/safebrowser/cloak/media/widget/FullscreenGestureLayout;"

@Suppress("unused")
val disablePlayerVerticalSlidersPatch = patch(
    name = "Disable player brightness/volume swipes",
    description = "Vertical swipes on the left/right side of both built-in video players no longer change " +
        "screen brightness or media volume. Horizontal swipe seeking and double-tap seeking are kept."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    execute {
        // 1. Fullscreen web-video player: make vertical gestures store "no gesture" (0) instead of 1 / 2.
        FullscreenPlayerScrollFingerprint.let {
            val method = it.method
            val instructions = method.implementation!!.instructions.toList()

            // Last const/4 value written to each register (this method keeps 0, 1, 2, 3 in fixed registers).
            val constants = HashMap<Int, Int>()
            // (instruction index, value register, object register) for every iput-byte into e0.
            val gestureStores = mutableListOf<Triple<Int, Int, Int>>()

            instructions.forEachIndexed { index, instruction ->
                when (instruction.opcode) {
                    Opcode.CONST_4 -> {
                        val register = (instruction as OneRegisterInstruction).registerA
                        constants[register] = (instruction as NarrowLiteralInstruction).narrowLiteral
                    }
                    Opcode.IPUT_BYTE -> {
                        val field = instruction.getReference<FieldReference>() ?: return@forEachIndexed
                        if (field.definingClass == FULLSCREEN_LAYOUT_CLASS &&
                            field.name == "e0" &&
                            field.type == "B"
                        ) {
                            val registers = instruction as TwoRegisterInstruction
                            gestureStores += Triple(index, registers.registerA, registers.registerB)
                        }
                    }
                    else -> Unit
                }
            }

            check(gestureStores.size == 4) {
                "Unexpected cka.onScroll layout: expected 4 writes to FullscreenGestureLayout.e0, " +
                    "found ${gestureStores.size}."
            }
            val zeroRegister = gestureStores
                .mapNotNull { (_, valueRegister, _) -> valueRegister.takeIf { constants[it] == 0 } }
                .singleOrNull()
                ?: error("Could not find the register that stores the 'no gesture' (0) value.")
            val disabledStores = gestureStores.filter { (_, valueRegister, _) ->
                constants[valueRegister] == 1 || constants[valueRegister] == 2
            }
            check(disabledStores.size == 2) {
                "Unexpected cka.onScroll layout: expected 2 vertical gesture stores, found ${disabledStores.size}."
            }
            disabledStores.forEach { (index, _, objectRegister) ->
                method.replaceInstruction(
                    index,
                    "iput-byte v$zeroRegister, v$objectRegister, " +
                        "$FULLSCREEN_LAYOUT_CLASS->e0:B",
                )
            }
            logger.info("Disabled brightness/volume stores in fullscreen video player (cka.onScroll).")
        }

        // 2. Native ExoPlayer activities: BRIGHTNESS / VOLUME -> NONE.
        NativePlayerScrollFingerprint.let {
            val method = it.method
            val instructions = method.implementation!!.instructions.toList()
            val targets = mutableListOf<Pair<Int, Int>>()
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.SGET_OBJECT) return@forEachIndexed
                val field = instruction.getReference<FieldReference>() ?: return@forEachIndexed
                if (field.definingClass == "Lvee;" && (field.name == "BRIGHTNESS" || field.name == "VOLUME")) {
                    targets += index to (instruction as OneRegisterInstruction).registerA
                }
            }
            check(targets.size == 2) {
                "Unexpected wee.onScroll layout: expected 2 brightness/volume enum reads, found ${targets.size}."
            }
            targets.forEach { (index, register) ->
                method.replaceInstruction(index, "sget-object v$register, Lvee;->NONE:Lvee;")
            }
            logger.info("Disabled brightness/volume gestures in the ExoPlayer-based player (wee.onScroll).")
        }
    }
}
