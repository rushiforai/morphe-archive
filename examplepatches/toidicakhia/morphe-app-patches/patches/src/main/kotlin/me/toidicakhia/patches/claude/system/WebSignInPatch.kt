/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.system

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val WEB_LOGIN_ACTIVITY_CLASS =
    "me.toidicakhia.extension.claude.ClaudeWebLoginActivity"
private const val WEB_LOGIN_ENTRY =
    "Lme/toidicakhia/extension/claude/ClaudeWebLoginActivity;"
private const val SIGN_IN_BUTTON_LABEL_RES = 0x7f1317d3
private const val SIGN_IN_LABEL_RES = 0x7f1302f8

/**
 * Google sign-in start (`S4(Context, String)` in 1.261231.19). The method
 * logs "Ignored a Google sign-in start because Google sign-in is off…" and
 * "Google button tap ignored: a sign-in is already under way"; those literals
 * locate it without pinning the obfuscated class name.
 */
private object GoogleSignInStartFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf(
        "Ignored a Google sign-in start because Google sign-in is off. " +
            "Expected now and then right after it is turned off; frequent " +
            "reports mean a screen still offers it.",
    ),
)

/**
 * Email sign-in submit (`S7(int, Context, String, boolean)` in
 * 1.261231.19). It trims the entered email, checks it contains "@" and sends
 * the magic link request; that shape plus the "@" literal locates it.
 */
private object EmailSignInSubmitFingerprint : Fingerprint(
    parameters = listOf("I", "Landroid/content/Context;", "Ljava/lang/String;", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("@"),
)

/**
 * Google button and "OR" divider of the Welcome screen (`K(m9, z, z6,
 * onGoogle, modifier, composer, changed, default)` in 1.261231.19). It
 * renders the Google button content and the OR divider right above the email
 * form; removing it leaves the login screen's hero and footer intact.
 */
private object GoogleSignInRowFingerprint : Fingerprint(
    definingClass = "Li05/fd;",
    name = "K",
    parameters = listOf("Li05/m9;", "Z", "Z", "Lq30/b;", "Lj6/w;", "Lh9/n;", "I", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Li05/fd;" && reference.name == "J"
                } == true
        } == true
    },
)

/**
 * Native sign-in form slot (`N(m9, mode, modifier, composer, changed)` in
 * 1.261231.19). It dispatches to the Google/email/Sign-in-another-way screen
 * (`bg.G`) or the Welcome-back email entry (`f64.d.V`). Replacing it with the
 * single Sign in button drops every native sign-in control at once.
 */
private object SignInFormFingerprint : Fingerprint(
    definingClass = "Li05/bg;",
    name = "N",
    parameters = listOf("Li05/m9;", "Li05/lt;", "Lj6/w;", "Lh9/n;", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val references = method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? MethodReference
        }
        references.any { it.definingClass == "Li05/bg;" && it.name == "G" } &&
            references.any { it.definingClass == "Lf64/d;" && it.name == "V" }
    },
)

/**
 * Content of the pill button used by the login screen's Google button
 * (`i05.f0.invoke` in 1.261231.19). It draws the Google logo painter and the
 * "Continue with Google" label; the patch removes the logo and switches the
 * label to the app's "Sign in" string so the same pill renders a plain Sign in
 * button on the login screen.
 */
private object SignInButtonContentFingerprint : Fingerprint(
    definingClass = "Li05/f0;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        instructions.any { instruction ->
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == SIGN_IN_BUTTON_LABEL_RES
        } && instructions.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Ld4/t;" && reference.name == "F"
                } == true
        }
    },
)

private fun addWebLoginActivity(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Claude Web sign-in: AndroidManifest.xml has no application element")
    for (index in 0 until application.childNodes.length) {
        val child = application.childNodes.item(index) as? Element ?: continue
        if (child.tagName == "activity" &&
            (child.getAttribute("android:name") == WEB_LOGIN_ACTIVITY_CLASS ||
                child.getAttributeNS(ANDROID_NS, "name") == WEB_LOGIN_ACTIVITY_CLASS)
        ) {
            return
        }
    }
    val activity = document.createElement("activity").apply {
        setAttribute("android:name", WEB_LOGIN_ACTIVITY_CLASS)
        setAttribute("android:exported", "false")
        setAttribute("android:launchMode", "singleTop")
        setAttribute("android:configChanges", "orientation|screenSize|screenLayout|keyboardHidden")
        setAttribute("android:windowSoftInputMode", "adjustResize")
        setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
    }
    application.appendChild(activity)
}

