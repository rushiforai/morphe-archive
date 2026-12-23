package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/nicovideo/SmoothCommentDriver;"

/**
 * Smooth comment rendering, v3.
 *
 * How comment motion works in this app (verified in DEX through 9.22.1 (488)):
 * 1. Pacing (DrawFinishPacerFingerprint / z45):
 *    After CommentCanvas finishes drawing, OnDrawFinish schedules the next
 *    position update on a Handler with:
 *        if (drawElapsedMs >= 8) handler.post(runnable)
 *        else handler.postDelayed(runnable, 8 - drawElapsedMs)
 *    v2 zeroed the 8 ms budget, eliminating the half-rate frame drop, but
 *    scheduling from OnDrawFinish via Handler.post still samples playback time
 *    at (vsync_N + drawElapsed_N), injecting draw-time variance directly into
 *    comment velocity.
 *    v3 replaces both Handler.post and Handler.postDelayed with
 *    SmoothCommentDriver.scheduleNextFrame, which drives ticks via
 *    Choreographer.postFrameCallback (vsync-aligned) and synchronously flushes
 *    Compose's global snapshot before CALLBACK_TRAVERSAL so CommentCanvas
 *    redraws in the exact same vsync without half-rate ping-pong.
 *
 * 2. Comment clock (CommentClockAdvanceFingerprint / z4a.a):
 *    The stock clock uses System.currentTimeMillis() (1 ms wall clock),
 *    truncates (dt * playbackSpeed) to integer ms every frame, hard-snaps to
 *    ExoPlayer.getCurrentPosition() whenever the interpolated time falls even
 *    1 ms behind (triggering constant AudioTrack jitter snaps, especially at
 *    fractional speeds like 1.25x / 1.5x), and returns int ms (creating a
 *    40 Hz 8/8/9 ms velocity beat on 120 Hz displays).
 *    v3 delegates z4a.a() to SmoothCommentDriver.advanceClock, a monotonic
 *    Choreographer-timestamped double-precision PLL clock that preserves
 *    external seek/reset detection while publishing sub-millisecond time.
 *
 * 3. Subpixel X coordinates (CommentXCalcFingerprint / ts1.b,
 *    CommentPositionUpdateFingerprint / vi.invoke, and
 *    CommentDrawItemFingerprint / x.invoke):
 *    Although the comment Paint enables setSubpixelText(true), the renderer
 *    truncates each scrolling comment's X coordinate to int (ts1.b -> ss1.n).
 *    At 120 Hz comments move ~1.5-4 px/frame, so integer truncation creates
 *    visible 1px/2px or 2px/3px velocity oscillation every frame.
 *    v3 computes double-precision relative X from the sub-millisecond clock in
 *    ts1.b, records each scrolling comment's exact float X in a zero-allocation
 *    identity table during vi.invoke (leaving int ss1.n valid for any other
 *    reader), and reads the float X in x.invoke when drawing comment text and
 *    highlight rects.
 */
