package app.ra1nify.f4t.twitter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.ra1nify.f4t.shared.TWITTER

private const val SHRINK_MANIFEST = "AndroidManifest.xml"
private const val SHORTCUTS_XML = "res/xml/shortcuts.xml"
private const val STOCK_COMPOSER_ACTIVITY = "com.twitter.composer.ComposerActivity"
private const val SHRINK_HARPY_ACTIVITY = "app.ra1nify.f4t.extension.twitter.HarpyActivity"
private const val GROK_ASSISTANT_ACTIVITY =
    "ai.x.grok.voice.assistant.system.AssistantTrampolineActivity"
private val GROK_QUERY_PACKAGES = listOf("ai.x.grok.bot", "ai.x.grok")

/** Removes stock entry points replaced by Harpy: composer share target and Grok entries. */
@Suppress("unused")
val shrinkStockUiPatch = patch(
    name = "Shrink Stock UI",
    description = "Removes stock entry points that Harpy already replaces: deletes the stock " +
        "composer share target, re-points external shares at the Harpy composer, and removes " +
        "Grok entry points (launcher shortcut, package queries, voice-assistant trampoline) " +
        "so Grok users install the standalone Grok app. Stock surfaces Harpy does not " +
        "replace (MainActivity landing with Spaces, account security, stock login fallback, " +
        "share-to-DM and premium/payment flows) are kept.",
    default = false,
) {
    compatibleWith(TWITTER)

    dependsOn(harpyPatch)

    execute {
        shrinkStockManifest()
        removeGrokShortcut()
    }
}

private fun shrinkStockManifest() {
    resourceXml(SHRINK_MANIFEST).use { manifest ->
        val root = manifest.root
        if (root.tag != "manifest") {
            throw PatchException(
                "$SHRINK_MANIFEST has root element \"${root.tag}\", expected \"manifest\""
            )
        }
        val application = manifest.elements("application").firstOrNull()
            ?: throw PatchException("$SHRINK_MANIFEST declares no <application> element")

        // The stock composer share target is an <activity-alias> pointing at
        // Stock composer alias in the host manifest.
        val composers = application.elements("activity").filter {
            it.attribute("android:name") == STOCK_COMPOSER_ACTIVITY
        }.toList() + application.elements("activity-alias").filter {
            it.attribute("android:name") == STOCK_COMPOSER_ACTIVITY
        }.toList()
        if (composers.size != 1) {
            throw PatchException(
                "found ${composers.size} $STOCK_COMPOSER_ACTIVITY declaration(s) in " +
                    "$SHRINK_MANIFEST, expected exactly 1"
            )
        }
        composers.single().remove()
        println("[twitter] manifest: removed stock composer activity $STOCK_COMPOSER_ACTIVITY")

        // Remove Grok package-visibility queries.
        val queries = manifest.elements("queries").toList()
        if (queries.size != 1) {
            throw PatchException(
                "found ${queries.size} <queries> declaration(s) in $SHRINK_MANIFEST, expected exactly 1"
            )
        }
        val queriesContainer = queries.single()
        for (pkg in GROK_QUERY_PACKAGES) {
            val matches = queriesContainer.elements("package").filter {
                it.attribute("android:name") == pkg
            }.toList()
            if (matches.size != 1) {
                throw PatchException(
                    "found ${matches.size} <queries> package $pkg in $SHRINK_MANIFEST, expected exactly 1"
                )
            }
            matches.single().remove()
            println("[twitter] manifest: removed Grok <queries> package $pkg")
        }
        val grokIntents = queriesContainer.elements("intent").filter { intent ->
            intent.elements("data").any { it.attribute("android:host") == "grok.com" }
        }.toList()
        if (grokIntents.size != 1) {
            throw PatchException(
                "found ${grokIntents.size} grok.com <queries> intent(s) in $SHRINK_MANIFEST, expected exactly 1"
            )
        }
        grokIntents.single().remove()
        println("[twitter] manifest: removed grok.com <queries> intent")

        // Grok voice-assistant trampoline (already disabled in the host manifest).
        val assistantActivities = application.elements("activity").filter {
            it.attribute("android:name") == GROK_ASSISTANT_ACTIVITY
        }.toList() + application.elements("activity-alias").filter {
            it.attribute("android:name") == GROK_ASSISTANT_ACTIVITY
        }.toList()
        if (assistantActivities.size != 1) {
            throw PatchException(
                "found ${assistantActivities.size} $GROK_ASSISTANT_ACTIVITY declaration(s) in " +
                    "$SHRINK_MANIFEST, expected exactly 1"
            )
        }
        assistantActivities.single().remove()
        println("[twitter] manifest: removed Grok assistant activity $GROK_ASSISTANT_ACTIVITY")

        val harpyActivities = application.elements("activity").filter {
            it.attribute("android:name") == SHRINK_HARPY_ACTIVITY
        }.toList()
        if (harpyActivities.size != 1) {
            throw PatchException(
                "found ${harpyActivities.size} $SHRINK_HARPY_ACTIVITY declaration(s) in " +
                    "$SHRINK_MANIFEST, expected exactly 1 (apply the Harpy patch first)"
            )
        }
        val harpyActivity = harpyActivities.single()
        val alreadyHasSend = harpyActivity.elements("intent-filter").any { filter ->
            filter.elements("action").any { action ->
                action.attribute("android:name") == "android.intent.action.SEND" ||
                    action.attribute("android:name") == "android.intent.action.SEND_MULTIPLE"
            }
        }
        if (alreadyHasSend) {
            throw PatchException(
                "$SHRINK_HARPY_ACTIVITY already declares a SEND intent-filter"
            )
        }
        harpyActivity.setAttribute("android:exported", "true")
        harpyActivity.appendChild("intent-filter") {
            appendChild("action") { setAttribute("android:name", "android.intent.action.SEND") }
            appendChild("action") {
                setAttribute("android:name", "android.intent.action.SEND_MULTIPLE")
            }
            appendChild("category") {
                setAttribute("android:name", "android.intent.category.DEFAULT")
            }
            appendChild("data") { setAttribute("android:mimeType", "text/plain") }
            appendChild("data") { setAttribute("android:mimeType", "image/*") }
            appendChild("data") { setAttribute("android:mimeType", "video/*") }
        }
        println("[twitter] manifest: HarpyActivity exported with SEND/SEND_MULTIPLE share filter")
    }
}

/** Removes the Grok launcher shortcut (long-press entry point into stock Grok). */
private fun removeGrokShortcut() {
    resourceXml(SHORTCUTS_XML).use { doc ->
        if (doc.root.tag != "shortcuts") {
            throw PatchException(
                "$SHORTCUTS_XML has root element \"${doc.root.tag}\", expected \"shortcuts\""
            )
        }
        val grok = doc.elements("shortcut").filter {
            it.attribute("android:shortcutId") == "grok"
        }.toList()
        if (grok.size != 1) {
            throw PatchException(
                "found ${grok.size} grok shortcut(s) in $SHORTCUTS_XML, expected exactly 1"
            )
        }
        grok.single().remove()
        println("[twitter] shortcuts: removed grok shortcut")
    }
}
