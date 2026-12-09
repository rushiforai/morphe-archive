// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CoverScreenRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Reactive cover screen & Galaxy Z Flip Flex Window HBC v96 rewriter (0 bytes in Home)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Implements the **Cover screen & Z Flip layout** Hermes HBC v96 rewriter with **zero bytes
 * modified in `Home` (`fn#52236`)** and 100% dynamic structural discovery across Locket bundles:
 *
 * 1. **`useDimensions` module init (`fn#30265`/`30266`)**: persists the already-required
 *    `react-native` module object into a new environment slot (`envSize + 1`) so `useDimensions`
 *    can subscribe to `rn.useWindowDimensions()` live.
 * 2. **`useDimensions` hook (`fn#30270`/`30271`)**: calls `rn.useWindowDimensions()` alongside
 *    `useSafeAreaInsets()`, reads `RNFBConfigModule` (`screenLayout`, `displayMode`,
 *    `containerLayout`, `barStyle`), computes Split Studio / Compact Vertical or 100% stock tall
 *    dimensions, caches by `(dimKey, stateKey)` in `c(3)`, and publishes the live snapshot onto
 *    `globalThis.layoutState` using only pre-existing HBC identifiers (zero new strings).
 * 3. **`Home` module init `styles` (`fn#52216`) + `Home` export getter (`fn#52221`)**: installs
 *    sentinel-bound `Object.defineProperty` getters on `styles.dotsContainer` and `styles.bottom`
 *    so Split Studio lifts `dotsContainer` into `position: 'absolute'` inside the viewfinder bottom
 *    edge and trims `styles.bottom`'s hardcoded `paddingBottom: 40` down to `4`.
 * 4. **`Home`'s 4 compact style `useMemo` closures (`container`, `image`, `mainButtons`,
 *    `mainButton`)**: keep `container` in stock `flexDirection: 'column'` at all times (never
 *    mutating `flexDirection` / `flexWrap` on Reanimated's `Animated.View`, avoiding Fabric/Yoga
 *    `row -> column` `computedFlexBasis` retention on unfold), position Split Studio's right thumb
 *    rail cleanly beside the left-aligned 1:1 viewfinder via `position: 'absolute'`, and explicitly
 *    reset every cover-added Yoga property (`position`, `top`, `right`, `left`, `width`, `height`,
 *    `alignSelf`, `marginLeft`, `marginTop`, `flex`/`flexGrow`/`flexShrink`/`flexBasis`,
 *    `paddingTop`, `justifyContent`, `alignItems`, `transform`) when unfolded.
 * 5. **`CAPTURE_BUTTON_WIDTH_RATIO` & `CAPTURE_BUTTON_BORDER_RATIO` getters**: return
 *    `layoutState.scale` (`shutterPx / stockSafeH`) and `layoutState.borderWidth` (`max(0.0055, 3.8 / stockSafeH)`)
 *    on cover screens for bold `56–82 dp` Split Studio (`58–68 dp` Vertical) touch targets with a crisp `~3.8 dp` gold ring.
 * 6. **`NAV_BAR_RESERVED_HEIGHT` getter & `FloatingNavBar`**: returns `layoutState.height`
 *    (`6` / `50` / `78`), hides `FloatingNavBar` AFTER all React hooks run (at the final `Ret`,
 *    preserving hook order across live fold/unfold), and scales the `compact` pill to `0.86x`
 *    without overriding Reanimated's animated opacity/transform style.
 * 7. **Cover polish & History right-rail sites**: `HistoryCell`'s 3 style `useMemo` closures,
 *    `FloatingNavBarAccessories`, `HomeBottomSection`, `QrCodeDiscoveryTooltip`, `FloatingHeader`
 *    (hidden by default on cover, revealable on demand via cover swipe-down gesture as a `54 dp`
 *    frosted top bar), `HomeHeader`, `REACTION_BAR_NAV_GAP` (`24 -> 6`), `REACTION_BAR_HEIGHT`
 *    (`56 -> 0`), live module-init style getters for `SendReaction` (56 dp vertical glass capsule,
 *    hidden text label), `HistoryScreen` (vertically centered right rail, stock `overflow: 'hidden'`
 *    on wrapper), `HistoryCell` (left-aligned photo + compact captions), `HistoryCellBottomData`
 *    (compact `30 dp` regular & group metadata strips), `ReactionSelectorWithEmojiPicker` (vertical
 *    5-icon column with `22 sp` emojis, zero double-scaling), `ActivitySharedStyles`, `ActivityPill`
 *    (incl. vertical `loadingContent`), `StackedAvatars` (vertical `1.0x` crescent-cutout overlap),
 *    and `HomeTabHeader` (`54 dp` height + `14 dp` cover horizontal padding when revealed), plus live
 *    fold/unfold remount keys on `History` `reactionBar` & `HistoryCell` `HistoryCellBottomData` and
 *    `SendReaction`'s `hideTextReply: !(layoutState?.active)` prop — `44` relocated sites total,
 *    `0` bytes touched in `Home`, `0` new HBC strings.
 */
internal object CoverScreenRewriter {

    private const val OP_LESS: Byte = 0x12
    private const val OP_DIV: Byte = 0x1a
    private const val OP_PUT_OWN_BY_VAL: Byte = 0x46
    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val CALL4_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 4 // 10 slots

