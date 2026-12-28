package app.template.patches.joplin.highlight

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.joplin.bundle.enableFeature
import app.template.patches.joplin.bundle.joplinNewestBundleCompatibility
import app.template.patches.joplin.bundle.joplinBundlePatch

@Suppress("unused")
val joplinHighlightPatch = resourcePatch(
    name = "Joplin highlight colors",
    description = "Adds a highlight button with six colors to the editor toolbar.",
    default = true,
) {
    compatibleWith(joplinNewestBundleCompatibility)
    dependsOn(joplinBundlePatch)

    execute { enableFeature("highlight") }
}
