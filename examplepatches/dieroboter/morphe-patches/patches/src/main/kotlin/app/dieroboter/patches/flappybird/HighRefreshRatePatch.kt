package app.dieroboter.patches.flappybird

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.BuilderTryBlock
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.value.ImmutableEncodedValue
import com.android.tools.smali.dexlib2.immutable.value.ImmutableIntEncodedValue

/*
 * 120 Hz rendering with the original 60 Hz game logic.
 *
 * The game advances one fixed logic step per drawn frame, and the engine is
 * capped at 60 fps, so simply raising the cap would double the game speed.
 * Instead the scene update runs the original logic once for every 1/60 s of
 * real time that has accumulated (up to 4 catch-up steps per frame), and every
 * frame redraws the sprite pool at "now":
 *
 *  - every sprite emitted by the game is recorded per pool slot (position,
 *    texture rect, alpha, rotation) by hooks at the top of the two emitters;
 *  - bird, pipes and ground are tagged when they are drawn with the exact
 *    change their next logic step will make (scroll speed, the bird's own
 *    physics run on copies of its fields, including a queued tap), so they
 *    are drawn ahead with no added input latency;
 *  - every other sprite continues its last step's motion; new sprites,
 *    image changes and jumps over 24 units snap instead of blending.
 *
 * Gameplay is identical at any refresh rate (60, 90, 120 Hz): only drawing
 * changes. Works with or without "Adapt to modern displays": the bird's floor
 * is read at runtime from that patch's adaptive field when it is present.
 */

private const val N = 15 // floats per pool slot: x1 y1 x2 y2 u v u2 v2 alpha rot type tx ty tr tagged
private const val STEP = "0x3c888889" // 1/60 s
private const val SIXTY = "0x42700000"
private const val MAX_DT = "0x3dcccccd" // 0.1 s: longer frames don't make the game race to catch up
private const val SNAP = "0x41c00000" // 24 units
private const val MAX_STEPS = 4
private const val C = SPRITE_SCENE

/**
 * Adds a public static volatile field, unless one with that name exists.
 * The buffer fields are cleared by fbxReset on the UI thread and swapped
 * on the GL thread, so their writes need cross-thread visibility.
 */
private fun MutableClass.addVolatileStaticField(
    name: String,
    type: String,
    initial: ImmutableEncodedValue? = null,
) {
    if (staticFields.any { it.name == name }) return
    staticFields.add(
        MutableField(
            ImmutableField(
                this.type,
                name,
                type,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or
                    AccessFlags.VOLATILE.value,
                initial,
                emptySet(),
                emptySet(),
            ),
        ),
    )
}

private fun recordMethod(nParams: Int, rotated: Boolean): String = buildString {
    appendLine("sget-object v1, $C->fbxCur:[F")
    appendLine("if-eqz v1, :end")
    // Bounds-check the slot index before multiplying: c * 15 could
    // overflow into a small non-negative offset and pass a check done
    // after the multiply. c < length / 15 is exactly the old accepted
    // set (offset c * 15 <= length - 15).
    appendLine("sget v0, $C->c:I")
    appendLine("if-ltz v0, :end")
    appendLine("array-length v2, v1")
    appendLine("div-int/lit8 v2, v2, ${hex(N)}")
    appendLine("if-ge v0, v2, :end")
    appendLine("mul-int/lit8 v0, v0, ${hex(N)}")
    for (k in 0 until N) {
        when {
            k < 4 -> appendLine("int-to-float v2, p$k\naput v2, v1, v0")
            k < nParams -> appendLine("aput p$k, v1, v0")
            k == 9 -> appendLine("const/4 v2, 0x0\naput v2, v1, v0")
            k == 10 -> appendLine("const/high16 v2, ${if (rotated) "0x3f800000" else "0x0"}\naput v2, v1, v0")
            else -> appendLine("sget v2, $C->${listOf("fbxTx", "fbxTy", "fbxTr", "fbxTagged")[k - 11]}:F\naput v2, v1, v0")
        }
        appendLine("add-int/lit8 v0, v0, 0x1")
    }
    appendLine(":end")
    appendLine("return-void")
}

// Float versions of the two emitters, used to redraw a recorded slot.
private val EMIT9 = """
    sget-object v0, $C->a:[Lorg/andengine/c/d/a;
    if-eqz v0, :done
    sget v1, $C->c:I
    if-ltz v1, :done
    array-length v9, v0
    if-ge v1, v9, :done
    aget-object v0, v0, v1
    if-eqz v0, :done
    move/from16 v1, p0
    move/from16 v2, p1
    move/from16 v3, p2
    move/from16 v4, p3
    move/from16 v5, p4
    move/from16 v6, p5
    move/from16 v7, p6
    move/from16 v8, p7
    invoke-virtual/range {v0 .. v8}, Lorg/andengine/c/d/a;->b(FFFFFFFF)V
    move/from16 v1, p8
    invoke-virtual {v0, v1}, Lorg/andengine/c/d/a;->b(F)V
    const/4 v1, 0x1
    invoke-virtual {v0, v1}, Lorg/andengine/c/d/a;->a(Z)V
    sget v1, $C->c:I
    add-int/lit8 v1, v1, 0x1
    sput v1, $C->c:I
    :done
    return-void
"""

