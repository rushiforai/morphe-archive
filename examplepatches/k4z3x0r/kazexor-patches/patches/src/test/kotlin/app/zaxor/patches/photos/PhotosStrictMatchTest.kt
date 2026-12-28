package app.zaxor.patches.photos

import app.morphe.patcher.patch.PatchException
import app.zaxor.patches.photos.shared.photosSingleMatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PhotosStrictMatchTest {
    @Test
    fun `fingerprint must match exactly once`() {
        assertEquals("a", photosSingleMatch(listOf("a"), "x"))
        assertFailsWith<PatchException> { photosSingleMatch(emptyList<String>(), "x") }
        assertFailsWith<PatchException> { photosSingleMatch(listOf("a", "b"), "x") }
    }
}
