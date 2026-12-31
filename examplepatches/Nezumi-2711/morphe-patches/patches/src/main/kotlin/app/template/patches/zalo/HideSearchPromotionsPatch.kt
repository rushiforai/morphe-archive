package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

// Hide search promotions (issue 130).

/** Adds the Game Center shortcut once and tells whether it did. Its "already added" flag is left as it is. */
private object GameCenterShortcutFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string("SEARCH_GLOBAL_ENABLE_AUTO_ADD_GAME_CENTER_QUICK_ACCESS_")),
)

/** Adds the Zalo Video shortcut once. */
private object ZaloVideoShortcutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string("SEARCH_GLOBAL_ENABLE_AUTO_ADD_ZALO_VIDEO_QUICK_ACCESS_")),
)

/** Requests the Official Account ads of the search screen when the server switch is on. */
private object SearchOaAdsFingerprint : Fingerprint(
    filters = listOf(string("features@globalsearch@globalsearch_v3@explore@oa_ads")),
)

/** Builds the data of the search screen before a keyword is typed: (session, keyword, recent, trending, config, skip). */
private object SearchTrendingFingerprint : Fingerprint(
    returnType = "Lorg/json/JSONObject;",
    parameters = listOf("J", "Ljava/lang/String;", "Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/String;", "Z"),
    filters = listOf(string("recent"), string("trending")),
)

@Suppress("unused")
val hideSearchPromotionsPatch = patch(
    name = "Hide search promotions",
    description = "Hides Official Account ads and trends on the search screen and stops Zalo from adding Game Center " +
        "and Zalo Video shortcuts, with a switch in Nezumi's Settings. Existing shortcuts stay.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_SEARCH_PROMOTIONS)

        listOf(GameCenterShortcutFingerprint, ZaloVideoShortcutFingerprint, SearchOaAdsFingerprint, SearchTrendingFingerprint)
            .forEach { check(it.matchAll(1..1).size == 1) }
        val gameCenter = GameCenterShortcutFingerprint.method
        val zaloVideo = ZaloVideoShortcutFingerprint.method
        val oaAds = SearchOaAdsFingerprint.method
        val trending = SearchTrendingFingerprint.method

        val hidden = "invoke-static {}, $SEARCH_PROMOTIONS->isHidden()Z"
        gameCenter.returnEarlyIf(hidden, "const/4 v0, 0x0\n        return v0")
        zaloVideo.returnEarlyIf(hidden, "return-void")
        oaAds.filterResultAfter(SearchOaAdsFingerprint.instructionMatches.first().index, "$SEARCH_PROMOTIONS->oaAds(I)I")
        trending.addInstructions(0, """
            invoke-static/range {p4 .. p4}, $SEARCH_PROMOTIONS->trending(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p4
        """.trimIndent())

        registerHooks(PatchId.HIDE_SEARCH_PROMOTIONS, gameCenter, zaloVideo, oaAds, trending)
        attachNezumiSettings("attachHideSearchPromotions")
    }
}