private fun openWebSignInSmali(contextParam: String): String =
    """
        invoke-static {$contextParam}, $WEB_LOGIN_ENTRY->start(Landroid/content/Context;)V
        return-void
    """.trimIndent()

/**
 * Replaces the native sign-in form with one Sign in pill. The click callback
 * is the app's own Google-sign-in lambda (`i05.bk` case 1), whose `m9.S4` is
 * patched above to open the web sign-in screen; the pill itself is the app's
 * `fd.G` button with its label switched to "Sign in".
 */
private fun signInButtonSmali(): String =
    """
        invoke-static {p3}, Li05/bq;->V(Lh9/n;)Landroid/content/Context;
        move-result-object v0
        new-instance v1, Li05/bk;
        const/4 v2, 0x1
        invoke-direct {v1, p0, v0, v2}, Li05/bk;-><init>(Li05/m9;Landroid/content/Context;B)V
        const/4 v2, 0x0
        move-object v3, p3
        const/4 v4, 0x0
        move-object v5, v1
        const/4 v6, 0x1
        const/4 v7, 0x0
        invoke-static/range {v2 .. v7}, Li05/fd;->G(ILh9/n;Lj6/w;Lq30/b;ZZ)V
        return-void
    """.trimIndent()

private fun patchSignInButtonContent(method: MutableMethod) {
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Claude Web sign-in: Sign in button content has no instructions")
    val snapshot = instructions.toList()
    val labelIndex = snapshot.indexOfFirst { instruction ->
        (instruction as? NarrowLiteralInstruction)?.narrowLiteral == SIGN_IN_BUTTON_LABEL_RES
    }
    val logoIndex = snapshot.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Ld4/t;" && reference.name == "F"
            } == true
    }
    if (labelIndex < 0 || logoIndex < 0) {
        throw PatchException(
            "Claude Web sign-in: Sign in button content was missing the logo or label to patch",
        )
    }
    val register = (snapshot[labelIndex] as OneRegisterInstruction).registerA
    method.replaceInstruction(
        labelIndex,
        "const v$register, 0x${SIGN_IN_LABEL_RES.toString(16)}",
    )
    method.replaceInstruction(logoIndex, "nop")
}

/**
 * Routes Claude's sign-in buttons to the claude.ai website inside an in-app
 * WebView instead of the native login endpoints.
 *
 * Claude's `/auth/verify_google_mobile` and `/auth/verify_magic_link`
 * endpoints require Play Integrity app recognition tied to Anthropic's
 * signing certificate, which a re-signed build cannot obtain
 * (`missing_client_attestation`). The website login has no such gate, and the
 * app's API calls use the same `sessionKey` cookie the website sets. Once the
 * web page signs in, the extension writes that cookie and the account id into
 * the app's preference files and restarts Claude into the signed-in state.
 */
@Suppress("unused")
val claudeWebSignInPatch = patch(
    name = "Web sign-in",
    description = "Signs in through the claude.ai website in an in-app WebView: the " +
        "login screen's Google, email and SSO controls are removed and replaced with a " +
        "single Sign in button that opens the web login, whose page header is hidden. " +
        "The resulting session cookie is saved as the app's account session. Works on " +
        "re-signed builds where the native sign-in endpoints reject Play Integrity.",
    default = true,
) {
    compatibleWith(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::addWebLoginActivity)

        // RX(Context, String): p0 = login manager, p1 = Context.
        GoogleSignInStartFingerprint.match().method.addInstructions(0, openWebSignInSmali("p1"))
        // S1(int, Context, String, boolean): p0 = login manager, p2 = Context.
        EmailSignInSubmitFingerprint.match().method.addInstructions(0, openWebSignInSmali("p2"))

        // Drop the Google button + OR divider and replace every native sign-in
        // form (email, SSO, Welcome back) with one Sign in pill.
        GoogleSignInRowFingerprint.match().method.addInstructions(0, "return-void")
        SignInFormFingerprint.match().method.addInstructions(0, signInButtonSmali())
        patchSignInButtonContent(SignInButtonContentFingerprint.match().method)
    }
}
