package app.zdrgon.patches.webvideocaster.misc

import java.io.InputStream
import java.util.function.Supplier

/**
 * Support declarations for the runtime-files half of
 * 'Disable PairIP license check' (round 13, the static VM
 * replacement). There is deliberately NO patch in this file: the
 * resource patch that does this work is defined inline inside that
 * patch's dependsOn(), so PatchLoader never lists it as a separate
 * entry (the same "one entry" pattern as DroidCam's PairIP patch).
 *
 * Stream suppliers for the runtime dexes (the extracted-bodies dex
 * and, since round 19, the vault-fill dex), populated by the inline
 * runtime-files patch when it executes and consumed by
 * 'Disable PairIP license check' through extendWithAll (the patcher
 * merges those classes into the patched app as real class
 * definitions).
 */
internal val wvcRuntimeDex = mutableListOf<Supplier<InputStream>>()

internal object WvcRuntimeFilesPatchAnchor
