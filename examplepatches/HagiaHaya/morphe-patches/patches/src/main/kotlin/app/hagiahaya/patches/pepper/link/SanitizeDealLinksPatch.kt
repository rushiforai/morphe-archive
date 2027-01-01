package app.hagiahaya.patches.pepper.link

import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/SanitizeDealLinksPatch;"

@Suppress("unused")
val sanitizeDealLinksPatch = patch(
    name = "Sanitize deal links",
    description = "Opens the store page of a deal and the links of its description and comments " +
        "directly, instead of through redirects that track the click and add affiliate links.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "openDispatchedLink")
        addPatchedFeature("sanitizeDealLinks")

        // "Get deal" opens https://www.pepper.pl/visit/thread/1372472 with the user id,
        // device id and analytics parameters added. It redirects to Pepper's affiliate redirect,
        // which then adds affiliate parameters. The API does not include the link to the store,
        // so the extension looks it up in the first redirect, and opens it instead.
        mapOf(
            OpenLinkInCustomTabFingerprint to "InCustomTab",
            OpenLinkInBrowserFingerprint to "InBrowser",
        ).forEach { (fingerprint, target) ->
            val opener = fingerprint.method
            val openerReference = "${opener.definingClass}->${opener.name}(" +
                "${opener.parameterTypes.joinToString("")})${opener.returnType}"
            val register = opener.findFreeRegister(0)
            val returnHandled = if (opener.returnType == "V") "return-void" else "return v$register"

            opener.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->openLink$target(Landroid/content/Context;Ljava/lang/String;)Z
                    move-result v$register
                    if-eqz v$register, :open
                    $returnHandled
                    :open
                    nop
                """
            )

            // Let the extension open the link it looked up with the same method.
            Fingerprint(
                definingClass = EXTENSION_CLASS,
                name = "open$target",
            ).method.addInstructions(
                0,
                "invoke-static { p0, p1 }, $openerReference"
            )
        }

        // The links of the description and the comments are visit links too, such as
        // https://www.pepper.pl/visit/threaddesc/1417674/2155962 and /visit/comment/<id>/<link id>.
        // The app opens them with a screen that looks them up with the API, and opens the link the
        // API returns, the visit link with the user id and the device id added, in a browser.
        // Let the extension open them instead, right after the screen calls its superclass.
        DispatchLinkOnCreateFingerprint.let {
            val index = it.instructionMatches.first().index + 1
            val register = it.method.findFreeRegister(index)

            it.method.addInstructions(
                index,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->openDispatchedLink(Landroid/app/Activity;)Z
                    move-result v$register
                    if-eqz v$register, :dispatch
                    return-void
                    :dispatch
                    nop
                """
            )
        }
    }
}
