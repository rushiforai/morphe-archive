package app.morphe.patches.shared.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.shared.Constants.NATIVE_LIBRARY_DIRECTORY
import kotlin.properties.Delegates

@Deprecated("")
var cpuArchitectures: List<CpuArchitecture> by Delegates.notNull()
    private set

@Deprecated("")
val extractMetadataPatch =
    patch {
        execute {
            cpuArchitectures =
                resourceFile(NATIVE_LIBRARY_DIRECTORY)
                    .listFiles()
                    ?.filter { it.isDirectory }
                    ?.mapNotNull { CpuArchitecture.valueOfOrNull(it.name) } ?: emptyList()
        }
    }
