// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.layout.typedtext

import app.edbfi.behaviour.rifisfun.typedtext.TypedText
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.xml.rootNode
import app.reseam.patch.XmlDocument
import app.reseam.patch.patch

val keepTypedTextInView = patch(RifPatchStrings.keepTypedTextInView) {
    description(RifPatchStrings.keepTypedTextInViewDescription)
    compatibleWith(rifIsFun)
    execute {
        // rif's APK shortens resource paths, so each layout is found through the resource table.
        val paths = TypedText.LAYOUTS.associateWith { name ->
            resources.paths("layout", name).distinct().singleOrNull() ?: error("Expected one compiled layout for $name")
        }
        // Each layout opened is closed, even if opening a later one fails.
        val documents = mutableMapOf<String, XmlDocument>()
        try {
            paths.mapValuesTo(documents) { (_, path) -> files.xml(path) }
            TypedText.edit(documents.mapValues { it.value.rootNode() }).run()
        } finally {
            documents.values.forEach { it.close() }
        }
    }
}
