/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketBundleSession.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Single-pass buffered Hermes APK bundle patcher

package app.zaxor.patches.locket.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.locket.shared.hermes.BatchPatchResult
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import app.zaxor.patches.locket.shared.hermes.TaggedMutation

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

    fun hasBundle(): Boolean = runCatching {
        resourceFile("assets/index.android.bundle").exists()
    }.getOrDefault(false)

    @Synchronized
    fun drain(): List<TaggedMutation> {
        val snapshot = queue.toList()
        queue.clear()
        return snapshot
    }

    fun flush(): BatchPatchResult? {
        val pending = drain()
        if (pending.isEmpty()) return null

        val bundleFile = resourceFile(HbcDocument.BUNDLE_PATH, copy = true)
        if (!bundleFile.isFile) {
            // Native Kotlin/Compose builds (e.g. Locket 2.2.3+) do not ship assets/index.android.bundle.
            return null
        }

        val result = try {
            HermesPatcher.patchTagged(bundleFile.readBytes(), pending)
        } catch (ex: RuntimeException) {
            // Surface every engine failure (including non-IAE decoder errors) as a PatchException so
            // Morphe reports the owning patch names instead of a bare stack trace.
            throw PatchException(ex.message ?: "Failed to patch ${HbcDocument.BUNDLE_PATH}.", ex)
        }

        bundleFile.writeBytes(result.bytes)
        return result
    }
}

/** Enqueues [mutations] for [ownerPatch] to be applied in the single-pass `finalize` flush. */
internal fun queueBundleMutations(ownerPatch: String, vararg mutations: HermesMutation) {
    LocketBundleSession.enqueue(ownerPatch, mutations.toList())
}
