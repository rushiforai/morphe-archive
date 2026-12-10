// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ComposerSafetyAndRecipientsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & real-bundle tests for ComposerSafetyAndRecipientsPatch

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
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ComposerSafetyAndRecipientsPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and null-tolerant options are configured properly`() {
        assertEquals("Composer recipients & send guard", composerSafetyAndRecipientsPatch.name)
        assertFalse(composerSafetyAndRecipientsPatch.description.isNullOrBlank())
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, composerSafetyAndRecipientsPatch.category)
        assertTrue(composerSafetyAndRecipientsPatch.default)

        val compat = composerSafetyAndRecipientsPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.2" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in composerSafetyAndRecipientsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in composerSafetyAndRecipientsPatch.dependencies)

        val expectedKeys = setOf("defaultRecipientsMode", "defaultConfirmSendScope")
        assertEquals(expectedKeys, composerSafetyAndRecipientsPatch.options.keys)

        val modeOpt = checkNotNull(composerSafetyAndRecipientsPatch.options["defaultRecipientsMode"]) as Option<String?>
        assertFalse(modeOpt.required)
        assertEquals("remember_last", modeOpt.default)
        assertTrue(modeOpt.validator(modeOpt, null))
        assertTrue(modeOpt.validator(modeOpt, "remember_last"))
        assertTrue(modeOpt.validator(modeOpt, "active_preset"))
        assertFalse(modeOpt.validator(modeOpt, "invalid_mode"))

        val scopeOpt = checkNotNull(composerSafetyAndRecipientsPatch.options["defaultConfirmSendScope"]) as Option<String?>
        assertFalse(scopeOpt.required)
        assertEquals("everyone_only", scopeOpt.default)
        assertTrue(scopeOpt.validator(scopeOpt, null))
        assertTrue(scopeOpt.validator(scopeOpt, "everyone_only"))
        assertTrue(scopeOpt.validator(scopeOpt, "always"))
        assertFalse(scopeOpt.validator(scopeOpt, "invalid_scope"))

        for (opt in listOf(modeOpt, scopeOpt)) {
            val prev = opt.value
            try {
                opt.value = null
                assertEquals(null, opt.value)
            } finally {
                opt.value = prev
            }
        }
    }

    @Test
    fun `feature IDs, option IDs, and default-OFF in-app contract stay locked`() {
        assertEquals("remember_recipients", PatchFeatureId.REMEMBER_RECIPIENTS)
        assertEquals("confirm_before_send", PatchFeatureId.CONFIRM_BEFORE_SEND)
        assertEquals("recipients_mode", PatchOptionId.RECIPIENTS_MODE)
        assertEquals("confirm_send_scope", PatchOptionId.CONFIRM_SEND_SCOPE)

        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repo root from user.dir=${System.getProperty("user.dir")}"
        }
        val featJava = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java",
        ).readText()

        val rememberMatch = Regex(
            """REMEMBER_RECIPIENTS\(\s*"remember_recipients",\s*"[^"]+",\s*"lp_remember_recipients",\s*"[^"]+",\s*(true|false),\s*Section\.CAMERA_MEDIA,\s*ToggleMode\.LIVE""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(featJava)
        assertNotNull(rememberMatch, "REMEMBER_RECIPIENTS must be declared in Section.CAMERA_MEDIA with ToggleMode.LIVE.")
        assertEquals("false", rememberMatch.groupValues[1], "REMEMBER_RECIPIENTS must default OFF (false) in-app.")

        val confirmMatch = Regex(
            """CONFIRM_BEFORE_SEND\(\s*"confirm_before_send",\s*"[^"]+",\s*"lp_confirm_before_send",\s*"[^"]+",\s*(true|false),\s*Section\.CAMERA_MEDIA,\s*ToggleMode\.LIVE""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(featJava)
        assertNotNull(confirmMatch, "CONFIRM_BEFORE_SEND must be declared in Section.CAMERA_MEDIA with ToggleMode.LIVE.")
        assertEquals("false", confirmMatch.groupValues[1], "CONFIRM_BEFORE_SEND must default OFF (false) in-app.")
    }

    @Test
    fun `RememberRecipients and ConfirmBeforeSend apply cleanly in SOLO, FWD, and REV while keeping handleOptimisticSend frameSize 24 and Home untouched`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)
        val homeId = origDoc.resolveStringIds(setOf("Home")).getValue("Home")
        origDoc.indexWantedFunctions(setOf(homeId))
        val origHomeFns = origDoc.functionsNamed(homeId)
        assertTrue(origHomeFns.isNotEmpty(), "Expected Home functions in real bundle.")

        fun verifyBundle(bytes: ByteArray, siteFns: List<Int>, label: String): HbcDocument {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            assertEquals(origDoc.stringCount, doc.stringCount, "$label must add 0 new HBC strings.")
            for (fnIdx in siteFns.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                if (!meta.overflowed) {
                    assertTrue(
                        meta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                        "$label: fn#$fnIdx frameSize=${meta.frameSize} > 127",
                    )
                }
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
            for (origHome in origHomeFns) {
                val curHome = doc.readFunctionMeta(origHome.index)
                assertContentEquals(
                    origDoc.copySlice(origHome.codeOffset, origHome.codeSize),
                    doc.copySlice(curHome.codeOffset, curHome.codeSize),
                    "$label must leave Home fn#${origHome.index} completely untouched (0 bytes modified).",
                )
            }
            return doc
        }

        // 1. SOLO RememberRecipients (2 sites: HomeFriendsList t2 + t6).
        val rememberMut = HermesMutation.RememberRecipients()
        val rememberRes = HermesPatcher.patch(rawBundle, rememberMut)
        assertEquals(2, rememberRes.appliedSites.size, "RememberRecipients must patch exactly 2 sites (t2 and t6).")
        val rememberDoc = verifyBundle(rememberRes.bytes, rememberRes.appliedSites.map { it.functionIndex }, "SOLO RememberRecipients")

        // Verify HomeFriendsList.t2 zeroes all original frame registers [0 until minOf(12, orig.frameSize)] before origCode.
        val t2Idx = rememberRes.appliedSites.first().functionIndex
        val origT2 = origDoc.readFunctionMeta(t2Idx)
        val patchedT2 = rememberDoc.readFunctionMeta(t2Idx)
        val origT2Code = origDoc.copySlice(origT2.codeOffset, origT2.codeSize)
        val patchedT2Code = rememberDoc.copySlice(patchedT2.codeOffset, patchedT2.codeSize)
        val expectedZeroCount = minOf(12, origT2.frameSize)
        val prefixLen = patchedT2Code.size - origT2Code.size
        assertTrue(prefixLen >= expectedZeroCount * 2, "Expected t2 prefix to zero all $expectedZeroCount orig registers.")
        for (r in 0 until expectedZeroCount) {
            val off = prefixLen - (expectedZeroCount - r) * 2
            assertEquals(
                HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
                patchedT2Code[off],
                "Expected LoadConstUndefined for r$r before origCode in HomeFriendsList.t2.",
            )
            assertEquals(r, patchedT2Code[off + 1].toInt() and 0xff)
        }

        // Verify LocketRecipientPresetsDialog guards duplicate rename collisions and preserves active preset on inactive edit.
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot())
        val presetsDialogSrc = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketRecipientPresetsDialog.java",
        ).readText()
        assertTrue(
            presetsDialogSrc.contains("already exists.") && presetsDialogSrc.contains("wasEditingActive"),
            "LocketRecipientPresetsDialog must reject duplicate rename targets and preserve active preset on inactive edits.",
        )

        // 2. SOLO ConfirmBeforeSend (1 site: handleOptimisticSend, frameSize == 24 UNCHANGED).
        val confirmMut = HermesMutation.ConfirmBeforeSend()
        val confirmRes = HermesPatcher.patch(rawBundle, confirmMut)
        assertEquals(1, confirmRes.appliedSites.size, "ConfirmBeforeSend must patch exactly 1 site (handleOptimisticSend).")
        val confirmDoc = verifyBundle(
            confirmRes.bytes,
            confirmRes.appliedSites.map { it.functionIndex },
            "SOLO ConfirmBeforeSend",
        )

        val hosIdx = confirmRes.appliedSites.single().functionIndex
        val origHos = origDoc.readFunctionMeta(hosIdx)
        val patchedHos = confirmDoc.readFunctionMeta(hosIdx)
        assertEquals(24, origHos.frameSize, "Expected stock handleOptimisticSend frameSize == 24.")
        assertEquals(
            24,
            patchedHos.frameSize,
            "CRITICAL Review Focus #2: handleOptimisticSend contains stack-top Construct and MUST preserve frameSize == 24.",
        )

        // Verify trampoline resets capture button via env(r2)[resetSlot] and remaps EH#0 strictly outside trampoline.
        val patchedCode = confirmDoc.copySlice(patchedHos.codeOffset, patchedHos.codeSize)
        val origEh = HbcRelocator.readExceptionHandlers(origDoc, origHos)
        val patchedEh = HbcRelocator.readExceptionHandlers(confirmDoc, patchedHos)
        assertEquals(origEh.size, patchedEh.size, "Exception handler count must remain unchanged.")
        assertTrue(patchedEh.isNotEmpty(), "Expected EH#0 in handleOptimisticSend.")
        val trampolineStart = origHos.codeSize + 5 // 5-byte JmpLong inserted at +60
        for ((start, end, target) in patchedEh) {
            assertTrue(end <= trampolineStart, "EH#0 [$start, $end) must stay strictly before trampoline (+$trampolineStart).")
            assertTrue(target < trampolineStart, "EH#0 catch target +$target must stay before trampoline.")
        }
        // Trampoline must contain at least one CompleteGenerator + Ret and LoadFromEnvironment for resetCaptureButton.
        var sawCompleteInTrampoline = false
        var sawLoadEnvInTrampoline = false
        var pos = trampolineStart
        while (pos < patchedCode.size) {
            val op = patchedCode[pos]
            if (op == HbcOpcodes.OP_COMPLETE_GENERATOR) sawCompleteInTrampoline = true
            if (HbcDecoder.decodeLoadFromEnvironment(patchedCode, pos) != null) sawLoadEnvInTrampoline = true
            pos += HbcOpcodes.stepInstruction(patchedCode, pos, patchedCode.size)
        }
        assertTrue(sawCompleteInTrampoline, "ConfirmBeforeSend trampoline must exit generator via CompleteGenerator.")
        assertTrue(sawLoadEnvInTrampoline, "ConfirmBeforeSend trampoline must load env slots (incl. resetCaptureButton).")

        // 3. FWD and REV combined batch with CommandChannel, FriendDirectorySync, MomentDrafts, CoverScreenLayout.
        val batch = listOf(
            HermesMutation.FriendDirectorySync,
            HermesMutation.CommandChannel,
            rememberMut,
            confirmMut,
            HermesMutation.MomentDrafts(),
            HermesMutation.CoverScreenLayout(),
        )
        val fwd = HermesPatcher.patch(rawBundle, batch)
        val rev = HermesPatcher.patch(rawBundle, batch.reversed())
        val fwdDoc = verifyBundle(fwd.bytes, fwd.appliedSites.map { it.functionIndex }, "FWD batch")
        val revDoc = verifyBundle(rev.bytes, rev.appliedSites.map { it.functionIndex }, "REV batch")
        assertEquals(fwd.appliedSites.size, rev.appliedSites.size)
        assertEquals(
            fwd.appliedSites.map { it.functionIndex }.toSet(),
            rev.appliedSites.map { it.functionIndex }.toSet(),
        )
        assertEquals(24, fwdDoc.readFunctionMeta(hosIdx).frameSize, "FWD handleOptimisticSend frameSize must remain 24.")
        assertEquals(24, revDoc.readFunctionMeta(hosIdx).frameSize, "REV handleOptimisticSend frameSize must remain 24.")
    }

}
