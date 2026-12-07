// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/DarkAmoledPlayerPatch.kt
// Derived from pablobaro/pablobaro-morphe-patches DarkPlayer.kt (GPL-3.0), upgraded to 100% live runtime palette switching.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.PLAYER_THEME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import java.util.logging.Logger

private object SpPlayerBgSetColorFp : Fingerprint(
    definingClass = "Lcom/spotify/nowplaying/uiusecases/overlay/OverlayHidingGradientBackgroundView;",
    name = "setColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
)

private object SpMiniPlayerTintFp : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(type = "Landroidx/constraintlayout/motion/widget/MotionLayout;", opcode = Opcode.IGET_OBJECT),
        methodCall(smali = "Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;"),
        methodCall(smali = "Landroid/graphics/drawable/Drawable;->setTint(I)V"),
    ),
)

@Suppress("unused")
val darkAmoledPlayerPatch = bytecodePatch(
    name = "Dark & AMOLED Now Playing player",
    description = "Replaces dynamic cover-art gradients on the full-screen and mini player with clean AMOLED black or your selected dark palette (live toggleable in Spotify X0R).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DARK_AMOLED_PLAYER)
        val log = Logger.getLogger("SpotifyDarkPlayer")

        SpPlayerBgSetColorFp.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PLAYER_THEME_CLASS->transformPlayerColor(I)I
                move-result p1
            """.trimIndent(),
        ) ?: log.warning("OverlayHidingGradientBackgroundView.setColor not found")

        val miniMatches = SpMiniPlayerTintFp.matchAllOrNull().orEmpty()
        miniMatches.singleOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PLAYER_THEME_CLASS->transformMiniPlayerColor(I)I
                move-result p1
            """.trimIndent(),
        ) ?: log.warning("MiniPlayerBackgroundSetTint matched ${miniMatches.size} methods")
    }
}
