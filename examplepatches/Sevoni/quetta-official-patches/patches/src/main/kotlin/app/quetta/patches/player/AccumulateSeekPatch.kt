package app.quetta.patches.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private val logger = Logger.getLogger("QuettaPatches")

private const val EXTENSION_CLASS = "Lapp/quetta/extension/SeekGesturePatch;"
private const val FAST_SEEK_VIEW_CLASS = "Lnet/quetta/browser/videoplay/view/gesture/FastSeekWrapperView;"

// Fullscreen web-video player double-tap handler (cka.onDoubleTap).
// Its left/right branches call FastSeekWrapperView.a() (back) / .b() (forward) to show the stock
// static "10" icon. The relative seek itself (videoInterface.fastSeekByTime +/-10) is kept as is.
private val FullscreenDoubleTapFingerprint = Fingerprint(
    definingClass = "Lcka;",
    name = "onDoubleTap",
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "Z",
    filters = listOf(string("videoInterface.fastSeekByTime")),
)

// Native ExoPlayer player double-tap handler (wee.onDoubleTap).
// Its left/right branches call kgq.h() / kgq.g() (seek -10 s / +10 s) and the same static icon.
private val NativeDoubleTapFingerprint = Fingerprint(
    definingClass = "Lwee;",
    name = "onDoubleTap",
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "Z",
)

/**
 * Replaces `invoke-virtual {vView}, FastSeekWrapperView;->a()V` / `->b()V`
 * with `SeekGesturePatch.onDoubleTap(view, -1 / +1)` that keeps a running total (10 s, 20 s, 30 s...)
 * and draws its own counter. The original register holding the view (p0) is passed straight through.
 */
private fun hookFastSeekIndicator(method: MutableMethod, label: String) {
    val targets = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapIndexedNotNull null
        val reference = instruction.getReference<MethodReference>() ?: return@mapIndexedNotNull null
        if (reference.definingClass == FAST_SEEK_VIEW_CLASS &&
            reference.name in setOf("a", "b") &&
            reference.parameterTypes.isEmpty() &&
            reference.returnType == "V"
        ) {
            index to if (reference.name == "a") -1 else 1
        } else {
            null
        }
    }
    check(targets.size == 2 && targets[0].second == -1 && targets[1].second == 1) {
        "Unexpected $label: expected FastSeekWrapperView.a() and .b() calls, found $targets."
    }

    // p0 holds the view at both call sites (FastSeekWrapperView in the fullscreen player, yfq in the native one).
    val viewRegister = method.p0Register

    // Patch from the end so earlier instruction indices stay valid.
    targets.sortedByDescending { it.first }.forEach { (index, direction) ->
        val freeRegister = method.findFreeRegister(index, viewRegister)
        method.replaceInstruction(
            index,
            "invoke-static {v$viewRegister, v$freeRegister}, $EXTENSION_CLASS->onDoubleTap(Landroid/view/View;I)V",
        )
        method.addInstructions(
            index,
            "const/4 v$freeRegister, ${if (direction < 0) "-0x1" else "0x1"}",
        )
        logger.info("Hooked double-tap seek indicator ($label) at index $index, direction $direction.")
    }
}

@Suppress("unused")
val accumulateSeekPatch = patch(
    name = "Accumulate double-tap seek",
    description = "Repeated double-taps on the left/right side of the built-in video players accumulate like YouTube " +
        "(10 s, 20 s, 30 s... shown in a translucent counter on the tapped side instead of the static '10' icon) " +
        "and reset to 10 s after a 1 second pause or when the direction changes."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    extendWith("extensions/extension.mpe")

    execute {
        hookFastSeekIndicator(FullscreenDoubleTapFingerprint.method, "cka.onDoubleTap")
        hookFastSeekIndicator(NativeDoubleTapFingerprint.method, "wee.onDoubleTap")
    }
}
