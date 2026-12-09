// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockOverlaysPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & synthetic/real-bundle tests for UnlockOverlaysPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UnlockOverlaysPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Unlock all caption overlays", unlockOverlaysPatch.name)
        assertEquals(Constants.CATEGORY_CAPTIONS, unlockOverlaysPatch.category)
        assertTrue(unlockOverlaysPatch.default)
        assertEquals("com.locket.Locket", unlockOverlaysPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unlockOverlaysPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockOverlaysPatch.dependencies)
        assertTrue(unlockOverlaysPatch.description?.contains("Toggle in Settings: Restart") == true)
        assertEquals(
            setOf("unlockMusicCaption", "keepHolidayCaptions", "customCaptionPresets", "customPresets"),
            unlockOverlaysPatch.options.keys,
        )
        assertEquals(true, unlockOverlaysPatch.options["unlockMusicCaption"]?.default)
        assertEquals(true, unlockOverlaysPatch.options["keepHolidayCaptions"]?.default)
        assertEquals(true, unlockOverlaysPatch.options["customCaptionPresets"]?.default)
        assertEquals("", unlockOverlaysPatch.options["customPresets"]?.default)
    }

    @Test
    fun `C6 androidMusicCaptionSendEnabled is guarded once exclusively and customPresets validator rejects malformed specs`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchSrc = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockOverlaysPatch.kt",
        ).readText()
        val musicGuardMatches = Regex("""functionName\s*=\s*"androidMusicCaptionSendEnabled"""").findAll(patchSrc).toList()
        assertEquals(
            1,
            musicGuardMatches.size,
            "UnlockOverlaysPatch must guard androidMusicCaptionSendEnabled exactly once (C6).",
        )
        assertFalse(
            Regex("""functionName\s*=\s*"androidMusicCaptionSendEnabled"[^)]*configKey\s*=\s*"android_overlay_items_enabled"""", RegexOption.DOT_MATCHES_ALL)
                .containsMatchIn(patchSrc),
            "androidMusicCaptionSendEnabled must not be double-guarded under android_overlay_items_enabled (C6).",
        )
        assertTrue(isValidCustomPresetsSpec(""))
        assertTrue(isValidCustomPresetsSpec("🚀|To the moon|#0F2027|#2C5364;☕|Coffee break"))
        assertFalse(isValidCustomPresetsSpec("🚀|Bad|#ZZZZZZ|#2C5364"))
        assertFalse(isValidCustomPresetsSpec("only_one_part"))
        assertFalse(isValidCustomPresetsSpec("🚀|ThreeParts|#0F2027"))
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "extensions/extension/src/main/java").isDirectory) return dir
                val nested = File(dir, "locket-patches")
                if (File(nested, "extensions/extension/src/main/java").isDirectory) return nested
            }
            dir = dir?.parentFile
        }
        return null
    }

    @Test
    fun `LiveReloadCaptionOverlays and CommandChannel overlays branch relocate cleanly on synthetic fixture`() {
        val strings = listOf(
            "useOverlays", "", "parseOverlayItemsConfig", "overlay_items", "overlayItems",
            "overlayItemsConfig", "overlays", "setInterval", "clearInterval",
            "MainNavigator", "useNavigationContainerRef", "useAuthState", "useNavigationMode", "main_navigation",
            "active", "incrementSessionCount", "AppState", "addEventListener",
            "VolumeKeyEvent", "VolumeKeyModule", "remove", "DeviceEventEmitter", "addListener", "NativeModules",
            "type", "key", "value", "navigate", "reset", "config", "isReady",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
            "object", "string", "function", "cellular",
            "JSON", "parse", "stringify", "friends", "moments", "conversations", "chat", "commands",
            "locket", ":", "[]", "Object", "values", "slice", "length",
            "authUserId", "hiddenFriendUids", "index", "total", "uid", "items",
            "draft", "drafts", "POSTCAPTURE", "caption", "draftId", "id",
            "setTextCaption", "setMediaToUpload", "goToCaptureStage",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // fn#0: useOverlays (includes OP_CONSTRUCT to verify frameSize preservation = 22)
        val useOverlaysCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 7,
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 6,
            HbcOpcodes.OP_MOV, 15, 6,
            HbcOpcodes.OP_CONSTRUCT, 2, 2, 1,
            HbcOpcodes.OP_CREATE_CLOSURE, 9, 7, 1, 0, // fn#1 useEffect mount closure
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 0, 5,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 10, 2, 1, sid("overlayItems").toByte(),
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 8, 0, 6,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 9, 8, 2, sid("parseOverlayItemsConfig").toByte(),
            HbcOpcodes.OP_CALL2, 9, 9, 6, 10,
            HbcOpcodes.OP_NEW_OBJECT, 1,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 1, 9, sid("overlayItemsConfig").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 1, 9, sid("overlayItems").toByte(),
            HbcOpcodes.OP_RET, 1,
        )

        // fn#1: useEffect mount closure (setInterval + tick fn#2 + cleanup fn#3)
        val effectMountCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_GLOBAL_OBJECT, 1,
            HbcOpcodes.OP_TRY_GET_BY_ID, 4, 1, 1, sid("setInterval").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 3,
            HbcOpcodes.OP_CREATE_CLOSURE, 2, 0, 2, 0, // fn#2 tick
            HbcOpcodes.OP_LOAD_CONST_UINT8, 1, 20,
            HbcOpcodes.OP_CALL3, 1, 4, 3, 2, 1,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 0, 1,
            HbcOpcodes.OP_CREATE_CLOSURE, 0, 0, 3, 0, // fn#3 cleanup
            HbcOpcodes.OP_RET, 0,
        )

        // fn#2: tick closure
        val tickCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#3: cleanup closure (clearInterval)
        val cleanupCode = byteArrayOf(
            HbcOpcodes.OP_GET_GLOBAL_OBJECT, 0,
            HbcOpcodes.OP_TRY_GET_BY_ID, 2, 0, 1, sid("clearInterval").toByte(), 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CALL2, 1, 2, 0, 1,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#4: MainNavigator
        val mainNavCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 1, sid("useNavigationContainerRef").toByte(),
            HbcOpcodes.OP_CALL1, 3, 2, 1,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 2, 3,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 4, 1, 2, sid("useAuthState").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 1, 3, sid("useNavigationMode").toByte(),
            HbcOpcodes.OP_LOAD_CONST_STRING, 6, sid("main_navigation").toByte(), 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 7, 0, 5, 0, // fn#5 handler
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 4, 7,
            HbcOpcodes.OP_CREATE_CLOSURE, 8, 0, 6, 0, // fn#6 effect
            HbcOpcodes.OP_RET, 8,
        )

        // fn#5: AppState handler closure
        val cmdHandlerCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 1, sid("active").toByte(), 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 2, 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 1, sid("incrementSessionCount").toByte(),
            HbcOpcodes.OP_RET, 3,
        )

        // fn#6: AppState useEffect closure
        val cmdEffectCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 1,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 3,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 1, sid("AppState").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 2, sid("addEventListener").toByte(),
            HbcOpcodes.OP_GET_ENVIRONMENT, 4, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 5, 4, 4,
            HbcOpcodes.OP_CALL3, 0, 3, 2, 5, 5,
            HbcOpcodes.OP_RET, 0,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "VolumeKeyEvent", "main_navigation", "config"),
            functions = listOf(
                SyntheticFunction(nameId = sid("useOverlays"), code = useOverlaysCode, paramCount = 1, frameSize = 22, readCacheCount = 2),
                SyntheticFunction(nameId = sid(""), code = effectMountCode, paramCount = 1, frameSize = 14, readCacheCount = 1),
                SyntheticFunction(nameId = sid(""), code = tickCode, paramCount = 1, frameSize = 8, readCacheCount = 0),
                SyntheticFunction(nameId = sid(""), code = cleanupCode, paramCount = 1, frameSize = 11, readCacheCount = 1),
                SyntheticFunction(nameId = sid("MainNavigator"), code = mainNavCode, paramCount = 1, frameSize = 20, readCacheCount = 3),
                SyntheticFunction(nameId = sid(""), code = cmdHandlerCode, paramCount = 2, frameSize = 8, readCacheCount = 1),
                SyntheticFunction(nameId = sid(""), code = cmdEffectCode, paramCount = 1, frameSize = 16, readCacheCount = 2),
            ),
        )

        // Verify singleton deduplication + dual patch application (3 live-reload sites + 2 command-channel sites = 5).
        val res = HermesPatcher.patchTagged(
            bundle,
            listOf(
                TaggedMutation("PatchA", HermesMutation.LiveReloadCaptionOverlays),
                TaggedMutation("PatchB", HermesMutation.LiveReloadCaptionOverlays),
                TaggedMutation("CmdA", HermesMutation.CommandChannel),
                TaggedMutation("CmdB", HermesMutation.CommandChannel),
            ),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(5, res.appliedSites.size, "Expected 3 LiveReloadCaptionOverlays + 2 CommandChannel sites.")

        val doc = HbcDocument.parse(res.bytes)
        for (site in res.appliedSites) {
            val meta = doc.readFunctionMeta(site.functionIndex)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex)
        }

        val patchedUseOverlays = doc.readFunctionMeta(0)
        assertEquals(22, patchedUseOverlays.frameSize, "useOverlays frameSize must remain 22 to preserve OP_CONSTRUCT stack-top layout.")
        val patchedUseOverlaysCode = doc.copySlice(patchedUseOverlays.codeOffset, patchedUseOverlays.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedUseOverlaysCode, listOf(sid("overlay_items"), sid("parseOverlayItemsConfig"))),
            "Relocated useOverlays must read globalThis.overlay_items before parseOverlayItemsConfig.",
        )

        val patchedMount = doc.readFunctionMeta(1)
        val patchedMountCode = doc.copySlice(patchedMount.codeOffset, patchedMount.codeSize)
        assertTrue(patchedMountCode.contains(HbcOpcodes.OP_PUT_BY_VAL), "Mount closure must publish tick closure via PutByVal.")
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedMountCode, listOf(sid("overlayItems"), sid("setInterval"))),
            "Mount closure must publish globalThis.overlayItems.",
        )

        val patchedCleanup = doc.readFunctionMeta(3)
        val patchedCleanupCode = doc.copySlice(patchedCleanup.codeOffset, patchedCleanup.codeSize)
        assertTrue(patchedCleanupCode.contains(HbcOpcodes.OP_PUT_BY_VAL), "Cleanup closure must clear globalThis.overlayItems via PutByVal.")
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedCleanupCode, listOf(sid("overlayItems"), sid("clearInterval"))),
            "Cleanup closure must clear globalThis.overlayItems on unmount.",
        )

        val patchedCmdHandler = doc.readFunctionMeta(5)
        val patchedCmdHandlerCode = doc.copySlice(patchedCmdHandler.codeOffset, patchedCmdHandler.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                patchedCmdHandlerCode,
                listOf(sid("overlays"), sid("overlay_items"), sid("overlayItems")),
            ),
            "CommandChannel handler must implement the event.type === 'overlays' live-reload branch.",
        )
        assertTrue(patchedCmdHandlerCode.contains(HbcOpcodes.OP_PUT_BY_VAL))
    }

    @Test
    fun `LiveReloadCaptionOverlays commutes SOLO, FWD, and REV with overlay mutations and CommandChannel on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        fun validatePatched(bytes: ByteArray, siteFunctionIndices: List<Int>, label: String) {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            for (fnIdx in siteFunctionIndices.distinct()) {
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
                assertTrue(meta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE, "$label: fn#$fnIdx exceeded small frameSize limit.")
            }

            val homeSid = assertNotNull(doc.resolveStringIds(setOf("Home"))["Home"])
            doc.indexWantedFunctions(setOf(homeSid))
            val homeFns = doc.functionsNamed(homeSid)
            assertTrue(homeFns.isNotEmpty(), "$label: expected Home function.")
            assertTrue(
                homeFns.none { it.index in siteFunctionIndices },
                "$label: Home must never be modified by overlay live-reload mutations.",
            )
            assertTrue(
                homeFns.any { it.frameSize == 125 },
                "$label: expected untouched Home with frameSize=125.",
            )
        }

        val solo = HermesPatcher.patch(rawBundle, HermesMutation.LiveReloadCaptionOverlays)
        assertEquals(3, solo.appliedSites.size, "SOLO LiveReloadCaptionOverlays must relocate 3 functions (mount, cleanup, useOverlays).")
        validatePatched(solo.bytes, solo.appliedSites.map { it.functionIndex }, "SOLO")

        val forwardBatch = listOf(
            HermesMutation.LiveReloadCaptionOverlays,
            HermesMutation.UnlockAllCaptionOverlays(),
            HermesMutation.KeepHolidayCaptions(),
            HermesMutation.InjectCaptionsPickerShortcuts,
            HermesMutation.CommandChannel,
        )
        val reverseBatch = forwardBatch.reversed()

        val fwd = HermesPatcher.patch(rawBundle, forwardBatch)
        val fwdLive = fwd.appliedSites.filter { it.label.startsWith("LiveReloadCaptionOverlays") }
        assertEquals(3, fwdLive.size)
        validatePatched(fwd.bytes, fwd.appliedSites.map { it.functionIndex }, "FWD")

        val rev = HermesPatcher.patch(rawBundle, reverseBatch)
        val revLive = rev.appliedSites.filter { it.label.startsWith("LiveReloadCaptionOverlays") }
        assertEquals(3, revLive.size)
        validatePatched(rev.bytes, rev.appliedSites.map { it.functionIndex }, "REV")

        assertEquals(
            fwdLive.map { it.functionIndex }.toSet(),
            revLive.map { it.functionIndex }.toSet(),
            "FWD and REV orders must relocate the exact same 3 LiveReloadCaptionOverlays functions.",
        )
    }
}
