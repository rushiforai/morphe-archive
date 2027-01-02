package tw.pamogug.manager.flow

import android.os.Build
import tw.pamogug.core.ApkInfo
import tw.pamogug.core.PatchInfo
import tw.pamogug.core.PatchRunner
import tw.pamogug.core.SupportedMaps
import tw.pamogug.runner.AndroidPatchRunner
import tw.pamogug.runner.InputProblem
import tw.pamogug.runner.MapsInput
import java.io.File

/** What [PatchFlow] needs beside running: everything but [runner] reads files and may take seconds. */
interface PatchTools {
    val runner: PatchRunner
    fun supported(): List<SupportedMaps>
    /** What a Maps patched now would be marked with. */
    fun revision(): String
    fun problemOf(file: File, info: ApkInfo, supported: List<SupportedMaps>): InputProblem?
}

class RunnerTools(override val runner: AndroidPatchRunner) : PatchTools {
    override fun supported() = runner.supported()
    override fun revision() = runner.revision()

    // The parts of runner.problemOf, which would read the whole file a second time.
    override fun problemOf(file: File, info: ApkInfo, supported: List<SupportedMaps>): InputProblem? {
        MapsInput.problemOf(info, supported)?.let { return it }
        val abis = Build.SUPPORTED_64_BIT_ABIS.toList()
        return if (MapsInput.abiFor(file, abis) == null) InputProblem.MissingParts(abis.first()) else null
    }
}

/**
 * Not on by default, because it needs a second app, but without it Maps gets another package name than
 * [tw.pamogug.core.Packages.PATCHED_MAPS] and no Google account.
 */
const val MICROG_PATCH = "Add microG-RE support"

/** The names of the patches to apply. Fails if the bundle does not have what this app relies on. */
fun chosenOf(patches: List<PatchInfo>): Set<String> {
    check(patches.any { it.name == MICROG_PATCH }) { "The bundle has no \"$MICROG_PATCH\"" }
    return patches.filter { it.enabledByDefault || it.name == MICROG_PATCH }.mapTo(HashSet()) { it.name }
}
