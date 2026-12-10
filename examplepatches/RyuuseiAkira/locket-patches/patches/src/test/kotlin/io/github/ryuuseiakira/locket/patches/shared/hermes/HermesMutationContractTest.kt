// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HermesMutationContractTest.kt
// Kotlin / JUnit 5 contract tests for polymorphic HermesMutation self-describing dispatch

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import java.lang.reflect.Modifier
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HermesMutationContractTest {

    private val repeatableTypes: Set<KClass<out HermesMutation>> = setOf(
        HermesMutation.RemoteConfigReturnConst::class,
        HermesMutation.FunctionEarlyReturn::class,
        HermesMutation.GeneratorEarlyReturn::class,
        HermesMutation.ForceEntryJumpTrue::class,
        HermesMutation.GuardWithRNFBConfig::class,
        HermesMutation.GuardIntWithRNFBConfig::class,
        HermesMutation.GuardDoubleWithRNFBConfig::class,
    )

    private fun sampleMutations(): List<HermesMutation> = listOf(
        HermesMutation.RemoteConfigReturnConst("fnA", "getBoolean", "cfg_key", HbcOpcodes.OP_LOAD_CONST_TRUE),
        HermesMutation.FunctionEarlyReturn("fnB", byteArrayOf(HbcOpcodes.OP_LOAD_CONST_TRUE, 0, HbcOpcodes.OP_RET, 0)),
        HermesMutation.GeneratorEarlyReturn("fnC", listOf("req_str"), HbcOpcodes.OP_LOAD_CONST_FALSE),
        HermesMutation.ForceEntryJumpTrue("fnE"),
        HermesMutation.EnableCameraRollVideoUpload(),
        HermesMutation.GuardWithRNFBConfig("fnF", "cfg_bool", HbcOpcodes.OP_LOAD_CONST_TRUE),
        HermesMutation.GuardIntWithRNFBConfig("fnG", "cfg_int", 42),
        HermesMutation.GuardDoubleWithRNFBConfig("fnH", "cfg_dbl", 3.14),
        HermesMutation.UpgradeCameraQualityAndVideoConfig(),
        HermesMutation.UnlockAllCaptionOverlays(),
        HermesMutation.UnlockMomentSavingAndSharing(),
        HermesMutation.GuardChatReadReceipts(),
        HermesMutation.GhostMomentManualView(),
        HermesMutation.GhostReactWithoutViewing(),
        HermesMutation.UnlockUnsendAndDelete(),
        HermesMutation.UnlockUnlimitedCaptions(),
        HermesMutation.UnlockQrCode(),
        HermesMutation.CustomQuickReactions(emojiCodePoints = listOf(intArrayOf(0x1F525))),
        HermesMutation.UnlockCatchUpPreview(),
        HermesMutation.UnmirrorFrontCameraSelfie(),
        HermesMutation.FixHistoryReactionPayload(),
        HermesMutation.InjectSettingsRowInAccountManagementSheet(),
        HermesMutation.ForceGoldAvatarRing(),
        HermesMutation.ForceSelfGoldBadge(),
        HermesMutation.BypassCaptureMethodTakePhoto(),
        HermesMutation.GuardInitialCameraFacing(),
        HermesMutation.ReturnTrueFromAsyncCaptureOverrides,
        HermesMutation.FilterSnapshotFallbackCatch(),
        HermesMutation.ZoomTapStops(),
        HermesMutation.ExactTimestamps(),
        HermesMutation.AntiUnsend(),
        HermesMutation.CopyText(),
        HermesMutation.CleanDmCopy(),
        HermesMutation.HideSettingsInviteBanner(),
        HermesMutation.FullResAvatarSave,
        HermesMutation.VolumeZoomAndTimer(),
        HermesMutation.StreakNudgeSilencer(),
        HermesMutation.CommandChannel,
        HermesMutation.AppChatLock,
        HermesMutation.DefaultStartTab(),
        HermesMutation.SelfieScreenFlash(),
        HermesMutation.AlwaysOnTorch(),
        HermesMutation.FriendDirectorySync,
        HermesMutation.LocalFriendMute(),
        HermesMutation.BulkSaveMoments,
        HermesMutation.ChatExport,
        HermesMutation.VideoPlaybackControl(),
        HermesMutation.ViewfinderDrawerStageSync,
        HermesMutation.UnlockMonthlyRewind247(),
        HermesMutation.ShowUsernamesInFriendLists,
        HermesMutation.CapCameraPhotoResolution,
        HermesMutation.FasterPhotoFallback(),
        HermesMutation.KeepDeletedLockets(),
        HermesMutation.InjectCaptionsPickerShortcuts,
        HermesMutation.LiveReloadCaptionOverlays,
        HermesMutation.KeepHolidayCaptions(),
        HermesMutation.ReplaceGoldAccentColor("#FF2D65"),
        HermesMutation.ShowEmailLogin(),
        HermesMutation.AlwaysShowZoomButton(),
        HermesMutation.SpoofMusicCaption(),
        HermesMutation.SpoofZodiacSeason(),
        HermesMutation.HomeDraftsBridge,
        HermesMutation.MomentDrafts(),
        HermesMutation.CoverScreenLayout(),
        HermesMutation.KeepReactionAnimations,
        HermesMutation.UnlockGroupsAndRollcall(),
        HermesMutation.RememberRecipients(),
        HermesMutation.ConfirmBeforeSend(),
        HermesMutation.DoubleTapQuickReact(),
        HermesMutation.HistorySearchFilter(),
        HermesMutation.BookmarksVault(),
    )

    @Test
    fun `sample list covers every concrete HermesMutation subtype`() {
        val concreteSubtypes = HermesMutation::class.java.declaredClasses
            .filter { HermesMutation::class.java.isAssignableFrom(it) && !Modifier.isAbstract(it.modifiers) }
            .map { it.kotlin }
            .toSet()
        val sampledTypes = sampleMutations().map { it::class }.toSet()
        assertEquals(
            concreteSubtypes,
            sampledTypes,
            "HermesMutationContractTest.sampleMutations() must cover every concrete HermesMutation subtype.",
        )
    }

    @Test
    fun `every HermesMutation subtype reports non-empty required strings and valid wanted function name IDs`() {
        for (mutation in sampleMutations()) {
            val required = LinkedHashSet<String>()
            mutation.collectRequiredStrings(required)
            assertTrue(
                required.isNotEmpty(),
                "${mutation::class.simpleName}.collectRequiredStrings() must not be empty.",
            )

            // Build a complete stringId map for every string required by this mutation and verify
            // collectWantedFunctionNameIds succeeds without missing-key exceptions.
            val fakeStringIds = required.withIndex().associate { (idx, s) -> s to (idx + 1) }
            val wanted = LinkedHashSet<Int>()
            mutation.collectWantedFunctionNameIds(fakeStringIds, wanted)
            if (mutation is HermesMutation.ReplaceGoldAccentColor || mutation is HermesMutation.KeepDeletedLockets) {
                assertTrue(
                    wanted.isEmpty(),
                    "${mutation::class.simpleName} should not require indexed function names from its own required strings.",
                )
            } else {
                assertTrue(
                    wanted.isNotEmpty(),
                    "${mutation::class.simpleName}.collectWantedFunctionNameIds() must add at least one function name ID.",
                )
            }
        }
    }

    @Test
    fun `CommandChannel declares optional live-overlay and header strings beyond base optional strings`() {
        val base = HermesMutation.BulkSaveMoments.optionalStrings
        assertTrue("__turboModuleProxy" in base)
        assertTrue("nativeModuleProxy" in base)
        assertTrue("getConstants" in base)

        val cmdOpt = HermesMutation.CommandChannel.optionalStrings
        assertTrue(cmdOpt.containsAll(base))
        for (extra in listOf("overlays", "overlay_items", "overlayItems", "header", "layoutState")) {
            assertTrue(extra in cmdOpt, "CommandChannel.optionalStrings must include $extra")
            assertTrue(extra !in base, "Base optionalStrings must not include CommandChannel-only string $extra")
        }
    }

    @Test
    fun `singletonKey is null only for the 7 repeatable mutations and non-null for every singleton`() {
        val requiredSingletons = setOf(
            HermesMutation.CommandChannel::class,
            HermesMutation.FriendDirectorySync::class,
            HermesMutation.ViewfinderDrawerStageSync::class,
            HermesMutation.InjectCaptionsPickerShortcuts::class,
            HermesMutation.LiveReloadCaptionOverlays::class,
            HermesMutation.HomeDraftsBridge::class,
        )

        for (mutation in sampleMutations()) {
            if (mutation::class in repeatableTypes) {
                assertNull(
                    mutation.singletonKey,
                    "${mutation::class.simpleName} is repeatable and must have null singletonKey.",
                )
            } else {
                val key = assertNotNull(
                    mutation.singletonKey,
                    "${mutation::class.simpleName} is a singleton and must declare a non-null singletonKey.",
                )
                assertEquals(mutation::class, key)
            }
        }

        for (cls in requiredSingletons) {
            assertTrue(cls !in repeatableTypes, "${cls.simpleName} must be a singleton")
        }
    }

    @Test
    fun `polymorphic apply works directly on a synthetic HbcDocument`() {
        val replacement = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_TRUE, 0x00, HbcOpcodes.OP_RET, 0x00)
        val bundle = HbcTestFixtures.buildBundle(
            strings = listOf("targetFn"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_FALSE, 0x00, HbcOpcodes.OP_RET, 0x00),
                ),
            ),
        )
        val doc = HbcDocument.parse(bundle)
        val mutation = HermesMutation.FunctionEarlyReturn("targetFn", replacement)
        val required = LinkedHashSet<String>()
        mutation.collectRequiredStrings(required)
        val stringIds = doc.resolveStringIds(required)
        val wanted = LinkedHashSet<Int>()
        mutation.collectWantedFunctionNameIds(stringIds, wanted)
        doc.indexWantedFunctions(wanted)

        val sites = mutation.apply(doc, stringIds)
        assertEquals(1, sites.size)
        assertEquals(0, sites.single().functionIndex)
        val meta = doc.readFunctionMeta(0)
        assertContentEquals(replacement, doc.copySlice(meta.codeOffset, meta.codeSize))
    }

    @Test
    fun `queueing duplicate singletons in patchTagged applies each singleton exactly once on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val singletons = listOf(
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.ViewfinderDrawerStageSync,
            HermesMutation.InjectCaptionsPickerShortcuts,
            HermesMutation.LiveReloadCaptionOverlays,
            HermesMutation.HomeDraftsBridge,
        )

        val onceEntries = singletons.mapIndexed { idx, m -> TaggedMutation("Once$idx", m) }
        val dupEntries = singletons.flatMapIndexed { idx, m ->
            listOf(TaggedMutation("First$idx", m), TaggedMutation("Dup$idx", m))
        }

        val onceResult = HermesPatcher.patchTagged(rawBundle, onceEntries)
        val dupResult = HermesPatcher.patchTagged(rawBundle, dupEntries)

        assertEquals(
            onceResult.appliedSites,
            dupResult.appliedSites,
            "Duplicate singleton entries must produce identical appliedSites.",
        )
        assertContentEquals(
            onceResult.bytes,
            dupResult.bytes,
            "Duplicate singleton entries must produce byte-identical output.",
        )
        validatePatchedBundle(rawBundle, dupResult)

        // Conflicting singleton configs must still be rejected.
        val err = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patchTagged(
                rawBundle,
                listOf(
                    TaggedMutation("A", HermesMutation.KeepHolidayCaptions(configKey = "isItemEnabled")),
                    TaggedMutation("B", HermesMutation.KeepHolidayCaptions(configKey = "startDate")),
                ),
            )
        }
        assertTrue(
            err.message.orEmpty().contains("Conflicting singleton"),
            "Expected conflicting singleton error, got: ${err.message}",
        )
    }

    @Test
    fun `FWD and REV multi-mutation batch on real bundle validates cleanly with zero new strings`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val batch = listOf(
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.ViewfinderDrawerStageSync,
            HermesMutation.InjectCaptionsPickerShortcuts,
            HermesMutation.LiveReloadCaptionOverlays,
            HermesMutation.KeepReactionAnimations,
            HermesMutation.UnlockGroupsAndRollcall(),
            HermesMutation.CoverScreenLayout(),
            HermesMutation.HomeDraftsBridge,
            HermesMutation.MomentDrafts(),
            HermesMutation.GuardIntWithRNFBConfig(
                "androidHistoryManagerV4PageSize",
                "android_history_manager_v4_page_size",
                72,
                listOf("android_history_manager_v4_page_size"),
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                "androidFriendsCacheThresholdMs",
                "android_history_manager_v4_page_size",
                604_800_000.0,
                listOf("android_friends_cache_threshold_ms"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                "androidHistoryCacheIgnoreReachedEnd",
                "android_history_manager_v4_page_size",
                HbcOpcodes.OP_LOAD_CONST_TRUE,
                listOf("android_history_cache_ignore_reached_end"),
            ),
        )

        val fwd = HermesPatcher.patch(rawBundle, batch)
        val rev = HermesPatcher.patch(rawBundle, batch.reversed())

        validatePatchedBundle(rawBundle, fwd)
        validatePatchedBundle(rawBundle, rev)
        assertEquals(fwd.appliedSites.size, rev.appliedSites.size)
        assertEquals(
            fwd.appliedSites.map { it.functionIndex }.toSet(),
            rev.appliedSites.map { it.functionIndex }.toSet(),
            "FWD and REV batches must patch the exact same set of functions.",
        )

        // CoverScreenLayout alone must leave every Home function with 0 bytes modified and 0 new strings.
        val coverOnly = HermesPatcher.patch(rawBundle, HermesMutation.CoverScreenLayout())
        validatePatchedBundle(rawBundle, coverOnly)
        val origDoc = HbcDocument.parse(rawBundle)
        val coverDoc = HbcDocument.parse(coverOnly.bytes)
        val homeId = origDoc.resolveStringIds(setOf("Home")).getValue("Home")
        origDoc.indexWantedFunctions(setOf(homeId))
        val homeFns = origDoc.functionsNamed(homeId)
        assertTrue(homeFns.isNotEmpty(), "Expected Home functions in real bundle.")
        for (origMeta in homeFns) {
            val coverMeta = coverDoc.readFunctionMeta(origMeta.index)
            assertContentEquals(
                origDoc.copySlice(origMeta.codeOffset, origMeta.codeSize),
                coverDoc.copySlice(coverMeta.codeOffset, coverMeta.codeSize),
                "CoverScreenLayout must leave Home fn#${origMeta.index} unmodified.",
            )
        }
    }

    private fun validatePatchedBundle(rawBundle: ByteArray, result: BatchPatchResult) {
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
        val origDoc = HbcDocument.parse(rawBundle)
        val patchedDoc = HbcDocument.parse(result.bytes)
        assertEquals(
            origDoc.stringCount,
            patchedDoc.stringCount,
            "Patching must not add any new HBC strings.",
        )
        for (fnIdx in result.appliedSites.map { it.functionIndex }.distinct()) {
            val meta = patchedDoc.readFunctionMeta(fnIdx)
            if (!meta.overflowed) {
                assertTrue(
                    meta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                    "Small-header fn#$fnIdx exceeded MAX_SMALL_FRAME_SIZE: ${meta.frameSize}",
                )
            }
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(patchedDoc, meta)
            HbcValidator.validateFunction(
                doc = patchedDoc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = exc,
            )
        }
    }
}