private val EMIT10 = buildString {
    // Corners rotated about the centre (same math as the stock emitter), as offsets from (x1, y1).
    appendLine("sget-object v1, $C->a:[Lorg/andengine/c/d/a;")
    appendLine("if-eqz v1, :done")
    appendLine("sget v2, $C->c:I")
    appendLine("if-ltz v2, :done")
    appendLine("array-length v0, v1")
    appendLine("if-ge v2, v0, :done")
    appendLine("aget-object v1, v1, v2")
    appendLine("if-eqz v1, :done")
    appendLine("add-float v8, p0, p2")
    appendLine("const/high16 v7, 0x3f000000")
    appendLine("mul-float/2addr v8, v7")
    appendLine("add-float v9, p1, p3")
    appendLine("mul-float/2addr v9, v7")
    val corners = listOf(Triple("p0", "p1", 10), Triple("p0", "p3", 12), Triple("p2", "p1", 14), Triple("p2", "p3", 16))
    for ((px, py, dst) in corners) {
        appendLine("move/from16 v2, $px")
        appendLine("move/from16 v3, $py")
        appendLine("move v4, v8")
        appendLine("move v5, v9")
        appendLine("move/from16 v6, p9")
        appendLine("invoke-static {v2, v3, v4, v5, v6}, Lcom/dotgears/j;->a(FFFFF)V")
        appendLine("sget v2, Lcom/dotgears/j;->A:F")
        appendLine("sub-float v$dst, v2, p0")
        appendLine("sget v2, Lcom/dotgears/j;->B:F")
        appendLine("sub-float v${dst + 1}, v2, p1")
    }
    for (k in 0..7) appendLine("move/from16 v${k + 2}, p$k")
    appendLine("invoke-virtual/range {v1 .. v17}, Lorg/andengine/c/d/a;->a(FFFFFFFFFFFFFFFF)V")
    appendLine("move/from16 v0, p8")
    appendLine("invoke-virtual {v1, v0}, Lorg/andengine/c/d/a;->b(F)V")
    appendLine("const/4 v0, 0x1")
    appendLine("invoke-virtual {v1, v0}, Lorg/andengine/c/d/a;->a(Z)V")
    appendLine("sget v0, $C->c:I")
    appendLine("add-int/lit8 v0, v0, 0x1")
    appendLine("sput v0, $C->c:I")
    appendLine(":done")
    appendLine("return-void")
}

// Redraws every recorded slot at fraction p0 of the next logic step.
// v0 i, v1 n, v2 cur, v3 prev, v4 base, v6/v7 tmp, v8 prevN, v9 idx, v10..v19 emitter args.
private val PREDICT = buildString {
    appendLine("sget-object v2, $C->fbxCur:[F")
    appendLine("if-nez v2, :have")
    appendLine("return-void")
    appendLine(":have")
    appendLine("sget-object v3, $C->fbxPrev:[F")
    appendLine("sget v1, $C->fbxCurN:I")
    appendLine("sget v8, $C->fbxPrevN:I")
    // The emitters index the pool by slot; never trust a count past
    // the pool or either record buffer, even though END and BEGIN
    // already clamp (defense if state is ever stale). No pool, no
    // redraw: the emitters would dereference it per slot. v6 is free
    // here; the loop reuses it as tmp.
    appendLine("sget-object v6, $C->a:[Lorg/andengine/c/d/a;")
    appendLine("if-nez v6, :have_pool")
    appendLine("return-void")
    appendLine(":have_pool")
    appendLine("array-length v6, v6")
    appendLine("if-le v1, v6, :pool_ok")
    appendLine("move v1, v6")
    appendLine(":pool_ok")
    appendLine("array-length v6, v2")
    appendLine("div-int/lit8 v6, v6, 0xf")
    appendLine("if-le v1, v6, :cur_ok")
    appendLine("move v1, v6")
    appendLine(":cur_ok")
    appendLine("if-eqz v3, :prev_ok")
    appendLine("array-length v6, v3")
    appendLine("div-int/lit8 v6, v6, 0xf")
    appendLine("if-le v8, v6, :prev_ok")
    appendLine("move v8, v6")
    appendLine(":prev_ok")
    appendLine("const/4 v0, 0x0")
    appendLine("sput v0, $C->c:I")
    appendLine(":loop")
    appendLine("if-ge v0, v1, :done")
    appendLine("mul-int/lit8 v4, v0, ${hex(N)}")
    for (k in 0 until 10) appendLine("add-int/lit8 v9, v4, ${hex(k)}\naget v${10 + k}, v2, v9")
    // tagged: bird / pipes / ground get their exact next-step change
    appendLine("add-int/lit8 v9, v4, 0xe\naget v6, v2, v9\nconst/4 v7, 0x0\ncmpl-float v6, v6, v7\nif-lez v6, :untagged")
    for ((k, tag) in listOf(0 to 11, 2 to 11, 1 to 12, 3 to 12, 9 to 13)) {
        appendLine("add-int/lit8 v9, v4, ${hex(tag)}\naget v6, v2, v9\nmul-float v6, v6, p0\nadd-float v${10 + k}, v${10 + k}, v6")
    }
    appendLine("goto :emit")
    appendLine(":untagged")
    appendLine("if-eqz v3, :emit")
    appendLine("if-ge v0, v8, :emit")
    for (k in listOf(10, 4, 5, 6, 7)) { // same kind of sprite with the same image as last step?
        appendLine("add-int/lit8 v9, v4, ${hex(k)}\naget v6, v2, v9\naget v7, v3, v9\ncmpl-float v6, v6, v7\nif-nez v6, :emit")
    }
    for (k in 0..3) { // no teleports
        appendLine("add-int/lit8 v9, v4, ${hex(k)}\naget v6, v2, v9\naget v7, v3, v9\nsub-float v6, v6, v7")
        appendLine("invoke-static {v6}, Ljava/lang/Math;->abs(F)F\nmove-result v6\nconst v7, $SNAP\ncmpg-float v6, v6, v7\nif-gtz v6, :emit")
    }
    for (k in listOf(0, 1, 2, 3, 8, 9)) {
        appendLine("add-int/lit8 v9, v4, ${hex(k)}\naget v6, v2, v9\naget v7, v3, v9\nsub-float v6, v6, v7\nmul-float v6, v6, p0\nadd-float v${10 + k}, v${10 + k}, v6")
    }
    appendLine("const/4 v6, 0x0\ncmpl-float v7, v18, v6\nif-gez v7, :alpha_lo\nmove/from16 v18, v6\n:alpha_lo")
    appendLine("const/high16 v6, 0x3f800000\ncmpl-float v7, v18, v6\nif-lez v7, :emit\nmove/from16 v18, v6")
    appendLine(":emit")
    appendLine("add-int/lit8 v9, v4, 0xa\naget v6, v2, v9\nconst/4 v7, 0x0\ncmpl-float v6, v6, v7\nif-nez v6, :rot")
    appendLine("invoke-static/range {v10 .. v18}, $C->fbxEmit9(FFFFFFFFF)V")
    appendLine("goto :next")
    appendLine(":rot")
    appendLine("invoke-static/range {v10 .. v19}, $C->fbxEmit10(FFFFFFFFFF)V")
    appendLine(":next")
    appendLine("add-int/lit8 v0, v0, 0x1")
    appendLine("goto :loop")
    appendLine(":done")
    appendLine("return-void")
}

