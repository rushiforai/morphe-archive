// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/LocketBundleSession.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Single-pass buffered Hermes APK bundle patcher

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import io.github.ryuuseiakira.locket.patches.shared.hermes.AppliedSite
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import java.io.BufferedOutputStream
import java.io.FileOutputStream

/**
 * Coordinates all Hermes HBC v96 mutations across Locket patches into a single disk read,
 * single bundle parse, single growable-tail patch pass, single SHA-1 digest, and single write.
 *
 * Lifecycle:
 * 1. [reset] runs at the beginning of `locketSettingsMenuPatch.execute` (base dependency of all patches).
 * 2. Each enabled patch enqueues its mutations via [queueBundleMutations] during `execute`.
 * 3. [flush] runs inside `locketSettingsMenuPatch.finalize` (executed last by Morphe Patcher).
 */
internal object LocketBundleSession {

    private val queue = ArrayList<TaggedMutation>()

    @Synchronized
    fun reset() {
        queue.clear()
    }

    @Synchronized
    fun enqueue(ownerPatch: String, mutations: List<HermesMutation>) {
        for (m in mutations) {
            queue.add(TaggedMutation(ownerPatch, m))
        }
    }

    @Synchronized
    fun pendingCount(): Int = queue.size

    @Synchronized
    fun drain(): List<TaggedMutation> {
        val snapshot = queue.toList()
        queue.clear()
        return snapshot
    }

    fun flush(): List<AppliedSite>? {
        val pending = drain()
        if (pending.isEmpty()) return null

        try {
            val bundleFile = resourceFile(HbcDocument.BUNDLE_PATH, copy = true)
            if (!bundleFile.isFile) {
                throw PatchException("Target APK does not contain ${HbcDocument.BUNDLE_PATH}.")
            }

            return try {
                HermesPatcher.patchTaggedToOutput(
                    bundle = bundleFile.readBytes(),
                    entries = pending,
                    openOutput = { BufferedOutputStream(FileOutputStream(bundleFile)) },
                    takeOwnership = true,
                )
            } catch (ex: RuntimeException) {
                // Surface every engine failure (including non-IAE decoder errors) as a PatchException so
                // Morphe reports the owning patch names instead of a bare stack trace.
                throw PatchException(ex.message ?: "Failed to patch ${HbcDocument.BUNDLE_PATH}.", ex)
            }
        } finally {
            reset()
        }
    }
}

/** Enqueues [mutations] for [ownerPatch] to be applied in the single-pass `finalize` flush. */
internal fun queueBundleMutations(ownerPatch: String, vararg mutations: HermesMutation) {
    LocketBundleSession.enqueue(ownerPatch, mutations.toList())
}
