// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.markdownlinks

import app.edbfi.extension.rifisfun.markdownlinks.bindings.MarkdownLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.method
import app.reseam.patch.patch

/**
 * rif's HTML-to-text method, which every body it shows as text reaches: comments, self posts, inbox and modmail
 * messages, sidebars and submission rules. Wiki pages and table popouts are shown in a WebView and never reach it.
 * R8 renamed the method and its second parameter, a class of rif's, so this matches on TagSoup's class name and the
 * error the method logs.
 */
private val parseHtml = method("parse Reddit body HTML") {
    flags(AccessFlags.STATIC)
    paramCount(2)
    param(0, Type.String)
    returns(Type.String)
    strings("org.ccil.cowan.tagsoup.Parser", "Error parsing HTML")
}

val fixMarkdownLinks = patch(RifPatchStrings.fixMarkdownLinks) {
    description(RifPatchStrings.fixMarkdownLinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // The HTML arrives unescaped; fix it before the parser sees it.
        parseHtml.before { param(0).assign(MarkdownLinks.fix(param(0))) }
    }
}