// Real time -> number of fixed 60 Hz logic steps to run this frame.
private val TICK = """
    sget v0, $C->fbxAcc:F
    const/4 v3, 0x0
    cmpl-float v2, v0, v3
    if-gez v2, :acc_ok
    const/4 v0, 0x0
    :acc_ok
    move v1, p0
    const/4 v3, 0x0
    cmpl-float v2, v1, v3
    if-gez v2, :dt_ok
    const/4 v1, 0x0
    :dt_ok
    const v3, $MAX_DT
    cmpl-float v2, v1, v3
    if-lez v2, :clamped
    move v1, v3
    :clamped
    add-float/2addr v0, v1
    const/4 v3, 0x0
    const v1, $STEP
    :steps
    cmpl-float v2, v0, v1
    if-ltz v2, :out
    sub-float/2addr v0, v1
    add-int/lit8 v3, v3, 0x1
    const/4 v2, $MAX_STEPS
    if-lt v3, v2, :steps
    cmpl-float v2, v0, v1
    if-ltz v2, :out
    const/4 v0, 0x0
    :out
    sput v0, $C->fbxAcc:F
    return v3
"""

// Before a logic step: current record becomes previous (buffers sized
// from the sprite pool). Buffer references are kept in locals across the
// swap instead of re-reading the statics, so a UI-thread fbxReset
// nulling them mid-swap cannot put null or a mismatched size into the
// count clamp; fbxPrevN is clamped against the buffer it now indexes
// (the old fbxCur, in v0) and against going negative.
private val BEGIN = """
    sget-object v0, $C->fbxCur:[F
    if-nez v0, :have_cur
    sget-object v0, $C->a:[Lorg/andengine/c/d/a;
    if-nez v0, :alloc
    return-void
    :alloc
    array-length v0, v0
    mul-int/lit8 v0, v0, ${hex(N)}
    new-array v0, v0, [F
    sput-object v0, $C->fbxCur:[F
    array-length v1, v0
    new-array v1, v1, [F
    sput-object v1, $C->fbxPrev:[F
    :have_cur
    sget-object v1, $C->fbxPrev:[F
    if-nez v1, :swap
    array-length v1, v0
    new-array v1, v1, [F
    :swap
    sput-object v0, $C->fbxPrev:[F
    sput-object v1, $C->fbxCur:[F
    sget v1, $C->fbxCurN:I
    if-gez v1, :nonneg
    const/4 v1, 0x0
    :nonneg
    if-eqz v0, :store
    array-length v0, v0
    div-int/lit8 v0, v0, 0xf
    if-le v1, v0, :store
    move v1, v0
    :store
    sput v1, $C->fbxPrevN:I
    return-void
"""

// Record the sprite count, clamped to the pool size and to the record
// buffer capacity: PREDICT and the emitters index the pool and the record
// buffers by it, so a count past either (recordMethod already drops those
// sprites) must not survive. The buffer clamp matters if the pool was
// recreated larger than the buffers BEGIN allocated.
private val END = """
    sget v0, $C->c:I
    sget-object v1, $C->a:[Lorg/andengine/c/d/a;
    if-eqz v1, :buffer
    array-length v1, v1
    if-le v0, v1, :buffer
    move v0, v1
    :buffer
    sget-object v1, $C->fbxCur:[F
    if-eqz v1, :store
    array-length v1, v1
    div-int/lit8 v1, v1, 0xf
    if-le v0, v1, :store
    move v0, v1
    :store
    if-gez v0, :nonneg
    const/4 v0, 0x0
    :nonneg
    sput v0, $C->fbxCurN:I
    return-void
"""

private val POST = """
    sget v0, $C->fbxAcc:F
    const v1, $SIXTY
    mul-float/2addr v0, v1
    invoke-static {v0}, $C->fbxPredict(F)V
    return-void
"""

private val TAG_CLEAR = """
    const/4 v0, 0x0
    sput v0, $C->fbxTx:F
    sput v0, $C->fbxTy:F
    sput v0, $C->fbxTr:F
    sput v0, $C->fbxTagged:F
    return-void
"""

