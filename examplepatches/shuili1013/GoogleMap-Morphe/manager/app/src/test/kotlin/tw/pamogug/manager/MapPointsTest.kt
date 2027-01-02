package tw.pamogug.manager

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import tw.pamogug.manager.map.metres
import tw.pamogug.manager.map.wind
import tw.pamogug.manager.points.PointStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MapPointsTest {
    private val store = PointStore(RuntimeEnvironment.getApplication())

    @Test fun `the map has every point that Maps announces, and no other`() {
        val file = assertNotNull(store.held())
        val points = file.points()
        assertEquals(file.count, points.size)
        assertEquals(points.size, points.distinctBy { it.id }.size)
        assertTrue(points.none { it.status == "pending" })
        assertEquals(setOf("speed", "enforcement", "zone"), points.map { it.kind }.toSet())
        assertTrue(points.all { it.national || it.county })
    }

    @Test fun `a point says what the file says`() {
        val points = assertNotNull(store.held()).points().associateBy { it.id }
        val slow = points.values.filter { it.limitSlow != null }
        assertTrue(slow.isNotEmpty() && slow.all { it.limitSlow!! < it.limit!! })
        val unknown = assertNotNull(points["tw-004r9t21"])
        assertEquals(emptyList(), unknown.to)
        assertEquals(50, unknown.limit)
        assertNull(unknown.limitSlow)
        assertNull(unknown.lane)
        val reported = assertNotNull(store.community).points().single()
        assertEquals(listOf("community", "confirmed", 40, listOf(180)), listOf(reported.layer, reported.status, reported.limit, reported.to))
    }

    @Test fun `headings and distances`() {
        assertEquals(listOf(0, 0, 1, 2, 4, 6, 0), listOf(0, 22, 23, 90, 180, 270, 359).map(::wind))
        assertEquals(1112.0, metres(24.0, 121.0, 24.01, 121.0), 1.0)
        assertEquals(1016.0, metres(24.0, 121.0, 24.0, 121.01), 1.0)
    }
}
