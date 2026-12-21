package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val fixHighRefreshRatePatch = rawResourcePatch(
    name = "Fix high refresh rate speed",
    description = "Keeps game speed correct on high-refresh-rate displays.",
    default = true,
) {
    compatibleWith(FruitNinjaBuild.compatibility)
    execute {
        FruitNinjaBuild.validate(packageMetadata)
        val library = get(FruitNinjaBuild.libraryPath)
        if (!library.isFile) throw PatchException("Missing Fruit Ninja native library.")
        library.writeBytes(RefreshRateEdits.apply(library.readBytes()))
    }
}
