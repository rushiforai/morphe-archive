package tw.pamogug.manager.flow

import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.manager.install.InstallSource

/**
 * When each step of a run began and which patches are in, as its log tells. The log is written through
 * at once by the patch process, so this is right also for an app process that joined later.
 * Times are seconds since the run began.
 */
data class RunTimeline(
    val starts: Map<PatchStep, Double> = emptyMap(),
    val applied: Set<String> = emptySet(),
    /** Of the last line written. */
    val last: Double = 0.0,
    /** When the APK was finished. */
    val finished: Double? = null,
) {
    companion object {
        private val LINE = Regex("""\s*(\d+\.\d+) {2}(.*)""")
        private val STEP = Regex("== ([A-Z]+)")
        private val APPLIED = Regex("""applied \(\d+/\d+\): (.+)""")

        fun of(log: Sequence<String>): RunTimeline {
            val starts = LinkedHashMap<PatchStep, Double>()
            val applied = LinkedHashSet<String>()
            var last = 0.0
            var finished: Double? = null
            for (line in log) {
                val (time, text) = LINE.matchEntire(line)?.destructured ?: continue
                last = time.toDouble()
                STEP.matchEntire(text)?.let { match ->
                    val step = PatchStep.entries.find { it.name == match.groupValues[1] } ?: return@let
                    // What comes before the first step belongs to it.
                    starts[step] = if (starts.isEmpty()) 0.0 else last
                }
                APPLIED.matchEntire(text)?.let { applied += it.groupValues[1] }
                if (text.startsWith("Done, ")) finished = last
            }
            return RunTimeline(starts, applied, last, finished)
        }
    }
}

/** What the user is shown of a run: the runner's steps, some of them together, and what follows them. */
enum class RunGroup(vararg val steps: PatchStep) {
    PREPARE(PatchStep.LOADING), MERGE(PatchStep.MERGING), PATCH(PatchStep.PATCHING), SIGN(PatchStep.WRITING, PatchStep.SIGNING),
    INSTALL, CHECK
}

enum class GroupState { WAITING, RUNNING, DONE, WARNING, FAILED }

/** @param seconds How long it took, or has taken by now; null when that is not known. */
data class GroupProgress(val group: RunGroup, val state: GroupState, val seconds: Double? = null)

/** @param now The present, in the time of [timeline]. */
fun groupsOf(state: FlowState, run: PatchState, timeline: RunTimeline, now: Double = timeline.last): List<GroupProgress> {
    val patched = state.output != null && run !is PatchState.Running
    val current = when {
        run is PatchState.Running -> run.step
        state.starting -> PatchStep.LOADING
        run is PatchState.Failed -> timeline.starts.keys.maxOrNull() ?: PatchStep.LOADING
        else -> null
    }
    return RunGroup.entries.map { group ->
        val now = timeline.finished ?: now
        val start = group.steps.firstNotNullOfOrNull { timeline.starts[it] }
        val end = timeline.starts.filterKeys { group.steps.isNotEmpty() && it > group.steps.last() }.values.minOrNull()
        val state = when (group) {
            RunGroup.INSTALL -> when (state.install) {
                InstallStep.None -> GroupState.WAITING
                InstallStep.Waiting -> GroupState.RUNNING
                is InstallStep.NotInstalled -> GroupState.WARNING
                InstallStep.Installed -> GroupState.DONE
            }
            RunGroup.CHECK -> if (state.install != InstallStep.Installed) GroupState.WAITING else checkState(state.source)
            else -> when {
                patched -> GroupState.DONE
                current == null || current < group.steps.first() -> GroupState.WAITING
                current > group.steps.last() -> GroupState.DONE
                run is PatchState.Failed && !state.starting -> GroupState.FAILED
                else -> GroupState.RUNNING
            }
        }
        val timed = start != null && state != GroupState.WAITING
        GroupProgress(group, state, if (timed) ((end ?: now) - start!!).coerceAtLeast(0.0) else null)
    }
}

private fun checkState(source: InstallSource?) = when (source?.acceptedByAndroidAuto) {
    true -> GroupState.DONE
    false -> GroupState.FAILED
    null -> GroupState.WARNING
}

/** How much of the whole is behind, from 0 to 1. The shares are roughly those of the time each group takes. */
fun overall(groups: List<GroupProgress>, run: PatchState): Float {
    val shares = mapOf(
        RunGroup.PREPARE to 5, RunGroup.MERGE to 20, RunGroup.PATCH to 50, RunGroup.SIGN to 15, RunGroup.INSTALL to 7, RunGroup.CHECK to 3,
    )
    val done = groups.sumOf { (group, state) ->
        val part = when {
            state == GroupState.DONE || group == RunGroup.CHECK && state != GroupState.WAITING -> 1.0
            group == RunGroup.PATCH && state == GroupState.RUNNING && run is PatchState.Running && run.total > 0 -> run.done.toDouble() / run.total
            else -> 0.0
        }
        shares.getValue(group) * part
    }
    return (done / 100).toFloat()
}
