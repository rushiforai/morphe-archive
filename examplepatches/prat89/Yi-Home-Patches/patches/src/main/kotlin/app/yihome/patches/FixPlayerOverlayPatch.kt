package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import org.w3c.dom.Element
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val OVERLAY_PLAYER = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
private const val OVERLAY_RELATIVE = "Landroid/widget/RelativeLayout$" + "LayoutParams;"
private const val OVERLAY_FRAME = "Landroid/widget/FrameLayout$" + "LayoutParams;"
private const val OVERLAY_PARAMS = "Landroid/view/ViewGroup$" + "LayoutParams;"
private const val OVERLAY_VIDEO = "Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;"
private const val OVERLAY_SURFACE = "Lcom/xiaomi/fastvideo/VideoGlSurfaceView;"
private const val OVERLAY_NS = "http://schemas.android.com/apk/res/android"

val fixPlayerOverlayPatch = patch(
    name = "Fix player overlay",
    description = "Fixes playback-controls shade and restores the portrait video layout after rotation.",
    default = true,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    execute {
        // The shade is a direct child of the same player container as the video.
        document("res/layout/fragment_camera_player.xml").use { doc ->
            val nodes = doc.getElementsByTagName("View")
            val shade = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                .singleOrNull { it.getAttributeNS(OVERLAY_NS, "id").substringAfterLast('/') == "llviewblack" }
                ?: throw PatchException("[YI Overlay] Native shade missing")
            val parent = shade.parentNode as? Element
            if (parent?.getAttributeNS(OVERLAY_NS, "id")?.substringAfterLast('/') != "rlPlayer")
                throw PatchException("[YI Overlay] Unexpected shade parent")
            shade.setAttributeNS(OVERLAY_NS, "android:layout_height", "match_parent")
        }
        val player = mutableClassDefBy(OVERLAY_PLAYER)
        val dismiss = resolveUi(OVERLAY_PLAYER, "M7", 5, 0x1002)
        val landscape = resolveUi(OVERLAY_PLAYER, "G8", 9, 4)
        val portrait = resolveUi(OVERLAY_PLAYER, "H8", 7, 4)
        // M7 is the stock dismissal, but some branches skip the final shade hide.
        // Clear only the transient live controls when they actually own a visible shade.
        player.methods.add(renderingMethod(OVERLAY_PLAYER, "yiPatchClearLiveShade", emptyList(), "V", 4, 2, """
            iget-boolean v0, p0, $OVERLAY_PLAYER->G:Z
            if-eqz v0, :done
            iget-object v0, p0, $OVERLAY_PLAYER->l3:Landroid/view/View;
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/View;->getVisibility()I
            move-result v1
            if-nez v1, :done
            const/16 v1, 0x8
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            iget-object v0, p0, $OVERLAY_PLAYER->i3:Landroid/widget/ImageView;
            if-eqz v0, :previous
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            :previous
            iget-object v0, p0, $OVERLAY_PLAYER->m3:Landroid/widget/ImageView;
            if-eqz v0, :done
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            :done
            nop
        """))
        player.methods.add(renderingMethod(OVERLAY_PLAYER, "yiPatchDismissBeforeRotation", emptyList(), "V", 3, 2, """
            iget-boolean v0, p0, $OVERLAY_PLAYER->G:Z
            if-eqz v0, :done
            iget-object v0, p0, $OVERLAY_PLAYER->l3:Landroid/view/View;
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/View;->getVisibility()I
            move-result v0
            if-nez v0, :done
            iget-object v0, p0, $OVERLAY_PLAYER->t1:Landroid/widget/PopupWindow;
            if-eqz v0, :clear
            invoke-direct {p0}, $OVERLAY_PLAYER->M7()V
            goto :done
            :clear
            invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchClearLiveShade()V
            :done
            nop
        """))
        // The stock G8/H8 replace the player container and video LayoutParams.
        // Capture their *portrait* rules and the GL child's gravity/margins before
        // the first landscape transition, not a hard-coded size or offset. The
        // GL matrix and local zoom state remain owned by their existing patches.
        val destroy = resolveUi(OVERLAY_PLAYER, "onDestroyView", 9, 1)
        for ((name, type) in listOf("yiPatchPortraitContainer" to OVERLAY_RELATIVE,
            "yiPatchPortraitPlayer" to OVERLAY_RELATIVE, "yiPatchPortraitSurface" to OVERLAY_FRAME)) {
            val field = renderingField(OVERLAY_PLAYER, name, type, 2)
            player.fields.add(field)
            player.instanceFields.add(field)
        }
        player.methods.add(renderingMethod(OVERLAY_PLAYER, "yiPatchClearPortraitLayout", emptyList(), "V", 2, 2, """
            const/4 v0, 0x0
            iput-object v0, p0, $OVERLAY_PLAYER->yiPatchPortraitContainer:$OVERLAY_RELATIVE
            iput-object v0, p0, $OVERLAY_PLAYER->yiPatchPortraitPlayer:$OVERLAY_RELATIVE
            iput-object v0, p0, $OVERLAY_PLAYER->yiPatchPortraitSurface:$OVERLAY_FRAME
        """))
        // The primary SDK player adds VideoGlSurfaceView as its only child in init.
        // Be conservative if a different layout/renderer is present.
        val surfaceLookup = MutableMethod(ImmutableMethod(OVERLAY_PLAYER, "yiPatchRotationSurface",
            listOf(ImmutableMethodParameter(OVERLAY_VIDEO, emptySet(), null)), OVERLAY_SURFACE, 2,
            emptySet(), emptySet(), ImmutableMethodImplementation(4,
                listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), emptyList(), emptyList())))
        surfaceLookup.addInstructionsWithLabels(0, """
            invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I
            move-result v0
            const/4 v1, 0x1
            if-ne v0, v1, :none
            const/4 v0, 0x0
            invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object v0
            instance-of v1, v0, $OVERLAY_SURFACE
            if-eqz v1, :none
            check-cast v0, $OVERLAY_SURFACE
            return-object v0
            :none
            const/4 v0, 0x0
            nop
        """.trimIndent())
        player.methods.add(surfaceLookup)
        player.methods.add(renderingMethod(OVERLAY_PLAYER, "yiPatchSavePortraitLayout", emptyList(), "V", 7, 2, """
            iget-boolean v0, p0, $OVERLAY_PLAYER->P:Z
            if-nez v0, :done
            iget-object v0, p0, $OVERLAY_PLAYER->yiPatchPortraitContainer:$OVERLAY_RELATIVE
            if-nez v0, :done
            iget-object v3, p0, $OVERLAY_PLAYER->x:Landroid/widget/RelativeLayout;
            iget-object v4, p0, $OVERLAY_PLAYER->v:$OVERLAY_VIDEO
            if-eqz v3, :done
            if-eqz v4, :done
            move-object v0, v4
            ${pipStateCode("save_portrait_pip")}
            if-nez v0, :done
            invoke-virtual {v4}, Landroid/view/View;->getWidth()I
            move-result v0
            if-lez v0, :done
            invoke-virtual {v4}, Landroid/view/View;->getHeight()I
            move-result v0
            if-lez v0, :done
            invoke-virtual {v4}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v0
            if-ne v0, v3, :done
            invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()$OVERLAY_PARAMS
            move-result-object v0
            instance-of v1, v0, $OVERLAY_RELATIVE
            if-eqz v1, :done
            check-cast v0, $OVERLAY_RELATIVE
            invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()$OVERLAY_PARAMS
            move-result-object v1
            instance-of v2, v1, $OVERLAY_RELATIVE
            if-eqz v2, :done
            check-cast v1, $OVERLAY_RELATIVE
            ${copyPlayerLayoutParams(OVERLAY_RELATIVE, "v2", "v0")}
            ${copyPlayerLayoutParams(OVERLAY_RELATIVE, "v5", "v1")}
            iput-object v2, p0, $OVERLAY_PLAYER->yiPatchPortraitContainer:$OVERLAY_RELATIVE
            iput-object v5, p0, $OVERLAY_PLAYER->yiPatchPortraitPlayer:$OVERLAY_RELATIVE
            invoke-direct {p0, v4}, $OVERLAY_PLAYER->yiPatchRotationSurface($OVERLAY_VIDEO)$OVERLAY_SURFACE
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()$OVERLAY_PARAMS
            move-result-object v0
            instance-of v1, v0, $OVERLAY_FRAME
            if-eqz v1, :done
            check-cast v0, $OVERLAY_FRAME
            ${copyPlayerLayoutParams(OVERLAY_FRAME, "v1", "v0")}
            iput-object v1, p0, $OVERLAY_PLAYER->yiPatchPortraitSurface:$OVERLAY_FRAME
            :done
            nop
        """))
        player.methods.add(renderingMethod(OVERLAY_PLAYER, "yiPatchRestorePortraitLayout", emptyList(), "V", 8, 2, """
            iget-object v5, p0, $OVERLAY_PLAYER->yiPatchPortraitContainer:$OVERLAY_RELATIVE
            iget-object v6, p0, $OVERLAY_PLAYER->yiPatchPortraitPlayer:$OVERLAY_RELATIVE
            if-eqz v5, :clear
            if-eqz v6, :clear
            iget-object v3, p0, $OVERLAY_PLAYER->x:Landroid/widget/RelativeLayout;
            iget-object v4, p0, $OVERLAY_PLAYER->v:$OVERLAY_VIDEO
            if-eqz v3, :clear
            if-eqz v4, :clear
            move-object v0, v4
            ${pipStateCode("restore_portrait_pip")}
            if-nez v0, :clear
            invoke-virtual {v4}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v0
            if-ne v0, v3, :clear
            invoke-virtual {v3, v5}, Landroid/view/View;->setLayoutParams($OVERLAY_PARAMS)V
            invoke-virtual {v4, v6}, Landroid/view/View;->setLayoutParams($OVERLAY_PARAMS)V
            iget-object v5, p0, $OVERLAY_PLAYER->yiPatchPortraitSurface:$OVERLAY_FRAME
            if-eqz v5, :request
            invoke-direct {p0, v4}, $OVERLAY_PLAYER->yiPatchRotationSurface($OVERLAY_VIDEO)$OVERLAY_SURFACE
            move-result-object v0
            if-eqz v0, :request
            invoke-virtual {v0, v5}, Landroid/view/View;->setLayoutParams($OVERLAY_PARAMS)V
            :request
            invoke-virtual {v4}, Landroid/view/View;->requestLayout()V
            invoke-virtual {v3}, Landroid/view/View;->requestLayout()V
            :clear
            invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchClearPortraitLayout()V
        """))
        // The portrait restore must run AFTER the stock layout (and any existing
        // Digital zoom layout fix), before the next measure/layout traversal.
        val portraitLayout = portrait.implementation!!.instructions.withIndex().filter { (_, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == OVERLAY_VIDEO &&
                ref.name == "layOutPortrait" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
        }.singleOrNull() ?: throw PatchException("[YI Overlay] Portrait layout call missing")
        portrait.addInstructions(portraitLayout.index + 1, "invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchRestorePortraitLayout()V")
        landscape.addInstructions(0, "invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchSavePortraitLayout()V")
        destroy.addInstructions(0, "invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchClearPortraitLayout()V")
        dismiss.addInstructions(0, "invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchClearLiveShade()V")
        for (method in listOf(landscape, portrait))
            method.addInstructions(0, "invoke-direct {p0}, $OVERLAY_PLAYER->yiPatchDismissBeforeRotation()V")
        homeUiLog.info("[YI Overlay] Native live shade dismissal and portrait layout restore")
    }
}
