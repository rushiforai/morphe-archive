package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x

internal data class PlayerRenderSpec(val player: String, val photo: String, val surface: String, val renderBase: String, val touchRegisters: Int) {
    val renderer get() = photo.removeSuffix(";") + "\$PhotoRenderer;"
}
internal val playerRenderSpecs = listOf(
    PlayerRenderSpec("Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;", "Lcom/xiaomi/fastvideo/PhotoView;", "Lcom/xiaomi/fastvideo/VideoGlSurfaceView;", "Landroid/opengl/GLSurfaceView;", 7),
    PlayerRenderSpec("Lcom/xiaoyi/camera/sdk/AntsVideoPlayer4;", "Lcom/xiaomi/fastvideo/PhotoView2;", "Lcom/xiaomi/fastvideo/VideoGlTextureView;", "Lcom/xiaomi/fastvideo/texture/GLTextureView;", 9),
)
internal fun renderingMethod(cls: String, name: String, params: List<String>, ret: String, regs: Int, access: Int, body: String): MutableMethod {
    val tail = when {
        ret == "V" -> ImmutableInstruction10x(Opcode.RETURN_VOID)
        ret.startsWith("L") || ret.startsWith("[") -> ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)
        ret == "J" || ret == "D" -> ImmutableInstruction11x(Opcode.RETURN_WIDE, 0)
        else -> ImmutableInstruction11x(Opcode.RETURN, 0)
    }
    val result = MutableMethod(ImmutableMethod(cls, name, params.map { ImmutableMethodParameter(it, emptySet(), null) }, ret, access, emptySet(), emptySet(),
        ImmutableMethodImplementation(regs, listOf(tail), emptyList(), emptyList())))
    result.addInstructionsWithLabels(0, body.trimIndent())
    return result
}
internal fun renderingField(cls: String, name: String, type: String, access: Int): MutableField =
    MutableField(ImmutableField(cls, name, type, access, null, emptySet(), emptySet()))

// Given v0 = View, yields v0 = boolean. Unwrap ContextThemeWrapper safely.
internal fun pipStateCode(prefix: String) = """
    sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v2, 0x1a
    if-lt v1, v2, :${prefix}_no
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    const/16 v2, 0x8
    :${prefix}_loop
    instance-of v1, v0, Landroid/app/Activity;
    if-nez v1, :${prefix}_activity
    instance-of v1, v0, Landroid/content/ContextWrapper;
    if-eqz v1, :${prefix}_no
    check-cast v0, Landroid/content/ContextWrapper;
    invoke-virtual {v0}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;
    move-result-object v0
    add-int/lit8 v2, v2, -0x1
    if-gtz v2, :${prefix}_loop
    goto :${prefix}_no
    :${prefix}_activity
    check-cast v0, Landroid/app/Activity;
    invoke-virtual {v0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
    move-result v0
    goto :${prefix}_end
    :${prefix}_no
    const/4 v0, 0x0
    :${prefix}_end
    nop
""".trimIndent()

