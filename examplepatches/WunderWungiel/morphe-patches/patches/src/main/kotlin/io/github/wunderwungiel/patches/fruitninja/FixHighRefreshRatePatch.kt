package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.armOnly

@Suppress("unused")
val fixHighRefreshRatePatch = patch(
    name = "Fix high refresh rate speed",
    description = "Keeps game speed correct on high-refresh-rate displays.",
    default = true,
) {
    compatibleWith(FruitNinjaBuild.compatibility)
    availability(armOnly)
    execute {
        val build = FruitNinjaBuild.forMetadata(packageMetadata)
        val library = resourceFile(build.libraryPath)
        if (!library.isFile) throw NativeLibraries.missing("Fruit Ninja Classic",
            if (build == FruitNinjaBuild.ARM64) "ARM64" else "ARMv7")
        library.writeBytes(RefreshRateEdits.apply(library.readBytes(), build))
        NativeLibraries.otherAbiDirectories(build.libraryPath, listApkEntries("lib/"), resourceFile("lib")).forEach { deleteResource(it) }
    }
}
