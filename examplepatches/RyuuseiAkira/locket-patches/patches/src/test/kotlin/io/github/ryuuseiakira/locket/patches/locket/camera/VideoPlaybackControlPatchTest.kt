// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoPlaybackControlPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for VideoPlaybackControlPatch (audio-bleed fix + silent-video mute hiding)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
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

        val expectedDesc = checkNotNull(videoPlaybackControlPatch.description)
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchesListJson = File(repoRoot, "patches-list.json").readText()
        val entryMatch = Regex(
            """"name"\s*:\s*"Video autoplay & data saver"\s*,\s*"description"\s*:\s*"((?:\\.|[^"\\])*)"""",
        ).find(patchesListJson)
        assertTrue(entryMatch != null, "Expected 'Video autoplay & data saver' entry in patches-list.json.")
        assertEquals(
            expectedDesc,
            entryMatch.groupValues[1],
            "patches-list.json description for 'Video autoplay & data saver' must match VideoPlaybackControlPatch.kt verbatim.",
        )

        val patchesMd = File(repoRoot, "PATCHES.md").readText()
        val mdRowMatch = Regex(
            """(?m)^\|\s*\*\*Video autoplay (?:&|&amp;) data saver\*\*\s*\|\s*([^\r\n|<]+?)(?:<br>|\s*\|)""",
        ).find(patchesMd)
        assertTrue(mdRowMatch != null, "Expected '**Video autoplay & data saver**' row in PATCHES.md.")
        assertEquals(
            expectedDesc,
            mdRowMatch.groupValues[1].trim().replace("&amp;", "&"),
            "PATCHES.md row for 'Video autoplay & data saver' must match VideoPlaybackControlPatch.kt verbatim.",
        )
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature and LocketPatchOption registry`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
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
        val rawBundle = HbcTestFixtures.requireRealBundle()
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

        // 3. Unified translucent overlay style & badge corner layout:
        //    - Paused Play badge: left: 16, bottom: 16, bg rgba(0, 0, 0, 0.25), border rgba(255, 255, 255, 0.2)
        //    - Speaker Mute TouchableOpacity: right: 16, bottom: 16, bg rgba(0, 0, 0, 0.25), border rgba(255, 255, 255, 0.2)
        val styleTargets = setOf(
            "rgba(0, 0, 0, 0.25)",
            "rgba(255, 255, 255, 0.2)",
            "rgba(0, 0, 0, 0.6)",
            "TouchableOpacity",
            "left",
            "bottom",
            "right",
            "top",
            "backgroundColor",
            "borderColor",
            "borderRadius",
        )
        val styleSids = patchedDoc.resolveStringIds(styleTargets)
        val overlayBgId = checkNotNull(styleSids["rgba(0, 0, 0, 0.25)"]) { "Missing 'rgba(0, 0, 0, 0.25)' string." }
        val overlayBorderId = checkNotNull(styleSids["rgba(255, 255, 255, 0.2)"]) { "Missing 'rgba(255, 255, 255, 0.2)' string." }
        val oldBgId = styleSids["rgba(0, 0, 0, 0.6)"]
        val touchableOpacityId = checkNotNull(styleSids["TouchableOpacity"])
        val leftId = checkNotNull(styleSids["left"])
        val bottomId = checkNotNull(styleSids["bottom"])
        val rightId = checkNotNull(styleSids["right"])
        val topId = checkNotNull(styleSids["top"])
        val bgColorId = checkNotNull(styleSids["backgroundColor"])
        val borderColorId = checkNotNull(styleSids["borderColor"])
        val borderRadiusId = checkNotNull(styleSids["borderRadius"])

        var hasOverlayBgLoad = false
        var hasOverlayBorderLoad = false
        var hasOldBgLoad = false
        val regIntConst = IntArray(256) { -1 }
        val regStrConst = IntArray(256) { -1 }
        val activeObjProps = HashMap<Int, MutableMap<Int, Pair<Int, Int>>>()
        data class BadgeStyleInfo(val startPc: Int, val props: Map<Int, Pair<Int, Int>>)
        val badgeStyles = ArrayList<BadgeStyleInfo>()
        val activeObjStart = IntArray(256) { -1 }
        val touchableGetByIdPcs = ArrayList<Int>()

        var vmPos = 0
        while (vmPos < vmCode.size) {
            if (HbcDecoder.matchLoadConstString(vmCode, vmPos, overlayBgId) != null) hasOverlayBgLoad = true
            if (HbcDecoder.matchLoadConstString(vmCode, vmPos, overlayBorderId) != null) hasOverlayBorderLoad = true
            if (oldBgId != null && HbcDecoder.matchLoadConstString(vmCode, vmPos, oldBgId) != null) hasOldBgLoad = true

            val op = vmCode[vmPos]
            when (op) {
                HbcOpcodes.OP_LOAD_CONST_ZERO -> {
                    val reg = vmCode[vmPos + 1].toInt() and 0xff
                    regIntConst[reg] = 0
                    regStrConst[reg] = -1
                }
                HbcOpcodes.OP_LOAD_CONST_UINT8 -> {
                    val reg = vmCode[vmPos + 1].toInt() and 0xff
                    regIntConst[reg] = vmCode[vmPos + 2].toInt() and 0xff
                    regStrConst[reg] = -1
                }
                HbcOpcodes.OP_LOAD_CONST_STRING -> {
                    val reg = vmCode[vmPos + 1].toInt() and 0xff
                    regStrConst[reg] = HbcOpcodes.readU16Le(vmCode, vmPos + 2)
                    regIntConst[reg] = -1
                }
                HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX -> {
                    val reg = vmCode[vmPos + 1].toInt() and 0xff
                    regStrConst[reg] = HbcOpcodes.readU32Le(vmCode, vmPos + 2).toInt()
                    regIntConst[reg] = -1
                }
                HbcOpcodes.OP_NEW_OBJECT -> {
                    val reg = vmCode[vmPos + 1].toInt() and 0xff
                    activeObjProps.remove(reg)?.let { props ->
                        if (borderColorId in props && bgColorId in props && borderRadiusId in props) {
                            badgeStyles.add(BadgeStyleInfo(activeObjStart[reg], props))
                        }
                    }
                    activeObjProps[reg] = LinkedHashMap()
                    activeObjStart[reg] = vmPos
                }
                else -> {
                    val put = HbcDecoder.decodePutNewOwnById(vmCode, vmPos)
                    if (put != null) {
                        activeObjProps[put.objReg]?.put(put.stringId, regIntConst[put.valReg] to regStrConst[put.valReg])
                    }
                    val get = HbcDecoder.decodeGetById(vmCode, vmPos)
                    if (get != null && get.stringId == touchableOpacityId) {
                        touchableGetByIdPcs.add(vmPos)
                    }
                }
            }
            vmPos += HbcOpcodes.stepInstruction(vmCode, vmPos, vmCode.size)
        }
        for ((reg, props) in activeObjProps) {
            if (borderColorId in props && bgColorId in props && borderRadiusId in props) {
                badgeStyles.add(BadgeStyleInfo(activeObjStart[reg], props))
            }
        }
        badgeStyles.sortBy { it.startPc }

        assertTrue(hasOverlayBgLoad, "VideoMoment must load 'rgba(0, 0, 0, 0.25)' via LoadConstString.")
        assertTrue(hasOverlayBorderLoad, "VideoMoment must load 'rgba(255, 255, 255, 0.2)' via LoadConstString.")
        assertFalse(hasOldBgLoad, "VideoMoment must not load deprecated 'rgba(0, 0, 0, 0.6)' background.")

        assertEquals(2, badgeStyles.size, "Expected 2 outer circular badge style objects (paused play + speaker mute).")
        val pausedStyle = badgeStyles[0].props
        assertEquals(16 to -1, pausedStyle[leftId], "Paused Play badge must anchor at left: 16.")
        assertEquals(16 to -1, pausedStyle[bottomId], "Paused Play badge must anchor at bottom: 16.")
        assertFalse(rightId in pausedStyle, "Paused Play badge must not set 'right'.")
        assertFalse(topId in pausedStyle, "Paused Play badge must not set 'top'.")
        assertEquals(-1 to overlayBgId, pausedStyle[bgColorId], "Paused Play badge must use rgba(0, 0, 0, 0.25) background.")
        assertEquals(-1 to overlayBorderId, pausedStyle[borderColorId], "Paused Play badge must use rgba(255, 255, 255, 0.2) border.")

        val speakerStyle = badgeStyles[1].props
        assertTrue(
            touchableGetByIdPcs.any { it > badgeStyles[1].startPc },
            "Speaker badge style must precede TouchableOpacity component lookup.",
        )
        assertEquals(16 to -1, speakerStyle[rightId], "Speaker Mute TouchableOpacity must anchor at right: 16.")
        assertEquals(16 to -1, speakerStyle[bottomId], "Speaker Mute TouchableOpacity must anchor at bottom: 16.")
        assertFalse(topId in speakerStyle, "Speaker Mute TouchableOpacity outer style must not set 'top'.")
        assertFalse(leftId in speakerStyle, "Speaker Mute TouchableOpacity outer style must not set 'left'.")
        assertEquals(-1 to overlayBgId, speakerStyle[bgColorId], "Speaker Mute TouchableOpacity must use rgba(0, 0, 0, 0.25) background.")
        assertEquals(-1 to overlayBorderId, speakerStyle[borderColorId], "Speaker Mute TouchableOpacity must use rgba(255, 255, 255, 0.2) border.")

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
        val rawBundle = HbcTestFixtures.requireRealBundle()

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

}
