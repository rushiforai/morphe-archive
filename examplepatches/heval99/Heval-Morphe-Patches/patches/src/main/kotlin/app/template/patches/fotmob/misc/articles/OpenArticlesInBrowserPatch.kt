package app.template.patches.fotmob.misc.articles

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val EXTERNAL_ARTICLES = "Lapp/template/extension/fotmob/ExternalArticles;"

internal val OPEN_ARTICLES_IN_BROWSER = HevalFeature(
    id = "fotmob.open_articles_in_browser",
    name = "Open articles in browser",
    description = "Opens news articles from other sites in your browser instead of inside the app.",
    category = FotMobControlsCategory.BEHAVIOUR,
    default = false,
)

// A Patch settings feature (2026-11-29, 242), opt-in (off in Manager and in Patch settings). The
// helper that opens the in-app article viewer (HtmlWrapperActivity) calls Context.startActivity once;
// that call becomes ExternalArticles.start(context, intent): while the switch is on and the intent's
// "url" is an external http(s) link it goes to the browser (ACTION_VIEW), otherwise (and with no browser)
// the original intent starts as before. Not covered: the TopNewsDetailsActivity web intent builder
// (yi9.k), whose callers include push notification back stacks, and the SimpleHtmlWrapperActivity
// launcher (ko4.B: promo cards, some buttons and links followed inside an article page). "Hide cookie banners" still applies to
// the viewer when this switch is off.
@Suppress("unused")
val openArticlesInBrowserPatch = fotMobControls.featurePatch(
    OPEN_ARTICLES_IN_BROWSER,
    default = false,
) {
    // Loud failure when extensions/fotmob.mpe lacks the class.
    classDefBy(EXTERNAL_ARTICLES)

    val launcher = HtmlWrapperLauncherFingerprint.method
    if (launcher.implementation == null) {
        throw PatchException("FotMob article launcher has no implementation")
    }
    val instructions = launcher.instructions.toList()
    if (instructions.none {
            it.opcode == Opcode.CONST_CLASS &&
                ((it as ReferenceInstruction).reference as? TypeReference)?.type == HTML_WRAPPER_ACTIVITY_TYPE
        }
    ) {
        throw PatchException("FotMob article launcher does not build an HtmlWrapperActivity intent")
    }
    val starts = instructions.withIndex().filter { (_, instruction) ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/content/Context;" &&
            ref.name == "startActivity" && ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;")
    }
    if (starts.size != 1) {
        throw PatchException("FotMob article launcher calls Context.startActivity ${starts.size} times, expected once")
    }
    val (index, call) = starts.single()
    val registers = call as FiveRegisterInstruction
    // The original call already addressed both registers with 4-bit operands, so the static call can too.
    launcher.replaceInstruction(
        index,
        "invoke-static { v${registers.registerC}, v${registers.registerD} }, " +
            "$EXTERNAL_ARTICLES->start(Landroid/content/Context;Landroid/content/Intent;)V",
    )
    if (launcher.getInstruction(index).opcode != Opcode.INVOKE_STATIC) {
        throw PatchException("FotMob article launcher: the startActivity replacement was not applied")
    }
}
