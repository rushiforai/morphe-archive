package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import kotlin.test.*

class UnlockPremiumPatchTest {
    @Test
    fun `patch metadata is selected by default and restricted to the analyzed build`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks premium features and removes purchase prompts.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
        val compatibility = unlockPremiumPatch.compatibility!!.single()
        assertEquals("pl.edu.vulcan.hebe.ce", compatibility.packageName)
        val target = compatibility.targets.single()
        assertEquals("26.09.01 (G)", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 1037), target.versionCodes)
        assertEquals(32, target.minSdk)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `reject an unknown or truncated library`() {
        for (bytes in listOf(byteArrayOf(), ByteArray(64), ByteArray(1024))) {
            assertFailsWith<PatchException> { PremiumEdits.apply(bytes) }
        }
    }

    @Test
    fun `integration - force the premium predicates and hide purchase prompts`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        val patched = PremiumEdits.apply(original)
        assertEquals(original.size, patched.size)
        assertEquals(EduVulcanBuild.premiumSha256, NativePatcher.sha256(patched))
        // EvPremiumCapabilityCheck true, override and billing locks false.
        assertContentEquals(hex("c0820091c0035fd6"), patched.copyOfRange(0xfb1f04, 0xfb1f0c))
        assertContentEquals(hex("c0c20091c0035fd6"), patched.copyOfRange(0xfb1f8c, 0xfb1f94))
        assertContentEquals(hex("c0c20091c0035fd6"), patched.copyOfRange(0xfb1d5c, 0xfb1d64))
        // Set.remove -> Set.add.
        assertContentEquals(hex("44ff0694"), patched.copyOfRange(0xf3caf8, 0xf3cafc))
        // BillingVisibilityCapabilityCheck branches to its existing false epilogue.
        assertContentEquals(hex("5e000014"), patched.copyOfRange(0xfd6f20, 0xfd6f24))
        val allowed = listOf(
            0xfb1f04 until 0xfb1f0c,
            0xfb1f8c until 0xfb1f94,
            0xfb1d5c until 0xfb1d64,
            0xf3caf8 until 0xf3cafc,
            0xfd6f20 until 0xfd6f24,
        )
        assertTrue(original.indices.filter { original[it] != patched[it] }.all { at -> allowed.any { at in it } })
        // The widget pupil list's PaymentRequiredWidget still calls BillingLockVisibilityCheck (now false).
        assertContentEquals(original.copyOfRange(0xe90048, 0xe9004c), patched.copyOfRange(0xe90048, 0xe9004c))
        assertFailsWith<PatchException> { PremiumEdits.apply(patched) }
    }

    @Test
    fun `integration - the Messages and premium edits compose in both orders`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        val messages = MessageEdits.apply(original)
        val premium = PremiumEdits.apply(original)
        assertEquals(EduVulcanBuild.messagesSha256, NativePatcher.sha256(messages))
        assertEquals(EduVulcanBuild.premiumSha256, NativePatcher.sha256(premium))
        val combined = NativePatcher.sha256(PremiumEdits.apply(messages))
        assertEquals(EduVulcanBuild.combinedSha256, combined)
        assertEquals(combined, NativePatcher.sha256(MessageEdits.apply(premium)))
        assertFailsWith<PatchException> { MessageEdits.apply(messages) }
        assertFailsWith<PatchException> { PremiumEdits.apply(premium) }
    }
}
