package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val SPEED_HELPER = "Lio/github/xxlc/extension/grok/VideoSpeedHelper;"

private object LightboxTextPillFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_CONTROLS,
    name = GrokNames.LIGHTBOX_TEXT_PILL_METHOD,
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
        GrokNames.BACKDROP_STATE,
        GrokNames.MODIFIER,
        GrokNames.COMPOSER,
        "I",
    ),
    filters = listOf(
        literal(GrokNames.LIGHTBOX_TEXT_PILL_GROUP_KEY),
        fieldAccess(definingClass = GrokNames.TYPOGRAPHY, name = "i", type = GrokNames.TEXT_STYLE, opcode = Opcode.IGET_OBJECT),
    ),
)

private object GenericPairClickFingerprint : Fingerprint(
    definingClass = GrokNames.GENERIC_PAIR_CLICK,
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = GrokNames.GENERIC_PAIR_CLICK, name = "a", type = "B", opcode = Opcode.IGET_BYTE),
        opcode(Opcode.PACKED_SWITCH),
    ),
)

private object LightboxBottomControlsFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_BOTTOM_CONTROLS_LAMBDA,
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        literal(GrokNames.LIGHTBOX_SEEKBAR_GROUP_KEY),
        methodCall(definingClass = GrokNames.LIGHTBOX_CONTROLS, name = GrokNames.LIGHTBOX_SEEKBAR_METHOD, returnType = "V"),
    ),
)

private object SeekbarEffectFingerprint : Fingerprint(
    definingClass = GrokNames.SEEKBAR_EFFECT_LAMBDA,
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(definingClass = GrokNames.SEEKBAR_EFFECT_LAMBDA, name = "b", type = GrokNames.VIDEO_CONTROLLER, opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = GrokNames.SEEKBAR_DISPOSE_RESULT, name = "<init>"),
    ),
)

private object SeekbarDisposeFingerprint : Fingerprint(
    definingClass = GrokNames.SEEKBAR_DISPOSE_RESULT,
    name = "dispose",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = GrokNames.SEEKBAR_DISPOSE_RESULT, name = "b", type = GrokNames.VIDEO_CONTROLLER, opcode = Opcode.IGET_OBJECT),
        opcode(Opcode.PACKED_SWITCH),
    ),
)

