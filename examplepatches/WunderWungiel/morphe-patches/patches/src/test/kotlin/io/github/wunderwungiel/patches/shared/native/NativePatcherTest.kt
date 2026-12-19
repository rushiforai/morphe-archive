package io.github.wunderwungiel.patches.shared.native

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import kotlin.test.*

class NativePatcherTest {
    // Synthetic fixture exercises the real patch engine without bundling proprietary app code.
    private val original = ByteArray(64) { it.toByte() }
    private val edit = NativeEdit("test instruction", NativePattern(original.copyOfRange(8, 16)),
        original.copyOfRange(8, 12), NativeReplacement.Bytes(hex("00830091")))
    private val expected = original.copyOf().also { hex("00830091").copyInto(it, 8) }
    private val build = NativeBuild("test", 1, SupportedAbi.ARM64_V8A, 32,
        NativePatcher.sha256(original), NativePatcher.sha256(expected), listOf(edit))

    @Test
    fun `apply verified edits without changing input or unrelated bytes`() {
        val saved = original.copyOf()
        assertContentEquals(expected, NativePatcher.applyBuild(original, build))
        assertContentEquals(saved, original)
    }

    @Test
    fun `reject unknown and already patched libraries`() {
        assertFailsWith<PatchException> { NativePatcher.apply(original, emptyList()) }
        assertFailsWith<PatchException> { NativePatcher.applyBuild(expected, build) }
        assertFailsWith<PatchException> { NativePatcher.apply(byteArrayOf(), listOf(build)) }
    }

    @Test
    fun `reject wrong native fingerprint`() {
        assertFailsWith<PatchException> {
            NativePatcher.applyBuild(original, build.copy(edits = listOf(edit.copy(before = ByteArray(4)))))
        }
    }

    @Test
    fun `reject wrong output hash before returning patched bytes`() {
        assertFailsWith<PatchException> {
            NativePatcher.applyBuild(original, build.copy(patchedSha256 = "0".repeat(64)))
        }
    }

    @Test
    fun `reject overlapping out of range and resizing edits`() {
        listOf(
            listOf(edit, edit.copy(name = "overlap")),
            listOf(edit.copy(offset = -1)),
            listOf(edit.copy(offset = Int.MAX_VALUE)),
            listOf(edit.copy(offset = 63)),
            listOf(edit.copy(replacement = NativeReplacement.Bytes(ByteArray(5)))),
            listOf(edit.copy(before = byteArrayOf(), replacement = NativeReplacement.Bytes(byteArrayOf()))),
        ).forEach { edits ->
            assertFailsWith<PatchException> { NativePatcher.applyBuild(original, build.copy(edits = edits)) }
        }
    }

    @Test
    fun `find shifted target using masked context`() {
        val shifted = original.copyOf().also {
            original.copyOfRange(8, 16).copyInto(it, 32)
            it[8] = 0
            it[39] = 0
        }
        val masked = edit.copy(pattern = edit.pattern.copy(mask = hex("ffffffffffffff00")))
        val expectedShifted = shifted.copyOf().also { hex("00830091").copyInto(it, 32) }
        val shiftedBuild = build.copy(originalSha256 = NativePatcher.sha256(shifted),
            patchedSha256 = NativePatcher.sha256(expectedShifted), edits = listOf(masked))
        assertContentEquals(expectedShifted, NativePatcher.applyBuild(shifted, shiftedBuild))
    }

    @Test
    fun `reject missing ambiguous and invalid patterns`() {
        val duplicate = original.copyOf().also { original.copyOfRange(8, 16).copyInto(it, 32) }
        val saved = duplicate.copyOf()
        assertFailsWith<PatchException> {
            NativePatcher.applyBuild(duplicate, build.copy(originalSha256 = NativePatcher.sha256(duplicate)))
        }
        assertContentEquals(saved, duplicate)
        listOf(
            NativePattern(hex("ffffffff")),
            NativePattern(byteArrayOf()),
            NativePattern(edit.pattern.bytes, byteArrayOf()),
            NativePattern(edit.pattern.bytes, ByteArray(edit.pattern.bytes.size)),
            NativePattern(ByteArray(original.size + 1)),
        ).forEach { pattern ->
            assertFailsWith<PatchException> {
                NativePatcher.applyBuild(original, build.copy(edits = listOf(edit.copy(pattern = pattern))))
            }
        }
    }

    @Test
    fun `resolve branch source and destination from patterns`() {
        val branch = edit.copy(replacement = NativeReplacement.BranchLink(
            NativePattern(original.copyOfRange(32, 40)),
        ))
        // BL from 8 to 32: six ARM64 instructions forward.
        val expectedBranch = original.copyOf().also { hex("06000094").copyInto(it, 8) }
        val branchBuild = build.copy(patchedSha256 = NativePatcher.sha256(expectedBranch), edits = listOf(branch))
        assertContentEquals(expectedBranch, NativePatcher.applyBuild(original, branchBuild))
        assertContentEquals(hex("faffff97"), NativePatcher.branchLink(32, 8))
        listOf(NativePattern(hex("ffffffff")), NativePattern(original.copyOfRange(33, 41))).forEach { target ->
            assertFailsWith<PatchException> {
                NativePatcher.applyBuild(original, branchBuild.copy(edits = listOf(
                    branch.copy(replacement = NativeReplacement.BranchLink(target)),
                )))
            }
        }
        listOf(0 to 0x8000000, 0x8000004 to 0, 1 to 4, 4 to 1, -4 to 0).forEach { (from, to) ->
            assertFailsWith<PatchException> { NativePatcher.branchLink(from, to) }
        }
        assertContentEquals(hex("ffffff95"), NativePatcher.branchLink(0, 0x7fffffc))
        assertContentEquals(hex("00000096"), NativePatcher.branchLink(0x8000000, 0))
    }
}
