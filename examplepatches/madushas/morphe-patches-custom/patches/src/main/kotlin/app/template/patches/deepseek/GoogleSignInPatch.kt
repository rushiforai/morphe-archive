package app.template.patches.deepseek

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.gms.gmsCorePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Enables native MicroG compatibility and DeepSeek's Credential Manager adapter. */
@Suppress("unused")
val deepseekGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore sign-in compatibility, original-certificate metadata, " +
        "package visibility and account permissions for DeepSeek after re-signing. " +
        "Uses the installed MicroG account UI for Credential Manager sign-in. " +
        "Google and DeepSeek server-side account checks still apply.",
    default = true,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        deepSeekCredentialManagerGet.method.instrumentDeepSeekNativeSignIn()
        deepSeekPlayServicesCredentialGet.method.instrumentDeepSeekNativeSignIn()
        document("AndroidManifest.xml").use(::applyDeepSeekSignInManifest)
    }
}

internal fun MutableMethod.instrumentDeepSeekNativeSignIn() {
    addInstructions(
        0,
        """
        invoke-static/range {p1 .. p5}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->startNativeSignIn(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        return-void
        """.trimIndent(),
    )
}

/**
 * The stock Google sign-in button gates itself behind an hCaptcha when
 * `enable_google_sign_in_captcha` is set; the real sign-in coroutine (`d17`) only
 * starts in the no-captcha branch. Disabling the branch makes the button go
 * straight to DeepSeek's native Google flow instead of the web captcha.
 */
internal fun MutableMethod.instrumentDeepSeekCaptchaGate() {
    val instructions = implementation?.instructions?.toList()
        ?: throw PatchException("DeepSeek captcha gate method has no instructions")
    for (index in 0 until instructions.size - 1) {
        if (instructions[index].opcode != Opcode.IF_EQZ) continue
        val next = instructions[index + 1]
        if (next !is ReferenceInstruction) continue
        val reference = next.reference
        if (reference !is FieldReference) continue
        if (reference.definingClass != "Lf17;" || reference.name != "h") continue
        val afterNext = instructions.getOrNull(index + 2)
        if (afterNext !is ReferenceInstruction) continue
        val afterReference = afterNext.reference
        if (afterReference !is com.android.tools.smali.dexlib2.iface.reference.TypeReference) continue
        if (afterReference.type != "Lwb0;") continue
        addInstructions(index, "const/4 v0, 0x0")
        return
    }
    throw PatchException("DeepSeek Google sign-in captcha gate not found")
}

internal fun MutableMethod.instrumentDeepSeekLoginButton() {
    addInstructions(
        0,
        """
        invoke-static {p0}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->traceButtonCallback(Ljava/lang/Object;)V
        iget-object v0, p0, Lt55;->b:Ljava/lang/Object;
        instance-of v1, v0, Lxz6;
        if-eqz v1, :goto_0
        check-cast v0, Lxz6;
        iget-object v0, v0, Lxz6;->a:Lm07;
        sget-object v1, Lm07;->a:Lm07;
        if-ne v0, v1, :goto_0
        invoke-static {}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->startNativeSignInFromButton()V
        sget-object v0, Lpsb;->a:Lpsb;
        return-object v0
        :goto_0
        """.trimIndent(),
    )
}

internal fun applyDeepSeekSignInManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0)
    val className = "app.template.extension.phaseai.deepseek.DeepSeekGoogleSignInActivity"
    val existing = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) as Element }
        .firstOrNull { it.getAttribute("android:name") == className }
    if (existing != null) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", className)
    activity.setAttribute("android:exported", "false")
    activity.setAttribute("android:excludeFromRecents", "true")
    activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
    application.appendChild(activity)
}
