package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Skip launch video (EXPERIMENTAL, OPT-IN, default OFF).
//
// Tubi Android TV 10.48.5000. The launch intro, the swinging Tubi logo and
// its voice clip, is one video with its sound track:
// res/raw/splash_animation_video.mp4 (splash_short_animation_video.mp4 when
// the server turns on short splash videos). SplashFragment (yci) plays it in
// a VideoView; the TV build never takes the phone's ExoPlayer path.
//
// What opens the home screen is not the video. SplashFragment waits for two
// things: the animation flag, which r0() sets ("animation ended"), and the
// home-screen data load. Only when both are done does n0() run the update
// check and then LaunchHandler, which handles deep links. The video's
// completion listener, its error listener, and an 8-second timeout all end in
// r0().
//
// The video URI is resolved in a coroutine,
// SplashFragment$startMediaPlayerPlayback$3 (cdi in 10.48.5000), whose catch
// block is the app's own no-video path: when the video cannot be set up, it
// calls r0() and returns. The patch takes that path at the start of the
// coroutine, so the VideoView never gets a URI and nothing plays, while the
// home-screen load, the update check, and LaunchHandler run as before.
// ─────────────────────────────────────────────────────────────────────────────

// The coroutine body: the only method that logs this string.
internal object SplashVideoSetupFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("splash video setup failed: "),
)

@Suppress("unused")
val skipLaunchVideoPatch = bytecodePatch(
    name = "Skip launch video",
    description = "Opens the app without the animated Tubi logo and its sound.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = SplashVideoSetupFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // The catch block ends with fragment.r0(), the only no-argument
        // void call in the method, then returns Unit.
        val animationEndedIndex = instructions.indexOfLast {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.parameterTypes.isEmpty() && ref.returnType == "V" &&
                        !ref.definingClass.startsWith("Ljava/")
                }
        }
        if (animationEndedIndex == -1) throw PatchException("Skip launch video: animation-ended call not found")
        val animationEnded = (instructions[animationEndedIndex] as ReferenceInstruction).reference as MethodReference

        val unit = instructions.drop(animationEndedIndex)
            .firstOrNull { it.opcode == Opcode.SGET_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("Skip launch video: Unit return not found")

        // The coroutine's reference to the fragment.
        val fragment = instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .firstOrNull { it.type == animationEnded.definingClass }
            ?: throw PatchException("Skip launch video: fragment field not found")

        method.addInstructions(
            0,
            """
                iget-object v0, p0, $fragment
                invoke-virtual { v0 }, $animationEnded
                sget-object v0, $unit
                return-object v0
            """,
        )
    }
}
