package io.github.jordanwoodson.patches.shared.apps

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.compose.AppCode
import io.github.jordanwoodson.patches.shared.freeRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "google_sign_in"

/** MicroG RE, the build of microG that Morphe's own patches use. It installs beside Google Play services. */
private const val MICROG = "app.revanced.android.gms"

/** Smali descriptor of the extension class. */
internal const val GOOGLE_SIGN_IN = "Lio/github/jordanwoodson/extension/shared/GoogleSignIn;"

/**
 * What microG needs from the manifest: the names [app] is registered with at Google, which it reads for the app
 * that asks, and package visibility, without which Android hides microG from the app. The entries do nothing
 * without microG.
 */
internal fun googleSignInManifest(app: LurkApp): ResourcePatch = resourcePatch {
    compatibleWith(app.compatibility)

    execute {
        val certificate = app.certificateSha1
            ?: throw PatchException("${app.name}: the original certificate's SHA-1 is missing")
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.childElements("application").single()
            mapOf("SPOOFED_PACKAGE_NAME" to app.packageName, "SPOOFED_PACKAGE_SIGNATURE" to certificate)
                .forEach { (name, value) ->
                    application.appendChild(document.createElement("meta-data").apply {
                        setAttribute("android:name", "$MICROG.$name")
                        setAttribute("android:value", value)
                    })
                }
            manifest.appendChild(document.createElement("queries").apply {
                appendChild(document.createElement("package").apply { setAttribute("android:name", MICROG) })
            })
        }
    }
}

/**
 * The body of an app's "Google sign-in" patch: the switch, the manifest entries ([manifest], from
 * [googleSignInManifest]) and the hook in Play services' library that both apps share. [screens] hooks what
 * the app itself does to sign in.
 */
internal fun BytecodePatchBuilder.googleSignIn(
    app: LurkApp,
    settingsPatch: BytecodePatch,
    manifest: ResourcePatch,
    screens: BytecodePatchContext.() -> Unit,
) {
    compatibleWith(app.compatibility)
    dependsOn(settingsPatch, manifest)

    execute {
        redirectServices(app)
        screens()
        app.settings.add(
            SwitchSetting(
                KEY,
                "Google sign-in",
                "Sign in with Google through MicroG RE when it is installed. Google Play services turns down " +
                    "patched apps.",
                Section.INTERFACE,
            ),
        )
    }
}

/**
 * Play services' library asks this method for the intent of every service it connects to. It reads the service's
 * action, and for one with an action asks Play services where the service is. The hook sits at the check for an
 * action, where the action is in a register, and answers for the sign-in services itself.
 */
private fun BytecodePatchContext.redirectServices(app: LurkApp) {
    val code = AppCode(app.compatibility)
    val method = PlayServicesIntentFingerprint.matchIn(app, "Play services intent").method
    val check = method.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.IF_NEZ || it.opcode == Opcode.IF_EQZ
    }
    if (check < 0) throw code.error("Play services intent has no check for an action")
    method.requireNoBranchTo(code, check, "the check for a service action")
    val action = method.getInstruction<OneRegisterInstruction>(check).registerA
    val intent = method.freeRegister(code, check, listOf(action), "the sign-in service")
    method.addInstructionsWithLabels(
        check,
        """
            ${invokeStatic("$GOOGLE_SIGN_IN->service(Ljava/lang/String;)Landroid/content/Intent;", action)}
            move-result-object v$intent
            if-eqz v$intent, :lurk_stock
            return-object v$intent
        """,
        ExternalLabel("lurk_stock", method.getInstruction(check)),
    )
}
