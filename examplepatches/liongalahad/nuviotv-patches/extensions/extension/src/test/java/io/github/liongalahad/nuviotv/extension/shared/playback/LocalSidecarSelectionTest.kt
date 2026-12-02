package io.github.liongalahad.nuviotv.extension.shared.playback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalSidecarSelectionTest {
    private val id = LocalSidecarSelection.TRACK_ID_PREFIX + "capse"

    @Test
    fun `bare and merged identifiers mark untagged tracks`() {
        for (trackId in listOf(id, "1:$id", "12:$id")) {
            for (language in listOf(null, "", "und")) {
                assertTrue(LocalSidecarSelection.isUntaggedSidecar(trackId, language))
            }
        }
    }

    @Test
    fun `unmarked or tagged tracks stay subject to normal selection`() {
        for (trackId in listOf(null, "1:track", "other:$id", "prefix$id", "1:a$id", "1:")) {
            assertFalse(LocalSidecarSelection.isUntaggedSidecar(trackId, "und"))
        }
        assertFalse(LocalSidecarSelection.isUntaggedSidecar("1:$id", "en"))
        assertFalse(LocalSidecarSelection.isUntaggedSidecar(LocalSidecarSelection.TRACK_ID_PREFIX, null))
    }
}
