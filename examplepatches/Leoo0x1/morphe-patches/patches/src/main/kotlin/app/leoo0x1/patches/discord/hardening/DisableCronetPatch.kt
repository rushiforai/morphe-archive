package app.leoo0x1.patches.discord.hardening

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.leoo0x1.patches.discord.shared.stubReturnValue
import app.morphe.patcher.patch.patch

/**
 * Media playback fetches attachments, voice messages and videos through the Cronet
 * engine that is provided by Google Play services, instead of Discord's own OkHttp
 * stack. Google's networking layer then sees every CDN URL and its timing.
 *
 * `CronetDataSourceProvider.getFactory` is the only place the engine is created. It
 * returns null, which both callers already handle by falling back to ExoPlayer's default
 * HTTP data source.
 */
@Suppress("unused")
val disableCronetPatch = patch(
    name = "Disable Cronet media networking",
    description = "Makes media playback use ExoPlayer's own HTTP stack instead of the Cronet " +
        "engine from Google Play services, so Google no longer sees CDN URLs and timings.",
    default = false
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        mutableMethod(
            "Lcom/discord/media_player/CronetDataSourceProvider;",
            "getFactory",
            "Landroid/content/Context;"
        ).stubReturnValue()
    }
}
