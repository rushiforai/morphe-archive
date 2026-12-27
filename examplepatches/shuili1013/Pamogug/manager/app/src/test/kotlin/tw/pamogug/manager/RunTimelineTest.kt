package tw.pamogug.manager

import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.manager.flow.FlowState
import tw.pamogug.manager.flow.GroupState.DONE
import tw.pamogug.manager.flow.GroupState.FAILED
import tw.pamogug.manager.flow.GroupState.RUNNING
import tw.pamogug.manager.flow.GroupState.WAITING
import tw.pamogug.manager.flow.GroupState.WARNING
import tw.pamogug.manager.flow.InstallStep
import tw.pamogug.manager.flow.RunGroup
import tw.pamogug.manager.flow.RunTimeline
import tw.pamogug.manager.flow.groupsOf
import tw.pamogug.manager.flow.overall
import tw.pamogug.manager.install.InstallSource
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RunTimelineTest {
    private val log = """
        |   0.012  tw.pamogug.manager 0.1.0, pid 1
        |   2.252  Patches: a, b; x86_64, 480 dpi
        |   2.255  Heap: peak 60 of 576 MB; process: peak 261 MB
        |   2.256  == LOADING
        |   2.313  == MERGING
        |   9.005  == PATCHING
        |  29.222  applied (1/2): Large motorcycle routes (experimental)
        |  29.300  I applied (9/9): from a library
        |java.lang.Exception: == SIGNING
        |  36.746  applied (2/2): Add microG-RE support
        |  36.747  == WRITING
        |  43.403  == SIGNING
        |  43.981  Done, 89 MB
    """.trimMargin().lines()

    private fun timeline(until: String? = null) = RunTimeline.of((if (until == null) log else log.takeWhile { until !in it }).asSequence())
    private fun states(state: FlowState, run: PatchState, timeline: RunTimeline = timeline()) = groupsOf(state, run, timeline).map { it.state }

    @Test fun `a whole log`() {
        val timeline = timeline()
        assertEquals(setOf("Large motorcycle routes (experimental)", "Add microG-RE support"), timeline.applied)
        assertEquals(43.981, timeline.finished)
        val groups = groupsOf(FlowState(output = File("x")), PatchState.Done(File("x")), timeline, now = 999.0)
        // From the very beginning, and the two parts of signing together.
        assertEquals(listOf(2.313, 6.692, 27.742, 7.234, null, null), groups.map { group -> group.seconds?.let { Math.round(it * 1000) / 1000.0 } })
        assertEquals(listOf(DONE, DONE, DONE, DONE, WAITING, WAITING), groups.map { it.state })
    }

    @Test fun `a run at work counts on to the present`() {
        val run = PatchState.Running(PatchStep.PATCHING, "Add microG-RE support", 1, 2)
        val groups = groupsOf(FlowState(), run, timeline(until = "(2/2)"), now = 31.005)
        assertEquals(listOf(DONE, DONE, RUNNING, WAITING, WAITING, WAITING), groups.map { it.state })
        assertEquals(22.0, groups[RunGroup.PATCH.ordinal].seconds!!, 1e-6)
        assertEquals(0.5f, overall(groups, run), 1e-6f)
    }

    @Test fun `writing and signing are one group`() {
        for (step in listOf(PatchStep.WRITING, PatchStep.SIGNING))
            assertEquals(listOf(DONE, DONE, DONE, RUNNING, WAITING, WAITING), states(FlowState(), PatchState.Running(step)))
    }

    @Test fun `a failure stays with the step it happened in, and stops its clock`() {
        val groups = groupsOf(FlowState(), PatchState.Failed("x"), timeline(until = "(1/2)"), now = 9.005)
        assertEquals(listOf(DONE, DONE, FAILED, WAITING, WAITING, WAITING), groups.map { it.state })
    }

    @Test fun `without a log the state still shows`() {
        val none = RunTimeline()
        assertEquals(listOf(FAILED, WAITING, WAITING, WAITING, WAITING, WAITING), states(FlowState(), PatchState.Failed("x"), none))
        assertEquals(listOf(WAITING, WAITING, WAITING, WAITING, WAITING, WAITING), states(FlowState(), PatchState.Idle, none))
        assertEquals(listOf(RUNNING, WAITING, WAITING, WAITING, WAITING, WAITING), states(FlowState(starting = true), PatchState.Failed("the last one"), none))
        assertEquals(listOf(DONE, DONE, DONE, DONE, WAITING, WAITING), states(FlowState(output = File("x")), PatchState.Idle, none))
    }

    @Test fun `installing and checking follow the phone`() {
        fun end(install: InstallStep, source: InstallSource? = null) =
            states(FlowState(output = File("x"), install = install, source = source), PatchState.Done(File("x"))).takeLast(2)
        val play = "com.android.vending"
        assertEquals(listOf(RUNNING, WAITING), end(InstallStep.Waiting))
        assertEquals(listOf(WARNING, WAITING), end(InstallStep.NotInstalled(null)))
        assertEquals(listOf(DONE, DONE), end(InstallStep.Installed, InstallSource(play, play)))
        assertEquals(listOf(DONE, FAILED), end(InstallStep.Installed, InstallSource("other", "other")))
        assertEquals(listOf(DONE, WARNING), end(InstallStep.Installed))
    }

    @Test fun `the bar never goes back`() {
        val runs = PatchStep.entries.map { PatchState.Running(it) } + PatchState.Running(PatchStep.PATCHING, "b", 1, 2)
        val values = runs.sortedWith(compareBy({ it.step }, { it.done })).map { overall(groupsOf(FlowState(), it, timeline()), it) } +
            listOf(InstallStep.None, InstallStep.Installed).map { step ->
                val done = PatchState.Done(File("x"))
                overall(groupsOf(FlowState(output = File("x"), install = step), done, timeline()), done)
            }
        assertEquals(values.sorted(), values)
        assertTrue(values.first() == 0f && values.last() == 1f, "$values")
    }
}
