package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.armOnly
import java.io.ByteArrayInputStream
import java.io.File
import java.util.function.Supplier

internal val removePairipPatch = patch {
    compatibleWith(StepsAppBuild.compatibility)
    var asset = byteArrayOf()
    var recoveredDex = byteArrayOf()
    dependsOn(patch {
        execute {
            asset = byteArrayOf()
            recoveredDex = byteArrayOf()
            val build = StepsAppBuild.forMetadata(packageMetadata)
            val libraries = StepsAppResources.entries(listApkEntries("lib/"), resourceFile("lib"), "lib")
            val abis = StepsAppResources.supportedAbis(libraries)
            val nativeHashes = abis.map { build.nativeHashes.getValue(it) }
            (listOf(build.inputHashes) + nativeHashes).flatMap { it.entries }.forEach { (path, hash) ->
                val input = resourceFile(path)
                if (!input.isFile) throw PatchException("Missing StepsApp original entry: $path")
                StepsAppBuild.requireHash(input.readBytes(), hash, path)
            }
            StepsAppResources.otherArchitectureDirectories(libraries).forEach { deleteResource(it) }
            asset = resourceFile(build.startupAsset).readBytes()
            recoveredDex = PairipStrings.recoverDex(asset)
            val stockToolkits = abis.associateWith { it.stockToolkit() }
            val magic = byteArrayOf(0, 73, 65, 80, 2)
            val programs = StepsAppResources.entries(listApkEntries("assets/"), resourceFile("assets"), "assets").filter { path ->
                path.count { it == '/' } == 1 && resourceFile(path).inputStream().use { input ->
                    val header = ByteArray(magic.size)
                    input.read(header) == header.size && header.contentEquals(magic)
                }
            }
            if (programs.size != 26) throw PatchException("StepsApp's protected program inventory differs from the analyzed build.")
            stockToolkits.forEach { (abi, stock) ->
                resourceFile(abi.toolkitPath).writeBytes(stock)
                deleteResource(abi.pairipPath)
            }
            programs.forEach { deleteResource(it) }
        }
    })
    extendWithAll { listOf(Supplier { ByteArrayInputStream(recoveredDex) }) }
    extendWith("extensions/stepsapp.mpe")
    execute {
        val build = StepsAppBuild.forMetadata(packageMetadata)
        PairipRestoration.apply(asset, ::mutableClassDefBy)
        SdkCallbacks.apply(::mutableClassDefBy, build.sdkSpecs)
        val remaining = mutableListOf<String>()
        classDefForEach { type ->
            if (!type.type.startsWith("Lcom/pairip/")) type.methods.forEach { method ->
                if (method.implementation?.instructions?.any {
                        val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                        reference?.definingClass == "Lcom/pairip/VMRunner;" && reference.name == "invoke"
                    } == true) remaining += method.toString()
            }
        }
        if (remaining.isNotEmpty()) throw PatchException("Unrestored StepsApp VM callers remain: ${remaining.joinToString()}")
    }
}

internal object StepsAppResources {
    // Manager may supply split contents in the workspace separately from the input APK.
    // Keep archive entries too: on-demand decoding need not have staged every file.
    fun entries(archiveEntries: List<String>, directory: File, prefix: String): List<String> =
        (archiveEntries + directory.walkTopDown().filter { it.isFile }.map {
            "$prefix/${it.relativeTo(directory).invariantSeparatorsPath}"
        }.toList()).distinct()

    /** Every analyzed ABI in the app. All of them are restored, so a universal input stays universal. */
    fun supportedAbis(entries: List<String>): List<StepsAppAbi> {
        val found = architectures(entries)
        if (found.isEmpty()) throw NativeLibraries.missing("StepsApp", "ARM64 or ARMv7")
        return StepsAppAbi.entries.filter { it.directory in found }.ifEmpty {
            throw PatchException("Only the analyzed ARM64 and ARMv7 StepsApp split sets are accepted. " +
                "Found native architectures: ${found.sorted().joinToString()}.")
        }
    }

    // Remove the ABIs that were not analyzed, so the output cannot load an unrestored PairIP variant.
    fun otherArchitectureDirectories(entries: List<String>): List<String> =
        (architectures(entries) - StepsAppAbi.entries.map { it.directory }.toSet()).sorted().map { "lib/$it/" }

    private fun architectures(entries: List<String>) =
        entries.filter { it.endsWith(".so") }.map { it.split('/')[1] }.toSet()
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Ultra features with lifetime access.",
    default = true,
) {
    compatibleWith(StepsAppBuild.compatibility)
    availability(armOnly)
    dependsOn(removePairipPatch)
    execute {
        val build = StepsAppBuild.forMetadata(packageMetadata)
        PremiumEdits.apply(::mutableClassDefBy, build.premium)
    }
}