@Suppress("unused")
val videoSpeedPatch = bytecodePatch(
    name = "Video playback speed",
    description = "Add a frosted-glass playback speed button (1x, 1.25x, 1.5x, 2x, 0.5x, 0.75x) to the left of the video progress bar in the Imagine media viewer, and reset playback speed to 1x when leaving the video viewer.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    extendWith("extensions/extension.mpe")

    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute

        // 1. Enable compact pill styling in Ljc/e;->z whenever p3 (Modifier) is non-null and not Modifier.Companion.
        LightboxTextPillFingerprint.method.apply {
            requireRegisterCount(33) // .locals 27; p0=v27..p3=v30..p5=v32.
            val instructions = implementation!!.instructions
            val endIndex = indexOfReference(Opcode.INVOKE_VIRTUAL, GrokNames.COMPOSER_END)
            val recompMoveIndex = endIndex - 4 // move-object/from16 v6, v25 before goto -> w()
            val fontIndex = indexOfReference(
                Opcode.IGET_OBJECT,
                "${GrokNames.TYPOGRAPHY}->i:${GrokNames.TEXT_STYLE}",
            )
            val padCallIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "${GrokNames.PADDING_MODIFIERS}->B(${GrokNames.MODIFIER}FFI)${GrokNames.MODIFIER}",
            )
            val padConstIndex = padCallIndex - 3
            val heightCallIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "${GrokNames.LAYOUT}->h(${GrokNames.MODIFIER}F)${GrokNames.MODIFIER}",
            )
            val heightConstIndex = heightCallIndex - 1

            requireRegisters(recompMoveIndex, 6, 25)
            requireRegisters(fontIndex, 0, 0)
            requireRegisters(padConstIndex, 1)
            requireRegisters(padCallIndex, 0, 1, 6, 2)
            requireRegisters(heightConstIndex, 3)
            requireRegisters(heightCallIndex, 0, 3)
            requireRegisters(heightCallIndex + 1, 3)

            // Apply bottom-to-top so earlier indices stay valid.
            replaceInstruction(recompMoveIndex, "move-object/from16 v6, p3")

            replaceInstruction(fontIndex, "nop")
            addInstructionsAtControlFlowLabel(
                fontIndex,
                """
                    move-object/from16 v1, p3
                    if-eqz v1, :default_pill_font
                    move-object/from16 v2, v17
                    if-eq v1, v2, :default_pill_font
                    iget-object v0, v0, ${GrokNames.TYPOGRAPHY}->j:${GrokNames.TEXT_STYLE}
                    goto :pill_font_ready
                    :default_pill_font
                    iget-object v0, v0, ${GrokNames.TYPOGRAPHY}->i:${GrokNames.TEXT_STYLE}
                    :pill_font_ready
                    nop
                """,
            )

            addInstructionsWithLabels(
                padConstIndex + 1,
                """
                    move-object/from16 v2, p3
                    if-eqz v2, :default_pill_pad
                    move-object/from16 v6, v17
                    if-eq v2, v6, :default_pill_pad
                    const/high16 v1, 0x41200000
                    :default_pill_pad
                    nop
                """,
            )

            addInstructionsAtControlFlowLabel(
                heightConstIndex,
                """
                    move-object/from16 v5, p3
                    if-eqz v5, :default_pill_height
                    if-eq v5, v0, :default_pill_height
                    move-object v3, v5
                    goto :pill_height_ready
                    :default_pill_height
                    nop
                """,
                ExternalLabel("pill_height_ready", heightCallIndex + 2),
            )
        }

        // 2. Handle discriminator 0x7f in Lij0/o;->invoke to cycle ExoPlayer playback speed and update state.
        GenericPairClickFingerprint.method.apply {
            requireRegisterCount(7)
            addInstructionsWithLabels(
                0,
                """
                    iget-byte v0, p0, ${GrokNames.GENERIC_PAIR_CLICK}->a:B
                    const/16 v1, ${GrokNames.VIDEO_SPEED_CLICK_DISCRIMINATOR}
                    if-ne v0, v1, :original_pair_click
                    iget-object v0, p0, ${GrokNames.GENERIC_PAIR_CLICK}->b:Ljava/lang/Object;
                    check-cast v0, ${GrokNames.VIDEO_CONTROLLER}
                    iget-object v1, p0, ${GrokNames.GENERIC_PAIR_CLICK}->c:Ljava/lang/Object;
                    check-cast v1, Ljo/l1;
                    invoke-interface {v1}, Ljo/h3;->getValue()Ljava/lang/Object;
                    move-result-object v2
                    check-cast v2, Ljava/lang/String;
                    invoke-static {v2}, $SPEED_HELPER->nextSpeed(Ljava/lang/String;)F
                    move-result v3
                    invoke-static {v0, v3}, $SPEED_HELPER->syncActive(Ljava/lang/Object;F)V
                    invoke-virtual {v0}, ${GrokNames.VIDEO_CONTROLLER}->b()Landroidx/media3/exoplayer/ExoPlayer;
                    move-result-object v0
                    new-instance v4, ${GrokNames.MEDIA3_PLAYBACK_PARAMS}
                    invoke-direct {v4, v3}, ${GrokNames.MEDIA3_PLAYBACK_PARAMS}-><init>(F)V
                    invoke-interface {v0, v4}, ${GrokNames.MEDIA3_PLAYER}->b(${GrokNames.MEDIA3_PLAYBACK_PARAMS})V
                    invoke-static {v3}, $SPEED_HELPER->formatSpeed(F)Ljava/lang/String;
                    move-result-object v2
                    invoke-interface {v1, v2}, Ljo/l1;->setValue(Ljava/lang/Object;)V
                    sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object v0
                    :original_pair_click
                    nop
                """,
            )
        }

        // 3. Replace the standalone seekbar inside replace group -0x7196740d with Row(SpeedPill, WeightedSeekBar).
        LightboxBottomControlsFingerprint.method.apply {
            requireRegisterCount(22)
            val instructions = implementation!!.instructions
            val groupKeyIndex = instructions.withIndex().single { (_, instruction) ->
                instruction.opcode == Opcode.CONST &&
                    (instruction as? NarrowLiteralInstruction)?.narrowLiteral == GrokNames.LIGHTBOX_SEEKBAR_GROUP_KEY
            }.index
            val seekBarCallIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "${GrokNames.LIGHTBOX_CONTROLS}->${GrokNames.LIGHTBOX_SEEKBAR_METHOD}(${GrokNames.VIDEO_CONTROLLER}${GrokNames.PADDING_VALUES}${GrokNames.MODIFIER}${GrokNames.COMPOSER}I)V",
            )
            check(
                instructions[groupKeyIndex + 1].opcode == Opcode.INVOKE_VIRTUAL &&
                    (instructions[groupKeyIndex + 1] as? ReferenceInstruction)?.reference?.toString() ==
                    "${GrokNames.COMPOSER}->i0(I)V",
            ) {
                "Video seekbar replace-group open does not match original smali: $this"
            }
            requireRegisters(groupKeyIndex + 1, 5, 0)
            requireRegisters(seekBarCallIndex, 0, 1, 2, 5, 3)
            check(
                instructions[seekBarCallIndex + 1].opcode == Opcode.CONST_4 &&
                    instructions[seekBarCallIndex + 2].opcode == Opcode.INVOKE_VIRTUAL &&
                    (instructions[seekBarCallIndex + 2] as? ReferenceInstruction)?.reference?.toString() ==
                    "${GrokNames.COMPOSER}->s(Z)V",
            ) {
                "Video seekbar replace-group close does not match original smali: $this"
            }
            val replaceStart = groupKeyIndex + 2
            val removeCount = seekBarCallIndex - replaceStart + 1
            check(removeCount == 11) {
                "Expected 11 seekbar instructions in replace group, found $removeCount: $this"
            }

            removeInstructions(replaceStart, removeCount)
            addInstructionsWithLabels(
                replaceStart,
                """
                    move-object/from16 v0, p0
                    iget-object v1, v0, ${GrokNames.LIGHTBOX_BOTTOM_CONTROLS_LAMBDA}->d:${GrokNames.VIDEO_PLAYBACK_HOST}
                    iget-object v7, v1, ${GrokNames.VIDEO_PLAYBACK_HOST}->b:${GrokNames.VIDEO_CONTROLLER}
                    iget-object v8, v0, ${GrokNames.LIGHTBOX_BOTTOM_CONTROLS_LAMBDA}->j:${GrokNames.BACKDROP_STATE}
                    invoke-virtual {v5}, ${GrokNames.COMPOSER_REMEMBERED}
                    move-result-object v9
                    sget-object v10, Ljo/m;->a:Ljo/a1;
                    if-ne v9, v10, :speed_state_ready
                    invoke-static {}, $SPEED_HELPER->initialLabel()Ljava/lang/String;
                    move-result-object v1
                    invoke-static {v1}, ${GrokNames.COMPOSE_EFFECTS}->F(Ljava/lang/Object;)Ljo/x1;
                    move-result-object v9
                    invoke-virtual {v5, v9}, ${GrokNames.COMPOSER_UPDATE}
                    :speed_state_ready
                    check-cast v9, Ljo/l1;
                    invoke-interface {v9}, Ljo/h3;->getValue()Ljava/lang/Object;
                    move-result-object v13
                    check-cast v13, Ljava/lang/String;
                    invoke-static {v13}, $SPEED_HELPER->parseSpeed(Ljava/lang/String;)F
                    move-result v1
                    invoke-static {v7, v1}, $SPEED_HELPER->syncActive(Ljava/lang/Object;F)V
                    invoke-virtual {v7}, ${GrokNames.VIDEO_CONTROLLER}->b()Landroidx/media3/exoplayer/ExoPlayer;
                    move-result-object v2
                    invoke-interface {v2}, ${GrokNames.MEDIA3_PLAYER}->c()${GrokNames.MEDIA3_PLAYBACK_PARAMS}
                    move-result-object v3
                    iget v3, v3, ${GrokNames.MEDIA3_PLAYBACK_PARAMS}->a:F
                    cmpl-float v3, v3, v1
                    if-eqz v3, :speed_synced
                    new-instance v3, ${GrokNames.MEDIA3_PLAYBACK_PARAMS}
                    invoke-direct {v3, v1}, ${GrokNames.MEDIA3_PLAYBACK_PARAMS}-><init>(F)V
                    invoke-interface {v2, v3}, ${GrokNames.MEDIA3_PLAYER}->b(${GrokNames.MEDIA3_PLAYBACK_PARAMS})V
                    :speed_synced
                    new-instance v1, Ldn/l;
                    new-instance v2, Lct0/k;
                    const/16 v3, 0xb
                    invoke-direct {v2, v3}, Lct0/k;-><init>(B)V
                    const/high16 v3, 0x40800000
                    const/4 v4, 0x1
                    invoke-direct {v1, v3, v4, v2}, Ldn/l;-><init>(FZLdn/m;)V
                    sget-object v2, Lzo/b;->k:Lzo/h;
                    sget-object v11, Lzo/m;->a:Lzo/m;
                    const/high16 v3, 0x3f800000
                    invoke-static {v11, v3}, ${GrokNames.LAYOUT}->f(${GrokNames.MODIFIER}F)${GrokNames.MODIFIER}
                    move-result-object v3
                    const/high16 v4, 0x41800000
                    const/4 v6, 0x0
                    const/4 v12, 0x2
                    invoke-static {v3, v4, v6, v12}, ${GrokNames.PADDING_MODIFIERS}->B(${GrokNames.MODIFIER}FFI)${GrokNames.MODIFIER}
                    move-result-object v3
                    const/16 v4, 0x36
                    invoke-static {v1, v2, v5, v4}, Ldn/m2;->a(Ldn/k;Lzo/h;${GrokNames.COMPOSER}I)Ldn/o2;
                    move-result-object v1
                    iget-wide v14, v5, ${GrokNames.COMPOSER}->U:J
                    invoke-static {v14, v15}, Ljava/lang/Long;->hashCode(J)I
                    move-result v2
                    invoke-virtual {v5}, ${GrokNames.COMPOSER}->n()Lto/h;
                    move-result-object v4
                    invoke-static {v5, v3}, Lur/c;->j(${GrokNames.COMPOSER}${GrokNames.MODIFIER})${GrokNames.MODIFIER}
                    move-result-object v3
                    invoke-virtual {v5}, ${GrokNames.COMPOSER}->m0()V
                    iget-boolean v6, v5, ${GrokNames.COMPOSER}->T:Z
                    if-eqz v6, :row_reuse_node
                    sget-object v6, Laq/h0;->q1:La30/t;
                    invoke-virtual {v5, v6}, ${GrokNames.COMPOSER}->m(Lkotlin/jvm/functions/Function0;)V
                    goto :row_node_ready
                    :row_reuse_node
                    invoke-virtual {v5}, ${GrokNames.COMPOSER}->v0()V
                    :row_node_ready
                    sget-object v6, Laq/e;->e:Lad/x;
                    invoke-static {v1, v5, v6}, ${GrokNames.COMPOSE_EFFECTS}->S(Ljava/lang/Object;${GrokNames.COMPOSER}Lkotlin/jvm/functions/Function2;)V
                    sget-object v6, Laq/e;->d:Lad/x;
                    invoke-static {v4, v5, v6}, ${GrokNames.COMPOSE_EFFECTS}->S(Ljava/lang/Object;${GrokNames.COMPOSER}Lkotlin/jvm/functions/Function2;)V
                    sget-object v6, Laq/e;->f:Lad/x;
                    invoke-static {v2, v5, v6, v5}, La0/n;->w(I${GrokNames.COMPOSER}Lad/x;${GrokNames.COMPOSER})V
                    sget-object v6, Laq/e;->c:Lad/x;
                    invoke-static {v3, v5, v6}, ${GrokNames.COMPOSE_EFFECTS}->S(Ljava/lang/Object;${GrokNames.COMPOSER}Lkotlin/jvm/functions/Function2;)V
                    invoke-virtual {v5, v7}, ${GrokNames.COMPOSER}->j(Ljava/lang/Object;)Z
                    move-result v1
                    invoke-virtual {v5}, ${GrokNames.COMPOSER_REMEMBERED}
                    move-result-object v2
                    if-nez v1, :create_speed_click
                    if-ne v2, v10, :speed_click_ready
                    :create_speed_click
                    new-instance v2, ${GrokNames.GENERIC_PAIR_CLICK}
                    const/16 v1, ${GrokNames.VIDEO_SPEED_CLICK_DISCRIMINATOR}
                    invoke-direct {v2, v7, v9, v1}, ${GrokNames.GENERIC_PAIR_CLICK}-><init>(Ljava/lang/Object;Ljava/lang/Object;B)V
                    invoke-virtual {v5, v2}, ${GrokNames.COMPOSER_UPDATE}
                    :speed_click_ready
                    move-object v14, v2
                    check-cast v14, Lkotlin/jvm/functions/Function0;
                    const/high16 v1, 0x42280000
                    const/4 v2, 0x0
                    const/4 v3, 0x2
                    invoke-static {v11, v1, v2, v3}, ${GrokNames.LAYOUT}->x(${GrokNames.MODIFIER}FFI)${GrokNames.MODIFIER}
                    move-result-object v1
                    const/high16 v2, 0x41d00000
                    invoke-static {v1, v2}, ${GrokNames.LAYOUT}->h(${GrokNames.MODIFIER}F)${GrokNames.MODIFIER}
                    move-result-object v16
                    move-object v15, v8
                    move-object/from16 v17, v5
                    const/16 v18, 0x0
                    invoke-static/range {v13 .. v18}, ${GrokNames.LIGHTBOX_CONTROLS}->${GrokNames.LIGHTBOX_TEXT_PILL_METHOD}(Ljava/lang/String;Lkotlin/jvm/functions/Function0;${GrokNames.BACKDROP_STATE}${GrokNames.MODIFIER}${GrokNames.COMPOSER}I)V
                    const/high16 v1, 0x41000000
                    const/4 v2, 0x0
                    const/4 v3, 0x2
                    invoke-static {v1, v2, v3}, ${GrokNames.PADDING_MODIFIERS}->b(FFI)${GrokNames.PADDING_VALUES}
                    move-result-object v1
                    new-instance v2, Ldn/s1;
                    const/high16 v3, 0x3f800000
                    const/4 v4, 0x1
                    invoke-direct {v2, v3, v4}, Ldn/s1;-><init>(FZ)V
                    invoke-static {v2}, Lum/j0;->l(${GrokNames.MODIFIER})${GrokNames.MODIFIER}
                    move-result-object v2
                    const/16 v3, 0x1b0
                    invoke-static {v7, v1, v2, v5, v3}, ${GrokNames.LIGHTBOX_CONTROLS}->${GrokNames.LIGHTBOX_SEEKBAR_METHOD}(${GrokNames.VIDEO_CONTROLLER}${GrokNames.PADDING_VALUES}${GrokNames.MODIFIER}${GrokNames.COMPOSER}I)V
                    const/4 v1, 0x1
                    invoke-virtual {v5, v1}, ${GrokNames.COMPOSER}->s(Z)V
                """,
            )
        }

        // 4. Track live Ljc/e;->B DisposableEffect registrations (a == 1) so outgoing seekbar
        //    disposals during video-to-video swipes never clobber the active video's selected speed.
        SeekbarEffectFingerprint.method.apply {
            requireRegisterCount(5)
            val instructions = implementation!!.instructions
            val firstReturnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            check(
                firstReturnIndex >= 5 &&
                    instructions[firstReturnIndex - 5].opcode == Opcode.CONST_4,
            ) {
                "Lightbox seekbar DisposableEffect registration does not match original smali: $this"
            }
            requireRegisters(firstReturnIndex - 4, 1, 3)
            requireRegisters(firstReturnIndex, 4)

            addInstruction(
                firstReturnIndex,
                "invoke-static {v1}, $SPEED_HELPER->onSeekbarRemembered(Ljava/lang/Object;)V",
            )
        }

        // 5. Reset the Activity-wide ExoPlayer singleton back to 1.0x when the last active
        //    Ljc/e;->B DisposableEffect (a == 1) disposes without a replacement video seekbar.
        SeekbarDisposeFingerprint.method.apply {
            requireRegisterCount(5)
            val controllerLoadIndex = indexOfReference(
                Opcode.IGET_OBJECT,
                "${GrokNames.SEEKBAR_DISPOSE_RESULT}->b:${GrokNames.VIDEO_CONTROLLER}",
            )
            requireRegisters(controllerLoadIndex, 3, 4)
            val firstReturnIndex = implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
            check(firstReturnIndex > controllerLoadIndex) {
                "Lightbox seekbar dispose return does not match original smali: $this"
            }

            addInstructionsAtControlFlowLabel(
                firstReturnIndex,
                """
                    invoke-static {v3}, $SPEED_HELPER->shouldResetOnDispose(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :skip_speed_reset
                    invoke-virtual {v3}, ${GrokNames.VIDEO_CONTROLLER}->b()Landroidx/media3/exoplayer/ExoPlayer;
                    move-result-object v0
                    sget-object v1, ${GrokNames.MEDIA3_PLAYBACK_PARAMS}->d:${GrokNames.MEDIA3_PLAYBACK_PARAMS}
                    invoke-interface {v0, v1}, ${GrokNames.MEDIA3_PLAYER}->b(${GrokNames.MEDIA3_PLAYBACK_PARAMS})V
                    :skip_speed_reset
                    nop
                """,
            )
        }
    }
}
