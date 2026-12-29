package santodan.patches

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.runBlocking

private val CARDS = MonetDisplayedCardsPatch.NAME
private val ROWS = MonetCatalogChannelsPatch.NAME
private val ANY_CARDS = MonetDisplayedCardsPatch.EXPERIMENTAL_NAME
private val ANY_ROWS = MonetCatalogChannelsPatch.EXPERIMENTAL_NAME

/** Patch [apk] with [names] in that order and return every class of the resulting app. */
private fun patch(apk: File, bundle: File, names: List<String>, output: File): List<ClassDef> = runBlocking {
    val loaded = loadPatchesFromJar(setOf(bundle))
    output.deleteRecursively(); output.mkdirs()
    val patched = mutableListOf<ClassDef>()
    Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = File(output, "work"))).use { patcher ->
        patcher += LinkedHashSet(names.map { name -> loaded.single { it.name == name } })
        patcher().collect { it.exception?.let { failure -> throw failure } }
        val result = patcher.get()
        val replaced = result.dexFiles.map { it.name }.toSet()
        for (dex in result.dexFiles) {
            val file = File(output, dex.name)
            dex.stream.use { input -> file.outputStream().use { input.copyTo(it) } }
            file.inputStream().buffered().use { patched += DexBackedDexFile.fromInputStream(null, it).classes }
        }
        ZipFile(apk).use { zip ->
            for (entry in zip.entries().asSequence()) {
                if (!entry.name.matches(Regex("classes[0-9]*\\.dex")) || entry.name in replaced) continue
                zip.getInputStream(entry).buffered().use { patched += DexBackedDexFile.fromInputStream(null, it).classes }
            }
        }
    }
    patched
}

fun main(args: Array<String>) {
    val bundle = File(args[2])
    val loaded = loadPatchesFromJar(setOf(bundle))
    for (name in listOf(ANY_CARDS, ANY_ROWS)) {
        val compatibility = loaded.single { it.name == name }.compatibility!!.single()
        val target = compatibility.targets.single()
        check(compatibility.packageName == "com.klevico.monet" && target.version == null && target.isExperimental && target.minSdk == 26) { "Metadata of $name: $target" }
    }
    println("PASS: any-version metadata: one experimental target without a version")
    for ((version, path) in listOf("1.1.10" to args[0], "1.1.2" to args[1])) {
        val apk = File(path)
        val original = MonetOriginals.apk(apk.toPath())
        val selections = listOf(listOf(ANY_CARDS), listOf(ANY_ROWS), listOf(ANY_CARDS, ANY_ROWS), listOf(ANY_ROWS, ANY_CARDS),
            listOf(CARDS, ANY_ROWS), listOf(ANY_ROWS, CARDS), listOf(ROWS, ANY_CARDS), listOf(ANY_CARDS, ROWS))
        for ((index, names) in selections.withIndex())
            VerifyMonetAny.audit(version, original, patch(apk, bundle, names, File(args[3], "$version-$index")), names)
        for (names in listOf(listOf(CARDS, ANY_CARDS), listOf(ANY_CARDS, CARDS), listOf(ROWS, ANY_ROWS), listOf(ANY_ROWS, ROWS))) {
            val failure = runCatching { patch(apk, bundle, names, File(args[3], "$version-conflict")) }.exceptionOrNull()
            check(failure != null) { "Accepted together: $names" }
            val text = generateSequence(failure) { it.cause }.joinToString(" | ") { it.message.orEmpty() }
            check(text.contains("Unsupported Monet")) { "Unexpected failure: $text" }
            println("PASS: $version refuses $names")
        }
    }
}