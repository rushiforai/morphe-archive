package app.sjshb57.patches.qqmusic.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities

private object MinibarPromotionBubbleFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/ui/minibar/MinibarBubbleManager;",
    name = "tryShowBubble",
    returnType = "V",
    parameters = listOf(
        "Lcom/tencent/qqmusic/core/song/SongInfo;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;"
    )
)

@Suppress("unused")
val hideMinibarPromotionBubblePatch = patch(
    name = "Hide Mini Player Promotion Bubbles",
    description = "Suppresses promotional and playback-related bubbles handled by the mini player bubble manager.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Promotions")

    execute {
        MinibarPromotionBubbleFingerprint.method.returnEarly()
    }
}
