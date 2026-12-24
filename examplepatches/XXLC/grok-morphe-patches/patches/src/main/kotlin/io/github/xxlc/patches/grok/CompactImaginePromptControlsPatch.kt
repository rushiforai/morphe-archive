package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object AgentButtonFingerprint : Fingerprint(
    definingClass = GrokNames.IMAGINE_COMPOSABLES,
    name = GrokNames.AGENT_BUTTON_METHOD,
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "I",
        GrokNames.COMPOSER,
        "Lkotlin/jvm/functions/Function0;",
        GrokNames.MODIFIER,
        "Z",
    ),
    filters = listOf(
        methodCall(definingClass = GrokNames.LAYOUT, name = GrokNames.MODIFIER_HEIGHT_METHOD),
        methodCall(definingClass = GrokNames.HORIZON_BUTTON, name = GrokNames.HORIZON_BUTTON_METHOD),
    ),
)

private object ImagineFeedPromptBarFingerprint : Fingerprint(
    definingClass = GrokNames.IMAGINE_COMPOSABLES,
    name = GrokNames.IMAGINE_FEED_PROMPT_METHOD,
    isStatic = true,
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = GrokNames.IMAGINE_FEED_TABS_LAMBDA, name = "<init>"),
    ),
)

private object LightboxPromptBarFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_COMPOSER,
    name = GrokNames.LIGHTBOX_PROMPT_BAR_METHOD,
    isStatic = true,
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = GrokNames.LIGHTBOX_BOTTOM_ROW_LAMBDA, name = "<init>"),
    ),
)

private object LightboxBottomRowFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_COMPOSER,
    name = GrokNames.LIGHTBOX_COMPOSER_METHOD,
    isStatic = true,
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = GrokNames.MEDIA_TYPE_TOGGLE_CLASS, name = GrokNames.MEDIA_TYPE_TOGGLE_METHOD),
    ),
)

private object MediaTypeToggleFingerprint : Fingerprint(
    definingClass = GrokNames.MEDIA_TYPE_TOGGLE_CLASS,
    name = GrokNames.MEDIA_TYPE_TOGGLE_METHOD,
    isStatic = true,
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = GrokNames.MEDIA_TYPE_TAB_ITEM, name = "<init>"),
    ),
)

private object SegmentedControlFingerprint : Fingerprint(
    definingClass = GrokNames.SEGMENTED_CONTROL_CLASS,
    name = GrokNames.SEGMENTED_CONTROL_METHOD,
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("position"),
        string("marker"),
    ),
)

private object PostEventDispatchFingerprint : Fingerprint(
    definingClass = GrokNames.POST_CONTINUATION,
    name = GrokNames.POST_EVENT_DISPATCH_METHOD,
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.MEDIA_TYPE_CHANGED_EVENT,
            name = "a",
            type = GrokNames.MEDIA_TYPE_ENUM,
            opcode = Opcode.IGET_OBJECT,
        ),
        methodCall(definingClass = GrokNames.MEDIA_TYPE_STATE_UPDATER, name = "<init>"),
    ),
)

