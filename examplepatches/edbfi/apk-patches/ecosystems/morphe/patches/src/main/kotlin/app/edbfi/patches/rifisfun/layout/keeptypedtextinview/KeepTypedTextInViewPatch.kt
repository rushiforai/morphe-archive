// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.layout.keeptypedtextinview

import app.edbfi.behaviour.rifisfun.typedtext.TypedText
import app.edbfi.behaviour.xml.dom.DomNode
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.withDocuments
import app.morphe.patcher.patch.patch

@Suppress("unused")
val keepTypedTextInViewPatch =
    patch(
        name = "Keep typed text in view",
        description = "Keeps the line being typed in view when writing a long reply.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)

        execute {
            withDocuments(TypedText.LAYOUTS.map { "res/layout/$it.xml" }) { layouts ->
                TypedText.edit(TypedText.LAYOUTS.zip(layouts.map { DomNode(it.documentElement) }).toMap()).run()
            }
        }
    }
