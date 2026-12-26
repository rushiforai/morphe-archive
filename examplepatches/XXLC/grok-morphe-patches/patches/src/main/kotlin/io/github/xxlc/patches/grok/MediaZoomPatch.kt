package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ZOOM_HELPER = "Lio/github/xxlc/extension/grok/MediaZoomHelper;"

private object LightboxZoomGestureFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_ZOOM_GESTURE,
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.LIGHTBOX_ZOOM_GESTURE,
            name = "o",
            type = "B",
            opcode = Opcode.IGET_BYTE,
        ),
        fieldAccess(
            definingClass = GrokNames.LIGHTBOX_ZOOM_STATE,
            name = "a",
            type = "Ljo/t1;",
            opcode = Opcode.IGET_OBJECT,
        ),
        methodCall(
            definingClass = GrokNames.TRANSFORM_GESTURES_HELPER,
            name = "u",
            returnType = "F",
        ),
    ),
)

private object LightboxMediaItemFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_CONTROLS,
    name = GrokNames.LIGHTBOX_MEDIA_ITEM_METHOD,
    isStatic = true,
    returnType = "V",
    filters = listOf(
        literal(GrokNames.LIGHTBOX_MEDIA_ITEM_GROUP_KEY),
        methodCall(definingClass = GrokNames.LIGHTBOX_ZOOM_STATE, name = "<init>"),
        methodCall(definingClass = GrokNames.COMPOSE_EFFECTS, name = "j", returnType = "V"),
    ),
)

private object LightboxResetBackLambdaFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_RESET_BACK_LAMBDA,
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.LIGHTBOX_RESET_BACK_LAMBDA,
            name = "a",
            type = "B",
            opcode = Opcode.IGET_BYTE,
        ),
        opcode(Opcode.PACKED_SWITCH),
    ),
)

private object LightboxHorizontalPagerLockFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_CHROME_STATE,
    name = GrokNames.LIGHTBOX_PAGER_LOCK_METHOD,
    isStatic = false,
    returnType = "Z",
    parameters = listOf(GrokNames.LIGHTBOX_CHROME_MODE),
    filters = listOf(
        methodCall(definingClass = GrokNames.LIGHTBOX_CHROME_STATE, name = "b", returnType = "Z"),
    ),
)

private object LightboxVerticalPagerLockFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_FEED_LOCK_LAMBDA,
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = GrokNames.LIGHTBOX_CHROME_STATE, name = "c", returnType = "Z"),
        methodCall(definingClass = GrokNames.LIGHTBOX_CHROME_STATE, name = "b", returnType = "Z"),
    ),
)

