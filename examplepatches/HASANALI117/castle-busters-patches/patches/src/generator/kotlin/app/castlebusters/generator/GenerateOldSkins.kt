package app.castlebusters.generator

import app.castlebusters.generator.oldskins.Il2CppDump
import app.castlebusters.generator.oldskins.LEGACY_SCRIPTS
import app.castlebusters.generator.oldskins.LegacySpecs
import app.castlebusters.generator.oldskins.Side
import app.castlebusters.generator.oldskins.monoScripts
import app.castlebusters.generator.oldskins.portEngineerIcons
import app.castlebusters.generator.oldskins.portEngineerSprites
import app.castlebusters.generator.oldskins.portTrainerIcons
import app.castlebusters.generator.oldskins.portUnitRigs
import app.castlebusters.generator.oldskins.spriteIndex
import app.castlebusters.generator.unity.AssetBundle
import app.castlebusters.generator.unity.TypeTreeDatabase
import app.castlebusters.generator.unity.parseUnityVersion
import util.buildBundleDelta
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

private const val DATAPACK = "assets/bin/Data/datapack.unity3d"
private const val DATA = "assets/bin/Data/data.unity3d"

/**
 * Builds the old character designs' delta for a game version.
 *
 * Usage: GenerateOldSkins <target.apkm> <legacy.apkm> <il2cpp.cs> <out.delta> [ported.unity3d]
 *
 * `target.apkm` is the game version to support, `legacy.apkm` is Castle Busters 1.16.2, and
 * `il2cpp.cs` is the target's C# dump made by Il2CppInspectorRedux, from which the layouts of the
 * game's scripts are read. The 1.16.2 art is ported into the target's datapack, and the delta that
 * rebuilds that datapack from the two original datapacks is written to `out.delta`. With
 * `ported.unity3d`, the ported datapack is kept there.
 */
fun main(args: Array<String>) {
    require(args.size in 4..5) { "Usage: GenerateOldSkins <target.apkm> <legacy.apkm> <il2cpp.cs> <out.delta> [ported.unity3d]" }
    val (targetApkm, legacyApkm, dumpFile, outFile) = args.map(::File)
    val work = Files.createTempDirectory("oldskins").toFile()
    try {
        val targetDatapack = extract(targetApkm, DATAPACK, File(work, "target-datapack.unity3d"))
        val legacyDatapack = extract(legacyApkm, DATAPACK, File(work, "legacy-datapack.unity3d"))
        val ported = args.getOrNull(4)?.let(::File) ?: File(work, "ported.unity3d")
        port(
            target = targetDatapack,
            targetData = extract(targetApkm, DATA, File(work, "target-data.unity3d")),
            legacy = legacyDatapack,
            legacyData = extract(legacyApkm, DATA, File(work, "legacy-data.unity3d")),
            dump = Il2CppDump(dumpFile),
        ).write(ported)
        println("wrote ${ported.path} (${ported.length()} bytes)")
        buildBundleDelta(targetDatapack, legacyDatapack, ported, outFile)
    } finally {
        work.deleteRecursively()
    }
}

/**
 * The target datapack with the 1.16.2 art ported in. Each step works on the datapack as the
 * previous one saved it.
 */
private fun port(target: File, targetData: File, legacy: File, legacyData: File, dump: Il2CppDump): AssetBundle {
    val trees = TypeTreeDatabase.bundled()
    val unitSpec = dump.spec("UnitData", stopAfter = "projectileData")
    val targetScripts = monoScripts(AssetBundle.load(targetData, trees))
    val src = Side(AssetBundle.load(legacy, trees), monoScripts(AssetBundle.load(legacyData, trees)), LegacySpecs.unitData)
    val legacySprites by lazy { spriteIndex(src) }

    var bundle = AssetBundle.load(target, trees)
    val unity = bundle.files.first().unityVersion
    if (parseUnityVersion(unity) > trees.newestVersion) {
        println("warning: lzma.tpk has no class layouts for Unity $unity, which the target uses; the newest older ones are used")
    }
    for (step in listOf<(Side) -> Unit>(
        { portUnitRigs(src, it, unitSpec, dump.spec("UnitVisual"), LEGACY_SCRIPTS.associateWith(dump::spec), targetScripts) },
        { portEngineerSprites(src, legacySprites, it) },
        { portTrainerIcons(src, legacySprites, it, dump.spec("TrainerVisualData").size) },
        { portEngineerIcons(src, legacySprites, it, dump.spec("EngineerVisualData").size) },
    )) {
        step(Side(bundle, targetScripts, unitSpec))
        bundle = bundle.reloaded()
    }
    return bundle
}

/** Copies [entry] out of an APK, or out of the APK in an .apkm or split archive that holds it. */
private fun extract(archive: File, entry: String, out: File): File {
    ZipFile(archive).use { zip ->
        zip.getEntry(entry)?.let { e -> zip.getInputStream(e).use { input -> out.outputStream().use { input.copyTo(it, 1 shl 16) } }; return out }
        for (apk in zip.entries()) {
            if (!apk.name.endsWith(".apk")) continue
            ZipInputStream(zip.getInputStream(apk).buffered(1 shl 16)).use { input ->
                while (true) {
                    val inner = input.nextEntry ?: break
                    if (inner.name == entry) {
                        out.outputStream().use { input.copyTo(it, 1 shl 16) }
                        return out
                    }
                }
            }
        }
    }
    error("${archive.name} has no $entry")
}
