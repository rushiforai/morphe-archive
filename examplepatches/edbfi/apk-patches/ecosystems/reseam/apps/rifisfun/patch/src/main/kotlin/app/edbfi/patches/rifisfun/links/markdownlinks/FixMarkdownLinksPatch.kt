// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.markdownlinks

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.MarkdownLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.before
import app.reseam.patch.patch

val fixMarkdownLinks = patch(RifPatchStrings.markdownlinks) {
    description(RifPatchStrings.markdownlinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // The HTML arrives unescaped; fix it before the parser sees it.
        RifMembers.PARSE_HTML.target().before { param(0).assign(MarkdownLinks.fix(param(0))) }
    }
}
