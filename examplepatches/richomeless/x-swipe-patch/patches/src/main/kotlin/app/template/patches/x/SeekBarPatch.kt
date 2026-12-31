package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Dual X 12.53.0-prod.01 + 12.54.3-prod.01, matched structurally (verified
// in both dex sets; every predicate below matches exactly once per version):
// - Scrubber: chrome/b.o in 12.53, chrome/l3.p in 12.54. Parameter 3 is the
//   StateFlow (flow/e3 -> flow/g3), 5 is controls/n -> controls/o, 6 is
//   chrome/x1 -> chrome/a2; the rest of the shape did not move.
// - Slider call inside it: mlkit te.c in 12.53, android/main/landing/e.D in
//   12.54, same 28-parameter shape (progress first, ClosedFloatingPointRange
//   at 14, Composer at 24), called with registers v10..v40 in both.
// - Drag lambda: decompose/z1 in 12.53, decompose/e2 in 12.54, constructor
//   (Function1, MutableState, byte); MutableState is runtime/p1 -> runtime/q1
//   (both extend runtime/o3, whose getValue did not move).
// - The Compose animation names used by the injected xsSeek body
//   (animation/core g.r, g.t, j.b, h.getValue, x.<init>(FFFF), f0.b) are
//   identical in both versions.
// - Touch height: the slider is a 24 dp tall Box (height argument, loaded
//   as const/high16 24.0f into the argument register in both versions)
//   whose pointerInput drag/tap handlers sit inside that height, with the
//   3/4 dp track centred in it (alignment argument is ui/b.e, Center).
//   It is enlarged upward only, without moving the track or the layout
//   slot: the modifier becomes
//   modifier.height(24.dp).wrapContentHeight(Bottom, unbounded = true)
//   and the height argument becomes 40 dp. wrapContentHeight measures
//   the 40 dp slider unbounded but reports the incoming 24 dp, placing
//   it bottom-aligned, so the slider spans -16..24 dp relative to its
//   old slot: 16 dp more touch area above, none below, and siblings
//   (engagement icons above, labels below) do not move. The pointer
//   handlers are inside the 40 dp height, so a drag or tap starting in
//   the added strip seeks by x exactly like one on the track. To keep
//   the track where it was (centre of the old 24 dp slot, i.e. 28 dp
//   from the top of the 40 dp box) the alignment argument becomes
//   BiasAlignment(0, 0.44) instead of Center; that puts the track
//   centre within ~0.15 dp of its old position for both track heights.
//   SizeKt is foundation/layout/v3 in 12.53 and .../s3 in 12.54, with
//   identical method names (i = height, y = wrapContentHeight), found
//   structurally below. ui/b (Alignment companion, fields a..o) and
//   ui/i (BiasAlignment) and ui/h (Alignment.Vertical) are identical in
//   both versions; Bottom is the last ui/h field of ui/b (l, bias 1).
private const val STATE_GET = "Landroidx/compose/runtime/o3;->getValue("
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val ALIGNMENT = "Landroidx/compose/ui/i;"
private const val VERTICAL = "Landroidx/compose/ui/h;"
private const val ALIGNMENT_COMPANION = "Landroidx/compose/ui/b;"
private const val SEEK = "xsSeek"
private const val TOUCH = "xsTouch"
private const val ALIGN = "xsAlign"

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

private fun Instruction.methodReference(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.parameters(): List<String> =
    parameterTypes.map { it.toString() }

@Suppress("unused")
val smoothSeekBarPatch = patch(
    name = "Smooth video seek bar",
    description = "The seek bar of the video viewer glides like on iOS instead of jumping, both while playing and when you tap or skip. Dragging still follows your finger, and the bar is easier to grab: its touch area reaches further up without moving the bar.",
    default = true
) {
    category("Video & audio")
    compatibleWith(COMPATIBILITY_X)

    execute {
        // The scrubber composable, by shape (see the version notes above).
        val matches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val parameters = method.parameterTypes.map { it.toString() }
                if (method.returnType.toString() == "V" &&
                    parameters.size == 11 &&
                    parameters[0] == "Lkotlin/jvm/functions/Function1;" &&
                    parameters[1] == "Lkotlin/jvm/functions/Function1;" &&
                    parameters[2].startsWith("Lkotlinx/coroutines/flow/") &&
                    parameters[3] == "Z" &&
                    parameters[6] == "Landroidx/compose/ui/Modifier;" &&
                    parameters[7] == "F" &&
                    parameters.subList(8, 11) == listOf(COMPOSER, "I", "I")
                ) {
                    matches += Triple(classDef.type, method.name, parameters)
                }
            }
        }
        require(matches.size == 1) {
            "Smooth video seek bar: expected one scrubber, found ${matches.size}"
        }
        val (chromeClass, scrubberName, scrubberParameters) = matches.single()
        val chrome = mutableClassDefBy(chromeClass)
        val scrubber = chrome.methods.single { method ->
            method.name == scrubberName &&
                method.parameterTypes.map { it.toString() } == scrubberParameters
        }
        val code = scrubber.implementation!!.instructions.toList()

        // The slider call, by shape: its first argument is the progress.
        val slider = code.indexOfFirst { instruction ->
            val reference = instruction.methodReference() ?: return@indexOfFirst false
            val parameters = reference.parameters()
            reference.returnType.toString() == "V" &&
                parameters.size == 28 &&
                parameters[0] == "F" &&
                parameters[13] == "Lkotlin/ranges/ClosedFloatingPointRange;" &&
                parameters[23] == COMPOSER
        }
        require(slider >= 0) { "Smooth video seek bar: slider not found" }
        val argument = (code[slider] as RegisterRangeInstruction).startRegister

        // The drag callback holds the "is dragging" state; its constructor's
        // second parameter is this version's MutableState type.
        val drag = code.indexOfFirst { instruction ->
            val reference = instruction.methodReference() ?: return@indexOfFirst false
            val parameters = reference.parameters()
            reference.name == "<init>" &&
                parameters.size == 3 &&
                parameters[0] == "Lkotlin/jvm/functions/Function1;" &&
                parameters[2] == "B"
        }
        require(drag >= 0) { "Smooth video seek bar: drag callback not found" }
        val mutableState = code[drag].methodReference()!!.parameters()[1]

        // Where the progress value lives at the insertion point. In 12.53 it
        // is moved into the slider's first argument register after the drag
        // callback is built (move v10, v24), so smooth the source register
        // and let that move pick the result up. In 12.54 the progress is
        // already in the argument register itself (move-result v10 from
        // Number.floatValue, never overwritten before the slider call), so
        // smooth that register in place. Taking the last move into the
        // argument anywhere before the slider would be wrong in 12.54: it
        // is an unrelated early move.
        val progress = (code.subList(drag, slider).lastOrNull {
            it is TwoRegisterInstruction && it.opcode.toString().uppercase().startsWith("MOVE") && it.registerA == argument
        } as? TwoRegisterInstruction)?.registerB ?: argument
        val temp = (code[drag] as FiveRegisterInstruction).registerC
        val dragging = (code[drag] as FiveRegisterInstruction).registerE
        val composer = (code[drag + 1] as FiveRegisterInstruction).registerC
        val insertAt = (drag until slider).first { code[it].ref().startsWith(STATE_GET) }

        require(maxOf(temp, dragging, composer) < 16) { "Smooth video seek bar: unexpected registers" }

        // Touch height (see the version notes above). Slider argument
        // registers follow parameter order with no wide parameter before
        // the alignment: modifier at +1, height at +3, alignment at +6.
        // The alignment register is loaded from ui/b.e (Center) just
        // before the call in both versions; check that instead of
        // trusting the offset blindly.
        val modifierRegister = argument + 1
        val heightRegister = argument + 3
        val alignmentRegister = argument + 6
        require(code.subList(0, slider).any { instruction ->
            instruction is OneRegisterInstruction &&
                instruction.registerA == alignmentRegister &&
                instruction.ref() == "$ALIGNMENT_COMPANION->e:$ALIGNMENT"
        }) { "Smooth video seek bar: slider alignment not found" }
        require(code[slider].methodReference()!!.parameters().let {
            it[1] == MODIFIER && it[3] == "F" && it[6] == ALIGNMENT
        }) { "Smooth video seek bar: unexpected slider parameters" }

        // SizeKt (height / wrapContentHeight) by shape, and the Bottom
        // Alignment.Vertical field of the Alignment companion.
        val sizeKt = mutableListOf<String>()
        var bottom: String? = null
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Landroidx/compose/foundation/layout/") &&
                classDef.methods.any { method ->
                    method.name == "i" && method.returnType.toString() == MODIFIER &&
                        method.parameterTypes.map { it.toString() } == listOf(MODIFIER, "F")
                } &&
                classDef.methods.any { method ->
                    method.name == "y" && method.returnType.toString() == MODIFIER &&
                        method.parameterTypes.map { it.toString() } ==
                        listOf(MODIFIER, VERTICAL, "Z")
                }
            ) {
                sizeKt += classDef.type
            }
            if (classDef.type == ALIGNMENT_COMPANION) {
                val verticals = classDef.fields.filter { it.type.toString() == VERTICAL }
                require(verticals.size == 3) {
                    "Smooth video seek bar: unexpected Alignment companion"
                }
                bottom = verticals.last().name
            }
        }
        require(sizeKt.size == 1 && bottom != null) {
            "Smooth video seek bar: SizeKt/Bottom not found (${sizeKt.size})"
        }

        // Enlarge the touch area upward only. Inserted at the slider
        // call, before the smoothing insertion below it, so the slider
        // index is still the one found above. Skipped if a previous
        // application already added the helpers.
        val touchExists = chrome.methods.any { it.name == TOUCH }
        if (!touchExists) {
            scrubber.addInstructions(
                slider,
                """
                    invoke-static { v$modifierRegister }, $chromeClass->$TOUCH($MODIFIER)$MODIFIER
                    move-result-object v$modifierRegister
                    invoke-static {}, $chromeClass->$ALIGN()$ALIGNMENT
                    move-result-object v$alignmentRegister
                    const v$heightRegister, 0x42200000
                """
            )
        }

        scrubber.addInstructions(
            insertAt,
            """
                move/from16 v$temp, v$progress
                invoke-static { v$temp, v$dragging, v$composer }, $chromeClass->$SEEK(F$mutableState$COMPOSER)F
                move-result v$temp
                move/from16 v$progress, v$temp
            """
        )

        // State for the jitter fix, kept on the chrome class itself.
        // Re-applying the patch must not duplicate fields or the method.
        val stateFields = listOf(
            "xsLastTarget" to "F",
            "xsLastShown" to "F",
            "xsEmaStep" to "F",
            "xsLastTime" to "J",
            "xsJumping" to "Z",
            "xsNormalSteps" to "I",
            "xsInit" to "Z",
        )
        stateFields.forEach { (name, type) ->
            if (chrome.fields.none { it.name == name }) {
                chrome.fields.add(
                    ImmutableField(chromeClass, name, type, 0xa, null, null, null)
                        .toMutable()
                )
            }
        }
        // Touch-height helpers, kept on the chrome class itself.
        if (chrome.fields.none { it.name == "xsAlignField" }) {
            chrome.fields.add(
                ImmutableField(chromeClass, "xsAlignField", ALIGNMENT, 0xa, null, null, null)
                    .toMutable()
            )
        }
        if (!touchExists) {
            val touch = ImmutableMethod(
                chromeClass,
                TOUCH,
                listOf(ImmutableMethodParameter(MODIFIER, null, null)),
                MODIFIER,
                0x9, // public static
                null,
                null,
                ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList())
            ).toMutable()
            // modifier.height(24.dp).wrapContentHeight(Bottom, unbounded)
            touch.addInstructions(
                0,
                """
                    const v0, 0x41c00000
                    invoke-static { p0, v0 }, ${sizeKt.single()}->i(${MODIFIER}F)$MODIFIER
                    move-result-object v0
                    sget-object v1, $ALIGNMENT_COMPANION->$bottom:$VERTICAL
                    const/4 v2, 0x1
                    invoke-static { v0, v1, v2 }, ${sizeKt.single()}->y($MODIFIER${VERTICAL}Z)$MODIFIER
                    move-result-object v0
                    return-object v0
                """
            )
            chrome.methods.add(touch)

            val align = ImmutableMethod(
                chromeClass,
                ALIGN,
                emptyList(),
                ALIGNMENT,
                0x9, // public static
                null,
                null,
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())
            ).toMutable()
            // BiasAlignment(0, 0.44), cached: keeps the track centred in
            // the old 24 dp slot inside the 40 dp tall slider.
            align.addInstructions(
                0,
                """
                    sget-object v0, $chromeClass->xsAlignField:$ALIGNMENT
                    if-nez v0, :done
                    new-instance v0, $ALIGNMENT
                    const/4 v1, 0x0
                    const v2, 0x3ee147ae
                    invoke-direct { v0, v1, v2 }, $ALIGNMENT-><init>(FF)V
                    sput-object v0, $chromeClass->xsAlignField:$ALIGNMENT
                    :done
                    return-object v0
                """
            )
            chrome.methods.add(align)
        }
        if (chrome.methods.any { it.name == SEEK }) return@execute

        val seek = ImmutableMethod(
            chromeClass,
            SEEK,
            listOf("F", mutableState, COMPOSER).map { ImmutableMethodParameter(it, null, null) },
            "F",
            0x9, // public static
            null,
            null,
            ImmutableMethodImplementation(24, emptyList(), emptyList(), emptyList())
        ).toMutable()

        // Normal playback: linear tween whose duration matches the observed
        // progress-step interval, so the bar moves at constant speed instead
        // of surging and stalling behind an ease-out chase. The shown value
        // never goes below the previous one for small backward corrections,
        // so they hold briefly instead of trembling. Large tap/skip deltas
        // keep the original 300 ms ease-out glide, clamp-exempt and latched
        // until arrival or two normal steps. A large backward jump landing
        // near zero is a new video (or a loop restart), not a skip: it snaps
        // straight to the actual progress and resets all state, otherwise
        // the clamp/latch would leave the bar stuck at the previous video's
        // position. Dragging snaps.
        seek.addInstructions(
            0,
            """
                cmpg-float v0, p0, p0
                if-eqz v0, :not_nan
                return p0

                :not_nan
                invoke-interface { p1 }, $STATE_GET)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Ljava/lang/Boolean;
                invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                if-eqz v0, :normal

                sput p0, $chromeClass->xsLastTarget:F
                sput p0, $chromeClass->xsLastShown:F
                const/4 v0, 0x0
                sput v0, $chromeClass->xsEmaStep:F
                sput-boolean v0, $chromeClass->xsJumping:Z
                sput v0, $chromeClass->xsNormalSteps:I
                const/4 v0, 0x1
                sput-boolean v0, $chromeClass->xsInit:Z
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide v9
                sput-wide v9, $chromeClass->xsLastTime:J
                invoke-static {}, Landroidx/compose/animation/core/g;->r()Landroidx/compose/animation/core/r1;
                move-result-object v1
                goto :animate

                :normal
                sget-boolean v0, $chromeClass->xsInit:Z
                if-nez v0, :initialized
                sput p0, $chromeClass->xsLastTarget:F
                sput p0, $chromeClass->xsLastShown:F
                const/4 v0, 0x0
                sput v0, $chromeClass->xsEmaStep:F
                sput-boolean v0, $chromeClass->xsJumping:Z
                sput v0, $chromeClass->xsNormalSteps:I
                const/4 v0, 0x1
                sput-boolean v0, $chromeClass->xsInit:Z
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide v9
                sput-wide v9, $chromeClass->xsLastTime:J
                const/16 v7, 0x2bc
                goto :linear

                :initialized
                sget v14, $chromeClass->xsLastTarget:F
                sub-float v3, p0, v14
                const/4 v0, 0x0
                cmpg-float v0, v3, v0
                if-gez v0, :delta_positive
                neg-float v4, v3
                goto :delta_done

                :delta_positive
                move v4, v3

                :delta_done
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide v9
                sget-wide v11, $chromeClass->xsLastTime:J
                sub-long v11, v9, v11
                long-to-int v8, v11

                # New video / loop restart: a backward jump landing near
                # zero snaps to the actual progress and resets state (EMA,
                # clamp, latch) instead of gliding or holding the previous
                # video's position. Two shapes: landing within 2% after
                # dropping more than 1%, or landing within 5% after
                # dropping more than 10% (first report already a moment in).
                const v0, 0x3ca3d70a
                cmpg-float v15, p0, v0
                if-gtz v15, :near_zero_wide
                const v0, 0xbc23d70a
                cmpg-float v15, v3, v0
                if-ltz v15, :snap_reset
                goto :not_new_video

                :near_zero_wide
                const v0, 0x3d4ccccd
                cmpg-float v15, p0, v0
                if-gtz v15, :not_new_video
                const v0, 0xbdcccccd
                cmpg-float v15, v3, v0
                if-gez v15, :not_new_video

                :snap_reset
                sput p0, $chromeClass->xsLastTarget:F
                sput p0, $chromeClass->xsLastShown:F
                const/4 v0, 0x0
                sput v0, $chromeClass->xsEmaStep:F
                sput-boolean v0, $chromeClass->xsJumping:Z
                sput v0, $chromeClass->xsNormalSteps:I
                const/4 v0, 0x1
                sput-boolean v0, $chromeClass->xsInit:Z
                sput-wide v9, $chromeClass->xsLastTime:J
                invoke-static {}, Landroidx/compose/animation/core/g;->r()Landroidx/compose/animation/core/r1;
                move-result-object v1
                goto :animate

                :not_new_video
                const/4 v0, 0x0
                cmpg-float v0, v4, v0
                if-eqz v0, :spec

                sget v5, $chromeClass->xsEmaStep:F
                const v6, 0x40c00000
                mul-float v6, v5, v6
                const v0, 0x3c23d70a
                cmpg-float v15, v6, v0
                if-gez v15, :threshold_ready
                move v6, v0

                :threshold_ready
                cmpg-float v15, v4, v6
                if-lez v15, :normal_step
                const/4 v0, 0x1
                sput-boolean v0, $chromeClass->xsJumping:Z
                const/4 v0, 0x0
                sput v0, $chromeClass->xsNormalSteps:I
                goto :record

                :normal_step
                const/4 v0, 0x0
                cmpg-float v15, v3, v0
                if-lez v15, :ema_done
                cmpg-float v15, v5, v0
                if-gtz v15, :ema_update
                const v0, 0x3ca3d70a
                cmpg-float v15, v4, v0
                if-lez v15, :ema_first
                move v5, v0
                goto :ema_store

                :ema_first
                move v5, v4
                goto :ema_store

                :ema_update
                const v0, 0x3f4ccccd
                mul-float v5, v5, v0
                const v0, 0x3e4ccccd
                mul-float v0, v4, v0
                add-float v5, v5, v0

                :ema_store
                sput v5, $chromeClass->xsEmaStep:F

                :ema_done
                sget-boolean v0, $chromeClass->xsJumping:Z
                if-eqz v0, :record
                sget v15, $chromeClass->xsNormalSteps:I
                add-int/lit8 v15, v15, 0x1
                sput v15, $chromeClass->xsNormalSteps:I
                const/4 v0, 0x2
                if-lt v15, v0, :record
                const/4 v0, 0x0
                sput-boolean v0, $chromeClass->xsJumping:Z

                :record
                sput p0, $chromeClass->xsLastTarget:F
                sput-wide v9, $chromeClass->xsLastTime:J

                :spec
                sget-boolean v0, $chromeClass->xsJumping:Z
                if-eqz v0, :bucket
                const/16 v7, 0x12c
                sget-object v9, Landroidx/compose/animation/core/f0;->b:Landroidx/compose/animation/core/x;
                goto :tween

                :bucket
                const/16 v0, 0x140
                if-gt v8, v0, :bucket_560
                const/16 v7, 0x190
                goto :linear

                :bucket_560
                const/16 v0, 0x230
                if-gt v8, v0, :bucket_900
                const/16 v7, 0x2bc
                goto :linear

                :bucket_900
                const/16 v0, 0x384
                if-gt v8, v0, :bucket_else
                const/16 v7, 0x3e8
                goto :linear

                :bucket_else
                const/16 v7, 0x4b0

                :linear
                new-instance v9, Landroidx/compose/animation/core/x;
                const/4 v10, 0x0
                const/4 v11, 0x0
                const/high16 v12, 0x3f800000
                const/high16 v13, 0x3f800000
                invoke-direct { v9, v10, v11, v12, v13 }, Landroidx/compose/animation/core/x;-><init>(FFFF)V

                :tween
                const/4 v8, 0x0
                const/4 v10, 0x2
                invoke-static { v7, v8, v9, v10 }, Landroidx/compose/animation/core/g;->t(IILandroidx/compose/animation/core/d0;I)Landroidx/compose/animation/core/r2;
                move-result-object v1

                :animate
                move v0, p0
                const-string v2, "xsSeek"
                const/4 v3, 0x0
                move-object v4, p2
                const/4 v5, 0x0
                const/16 v6, 0x14
                invoke-static/range { v0 .. v6 }, Landroidx/compose/animation/core/j;->b(FLandroidx/compose/animation/core/o;Ljava/lang/String;Lkotlin/jvm/functions/Function1;${COMPOSER}II)Landroidx/compose/animation/core/h;
                move-result-object v0
                invoke-virtual { v0 }, Landroidx/compose/animation/core/h;->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Ljava/lang/Float;
                invoke-virtual { v0 }, Ljava/lang/Float;->floatValue()F
                move-result v14

                sget-boolean v0, $chromeClass->xsJumping:Z
                if-eqz v0, :clamp
                sub-float v15, p0, v14
                const/4 v0, 0x0
                cmpg-float v0, v15, v0
                if-gez v0, :arrival_check
                neg-float v15, v15

                :arrival_check
                const v0, 0x3a83126f
                cmpg-float v0, v15, v0
                if-gtz v0, :store_shown
                const/4 v0, 0x0
                sput-boolean v0, $chromeClass->xsJumping:Z
                goto :store_shown

                :clamp
                sget v15, $chromeClass->xsLastShown:F
                cmpg-float v0, v14, v15
                if-gez v0, :store_shown
                # Only small backward corrections hold. If the actual
                # progress is far below the shown value (new video whose
                # first report missed the near-zero snap, or a backward
                # glide whose latch already cleared), follow the animated
                # value instead of freezing at the old position.
                sub-float v4, v15, p0
                const v3, 0x3d4ccccd
                cmpg-float v0, v4, v3
                if-gtz v0, :store_shown
                move v14, v15

                :store_shown
                sput v14, $chromeClass->xsLastShown:F
                return v14
            """
        )
        chrome.methods.add(seek)
    }
}
