package tw.pamogug.runner

import android.app.ApplicationExitInfo
import android.content.res.Resources

/** What made a run fail, with the text to tell the user. */
enum class PatchFailure(internal val text: Int, val outOfMemory: Boolean = false) {
    UNREADABLE(R.string.runner_fail_unreadable),
    NOT_MAPS(R.string.runner_fail_not_maps),
    NOT_GOOGLE_SIGNED(R.string.runner_fail_not_google),
    WRONG_VERSION(R.string.runner_fail_version),
    MISSING_PARTS(R.string.runner_fail_parts),
    BUNDLE_DAMAGED(R.string.runner_fail_bundle),
    KEY_DAMAGED(R.string.runner_fail_key),
    NO_SPACE(R.string.runner_fail_space),
    PATCH_ERROR(R.string.runner_fail_patch),
    /** The heap Android gives the process was too small. */
    HEAP_FULL(R.string.runner_fail_heap, outOfMemory = true),
    /** Android ended the process to free memory for others. */
    LOW_MEMORY(R.string.runner_fail_low_memory, outOfMemory = true),
    /** Android, or something else on the phone, ended the process. */
    KILLED(R.string.runner_fail_killed),
    CRASHED(R.string.runner_fail_crashed),
    NOT_STARTED(R.string.runner_fail_start);

    internal fun message(resources: Resources, detail: List<String>): String =
        runCatching { resources.getString(text, *detail.toTypedArray()) }.getOrElse { resources.getString(text) }

    internal companion object {
        /** @param reportsLowMemory Whether this Android tells kills for low memory from others. */
        fun ofExit(reason: Int?, status: Int, reportsLowMemory: Boolean): PatchFailure = when (reason) {
            ApplicationExitInfo.REASON_LOW_MEMORY -> LOW_MEMORY
            ApplicationExitInfo.REASON_SIGNALED -> if (status == SIGKILL && !reportsLowMemory) LOW_MEMORY else KILLED
            ApplicationExitInfo.REASON_CRASH, ApplicationExitInfo.REASON_CRASH_NATIVE, ApplicationExitInfo.REASON_ANR,
            ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> CRASHED
            else -> KILLED
        }

        fun of(problem: InputProblem): Pair<PatchFailure, List<String>> = when (problem) {
            InputProblem.Unreadable -> UNREADABLE to emptyList()
            is InputProblem.NotMaps -> NOT_MAPS to listOf(problem.packageName)
            InputProblem.NotGoogleSigned -> NOT_GOOGLE_SIGNED to emptyList()
            is InputProblem.WrongVersion -> WRONG_VERSION to listOf(problem.found, problem.supported.joinToString { it.versionName })
            is InputProblem.MissingParts -> MISSING_PARTS to listOf(problem.abi)
        }

        private const val SIGKILL = 9
    }
}

/** Ends a run with a failure that has a name. */
internal class PatchFailureException(val failure: PatchFailure, val detail: List<String> = emptyList(), cause: Throwable? = null) :
    Exception(failure.name, cause)
