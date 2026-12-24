package dev.rea.morphe.patches.desktop

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue

internal class StageScratch private constructor(val path: Path) : AutoCloseable {
    override fun close() {
        Files.walk(path).use { paths -> paths.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    companion object {
        fun create(temp: Path): StageScratch {
            val os = System.getProperty("os.name")
            val types = when (os) {
                "Linux" -> setOf("ext2", "ext3", "ext4", "xfs", "btrfs", "tmpfs", "f2fs", "zfs")
                "Mac OS X" -> setOf("apfs", "hfs")
                else -> emptySet()
            }
            val candidates = when (os) {
                "Linux" -> listOf(temp, Path.of("/dev/shm"))
                "Mac OS X" -> listOf(temp, Path.of("/private/tmp"))
                else -> listOf(temp)
            }
            for (candidate in candidates) {
                try {
                    val base = candidate.toRealPath()
                    if (Files.getFileStore(base).type() in types) {
                        return StageScratch(Files.createTempDirectory(base, "rea-stage-test-"))
                    }
                } catch (_: IOException) {
                    // Candidate is missing or cannot host a scratch directory.
                }
            }
            assumeTrue(false, "No writable supported staging filesystem ($os); checked $candidates")
            error("JUnit assumption did not abort")
        }
    }
}
