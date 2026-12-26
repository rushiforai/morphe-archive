package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Hide video quality survey (EXPERIMENTAL, OPT-IN, default OFF).
//
// Tubi Android TV 10.48.5000. During live channels, the TV web app's live
// player (ott-live-player chunk) shows a "How is your video quality?" toast
// with "Yes, It's Good" and "No, Improve It" buttons. It closes itself after
// 15 seconds. The player shows it 30 seconds after the first frame, at most
// once a week, on devices that are in a random sample (10% by default).
//
// The sample result lives in the page's localStorage as
// tubi_quality_toast_sampling_result. The extension saves "false" there, with
// no expiry, so the device stays out of the sample and the toast is never
// armed. The script needs the page, so the patch gives every TubiWebView the
// helper in its constructor, as Mask live ad breaks does.
// ─────────────────────────────────────────────────────────────────────────────

private const val QUALITY_SURVEY = "Lsemicoloncolonel/mobilestream/extension/tubi/TubiQualitySurvey;"

// The web view that hosts Tubi's TV web app. Its class keeps its real name.
private const val TUBI_WEB_VIEW = "Lcom/tubitv/tv/fragments/TubiWebView;"

@Suppress("unused")
val hideVideoQualitySurveyPatch = bytecodePatch(
    name = "Hide video quality survey",
    description = "Stops the \"How is your video quality?\" question during live channels.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        // Right after the super call to WebView's constructor: later in the
        // constructor R8 reuses p0 for a caught exception.
        val constructors = mutableClassDefBy(TUBI_WEB_VIEW).methods.filter { it.name == "<init>" }
        if (constructors.isEmpty()) throw PatchException("Hide video quality survey: TubiWebView constructor not found")
        constructors.forEach { constructor ->
            val superIndex = constructor.implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Landroid/webkit/WebView;" && ref.name == "<init>"
                    }
            }
            if (superIndex == -1) throw PatchException("Hide video quality survey: WebView super call not found")
            constructor.addInstructions(
                superIndex + 1,
                "invoke-static/range { p0 .. p0 }, $QUALITY_SURVEY->attach(Landroid/webkit/WebView;)V",
            )
        }
    }
}