@Suppress("unused")
val mediaZoomPatch = bytecodePatch(
    name = "Persistent media zoom",
    description = "Keep pinch-to-zoom scale on images and videos in the Imagine media viewer after releasing fingers, support smooth one-finger and two-finger panning within bounds while locking page swipes, and reset zoom on double-tap or Back.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    extendWith("extensions/extension.mpe")

    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute

        // 1. Replace discriminator 0 (pinch zoom) at entry of Ljc/r0;->invokeSuspend with persistent
        //    pinch-to-zoom, bounded 1-finger and 2-finger panning, and double-tap reset while zoomed.
        //    Leaving discriminator 1 (region-edit drawing) and its code path completely untouched.
        LightboxZoomGestureFingerprint.method.apply {
            requireRegisterCount(26) // .locals 24; p0=v24, p1=v25.
            val originalInstructionCount = implementation!!.instructions.size

            addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p0
                    iget-byte v1, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->o:B
                    if-nez v1, :original_zoom_gesture
                    move-object/from16 v0, p0
                    iget-object v1, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->u:Ljava/lang/Object;
                    check-cast v1, ${GrokNames.LIGHTBOX_ZOOM_STATE}
                    move-object/from16 v16, v1
                    iget-object v2, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->q:Ljava/lang/Object;
                    check-cast v2, ${GrokNames.POINTER_EVENT_SCOPE}
                    move-object/from16 v17, v2
                    sget-object v3, ${GrokNames.COROUTINE_SUSPENDED_CLASS}->a:${GrokNames.COROUTINE_SUSPENDED_CLASS}
                    move-object/from16 v18, v3
                    iget-byte v4, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->p:B
                    if-eqz v4, :zoom_state_0
                    const/4 v5, 0x1
                    if-ne v4, v5, :zoom_not_state_1
                    move-object/from16 v5, p1
                    invoke-static {v5}, ${GrokNames.RESULT_THROW_HELPER}->T(Ljava/lang/Object;)V
                    goto/16 :zoom_after_down
                    :zoom_not_state_1
                    const/4 v5, 0x2
                    if-ne v4, v5, :zoom_not_state_2
                    move-object/from16 v5, p1
                    invoke-static {v5}, ${GrokNames.RESULT_THROW_HELPER}->T(Ljava/lang/Object;)V
                    move-object v14, v5
                    goto/16 :zoom_after_main_event
                    :zoom_not_state_2
                    const/4 v5, 0x3
                    if-ne v4, v5, :zoom_bad_state
                    iget-object v14, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->t:Ljava/lang/Object;
                    check-cast v14, ${GrokNames.POINTER_EVENT}
                    move-object/from16 v5, p1
                    invoke-static {v5}, ${GrokNames.RESULT_THROW_HELPER}->T(Ljava/lang/Object;)V
                    goto/16 :zoom_after_final_event
                    :zoom_bad_state
                    const-string v5, "call to 'resume' before 'invoke' with coroutine"
                    invoke-static {v5}, ${GrokNames.STATE_ERROR_HELPER}->u(Ljava/lang/String;)V
                    const/4 v0, 0x0
                    return-object v0
                    :zoom_state_0
                    move-object/from16 v5, p1
                    invoke-static {v5}, ${GrokNames.RESULT_THROW_HELPER}->T(Ljava/lang/Object;)V
                    iput-object v2, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->q:Ljava/lang/Object;
                    const/4 v5, 0x1
                    iput-byte v5, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->p:B
                    const/4 v6, 0x0
                    const/4 v7, 0x0
                    const/4 v8, 0x2
                    invoke-static {v2, v6, v7, v0, v8}, ${GrokNames.TAP_GESTURES_HELPER}->a(${GrokNames.POINTER_EVENT_SCOPE}Z${GrokNames.POINTER_EVENT_PASS}${GrokNames.CONTINUATION}I)Ljava/lang/Object;
                    move-result-object v5
                    move-object/from16 v3, v18
                    if-ne v5, v3, :zoom_after_down
                    return-object v3
                    :zoom_after_down
                    check-cast v5, ${GrokNames.POINTER_CHANGE}
                    move-object/from16 v6, v16
                    iget-wide v7, v5, ${GrokNames.POINTER_CHANGE}->b:J
                    iget-wide v9, v5, ${GrokNames.POINTER_CHANGE}->c:J
                    iget-object v11, v6, ${GrokNames.LIGHTBOX_ZOOM_STATE}->e:Ljo/x1;
                    invoke-virtual {v11}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v11
                    check-cast v11, Ljava/lang/Boolean;
                    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v11
                    iget-object v12, v6, ${GrokNames.LIGHTBOX_ZOOM_STATE}->a:Ljo/t1;
                    invoke-virtual {v12}, Ljo/t1;->h()F
                    move-result v12
                    invoke-static/range {v6 .. v12}, $ZOOM_HELPER->onDown(Ljava/lang/Object;JJZF)Z
                    move-result v0
                    if-eqz v0, :zoom_loop
                    invoke-virtual {v5}, ${GrokNames.POINTER_CHANGE}->a()V
                    :zoom_loop
                    move-object/from16 v0, p0
                    move-object/from16 v2, v17
                    iput-object v2, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->q:Ljava/lang/Object;
                    const/4 v1, 0x0
                    iput-object v1, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->t:Ljava/lang/Object;
                    const/4 v1, 0x2
                    iput-byte v1, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->p:B
                    sget-object v1, ${GrokNames.POINTER_EVENT_PASS}->b:${GrokNames.POINTER_EVENT_PASS}
                    invoke-virtual {v2, v1, v0}, ${GrokNames.POINTER_EVENT_SCOPE}->a(${GrokNames.POINTER_EVENT_PASS}${GrokNames.CONTINUATION})Ljava/lang/Object;
                    move-result-object v14
                    move-object/from16 v3, v18
                    if-ne v14, v3, :zoom_after_main_event
                    return-object v3
                    :zoom_after_main_event
                    check-cast v14, ${GrokNames.POINTER_EVENT}
                    move-object/from16 v19, v14
                    iget-object v0, v14, ${GrokNames.POINTER_EVENT}->a:Ljava/util/List;
                    invoke-interface {v0}, Ljava/util/List;->size()I
                    move-result v1
                    const/4 v7, 0x0
                    const-wide v8, 0x7fc000007fc00000L
                    const-wide/16 v10, 0x0
                    if-lez v1, :zoom_count_done
                    const/4 v2, 0x0
                    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, ${GrokNames.POINTER_CHANGE}
                    iget-wide v8, v3, ${GrokNames.POINTER_CHANGE}->c:J
                    iget-wide v10, v3, ${GrokNames.POINTER_CHANGE}->b:J
                    :zoom_count_loop
                    if-ge v2, v1, :zoom_count_done
                    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, ${GrokNames.POINTER_CHANGE}
                    iget-boolean v3, v3, ${GrokNames.POINTER_CHANGE}->d:Z
                    if-eqz v3, :zoom_count_next
                    add-int/lit8 v7, v7, 0x1
                    :zoom_count_next
                    add-int/lit8 v2, v2, 0x1
                    goto :zoom_count_loop
                    :zoom_count_done
                    move/from16 v20, v7
                    move-object/from16 v6, v16
                    invoke-static {v14}, ${GrokNames.TRANSFORM_GESTURES_HELPER}->u(${GrokNames.POINTER_EVENT})F
                    move-result v12
                    const/4 v0, 0x0
                    invoke-static {v14, v0}, ${GrokNames.TRANSFORM_GESTURES_HELPER}->r(${GrokNames.POINTER_EVENT}Z)F
                    move-result v13
                    move-object/from16 v0, v17
                    invoke-virtual {v0}, ${GrokNames.POINTER_EVENT_SCOPE}->d()${GrokNames.VIEW_CONFIGURATION}
                    move-result-object v0
                    invoke-interface {v0}, ${GrokNames.VIEW_CONFIGURATION}->g()F
                    move-result v14
                    invoke-static/range {v6 .. v14}, $ZOOM_HELPER->onPointerEvent(Ljava/lang/Object;IJJFFF)I
                    move-result v0
                    if-nez v0, :zoom_not_pass
                    move-object/from16 v0, p0
                    move-object/from16 v1, v17
                    move-object/from16 v14, v19
                    iput-object v1, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->q:Ljava/lang/Object;
                    iput-object v14, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->t:Ljava/lang/Object;
                    const/4 v2, 0x3
                    iput-byte v2, v0, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->p:B
                    sget-object v2, ${GrokNames.POINTER_EVENT_PASS}->c:${GrokNames.POINTER_EVENT_PASS}
                    invoke-virtual {v1, v2, v0}, ${GrokNames.POINTER_EVENT_SCOPE}->a(${GrokNames.POINTER_EVENT_PASS}${GrokNames.CONTINUATION})Ljava/lang/Object;
                    move-result-object v5
                    move-object/from16 v3, v18
                    if-ne v5, v3, :zoom_after_final_event
                    return-object v3
                    :zoom_after_final_event
                    check-cast v5, ${GrokNames.POINTER_EVENT}
                    iget-object v0, v5, ${GrokNames.POINTER_EVENT}->a:Ljava/util/List;
                    invoke-interface {v0}, Ljava/util/List;->size()I
                    move-result v1
                    const/4 v2, 0x0
                    :zoom_final_loop
                    if-ge v2, v1, :zoom_final_ok
                    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, ${GrokNames.POINTER_CHANGE}
                    invoke-virtual {v3}, ${GrokNames.POINTER_CHANGE}->c()Z
                    move-result v3
                    if-eqz v3, :zoom_final_next
                    sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object v0
                    :zoom_final_next
                    add-int/lit8 v2, v2, 0x1
                    goto :zoom_final_loop
                    :zoom_final_ok
                    iget-object v0, v14, ${GrokNames.POINTER_EVENT}->a:Ljava/util/List;
                    invoke-interface {v0}, Ljava/util/List;->size()I
                    move-result v1
                    const/4 v2, 0x0
                    :zoom_final_pressed_loop
                    if-ge v2, v1, :zoom_gesture_end
                    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, ${GrokNames.POINTER_CHANGE}
                    iget-boolean v3, v3, ${GrokNames.POINTER_CHANGE}->d:Z
                    if-eqz v3, :zoom_final_pressed_next
                    goto/16 :zoom_loop
                    :zoom_final_pressed_next
                    add-int/lit8 v2, v2, 0x1
                    goto :zoom_final_pressed_loop
                    :zoom_not_pass
                    const/4 v1, 0x2
                    if-ne v0, v1, :zoom_consume_event
                    move-object/from16 v14, v19
                    new-instance v0, ${GrokNames.CENTROID_FILTER_LAMBDA}
                    const/16 v1, 0x1c
                    invoke-direct {v0, v1}, ${GrokNames.CENTROID_FILTER_LAMBDA}-><init>(B)V
                    const/4 v1, 0x1
                    invoke-static {v14, v1, v0}, ${GrokNames.TRANSFORM_GESTURES_HELPER}->q(${GrokNames.POINTER_EVENT}ZLkotlin/jvm/functions/Function1;)J
                    move-result-wide v9
                    invoke-static {v14}, ${GrokNames.TRANSFORM_GESTURES_HELPER}->s(${GrokNames.POINTER_EVENT})J
                    move-result-wide v11
                    move-object/from16 v5, v16
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->a:Ljo/t1;
                    invoke-virtual {v0}, Ljo/t1;->h()F
                    move-result v6
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->b:Ljo/x1;
                    invoke-virtual {v0}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, ${GrokNames.OFFSET_CLASS}
                    iget-wide v7, v0, ${GrokNames.OFFSET_CLASS}->a:J
                    move-object/from16 v0, v17
                    iget-object v0, v0, ${GrokNames.POINTER_EVENT_SCOPE}->f:${GrokNames.POINTER_INPUT_NODE}
                    iget-wide v13, v0, ${GrokNames.POINTER_INPUT_NODE}->y:J
                    invoke-static/range {v5 .. v14}, $ZOOM_HELPER->computeTransform(Ljava/lang/Object;FJJJJ)Z
                    move-result v0
                    if-eqz v0, :zoom_consume_event
                    invoke-static {v5}, $ZOOM_HELPER->getResultScale(Ljava/lang/Object;)F
                    move-result v1
                    invoke-static {v5}, $ZOOM_HELPER->getResultOffset(Ljava/lang/Object;)J
                    move-result-wide v2
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->b:Ljo/x1;
                    new-instance v4, ${GrokNames.OFFSET_CLASS}
                    invoke-direct {v4, v2, v3}, ${GrokNames.OFFSET_CLASS}-><init>(J)V
                    invoke-virtual {v0, v4}, Ljo/x1;->setValue(Ljava/lang/Object;)V
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->a:Ljo/t1;
                    invoke-virtual {v0, v1}, Ljo/t1;->i(F)V
                    invoke-static {v1}, $ZOOM_HELPER->isScaleZoomed(F)Z
                    move-result v0
                    if-eqz v0, :zoom_consume_event
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->e:Ljo/x1;
                    invoke-virtual {v0}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v1
                    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    if-eq v1, v2, :zoom_consume_event
                    invoke-virtual {v0, v2}, Ljo/x1;->setValue(Ljava/lang/Object;)V
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->d:Lkotlin/jvm/functions/Function1;
                    invoke-interface {v0, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                    :zoom_consume_event
                    move-object/from16 v14, v19
                    iget-object v0, v14, ${GrokNames.POINTER_EVENT}->a:Ljava/util/List;
                    invoke-interface {v0}, Ljava/util/List;->size()I
                    move-result v1
                    const/4 v2, 0x0
                    :zoom_consume_loop
                    if-ge v2, v1, :zoom_check_continue
                    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, ${GrokNames.POINTER_CHANGE}
                    invoke-virtual {v3}, ${GrokNames.POINTER_CHANGE}->a()V
                    add-int/lit8 v2, v2, 0x1
                    goto :zoom_consume_loop
                    :zoom_check_continue
                    move/from16 v7, v20
                    if-lez v7, :zoom_gesture_end
                    goto/16 :zoom_loop
                    :zoom_gesture_end
                    move-object/from16 v5, v16
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->a:Ljo/t1;
                    invoke-virtual {v0}, Ljo/t1;->h()F
                    move-result v1
                    move-object/from16 v0, v17
                    invoke-virtual {v0}, ${GrokNames.POINTER_EVENT_SCOPE}->d()${GrokNames.VIEW_CONFIGURATION}
                    move-result-object v0
                    invoke-interface {v0}, ${GrokNames.VIEW_CONFIGURATION}->g()F
                    move-result v2
                    invoke-static {v5, v1, v2}, $ZOOM_HELPER->onGestureEnd(Ljava/lang/Object;FF)Z
                    move-result v0
                    if-eqz v0, :zoom_return_unit
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->e:Ljo/x1;
                    invoke-virtual {v0}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v1
                    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    if-ne v1, v2, :zoom_snap_reset
                    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-virtual {v0, v2}, Ljo/x1;->setValue(Ljava/lang/Object;)V
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->d:Lkotlin/jvm/functions/Function1;
                    invoke-interface {v0, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                    goto :zoom_return_unit
                    :zoom_snap_reset
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->a:Ljo/t1;
                    const/high16 v1, 0x3f800000
                    invoke-virtual {v0, v1}, Ljo/t1;->i(F)V
                    iget-object v0, v5, ${GrokNames.LIGHTBOX_ZOOM_STATE}->b:Ljo/x1;
                    new-instance v1, ${GrokNames.OFFSET_CLASS}
                    const-wide/16 v2, 0x0
                    invoke-direct {v1, v2, v3}, ${GrokNames.OFFSET_CLASS}-><init>(J)V
                    invoke-virtual {v0, v1}, Ljo/x1;->setValue(Ljava/lang/Object;)V
                    :zoom_return_unit
                    sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object v0
                    :zoom_catch
                    move-exception v0
                    move-object/from16 v1, p0
                    iget-object v1, v1, ${GrokNames.LIGHTBOX_ZOOM_GESTURE}->u:Ljava/lang/Object;
                    check-cast v1, ${GrokNames.LIGHTBOX_ZOOM_STATE}
                    invoke-static {v1}, $ZOOM_HELPER->onReset(Ljava/lang/Object;)V
                    iget-object v2, v1, ${GrokNames.LIGHTBOX_ZOOM_STATE}->e:Ljo/x1;
                    invoke-virtual {v2}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v3
                    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    if-ne v3, v4, :zoom_rethrow
                    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-virtual {v2, v4}, Ljo/x1;->setValue(Ljava/lang/Object;)V
                    iget-object v1, v1, ${GrokNames.LIGHTBOX_ZOOM_STATE}->d:Lkotlin/jvm/functions/Function1;
                    invoke-interface {v1, v4}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                    :zoom_rethrow
                    throw v0
                    :original_zoom_gesture
                    nop
                """,
            )

            // Attach a catchall handler covering [tryStart=3, catchIndex) -> catchIndex so coroutine
            // cancellation at any suspension point (including idle awaitFirstDown) always clears t0.c.
            val impl = implementation!!
            val addedCount = impl.instructions.size - originalInstructionCount
            val catchIndex = impl.instructions.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
            check(catchIndex in 4 until addedCount) {
                "Failed to locate inserted zoom catch handler (catchIndex=$catchIndex, added=$addedCount): $this"
            }
            impl.addCatch(
                impl.newLabelForIndex(3),
                impl.newLabelForIndex(catchIndex),
                impl.newLabelForIndex(catchIndex),
            )
        }

        // 2. Handle discriminator 0x7f in Lh1/ov;->invoke to reset zoom when Back is pressed.
        LightboxResetBackLambdaFingerprint.method.apply {
            requireRegisterCount(11) // .locals 10; p0=v10.
            addInstructionsWithLabels(
                0,
                """
                    iget-byte v0, p0, ${GrokNames.LIGHTBOX_RESET_BACK_LAMBDA}->a:B
                    const/16 v1, ${GrokNames.LIGHTBOX_RESET_BACK_DISCRIMINATOR}
                    if-ne v0, v1, :original_reset_back
                    iget-object v0, p0, ${GrokNames.LIGHTBOX_RESET_BACK_LAMBDA}->b:Ljava/lang/Object;
                    check-cast v0, ${GrokNames.LIGHTBOX_ZOOM_STATE}
                    invoke-static {v0}, $ZOOM_HELPER->onReset(Ljava/lang/Object;)V
                    iget-object v1, v0, ${GrokNames.LIGHTBOX_ZOOM_STATE}->e:Ljo/x1;
                    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-virtual {v1, v2}, Ljo/x1;->setValue(Ljava/lang/Object;)V
                    iget-object v1, v0, ${GrokNames.LIGHTBOX_ZOOM_STATE}->d:Lkotlin/jvm/functions/Function1;
                    invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                    sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object v0
                    :original_reset_back
                    nop
                """,
            )
        }

        // 3. In Ljc/e;->x, gate pinchEnabled (v20) on active page (p8) so programmatic page switches
        //    dispose zoom cleanly, and register BackHandler(enabled = v20 && q0.e.value) to reset zoom.
        LightboxMediaItemFingerprint.method.apply {
            requireRegisterCount(63) // .locals 39; p0=v39..p7=v46, p8=v47..p23=v62.
            val instructions = implementation!!.instructions

            val zoomEffectIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "${GrokNames.COMPOSE_EFFECTS}->j(Ljava/lang/Object;${GrokNames.COMPOSER}Lkotlin/jvm/functions/Function2;)V",
            )
            requireRegisters(zoomEffectIndex, 4, 6, 1)

            // Locate `if-eqz p7, :cond_28` (v20 = v30 && p7) preceding Ljc/q0; creation.
            val pinchCheckIndex = (0 until zoomEffectIndex).single { idx ->
                val ins = instructions[idx]
                ins.opcode == Opcode.IF_EQZ &&
                    idx > 0 &&
                    instructions[idx - 1].opcode == Opcode.IF_EQZ &&
                    instructions[idx + 1].opcode == Opcode.CONST_4 &&
                    instructions[idx + 2].opcode == Opcode.GOTO &&
                    instructions[idx + 3].opcode == Opcode.CONST_4 &&
                    (ins as OneRegisterInstruction).registerA == 46
            }
            val pinchBranch = instructions[pinchCheckIndex] as BuilderOffsetInstruction
            val cond28Index = pinchBranch.target.location.index
            check(cond28Index == pinchCheckIndex + 3) {
                "Pinch enable branch target does not match original smali: $this"
            }

            // Apply bottom-to-top so pinchCheckIndex remains valid.
            addInstructionsWithLabels(
                zoomEffectIndex + 1,
                """
                    const v1, 0x6d7a6f6d
                    invoke-virtual {v6, v1}, ${GrokNames.COMPOSER}->i0(I)V
                    invoke-virtual {v6, v4}, ${GrokNames.COMPOSER}->h(Ljava/lang/Object;)Z
                    move-result v1
                    invoke-virtual {v6}, ${GrokNames.COMPOSER_REMEMBERED}
                    move-result-object v5
                    if-nez v1, :create_zoom_back
                    if-ne v5, v3, :zoom_back_ready
                    :create_zoom_back
                    new-instance v5, ${GrokNames.LIGHTBOX_RESET_BACK_LAMBDA}
                    const/16 v1, ${GrokNames.LIGHTBOX_RESET_BACK_DISCRIMINATOR}
                    invoke-direct {v5, v4, v1}, ${GrokNames.LIGHTBOX_RESET_BACK_LAMBDA}-><init>(Ljava/lang/Object;B)V
                    invoke-virtual {v6, v5}, ${GrokNames.COMPOSER_UPDATE}
                    :zoom_back_ready
                    check-cast v5, Lkotlin/jvm/functions/Function0;
                    const/4 v7, 0x0
                    if-eqz v20, :zoom_back_disabled
                    iget-object v1, v4, ${GrokNames.LIGHTBOX_ZOOM_STATE}->e:Ljo/x1;
                    invoke-virtual {v1}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, Ljava/lang/Boolean;
                    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v7
                    :zoom_back_disabled
                    const/4 v1, 0x0
                    invoke-static {v1, v1, v6, v5, v7}, ${GrokNames.BACK_HANDLER_CLASS}->${GrokNames.BACK_HANDLER_METHOD}(II${GrokNames.COMPOSER}Lkotlin/jvm/functions/Function0;Z)V
                    invoke-virtual {v6, v1}, ${GrokNames.COMPOSER}->s(Z)V
                """,
            )

            addInstructionsWithLabels(
                pinchCheckIndex + 1,
                """
                    if-eqz p8, :zoom_page_inactive
                """,
                ExternalLabel("zoom_page_inactive", cond28Index),
            )
        }

        // 4. Lock HorizontalPager swipes in Ljc/t0;->d(Ljc/y;)Z whenever t0.c (isZooming) is true.
        LightboxHorizontalPagerLockFingerprint.method.apply {
            requireRegisterCount(4) // .locals 2; p0=v2, p1=v3.
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, ${GrokNames.LIGHTBOX_CHROME_STATE}->c:Ljo/x1;
                    invoke-virtual {v0}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Ljava/lang/Boolean;
                    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v0
                    if-eqz v0, :not_zooming_hp
                    const/4 v0, 0x1
                    return v0
                    :not_zooming_hp
                    nop
                """,
            )
        }

        // 5. Lock VerticalPager swipes and pull-to-generate-more in Lip0/i;->invoke (case 7)
        //    whenever t0.c (isZooming) is true.
        LightboxVerticalPagerLockFingerprint.method.apply {
            requireRegisterCount(18) // .locals 17; p0=v17.
            val instructions = implementation!!.instructions
            val isHiddenCallIndex = indexOfReference(
                Opcode.INVOKE_VIRTUAL,
                "${GrokNames.LIGHTBOX_CHROME_STATE}->b()Z",
            )
            requireRegisters(isHiddenCallIndex, 8)
            val branchIndex = isHiddenCallIndex + 2
            val branch = instructions[branchIndex] as? BuilderOffsetInstruction
            check(
                instructions[isHiddenCallIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    branch != null &&
                    branch.opcode == Opcode.IF_NEZ,
            ) {
                "Vertical pager lock branch does not match original smali: $this"
            }
            requireRegisters(branchIndex, 1)
            val lockedIndex = branch.target.location.index

            addInstructionsWithLabels(
                branchIndex + 1,
                """
                    iget-object v1, v8, ${GrokNames.LIGHTBOX_CHROME_STATE}->c:Ljo/x1;
                    invoke-virtual {v1}, Ljo/x1;->getValue()Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, Ljava/lang/Boolean;
                    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v1
                    if-eqz v1, :not_zooming_vp
                    goto :vp_locked
                    :not_zooming_vp
                    nop
                """,
                ExternalLabel("vp_locked", lockedIndex),
            )
        }
    }
}