// The fbx* state is static, so it survives GameActivity being finished and
// relaunched in the same process. Clear it on every onCreate, or the first
// frames of the new session predict and interpolate from the previous
// session's records. The buffers are nulled too, so BEGIN reallocates
// them against the current pool instead of reusing a stale size.
private val RESET = """
    const/4 v0, 0x0
    sput v0, $C->fbxCurN:I
    sput v0, $C->fbxPrevN:I
    sput v0, $C->fbxSteps:I
    sput v0, $C->fbxAcc:F
    sput v0, $C->fbxTx:F
    sput v0, $C->fbxTy:F
    sput v0, $C->fbxTr:F
    sput v0, $C->fbxTagged:F
    sput-boolean v0, $C->fbxTap:Z
    sput-object v0, $C->fbxCur:[F
    sput-object v0, $C->fbxPrev:[F
    return-void
"""

// Scroll tags. Pipes only move while playing (not while the bird hovers); the ground always moves.
private fun scrollTag(pipes: Boolean) = buildString {
    appendLine("const/4 v0, 0x0")
    if (pipes) {
        appendLine("iget-object v1, p0, $SCENE_CLASS->J:$BIRD_CLASS")
        appendLine("if-eqz v1, :set")
        appendLine("iget-boolean v1, v1, $BIRD_CLASS->w:Z")
        appendLine("if-nez v1, :set")
    }
    appendLine("iget v0, p0, $SCENE_CLASS->ao:I")
    appendLine("neg-int v0, v0")
    appendLine("int-to-float v0, v0")
    appendLine(":set")
    appendLine("sput v0, $C->fbxTx:F")
    appendLine("const/4 v0, 0x0")
    appendLine("sput v0, $C->fbxTy:F")
    appendLine("sput v0, $C->fbxTr:F")
    appendLine("const/high16 v0, 0x3f800000")
    appendLine("sput v0, $C->fbxTagged:F")
    appendLine("return-void")
}

// Floor the bird can't fall below: the widescreen patch's adaptive field if present, else stock 400.
private val GROUND_Y = """
    sget-boolean v0, $BIRD_CLASS->fbxFloorLooked:Z
    if-nez v0, :lookup_done
    const/4 v0, 0x1
    sput-boolean v0, $BIRD_CLASS->fbxFloorLooked:Z
    const-class v0, $GAME_ACTIVITY
    invoke-virtual {v0}, Ljava/lang/Class;->getFields()[Ljava/lang/reflect/Field;
    move-result-object v0
    array-length v1, v0
    const/4 v2, 0x0
    :scan
    if-ge v2, v1, :lookup_done
    aget-object v3, v0, v2
    invoke-virtual {v3}, Ljava/lang/reflect/Field;->getName()Ljava/lang/String;
    move-result-object v4
    const-string/jumbo v5, "adaptiveHeightMinus112"
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v4
    if-eqz v4, :next
    sput-object v3, $BIRD_CLASS->fbxFloorField:Ljava/lang/reflect/Field;
    goto :lookup_done
    :next
    add-int/lit8 v2, v2, 0x1
    goto :scan
    :lookup_done
    sget-object v0, $BIRD_CLASS->fbxFloorField:Ljava/lang/reflect/Field;
    if-eqz v0, :stock
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Ljava/lang/reflect/Field;->getInt(Ljava/lang/Object;)I
    move-result v0
    return v0
    :stock
    const/16 v0, 0x190
    return v0
"""

// The bird's next physics step, run on copies of its fields (same rules as its update method).
// The rotation lower clamp uses cmpl-float so a NaN rotation (cmpl returns
// -1) falls into the clamp instead of passing through unclamped. The
// velocity cap uses cmpg-float first (NaN returns +1, like over-cap),
// then cmpl-float to tell NaN (not > cap) from a real over-cap value:
// NaN velocity becomes 0, over-cap clamps to the cap.
private val BIRD_TAG = """
    const/4 v0, 0x0
    sput v0, $C->fbxTx:F
    const/high16 v0, 0x3f800000
    sput v0, $C->fbxTagged:F
    iget-boolean v0, p0, $BIRD_CLASS->w:Z
    if-eqz v0, :physics
    iget v0, p0, $BIRD_CLASS->x:I
    add-int/lit8 v0, v0, 0x8
    const/16 v1, 0x168
    if-ne v0, v1, :bob_ok
    const/4 v0, 0x0
    :bob_ok
    int-to-float v0, v0
    invoke-static {v0}, Lcom/dotgears/j;->b(F)F
    move-result v0
    const/high16 v1, 0x40800000
    mul-float/2addr v0, v1
    iget v1, p0, $BIRD_CLASS->y:F
    sub-float/2addr v0, v1
    sput v0, $C->fbxTy:F
    const/4 v0, 0x0
    sput v0, $C->fbxTr:F
    return-void
    :physics
    iget v0, p0, $BIRD_CLASS->t:F
    iget v1, p0, $BIRD_CLASS->u:F
    iget v2, p0, $BIRD_CLASS->r:F
    sget-boolean v3, $C->fbxTap:Z
    if-eqz v3, :no_tap
    iget-boolean v3, p0, $BIRD_CLASS->v:Z
    if-nez v3, :no_tap
    iget v3, p0, $BIRD_CLASS->c:I
    if-ltz v3, :no_tap
    const/high16 v0, -0x3f600000
    const v1, 0x3e99999a
    const/high16 v2, -0x3ee00000
    :no_tap
    add-float/2addr v0, v1
    const/high16 v1, 0x41000000
    cmpg-float v3, v0, v1
    if-lez v3, :t_ok
    cmpl-float v3, v0, v1
    if-gtz v3, :t_cap
    const/4 v0, 0x0
    goto :t_ok
    :t_cap
    move v0, v1
    :t_ok
    iget v4, p0, $BIRD_CLASS->c:I
    int-to-float v5, v4
    add-float/2addr v5, v0
    float-to-int v5, v5
    invoke-static {}, $BIRD_CLASS->fbxFloorY()I
    move-result v6
    iget v3, p0, $BIRD_CLASS->f:I
    sub-int/2addr v6, v3
    if-le v5, v6, :y_ok
    move v5, v6
    :y_ok
    sub-int/2addr v5, v4
    int-to-float v5, v5
    sput v5, $C->fbxTy:F
    iget v6, p0, $BIRD_CLASS->q:F
    add-float v7, v6, v2
    const/high16 v1, -0x3e600000
    cmpl-float v3, v7, v1
    if-gez v3, :r_lo
    move v7, v1
    :r_lo
    const/high16 v1, 0x42b40000
    cmpl-float v3, v7, v1
    if-lez v3, :r_hi
    move v7, v1
    :r_hi
    sub-float/2addr v7, v6
    sput v7, $C->fbxTr:F
    return-void
"""

