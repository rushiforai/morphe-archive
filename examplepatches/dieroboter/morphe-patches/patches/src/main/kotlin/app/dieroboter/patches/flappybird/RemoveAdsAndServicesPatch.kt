package app.dieroboter.patches.flappybird

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD

/**
 * The ad / external-services removal of the 64-bit port:
 *
 * - GameActivity.b() still builds the AdView (other layout code references it),
 *   but the port hides it (setVisibility(INVISIBLE), matching the visibility
 *   Runnable below) and deletes the ad request, so no ad is ever loaded.
 * - The Runnable that used to make the AdView VISIBLE on the UI thread now
 *   sets INVISIBLE instead (const 0x0 -> 0x4).
 * - GameActivity.onStart() no longer hooks the activity into Google Play
 *   Games (basegameutils), which the port disconnected.
 * - flappy/c.a(IIII) — a tap-zone handler that fired a scene action when a
 *   specific screen region was tapped — is gutted to a bare return, and the
 *   state dispatcher loses its c(11, ...) trigger call, as in the port.
 */
@Suppress("unused")
val removeAdsAndServicesPatch = bytecodePatch(
    name = "Remove ads and Google services hooks",
    description = "Hides the AdMob banner and removes the ad request so no ad is ever loaded, " +
        "disconnects the Google Play Games activity hook, and removes the port-removed " +
        "tap-zone handler and scene trigger tied to the old services UI.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)

    execute {
        GameActivityLayoutFingerprint.method.apply {
            // Delete the ad request block (new-instance com/google/ads/d .. AdView.a(d)).
            val requestStart = requireFirstIndex {
                it.opcode == Opcode.NEW_INSTANCE && it.refString() == "Lcom/google/ads/d;"
            }
            if (implementation!!.instructions.getOrNull(requestStart + 3)?.refString() !=
                "Lcom/google/ads/AdView;->a(Lcom/google/ads/d;)V"
            ) {
                throw PatchException("Unexpected ad-request shape in GameActivity.b()")
            }
            // No branch, switch, or handler target may land inside
            // the deleted span; a target on its first instruction is
            // fine, the label shifts to the next instruction.
            val requestInterior = requestStart + 1 until requestStart + 4
            val branchIntoRequest = implementation!!.instructions
                .any { insn ->
                    insn is BuilderOffsetInstruction &&
                        insn.opcode != Opcode.FILL_ARRAY_DATA &&
                        when (val target = insn.target.location.instruction) {
                            is BuilderSwitchPayload -> target.switchElements.any {
                                it.target.location.index in requestInterior
                            }
                            else -> insn.target.location.index in requestInterior
                        }
                }
            val handlerIntoRequest = implementation!!.tryBlocks.any { block ->
                block.exceptionHandlers.any { handler ->
                    handler.handler.location.index in requestInterior
                }
            }
            if (branchIntoRequest || handlerIntoRequest) {
                throw PatchException(
                    "Control flow targets the interior of the ad-request " +
                        "block in GameActivity.b()"
                )
            }
            // Validate the refreshDrawableState hook and the v4
            // scratch before deleting anything, so a failed check
            // leaves the method untouched. The checks run on the
            // pre-deletion indices; they reject every edge into or
            // out of the liveness span, so the verdict still holds
            // once the request block above is gone.
            // Hide the banner right after it is created and refreshed.
            val refresh = requireFirstIndex {
                it.refString() == "Lcom/google/ads/AdView;->refreshDrawableState()V"
            }
            if (implementation!!.instructions[refresh].opcode != Opcode.INVOKE_VIRTUAL) {
                throw PatchException("refreshDrawableState is not an invoke-virtual")
            }
            val receiver = getInstruction<com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction>(refresh).registerC
            // v4 is the scratch for the visibility constant; it must not be
            // the receiver, and this method must have it as a local.
            val paramRegisters = parameterTypes.sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            } + 1
            if (receiver == 4 || implementation!!.registerCount - paramRegisters <= 4) {
                throw PatchException("Unexpected register layout in GameActivity.b()")
            }
            // The const/4 below clobbers v4. That is safe only if v4 is dead
            // there: scan forward and require the first later mention of v4
            // to be a write (stock rewrites it with the layout height, then
            // the AdView). A read first means the value is still live. The
            // scan is linear, so it is only trusted when no branch, switch,
            // or exception handler can enter, leave, or skip past the span
            // up to the killing write: collect every edge up front and
            // check after the scan, whether or not a killing write exists.
            val instrs = implementation!!.instructions
            val branchTargets = mutableMapOf<Int, MutableList<Int>>()
            instrs.forEachIndexed { index, insn ->
                if (insn is BuilderOffsetInstruction) {
                    // Switch edges belong to the switch instruction, not
                    // its payload (which usually sits at the method end);
                    // fill-array-data points at data, not a branch.
                    val target = insn.target.location.instruction
                    if (target is BuilderSwitchPayload) {
                        target.switchElements.forEach { element ->
                            branchTargets.getOrPut(index) { mutableListOf() } +=
                                element.target.location.index
                        }
                    } else if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                        branchTargets.getOrPut(index) { mutableListOf() } +=
                            insn.target.location.index
                    }
                }
            }
            var killIndex: Int? = null
            for (i in refresh + 1 until instrs.size) {
                val insn = instrs[i]
                // A wide operand occupies its register and the next one,
                // so a wide read/write based at v3 also touches v4.
                val wide = insn.opcode.setsWideRegister() ||
                    insn.opcode.name.contains("WIDE") ||
                    insn.opcode.name.contains("LONG") ||
                    insn.opcode.name.contains("DOUBLE")
                fun withWideHigh(list: List<Int>) =
                    if (wide) list + list.map { it + 1 } else list
                // Most-specific first: Three extends Two extends One.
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
                        (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                    else -> emptyList()
                }
                if (4 !in regs) continue
                // A read-modify-write (add-int v4, v4, .., iget v4, v4,
                // a 2addr form) reads the clobbered value before writing,
                // so it is not a clean overwrite killing v4.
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
                // A wide write based at v3 (or v4) also overwrites v4 as
                // its high half. dexlib2 wide opcodes set both
                // setsRegister and setsWideRegister, so check both.
                val regA = (insn as? OneRegisterInstruction)?.registerA
                val writesFirst = ((insn.opcode.setsRegister() && regA == 4) ||
                    (insn.opcode.setsWideRegister() && (regA == 4 || regA == 3))) &&
                    4 !in sources
                if (!writesFirst) {
                    throw PatchException(
                        "v4 is read after refreshDrawableState in GameActivity.b(); " +
                            "the visibility scratch would clobber a live value"
                    )
                }
                killIndex = i
                break
            }
            // With no killing write the span runs to the method end; the
            // control-flow check applies either way. A branch into the
            // span could reach a read the linear scan skipped, and a
            // branch out of it (forward past the kill, or backward to
            // before the clobber, where v4 may be read next iteration)
            // escapes the verdict. Targeting refresh itself is safe: it
            // only reads the receiver, already checked not to be v4, and
            // re-running it re-clobbers v4 before any later read. A try
            // block overlapping the span whose handler sits outside it
            // likewise bypasses the killing write.
            val effectiveEnd = killIndex ?: instrs.lastIndex
            val jumpedInto = branchTargets.values.flatten()
                .any { it in refresh + 1..effectiveEnd }
            val jumpedOut = branchTargets.any { (index, targets) ->
                index in refresh..effectiveEnd && targets.any {
                    it != refresh && it !in refresh + 1..effectiveEnd
                }
            }
            val handlerEscapes = implementation!!.tryBlocks.any { block ->
                val start = block.start.location.index
                val end = block.end.location.index
                start <= effectiveEnd && end > refresh &&
                    block.exceptionHandlers.any { handler ->
                        handler.handler.location.index !in refresh + 1..effectiveEnd
                    }
            }
            if (jumpedInto || jumpedOut || handlerEscapes) {
                throw PatchException(
                    "Control flow around refreshDrawableState in GameActivity.b() " +
                        "makes the v4 liveness scan untrustworthy"
                )
            }
            // The deleted span must be disjoint from refresh and
            // from the killing write the liveness verdict relied on;
            // deleting either would mutate before failing, or
            // clobber a live v4.
            val requestSpan = requestStart until requestStart + 4
            if (refresh in requestSpan) {
                throw PatchException(
                    "refreshDrawableState sits inside the deleted " +
                        "ad-request block in GameActivity.b()"
                )
            }
            if (killIndex != null && killIndex in requestSpan) {
                throw PatchException(
                    "v4 killing write sits inside the deleted " +
                        "ad-request block in GameActivity.b()"
                )
            }
            removeInstructions(requestStart, 4)
            // The deletion shifts refresh if it sat after the request
            // block; look it up again for the insertion point.
            val refreshAfterDelete = requireFirstIndex {
                it.refString() == "Lcom/google/ads/AdView;->refreshDrawableState()V"
            }
            addInstructions(
                refreshAfterDelete + 1,
                """
                const/4 v4, 0x4
                invoke-virtual {v$receiver, v4}, Lcom/google/ads/AdView;->setVisibility(I)V
                """,
            )
        }

        // The visibility Runnable now hides the banner instead of showing it.
        AdVisibilityRunnableFingerprint.method.apply {
            val call = requireFirstIndex {
                it.refString() == "Lcom/google/ads/AdView;->setVisibility(I)V"
            }
            val constIndex = call - 1
            val constInsn = implementation!!.instructions.getOrNull(constIndex)
            val callInsn = implementation!!.instructions[call]
            // The replacement is a const/4 into the setVisibility argument
            // register; anything else means the shape changed and the
            // rewrite could encode wrong or hide nothing.
            if (constInsn !is NarrowLiteralInstruction || constInsn.narrowLiteral != 0 ||
                constInsn.opcode != Opcode.CONST_4 ||
                callInsn !is FiveRegisterInstruction ||
                callInsn.opcode != Opcode.INVOKE_VIRTUAL ||
                (constInsn as OneRegisterInstruction).registerA > 15 ||
                (constInsn as OneRegisterInstruction).registerA != callInsn.registerD ||
                // Receiver and argument must differ: the rewrite puts
                // the constant in the argument register right before
                // the re-inserted invoke, which would clobber an
                // aliased receiver.
                callInsn.registerC == (constInsn as OneRegisterInstruction).registerA
            ) {
                throw PatchException("Unexpected visibility constant in com.dotgears.b.run()")
            }
            val register = (constInsn as OneRegisterInstruction).registerA
            // Replace the call in place with the new constant and
            // re-insert the invoke after it, so branch labels targeting
            // the call land on the constant instead of bypassing it.
            // That clobbers the argument register, so it must be dead
            // after the call: first later mention a clean overwrite
            // (read-modify-write and wide reads based one below count
            // as reads), and no control flow may reach the call
            // without passing the constant span.
            val instrs = implementation!!.instructions
            var killIndex: Int? = null
            for (i in call + 1 until instrs.size) {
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
                        (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                    else -> emptyList()
                }
                if (register !in regs) continue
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
                val writesFirst = ((insn.opcode.setsRegister() && regA == register) ||
                    (insn.opcode.setsWideRegister() &&
                        (regA == register || regA == register - 1))) &&
                    register !in sources
                if (!writesFirst) {
                    throw PatchException(
                        "Visibility register is read after setVisibility " +
                            "in com.dotgears.b.run()"
                    )
                }
                killIndex = i
                break
            }
            val effectiveEnd = killIndex ?: instrs.lastIndex
            val branchEdges = mutableListOf<Pair<Int, Int>>()
            instrs.forEachIndexed { index, insn ->
                if (insn is BuilderOffsetInstruction) {
                    val target = insn.target.location.instruction
                    if (target is BuilderSwitchPayload) {
                        target.switchElements.forEach { element ->
                            branchEdges += index to element.target.location.index
                        }
                    } else if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                        branchEdges += index to insn.target.location.index
                    }
                }
            }
            // Edges into the span from outside it reach the call
            // without the constant; edges out of the liveness span
            // escape the scan verdict, as in GameActivity.b() above.
            val merged = branchEdges.any { (from, target) ->
                (from !in constIndex + 1..call &&
                    target in constIndex + 1..call) ||
                    (from in call..effectiveEnd &&
                        target != call && target !in call + 1..effectiveEnd)
            }
            val handlerMerges = implementation!!.tryBlocks.any { block ->
                val start = block.start.location.index
                val end = block.end.location.index
                ((start <= constIndex || end > call + 1) &&
                    block.exceptionHandlers.any { handler ->
                        handler.handler.location.index in constIndex + 1..call
                    }) ||
                    (start <= effectiveEnd && end > call &&
                        block.exceptionHandlers.any { handler ->
                            handler.handler.location.index !in call + 1..effectiveEnd
                        })
            }
            if (merged || handlerMerges) {
                throw PatchException(
                    "Control flow around setVisibility in com.dotgears.b.run() " +
                        "makes the visibility rewrite untrustworthy"
                )
            }
            replaceInstruction(call, "const/4 v$register, 0x4")
            addInstructions(
                call + 1,
                "invoke-virtual {v${callInsn.registerC}, v$register}, " +
                    "Lcom/google/ads/AdView;->setVisibility(I)V",
            )
        }

        // Disconnect the Google Play Games hookup in onStart.
        GameActivityOnStartFingerprint.method.apply {
            val call = requireFirstIndex {
                it.refString() == "Lcom/google/example/games/basegameutils/a;->a(Landroid/app/Activity;)V"
            }
            val load = implementation!!.instructions.getOrNull(call - 1)
            if (load?.opcode != Opcode.IGET_OBJECT ||
                load!!.refString() !=
                "Lcom/dotgears/GameActivity;->g:Lcom/google/example/games/basegameutils/a;"
            ) {
                throw PatchException("Unexpected Play Games hookup shape in GameActivity.onStart()")
            }
            // Deleting the load/call pair is sound only if no branch
            // or handler lands directly on the call (that path invokes
            // it with a register the load never wrote) and the loaded
            // register is dead on every path after the call. A target
            // on the load is fine: both instructions go, so the label
            // shifts to the next one.
            val instrs = implementation!!.instructions
            val branchIntoCall = instrs.any { insn ->
                insn is BuilderOffsetInstruction && run {
                    val target = insn.target.location.instruction
                    if (target is BuilderSwitchPayload) {
                        target.switchElements.any {
                            it.target.location.index == call
                        }
                    } else {
                        insn.opcode != Opcode.FILL_ARRAY_DATA &&
                            insn.target.location.index == call
                    }
                }
            }
            val handlerIntoCall = implementation!!.tryBlocks.any { block ->
                block.exceptionHandlers.any {
                    it.handler.location.index == call
                }
            }
            if (branchIntoCall || handlerIntoCall) {
                throw PatchException(
                    "Control flow merges directly onto the Play Games " +
                        "hookup call in GameActivity.onStart()"
                )
            }
            val register = (load as OneRegisterInstruction).registerA
            requireRegisterDeadOnAllPaths(
                register, call + 1, "GameActivity.onStart()"
            )
            removeInstructions(call - 1, 2)
        }

        // Gut the tap-zone handler to a bare return. Prepend rather
        // than clear the body, so any try blocks keep their labels.
        SceneTapZoneFingerprint.method.apply {
            addInstructions(0, "return-void")
        }

        // Remove the dispatcher's c(11, ...) trigger call.
        SceneDispatchFingerprint.method.apply {
            val calls = allIndices { insn ->
                insn.refString() == "Lcom/dotgears/flappy/c;->c(II)V"
            }.filter { index ->
                if (index == 0) return@filter false
                // The 11 must be a const load into the call's first
                // argument register, not any narrow-literal instruction
                // (add-int/lit8 and friends) that happens to precede it.
                val callInsn = implementation!!.instructions[index]
                    as? FiveRegisterInstruction ?: return@filter false
                if (callInsn.opcode != Opcode.INVOKE_VIRTUAL) return@filter false
                val prev = implementation!!.instructions[index - 1]
                prev.opcode == Opcode.CONST_16 &&
                    prev is NarrowLiteralInstruction && prev.narrowLiteral == 0xb &&
                    prev is OneRegisterInstruction &&
                    prev.registerA == callInsn.registerD
            }
            if (calls.size != 1) {
                throw PatchException("Expected one c(11, ...) call in the scene dispatcher, found ${calls.size}")
            }
            val call = calls[0]
            val constIndex = call - 1
            val register = (implementation!!.instructions[constIndex]
                as OneRegisterInstruction).registerA
            // Deleting the const/call pair is sound if the constant
            // register is dead on every path after the call, and no
            // branch or handler lands directly on the call: such a
            // path invokes c(otherValue, ...) without the const, an
            // unrelated call the deletion would silently remove. A
            // target on the const is fine: both instructions go, so
            // the label shifts to the next one.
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
            if (edges.values.any { call in it } ||
                handlers.any { (_, _, handler) -> handler == call }
            ) {
                throw PatchException(
                    "Control flow merges directly onto c(11, ...) " +
                        "in the scene dispatcher"
                )
            }
            val visited = mutableSetOf<Int>()
            val queue = ArrayDeque<Int>()
            queue.add(call + 1)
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
                    is OneRegisterInstruction ->
                        withWideHigh(listOf(insn.registerA))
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
                            "Constant register is read after c(11, ...) " +
                                "in the scene dispatcher"
                        )
                    }
                    // A throwing write does not take effect; the
                    // handler still sees the removed value.
                    if (insn.opcode.canThrow()) {
                        handlers.forEach { (start, end, handler) ->
                            if (i in start until end) queue.add(handler)
                        }
                    }
                    continue
                }
                if (insn.opcode.name.startsWith("RETURN")) continue
                if (insn.opcode.name != "THROW") {
                    if (!insn.opcode.name.startsWith("GOTO")) {
                        queue.add(i + 1)
                    }
                    queue.addAll(edges[i].orEmpty())
                }
                handlers.forEach { (start, end, handler) ->
                    if (i in start until end) queue.add(handler)
                }
            }
            removeInstructions(constIndex, 2)
        }
    }
}
