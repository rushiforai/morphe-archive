package io.github.wunderwungiel.patches.shared.native

import app.morphe.patcher.patch.PatchException
import java.security.MessageDigest

/** Apply only explicitly verified inputs, including known combinations of independent patches. */
internal object NativePatcher {
    fun apply(original: ByteArray, builds: List<NativeBuild>): ByteArray {
        val digest = sha256(original)
        val candidates = builds.mapNotNull { build ->
            when {
                build.originalSha256 == digest -> build
                digest in build.compatibleInputs -> build.copy(
                    originalSha256 = digest,
                    patchedSha256 = build.compatibleInputs.getValue(digest),
                )
                else -> null
            }
        }
        val build = candidates.singleOrNull()
            ?: throw PatchException("Unsupported or already modified native library (SHA-256: $digest). Select an original build listed in this patch's compatible versions.")
        return applyBuild(original, build)
    }

    internal fun applyBuild(original: ByteArray, build: NativeBuild): ByteArray {
        if (sha256(original) != build.originalSha256) {
            throw PatchException("Native library does not match ${build.version} (${build.abi}).")
        }
        val occupied = mutableSetOf<Int>()
        // Resolve and validate every edit against the original before creating a copy.
        val resolved = build.edits.map { edit ->
            val start = edit.pattern.find(original, edit.name)
            val at = start.toLong() + edit.offset
            if (edit.before.isEmpty() || edit.offset < 0 || at + edit.before.size > original.size) {
                throw PatchException("Invalid native edit: ${edit.name}")
            }
            val offset = at.toInt()
            val after = when (val replacement = edit.replacement) {
                is NativeReplacement.Bytes -> replacement.bytes
                is NativeReplacement.BranchLink -> branchLink(
                    offset, replacement.target.find(original, "${edit.name} destination"),
                )
            }
            if (edit.before.size != after.size ||
                (offset until offset + edit.before.size).any { !occupied.add(it) }) {
                throw PatchException("Invalid or overlapping native edit: ${edit.name}")
            }
            if (!original.copyOfRange(offset, offset + edit.before.size).contentEquals(edit.before)) {
                throw PatchException("Native fingerprint mismatch: ${edit.name}")
            }
            offset to after
        }
        val patched = original.copyOf()
        resolved.forEach { (offset, after) -> after.copyInto(patched, offset) }
        if (sha256(patched) != build.patchedSha256) {
            throw PatchException("Unexpected patched native hash for ${build.version}; no file was written.")
        }
        return patched
    }

    internal fun branchLink(from: Int, to: Int): ByteArray {
        val displacement = to.toLong() - from
        if (from < 0 || to < 0 || from % 4 != 0 || to % 4 != 0 ||
            displacement < -0x8000000L || displacement > 0x7fffffcL) {
            throw PatchException("Unaligned or out-of-range ARM64 branch")
        }
        // This analyzed build's executable ELF file offsets equal its virtual addresses.
        val instruction = 0x94000000.toInt() or ((displacement shr 2).toInt() and 0x03ffffff)
        return ByteArray(4) { (instruction ushr (it * 8)).toByte() }
    }

    internal fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