// Ask the display for 120 Hz. preferredRefreshRate was added in API 21
// (deprecated in API 23 in favor of preferredDisplayModeId) and the
// patched manifest declares minSdk 14, so the field write is guarded;
// below API 21 the display simply keeps its default rate. A fresh helper
// method, so the forward branch label assembles as written.
private val REFRESH_RATE = """
    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v1, 0x15
    if-lt v0, v1, :done
    invoke-virtual {p0}, $GAME_ACTIVITY->getWindow()Landroid/view/Window;
    move-result-object v0
    invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
    move-result-object v1
    const/high16 v2, 0x42f00000
    iput v2, v1, Landroid/view/WindowManager${'$'}LayoutParams;->preferredRefreshRate:F
    invoke-virtual {v0, v1}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
    :done
    return-void
"""

private fun hex(v: Int) = "0x" + v.toString(16)

/**
 * Tags the draw call at [index] replace-in-place: the tag call takes the
 * draw's slot (so any branch label targeting the draw lands on the tag,
 * not past it), then the original draw and the tag clear follow. The
 * original invoke is rebuilt from its register operands; both the
 * five-register and range forms occur at the tagged draws.
 */
private fun MutableMethod.tagDrawCall(index: Int, tagCall: String) {
    // The tag call encodes p0 in 4 bits (v0..v15). p0 is not the last
    // parameter, so check its actual index, not registerCount: a method
    // with registerCount 17 and one argument has p0 at v15, which fits.
    if (AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("Tagged draw host $definingClass->$name is static; p0 is not this")
    }
    val paramRegisters = parameterTypes.sumOf {
        if (it.toString() == "J" || it.toString() == "D") 2 else 1
    } + 1
    if (implementation!!.registerCount - paramRegisters > 15) {
        throw PatchException(
            "Tagged draw host $definingClass->$name p0 at v" +
                "${implementation!!.registerCount - paramRegisters} exceeds 4-bit register encoding"
        )
    }
    val draw = getInstruction(index)
    // The reconstruction below hardcodes invoke-virtual; refuse any other
    // invoke kind so the re-emitted call cannot diverge from the original.
    if (draw.opcode != Opcode.INVOKE_VIRTUAL &&
        draw.opcode != Opcode.INVOKE_VIRTUAL_RANGE
    ) {
        throw PatchException("Tagged draw at $index is not invoke-virtual: ${draw.opcode}")
    }
    val original = when (draw) {
        is FiveRegisterInstruction -> {
            val registers = listOf(draw.registerC, draw.registerD, draw.registerE, draw.registerF, draw.registerG)
                .take(draw.registerCount)
                .joinToString(", ") { "v$it" }
            "invoke-virtual {$registers}, ${draw.refString()}"
        }
        is RegisterRangeInstruction ->
            "invoke-virtual/range {v${draw.startRegister} .. v${draw.startRegister + draw.registerCount - 1}}, ${draw.refString()}"
        else -> throw PatchException("Tagged draw at $index is not an invoke: ${draw.opcode}")
    }
    replaceInstruction(index, tagCall)
    addInstructions(
        index + 1,
        """
            $original
            invoke-static {}, $C->fbxTagClear()V
        """,
    )
}


/**
 * Path-sensitive liveness: [register] must be dead at [from], meaning no
 * path starting there reads it before a clean overwrite. Branch, switch,
 * and exception-handler edges are followed; a throwing write does not
 * kill the register on the handler path, since the assignment never
 * took effect there.
 */
