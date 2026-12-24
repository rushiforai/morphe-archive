package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object ImagineSettingsConstructorFingerprint : Fingerprint(
    definingClass = GrokNames.IMAGINE_SETTINGS,
    name = "<init>",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        GrokNames.IMAGINE_SETTINGS_VIDEO_CONFIG,
        GrokNames.IMAGINE_SETTINGS_ASPECT_CONFIG,
        "Ljava/util/Map;",
        "Z",
        "Z",
        GrokNames.IMAGINE_SETTINGS_IMAGE_GEN_CONFIG,
        GrokNames.IMAGINE_SETTINGS_IMAGE_EDIT_CONFIG,
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
    ),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.IMAGINE_SETTINGS,
            name = GrokNames.IMAGINE_SETTINGS_FEED_FIRST_FRAME_FIELD,
            type = "Ljava/lang/Boolean;",
            opcode = Opcode.IPUT_OBJECT,
        ),
    ),
)

private object AttachmentKeyframeMenuFingerprint : Fingerprint(
    definingClass = GrokNames.IMAGINE_COMPOSABLES,
    name = GrokNames.ATTACHMENT_KEYFRAME_MENU_METHOD,
    isStatic = true,
    returnType = GrokNames.ATTACHMENT_KEYFRAME_MENU_STATE,
    parameters = listOf(
        GrokNames.KEYFRAME_MARKS,
        GrokNames.ATTACHMENT_ITEM,
        "Ljava/util/List;",
        "Z",
        GrokNames.INTERMEDIATE_FRAME_CONFIG,
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function1;",
    ),
    filters = listOf(
        methodCall(
            definingClass = GrokNames.ATTACHMENT_LIST_HELPER,
            name = GrokNames.COUNT_ELIGIBLE_IMAGES_METHOD,
            parameters = listOf("Ljava/util/List;"),
            returnType = "I",
        ),
        methodCall(
            definingClass = GrokNames.ATTACHMENT_KEYFRAME_MENU_STATE,
            name = "<init>",
        ),
    ),
)

private object ForcesR2vFingerprint : Fingerprint(
    definingClass = GrokNames.KEYFRAME_HELPER,
    name = GrokNames.FORCES_R2V_METHOD,
    isStatic = true,
    returnType = "Z",
    parameters = listOf(
        GrokNames.KEYFRAME_MARKS,
        "Ljava/util/List;",
    ),
    filters = listOf(
        methodCall(
            definingClass = GrokNames.ATTACHMENT_LIST_HELPER,
            name = GrokNames.IS_KEYFRAME_CANDIDATE_METHOD,
            parameters = listOf(GrokNames.ATTACHMENT_ITEM),
            returnType = "Z",
        ),
        methodCall(
            definingClass = GrokNames.ATTACHMENT_LIST_HELPER,
            name = GrokNames.COUNT_ELIGIBLE_IMAGES_METHOD,
            parameters = listOf("Ljava/util/List;"),
            returnType = "I",
        ),
    ),
)

private object PostViewerAspectRatioGateFingerprint : Fingerprint(
    definingClass = GrokNames.POST_VIEWER_CONTENT_LAMBDA,
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.POST_ATTACHMENT_STRIP,
            name = "b",
            type = "Ljava/util/List;",
            opcode = Opcode.IGET_OBJECT,
        ),
        methodCall(
            definingClass = GrokNames.LIGHTBOX_CONTROLS,
            name = GrokNames.LIGHTBOX_SCREEN_METHOD,
        ),
    ),
)

private object AutoFirstFrameFingerprint : Fingerprint(
    definingClass = GrokNames.KEYFRAME_HELPER,
    name = GrokNames.AUTO_FIRST_FRAME_METHOD,
    isStatic = true,
    returnType = GrokNames.KEYFRAME_MARKS,
    parameters = listOf(
        GrokNames.KEYFRAME_MARKS,
        "Ljava/util/List;",
        "Z",
    ),
    filters = listOf(
        methodCall(
            definingClass = GrokNames.ATTACHMENT_LIST_HELPER,
            name = GrokNames.IS_USER_KEYFRAME_IMAGE_METHOD,
            parameters = listOf(GrokNames.ATTACHMENT_ITEM),
            returnType = "Z",
        ),
    ),
)

