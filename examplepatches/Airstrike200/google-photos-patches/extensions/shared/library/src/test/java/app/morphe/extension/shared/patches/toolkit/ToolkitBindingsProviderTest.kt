package app.morphe.extension.shared.patches.toolkit

import org.junit.Assert.assertEquals
import org.junit.Test

class ToolkitBindingsProviderTest {
    private val fallbacks = listOf("pte" to "a")

    @Test
    fun `unbound list leaves only the fallbacks`() {
        assertEquals(fallbacks, ToolkitBindings.providerCandidates("", fallbacks))
    }

    @Test
    fun `bound pairs come first in order, then the fallbacks`() {
        assertEquals(
            listOf("abc" to "a", "xyz" to "b", "pte" to "a"),
            ToolkitBindings.providerCandidates("abc:a,xyz:b", fallbacks),
        )
    }

    @Test
    fun `repeats are dropped`() {
        assertEquals(
            listOf("pte" to "a", "abc" to "a"),
            ToolkitBindings.providerCandidates("pte:a,abc:a,pte:a", fallbacks),
        )
    }

    @Test
    fun `malformed entries are skipped`() {
        assertEquals(
            listOf("ok" to "f", "pte" to "a"),
            ToolkitBindings.providerCandidates(",nocolon,:x,y:,a:b:c, ok:f ", fallbacks),
        )
    }

    @Test
    fun `an unpatched getter returns an empty string`() {
        assertEquals("", ToolkitBindings.getTrashFeaturesProviders())
    }
}
