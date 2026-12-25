// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.links.markdownlinks

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.pass

@Suppress("unused")
val fixMarkdownLinksPatch =
    catalogPatch(Catalog.MARKDOWNLINKS) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // The HTML arrives unescaped; fix it before the parser sees it. See MarkdownLinks.
            RifMembers.PARSE_HTML.mutable().pass(0, "p0", facade("MarkdownLinks").method("fix"))
        }
    }
