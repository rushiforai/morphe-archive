package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.armOnly

@Suppress("unused")
val fixHighRefreshRatePatch = rawResourcePatch(
    name = "Fix high refresh rate speed",
    description = "Keeps game speed correct on high-refresh-rate displays.",
    default = true,
) {
    compatibleWith(FruitNinjaBuild.compatibility)
    availability(armOnly)
    execute {
        val build = FruitNinjaBuild.forMetadata(packageMetadata)
        val library = get(build.libraryPath)
        if (!library.isFile) throw PatchException("Missing Fruit Ninja native library.")
        library.writeBytes(RefreshRateEdits.apply(library.readBytes(), build))
        NativeLibraries.otherAbiDirectories(build.libraryPath, listApkEntries("lib/"), get("lib")).forEach { delete(it) }
    }
}