private object KeyframeControllerUpdateListFingerprint : Fingerprint(
    definingClass = GrokNames.KEYFRAME_CONTROLLER,
    name = GrokNames.KEYFRAME_UPDATE_LIST_METHOD,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(
        methodCall(
            definingClass = "Lkotlin/jvm/internal/Intrinsics;",
            name = "areEqual",
        ),
        methodCall(
            definingClass = GrokNames.KEYFRAME_HELPER,
            name = GrokNames.AUTO_FIRST_FRAME_METHOD,
            parameters = listOf(GrokNames.KEYFRAME_MARKS, "Ljava/util/List;", "Z"),
            returnType = GrokNames.KEYFRAME_MARKS,
        ),
    ),
)

private object PostAttachmentSeedFingerprint : Fingerprint(
    definingClass = GrokNames.POST_ATTACHMENT_SEEDER,
    name = GrokNames.POST_ATTACHMENT_SEED_METHOD,
    isStatic = false,
    returnType = "V",
    parameters = listOf(GrokNames.POST_STATE),
    filters = listOf(
        methodCall(definingClass = GrokNames.POST_MENU, name = "T"),
        methodCall(definingClass = GrokNames.POST_ATTACHMENT_REPO, name = "j"),
    ),
)

private object PostVideoModeCollectorFingerprint : Fingerprint(
    definingClass = GrokNames.POST_COLLECTOR,
    name = "emit",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", GrokNames.CONTINUATION),
    filters = listOf(
        methodCall(
            definingClass = GrokNames.KEYFRAME_CONTROLLER,
            name = GrokNames.KEYFRAME_SET_VIDEO_MODE_METHOD,
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

private object FeedVideoSubmitFingerprint : Fingerprint(
    definingClass = GrokNames.FEED_SUBMIT_CONTINUATION,
    name = GrokNames.FEED_SUBMIT_VIDEO_METHOD,
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = GrokNames.KEYFRAME_HELPER,
            name = GrokNames.FORCES_R2V_METHOD,
            parameters = listOf(GrokNames.KEYFRAME_MARKS, "Ljava/util/List;"),
            returnType = "Z",
        ),
        methodCall(
            definingClass = GrokNames.FEED_MULTIFRAME_TASK,
            name = "<init>",
        ),
    ),
)

private object PostPromptSubmitFingerprint : Fingerprint(
    definingClass = GrokNames.POST_HANDLER,
    name = GrokNames.POST_PROMPT_SUBMIT_METHOD,
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        GrokNames.POST_PROMPT_EVENT,
        GrokNames.MEDIA_ID,
        GrokNames.POST_CONTINUATION,
    ),
    filters = listOf(
        methodCall(
            definingClass = GrokNames.KEYFRAME_HELPER,
            name = GrokNames.FORCES_R2V_METHOD,
            parameters = listOf(GrokNames.KEYFRAME_MARKS, "Ljava/util/List;"),
            returnType = "Z",
        ),
        methodCall(
            definingClass = GrokNames.POST_MULTIFRAME_TASK,
            name = "<init>",
        ),
    ),
)

