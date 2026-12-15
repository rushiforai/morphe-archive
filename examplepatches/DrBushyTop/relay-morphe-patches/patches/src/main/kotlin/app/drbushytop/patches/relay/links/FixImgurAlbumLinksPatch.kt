package app.drbushytop.patches.relay.links

import app.drbushytop.patches.relay.Relay
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch

private const val IMGUR_LINKS_CLASS = "Lapp/drbushytop/extension/relay/ImgurLinks;"

/**
 * `MediaUrlFetcher#o(String)`: loads an Imgur album's images with `ImgurV3Api` (`/3/album/{id}/images`).
 * Relay passes it the path segment after `/a/` or `/gallery/` as the ID.
 */
internal object ImgurAlbumImagesFingerprint : Fingerprint(
    definingClass = "Lreddit/news/previews/MediaUrlFetcher;",
    returnType = "Lrx/Observable;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Lreddit/news/oauth/imgur/v3/ImgurV3Api;"),
    ),
)

@Suppress("unused")
val fixImgurAlbumLinksPatch = bytecodePatch(
    name = "Fix Imgur album links",
    description = "Opens Imgur album and gallery links that have the post's title in them " +
        "(imgur.com/gallery/some-title-AbC12) in Relay's media viewer. Relay took the title as part of " +
        "the album's ID, so Imgur didn't find the album and the viewer stayed empty.",
    default = true,
) {
    compatibleWith(*Relay.compatibility)
    extendWith(Relay.EXTENSION)

    execute {
        ImgurAlbumImagesFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $IMGUR_LINKS_CLASS->albumId(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )
    }
}
