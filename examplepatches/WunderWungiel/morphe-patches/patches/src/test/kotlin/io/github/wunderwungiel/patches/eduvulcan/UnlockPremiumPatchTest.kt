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
        assertEquals("26.09.02 (G)", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 1042), target.versionCodes)
        assertEquals(29, target.minSdk)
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
        assertContentEquals(hex("c0820091c0035fd6"), patched.copyOfRange(0xfa8c04, 0xfa8c0c))
        assertContentEquals(hex("c0c20091c0035fd6"), patched.copyOfRange(0xfa8c88, 0xfa8c90))
        assertContentEquals(hex("c0c20091c0035fd6"), patched.copyOfRange(0xfa8a60, 0xfa8a68))
        // Set.remove -> Set.add.
        assertContentEquals(hex("67d30094"), patched.copyOfRange(0x10c8e8c, 0x10c8e90))
        // BillingVisibilityCapabilityCheck branches to its existing false epilogue.
        assertContentEquals(hex("5e000014"), patched.copyOfRange(0xfcd214, 0xfcd218))
        val allowed = listOf(
            0xfa8c04 until 0xfa8c0c,
            0xfa8c88 until 0xfa8c90,
            0xfa8a60 until 0xfa8a68,
            0x10c8e8c until 0x10c8e90,
            0xfcd214 until 0xfcd218,
        )
        assertTrue(original.indices.filter { original[it] != patched[it] }.all { at -> allowed.any { at in it } })
        // The widget pupil list's PaymentRequiredWidget still calls BillingLockVisibilityCheck (now false).
        assertContentEquals(original.copyOfRange(0xe91e00, 0xe91e04), patched.copyOfRange(0xe91e00, 0xe91e04))
        assertFailsWith<PatchException> { PremiumEdits.apply(patched) }
    }
}