    fun applyCoverScreenLayout(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CoverScreenLayout,
        label: String = mutation.label,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(44)

        // Site 1 & 2: useDimensions module init + useDimensions hook
        val dimCtx = extractDimensionsContext(doc, stringIds)
        sites.addAll(patchDimensionsModuleInit(doc, dimCtx, label).sites)
        sites.addAll(patchUseDimensionsHook(doc, stringIds, dimCtx, mutation, label).sites)

        // Site 3: Home module init styles + Home export getter (live dotsContainer & bottom getters)
        val homeModCtx = extractHomeModuleContext(doc, stringIds)
        sites.addAll(patchHomeModuleInit(doc, stringIds, homeModCtx, label).sites)
        sites.addAll(patchHomeStylesGetter(doc, stringIds, homeModCtx, label).sites)

        // Site 4: Home's 4 tiny style useMemo closures (0 bytes modified in Home itself!)
        val memos = extractHomeStyleMemos(doc, stringIds)
        sites.addAll(patchContainerMemo(doc, stringIds, memos.containerFn, label).sites)
        sites.addAll(patchImageMemo(doc, stringIds, memos.imageFn, label).sites)
        sites.addAll(patchMainButtonsMemo(doc, stringIds, memos.mainButtonsFn, label).sites)
        sites.addAll(patchMainButtonMemo(doc, stringIds, memos.mainButtonFn, label).sites)

        // Site 5a & 5b: CAPTURE_BUTTON_WIDTH_RATIO & CAPTURE_BUTTON_BORDER_RATIO getters
        val captureConstsRequired = listOf(
            "CAPTURE_BUTTON_WIDTH_RATIO",
            "CAPTURE_BUTTON_BORDER_RATIO",
            "CAPTURE_BUTTON_SHOULD_RESET",
        )
        val shutterRatioGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = captureConstsRequired,
            exportName = "CAPTURE_BUTTON_WIDTH_RATIO",
        )
        sites.addAll(
            patchLayoutStateNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = shutterRatioGetterFn,
                statePropName = "scale",
                siteLabel = "$label:captureButtonRatio",
            ).sites,
        )
        val shutterBorderRatioGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = captureConstsRequired,
            exportName = "CAPTURE_BUTTON_BORDER_RATIO",
        )
        sites.addAll(
            patchLayoutStateNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = shutterBorderRatioGetterFn,
                statePropName = "borderWidth",
                siteLabel = "$label:captureButtonBorderRatio",
            ).sites,
        )

        // Site 6a & 6c: NAV_BAR_RESERVED_HEIGHT & REACTION_BAR_NAV_GAP getters
        val navConstsRequired = listOf(
            "NAV_BAR_RESERVED_HEIGHT",
            "NAV_BAR_HEIGHT",
            "NAV_BAR_VERTICAL_MARGIN",
            "REACTION_BAR_NAV_GAP",
            "FloatingNavBar",
        )
        val navReservedGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = navConstsRequired,
            exportName = "NAV_BAR_RESERVED_HEIGHT",
        )
        sites.addAll(
            patchLayoutStateNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = navReservedGetterFn,
                statePropName = "height",
                siteLabel = "$label:navBarReservedHeight",
            ).sites,
        )
        val reactionBarNavGapGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = navConstsRequired,
            exportName = "REACTION_BAR_NAV_GAP",
        )
        sites.addAll(
            patchCoverConstNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = reactionBarNavGapGetterFn,
                coverValue = 6,
                siteLabel = "$label:reactionBarNavGap",
            ).sites,
        )

        // Site 6b: FloatingNavBar component (post-hook hidden return null + compact bottom/scale)
        sites.addAll(patchFloatingNavBar(doc, stringIds, label).sites)

        // Site 7: HistoryCell's 3 compact style useMemo closures (0 bytes modified in HistoryCell!)
        val historyMemos = extractHistoryCellStyleMemos(doc, stringIds)
        sites.addAll(patchHistoryImageContainerMemo(doc, stringIds, historyMemos.imageContainerFn, label).sites)
        sites.addAll(patchHistoryImageMemo(doc, stringIds, historyMemos.imageFn, label).sites)
        sites.addAll(patchHistoryMetadataContainerMemo(doc, stringIds, historyMemos.metadataContainerFn, label).sites)

        // Site 8: FloatingNavBarAccessories (post-hook hidden return null so Grid/Share never collide with MomentReplyBar)
        sites.addAll(patchFloatingNavBarAccessories(doc, stringIds, label).sites)

        // Site 9: HomeBottomSection (keep slim 'History v' cue when nav bar is hidden so Pre-Capture has
        // a recognizable History affordance; hide when compact/stock FloatingNavBar already occupies the bottom)
        sites.addAll(
            patchPostHookNullWhenCoverActive(
                doc = doc,
                stringIds = stringIds,
                functionName = "HomeBottomSection",
                requiredStrings = listOf("HistoryButton", "historyButtonWrapper"),
                siteLabel = "$label:HomeBottomSection",
                onlyWhenNavVisible = true,
            ).sites,
        )

        // Site 10: QrCodeDiscoveryTooltip (post-hook active -> null to prevent QR tooltip clipping off cover screen)
        sites.addAll(
            patchPostHookNullWhenCoverActive(
                doc = doc,
                stringIds = stringIds,
                functionName = "QrCodeDiscoveryTooltip",
                requiredStrings = listOf("qr_code_discovery_tooltip_home", "ic_qr_code"),
                siteLabel = "$label:QrCodeDiscoveryTooltip",
            ).sites,
        )

        // Site 11: FloatingHeader (Polls, Friends, Avatar) — hidden by default on cover screens
        // (headerHeight = 0), revealable on demand via cover swipe-down gesture (54dp frosted top bar)
        // while keeping 100% stock rendering on unfold.
        sites.addAll(patchFloatingHeader(doc, stringIds, label).sites)
        // Site 12: Hide HomeHeader (Post-Capture header) post-hook on cover screens so headerHeight = 0
        // maximizes viewfinder size without overflow (MomentDrafts renders an interactive cover DRAFT pill).
        sites.addAll(
            patchPostHookNullWhenCoverActive(
                doc = doc,
                stringIds = stringIds,
                functionName = "HomeHeader",
                requiredStrings = listOf("mediaToUpload", "enableDownload", "DownloadButton", "send_to"),
                siteLabel = "$label:HomeHeader",
            ).sites,
        )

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
        val borderWidthId = stringIds.getValue("borderWidth")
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

        // Site 24: HomeTabHeader — restore 54dp height & compact 14dp horizontal padding when the
        // cover swipe-down top bar is revealed (100% stock on unfolded screens).
        sites.addAll(patchHomeTabHeader(doc, stringIds, label).sites)
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "HomeTabHeader",
                    "headerRow",
                ),
                exportName = "HomeTabHeader",
                siteLabelPrefix = "$label:HomeTabHeaderStyles",
                overrides = listOf(
                    StylePropOverride("headerRow") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 14)
                        asm.putNewOwnById(rObj, rTmp1, paddingHorizontalId)
                    },
                ),
            ).sites,
        )

        return RelocationResult(sites)
    }

    // =========================================================================
    // SITE 1 & 2: useDimensions MODULE INIT + HOOK
    // =========================================================================

    private data class DimensionsContext(
        val moduleInitFn: FunctionMeta,
        val useDimensionsFn: FunctionMeta,
        val moduleEnvReg: Int,
        val rnModReg: Int,
        val getDimensionsPc: Int,
        val rnModSlot: Int,
        val compilerModSlot: Int,
        val safeAreaModSlot: Int,
        val appHeightSlot: Int,
        val appWidthSlot: Int,
    )

    private fun extractDimensionsContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): DimensionsContext {
        val emptyId = stringIds.getValue("")
        val headerHeightConstId = stringIds.getValue("HEADER_HEIGHT")
        val borderDivisorId = stringIds.getValue("IMAGE_BORDER_RADIUS_DIVISOR")
        val useDimId = stringIds.getValue("useDimensions")
        val dimensionsId = stringIds.getValue("Dimensions")

        val modCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(
                doc,
                fn,
                listOf(headerHeightConstId, borderDivisorId, useDimId, dimensionsId),
            )
        }
        require(modCandidates.size == 1) {
            "Expected 1 useDimensions module init function, found ${modCandidates.size}."
        }
        val modFn = modCandidates.single()
        require(!modFn.overflowed && (modFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useDimensions module init fn#${modFn.index} uses unsupported header/debug flags."
        }
        val modCode = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        val modPcs = collectInsnPcs(modCode)

        var moduleEnvReg = -1
        var rnModReg = -1
        var getDimensionsPc = -1
        var useDimFn: FunctionMeta? = null

        for (pc in modPcs) {
            if (modCode[pc] == OP_CREATE_ENVIRONMENT && moduleEnvReg < 0) {
                moduleEnvReg = modCode[pc + 1].toInt() and 0xff
            }
            val g = HbcDecoder.decodeGetById(modCode, pc)
            if (g != null && g.stringId == dimensionsId && getDimensionsPc < 0) {
                getDimensionsPc = pc
                rnModReg = g.objReg
            }
            val cl = HbcDecoder.decodeCreateClosure(modCode, pc, generatorsOnly = false)
            if (cl != null) {
                val target = doc.readFunctionMeta(cl.funcIdx)
                if (target.nameId == useDimId) {
                    require(useDimFn == null || useDimFn.index == target.index) {
                        "Ambiguous useDimensions closures in fn#${modFn.index}."
                    }
                    useDimFn = target
                }
            }
        }
        require(moduleEnvReg >= 0 && rnModReg >= 0 && getDimensionsPc > 0) {
            "Could not resolve module env ($moduleEnvReg) / react-native reg ($rnModReg) / Dimensions PC ($getDimensionsPc) in fn#${modFn.index}."
        }
        require(useDimFn != null) {
            "Could not locate useDimensions closure inside module init fn#${modFn.index}."
        }
        require(!useDimFn.overflowed && (useDimFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useDimensions fn#${useDimFn.index} uses unsupported header/debug flags."
        }
        val rnModSlot = modFn.envSize
        require(rnModSlot < 0xff) {
            "useDimensions module init fn#${modFn.index} envSize=${modFn.envSize} has no free slot."
        }

        // Inspect stock useDimensions hook to dynamically resolve its env slots.
        val hookCode = doc.copySlice(useDimFn.codeOffset, useDimFn.codeSize)
        val hookPcs = collectInsnPcs(hookCode)
        val cId = stringIds.getValue("c")
        val useSafeAreaId = stringIds.getValue("useSafeAreaInsets")
        val appHeightId = stringIds.getValue("appHeight")
        val appWidthId = stringIds.getValue("appWidth")

        var hookEnv0Reg = -1
        var compilerModSlot = -1
        var safeAreaModSlot = -1
        var appHeightSlot = -1
        var appWidthSlot = -1

        for (i in hookPcs.indices) {
            val pc = hookPcs[i]
            if (hookCode[pc] == OP_GET_ENVIRONMENT && (hookCode[pc + 2].toInt() and 0xff) == 0) {
                hookEnv0Reg = hookCode[pc + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(hookCode, pc)
            if (load != null && load.envReg == hookEnv0Reg && i + 1 < hookPcs.size) {
                val nextPc = hookPcs[i + 1]
                val nextGet = HbcDecoder.decodeGetById(hookCode, nextPc)
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == cId && compilerModSlot < 0) compilerModSlot = load.slot
                    if (nextGet.stringId == useSafeAreaId && safeAreaModSlot < 0) safeAreaModSlot = load.slot
                }
                val nextPut = HbcDecoder.decodePutNewOwnById(hookCode, nextPc)
                if (nextPut != null && nextPut.valReg == load.dstReg) {
                    if (nextPut.stringId == appHeightId && appHeightSlot < 0) appHeightSlot = load.slot
                    if (nextPut.stringId == appWidthId && appWidthSlot < 0) appWidthSlot = load.slot
                }
            }
        }
        require(compilerModSlot >= 0 && safeAreaModSlot >= 0 && appHeightSlot >= 0 && appWidthSlot >= 0) {
            "Could not resolve env slots in useDimensions fn#${useDimFn.index} " +
                "(c=$compilerModSlot, safeArea=$safeAreaModSlot, appHeight=$appHeightSlot, appWidth=$appWidthSlot)."
        }

        return DimensionsContext(
            moduleInitFn = modFn,
            useDimensionsFn = useDimFn,
            moduleEnvReg = moduleEnvReg,
            rnModReg = rnModReg,
            getDimensionsPc = getDimensionsPc,
            rnModSlot = rnModSlot,
            compilerModSlot = compilerModSlot,
            safeAreaModSlot = safeAreaModSlot,
            appHeightSlot = appHeightSlot,
            appWidthSlot = appWidthSlot,
        )
    }

    private fun patchDimensionsModuleInit(
        doc: HbcDocument,
        ctx: DimensionsContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.moduleInitFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 8)
        insAsm.storeToEnv(ctx.moduleEnvReg, ctx.rnModSlot, ctx.rnModReg)
        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = ctx.getDimensionsPc,
            insertedBlock = insAsm.finish(),
            label = "$label:useDimensionsModuleInit",
            redirectTargetsAtInsertOff = true,
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "$label:useDimensionsModuleInit",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
            newEnvSize = ctx.rnModSlot + 1,
        )
    }

    private fun patchUseDimensionsHook(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: DimensionsContext,
        mutation: HermesMutation.CoverScreenLayout,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.useDimensionsFn.index)

        // String IDs
        val cId = stringIds.getValue("c")
        val useSafeAreaId = stringIds.getValue("useSafeAreaInsets")
        val useWindowDimId = stringIds.getValue("useWindowDimensions")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val emptyStrId = stringIds.getValue("")
        val colonStrId = stringIds.getValue(":")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val modeValueKeyId = stringIds.getValue(mutation.modeValueKey)
        val layoutValueKeyId = stringIds.getValue(mutation.layoutValueKey)
        val navBarValueKeyId = stringIds.getValue(mutation.navBarValueKey)
        val autoId = stringIds.getValue("auto")
        val alwaysId = stringIds.getValue("always")
        val offId = stringIds.getValue("off")
        val splitId = stringIds.getValue("split")
        val verticalId = stringIds.getValue("vertical")
        val hiddenId = stringIds.getValue("hidden")
        val compactId = stringIds.getValue("compact")
        val mathId = stringIds.getValue("Math")
        val roundId = stringIds.getValue("round")
        val floorId = stringIds.getValue("floor")
        val layoutStateId = stringIds.getValue("layoutState")
        val headerId = stringIds.getValue("header")
        val activeId = stringIds.getValue("active")
        val barStyleId = stringIds.getValue("barStyle")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val headerHeightId = stringIds.getValue("headerHeight")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val borderWidthId = stringIds.getValue("borderWidth")
        val scaleId = stringIds.getValue("scale")
        val sizeId = stringIds.getValue("size")
        val appWidthId = stringIds.getValue("appWidth")
        val appHeightId = stringIds.getValue("appHeight")
        val flexId = stringIds.getValue("flex")
        val marginBottomId = stringIds.getValue("marginBottom")
        val aspectRatioId = stringIds.getValue("aspectRatio")
        val isVerticallyShortId = stringIds.getValue("isVerticallyShort")
        val insetsId = stringIds.getValue("insets")

        // Register map (r0..r22 = 23 locals + Call2 8 outgoing slots = 31 <= 127)
        val rEnv = 0
        val rUndef = 1
        val rCache = 2
        val rTop = 3
        val rBottom = 4
        val rAppW = 5
        val rAppH = 6
        val rAspect = 7
        val rMode = 8
        val rLayout = 9
        val rNavMode = 10
        val rDimKey = 11
        val rStateKey = 12
        val rMath = 13
        val rUsableH = 14
        val rHeaderH = 15
        val rCamW = 16
        val rNavRes = 17
        val rShutterPx = 18
        val rT0 = 19
        val rT1 = 20
        val rT2 = 21
        val rT3 = 22
        val newFrameSize = maxOf(orig.frameSize, 23 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "useDimensions fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 960)

        val lblHaveAppW = asm.createLabel("dimHaveAppW")
        val lblHaveAppH = asm.createLabel("dimHaveAppH")
        val lblCfgLoaded = asm.createLabel("dimCfgLoaded")
        val lblCfgDisabled = asm.createLabel("dimCfgDisabled")
        val lblIsCover = asm.createLabel("dimIsCover")
        val lblCheckCache = asm.createLabel("dimCheckCache")
        val lblCacheMiss = asm.createLabel("dimCacheMiss")
        val lblStockCompute = asm.createLabel("dimStockCompute")
        val lblNavNotHidden = asm.createLabel("dimNavNotHidden")
        val lblNavNotCompact = asm.createLabel("dimNavNotCompact")
        val lblNavDone = asm.createLabel("dimNavDone")
        val lblSplitNavDone = asm.createLabel("dimSplitNavDone")
        val lblVertNavDone = asm.createLabel("dimVertNavDone")
        val lblVerticalPreset = asm.createLabel("dimVerticalPreset")
        val lblBuildCoverState = asm.createLabel("dimBuildCoverState")
        val lblSplitFlagFalse = asm.createLabel("dimSplitFlagFalse")
        val lblSplitFlagDone = asm.createLabel("dimSplitFlagDone")
        val lblStockNotShort = asm.createLabel("dimStockNotShort")
        val lblBuildResult = asm.createLabel("dimBuildResult")

        // 1. Unconditional React hooks (invariant order across every render and fold/unfold!)
        asm.getEnvironment(rEnv, 0)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rUndef)

        // Hook #1: rCache = c(3)
        asm.loadFromEnv(rT0, rEnv, ctx.compilerModSlot)
        asm.getProp(rT1, rT0, rT2, cId)
        asm.loadConstInt(rT2, 3)
        asm.call2(rCache, rT1, rUndef, rT2)

        // Hook #2: insets = useSafeAreaInsets()
        asm.loadFromEnv(rT0, rEnv, ctx.safeAreaModSlot)
        asm.getProp(rT1, rT0, rT2, useSafeAreaId)
        asm.call1(rT0, rT1, rUndef)
        asm.getProp(rTop, rT0, rT2, topId)
        asm.getProp(rBottom, rT0, rT2, bottomId)

        // Hook #3: win = rn.useWindowDimensions() (live fold/unfold reactivity!)
        asm.loadFromEnv(rT0, rEnv, ctx.rnModSlot)
        asm.getProp(rT1, rT0, rT2, useWindowDimId)
        asm.call1(rT0, rT1, rT0)
        asm.getProp(rAppW, rT0, rT2, widthId)
        asm.getProp(rAppH, rT0, rT2, heightId)

        // Defensive fallback if width/height is <= 0
        asm.loadConstInt(rT0, 0)
        asm.jGreater(rAppW, rT0, lblHaveAppW)
        asm.loadFromEnv(rAppW, rEnv, ctx.appWidthSlot)
        asm.bind(lblHaveAppW)
        asm.jGreater(rAppH, rT0, lblHaveAppH)
        asm.loadFromEnv(rAppH, rEnv, ctx.appHeightSlot)
        asm.bind(lblHaveAppH)

        // aspectRatio = appHeight / appWidth
        asm.div(rAspect, rAppH, rAppW)

        // 2. Read RNFBConfigModule synchronously (screenLayout, displayMode, containerLayout, barStyle)
        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rT0,
            r1 = rT1,
            r2 = rT2,
            onLoaded = lblCfgLoaded,
            onMissing = lblCfgDisabled,
        )

        asm.bind(lblCfgLoaded)
        // rT1 = constants object
        asm.loadConstString(rT2, configKeyId)
        asm.getByVal(rT0, rT1, rT2)
        asm.jmpFalse(rT0, lblCfgDisabled)

        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = rT1, rDst = rMode, rTmp = rT2, valueKeyId = modeValueKeyId) { dst ->
            asm.loadConstString(dst, autoId)
        }
        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = rT1, rDst = rLayout, rTmp = rT2, valueKeyId = layoutValueKeyId) { dst ->
            asm.loadConstString(dst, splitId)
        }
        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = rT1, rDst = rNavMode, rTmp = rT2, valueKeyId = navBarValueKeyId) { dst ->
            asm.loadConstString(dst, hiddenId)
        }

        // isCover = mode === 'always' || (mode === 'auto' && (aspectRatio < 1.35 || appHeight < 560))
        asm.loadConstString(rT0, alwaysId)
        asm.jStrictEqual(rMode, rT0, lblIsCover)
        asm.loadConstString(rT0, autoId)
        asm.jStrictNotEqual(rMode, rT0, lblCfgDisabled)
        asm.loadConstDouble(rT0, 1.35)
        asm.jLess(rAspect, rT0, lblIsCover)
        asm.loadConstInt(rT0, 560)
        asm.jLess(rAppH, rT0, lblIsCover)
        // fall through to lblCfgDisabled

        asm.bind(lblCfgDisabled)
        asm.loadConstString(rStateKey, offId)
        asm.jmp(lblCheckCache)

        asm.bind(lblIsCover)
        asm.add(rStateKey, rLayout, rNavMode)

        // 3. Build dimKey = "" + appWidth + ":" + appHeight + ":" + top + ":" + bottom & check c(3)
        asm.bind(lblCheckCache)
        asm.loadConstString(rT0, emptyStrId)
        asm.loadConstString(rT1, colonStrId)
        asm.add(rDimKey, rT0, rAppW)
        asm.add(rDimKey, rDimKey, rT1)
        asm.add(rDimKey, rDimKey, rAppH)
        asm.add(rDimKey, rDimKey, rT1)
        asm.add(rDimKey, rDimKey, rTop)
        asm.add(rDimKey, rDimKey, rT1)
        asm.add(rDimKey, rDimKey, rBottom)

        asm.loadConstInt(rT0, 0)
        asm.getByVal(rT1, rCache, rT0)
        asm.jStrictNotEqual(rT1, rDimKey, lblCacheMiss)
        asm.loadConstInt(rT0, 1)
        asm.getByVal(rT1, rCache, rT0)
        asm.jStrictNotEqual(rT1, rStateKey, lblCacheMiss)
        asm.loadConstInt(rT0, 2)
        asm.getByVal(rT0, rCache, rT0)
        asm.ret(rT0)

        // 4. Cache miss: branch between cover layout and 100% stock tall layout
        asm.bind(lblCacheMiss)
        asm.loadConstString(rT0, offId)
        asm.jStrictEqual(rStateKey, rT0, lblStockCompute)

        // --- Cover Screen Math ---
        asm.getGlobalObject(rT0)
        asm.getProp(rMath, rT0, rT1, mathId)

        // Reclaim excessive Android 15 edge-to-edge bottom gesture inset on cover screens while keeping 14dp
        // clearance for the system gesture bar:
        // effBottom (rT1) = Math.min(bottom, 14); usableH = Math.max(240, appHeight - top - effBottom)
        asm.loadConstInt(rT0, 14)
        emitMin(asm, rT1, rBottom, rT0)
        asm.sub(rUsableH, rAppH, rTop)
        asm.sub(rUsableH, rUsableH, rT1)
        emitMaxConst(asm, rUsableH, 240, rT0)

        // headerHeight = 0 (FloatingHeader & HomeHeader are hidden on cover screens to maximize viewfinder size)
        asm.loadConstInt(rHeaderH, 0)

        // navReserved = hidden ? 6 : (compact ? 50 : 78)
        asm.loadConstString(rT0, hiddenId)
        asm.jStrictNotEqual(rNavMode, rT0, lblNavNotHidden)
        asm.loadConstInt(rNavRes, 6)
        asm.jmp(lblNavDone)
        asm.bind(lblNavNotHidden)
        asm.loadConstString(rT0, compactId)
        asm.jStrictNotEqual(rNavMode, rT0, lblNavNotCompact)
        asm.loadConstInt(rNavRes, 50)
        asm.jmp(lblNavDone)
        asm.bind(lblNavNotCompact)
        asm.loadConstInt(rNavRes, 78)
        asm.bind(lblNavDone)

        // Branch on layout === 'vertical'
        asm.loadConstString(rT0, verticalId)
        asm.jStrictEqual(rLayout, rT0, lblVerticalPreset)

        // --- Split Studio Preset (no top bar -> big viewfinder + bold 56-82dp thumb shutter rail) ---
        // railW (rT2) = clamp(Math.round(appWidth * 0.235), 84, 102)
        asm.loadConstDouble(rT0, 0.235)
        asm.mul(rT0, rAppW, rT0)
        emitMathCall1(asm, rT2, rMath, roundId, rT0, rT1)
        emitClamp(asm, rT2, 84, 102, rT0)

        // candA (rT0) = appWidth - railW - 4 (marginLeft = 4 leaves railW dp for the right thumb rail)
        asm.sub(rT0, rAppW, rT2)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)

        // navOff (rT3) = (navMode === 'hidden') ? 4 : (navMode === 'compact' ? navReserved + 8 : navReserved + 12)
        // Extra headroom in 'compact' (+8dp) and 'stock' (+12dp) clears the FloatingNavBar pill beneath the 0.82x HomeFriendsList.
        val lblSplitNavStock = asm.createLabel("dimSplitNavStock")
        asm.loadConstInt(rT3, 4)
        asm.loadConstString(rT1, hiddenId)
        asm.jStrictEqual(rNavMode, rT1, lblSplitNavDone)
        asm.loadConstString(rT1, compactId)
        asm.jStrictNotEqual(rNavMode, rT1, lblSplitNavStock)
        asm.loadConstInt(rT1, 8)
        asm.add(rT3, rNavRes, rT1)
        asm.jmp(lblSplitNavDone)
        asm.bind(lblSplitNavStock)
        asm.loadConstInt(rT1, 12)
        asm.add(rT3, rNavRes, rT1)
        asm.bind(lblSplitNavDone)

        // candB (rT1) = usableH - headerHeight - 54 - navOff (leaves room for black-gap dots + 0.82x friends strip)
        asm.sub(rT1, rUsableH, rHeaderH)
        asm.loadConstInt(rT2, 54)
        asm.sub(rT1, rT1, rT2)
        asm.sub(rT1, rT1, rT3)

        // cameraWidth = clamp(Math.floor(Math.min(candA, candB)), 160, 360)
        emitMin(asm, rT0, rT0, rT1)
        emitMathCall1(asm, rCamW, rMath, floorId, rT0, rT1)
        emitClamp(asm, rCamW, 160, 360, rT0)

        // shutterPx = clamp(Math.round(Math.min((appWidth - cameraWidth - 4) * 0.85, cameraWidth * 0.28)), 56, 82)
        // Bounds shutter against both horizontal rail width and vertical rail height (72dp Flip 5/6 hidden,
        // 82dp Flip 7 hidden, 63dp Flip 5/6 compact, 56dp Flip 5/6 stock with zero vertical overflow).
        asm.sub(rT0, rAppW, rCamW)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)
        asm.loadConstDouble(rT1, 0.85)
        asm.mul(rT0, rT0, rT1)
        asm.loadConstDouble(rT2, 0.28)
        asm.mul(rT2, rCamW, rT2)
        emitMin(asm, rT0, rT0, rT2)
        emitMathCall1(asm, rShutterPx, rMath, roundId, rT0, rT1)
        emitClamp(asm, rShutterPx, 56, 82, rT0)
        asm.jmp(lblBuildCoverState)

        // --- Compact Vertical Preset (larger centered viewfinder + bolder horizontal shutter) ---
        asm.bind(lblVerticalPreset)
        // shutterPx = clamp(Math.round(usableH * 0.175), 58, 68)
        asm.loadConstDouble(rT0, 0.175)
        asm.mul(rT0, rUsableH, rT0)
        emitMathCall1(asm, rShutterPx, rMath, roundId, rT0, rT1)
        emitClamp(asm, rShutterPx, 58, 68, rT0)

        // shutterRowH (rT2) = shutterPx + 6
        asm.loadConstInt(rT0, 6)
        asm.add(rT2, rShutterPx, rT0)

        // navOff (rT3) = (navMode === 'hidden') ? 8 : (navReserved + 6)
        asm.loadConstInt(rT3, 8)
        asm.loadConstString(rT1, hiddenId)
        asm.jStrictEqual(rNavMode, rT1, lblVertNavDone)
        asm.loadConstInt(rT1, 6)
        asm.add(rT3, rNavRes, rT1)
        asm.bind(lblVertNavDone)

        // candA (rT0) = appWidth - 24
        asm.loadConstInt(rT1, 24)
        asm.sub(rT0, rAppW, rT1)

        // candB (rT1) = usableH - headerHeight - shutterRowH - 50 - navOff
        asm.sub(rT1, rUsableH, rHeaderH)
        asm.sub(rT1, rT1, rT2)
        asm.loadConstInt(rT2, 50)
        asm.sub(rT1, rT1, rT2)
        asm.sub(rT1, rT1, rT3)

        // cameraWidth = clamp(Math.floor(Math.min(candA, candB)), 150, 320)
        emitMin(asm, rT0, rT0, rT1)
        emitMathCall1(asm, rCamW, rMath, floorId, rT0, rT1)
        emitClamp(asm, rCamW, 150, 320, rT0)

        // --- Publish globalThis.layoutState ---
        asm.bind(lblBuildCoverState)
        asm.newObject(rT2)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rT0)
        asm.putNewOwnById(rT2, rT0, activeId)

        // split = (layout !== 'vertical')
        asm.loadConstString(rT1, verticalId)
        asm.jStrictEqual(rLayout, rT1, lblSplitFlagFalse)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rT0)
        asm.jmp(lblSplitFlagDone)
        asm.bind(lblSplitFlagFalse)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rT0)
        asm.bind(lblSplitFlagDone)
        asm.putNewOwnById(rT2, rT0, splitId)

        asm.putNewOwnById(rT2, rNavMode, barStyleId)
        asm.putNewOwnById(rT2, rCamW, cameraWidthId)

        // width (railWidth) = Math.floor(appWidth - cameraWidth - 4) (matches marginLeft: 4)
        asm.sub(rT0, rAppW, rCamW)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)
        emitMathCall1(asm, rT0, rMath, floorId, rT0, rT1)
        asm.putNewOwnById(rT2, rT0, widthId)

        asm.putNewOwnById(rT2, rHeaderH, headerHeightId)
        asm.putNewOwnById(rT2, rNavRes, heightId)

        // borderRadius = Math.round(cameraWidth / 6.9)
        asm.loadConstDouble(rT1, 6.9)
        asm.div(rT0, rCamW, rT1)
        emitMathCall1(asm, rT0, rMath, roundId, rT0, rT1)
        asm.putNewOwnById(rT2, rT0, borderRadiusId)

        // stockSafeH (rT3) = Math.max(200, appHeight - top - bottom)
        // Matches stock CaptureButton's exact height multiplier so rendered diameter equals shutterPx!
        asm.sub(rT3, rAppH, rTop)
        asm.sub(rT3, rT3, rBottom)
        emitMaxConst(asm, rT3, 200, rT0)

        // scale (shutterRatio) = shutterPx / stockSafeH
        asm.div(rT0, rShutterPx, rT3)
        asm.putNewOwnById(rT2, rT0, scaleId)

        // borderWidth (CAPTURE_BUTTON_BORDER_RATIO override) = Math.max(0.0055, 3.8 / stockSafeH)
        // Crisp ~3.8dp gold shutter ring stroke matched to the larger 72-82dp cover capture button.
        val lblBorderRatioDone = asm.createLabel("dimBorderRatioDone")
        asm.loadConstDouble(rT0, 3.8)
        asm.div(rT0, rT0, rT3)
        asm.loadConstDouble(rT1, 0.0055)
        asm.jGreaterEqual(rT0, rT1, lblBorderRatioDone)
        asm.mov(rT0, rT1)
        asm.bind(lblBorderRatioDone)
        asm.putNewOwnById(rT2, rT0, borderWidthId)

        asm.putNewOwnById(rT2, rShutterPx, sizeId)
        asm.putNewOwnById(rT2, rAppW, appWidthId)
        asm.putNewOwnById(rT2, rAppH, appHeightId)

        // flex = usableH (appHeight - top - effBottom), marginBottom = effBottom (Math.min(bottom, 14))
        asm.putNewOwnById(rT2, rUsableH, flexId)
        asm.loadConstInt(rT0, 14)
        emitMin(asm, rT0, rBottom, rT0)
        asm.putNewOwnById(rT2, rT0, marginBottomId)

        // bottom (bottomStripH for Split Studio Row 3) =
        //   Math.max(46, Math.floor(usableH - headerHeight - cameraWidth - 4 - (navMode === 'hidden' ? 0 : navReserved)))
        val lblBottomKeepNav = asm.createLabel("dimBottomKeepNav")
        asm.sub(rT0, rUsableH, rHeaderH)
        asm.sub(rT0, rT0, rCamW)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)
        asm.loadConstString(rT1, hiddenId)
        asm.jStrictEqual(rNavMode, rT1, lblBottomKeepNav)
        asm.sub(rT0, rT0, rNavRes)
        asm.bind(lblBottomKeepNav)
        emitMathCall1(asm, rT0, rMath, floorId, rT0, rT1)
        emitMaxConst(asm, rT0, 46, rT1)
        asm.putNewOwnById(rT2, rT0, bottomId)

        // top (historyImgSize for HistoryCell) =
        //   clamp(Math.floor(Math.min(appWidth - 84, stockSafeH - headerHeight - navReserved - 44)), 150, 340)
        // Reserves an 84dp right column (6dp left pad + 8dp gutter + 64dp vertical reaction rail + 6dp right edge)
        // and uses true stockSafeH (appHeight - top - bottom) so the photo + 30dp metadata strip never overlap
        // the right vertical reaction rail or Android 15 bottom gesture insets.
        asm.sub(rT0, rT3, rHeaderH)
        asm.sub(rT0, rT0, rNavRes)
        asm.loadConstInt(rT1, 44)
        asm.sub(rT0, rT0, rT1)
        asm.loadConstInt(rT1, 84)
        asm.sub(rT1, rAppW, rT1)
        emitMin(asm, rT0, rT0, rT1)
        emitMathCall1(asm, rT0, rMath, floorId, rT0, rT1)
        emitClamp(asm, rT0, 150, 340, rT1)
        asm.putNewOwnById(rT2, rT0, topId)

        val lblNoPrevCoverHdr = asm.createLabel("dimNoPrevCoverHdr")
        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, layoutStateId)
        asm.getByVal(rT3, rT0, rT1)
        asm.jmpFalse(rT3, lblNoPrevCoverHdr)
        asm.getProp(rT3, rT3, rT1, headerId)
        asm.jmpFalse(rT3, lblNoPrevCoverHdr)
        asm.putNewOwnById(rT2, rT3, headerId)
        asm.bind(lblNoPrevCoverHdr)
        asm.loadConstString(rT1, layoutStateId)
        asm.putByVal(rT0, rT1, rT2)

        // Publish dimKey (always truthy non-empty string) as isVerticallyShort on cover screens so
        // Home's mainButtonsMemo (memoized on [isVerticallyShort]) always re-runs with fresh
        // railW & cameraWidth whenever cover dimensions/DPI update (fixes stale rail height on refold/Z Flip 7).
        asm.mov(rT3, rDimKey)
        asm.jmp(lblBuildResult)

        // --- 100% Stock Unfolded / Disabled Math ---
        asm.bind(lblStockCompute)
        val lblNoPrevStockHdr = asm.createLabel("dimNoPrevStockHdr")
        asm.newObject(rT2)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rT0)
        asm.putNewOwnById(rT2, rT0, activeId)
        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, layoutStateId)
        asm.getByVal(rT3, rT0, rT1)
        asm.jmpFalse(rT3, lblNoPrevStockHdr)
        asm.getProp(rT3, rT3, rT1, headerId)
        asm.jmpFalse(rT3, lblNoPrevStockHdr)
        asm.putNewOwnById(rT2, rT3, headerId)
        asm.bind(lblNoPrevStockHdr)
        asm.loadConstString(rT1, layoutStateId)
        asm.putByVal(rT0, rT1, rT2)

        asm.loadConstDouble(rT0, 1.8)
        asm.less(rT3, rAspect, rT0) // isVerticallyShort = aspectRatio < 1.8
        asm.mov(rCamW, rAppW)
        asm.loadConstInt(rHeaderH, 72)
        asm.jmpFalse(rT3, lblStockNotShort)
        asm.loadConstInt(rT0, 40)
        asm.sub(rCamW, rAppW, rT0)
        asm.loadConstInt(rHeaderH, 45)
        asm.bind(lblStockNotShort)

        // --- Build & Cache Result Object ---
        asm.bind(lblBuildResult)
        asm.newObject(rT0)
        asm.putNewOwnById(rT0, rAppH, appHeightId)
        asm.putNewOwnById(rT0, rAppW, appWidthId)
        asm.putNewOwnById(rT0, rAspect, aspectRatioId)
        asm.putNewOwnById(rT0, rT3, isVerticallyShortId)
        asm.putNewOwnById(rT0, rCamW, cameraWidthId)
        asm.putNewOwnById(rT0, rHeaderH, headerHeightId)
        asm.newObject(rT1)
        asm.putNewOwnById(rT1, rBottom, bottomId)
        asm.putNewOwnById(rT1, rTop, topId)
        asm.putNewOwnById(rT0, rT1, insetsId)

        asm.loadConstInt(rT1, 0)
        asm.putByVal(rCache, rT1, rDimKey)
        asm.loadConstInt(rT1, 1)
        asm.putByVal(rCache, rT1, rStateKey)
        asm.loadConstInt(rT1, 2)
        asm.putByVal(rCache, rT1, rT0)
        asm.ret(rT0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:useDimensions",
            explicitExceptionHandlers = emptyList(),
        )
    }

    // =========================================================================
    // SITE 3: Home MODULE INIT styles + LIVE GETTERS VIA Home EXPORT GETTER
    // =========================================================================

    private data class HomeModuleContext(
        val moduleInitFn: FunctionMeta,
        val exportGetterFn: FunctionMeta,
        val envReg: Int,
        val stylesEnvSlot: Int,
        val retPc: Int,
        val retReg: Int,
        val dotsSentinelSlot: Int,
        val bottomSentinelSlot: Int,
    )

    private fun extractHomeModuleContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeModuleContext {
        val emptyId = stringIds.getValue("")
        val styleSheetId = stringIds.getValue("StyleSheet")
        val dotsId = stringIds.getValue("dotsContainer")
        val mainButtonsId = stringIds.getValue("mainButtons")
        val cameraOverlayId = stringIds.getValue("cameraOverlay")
        val homeId = stringIds.getValue("Home")
        val getId = stringIds.getValue("get")

        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(
                doc,
                fn,
                listOf(styleSheetId, dotsId, mainButtonsId, cameraOverlayId, homeId),
            )
        }
        require(candidates.size == 1) {
            "Expected 1 Home module init function, found ${candidates.size}."
        }
        val modFn = candidates.single()
        require(!modFn.overflowed && (modFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home module init fn#${modFn.index} uses unsupported header/debug flags."
        }
        val code = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(code)) {
            "Home module init fn#${modFn.index} unexpectedly contains stack-top call opcode."
        }
        val pcs = collectInsnPcs(code)

        var envReg = -1
        var exportGetterFn: FunctionMeta? = null
        var sawDotsPut = false
        var stylesEnvSlot = -1
        var retPc = -1
        var retReg = -1

        for (i in pcs.indices) {
            val pc = pcs[i]
            if (code[pc] == OP_CREATE_ENVIRONMENT && envReg < 0) {
                envReg = code[pc + 1].toInt() and 0xff
            }

            // Locate export getter: CreateClosure -> PutNewOwnById(..., 'get') -> LoadConstString(..., 'Home')
            val cl = HbcDecoder.decodeCreateClosure(code, pc, generatorsOnly = false)
            if (cl != null && exportGetterFn == null && i + 2 < pcs.size) {
                val put = HbcDecoder.decodePutNewOwnById(code, pcs[i + 1])
                val strMatch = HbcDecoder.matchLoadConstString(code, pcs[i + 2], homeId)
                if (put != null && put.stringId == getId && put.valReg == cl.dstReg && strMatch != null) {
                    exportGetterFn = doc.readFunctionMeta(cl.funcIdx)
                }
            }

            val put = HbcDecoder.decodePutNewOwnById(code, pc)
            if (put != null && put.stringId == dotsId) {
                sawDotsPut = true
            }
            if (sawDotsPut && stylesEnvSlot < 0) {
                val st = decodeStoreEnv(code, pc)
                if (st != null && st.envReg == envReg) {
                    stylesEnvSlot = st.slot
                }
            }
            if (code[pc] == OP_RET) {
                retPc = pc
                retReg = code[pc + 1].toInt() and 0xff
            }
        }

        require(envReg >= 0 && stylesEnvSlot >= 0 && retPc > 0 && retReg >= 0) {
            "Could not resolve Home module init registers in fn#${modFn.index} " +
                "(env=$envReg, stylesSlot=$stylesEnvSlot, retPc=$retPc, retReg=$retReg)."
        }
        require(exportGetterFn != null) {
            "Could not resolve Home export getter closure in fn#${modFn.index}."
        }
        require(!exportGetterFn.overflowed && (exportGetterFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home export getter fn#${exportGetterFn.index} uses unsupported header/debug flags."
        }
        require(modFn.envSize + 2 <= 0xff) {
            "Home module init fn#${modFn.index} envSize=${modFn.envSize} lacks 2 spare slots."
        }

        return HomeModuleContext(
            moduleInitFn = modFn,
            exportGetterFn = exportGetterFn,
            envReg = envReg,
            stylesEnvSlot = stylesEnvSlot,
            retPc = retPc,
            retReg = retReg,
            dotsSentinelSlot = modFn.envSize,
            bottomSentinelSlot = modFn.envSize + 1,
        )
    }

    private fun patchHomeModuleInit(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeModuleContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.moduleInitFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val dotsId = stringIds.getValue("dotsContainer")
        val bottomId = stringIds.getValue("bottom")
        val styleId = stringIds.getValue("style")
        val objectId = stringIds.getValue("Object")
        val definePropertyId = stringIds.getValue("defineProperty")
        val enumerableId = stringIds.getValue("enumerable")
        val configurableId = stringIds.getValue("configurable")
        val getId = stringIds.getValue("get")
        val bindId = stringIds.getValue("bind")

        // Pick 9 dead scratch registers disjoint from {envReg, retReg} and reload styles from env[stylesEnvSlot]
        // right before Ret so later module-init writes cannot clobber the styles register.
        val reserved = setOf(ctx.envReg, ctx.retReg)
        val scratch = (0..31).filter { it !in reserved }.take(9)
        val (s0, s1, s2, s3) = scratch.subList(0, 4)
        val (s4, s5, s6, s7) = scratch.subList(4, 8)
        val sStyles = scratch[8]
        val maxUsed = maxOf(reserved.max(), scratch.max())
        val newFrameSize = maxOf(orig.frameSize, maxUsed + 1 + CALL4_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Home module init fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 228)

        // sStyles = env[stylesEnvSlot], s0 = Object, s1 = Object.defineProperty, s2 = exportGetter, s3 = exportGetter.bind
        insAsm.loadFromEnv(sStyles, ctx.envReg, ctx.stylesEnvSlot)
        insAsm.getGlobalObject(s4)
        insAsm.getProp(s0, s4, s5, objectId)
        insAsm.getProp(s1, s0, s5, definePropertyId)
        insAsm.createClosure(s2, ctx.envReg, ctx.exportGetterFn.index)
        insAsm.getProp(s3, s2, s5, bindId)

        // 1. dotsContainer sentinel & getter
        insAsm.getProp(s4, sStyles, s5, dotsId)
        insAsm.newObject(s5)
        insAsm.putNewOwnById(s5, s4, styleId)
        insAsm.storeToEnv(ctx.envReg, ctx.dotsSentinelSlot, s5)
        insAsm.call2(s6, s3, s2, s5) // boundDots = getter.bind(dotsSentinel)
        insAsm.newObject(s7)
        insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s4)
        insAsm.putNewOwnById(s7, s4, enumerableId)
        insAsm.putNewOwnById(s7, s4, configurableId)
        insAsm.putNewOwnById(s7, s6, getId)
        insAsm.loadConstString(s5, dotsId)
        insAsm.call4(s4, s1, s0, sStyles, s5, s7)

        // 2. bottom sentinel & getter
        insAsm.getProp(s4, sStyles, s5, bottomId)
        insAsm.newObject(s5)
        insAsm.putNewOwnById(s5, s4, styleId)
        insAsm.storeToEnv(ctx.envReg, ctx.bottomSentinelSlot, s5)
        insAsm.call2(s6, s3, s2, s5) // boundBottom = getter.bind(bottomSentinel)
        insAsm.newObject(s7)
        insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s4)
        insAsm.putNewOwnById(s7, s4, enumerableId)
        insAsm.putNewOwnById(s7, s4, configurableId)
        insAsm.putNewOwnById(s7, s6, getId)
        insAsm.loadConstString(s5, bottomId)
        insAsm.call4(s4, s1, s0, sStyles, s5, s7)

        val insertedBlock = insAsm.finish()
        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = ctx.retPc,
            insertedBlock = insertedBlock,
            label = "$label:HomeModuleInit",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "$label:HomeModuleInit",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
            newEnvSize = ctx.bottomSentinelSlot + 1,
        )
    }

    private fun patchHomeStylesGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeModuleContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.exportGetterFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "Home export getter fn#${orig.index} unexpectedly contains stack-top call opcode."
        }

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val splitId = stringIds.getValue("split")
        val styleId = stringIds.getValue("style")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val headerHeightId = stringIds.getValue("headerHeight")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val relativeId = stringIds.getValue("relative")
        val leftId = stringIds.getValue("left")
        val widthId = stringIds.getValue("width")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val heightId = stringIds.getValue("height")
        val marginTopId = stringIds.getValue("marginTop")
        val alignItemsId = stringIds.getValue("alignItems")
        val alignSelfId = stringIds.getValue("alignSelf")
        val justifyContentId = stringIds.getValue("justifyContent")
        val centerId = stringIds.getValue("center")
        val flexStartId = stringIds.getValue("flex-start")
        val stretchId = stringIds.getValue("stretch")
        val flexId = stringIds.getValue("flex")
        val flexGrowId = stringIds.getValue("flexGrow")
        val flexShrinkId = stringIds.getValue("flexShrink")
        val flexBasisId = stringIds.getValue("flexBasis")
        val autoId = stringIds.getValue("auto")
        val fullPctId = stringIds.getValue("100%")
        val paddingTopId = stringIds.getValue("paddingTop")
        val paddingBottomId = stringIds.getValue("paddingBottom")
        val transformId = stringIds.getValue("transform")
        val scaleId = stringIds.getValue("scale")
        val appWidthId = stringIds.getValue("appWidth")
        val appHeightId = stringIds.getValue("appHeight")

        val newFrameSize = maxOf(orig.frameSize, 9)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 640)

        val lblCheckBottom = asm.createLabel("stylesCheckBottom")
        val lblDotsReset = asm.createLabel("stylesDotsReset")
        val lblBottomReset = asm.createLabel("stylesBottomReset")
        val lblDotsVertical = asm.createLabel("stylesDotsVert")
        val lblBottomVertical = asm.createLabel("stylesBottomVert")
        val lblSplitBottomNoScale = asm.createLabel("stylesSplitBotNoScale")
        val lblVertBottomNoScale = asm.createLabel("stylesVertBotNoScale")
        val lblOrig = asm.createLabel("stylesOrig")

        // r0 = this, r1 = env[0]
        asm.loadParam(0, 0)
        asm.getEnvironment(1, 0)

        // Check dotsContainer sentinel
        asm.loadFromEnv(2, 1, ctx.dotsSentinelSlot)
        asm.jStrictNotEqual(0, 2, lblCheckBottom)

        // r3 = globalThis.layoutState
        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 3, rTmp1 = 4, rTmp2 = 5, lblSkip = lblDotsReset)

        asm.getProp(4, 3, 5, splitId)
        asm.jmpFalse(4, lblDotsVertical)

        // Split dotsContainer:
        // Placed cleanly in the pure #000000 black gap directly beneath the viewfinder (top = cameraWidth + 3)
        // for guaranteed high contrast on bright photos and zero collision with "Add a message" or friends strip:
        // { position: 'absolute', left: 4, width: s.cameraWidth, top: s.headerHeight + s.cameraWidth + 3,
        //   height: 8, marginTop: 0, alignItems: 'center', justifyContent: 'center' }
        asm.newObject(4)
        asm.loadConstString(5, absoluteId)
        asm.putNewOwnById(4, 5, positionId)
        asm.loadConstInt(5, 4)
        asm.putNewOwnById(4, 5, leftId)
        asm.getProp(5, 3, 6, cameraWidthId)
        asm.putNewOwnById(4, 5, widthId)
        asm.getProp(6, 3, 7, headerHeightId)
        asm.add(6, 6, 5)
        asm.loadConstInt(7, 3)
        asm.add(6, 6, 7)
        asm.putNewOwnById(4, 6, topId)
        asm.loadConstInt(5, 8)
        asm.putNewOwnById(4, 5, heightId)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, marginTopId)
        asm.loadConstString(5, centerId)
        asm.putNewOwnById(4, 5, alignItemsId)
        asm.putNewOwnById(4, 5, justifyContentId)
        asm.ret(4)

        // Vertical dotsContainer (explicitly clears Split's absolute positioning):
        // { position: 'relative', left: 0, top: 0, width: 'auto',
        //   height: 6, marginTop: 0, alignItems: 'center', justifyContent: 'center' }
        asm.bind(lblDotsVertical)
        asm.newObject(4)
        asm.loadConstString(5, relativeId)
        asm.putNewOwnById(4, 5, positionId)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, leftId)
        asm.putNewOwnById(4, 5, topId)
        asm.loadConstString(5, autoId)
        asm.putNewOwnById(4, 5, widthId)
        asm.loadConstInt(5, 6)
        asm.putNewOwnById(4, 5, heightId)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, marginTopId)
        asm.loadConstString(5, centerId)
        asm.putNewOwnById(4, 5, alignItemsId)
        asm.putNewOwnById(4, 5, justifyContentId)
        asm.ret(4)

        // Inactive dotsContainer reset so Reanimated Animated.View never retains Cover Split's position: 'absolute':
        // [this.style, { position: 'relative', left: 0, top: 0, width: 'auto' }]
        asm.bind(lblDotsReset)
        asm.getProp(4, 0, 5, styleId)
        asm.newObject(5)
        asm.loadConstString(6, relativeId)
        asm.putNewOwnById(5, 6, positionId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(5, 6, leftId)
        asm.putNewOwnById(5, 6, topId)
        asm.loadConstString(6, autoId)
        asm.putNewOwnById(5, 6, widthId)
        asm.newArray(6, 2)
        asm.putOwnByIndex(6, 4, 0)
        asm.putOwnByIndex(6, 5, 1)
        asm.ret(6)

        // Check bottom sentinel
        asm.bind(lblCheckBottom)
        asm.loadFromEnv(2, 1, ctx.bottomSentinelSlot)
        asm.jStrictNotEqual(0, 2, lblOrig)

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 3, rTmp1 = 4, rTmp2 = 5, lblSkip = lblBottomReset)

        // Cover bottom:
        // Home appends { paddingBottom: NAV_BAR_RESERVED_HEIGHT } (= s.height) AFTER styles.bottom, so
        // compensate outer height by +s.height so the FlatList inner content height stays a full 76dp
        // across hidden (6dp), compact (50dp), and stock (78dp) nav modes without clipping avatars/labels!
        // On compact strips (<72dp), scale(0.82) keeps friend chips ~44dp while width = appWidth * 1.22
        // (alignSelf: 'center') keeps the scaled strip full edge-to-edge width without right-edge sliver clip.
        // Center-origin scale(0.82) shifts top down by outerH * 0.09, so marginTop = 2 - outerH * 0.09
        // positions the avatars cleanly beneath the black-gap dotsContainer with 0dp overflow.
        asm.getProp(4, 3, 5, splitId)
        asm.jmpFalse(4, lblBottomVertical)

        asm.newObject(4)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, flexId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, paddingTopId)
        asm.putNewOwnById(4, 6, paddingBottomId)
        asm.loadConstString(6, centerId)
        asm.putNewOwnById(4, 6, justifyContentId)
        asm.putNewOwnById(4, 6, alignItemsId)
        asm.putNewOwnById(4, 6, alignSelfId)
        asm.getProp(8, 3, 6, heightId) // r8 = s.height (NAV_BAR_RESERVED_HEIGHT)
        asm.getProp(5, 3, 6, bottomId) // r5 = s.bottom
        asm.loadConstInt(6, 72)
        asm.jGreaterEqual(5, 6, lblSplitBottomNoScale)
        asm.getProp(6, 3, 7, appWidthId)
        asm.loadConstDouble(7, 1.22)
        asm.mul(6, 6, 7) // width = appWidth * 1.22 -> 100% edge-to-edge after scale(0.82)
        asm.putNewOwnById(4, 6, widthId)
        asm.loadConstInt(6, 76)
        asm.add(6, 6, 8) // outerH = 76 + navReserved
        asm.putNewOwnById(4, 6, heightId)
        asm.loadConstDouble(7, 0.09)
        asm.mul(7, 6, 7)
        asm.loadConstInt(6, 9)
        asm.sub(6, 6, 7) // marginTop = 9 - outerH * 0.09 (clears black-gap dotsContainer above & gesture bar below)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.newObject(6)
        asm.loadConstDouble(7, 0.82)
        asm.putNewOwnById(6, 7, scaleId)
        asm.newArray(7, 1)
        asm.putOwnByIndex(7, 6, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        asm.bind(lblSplitBottomNoScale)
        asm.loadConstString(6, fullPctId)
        asm.putNewOwnById(4, 6, widthId)
        asm.add(5, 5, 8) // outerH = s.bottom + navReserved
        asm.putNewOwnById(4, 5, heightId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.newArray(7, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        asm.bind(lblBottomVertical)
        asm.newObject(4)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, paddingTopId)
        asm.putNewOwnById(4, 5, paddingBottomId)
        asm.loadConstString(5, centerId)
        asm.putNewOwnById(4, 5, justifyContentId)
        asm.putNewOwnById(4, 5, alignItemsId)
        asm.putNewOwnById(4, 5, alignSelfId)
        asm.getProp(8, 3, 6, heightId) // r8 = s.height (NAV_BAR_RESERVED_HEIGHT)
        asm.getProp(5, 3, 6, appHeightId)
        asm.loadConstInt(6, 424)
        asm.jGreaterEqual(5, 6, lblVertBottomNoScale)
        asm.getProp(6, 3, 7, appWidthId)
        asm.loadConstDouble(7, 1.22)
        asm.mul(6, 6, 7)
        asm.putNewOwnById(4, 6, widthId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, flexId)
        asm.loadConstInt(6, 76)
        asm.add(6, 6, 8) // outerH = 76 + navReserved
        asm.putNewOwnById(4, 6, heightId)
        asm.loadConstDouble(7, 0.09)
        asm.mul(7, 6, 7)
        asm.loadConstInt(6, 0)
        asm.sub(6, 6, 7) // marginTop = -(outerH * 0.09)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.newObject(6)
        asm.loadConstDouble(7, 0.82)
        asm.putNewOwnById(6, 7, scaleId)
        asm.newArray(7, 1)
        asm.putOwnByIndex(7, 6, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        asm.bind(lblVertBottomNoScale)
        asm.loadConstString(6, fullPctId)
        asm.putNewOwnById(4, 6, widthId)
        asm.loadConstInt(6, 1)
        asm.putNewOwnById(4, 6, flexId)
        asm.putNewOwnById(4, 6, flexGrowId)
        asm.putNewOwnById(4, 6, flexShrinkId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, flexBasisId)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.loadConstString(6, autoId)
        asm.putNewOwnById(4, 6, heightId)
        asm.newArray(7, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        // Inactive bottom reset so Fabric/Yoga clears Cover's cached width/height/flexBasis/alignSelf
        // when unfolding back to the tall main screen:
        // [this.style, { flex: 1, flexGrow: 1, flexShrink: 1, flexBasis: 0, width: 'auto', height: 'auto',
        //                alignSelf: 'auto', paddingTop: 0, marginTop: 0, justifyContent: 'flex-start',
        //                alignItems: 'stretch', transform: [] }]
        asm.bind(lblBottomReset)
        asm.getProp(4, 0, 5, styleId)
        asm.newObject(5)
        asm.loadConstInt(6, 1)
        asm.putNewOwnById(5, 6, flexId)
        asm.putNewOwnById(5, 6, flexGrowId)
        asm.putNewOwnById(5, 6, flexShrinkId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(5, 6, flexBasisId)
        asm.putNewOwnById(5, 6, paddingTopId)
        asm.putNewOwnById(5, 6, marginTopId)
        asm.loadConstString(6, autoId)
        asm.putNewOwnById(5, 6, widthId)
        asm.putNewOwnById(5, 6, heightId)
        asm.putNewOwnById(5, 6, alignSelfId)
        asm.loadConstString(6, flexStartId)
        asm.putNewOwnById(5, 6, justifyContentId)
        asm.loadConstString(6, stretchId)
        asm.putNewOwnById(5, 6, alignItemsId)
        asm.newArray(6, 0)
        asm.putNewOwnById(5, 6, transformId)
        asm.newArray(6, 2)
        asm.putOwnByIndex(6, 4, 0)
        asm.putOwnByIndex(6, 5, 1)
        asm.ret(6)

        // Stock export getter (returns Home component)
        asm.bind(lblOrig)
        for (r in 0 until minOf(7, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:HomeStylesGetter",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 4: Home's 4 STYLE useMemo CLOSURES (0 BYTES TOUCHED IN Home)
    // =========================================================================

    private data class HomeStyleMemos(
        val containerFn: FunctionMeta,
        val imageFn: FunctionMeta,
        val mainButtonsFn: FunctionMeta,
        val mainButtonFn: FunctionMeta,
    )

    private fun extractHomeStyleMemos(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeStyleMemos {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("HomeCaptureStage", "mediaToUpload", "setMediaToUpload", "goToCaptureStage"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val closures = collectClosures(homeCode, generatorsOnly = false)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .filter { it.paramCount == 1 && it.codeSize <= 220 }

        val containerId = stringIds.getValue("container")
        val imageId = stringIds.getValue("image")
        val mainButtonsId = stringIds.getValue("mainButtons")
        val mainButtonId = stringIds.getValue("mainButton")
        val heightId = stringIds.getValue("height")
        val widthId = stringIds.getValue("width")
        val marginTopId = stringIds.getValue("marginTop")
        val marginBottomId = stringIds.getValue("marginBottom")
        val aspectRatioId = stringIds.getValue("aspectRatio")
        val paddingVerticalId = stringIds.getValue("paddingVertical")

        fun findUniqueMemo(name: String, predicate: (FunctionMeta) -> Boolean): FunctionMeta {
            val hits = closures.filter { hasModuleEnvRead(doc, it) && predicate(it) }
            require(hits.size == 1) {
                "Expected 1 Home '$name' style useMemo closure, found ${hits.size}."
            }
            return hits.single()
        }

        return HomeStyleMemos(
            containerFn = findUniqueMemo("container") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(containerId, heightId, marginTopId, marginBottomId))
            },
            imageFn = findUniqueMemo("image") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(imageId, widthId, marginTopId, aspectRatioId))
            },
            mainButtonsFn = findUniqueMemo("mainButtons") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(mainButtonsId, paddingVerticalId))
            },
            mainButtonFn = findUniqueMemo("mainButton") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(mainButtonId, widthId)) &&
                    !HbcDecoder.containsAllStringRefs(doc, fn, listOf(marginTopId))
            },
        )
    }

    private fun patchStyleMemoClosure(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        targetFn: FunctionMeta,
        siteLabel: String,
        emitInactiveReset: ((asm: HbcAssembler, rRet: Int, s1: Int, s2: Int, s3: Int) -> Unit)? = null,
        emitCoverOverride: (asm: HbcAssembler, rRet: Int, rState: Int, s1: Int, s2: Int, s3: Int, lblDone: HbcAssembler.Label) -> Unit,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(targetFn.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabel fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "$siteLabel fn#${orig.index} unexpectedly contains stack-top call opcode."
        }
        val (retPc, retReg) = findUniqueRet(origCode, siteLabel)

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val baseReg = maxReferencedReg(origCode, orig.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val newFrameSize = maxOf(orig.frameSize, baseReg + 4)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabel fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 256)
        val lblInactive = insAsm.createLabel("memoInactive")
        val lblDone = insAsm.createLabel("memoDone")

        // s0 = globalThis.layoutState; if (!s0 || !s0.active) goto lblInactive
        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s0, rTmp1 = s1, rTmp2 = s2, lblSkip = lblInactive)

        emitCoverOverride(insAsm, retReg, s0, s1, s2, s3, lblDone)
        if (emitInactiveReset != null) {
            insAsm.jmp(lblDone)
            insAsm.bind(lblInactive)
            emitInactiveReset(insAsm, retReg, s1, s2, s3)
        } else {
            insAsm.bind(lblInactive)
        }
        insAsm.bind(lblDone)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = siteLabel,
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    private fun patchContainerMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val heightId = stringIds.getValue("height")
        val flexId = stringIds.getValue("flex")
        val marginBottomId = stringIds.getValue("marginBottom")

        // Keep container in stock flexDirection:'column' / flexWrap:'nowrap' at all times (both Split
        // Studio and Compact Vertical) so Reanimated Animated.View never suffers Fabric/Yoga
        // row->column computedFlexBasis retention when unfolding back to the main screen!
        return patchStyleMemoClosure(
            doc = doc,
            stringIds = stringIds,
            targetFn = fn,
            siteLabel = "$label:containerMemo",
        ) { asm, rRet, rState, s1, s2, s3, _ ->
            // Reclaim excessive Android 15 bottom gesture inset on cover screens (both Split & Vertical).
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, flexId) // usableH = appHeight - top - min(bottom, 14)
            asm.putNewOwnById(s1, s2, heightId)
            asm.getProp(s2, rState, s3, marginBottomId) // effBottom = min(bottom, 14)
            asm.putNewOwnById(s1, s2, marginBottomId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchImageMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val splitId = stringIds.getValue("split")
        val marginTopId = stringIds.getValue("marginTop")
        val marginLeftId = stringIds.getValue("marginLeft")
        val alignSelfId = stringIds.getValue("alignSelf")
        val flexStartId = stringIds.getValue("flex-start")
        val centerId = stringIds.getValue("center")
        val borderRadiusId = stringIds.getValue("borderRadius")

        return patchStyleMemoClosure(
            doc = doc,
            stringIds = stringIds,
            targetFn = fn,
            siteLabel = "$label:imageMemo",
            emitInactiveReset = { asm, rRet, s1, s2, s3 ->
                asm.newObject(s1)
                asm.loadConstInt(s2, 0)
                asm.putNewOwnById(s1, s2, marginLeftId)
                asm.loadConstString(s2, centerId)
                asm.putNewOwnById(s1, s2, alignSelfId)
                asm.newArray(s3, 2)
                asm.putOwnByIndex(s3, rRet, 0)
                asm.putOwnByIndex(s3, s1, 1)
                asm.mov(rRet, s3)
            },
        ) { asm, rRet, rState, s1, s2, s3, _ ->
            val lblNoMarginLeft = asm.createLabel("imgNoMarginLeft")
            val lblWrap = asm.createLabel("imgWrap")
            asm.newObject(s1)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, marginTopId)
            asm.getProp(s2, rState, s3, borderRadiusId)
            asm.putNewOwnById(s1, s2, borderRadiusId)

            asm.getProp(s2, rState, s3, splitId)
            asm.jmpFalse(s2, lblNoMarginLeft)
            asm.loadConstString(s2, flexStartId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, marginLeftId)
            asm.jmp(lblWrap)
            asm.bind(lblNoMarginLeft)
            asm.loadConstString(s2, centerId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.loadConstInt(s2, 0)
            asm.putNewOwnById(s1, s2, marginLeftId)

            asm.bind(lblWrap)
            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchMainButtonsMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val splitId = stringIds.getValue("split")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val relativeId = stringIds.getValue("relative")
        val topId = stringIds.getValue("top")
        val rightId = stringIds.getValue("right")
        val flexDirectionId = stringIds.getValue("flexDirection")
        val columnId = stringIds.getValue("column")
        val rowId = stringIds.getValue("row")
        val flexId = stringIds.getValue("flex")
        val flexGrowId = stringIds.getValue("flexGrow")
        val flexShrinkId = stringIds.getValue("flexShrink")
        val flexBasisId = stringIds.getValue("flexBasis")
        val widthId = stringIds.getValue("width")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val fullPctId = stringIds.getValue("100%")
        val autoId = stringIds.getValue("auto")
        val alignSelfId = stringIds.getValue("alignSelf")
        val heightId = stringIds.getValue("height")
        val sizeId = stringIds.getValue("size")
        val marginTopId = stringIds.getValue("marginTop")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val justifyContentId = stringIds.getValue("justifyContent")
        val spaceBetweenId = stringIds.getValue("space-between")
        val alignItemsId = stringIds.getValue("alignItems")
        val centerId = stringIds.getValue("center")

        return patchStyleMemoClosure(
            doc = doc,
            stringIds = stringIds,
            targetFn = fn,
            siteLabel = "$label:mainButtonsMemo",
            emitInactiveReset = { asm, rRet, s1, s2, s3 ->
                asm.newObject(s1)
                asm.loadConstString(s2, relativeId)
                asm.putNewOwnById(s1, s2, positionId)
                asm.loadConstInt(s2, 0)
                asm.putNewOwnById(s1, s2, topId)
                asm.putNewOwnById(s1, s2, flexBasisId)
                asm.putNewOwnById(s1, s2, marginTopId)
                asm.loadConstString(s2, autoId)
                asm.putNewOwnById(s1, s2, rightId)
                asm.putNewOwnById(s1, s2, alignSelfId)
                asm.putNewOwnById(s1, s2, heightId)
                asm.loadConstString(s2, rowId)
                asm.putNewOwnById(s1, s2, flexDirectionId)
                asm.loadConstString(s2, fullPctId)
                asm.putNewOwnById(s1, s2, widthId)
                asm.loadConstInt(s2, 1)
                asm.putNewOwnById(s1, s2, flexId)
                asm.putNewOwnById(s1, s2, flexGrowId)
                asm.putNewOwnById(s1, s2, flexShrinkId)
                asm.newArray(s3, 2)
                asm.putOwnByIndex(s3, rRet, 0)
                asm.putOwnByIndex(s3, s1, 1)
                asm.mov(rRet, s3)
            },
        ) { asm, rRet, rState, s1, s2, s3, _ ->
            val lblVertical = asm.createLabel("mainBtnsVert")
            val lblWrap = asm.createLabel("mainBtnsWrap")

            asm.getProp(s1, rState, s2, splitId)
            asm.jmpFalse(s1, lblVertical)

            // Split: right vertical thumb rail positioned cleanly beside the left-aligned 1:1
            // viewfinder inside the stock flexDirection:'column' container (never wraps onto Row 3
            // and never mutates container's flexDirection/flexWrap!).
            asm.newObject(s1)
            asm.loadConstString(s2, absoluteId)
            asm.putNewOwnById(s1, s2, positionId)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, topId)
            asm.loadConstInt(s2, 0)
            asm.putNewOwnById(s1, s2, rightId)
            asm.putNewOwnById(s1, s2, flexId)
            asm.putNewOwnById(s1, s2, flexGrowId)
            asm.putNewOwnById(s1, s2, marginTopId)
            asm.putNewOwnById(s1, s2, paddingHorizontalId)
            asm.loadConstInt(s2, 1)
            asm.putNewOwnById(s1, s2, flexShrinkId)
            asm.loadConstString(s2, autoId)
            asm.putNewOwnById(s1, s2, flexBasisId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.getProp(s2, rState, s3, widthId) // railW = Math.floor(appWidth - cameraWidth - 4)
            asm.putNewOwnById(s1, s2, widthId)
            asm.getProp(s2, rState, s3, cameraWidthId) // exact height of 1:1 viewfinder
            asm.putNewOwnById(s1, s2, heightId)
            asm.loadConstString(s2, columnId)
            asm.putNewOwnById(s1, s2, flexDirectionId)
            asm.loadConstInt(s2, 16)
            asm.putNewOwnById(s1, s2, paddingVerticalId)
            asm.loadConstString(s2, spaceBetweenId)
            asm.putNewOwnById(s1, s2, justifyContentId)
            asm.loadConstString(s2, centerId)
            asm.putNewOwnById(s1, s2, alignItemsId)
            asm.jmp(lblWrap)

            // Vertical: compact centered horizontal capture row
            asm.bind(lblVertical)
            asm.newObject(s1)
            asm.loadConstString(s2, relativeId)
            asm.putNewOwnById(s1, s2, positionId)
            asm.loadConstInt(s2, 0)
            asm.putNewOwnById(s1, s2, topId)
            asm.putNewOwnById(s1, s2, flexId)
            asm.putNewOwnById(s1, s2, flexGrowId)
            asm.putNewOwnById(s1, s2, marginTopId)
            asm.loadConstString(s2, autoId)
            asm.putNewOwnById(s1, s2, rightId)
            asm.putNewOwnById(s1, s2, flexBasisId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.loadConstString(s2, rowId)
            asm.putNewOwnById(s1, s2, flexDirectionId)
            asm.loadConstString(s2, fullPctId)
            asm.putNewOwnById(s1, s2, widthId)
            asm.loadConstInt(s2, 28)
            asm.putNewOwnById(s1, s2, paddingHorizontalId)
            asm.loadConstInt(s2, 2)
            asm.putNewOwnById(s1, s2, paddingVerticalId)
            asm.loadConstInt(s2, 1)
            asm.putNewOwnById(s1, s2, flexShrinkId)
            asm.getProp(s2, rState, s3, sizeId)
            asm.loadConstInt(s3, 6)
            asm.add(s2, s2, s3)
            asm.putNewOwnById(s1, s2, heightId)

            asm.bind(lblWrap)
            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchMainButtonMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val widthId = stringIds.getValue("width")
        val sizeId = stringIds.getValue("size")

        return patchStyleMemoClosure(doc, stringIds, fn, "$label:mainButtonMemo") { asm, rRet, rState, s1, s2, s3, _ ->
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, sizeId)
            asm.putNewOwnById(s1, s2, widthId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    // =========================================================================
    // SITE 5 & 6a: CAPTURE_BUTTON_WIDTH_RATIO & NAV_BAR_RESERVED_HEIGHT GETTERS
    // =========================================================================

    private fun findExportedGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        moduleRequiredStrings: List<String>,
        exportName: String,
    ): FunctionMeta {
        val emptyId = stringIds.getValue("")
        val getId = stringIds.getValue("get")
        val exportId = stringIds.getValue(exportName)
        val reqIds = moduleRequiredStrings.map(stringIds::getValue)

        val modCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(modCandidates.size == 1) {
            "Expected 1 module init defining '$exportName', found ${modCandidates.size}."
        }
        val modFn = modCandidates.single()
        val code = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        val pcs = collectInsnPcs(code)

        var getterFn: FunctionMeta? = null
        for (i in 0 until pcs.size - 2) {
            val cl = HbcDecoder.decodeCreateClosure(code, pcs[i], generatorsOnly = false) ?: continue
            val put = HbcDecoder.decodePutNewOwnById(code, pcs[i + 1]) ?: continue
            if (put.stringId == getId &&
                put.valReg == cl.dstReg &&
                HbcDecoder.matchLoadConstString(code, pcs[i + 2], exportId) != null
            ) {
                require(getterFn == null) { "Multiple '$exportName' getters in fn#${modFn.index}." }
                getterFn = doc.readFunctionMeta(cl.funcIdx)
            }
        }
        require(getterFn != null) {
            "Could not locate exported getter for '$exportName' in fn#${modFn.index}."
        }
        return getterFn
    }

    private fun patchLayoutStateNumberGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        statePropName: String,
        siteLabel: String,
    ): RelocationResult {
        val meta = doc.readFunctionMeta(orig.index)
        require(!meta.overflowed && (meta.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabel fn#${meta.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(meta.codeOffset, meta.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "$siteLabel fn#${meta.index} unexpectedly contains stack-top call opcode."
        }

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val propId = stringIds.getValue(statePropName)

        val newFrameSize = maxOf(meta.frameSize, 4)
        val baseCache = maxOf(meta.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 64)
        val lblOrig = asm.createLabel("getterOrig")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 0, rTmp1 = 1, rTmp2 = 2, lblSkip = lblOrig)
        asm.getProp(0, 0, 2, propId)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0 until minOf(3, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = meta,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(meta.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCoverConstNumberGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        coverValue: Int,
        siteLabel: String,
    ): RelocationResult {
        val meta = doc.readFunctionMeta(orig.index)
        require(!meta.overflowed && (meta.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabel fn#${meta.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(meta.codeOffset, meta.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "$siteLabel fn#${meta.index} unexpectedly contains stack-top call opcode."
        }

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val newFrameSize = maxOf(meta.frameSize, 4)
        val baseCache = maxOf(meta.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 64)
        val lblOrig = asm.createLabel("constGetterOrig")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 0, rTmp1 = 1, rTmp2 = 2, lblSkip = lblOrig)
        asm.loadConstInt(0, coverValue)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0 until minOf(3, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = meta,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(meta.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 6b: FloatingNavBar (POST-HOOK hidden -> null + compact SCALE/BOTTOM)
    // =========================================================================

    private fun patchFloatingNavBar(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val navFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FloatingNavBar",
            requiredStrings = listOf("useNavBarOpacity", "useDimensions", "box-none"),
        )
        require(!navFn.overflowed && (navFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "FloatingNavBar fn#${navFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(navFn.codeOffset, navFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "FloatingNavBar fn#${navFn.index} unexpectedly contains stack-top call opcode."
        }
        val pcs = collectInsnPcs(origCode)

        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val viewId = stringIds.getValue("View")
        val pillId = stringIds.getValue("pill")
        val styleId = stringIds.getValue("style")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val childrenId = stringIds.getValue("children")
        val boxNoneId = stringIds.getValue("box-none")
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val barStyleId = stringIds.getValue("barStyle")
        val hiddenId = stringIds.getValue("hidden")
        val compactId = stringIds.getValue("compact")
        val bottomId = stringIds.getValue("bottom")
        val transformId = stringIds.getValue("transform")
        val scaleId = stringIds.getValue("scale")

        // 1. Resolve module env register, jsx-runtime env slot, react-native env slot.
        var modEnvReg = -1
        var jsxModSlot = -1
        var rnModSlot = -1
        for (i in pcs.indices) {
            val pc = pcs[i]
            if (origCode[pc] == OP_GET_ENVIRONMENT && modEnvReg < 0 && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pc)
            if (load != null && load.envReg == modEnvReg && i + 1 < pcs.size) {
                val nextGet = HbcDecoder.decodeGetById(origCode, pcs[i + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == jsxId && jsxModSlot < 0) jsxModSlot = load.slot
                    if (nextGet.stringId == viewId && rnModSlot < 0) rnModSlot = load.slot
                }
            }
        }
        require(modEnvReg >= 0 && jsxModSlot >= 0 && rnModSlot >= 0) {
            "Could not resolve env slots in FloatingNavBar fn#${navFn.index} (modEnv=$modEnvReg, jsx=$jsxModSlot, rn=$rnModSlot)."
        }

        // 2. Locate compactInsertPc (convergence point after pill <View> memo block, right before Animated.View memo check):
        //    Find the 'jsxs' + 'pill' rebuild block and take the target of the Jmp immediately before it.
        var pillRebuildIdx = -1
        for (i in 1 until pcs.size - 2) {
            val gJsxs = HbcDecoder.decodeGetById(origCode, pcs[i])
            if (gJsxs != null && gJsxs.stringId == jsxsId) {
                for (j in i + 1 until minOf(pcs.size, i + 6)) {
                    val gPill = HbcDecoder.decodeGetById(origCode, pcs[j])
                    if (gPill != null && gPill.stringId == pillId) {
                        pillRebuildIdx = i
                        break
                    }
                }
                if (pillRebuildIdx >= 0) break
            }
        }
        require(pillRebuildIdx > 0) {
            "Could not locate pill jsxs rebuild block in FloatingNavBar fn#${navFn.index}."
        }
        var compactInsertPc = -1
        for (k in pillRebuildIdx - 1 downTo maxOf(0, pillRebuildIdx - 5)) {
            val pc = pcs[k]
            if (origCode[pc] == OP_JMP || origCode[pc] == OP_JMP_LONG) {
                compactInsertPc = HbcDecoder.decodeJump(origCode, pc)?.targetRelPc ?: -1
                break
            }
        }
        require(compactInsertPc > pcs[pillRebuildIdx]) {
            "Could not locate Animated.View convergence PC after pill rebuild in FloatingNavBar fn#${navFn.index}."
        }

        // 3. Extract styleReg (r10), pillReg (r7), and undefReg (r9) from the Animated.View jsx Call3 right after compactInsertPc.
        var styleReg = -1
        var pillReg = -1
        var undefReg = -1
        var foundAnimatedView = false
        for (i in pcs.indices) {
            val pc = pcs[i]
            if (pc < compactInsertPc) continue
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc)
            if (put != null) {
                when (put.stringId) {
                    styleId -> styleReg = put.valReg
                    childrenId -> pillReg = put.valReg
                }
            }
            val call = HbcDecoder.decodeCall(origCode, pc)
            if (call != null && styleReg >= 0 && pillReg >= 0 && call.argRegs.size >= 2) {
                undefReg = call.argRegs[0]
                foundAnimatedView = true
                break
            }
        }
        require(foundAnimatedView && styleReg >= 0 && pillReg >= 0 && undefReg >= 0) {
            "Could not resolve Animated.View registers in FloatingNavBar fn#${navFn.index} " +
                "(style=$styleReg, pill=$pillReg, undef=$undefReg)."
        }

        // 4. Locate the single final Ret (AFTER all React hooks!).
        val (retPc, retReg) = findUniqueRet(origCode, "$label:FloatingNavBar")
        require(retPc > compactInsertPc) {
            "Expected FloatingNavBar Ret (+$retPc) after compactInsertPc (+$compactInsertPc)."
        }

        // 5. Allocate 7 fresh scratch registers above maxReferencedReg (leaves every stock register intact!).
        val baseReg = maxReferencedReg(origCode, navFn.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val (s4, s5, s6) = listOf(baseReg + 4, baseReg + 5, baseReg + 6)
        val newFrameSize = maxOf(navFn.frameSize, baseReg + 7 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FloatingNavBar fn#${navFn.index} frameSize=$newFrameSize exceeds small header."
        }

        // 6. Insert two 5-byte JmpLong trampoline stubs at compactInsertPc and retPc.
        val compactStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val retStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(compactInsertPc, compactStub, redirectTargetsAtInsertOff = true),
                InsertionSite(retPc, retStub, redirectTargetsAtInsertOff = true),
            ),
            label = "$label:FloatingNavBar",
        )
        val body = outcome.code
        val compactStubPc = outcome.insertedAtPc.getValue(compactInsertPc)
        val retStubPc = outcome.insertedAtPc.getValue(retPc)
        val resumeCompactPc = outcome.origToNewPc.getValue(compactInsertPc)
        val resumeRetPc = outcome.origToNewPc.getValue(retPc)

        val baseCache = maxOf(navFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 280)
        asm.emitRaw(body)

        // Trampoline A: if (layoutState?.active && layoutState.barStyle === 'compact') {
        //   styleReg = [styleReg, { bottom: 6 }];
        //   pillReg = jsx(rn.View, { style: { transform: [{ scale: 0.86 }] }, pointerEvents: 'box-none', children: pillReg });
        // }
        val trampCompactPc = asm.pc
        val lblCompactResume = asm.createLabel("navCompactResume")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblCompactResume)
        asm.getProp(s2, s1, s3, barStyleId)
        asm.loadConstString(s3, compactId)
        asm.jStrictNotEqual(s2, s3, lblCompactResume)

        // styleReg = [styleReg, { bottom: 6 }]
        asm.newObject(s2)
        asm.loadConstInt(s3, 6)
        asm.putNewOwnById(s2, s3, bottomId)
        asm.newArray(s3, 2)
        asm.putOwnByIndex(s3, styleReg, 0)
        asm.putOwnByIndex(s3, s2, 1)
        asm.mov(styleReg, s3)

        // pillReg = jsx(rn.View, { style: { transform: [{ scale: 0.86 }] }, pointerEvents: 'box-none', children: pillReg })
        // Re-materialize env[0] and undefined locally instead of assuming modEnvReg/undefReg stay live at compactInsertPc.
        asm.getEnvironment(s5, 0)
        asm.loadFromEnv(s0, s5, jsxModSlot)
        asm.getProp(s1, s0, s2, jsxId)
        asm.loadFromEnv(s0, s5, rnModSlot)
        asm.getProp(s2, s0, s3, viewId)

        asm.newObject(s3)
        asm.loadConstDouble(s4, 0.86)
        asm.putNewOwnById(s3, s4, scaleId)
        asm.newArray(s4, 1)
        asm.putOwnByIndex(s4, s3, 0)
        asm.newObject(s5)
        asm.putNewOwnById(s5, s4, transformId)

        asm.newObject(s6)
        asm.putNewOwnById(s6, s5, styleId)
        asm.loadConstString(s4, boxNoneId)
        asm.putNewOwnById(s6, s4, pointerEventsId)
        asm.putNewOwnById(s6, pillReg, childrenId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call3(pillReg, s1, s4, s2, s6)

        asm.bind(lblCompactResume)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeCompactPc - jmpPc)
        }

        // Trampoline B (at final Ret AFTER all hooks!):
        // if (layoutState?.active && layoutState.barStyle === 'hidden') return null;
        val trampRetPc = asm.pc
        val lblRetStock = asm.createLabel("navRetStock")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblRetStock)
        asm.getProp(s2, s1, s3, barStyleId)
        asm.loadConstString(s3, hiddenId)
        asm.jStrictNotEqual(s2, s3, lblRetStock)
        asm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        asm.ret(retReg)

        asm.bind(lblRetStock)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeRetPc - jmpPc)
        }

        val finalCode = asm.finish()
        writeI32Le(finalCode, compactStubPc + 1, trampCompactPc - compactStubPc)
        writeI32Le(finalCode, retStubPc + 1, trampRetPc - retStubPc)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = navFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(navFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:FloatingNavBar",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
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
    // SITE 8: FloatingNavBarAccessories (POST-HOOK hidden -> null)
    // =========================================================================

    private fun patchFloatingNavBarAccessories(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val accFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FloatingNavBarAccessories",
            requiredStrings = listOf("NAV_BAR_VERTICAL_MARGIN", "SideButton", "HistoryOverflowMenu"),
        )
        require(!accFn.overflowed && (accFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "FloatingNavBarAccessories fn#${accFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(accFn.codeOffset, accFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "FloatingNavBarAccessories fn#${accFn.index} unexpectedly contains stack-top call opcode."
        }
        val (retPc, retReg) = findUniqueRet(origCode, "$label:FloatingNavBarAccessories")

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val barStyleId = stringIds.getValue("barStyle")
        val hiddenId = stringIds.getValue("hidden")

        val baseReg = maxReferencedReg(origCode, accFn.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val newFrameSize = maxOf(accFn.frameSize, baseReg + 4)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FloatingNavBarAccessories fn#${accFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(accFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 96)
        val lblKeep = insAsm.createLabel("navAccKeep")

        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblKeep)
        insAsm.getProp(s2, s1, s3, barStyleId)
        insAsm.loadConstString(s3, hiddenId)
        insAsm.jStrictNotEqual(s2, s3, lblKeep)
        insAsm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        insAsm.bind(lblKeep)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = "$label:FloatingNavBarAccessories",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = accFn,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(accFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "$label:FloatingNavBarAccessories",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITES 9 & 10: POST-HOOK active -> null (HomeBottomSection & QrCodeDiscoveryTooltip)
    // =========================================================================

    private fun patchPostHookNullWhenCoverActive(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        functionName: String,
        requiredStrings: List<String>,
        siteLabel: String,
        onlyWhenNavVisible: Boolean = false,
    ): RelocationResult {
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = functionName,
            requiredStrings = requiredStrings,
        )
        require(!targetFn.overflowed && (targetFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$functionName fn#${targetFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(targetFn.codeOffset, targetFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "$functionName fn#${targetFn.index} unexpectedly contains stack-top call opcode."
        }
        val (retPc, retReg) = findUniqueRet(origCode, siteLabel)

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val baseReg = maxReferencedReg(origCode, targetFn.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val newFrameSize = maxOf(targetFn.frameSize, baseReg + if (onlyWhenNavVisible) 4 else 3)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$functionName fn#${targetFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(targetFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 96)
        val lblKeep = insAsm.createLabel("coverNullKeep")

        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblKeep)
        if (onlyWhenNavVisible) {
            val barStyleId = stringIds.getValue("barStyle")
            val hiddenId = stringIds.getValue("hidden")
            insAsm.getProp(s2, s1, s3, barStyleId)
            insAsm.loadConstString(s3, hiddenId)
            insAsm.jStrictEqual(s2, s3, lblKeep)
        }
        insAsm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        insAsm.bind(lblKeep)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = siteLabel,
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = targetFn,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(targetFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 11: FloatingHeader — COVER SWIPE-DOWN REVEALABLE TOP BAR
    // =========================================================================

    private fun patchFloatingHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FloatingHeader",
            requiredStrings = listOf("avatarLayer", "tabHeaderLayer", "HomeTabHeader", "innerCircleExactSize"),
        )
        require(!targetFn.overflowed && (targetFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "FloatingHeader fn#${targetFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(targetFn.codeOffset, targetFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "FloatingHeader fn#${targetFn.index} unexpectedly contains stack-top call opcode."
        }
        val pcs = collectInsnPcs(origCode)

        val useDimensionsId = stringIds.getValue("useDimensions")
        val insetsId = stringIds.getValue("insets")
        val headerHeightId = stringIds.getValue("headerHeight")
        val useStateId = stringIds.getValue("useState")
        val useEffectId = stringIds.getValue("useEffect")
        val viewId = stringIds.getValue("View")
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val headerId = stringIds.getValue("header")
        val styleId = stringIds.getValue("style")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val childrenId = stringIds.getValue("children")
        val boxNoneId = stringIds.getValue("box-none")
        val noneId = stringIds.getValue("none")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val rightId = stringIds.getValue("right")
        val bottomId = stringIds.getValue("bottom")
        val heightId = stringIds.getValue("height")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val backdropColorId = stringIds.getValue("rgba(0, 0, 0, 0.7)")
        val borderBottomLeftRadiusId = stringIds.getValue("borderBottomLeftRadius")
        val borderBottomRightRadiusId = stringIds.getValue("borderBottomRightRadius")
        val zIndexId = stringIds.getValue("zIndex")
        val elevationId = stringIds.getValue("elevation")

        var modEnvReg = -1
        var reactModSlot = -1
        var rnModSlot = -1
        var jsxModSlot = -1
        var sawUseDimensions = false
        var insetsReg = -1
        var headerHeightReg = -1
        var afterHeaderHeightPc = -1

        for (i in pcs.indices) {
            val pc = pcs[i]
            if (origCode[pc] == OP_GET_ENVIRONMENT && modEnvReg < 0 && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pc)
            if (load != null && load.envReg == modEnvReg && i + 1 < pcs.size) {
                val nextGet = HbcDecoder.decodeGetById(origCode, pcs[i + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if ((nextGet.stringId == useEffectId || nextGet.stringId == useStateId) && reactModSlot < 0) {
                        reactModSlot = load.slot
                    } else if (nextGet.stringId == viewId && rnModSlot < 0) {
                        rnModSlot = load.slot
                    } else if ((nextGet.stringId == jsxId || nextGet.stringId == jsxsId) && jsxModSlot < 0) {
                        jsxModSlot = load.slot
                    }
                }
            }
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null) {
                if (g.stringId == useDimensionsId) {
                    sawUseDimensions = true
                } else if (sawUseDimensions) {
                    if (g.stringId == insetsId && insetsReg < 0) {
                        insetsReg = g.dstReg
                    } else if (g.stringId == headerHeightId && headerHeightReg < 0) {
                        headerHeightReg = g.dstReg
                        afterHeaderHeightPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
                    }
                }
            }
        }

        val (retPc, retReg) = findUniqueRet(origCode, "$label:FloatingHeader")
        require(
            modEnvReg >= 0 && reactModSlot >= 0 && rnModSlot >= 0 && jsxModSlot >= 0 &&
                insetsReg >= 0 && headerHeightReg >= 0 && afterHeaderHeightPc in 1 until retPc,
        ) {
            "Could not resolve FloatingHeader fn#${targetFn.index} sites " +
                "(modEnv=$modEnvReg, react=$reactModSlot, rn=$rnModSlot, jsx=$jsxModSlot, " +
                "insets=r$insetsReg, hdrH=r$headerHeightReg, afterHdr=$afterHeaderHeightPc, ret=$retPc)."
        }

        val baseReg = maxReferencedReg(origCode, targetFn.frameSize) + 1
        val sOpen = baseReg
        val sInsetsTop = baseReg + 1
        val (s0, s1, s2, s3) = listOf(baseReg + 2, baseReg + 3, baseReg + 4, baseReg + 5)
        val (s4, s5, s6) = listOf(baseReg + 6, baseReg + 7, baseReg + 8)
        val newFrameSize = maxOf(targetFn.frameSize, baseReg + 9 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FloatingHeader fn#${targetFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val hookStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val retStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(afterHeaderHeightPc, hookStub, redirectTargetsAtInsertOff = false),
                InsertionSite(retPc, retStub, redirectTargetsAtInsertOff = true),
            ),
            label = "$label:FloatingHeader",
        )
        val body = outcome.code
        val hookStubPc = outcome.insertedAtPc.getValue(afterHeaderHeightPc)
        val retStubPc = outcome.insertedAtPc.getValue(retPc)
        val resumeHookPc = outcome.origToNewPc.getValue(afterHeaderHeightPc)
        val resumeRetPc = outcome.origToNewPc.getValue(retPc)

        val baseCache = maxOf(targetFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 420)
        asm.emitRaw(body)

        // Trampoline A (right after useDimensions()):
        //   const insetsTop = (insets && insets.top) ? insets.top : 0;
        //   const [coverHeaderOpen, setCoverHeaderOpen] = react.useState(false); // unconditional hook!
        //   if (globalThis.layoutState) {
        //     globalThis.layoutState.header = setCoverHeaderOpen;
        //     if (globalThis.layoutState.active) {
        //       if (coverHeaderOpen) headerHeight = 54;
        //     } else if (coverHeaderOpen) {
        //       setCoverHeaderOpen(false); // reset cover reveal state on unfold so refolding starts clean
        //     }
        //   }
        val trampHookPc = asm.pc
        val lblAfterInsets = asm.createLabel("fhAfterInsets")
        val lblNotActive = asm.createLabel("fhNotActive")
        val lblHookResume = asm.createLabel("fhHookResume")

        asm.loadConstInt(sInsetsTop, 0)
        asm.jmpFalse(insetsReg, lblAfterInsets)
        asm.getProp(s0, insetsReg, s1, topId)
        asm.jmpFalse(s0, lblAfterInsets)
        asm.mov(sInsetsTop, s0)
        asm.bind(lblAfterInsets)

        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s1, s0, reactModSlot)
        asm.getProp(s2, s1, s3, useStateId)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call2(s0, s2, s4, s3)
        asm.loadConstInt(s1, 0)
        asm.getByVal(sOpen, s0, s1)
        asm.loadConstInt(s1, 1)
        asm.getByVal(s2, s0, s1)

        asm.getGlobalObject(s0)
        asm.getProp(s1, s0, s3, layoutStateId)
        asm.jmpFalse(s1, lblHookResume)
        asm.loadConstString(s3, headerId)
        asm.putByVal(s1, s3, s2)
        asm.getProp(s3, s1, s4, activeId)
        asm.jmpFalse(s3, lblNotActive)
        asm.jmpFalse(sOpen, lblHookResume)
        asm.loadConstInt(headerHeightReg, 54)
        asm.jmp(lblHookResume)

        asm.bind(lblNotActive)
        asm.jmpFalse(sOpen, lblHookResume)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call2(s0, s2, s4, s3)

        asm.bind(lblHookResume)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeHookPc - jmpPc)
        }

        // Trampoline B (at final Ret AFTER all hooks!):
        //   if (!layoutState?.active) return retReg; // 100% stock unfolded
        //   if (!coverHeaderOpen) return null;       // hidden by default on cover screen
        //   return (
        //     <View pointerEvents="box-none" style={{ position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, zIndex: 20, elevation: 12 }}>
        //       <View pointerEvents="none" style={{ position: 'absolute', top: 0, left: 0, right: 0, height: 54 + insetsTop, backgroundColor: 'rgba(0, 0, 0, 0.7)', borderBottomLeftRadius: 18, borderBottomRightRadius: 18 }} />
        //       {retReg}
        //     </View>
        //   );
        val trampRetPc = asm.pc
        val lblRetReveal = asm.createLabel("fhRetReveal")
        val lblRetStock = asm.createLabel("fhRetStock")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblRetStock)
        asm.jmpTrue(sOpen, lblRetReveal)
        asm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        asm.jmp(lblRetStock)

        asm.bind(lblRetReveal)
        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s1, s0, jsxModSlot)
        asm.getProp(s2, s1, s3, jsxId)  // s2 = jsx
        asm.getProp(s1, s1, s3, jsxsId) // s1 = jsxs
        asm.loadFromEnv(s3, s0, rnModSlot)
        asm.getProp(s3, s3, s4, viewId) // s3 = View

        // Backdrop bar: height = 54 + sInsetsTop
        asm.newObject(s5)
        asm.loadConstString(s6, absoluteId)
        asm.putNewOwnById(s5, s6, positionId)
        asm.loadConstInt(s6, 0)
        asm.putNewOwnById(s5, s6, topId)
        asm.putNewOwnById(s5, s6, leftId)
        asm.putNewOwnById(s5, s6, rightId)
        asm.loadConstInt(s6, 54)
        asm.add(s6, s6, sInsetsTop)
        asm.putNewOwnById(s5, s6, heightId)
        asm.loadConstString(s6, backdropColorId)
        asm.putNewOwnById(s5, s6, backgroundColorId)
        asm.loadConstInt(s6, 18)
        asm.putNewOwnById(s5, s6, borderBottomLeftRadiusId)
        asm.putNewOwnById(s5, s6, borderBottomRightRadiusId)

        asm.newObject(s6)
        asm.loadConstString(s4, noneId)
        asm.putNewOwnById(s6, s4, pointerEventsId)
        asm.putNewOwnById(s6, s5, styleId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(s4, s2, s0, s3, s6) // s4 = backdropView

        // Outer overlay container: preserves full screen bottom for retReg touch hit-testing while floating above viewfinder
        asm.newObject(s5)
        asm.loadConstString(s6, absoluteId)
        asm.putNewOwnById(s5, s6, positionId)
        asm.loadConstInt(s6, 0)
        asm.putNewOwnById(s5, s6, topId)
        asm.putNewOwnById(s5, s6, leftId)
        asm.putNewOwnById(s5, s6, rightId)
        asm.putNewOwnById(s5, s6, bottomId)
        asm.loadConstInt(s6, 20)
        asm.putNewOwnById(s5, s6, zIndexId)
        asm.loadConstInt(s6, 12)
        asm.putNewOwnById(s5, s6, elevationId)

        asm.newArray(s6, 2)
        asm.putOwnByIndex(s6, s4, 0)
        asm.putOwnByIndex(s6, retReg, 1)

        asm.newObject(s4)
        asm.loadConstString(s0, boxNoneId)
        asm.putNewOwnById(s4, s0, pointerEventsId)
        asm.putNewOwnById(s4, s5, styleId)
        asm.putNewOwnById(s4, s6, childrenId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(retReg, s1, s0, s3, s4)

        asm.bind(lblRetStock)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeRetPc - jmpPc)
        }

        val finalCode = asm.finish()
        writeI32Le(finalCode, hookStubPc + 1, trampHookPc - hookStubPc)
        writeI32Le(finalCode, retStubPc + 1, trampRetPc - retStubPc)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = targetFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(targetFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:FloatingHeader",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 24: HomeTabHeader — RESTORE 54dp HEADER HEIGHT ON COVER REVEAL
    // =========================================================================

    private fun patchHomeTabHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HomeTabHeader",
            requiredStrings = listOf("headerHeight", "headerRow", "useDimensions"),
        )
        require(!targetFn.overflowed && (targetFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HomeTabHeader fn#${targetFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(targetFn.codeOffset, targetFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "HomeTabHeader fn#${targetFn.index} unexpectedly contains stack-top call opcode."
        }
        val pcs = collectInsnPcs(origCode)

        val headerHeightId = stringIds.getValue("headerHeight")
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        var headerHeightReg = -1
        var insertPc = -1
        for (pc in pcs) {
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null && g.stringId == headerHeightId) {
                headerHeightReg = g.dstReg
                insertPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
                break
            }
        }
        require(headerHeightReg >= 0 && insertPc > 0) {
            "Could not locate headerHeight lookup in HomeTabHeader fn#${targetFn.index}."
        }

        val baseReg = maxReferencedReg(origCode, targetFn.frameSize) + 1
        val (s0, s1, s2) = listOf(baseReg, baseReg + 1, baseReg + 2)
        val newFrameSize = maxOf(targetFn.frameSize, baseReg + 3)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "HomeTabHeader fn#${targetFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(targetFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 64)
        val lblKeep = insAsm.createLabel("hthKeep")

        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblKeep)
        insAsm.loadConstInt(headerHeightReg, 54)
        insAsm.bind(lblKeep)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = insAsm.finish(),
            label = "$label:HomeTabHeader",
            redirectTargetsAtInsertOff = false,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = targetFn,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(targetFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "$label:HomeTabHeader",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // REUSABLE MULTI-STYLE MODULE-INIT GETTER HELPER
    // =========================================================================

    private class StylePropOverride(
        val propName: String,
        val emitInactiveProps: ((asm: HbcAssembler, rObj: Int, rTmp1: Int, rTmp2: Int, rTmp3: Int) -> Unit)? = null,
        val emitCoverProps: (asm: HbcAssembler, rObj: Int, rTmp1: Int, rTmp2: Int, rTmp3: Int) -> Unit,
    )

    private fun emitTransformScale(
        asm: HbcAssembler,
        rObj: Int,
        scale: Double,
        transformId: Int,
        scaleId: Int,
        rTmp1: Int,
        rTmp2: Int,
        rTmp3: Int,
    ) {
        asm.newObject(rTmp1)
        if (scale == 1.0) {
            asm.loadConstInt(rTmp2, 1)
        } else {
            asm.loadConstDouble(rTmp2, scale)
        }
        asm.putNewOwnById(rTmp1, rTmp2, scaleId)
        asm.newArray(rTmp3, 1)
        asm.putOwnByIndex(rTmp3, rTmp1, 0)
        asm.putNewOwnById(rObj, rTmp3, transformId)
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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "History fn#${orig.index} uses unsupported header/debug flags."
        }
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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryCell fn#${orig.index} uses unsupported header/debug flags."
        }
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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "SendReaction fn#${orig.index} uses unsupported header/debug flags."
        }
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

    private fun patchModuleStyleGetters(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        moduleRequiredStrings: List<String>,
        exportName: String,
        siteLabelPrefix: String,
        overrides: List<StylePropOverride>,
    ): RelocationResult {
        require(overrides.isNotEmpty()) { "$siteLabelPrefix requires at least one style property override." }
        val emptyId = stringIds.getValue("")
        val getId = stringIds.getValue("get")
        val styleSheetId = stringIds.getValue("StyleSheet")
        val exportId = stringIds.getValue(exportName)
        val reqIds = moduleRequiredStrings.map(stringIds::getValue)
        val overridePropIds = overrides.map { stringIds.getValue(it.propName) }

        val modCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(modCandidates.size == 1) {
            "Expected 1 module init for $siteLabelPrefix, found ${modCandidates.size}."
        }
        val modFn = doc.readFunctionMeta(modCandidates.single().index)
        require(!modFn.overflowed && (modFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabelPrefix module init fn#${modFn.index} uses unsupported header/debug flags."
        }
        val modCode = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(modCode)) {
            "$siteLabelPrefix module init fn#${modFn.index} unexpectedly contains stack-top call opcode."
        }
        val pcs = collectInsnPcs(modCode)

        var envReg = -1
        var exportGetterFn: FunctionMeta? = null
        var sawStyleSheet = false
        val pendingStyleProps = ArrayList<Int>(overrides.size)
        val propToStylesSlot = HashMap<Int, Int>(overrides.size)
        var retPc = -1
        var retReg = -1

        for (i in pcs.indices) {
            val pc = pcs[i]
            if (modCode[pc] == OP_CREATE_ENVIRONMENT && envReg < 0) {
                envReg = modCode[pc + 1].toInt() and 0xff
            }
            val cl = HbcDecoder.decodeCreateClosure(modCode, pc, generatorsOnly = false)
            if (cl != null && exportGetterFn == null && i + 2 < pcs.size) {
                val put = HbcDecoder.decodePutNewOwnById(modCode, pcs[i + 1])
                val strMatch = HbcDecoder.matchLoadConstString(modCode, pcs[i + 2], exportId)
                if (put != null && put.stringId == getId && put.valReg == cl.dstReg && strMatch != null) {
                    exportGetterFn = doc.readFunctionMeta(cl.funcIdx)
                }
            }
            if (!sawStyleSheet) {
                val g = HbcDecoder.decodeGetById(modCode, pc, modCode.size)
                if (g != null && g.stringId == styleSheetId) {
                    sawStyleSheet = true
                }
            } else {
                val put = HbcDecoder.decodePutNewOwnById(modCode, pc)
                if (put != null && put.stringId in overridePropIds && put.stringId !in propToStylesSlot) {
                    pendingStyleProps.add(put.stringId)
                }
                if (pendingStyleProps.isNotEmpty()) {
                    val st = decodeStoreEnv(modCode, pc)
                    if (st != null && st.envReg == envReg) {
                        for (pid in pendingStyleProps) {
                            propToStylesSlot[pid] = st.slot
                        }
                        pendingStyleProps.clear()
                    }
                }
            }
            if (modCode[pc] == OP_RET) {
                retPc = pc
                retReg = modCode[pc + 1].toInt() and 0xff
            }
        }

        val overrideSlots = overridePropIds.map { pid ->
            propToStylesSlot[pid] ?: -1
        }
        require(envReg >= 0 && overrideSlots.all { it >= 0 } && retPc > 0 && retReg >= 0 && exportGetterFn != null) {
            "Could not resolve $siteLabelPrefix module init structure in fn#${modFn.index} " +
                "(env=$envReg, slots=$overrideSlots, retPc=$retPc, getter=${exportGetterFn?.index})."
        }
        val getterMeta = doc.readFunctionMeta(exportGetterFn.index)
        require(!getterMeta.overflowed && (getterMeta.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabelPrefix export getter fn#${getterMeta.index} uses unsupported header/debug flags."
        }
        val firstSentinelSlot = modFn.envSize
        val newEnvSize = firstSentinelSlot + overrides.size
        require(newEnvSize <= 0xff) {
            "$siteLabelPrefix module init fn#${modFn.index} envSize=${modFn.envSize} lacks ${overrides.size} spare slots."
        }

        val styleId = stringIds.getValue("style")
        val objectId = stringIds.getValue("Object")
        val definePropertyId = stringIds.getValue("defineProperty")
        val enumerableId = stringIds.getValue("enumerable")
        val configurableId = stringIds.getValue("configurable")
        val bindId = stringIds.getValue("bind")

        // 1. Patch module init right before Ret: reload each StyleSheet env slot and install live getters.
        val reserved = setOf(envReg, retReg)
        val scratch = (0..31).filter { it !in reserved }.take(9)
        val (s0, s1, s2, s3) = scratch.subList(0, 4)
        val (s4, s5, s6, s7) = scratch.subList(4, 8)
        val sStyles = scratch[8]
        val modFrameSize = maxOf(modFn.frameSize, maxOf(reserved.max(), scratch.max()) + 1 + CALL4_OUTGOING_SLOTS)
        require(modFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabelPrefix module init fn#${modFn.index} frameSize=$modFrameSize exceeds small header."
        }

        val modBaseCache = maxOf(modFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(modCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = modBaseCache, initialCapacity = 128 + overrides.size * 96)
        insAsm.getGlobalObject(s4)
        insAsm.getProp(s0, s4, s5, objectId)
        insAsm.getProp(s1, s0, s5, definePropertyId)
        insAsm.createClosure(s2, envReg, getterMeta.index)
        insAsm.getProp(s3, s2, s5, bindId)

        var loadedStylesSlot = -1
        for ((idx, spec) in overrides.withIndex()) {
            val stylePropId = overridePropIds[idx]
            val targetSlot = overrideSlots[idx]
            if (targetSlot != loadedStylesSlot) {
                insAsm.loadFromEnv(sStyles, envReg, targetSlot)
                loadedStylesSlot = targetSlot
            }
            val sentinelSlot = firstSentinelSlot + idx
            insAsm.getProp(s4, sStyles, s5, stylePropId)
            insAsm.newObject(s5)
            insAsm.putNewOwnById(s5, s4, styleId)
            insAsm.storeToEnv(envReg, sentinelSlot, s5)
            insAsm.call2(s6, s3, s2, s5)
            insAsm.newObject(s7)
            insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s4)
            insAsm.putNewOwnById(s7, s4, enumerableId)
            insAsm.putNewOwnById(s7, s4, configurableId)
            insAsm.putNewOwnById(s7, s6, getId)
            insAsm.loadConstString(s5, stylePropId)
            insAsm.call4(s4, s1, s0, sStyles, s5, s7)
        }

        val modOutcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = modCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = "${siteLabelPrefix}ModuleInit",
            redirectTargetsAtInsertOff = true,
        )
        val modSite = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = modFn,
            newCode = modOutcome.code,
            newFrameSize = modFrameSize,
            newHighestReadCacheIndex = maxOf(modFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "${siteLabelPrefix}ModuleInit",
            exceptionHandlerMap = modOutcome.origToNewPc,
            exceptionHandlerEndMap = modOutcome.origEndToNewPc,
            newEnvSize = newEnvSize,
        )

        // 2. Patch export getter: dispatch each sentinel slot to cover/inactive style or fall through to stock export.
        val getterOrigCode = doc.copySlice(getterMeta.codeOffset, getterMeta.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(getterOrigCode)) {
            "$siteLabelPrefix export getter fn#${getterMeta.index} unexpectedly contains stack-top call opcode."
        }
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val getterFrameSize = maxOf(getterMeta.frameSize, 8)
        val getterBaseCache = maxOf(getterMeta.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(getterOrigCode)) + 1
        val gAsm = HbcAssembler(
            doc,
            initialReadCacheIndex = getterBaseCache,
            initialCapacity = getterOrigCode.size + 96 + overrides.size * 112,
        )

        gAsm.loadParam(0, 0)
        gAsm.getEnvironment(1, 0)

        for ((idx, spec) in overrides.withIndex()) {
            val lblNext = gAsm.createLabel("msgNext_$idx")
            val lblInactive = gAsm.createLabel("msgInactive_$idx")

            gAsm.loadFromEnv(2, 1, firstSentinelSlot + idx)
            gAsm.jStrictNotEqual(0, 2, lblNext)

            emitGuardLayoutStateActive(gAsm, layoutStateId, activeId, rState = 3, rTmp1 = 4, rTmp2 = 5, lblSkip = lblInactive)

            gAsm.getProp(3, 0, 5, styleId) // this.style
            gAsm.newObject(4)
            spec.emitCoverProps(gAsm, 4, 5, 6, 7)
            gAsm.newArray(6, 2)
            gAsm.putOwnByIndex(6, 3, 0)
            gAsm.putOwnByIndex(6, 4, 1)
            gAsm.ret(6)

            gAsm.bind(lblInactive)
            if (spec.emitInactiveProps != null) {
                gAsm.getProp(3, 0, 5, styleId)
                gAsm.newObject(4)
                spec.emitInactiveProps.invoke(gAsm, 4, 5, 6, 7)
                gAsm.newArray(6, 2)
                gAsm.putOwnByIndex(6, 3, 0)
                gAsm.putOwnByIndex(6, 4, 1)
                gAsm.ret(6)
            } else {
                gAsm.getProp(3, 0, 5, styleId)
                gAsm.ret(3)
            }

            gAsm.bind(lblNext)
        }

        val prefixLen = gAsm.pc
        gAsm.emitRaw(getterOrigCode)

        val getterSite = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = getterMeta,
            newCode = gAsm.finish(),
            newFrameSize = getterFrameSize,
            newHighestReadCacheIndex = maxOf(getterMeta.highestReadCacheIndex, gAsm.highestReadCacheIndex),
            siteLabel = "${siteLabelPrefix}StylesGetter",
            exceptionHandlerDelta = prefixLen,
        )

        return RelocationResult(modSite.sites + getterSite.sites)
    }

    // =========================================================================
    // SMALL BYTECODE & ARITHMETIC HELPERS
    // =========================================================================

    /**
     * Emits `rState = globalThis.layoutState; if (!rState || !rState.active) goto lblSkip`.
     * Leaves `rState` holding `globalThis.layoutState` on fallthrough; clobbers `rTmp1` and `rTmp2`.
     */
    private fun emitGuardLayoutStateActive(
        asm: HbcAssembler,
        layoutStateId: Int,
        activeId: Int,
        rState: Int,
        rTmp1: Int,
        rTmp2: Int,
        lblSkip: HbcAssembler.Label,
    ) {
        asm.getGlobalObject(rTmp1)
        asm.getProp(rState, rTmp1, rTmp2, layoutStateId)
        asm.jmpFalse(rState, lblSkip)
        asm.getProp(rTmp1, rState, rTmp2, activeId)
        asm.jmpFalse(rTmp1, lblSkip)
    }

    private fun hasModuleEnvRead(doc: HbcDocument, fn: FunctionMeta): Boolean {
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        var pos = 0
        while (pos < code.size) {
            if (code[pos] == OP_GET_ENVIRONMENT && (code[pos + 2].toInt() and 0xff) == 1) return true
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    private fun HbcAssembler.div(dst: Int, lhs: Int, rhs: Int) {
        emitByte(OP_DIV)
        emitByte(dst)
        emitByte(lhs)
        emitByte(rhs)
    }

    private fun HbcAssembler.less(dst: Int, lhs: Int, rhs: Int) {
        emitByte(OP_LESS)
        emitByte(dst)
        emitByte(lhs)
        emitByte(rhs)
    }

    private fun emitMathCall1(
        asm: HbcAssembler,
        rDst: Int,
        rMath: Int,
        methodId: Int,
        rArg: Int,
        rFnTmp: Int,
    ) {
        asm.getProp(rFnTmp, rMath, rFnTmp, methodId)
        asm.call2(rDst, rFnTmp, rMath, rArg)
    }

    private fun emitClamp(
        asm: HbcAssembler,
        rVal: Int,
        minInt: Int,
        maxInt: Int,
        rTmp: Int,
    ) {
        val lblNotLow = asm.createLabel("clampNotLow")
        val lblNotHigh = asm.createLabel("clampNotHigh")
        asm.loadConstInt(rTmp, minInt)
        asm.jGreaterEqual(rVal, rTmp, lblNotLow)
        asm.mov(rVal, rTmp)
        asm.bind(lblNotLow)
        asm.loadConstInt(rTmp, maxInt)
        asm.jLessEqual(rVal, rTmp, lblNotHigh)
        asm.mov(rVal, rTmp)
        asm.bind(lblNotHigh)
    }

    private fun emitMaxConst(
        asm: HbcAssembler,
        rVal: Int,
        minInt: Int,
        rTmp: Int,
    ) {
        val lblDone = asm.createLabel("maxConstDone")
        asm.loadConstInt(rTmp, minInt)
        asm.jGreaterEqual(rVal, rTmp, lblDone)
        asm.mov(rVal, rTmp)
        asm.bind(lblDone)
    }

    private fun emitMin(
        asm: HbcAssembler,
        rDst: Int,
        rA: Int,
        rB: Int,
    ) {
        val lblDone = asm.createLabel("minDone")
        if (rDst != rA) asm.mov(rDst, rA)
        asm.jLessEqual(rA, rB, lblDone)
        asm.mov(rDst, rB)
        asm.bind(lblDone)
    }

    private fun findUniqueRet(code: ByteArray, label: String): Pair<Int, Int> {
        var retPc = -1
        var retReg = -1
        var pos = 0
        while (pos < code.size) {
            if (code[pos] == OP_RET) {
                require(retPc < 0) { "Expected single Ret in $label, found multiple." }
                retPc = pos
                retReg = code[pos + 1].toInt() and 0xff
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(retPc >= 0) { "Could not locate Ret instruction in $label." }
        return retPc to retReg
    }

    private fun insertMultipleAndAdjustJumps(
        origCode: ByteArray,
        insertions: List<InsertionSite>,
        label: String,
    ): MultiInsertionOutcome = HbcRelocator.insertMultipleAndAdjustJumps(origCode, insertions, label)

    private fun maxReferencedReg(origCode: ByteArray, frameSize: Int): Int {
        var maxReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val access = HbcOpcodes.instructionRegAccess(origCode, pos, origCode.size)
            for (r in access.writes) if (r > maxReg) maxReg = r
            for (r in access.reads) if (r > maxReg) maxReg = r
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        return if (maxReg >= 0) minOf(maxReg, (frameSize - 1).coerceAtLeast(0)) else (frameSize - 1).coerceAtLeast(0)
    }

    private fun collectInsnPcs(code: ByteArray): IntArray {
        val list = ArrayList<Int>(code.size / 3)
        var pos = 0
        while (pos < code.size) {
            list.add(pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return list.toIntArray()
    }

    private fun decodeStoreEnv(code: ByteArray, pos: Int): StoreEnvMatch? =
        HbcDecoder.decodeStoreEnv(code, pos, code.size)

    private fun collectClosures(code: ByteArray, generatorsOnly: Boolean?): List<Int> {
        val out = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            HbcDecoder.decodeCreateClosure(code, pos, code.size, generatorsOnly = generatorsOnly)?.let {
                out.add(it.funcIdx)
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return out
    }

    private fun writeI32Le(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xff).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xff).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xff).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xff).toByte()
    }
}
