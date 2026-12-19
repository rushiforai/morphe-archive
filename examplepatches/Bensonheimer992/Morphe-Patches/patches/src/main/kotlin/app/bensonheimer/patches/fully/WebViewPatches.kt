package app.bensonheimer.patches.fully

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

private const val SETTINGS = "Landroid/webkit/WebSettings;"
private const val COOKIES = "Landroid/webkit/CookieManager;"

// Fully 62 keeps both preference defaults live throughout WebView setup. Reuse
// those constants as arguments without changing registers shared by other calls.
private fun setWebViewFlag(setter: String, enabled: Boolean, owner: String = SETTINGS) {
    val cookies = owner == COOKIES
    val setup = Fingerprint(
        definingClass = "Lx25;",
        name = "a",
        returnType = "V",
        parameters = emptyList(),
        filters = listOf(
            string("touchInteraction"),
            literal(1, location = MatchAfterImmediately()),
            string("enablePostIntercept"),
            literal(0, location = MatchAfterImmediately()),
            methodCall(
                definingClass = owner,
                name = setter,
                parameters = if (cookies) listOf("Landroid/webkit/WebView;", "Z") else listOf("Z"),
                returnType = "V",
                opcodes = listOf(Opcode.INVOKE_VIRTUAL)
            )
        )
    ).match()
    val flag = setup.instructionMatches[if (enabled) 1 else 3]
        .getInstruction<OneRegisterInstruction>().registerA
    val site = setup.instructionMatches.last()
    val call = site.getInstruction<Instruction35c>()
    setup.method.replaceInstruction(
        site.index,
        BuilderInstruction35c(
            call.opcode, call.registerCount, call.registerC,
            if (cookies) call.registerD else flag,
            if (cookies) flag else 0,
            0, 0, call.reference
        )
    )
}

@Suppress("unused")
val blockThirdPartyCookiesPatch = patch(
    name = "Block third-party cookies",
    description = "Reject third-party cookies in kiosk WebViews. Embedded sign-in flows may require them.",
    default = false
) {
    compatibleWith(fully)
    execute { setWebViewFlag("setAcceptThirdPartyCookies", false, COOKIES) }
}

@Suppress("unused")
val requireMediaGesturePatch = patch(
    name = "Require tap for media",
    description = "Require a user gesture before WebView media playback. Leave disabled for autoplay signage.",
    default = false
) {
    compatibleWith(fully)
    execute { setWebViewFlag("setMediaPlaybackRequiresUserGesture", true) }
}

@Suppress("unused")
val restrictFileOriginsPatch = patch(
    name = "Restrict local file pages",
    description = "Prevent file URL scripts from reading other files or arbitrary origins. May break offline dashboards.",
    default = false
) {
    compatibleWith(fully)
    execute {
        setWebViewFlag("setAllowUniversalAccessFromFileURLs", false)
        setWebViewFlag("setAllowFileAccessFromFileURLs", false)
    }
}
