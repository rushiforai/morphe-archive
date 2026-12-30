package app.voidhack.patches.applemusic

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.bytecodePatch
import java.util.WeakHashMap

/** Names of the patches applied in one run, shown in the diagnostics report. */
internal object AppliedPatches {
    // Keyed by the run: Manager keeps patch objects alive between runs.
    private val sessions = WeakHashMap<PackageMetadata, MutableSet<String>>()

    @Synchronized
    fun record(session: PackageMetadata, name: String) {
        sessions.getOrPut(session) { sortedSetOf() }.add(name)
    }

    /** Returns the names as a JSON array and forgets the run. */
    @Synchronized
    fun take(session: PackageMetadata): String =
        sessions.remove(session).orEmpty().joinToString(",", "[", "]") { name ->
            "\"" + name.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
        }
}

/** A dependency that records its owner when the owner is applied. */
internal fun recordApplied(name: String) = bytecodePatch {
    execute {
        AppliedPatches.record(packageMetadata, name)
    }
}
