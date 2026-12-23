package io.github.jordanwoodson.patches.twitch.vod

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.player.VodPlayerOverlayFingerprint
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.twitch.player.hookPlayerViewAttach
import io.github.jordanwoodson.patches.twitch.player.hookSettingsGear
import io.github.jordanwoodson.patches.twitch.player.playerPresenterClass
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val VOD_MODEL = "Ltv/twitch/android/models/videos/VodModel;"
private const val VOD = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchVod;"

/** Lurk's Chapters icon: Twitch's own list glyph copied under a new name, tinted white at runtime. */
private val chaptersIconPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_TWITCH)
    execute {
        val source = get("res/drawable/list.xml")
        if (!source.exists()) throw PatchException("Twitch: no list icon")
        get("res/drawable/lurk_chapters.xml").writeBytes(source.readBytes())
    }
}

@Suppress("unused")
val vodChaptersPatch = bytecodePatch(
    name = "VOD chapters",
    description = "Adds a Chapters button to jump between games and categories in a recorded stream.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, chaptersIconPatch)
    execute {
        val presenter = VodPresenterFingerprint.twitchMatch("VOD player presenter").originalClassDef

        // The VOD presenter implements Twitch's VOD seek interface; seekTo(int ms) is its only (int)->void.
        val vodInterface = presenter.interfaces.singleOrNull()
            ?: throw PatchException("Twitch: the VOD presenter's interfaces changed")
        val seek = classDefBy(vodInterface).methods.singleOrNull {
            it.parameterTypes.map { type -> type.toString() } == listOf("I") && it.returnType == "V"
        } ?: throw PatchException("Twitch: the VOD seek method changed")

        // Record the presenter and VOD each time a video is loaded.
        val load = mutableClassDefBy(presenter.type).methods.singleOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(VOD_MODEL, "I", "Ljava/lang/String;")
        } ?: throw PatchException("Twitch: the VOD load method changed")
        load.requireNotBranchTarget(0, "the VOD load method")
        load.addInstructions(0, invokeStatic("$VOD->vodLoaded(Ljava/lang/Object;Ljava/lang/Object;)V",
            load.parameterRegister(0), load.parameterRegister(1)))

        // Every native player presenter (live, VOD, clip) attaching its player view, so a tapped overlay
        // resolves to the presenter under it rather than to a preloaded neighbour. The VOD presenter is
        // one of these (it extends the base presenter that declares this method).
        val base = playerPresenterClass()
        if (!generateSequence(presenter.superclass) { type -> classDefByOrNull(type)?.superclass }
                .any { it == base.type }) {
            throw PatchException("Twitch: the VOD presenter no longer extends the player presenter")
        }
        hookPlayerViewAttach()

        // Seek exactly as Twitch does, through the presenter's own interface method.
        bridge(VOD, "seekVod", """
            check-cast p0, $vodInterface
            invoke-interface { p0, p1 }, $vodInterface->${seek.name}(I)V
            return-void
        """)

        // Add a Chapters button to the VOD/clip overlay, next to its settings gear.
        hookSettingsGear(VodPlayerOverlayFingerprint, "VOD", "$VOD->bindChapters")

        twitchSettings.add(SwitchSetting("vod_chapters", "VOD chapters",
            "Jump between games and categories in a recorded stream. Fetches chapters from Twitch for each loaded " +
                "video or preview without using your account.",
            Section.PLAYBACK, default = true))
    }
}