@Suppress("unused")
val compactImaginePromptControlsPatch = bytecodePatch(
    name = "Compact Imagine prompt controls",
    description = "Shrink the Imagine prompt bar Agent button to a compact circular icon and always show the Image/Video mode switch across Imagine feed and expanded media viewer prompt bars.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    dependsOn(allowImagePostVideoModePatch)

    val enabled by enabledOption(default = true)
    val compactAgentIcon by booleanOption(
        key = "compactAgentIcon",
        default = true,
        title = "Icon-only Agent button",
        description = "Shrink the Agent button in Imagine prompt bars to a 36dp circular icon button.",
    )
    val alwaysShowMediaTypeToggle by booleanOption(
        key = "alwaysShowMediaTypeToggle",
        default = true,
        title = "Always show Image/Video switch",
        description = "Keep the Image/Video mode switch visible across Imagine feed, editor, and post viewer prompt bars.",
    )

    execute {
        if (enabled != true) return@execute

        if (compactAgentIcon == true) {
            // Part A: Lqb/m;->d (classes3.dex, .registers 28)
            AgentButtonFingerprint.method.apply {
                requireRegisterCount(28)
                val heightIndex = indexOfReference(
                    Opcode.INVOKE_STATIC,
                    "${GrokNames.LAYOUT}->${GrokNames.MODIFIER_HEIGHT_METHOD}(${GrokNames.MODIFIER}F)${GrokNames.MODIFIER}",
                )
                val paddingConstIndex = heightIndex - 9
                val buttonCallIndex = indexOfReference(
                    Opcode.INVOKE_STATIC_RANGE,
                    "${GrokNames.HORIZON_BUTTON}->${GrokNames.HORIZON_BUTTON_METHOD}(${GrokNames.MODIFIER}Ljava/lang/String;Lvj0/t;Lvj0/b0;${GrokNames.ICON}JLjava/lang/String;Lwq/l;ZZLmn/h;Lkotlin/jvm/functions/Function0;${GrokNames.COMPOSER}III)V",
                )
                val maskIndex = buttonCallIndex - 14

                requireRegisters(paddingConstIndex, 6)
                requireRegisters(heightIndex, 6, 4)
                requireRegisters(maskIndex, 17)
                requireRegisters(maskIndex + 1, 2, 6)
                requireRegisters(maskIndex + 2, 6)
                requireRegisters(maskIndex + 3, 8)

                replaceInstruction(paddingConstIndex, "const/4 v6, 0x0")
                replaceInstruction(
                    heightIndex,
                    "invoke-static {v6, v4}, ${GrokNames.LAYOUT}->${GrokNames.MODIFIER_SIZE_METHOD}(${GrokNames.MODIFIER}F)${GrokNames.MODIFIER}",
                )
                replaceInstruction(maskIndex, "const/16 v17, 0xf60")
                replaceInstruction(maskIndex + 1, "move-object v8, v6")
                replaceInstruction(maskIndex + 3, "const/4 v2, 0x0")
            }
        }

        if (alwaysShowMediaTypeToggle == true) {
            // Hook B1: Lic/k;->e (classes3.dex, .registers 90)
            // Leave Ljc/n;->invoke untouched so passive [<-] Media Viewer stays Collapsed (Lic/a;->a)
            // with full-height media, no top settings chips, and no bottom thumbnail strip. In [X]
            // Expanded editor mode (Lic/a;->b), synthesize a lightweight Ld8/gb carrier for Video
            // posts (Ld8/lb) and fallback ImageEdit (Ld8/ib), keeping null as active-Agent sentinel.
            LightboxPromptBarFingerprint.method.apply {
                requireRegisterCount(90)

                val newLicHIndex = indexOfReference(
                    Opcode.NEW_INSTANCE,
                    GrokNames.LIGHTBOX_BOTTOM_ROW_LAMBDA,
                )
                val initLicHIndex = indexOfReference(
                    Opcode.INVOKE_DIRECT_RANGE,
                    "${GrokNames.LIGHTBOX_BOTTOM_ROW_LAMBDA}-><init>(Z${GrokNames.AGENT_PROMPT_FACET}${GrokNames.COMBINED_PROMPT_FACET}Ljava/util/List;Lto/c;Lto/c;ZILd8/k6;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lqb/q0;Lh8/p1;Lqb/a1;Lkotlin/jvm/functions/Function1;Z)V",
                )
                requireRegisters(newLicHIndex, 0)
                requireRegisters(newLicHIndex + 10, 3, 21)
                requireRegisters(initLicHIndex - 2, 2, 1)

                addInstructionsWithLabels(
                    newLicHIndex,
                    """
                        move-object/from16 v5, v21
                        if-nez v5, :have_carrier
                        if-nez v1, :have_carrier
                        move-object/from16 v6, v60
                        instance-of v6, v6, ${GrokNames.IMAGE_EDIT_PROMPT_FACET}
                        if-eqz v6, :mode_video
                        sget-object v8, ${GrokNames.MEDIA_TYPE_ENUM}->${GrokNames.MEDIA_TYPE_IMAGE_FIELD}:${GrokNames.MEDIA_TYPE_ENUM}
                        goto :alloc_carrier
                        :mode_video
                        sget-object v8, ${GrokNames.MEDIA_TYPE_ENUM}->${GrokNames.MEDIA_TYPE_VIDEO_FIELD}:${GrokNames.MEDIA_TYPE_ENUM}
                        :alloc_carrier
                        new-instance v5, ${GrokNames.COMBINED_PROMPT_FACET}
                        const/4 v6, 0x0
                        const/4 v7, 0x0
                        const/4 v9, 0x0
                        const/4 v10, 0x0
                        const/4 v11, 0x0
                        invoke-direct/range {v5 .. v11}, ${GrokNames.COMBINED_PROMPT_FACET}-><init>(${GrokNames.IMAGE_EDIT_PROMPT_FACET}${GrokNames.VIDEO_PROMPT_FACET}${GrokNames.MEDIA_TYPE_ENUM}Ljava/lang/String;IZ)V
                        move-object/from16 v21, v5
                        :have_carrier
                        nop
                    """,
                )
            }

            // Hook B3: Lic/k;->d (classes3.dex, .registers 47) — order-independent with QuotaChipPatch.
            LightboxBottomRowFingerprint.method.apply {
                requireRegisterCount(47)
                val toggleCallIndex = indexOfReference(
                    Opcode.INVOKE_STATIC_RANGE,
                    "${GrokNames.MEDIA_TYPE_TOGGLE_CLASS}->${GrokNames.MEDIA_TYPE_TOGGLE_METHOD}(${GrokNames.MEDIA_TYPE_ENUM}Lkotlin/jvm/functions/Function1;Z${GrokNames.MODIFIER}ZZLkotlin/jvm/functions/Function0;${GrokNames.COMPOSER}II)V",
                )
                val nullGateIndex = toggleCallIndex - 31
                val dirtyMaskIndex = toggleCallIndex - 20
                val defaultMaskIndex = toggleCallIndex - 15
                val moveMediaTypeIndex = toggleCallIndex - 8

                requireRegisters(nullGateIndex, 37)
                requireRegisters(dirtyMaskIndex, 4, 8)
                requireRegisters(defaultMaskIndex, 21)
                requireRegisters(toggleCallIndex - 11, 17)
                requireRegisters(moveMediaTypeIndex, 12, 37)

                replaceInstruction(nullGateIndex, "nop")
                replaceInstruction(dirtyMaskIndex, "const/4 v4, 0x0")
                replaceInstruction(defaultMaskIndex, "const/16 v21, 0xa0")
                addInstructionsWithLabels(
                    moveMediaTypeIndex + 1,
                    """
                        if-nez v12, :have_m1
                        sget-object v12, ${GrokNames.MEDIA_TYPE_ENUM}->${GrokNames.MEDIA_TYPE_IMAGE_FIELD}:${GrokNames.MEDIA_TYPE_ENUM}
                        const/16 v17, 0x1
                        :have_m1
                        nop
                    """,
                )
            }

            // Hook B4: Lqb/q1;->a (classes3.dex, .registers 34)
            MediaTypeToggleFingerprint.method.apply {
                requireRegisterCount(34)
                val tabAllocations = implementation!!.instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        (insn as? ReferenceInstruction)?.reference?.toString() == GrokNames.MEDIA_TYPE_TAB_ITEM
                }
                if (tabAllocations.size != 2) {
                    throw PatchException("Expected 2 Lqb/t1; allocations, found ${tabAllocations.size}")
                }
                val newTabItemIndex = tabAllocations[1].index
                val showAgentGateIndex = newTabItemIndex - 1
                requireRegisters(newTabItemIndex - 2, 21)
                requireRegisters(showAgentGateIndex, 20)
                val afterTabInit = getInstruction(newTabItemIndex + 3)

                removeInstructions(showAgentGateIndex, 1)
                addInstructionsWithLabels(
                    showAgentGateIndex,
                    "goto :keep_agent_tab",
                    ExternalLabel("keep_agent_tab", afterTabInit),
                )
            }

            // Hook B5: Ll9/c;->g (classes3.dex, .registers 43)
            SegmentedControlFingerprint.method.apply {
                requireRegisterCount(43)
                val intToFloatIndex = implementation!!.instructions.indexOfFirst {
                    it.opcode == Opcode.INT_TO_FLOAT
                }
                if (intToFloatIndex < 0) throw PatchException("Expected int-to-float in Ll9/c;->g")
                requireRegisters(intToFloatIndex, 11, 2)

                val bgCalls = implementation!!.instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        (insn as? ReferenceInstruction)?.reference?.toString() ==
                        "${GrokNames.BACKGROUND_MODIFIER_CLASS}->${GrokNames.BACKGROUND_MODIFIER_METHOD}(${GrokNames.MODIFIER}JLhp/y0;)${GrokNames.MODIFIER}"
                }
                if (bgCalls.size != 2) {
                    throw PatchException("Expected 2 background calls in Ll9/c;->g, found ${bgCalls.size}")
                }
                val markerBgIndex = bgCalls[1].index
                val afterMarkerColorLoad = markerBgIndex - 5
                requireRegisters(markerBgIndex, 0, 3, 4, 6)
                requireRegisters(afterMarkerColorLoad, 6)

                // Insert marker transparency check first (higher index) so intToFloatIndex stays unchanged.
                addInstructionsWithLabels(
                    afterMarkerColorLoad,
                    """
                        move/from16 v6, v31
                        if-ltz v6, :keep_marker_color
                        const-wide/16 v3, 0x0
                        :keep_marker_color
                        nop
                    """,
                )

                // Do not use replaceInstructions(index, multiLineSmali), which deletes N instructions in Morphe 2.1.0.
                replaceInstruction(intToFloatIndex, "int-to-float v11, v11")
                addInstructionsAtControlFlowLabel(
                    intToFloatIndex,
                    """
                        move v11, v2
                        if-ltz v11, :pos_ok
                        const/4 v11, 0x0
                        :pos_ok
                        nop
                    """,
                )
            }

            // Hook B6: La3/s;->x (classes3.dex, .registers 46)
            PostEventDispatchFingerprint.method.apply {
                requireRegisterCount(46)
                val s8FieldIndex = indexOfReference(
                    Opcode.IGET_OBJECT,
                    "${GrokNames.MEDIA_TYPE_CHANGED_EVENT}->a:${GrokNames.MEDIA_TYPE_ENUM}",
                )
                val l0Index = s8FieldIndex + 2
                val exitGotoIndex = s8FieldIndex + 10
                requireRegisters(s8FieldIndex, 0, 0)
                requireRegisters(l0Index, 3)
                requireRegisters(s8FieldIndex + 9, 3, 1)

                val exitTarget = getInstruction(exitGotoIndex)
                removeInstructions(l0Index, 8)
                addInstructionsWithLabels(
                    l0Index,
                    """
                        invoke-virtual {v3}, ${GrokNames.CURRENT_POST_STATE}
                        move-result-object v1
                        iget-boolean v2, v1, ${GrokNames.POST_STATE}->E:Z
                        if-eqz v2, :after_agent_exit
                        invoke-virtual {v3}, ${GrokNames.POST_HANDLER}->X1()V
                        :after_agent_exit
                        sget-object v4, ${GrokNames.MEDIA_TYPE_ENUM}->${GrokNames.MEDIA_TYPE_IMAGE_FIELD}:${GrokNames.MEDIA_TYPE_ENUM}
                        if-ne v0, v4, :update_r
                        invoke-static {v1}, ${GrokNames.POST_MENU}->U(${GrokNames.POST_STATE})${GrokNames.VIDEO_POST}
                        move-result-object v4
                        if-eqz v4, :update_r
                        const/4 v5, 0x0
                        const/4 v9, 0x0
                        invoke-static {v1, v4}, ${GrokNames.POST_MENU}->A0(${GrokNames.POST_STATE}${GrokNames.MEDIA})${GrokNames.PARENT_IMAGE_PAIR}
                        move-result-object v7
                        if-eqz v7, :resolve_r2v_ref
                        iget-object v5, v7, ${GrokNames.PARENT_IMAGE_PAIR}->b:${GrokNames.IMAGE_POST}
                        if-nez v5, :select_image
                        iget-object v7, v7, ${GrokNames.PARENT_IMAGE_PAIR}->a:${GrokNames.VIDEO_PARENT_REF}
                        if-eqz v7, :resolve_r2v_ref
                        invoke-interface {v7}, ${GrokNames.VIDEO_PARENT_REF}->b()Ljava/lang/String;
                        move-result-object v9
                        :resolve_r2v_ref
                        if-nez v9, :scan_container
                        invoke-virtual {v4}, ${GrokNames.VIDEO_POST}->s()Ljava/util/List;
                        move-result-object v7
                        invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                        move-result-object v7
                        :loop_refs
                        invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z
                        move-result v8
                        if-eqz v8, :scan_container
                        invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v8
                        check-cast v8, ${GrokNames.VIDEO_INPUT_ITEM}
                        invoke-virtual {v8}, ${GrokNames.VIDEO_INPUT_ITEM}->a()Z
                        move-result v10
                        if-nez v10, :loop_refs
                        iget-object v8, v8, ${GrokNames.VIDEO_INPUT_ITEM}->a:Ljava/lang/String;
                        if-eqz v8, :loop_refs
                        move-object v9, v8
                        :scan_container
                        invoke-virtual {v3}, ${GrokNames.CURRENT_POST}
                        move-result-object v6
                        if-eqz v6, :check_image
                        invoke-virtual {v6}, ${GrokNames.POST_MEDIA}
                        move-result-object v6
                        invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                        move-result-object v6
                        :loop_media
                        invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z
                        move-result v7
                        if-eqz v7, :check_image
                        invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v7
                        instance-of v8, v7, ${GrokNames.IMAGE_POST}
                        if-eqz v8, :loop_media
                        check-cast v7, ${GrokNames.IMAGE_POST}
                        if-nez v5, :have_first_fallback
                        move-object v5, v7
                        :have_first_fallback
                        if-eqz v9, :select_image
                        iget-object v8, v7, ${GrokNames.IMAGE_POST}->q:Ljava/lang/String;
                        invoke-static {v9, v8}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v8
                        if-eqz v8, :match_post_id
                        move-object v5, v7
                        goto :select_image
                        :match_post_id
                        iget-object v8, v7, ${GrokNames.IMAGE_POST}->c:${GrokNames.MEDIA_ID}
                        invoke-interface {v8}, ${GrokNames.MEDIA_ID}->getValue()Ljava/lang/String;
                        move-result-object v8
                        invoke-static {v9, v8}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v8
                        if-eqz v8, :loop_media
                        move-object v5, v7
                        goto :select_image
                        :check_image
                        if-eqz v5, :done_s8
                        :select_image
                        iget-object v5, v5, ${GrokNames.IMAGE_POST}->c:${GrokNames.MEDIA_ID}
                        invoke-virtual {v3, v5}, ${GrokNames.POST_HANDLER}->L1(${GrokNames.MEDIA_ID})V
                        :update_r
                        iget-object v4, v1, ${GrokNames.POST_STATE}->r:${GrokNames.MEDIA_TYPE_ENUM}
                        if-ne v4, v0, :apply_r
                        if-eqz v2, :done_s8
                        :apply_r
                        new-instance v1, ${GrokNames.MEDIA_TYPE_STATE_UPDATER}
                        const/4 v2, 0x2
                        invoke-direct {v1, v0, v2}, ${GrokNames.MEDIA_TYPE_STATE_UPDATER}-><init>(${GrokNames.MEDIA_TYPE_ENUM}B)V
                        invoke-virtual {v3, v1}, ${GrokNames.POST_HANDLER}->q2(Lkotlin/jvm/functions/Function1;)V
                    """,
                    ExternalLabel("done_s8", exitTarget),
                )
            }

            // Hook B7: Lqb/m;->x (classes3.dex, .registers 69)
            ImagineFeedPromptBarFingerprint.method.apply {
                requireRegisterCount(69)
                val leadingLambdaInit = indexOfReference(
                    Opcode.INVOKE_DIRECT,
                    "Lc1/d0;-><init>(Ljava/lang/Object;ZB)V",
                )
                val leadingFocusBranch = leadingLambdaInit - 6
                val tabsLambdaInit = indexOfReference(
                    Opcode.INVOKE_DIRECT_RANGE,
                    "${GrokNames.IMAGINE_FEED_TABS_LAMBDA}-><init>(ZLqb/a1;Ld8/k2;${GrokNames.QUOTA_STATE}Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lqb/q0;Lh8/p1;ZZ)V",
                )
                val moveVisibleIndex = tabsLambdaInit - 8

                requireRegisters(leadingFocusBranch, 44)
                requireRegisters(moveVisibleIndex, 1, 44)

                replaceInstruction(leadingFocusBranch, "nop")
                replaceInstruction(moveVisibleIndex, "const/4 v1, 0x1")
            }
        }
    }
}