@Suppress("unused")
val smoothCommentRenderingPatch = patch(
    name = "Smooth comment rendering",
    description = "Makes the scrolling of comments smoother.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    extendWith("extensions/extension.mpe")

    execute {
        fun fieldRefOf(instruction: Instruction): FieldReference? =
            (instruction as? ReferenceInstruction)?.reference as? FieldReference

        fun methodRefOf(instruction: Instruction): MethodReference? =
            (instruction as? ReferenceInstruction)?.reference as? MethodReference

        fun smaliField(ref: FieldReference): String =
            "${ref.definingClass}->${ref.name}:${ref.type}"

        fun smaliMethod(ref: MethodReference): String =
            "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"

        // ------------------------------------------------------------------
        // 1. Replace OnDrawFinish Handler.post / postDelayed with
        //    Choreographer vsync scheduling.
        // ------------------------------------------------------------------
        run {
            val method = DrawFinishPacerFingerprint.method
            val instructions = method.implementation!!.instructions
            val anchor = instructions.indexOfFirst { instruction ->
                if (instruction.opcode != Opcode.SGET) return@indexOfFirst false
                val ref = fieldRefOf(instruction) ?: return@indexOfFirst false
                ref.definingClass ==
                    "Ljp/nicovideo/android/ui/widget/video/NicoVideoPlayerView;" &&
                    ref.type == "I"
            }
            if (anchor < 0) {
                throw PatchException("pacer anchor (NicoVideoPlayerView companion sget) not found")
            }
            val windowEnd = minOf(anchor + 40, instructions.size - 1)
            val postIdx = (anchor..windowEnd).firstOrNull { i ->
                val ref = methodRefOf(instructions[i])
                ref?.definingClass == "Landroid/os/Handler;" && ref.name == "post"
            } ?: throw PatchException("Handler.post not found near pacer anchor")
            val postDelayedIdx = (anchor..windowEnd).firstOrNull { i ->
                val ref = methodRefOf(instructions[i])
                ref?.definingClass == "Landroid/os/Handler;" && ref.name == "postDelayed"
            } ?: throw PatchException("Handler.postDelayed not found near pacer anchor")

            if (postIdx + 1 < instructions.size &&
                instructions[postIdx + 1].opcode == Opcode.MOVE_RESULT
            ) {
                throw PatchException("unexpected move-result after Handler.post in pacer")
            }
            if (postDelayedIdx + 1 < instructions.size &&
                instructions[postDelayedIdx + 1].opcode == Opcode.MOVE_RESULT
            ) {
                throw PatchException("unexpected move-result after Handler.postDelayed in pacer")
            }

            val postCall = instructions[postIdx] as FiveRegisterInstruction
            val postDelayedCall = instructions[postDelayedIdx] as FiveRegisterInstruction
            val postH = postCall.registerC
            val postR = postCall.registerD
            val delayedH = postDelayedCall.registerC
            val delayedR = postDelayedCall.registerD
            if (postH > 15 || postR > 15 || delayedH > 15 || delayedR > 15) {
                throw PatchException("pacer Handler/Runnable registers exceed 4-bit invoke range")
            }

            // Replace both post and postDelayed (1-for-1, indices stay valid).
            method.replaceInstruction(
                postDelayedIdx,
                "invoke-static { v$delayedH, v$delayedR }, $EXTENSION_CLASS->scheduleNextFrame(Landroid/os/Handler;Ljava/lang/Runnable;)V",
            )
            method.replaceInstruction(
                postIdx,
                "invoke-static { v$postH, v$postR }, $EXTENSION_CLASS->scheduleNextFrame(Landroid/os/Handler;Ljava/lang/Runnable;)V",
            )
        }

        // ------------------------------------------------------------------
        // 2. Replace comment clock advance (z4a.a) with monotonic
        //    sub-millisecond PLL clock.
        // ------------------------------------------------------------------
        run {
            val method = CommentClockAdvanceFingerprint.method
            val impl = method.implementation!!
            val instructions = impl.instructions
            val clockClass = method.definingClass

            // Need 11 local registers (v0..v10) for invoke-static/range {v0..v9} + this copy v10.
            val paramRegs = 1 // instance method with no parameters
            if (impl.registerCount - paramRegs < 11) {
                throw PatchException(
                    "expected at least 11 local registers in comment clock method, found ${impl.registerCount - paramRegs}",
                )
            }

            val adapterField = instructions.firstNotNullOfOrNull { instr ->
                if (instr.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                val ref = fieldRefOf(instr) ?: return@firstNotNullOfOrNull null
                ref.takeIf { it.definingClass == clockClass }
            } ?: throw PatchException("player adapter field not found in comment clock")

            val adapterClass = adapterField.type
            val speedMethod = instructions.firstNotNullOfOrNull { instr ->
                if (instr.opcode != Opcode.INVOKE_INTERFACE) return@firstNotNullOfOrNull null
                val ref = methodRefOf(instr) ?: return@firstNotNullOfOrNull null
                ref.takeIf {
                    it.definingClass == adapterClass &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "F"
                }
            } ?: throw PatchException("playback speed method not found in comment clock")

            val posMethod = instructions.firstNotNullOfOrNull { instr ->
                if (instr.opcode != Opcode.INVOKE_INTERFACE) return@firstNotNullOfOrNull null
                val ref = methodRefOf(instr) ?: return@firstNotNullOfOrNull null
                ref.takeIf {
                    it.definingClass == adapterClass &&
                        it.name == "getCurrentPosition" &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "I"
                }
            } ?: throw PatchException("getCurrentPosition method not found in comment clock")

            val playingMethod = instructions.firstNotNullOfOrNull { instr ->
                if (instr.opcode != Opcode.INVOKE_INTERFACE) return@firstNotNullOfOrNull null
                val ref = methodRefOf(instr) ?: return@firstNotNullOfOrNull null
                ref.takeIf {
                    it.definingClass == adapterClass &&
                        it.name == "isPlaying" &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "Z"
                }
            } ?: throw PatchException("isPlaying method not found in comment clock")

            val wideFields = instructions.mapNotNull { instr ->
                if (instr.opcode != Opcode.IGET_WIDE) return@mapNotNull null
                val ref = fieldRefOf(instr) ?: return@mapNotNull null
                ref.takeIf { it.definingClass == clockClass && it.type == "J" }
            }
            val lastWallMsField = wideFields.firstOrNull()
                ?: throw PatchException("last-wall-ms field not found in comment clock")
            val storedPosMsField = wideFields.lastOrNull()
                ?: throw PatchException("stored-pos-ms field not found in comment clock")
            if (lastWallMsField.name == storedPosMsField.name) {
                throw PatchException("expected distinct lastWallMs and storedPosMs fields in comment clock")
            }

            method.addInstructions(
                0,
                """
                    move-object/from16 v10, p0
                    iget-object v0, v10, ${smaliField(adapterField)}
                    invoke-interface { v0 }, ${smaliMethod(speedMethod)}
                    move-result v1
                    invoke-interface { v0 }, ${smaliMethod(posMethod)}
                    move-result v2
                    invoke-interface { v0 }, ${smaliMethod(playingMethod)}
                    move-result v3
                    iget-wide v4, v10, ${smaliField(storedPosMsField)}
                    iget-wide v6, v10, ${smaliField(lastWallMsField)}
                    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                    move-result-wide v8
                    move-object v0, v10
                    invoke-static/range { v0 .. v9 }, $EXTENSION_CLASS->advanceClock(Ljava/lang/Object;FIZJJJ)J
                    move-result-wide v0
                    iput-wide v0, v10, ${smaliField(storedPosMsField)}
                    iput-wide v8, v10, ${smaliField(lastWallMsField)}
                    long-to-int v0, v0
                    return v0
                """,
            )
        }

        // ------------------------------------------------------------------
        // 3. Subpixel X calculation in CommentXCalcFingerprint (ts1.b),
        //    per-comment float X storage in CommentPositionUpdateFingerprint
        //    (vi.invoke), and float X reads in CommentDrawItemFingerprint
        //    (x.invoke).
        // ------------------------------------------------------------------
        val commentClass: String
        val commentWidthField: FieldReference

        // (3a) Hook scrolling branch of ts1.b(comment, timeMs) -> computeRelativeX
        run {
            val method = CommentXCalcFingerprint.method
            val impl = method.implementation!!
            val instructions = impl.instructions
            val layoutClass = method.definingClass
            commentClass = method.parameterTypes[0].toString()

            if (impl.registerCount < 9) {
                throw PatchException("expected at least 9 registers in comment X calc method")
            }
            val paramBase = impl.registerCount - 3 // p0=this, p1=comment, p2=timeMs
            if (paramBase + 1 > 15) {
                throw PatchException("comment X calc parameter registers exceed 4-bit iget range")
            }

            val scrollStartIdx = instructions.indexOfFirst { it.opcode == Opcode.INT_TO_LONG }
            if (scrollStartIdx < 0) {
                throw PatchException("scrolling branch INT_TO_LONG not found in comment X calc method")
            }

            val tail = instructions.subList(scrollStartIdx, instructions.size)
            val commentWideFields = tail.mapNotNull { instr ->
                if (instr.opcode != Opcode.IGET_WIDE) return@mapNotNull null
                val ref = fieldRefOf(instr) ?: return@mapNotNull null
                ref.takeIf { it.definingClass == commentClass && it.type == "J" }
            }
            if (commentWideFields.size < 2) {
                throw PatchException("expected startMs and durationMs long fields in comment X calc method")
            }
            val startMsField = commentWideFields[0]
            val durationMsField = commentWideFields[1]

            val canvasWidthField = tail.firstNotNullOfOrNull { instr ->
                if (instr.opcode != Opcode.IGET) return@firstNotNullOfOrNull null
                val ref = fieldRefOf(instr) ?: return@firstNotNullOfOrNull null
                ref.takeIf { it.definingClass == layoutClass && it.type == "I" }
            } ?: throw PatchException("canvasWidth field not found in comment X calc method")

            commentWidthField = tail.firstNotNullOfOrNull { instr ->
                if (instr.opcode != Opcode.IGET) return@firstNotNullOfOrNull null
                val ref = fieldRefOf(instr) ?: return@firstNotNullOfOrNull null
                ref.takeIf { it.definingClass == commentClass && it.type == "I" }
            } ?: throw PatchException("commentWidth field not found in comment X calc method")

            // Insert at scrollStartIdx + 1 so the branch at if-eq still lands on
            // the harmless int-to-long (which only writes v0:v1) and then falls
            // straight through into our extension call.
            method.addInstructions(
                scrollStartIdx + 1,
                """
                    move/from16 v0, p2
                    iget-wide v1, p1, ${smaliField(startMsField)}
                    iget-wide v3, p1, ${smaliField(durationMsField)}
                    iget v5, p0, ${smaliField(canvasWidthField)}
                    iget v6, p1, ${smaliField(commentWidthField)}
                    invoke-static/range { v0 .. v6 }, $EXTENSION_CLASS->computeRelativeX(IJJII)I
                    move-result v0
                    return v0
                """,
            )
        }

        // (3b) Hook vi.invoke right before (ts1.d + ts1.b) / 2 to store float X
        //      and discover the comment item's integer X field (ss1.n).
        val commentXField: FieldReference = run {
            val calcMethod = CommentXCalcFingerprint.method
            val method = CommentPositionUpdateFingerprint.method
            val instructions = method.implementation!!.instructions

            val callIdx = instructions.indexOfFirst { instr ->
                val ref = methodRefOf(instr) ?: return@indexOfFirst false
                ref.definingClass == calcMethod.definingClass &&
                    ref.name == calcMethod.name &&
                    ref.parameterTypes == calcMethod.parameterTypes &&
                    ref.returnType == calcMethod.returnType
            }
            if (callIdx < 0) {
                throw PatchException("call to comment X calc not found in position updater")
            }

            val callInstr = instructions[callIdx] as FiveRegisterInstruction
            val commentR = callInstr.registerD

            val windowEnd = minOf(callIdx + 16, instructions.size - 1)
            val divIdx = (callIdx..windowEnd).firstOrNull { i ->
                val instr = instructions[i]
                instr.opcode == Opcode.DIV_INT_LIT8 &&
                    (instr as NarrowLiteralInstruction).narrowLiteral == 2
            } ?: throw PatchException("div-int/lit8 2 not found after comment X calc call")

            val widthSumR = (instructions[divIdx] as TwoRegisterInstruction).registerB
            if (commentR > 15 || widthSumR > 15) {
                throw PatchException("position updater registers exceed 4-bit invoke range")
            }

            val iputIdx = (divIdx..windowEnd).firstOrNull { i ->
                if (instructions[i].opcode != Opcode.IPUT) return@firstOrNull false
                val ref = fieldRefOf(instructions[i]) ?: return@firstOrNull false
                ref.definingClass == commentClass && ref.type == "I"
            } ?: throw PatchException("comment X iput not found in position updater")

            val xField = fieldRefOf(instructions[iputIdx])!!

            // divIdx is inside the scrolling-only branch and is not a branch target.
            method.addInstructions(
                divIdx,
                """
                    invoke-static { v$commentR, v$widthSumR }, $EXTENSION_CLASS->storeScrollingCommentX(Ljava/lang/Object;I)V
                """,
            )
            xField
        }

        // (3c) Hook x.invoke to read float X from SmoothCommentDriver.getCommentX
        //      for both text draw paths (chunked + normal) and the highlight rect.
        run {
            val drawLineMethod = CommentTextDrawFingerprint.method
            val method = CommentDrawItemFingerprint.method
            val instructions = method.implementation!!.instructions

            val xIgetIndices = instructions.indices.filter { i ->
                if (instructions[i].opcode != Opcode.IGET) return@filter false
                val ref = fieldRefOf(instructions[i]) ?: return@filter false
                ref.definingClass == commentXField.definingClass &&
                    ref.name == commentXField.name &&
                    ref.type == commentXField.type
            }
            if (xIgetIndices.size != 2) {
                throw PatchException(
                    "expected exactly 2 reads of comment X field in draw lambda, found ${xIgetIndices.size}",
                )
            }

            val textIgetIdx = xIgetIndices[0]
            val rectIgetIdx = xIgetIndices[1]
            val textIget = instructions[textIgetIdx] as TwoRegisterInstruction
            val textSs1R = textIget.registerB
            val textIntXR = textIget.registerA

            val drawCallIndices = (textIgetIdx..rectIgetIdx).filter { i ->
                val ref = methodRefOf(instructions[i]) ?: return@filter false
                ref.definingClass == drawLineMethod.definingClass &&
                    ref.name == drawLineMethod.name &&
                    ref.parameterTypes == drawLineMethod.parameterTypes &&
                    ref.returnType == drawLineMethod.returnType
            }
            if (drawCallIndices.size != 2) {
                throw PatchException(
                    "expected exactly 2 calls to comment drawLine in draw lambda, found ${drawCallIndices.size}",
                )
            }

            fun findXIntToFloatBefore(callIdx: Int, searchStart: Int): Int {
                // Track direct int-to-float from textIntXR, or via an immediately
                // preceding move/move-from16 aliasing textIntXR.
                for (i in (callIdx - 1) downTo searchStart) {
                    val instr = instructions[i]
                    if (instr.opcode != Opcode.INT_TO_FLOAT) continue
                    val conv = instr as TwoRegisterInstruction
                    val srcR = conv.registerB
                    if (srcR == textIntXR) {
                        return i
                    }
                    if (i > searchStart) {
                        val prev = instructions[i - 1]
                        if ((prev.opcode == Opcode.MOVE || prev.opcode == Opcode.MOVE_FROM16) &&
                            prev is TwoRegisterInstruction &&
                            prev.registerA == srcR &&
                            prev.registerB == textIntXR
                        ) {
                            return i
                        }
                    }
                }
                throw PatchException("int-to-float for comment X not found before drawLine at $callIdx")
            }

            val chunkConvIdx = findXIntToFloatBefore(drawCallIndices[0], textIgetIdx)
            val normalConvIdx = findXIntToFloatBefore(drawCallIndices[1], drawCallIndices[0])

            val chunkConv = instructions[chunkConvIdx] as TwoRegisterInstruction
            val normalConv = instructions[normalConvIdx] as TwoRegisterInstruction

            // Highlight rect path:
            //   iget vX, vSs1, ss1.n
            //   int-to-float vLeft, vX
            //   ...
            //   iget vW, vSs1, ss1.m
            //   add-int[/2addr] vX, vW
            //   int-to-float vRight, vX
            val rectIget = instructions[rectIgetIdx] as TwoRegisterInstruction
            val rectSs1R = rectIget.registerB
            val rectIntXR = rectIget.registerA
            val rectLeftIdx = (rectIgetIdx + 1..minOf(rectIgetIdx + 5, instructions.size - 1))
                .firstOrNull { i ->
                    val instr = instructions[i]
                    instr.opcode == Opcode.INT_TO_FLOAT &&
                        (instr as TwoRegisterInstruction).registerB == rectIntXR
                } ?: throw PatchException("highlight rect left int-to-float not found")
            val rectLeftR = (instructions[rectLeftIdx] as TwoRegisterInstruction).registerA

            val rectEnd = minOf(rectIgetIdx + 15, instructions.size - 1)
            val rectWidthIdx = (rectLeftIdx + 1..rectEnd).firstOrNull { i ->
                if (instructions[i].opcode != Opcode.IGET) return@firstOrNull false
                val ref = fieldRefOf(instructions[i]) ?: return@firstOrNull false
                ref.definingClass == commentWidthField.definingClass &&
                    ref.name == commentWidthField.name &&
                    ref.type == commentWidthField.type
            } ?: throw PatchException("highlight rect commentWidth iget not found")
            val rectWidthR = (instructions[rectWidthIdx] as TwoRegisterInstruction).registerA

            val rectAddIdx = rectWidthIdx + 1
            val rectRightIdx = rectWidthIdx + 2
            val rectAddInstr = instructions[rectAddIdx]
            val rectRightInstr = instructions[rectRightIdx]
            val rectAddValid = when (rectAddInstr.opcode) {
                Opcode.ADD_INT_2ADDR -> {
                    val t = rectAddInstr as TwoRegisterInstruction
                    t.registerA == rectIntXR && t.registerB == rectWidthR
                }
                Opcode.ADD_INT -> {
                    val t = rectAddInstr as ThreeRegisterInstruction
                    (t.registerB == rectIntXR && t.registerC == rectWidthR) ||
                        (t.registerB == rectWidthR && t.registerC == rectIntXR)
                }
                else -> false
            }
            if (!rectAddValid || rectRightInstr.opcode != Opcode.INT_TO_FLOAT) {
                throw PatchException("unexpected highlight rect right-edge instruction layout")
            }
            val rectRightR = (rectRightInstr as TwoRegisterInstruction).registerA

            val allRegs = listOf(
                textSs1R,
                chunkConv.registerA,
                chunkConv.registerB,
                normalConv.registerA,
                normalConv.registerB,
                rectSs1R,
                rectIntXR,
                rectLeftR,
                rectWidthR,
                rectRightR,
            )
            if (allRegs.any { it > 15 }) {
                throw PatchException("draw lambda comment X registers exceed 4-bit instruction range")
            }

            // Apply edits in strictly descending index order so earlier indices remain valid.

            // (1) Highlight rect right edge: right = left + (float) commentWidth
            method.replaceInstruction(rectRightIdx, "add-float/2addr v$rectRightR, v$rectLeftR")
            method.replaceInstruction(rectAddIdx, "int-to-float v$rectRightR, v$rectWidthR")

            // (2) Highlight rect left edge: left = getCommentX(ss1, intX)
            method.addInstructions(rectLeftIdx + 1, "move-result v$rectLeftR")
            method.replaceInstruction(
                rectLeftIdx,
                "invoke-static { v$rectSs1R, v$rectIntXR }, $EXTENSION_CLASS->getCommentX(Ljava/lang/Object;I)F",
            )

            // (3) Normal text draw path X: x = getCommentX(ss1, intX)
            method.addInstructions(normalConvIdx + 1, "move-result v${normalConv.registerA}")
            method.replaceInstruction(
                normalConvIdx,
                "invoke-static { v$textSs1R, v${normalConv.registerB} }, $EXTENSION_CLASS->getCommentX(Ljava/lang/Object;I)F",
            )

            // (4) Chunked long-comment text draw path X: x = getCommentX(ss1, intX)
            method.addInstructions(chunkConvIdx + 1, "move-result v${chunkConv.registerA}")
            method.replaceInstruction(
                chunkConvIdx,
                "invoke-static { v$textSs1R, v${chunkConv.registerB} }, $EXTENSION_CLASS->getCommentX(Ljava/lang/Object;I)F",
            )
        }
    }
}
