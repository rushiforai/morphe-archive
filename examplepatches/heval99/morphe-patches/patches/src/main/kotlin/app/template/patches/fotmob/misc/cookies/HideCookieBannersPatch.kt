package app.template.patches.fotmob.misc.cookies

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val COOKIE_BANNER_HIDER = "Lapp/template/extension/fotmob/CookieBannerHider;"

internal val HIDE_COOKIE_BANNERS = HevalFeature(
    id = "fotmob.hide_cookie_banners",
    name = "Hide cookie banners",
    description = "Hides cookie banners on news articles opened in the app.",
    category = FotMobControlsCategory.POPUPS,
)

private fun Instruction.isSetWebViewClient(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return ref.definingClass == "Landroid/webkit/WebView;" && ref.name == "setWebViewClient" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/webkit/WebViewClient;")
}

/**
 * Hide cookie banners (issue #197; opt-in, and a Patch settings switch that is on once patched).
 * Publisher articles open in HtmlWrapperActivity's WebView. Right after onCreate sets FotMob's
 * WebViewClient, the WebView goes to CookieBannerHider.install (extensions/fotmob), which wraps that
 * client while the switch is on: every callback still reaches FotMob's client, and the page gets a
 * script that hides the banners of the common consent platforms and lets the page scroll again.
 * Cosmetic only: no consent answer is given and no consent host is blocked, because blocking them
 * makes consent-gated embeds and videos fail; such embeds may still stay empty.
 */
@Suppress("unused")
val hideCookieBannersPatch = fotMobControls.featurePatch(
    HIDE_COOKIE_BANNERS,
    default = false,
) {
    // Loud failure when extensions/fotmob.mpe (merged by the Patch settings host) lacks the class.
    classDefBy(COOKIE_BANNER_HIDER)

    // Both article screens (HtmlWrapperActivity, and since 2026-11-29 SimpleHtmlWrapperActivity). Every
    // site is validated before the first edit, so a failure leaves neither half-patched.
    val sites = listOf(HtmlWrapperOnCreateFingerprint, SimpleHtmlWrapperOnCreateFingerprint).map { fingerprint ->
        val onCreate = fingerprint.method
        val calls = onCreate.instructions.withIndex().filter { (_, instruction) -> instruction.isSetWebViewClient() }
        if (calls.size != 1) {
            throw PatchException("${onCreate.definingClass}.onCreate calls WebView.setWebViewClient ${calls.size} times, expected once")
        }
        val (index, call) = calls.single()
        // The receiver: the WebView FotMob just gave its client (non-null on this path; the null path
        // jumps to the next instruction's label, which stays on the stock instruction, past the call).
        val webView = when (call) {
            is FiveRegisterInstruction -> call.registerC
            is RegisterRangeInstruction -> call.startRegister
            else -> throw PatchException("${onCreate.definingClass}.onCreate: unexpected setWebViewClient format ${call.opcode}")
        }
        Triple(onCreate, index, webView)
    }
    sites.forEach { (onCreate, index, webView) ->
        onCreate.addInstructionsChecked(
            index + 1,
            "invoke-static/range {v$webView .. v$webView}, $COOKIE_BANNER_HIDER->install(Landroid/webkit/WebView;)V",
        )
    }
}
