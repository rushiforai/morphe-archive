package tw.pamogug.manager

import tw.pamogug.manager.ui.Sample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleTest {
    /** How much of [hertz] is in it [from] until [to] ms. */
    private fun ShortArray.part(hertz: Int, from: Int, to: Int): Double {
        val span = Sample.RATE * from / 1000 until Sample.RATE * to / 1000
        val w = 2 * PI * hertz / Sample.RATE
        return hypot(span.sumOf { this[it] * cos(w * it) }, span.sumOf { this[it] * sin(w * it) })
    }

    @Test fun `entering a zone is two rising notes of 260 ms, passing the same falling`() {
        for ((sample, first, second) in listOf(Triple(Sample.ENTERED, 880, 1319), Triple(Sample.PASSED, 1319, 880))) {
            val pcm = sample.pcm()
            assertEquals(Sample.RATE * 150 / 1000 + 2 * (Sample.RATE * 260 / 1000), pcm.size)
            assertTrue(pcm.part(first, 150, 410) > 5 * pcm.part(second, 150, 410))
            assertTrue(pcm.part(second, 410, 670) > 5 * pcm.part(first, 410, 670))
        }
    }
}
