/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.lemonde.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.lemonde.shared.Constants.COMPATIBILITY_LEMONDE
import app.smtgpm.patches.lemonde.shared.WEBVIEW_TEMPLATE
import app.smtgpm.patches.lemonde.shared.jsonParameter

private const val ARCHIVE_LINK = "Lapp/smtgpm/extension/lemonde/ArchiveLink;"

/**
 * Article pages are built in the app from HTML templates of the configuration
 * (WebviewTemplate, JSON keys "content" and "hash"). The patch passes the "content" of every
 * template through ArchiveLink.addToTemplate when it is parsed, which adds a script to the article
 * templates. On an article with a paywall, the script adds a "Lire sur archive.is" button under
 * "Voir plus", which opens https://archive.is/<date of the tap, YYYYMMDD>/<article URL>.
 */
@Suppress("unused")
val archiveLinkPatch = bytecodePatch(
    name = "Add link to read full article under paywalls",
    description = "Adds a button under the paywall of articles for subscribers that opens " +
        "the article on archive.is.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LEMONDE)

    extendWith("extensions/extension.mpe")

    execute {
        val content = jsonParameter(WEBVIEW_TEMPLATE, "content")
        if (content.type != "Ljava/lang/String;") {
            throw PatchException("$WEBVIEW_TEMPLATE: \"content\" is a ${content.type}, not a String")
        }
        content.constructor.addInstructions(
            0,
            """
                invoke-static { ${content.register} }, $ARCHIVE_LINK->addToTemplate(Ljava/lang/String;)Ljava/lang/String;
                move-result-object ${content.register}
            """,
        )
    }
}
