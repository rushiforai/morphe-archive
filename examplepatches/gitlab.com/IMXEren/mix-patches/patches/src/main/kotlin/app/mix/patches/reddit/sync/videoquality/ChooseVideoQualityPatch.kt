/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.videoquality

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val QUALITY = "Lapp/mix/extension/syncforreddit/media/video/VideoQuality;"
private const val PLAYER_VIEW = "Lcom/laurencedawson/reddit_sync/ui/views/video/CustomExoPlayerView;"
private const val VIEWER = "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;"
private const val EXO = "Lcom/google/android/exoplayer2/ExoPlayer;"
private const val CONTROL_WIDTH = "48.0dp"
private val viewerControlsResources = patch {
    execute {
        document("res/layout/fragment_image.xml").use { document ->
            val views = document.getElementsByTagName("androidx.appcompat.widget.AppCompatImageView")
            val byId = (0 until views.length).map { views.item(it) as Element }
                .associateBy { it.getAttribute("android:id") }
            // Equal boxes; 48dp keeps the group clear of the time label.
            listOf(
                "@id/image_options_text_button" to "14.0dp",
                "@id/image_options_alt_download_button" to "12.0dp",
                "@id/image_options_button" to "12.0dp",
            ).forEach { (id, padding) ->
                byId.getValue(id).apply {
                    setAttribute("android:layout_width", CONTROL_WIDTH)
                    setAttribute("android:layout_height", "?actionBarSize")
                    setAttribute("android:padding", padding)
                    setAttribute("android:scaleType", "fitCenter")
                    removeAttribute("android:layout_marginLeft")
                }
            }
        }
    }
}

@Suppress("unused")
val chooseVideoQualityPatch = patch(
    name = "Choose video quality",
    description = "Replaces the viewer's HD button on Reddit videos with a choice of the video's renditions.",
    default = true,
) {
    dependsOn(sharedExtensionPatch, viewerControlsResources)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        // Sync shows HD only for reduced renditions.
        mutableClassDefBy(PLAYER_VIEW).methods.single { it.name == "shouldDisplayHdLogo" }.addInstructions(0, """
            invoke-virtual {p0}, $PLAYER_VIEW->getSource()Ljava/lang/String;
            move-result-object t0
            invoke-static {t0}, $QUALITY->offered(Ljava/lang/String;)Z
            move-result t0
            return t0
        """.trimIndent())

        val click = mutableClassDefBy(VIEWER).methods.single { it.name == "onGifHdButtonClicked" }
        val playerView = click.instructions.firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                instruction.opcode == Opcode.INVOKE_DIRECT && it.definingClass == VIEWER &&
                    it.parameterTypes.isEmpty() && it.returnType == "Landroid/view/View;"
            }
        }
        click.addInstructions(0, """
            invoke-direct {p0}, $VIEWER->${playerView.name}()Landroid/view/View;
            move-result-object t0
            iget-object t1, p0, $VIEWER->mGifHdButton:Landroidx/appcompat/widget/AppCompatImageView;
            invoke-static {t1, t0}, $QUALITY->show(Landroid/view/View;Landroid/view/View;)V
            return-void
        """.trimIndent())

        // mPlayer is protected.
        mutableClassDefBy(PLAYER_VIEW).addMethod(
            name = "mixPlayer",
            returnType = EXO,
            smali = """
                iget-object v0, p0, $PLAYER_VIEW->mPlayer:$EXO
                return-object v0
            """,
        )

        mutableClassDefBy(QUALITY).methods.single { it.name == "player" }.addInstructions(0, """
            instance-of t0, p0, $PLAYER_VIEW
            if-eqz t0, :none
            move-object t0, p0
            check-cast t0, $PLAYER_VIEW
            invoke-virtual {t0}, $PLAYER_VIEW->mixPlayer()$EXO
            move-result-object t0
            return-object t0
            :none
            const/4 t0, 0x0
            return-object t0
        """.trimIndent())
    }
}