internal fun MutableMethod.requireRegisterDeadOnAllPaths(
    register: Int,
    from: Int,
    where: String,
) {
    val instrs = implementation!!.instructions
    val edges = mutableMapOf<Int, MutableList<Int>>()
    instrs.forEachIndexed { index, insn ->
        if (insn is BuilderOffsetInstruction) {
            val target = insn.target.location.instruction
            if (target is BuilderSwitchPayload) {
                target.switchElements.forEach { element ->
                    edges.getOrPut(index) { mutableListOf() } +=
                        element.target.location.index
                }
            } else if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                edges.getOrPut(index) { mutableListOf() } +=
                    insn.target.location.index
            }
        }
    }
    val handlers = implementation!!.tryBlocks.flatMap { block ->
        block.exceptionHandlers.map {
            Triple(
                block.start.location.index,
                block.end.location.index,
                it.handler.location.index,
            )
        }
    }
    val visited = mutableSetOf<Int>()
    val queue = ArrayDeque<Int>()
    queue.add(from)
    while (queue.isNotEmpty()) {
        val i = queue.removeFirst()
        if (i !in instrs.indices || !visited.add(i)) continue
        val insn = instrs[i]
        val wide = insn.opcode.setsWideRegister() ||
            insn.opcode.name.contains("WIDE") ||
            insn.opcode.name.contains("LONG") ||
            insn.opcode.name.contains("DOUBLE")
        fun withWideHigh(list: List<Int>) =
            if (wide) list + list.map { it + 1 } else list
        val regs = when (insn) {
            is ThreeRegisterInstruction -> withWideHigh(
                listOf(insn.registerA, insn.registerB, insn.registerC)
            )
            is TwoRegisterInstruction ->
                withWideHigh(listOf(insn.registerA, insn.registerB))
            is OneRegisterInstruction -> withWideHigh(listOf(insn.registerA))
            is FiveRegisterInstruction -> listOf(
                insn.registerC, insn.registerD, insn.registerE,
                insn.registerF, insn.registerG,
            ).take(insn.registerCount)
            is RegisterRangeInstruction ->
                (insn.startRegister until
                    insn.startRegister + insn.registerCount).toList()
            else -> emptyList()
        }
        if (register in regs) {
            val sources = when (insn) {
                is ThreeRegisterInstruction ->
                    withWideHigh(listOf(insn.registerB, insn.registerC))
                is TwoRegisterInstruction -> withWideHigh(
                    if (insn.opcode.name.endsWith("_2ADDR")) {
                        listOf(insn.registerA, insn.registerB)
                    } else {
                        listOf(insn.registerB)
                    }
                )
                else -> emptyList()
            }
            val regA = (insn as? OneRegisterInstruction)?.registerA
            val writesFirst = ((insn.opcode.setsRegister() &&
                regA == register) ||
                (insn.opcode.setsWideRegister() &&
                    (regA == register || regA == register - 1))) &&
                register !in sources
            if (!writesFirst) {
                throw PatchException(
                    "Scratch v$register is live in $where"
                )
            }
            if (insn.opcode.canThrow()) {
                handlers.forEach { (start, end, handler) ->
                    if (i in start until end) queue.add(handler)
                }
            }
            continue
        }
        if (insn.opcode.name.startsWith("RETURN")) continue
        if (insn.opcode.name != "THROW") {
            if (!insn.opcode.name.startsWith("GOTO")) queue.add(i + 1)
            queue.addAll(edges[i].orEmpty())
        }
        handlers.forEach { (start, end, handler) ->
            if (i in start until end) queue.add(handler)
        }
    }
}

