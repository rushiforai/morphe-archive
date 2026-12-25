// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.layout.typedtext

import app.edbfi.behaviour.rifisfun.typedtext.TypedText
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.editXml

@Suppress("unused")
val keepTypedTextInViewPatch =
    catalogPatch(Catalog.TYPEDTEXT) {
        compatibleWith(RIF_IS_FUN)

        execute { for (name in TypedText.LAYOUTS) editXml("res/layout/$name.xml") { TypedText.edit(name, it) } }
    }
