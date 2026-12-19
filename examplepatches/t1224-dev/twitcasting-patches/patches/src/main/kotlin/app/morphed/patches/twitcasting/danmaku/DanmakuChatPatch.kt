package app.morphed.patches.twitcasting.danmaku

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphed.patches.twitcasting.shared.Constants.COMPATIBILITY_TWITCASTING

private const val EXTENSION_CLASS = "Lapp/morphed/extension/twitcasting/danmaku/Danmaku;"

/**
 * Comments flowing over the video, niconico style, live and in recordings.
 *
 * Live: every comment the app receives over its pubsub WebSocket is handed to the
 * extension as it is constructed (id in p1/p2, text in p3, the system-comment flag in
 * p11), and the live viewing screen's root view is handed over so the extension can put
 * its overlay into the video container. No extra connection or login is involved, so
 * comments match what the app itself shows, including on password- and member-only
 * streams.
 *
 * Recordings: the movie being opened (p1) tells the extension when the broadcast
 * started, the comments the app loads (id in p1/p2, text in p5, posting time in p6/p7,
 * system flag in p15) are collected, and the recording screen gets the same overlay,
 * flowing each comment when playback reaches it.
 *
 * A chip in the video's top corner switches danmaku on and off.
 */
@Suppress("unused")
val danmakuChatPatch = bytecodePatch(
    name = "Danmaku chat",
    description = "Shows comments flowing across the video, like niconico, in live " +
        "streams and recordings. The comments are the ones the app itself receives, " +
        "so it works on password- and member-only streams too. " +
        "Tap the chip in the video's top corner to switch it on and off.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCASTING)

    extendWith("extensions/twitcasting.mpe")

    execute {
        CommentMessageFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p2, p3, p11}, $EXTENSION_CLASS->onComment(JLjava/lang/String;Ljava/lang/Boolean;)V
            """
        )
        LiveFragmentFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION_CLASS->attach(Landroid/view/View;)V
            """
        )
        CommentResponseFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p16}, $EXTENSION_CLASS->onArchiveComment(JLjava/lang/String;Ljava/lang/String;Ljava/lang/String;JLjava/lang/String;Ljava/lang/Object;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Object;)V
            """
        )
        ArchiveMovieFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION_CLASS->onArchiveMovie(Ljava/lang/Object;)V
            """
        )
        ArchiveWatchActivityFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION_CLASS->attachArchive(Landroid/app/Activity;)V
            """
        )
    }
}

/**
 * Renames the app on the launcher, so a copy installed next to the original TwitCasting
 * (Morphe's universal "Clone app" patch, which changes the package name) can be told
 * from it. The name inside the app is TwitCasting's own and stays.
 */
@Suppress("unused")
val danmakuBrandingPatch = resourcePatch(
    name = "ツイキャス-Next app name",
    description = "Names the app \"ツイキャス-Next\" on the launcher, so it can be told from " +
        "the original TwitCasting when both are installed (with Morphe's Clone app patch).",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCASTING)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val applications = manifest.getElementsByTagName("application")
            for (i in 0 until applications.length) {
                applications.item(i).attributes
                    .getNamedItem("android:label")?.nodeValue = "ツイキャス-Next"
            }
            // A launcher alias can carry its own label, which wins over the application's.
            val aliases = manifest.getElementsByTagName("activity-alias")
            for (i in 0 until aliases.length) {
                val label = aliases.item(i).attributes.getNamedItem("android:label")
                if (label != null) label.nodeValue = "ツイキャス-Next"
            }
        }
    }
}