@Suppress("unused")
val highRefreshRatePatch = bytecodePatch(
    name = "120 Hz rendering",
    description = "Draws at the display's refresh rate (up to 120 Hz) while the game logic keeps running at its " +
        "original fixed 60 steps per second of real time, so gameplay is identical at 60, 90 or 120 Hz. Bird, " +
        "pipes and ground are drawn at an exact prediction of their next logic step (no added input delay); " +
        "menus, the score panel and fades continue their motion between steps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)

    execute {
        // ---- sprite-pool scene: recording, prediction, fixed-step loop ----
        val scene = mutableClassDefBy(C)
        listOf("fbxCur", "fbxPrev").forEach { scene.addVolatileStaticField(it, "[F") }
        listOf("fbxCurN", "fbxPrevN").forEach { scene.addVolatileStaticField(it, "I", ImmutableIntEncodedValue(0)) }
        scene.addStaticField("fbxSteps", "I", ImmutableIntEncodedValue(0))
        listOf("fbxAcc", "fbxTx", "fbxTy", "fbxTr", "fbxTagged").forEach { scene.addStaticField(it, "F") }
        scene.addStaticField("fbxTap", "Z")

        val f9 = listOf("I", "I", "I", "I", "F", "F", "F", "F", "F")
        val f10 = f9 + "F"
        scene.addSmaliMethod("fbxRec9", f9, "V", 3, recordMethod(9, rotated = false))
        scene.addSmaliMethod("fbxRec10", f10, "V", 3, recordMethod(10, rotated = true))
        scene.addSmaliMethod("fbxEmit9", List(9) { "F" }, "V", 10, EMIT9)
        scene.addSmaliMethod("fbxEmit10", List(10) { "F" }, "V", 18, EMIT10)
        scene.addSmaliMethod("fbxPredict", listOf("F"), "V", 22, PREDICT)
        scene.addSmaliMethod("fbxTick", listOf("F"), "I", 4, TICK)
        scene.addSmaliMethod("fbxBegin", emptyList(), "V", 2, BEGIN)
        scene.addSmaliMethod("fbxEnd", emptyList(), "V", 2, END)
        scene.addSmaliMethod("fbxPost", emptyList(), "V", 2, POST)
        scene.addSmaliMethod("fbxTagClear", emptyList(), "V", 1, TAG_CLEAR)
        scene.addSmaliMethod("fbxReset", emptyList(), "V", 1, RESET)

        // Record every sprite the game emits. The range invokes pass
        // p0 as the first recorded value, which only holds if c->a is
        // static (p0 is then the first parameter, not this).
        scene.requireMethod("a", *f9.toTypedArray()).apply {
            if (!AccessFlags.STATIC.isSet(accessFlags)) {
                throw PatchException("Sprite emit a(IIIIFFFFF) is not static")
            }
            addInstructions(0, "invoke-static/range {p0 .. p8}, $C->fbxRec9(IIIIFFFFF)V")
        }
        scene.requireMethod("a", *f10.toTypedArray()).apply {
            if (!AccessFlags.STATIC.isSet(accessFlags)) {
                throw PatchException("Sprite emit a(IIIIFFFFFF) is not static")
            }
            addInstructions(0, "invoke-static/range {p0 .. p9}, $C->fbxRec10(IIIIFFFFFF)V")
        }

        // Mirror the queued-tap flag (scene field h) into a static the bird
        // prediction can read. Scan every class, not just the scene: a
        // writer anywhere else would leave fbxTap stale.
        var tapSites = 0
        val tapClasses = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { classDef ->
            val writes = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.IPUT_BOOLEAN && insn.refString() == "$C->h:Z"
                } == true
            }
            if (writes) tapClasses.add(classDef)
        }
        tapClasses.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val sites = impl.instructions.withIndex()
                    .filter { (_, insn) -> insn.opcode == Opcode.IPUT_BOOLEAN && insn.refString() == "$C->h:Z" }
                    .map { it.index }
                sites.reversed().forEach { i ->
                    val reg = method.getInstruction<TwoRegisterInstruction>(i).registerA
                    method.addInstructions(i + 1, "sput-boolean v$reg, $C->fbxTap:Z")
                    tapSites++
                }
            }
        }
        if (tapSites == 0) throw PatchException("No queued-tap (scene field h) writers found")

        // Scene update: run 0..4 fixed logic steps, then redraw at the current time.
        //   a(F): super.a(F); [tick -> steps; loop { begin; <original body>; end }; post]
        scene.requireMethod("a", "F").apply {
            // The step loop below uses v0 and v1 as scratch. v1 is live
            // across the super call (the body's const/4 v1, 0), so the loop
            // header restores it each step; v0 is rewritten by the body
            // before any read. Both must be locals, not parameters.
            val paramRegisters = parameterTypes.sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            } + 1
            if (implementation!!.registerCount - paramRegisters < 2) {
                throw PatchException("Scene update has insufficient local scratch registers")
            }
            // invoke-static {p1} below encodes p1 in 4 bits; p1 is the
            // last register only in a non-static method.
            if (AccessFlags.STATIC.isSet(accessFlags) ||
                implementation!!.registerCount > 16
            ) {
                throw PatchException("Scene update register layout exceeds 4-bit encoding")
            }
            val superCall = requireFirstIndex {
                it.opcode == Opcode.INVOKE_SUPER && it.refString() == "Lorg/andengine/c/b/e;->a(F)V"
            }
            // The step loop overwrites v0 (move-result) right after
            // the super call; the original body must not read v0
            // before rewriting it on any path.
            requireRegisterDeadOnAllPaths(0, superCall + 1, "scene update")
            val returns = allIndices { it.opcode == Opcode.RETURN_VOID }
            if (returns.size != 1) throw PatchException("Expected one return in the scene update, found ${returns.size}")
            // the body's own v1 = 0 initialisation sits before the super call; restore it each step
            val v1Init = getInstruction(0)
            if (v1Init.opcode != Opcode.CONST_4 ||
                (v1Init as OneRegisterInstruction).registerA != 1 ||
                (v1Init as NarrowLiteralInstruction).narrowLiteral != 0
            ) {
                throw PatchException("Unexpected scene update shape")
            }
            // end of body: record the sprite count, then back to the step check
            val ret = returns.single()
            replaceInstruction(ret, "invoke-static {}, $C->fbxEnd()V")
            val bodyStart = getInstruction(superCall + 1)
            // Tail first, so the head's forward branch targets it through an
            // ExternalLabel: in-text labels in a block inserted into an
            // existing method have assembled to wrong targets before (see
            // WidescreenPatch's onCreate window block).
            addInstructions(
                superCall + 1,
                """
                    invoke-static {}, $C->fbxPost()V
                    return-void
                """,
            )
            val postStart = getInstruction(superCall + 1)
            addInstructionsWithLabels(
                superCall + 1,
                """
                    invoke-static {p1}, $C->fbxTick(F)I
                    move-result v0
                    sput v0, $C->fbxSteps:I
                    sget v0, $C->fbxSteps:I
                    if-lez v0, :fbx_post
                    add-int/lit8 v0, v0, -0x1
                    sput v0, $C->fbxSteps:I
                    const/4 v1, 0x0
                    invoke-static {}, $C->fbxBegin()V
                    goto :fbx_body
                """,
                ExternalLabel("fbx_body", bodyStart),
                ExternalLabel("fbx_post", postStart),
            )
            val check = getInstruction(superCall + 4) // "sget v0, fbxSteps" at :fbx_check
            if (check.refString() != "$C->fbxSteps:I") throw PatchException("Step-loop header misplaced")
            val end = allIndices { it.refString() == "$C->fbxEnd()V" }.single()
            addInstructionsWithLabels(end + 1, "goto :fbx_check", ExternalLabel("fbx_check", check))
        }

        // ---- scroll tags on the pipe and ground draws ----
        val game = mutableClassDefBy(SCENE_CLASS)
        game.addSmaliMethod("fbxTagPipe", listOf(SCENE_CLASS), "V", 2, scrollTag(pipes = true))
        game.addSmaliMethod("fbxTagGround", listOf(SCENE_CLASS), "V", 2, scrollTag(pipes = false))
        game.requireMethod("b", "F").apply {
            // Branch and handler targets, for the atlasField merge check:
            // switch edges are keyed by the switch instruction, not its
            // payload, and fill-array-data is not a branch.
            val mergeTargets = mutableListOf<Int>()
            implementation!!.instructions.forEach { insn ->
                if (insn is BuilderOffsetInstruction) {
                    when (val targetInsn = insn.target.location.instruction) {
                        is BuilderSwitchPayload -> targetInsn.switchElements.forEach {
                            mergeTargets += it.target.location.index
                        }
                        else -> if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                            mergeTargets += insn.target.location.index
                        }
                    }
                }
            }
            implementation!!.tryBlocks.forEach { tryBlock ->
                (tryBlock as? BuilderTryBlock)?.exceptionHandlers?.forEach { handler ->
                    mergeTargets += handler.handler.location.index
                }
            }
            val draw = "$SCENE_CLASS->a(Lcom/dotgears/i;IIF)V"
            // a draw's atlas entry comes from the nearest earlier iget-object into its first argument register
            fun atlasField(callIndex: Int): String? {
                val callInsn = getInstruction(callIndex) as? FiveRegisterInstruction
                    ?: throw PatchException(
                        "Scene draw at $callIndex is not a five-register invoke"
                    )
                val reg = callInsn.registerD
                for (j in callIndex - 1 downTo maxOf(0, callIndex - 12)) {
                    val insn = getInstruction(j)
                    // Stop at the first write to reg: anything older is stale.
                    val regA = (insn as? OneRegisterInstruction)?.registerA
                    if ((insn.opcode.setsRegister() && regA == reg) ||
                        (insn.opcode.setsWideRegister() && regA != null && regA + 1 == reg)
                    ) {
                        if (insn.opcode != Opcode.IGET_OBJECT) return null
                        // A branch or handler merging between the load and
                        // the draw could reach it with a different value
                        // in reg; treat the load as unknown (untagged).
                        if (mergeTargets.any { it in j + 1..callIndex }) return null
                        return insn.refString()
                    }
                }
                return null
            }
            val draws = allIndices { it.opcode == Opcode.INVOKE_VIRTUAL && it.refString() == draw }
            val tagged = draws.mapNotNull { i ->
                when (atlasField(i)) {
                    "$SCENE_CLASS->Y:Lcom/dotgears/i;", "$SCENE_CLASS->Z:Lcom/dotgears/i;" -> i to "fbxTagPipe"
                    "$SCENE_CLASS->X:Lcom/dotgears/i;" -> i to "fbxTagGround"
                    else -> null
                }
            }
            if (tagged.count { it.second == "fbxTagPipe" } < 2 || tagged.none { it.second == "fbxTagGround" }) {
                throw PatchException("Pipe / ground draws not found in the scene update")
            }
            tagged.sortedByDescending { it.first }.forEach { (i, tag) ->
                tagDrawCall(i, "invoke-static {p0}, $SCENE_CLASS->$tag($SCENE_CLASS)V")
            }
        }

        // ---- bird: exact next-step prediction ----
        val bird = mutableClassDefBy(BIRD_CLASS)
        bird.addStaticField("fbxFloorLooked", "Z")
        bird.addStaticField("fbxFloorField", "Ljava/lang/reflect/Field;")
        bird.addSmaliMethod("fbxFloorY", emptyList(), "I", 6, GROUND_Y)
        bird.addSmaliMethod("fbxTagBird", listOf(BIRD_CLASS), "V", 8, BIRD_TAG)
        bird.requireMethod("a", "Lcom/dotgears/g;").apply {
            val call = requireFirstIndex { it.refString() == "Lcom/dotgears/g;->a(Lcom/dotgears/i;IIFI)V" }
            tagDrawCall(call, "invoke-static {p0}, $BIRD_CLASS->fbxTagBird($BIRD_CLASS)V")
        }

        // ---- engine: 60 fps cap -> 120; ask the display for 120 Hz ----
        mutableClassDefBy(GAME_ACTIVITY).requireMethod("a", "Lorg/andengine/b/c/b;").apply {
            val i = requireLiteralIndices(0x3c, Opcode.CONST_16).single()
            val reg = getInstruction<OneRegisterInstruction>(i).registerA
            replaceInstruction(i, "const/16 v$reg, 0x78")
        }
        mutableClassDefBy(GAME_ACTIVITY)
            .addSmaliMethod("fbxRefreshRate", listOf(GAME_ACTIVITY), "V", 3, REFRESH_RATE)
        GameActivityOnCreateFingerprint.method.apply {
            val superCall = requireFirstIndex {
                it.opcode == Opcode.INVOKE_SUPER && it.refString()?.endsWith("->onCreate(Landroid/os/Bundle;)V") == true
            }
            // No scratch registers needed: both calls take only p0 / nothing.
            // The p0 invoke encodes in 4 bits (v0..v15); check p0's actual
            // index (registerCount minus the parameter registers), since
            // p0 is not the last parameter.
            // p0 must be the activity: a static onCreate would pass
            // the Bundle parameter to fbxRefreshRate instead.
            val paramRegisters = parameterTypes.sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            } + 1
            if (AccessFlags.STATIC.isSet(accessFlags) ||
                implementation!!.registerCount - paramRegisters > 15
            ) {
                throw PatchException(
                    "Unexpected GameActivity.onCreate register layout: " +
                        "static=${AccessFlags.STATIC.isSet(accessFlags)}, " +
                        "p0 at v${implementation!!.registerCount - paramRegisters}"
                )
            }
            addInstructions(
                superCall + 1,
                """
                    invoke-static {}, $C->fbxReset()V
                    invoke-static {p0}, $GAME_ACTIVITY->fbxRefreshRate($GAME_ACTIVITY)V
                """,
            )
        }
    }
}
