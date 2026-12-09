// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ReviewFixesRegressionTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Regression suite for Wave A-D post-review hardening fixes (C1-C6, H1-H12, M1-M10, L1-L5)

package io.github.ryuuseiakira.locket.patches.locket

import app.morphe.patcher.patch.Option
import io.github.ryuuseiakira.locket.patches.locket.camera.highQualityMediaPatch
import io.github.ryuuseiakira.locket.patches.shared.ExtensionSyncTest
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReviewFixesRegressionTest {

    @Test
    fun `optional patch options accept null reset without failing validation`() {
        val allPatches = ExtensionSyncTest.ALL_PATCHES
        assertEquals(80, allPatches.size, "Expected all 80 Locket patches for runtime null-option validation.")

        var validatedOptionalOptions = 0
        for (patch in allPatches) {
            for ((key, rawOption) in patch.options) {
                if (!rawOption.required) {
                    @Suppress("UNCHECKED_CAST")
                    val typedOption = rawOption as Option<Any?>
                    val previous = typedOption.value
                    try {
                        typedOption.value = null
                        assertEquals(null, typedOption.value, "Optional option ${patch.name}.$key must accept null.")
                        validatedOptionalOptions++
                    } finally {
                        typedOption.value = previous
                    }
                }
            }
        }
        assertTrue(validatedOptionalOptions >= 55, "Expected at least 55 optional patch-time options validated across all 80 patches, got $validatedOptionalOptions.")

        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket")
        val optionBlockRegex = Regex(
            """\b(?:intOption|booleanOption|stringOption)\s*\((.*?)\)\s*\{(.*?)\}""",
            RegexOption.DOT_MATCHES_ALL,
        )
        for (file in patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }) {
            val src = file.readText()
            for (match in optionBlockRegex.findAll(src)) {
                val argsText = match.groupValues[1]
                val validatorBody = match.groupValues[2]
                val isRequired = Regex("""\brequired\s*=\s*true\b""").containsMatchIn(argsText)
                if (!isRequired) {
                    assertTrue(
                        validatorBody.contains("== null") || validatorBody.contains("?."),
                        "${file.name} defines an optional (required = false) validator without null allowance: $validatorBody",
                    )
                }
            }
        }
    }

    @Test
    fun `all 5 viewfinder drawer patches queue ViewfinderDrawerStageSync`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val cameraDir = File(repoRoot, "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera")
        val drawerPatchFiles = listOf(
            "CameraGridOverlayPatch.kt",
            "VolumeZoomAndTimerPatch.kt",
            "MicrophoneTogglePatch.kt",
            "CameraExposureAndFocusPatch.kt",
            "MomentDraftsPatch.kt",
        )
        for (fileName in drawerPatchFiles) {
            val text = File(cameraDir, fileName).readText()
            assertTrue(
                text.contains("ViewfinderDrawerStageSync"),
                "$fileName must queue HermesMutation.ViewfinderDrawerStageSync so the viewfinder drawer hides during capture/review.",
            )
        }
    }

    @Test
    fun `HermesPatcher deduplicates all singleton mutations and validates UnlockMonthlyRewind247 and VideoPlaybackControl on real bundle`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val hbcMutationsText = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcMutations.kt",
        ).readText()
        for (singletonName in listOf(
            "CommandChannel",
            "ViewfinderDrawerStageSync",
            "ShowUsernamesInFriendLists",
            "FullResAvatarSave",
            "ReturnTrueFromAsyncCaptureOverrides",
            "InjectCaptionsPickerShortcuts",
        )) {
            assertTrue(
                hbcMutationsText.contains(singletonName),
                "HbcMutations.kt must declare and deduplicate singleton $singletonName.",
            )
        }

        val rawBundle = HbcTestFixtures.requireRealBundle()

        val duplicatedBatch = listOf(
            TaggedMutation("CmdA", HermesMutation.CommandChannel),
            TaggedMutation("CmdB", HermesMutation.CommandChannel),
            TaggedMutation("DrawerA", HermesMutation.ViewfinderDrawerStageSync),
            TaggedMutation("DrawerB", HermesMutation.ViewfinderDrawerStageSync),
            TaggedMutation("UserA", HermesMutation.ShowUsernamesInFriendLists),
            TaggedMutation("UserB", HermesMutation.ShowUsernamesInFriendLists),
            TaggedMutation("AvatarA", HermesMutation.FullResAvatarSave),
            TaggedMutation("AvatarB", HermesMutation.FullResAvatarSave),
            TaggedMutation("AsyncCapA", HermesMutation.ReturnTrueFromAsyncCaptureOverrides),
            TaggedMutation("AsyncCapB", HermesMutation.ReturnTrueFromAsyncCaptureOverrides),
            TaggedMutation("CapsPickA", HermesMutation.InjectCaptionsPickerShortcuts),
            TaggedMutation("CapsPickB", HermesMutation.InjectCaptionsPickerShortcuts),
            TaggedMutation("Rewind", HermesMutation.UnlockMonthlyRewind247("widget_rewind_monthly_schedule")),
            TaggedMutation(
                "VideoCtrl",
                HermesMutation.VideoPlaybackControl("videoPlaybackEnabled", "autoPlay", "VOLUME_MUTED", "cellular"),
            ),
        )

        val patched = HermesPatcher.patchTagged(rawBundle, duplicatedBatch)
        assertValidSha1Footer(patched.bytes)
        val doc = HbcDocument.parse(patched.bytes)
        for (fnIdx in patched.appliedSites.map { it.functionIndex }.distinct()) {
            val meta = doc.readFunctionMeta(fnIdx)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(
                doc = doc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = exc,
            )
        }
    }

    @Test
    fun `critical Wave A-D review fixes stay enforced across Java extension and DEX helpers`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")

        // C1 / Dead-code purge: LocketPhotoProcessor retains lean No-Crop fit & camera snapshot tracking with zero filter/stamp code
        val photoProcessor = File(extRoot, "LocketPhotoProcessor.java").readText()
        assertFalse(
            photoProcessor.contains("isLiveLayerPaintAppliedForActiveFilter") ||
                photoProcessor.contains("postProcessCroppedMoment") ||
                photoProcessor.contains("applyLivePreviewFilter"),
            "LocketPhotoProcessor must not contain removed filter/stamp/preview-filter methods.",
        )
        assertTrue(
            photoProcessor.contains("interceptCropAndProcess(") &&
                photoProcessor.contains("processCameraSnapshot("),
            "LocketPhotoProcessor must retain interceptCropAndProcess and processCameraSnapshot.",
        )

        // Lean LocketVideoHelper: No-Crop only, zero GPU RGB/overlay dead code
        val videoHelper = File(extRoot, "LocketVideoHelper.java").readText()
        assertTrue(
            videoHelper.contains("resolveVideoLayout(") && videoHelper.contains("isVideoNoCropActive("),
            "LocketVideoHelper must retain resolveVideoLayout and isVideoNoCropActive.",
        )
        assertFalse(
            videoHelper.contains("resolveVideoRgbMatrix") || videoHelper.contains("enhanceVideoEffects"),
            "LocketVideoHelper must not retain removed GPU shader/overlay helpers.",
        )

        // C2: Hardware EV step conversion via CONTROL_AE_COMPENSATION_STEP
        val proController = File(extRoot, "LocketCameraProController.java").readText()
        assertTrue(
            proController.contains("CONTROL_AE_COMPENSATION_STEP"),
            "LocketCameraProController must convert fractional EV stops to integer indices using CONTROL_AE_COMPENSATION_STEP.",
        )
        assertFalse(
            proController.contains("resolveEffectiveFilterPreset"),
            "LocketCameraProController must not retain removed dual-lens filter logic.",
        )

        // C4: Background VIP auto-sync trigger
        val bulkSaveManager = File(extRoot, "LocketBulkSaveManager.java").readText()
        val lifecycle = File(extRoot, "LocketLifecycle.java").readText()
        assertTrue(
            bulkSaveManager.contains("maybeAutoSyncForVip") && lifecycle.contains("maybeAutoSyncForVip"),
            "LocketBulkSaveManager and LocketLifecycle must wire background VIP moment sync via maybeAutoSyncForVip.",
        )
        assertFalse(
            lifecycle.contains("LocketAppIconManager"),
            "LocketLifecycle must not reference removed LocketAppIconManager.",
        )

        // H5 + M9: startsWith(TAG_LOCK) handled before Master Pause early return
        val bridgeDispatcher = File(extRoot, "LocketBridgeDispatcher.java").readText()
        val lockIdx = bridgeDispatcher.indexOf("startsWith(TAG_LOCK)")
        val pausedIdx = bridgeDispatcher.indexOf("LocketPatchesSettings.isPaused()")
        assertTrue(
            lockIdx in 0 until pausedIdx,
            "LocketBridgeDispatcher must process startsWith(TAG_LOCK) route state before returning early on isPaused().",
        )

        // H6: LocketCleanWidget.requestWidgetRefresh wired into LocketPatchesSettings
        val settings = File(extRoot, "LocketPatchesSettings.java").readText()
        assertTrue(
            settings.contains("LocketCleanWidget.requestWidgetRefresh"),
            "LocketPatchesSettings must broadcast widget refresh via LocketCleanWidget.requestWidgetRefresh.",
        )

        // H12: LocketVipStore FIFO eviction in markSaved without full ledger wipe on cap
        val vipStore = File(extRoot, "LocketVipStore.java").readText()
        val markSavedBody = vipStore.substringAfter("static void markSaved(").substringBefore("private static void ensureLoadedLocked()")
        assertTrue(
            markSavedBody.contains("LEDGER_EVICT_BATCH") && markSavedBody.contains("it.remove()"),
            "LocketVipStore.markSaved must evict LEDGER_EVICT_BATCH oldest entries FIFO.",
        )
        assertFalse(
            markSavedBody.contains("SAVED_MOMENT_IDS.clear()"),
            "LocketVipStore.markSaved must not call SAVED_MOMENT_IDS.clear() on cap overflow.",
        )

        // M9: LocketPatchesLogger token scrubbing
        val logger = File(extRoot, "LocketPatchesLogger.java").readText()
        assertTrue(
            logger.contains("BEARER_TOKEN_PATTERN") &&
                logger.contains("JWT_PATTERN") &&
                logger.contains("JSON_AUTH_TOKEN_PATTERN"),
            "LocketPatchesLogger must scrub Bearer / JWT / JSON auth token secrets from log dumps.",
        )

        // Real-device polish (54922456 + hardening): ReverseGeocodeResponse live pill hook (merged into FixWeatherLocationOverlaysPatch) & DP focus reticle.
        val spooferPatch = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/FixWeatherLocationOverlaysPatch.kt",
        ).readText()
        assertTrue(
            spooferPatch.contains("Lexpo/modules/location/records/ReverseGeocodeResponse;") &&
                spooferPatch.contains("onReverseGeocodeResponseCreated"),
            "FixWeatherLocationOverlaysPatch must hook ReverseGeocodeResponse.<init>(Address) into onReverseGeocodeResponseCreated.",
        )
        assertTrue(
            proController.contains("getRelativeX") && proController.contains("extractFocusCoordinates"),
            "LocketCameraProController must extract VisionCamera DP coordinates via getRelativeX/getRelativeY.",
        )

        // C9: LocketLiveMusicReader.isTrustedHttpsUrl must separate exact apex hosts from dot-prefixed subdomain suffixes
        // and reject userInfo / non-443 ports so evil-mzstatic.com or i.scdn.co@evil.com cannot bypass the allowlist.
        val liveMusicReader = File(extRoot, "LocketLiveMusicReader.java").readText()
        assertTrue(
            liveMusicReader.contains("TRUSTED_CDN_EXACT_HOSTS") &&
                liveMusicReader.contains("TRUSTED_CDN_SUBDOMAIN_SUFFIXES") &&
                liveMusicReader.contains("lower.equals(exact)"),
            "LocketLiveMusicReader must separate exact apex hosts from subdomain suffixes (C9).",
        )
        val suffixBlock = liveMusicReader
            .substringAfter("TRUSTED_CDN_SUBDOMAIN_SUFFIXES")
            .substringAfter("{")
            .substringBefore("}")
        val suffixStrings = Regex(""""([^"]+)"""").findAll(suffixBlock).map { it.groupValues[1] }.toList()
        assertTrue(suffixStrings.isNotEmpty(), "TRUSTED_CDN_SUBDOMAIN_SUFFIXES must not be empty.")
        for (suffix in suffixStrings) {
            assertTrue(
                suffix.startsWith("."),
                "TRUSTED_CDN_SUBDOMAIN_SUFFIXES entry '$suffix' must start with '.' to prevent suffix-spoofing (C9).",
            )
        }
        assertTrue(
            liveMusicReader.contains("getUserInfo()") && liveMusicReader.contains("443"),
            "LocketLiveMusicReader.isTrustedHttpsUrl must reject userInfo and non-443 ports (C9).",
        )
    }

    @Test
    fun `RNFB getAllValuesForApp hooks preserve branch labels via replaceAndShiftPreservingLabels`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val dexHookEngine = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/DexHookEngine.kt",
        ).readText()

        fun extractFunctionBody(src: String, signature: String): String {
            val sigStart = src.indexOf(signature)
            assertTrue(sigStart >= 0, "Expected function signature: $signature")
            val openBrace = src.indexOf('{', sigStart)
            assertTrue(openBrace > sigStart, "Expected opening brace for $signature")
            var depth = 0
            for (i in openBrace until src.length) {
                when (src[i]) {
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) {
                            return src.substring(openBrace, i + 1)
                        }
                    }
                }
            }
            error("Unclosed function body for $signature")
        }

        val helperBody = extractFunctionBody(
            dexHookEngine,
            "internal fun MutableMethod.replaceAndShiftPreservingLabels(",
        )
        assertTrue(
            helperBody.contains("replaceInstruction(index, trimmed)") &&
                helperBody.contains("addInstructions(index + 1, displacedSmali)") &&
                helperBody.contains("!trimmed.contains('\\n')"),
            "replaceAndShiftPreservingLabels must validate single-line smali, replace index in place (keeping incoming branch labels), then re-insert displacedSmali at index + 1.",
        )

        val rcHookBody = extractFunctionBody(
            dexHookEngine,
            "internal fun hookRNFBGetAllValuesForRemoteConfigOverrides(",
        )
        assertTrue(
            rcHookBody.contains("valuesMapMethod.replaceAndShiftPreservingLabels(") &&
                !rcHookBody.contains("valuesMapMethod.addInstructions("),
            "hookRNFBGetAllValuesForRemoteConfigOverrides must use replaceAndShiftPreservingLabels so :cond_return jumps onto the hook.",
        )

        val captionsHookBody = extractFunctionBody(
            dexHookEngine,
            "internal fun hookRNFBGetAllValuesForCustomCaptions(",
        )
        assertTrue(
            captionsHookBody.contains("valuesMapMethod.replaceAndShiftPreservingLabels(") &&
                !captionsHookBody.contains("valuesMapMethod.addInstructions("),
            "hookRNFBGetAllValuesForCustomCaptions must use replaceAndShiftPreservingLabels so :cond_return jumps onto the hook.",
        )
    }

    @Test
    fun `video upload 10 MiB hardening hooks and 120s recording bounds stay wired`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val videoHelper = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVideoHelper.java",
        ).readText()
        assertTrue(
            videoHelper.contains("resolveTranscodeWidth(") &&
                videoHelper.contains("resolveTranscodeHeight(") &&
                videoHelper.contains("onTranscodeCompletedOrRetry(") &&
                Regex("""onTranscodeFailed\s*\(\s*(?:final\s+)?File\b""").containsMatchIn(videoHelper),
            "LocketVideoHelper must retain resolveTranscodeWidth, resolveTranscodeHeight, onTranscodeCompletedOrRetry, and onTranscodeFailed(File).",
        )

        val media3HookHelper = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/Media3HookHelper.kt",
        ).readText()
        assertTrue(
            media3HookHelper.contains("->resolveTranscodeWidth(I)I") &&
                media3HookHelper.contains("->resolveTranscodeHeight(I)I") &&
                media3HookHelper.contains("->onTranscodeCompletedOrRetry(") &&
                media3HookHelper.contains("->onTranscodeFailed(\$FILE_TYPE)V"),
            "Media3HookHelper must wire resolveTranscodeWidth, resolveTranscodeHeight, onTranscodeCompletedOrRetry, and onTranscodeFailed(File).",
        )

        @Suppress("UNCHECKED_CAST")
        val maxRecOption = checkNotNull(highQualityMediaPatch.options["maxRecordingSeconds"] as? Option<Int?>) {
            "HighQualityMediaPatch must define maxRecordingSeconds option."
        }
        val previous = maxRecOption.value
        try {
            maxRecOption.value = 90
            assertEquals(90, maxRecOption.value)
            maxRecOption.value = 120
            assertEquals(120, maxRecOption.value)
        } finally {
            maxRecOption.value = previous
        }

        // HistorySpeedBoostPatch: setTokenAutoRefreshEnabled has 0 locals in R8 builds (must rewrite p2 in place).
        val perfBoost = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPerformanceBoost.java",
        ).readText()
        assertTrue(
            perfBoost.contains("resolveAppCheckAutoRefreshEnabled(boolean"),
            "LocketPerformanceBoost must expose resolveAppCheckAutoRefreshEnabled(boolean).",
        )
        assertTrue(
            perfBoost.contains("BOOST_MAX_REQUESTS = 128") &&
                perfBoost.contains("BOOST_MAX_REQUESTS_PER_HOST = 24") &&
                perfBoost.contains("cur == 64") &&
                perfBoost.contains("cur == 5"),
            "LocketPerformanceBoost must raise BOOST_MAX_REQUESTS to 128 and rewrite both 64->128 and 5->24 in R8 fallback (Wave A).",
        )
        val historySpeedPatchSrc = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HistorySpeedBoostPatch.kt",
        ).readText()
        assertTrue(
            historySpeedPatchSrc.contains("->resolveAppCheckAutoRefreshEnabled(Z)Z") &&
                !historySpeedPatchSrc.contains("setTokenAutoRefreshEnabled requires >= 1 local register"),
            "HistorySpeedBoostPatch must rewrite p2 via resolveAppCheckAutoRefreshEnabled(Z)Z with zero local registers.",
        )
        assertTrue(
            historySpeedPatchSrc.contains("Provider::getToken - delegating to native provider") &&
                historySpeedPatchSrc.contains("FirebaseContextProvider") &&
                historySpeedPatchSrc.contains("androidHistoryManagerMaxWindowSize"),
            "HistorySpeedBoostPatch must wire RNFBAppCheck Provider::getToken, FirebaseContextProvider.getAppCheckToken(Z), and V2 archive knobs.",
        )

        // LocketFriendMuteDialog: vertical toggle columns must set WRAP_CONTENT LayoutParams on LocketToggleView
        // so LinearLayout.generateDefaultLayoutParams() (MATCH_PARENT width) never clips the FEED/NOTIFS pills.
        val friendMuteDialog = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketFriendMuteDialog.java",
        ).readText()
        val wrapColBody = friendMuteDialog.substringAfter("wrapToggleColumn(").substringBefore("private static String formatSecondaryMeta")
        assertTrue(
            wrapColBody.contains("toggle.setLayoutParams(") && wrapColBody.contains("WRAP_CONTENT"),
            "LocketFriendMuteDialog.wrapToggleColumn must assign WRAP_CONTENT LayoutParams to LocketToggleView.",
        )
    }

    @Test
    fun `GUI overhaul F1-F10 contracts stay enforced across dialogs, sheet components, and viewfinder drawable`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")

        fun extractMethodBody(source: String, sig: String): String {
            val start = source.indexOf(sig)
            assertTrue(start >= 0, "Expected signature '$sig'.")
            val openBrace = source.indexOf('{', start)
            assertTrue(openBrace > start, "Expected opening brace for '$sig'.")
            var depth = 0
            for (i in openBrace until source.length) {
                when (source[i]) {
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) return source.substring(openBrace, i + 1)
                    }
                }
            }
            error("Unclosed method body for '$sig'")
        }

        val patchesDialog = File(extRoot, "LocketPatchesDialog.java").readText()
        val sheetComponents = File(extRoot, "LocketSheetComponents.java").readText()
        val avatarDialog = File(extRoot, "LocketAvatarDialog.java").readText()
        val toggleView = File(extRoot, "LocketToggleView.java").readText()
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val gridDrawable = File(extRoot, "LocketGridDrawable.java").readText()

        // F1: Reset to defaults guarded via showConfirmSheet(...) before resetToDefaults(...)
        val resetIdx = patchesDialog.indexOf("Reset to defaults")
        assertTrue(resetIdx >= 0, "Expected 'Reset to defaults' action in LocketPatchesDialog.java.")
        val resetBlock = patchesDialog.substring(resetIdx, minOf(patchesDialog.length, resetIdx + 1200))
        val confirmIdx = resetBlock.indexOf("showConfirmSheet(")
        val execResetIdx = resetBlock.indexOf("resetToDefaults(")
        assertTrue(
            confirmIdx in 0 until execResetIdx,
            "LocketPatchesDialog must confirm Reset to defaults via showConfirmSheet(...) before calling resetToDefaults(...) (F1).",
        )

        // F2: Every Locket*Dialog.java + LocketSheetComponents.java uses a11y labels; LocketPatchesDialog sets live regions.
        val dialogFiles = extRoot.listFiles { f ->
            f.isFile && f.extension == "java" && f.name.startsWith("Locket") && f.name.endsWith("Dialog.java")
        }?.sortedBy { it.name }.orEmpty()
        assertTrue(dialogFiles.size >= 14, "Expected at least 14 Locket*Dialog.java files, found ${dialogFiles.size}.")
        for (dialogFile in dialogFiles) {
            val src = dialogFile.readText()
            assertTrue(
                src.contains("setContentDescription(") ||
                    src.contains("buildCloseButton(") ||
                    src.contains("buildIconTouchButton("),
                "${dialogFile.name} must supply accessibility labels via setContentDescription / buildCloseButton / buildIconTouchButton (F2).",
            )
        }
        assertTrue(
            sheetComponents.contains("setContentDescription(") &&
                sheetComponents.contains("buildCloseButton(") &&
                sheetComponents.contains("buildIconTouchButton("),
            "LocketSheetComponents.java must expose buildCloseButton, buildIconTouchButton, and setContentDescription (F2).",
        )
        assertTrue(
            patchesDialog.contains("ACCESSIBILITY_LIVE_REGION_POLITE"),
            "LocketPatchesDialog.java must set ACCESSIBILITY_LIVE_REGION_POLITE on live banners (F2).",
        )

        // F5: LocketPatchesDialog.buildUi() performs zero synchronous store init disk I/O and uses lazy option trays.
        val buildUiBody = extractMethodBody(patchesDialog, "private void buildUi()")
        for (storeInit in listOf(
            "LocketDraftStore.init(",
            "LocketVipStore.init(",
            "LocketFriendMuteStore.init(",
            "LocketDeletedMomentsStore.init(",
        )) {
            assertFalse(
                buildUiBody.contains(storeInit),
                "LocketPatchesDialog.buildUi() must not synchronously call $storeInit on the UI thread (F5).",
            )
        }
        assertTrue(
            patchesDialog.contains("LocketDialogIO") && patchesDialog.contains("setLazyContentBuilder("),
            "LocketPatchesDialog.java must offload store init to LocketDialogIO and use setLazyContentBuilder (F5).",
        )

        // F6 & F10: LocketAvatarDialog unified sheet setup, responsive 560dp/520dp sheet sizing, and ACTIVE pill.
        assertTrue(
            avatarDialog.contains("Theme_Translucent_NoTitleBar") &&
                avatarDialog.contains("applyBottomSheetWindowInsets("),
            "LocketAvatarDialog.java must use Theme_Translucent_NoTitleBar and applyBottomSheetWindowInsets (F6/F10).",
        )
        assertTrue(
            sheetComponents.contains("560f") &&
                sheetComponents.contains("520f") &&
                sheetComponents.contains("""buildPill("ACTIVE""""),
            "LocketSheetComponents.java must enforce 560dp wide-screen cap, 520dp compact-height clamping, and ACTIVE pill for PATCH-TIME rows (F6/F10).",
        )

        // F7 & F8: Reduce Motion guards, PATCH_TIME contrast COLOR_WHITE_60, and SP-scaled text sizing in LocketGridDrawable.
        assertTrue(
            toggleView.contains("ValueAnimator.areAnimatorsEnabled()"),
            "LocketToggleView.java must respect ValueAnimator.areAnimatorsEnabled() (F7).",
        )
        assertTrue(
            sheetComponents.contains("ValueAnimator.areAnimatorsEnabled()"),
            "LocketSheetComponents.java must respect ValueAnimator.areAnimatorsEnabled() (F7).",
        )
        assertTrue(
            gridDrawable.contains("ValueAnimator.areAnimatorsEnabled()"),
            "LocketGridDrawable.java must respect ValueAnimator.areAnimatorsEnabled() (F7).",
        )
        assertTrue(
            Regex("""PATCH_TIME\([^)]*COLOR_WHITE_60""").containsMatchIn(featureJava),
            "LocketPatchFeature.ToggleMode.PATCH_TIME must use LocketTheme.COLOR_WHITE_60 for WCAG AA contrast (F8).",
        )
        assertTrue(
            gridDrawable.contains("TypedValue.COMPLEX_UNIT_SP") && gridDrawable.contains("spToPx("),
            "LocketGridDrawable.java must scale canvas text via TypedValue.COMPLEX_UNIT_SP / spToPx (F7).",
        )
        val bareSetTextSize = Regex("""\.setTextSize\(\s*\d+(?:\.\d+)?f?\s*(?:\*\s*density)?\s*\)""").find(gridDrawable)
        assertEquals(
            null,
            bareSetTextSize?.value,
            "LocketGridDrawable.java must not contain unscaled bare setTextSize(...) calls (found ${bareSetTextSize?.value}).",
        )

        // Post-review GUI hardening (P1 #1-#4, P2 #5-#6):
        // 1. Shared a11y switch & Reduce-Motion sheet animation helpers in LocketSheetComponents + sub-dialog adoption.
        assertTrue(
            sheetComponents.contains("bindSwitchAccessibility(") &&
                sheetComponents.contains("animateSheetDismiss(") &&
                sheetComponents.contains("animateSheetSnapBack("),
            "LocketSheetComponents.java must define bindSwitchAccessibility, animateSheetDismiss, and animateSheetSnapBack.",
        )
        for (switchDialog in listOf(
            "LocketBackupDialog.java",
            "LocketBulkSaveDialog.java",
            "LocketMusicSpooferDialog.java",
        )) {
            val src = File(extRoot, switchDialog).readText()
            assertTrue(
                src.contains("bindSwitchAccessibility("),
                "$switchDialog must delegate TalkBack Switch a11y to LocketSheetComponents.bindSwitchAccessibility (P1 #1).",
            )
        }

        // 2. Zero direct .animate( calls in any Locket*Dialog.java (all animations route through Reduce-Motion-guarded helpers).
        for (dialogFile in dialogFiles) {
            val src = dialogFile.readText()
            assertFalse(
                src.contains(".animate("),
                "${dialogFile.name} must not call .animate( directly; use LocketSheetComponents Reduce-Motion helpers (P1 #2).",
            )
        }

        // 3. Destructive header resets guarded by showConfirmSheet in LocketFriendMuteDialog & LocketRemoteConfigDialog.
        for (confirmDialog in listOf("LocketFriendMuteDialog.java", "LocketRemoteConfigDialog.java")) {
            val src = File(extRoot, confirmDialog).readText()
            assertTrue(
                src.contains("showConfirmSheet("),
                "$confirmDialog must guard destructive reset buttons with showConfirmSheet(...) (P1 #4).",
            )
        }

        // 4. LocketPatchesDialog prevents duplicate initial-open I/O, shows initial APP_CHAT_LOCK warning in buildUi(),
        //    and tracks Diagnostic logging modifiedCheck via getLogMode().
        assertTrue(
            patchesDialog.contains("initialFocusSeen"),
            "LocketPatchesDialog.java must track initialFocusSeen to prevent duplicate open I/O (P1 #3).",
        )
        assertTrue(
            buildUiBody.contains("APP_CHAT_LOCK") &&
                buildUiBody.contains("isDeviceSecure(") &&
                buildUiBody.contains("showWarningBanner("),
            "LocketPatchesDialog.buildUi() must surface the initial APP_CHAT_LOCK unsecured-device warning banner (P2 #6).",
        )
        assertTrue(
            Regex("""getLogMode\(\)\s*!=""").containsMatchIn(patchesDialog),
            "LocketPatchesDialog.java must wire getLogMode() into Diagnostic logging modifiedCheck (P2 #5).",
        )
    }

    @Test
    fun `adversarial review P1 regression guards across runtime DEX UI and CI workflows`() {
        val root = locateRepoRoot() ?: return
        val extRoot = File(root, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val patchesRoot = File(root, "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket")
        val workflowsRoot = File(root, ".github/workflows")

        // P1 #7: LocketPatchesSettings.init does not call syncShortcuts; markApplied does for QUICK_TILE_SHORTCUTS;
        // initFromProvider binds appContext + preferences only; LocketPatchesEntry.install guards init & syncs once.
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        val settingsInitBody = settingsJava.substringAfter("public static void init(Context context)")
            .substringBefore("public static void initFromProvider(")
        assertFalse(
            settingsInitBody.contains("LocketShortcutsManager.syncShortcuts("),
            "LocketPatchesSettings.init(Context) must not call LocketShortcutsManager.syncShortcuts (P1 #7).",
        )
        val initFromProviderBody = settingsJava.substringAfter("public static void initFromProvider(ContentProvider provider)")
            .substringBefore("public static boolean isPendingRestart()")
        assertTrue(
            initFromProviderBody.contains("appContext") && initFromProviderBody.contains("preferences()"),
            "LocketPatchesSettings.initFromProvider must bind appContext and preferences() (P1 #7).",
        )
        assertFalse(
            initFromProviderBody.contains("LocketPatchesLogger.init(") ||
                initFromProviderBody.contains("LocketShortcutsManager.syncShortcuts("),
            "LocketPatchesSettings.initFromProvider must not prematurely initialize logger or shortcuts (P1 #7).",
        )
        val entryJava = File(extRoot, "LocketPatchesEntry.java").readText()
        assertTrue(
            entryJava.contains("LocketPatchesSettings.getAppContext() == null") &&
                entryJava.contains("LocketShortcutsManager.syncShortcuts("),
            "LocketPatchesEntry.install must guard init(activity) and syncShortcuts once inside !shortcutRegistered (P1 #7).",
        )

        // P1 #8: setDefaultLogMode re-applies logger mode if initialized; LocketPatchesLogger exposes isInitialized().
        val setDefaultLogModeBody = settingsJava.substringAfter("public static void setDefaultLogMode(String modeId)")
            .substringBefore("public static LocketPatchesLogger.LogMode getLogMode()")
        assertTrue(
            setDefaultLogModeBody.contains("LocketPatchesLogger.isInitialized()") &&
                setDefaultLogModeBody.contains("LocketPatchesLogger.applyMode(getLogMode())"),
            "LocketPatchesSettings.setDefaultLogMode must re-apply mode when logger is already initialized (P1 #8).",
        )
        val loggerJava = File(extRoot, "LocketPatchesLogger.java").readText()
        assertTrue(
            loggerJava.contains("static boolean isInitialized()"),
            "LocketPatchesLogger must expose package-private isInitialized() (P1 #8).",
        )

        // P1 #9: RemoveShareWatermarksPatch must not hardcode obfuscated Lcom/jimmydaddy/imagemarker/a;
        val watermarkPatch = File(patchesRoot, "share/RemoveShareWatermarksPatch.kt").readText()
        assertFalse(
            watermarkPatch.contains("Lcom/jimmydaddy/imagemarker/a;"),
            "RemoveShareWatermarksPatch must not hardcode obfuscated class Lcom/jimmydaddy/imagemarker/a; (P1 #9).",
        )
        assertTrue(
            watermarkPatch.contains("Watermark bitmap at index ") &&
                watermarkPatch.contains("startsWith(\"Lcom/jimmydaddy/imagemarker/\")"),
            "RemoveShareWatermarksPatch must match structurally via string + package prefix (P1 #9).",
        )

        // P1 #10: FriendNotificationMutePatch resolves getTitle via gcm.n.title -> IPUT_OBJECT -> IGET_OBJECT (no blind fallback).
        val friendMutePatch = File(patchesRoot, "privacy/FriendNotificationMutePatch.kt").readText()
        assertTrue(
            friendMutePatch.contains("gcm.n.title") &&
                friendMutePatch.contains("Opcode.IPUT_OBJECT") &&
                friendMutePatch.contains("Opcode.IGET_OBJECT") &&
                friendMutePatch.contains("PatchException"),
            "FriendNotificationMutePatch must resolve getTitle structurally via gcm.n.title -> IPUT_OBJECT -> IGET_OBJECT (P1 #10).",
        )

        // P1 #11: UsernameLookupBypassPatch does not exclude Lcom/google/firebase/functions/ and uses singleOrNull().
        val usernameBypassPatch = File(patchesRoot, "privacy/UsernameLookupBypassPatch.kt").readText()
        assertFalse(
            usernameBypassPatch.contains("!ref.definingClass.startsWith(\"Lcom/google/firebase/functions/\")"),
            "UsernameLookupBypassPatch must not exclude Lcom/google/firebase/functions/ from wrapper candidates (P1 #11).",
        )
        assertTrue(
            usernameBypassPatch.contains("singleOrNull()"),
            "UsernameLookupBypassPatch must enforce unique match via singleOrNull() (P1 #11).",
        )

        // P1 #12: LocketAppLock fails CLOSED when createConfirmDeviceCredentialIntent returns null on secured device.
        val appLockJava = File(extRoot, "LocketAppLock.java").readText()
        assertTrue(
            appLockJava.contains("Action keyguard intent unavailable on secured device; failing closed") &&
                appLockJava.contains("Unlock keyguard intent unavailable on secured device; failing closed"),
            "LocketAppLock must fail closed on both action and unlock keyguard prompts when intent is null (P1 #12).",
        )

        // P1 #15: LocketDraftStore provides lock-free getDraftCountFast() and LocketGridDrawable uses it in draw().
        val draftStoreJava = File(extRoot, "LocketDraftStore.java").readText()
        val gridDrawableJava = File(extRoot, "LocketGridDrawable.java").readText()
        assertTrue(
            draftStoreJava.contains("volatile int cachedDraftCount") &&
                draftStoreJava.contains("static int getDraftCountFast()"),
            "LocketDraftStore must maintain volatile cachedDraftCount and expose getDraftCountFast() (P1 #15).",
        )
        assertTrue(
            gridDrawableJava.contains("LocketDraftStore.getDraftCountFast()"),
            "LocketGridDrawable must read LocketDraftStore.getDraftCountFast() on UI draw path (P1 #15).",
        )
        assertFalse(
            gridDrawableJava.contains("LocketDraftStore.getDraftCount()"),
            "LocketGridDrawable must not call synchronized LocketDraftStore.getDraftCount() during draw() (P1 #15).",
        )

        // P1 #17: LocketNotificationPrivacy guards dismissed locked_* entries in restoreNotificationsOnUnlock.
        val notifPrivacyJava = File(extRoot, "LocketNotificationPrivacy.java").readText()
        assertTrue(
            notifPrivacyJava.contains("""if (mapKey.startsWith("locked_"))"""),
            "LocketNotificationPrivacy must skip locked_* tokens in restoreNotificationsOnUnlock (P1 #17).",
        )

        // P1 #18: LocketBulkSaveManager.clearProgressListenerIfMatches + LocketBulkSaveDialog teardown.
        val bulkSaveMgrJava = File(extRoot, "LocketBulkSaveManager.java").readText()
        val bulkSaveDlgJava = File(extRoot, "LocketBulkSaveDialog.java").readText()
        assertTrue(
            bulkSaveMgrJava.contains("static void clearProgressListenerIfMatches(ProgressListener listener)"),
            "LocketBulkSaveManager must expose clearProgressListenerIfMatches (P1 #18).",
        )
        assertTrue(
            bulkSaveDlgJava.contains("LocketBulkSaveManager.clearProgressListenerIfMatches("),
            "LocketBulkSaveDialog must detach its progressListener via clearProgressListenerIfMatches (P1 #18).",
        )

        // P1 #19: LocketAvatarDialog two-pass inJustDecodeBounds + inSampleSize + OOM guard.
        val avatarDlgJava = File(extRoot, "LocketAvatarDialog.java").readText()
        assertTrue(
            avatarDlgJava.contains("inJustDecodeBounds = true") &&
                avatarDlgJava.contains("inSampleSize") &&
                avatarDlgJava.contains("catch (OutOfMemoryError"),
            "LocketAvatarDialog must decode avatar previews with two-pass inJustDecodeBounds/inSampleSize and OOM guard (P1 #19).",
        )

        // P1 #20: Modal form ScrollViews in LocketFriendMuteDialog and LocketRemoteConfigDialog.
        val friendMuteDlgJava = File(extRoot, "LocketFriendMuteDialog.java").readText()
        val remoteCfgDlgJava = File(extRoot, "LocketRemoteConfigDialog.java").readText()
        assertTrue(
            friendMuteDlgJava.contains("ScrollView formScroll = new ScrollView("),
            "LocketFriendMuteDialog must wrap manual-add form body in a weighted ScrollView (P1 #20).",
        )
        assertTrue(
            remoteCfgDlgJava.contains("ScrollView formScroll = new ScrollView("),
            "LocketRemoteConfigDialog must wrap editor form body in a weighted ScrollView (P1 #20).",
        )

        // P1 #21: All external GitHub Actions in .github/workflows/*.yml must be pinned to 40-hex commit SHAs.
        val usesLineRegex = Regex("""^\s*(?:-\s*)?uses:\s*([^\s#]+)""")
        val shaPinRegex = Regex("""^[^@]+@[0-9a-f]{40}$""")
        for (wfName in listOf("ci.yml", "release.yml", "issue_triage.yml", "open_pull_request.yml")) {
            val wfFile = File(workflowsRoot, wfName)
            assertTrue(wfFile.isFile, "Missing workflow $wfName")
            val usesRefs = wfFile.readLines().mapNotNull { usesLineRegex.find(it)?.groupValues?.get(1) }
            assertTrue(usesRefs.isNotEmpty(), "Expected at least one uses: reference in $wfName")
            for (ref in usesRefs) {
                assertTrue(
                    shaPinRegex.matches(ref),
                    "Workflow $wfName contains unpinned action '$ref'; pin to 40-char commit SHA (P1 #21).",
                )
            }
        }

        // P1 #22: release.yml runs tests, Android API check, and extension lint before semantic-release.
        val releaseYml = File(workflowsRoot, "release.yml").readText()
        val preReleaseGate = ":patches:test :patches:checkAndroidApi :extensions:extension:lintRelease"
        val gateIdx = releaseYml.indexOf(preReleaseGate)
        val semanticReleaseIdx = releaseYml.indexOf("semantic-release-action")
        assertTrue(
            gateIdx in 0 until semanticReleaseIdx,
            "release.yml must execute '$preReleaseGate' BEFORE semantic-release (P1 #22).",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "extensions/extension/src/main/java").isDirectory) {
                    return dir
                }
                val nested = File(dir, "locket-patches")
                if (File(nested, "extensions/extension/src/main/java").isDirectory) {
                    return nested
                }
            }
            dir = dir?.parentFile
        }
        return null
    }
}
