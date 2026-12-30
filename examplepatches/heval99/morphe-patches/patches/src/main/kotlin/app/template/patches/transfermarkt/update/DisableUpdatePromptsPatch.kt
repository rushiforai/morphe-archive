package app.template.patches.transfermarkt.update

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TRANSFERMARKT
import app.template.patches.transfermarkt.shared.mainBundle

private const val PATCH = "Disable update prompts"

/** versionAlert(): `this.versions.showInfo&&(console.log("showInfo"),this.presentAlert(1,x))`. */
internal val OPTIONAL_UPDATE = Regex("""this\.versions\.showInfo&&\(console\.log\("showInfo"\),this\.presentAlert\(1,[\w$]+\)\)""")

// 2026-12-23, 4.4.2: ten seconds after the start the app compares its version with a remote range. Below the
// maximum it may show a dismissible alert (type 1), below the minimum a blocking one (type 2). Only the
// first is left out: the second means the server no longer supports the version.
@Suppress("unused")
val disableUpdatePromptsPatch = rawResourcePatch(
    name = PATCH,
    description = "Disables the optional update prompt.",
) {
    compatibleWith(COMPATIBILITY_TRANSFERMARKT)

    execute {
        val bundle = mainBundle(PATCH)
        val js = bundle.readText()
        val alert = OPTIONAL_UPDATE.findAll(js).toList().singleOrNull()
            ?: throw PatchException("$PATCH: expected one optional update alert in ${bundle.name}")
        bundle.writeText(js.replaceRange(alert.range, "!1"))
    }
}
