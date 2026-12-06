package app.southstar21.patches.youtubemusic.layout.playercolor

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The player page controller's method that colors the full player: `(top, bottom, durationMs)`.
 * It animates the page's gradient to the two colors, tints an icon, sets the color that fades in
 * while swiping between songs, and, behind an experiment flag, the scrims. Its class's only
 * private (int, int, long) method; the flag and the tint call pin it down.
 */
internal object PlayerColorsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "J"),
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/ImageView;", name = "setImageTintList"),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackground"),
        literal(45762151L),
    ),
)

/**
 * Colors the Up next sheet (the queue, pulled up over the player) with the song's color: a
 * small color animator's step, the one call to PlayerBottomSheet.setBackgroundColor.
 */
internal object QueueSheetColorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/apps/youtube/music/watchpage/ui/PlayerBottomSheet;",
            name = "setBackgroundColor",
        ),
    ),
)
