package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.util.AppArchive
import org.junit.jupiter.api.Assumptions.assumeTrue

/** The original APKS or XAPK named by EDUVULCAN_TEST_ARCHIVE. Tests that need it are skipped without it. */
internal object EduVulcanArchive {
    val path: String
        get() {
            val path = System.getProperty("eduvulcan.test.archive")
            assumeTrue(!path.isNullOrBlank(), "Set EDUVULCAN_TEST_ARCHIVE to the original complete APKS or XAPK")
            return path!!
        }

    fun read(entry: String): ByteArray = AppArchive(path).use { it.read(entry) }
}