// Full-frame matrix in normalized GL coordinates. For local zoom, multiply
// the fit matrix by the user's independent zoom factor and bounded translation. No native
// entitlement, cloud stream, device configuration or camera control changes.
internal fun fitMatrixCode(spec: PlayerRenderSpec, localZoom: Boolean): String {
    val renderer = spec.renderer
    val photo = spec.photo
    val mode = if (localZoom) "if-nez v0, :normal" else "if-eqz v0, :normal"
    val factor = if (localZoom) """
        iget-object v0, p0, $renderer->this${'$'}0:$photo
        iget v5, v0, $photo->yiPatchLocalZoom:F
        const/high16 v0, 0x3f800000
        cmpl-float v1, v5, v0
        if-ltz v1, :normal
    """ else "const/high16 v5, 0x3f800000"
    // Matrix4f is column-major: translation entries 12 and 13 are in clip space.
    // PiP never reads these fields, so Digital zoom is optional.
    val translation = if (localZoom) """
        iget-object v1, p0, $renderer->this${'$'}0:$photo
        iget v5, v1, $photo->yiPatchZoomX:F
        invoke-static {v5, v2}, ${spec.player}->yiPatchClampZoom(FF)F
        move-result v5
        const/16 v1, 0xc
        aput v5, v0, v1
        iget-object v1, p0, $renderer->this${'$'}0:$photo
        iget v5, v1, $photo->yiPatchZoomY:F
        invoke-static {v5, v4}, ${spec.player}->yiPatchClampZoom(FF)F
        move-result v5
        const/16 v1, 0xd
        aput v5, v0, v1
    """ else ""
    // Reproject the pan when the unzoomed fit changes, using image-space
    // coordinates. The previous fit is retained across PiP because the local
    // matrix is bypassed there. The first custom frame has no previous fit.
    val reproject = if (localZoom) """
        iget v0, p0, $renderer->yiPatchZoomFitX:F
        iget v1, p0, $renderer->yiPatchZoomFitY:F
        cmpl-float v6, v0, v2
        if-nez v6, :fit_changed
        cmpl-float v6, v1, v4
        if-eqz v6, :fit_ready
        :fit_changed
        iput v2, p0, $renderer->yiPatchZoomFitX:F
        iput v4, p0, $renderer->yiPatchZoomFitY:F
        const/4 v6, 0x0
        cmpg-float v7, v0, v6
        if-lez v7, :fit_ready
        cmpg-float v7, v1, v6
        if-lez v7, :fit_ready
        iget-object v6, p0, $renderer->this${'$'}0:$photo
        iget v7, v6, $photo->yiPatchZoomX:F
        div-float v0, v2, v0
        mul-float/2addr v7, v0
        mul-float v0, v2, v5
        invoke-static {v7, v0}, ${spec.player}->yiPatchClampZoom(FF)F
        move-result v7
        iput v7, v6, $photo->yiPatchZoomX:F
        iget v7, v6, $photo->yiPatchZoomY:F
        div-float v1, v4, v1
        mul-float/2addr v7, v1
        mul-float v1, v4, v5
        invoke-static {v7, v1}, ${spec.player}->yiPatchClampZoom(FF)F
        move-result v7
        iput v7, v6, $photo->yiPatchZoomY:F
        :fit_ready
        nop
    """ else ""
    return """
        iget-object v0, p0, $renderer->this${'$'}0:$photo
        ${pipStateCode("matrix_pip")}
        $mode
        $factor
        if-lez p1, :normal
        if-lez p2, :normal
        iget v0, p0, $renderer->viewWidth:I
        iget v1, p0, $renderer->viewHeight:I
        if-lez v0, :normal
        if-lez v1, :normal
        int-to-float v0, v0
        int-to-float v1, v1
        div-float/2addr v0, v1
        int-to-float v1, p1
        int-to-float v2, p2
        div-float/2addr v1, v2
        div-float v2, v1, v0
        const/high16 v3, 0x3f800000
        invoke-static {v2, v3}, Ljava/lang/Math;->min(FF)F
        move-result v2
        div-float v4, v0, v1
        invoke-static {v4, v3}, Ljava/lang/Math;->min(FF)F
        move-result v4
        $reproject
        mul-float/2addr v2, v5
        mul-float/2addr v4, v5
        new-instance v0, Landroid/renderscript/Matrix4f;
        invoke-direct {v0}, Landroid/renderscript/Matrix4f;-><init>()V
        invoke-virtual {v0, v2, v4, v3}, Landroid/renderscript/Matrix4f;->scale(FFF)V
        invoke-virtual {v0}, Landroid/renderscript/Matrix4f;->getArray()[F
        move-result-object v0
        $translation
        iget-object v1, p0, $renderer->renderContext:Lcom/xiaomi/fastvideo/RendererUtils${'$'}RenderContext;
        if-eqz v1, :normal
        iput-object v0, v1, Lcom/xiaomi/fastvideo/RendererUtils${'$'}RenderContext;->mModelViewMat:[F
        const/4 v0, 0x1
        return v0
        :normal
        const/4 v0, 0x0
    """.trimIndent()
}

// Full typed copies preserve gravity, margins and RelativeLayout rules. Shared
// by the independent rotation and PiP patches; no runtime dependency between them.
internal fun copyPlayerLayoutParams(type: String, dest: String, source: String) = """
    new-instance $dest, $type
    invoke-direct {$dest, $source}, $type-><init>($type)V
""".trimIndent()
