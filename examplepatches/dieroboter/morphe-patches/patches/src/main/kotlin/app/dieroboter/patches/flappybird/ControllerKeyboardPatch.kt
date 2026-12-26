package app.dieroboter.patches.flappybird

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * Gamepad A / X / Start, keyboard Space / Enter and D-pad centre / up act as a tap.
 * A key press sends a real tap (down + up) to the Play button's current on-screen
 * position through the game view, so it takes exactly the same path as a finger:
 * it presses Play on the title and game-over screens and flaps during play (the
 * Play button sits far from the in-game tap exclusion zone). The position is read
 * from the button and the camera at press time, so it follows any layout patch.
 */

private val FLAP_KEYS = listOf(96, 99, 108, 62, 66, 160, 23, 19) // A, X, Start, Space, Enter, numpad Enter, D-pad centre, D-pad up

private val IS_FLAP_KEY = buildString {
    appendLine("invoke-virtual {p1}, Landroid/view/KeyEvent;->getRepeatCount()I")
    appendLine("move-result v0")
    appendLine("if-nez v0, :no")
    FLAP_KEYS.forEach { appendLine("const/16 v0, 0x${it.toString(16)}\nif-eq p0, v0, :yes") }
    appendLine(":no\nconst/4 v0, 0x0\nreturn v0\n:yes\nconst/4 v0, 0x1\nreturn v0")
}

// Play button centre in game units, or -1 before the game scene exists.
private fun playButtonCentre(pos: String, size: String) = """
    sget-object v0, Lcom/dotgears/g;->D:Lcom/dotgears/g;
    instance-of v1, v0, $SCENE_CLASS
    if-eqz v1, :none
    check-cast v0, $SCENE_CLASS
    iget-object v0, v0, $SCENE_CLASS->K:Lcom/dotgears/f;
    if-eqz v0, :none
    iget v1, v0, Lcom/dotgears/f;->$pos:I
    iget v2, v0, Lcom/dotgears/f;->$size:I
    shr-int/lit8 v2, v2, 0x1
    add-int/2addr v1, v2
    int-to-float v1, v1
    return v1
    :none
    const/high16 v1, -0x40800000
    return v1
"""

// Game units -> view pixels through the camera bounds, then a down + up tap on the game view.
private val PRESS = """
    invoke-static {}, $SCENE_CLASS->fbxPlayX()F
    move-result v0
    invoke-static {}, $SCENE_CLASS->fbxPlayY()F
    move-result v1
    const/4 v2, 0x0
    cmpl-float v3, v0, v2
    if-ltz v3, :no_button
    cmpl-float v3, v1, v2
    if-gez v3, :have_button
    :no_button
    return-void
    :have_button
    move-object/from16 v3, p0
    iget-object v2, v3, $GAME_ACTIVITY->m:Lorg/andengine/b/a/a;
    iget-object v3, v3, $GAME_ACTIVITY->l:Lorg/andengine/opengl/view/RenderSurfaceView;
    if-eqz v2, :none
    if-eqz v3, :none
    invoke-virtual {v2}, Lorg/andengine/b/a/a;->a()F
    move-result v4
    invoke-virtual {v2}, Lorg/andengine/b/a/a;->b()F
    move-result v5
    invoke-virtual {v2}, Lorg/andengine/b/a/a;->c()F
    move-result v6
    invoke-virtual {v2}, Lorg/andengine/b/a/a;->d()F
    move-result v7
    invoke-virtual {v3}, Landroid/view/View;->getWidth()I
    move-result v8
    if-lez v8, :none
    int-to-float v8, v8
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I
    move-result v9
    if-lez v9, :none
    int-to-float v9, v9
    sub-float/2addr v5, v4
    const/4 v10, 0x0
    cmpl-float v11, v5, v10
    if-lez v11, :none
    sub-float/2addr v7, v6
    cmpl-float v11, v7, v10
    if-lez v11, :none
    sub-float/2addr v0, v4
    div-float/2addr v0, v5
    mul-float/2addr v0, v8
    sub-float/2addr v1, v6
    div-float/2addr v1, v7
    mul-float/2addr v1, v9
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v8
    move-wide v10, v8
    const/4 v12, 0x0
    move v13, v0
    move v14, v1
    const/4 v15, 0x0
    invoke-static/range {v8 .. v15}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;
    move-result-object v4
    invoke-virtual {v3, v4}, Landroid/view/View;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    invoke-virtual {v4}, Landroid/view/MotionEvent;->recycle()V
    const/4 v12, 0x1
    invoke-static/range {v8 .. v15}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;
    move-result-object v4
    invoke-virtual {v3, v4}, Landroid/view/View;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    invoke-virtual {v4}, Landroid/view/MotionEvent;->recycle()V
    :none
    return-void
"""

@Suppress("unused")
val controllerKeyboardPatch = bytecodePatch(
    name = "Controller and keyboard support",
    description = "Gamepad A, X and Start, keyboard Space and Enter, and D-pad centre and up act as a tap: " +
        "they press Play on the menus and flap during play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)

    execute {
        mutableClassDefBy(SCENE_CLASS).apply {
            addSmaliMethod("fbxPlayX", emptyList(), "F", 3, playButtonCentre("b", "d"))
            addSmaliMethod("fbxPlayY", emptyList(), "F", 3, playButtonCentre("c", "e"))
        }
        mutableClassDefBy(GAME_ACTIVITY).apply {
            addSmaliMethod("fbxIsFlapKey", listOf("I", "Landroid/view/KeyEvent;"), "Z", 2, IS_FLAP_KEY)
            addSmaliMethod("fbxPress", emptyList(), "V", 16, PRESS, static = false)
            requireMethod("onKeyDown", "I", "Landroid/view/KeyEvent;").apply {
                // The hook passes p0/p1/p2 as this/keyCode/event; a
                // static method would shift every parameter register.
                if (AccessFlags.STATIC.isSet(accessFlags)) {
                    throw PatchException("GameActivity.onKeyDown is static")
                }
                // The hook writes v0; it must be a local, not p0 (this).
                val paramRegisters = parameterTypes.sumOf {
                    if (it.toString() == "J" || it.toString() == "D") 2 else 1
                } + 1
                if (implementation!!.registerCount - paramRegisters < 1) {
                    throw PatchException("GameActivity.onKeyDown has no scratch local register")
                }
                // The inserted invokes encode p0/p1/p2 in 4 bits (v0..v15).
                if (implementation!!.registerCount > 16) {
                    throw PatchException(
                        "GameActivity.onKeyDown registerCount " +
                            "${implementation!!.registerCount} exceeds 4-bit register encoding"
                    )
                }
                val first = getInstruction(0)
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p1, p2}, $GAME_ACTIVITY->fbxIsFlapKey(ILandroid/view/KeyEvent;)Z
                        move-result v0
                        if-eqz v0, :fbx_other_key
                        invoke-virtual {p0}, $GAME_ACTIVITY->fbxPress()V
                        const/4 v0, 0x1
                        return v0
                    """,
                    ExternalLabel("fbx_other_key", first),
                )
            }
        }
    }
}
