package app.template.patches.transfermarkt.misc.rating

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TRANSFERMARKT
import app.template.patches.transfermarkt.ads.INDEX_HTML
import app.template.patches.transfermarkt.ads.MAIN_BUNDLE_REGEX
import app.template.patches.transfermarkt.ads.WWW_DIR

// The "Do you like the app?" card the home news feed shows at position 3 (<app-apprating>, in a
// lazy chunk). Its only way to the AppRate plugin's store dialog is the card's own rate button.
internal const val RATING_STYLE = "<style>app-apprating{display:none!important}</style>"

// AppRatingService.checkAppRatingStatus() in main.<hash>.js: reads the "appRatingStatus" counter,
// counts it up per home visit and sets appRatingVisible = true (the card's only ngIf) at the
// fourth. It returns nothing and nobody waits on it.
internal val RATING_CHECK_DEFINITION = Regex("""(?<![\w$.])checkAppRatingStatus\(\)\{""")

// The service's tracking category, a content check that the right bundle is being edited.
internal const val RATING_TRACKING_CATEGORY = "\"Dialog (App-Bewertung)\""

/**
 * Hides the in-feed app rating card, editing the web app in the APK's assets (raw: the resource
 * table is not decoded, rule 12), next to Disable ads' own asset step.
 *
 * 1. index.html: the card element is hidden by a style before </head> (backstop).
 * 2. main.<hash>.js: checkAppRatingStatus returns at once, so appRatingVisible keeps its initial
 *    false, the card never renders and the counter is not touched. The AppRate plugin is never
 *    called (no preferences set, no prompt opened), so no dialog or callback is left pending.
 */
@Suppress("unused")
val disableRatingPromptsPatch = rawResourcePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_TRANSFERMARKT)

    execute {
        val index = get(INDEX_HTML)
        if (!index.exists()) {
            throw PatchException("$INDEX_HTML not found. The web app lives in the base split: patch a merged APK.")
        }
        val html = index.readText()

        // 1. The card element is hidden.
        if (Regex("</head>").findAll(html).count() != 1) {
            throw PatchException("Disable rating prompts: expected exactly one </head> in $INDEX_HTML")
        }
        index.writeText(html.replace("</head>", "$RATING_STYLE</head>"))

        // 2. The visibility check returns at once. The bundle is found by its script tag, as Disable ads does.
        val bundleName = MAIN_BUNDLE_REGEX.findAll(html).map { it.groupValues[1] }.toList().singleOrNull()
            ?: throw PatchException("Disable rating prompts: expected one main.<hash>.js script in $INDEX_HTML")
        val bundle = get("$WWW_DIR/$bundleName")
        if (!bundle.exists()) throw PatchException("Disable rating prompts: $WWW_DIR/$bundleName not found")
        val js = bundle.readText()
        if (Regex(Regex.escape(RATING_TRACKING_CATEGORY)).findAll(js).count() != 1) {
            throw PatchException("Disable rating prompts: expected the app rating service once in $bundleName")
        }
        val definition = RATING_CHECK_DEFINITION.findAll(js).toList().singleOrNull() ?: throw PatchException(
            "Disable rating prompts: expected one checkAppRatingStatus(){ definition in $bundleName",
        )
        val bodyStart = definition.range.last + 1
        bundle.writeText(js.substring(0, bodyStart) + "return;" + js.substring(bodyStart))
    }
}
