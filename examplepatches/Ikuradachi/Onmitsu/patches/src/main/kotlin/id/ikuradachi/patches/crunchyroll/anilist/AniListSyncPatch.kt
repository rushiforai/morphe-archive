package id.ikuradachi.patches.crunchyroll.anilist

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL
import org.w3c.dom.Element

private const val EXTENSION_PACKAGE = "id.ikuradachi.onmitsu.extension.crunchyroll"
private const val SYNC_HELPER_CLASS = "Lid/ikuradachi/onmitsu/extension/crunchyroll/AniListSyncHelper;"
private const val LOGIN_ACTIVITY_CLASS =
    "Lid/ikuradachi/onmitsu/extension/crunchyroll/AniListLoginActivity;"
private const val SEASON_LINE_CLASS =
    "Lid/ikuradachi/onmitsu/extension/crunchyroll/AniListSeasonLine;"

private val aniListLoginManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            fun Element.child(tag: String, vararg attributes: Pair<String, String>): Element =
                document.createElement(tag).also { child ->
                    attributes.forEach { (name, value) -> child.setAttribute("android:$name", value) }
                    appendChild(child)
                }

            val application = document.getElementsByTagName("application").item(0) as Element
            // Must match the redirect URL registered for the AniList client.
            application.child(
                "activity",
                "name" to "$EXTENSION_PACKAGE.AniListLoginActivity",
                "exported" to "true",
                "excludeFromRecents" to "true",
                "theme" to "@android:style/Theme.NoDisplay",
            ).child("intent-filter").apply {
                child("action", "name" to "android.intent.action.VIEW")
                child("category", "name" to "android.intent.category.DEFAULT")
                child("category", "name" to "android.intent.category.BROWSABLE")
                child("data", "scheme" to "onmitsu-anilist", "host" to "auth")
            }
        }
    }
}

@Suppress("unused")
val aniListSyncPatch = bytecodePatch(
    name = "AniList sync",
    description = "Updates your AniList progress when you watch 80% of an episode " +
        "or mark an episode, season, or series as watched. " +
        "Connect your account in Account > Connected Apps. Sends series titles and progress to AniList, " +
        "and AniList IDs to ani.zip.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Player")
    dependsOn(aniListLoginManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        mapOf(
            SavePlayheadFingerprint to "onSavePlayhead",
            SavePlayheadBatchFingerprint to "onSavePlayheadBatch",
        ).forEach { (fingerprint, hook) ->
            fingerprint.matchAll(1..1).single().method.addInstructions(
                0,
                "invoke-static { p0, p1 }, $SYNC_HELPER_CLASS->$hook(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        ConnectedAppsOnViewCreatedFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "invoke-static { p1 }, $LOGIN_ACTIVITY_CLASS->addConnectedAppsRow(Landroid/view/View;)V",
        )

        GetEpisodesFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "invoke-static { p0 }, $SYNC_HELPER_CLASS->onGetEpisodes(Ljava/lang/Object;)V",
        )
        MarkAsWatchedFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $SYNC_HELPER_CLASS->onMarkAsWatched(Ljava/lang/Object;Ljava/lang/String;)V",
        )
        ShowPageSeasonSelectedFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $SEASON_LINE_CLASS->" +
                "onSeasonSelected(Landroid/app/Activity;Ljava/lang/Object;)V",
        )
    }
}
