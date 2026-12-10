// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CoverScreenHistoryRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cover screen Sites 7, 13–23: History feed, right-rail reactions & remount keys

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.StylePropOverride
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.emitGuardLayoutStateActive
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.emitTransformScale
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.findExportedGetter
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.hasModuleEnvRead
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchCoverConstNumberGetter
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchModuleStyleGetters
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchStyleMemoClosure
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL4_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_OWN_BY_VAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectClosures
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectInsnPcs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

internal object CoverScreenHistoryRewriter {

    fun applyHistoryCellMemos(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val sites = ArrayList<AppliedSite>(3)

        // Site 7: HistoryCell's 3 compact style useMemo closures (0 bytes modified in HistoryCell!)
        val historyMemos = extractHistoryCellStyleMemos(doc, stringIds)
        sites.addAll(patchHistoryImageContainerMemo(doc, stringIds, historyMemos.imageContainerFn, label).sites)
        sites.addAll(patchHistoryImageMemo(doc, stringIds, historyMemos.imageFn, label).sites)
        sites.addAll(patchHistoryMetadataContainerMemo(doc, stringIds, historyMemos.metadataContainerFn, label).sites)

        return sites
    }

    fun applyReactionAndRailSites(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val sites = ArrayList<AppliedSite>(20)

        // Site 13a: REACTION_BAR_HEIGHT getter (56 -> 0 on cover screens because the reaction/activity bar
        // moves to a vertical right-side rail matching the Split Studio viewfinder, eliminating bottom overlap)
        val sendReactionRequired = listOf(
            "StyleSheet",
            "ACTIVITY_PILL_MIN_HEIGHT",
            "REACTION_BAR_HEIGHT",
            "sendMessageText",
            "SendReaction",
        )
        val reactionBarHeightGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = sendReactionRequired,
            exportName = "REACTION_BAR_HEIGHT",
        )
        sites.addAll(
            patchCoverConstNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = reactionBarHeightGetterFn,
                coverValue = 0,
                siteLabel = "$label:reactionBarHeight",
            ).sites,
        )

        // Site 13b: SendReaction vertical right-rail 5-icon capsule (matches Split Studio viewfinder rail)
        val fontSizeId = stringIds.getValue("fontSize")
        val lineHeightId = stringIds.getValue("lineHeight")
        val heightId = stringIds.getValue("height")
        val widthId = stringIds.getValue("width")
        val minHeightId = stringIds.getValue("minHeight")
        val paddingLeftId = stringIds.getValue("paddingLeft")
        val paddingRightId = stringIds.getValue("paddingRight")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingBottomId = stringIds.getValue("paddingBottom")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val leftId = stringIds.getValue("left")
        val rightId = stringIds.getValue("right")
        val gapId = stringIds.getValue("gap")
        val flexId = stringIds.getValue("flex")
        val displayId = stringIds.getValue("display")
        val noneId = stringIds.getValue("none")
        val flexDirectionId = stringIds.getValue("flexDirection")
        val columnId = stringIds.getValue("column")
        val alignItemsId = stringIds.getValue("alignItems")
        val justifyContentId = stringIds.getValue("justifyContent")
        val flexStartId = stringIds.getValue("flex-start")
        val centerId = stringIds.getValue("center")
        val stretchId = stringIds.getValue("stretch")
        val autoId = stringIds.getValue("auto")
        val textAlignId = stringIds.getValue("textAlign")
        val overflowId = stringIds.getValue("overflow")
        val visibleId = stringIds.getValue("visible")
        val transformId = stringIds.getValue("transform")
        val scaleId = stringIds.getValue("scale")

        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = sendReactionRequired,
                exportName = "SendReaction",
                siteLabelPrefix = "$label:SendReaction",
                overrides = listOf(
                    StylePropOverride(
                        propName = "container",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, columnId)
                            asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                            asm.loadConstInt(rTmp1, 56)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, heightId)
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, paddingLeftId)
                            asm.putNewOwnById(rObj, rTmp1, paddingRightId)
                            asm.putNewOwnById(rObj, rTmp1, gapId)
                            asm.loadConstInt(rTmp1, 14)
                            asm.putNewOwnById(rObj, rTmp1, paddingVerticalId)
                            asm.loadConstInt(rTmp1, 28)
                            asm.putNewOwnById(rObj, rTmp1, borderRadiusId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, paddingVerticalId)
                            asm.putNewOwnById(rObj, rTmp1, gapId)
                        },
                    ),
                    StylePropOverride(
                        propName = "sendMessageText",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, noneId)
                            asm.putNewOwnById(rObj, rTmp1, displayId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, flexId)
                            asm.putNewOwnById(rObj, rTmp1, displayId)
                        },
                    ),
                ),
            ).sites,
        )

        // Site 14: HistoryScreen right-side vertical reaction rail (vertically centered with the
        // left-aligned photo via paddingBottom: 32, keeping stock overflow: 'hidden' on wrapper so
        // indexTsx2 fade-out never leaks SendReaction over the photo).
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "History",
                    "reactionBar",
                    "reactionBarInner",
                    "reactionBarWrapper",
                ),
                exportName = "History",
                siteLabelPrefix = "$label:HistoryScreen",
                overrides = listOf(
                    StylePropOverride(
                        propName = "reactionBar",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, leftId)
                            asm.loadConstInt(rTmp1, 6)
                            asm.putNewOwnById(rObj, rTmp1, rightId)
                            asm.loadConstInt(rTmp1, 24)
                            asm.putNewOwnById(rObj, rTmp1, topId)
                            asm.loadConstInt(rTmp1, 32)
                            asm.putNewOwnById(rObj, rTmp1, paddingBottomId)
                            asm.loadConstInt(rTmp1, 64)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, minHeightId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, topId)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, paddingBottomId)
                            asm.loadConstString(rTmp1, flexStartId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                        },
                    ),
                    StylePropOverride(
                        propName = "reactionBarWrapper",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, topId)
                            asm.putNewOwnById(rObj, rTmp1, bottomId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, topId)
                            asm.loadConstString(rTmp1, flexStartId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                            asm.loadConstString(rTmp1, stretchId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                        },
                    ),
                    StylePropOverride(
                        propName = "reactionBarInner",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, paddingHorizontalId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, stretchId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                        },
                    ),
                ),
            ).sites,
        )

        // Site 15: HistoryCell module styles (left-aligns photo + metadata beside the right rail
        // and anchors captions cleanly at the bottom edge of the photo).
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "HistoryCell",
                    "historyCell",
                    "captionPositioning",
                    "caption",
                    "metadataContainer",
                ),
                exportName = "HistoryCell",
                siteLabelPrefix = "$label:HistoryCell",
                overrides = listOf(
                    StylePropOverride(
                        propName = "historyCell",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, flexStartId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                            asm.loadConstInt(rTmp1, 6)
                            asm.putNewOwnById(rObj, rTmp1, paddingLeftId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, paddingLeftId)
                        },
                    ),
                    StylePropOverride("captionPositioning") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 8)
                        asm.putNewOwnById(rObj, rTmp1, bottomId)
                        asm.loadConstInt(rTmp1, 10)
                        asm.putNewOwnById(rObj, rTmp1, paddingHorizontalId)
                    },
                    StylePropOverride("caption") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 13)
                        asm.putNewOwnById(rObj, rTmp1, fontSizeId)
                        asm.loadConstInt(rTmp1, 4)
                        asm.putNewOwnById(rObj, rTmp1, paddingVerticalId)
                        asm.loadConstInt(rTmp1, 10)
                        asm.putNewOwnById(rObj, rTmp1, paddingHorizontalId)
                        asm.loadConstInt(rTmp1, 14)
                        asm.putNewOwnById(rObj, rTmp1, borderRadiusId)
                    },
                ),
            ).sites,
        )

        // Site 16: HistoryCellBottomData styles (both regular env[25] & GroupHistoryCellMetadata env[26]
        // compact 30dp strips with crisp scaled metadata)
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "HistoryCellBottomData",
                    "BOTTOM_DATA_HEIGHT",
                    "toggleViewContainer",
                    "uploadingContainer",
                ),
                exportName = "HistoryCellBottomData",
                siteLabelPrefix = "$label:HistoryCellBottomData",
                overrides = listOf(
                    StylePropOverride("toggleViewContainer") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 30)
                        asm.putNewOwnById(rObj, rTmp1, heightId)
                    },
                    StylePropOverride(
                        propName = "metadata",
                        emitCoverProps = { asm, rObj, rTmp1, rTmp2, rTmp3 ->
                            asm.loadConstInt(rTmp1, 30)
                            asm.putNewOwnById(rObj, rTmp1, heightId)
                            asm.loadConstInt(rTmp1, 6)
                            asm.putNewOwnById(rObj, rTmp1, gapId)
                            emitTransformScale(asm, rObj, 0.86, transformId, scaleId, rTmp1, rTmp2, rTmp3)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, rTmp2, rTmp3 ->
                            emitTransformScale(asm, rObj, 1.0, transformId, scaleId, rTmp1, rTmp2, rTmp3)
                        },
                    ),
                    StylePropOverride("uploadingContainer") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 30)
                        asm.putNewOwnById(rObj, rTmp1, heightId)
                    },
                    StylePropOverride(
                        propName = "container",
                        emitCoverProps = { asm, rObj, rTmp1, rTmp2, rTmp3 ->
                            asm.loadConstInt(rTmp1, 30)
                            asm.putNewOwnById(rObj, rTmp1, heightId)
                            asm.loadConstInt(rTmp1, 6)
                            asm.putNewOwnById(rObj, rTmp1, gapId)
                            emitTransformScale(asm, rObj, 0.80, transformId, scaleId, rTmp1, rTmp2, rTmp3)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, rTmp2, rTmp3 ->
                            emitTransformScale(asm, rObj, 1.0, transformId, scaleId, rTmp1, rTmp2, rTmp3)
                        },
                    ),
                ),
            ).sites,
        )

        // Site 17: ReactionSelectorWithEmojiPicker (vertical stacked 5-icon column: chat + 3 emojis + picker,
        // using crisp 22sp emoji fontSize with zero transform scale so nested styles.row never double-scales)
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "ReactionSelectorWithEmojiPicker",
                    "row",
                    "reactionButtonText",
                ),
                exportName = "ReactionSelectorWithEmojiPicker",
                siteLabelPrefix = "$label:ReactionSelector",
                overrides = listOf(
                    StylePropOverride(
                        propName = "row",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, columnId)
                            asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                            asm.loadConstInt(rTmp1, 8)
                            asm.putNewOwnById(rObj, rTmp1, gapId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, flexStartId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                        },
                    ),
                    StylePropOverride("reactionButtonText") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 22)
                        asm.putNewOwnById(rObj, rTmp1, fontSizeId)
                    },
                ),
            ).sites,
        )

        // Site 18: ActivitySharedStyles (vertical right-rail capsule for own moments)
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "sharedStyles",
                    "pillContent",
                    "activityText",
                    "activityTextContainer",
                ),
                exportName = "sharedStyles",
                siteLabelPrefix = "$label:ActivitySharedStyles",
                overrides = listOf(
                    StylePropOverride("pillContent") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstString(rTmp1, columnId)
                        asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                        asm.loadConstInt(rTmp1, 56)
                        asm.putNewOwnById(rObj, rTmp1, minHeightId)
                        asm.loadConstInt(rTmp1, 10)
                        asm.putNewOwnById(rObj, rTmp1, paddingVerticalId)
                        asm.loadConstInt(rTmp1, 6)
                        asm.putNewOwnById(rObj, rTmp1, paddingHorizontalId)
                        asm.loadConstInt(rTmp1, 4)
                        asm.putNewOwnById(rObj, rTmp1, gapId)
                    },
                    StylePropOverride(
                        propName = "activityText",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstInt(rTmp1, 10)
                            asm.putNewOwnById(rObj, rTmp1, fontSizeId)
                            asm.loadConstInt(rTmp1, 12)
                            asm.putNewOwnById(rObj, rTmp1, lineHeightId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, textAlignId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, leftId)
                            asm.putNewOwnById(rObj, rTmp1, textAlignId)
                        },
                    ),
                ),
            ).sites,
        )

        // Site 19: ActivityPill vertical capsule + stacked reactions + vertical loadingContent + sparkles
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "ActivityPill",
                    "activitiesContainer",
                    "loadingContent",
                    "sparkles",
                    "pill",
                ),
                exportName = "ActivityPill",
                siteLabelPrefix = "$label:ActivityPill",
                overrides = listOf(
                    StylePropOverride(
                        propName = "pill",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, columnId)
                            asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                            asm.loadConstInt(rTmp1, 56)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstInt(rTmp1, 26)
                            asm.putNewOwnById(rObj, rTmp1, borderRadiusId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                        },
                    ),
                    StylePropOverride("activitiesContainer") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstString(rTmp1, columnId)
                        asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                        asm.loadConstInt(rTmp1, 4)
                        asm.putNewOwnById(rObj, rTmp1, gapId)
                    },
                    StylePropOverride("loadingContent") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstString(rTmp1, columnId)
                        asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                        asm.loadConstInt(rTmp1, 4)
                        asm.putNewOwnById(rObj, rTmp1, gapId)
                    },
                    StylePropOverride("sparkles") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 18)
                        asm.putNewOwnById(rObj, rTmp1, widthId)
                        asm.putNewOwnById(rObj, rTmp1, heightId)
                    },
                ),
            ).sites,
        )

        // Site 20: StackedAvatars vertical 1.0x (32dp) crescent-cutout column inside the 56dp
        // ActivityPill (90-degree rotated maskField: left=-35, top=-11 punches the exact 3dp crescent
        // cutout out of the bottom of each overlapped avatar including avatar #3 above +N; masked
        // keeps full 32x32 bitmap bounds while marginBottom=-8 pulls the next item to a 24dp stride).
        val hiddenId = stringIds.getValue("hidden")
        val marginBottomId = stringIds.getValue("marginBottom")
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "StackedAvatars",
                    "stacked",
                    "masked",
                    "maskField",
                    "row",
                ),
                exportName = "StackedAvatars",
                siteLabelPrefix = "$label:StackedAvatars",
                overrides = listOf(
                    StylePropOverride(
                        propName = "row",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, columnId)
                            asm.putNewOwnById(rObj, rTmp1, flexDirectionId)
                            asm.loadConstString(rTmp1, flexStartId)
                            asm.putNewOwnById(rObj, rTmp1, alignItemsId)
                            asm.loadConstString(rTmp1, centerId)
                            asm.putNewOwnById(rObj, rTmp1, justifyContentId)
                            asm.loadConstInt(rTmp1, 32)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstString(rTmp1, visibleId)
                            asm.putNewOwnById(rObj, rTmp1, overflowId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstString(rTmp1, autoId)
                            asm.putNewOwnById(rObj, rTmp1, widthId)
                            asm.loadConstString(rTmp1, hiddenId)
                            asm.putNewOwnById(rObj, rTmp1, overflowId)
                        },
                    ),
                    StylePropOverride(
                        propName = "masked",
                        emitCoverProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstInt(rTmp1, -8)
                            asm.putNewOwnById(rObj, rTmp1, marginBottomId)
                        },
                        emitInactiveProps = { asm, rObj, rTmp1, _, _ ->
                            asm.loadConstInt(rTmp1, 0)
                            asm.putNewOwnById(rObj, rTmp1, marginBottomId)
                        },
                    ),
                    StylePropOverride("maskField") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, -35)
                        asm.putNewOwnById(rObj, rTmp1, leftId)
                        asm.loadConstInt(rTmp1, -11)
                        asm.putNewOwnById(rObj, rTmp1, topId)
                    },
                ),
            ).sites,
        )

        // Site 21 & 22: Live fold/unfold remount keys on History reactionBar & HistoryCell BottomData
        // so React-Compiler-memoized children (SendReaction, ReactionSelector, ActivityPill,
        // StackedAvatars, HistoryCellBottomData, RegularHistoryCellMetadata, GroupHistoryCellMetadata)
        // cleanly re-evaluate live style getters on every cover <-> unfolded transition.
        sites.addAll(patchHistoryReactionBarRemountKey(doc, stringIds, label).sites)
        sites.addAll(patchHistoryCellBottomDataRemountKey(doc, stringIds, label).sites)

        // Site 23: SendReaction hideTextReply = !(globalThis.layoutState?.active) so cover screens
        // render Locket's built-in 26x26 chat bubble SVG icon above the 3 quick emojis + picker.
        sites.addAll(patchSendReactionHideTextReply(doc, stringIds, label).sites)

        return sites
    }

    // =========================================================================
    // SITE 7: HistoryCell's 3 COMPACT STYLE useMemo CLOSURES (0 BYTES IN HistoryCell)
    // =========================================================================

    private data class HistoryCellStyleMemos(
        val imageContainerFn: FunctionMeta,
        val imageFn: FunctionMeta,
        val metadataContainerFn: FunctionMeta,
    )

    private fun extractHistoryCellStyleMemos(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HistoryCellStyleMemos {
        val emptyId = stringIds.getValue("")
        val reqCellIds = listOf(
            stringIds.getValue("HistoryCellBottomData"),
            stringIds.getValue("historyCell"),
            stringIds.getValue("ZoomRotateSnapView"),
            stringIds.getValue("bottomReserve"),
        )
        val cellCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, fn, reqCellIds)
        }
        require(cellCandidates.size == 1) {
            "Expected 1 HistoryCell function, found ${cellCandidates.size}."
        }
        val cellFn = cellCandidates.single()
        val cellCode = doc.copySlice(cellFn.codeOffset, cellFn.codeSize)
        val closures = collectClosures(cellCode, generatorsOnly = false)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .filter { it.paramCount == 1 && it.codeSize <= 140 }

        val imageContainerId = stringIds.getValue("imageContainer")
        val imageId = stringIds.getValue("image")
        val metadataContainerId = stringIds.getValue("metadataContainer")
        val widthId = stringIds.getValue("width")
        val borderRadiusId = stringIds.getValue("borderRadius")

        fun findUniqueMemo(name: String, predicate: (FunctionMeta) -> Boolean): FunctionMeta {
            val hits = closures.filter { hasModuleEnvRead(doc, it) && predicate(it) }
            require(hits.size == 1) {
                "Expected 1 HistoryCell '$name' style useMemo closure, found ${hits.size}."
            }
            return hits.single()
        }

        return HistoryCellStyleMemos(
            imageContainerFn = findUniqueMemo("imageContainer") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(imageContainerId, borderRadiusId, widthId))
            },
            imageFn = findUniqueMemo("image") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(imageId, widthId)) &&
                    !HbcDecoder.containsAllStringRefs(doc, fn, listOf(borderRadiusId))
            },
            metadataContainerFn = findUniqueMemo("metadataContainer") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(metadataContainerId, widthId))
            },
        )
    }

    private fun patchHistoryImageContainerMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val topId = stringIds.getValue("top")
        val widthId = stringIds.getValue("width")
        val borderRadiusId = stringIds.getValue("borderRadius")

        return patchStyleMemoClosure(doc, stringIds, fn, "$label:historyImageContainerMemo") { asm, rRet, rState, s1, s2, s3, _ ->
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, topId) // historyImgSize
            asm.putNewOwnById(s1, s2, widthId)
            asm.loadConstDouble(s3, 6.9)
            asm.div(s2, s2, s3)
            asm.putNewOwnById(s1, s2, borderRadiusId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchHistoryImageMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val topId = stringIds.getValue("top")
        val widthId = stringIds.getValue("width")

        return patchStyleMemoClosure(doc, stringIds, fn, "$label:historyImageMemo") { asm, rRet, rState, s1, s2, s3, _ ->
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, topId) // historyImgSize
            asm.putNewOwnById(s1, s2, widthId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchHistoryMetadataContainerMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val topId = stringIds.getValue("top")
        val widthId = stringIds.getValue("width")
        val paddingTopId = stringIds.getValue("paddingTop")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")

        return patchStyleMemoClosure(doc, stringIds, fn, "$label:historyMetadataContainerMemo") { asm, rRet, rState, s1, s2, s3, _ ->
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, topId) // center metadata directly under the left-aligned photo
            asm.putNewOwnById(s1, s2, widthId)
            asm.loadConstInt(s2, 2)
            asm.putNewOwnById(s1, s2, paddingTopId)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, paddingHorizontalId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    // =========================================================================
    // SITE 21 & 22: LIVE FOLD/UNFOLD REMOUNT KEYS (History & HistoryCell)
    // =========================================================================

    private fun patchHistoryReactionBarRemountKey(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val emptyId = stringIds.getValue("")
        val reqIds = listOf(
            stringIds.getValue("reactionBar"),
            stringIds.getValue("reactionBarWrapper"),
            stringIds.getValue("reactionBarInner"),
            stringIds.getValue("ActivityPill"),
            stringIds.getValue("SendReaction"),
        )
        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(candidates.size == 1) {
            "Expected 1 History component function for reactionBar remount key, found ${candidates.size}."
        }
        val orig = doc.readFunctionMeta(candidates.single().index)
        requireSmallMutableFn(orig, "History")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val pcs = collectInsnPcs(origCode)

        val reactionBarId = stringIds.getValue("reactionBar")
        val styleId = stringIds.getValue("style")

        // Anchor: GetById(rBarStyle, _, "reactionBar") -> PutOwnByIndex(rArr, rBarStyle, 0)
        // -> PutNewOwnById(rProps, rArr, "style") -> first Call3(_, _, _, _, rProps) for reactionBar.
        var barStyleReg = -1
        var barStyleArrReg = -1
        var barPropsReg = -1
        var call3Pc = -1

        for (pc in pcs) {
            if (barStyleReg < 0) {
                val g = HbcDecoder.decodeGetById(origCode, pc, origCode.size)
                if (g != null && g.stringId == reactionBarId) {
                    // Skip the initial useSharedValue(barVis.reactionBar) read earlier in the function:
                    // only match the JSX style array construction (followed shortly by PutOwnByIndex 0).
                    barStyleReg = g.dstReg
                }
                continue
            }
            if (barStyleArrReg < 0) {
                if (origCode[pc] == OP_DEFINE_OWN_BY_INDEX &&
                    (origCode[pc + 2].toInt() and 0xff) == barStyleReg &&
                    (origCode[pc + 3].toInt() and 0xff) == 0
                ) {
                    barStyleArrReg = origCode[pc + 1].toInt() and 0xff
                    continue
                }
                val g = HbcDecoder.decodeGetById(origCode, pc, origCode.size)
                if (g != null && g.stringId == reactionBarId) {
                    barStyleReg = g.dstReg
                }
                continue
            }
            if (barPropsReg < 0) {
                val put = HbcDecoder.decodePutNewOwnById(origCode, pc, origCode.size)
                if (put != null && put.stringId == styleId && put.valReg == barStyleArrReg) {
                    barPropsReg = put.objReg
                }
                continue
            }
            if (origCode[pc] == OP_CALL3 && (origCode[pc + 5].toInt() and 0xff) == barPropsReg) {
                call3Pc = pc
                break
            }
        }
        require(call3Pc > 0) {
            "Could not locate reactionBar jsxs Call3 in History fn#${orig.index} " +
                "(barStyleReg=$barStyleReg, arrReg=$barStyleArrReg, propsReg=$barPropsReg)."
        }

        return upgradeJsxCall3ToCoverKeyCall4(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            origCode = origCode,
            call3Pc = call3Pc,
            siteLabel = "$label:HistoryReactionBarKey",
        )
    }

    private fun patchHistoryCellBottomDataRemountKey(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val emptyId = stringIds.getValue("")
        val reqIds = listOf(
            stringIds.getValue("HistoryCellBottomData"),
            stringIds.getValue("historyCell"),
            stringIds.getValue("ZoomRotateSnapView"),
            stringIds.getValue("bottomReserve"),
        )
        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(candidates.size == 1) {
            "Expected 1 HistoryCell component function for BottomData remount key, found ${candidates.size}."
        }
        val orig = doc.readFunctionMeta(candidates.single().index)
        requireSmallMutableFn(orig, "HistoryCell")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val pcs = collectInsnPcs(origCode)

        val bottomDataId = stringIds.getValue("HistoryCellBottomData")
        var compReg = -1
        var call3Pc = -1

        for (pc in pcs) {
            if (compReg < 0) {
                val g = HbcDecoder.decodeGetById(origCode, pc, origCode.size)
                if (g != null && g.stringId == bottomDataId) {
                    compReg = g.dstReg
                }
                continue
            }
            if (origCode[pc] == OP_CALL3 && (origCode[pc + 4].toInt() and 0xff) == compReg) {
                require(call3Pc < 0) {
                    "Ambiguous HistoryCellBottomData jsx Call3 in HistoryCell fn#${orig.index}."
                }
                call3Pc = pc
            }
        }
        require(call3Pc > 0) {
            "Could not locate HistoryCellBottomData jsx Call3 in HistoryCell fn#${orig.index} (compReg=$compReg)."
        }

        return upgradeJsxCall3ToCoverKeyCall4(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            origCode = origCode,
            call3Pc = call3Pc,
            siteLabel = "$label:HistoryCellBottomDataKey",
        )
    }

    /**
     * Replaces a 6-byte `Call3 rDst, rCallee, rThis, rType, rProps` (`jsx`/`jsxs(Type, props)`) with
     * `rKey = globalThis.layoutState?.active ? "1" : "0"; Call4 rDst, rCallee, rThis, rType, rProps, rKey`
     * while keeping [orig.frameSize] unchanged (safe even for functions containing stack-top `OP_CALL`).
     */
    private fun upgradeJsxCall3ToCoverKeyCall4(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        origCode: ByteArray,
        call3Pc: Int,
        siteLabel: String,
    ): RelocationResult {
        val rDst = origCode[call3Pc + 1].toInt() and 0xff
        val rCallee = origCode[call3Pc + 2].toInt() and 0xff
        val rThis = origCode[call3Pc + 3].toInt() and 0xff
        val rType = origCode[call3Pc + 4].toInt() and 0xff
        val rProps = origCode[call3Pc + 5].toInt() and 0xff

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val maxCall4Reg = orig.frameSize - CALL4_OUTGOING_SLOTS - 1
        require(maxCall4Reg >= 2) {
            "$siteLabel fn#${orig.index} frameSize=${orig.frameSize} lacks Call4-safe register headroom."
        }
        val excludeRegs = buildSet {
            add(rDst); add(rCallee); add(rThis); add(rType); add(rProps)
            for (r in (maxCall4Reg + 1) until orig.frameSize) add(r)
        }
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = call3Pc + 6,
            frameSize = orig.frameSize,
            exclude = excludeRegs,
            count = 4,
            exceptionHandlers = excHandlers,
        )
        require(dead.all { it <= maxCall4Reg }) {
            "$siteLabel fn#${orig.index} selected non-Call4-safe scratch registers $dead (max=$maxCall4Reg)."
        }
        val rKey = dead[0]
        val rState = dead[1]
        val rTmp1 = dead[2]
        val rTmp2 = dead[3]

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val keyStockId = stringIds.getValue("0")
        val keyCoverId = stringIds.getValue("1")

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 64)
        val lblDoCall = asm.createLabel("keyCall4")

        asm.loadConstString(rKey, keyStockId)
        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = rState, rTmp1 = rTmp1, rTmp2 = rTmp2, lblSkip = lblDoCall)
        asm.loadConstString(rKey, keyCoverId)
        asm.bind(lblDoCall)
        asm.call4(rDst, rCallee, rThis, rType, rProps, rKey)

        val outcome = HbcRelocator.replaceInstructionAndAdjustJumps(
            origCode = origCode,
            replaceOff = call3Pc,
            replacementBlock = asm.finish(),
            label = siteLabel,
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 23: SendReaction hideTextReply = !(globalThis.layoutState?.active)
    // =========================================================================

    private fun patchSendReactionHideTextReply(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val fnNameId = stringIds.getValue("SendReaction")
        val reqIds = listOf(
            stringIds.getValue("sendMessageText"),
            stringIds.getValue("hideTextReply"),
            stringIds.getValue("ReactionSelectorWithEmojiPicker"),
        )
        val candidates = doc.functionsNamed(fnNameId).filter { fn ->
            fn.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(candidates.size == 1) {
            "Expected 1 SendReaction function for hideTextReply toggle, found ${candidates.size}."
        }
        val orig = doc.readFunctionMeta(candidates.single().index)
        requireSmallMutableFn(orig, "SendReaction")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val pcs = collectInsnPcs(origCode)
        val hideTextReplyId = stringIds.getValue("hideTextReply")

        var loadTruePc = -1
        var valReg = -1

        for (i in 0 until pcs.size - 1) {
            val pc = pcs[i]
            if (origCode[pc] != OP_LOAD_CONST_TRUE) continue
            val rVal = origCode[pc + 1].toInt() and 0xff

            // Pattern 1: LoadConstTrue rVal; LoadConstString rKey, 'hideTextReply'; PutOwnByVal rObj, rVal, rKey, _
            if (i + 2 < pcs.size) {
                val strPc = pcs[i + 1]
                val strMatch = HbcDecoder.matchLoadConstString(origCode, strPc, hideTextReplyId)
                val putPc = pcs[i + 2]
                if (strMatch != null && origCode[putPc] == OP_PUT_OWN_BY_VAL &&
                    (origCode[putPc + 2].toInt() and 0xff) == rVal &&
                    (origCode[putPc + 3].toInt() and 0xff) == (origCode[strPc + 1].toInt() and 0xff)
                ) {
                    require(loadTruePc < 0) { "Ambiguous hideTextReply LoadConstTrue in SendReaction fn#${orig.index}." }
                    loadTruePc = pc
                    valReg = rVal
                    continue
                }
            }
            // Pattern 2: LoadConstTrue rVal; PutNewOwnById rObj, rVal, 'hideTextReply'
            val putId = HbcDecoder.decodePutNewOwnById(origCode, pcs[i + 1], origCode.size)
            if (putId != null && putId.stringId == hideTextReplyId && putId.valReg == rVal) {
                require(loadTruePc < 0) { "Ambiguous hideTextReply LoadConstTrue in SendReaction fn#${orig.index}." }
                loadTruePc = pc
                valReg = rVal
            }
        }
        require(loadTruePc > 0 && valReg >= 0) {
            "Could not locate hideTextReply: true assignment in SendReaction fn#${orig.index}."
        }

        // Preserve orig.frameSize so SendReaction's preceding CallBuiltin stack-top args stay intact.
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = loadTruePc + 2,
            frameSize = orig.frameSize,
            exclude = setOf(valReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        val rState = dead[0]
        val rTmp1 = dead[1]
        val rTmp2 = dead[2]

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 48)
        val lblKeepTrue = asm.createLabel("hideReplyKeepTrue")

        asm.loadConstOp(OP_LOAD_CONST_TRUE, valReg)
        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = rState, rTmp1 = rTmp1, rTmp2 = rTmp2, lblSkip = lblKeepTrue)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, valReg)
        asm.bind(lblKeepTrue)

        val outcome = HbcRelocator.replaceInstructionAndAdjustJumps(
            origCode = origCode,
            replaceOff = loadTruePc,
            replacementBlock = asm.finish(),
            label = "$label:SendReactionHideTextReply",
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:SendReactionHideTextReply",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }
}
