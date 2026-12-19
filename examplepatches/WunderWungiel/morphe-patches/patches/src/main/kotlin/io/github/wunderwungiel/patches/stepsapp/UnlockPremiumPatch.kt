package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.ByteArrayInputStream
import java.io.File
import java.util.function.Supplier

internal val removePairipPatch = bytecodePatch {
    compatibleWith(StepsAppBuild.compatibility)
    var asset = byteArrayOf()
    var recoveredDex = byteArrayOf()
    dependsOn(rawResourcePatch {
        execute {
            asset = byteArrayOf()
            recoveredDex = byteArrayOf()
            val build = StepsAppBuild.forMetadata(packageMetadata)
            build.inputHashes.forEach { (path, hash) ->
                val input = get(path)
                if (!input.isFile) throw PatchException("Missing StepsApp original entry: $path")
                StepsAppBuild.requireHash(input.readBytes(), hash, path)
            }
            val libraries = StepsAppResources.entries(listApkEntries("lib/"), get("lib"), "lib")
            StepsAppResources.otherArchitectureDirectories(libraries).forEach { delete(it) }
            asset = get(build.startupAsset).readBytes()
            recoveredDex = PairipStrings.recoverDex(asset)
            val stock = StepsAppBuild::class.java.getResourceAsStream("/stepsapp/librenderscript-toolkit.so")
                ?.use { it.readBytes() } ?: throw PatchException("Missing the official Cloudy 0.7.1 native dependency.")
            StepsAppBuild.requireHash(stock, StepsAppBuild.stockNativeSha256, "Cloudy replacement")
            val magic = byteArrayOf(0, 73, 65, 80, 2)
            val programs = StepsAppResources.entries(listApkEntries("assets/"), get("assets"), "assets").filter { path ->
                path.count { it == '/' } == 1 && get(path).inputStream().use { input ->
                    val header = ByteArray(magic.size)
                    input.read(header) == header.size && header.contentEquals(magic)
                }
            }
            if (programs.size != 26) throw PatchException("StepsApp's protected program inventory differs from the analyzed build.")
            get(StepsAppBuild.nativePath).writeBytes(stock)
            delete("lib/arm64-v8a/libpairipcore.so")
            programs.forEach { delete(it) }
        }
    })
    extendWithAll { listOf(Supplier { ByteArrayInputStream(recoveredDex) }) }
    extendWith("extensions/stepsapp/runtime.rve")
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

    fun otherArchitectureDirectories(entries: List<String>): List<String> {
        val architectures = entries.filter { it.endsWith(".so") }.map { it.split('/')[1] }.toSet()
        if ("arm64-v8a" !in architectures) {
            throw PatchException("Only the analyzed ARM64 StepsApp split set is accepted. " +
                "Found native architectures: ${architectures.sorted().joinToString().ifEmpty { "none" }}.")
        }
        // All original DEX and affected ARM64 libraries have already passed exact hash checks.
        // A merged/universal input can retain other ABIs; remove them so the output only runs
        // the analyzed ARM64 implementation and cannot load an unrestored PairIP variant.
        return (architectures - "arm64-v8a").sorted().map { "lib/$it/" }
    }
}

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Ultra features with lifetime access.",
    default = true,
) {
    compatibleWith(StepsAppBuild.compatibility)
    dependsOn(removePairipPatch)
    execute {
        val build = StepsAppBuild.forMetadata(packageMetadata)
        PremiumEdits.apply(::mutableClassDefBy, build.premium)
    }
}
