// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoPlaybackControlPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for VideoPlaybackControlPatch (audio-bleed fix + silent-video mute hiding)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VideoPlaybackControlPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and options are configured properly`() {
        assertEquals("Video autoplay & data saver", videoPlaybackControlPatch.name)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, videoPlaybackControlPatch.category)
        assertTrue(videoPlaybackControlPatch.default)
        assertEquals("com.locket.Locket", videoPlaybackControlPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in videoPlaybackControlPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in videoPlaybackControlPatch.dependencies)

        assertEquals(setOf("autoplayMode", "startMuted"), videoPlaybackControlPatch.options.keys)

        val autoplayOpt = videoPlaybackControlPatch.options["autoplayMode"] as Option<String>
        assertEquals("always", autoplayOpt.default)
        assertEquals(setOf("always", "wifi_only", "off"), autoplayOpt.values?.values?.toSet())
        assertTrue(autoplayOpt.validator(autoplayOpt, "always"))
        assertTrue(autoplayOpt.validator(autoplayOpt, "wifi_only"))
        assertTrue(autoplayOpt.validator(autoplayOpt, "off"))
        assertFalse(autoplayOpt.validator(autoplayOpt, "cellular"))
        assertFalse(autoplayOpt.validator(autoplayOpt, ""))

        val startMutedOpt = videoPlaybackControlPatch.options["startMuted"] as Option<Boolean>
        assertEquals(false, startMutedOpt.default)
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature and LocketPatchOption registry`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("video_playback_control", PatchFeatureId.VIDEO_PLAYBACK_CONTROL)
        assertEquals("video_autoplay_mode", PatchOptionId.VIDEO_AUTOPLAY_MODE)
        assertEquals("video_start_muted", PatchOptionId.VIDEO_START_MUTED)

        assertTrue(featureJava.contains("VIDEO_PLAYBACK_CONTROL("))
        assertTrue(featureJava.contains("\"video_playback_control\""))
        assertTrue(featureJava.contains("\"lp_video_playback_control\""))
        assertTrue(featureJava.contains("\"videoPlaybackEnabled\""))
        assertTrue(featureJava.contains("\"Video autoplay & data saver\""))

        assertTrue(optionJava.contains("VIDEO_AUTOPLAY_MODE("))
        assertTrue(optionJava.contains("\"video_autoplay_mode\""))
        assertTrue(optionJava.contains("\"lp_opt_video_autoplay_mode\""))
        assertTrue(optionJava.contains("\"autoPlay\""))

        assertTrue(optionJava.contains("VIDEO_START_MUTED("))
        assertTrue(optionJava.contains("\"video_start_muted\""))
        assertTrue(optionJava.contains("\"lp_opt_video_start_muted\""))
        assertTrue(optionJava.contains("\"VOLUME_MUTED\""))
    }

    @Test
    fun `VideoPlaybackControl fixes HistoryCell audio bleed in-place and hides mute icon on silent videos`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()
        val stockDoc = HbcDocument.parse(rawBundle)

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.VideoPlaybackControl(
                    configKey = "videoPlaybackEnabled",
                    autoplayModeValueKey = "autoPlay",
                    startMutedValueKey = "VOLUME_MUTED",
                    cellularValueKey = "cellular",
                ),
            ),
        )
        assertValidSha1Footer(result.bytes)

        val vpSites = result.appliedSites.filter { it.label.startsWith("VideoPlaybackControl(") }
        val vpSuffixes = vpSites.map { it.label.substringAfterLast(':') }.toSet()
        assertEquals(
            setOf(
                "HistoryCell",
                "useCatchUpPrefetch",
                "VideoMoment",
                "focusEffect",
                "cacheVideoAsync",
                "onTouchStart",
                "onTouchEnd",
                "onPressMute",
                "onLoad",
                "RewindVideoCard",
            ),
            vpSuffixes,
            "Expected all 10 VideoPlaybackControl sites (including HistoryCell, onPressMute, and onLoad).",
        )

        val patchedDoc = HbcDocument.parse(result.bytes)

        // 1. Item 5A + M6: HistoryCell (fn#51707) guards shouldVideoPlay behind RNFBConfigModule["videoPlaybackEnabled"]
        //    via a JmpLong trampoline while preserving exact frameSize == 59 (CallBuiltin) and redirecting +0909 -> +0939!
        val historyCellSite = vpSites.single { it.label.endsWith(":HistoryCell") }
        val stockHcMeta = stockDoc.readFunctionMeta(historyCellSite.functionIndex)
        val patchedHcMeta = patchedDoc.readFunctionMeta(historyCellSite.functionIndex)
        assertEquals(59, stockHcMeta.frameSize, "Expected stock HistoryCell frameSize == 59.")
        assertEquals(stockHcMeta.frameSize, patchedHcMeta.frameSize, "HistoryCell frameSize must stay 59 (CallBuiltin).")
        assertTrue(patchedHcMeta.codeSize > stockHcMeta.codeSize, "HistoryCell must relocate with guarded RNFBConfig trampoline (M6).")

        val hcCode = patchedDoc.copySlice(patchedHcMeta.codeOffset, patchedHcMeta.codeSize)
        val hcGuardSids = patchedDoc.resolveStringIds(setOf("RNFBConfigModule", "videoPlaybackEnabled"))
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                hcCode,
                listOf(hcGuardSids.getValue("RNFBConfigModule"), hcGuardSids.getValue("videoPlaybackEnabled")),
            ),
            "HistoryCell must guard video focus check on RNFBConfigModule['videoPlaybackEnabled'] (M6).",
        )
        // Verify a preceding jump still lands directly on an OP_JMP_LONG trampoline (redirected +0909 -> +0939)!
        var foundJumpToTrampoline = false
        var pos = 0
        while (pos < hcCode.size) {
            val jmp = HbcDecoder.decodeJump(hcCode, pos, hcCode.size)
            if (jmp != null && jmp.targetRelPc in 0 until hcCode.size && hcCode[jmp.targetRelPc] == HbcOpcodes.OP_JMP_LONG) {
                foundJumpToTrampoline = true
                break
            }
            pos += HbcOpcodes.stepInstruction(hcCode, pos, hcCode.size)
        }
        assertTrue(foundJumpToTrampoline, "Preceding JmpFalse (+0909 -> +0939) must land on inserted JmpLong trampoline (M6).")

        // 2. Item 5B + Mute Fix: VideoMoment (envSize == 23, TouchableOpacity speakerBadge + collapsable=false catcher),
        //    onPressMute (fn#33307), onLoad (paramCount == 2), onTouchEnd, and repurposed "audioTracks" string.
        val vmSite = vpSites.single { it.label.endsWith(":VideoMoment") }
        val onLoadSite = vpSites.single { it.label.endsWith(":onLoad") }
        val onTouchEndSite = vpSites.single { it.label.endsWith(":onTouchEnd") }
        val onPressMuteSite = vpSites.single { it.label.endsWith(":onPressMute") }
        val patchedVmMeta = patchedDoc.readFunctionMeta(vmSite.functionIndex)
        val patchedOnLoadMeta = patchedDoc.readFunctionMeta(onLoadSite.functionIndex)
        val patchedTouchEndMeta = patchedDoc.readFunctionMeta(onTouchEndSite.functionIndex)
        val patchedMutePressMeta = patchedDoc.readFunctionMeta(onPressMuteSite.functionIndex)
        assertEquals(23, patchedVmMeta.envSize, "VideoMoment envSize must expand to 23 for hasAudioUrl/setHasAudioUrl.")
        assertEquals(2, patchedOnLoadMeta.paramCount, "onLoad closure must be relocated with paramCount == 2 to read event e.")
        assertTrue(patchedTouchEndMeta.codeSize > 0, "onTouchEnd closure must be patched.")
        assertTrue(patchedMutePressMeta.codeSize > 0, "onPressMute closure must be patched.")
        val vmCode = patchedDoc.copySlice(patchedVmMeta.codeOffset, patchedVmMeta.codeSize)
        val vmSids = patchedDoc.resolveStringIds(setOf("TouchableOpacity", "collapsable", "activeOpacity", "hitSlop", "onPress"))
        assertTrue(
            HbcDecoder.containsAllStringRefs(vmCode, vmSids.values.toList()),
            "VideoMoment must emit collapsable=false touch catcher and TouchableOpacity speakerBadge with onPress/hitSlop/activeOpacity.",
        )
        val audioTracksId = patchedDoc.resolveStringIds(setOf("audioTracks"))["audioTracks"]
        assertTrue(audioTracksId != null && audioTracksId >= 0, "Repurposed 'audioTracks' string must resolve in patched bundle.")

        // Every patched function must pass full HbcValidator verification (including exception handlers).
        for (site in result.appliedSites.distinctBy { it.functionIndex }) {
            val meta = patchedDoc.readFunctionMeta(site.functionIndex)
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(patchedDoc, meta)
            HbcValidator.validateFunction(patchedDoc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }
    }

    @Test
    fun `VideoPlaybackControl audioTracks and FixHistoryReactionPayload from_memory coexist in both FWD and REV`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val vp = HermesMutation.VideoPlaybackControl()
        val fixRx = HermesMutation.FixHistoryReactionPayload()

        for (batch in listOf(listOf(vp, fixRx), listOf(fixRx, vp))) {
            val res = HermesPatcher.patch(rawBundle, batch)
            assertValidSha1Footer(res.bytes)
            val doc = HbcDocument.parse(res.bytes)
            val resolved = doc.resolveStringIds(setOf("audioTracks", "from_memory"))
            val audioTracksId = checkNotNull(resolved["audioTracks"]) { "Missing repurposed 'audioTracks' string." }
            val fromMemoryId = checkNotNull(resolved["from_memory"]) { "Missing repurposed 'from_memory' string." }
            assertNotEquals(
                audioTracksId,
                fromMemoryId,
                "'audioTracks' and 'from_memory' must occupy disjoint repurposed string table slots.",
            )
            for (site in res.appliedSites.distinctBy { it.functionIndex }) {
                val meta = doc.readFunctionMeta(site.functionIndex)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
            }
        }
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
