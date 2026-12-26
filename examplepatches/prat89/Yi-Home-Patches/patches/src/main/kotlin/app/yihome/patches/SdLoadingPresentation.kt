package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

internal const val SD_COVER_CONTAINER = "Lcom/ants360/yicamera/fragment/PlayerContainerFragment;"
internal const val SD_COVER_VIEW = "Landroid/view/View;"
private const val SD_COVER_HOST = "Landroid/view/ViewGroup;"

// Both independent patches call this installer. The common container survives
// the Alert -> camera player fragment transaction, so the very same native-style
// loading view can be handed from autoplay (mode 1) to timestamp verification
// (mode 2). No new player child, no GL changes, no native loading-state changes.
internal fun installSdLoadingPresentation() {
    val cls = mutableClassDefBy(SD_COVER_CONTAINER)
    if (cls.methods.any { it.name == "yiPatchSdCoverShow" }) return
    fun field(name: String, type: String) {
        val f = renderingField(SD_COVER_CONTAINER, name, type, 2)
        cls.fields.add(f)
        cls.instanceFields.add(f)
    }
    fun body(name: String, params: List<String>, ret: String, regs: Int, code: String) {
        cls.methods.add(renderingMethod(SD_COVER_CONTAINER, name, params, ret, regs, 1, code))
    }
    field("yiPatchSdCover", SD_COVER_VIEW)
    field("yiPatchSdCoverHost", SD_COVER_HOST)
    field("yiPatchSdCoverMode", "I")
    field("yiPatchSdHeader", SD_COVER_VIEW)
    field("yiPatchSdCoverExpiryAt", "J")
    val teardown = cls.methods.singleOrNull { it.name == "h4" &&
        it.parameterTypes.isEmpty() && it.returnType == "V" }
        ?: throw PatchException("[YI SD loading] Missing player teardown")
    if (teardown.implementation?.registerCount != 2 ||
        teardown.implementation?.instructions?.size != 8)
        throw PatchException("[YI SD loading] Changed player teardown")
    teardown.addInstructions(0, "invoke-virtual {p0}, $SD_COVER_CONTAINER->yiPatchSdCoverClear()V")

    // Capture only the native portrait camera title, not a video frame. Its
    // real bounds include the status/notch inset. Capture before the Alert
    // fragment changes the controls; do not touch the actual delete action.
    body("yiPatchCaptureSdHeader", emptyList(), "Landroid/graphics/Bitmap;", 9, """
        const/4 v0, 0x0
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v1
        if-eqz v1, :done
        invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v1
        invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v1
        iget v1, v1, Landroid/content/res/Configuration;->orientation:I
        const/4 v2, 0x1
        if-ne v1, v2, :done
        iget-object v1, p0, $SD_COVER_CONTAINER->W:Lcom/ants360/yicamera/fragment/CameraPlayerV2Fragment;
        if-eqz v1, :container_title
        invoke-virtual {v1}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :container_title
        sget v2, Lcom/ants360/yicamera/R${'$'}id;->verticalTitleBar:I
        invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v2
        if-nez v2, :title_ready
        :container_title
        # Initial Activity entry may not have a camera child yet. Reuse
        # the same native title capture against the current container.
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :done
        sget v2, Lcom/ants360/yicamera/R${'$'}id;->verticalTitleBar:I
        invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v2
        if-eqz v2, :done
        :title_ready
        invoke-virtual {v2}, Landroid/view/View;->getVisibility()I
        move-result v3
        if-nez v3, :done
        invoke-virtual {v2}, Landroid/view/View;->getWidth()I
        move-result v3
        invoke-virtual {v2}, Landroid/view/View;->getBottom()I
        move-result v4
        if-lez v3, :done
        if-lez v4, :done
        invoke-virtual {v1}, Landroid/view/View;->getHeight()I
        move-result v5
        if-ge v4, v5, :done
        const/16 v5, 0x1000
        if-gt v3, v5, :done
        const/16 v5, 0x400
        if-gt v4, v5, :done
        sget-object v5, Landroid/graphics/Bitmap${'$'}Config;->ARGB_8888:Landroid/graphics/Bitmap${'$'}Config;
        invoke-static {v3, v4, v5}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap${'$'}Config;)Landroid/graphics/Bitmap;
        move-result-object v0
        const v3, -0xefeff0
        invoke-virtual {v0, v3}, Landroid/graphics/Bitmap;->eraseColor(I)V
        new-instance v3, Landroid/graphics/Canvas;
        invoke-direct {v3, v0}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V
        # The title itself is transparent. The separate native background
        # view draws live_view_head_bg over the renderer's #1B1C1F clear
        # color. Capture that same composite before drawing the title,
        # rather than showing the temporary loader's flat #101010.
        sget v4, Lcom/ants360/yicamera/R${'$'}id;->verticalTitleBarBg:I
        invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v6
        if-eqz v6, :draw_title
        invoke-virtual {v6}, Landroid/view/View;->getVisibility()I
        move-result v4
        if-nez v4, :draw_title
        invoke-virtual {v6}, Landroid/view/View;->getWidth()I
        move-result v4
        if-lez v4, :draw_title
        invoke-virtual {v6}, Landroid/view/View;->getHeight()I
        move-result v4
        if-lez v4, :draw_title
        const v4, -0xe4e3e1
        invoke-virtual {v0, v4}, Landroid/graphics/Bitmap;->eraseColor(I)V
        invoke-virtual {v3}, Landroid/graphics/Canvas;->save()I
        move-result v7
        invoke-virtual {v6}, Landroid/view/View;->getLeft()I
        move-result v4
        int-to-float v4, v4
        invoke-virtual {v6}, Landroid/view/View;->getTop()I
        move-result v5
        int-to-float v5, v5
        invoke-virtual {v3, v4, v5}, Landroid/graphics/Canvas;->translate(FF)V
        invoke-virtual {v6, v3}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V
        invoke-virtual {v3, v7}, Landroid/graphics/Canvas;->restoreToCount(I)V
        :draw_title
        invoke-virtual {v2}, Landroid/view/View;->getLeft()I
        move-result v4
        int-to-float v4, v4
        invoke-virtual {v2}, Landroid/view/View;->getTop()I
        move-result v5
        int-to-float v5, v5
        invoke-virtual {v3, v4, v5}, Landroid/graphics/Canvas;->translate(FF)V
        invoke-virtual {v2, v3}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V
        :done
        nop
    """)
    body("yiPatchClearSdHeader", emptyList(), "V", 4, """
        iget-object v0, p0, $SD_COVER_CONTAINER->yiPatchSdHeader:$SD_COVER_VIEW
        const/4 v1, 0x0
        iput-object v1, p0, $SD_COVER_CONTAINER->yiPatchSdHeader:$SD_COVER_VIEW
        if-eqz v0, :done
        iget-object v1, p0, $SD_COVER_CONTAINER->yiPatchSdCoverHost:$SD_COVER_HOST
        if-eqz v1, :done
        invoke-virtual {v1}, Landroid/view/ViewGroup;->getOverlay()Landroid/view/ViewGroupOverlay;
        move-result-object v1
        invoke-virtual {v1, v0}, Landroid/view/ViewGroupOverlay;->remove(Landroid/view/View;)V
        :done
        nop
    """)
    body("yiPatchShowSdHeader", listOf("Landroid/graphics/Bitmap;"), "V", 9, """
        if-eqz p1, :done
        iget v0, p0, $SD_COVER_CONTAINER->yiPatchSdCoverMode:I
        const/4 v1, 0x1
        if-ne v0, v1, :done
        iget-object v0, p0, $SD_COVER_CONTAINER->yiPatchSdHeader:$SD_COVER_VIEW
        if-nez v0, :done
        iget-object v0, p0, $SD_COVER_CONTAINER->yiPatchSdCoverHost:$SD_COVER_HOST
        if-eqz v0, :done
        invoke-virtual {v0}, Landroid/view/View;->getWidth()I
        move-result v1
        invoke-virtual {p1}, Landroid/graphics/Bitmap;->getWidth()I
        move-result v2
        if-ne v1, v2, :done
        invoke-virtual {p1}, Landroid/graphics/Bitmap;->getHeight()I
        move-result v2
        invoke-virtual {v0}, Landroid/view/View;->getHeight()I
        move-result v3
        if-ge v2, v3, :done
        invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v3
        new-instance v4, Landroid/widget/ImageView;
        invoke-direct {v4, v3}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;)V
        invoke-virtual {v4, p1}, Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V
        sget-object v3, Landroid/widget/ImageView${'$'}ScaleType;->FIT_XY:Landroid/widget/ImageView${'$'}ScaleType;
        invoke-virtual {v4, v3}, Landroid/widget/ImageView;->setScaleType(Landroid/widget/ImageView${'$'}ScaleType;)V
        const/high16 v3, 0x40000000
        invoke-static {v1, v3}, Landroid/view/View${'$'}MeasureSpec;->makeMeasureSpec(II)I
        move-result v5
        invoke-static {v2, v3}, Landroid/view/View${'$'}MeasureSpec;->makeMeasureSpec(II)I
        move-result v6
        invoke-virtual {v4, v5, v6}, Landroid/view/View;->measure(II)V
        const/4 v3, 0x0
        invoke-virtual {v4, v3, v3, v1, v2}, Landroid/view/View;->layout(IIII)V
        iput-object v4, p0, $SD_COVER_CONTAINER->yiPatchSdHeader:$SD_COVER_VIEW
        invoke-virtual {v0}, Landroid/view/ViewGroup;->getOverlay()Landroid/view/ViewGroupOverlay;
        move-result-object v0
        invoke-virtual {v0, v4}, Landroid/view/ViewGroupOverlay;->add(Landroid/view/View;)V
        :done
        nop
    """)
    body("yiPatchSdCoverClear", emptyList(), "V", 5, """
        invoke-virtual {p0}, $SD_COVER_CONTAINER->yiPatchClearSdHeader()V
        iget-object v0, p0, $SD_COVER_CONTAINER->yiPatchSdCover:$SD_COVER_VIEW
        iget-object v1, p0, $SD_COVER_CONTAINER->yiPatchSdCoverHost:$SD_COVER_HOST
        const/4 v2, 0x0
        iput-object v2, p0, $SD_COVER_CONTAINER->yiPatchSdCover:$SD_COVER_VIEW
        iput-object v2, p0, $SD_COVER_CONTAINER->yiPatchSdCoverHost:$SD_COVER_HOST
        iput v2, p0, $SD_COVER_CONTAINER->yiPatchSdCoverMode:I
        if-eqz v0, :done
        sget v2, Lcom/ants360/yicamera/R${'$'}id;->ivAnimationPics:I
        invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v2
        instance-of v3, v2, Landroid/widget/ImageView;
        if-eqz v3, :remove
        check-cast v2, Landroid/widget/ImageView;
        invoke-virtual {v2}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;
        move-result-object v2
        instance-of v3, v2, Landroid/graphics/drawable/AnimationDrawable;
        if-eqz v3, :remove
        check-cast v2, Landroid/graphics/drawable/AnimationDrawable;
        invoke-virtual {v2}, Landroid/graphics/drawable/AnimationDrawable;->stop()V
        :remove
        if-eqz v1, :done
        invoke-virtual {v1}, Landroid/view/ViewGroup;->getOverlay()Landroid/view/ViewGroupOverlay;
        move-result-object v1
        invoke-virtual {v1, v0}, Landroid/view/ViewGroupOverlay;->remove(Landroid/view/View;)V
        :done
        nop
    """)
    body("yiPatchSdCoverClearMode", listOf("I"), "V", 3, """
        iget v0, p0, $SD_COVER_CONTAINER->yiPatchSdCoverMode:I
        if-ne v0, p1, :done
        invoke-virtual {p0}, $SD_COVER_CONTAINER->yiPatchSdCoverClear()V
        :done
        nop
    """)
    // Re-arming after native readiness must not allow the earlier candidate
    // timeout to clear the same view. Uptime matches View.postDelayed().
    body("yiPatchArmSdCoverExpiry", emptyList(), "V", 5, """
        invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
        move-result-wide v0
        const-wide/16 v2, 0x9c4
        add-long/2addr v0, v2
        iput-wide v0, p0, $SD_COVER_CONTAINER->yiPatchSdCoverExpiryAt:J
    """)
    body("yiPatchSdCoverExpire", listOf(SD_COVER_VIEW), "V", 6, """
        iget-object v0, p0, $SD_COVER_CONTAINER->yiPatchSdCover:$SD_COVER_VIEW
        if-ne v0, p1, :done
        invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
        move-result-wide v0
        iget-wide v2, p0, $SD_COVER_CONTAINER->yiPatchSdCoverExpiryAt:J
        cmp-long v0, v0, v2
        if-ltz v0, :done
        const/4 v0, 0x1
        invoke-virtual {p0, v0}, $SD_COVER_CONTAINER->yiPatchSdCoverClearMode(I)V
        :done
        nop
    """)
    // p1 = mode, p2 = the active fragment root, used only to preserve the
    // title area. The icon remains centered relative to the original video box.
    body("yiPatchSdCoverShow", listOf("I", SD_COVER_VIEW), SD_COVER_VIEW, 13, """
        const/4 v0, 0x0
        if-eqz p2, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v1
        if-eqz v1, :done
        sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v3, 0x1a
        if-lt v2, v3, :host
        invoke-virtual {v1}, Landroid/app/Activity;->isInPictureInPictureMode()Z
        move-result v2
        if-nez v2, :done
        :host
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :done
        sget v2, Lcom/ants360/yicamera/R${'$'}id;->container:I
        invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v1
        instance-of v2, v1, Landroid/view/ViewGroup;
        if-eqz v2, :done
        check-cast v1, Landroid/view/ViewGroup;
        invoke-virtual {v1}, Landroid/view/View;->getWidth()I
        move-result v3
        invoke-virtual {v1}, Landroid/view/View;->getHeight()I
        move-result v4
        if-lez v3, :done
        if-lez v4, :done
        iget-object v2, p0, $SD_COVER_CONTAINER->yiPatchSdCoverHost:$SD_COVER_HOST
        if-eq v1, v2, :existing
        invoke-virtual {p0}, $SD_COVER_CONTAINER->yiPatchSdCoverClear()V
        :existing
        iget-object v2, p0, $SD_COVER_CONTAINER->yiPatchSdCover:$SD_COVER_VIEW
        if-nez v2, :size
        invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v5
        invoke-static {v5}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;
        move-result-object v5
        sget v6, Lcom/ants360/yicamera/R${'$'}layout;->cl_widget_camera_progress:I
        const/4 v7, 0x0
        invoke-virtual {v5, v6, v1, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;
        move-result-object v2
        const v5, -0xefeff0
        invoke-virtual {v2, v5}, Landroid/view/View;->setBackgroundColor(I)V
        const/4 v5, 0x0
        invoke-virtual {v2, v5}, Landroid/view/View;->setVisibility(I)V
        sget v5, Lcom/ants360/yicamera/R${'$'}id;->loading_progress:I
        invoke-virtual {v2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v5
        check-cast v5, Landroid/widget/TextView;
        const/4 v6, -0x1
        invoke-virtual {v5, v6}, Landroid/widget/TextView;->setTextColor(I)V
        sget v6, Lcom/ants360/yicamera/R${'$'}string;->camera_buffing:I
        invoke-virtual {v5, v6}, Landroid/widget/TextView;->setText(I)V
        const/4 v6, 0x0
        invoke-virtual {v5, v6}, Landroid/view/View;->setVisibility(I)V
        iput-object v2, p0, $SD_COVER_CONTAINER->yiPatchSdCover:$SD_COVER_VIEW
        iput-object v1, p0, $SD_COVER_CONTAINER->yiPatchSdCoverHost:$SD_COVER_HOST
        invoke-virtual {v1}, Landroid/view/ViewGroup;->getOverlay()Landroid/view/ViewGroupOverlay;
        move-result-object v5
        invoke-virtual {v5, v2}, Landroid/view/ViewGroupOverlay;->add(Landroid/view/View;)V
        sget v5, Lcom/ants360/yicamera/R${'$'}id;->ivAnimationPics:I
        invoke-virtual {v2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v5
        check-cast v5, Landroid/widget/ImageView;
        invoke-virtual {v5}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;
        move-result-object v5
        instance-of v6, v5, Landroid/graphics/drawable/AnimationDrawable;
        if-eqz v6, :size
        check-cast v5, Landroid/graphics/drawable/AnimationDrawable;
        invoke-virtual {v5}, Landroid/graphics/drawable/AnimationDrawable;->start()V
        :size
        iput p1, p0, $SD_COVER_CONTAINER->yiPatchSdCoverMode:I
        invoke-virtual {v2}, Landroid/view/View;->getWidth()I
        move-result v5
        if-ne v5, v3, :layout
        invoke-virtual {v2}, Landroid/view/View;->getHeight()I
        move-result v5
        if-eq v5, v4, :clip
        :layout
        const/high16 v5, 0x40000000
        invoke-static {v3, v5}, Landroid/view/View${'$'}MeasureSpec;->makeMeasureSpec(II)I
        move-result v6
        invoke-static {v4, v5}, Landroid/view/View${'$'}MeasureSpec;->makeMeasureSpec(II)I
        move-result v7
        invoke-virtual {v2, v6, v7}, Landroid/view/View;->measure(II)V
        const/4 v5, 0x0
        invoke-virtual {v2, v5, v5, v3, v4}, Landroid/view/View;->layout(IIII)V
        :clip
        # The title is a sibling of the native video surface. Exclude its area
        # from our common-container overlay so Back and the title remain visible.
        sget v5, Lcom/ants360/yicamera/R${'$'}id;->verticalTitleBar:I
        invoke-virtual {p2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v5
        if-eqz v5, :horizontal
        invoke-virtual {v5}, Landroid/view/View;->isShown()Z
        move-result v6
        if-nez v6, :title
        :horizontal
        sget v5, Lcom/ants360/yicamera/R${'$'}id;->horizontalTitleBar:I
        invoke-virtual {p2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v5
        if-eqz v5, :no_title
        invoke-virtual {v5}, Landroid/view/View;->isShown()Z
        move-result v6
        if-eqz v6, :no_title
        # A portrait snapshot must not survive a switch to the horizontal bar.
        invoke-virtual {p0}, $SD_COVER_CONTAINER->yiPatchClearSdHeader()V
        :title
        invoke-virtual {v5}, Landroid/view/View;->getBottom()I
        move-result v5
        if-lez v5, :no_title
        if-ge v5, v4, :no_title
        goto :held_title
        :no_title
        const/4 v5, 0x0
        :held_title
        # Mode 2 can start while the renderer still has an almost black
        # intermediate background, even if its native title is measured and
        # visible. Keep the SAME opaque portrait snapshot through both loading
        # modes. The existing cover cleanup releases it together with the
        # loader after timestamp verification, cancellation, or timeout.
        iget-object v6, p0, $SD_COVER_CONTAINER->yiPatchSdHeader:$SD_COVER_VIEW
        if-eqz v6, :clip_rect
        # Never stretch a stale snapshot into new host geometry.
        invoke-virtual {v6}, Landroid/view/View;->getWidth()I
        move-result v7
        if-ne v7, v3, :discard_title
        invoke-virtual {v6}, Landroid/view/View;->getHeight()I
        move-result v6
        if-lez v6, :discard_title
        if-ge v6, v4, :discard_title
        move v5, v6
        goto :clip_rect
        :discard_title
        invoke-virtual {p0}, $SD_COVER_CONTAINER->yiPatchClearSdHeader()V
        :clip_rect
        invoke-virtual {v2}, Landroid/view/View;->getClipBounds()Landroid/graphics/Rect;
        move-result-object v6
        if-eqz v6, :new_clip
        iget v7, v6, Landroid/graphics/Rect;->top:I
        if-ne v7, v5, :new_clip
        iget v7, v6, Landroid/graphics/Rect;->right:I
        if-ne v7, v3, :new_clip
        iget v7, v6, Landroid/graphics/Rect;->bottom:I
        if-eq v7, v4, :return_view
        :new_clip
        new-instance v6, Landroid/graphics/Rect;
        const/4 v7, 0x0
        invoke-direct {v6, v7, v5, v3, v4}, Landroid/graphics/Rect;-><init>(IIII)V
        invoke-virtual {v2, v6}, Landroid/view/View;->setClipBounds(Landroid/graphics/Rect;)V
        :return_view
        move-object v0, v2
        :done
        nop
    """)
}
