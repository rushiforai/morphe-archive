package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels

val digitalZoomPatch = patch(
    name = "Digital zoom",
    description = "Adds local focal-point pinch-to-zoom and drag for the received single-camera image (1–4x).",
    default = false,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    execute {
        for (spec in playerRenderSpecs) {
            val player = spec.player
            val photo = spec.photo
            val surface = spec.surface
            val playerOwner = mutableClassDefBy(player)
            val photoOwner = mutableClassDefBy(photo)
            val rendererOwner = mutableClassDefBy(spec.renderer)
            val touch = playerOwner.methods.singleOrNull {
                it.name == "onTouch" && it.parameterTypes.joinToString("") == "Landroid/view/View;Landroid/view/MotionEvent;" && it.returnType == "Z"
            } ?: throw PatchException("[YI Zoom] Missing touch handler")
            val matrix = rendererOwner.methods.singleOrNull {
                it.name == "setRenderMatrix" && it.parameterTypes.joinToString("") == "II" && it.returnType == "V"
            } ?: throw PatchException("[YI Zoom] Missing renderer matrix")
            if (touch.implementation?.registerCount != spec.touchRegisters || touch.accessFlags != 1 ||
                matrix.implementation?.registerCount != 22 || matrix.accessFlags != 0)
                throw PatchException("[YI Zoom] Unexpected renderer shape")
            for ((name, type) in listOf("yiPatchZoomSpan" to "F", "yiPatchZoomGesture" to "Z",
                "yiPatchZoomAnchor" to "Z", "yiPatchZoomLastX" to "F", "yiPatchZoomLastY" to "F")) {
                val field = renderingField(player, name, type, 2)
                playerOwner.fields.add(field); playerOwner.instanceFields.add(field)
            }
            for (name in listOf("yiPatchLocalZoom", "yiPatchZoomX", "yiPatchZoomY")) {
                val field = renderingField(photo, name, "F", 0x41)
                photoOwner.fields.add(field); photoOwner.instanceFields.add(field)
            }
            // Remember the previous unzoomed fit factors, so a rotation/aspect
            // change preserves the same image-space center (subject to new bounds).
            for (name in listOf("yiPatchZoomFitX", "yiPatchZoomFitY")) {
                val field = renderingField(spec.renderer, name, "F", 2)
                rendererOwner.fields.add(field); rendererOwner.instanceFields.add(field)
            }
            // Native orientation methods are called before the new GL surface size
            // is measured. Keep the zoom factor, discard the old gesture anchor,
            // and initialize our full-frame matrix even before the first pinch.
            playerOwner.methods.add(renderingMethod(player, "yiPatchZoomReorient", listOf("I"), "V", 6, 1, """
                invoke-virtual {p0}, Landroid/view/View;->getId()I
                move-result v0
                const v1, 0x7f0a19d9
                if-ne v0, v1, :done
                move-object v0, p0
                ${pipStateCode("orient_pip")}
                if-nez v0, :done
                iget v0, p0, $player->mOrientation:I
                if-eq v0, p1, :done
                const/4 v1, 0x1
                if-eq v0, v1, :changed
                const/4 v1, 0x2
                if-ne v0, v1, :done
                :changed
                const/4 v0, 0x0
                iput-boolean v0, p0, $player->yiPatchZoomGesture:Z
                iput-boolean v0, p0, $player->yiPatchZoomAnchor:Z
                iput v0, p0, $player->yiPatchZoomSpan:F
                iput v0, p0, $player->yiPatchZoomLastX:F
                iput v0, p0, $player->yiPatchZoomLastY:F
                invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v1
                if-eqz v1, :surface
                invoke-interface {v1, v0}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V
                :surface
                iget-object v3, p0, $player->mGlSurface:$surface
                if-eqz v3, :done
                iget v0, v3, $photo->yiPatchLocalZoom:F
                const/high16 v1, 0x3f800000
                cmpl-float v2, v0, v1
                if-gtz v2, :redraw
                const/4 v0, 0x0
                iput v0, v3, $photo->yiPatchZoomX:F
                iput v0, v3, $photo->yiPatchZoomY:F
                iput v1, v3, $photo->yiPatchLocalZoom:F
                :redraw
                invoke-virtual {v3}, ${spec.renderBase}->requestRender()V
                :done
                nop
            """))
            // The stock no-argument portrait layout uses cached screenWidth.
            // On the confirmed return-to-portrait path, size the GL child against
            // the actual parent instead. Do not change the parent, explicit-size
            // overloads, multi-camera tiles or the independent PiP measurement.
            playerOwner.methods.add(renderingMethod(player, "yiPatchZoomPortraitFit", emptyList(), "V", 6, 1, """
                invoke-virtual {p0}, Landroid/view/View;->getId()I
                move-result v0
                const v1, 0x7f0a19d9
                if-ne v0, v1, :done
                move-object v0, p0
                ${pipStateCode("portrait_pip")}
                if-nez v0, :done
                iget-object v3, p0, $player->mGlSurface:$surface
                if-eqz v3, :done
                iget v0, v3, $photo->yiPatchLocalZoom:F
                const/high16 v1, 0x3f800000
                cmpl-float v0, v0, v1
                if-ltz v0, :done
                invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object v4
                instance-of v0, v4, Landroid/widget/FrameLayout${'$'}LayoutParams;
                if-eqz v0, :done
                check-cast v4, Landroid/widget/FrameLayout${'$'}LayoutParams;
                const/4 v0, -0x1
                iput v0, v4, Landroid/view/ViewGroup${'$'}LayoutParams;->width:I
                iput v0, v4, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                const/16 v0, 0x11
                iput v0, v4, Landroid/widget/FrameLayout${'$'}LayoutParams;->gravity:I
                invoke-virtual {v3, v4}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                invoke-virtual {v3}, ${spec.renderBase}->requestRender()V
                :done
                nop
            """))
            val layouts = listOf("layOutPortrait" to "", "layOutPortrait" to "II", "layOutLandscape" to "",
                if (spec.player.endsWith("3;")) "layOutLandscape" to "II" else "layOutLandscapeMix" to "")
            for ((name, params) in layouts) {
                val target = playerOwner.methods.singleOrNull {
                    it.name == name && it.parameterTypes.joinToString("") == params && it.returnType == "V"
                } ?: throw PatchException("[YI Zoom] Missing orientation layout: $player->$name($params)V")
                val body = target.implementation ?: throw PatchException("[YI Zoom] Missing orientation implementation")
                val expectedRegisters = if (name == "layOutLandscapeMix") 5 else 4
                val returns = body.instructions.withIndex().filter { it.value.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
                if (target.accessFlags != 1 || body.registerCount != expectedRegisters || returns.size != 1)
                    throw PatchException("[YI Zoom] Unexpected orientation layout: $player->$name($params)V")
                if (name == "layOutPortrait" && params.isEmpty()) {
                    target.addInstructionsWithLabels(returns.single().index, """
                        invoke-virtual {p0}, $player->yiPatchZoomPortraitFit()V
                    """.trimIndent())
                }
                val orientation = if (name == "layOutPortrait") 1 else 2
                target.addInstructionsWithLabels(0, """
                    const/4 v0, $orientation
                    invoke-virtual {p0, v0}, $player->yiPatchZoomReorient(I)V
                """.trimIndent())
            }
            // Clamp a translation in normalized device coordinates to the image bounds.
            playerOwner.methods.add(renderingMethod(player, "yiPatchClampZoom", listOf("F", "F"), "F", 4, 9, """
                const/high16 v0, 0x3f800000
                sub-float v0, p1, v0
                const/4 v1, 0x0
                invoke-static {v0, v1}, Ljava/lang/Math;->max(FF)F
                move-result v0
                neg-float v1, v0
                invoke-static {p0, v1}, Ljava/lang/Math;->max(FF)F
                move-result v1
                invoke-static {v1, v0}, Ljava/lang/Math;->min(FF)F
                move-result v0
                return v0
            """))
            playerOwner.methods.add(renderingMethod(player, "yiPatchZoomTouch", listOf("Landroid/view/View;", "Landroid/view/MotionEvent;"), "Z", 16, 1, """
                invoke-virtual {p0}, Landroid/view/View;->getId()I
                move-result v0
                const v1, 0x7f0a19d9
                if-ne v0, v1, :normal
                move-object v0, p0
                ${pipStateCode("zoom_pip")}
                if-nez v0, :normal
                iget-object v3, p0, $player->mGlSurface:$surface
                if-eqz v3, :normal
                if-ne p1, v3, :normal
                invoke-virtual {p0}, $player->getLastAvframe()Lcom/tutk/IOTC/AVFrame;
                move-result-object v12
                invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I
                move-result v0
                const/4 v1, 0x1
                if-eq v0, v1, :finish
                const/4 v1, 0x3
                if-eq v0, v1, :finish
                const/4 v1, 0x6
                if-eq v0, v1, :reanchor
                if-eqz v12, :reanchor
                if-nez v0, :count
                const/4 v1, 0x0
                iput-boolean v1, p0, $player->yiPatchZoomGesture:Z
                iput-boolean v1, p0, $player->yiPatchZoomAnchor:Z
                iput v1, p0, $player->yiPatchZoomSpan:F
                :count
                invoke-virtual {p2}, Landroid/view/MotionEvent;->getPointerCount()I
                move-result v1
                const/4 v2, 0x2
                if-lt v1, v2, :single
                # Own the entire multi-pointer sequence, even when the span is too small.
                const/4 v2, 0x1
                iput-boolean v2, p0, $player->yiPatchZoomGesture:Z
                const/4 v2, 0x2
                if-gt v1, v2, :reanchor
                const/4 v1, 0x5
                if-ne v0, v1, :pinch
                const/4 v1, 0x0
                iput-boolean v1, p0, $player->yiPatchZoomAnchor:Z
                :pinch
                const/4 v1, 0x0
                invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getX(I)F
                move-result v4
                invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getY(I)F
                move-result v5
                const/4 v1, 0x1
                invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getX(I)F
                move-result v6
                invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getY(I)F
                move-result v7
                sub-float v8, v4, v6
                sub-float v9, v5, v7
                mul-float/2addr v8, v8
                mul-float/2addr v9, v9
                add-float/2addr v8, v9
                float-to-double v8, v8
                invoke-static {v8, v9}, Ljava/lang/Math;->sqrt(D)D
                move-result-wide v8
                double-to-float v8, v8
                const/high16 v9, 0x40000000
                cmpg-float v1, v8, v9
                if-ltz v1, :reanchor
                add-float/2addr v4, v6
                add-float/2addr v5, v7
                div-float/2addr v4, v9
                div-float/2addr v5, v9
                goto :normalize
                :single
                iget-boolean v1, p0, $player->yiPatchZoomGesture:Z
                if-nez v1, :single_active
                iget v1, v3, $photo->yiPatchLocalZoom:F
                const/high16 v2, 0x3f800000
                cmpl-float v1, v1, v2
                if-lez v1, :normal
                :single_active
                const/4 v1, 0x0
                invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getX(I)F
                move-result v4
                invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getY(I)F
                move-result v5
                const/4 v8, 0x0
                :normalize
                invoke-virtual {v3}, Landroid/view/View;->getWidth()I
                move-result v6
                invoke-virtual {v3}, Landroid/view/View;->getHeight()I
                move-result v7
                if-lez v6, :reanchor
                if-lez v7, :reanchor
                int-to-float v6, v6
                int-to-float v7, v7
                const/high16 v9, 0x40000000
                const/high16 v10, 0x3f800000
                div-float/2addr v4, v6
                mul-float/2addr v4, v9
                sub-float/2addr v4, v10
                div-float/2addr v5, v7
                mul-float/2addr v5, v9
                sub-float v5, v10, v5
                iget-boolean v0, p0, $player->yiPatchZoomAnchor:Z
                iget v9, p0, $player->yiPatchZoomSpan:F
                if-eqz v0, :save
                iget v0, v3, $photo->yiPatchLocalZoom:F
                invoke-static {v0, v10}, Ljava/lang/Math;->max(FF)F
                move-result v0
                move v11, v0
                const/4 v1, 0x0
                cmpl-float v2, v8, v1
                if-lez v2, :ratio
                cmpl-float v2, v9, v1
                if-lez v2, :save
                div-float v11, v8, v9
                mul-float/2addr v11, v0
                invoke-static {v11, v10}, Ljava/lang/Math;->max(FF)F
                move-result v11
                const/high16 v1, 0x40800000
                invoke-static {v11, v1}, Ljava/lang/Math;->min(FF)F
                move-result v11
                :ratio
                div-float v9, v11, v0
                iget v0, v3, $photo->yiPatchZoomX:F
                iget v1, p0, $player->yiPatchZoomLastX:F
                sub-float/2addr v0, v1
                mul-float/2addr v0, v9
                add-float/2addr v0, v4
                iget v1, v3, $photo->yiPatchZoomY:F
                iget v2, p0, $player->yiPatchZoomLastY:F
                sub-float/2addr v1, v2
                mul-float/2addr v1, v9
                add-float/2addr v1, v5
                div-float/2addr v6, v7
                invoke-virtual {v12}, Lcom/tutk/IOTC/AVFrame;->getVideoWidth()I
                move-result v2
                invoke-virtual {v12}, Lcom/tutk/IOTC/AVFrame;->getVideoHeight()I
                move-result v7
                if-lez v2, :square_fit
                if-lez v7, :square_fit
                int-to-float v2, v2
                int-to-float v7, v7
                div-float/2addr v2, v7
                div-float v7, v2, v6
                invoke-static {v7, v10}, Ljava/lang/Math;->min(FF)F
                move-result v7
                div-float/2addr v6, v2
                invoke-static {v6, v10}, Ljava/lang/Math;->min(FF)F
                move-result v6
                goto :clamp
                :square_fit
                move v7, v10
                move v6, v10
                :clamp
                mul-float/2addr v7, v11
                mul-float/2addr v6, v11
                invoke-static {v0, v7}, $player->yiPatchClampZoom(FF)F
                move-result v0
                invoke-static {v1, v6}, $player->yiPatchClampZoom(FF)F
                move-result v1
                cmpl-float v2, v11, v10
                if-nez v2, :publish
                const/4 v0, 0x0
                const/4 v1, 0x0
                :publish
                iput v0, v3, $photo->yiPatchZoomX:F
                iput v1, v3, $photo->yiPatchZoomY:F
                iput v11, v3, $photo->yiPatchLocalZoom:F
                invoke-virtual {v3}, ${spec.renderBase}->requestRender()V
                :save
                iget v0, v3, $photo->yiPatchLocalZoom:F
                const/high16 v1, 0x3f800000
                cmpl-float v0, v0, v1
                if-gez v0, :saved_scale
                const/4 v0, 0x0
                iput v0, v3, $photo->yiPatchZoomX:F
                iput v0, v3, $photo->yiPatchZoomY:F
                iput v1, v3, $photo->yiPatchLocalZoom:F
                invoke-virtual {v3}, ${spec.renderBase}->requestRender()V
                :saved_scale
                iput v4, p0, $player->yiPatchZoomLastX:F
                iput v5, p0, $player->yiPatchZoomLastY:F
                iput v8, p0, $player->yiPatchZoomSpan:F
                const/4 v1, 0x1
                iput-boolean v1, p0, $player->yiPatchZoomAnchor:Z
                iput-boolean v1, p0, $player->yiPatchZoomGesture:Z
                invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v2
                if-eqz v2, :consume
                invoke-interface {v2, v1}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V
                goto :consume
                :reanchor
                const/4 v1, 0x0
                iput-boolean v1, p0, $player->yiPatchZoomAnchor:Z
                iput v1, p0, $player->yiPatchZoomSpan:F
                iget-boolean v0, p0, $player->yiPatchZoomGesture:Z
                if-eqz v0, :normal
                goto :consume
                :finish
                iget-boolean v0, p0, $player->yiPatchZoomGesture:Z
                const/4 v1, 0x0
                iput v1, p0, $player->yiPatchZoomSpan:F
                iput-boolean v1, p0, $player->yiPatchZoomGesture:Z
                iput-boolean v1, p0, $player->yiPatchZoomAnchor:Z
                if-eqz v0, :normal
                invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v2
                if-eqz v2, :consume
                invoke-interface {v2, v1}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V
                :consume
                const/4 v0, 0x1
                return v0
                :normal
                const/4 v0, 0x0
            """))
            touch.addInstructionsWithLabels(0, """
                invoke-virtual {p0, p1, p2}, $player->yiPatchZoomTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :stock
                const/4 v0, 0x1
                return v0
                :stock
                nop
            """.trimIndent())
            rendererOwner.methods.add(renderingMethod(spec.renderer, "yiPatchDigitalMatrix", listOf("I", "I"), "Z", 11, 1,
                fitMatrixCode(spec, true)))
            matrix.addInstructionsWithLabels(0, """
                invoke-virtual/range {p0 .. p2}, ${spec.renderer}->yiPatchDigitalMatrix(II)Z
                move-result v0
                if-eqz v0, :stock
                return-void
                :stock
                nop
            """.trimIndent())
            homeUiLog.info("[YI Zoom] Local gesture and render matrix installed for $player")
        }
    }
}
