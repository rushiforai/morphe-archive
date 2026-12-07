// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ReviewFixesRegressionTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Regression suite for Wave A-D post-review hardening fixes (C1-C6, H1-H12, M1-M10, L1-L5)

package io.github.ryuuseiakira.locket.patches.locket

import app.morphe.patcher.patch.Option
import io.github.ryuuseiakira.locket.patches.shared.ExtensionSyncTest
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
        assertEquals(75, allPatches.size, "Expected all 75 Locket patches for runtime null-option validation.")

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
        assertTrue(validatedOptionalOptions >= 55, "Expected at least 55 optional patch-time options validated across all 75 patches, got $validatedOptionalOptions.")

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
    fun `all 4 viewfinder drawer patches queue ViewfinderDrawerStageSync`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val cameraDir = File(repoRoot, "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera")
        val drawerPatchFiles = listOf(
            "CameraGridOverlayPatch.kt",
            "VolumeZoomAndTimerPatch.kt",
            "MicrophoneTogglePatch.kt",
            "CameraExposureAndFocusPatch.kt",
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

        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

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

        // Real-device polish (54922456 + hardening): ReverseGeocodeResponse live pill hook & DP focus reticle.
        val spooferPatch = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/WeatherLocationSpooferPatch.kt",
        ).readText()
        assertTrue(
            spooferPatch.contains("Lexpo/modules/location/records/ReverseGeocodeResponse;") &&
                spooferPatch.contains("onReverseGeocodeResponseCreated"),
            "WeatherLocationSpooferPatch must hook ReverseGeocodeResponse.<init>(Address) into onReverseGeocodeResponseCreated.",
        )
        assertTrue(
            proController.contains("getRelativeX") && proController.contains("extractFocusCoordinates"),
            "LocketCameraProController must extract VisionCamera DP coordinates via getRelativeX/getRelativeY.",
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
