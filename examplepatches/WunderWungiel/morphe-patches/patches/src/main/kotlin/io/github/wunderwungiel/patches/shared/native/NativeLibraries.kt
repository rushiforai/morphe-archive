package io.github.wunderwungiel.patches.shared.native

import java.io.File

internal object NativeLibraries {
    /**
     * Library directories for every ABI except [libraryPath]'s, in the form the patcher's `delete` accepts.
     *
     * Universal and merged split archives carry other ABIs that a native patch does not cover. Left in,
     * devices that load them would silently run without the patch, so callers delete them.
     * Morphe may stage split contents in the workspace separately from the input APK, so check both.
     */
    fun otherAbiDirectories(libraryPath: String, archiveEntries: List<String>, libDirectory: File): List<String> {
        val staged = libDirectory.walkTopDown().filter { it.isFile }
            .map { "lib/${it.relativeTo(libDirectory).invariantSeparatorsPath}" }
        val abis = (archiveEntries.asSequence() + staged)
            .filter { it.startsWith("lib/") && it.endsWith(".so") && it.count { char -> char == '/' } == 2 }
            .map(::abiOf).toSortedSet()
        return (abis - abiOf(libraryPath)).map { "lib/$it/" }
    }

    private fun abiOf(path: String) = path.split('/')[1]
}
