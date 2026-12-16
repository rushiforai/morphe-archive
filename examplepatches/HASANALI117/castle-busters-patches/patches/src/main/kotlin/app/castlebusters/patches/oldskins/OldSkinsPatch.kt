package app.castlebusters.patches.oldskins

import app.castlebusters.patches.misc.license.disableLicenseCheckPatch
import app.castlebusters.patches.oldskins.delta.BundleDelta
import app.castlebusters.patches.shared.Constants.COMPATIBILITY_CASTLE_BUSTERS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.fileWorkspace
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

private const val DATAPACK = "assets/bin/Data/datapack.unity3d"
private const val IL2CPP_ABI = "arm64-v8a"
private const val IL2CPP = "lib/$IL2CPP_ABI/libil2cpp.so"

@Suppress("unused")
val oldSkinsPatch = patch(
    name = "Old character designs",
    description = "Brings back the original character designs, card art, and engineer and trainer art from before " +
        "the redesign, with their animations. Needs the Castle Busters 1.16.2 APKM (or its datapack.unity3d) as the " +
        "art source. The result runs on 64-bit ARM devices only.",
) {
    compatibleWith(COMPATIBILITY_CASTLE_BUSTERS)

    // Every patched install is re-signed, which the Play license check rejects.
    dependsOn(disableLicenseCheckPatch)

    val legacyFile by filePathOption(
        key = "legacyFile",
        title = "Castle Busters 1.16.2",
        description = "Castle Busters 1.16.2 as downloaded from APKMirror (.apkm), a 1.16.2 APK that contains " +
            "$DATAPACK, or that datapack.unity3d itself. The old art is copied from it; the patch ships none. " +
            "Download it (BUNDLE) from https://www.apkmirror.com/apk/voodoo/castle-clashers/castle-clashers-1-16-2-release/",
    )

    execute {
        // Not a required option: managers that hide options would fail with a message that does not
        // say what to do.
        val legacyPath = legacyFile ?: throw PatchException(
            "Pick the Castle Busters 1.16.2 file in this patch's options. Managers that hide patch " +
                "options, such as Morphe in Simple mode, need to be switched to Expert mode first",
        )
        val version = packageMetadata.versionName
        val delta = BundleDelta::class.java.getResourceAsStream("/app/castlebusters/patches/oldskins/datapack-$version.delta")
            ?: throw PatchException("Castle Busters $version is not supported")
        val hooks = BundleDelta::class.java.getResourceAsStream("/app/castlebusters/patches/oldskins/libil2cpp-$version.hooks")
            ?.use { it.readBytes() } ?: throw PatchException("Castle Busters $version is not supported")

        // The old designs need code the game no longer has, which the hooks add to the 64-bit ARM
        // library. The other libraries are left out: a device that would load one of them cannot
        // install the result, rather than show the old designs standing still.
        val libraries = listApkEntries("lib/")
        if (IL2CPP !in libraries) throw PatchException("$IL2CPP not found. Patch the full APKM, which has it")
        try {
            NativeHooks.apply(resourceFile(IL2CPP), hooks)
        } catch (e: IllegalArgumentException) {
            throw PatchException(e.message ?: "$IL2CPP could not be changed", e)
        }
        for (abi in libraries.map { it.split('/')[1] }.toSet() - IL2CPP_ABI) deleteResource("lib/$abi/")

        val datapack = resourceFile(DATAPACK, true)
        if (!datapack.isFile) throw PatchException("$DATAPACK not found. Patch the full APKM, not only the base APK")

        val workDir = File(fileWorkspace, "oldskins").apply { mkdirs() }
        val rebuilt = File(workDir, "datapack.unity3d")
        try {
            val legacy = legacyDatapack(File(legacyPath), workDir)
            delta.use { BundleDelta.apply(it, datapack, legacy, rebuilt) }
            Files.move(rebuilt.toPath(), datapack.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } catch (e: IllegalArgumentException) {
            // A source hash mismatch: the wrong file was picked for the option.
            throw PatchException(e.message ?: "Wrong source file", e)
        } finally {
            workDir.deleteRecursively()
        }
    }
}

/**
 * The 1.16.2 datapack, from the file the user picked: the datapack itself, an APK holding it,
 * or an APKM / split archive whose asset pack APK holds it.
 */
private fun legacyDatapack(file: File, workDir: File): File {
    if (!file.isFile) throw PatchException("${file.path} does not exist")
    val magic = ByteArray(7).also { m -> file.inputStream().use { it.read(m) } }
    if (String(magic, Charsets.US_ASCII) == "UnityFS") return file

    val out = File(workDir, "legacy-datapack.unity3d")
    fun save(input: InputStream) = out.also { f -> f.outputStream().use { input.copyTo(it, 1 shl 16) } }

    ZipFile(file).use { zip ->
        zip.getEntry(DATAPACK)?.let { entry -> return zip.getInputStream(entry).use(::save) }
        for (entry in zip.entries()) {
            if (!entry.name.endsWith(".apk")) continue
            ZipInputStream(zip.getInputStream(entry).buffered(1 shl 16)).use { apk ->
                while (true) {
                    val inner = apk.nextEntry ?: break
                    if (inner.name == DATAPACK) return save(apk)
                }
            }
        }
    }
    throw PatchException("${file.name} has no $DATAPACK. Pick the Castle Busters 1.16.2 APKM")
}