@Suppress("unused")
val forceMultiMediaImageModesPatch = bytecodePatch(
    name = "Unlock all image modes for single media",
    description = "Always show all multi-media frame and reference modes (First frame, Intermediate frame, Last frame, Loop, Reference) in the 3-dots menu of an attached or viewed image in video creation, even when only one image is present.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    dependsOn(allowImagePostVideoModePatch)
    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute

        // 1. Clear persisted Lk8/a0;->i (feedUseFirstFrame) so Imagine Feed never overlays the
        //    legacy 2-option (First frame / Reference) Lqb/m;->U menu on top of the 5-option
        //    Lqb/m;->W menu or overrides single-image keyframe modes with a stale Boolean.FALSE.
        ImagineSettingsConstructorFingerprint.method.apply {
            requireRegisterCount(10)
            val feedFlagIndex = indexOfReference(
                Opcode.IPUT_OBJECT,
                "${GrokNames.IMAGINE_SETTINGS}->${GrokNames.IMAGINE_SETTINGS_FEED_FIRST_FRAME_FIELD}:Ljava/lang/Boolean;",
            )
            requireRegisters(feedFlagIndex, 9, 0)
            addInstruction(0, "const/4 p9, 0x0")
        }

        // 2. Always enable Reference in the 5-option 3-dots menu builder even when imageCount == 1.
        AttachmentKeyframeMenuFingerprint.method.apply {
            requireRegisterCount(18)
            val countImagesIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.COUNT_ELIGIBLE_IMAGES)
            check(implementation!!.instructions[countImagesIndex - 1].opcode == Opcode.IF_NEZ) {
                "Single-image Reference gate in Lqb/m;->w0 does not match original smali: $this"
            }
            requireRegisters(countImagesIndex - 1, 14)
            requireRegisters(countImagesIndex, 13)
            addInstruction(0, "const/4 p3, 0x1")
        }

        // 3. Treat 1+ unmarked (Reference) images as R2V so Imagine Feed aspect-ratio chips unlock
        //    and single-image Reference submissions use the R2V multi-reference pipeline.
        ForcesR2vFingerprint.method.apply {
            requireRegisterCount(10)
            val candidateIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.IS_KEYFRAME_CANDIDATE)
            val countImagesIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.COUNT_ELIGIBLE_IMAGES)
            requireRegisters(countImagesIndex, 9)

            val emptyMarkedIndex = candidateIndex + 5
            val instructions = implementation!!.instructions
            check(
                (instructions[emptyMarkedIndex] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/util/ArrayList;->isEmpty()Z" &&
                    instructions[emptyMarkedIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[emptyMarkedIndex + 2].opcode == Opcode.IF_NEZ &&
                    instructions[emptyMarkedIndex + 3].opcode == Opcode.CONST_4,
            ) {
                "Empty-marks branch in Lb80/y0;->o does not match original smali: $this"
            }
            requireRegisters(emptyMarkedIndex, 3)
            requireRegisters(emptyMarkedIndex + 1, 0)
            requireRegisters(emptyMarkedIndex + 2, 0)
            requireRegisters(emptyMarkedIndex + 3, 0)

            addInstructionsWithLabels(
                emptyMarkedIndex + 2,
                """
                    if-eqz v0, :has_marked_items
                    invoke-static {p1}, ${GrokNames.COUNT_ELIGIBLE_IMAGES}
                    move-result v0
                    if-lez v0, :no_images
                    const/4 v0, 0x1
                    return v0
                    :no_images
                    const/4 v0, 0x0
                    return v0
                    :has_marked_items
                    nop
                """,
            )
        }

        // 4. Unlock Media Viewer's aspect-ratio chip in Lh1/p2;->invoke when 1 image is in
        //    Reference mode (Lb80/y0;->o(nb.z, fb.b) == true).
        PostViewerAspectRatioGateFingerprint.method.apply {
            requireRegisterCount(45)
            val instructions = implementation!!.instructions
            val fbListIndex = indexOfReference(
                Opcode.IGET_OBJECT,
                "${GrokNames.POST_ATTACHMENT_STRIP}->b:Ljava/util/List;",
            )
            check(
                instructions[fbListIndex + 1].opcode == Opcode.IF_EQZ &&
                    instructions[fbListIndex + 4].opcode == Opcode.CONST_4 &&
                    instructions[fbListIndex + 5].opcode == Opcode.IF_LE &&
                    instructions[fbListIndex + 6].opcode == Opcode.CONST_4,
            ) {
                "Aspect-ratio multi-media gate in Lh1/p2;->invoke does not match original smali: $this"
            }
            requireRegisters(fbListIndex - 6, 8)
            requireRegisters(fbListIndex, 6, 6)
            requireRegisters(fbListIndex + 1, 6)
            requireRegisters(fbListIndex + 4, 10)
            requireRegisters(fbListIndex + 6, 6)

            val unlockTarget = getInstruction(fbListIndex + 6)
            addInstructionsWithLabels(
                fbListIndex + 2,
                """
                    iget-object v10, v8, ${GrokNames.POST_STATE}->z:${GrokNames.KEYFRAME_MARKS}
                    invoke-static {v10, v6}, ${GrokNames.FORCES_R2V}
                    move-result v10
                    if-nez v10, :r2v_single_unlocked
                """,
                ExternalLabel("r2v_single_unlocked", unlockTarget),
            )
        }

        // 5. Allow seeded single-image PreSeed attachments (Lb8/c and Lb8/d) in Media Viewer Video
        //    mode to auto-initialize to First frame on 0 -> 1 / swipe transitions (existing R2V
        //    video posts still restore their saved marks via Lp9/c;->j).
        AutoFirstFrameFingerprint.method.apply {
            requireRegisterCount(5)
            val instructions = implementation!!.instructions
            val isUserImageIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.IS_USER_KEYFRAME_IMAGE)
            check(
                instructions[isUserImageIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[isUserImageIndex + 2].opcode == Opcode.IF_EQZ,
            ) {
                "User-image First-frame gate in Lb80/y0;->m does not match original smali: $this"
            }
            requireRegisters(isUserImageIndex, 4)
            requireRegisters(isUserImageIndex + 1, 3)
            requireRegisters(isUserImageIndex + 2, 3)
            replaceInstruction(isUserImageIndex + 2, "nop")
        }

        // 6. Auto-initialize a single image to First frame only when newIds introduces an ID not
        //    already present in oldIds (!oldIds.containsAll(newIds)), covering 0 -> 1 attach/seed
        //    and multi-image post swipes while preserving Reference across 2+ -> 1 deletions.
        KeyframeControllerUpdateListFingerprint.method.apply {
            requireRegisterCount(22)
            val areEqualIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z",
            )
            val autoMarkIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.AUTO_FIRST_FRAME)
            val instructions = implementation!!.instructions
            check(
                instructions[areEqualIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[areEqualIndex + 2].opcode == Opcode.IF_NEZ &&
                    instructions[areEqualIndex + 3].opcode == Opcode.CONST_4 &&
                    instructions[areEqualIndex + 4].opcode == Opcode.GOTO &&
                    instructions[autoMarkIndex - 1].opcode == Opcode.IF_EQZ,
            ) {
                "Auto-first-frame gate in Lp9/c;->d does not match original smali: $this"
            }
            requireRegisters(areEqualIndex, 11, 3)
            requireRegisters(areEqualIndex + 1, 11)
            requireRegisters(areEqualIndex + 2, 11)
            requireRegisters(areEqualIndex + 3, 11)
            requireRegisters(autoMarkIndex - 1, 11)

            replaceInstruction(
                areEqualIndex,
                "invoke-interface {v3, v11}, Ljava/util/Set;->containsAll(Ljava/util/Collection;)Z",
            )
        }

        // 7. In Media Viewer Video mode on a single Image post (T(nb) is Ll8/f), seed the viewed
        //    post image into Lv8/d so its thumbnail and 5-mode 3-dots menu appear immediately
        //    without requiring a second attached photo, while leaving Image-edit mode empty.
        PostAttachmentSeedFingerprint.method.apply {
            requireRegisterCount(10)
            val instructions = implementation!!.instructions
            val mediaLookupIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.COMPLETED_MEDIA)
            val applyRepoIndex = indexOfReference(
                Opcode.IGET_OBJECT,
                "${GrokNames.POST_ATTACHMENT_SEEDER}->a:${GrokNames.POST_ATTACHMENT_REPO}",
            )
            val nonVideoEmptyIndex = mediaLookupIndex + 8
            check(
                instructions[nonVideoEmptyIndex - 1].opcode == Opcode.IF_NEZ &&
                    (instructions[nonVideoEmptyIndex] as? ReferenceInstruction)?.reference?.toString() ==
                    "Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;" &&
                    instructions[nonVideoEmptyIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    instructions[nonVideoEmptyIndex + 2].opcode == Opcode.GOTO_16,
            ) {
                "Non-video post seed branch in Leb/h4;->c does not match original smali: $this"
            }
            requireRegisters(nonVideoEmptyIndex + 1, 9)
            requireRegisters(applyRepoIndex, 8, 8)

            val applyRepoTarget = getInstruction(applyRepoIndex)
            addInstructionsWithLabels(
                nonVideoEmptyIndex,
                """
                    iget-object v0, p1, ${GrokNames.POST_STATE}->r:${GrokNames.MEDIA_TYPE_ENUM}
                    sget-object v1, ${GrokNames.MEDIA_TYPE_ENUM}->${GrokNames.MEDIA_TYPE_VIDEO_FIELD}:${GrokNames.MEDIA_TYPE_ENUM}
                    if-ne v0, v1, :not_video_post_seed
                    invoke-static {p1}, ${GrokNames.POST_SEED_MAPPER}->${GrokNames.POST_SEED_MAP_METHOD}(${GrokNames.POST_STATE})Ljava/util/List;
                    move-result-object p1
                    goto/16 :apply_post_seed
                    :not_video_post_seed
                    nop
                """,
                ExternalLabel("apply_post_seed", applyRepoTarget),
            )
        }

        // 8. Re-evaluate single-image seeding whenever Media Viewer toggles between Image and
        //    Video mode, or when Lv8/d is cleared while remaining in Video mode on an Image post.
        PostVideoModeCollectorFingerprint.method.apply {
            requireRegisterCount(77)
            val updateListIndex = indexOfReference(
                Opcode.INVOKE_VIRTUAL,
                "${GrokNames.KEYFRAME_CONTROLLER}->${GrokNames.KEYFRAME_UPDATE_LIST_METHOD}(Ljava/util/List;)V",
            )
            val setVideoModeIndex = indexOfReference(
                Opcode.INVOKE_VIRTUAL,
                "${GrokNames.KEYFRAME_CONTROLLER}->${GrokNames.KEYFRAME_SET_VIDEO_MODE_METHOD}(Z)V",
            )
            check(setVideoModeIndex < updateListIndex) {
                "Collector branch order in Leb/d1;->emit does not match original smali: $this"
            }
            requireRegisters(updateListIndex, 1, 0)
            requireRegisters(updateListIndex + 3, 8, 1)
            requireRegisters(setVideoModeIndex - 1, 1, 8)
            requireRegisters(setVideoModeIndex, 1, 0)

            // Apply higher index first so setVideoModeIndex does not shift.
            addInstructionsWithLabels(
                updateListIndex + 4,
                """
                    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
                    move-result v1
                    if-eqz v1, :after_empty_reseed
                    invoke-virtual {v8}, ${GrokNames.CURRENT_POST_STATE}
                    move-result-object v1
                    iget-boolean v2, v1, ${GrokNames.POST_STATE}->E:Z
                    if-nez v2, :after_empty_reseed
                    iget-object v2, v1, ${GrokNames.POST_STATE}->r:${GrokNames.MEDIA_TYPE_ENUM}
                    sget-object v4, ${GrokNames.MEDIA_TYPE_ENUM}->${GrokNames.MEDIA_TYPE_VIDEO_FIELD}:${GrokNames.MEDIA_TYPE_ENUM}
                    if-ne v2, v4, :after_empty_reseed
                    invoke-static {v1}, ${GrokNames.COMPLETED_MEDIA}
                    move-result-object v2
                    instance-of v2, v2, ${GrokNames.IMAGE_POST}
                    if-eqz v2, :after_empty_reseed
                    iget-object v2, v8, ${GrokNames.POST_HANDLER}->C:${GrokNames.POST_ATTACHMENT_SEEDER}
                    invoke-virtual {v2, v1}, ${GrokNames.POST_ATTACHMENT_SEEDER}->${GrokNames.POST_ATTACHMENT_SEED_METHOD}(${GrokNames.POST_STATE})V
                    :after_empty_reseed
                    nop
                """,
            )

            addInstructionsWithLabels(
                setVideoModeIndex + 1,
                """
                    invoke-virtual {v8}, ${GrokNames.CURRENT_POST_STATE}
                    move-result-object v1
                    invoke-static {v1}, ${GrokNames.COMPLETED_MEDIA}
                    move-result-object v2
                    instance-of v2, v2, ${GrokNames.IMAGE_POST}
                    if-eqz v2, :skip_post_seed_sync
                    iget-object v2, v1, ${GrokNames.POST_STATE}->y:Ljava/util/List;
                    invoke-static {v2}, ${GrokNames.HAS_USER_ATTACHMENTS}
                    move-result v2
                    if-nez v2, :skip_post_seed_sync
                    iget-object v2, v8, ${GrokNames.POST_HANDLER}->C:${GrokNames.POST_ATTACHMENT_SEEDER}
                    invoke-virtual {v2, v1}, ${GrokNames.POST_ATTACHMENT_SEEDER}->${GrokNames.POST_ATTACHMENT_SEED_METHOD}(${GrokNames.POST_STATE})V
                    :skip_post_seed_sync
                    nop
                """,
            )
        }

        // 9. Route single-image Last frame (o0.b != null), Loop (o0.b != null), and Intermediate
        //    frame (!o0.c.isEmpty()) submissions on Imagine Feed through Lo9/q (Lu8/j2) instead of
        //    legacy First-frame-only Lu8/h2.
        FeedVideoSubmitFingerprint.method.apply {
            requireRegisterCount(27)
            val instructions = implementation!!.instructions
            val forcesR2vIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.FORCES_R2V)
            val legacyH2Index = indexOfReference(Opcode.NEW_INSTANCE, GrokNames.FEED_LEGACY_I2V_REQUEST)
            val r2vBranchIndex = legacyH2Index - 7
            val multiframeIndex = legacyH2Index + 21
            check(
                instructions[r2vBranchIndex].opcode == Opcode.IF_NEZ &&
                    instructions[r2vBranchIndex + 1].opcode == Opcode.IF_NEZ,
            ) {
                "Single-image video submit gate in Lnf/i;->O does not match original smali: $this"
            }
            requireRegisters(forcesR2vIndex, 0, 3)
            requireRegisters(r2vBranchIndex, 23)
            requireRegisters(r2vBranchIndex + 1, 12)
            requireRegisters(multiframeIndex, 11)
            requireRegisters(multiframeIndex + 2, 3)

            val multiframeTarget = getInstruction(multiframeIndex)
            addInstructionsWithLabels(
                r2vBranchIndex + 1,
                """
                    iget-object v13, v0, ${GrokNames.KEYFRAME_MARKS}->b:Ljava/lang/String;
                    if-nez v13, :route_feed_multiframe
                    iget-object v13, v0, ${GrokNames.KEYFRAME_MARKS}->c:Ljava/util/List;
                    invoke-interface {v13}, Ljava/util/List;->isEmpty()Z
                    move-result v13
                    if-eqz v13, :route_feed_multiframe
                """,
                ExternalLabel("route_feed_multiframe", multiframeTarget),
            )
        }

        // 10. Route single-image Last frame, Loop, Intermediate frame, and AssetView (V1 == null)
        //     submissions in Media Viewer through Leb/c3 (Lfb/m1 -> Lu8/j2) instead of legacy
        //     First-frame-only Lh8/y.
        PostPromptSubmitFingerprint.method.apply {
            requireRegisterCount(75)
            val instructions = implementation!!.instructions
            val forcesR2vIndex = indexOfReference(Opcode.INVOKE_STATIC, GrokNames.FORCES_R2V)
            val newC3Index = indexOfReference(Opcode.NEW_INSTANCE, GrokNames.POST_MULTIFRAME_TASK)
            val multiframeIndex = newC3Index - 27
            check(
                multiframeIndex == forcesR2vIndex + 68 &&
                    instructions[forcesR2vIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[forcesR2vIndex + 2].opcode == Opcode.IF_NEZ,
            ) {
                "Single-image post video submit gate in Leb/d3;->w1 does not match original smali: $this"
            }
            requireRegisters(forcesR2vIndex, 11, 9)
            requireRegisters(forcesR2vIndex + 1, 4)
            requireRegisters(forcesR2vIndex + 2, 4)
            requireRegisters(multiframeIndex, 13)
            requireRegisters(multiframeIndex + 1, 2, 5)

            val multiframeTarget = getInstruction(multiframeIndex)
            addInstructionsWithLabels(
                forcesR2vIndex + 3,
                """
                    iget-object v4, v11, ${GrokNames.KEYFRAME_MARKS}->b:Ljava/lang/String;
                    if-nez v4, :route_post_multiframe
                    iget-object v4, v11, ${GrokNames.KEYFRAME_MARKS}->c:Ljava/util/List;
                    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z
                    move-result v4
                    if-eqz v4, :route_post_multiframe
                    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z
                    move-result v4
                    if-nez v4, :keep_legacy_i2v
                    invoke-interface {v8}, ${GrokNames.GET_MEDIA_ID}
                    move-result-object v4
                    invoke-virtual {v1, v4}, ${GrokNames.POST_HANDLER}->${GrokNames.POST_RESOLVE_PARENT_IMAGE_METHOD}(${GrokNames.MEDIA_ID})${GrokNames.PARENT_IMAGE_PAIR}
                    move-result-object v4
                    if-eqz v4, :route_post_multiframe
                    :keep_legacy_i2v
                    nop
                """,
                ExternalLabel("route_post_multiframe", multiframeTarget),
            )
        }
    }
}
