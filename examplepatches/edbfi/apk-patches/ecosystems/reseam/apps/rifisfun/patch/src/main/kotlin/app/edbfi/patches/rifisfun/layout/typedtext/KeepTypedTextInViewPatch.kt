// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.layout.typedtext

import app.edbfi.behaviour.rifisfun.typedtext.TypedText
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.rootNode
import app.reseam.patch.patch

val keepTypedTextInView = patch(RifPatchStrings.typedtext) {
    description(RifPatchStrings.typedtextDescription)
    compatibleWith(rifIsFun)
    execute { TypedText.LAYOUTS.forEach { name -> resources.editXml("layout", name) { TypedText.edit(name, rootNode()) } } }
}
