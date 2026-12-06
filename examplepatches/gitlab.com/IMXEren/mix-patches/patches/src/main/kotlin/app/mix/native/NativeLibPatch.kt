/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native

import app.morphe.patcher.patch.PatchDefinition
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile

/** Opens the requested native libraries for each supported ABI in a regular Morphe patch. */
fun PatchDefinition.executeNative(vararg libraries: String, block: NativeLibPatchContext.() -> Unit) {
    require(libraries.isNotEmpty() && libraries.none(String::isBlank)) { "Native library names are required" }
    val names = libraries.toSet()
    execute {
        val entries = listApkEntries("lib/").toSet()
        var matched = false
        for (abi in NativeLibraries.supportedAbis) {
            val paths = names.associateWith { "lib/$abi/$it" }
            val present = paths.values.count(entries::contains)
            if (present == 0) continue
            require(present == paths.size) { "Incomplete native library set for $abi" }
            matched = true
            val context = NativeLibPatchContext.open(abi, paths.mapValues { (_, path) -> resourceFile(path) })
            context.block()
            context.writeChanges()
        }
        require(matched) { "No supported native library set found for ${NativeLibraries.supportedAbis.joinToString()}" }
    }
}
